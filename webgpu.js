// WebGPU backend for managed Vulkan commands. One logical SDL surface per session.
import init,{parseSpirv,validate,writeWgsl} from './naga.js'

export function spirvToWGSL(bytes){
 const ir=parseSpirv(bytes)
 try{
  const info=validate(ir)
  try{return writeWgsl(ir,info)}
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
    const {gpu,source}=get(id,'buffer'),size=op===6?16:20
    if(count<1||count>65536||start<0||start%4||count>1&&(stride<size||stride%4)||start+(count-1)*stride+size>source.byteLength)throw Error('indirect range')
    for(let i=0;i<count;i++){
     const offset=start+i*stride
     if(!indirectFirstInstance&&source.getUint32(offset+size-4,true))throw Error('indirect-first-instance unavailable')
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

export function backend(canvas,report){
 let device,context,staging,lost=false
 const objects=new Map()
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
  const d=device;device=null;d?.destroy()
 }
 async function run(op,args,bytes,length){
  const [id,w,h]=args
  switch(op){
   case 'surface':{
    if(context||w!==canvas.width||h!==canvas.height)throw Error('surface size')
    staging=document.createElement('canvas')
    staging.width=w;staging.height=h
    context=staging.getContext('webgpu')
    if(!context)throw Error('GPUCanvasContext unavailable')
    context.configure({device,format:'rgba8unorm',alphaMode:'opaque',usage:GPUTextureUsage.COPY_DST|GPUTextureUsage.RENDER_ATTACHMENT})
    return put(id,op,canvas)
   }
   case 'image':return put(id,op,device.createTexture({size:[w,h],format:'rgba8unorm',usage:GPUTextureUsage.RENDER_ATTACHMENT|GPUTextureUsage.COPY_SRC}))
   case 'shader':{
    const code=spirvToWGSL(new Uint8Array(bytes.slice(-length)))
    const shader=device.createShaderModule({code})
    const error=(await shader.getCompilationInfo()).messages.find(m=>m.type==='error')
    if(error)throw Error(error.message)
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
    const gpu=device.createBuffer({size:data.byteLength,usage:GPUBufferUsage.VERTEX|GPUBufferUsage.INDEX|GPUBufferUsage.COPY_DST|GPUBufferUsage.INDIRECT})
    device.queue.writeBuffer(gpu,0,data)
    return put(id,op,{gpu,source:new DataView(data.buffer,0,length)})
   }
   case 'submit':{
    const target=get(length,'image'),encoder=device.createCommandEncoder()
    const pass=encoder.beginRenderPass({colorAttachments:[{view:target.createView(),loadOp:'clear',clearValue:[.05,.09,.16,1],storeOp:'store'}]})
    recordPass(pass,args,get,device.features.has('indirect-first-instance'))
    pass.end();device.queue.submit([encoder.finish()])
    await device.queue.onSubmittedWorkDone()
    return 1
   }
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
    const d=await adapter.requestDevice({requiredFeatures:adapter.features.has('indirect-first-instance')?['indirect-first-instance']:[]})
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
