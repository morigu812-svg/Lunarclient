const fs=require('node:fs'),assert=require('node:assert/strict')
const code=fs.readFileSync(__dirname+'/java25.html','utf8').split('let samples,rate,ctx')[1].split('async function draw(')[0]
const mediaDevices=new EventTarget()
let hardware=[{kind:'audiooutput',deviceId:'a'}]
mediaDevices.ondevicechange=null
mediaDevices.enumerateDevices=async()=>hardware
const drawings=[]
const browser={
 COPY_READ_BUFFER:1,COPY_READ_BUFFER_BINDING:2,BUFFER_SIZE:3,
 getParameter:()=>null,bindBuffer(){},getBufferParameter:()=>40,
 getBufferSubData(target,offset,out){out.set(new Uint8Array(new Uint32Array([6,1,0,0,0,6,1,6,0,0]).buffer).subarray(offset,offset+out.length))},
 getExtension:()=>null,drawElementsInstanced(...args){drawings.push(args)}
}
const test=new Function('navigator','browser','const globalThis={navigator};let samples,rate,ctx;'+code+';gl=browser;indirectBuffer={};return {deviceEvents,ioNatives,adaptBufferShader,indirect,getError:()=>portError}')({mediaDevices},browser)
;(async()=>{
 const {deviceEvents:events,ioNatives:bridge}=test
 assert.equal(await events(0),1)
 await events(1)
 hardware=[{kind:'audiooutput',deviceId:'b'}]
 mediaDevices.dispatchEvent(new Event('devicechange'))
 await new Promise(resolve=>setImmediate(resolve))
 for(const expected of [6615,6616,6614,0])assert.equal(await events(3),expected)
 await events(2)
 assert.equal(await bridge.Java_org_lwjgl_sdl_SDLMisc_open(null,'javascript:alert(1)'),0)
 assert.equal(await bridge.Java_org_lwjgl_sdl_SDLClipboard_write(null,'x'),0)
 assert.equal(await bridge.Java_org_lwjgl_sdl_SDLClipboard_read(null),null)
 assert.equal(await bridge.Java_org_lwjgl_sdl_SDLHints_hint(null,'SDL_TOUCH_MOUSE_EVENTS','0'),1)
 assert.equal(await bridge.Java_org_lwjgl_sdl_SDLHints_hint(null,'UNKNOWN','1'),0)
 test.indirect(4,5125,0,2,20)
 assert.deepEqual(drawings,[[4,6,5125,0,1],[4,6,5125,24,1]])
 await bridge.Java_org_lwjgl_opengl_ARBDrawIndirect_execute(null,4,5125,0,3,20)
 assert.equal(test.getError(),0x502)
 const glsl=test.adaptBufferShader('uniform isamplerBuffer foo; void main(){ivec4 x=texelFetch(foo, int(1+2));}')
 assert(glsl.includes('isampler2D foo;')&&glsl.includes('textureSize(foo,0).x'))
 console.log('PASS simulated device events, URL and clipboard rejection, hints, indexed indirect draw and buffer bounds, shader mapping')
})()
