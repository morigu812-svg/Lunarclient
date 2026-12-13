const $=s=>document.querySelector(s), $$=s=>[...document.querySelectorAll(s)]
const key='lunar-browser-v264-1'
let S=structuredClone(defaults)
try{Object.assign(S,JSON.parse(localStorage.getItem(key)||'{}'))}catch{}
const save=()=>{try{localStorage.setItem(key,JSON.stringify(S))}catch{toast(T('このブラウザでは保存できません','Storage unavailable'))}}
const T=(ja,en)=>S.lang==='ja'?ja:en
const esc=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))
const P=()=>S.profiles[S.profile],on=n=>P().on.includes(n),custom=n=>P().custom[n]??={}
let page='home',panel='',historyList=[],slide=0,group='all',search='',world=null,toastTimer,playing=false,started=Date.now(),snap=null
const logo='<img src="moon.svg" class="logo" alt="">'
function I(n,size=20){if(n==='Lunar')return logo
 const svg=([tag,a,ch=[]])=>'<'+tag+' '+Object.entries(a).map(([k,v])=>k+'="'+v+'"').join(' ')+'>'+ch.map(svg).join('')+'</'+tag+'>'
 const v=lucide[n]||lucide.Box
 return svg([v[0],{...v[1],width:size,height:size,'aria-hidden':'true'},v[2]])}
