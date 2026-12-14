// Generate typed managed Vulkan structures. Input contains API signatures, not game code.
const fs=require('node:fs'),path=require('node:path')
const schema=require('./vk-structs.json')
const dir=process.argv[2]||'generated-vk'
fs.mkdirSync(dir,{recursive:true})
function save(k,s){
 if(!/^Vk[A-Za-z0-9]+$/.test(k))throw Error(k)
 fs.writeFileSync(path.join(dir,k+'.java'),`package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import java.util.stream.*;
import org.lwjgl.system.*;
${s}
`)
}
function parse(str){
 const [,name,args,result]=str.match(/^([\w$]+)\(([^)]*)\)(.+)$/)
 const type=t=>({I:'int',F:'float',J:'long',V:'void',Z:'boolean'})[t]||t.slice(1,-1).replace('$','.')
 return {name,params:(args.match(/L[^;]+;|[IFJZ]/g)||[]).map(type),ret:type(result)}
}
const parents={VkSubpassEndInfoKHR:'VkSubpassEndInfo',VkCalibratedTimestampInfoEXT:'VkCalibratedTimestampInfoKHR',VkVertexInputBindingDivisorDescriptionEXT:'VkVertexInputBindingDivisorDescription'}
save('VkSubpassEndInfo','public class VkSubpassEndInfo extends ManagedVk {}')

save('VkVertexInputBindingDivisorDescription','public class VkVertexInputBindingDivisorDescription extends ManagedVk {public interface Buffer {VkVertexInputBindingDivisorDescriptionEXT.Buffer values();}}')
save('VkDebugUtilsMessengerCallbackEXTI','@FunctionalInterface public interface VkDebugUtilsMessengerCallbackEXTI {int invoke(int severity,int type,long data,long user);}')
for(const [k,spec] of Object.entries(schema)){
 const fields=new Map(),instance=[],buffer=[]
 let hasBuffer=spec.buffer.length>0
 const field=(name,type,value='')=>fields.set(name,[type,value])
 const parent=parents[k]||'ManagedVk'
 if(k==='VkPhysicalDeviceFeatures2')instance.push('public VkPhysicalDeviceFeatures2(){features.viewOf(this,FEATURES);}','public static final int FEATURES=16,STYPE=0,PNEXT=8;')
 if(k==='VkPhysicalDeviceProperties2')instance.push('public static final int STYPE=0,PNEXT=8;')
 if(k==='VkClearColorValue')field('values','float[]','new float[4]')
 const calibration=k==='VkCalibratedTimestampInfoEXT'
 const baseBuffer=calibration?'VkCalibratedTimestampInfoKHR.Buffer':null
 if(k==='VkCalibratedTimestampInfoKHR')hasBuffer=true
 for(const [isBuf,defs] of [[false,spec.methods],[true,spec.buffer]]){
  for(const str of defs){
   let {name,params,ret}=parse(str)
   const type=isBuf?'Buffer':k
   const at=isBuf?'get(position()).':'this.'
   const args=params.map((t,i)=>t+' a'+i).join(', ')
   let code,stat=false
   if(name==='calloc'){
    stat=true
    if(ret.endsWith('.Buffer'))hasBuffer=true
    code=params[0]==='MemoryStack'?'return new '+k+'().bind(a0);':ret.endsWith('.Buffer')?'return new Buffer(a0);':'return new '+k+'();'
   }else if(isBuf&&['get','put','position','limit','flip','capacity','remaining','stream','iterator','close','free'].includes(name)){
    if(name==='stream')ret='Stream<'+k+'>'
    if(name==='iterator')ret='Iterator<'+k+'>'
    if(name==='get')ret=calibration?'VkCalibratedTimestampInfoKHR':k
    if(name==='put')params[0]=k
    if(ret==='CustomBuffer'||ret==='StructBuffer')ret='Buffer'
    let decl=params.map((t,i)=>t+' a'+i).join(', ')
    code='super.'+name+'('+params.map((_,i)=>'a'+i).join(', ')+');'
    if(ret==='Buffer')code+='return this;'
    else if(ret!=='void')code='return '+code
    buffer.push('public '+ret+' '+name+'('+decl+'){'+code+'}')
    continue
   }else if(name==='sType$Default'){
    if(!spec.type)throw Error(k)
    code=at+'init('+spec.type+');return this;'
   }else if(name==='address'||name==='free')code=(name==='free'?'':'return ')+'super.'+name+'();'
   else if(name==='nsType'||name==='npNext'){
    stat=true
    let get=name==='nsType'?'Int':'Address',put=name==='nsType'?'Int':'Long',loc=name==='nsType'?'a0':'a0+8'
    code=params.length===1?'return MemoryUtil.memGet'+get+'('+loc+');':'MemoryUtil.memPut'+put+'('+loc+',a1);'
   }else if(name==='pNext')code=params.length?'chain(a0);return this;':'return MemoryUtil.memGetAddress(address()+8);'
   else if(name==='create'){
    stat=true;code='return EXTDebugUtils.message(a0);'
   }else if(name==='set'){
    const names=k==='VkExtent3D'?['width','height','depth']:['x','y','z']
    names.forEach(n=>field(n,'int'))
    code=names.map((n,i)=>'this.'+n+'=a'+i+';').join('')+'return this;'
   }else if(name==='float32')code='values[a0]=a1;return this;'
   else if(name==='memoryHeaps'||name==='memoryTypes'){
    field(name,ret,'new '+ret+'()')
    code='Objects.checkIndex(a0,1);return '+name+';'
   }else if(name==='vertexBindingDivisorCount')code='return pVertexBindingDivisors==null?0:pVertexBindingDivisors.remaining();'
   else if(params.length===0){
    field(name,ret,ret.startsWith('Vk')?'new '+ret+'()':ret==='String'?'""':ret==='ByteBuffer'?'ByteBuffer.allocate(8)':'')
    code='return '+at+name+';'
   }else if(params.length===1&&ret===k+(isBuf?'.Buffer':'')){
    if(params[0]==='VkVertexInputBindingDivisorDescription.Buffer'){field(name,'VkVertexInputBindingDivisorDescriptionEXT.Buffer');code=at+name+'=a0.values();return this;'}else {field(name,params[0]);code=at+name+'=a0;return this;'}
   }else throw Error(str)
   ;(isBuf?buffer:instance).push('public '+(stat?'static ':'')+ret+' '+name+'('+args+'){'+code+'}')
  }
 }
 const lines=['public class '+k+' extends '+parent+' {']
 for(const [n,[type,v]] of fields)lines.push('    '+type+' '+n+(v?'='+v:'')+';')
 for(const method of instance)lines.push('    '+method)
 if(hasBuffer){
  const base=baseBuffer||'StructBuffer<'+k+',Buffer>'
  lines.push('    public static class Buffer extends '+base+(k==='VkVertexInputBindingDivisorDescriptionEXT'?' implements VkVertexInputBindingDivisorDescription.Buffer':'')+' {')
  if(k==='VkVertexInputBindingDivisorDescriptionEXT')lines.push('        public Buffer values(){return this;}')
  if(calibration)lines.push('        Buffer(int n){super(n,'+k+'::new);}')
  else{
   if(k==='VkCalibratedTimestampInfoKHR')lines.push('        Buffer(int n,java.util.function.Supplier<'+k+'> f){super(n,f);}')
   lines.push('        Buffer(int n){super(n,'+k+'::new);}',
    '        protected Buffer self(){return this;}',
    '        protected '+k+' copy('+k+' src){',
    '            '+k+' dst=new '+k+'();dst.structureType=src.structureType;dst.next=src.next;',
    ...Array.from(fields.keys(),n=>'            dst.'+n+'=src.'+n+';'),
    '            return dst;',
    '        }',
    '        public Buffer slice(int start,int n){Objects.checkFromIndexSize(start,n,limit());Buffer b=new Buffer(n);for(int i=0;i<n;i++)b.put(get(start+i));b.flip();return b;}')
  }
  for(const method of buffer)lines.push('        '+method)
  lines.push('    }')
 }
 lines.push('}')
 save(k,lines.join('\n'))
}


