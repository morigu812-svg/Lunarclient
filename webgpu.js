// WebGPU backend for managed Vulkan commands. One logical SDL surface per session.
import init,{parseSpirv,validate,writeWgsl} from './naga.js'

// Convert Vulkan draw builtins into temporary locations for Naga's input parser.
// Replace just those scalar entry arguments with a per-draw uniform before WGSL compilation.
const drawShaders=new WeakSet(),drawPipelines=new WeakSet()
function lowerBuiltins(bytes){
 if(bytes.length<20||bytes.length%4!==0)throw Error('invalid SPIR-V size')
 const input=new Uint32Array(bytes.slice().buffer,0,bytes.length/4)
 const result=new Uint32Array(input.length),used=new Set(),params=new Map()
 result.set(input.subarray(0,5))
 let n=5
 for(let p=5;p<input.length;){
  const size=input[p]>>>16,op=input[p]&65535
  if(!size||p+size>input.length)throw Error('malformed SPIR-V instruction')
  const ins=input.subarray(p,p+size)
  let skip=op===17&&ins[1]===4427
  if(op===10){
   const ext=new TextDecoder().decode(new Uint8Array(ins.buffer,ins.byteOffset+4,ins.byteLength-4)).split('\0')[0]
   if(ext==='SPV_KHR_shader_draw_parameters')skip=true
  }
  if(op===71&&size===4){
   if(ins[2]===30)used.add(ins[3])
   if(ins[2]===11&&ins[3]>=4424&&ins[3]<=4426){
    const loc=27+ins[3]-4424
    params.set(loc,'xyz'[ins[3]-4424])
    result[n]=ins[0];result[n+1]=ins[1];result[n+2]=30;result[n+3]=loc
    n+=4;skip=true
   }
  }
  if(!skip){result.set(ins,n);n+=size}
  p+=size
 }
 for(const loc of params.keys())if(used.has(loc))throw Error('reserved draw parameter location')
 return {source:new Uint8Array(result.buffer,0,4*n),params}
}
function drawInputs(wgsl,params){
 if(!params.size)return wgsl
 if(/@binding\(999\)|kazuDrawInfo/.test(wgsl))throw Error('reserved draw binding')
 const body=wgsl.replace(/@vertex\s+fn\s+\w+\s*\([\s\S]*?\{/g,header=>{
  const locals=[]
  const fixed=header.replace(/@location\((27|28|29)\)\s*(?:@interpolate\([^)]*\)\s*)?(\w+)\s*:\s*([iu]32)\s*,?/g,(all,location,name,type)=>{
   const component=params.get(Number(location))
   if(!component)return all
   locals.push('let '+name+' = '+type+'(kazuDrawInfo.'+component+');')
   return ''
  })
  if(locals.length!==params.size)throw Error('draw input signature')
  return fixed.replace(/,\s*\)/g,')')+'\n'+locals.join('\n')+'\n'
 })
 if(body===wgsl)throw Error('no matching vertex entry')
 return '@group(0) @binding(999) var<uniform> kazuDrawInfo:vec4<i32>;\n'+body
}

export function spirvToWGSL(bytes){
 const {source,params}=lowerBuiltins(new Uint8Array(bytes))
 const ir=parseSpirv(source)
 try{
  const info=validate(ir)
  try{return drawInputs(writeWgsl(ir,info),params)}
  finally{info.free()}
 }finally{ir.free()}
}