const btn=(act,label,ic='',cl='',hint='')=>`<button type="button" data-act="${act}" class="${cl}" ${hint?'aria-label="'+esc(hint)+'" title="'+esc(hint)+'"':''}>${ic?I(ic):''}${label}</button>`
const icon=(act,ic,hint,cl='')=>btn(act,'',ic,'square '+cl,hint)
const tile=(t,cl='')=>`<div class="scene ${cl} t${t}"></div>`
function avatar(i=S.avatar){
let pal=['#3e2930','#194044','#332754','#672949','#803617'][i]
return `<svg class="avatar" viewBox="0 0 8 8" shape-rendering="crispEdges" aria-hidden="true"><rect width="8" height="8" fill="#ffc295"/><path fill="${pal}" d="M0 0h8v5H7V3H6V2H4v1H2v1H1v1H0Z"/><path fill="${colors[i]}" d="M0 1h1v1H0zM1 0h5v1H1zM6 1h2v1H6z"/><path fill="#fff" d="M1 4h2v1H1zm4 0h2v1H5z"/><path fill="#262139" d="M2 4h1v1H2zm3 0h1v1H5z"/><path fill="#cd755d" d="M3 5h2v1H3z"/><path fill="#9e5147" d="M3 6h2v1H3z"/><path fill="#f39c7e" d="M0 5h2v1H0zm6 0h2v1H6zM1 7h6v1H1z"/></svg>`}
function toast(txt){let el=$('#toast'); el.textContent=txt;el.classList.add('show');clearTimeout(toastTimer);toastTimer=setTimeout(()=>el.classList.remove('show'),2700)}
function backdrop(){
 let t=world?.theme??S.theme
 $('#sky').className='scene t'+t
 $('#scenery').style.filter='blur('+(world?0:S.blur)+'px)'
 $('#shade').style.opacity=world ? .15 : S.shade/100
 $('#snow').hidden=!S.particles||![0,3].includes(t)
 $('#snow').className=t===3?'petals':''
}
$('#snow').innerHTML=Array.from({length:95},()=>`<i style="left:${Math.random()*100}%;width:${Math.random()*3.6+1}px;opacity:${Math.random()*.68+.17};animation-duration:${7+Math.random()*15}s;animation-delay:-${Math.random()*23}s"></i>`).join('')
function radioBar(){return `<div class="radio glass">${icon('music',playing?'Pause':'Play',playing?T('一時停止','Pause'):T('音楽を再生','Play music'))}<button data-act="radio" class="track"><strong>Lunar Radio</strong><small>${playing?'Northern Lights':T('再生停止中','Paused')}</small></button>${icon('radio','AudioLines',T('音量','Volume'),playing?'active':'')}</div>`}
const stories=()=>[['26.4','DEEP FREEZE',T('冬のアップデート','Winter update'),0],['LUNAR','NIGHTFALL',T('テーマを選択','Choose a theme'),2],['HUD','MOD MENU',T('表示をカスタマイズ','Customize your display'),4]]
function teaser(){
 const [v,title,sub,t]=stories()[slide]
 return `<button class="feature f${slide}" data-act="story">${tile(t)}<div class="storylabel">${I(icons[t],15)} ${v}</div><b>${title}</b><span>${sub}</span></button><div class="pages">${stories().map((x,i)=>btn('slide:'+i,'','',i===slide?'current':'',x[1])).join('')}</div>`
}
function home(){
 return `<div class="corner left"><button class="account glass" data-act="account">${avatar()}<span>${esc(S.name)}</span>${I('ChevronDown',16)}</button>${icon('friends','UsersRound',T('フレンド','Friends'),'glass')}</div>
 <div class="corner right">${btn('store','<i class="coin"></i>200','','coins',T('コイン','Coins'))}${icon('themes','Paintbrush',T('テーマを選択','Select Theme'),'glass')}${icon('exit','X',T('終了','Quit'),'glass')}</div>
 <div class="center"><div class="brand">${logo}<h1>LUNAR CLIENT</h1><small class="fanTag">${T('非公式プレイヤー','UNOFFICIAL PLAYER')}</small></div>
 <div class="actions">${btn('live',T('Java 26.4 でプレイ','Play Java 26.4'),'Play','live')}${btn('servers',T('サーバー一覧','Server list'),'Users')}<div class="pair">${btn('worlds',T('HUD プレビュー','HUD preview'),'Monitor')}${btn('java',T('接続方法','How to play'),'CircleHelp')}</div></div></div>
 <div class="bottomleft">${S.radio?radioBar():''}<button class="version" data-act="about">Lunar Client ${S.version} <span>(v2.23.36-2650)</span></button></div>
 <nav class="dock">${icon('menu','Menu',T('メニュー','Menu'),'glass')}${icon('mods','Lunar',T('MOD メニュー','Mod Menu')+' · Right Shift','glass')}${icon('settings','Settings',T('設定','Settings'),'glass')}${icon('language','Globe',T('言語','Language'),'glass')}${icon('rewind','Rewind','Rewind','glass')}</nav>
 <div class="bottomright">${S.news?'<div id="news">'+teaser()+'</div>':''}<button class="version" data-act="about">${T('非公式 Web 版','Unofficial web client')} · Not affiliated with Mojang</button></div>`
}
function launcher(){return `<div class="launch"><header>${logo} Lunar Client <span class="spacer"></span>${btn('about',T('このデモについて','About'),'Info')}${btn('account',esc(S.name),'UserRound')}</header>
 <div class="launchbody"><aside>${icon('home','House',T('メインメニュー','Main menu'))}${icon('versions','Puzzle',T('バージョン','Versions'))}${icon('profiles','Layers','Profiles')}${icon('mods','Lunar','MOD')}${icon('settings','Settings',T('設定','Settings'))}</aside>
 <div class="launchpage"><div class="hero">${tile(S.theme)}<div class="brand">${logo}<h1>LUNAR CLIENT</h1></div><div class="row">${btn('boot',T('起動','Launch')+' '+S.version,'Play','green')}${icon('versions','ChevronDown',T('バージョン','Versions'),'green')}</div><small>${S.version==='1.8.9'?'Legacy':'Fabric'} · ${esc(P().name)} · Web Demo</small></div>
 <h2>${T('クイックアクセス','Quick access')}</h2><div class="quick">${btn('worlds',T('ワールド','Worlds'),'Globe')}${btn('profiles',T('プロファイル','Profiles'),'Layers')}${btn('mods','MOD','Lunar')}${btn('themes',T('テーマ','Themes'),'Paintbrush')}</div></div></div></div>`}
