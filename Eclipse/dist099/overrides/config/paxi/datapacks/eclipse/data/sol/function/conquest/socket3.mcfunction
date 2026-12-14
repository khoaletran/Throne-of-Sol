execute unless dimension sol:tuvien run return 0
setblock 21 124 17 lodestone
execute positioned 21.5 125.4 17.5 unless entity @e[type=text_display,tag=sol_socket3,distance=..1] run summon text_display ~ ~ ~ {Tags:["sol_socket3"],billboard:"center",text:'{"text":"4 • Sao Mộc","color":"gold","bold":true}'}
