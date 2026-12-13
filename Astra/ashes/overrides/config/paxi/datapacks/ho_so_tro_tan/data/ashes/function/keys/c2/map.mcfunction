execute unless dimension minecraft:overworld run return run tellraw @s {"text":"Phải xin ấn tại Overworld.","color":"yellow"}
execute if score @s hs_key matches 2 run return run tellraw @s {"text":"Chìa đã lấy. Hãy đi cổng tại Tu viện.","color":"green"}
execute if items entity @s inventory.* minecraft:goat_horn[minecraft:custom_data~{hs_nav:2}] run return run tellraw @s {"text":"Đã có ấn này trong túi. Cầm lên và bấm chuột phải.","color":"yellow"}
execute if items entity @s hotbar.* minecraft:goat_horn[minecraft:custom_data~{hs_nav:2}] run return run tellraw @s {"text":"Đã có ấn ở thanh nhanh. Cầm lên và bấm chuột phải.","color":"yellow"}
execute if items entity @s weapon.offhand minecraft:goat_horn[minecraft:custom_data~{hs_nav:2}] run return run tellraw @s {"text":"Đã có ấn. Chuyển sang tay chính và bấm chuột phải.","color":"yellow"}
execute if score @s hs_route_cd matches 1.. run return run tellraw @s {"text":"Chờ vài giây trước khi xin thêm ấn.","color":"yellow"}
scoreboard players set @s hs_route_cd 80
give @s minecraft:goat_horn[minecraft:custom_model_data=63818,minecraft:custom_data={hs_nav:2},minecraft:instrument="minecraft:feel_goat_horn",minecraft:custom_name="{\"text\":\"Ấn Dẫn Đường • Sao Kim • Tàn tích đại dương\",\"color\":\"gold\",\"italic\":false}",minecraft:lore=["{\"text\":\"Chuột phải để tạo waypoint · dùng một lần\",\"color\":\"gray\",\"italic\":false}"]]
tellraw @s {"text":"Cầm ấn ở tay chính và bấm chuột phải để đánh dấu Tàn tích đại dương.","color":"aqua"}