export function recordPass(pass,words,get,indirectFirstInstance){
 const floats=new Float32Array(words.buffer,words.byteOffset,words.length)
 let pos=0
 function take(n){
  if(pos+n>words.length)throw Error('truncated GPU command')
  const start=pos;pos+=n;return words.subarray(start,pos)
 }
 while(pos<words.length){
  const op=take(1)[0]
  switch(op){
   case 1:pass.setPipeline(get(take(1)[0],'pipeline'));break
   case 2:{
    const [id,offset]=take(2)
    pass.setVertexBuffer(0,get(id,'buffer').gpu,offset);break
   }
   case 3:{
    const [id,offset,type]=take(3)
    pass.setIndexBuffer(get(id,'buffer').gpu,type?'uint32':'uint16',offset);break
   }
   case 4:pass.draw(...take(4));break
   case 5:pass.drawIndexed(...take(5));break
   case 6:case 7:{
    const [id,start,count,stride]=take(4)
    const {gpu,source,gpuWritten}=get(id,'buffer'),size=op===6?16:20
    if(count<1||count>65536||start<0||start%4||count>1&&(stride<size||stride%4)||start+(count-1)*stride+size>source.byteLength)throw Error('indirect range')
    for(let i=0;i<count;i++){
     const offset=start+i*stride
     if(!indirectFirstInstance&&(gpuWritten||source.getUint32(offset+size-4,true)))throw Error('indirect-first-instance unavailable')
     if(op===6)pass.drawIndirect(gpu,offset)
     else pass.drawIndexedIndirect(gpu,offset)
    }
    break
   }
   case 8:pass.setScissorRect(...take(4));break
   case 9:take(6);pass.setViewport(...floats.subarray(pos-6,pos));break
   default:throw Error('unsupported GPU command '+op)
  }
 }
}

async function checkCompute(d){
 const U=GPUBufferUsage
 const store=d.createBuffer({size:4,usage:U.STORAGE|U.COPY_SRC})
 const verify=d.createBuffer({size:4,usage:U.MAP_READ|U.COPY_DST})
 try{
  const module=d.createShaderModule({code:'@group(0) @binding(0) var<storage,read_write> result:array<u32>; @compute @workgroup_size(1) fn main(){result[0]=26u*4u;}'})
  const pipeline=await d.createComputePipelineAsync({layout:'auto',compute:{module,entryPoint:'main'}})
  const bind=d.createBindGroup({layout:pipeline.getBindGroupLayout(0),entries:[{binding:0,resource:{buffer:store}}]})
  const encoder=d.createCommandEncoder()
  const pass=encoder.beginComputePass()
  pass.setPipeline(pipeline);pass.setBindGroup(0,bind);pass.dispatchWorkgroups(1);pass.end()
  encoder.copyBufferToBuffer(store,0,verify,0,4)
  d.queue.submit([encoder.finish()])
  await verify.mapAsync(GPUMapMode.READ)
  const ok=new Uint32Array(verify.getMappedRange())[0]===104
  verify.unmap();return ok
 }finally{store.destroy();verify.destroy()}
}

