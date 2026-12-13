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
function javaHelp(){return box('Lunar Client · Java 26.4',
 row(I('Puzzle')+'Local Game View','26.4 · Fabric')+
 info(T('この PC で専用 MOD「Local Game View」を入れた Lunar Client 26.4 を起動し、ゲームを最小化せずに下のボタンを押してください。','Start Lunar Client 26.4 with the Local Game View mod on this PC. Leave the game window unminimized.'))+
 info(T('新しいタブでこの PC のプレイヤーが開きます。「ゲーム画面を開く」を押し、Singleplayer または Multiplayer を選びます。','A new tab opens the local player on this computer. Choose ゲーム画面を開く, then Singleplayer or Multiplayer.'))+
 '<a class="linkbtn green" href="http://127.0.0.1:48764/player" target="_blank" rel="noopener noreferrer">'+I('Play')+T('この PC のプレイヤーを開く','Open player on this PC')+'</a>'+
 info(T('接続先は 127.0.0.1 です。ゲームの映像や操作は公開サイトに送信されません。専用 MOD のない端末では HUD プレビューを利用できます。','The player uses 127.0.0.1. Video and input stay local. You can preview the HUD without the mod.'))+
 action('worlds',T('HUD プレビュー','HUD preview'),'Monitor'))}
