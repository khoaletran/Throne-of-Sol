scoreboard players set @s td 80
advancement grant @s only sol:q80
give @s echo_shard[custom_data={medal7:1b},custom_name='{"text":"Huy hiệu • Trái Đất","color":"gold","italic":false}',custom_model_data=808]
tellraw @s {"text":"Dẫn Đường chính là Mặt Trời. Hắn sẽ thiêu tám cõi để độc chiếm quyền ban ngày.","color":"gold"}
execute in sol:tuvien at @e[tag=hub,limit=1] run setblock ~-25 ~3 ~-7 emerald_block
effect give @s darkness 7 0 true
execute in sol:tuvien at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0
execute unless score #p8 td matches 1 unless score #p8 bell matches 1.. run function sol:begin/p8
scoreboard players set @s transit 9
kill @e[tag=cohort7,distance=..96]
