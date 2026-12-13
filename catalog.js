const catalog = `1.7 Visuals|Boxes
FPS|Gauge|FPS
CPS|Mouse|CPS
View Angles|Axis3d|0° / 0°
Toggle Sneak|Footprints|[Sprinting]
Zoom|ZoomIn
Hypixel|Hexagon
Hypixel BedWars|BedDouble
Height Limit|ArrowUpToLine|Y 64 / 320
Quickplay|Gamepad2
Armor Status|Shield|◆ 100%  ◆ 94%
Keystrokes|Keyboard|Keys
Coordinates|MapPin|XYZ  12  64  -128
Day Counter|CalendarDays|Day 1
Crosshair|Crosshair|+
Attack Indicator|Swords
Potion Effects|FlaskConical|Speed II  1:30
Direction HUD|Compass|NW   •   N   •   NE
Waypoints|Flag|⚑  Spawn  125m
Hit Color|Pipette
Scoreboard|ListOrdered|LUNAR  264
Titles|Type
Item Counter|Package|Blocks × 64
Potion Counter|FlaskRound|Potions × 3
Ping|Signal|24 ms
Motion Blur|Wind
Pack Organizer|FolderOpen
Chat|MessageSquare
Tab|Table
Nametag|Tag
Tooltip Preview|MessageSquareText
Scrollable Tooltips|MousePointer2
Particle Changer|Sparkles
Nick Hider|UserRoundX
Cooldowns|TimerReset|1.2 s
WorldEdit CUI|BoxSelect
Clock|Clock|Time
Stopwatch|Timer|Time
Playtime|Hourglass|Time
Memory|MemoryStick|1.4 GB
Combo|Zap|0 Combo
Reach Display|Ruler|2.75 blocks
Time Changer|Eclipse
Custom Skies|CloudMoon
Server Address|Server|Local
Saturation|Apple|20 / 20
Color Saturation|Palette
Item Physics|Orbit
TNT Countdown|TimerOff
Item Tracker|ListChecks|+16  Stone
Shiny Pots|Sparkle
3D Skins|Shirt
Glint Colorizer|Paintbrush
Momentum|Activity|0.0 m/s
Block Outline|Box
Screenshot|Camera
FOV|Scan
Fog|CloudFog
Auto Text Hotkey|Keyboard
Auto Text Actions|Text
Mumble Link|Mic
Totem Counter|Package|Totems × 2
2D Items|Square
Bossbar|PanelTop
Freelook|Eye
Speclook|ScanEye
PvP Info|Swords|Wins  0
Markers|MapPinned
Snaplook|RotateCcw
Team View|Users
Pack Display|PackageOpen|Default
Menu Blur|Blend
Minimap|Map|Map
Hitbox|BoxSelect
Lighting|Sun
Weather Changer|CloudSnow
Chunk Borders|Grid3x3
Sound Changer|Volume2
WAILA|SquareMousePointer|Snow
Hurt Cam|CameraOff
Tier Tagger|Tags
Damage Tint|Droplets
Mob Size|Scaling
Skyblock|Cloud
Item Customizer|Wrench
Horse Stats|HeartPulse|Speed  9.2
Overlay|Layers
Rewind|Rewind
Audio Subtitles|Captions
Action Bar|RectangleHorizontal
Shields|ShieldCheck
Light Overlay|Lightbulb
Kill Sounds|Music
Inventory|LayoutGrid
F3 Display|Monitor|F3  /  Local
Locator Bar|Navigation
GUI Scale|Maximize
Knockback Trainer|Move
Hypixel Stats|ChartNoAxesColumn|Stars  12
Radio|Radio
Media Player|Headphones|Lunar Radio`.split('\n').map(line=>{const [name,icon,sample]=line.split('|');return {name,icon,sample}})
const themes=['Winter','Classic','Lunar','Sakura','Sunset']
const icons=['Snowflake','Trees','Moon','Flower2','Sunset']
const colors=['#8bb6ff','#4fd9b5','#ac8eff','#ff96bc','#fdac55']
const versions=['26.4','26.3','26.2','1.21.11','1.8.9']
const profile=()=>({on:['FPS','CPS','Keystrokes','Crosshair','Coordinates','Clock','Zoom','Radio','Rewind'],fav:[],custom:{}})
const defaults={lang:'ja',theme:0,particles:true,blur:0,shade:15,volume:35,name:'Guest',avatar:0,version:'26.4',news:true,radio:true,profile:0,profiles:['Default','Arena PvP','Hypixel Skyblock','UHC'].map((name,i)=>{let p=profile();if(i)p.on.push(...[[''],['Armor Status','Combo','Ping'],['Skyblock','Item Counter'],['Day Counter','Direction HUD']][i]);return {name,...p}}),worlds:[{name:'Aurora Valley',theme:0},{name:'Cherry Grove',theme:3}],servers:[{name:'Hypixel',theme:2,host:'mc.hypixel.net'},{name:'Lunar Network',theme:1,host:'lunar.gg'}],snapshots:[]}