// The client's feature negotiation uses reflection and offset-based feature reads.
// These compact layouts are private to this JVM. Unsupported bits remain zero.
for(const [suffix,type,fields] of [
 ['Features',0,{multiDrawIndirect:36,drawIndirectFirstInstance:40,samplerAnisotropy:76,fillModeNonSolid:52}],
 ['Vulkan11Features',49,{shaderDrawParameters:16}],
 ['Vulkan12Features',51,{timelineSemaphore:16,hostQueryReset:20}],
 ['Synchronization2Features',1000314007,{synchronization2:16}],
 ['VertexAttributeDivisorFeaturesEXT',1000190002,{vertexAttributeInstanceRateDivisor:16}],
 ['PortabilitySubsetFeaturesKHR',1000163000,{triangleFans:16}],
 ['MultiDrawFeaturesEXT',1000392000,{multiDraw:16}]
]){
 const k='VkPhysicalDevice'+suffix
 const body=['public class '+k+' extends ManagedVk {','    public static final int STYPE=0,PNEXT=8;',
  '    public static '+k+' calloc(MemoryStack stack){return new '+k+'().bind(stack);}',
  '    public '+k+' sType$Default(){init('+type+');return this;}']
 for(const [name,offset] of Object.entries(fields)){
  body.push('    public static final int '+name.toUpperCase()+'='+offset+';',
   '    public boolean '+name+'(){return MemoryUtil.memGetInt(address()+'+offset+')!=0;}')
 }
 save(k,body.join('\n')+'\n}')
}