const formats={37:'rgba8unorm',43:'rgba8unorm-srgb',44:'bgra8unorm',50:'bgra8unorm-srgb',126:'depth32float',129:'depth24plus-stencil8'}
function lookup(table,key){
 if(!Object.hasOwn(table,key))throw Error('unsupported GPU format or state '+key)
 return table[key]
}
const attrTypes={13:'uint8',14:'sint8',16:'unorm8x2',17:'snorm8x2',20:'uint8x2',21:'sint8x2',37:'unorm8x4',38:'snorm8x4',41:'uint8x4',42:'sint8x4',74:'uint16',75:'sint16',77:'unorm16x2',78:'snorm16x2',81:'uint16x2',82:'sint16x2',83:'float16x2',95:'uint16x4',96:'sint16x4',97:'float16x4',98:'uint32',99:'sint32',100:'float32',101:'uint32x2',102:'sint32x2',103:'float32x2',104:'uint32x3',105:'sint32x3',106:'float32x3',107:'uint32x4',108:'sint32x4',109:'float32x4'}
const factors=['zero','one','src','one-minus-src','dst','one-minus-dst','src-alpha','one-minus-src-alpha','dst-alpha','one-minus-dst-alpha','constant','one-minus-constant','constant','one-minus-constant','src-alpha-saturated']
function blend(op,a,b){
 return {operation:lookup(['add','subtract','reverse-subtract','min','max'],op),srcFactor:lookup(factors,a),dstFactor:lookup(factors,b)}
}
export function graphicsDescriptor(words,get){
 const [,vs,fs,format,topology,cull,front,slots,count,writeMask,enable,co,cs,cd,ao,as,ad,push]=words
 if(slots<0||slots>8||count<0||count>16||words.length!==18+slots*3+count*4)throw Error('vertex layout')
 const buffers=[]
 let pos=18
 for(let i=0;i<slots;i++){
  const stride=words[pos++],step=words[pos++],divisor=words[pos++]
  if(divisor<1||divisor>256)throw Error('divisor')
  buffers.push(stride?{arrayStride:stride,stepMode:lookup(['vertex','instance'],step),attributes:[]}:null)
 }
 for(let i=0;i<count;i++){
  const slot=words[pos++],shaderLocation=words[pos++],format=lookup(attrTypes,words[pos++]),offset=words[pos++]
  buffers[slot].attributes.push({shaderLocation,format,offset})
 }
 const target={format:lookup(formats,format),writeMask}
 if(enable)target.blend={color:blend(co,cs,cd),alpha:blend(ao,as,ad)}
 if(push>128)throw Error('push constant range')
 const primitive={topology:lookup(['point-list','line-list','line-strip','triangle-list','triangle-strip'],topology),
  frontFace:lookup(['ccw','cw'],front),cullMode:lookup(['none','front','back'],cull)}
 if(topology===2||topology===4)primitive.stripIndexFormat='uint32'
 // Each module must have exactly one entry point of the requested stage.
 return {layout:'auto',vertex:{module:get(vs,'shader'),buffers},
  fragment:{module:get(fs,'shader'),targets:[target]},primitive}
}
function blit(d,enc,src,dst,coords){
 const [x,y,x2,y2,a,b,a2,b2,filter]=coords
 const left=Math.min(a,a2),top=Math.min(b,b2),width=Math.abs(a2-a),height=Math.abs(b2-b)
 if(left<0||top<0||left+width>dst.width||top+height>dst.height||!width||!height)throw Error('blit bounds')
 const f=v=>String(Math.fround(v))+'f'
 const code=`
 @group(0) @binding(0) var tex:texture_2d<f32>;
 @group(0) @binding(1) var samp:sampler;
 @vertex fn vs(@builtin(vertex_index) id:u32)->@builtin(position) vec4f{
  let pos=array<vec2f,3>(vec2f(-1,-1),vec2f(3,-1),vec2f(-1,3));
  return vec4f(pos[id],0.0,1.0);
 }
 @fragment fn fs(@builtin(position) pos:vec4f)->@location(0) vec4f {
  let t=(pos.xy-vec2f(${f(a)},${f(b)}))/vec2f(${f(a2-a)},${f(b2-b)});
  let px=vec2f(${f(x)},${f(y)})+t*vec2f(${f(x2-x)},${f(y2-y)});
  return textureSample(tex,samp,px/vec2f(textureDimensions(tex)));
 }`
 const module=d.createShaderModule({code})
 const pipeline=d.createRenderPipeline({layout:'auto',vertex:{module,entryPoint:'vs'},fragment:{module,entryPoint:'fs',targets:[{format:dst.format}]}})
 const mode=filter?'linear':'nearest'
 const group=d.createBindGroup({layout:pipeline.getBindGroupLayout(0),entries:[
  {binding:0,resource:src.createView()},{binding:1,resource:d.createSampler({minFilter:mode,magFilter:mode})}
 ]})
 const pass=enc.beginRenderPass({colorAttachments:[{view:dst.createView(),loadOp:'load',storeOp:'store'}]})
 pass.setViewport(left,top,width,height,0,1);pass.setPipeline(pipeline);pass.setBindGroup(0,group);pass.draw(3);pass.end()
}

