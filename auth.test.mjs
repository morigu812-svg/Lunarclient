import {buildServer} from './auth-server.mjs'
import {once} from 'node:events'
import {request} from 'node:http'
import assert from 'node:assert/strict'
import {createHash} from 'node:crypto'
const origin='https://app.example',config={PUBLIC_ORIGIN:origin,MS_CLIENT_ID:'00000000-0000-0000-0000-000000000001',MS_CLIENT_SECRET:'mock',MC_API_APPROVED:'yes'}
for(const mode of ['disabled','cancel','reject','no-license','ok']){
 let steps=0,challenge
 const api=async(url,opts)=>{
  if(!steps)assert.equal(createHash('sha256').update(opts.body.get('code_verifier')).digest('base64url'),challenge)
  const values=[{access_token:'test-ms'},{Token:'test-xbl',DisplayClaims:{xui:[{uhs:'u'}]}},{Token:'test-xsts',DisplayClaims:{xui:[{uhs:'u'}]}},{access_token:'test-mc'},{items:mode==='no-license'?[]:[{name:'game_minecraft'}]},{id:'a'.repeat(32),name:'TestName'}]
  return Response.json(values[steps++],{status:mode==='reject'?403:200})
 }
 const app=buildServer(mode==='disabled'?{}:config,api).listen(0,'127.0.0.1')
 await once(app,'listening')
 let cookie=''
 try{
 const call=(path,method='GET',originHeader=origin)=>new Promise((resolve,reject)=>{
  const req=request({host:'127.0.0.1',port:app.address().port,path,method,headers:{host:'app.example',origin:originHeader,cookie}},res=>{
   const c=res.headers['set-cookie']?.[0]
   if(c){assert(c.includes('HttpOnly; SameSite=Lax'));cookie=c.split(';')[0]}
   let data=''
   res.on('data',b=>data+=b).on('end',()=>resolve({status:res.statusCode,data,location:res.headers.location}))
  });req.on('error',reject);req.end()
 })
 assert.equal((await call('/auth-server.mjs')).status,404)
 if(mode==='disabled'){assert.equal(JSON.parse((await call('/auth/status')).data).enabled,false);assert.equal((await call('/auth/login','POST')).status,503);continue}
 assert.equal((await call('/auth/login','POST','https://other.example')).status,403)
 const url=new URL((await call('/auth/login','POST')).location)
 challenge=url.searchParams.get('code_challenge')
 const state=url.searchParams.get('state')
 assert.equal((await call('/auth/callback?state=bad&code=foo')).status,403)
 const path='/auth/callback?state='+state+(mode==='cancel'?'&error=access_denied':'&code=test')
 const first=cookie
 assert.equal((await call(path)).location,'/java25.html')
 const status=await call('/auth/status')
 assert(!status.data.includes('test-'))
 assert.equal(JSON.parse(status.data).name,mode==='ok'?'TestName':null)
 assert.equal(steps,({ok:6,cancel:0,reject:1,'no-license':5})[mode])
 await call('/auth/logout','POST')
 assert.equal(JSON.parse((await call('/auth/status')).data).name,null)
 cookie=first;assert.equal((await call(path)).status,403)
 }finally{app.close();console.log(mode,'tested')}
}

