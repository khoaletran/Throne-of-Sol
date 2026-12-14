execute unless dimension sol:tuvien run return 0
execute unless entity @s[x=11.5,y=124.5,z=28.5,distance=..7] run return 0
execute unless block 11 124 28 lodestone run return 0
execute unless score @s td matches 44 run return 0
execute unless items entity @s weapon.mainhand solrpg:key_saturn[custom_data~{key4:1b}] run return 0
item replace entity @s weapon.mainhand with air
scoreboard players set @s td 45
advancement grant @s only sol:q45
playsound minecraft:block.beacon.activate master @s
particle minecraft:totem_of_undying 11.5 125 28.5 0.35 0.4 0.35 0.05 30 normal @s
tellraw @s {"text":"Đã đặt chìa • Sao Thổ. Nhấn chuột phải vào ổ khóa lần nữa để khởi hành.","color":"gold"}