const layouts=new WeakMap()
export function expandInstances(source,offset,stride,divisor){
 const n=Math.floor((source.byteLength-offset)/stride)
 if(offset<0||stride<1||divisor<1||divisor>256||n<1||n*stride*divisor>67108864)throw Error('instance range')
 const data=new Uint8Array(source.buffer,source.byteOffset+offset,n*stride)
 const result=new Uint8Array(n*stride*divisor)
 for(let i=0;i<n;i++){
  const row=data.subarray(i*stride,(i+1)*stride)
  for(let j=0;j<divisor;j++)result.set(row,(i*divisor+j)*stride)
 }
 return result
}
export async function execute(d,words,get,legacyTarget,results){
 let encoder=d.createCommandEncoder()
 const temporary=[],queries=[]
 const float=new Float32Array(words.buffer,words.byteOffset,words.length)
 const image=id=>get(id,'image'),buf=id=>get(id,'buffer')
 const slots=new Map()
 function vertex(slot,id,start){
  const layout=layouts.get(pipe),b=buf(id)
  if(!layout||slot>=layout[7])return
  const stride=layout[18+slot*3],divisor=layout[20+slot*3]
  if(!stride)return
  if(divisor===1){pass.setVertexBuffer(slot,b.gpu,start);return}
  if(b.gpuWritten)throw Error('GPU-modified instance data')
  const data=expandInstances(b.source,start,stride,divisor)
  const expanded=scratch(data.byteLength,GPUBufferUsage.VERTEX|GPUBufferUsage.COPY_DST)
  d.queue.writeBuffer(expanded,0,data);pass.setVertexBuffer(slot,expanded,0)
 }
 let pass=null,pipe=null,color=null,pos=0
 const take=n=>{
  if(n<0||pos+n>words.length)throw Error('incomplete command')
  const start=pos;pos+=n;return words.subarray(start,pos)
 }
 function closePass(){if(pass){pass.end();pass=null;pipe=null}}
 function start(id,load,store,rgba){
  if(pass)throw Error('nested pass')
  color={view:image(id).createView(),loadOp:load===0?'load':'clear',storeOp:store===0?'store':'discard',clearValue:Array.from(rgba)}
  pass=encoder.beginRenderPass({colorAttachments:[color]})
 }
 function scratch(size,usage){
  const value=d.createBuffer({size,usage});temporary.push(value);return value
 }
 function immediate(bytes){
  const b=scratch(bytes.byteLength,GPUBufferUsage.COPY_SRC|GPUBufferUsage.COPY_DST|GPUBufferUsage.UNIFORM)
  d.queue.writeBuffer(b,0,bytes);return b
 }
 let groupZero=[],multiIndex=0
 function drawInfo(base,first,index){
  const gpu=immediate(new Int32Array([base,first,index,0]))
  pass.setBindGroup(0,d.createBindGroup({layout:pipe.getBindGroupLayout(0),entries:[
   ...groupZero,{binding:999,resource:{buffer:gpu}}
  ]}))
 }
 function parameterDraw(op,args){
  if(op===4||op===5){
   drawInfo(op===4?args[3]:args[4],op===4?args[4]:args[5],multiIndex)
   multiIndex=0
   recordPass(pass,args,get,d.features.has('indirect-first-instance'))
   return
  }
  const [,id,at,count,stride]=args,b=buf(id),size=op===6?16:20
  if(b.gpuWritten||count<1||count>65536||at<0||at%4||count>1&&(stride<size||stride%4)||at+(count-1)*stride+size>b.source.byteLength)throw Error('unsupported indirect draw range')
  for(let i=0;i<count;i++){
   const offset=at+i*stride
   const base=b.source.getInt32(offset+(op===6?8:12),true)
   const first=b.source.getUint32(offset+size-4,true)
   drawInfo(base,first,i)
   recordPass(pass,Int32Array.of(op,id,offset,1,size),get,d.features.has('indirect-first-instance'))
  }
 }

 function dirty(id){buf(id).gpuWritten=true}
 try{
  while(pos<words.length){
   const op=take(1)[0]
   if(op>=1&&op<=9){
    if(!pass&&legacyTarget)start(legacyTarget,1,0,[.05,.09,.16,1])
    if(!pass)throw Error('draw outside pass')
    const begin=pos-1
    take([0,1,2,3,4,5,4,4,4,6][op])
    if(op===1)pipe=get(words[begin+1],'pipeline')
    if(op>=4&&op<=7&&drawPipelines.has(pipe))parameterDraw(op,words.subarray(begin,pos))
    else recordPass(pass,words.subarray(begin,pos),get,d.features.has('indirect-first-instance'))
    if(op===1)for(const [slot,[id,start]] of slots)vertex(slot,id,start)
    continue
   }
   if(op>=10&&op<20&&pass)throw Error('transfer inside pass')
   switch(op){
    case 10:{
     const [src,dst,from,to,size]=take(5)
     encoder.copyBufferToBuffer(buf(src).gpu,from,buf(dst).gpu,to,size);dirty(dst);break
    }
    case 11:case 12:{
     const [b,id,start,pitch,x,y,width,height]=take(8)
     // One row at a time for Vulkan layouts with no WebGPU row padding.
     const step=pitch%256===0?height:1
     for(let r=0;r<height;r+=step){
      const buffer={buffer:buf(b).gpu,offset:start+r*pitch},texture={texture:image(id),origin:[x,y+r,0]}
      if(step>1)buffer.bytesPerRow=pitch
      if(op===11)encoder.copyBufferToTexture(buffer,texture,[width,step,1])
      else encoder.copyTextureToBuffer(texture,buffer,[width,step,1])
     }
     if(op===12)dirty(b);break
    }
    case 13:{
     const [src,dst,x,y,a,b,w,h]=take(8)
     encoder.copyTextureToTexture({texture:image(src),origin:[x,y,0]},{texture:image(dst),origin:[a,b,0]},[w,h,1]);break
    }
    case 14:{const [src,dst]=take(2);blit(d,encoder,image(src),image(dst),take(9));break}
    case 15:{
     const id=take(1)[0];take(4);start(id,1,0,float.subarray(pos-4,pos));closePass();break
    }
    case 16:{
     const [id,,stencil,mask]=take(4),tex=image(id)
     const depthStencilAttachment={view:tex.createView(),depthClearValue:float[pos-3],depthLoadOp:mask&2?'clear':'load',depthStoreOp:'store'}
     if(tex.format==='depth24plus-stencil8')Object.assign(depthStencilAttachment,{stencilLoadOp:mask&4?'clear':'load',stencilStoreOp:'store',stencilClearValue:stencil})
     encoder.beginRenderPass({colorAttachments:[],depthStencilAttachment}).end();break
    }
    case 17:
     // Conservative synchronization for the single graphics queue, including memory hazards.
     d.queue.submit([encoder.finish()])
     await d.queue.onSubmittedWorkDone()
     encoder=d.createCommandEncoder()
     break
    case 18:{
     const [b,offset,value]=take(3)
     encoder.copyBufferToBuffer(immediate(new Int32Array([value])),0,buf(b).gpu,offset,4);dirty(b);break
    }
    case 19:{
     const [pool,index]=take(2)
     const set=d.createQuerySet({type:'timestamp',count:1})
     temporary.push(set)
     encoder.beginComputePass({timestampWrites:{querySet:set,beginningOfPassWriteIndex:0}}).end()
     const resolve=scratch(8,GPUBufferUsage.QUERY_RESOLVE|GPUBufferUsage.COPY_SRC)
     const output=scratch(8,GPUBufferUsage.COPY_DST|GPUBufferUsage.MAP_READ)
     encoder.resolveQuerySet(set,0,1,resolve,0);encoder.copyBufferToBuffer(resolve,0,output,0,8)
     queries.push([pool+':'+index,output]);break
    }
    case 20:{
     const [group,n]=take(2),entries=[]
     if(!pipe||n<0||n>1024)throw Error('descriptor binding')
     for(let i=0;i<n;i++){
      const [binding,type,id,offset,size]=take(5)
      const resource=type===0?get(id,'sampler'):type===2?image(id).createView():{buffer:buf(id).gpu,offset,size}
      entries.push({binding,resource})
     }
     if(group===0&&drawPipelines.has(pipe)){groupZero=entries;break}
     pass.setBindGroup(group,d.createBindGroup({layout:pipe.getBindGroupLayout(group),entries}));break
    }
    case 21:{
     const data=take(take(1)[0])
     pass.setBindGroup(3,d.createBindGroup({layout:pipe.getBindGroupLayout(3),entries:[{binding:0,resource:{buffer:immediate(data)}}]}));break
    }
    case 22:{
     const [id,load,store]=take(3);take(4);start(id,load,store,float.subarray(pos-4,pos));break
    }
    case 23:{
     if(!pass||color.storeOp!=='store')throw Error('cannot preserve subpass')
     closePass();color.loadOp='load';pass=encoder.beginRenderPass({colorAttachments:[color]});break
    }
    case 26:multiIndex=take(1)[0];break
    case 25:{
     const [slot,id,start]=take(3)
     slots.set(slot,[id,start])
     if(pipe)vertex(slot,id,start)
     break
    }
    case 24:if(!pass)throw Error('missing pass');closePass();break
    default:throw Error('unknown command '+op)
   }
  }
  closePass()
  d.queue.submit([encoder.finish()])
  await d.queue.onSubmittedWorkDone()
  for(const [key,b] of queries){
   await b.mapAsync(GPUMapMode.READ)
   results.set(key,new Int32Array(b.getMappedRange()).slice());b.unmap()
  }
 }finally{for(const x of temporary)x.destroy()}
}

