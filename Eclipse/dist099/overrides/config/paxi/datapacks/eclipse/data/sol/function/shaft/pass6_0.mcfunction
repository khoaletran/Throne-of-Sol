setblock 3 76 -128 ladder[facing=south]
scoreboard players set @s step97 0
scoreboard players set @s depth97 1
function sol:shaft/floor6_1
tellraw @s {"text":"Thang mở tại X3 Z−128. Bám thang và đi về phía nam khi chạm đáy.","color":"gold"}
