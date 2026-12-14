execute unless dimension sol:tuvien run return 0
setblock -16 124 -20 lodestone
execute positioned -15.5 125.4 -19.5 unless entity @e[type=text_display,tag=sol_socket0,distance=..1] run summon text_display ~ ~ ~ {Tags:["sol_socket0"],billboard:"center",text:'{"text":"1 • Sao Thủy","color":"gold","bold":true}'}