function render(){
 document.documentElement.lang=S.lang;backdrop()
 $('#main').innerHTML=page==='launcher'?launcher():page==='home'?home():hud()
 if(page==='hud'||page==='edit'){refreshHUD();$('#hud').hidden=hiddenHud}
 draw()
}
function openPanel(n,replace=false){
 if(historyList.includes(n))historyList=historyList.slice(0,historyList.indexOf(n));else if(panel&&!replace&&panel!==n)historyList.push(panel)
 panel=n;draw()
}
function clearPanel(){historyList=[];panel='';draw()}
function back(){
 if(panel){panel=historyList.pop()||'';draw();return}
 if(page==='edit'){page='hud';render()}
 else if(page==='hud')openPanel('pause')
 else if(page==='launcher')go('home')
 else openPanel('exit')
}
function go(next){page=next;world=null;historyList=[];panel='';render()}
const row=(a,b='')=>`<div class="line">${a}<span class="spacer"></span>${b}</div>`
const toggle=(act,yes)=>btn(act,'','','switch '+(yes?'on':''),yes?T('オン','On'):T('オフ','Off'))
const range=(name,val,min,max,unit='')=>`<label class="range"><input aria-label="${name}" type="range" data-bind="${name}" value="${val}" min="${min}" max="${max}"><output>${val}${unit}</output></label>`
const input=(name,value,placeholder,max=24)=>`<input id="${name}" placeholder="${placeholder}" aria-label="${placeholder}" maxlength="${max}" value="${esc(value)}" autocomplete="off">`
const done=(act,txt,ic='Check')=>btn(act,txt,ic,'green')
const info=s=>'<p>'+s+'</p>'
const action=(act,txt,ico,extra='')=>btn(act,txt+'<span class="spacer"></span>'+extra,ico,'option')
function box(title,content,cl='',extra=''){
 return `<section class="box ${cl}" role="dialog" aria-modal="true" aria-label="${esc(title)}"><div class="bar">${historyList.length?icon('back','ChevronLeft',T('戻る','Back')):logo}<h2>${title}</h2><span class="spacer"></span>${extra}${icon('back','X',T('閉じる','Close'))}</div><div class="content">${content}</div></section>`
}
function draw(){
 const el=$('#overlay')
 el.hidden=!panel
 el.innerHTML=panel?dialog(panel):''
 if(panel==='mods'){fillMods();$('#modsearch').oninput=e=>{search=e.target.value;fillMods()}}
 if(panel==='themes')$('#filter').oninput=e=>$$('.picktheme').forEach((b,i)=>b.hidden=!themes[i].toLowerCase().includes(e.target.value.trim().toLowerCase()))
 $('#main').inert=!!panel;if(panel&&el.querySelector('button'))el.querySelector('button').focus({preventScroll:true})
}

