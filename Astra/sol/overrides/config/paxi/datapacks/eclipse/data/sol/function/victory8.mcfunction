scoreboard players set @s td 81
advancement grant @s only sol:q81

tellraw @s {"text":"Chuông ngân ở tám nơi cùng lúc. Không còn ai giữ hộ ngày mai.","color":"gold"}

execute unless entity @s[tag=ast_core] run give @s echo_shard[custom_model_data=63809,custom_data={hs_sun_core:1b,dawn:1b},custom_name='{"text":"Lõi Mặt Trời","color":"gold"}']
tag @s add ast_core
