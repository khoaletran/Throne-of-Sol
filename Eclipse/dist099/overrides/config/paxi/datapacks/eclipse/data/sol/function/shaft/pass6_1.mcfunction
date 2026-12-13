setblock -3 54 -128 ladder[facing=south]
scoreboard players set @s step97 0
scoreboard players set @s depth97 2
function sol:shaft/floor6_2
tellraw @s {"text":"Thang mở tại X-3 Z−128. Bám thang và đi về phía nam khi chạm đáy.","color":"gold"}
