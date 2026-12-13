scoreboard players set @s hs_stage 8
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"DÒNG CHỜ • Bảy quỹ đạo nằm trong hàng đợi tiêu hủy. Dòng kế tiếp mang tên Trái Đất.","color":"gold"}
give @s minecraft:paper[minecraft:custom_name="{\"text\":\"Huy hiệu Sao Hải Vương\",\"color\":\"gold\"}",minecraft:lore=["{\"text\":\"Di vật Sổ Hành Hương\",\"color\":\"gray\",\"italic\":false}"]]
tellraw @s {"text":"[ Hồ sơ tiếp theo ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"QUỸ ĐẠO THỨC TỈNH • Sao Hải Vương","color":"aqua"}
execute unless entity @s[tag=hs_epic_7] run function ashes:epic/gift/7
tellraw @s {"text":"[ Mang Ấn về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
