// Optional same-origin Node server. No tokens are sent to the static page or browser JVM.
import { createServer } from 'node:http'
import { randomBytes, createHash } from 'node:crypto'
import { readFile } from 'node:fs/promises'
import { pathToFileURL } from 'node:url'
const ms='https://login.microsoftonline.com/consumers/oauth2/v2.0/'
const mc='https://api.minecraftservices.com/'
const scope='XboxLive.signin'
const random=()=>randomBytes(32).toString('base64url')
const sha=value=>createHash('sha256').update(value).digest('base64url')
const cookie='__Host-kazu'
const types={wasm:'application/wasm',html:'text/html; charset=utf-8',js:'text/javascript; charset=utf-8',css:'text/css',jar:'application/java-archive',woff2:'font/woff2',png:'image/png',svg:'image/svg+xml',txt:'text/plain'}
const assets=new Set('naga.js naga_bg.wasm naga-license.txt webgpu.js index.html java25.html region.html jar.html app.js game.js play.js lucide.js catalog.js style.css game.css dm.woff2 moon.svg winter.png themes.png boot25.jar region.jar jopt-simple-5.0.4.jar jopt-license.txt icons-license.txt font-license.txt'.split(' '))
async function profile(code,verifier,config,request){
 const call=async(url,body,token)=>{
  const form=body instanceof URLSearchParams
  const r=await request(url,{method:body?'POST':'GET',headers:{Accept:'application/json',
   ...(token?{Authorization:'Bearer '+token}:{'Content-Type':form?'application/x-www-form-urlencoded':'application/json'})},
   body:form?body:JSON.stringify(body),signal:AbortSignal.timeout(12000),redirect:'error'})
  if(!r.ok)throw Error('Authentication rejected')
  return r.json()
 }
 const required=v=>{if(typeof v!=='string'||!v.length)throw Error('Invalid response');return v}
 const microsoft=await call(ms+'token',new URLSearchParams({code,grant_type:'authorization_code',client_id:config.id,
  client_secret:config.secret,redirect_uri:config.origin+'/auth/callback',scope,code_verifier:verifier}))
 const xbox=await call('https://user.auth.xboxlive.com/user/authenticate',{Properties:{AuthMethod:'RPS',SiteName:'user.auth.xboxlive.com',
  RpsTicket:'d='+required(microsoft.access_token)},RelyingParty:'http://auth.xboxlive.com',TokenType:'JWT'})
 const xsts=await call('https://xsts.auth.xboxlive.com/xsts/authorize',{Properties:{SandboxId:'RETAIL',UserTokens:[required(xbox.Token)]},
  RelyingParty:'rp://api.minecraftservices.com/',TokenType:'JWT'})
 const uhs=required(xsts.DisplayClaims?.xui?.[0]?.uhs)
 if(uhs!==required(xbox.DisplayClaims?.xui?.[0]?.uhs))throw Error('Unexpected Xbox account')
 const session=await call(mc+'authentication/login_with_xbox',{identityToken:'XBL3.0 x='+uhs+';'+required(xsts.Token)})
 const bearer=required(session.access_token)
 const rights=await call(mc+'entitlements/mcstore',undefined,bearer)
 if(!Array.isArray(rights.items)||!rights.items.some(i=>['game_minecraft','product_minecraft'].includes(i.name)))throw Error('Missing Java entitlement')
 const account=await call(mc+'minecraft/profile',undefined,bearer)
 if(!/^[a-f0-9]{32}$/i.test(required(account.id))||!/^\w{1,16}$/.test(required(account.name)))throw Error('Invalid profile')
 return {name:account.name,id:account.id}
}
export function buildServer(env=process.env,request=fetch){
 const config={id:env.MS_CLIENT_ID,secret:env.MS_CLIENT_SECRET,origin:env.PUBLIC_ORIGIN}
 const enabled=!!(env.MC_API_APPROVED==='yes'&&config.secret&&/^[\da-f]{8}-(?:[\da-f]{4}-){3}[\da-f]{12}$/i.test(config.id)&&
  /^https:\/\/[a-z0-9.-]+$/.test(config.origin)&&new URL(config.origin).origin===config.origin)
 const sessions=new Map()
 return createServer(async(req,res)=>{
  res.setHeader('Cache-Control','no-store')
  res.setHeader('Referrer-Policy','no-referrer')
  res.setHeader('X-Content-Type-Options','nosniff')
  res.setHeader('Content-Security-Policy',"frame-ancestors 'none'; base-uri 'none'; object-src 'none'")
  const end=(status,data='',type='text/plain')=>{res.writeHead(status,{'Content-Type':type});res.end(data)}
  const redirect=url=>{res.setHeader('Location',url);end(303)}
  try{
   const url=new URL(req.url,'https://localhost'),path=url.pathname
   if(!path.startsWith('/auth/')){
    const key=path==='/'?'index.html':path.slice(1)
    if(req.method!=='GET'&&req.method!=='HEAD'||!assets.has(key))return end(404)
    return end(200,await readFile(new URL(key,import.meta.url)),types[key.split('.').pop()])
   }
   if(!enabled&&path==='/auth/status'&&req.method==='GET')return end(200,JSON.stringify({enabled:false}),'application/json')
   if(!enabled)return end(503)
   if(req.headers.host!==new URL(config.origin).host)return end(403)
   const now=Date.now()
   for(const [key,v] of sessions)if(v.expires<=now)sessions.delete(key)
   const old=(req.headers.cookie||'').split('; ').find(x=>x.startsWith(cookie+'='))?.slice(cookie.length+1)
   const session=sessions.get(old)
   const rotate=(value,seconds)=>{
    sessions.delete(old)
    const id=value?random():''
    if(value)sessions.set(id,{...value,expires:Date.now()+seconds*1000})
    res.setHeader('Set-Cookie',cookie+'='+id+'; Secure; HttpOnly; SameSite=Lax; Path=/; Max-Age='+seconds)
   }
   if(req.method==='GET'&&path==='/auth/status')return end(200,JSON.stringify({enabled:true,name:session?.account?.name||null,failed:!!session?.failed}),'application/json')
   if(req.method==='GET'&&path==='/auth/callback'){
    if(!session?.state||url.searchParams.get('state')!==session.state||url.searchParams.getAll('state').length!==1)return end(403)
    sessions.delete(old)
    try{
     const code=url.searchParams.get('code')
     if(!code||url.searchParams.getAll('code').length!==1||url.searchParams.has('error'))throw Error()
     const account=await profile(code,session.verifier,config,request)
     rotate({account},900)
    }catch{rotate({failed:true},90)}
    return redirect('/java25.html')
   }
   if(req.method!=='POST'||req.headers.origin!==config.origin)return end(403)
   if(path==='/auth/logout'){rotate(null,0);return redirect('/java25.html')}
   if(path!=='/auth/login')return end(404)
   if(sessions.size>=512)return end(429)
   const state=random(),verifier=random()
   rotate({state,verifier},600)
   return redirect(ms+'authorize?'+new URLSearchParams({client_id:config.id,scope,response_type:'code',response_mode:'query',
    redirect_uri:config.origin+'/auth/callback',state,code_challenge:sha(verifier),code_challenge_method:'S256',prompt:'select_account'}))
  }catch{end(500)}
 })
}
if(process.argv[1]&&import.meta.url===pathToFileURL(process.argv[1]).href)buildServer().listen(Number(process.env.PORT||8080),'0.0.0.0')
