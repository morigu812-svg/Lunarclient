(()=>{
'use strict'
const base='http://127.0.0.1:48764',simple=!!document.getElementById('gameLocal'),local=location.origin===base
const codes={Enter:40,Escape:41,Backspace:42,Tab:43,Space:44,Minus:45,Equal:46,BracketLeft:47,BracketRight:48,Backslash:49,Semicolon:51,Quote:52,Backquote:53,Comma:54,Period:55,Slash:56,F1:58,F5:62,Insert:73,Home:74,PageUp:75,Delete:76,End:77,PageDown:78,ArrowRight:79,ArrowLeft:80,ArrowDown:81,ArrowUp:82,ControlLeft:224,ShiftLeft:225,ShiftRight:229}
for(let i=0;i<26;i++)codes['Key'+String.fromCharCode(65+i)]=4+i
for(let i=0;i<10;i++)codes['Digit'+i]=i===0?39:29+i
const keycode=(e,sc)=>({Enter:13,Escape:27,Tab:9,Backspace:8,Delete:127}[e.code]??(e.key.length===1?e.key.toLowerCase().codePointAt(0):1073741824+sc))
const mods=e=>(e.shiftKey?1:0)|(e.ctrlKey?64:0)
window.openJavaGame=()=>{
 if(document.getElementById('livegame'))return
 if(window.top!==window.self){window.open('https://kazuclient.onrender.com/','_blank','noopener,noreferrer');return}
 const en=document.documentElement.lang==='en',t=(ja,english)=>en?english:ja
 const root=document.createElement('section');root.id='livegame'
 root.innerHTML=`<div class="top"><button id="lvClose">${t('切断','Leave')}</button><strong>Java 26.4</strong><span id="lvMeter">Local</span><button id="lvRate">${t('標準 · 上限30','Balanced · 30 max')}</button><button id="lvEsc">Esc</button><button id="lvHelp">${t('操作','Help')}</button><button id="lvFull">${t('全画面','Full screen')}</button></div>
 <div id="lvView"><canvas width="1280" height="720" tabindex="0" id="lvCanvas" aria-label="Minecraft Java 26.4"></canvas><div id="lvNotice" class="notice"><strong></strong><p></p><div><button class="go" id="lvRetry"></button><a href="${base}/player" rel="noreferrer" target="_blank">${t('ローカル版を開く','Local player')}</a><button id="lvBack">${t('戻る','Back')}</button></div></div></div><div class="hint" id="lvHint"></div>`
 document.body.append(root)
 const q=id=>root.querySelector('#lv'+id),canvas=q('Canvas'),ctx=canvas.getContext('2d',{alpha:false}),screen=q('View'),notice=q('Notice')
 const main=document.querySelector('main');main.inert=true
 let session='',serial=0,playing=false,look=false,rate=30,busy=false,batch=[],mousemove=null,held=new Set(),wait=0,frames=0,then=performance.now(),closed=false
 const events=new AbortController()
 const listen=(el,type,fn)=>el.addEventListener(type,fn,{signal:events.signal})
 function hint(){q('Hint').textContent=look?t('画面をクリックして視点操作 · WASD で移動 · Esc で解放','Click to capture mouse · WASD to move · Esc to release'):t('ゲーム画面をクリックして操作 · 音声は PC で再生 · ゲームを最小化しないでください','Click the game to control it · Audio plays on this PC · Leave the game window unminimized')}
 function resize(){
 const scale=Math.min(screen.clientWidth/canvas.width,screen.clientHeight/canvas.height)
 canvas.style.width=canvas.width*scale+'px';canvas.style.height=canvas.height*scale+'px'
 }
 let ro=new ResizeObserver(resize);ro.observe(screen)
 function message(title,body,action='',link=false){
 notice.hidden=false;notice.querySelector('strong').textContent=title;notice.querySelector('p').textContent=body
 q('Retry').hidden=!action;q('Retry').textContent=action;notice.querySelector('a').hidden=!link||local
 }
 async function req(path,body='',token=session){
 return fetch(base+'/'+path,{method:'POST',mode:'cors',credentials:'omit',referrerPolicy:'no-referrer',cache:'no-store',redirect:'error',headers:{'X-Game-View':token},body,signal:AbortSignal.timeout(path==='connect'?90000:3500),keepalive:path==='close'})
 }
 function disconnect(){
 ++serial;playing=false;held.clear();batch=[];mousemove=null;busy=false
 if(document.pointerLockElement===canvas)document.exitPointerLock()
 if(session)req('close','',session).catch(()=>{})
 session='';q('Meter').textContent='Local'
 }
 function leave(){
 if(closed)return;closed=true;disconnect();clearInterval(timer);events.abort();ro.disconnect()
 if(document.fullscreenElement===root)document.exitFullscreen().catch(()=>{})
 root.remove();main.inert=false
 }
 function fail(id,reason){
 if(closed||id!==serial)return
 disconnect();ctx.clearRect(0,0,canvas.width,canvas.height)
 message(t('ゲームに接続できません','Connection unavailable'),reason||t('この PC で専用 MOD 入りの Lunar Client 26.4 を起動してください。起動済みの場合は、このサイトのローカルネットワークへのアクセスを確認して再接続してください。','Launch Lunar Client 26.4 with the local mod on this PC. This site needs browser access to the local network.'),t('再接続','Reconnect'),true)
 }
 async function start(){
 if(playing){notice.hidden=true;canvas.focus();return}
 const id=++serial
 message(t('Lunar Client に接続中','Connecting to Lunar Client'),t('初回のみ、ブラウザでローカルネットワークへのアクセスを許可してください。この PC のゲーム（127.0.0.1）に接続します。','Waiting for the game on this PC at 127.0.0.1.'))
 try{
 let init
 for(let attempt=0;attempt<=40;attempt++){
 if(id!==serial||closed)return
 try{init=await req('connect','','26.4');break}
 catch(err){
 if(id!==serial||closed)return
 const perm=await navigator.permissions?.query({name:'local-network-access'}).catch(()=>null)
 if(perm?.state!=='granted'||attempt===40||err.name==='TimeoutError')throw err
 message(t('ゲームの起動を待っています','Waiting for the game'),t('この PC で Lunar Client 26.4（Fabric）を起動してください。ゲームが起動すると自動で接続します。','Start Lunar Client 26.4 with Fabric on this computer. This tab will connect automatically.'))
 await new Promise(resolve=>setTimeout(resolve,3000))
 }
 }
 if(id!==serial&&!init.ok)return
 if(init.status===409)return fail(id,t('別のタブで接続中です。切断後、数秒待って再接続してください。','Already connected. Disconnect the other tab and retry in a few seconds.'))
 if(!init.ok)throw Error()
 let ticket=await init.text()
 if(id!==serial){req('close','',ticket).catch(()=>{});return}
 session=ticket;wait=0;let last='0';frames=0;then=performance.now()
 while(id===serial&&!closed){
 const reply=await req('frame',last)
 if(id!==serial)return
 if(reply.status===204){
 if(++wait===4)message(t('映像を待っています','Waiting for video'),t('ゲームの起動が完了するまでお待ちください。最小化している場合は元に戻してください。','Let the game finish loading and restore it if minimized.'))
 if(wait>60)return fail(id);continue
 }
 if(!reply.ok)throw Error()
 last=reply.headers.get('X-Frame')
 const image=await createImageBitmap(await reply.blob())
 if(id!==serial){image.close();return}
 if(canvas.width!==image.width||canvas.height!==image.height){canvas.width=image.width;canvas.height=image.height;resize()}
 ctx.drawImage(image,0,0);image.close()
 if(!playing||wait>=4){notice.hidden=true;playing=true;canvas.focus();resize();hint();send('f '+rate)}
 wait=0
 const scene=reply.headers.get('X-Look')==='1'
 if(look!==scene){look=scene;hint();if(!look&&document.pointerLockElement===canvas)document.exitPointerLock()}
 frames++;const now=performance.now()
 if(now-then>=1000){q('Meter').textContent=Math.round(frames*1000/(now-then))+' fps';then=now;frames=0}
 }
 }catch{fail(id)}
 }
 function move(){if(mousemove){batch.push('m '+mousemove.join(' '));mousemove=null}}
 async function flush(){
 if(!playing||busy)return
 move();if(!batch.length)return
 let id=serial;busy=true
 try{let r=await req('input',batch.splice(0,90).join('\n'));if(!r.ok)throw Error()}catch{fail(id)}finally{if(id===serial){busy=false;if(batch.length)flush()}}
 }
 function send(cmd){if(!playing)return;move();if(batch.length>180)batch=['r'];batch.push(cmd);flush()}
 function release(){held.clear();mousemove=null;batch=[];send('r')}
 function pointer(e){
 const r=canvas.getBoundingClientRect(),lim=v=>Math.max(0,Math.min(10000,Math.round(v*10000))),d=v=>Math.max(-2048,Math.min(2048,Math.round(v)))
 mousemove=[lim((e.clientX-r.left)/r.width),lim((e.clientY-r.top)/r.height),d((mousemove?.[2]||0)+e.movementX),d((mousemove?.[3]||0)+e.movementY)]
 }
 const timer=setInterval(flush,12)
 canvas.oncontextmenu=e=>e.preventDefault()
 canvas.onmousemove=pointer
 canvas.onmousedown=e=>{
 if(!playing||!notice.hidden||e.button>2)return
 e.preventDefault();canvas.focus();pointer(e)
 if(look&&!document.pointerLockElement&&canvas.requestPointerLock){
 try{canvas.requestPointerLock()?.catch(()=>{q('Hint').textContent=t('視点を動かすには画面をもう一度クリック','Click again to capture mouse')})}catch{}return
 }
 send('b '+(e.button+1)+' 1 '+mods(e))
 }
 listen(window,'mouseup',e=>{if(playing&&e.button<=2&&notice.hidden)send('b '+(e.button+1)+' 0 '+mods(e))})
 canvas.onwheel=e=>{e.preventDefault();send('s '+(-Math.sign(e.deltaY)))}
 function escapeKey(){send('k 41 27 1 0');send('k 41 27 0 0')}
 listen(document,'pointerlockchange',()=>{if(!document.pointerLockElement&&look&&playing&&notice.hidden){release();escapeKey()}})
 listen(window,'blur',release);listen(canvas,'blur',release)
 listen(document,'visibilitychange',()=>{if(document.hidden)release()})
 listen(window,'pagehide',leave)
 function keyboard(e){
 if(closed)return
 e.stopImmediatePropagation()
 if(!playing||!notice.hidden||document.activeElement!==canvas||e.metaKey||e.altKey)return
 const sc=codes[e.code];if(!sc)return
 if(sc===41&&document.pointerLockElement===canvas)return
 if(e.type==='keydown'&&e.ctrlKey&&['KeyV','KeyC','KeyX','KeyR','KeyT','KeyL'].includes(e.code))return
 e.preventDefault()
 const down=e.type==='keydown'
 if(down&&e.repeat)return
 if(!down&&!held.has(sc))return
 if(down)held.add(sc);else held.delete(sc)
 send('k '+sc+' '+keycode(e,sc)+' '+(down?1:0)+' '+mods(e))
 if(down&&!e.ctrlKey&&e.key.length===1)send('t '+e.key.codePointAt(0))
 }
 for(const type of ['keydown','keyup'])window.addEventListener(type,keyboard,{capture:true,signal:events.signal})
 q('Back').onclick=leave;q('Close').onclick=leave;q('Retry').onclick=start
 q('Full').onclick=()=>{canvas.focus();root.requestFullscreen?.().catch(()=>{})}
 q('Esc').onclick=()=>{if(!playing)return;canvas.focus();escapeKey()}
 q('Rate').onclick=()=>{rate=rate===30?20:rate===20?40:30;q('Rate').textContent=rate===20?t('高画質 · 上限20','Detail · 20 max'):rate===40?t('軽量 · 上限40','Light · 40 max'):t('標準 · 上限30','Balanced · 30 max');send('f '+rate);canvas.focus()}
 q('Help').onclick=()=>{
 if(!playing)return;release()
 message(t('Java 版の操作','Java controls'),t('ゲーム内でワールドを選びます。ワールドに入ったら画面をクリックしてマウスを固定します。移動は WASD、ジャンプは Space、持ち物は E です。Esc でマウスを解放します。「切断」はブラウザの接続だけを終了します。','Select a world. Click inside it to capture your mouse. Move with WASD, jump with Space, open inventory with E, release the pointer with Esc. Leaving disconnects the browser only.'),t('再開','Resume'))
 }
 hint();start()
}
if(simple)document.getElementById('joinLocal').onclick=window.openJavaGame
})()