export function backend(canvas,report){
 let device,context,staging,lost=false
 const objects=new Map(),results=new Map()
 function get(id,kind){
  const r=objects.get(id)
  if(!r||r.kind!==kind)throw Error('invalid '+kind)
  return r.value
 }
 function put(id,kind,value){
  if(objects.has(id))throw Error('duplicate resource')
  objects.set(id,{kind,value});return 1
 }
 function free(id){
  const r=objects.get(id)
  if(!r)return
  if(r.kind==='buffer')r.value.gpu.destroy()
  if(r.kind==='image')r.value.destroy()
  if(r.kind==='surface'){context?.unconfigure();context=null;staging=null}
  objects.delete(id)
 }
 function close(){
  for(const id of objects.keys())free(id)
  results.clear();const d=device;device=null;d?.destroy()
 }
 async function run(op,args,bytes,length){
  const [id,w,h]=args
  switch(op){
   case 'compute':return await checkCompute(device)?1:0
   case 'surface':{
    if(context||w!==canvas.width||h!==canvas.height)throw Error('surface size')
    staging=document.createElement('canvas')
    staging.width=w;staging.height=h
    context=staging.getContext('webgpu')
    if(!context)throw Error('GPUCanvasContext unavailable')
    context.configure({device,format:'rgba8unorm',alphaMode:'opaque',usage:GPUTextureUsage.COPY_DST|GPUTextureUsage.RENDER_ATTACHMENT})
    return put(id,op,canvas)
   }
   case 'image':return put(id,op,device.createTexture({size:[w,h],format:'rgba8unorm',usage:GPUTextureUsage.RENDER_ATTACHMENT|GPUTextureUsage.COPY_SRC|GPUTextureUsage.COPY_DST|GPUTextureUsage.TEXTURE_BINDING}))
   case 'indirectFirst':return Number(device.features.has('indirect-first-instance'))
   case 'timestamps':return Number(device.features.has('timestamp-query'))
   case 'queryLow':case 'queryHigh':return results.get(id+':'+w)[op==='queryHigh'?1:0]
   case 'sampler':{
    const modes=['repeat','mirror-repeat','clamp-to-edge'],filters=['nearest','linear']
    const desc={maxAnisotropy:args[7],addressModeU:lookup(modes,w),addressModeV:lookup(modes,h),minFilter:lookup(filters,args[3]),magFilter:lookup(filters,args[4]),mipmapFilter:lookup(filters,args[5]),lodMaxClamp:new Float32Array(args.buffer,args.byteOffset,7)[6]}
    return put(id,op,device.createSampler(desc))
   }
   case 'texture':{
    const usage=args[4],U=GPUTextureUsage
    const flags=(usage&1?U.COPY_SRC:0)|(usage&2?U.COPY_DST:0)|(usage&132?U.TEXTURE_BINDING:0)|(usage&48?U.RENDER_ATTACHMENT:0)
    return put(id,'image',device.createTexture({size:[w,h],format:lookup(formats,args[3]),usage:flags}))
   }
   case 'graphics':{
    const pipeline=await device.createRenderPipelineAsync(graphicsDescriptor(args,get))
    layouts.set(pipeline,args.slice())
    if(drawShaders.has(get(args[1],'shader')))drawPipelines.add(pipeline)
    return put(id,'pipeline',pipeline)
   }
   case 'shader':{
    const code=spirvToWGSL(new Uint8Array(bytes.slice(-length))).replace(/var<(?:push_constant|immediate)>/g,'@group(3) @binding(0) var<uniform>')
    const shader=device.createShaderModule({code})
    const error=(await shader.getCompilationInfo()).messages.find(m=>m.type==='error')
    if(error)throw Error(error.message)
    if(code.includes('var<uniform> kazuDrawInfo:'))drawShaders.add(shader)
    return put(id,op,shader)
   }
   case 'pipeline':{
    const module=get(w,'shader')
    const pipeline=await device.createRenderPipelineAsync({
     layout:'auto',vertex:{module,entryPoint:'vs',buffers:[{arrayStride:16,attributes:[
      {format:'float32x3',offset:0,shaderLocation:0},{format:'unorm8x4',offset:12,shaderLocation:1}
     ]}]},
     fragment:{module,entryPoint:'fs',targets:[{format:'rgba8unorm'}]},
     primitive:{topology:'triangle-list'}
    })
    return put(id,op,pipeline)
   }
   case 'write':{
    const {gpu,source}=get(id,'buffer')
    if(length!==source.byteLength)throw Error('buffer length')
    const data=new Uint8Array(source.buffer)
    data.set(bytes.slice(-length))
    device.queue.writeBuffer(gpu,0,data)
    return 1
   }
   case 'buffer':{
    const data=new Uint8Array(Math.ceil(length/4)*4)
    data.set(bytes.slice(-length))
    const gpu=device.createBuffer({size:data.byteLength,usage:GPUBufferUsage.VERTEX|GPUBufferUsage.INDEX|GPUBufferUsage.COPY_DST|GPUBufferUsage.COPY_SRC|GPUBufferUsage.UNIFORM|GPUBufferUsage.STORAGE|GPUBufferUsage.INDIRECT})
    device.queue.writeBuffer(gpu,0,data)
    return put(id,op,{gpu,source:new DataView(data.buffer,0,length)})
   }
   case 'submit':await execute(device,args,get,length,results);return 1
   case 'read':{
    const texture=get(id,'image'),encoder=device.createCommandEncoder()
    const pitch=Math.ceil(texture.width*4/256)*256
    const buffer=device.createBuffer({size:pitch,usage:GPUBufferUsage.COPY_DST|GPUBufferUsage.MAP_READ})
    try{
     encoder.copyTextureToBuffer({texture,origin:[0,Math.floor(texture.height/2),0]},{buffer,bytesPerRow:pitch},[texture.width,1,1])
     device.queue.submit([encoder.finish()])
     await buffer.mapAsync(GPUMapMode.READ)
     const row=new Uint8Array(buffer.getMappedRange())
     let hits=0
     for(let i=1;i<texture.width*4;i+=4)if(row[i]>100)hits++
     buffer.unmap()
     return hits
    }finally{buffer.destroy()}
   }
   case 'present':{
    const texture=get(id,'image'),encoder=device.createCommandEncoder()
    if(canvas.width!==texture.width||canvas.height!==texture.height)throw Error('surface changed')
    encoder.copyTextureToTexture({texture},{texture:context.getCurrentTexture()},[texture.width,texture.height,1])
    device.queue.submit([encoder.finish()])
    // Snapshot before yielding, since browser presentation invalidates the current texture.
    const output=canvas.getContext('2d')
    if(!output)throw Error('surface busy')
    output.drawImage(staging,0,0)
    return 1
   }
   case 'idle':await device.queue.onSubmittedWorkDone();return 1
   default:throw Error('unknown driver operation')
  }
 }
 return async function dispatch(op,args,bytes,length){
  try{
   if(op==='open'){
    const gpu=navigator.gpu,adapter=await gpu?.requestAdapter()
    if(!adapter)throw Error('WebGPU が利用できません')
    await init()
    const d=await adapter.requestDevice({requiredFeatures:['indirect-first-instance','timestamp-query'].filter(f=>adapter.features.has(f))})
    device=d;lost=false
    d.lost.then(()=>{if(device===d)lost=true})
    return 1
   }
   if(op==='close'){close();return 1}
   if(op==='free'){free(args[0]);return 1}
   if(!device||lost)throw Error('WebGPU device lost')
   if(op==='ready')return 1
   const d=device
   d.pushErrorScope('out-of-memory');d.pushErrorScope('validation')
   try{return await run(op,args,bytes,length)}
   finally{
    const invalid=await d.popErrorScope(),memory=await d.popErrorScope()
    if(invalid||memory||lost)throw Error(invalid?.message||memory?.message||'device lost')
   }
  }catch(e){
   if(op==='open')close()
   report(op+' · '+String(e.message||e).slice(0,130));return -1
  }
 }
}
