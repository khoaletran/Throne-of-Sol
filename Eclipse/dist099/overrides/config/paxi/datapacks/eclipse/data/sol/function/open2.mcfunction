execute unless dimension sol:tuvien run return 0
execute unless entity @s[x=25.5,y=124.5,z=-5.5,distance=..7] run return 0
execute unless block 25 124 -6 lodestone run return 0
execute unless score @s td matches 24 run return 0
execute unless items entity @s weapon.mainhand solrpg:key_mars[custom_data~{key2:1b}] run return 0
item replace entity @s weapon.mainhand with air
scoreboard players set @s td 25
advancement grant @s only sol:q25
playsound minecraft:block.beacon.activate master @s
particle minecraft:totem_of_undying 25.5 125 -5.5 0.35 0.4 0.35 0.05 30 normal @s
tellraw @s {"text":"Đã đặt chìa • Sao Hỏa. Nhấn chuột phải vào ổ khóa lần nữa để khởi hành.","color":"gold"}
