function serverURL(host){
 const parts=host.trim().split(':')
 if(parts.length>2||parts[0].length>253||!parts[0].split('.').every(v=>/^[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?$/i.test(v)))return ''
 if(parts.length===2&&(!/^\d{1,5}$/.test(parts[1])||+parts[1]<1||+parts[1]>65535))return ''
 const args=new URLSearchParams({serverAddress:parts[0]})
 if(parts[1])args.set('serverPort',String(+parts[1]))
 return 'lunarclient://play?'+args
}
function joinDialog(i){
 const s=S.servers[i],url=serverURL(s.host)
 return box(esc(s.name),row(I('Server')+'<strong class="hostname">'+esc(s.host)+'</strong>')+
 (url?info(T('この PC の Lunar Client に接続先を渡します。対応バージョンの選択やログインはアプリで行います。','Open this server through the installed Lunar Client. Select a supported version and sign in there.'))+
 `<a class="linkbtn green" href="${esc(url)}">${I('Play',18)}${T('Lunar Client で参加','Join with Lunar Client')}</a>`+info(T('アプリが開かない場合は、アドレスをコピーして Java 版の「ダイレクト接続」に貼り付けてください。','If the app does not open, copy the address into Direct Connection in Java Edition.'))+btn('copyhost:'+i,T('アドレスをコピー','Copy address'),'Copy'):info(T('サーバーアドレスを確認して再登録してください。','Check the address and add this server again.')))+action('visit:servers:'+i,T('HUD のプレビュー','Preview HUD'),'Move'))
}
function javaHelp(){return box('KazuClient · Java 26.4',
 row(I('Puzzle')+'Local Game View','26.4 · Fabric')+
 info(T('この PC で専用 MOD 入りの Lunar Client 26.4 を起動しておきます。ゲームは最小化せず、メニューの「Java 26.4 に接続」を押してください。','Keep Lunar Client 26.4 with Local Game View running on this PC. Leave it unminimized and choose Connect to Java 26.4.'))+
 info(T('初回はブラウザでローカルネットワークへのアクセスを許可します。ゲーム画面が出たら Singleplayer または Multiplayer を選びます。','Allow local network access when prompted. Choose Singleplayer or Multiplayer in the game.'))+
 info(T('接続先はこの PC の 127.0.0.1 です。ゲーム画面と操作は Render に送信されません。音声はこの PC で再生されます。','Video and input stay on your PC at 127.0.0.1. Audio plays locally.'))+
 done('live',T('Java 26.4 に接続','Connect to Java 26.4'),'Play')+
 '<a class="linkbtn" href="./region.html">'+I('Map',18)+T('ゲストで地形を編集','Guest terrain editor')+'</a>'+
 '<a class="linkbtn" href="./java25.html">'+I('FileSearch',18)+T('iPad · ZIP で起動テスト','iPad · Test startup from ZIP')+'</a>'+
 '<a class="linkbtn" href="./jar.html">'+I('FileSearch',18)+T('JAR と端末の確認（起動不可）','Check JAR and device · test only')+'</a>')}
