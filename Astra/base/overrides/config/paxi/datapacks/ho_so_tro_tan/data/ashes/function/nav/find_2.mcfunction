kill @e[type=minecraft:armor_stand,tag=hn_tmp,distance=..2,limit=1,sort=nearest]
summon minecraft:armor_stand ~ ~ ~ {Tags:["hn_tmp"],Invisible:1b,Marker:1b,NoGravity:1b,Silent:1b,Invulnerable:1b}
loot replace entity @e[type=minecraft:armor_stand,tag=hn_tmp,distance=..2,limit=1,sort=nearest] weapon.mainhand loot ashes:keys/c2
data remove storage ashes:nav target
data modify storage ashes:nav target set from entity @e[type=minecraft:armor_stand,tag=hn_tmp,distance=..2,limit=1,sort=nearest] HandItems[0].components."minecraft:map_decorations"."+"
item replace entity @e[type=minecraft:armor_stand,tag=hn_tmp,distance=..2,limit=1,sort=nearest] weapon.mainhand with minecraft:air
kill @e[type=minecraft:armor_stand,tag=hn_tmp,distance=..2,limit=1,sort=nearest]
execute unless data storage ashes:nav target.x run return run tellraw @s {"text":"Quanh đây chưa tìm thấy Tàn tích đại dương. Đi sang vùng khác rồi thử lại. Ấn không mất.","color":"yellow"}
execute unless data storage ashes:nav target.z run return 0
execute store result score @s hn_x run data get storage ashes:nav target.x 1
execute store result score @s hn_z run data get storage ashes:nav target.z 1
scoreboard players set @s hn_id 2
item replace entity @s weapon.mainhand with minecraft:air
advancement grant @s only ashes:keys/c2_request
tellraw @s {"text":"Đã đặt waypoint · Tàn tích đại dương | Sao Kim","color":"gold"}
tellraw @s [{"text":"Tọa độ X/Z: ","color":"gray"},{"score":{"name":"@s","objective":"hn_x"}},{"text":" / "},{"score":{"name":"@s","objective":"hn_z"}}]
tellraw @s {"text":"[ Tắt waypoint ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 23"}}
