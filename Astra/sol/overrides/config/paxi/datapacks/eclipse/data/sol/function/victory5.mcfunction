tag @s add ast_new
scoreboard players set @s td 60
advancement grant @s only sol:q60
give @s paper[custom_data={hs_planet_offering:6},custom_model_data=63806,custom_name='{"text":"Tinh Cầu Sao Thiên Vương","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 6 • /trigger nap set 6","color":"aqua"}']]
tellraw @s {"text":"Mỗi lần đèn ấy sáng, một làng quên mất bình minh.","color":"gold"}
execute in minecraft:overworld at @e[tag=hub,limit=1] run setblock ~-13 ~3 ~28 emerald_block
function sol:astra/status
