scoreboard players set @s td 10
advancement grant @s only sol:q9
give @s echo_shard[custom_data={tdbadge:1b},custom_name='{"text":"Huy hiệu I • Thủy"}']
give @s paper[custom_name='{"text":"Ta từng gửi một tiếng. Kẻ giữ hộ đã lấy cả lưỡi chuông."}']
execute in minecraft:overworld at @e[tag=hub,type=marker,limit=1] run setblock ~-7 ~1 ~-9 emerald_block
tellraw @s {"text": "Hộ Vệ • Ta từng gửi một tiếng. Kẻ giữ hộ đã lấy cả lưỡi chuông. Trụ đông đưa ngươi về.", "color": "gold"}
