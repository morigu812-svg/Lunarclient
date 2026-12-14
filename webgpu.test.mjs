import assert from 'node:assert/strict'
import {readFileSync} from 'node:fs'
import {initSync} from './naga.js'
import {spirvToWGSL,recordPass,backend} from './webgpu.js'
const file=name=>readFileSync(new URL(name,import.meta.url))
initSync({module:file('naga_bg.wasm')})
const spv=Buffer.from(file('ProbeShader.java').toString().match(/decode\("([A-Za-z0-9+/=]+)"/)[1],'base64')
const wgsl=spirvToWGSL(spv)
assert.match(wgsl,/@vertex\s+fn vs\(/)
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
