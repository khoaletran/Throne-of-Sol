tag @s add ast_new
scoreboard players set @s td 20
advancement grant @s only sol:q20
give @s paper[custom_data={hs_planet_offering:2},custom_model_data=63802,custom_name='{"text":"Tinh Cầu Sao Kim","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 2 • /trigger nap set 2","color":"aqua"}']]
tellraw @s {"text":"Hắn cân cả phần nước đã bốc hơi.","color":"gold"}
execute in minecraft:overworld at @e[tag=hub,limit=1] run setblock ~16 ~3 ~-20 emerald_block
function sol:astra/status
