execute unless dimension sol:tuvien run return 0
setblock -13 124 28 lodestone
execute positioned -12.5 125.4 28.5 unless entity @e[type=text_display,tag=sol_socket5,distance=..1] run summon text_display ~ ~ ~ {Tags:["sol_socket5"],billboard:"center",text:'{"text":"6 • Sao Thiên Vương","color":"gold","bold":true}'}
