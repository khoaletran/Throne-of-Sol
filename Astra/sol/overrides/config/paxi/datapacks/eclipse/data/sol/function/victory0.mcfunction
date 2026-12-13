tag @s add ast_new
scoreboard players set @s td 10
advancement grant @s only sol:q10
give @s paper[custom_data={hs_planet_offering:1},custom_model_data=63801,custom_name='{"text":"Tinh Cầu Sao Thủy","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 1 • /trigger nap set 1","color":"aqua"}']]
tellraw @s {"text":"Ta gửi một tiếng. Kẻ giữ hộ lấy cả lưỡi chuông.","color":"gold"}
execute in minecraft:overworld at @e[tag=hub,limit=1] run setblock ~-16 ~3 ~-20 emerald_block
function sol:astra/status
