import assert from 'node:assert/strict'
import {readFileSync} from 'node:fs'
import {initSync} from './naga.js'
import {spirvToWGSL,recordPass,backend} from './webgpu.js'
const file=name=>readFileSync(new URL(name,import.meta.url))
initSync({module:file('naga_bg.wasm')})
const spv=Buffer.from(file('ProbeShader.java').toString().match(/decode\("([A-Za-z0-9+/=]+)"/)[1],'base64')
const wgsl=spirvToWGSL(spv)
assert.match(wgsl,/@vertex\s+fn vs\(/)
assert.match(wgsl,/var<uniform> kazuDrawInfo/)
for(const key of ['x','y','z'])assert.ok(wgsl.includes('kazuDrawInfo.'+key))
assert.doesNotMatch(wgsl,/@location\(2[789]\)/)
assert.match(wgsl,/@fragment\s+fn fs\(/)
assert.throws(()=>spirvToWGSL(spv.subarray(0,12)))
const calls=[]
const pass=new Proxy({},{get:(_,op)=>(...params)=>calls.push([op,...params])})
const source=new DataView(new ArrayBuffer(40))
const get=(id,kind)=>{assert.equal(id,kind==='pipeline'?1:2);return kind==='pipeline'?'P':{gpu:'B',source}}
const replay=(words,feature=false)=>recordPass(pass,new Int32Array(words),get,feature)
const viewport=new Int32Array(new Float32Array([0,0,768,100,0,1]).buffer)
replay([1,1,2,2,0,3,2,4,1,8,0,0,768,100,9,...viewport,4,3,1,0,0,5,6,1,0,-1,2,6,2,0,2,16,7,2,0,2,20])
assert.deepEqual(calls,[
 ['setPipeline','P'],['setVertexBuffer',0,'B',0],['setIndexBuffer','B','uint32',4],
 ['setScissorRect',0,0,768,100],['setViewport',0,0,768,100,0,1],
 ['draw',3,1,0,0],['drawIndexed',6,1,0,-1,2],
 ['drawIndirect','B',0],['drawIndirect','B',16],
 ['drawIndexedIndirect','B',0],['drawIndexedIndirect','B',20]
])
for(const words of [[0],[1],[3,2,0],[5,1,2],[7,2,4,2,20],[6,2,-4,1,16],[7,2,0,3,4]])assert.throws(()=>replay(words))
source.setUint32(16,2,true)
assert.throws(()=>replay([7,2,0,1,20]),/indirect-first-instance/)
replay([7,2,0,1,20],true)
const errors=[],dispatch=backend(null,e=>errors.push(e))
assert.equal(await dispatch('ready',[]),-1)
assert.equal(errors.length,1)
console.log('PASS SPIR-V conversion, malformed shader, GPU state and draw sequence, range checks, missing device')

// Command sequences without a browser. The end-to-end test uses the live WebGPU queue.
const {execute,graphicsDescriptor}=await import('./webgpu.js')
const trace=[],target={createView:()=>({}),format:'rgba8unorm'},objects={1:target,2:{gpu:'A'},3:{gpu:'B'},4:'pipeline'}
const resource=id=>objects[id]
const d={features:new Set(),createCommandEncoder(){return {
 copyBufferToBuffer(...args){trace.push(['copy',...args])},
 copyBufferToTexture(buffer){trace.push(['store',buffer.offset])},
 copyTextureToBuffer(tex,buffer){trace.push(['load',buffer.offset])},
 copyTextureToTexture(a,b,extent){trace.push(['transfer',...extent])},
 beginRenderPass({colorAttachments}){trace.push(['begin',colorAttachments[0].loadOp]);return {
  setPipeline(p){trace.push(['pipeline',p])},draw(...args){trace.push(['draw',...args])},end(){trace.push(['end'])}
 }},
 finish(){return 'commands'}
}},queue:{submit(xs){trace.push(['submit',...xs])},async onSubmittedWorkDone(){trace.push(['complete'])}}}
const run=xs=>execute(d,new Int32Array(xs),resource,0,new Map())
await run([10,2,3,0,4,20,11,2,1,4,12,0,0,3,2,12,3,1,0,12,0,0,3,2,13,1,1,0,0,0,0,2,3,17,
           22,1,1,0,0,0,0,0,1,4,4,3,1,0,0,23,24])
assert.deepEqual(trace,[['copy','A',0,'B',4,20],['store',4],['store',16],['load',0],['load',12],['transfer',2,3,1],['submit','commands'],['complete'],
 ['begin','clear'],['pipeline','pipeline'],['draw',3,1,0,0],['end'],['begin','load'],['end'],['submit','commands'],['complete']])
for(const bad of [[1,4],[10,1,2],[13,1,2],[23],[24],[25]])await assert.rejects(run(bad))
const spec=[0,0,0,37,3,0,0,1,2,15,1,0,6,7,0,1,0,0,16,0,1,0,0,106,0,0,1,37,12]
const desc=graphicsDescriptor(spec,resource)
assert.equal(desc.vertex.buffers[0].attributes[1].format,'unorm8x4')
assert.equal(desc.fragment.targets[0].blend.color.srcFactor,'src-alpha')
assert.equal(desc.primitive.topology,'triangle-list')
spec[3]=999
assert.throws(()=>graphicsDescriptor(spec,resource))
console.log('PASS graphics pipeline state, render pass boundaries, copies, unaligned rows, invalid commands')

const {expandInstances}=await import('./webgpu.js')
const entries=new DataView(Uint32Array.of(0,101,102).buffer)
assert.deepEqual(new Uint32Array(expandInstances(entries,4,4,3).buffer),Uint32Array.of(101,101,101,102,102,102))
assert.throws(()=>expandInstances(entries,4,4,257))
console.log('PASS per-instance expansion, buffer offset and size limits')
