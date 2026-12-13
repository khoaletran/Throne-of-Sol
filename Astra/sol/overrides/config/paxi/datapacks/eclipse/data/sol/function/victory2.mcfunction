tag @s add ast_new
scoreboard players set @s td 30
advancement grant @s only sol:q30
give @s paper[custom_data={hs_planet_offering:3},custom_model_data=63803,custom_name='{"text":"Tinh Cầu Sao Hỏa","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 3 • /trigger nap set 3","color":"aqua"}']]
tellraw @s {"text":"Những lá cờ về nhà đều trỏ tới một mái.","color":"gold"}
execute in minecraft:overworld at @e[tag=hub,limit=1] run setblock ~25 ~3 ~-6 emerald_block
function sol:astra/status
