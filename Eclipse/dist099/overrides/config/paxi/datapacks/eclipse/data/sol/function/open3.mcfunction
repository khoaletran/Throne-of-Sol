execute unless dimension sol:tuvien run return 0
execute unless entity @s[x=21.5,y=124.5,z=17.5,distance=..7] run return 0
execute unless block 21 124 17 lodestone run return 0
execute unless score @s td matches 34 run return 0
execute unless items entity @s weapon.mainhand solrpg:key_jupiter[custom_data~{key3:1b}] run return 0
item replace entity @s weapon.mainhand with air
scoreboard players set @s td 35
advancement grant @s only sol:q35
playsound minecraft:block.beacon.activate master @s
particle minecraft:totem_of_undying 21.5 125 17.5 0.35 0.4 0.35 0.05 30 normal @s
tellraw @s {"text":"Đã đặt chìa • Sao Mộc. Nhấn chuột phải vào ổ khóa lần nữa để khởi hành.","color":"gold"}
