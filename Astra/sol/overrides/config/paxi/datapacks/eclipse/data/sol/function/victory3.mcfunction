tag @s add ast_new
scoreboard players set @s td 40
advancement grant @s only sol:q40
give @s paper[custom_data={hs_planet_offering:4},custom_model_data=63804,custom_name='{"text":"Tinh Cầu Sao Mộc","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 4 • /trigger nap set 4","color":"aqua"}']]
tellraw @s {"text":"Tên ta vừa được đọc thì sấm lìa tháp.","color":"gold"}
execute in minecraft:overworld at @e[tag=hub,limit=1] run setblock ~21 ~3 ~17 emerald_block
function sol:astra/status
