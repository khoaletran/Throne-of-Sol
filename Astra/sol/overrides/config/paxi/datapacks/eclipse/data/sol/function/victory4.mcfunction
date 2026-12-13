tag @s add ast_new
scoreboard players set @s td 50
advancement grant @s only sol:q50
give @s paper[custom_data={hs_planet_offering:5},custom_model_data=63805,custom_name='{"text":"Tinh Cầu Sao Thổ","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 5 • /trigger nap set 5","color":"aqua"}']]
tellraw @s {"text":"Lỗ trên vành vừa khít ngọn đèn Tu viện.","color":"gold"}
execute in minecraft:overworld at @e[tag=hub,limit=1] run setblock ~11 ~3 ~28 emerald_block
function sol:astra/status
