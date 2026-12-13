tag @s add ast_new
scoreboard players set @s td 80
advancement grant @s only sol:q80
give @s paper[custom_data={hs_planet_offering:8},custom_model_data=63808,custom_name='{"text":"Tinh Cầu Trái Đất","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 8 • /trigger nap set 8","color":"aqua"}']]
tellraw @s {"text":"Dẫn Đường chính là Mặt Trời. Hắn sẽ thiêu tám cõi để độc chiếm quyền ban ngày.","color":"gold"}
execute in minecraft:overworld at @e[tag=hub,limit=1] run setblock ~-25 ~3 ~-7 emerald_block
effect give @s darkness 7 0 true
execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0
function sol:astra/status
