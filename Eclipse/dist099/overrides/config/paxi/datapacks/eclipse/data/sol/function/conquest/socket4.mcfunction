execute unless dimension sol:tuvien run return 0
setblock 11 124 28 lodestone
execute positioned 11.5 125.4 28.5 unless entity @e[type=text_display,tag=sol_socket4,distance=..1] run summon text_display ~ ~ ~ {Tags:["sol_socket4"],billboard:"center",text:'{"text":"5 • Sao Thổ","color":"gold","bold":true}'}
