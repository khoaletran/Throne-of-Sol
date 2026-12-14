execute unless dimension sol:tuvien run return 0
setblock -25 124 -7 lodestone
execute positioned -24.5 125.4 -6.5 unless entity @e[type=text_display,tag=sol_socket7,distance=..1] run summon text_display ~ ~ ~ {Tags:["sol_socket7"],billboard:"center",text:'{"text":"8 • Trái Đất","color":"gold","bold":true}'}
