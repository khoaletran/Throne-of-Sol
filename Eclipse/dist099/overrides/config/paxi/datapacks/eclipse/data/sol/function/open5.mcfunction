execute unless dimension sol:tuvien run return 0
execute unless entity @s[x=-12.5,y=124.5,z=28.5,distance=..7] run return 0
execute unless block -13 124 28 lodestone run return 0
execute unless score @s td matches 54 run return 0
execute unless items entity @s weapon.mainhand solrpg:key_uranus[custom_data~{key5:1b}] run return 0
item replace entity @s weapon.mainhand with air
scoreboard players set @s td 55
advancement grant @s only sol:q55
playsound minecraft:block.beacon.activate master @s
particle minecraft:totem_of_undying -12.5 125 28.5 0.35 0.4 0.35 0.05 30 normal @s
tellraw @s {"text":"Đã đặt chìa • Sao Thiên Vương. Nhấn chuột phải vào ổ khóa lần nữa để khởi hành.","color":"gold"}
