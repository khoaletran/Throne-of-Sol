execute unless dimension sol:tuvien run return 0
execute unless entity @s[x=-15.5,y=124.5,z=-19.5,distance=..7] run return 0
execute unless block -16 124 -20 lodestone run return 0
execute unless score @s td matches 4 run return 0
execute unless items entity @s weapon.mainhand solrpg:key_mercury[custom_data~{key0:1b}] run return 0
item replace entity @s weapon.mainhand with air
scoreboard players set @s td 5
advancement grant @s only sol:q5
playsound minecraft:block.beacon.activate master @s
particle minecraft:totem_of_undying -15.5 125 -19.5 0.35 0.4 0.35 0.05 30 normal @s
tellraw @s {"text":"Đã đặt chìa • Sao Thủy. Nhấn chuột phải vào ổ khóa lần nữa để khởi hành.","color":"gold"}
