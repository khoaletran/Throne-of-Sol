execute unless dimension sol:tuvien run return 0
setblock 16 124 -20 lodestone
execute positioned 16.5 125.4 -19.5 unless entity @e[type=text_display,tag=sol_socket1,distance=..1] run summon text_display ~ ~ ~ {Tags:["sol_socket1"],billboard:"center",text:'{"text":"2 • Sao Kim","color":"gold","bold":true}'}
