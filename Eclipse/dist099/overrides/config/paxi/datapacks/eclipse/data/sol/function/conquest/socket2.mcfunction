execute unless dimension sol:tuvien run return 0
setblock 25 124 -6 lodestone
execute positioned 25.5 125.4 -5.5 unless entity @e[type=text_display,tag=sol_socket2,distance=..1] run summon text_display ~ ~ ~ {Tags:["sol_socket2"],billboard:"center",text:'{"text":"3 • Sao Hỏa","color":"gold","bold":true}'}
