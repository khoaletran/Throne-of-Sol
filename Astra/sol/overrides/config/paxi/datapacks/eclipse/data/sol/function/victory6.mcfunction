tag @s add ast_new
scoreboard players set @s td 70
advancement grant @s only sol:q70
give @s paper[custom_data={hs_planet_offering:7},custom_model_data=63807,custom_name='{"text":"Tinh Cầu Sao Hải Vương","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 7 • /trigger nap set 7","color":"aqua"}']]
tellraw @s {"text":"Ta nghe bảy tiếng gọi đi, chưa một tiếng quay về.","color":"gold"}
execute in minecraft:overworld at @e[tag=hub,limit=1] run setblock ~-24 ~3 ~14 emerald_block
function sol:astra/status