function dialog(n){
 let [id,k]=n.split(':');let i=+k
 const settings=T('設定','Settings'),name=T('表示名','Display name'),add=T('追加','Add'),saveText=T('保存','Save'),th=T('テーマを選択','Select Theme'),pr=T('プロファイル','Profiles'),sample=T('ブラウザ内のプレビューです。ゲームや外部サーバーには接続しません。','Local preview only. No game or network connection.')
 const list=id==='servers'?S.servers:S.worlds
 switch(id){
 case 'menu':return box(T('メニュー','Menu'),action('friends',T('フレンド','Friends'),'UsersRound')+action('mods','MOD','Lunar','Right Shift')+action('edit',T('HUD を編集','Edit HUD'),'Move')+action('profiles',pr,'Layers')+action('store',T('ロッカー','Locker'),'Shirt')+action('themes',th,'Paintbrush')+action('launcher',T('ランチャー','Launcher'),'LayoutDashboard')+action('about',T('このデモについて','About'),'Info'))
 case 'themes':return box(th,`<div class="search">${I('Search',17)}${input('filter','',T('検索…','Search…'))}</div><div class="caption">${T('テーマ','Themes')} (5)</div><div class="tiles">${themes.map((v,j)=>btn('theme:'+j,tile(j)+row(v,'<i class="dot '+(j===S.theme?'chosen':'')+'"></i>'),'','picktheme')).join('')}</div>`+row(T('選択中','Active')+'　'+themes[S.theme],btn('theme:0',T('初期設定に戻す','Reset to default'),'RotateCcw','sub')),'wide',icon('settings','Settings',settings))
 case 'settings':return box(settings,action('language',T('言語','Language'),'Globe',T('日本語','English'))+action('themes',th,'Paintbrush',themes[S.theme])+row(T('雪・花びら','Particles'),toggle('switch:particles',S.particles))+row(T('背景のぼかし','Background blur'),range('blur',S.blur,0,12,'px'))+row(T('背景の暗さ','Dimming'),range('shade',S.shade,0,75,'%'))+row(T('ニュース','News'),toggle('switch:news',S.news))+row('Lunar Radio',toggle('switch:radio',S.radio))+row(T('音量','Volume'),range('volume',S.volume,0,100,'%'))+action('keys',T('キー設定','Controls'),'Keyboard')+action('profiles',pr,'Layers',esc(P().name)))
 case 'keys':return box(T('キー操作','Controls'),row(T('MOD メニュー','Mod Menu'),'<kbd>Right Shift</kbd>')+row(T('戻る / 一時停止','Back / Pause'),'<kbd>Esc</kbd>')+row(T('HUD 編集','Edit HUD'),'<kbd>H</kbd>')+row(T('HUD 表示切替','Toggle HUD'),'<kbd>F1</kbd>')+row(T('ズーム','Zoom'),'<kbd>C</kbd>')+info(T('H、F1、C はワールドのプレビュー中に使えます。','H, F1 and C work in the world preview.')))
 case 'language':return box('言語 / Language',['日本語','English (US)'].map((v,j)=>action('lang:'+j,v,'Globe',S.lang===['ja','en'][j]?I('Check'):'')).join(''))
 case 'account':return box(T('アカウント','Account Center'),row(avatar()+esc(S.name),'<small>Local</small>')+input('username',S.name,name,16)+`<div class="avatars">${colors.map((c,j)=>btn('avatar:'+j,avatar(j),'',S.avatar===j?'sel':'','Avatar '+(j+1))).join('')}</div>`+info(T('このデモ専用の表示名とアイコンです。','Name and icon for this local demo.'))+done('savename',saveText))
 case 'friends':return box(T('フレンド','Friends'),row(avatar()+esc(S.name),'<small>Local</small>')+info(T('フレンドはオフラインです。デモではローカルのサーバー一覧を編集できます。','Friends are offline. Manage the local server list in this demo.'))+action('servers',T('サーバー一覧','Servers'),'Server'))
 case 'store':return box(T('ストア','Store'),row(T('アイコンを試着','Try on an icon'),'<div class="balance"><i class="coin"></i>200</div>')+`<div class="cosmetics">${themes.map((t,j)=>btn('wear:'+j,avatar(j)+t+(S.avatar===j?I('Check',16):''),'',S.avatar===j?'sel':'')).join('')}</div>`+info(T('試着したアイコンはこのブラウザのプロフィールに反映されます。購入やコインの消費はありません。','Icons apply to your browser profile. No purchases or coins are used.'))+done('back',T('完了','Done')),'medium')
 case 'exit':return box(T('Lunar Client を終了','Quit Lunar Client'),info(T('デモを終了してランチャーに戻りますか？','Return to the launcher?'))+'<div class="row">'+btn('back',T('キャンセル','Cancel'))+done('launcher',T('ランチャーに戻る','Return to launcher'),'LogOut')+'</div>')
 case 'versions':return box(T('バージョン選択','Versions'),info(T('デモ内のバージョン表示を変更します。','Changes the version label in the demo.'))+versions.map((v,j)=>action('version:'+j,v,'Box',S.version===v?I('Check'):v==='1.8.9'?'Legacy':'Fabric')).join(''))
 case 'about':return box('Lunar Client 26.4',info(T('非公式のブラウザ版 UI デモです。実機で確認したバージョンは 26.4（v2.23.36-2650）、ローダーは Fabric です。','Unofficial UI demo based on version 26.4 (v2.23.36-2650) with Fabric.'))+info(T('このタブで、この PC の Java 版に接続できます。HUD と MOD の設定はプレビュー専用です。','Stream Java Edition 26.4 from your local Lunar Client using the companion mod. HUD and mod settings apply only to the preview.'))+info(T('設定はブラウザ内に保存されます。Lunar Client、Mojang、Microsoft の公式製品ではありません。','Settings stay in this browser. Not affiliated with Lunar Client, Mojang or Microsoft.'))+action('keys',T('キー操作','Controls'),'Keyboard')+action('launcher',T('ランチャーへ','Launcher'),'LayoutDashboard'))
 case 'story':return box('26.4 · Deep Freeze',tile(0,'banner')+info(T('雪の谷にオーロラが広がる Winter テーマ。HUD プレビューでキー入力や FPS を確かめられます。','Explore the Winter theme with a live preview of FPS and keystrokes.'))+done('preview',T('HUD をプレビュー','Preview HUD'),'Play'))
 case 'radio':return box('Lunar Radio',row(I('AudioLines')+'Northern Lights',icon('music',playing?'Pause':'Play',playing?'Pause':'Play'))+row(T('音量','Volume'),range('volume',S.volume,0,100,'%'))+info(T('ブラウザで演奏するオリジナルのアンビエント音楽です。','An original ambient track generated in your browser.')))
 case 'java':return javaHelp()
 case 'join':return joinDialog(i)
 case 'worlds':case 'servers':return box(id==='worlds'?T('HUD プレビュー','HUD preview'):T('マルチプレイ','Multiplayer'),info(id==='worlds'?sample:T('Java 版のサーバーを選択します。参加には PC 版の Lunar Client が必要です。','Choose a Java server. Joining requires the Lunar Client desktop app.'))+list.map((w,j)=>`<div class="item">${btn((id==='servers'?'join:':'visit:worlds:')+j,tile(w.theme)+'<div><strong>'+esc(w.name)+'</strong><small>'+esc(w.host||themes[w.theme]+' · '+S.version)+'</small></div><span class="spacer"></span>'+I('Play'),'','world')}${icon('remove:'+id+':'+j,'Trash2',T('削除','Delete'))}</div>`).join('')+done('add:'+id,id==='worlds'?T('プレビューを追加','Add preview'):T('サーバーを追加','Add Server'),'Plus'),'medium')
 case 'add':return box(k==='worlds'?T('ワールドを新規作成','Create New World'):T('サーバーを追加','Add Server'),input('newname','',T('名前','Name'))+(k==='servers'?input('addr','',T('サーバーアドレス','Server address'),90):'')+'<div class="caption">'+th+'</div>'+themeSelect()+done('create:'+k,add,'Plus'))
 case 'remove':return box(T('一覧から削除','Remove from list'),info(T('ブラウザの一覧から削除しますか？','Remove this entry from this browser?'))+btn('delete:'+n.slice(7),T('削除','Remove'),'Trash2','red')+btn('back',T('キャンセル','Cancel')))
 case 'profiles':return box(pr,S.profiles.map((p,j)=>`<div class="item">${action('profile:'+j,esc(p.name),'Layers',j===S.profile?I('Check'):p.on.length+' MOD')}${j>3?icon('remove:profiles:'+j,'Trash2',T('削除','Delete')):''}</div>`).join('')+input('newprofile','',T('新しいプロファイル名','New profile name'))+done('createprofile',T('現在の設定を複製','Duplicate current profile'),'Copy'))
 case 'mods':return modsDialog()
 case 'opt':return modOptions(i)
 case 'pause':return box(T('一時停止','Paused'),done('back',T('プレビューに戻る','Resume'),'Play')+action('mods','MOD','Lunar','Right Shift')+action('edit',T('HUD を編集','Edit HUD'),'Move')+action('snapshot',T('配置を記録','Save layout'),'Camera')+action('keys',T('キー操作','Controls'),'Keyboard')+action('home',T('メインメニュー','Main menu'),'House'))
 case 'rewind':return box('Rewind',info(T('このデモでは HUD の設定と配置を最大 8 件記録し、後から復元できます。','In this demo, save and restore up to eight HUD layouts.'))+done('snapshot',T('現在の配置を記録','Save current layout'),'Camera')+S.snapshots.map((s,j)=>`<div class="item">${action('restore:'+j,esc(s.date),'Rewind',esc(s.p.name))}${icon('remove:snapshots:'+j,'Trash2','Delete')}</div>`).join(''))
 case 'restore':return box(T('配置を復元','Restore layout'),info(T('現在のプロファイルの MOD 設定と配置を、この記録に置き換えます。','Replace the current profile’s mod settings and layout with this snapshot.'))+done('apply:'+i,T('復元','Restore'),'Rewind')+btn('back',T('キャンセル','Cancel')))
 }
 return ''
}
function themeSelect(){return '<select id="sceneChoice" aria-label="Theme">'+themes.map((v,i)=>'<option value="'+i+'" '+(S.theme===i?'selected':'')+'>'+v+'</option>').join('')+'</select>'}

