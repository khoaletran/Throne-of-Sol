execute unless dimension sol:tuvien run return 0
execute unless entity @s[x=-23.5,y=124.5,z=14.5,distance=..7] run return 0
execute unless block -24 124 14 lodestone run return 0
execute unless score @s td matches 64 run return 0
execute unless items entity @s weapon.mainhand solrpg:key_neptune[custom_data~{key6:1b}] run return 0
item replace entity @s weapon.mainhand with air
scoreboard players set @s td 65
advancement grant @s only sol:q65
playsound minecraft:block.beacon.activate master @s
particle minecraft:totem_of_undying -23.5 125 14.5 0.35 0.4 0.35 0.05 30 normal @s
tellraw @s {"text":"Đã đặt chìa • Sao Hải Vương. Nhấn chuột phải vào ổ khóa lần nữa để khởi hành.","color":"gold"}
