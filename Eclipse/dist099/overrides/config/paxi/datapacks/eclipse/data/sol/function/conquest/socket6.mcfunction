execute unless dimension sol:tuvien run return 0
setblock -24 124 14 lodestone
execute positioned -23.5 125.4 14.5 unless entity @e[type=text_display,tag=sol_socket6,distance=..1] run summon text_display ~ ~ ~ {Tags:["sol_socket6"],billboard:"center",text:'{"text":"7 • Sao Hải Vương","color":"gold","bold":true}'}