function modsDialog(){
return box('MOD',`<div class="modtools"><div class="tabs">${['all','on','hud','fav'].map((g,j)=>btn('group:'+g,[T('すべて','All'),T('有効','Enabled'),'HUD',''][j],j===3?'Star':'',group===g?'sel':'',j===3?T('お気に入り','Favorites'):'')).join('')}</div><div class="search">${I('Search',17)}${input('modsearch',search,T('MOD を検索…','Search mods…'))}</div></div><div id="cards"></div><div class="modbottom"><small id="counts"></small><span class="spacer"></span>${done('edit',T('HUD を編集','Edit HUD'),'Move')}</div>`,'mods',btn('profiles',esc(P().name),'Layers','profilebtn')+icon('settings','Settings',T('設定','Settings')))
}
function fillMods(scroll=0){
 const c=$('#cards'),f=n=>P().fav.includes(n)
 const all=catalog.filter(m=>(group==='all'||group==='on'&&on(m.name)||group==='fav'&&f(m.name)||group==='hud'&&m.sample)&&m.name.toLowerCase().includes(search.trim().toLowerCase())).sort((a,b)=>+f(b.name)- +f(a.name))
 $('#counts').textContent=all.length+' / '+catalog.length+' MOD'
 c.innerHTML=all.map(m=>{
 const j=catalog.indexOf(m)
 return `<article class="mod ${on(m.name)?'enabled':''}">${icon('fav:'+j,'Star',T('お気に入り','Favorite'),'star '+(f(m.name)?'gold':''))}${btn('opt:'+j,esc(m.name),m.icon,'modname')}${btn('opt:'+j,T('オプション','OPTIONS'),'Settings','options')}${btn('toggle:'+j,on(m.name)?T('有効','ENABLED'):T('無効','DISABLED'),'','state')}</article>`
 }).join('')||'<p class="empty">'+T('該当する MOD がありません','No matching mods')+'</p>';c.scrollTop=scroll
}
function modOptions(j){
 const m=catalog[j],c=custom(m.name)
 let body=row(I(m.icon)+T('有効','Enabled'),toggle('toggle:'+j,on(m.name)))+row(T('お気に入り','Favorite'),toggle('fav:'+j,P().fav.includes(m.name)))
 if(m.sample){
 body+=`<div class="demo" style="color:${c.color||'#ffffff'}">${m.name==='Keystrokes'?'W A S D':m.name==='FPS'?'60 FPS':m.name==='CPS'?'0 CPS':m.sample}</div>`+row(T('サイズ','Scale'),range('scale',c.scale??100,60,180,'%'))+row(T('背景の濃さ','Background'),range('opacity',c.opacity??52,0,100,'%'))+row(T('文字色','Text color'),'<input type="color" aria-label="Text color" data-bind="color" value="'+(c.color||'#ffffff')+'">')+action('edit',T('HUD を編集','Edit HUD'),'Move')+action('resetmod:'+j,T('位置と外観をリセット','Reset position and style'),'RotateCcw')
 }else if(m.name==='Zoom')body+=row(T('倍率','Magnification'),range('zoom',c.zoom??2,2,5,'×'))+info(T('プレビュー中に C を長押しします。','Hold C in the preview.'))
 else if(m.name==='Radio')body+=action('radio','Lunar Radio','Music')
 else if(m.name==='Rewind')body+=action('rewind','Rewind','Rewind')
 else body+=info(T('この項目はオン・オフとお気に入りを記録します。ゲーム内の処理は実行しません。','This entry stores the toggle and favorite state. In-game behavior is unavailable.'))
 return box(m.name,body)
}
const placements={'FPS':[1,2],'CPS':[1,8],'Coordinates':[1,14],'Clock':[99,2],'Keystrokes':[99,92],'Crosshair':[50,50],'Armor Status':[1,92],'Ping':[99,8],'Combo':[1,20],'Direction HUD':[50,13],'Day Counter':[1,26]}
function hud(){
 const edit=page==='edit'
 return `<div id="hud" class="${edit?'editing':''}">${catalog.filter(m=>m.sample&&on(m.name)).map((m,j)=>{
 const c=custom(m.name),[x,y]=c.pos||placements[m.name]||[j%2?1:99,28+(j%9)*6]
 return `<div data-mod="${catalog.indexOf(m)}" class="widget ${m.name==='Crosshair'?'cross':''}" style="--x:${x};--y:${y};--size:${(c.scale||100)/100};color:${c.color||'#fff'};--black:${(c.opacity??52)/100}">${m.name==='Keystrokes'?'<div class="keys">'+['W','A','S','D','LMB','RMB','Space'].map(k=>'<b data-key="'+k+'">'+(k==='Space'?'━━':k)+'</b>').join('')+'</div>':m.name==='Minimap'?tile(world.theme,'map'):'<span>'+esc(m.sample)+'</span>'}</div>`
 }).join('')}</div>
 <div class="hudcontrols glass">${edit?icon('resetpos','RotateCcw',T('配置をリセット','Reset positions')):icon('pause','Menu',T('一時停止','Pause'))}${btn('mods','MOD','Lunar')}${edit?done('finish',T('完了','Done')):btn('edit',T('HUD 編集','Edit HUD'),'Move')}${icon('home','House',T('メインメニュー','Main menu'))}</div>
 <div class="instructions">${edit?T('ドラッグで移動 · ダブルクリックで設定','Drag to move · Double-click to customize'):esc(world.name)+' · '+T('HUD プレビュー','HUD preview')}<small>${T('FPS・CPS・時刻・キー入力は実測、ゲーム内の数値はサンプルです。','Live FPS, CPS, time & keys. Game data is simulated.')}</small></div>`
}
let frames=0,last=performance.now(),fps=0,clicks=[],hiddenHud=false
function updateFPS(t){if(page==='hud'||page==='edit'){frames++;if(t-last>=500){fps=Math.round(frames*1000/(t-last));frames=0;last=t;refreshHUD()}}else{last=t;frames=0}requestAnimationFrame(updateFPS)}
requestAnimationFrame(updateFPS)
function refreshHUD(){
 clicks=clicks.filter(v=>performance.now()-v<1000)
 const elapsed=new Date(Date.now()-started).toISOString().slice(11,19)
 const vals={FPS:fps+' FPS',CPS:clicks.length+' CPS',Clock:new Date().toLocaleTimeString('en-GB'),Stopwatch:elapsed,Playtime:elapsed,'Server Address':world?.host||'Local','Media Player':playing?'Northern Lights':'Paused'}
 $$('.widget span').forEach(el=>{const v=vals[catalog[+el.parentElement.dataset.mod].name];if(v!==undefined)el.textContent=v})
}
function visit(w,edit=false){if(!world)started=Date.now();world=w||world||{name:themes[S.theme],theme:S.theme};page=edit?'edit':'hud';hiddenHud=false;panel='';historyList=[];render()}
let drag=null
const keylight=(k,state)=>$$('[data-key]').forEach(el=>{if(el.dataset.key===k)el.classList.toggle('down',state)})
document.addEventListener('pointerdown',e=>{
 if(panel||!world||e.target.closest('button'))return
 if(e.button===0)clicks.push(performance.now());refreshHUD();keylight(e.button===0?'LMB':'RMB',true)
 const el=e.target.closest('.widget')
 if(page!=='edit'||!el)return
 const r=el.getBoundingClientRect();drag={el,dx:e.clientX-r.left,dy:e.clientY-r.top};el.setPointerCapture(e.pointerId)
})
document.addEventListener('pointermove',e=>{
 if(!drag)return
 const {el,dx,dy}=drag,r=el.getBoundingClientRect(),clamp=x=>Math.min(100,Math.max(0,x))
 const x=clamp((e.clientX-dx)/Math.max(1,innerWidth-r.width)*100),y=clamp((e.clientY-dy)/Math.max(1,innerHeight-r.height)*100)
 custom(catalog[el.dataset.mod].name).pos=[x,y];el.style.setProperty('--x',x);el.style.setProperty('--y',y)
})
function release(){if(drag)save();drag=null;keylight('LMB',false);keylight('RMB',false)}
document.addEventListener('pointerup',release);document.addEventListener('pointercancel',release)
document.addEventListener('contextmenu',e=>{if(world&&!panel)e.preventDefault()})
document.addEventListener('dblclick',e=>{const el=e.target.closest('.widget');if(page==='edit'&&el)openPanel('opt:'+el.dataset.mod)})
function zoom(yes){$('#scenery').style.transform=yes?'scale('+(custom('Zoom').zoom||2)+')':''}
window.addEventListener('blur',()=>{release();zoom(false);$$('.down').forEach(e=>e.classList.remove('down'))})
document.addEventListener('keydown',e=>{
 if(e.key==='Escape'){e.preventDefault();if(!e.repeat)back();return}
 if(e.target.matches('input,select,textarea')&&e.code!=='ShiftRight'){if(e.key==='Enter')$('.box .green')?.click();return}
 if(e.code==='ShiftRight'||(e.key==='Shift'&&e.location===2)){if(!e.repeat){if(panel==='mods')back();else openPanel('mods')}return}
 if(!world||panel)return
 if(e.code==='F1'){e.preventDefault();if(!e.repeat)$('#hud').hidden=hiddenHud=!hiddenHud}
 if(e.code==='KeyH'&&!e.repeat)visit(world,page!=='edit')
 if(e.code==='KeyC'&&on('Zoom'))zoom(true)
 if(e.code==='Space'){e.preventDefault()}keylight(e.code.replace('Key',''),true)
})
document.addEventListener('keyup',e=>{if(e.code==='KeyC')zoom(false);keylight(e.code.replace('Key',''),false)})

let ctx,gain,musicTimer,beat=0
function music(){
 if(!ctx){ctx=new AudioContext();gain=ctx.createGain();gain.connect(ctx.destination)}
 if(playing){ctx.suspend();clearInterval(musicTimer);playing=false;return}
 ctx.resume();playing=true;gain.gain.value=S.volume/100
 function chord(){
  const notes=[[50,57,64,66,69],[47,54,57,62,69],[43,50,57,59,66],[45,52,59,61,64]][beat++%4]
  notes.forEach((v,i)=>{let osc=ctx.createOscillator(),env=ctx.createGain(),t=ctx.currentTime+i*.23;osc.frequency.value=440*2**((v-69)/12);osc.connect(env);env.connect(gain);env.gain.setValueAtTime(0,t);env.gain.linearRampToValueAtTime(.085,t+.45);env.gain.exponentialRampToValueAtTime(.0001,t+6);osc.start(t);osc.stop(t+6.1)})
 }chord();musicTimer=setInterval(chord,3750)
}
document.addEventListener('input',e=>{
 const bind=e.target.dataset.bind;if(!bind)return
 let v=e.target.type==='color'?e.target.value:+e.target.value
 if(panel.startsWith('opt:')){
 custom(catalog[panel.split(':')[1]].name)[bind]=v
 const demo=$('.demo');if(demo){if(bind==='color')demo.style.color=v;if(bind==='opacity')demo.style.background='rgba(0,0,0,'+v/100+')';if(bind==='scale')demo.style.fontSize=v/6+'px'}
 if(world){$('#main').innerHTML=hud();refreshHUD()}
 }else {S[bind]=v;backdrop();if(bind==='volume'&&gain)gain.gain.value=v/100}
 if(e.target.nextElementSibling)e.target.nextElementSibling.textContent=v+({blur:'px',zoom:'×'}[bind]||'%')
 save()
})
function swap(a,n){let k=a.indexOf(n);if(k<0)a.push(n);else a.splice(k,1)}
function valid(el){if(el.value.trim())return true;el.focus();toast(T('名前を入力してください','Please enter a name'));return false}
document.addEventListener('click',e=>{
 let b=e.target.closest('button[data-act]')
 if(!b){if(e.target===$('#overlay'))back();return}
 const a=b.dataset.act,[id,k,q]=a.split(':'),i=+k
 switch(id){
 case 'live':if(playing)music();clearPanel();openJavaGame();return
 case 'copyhost':navigator.clipboard?.writeText(S.servers[i].host).then(()=>toast(T('コピーしました','Copied'))).catch(()=>toast(T('アドレスを選択してコピーしてください','Select and copy the address')));return
 case 'back':back();return
 case 'launcher':case 'home':go(id);return
 case 'boot':if(S.version==='26.4'){if(playing)music();clearPanel();openJavaGame();return}go('home');toast('Lunar Client '+S.version+' · Web Demo');return
 case 'lang':S.lang=i?'en':'ja';break
 case 'theme':S.theme=i;if(world)world={...world,theme:i};break
 case 'slide':slide=i;$('#news').innerHTML=teaser();return
 case 'story':openPanel(['story','themes','mods'][slide]);return
 case 'switch':S[k]=!S[k];if(k==='radio'&&!S.radio&&playing)music();break
 case 'music':music();break
 case 'version':S.version=versions[i];back();break
 case 'avatar':{let val=$('#username').value;S.avatar=i;save();render();$('#username').value=val;return}
 case 'wear':S.avatar=i;break
 case 'savename':if(!valid($('#username')))return;S.name=$('#username').value.trim();back();break
 case 'createprofile':if(!valid($('#newprofile')))return;S.profiles.push({...structuredClone(P()),name:$('#newprofile').value.trim()});S.profile=S.profiles.length-1;break
 case 'profile':S.profile=i;back();break
 case 'toggle':case 'fav':{
 const n=catalog[i].name;swap(id==='toggle'?P().on:P().fav,n);save()
 if(world){$('#main').innerHTML=hud();refreshHUD()}
 if(panel==='mods'){fillMods($('#cards').scrollTop);return}break}
 case 'group':group=k;draw();return
 case 'resetmod':delete P().custom[catalog[i].name];break
 case 'resetpos':Object.values(P().custom).forEach(c=>delete c.pos);break
 case 'visit':visit(S[k][q]);return
 case 'preview':case 'finish':visit();return
 case 'edit':visit(null,true);return
 case 'create':if(!valid($('#newname')))return
 if(k==='servers'&&!serverURL($('#addr').value)){toast(T('例）play.example.com:25565','Example: play.example.com:25565'));$('#addr').focus();return}
 S[k].push({name:$('#newname').value.trim(),theme:+$('#sceneChoice').value,host:$('#addr')?.value.trim()||''});back();break
 case 'delete':S[k].splice(+q,1);if(k==='profiles'){if(+q===S.profile)S.profile=0;else if(+q<S.profile)S.profile--}back();break
 case 'snapshot':S.snapshots.unshift({date:new Date().toLocaleString(S.lang==='ja'?'ja-JP':'en-US'),p:structuredClone(P())});S.snapshots.length=Math.min(S.snapshots.length,8);toast(T('配置を記録しました','Layout saved'));break
 case 'apply':S.profiles[S.profile]={...structuredClone(S.snapshots[i].p),name:P().name};save();visit(null,true);return
 default:openPanel(a);return
 }save();render()
})
document.addEventListener('keydown',e=>{
 if(e.key!=='Tab'||!panel)return
 const focusable=$$('.box button:not([hidden]), .box input, .box select, .box a').filter(el=>el.getClientRects().length)
 const first=focusable[0],last=focusable.at(-1)
 if(e.shiftKey&&document.activeElement===first){e.preventDefault();last.focus()}
 else if(!e.shiftKey&&document.activeElement===last){e.preventDefault();first.focus()}
})
render()




