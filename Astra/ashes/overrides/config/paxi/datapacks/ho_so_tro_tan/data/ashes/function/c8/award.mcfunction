tag @s add ast_new
scoreboard players set @s hs_stage 9
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"TRÁI ĐẤT • Mặt Trời sắp hủy các hành tinh để độc chiếm bầu trời. Giữ Tinh Cầu thứ tám, đừng giao cho hắn.","color":"gold"}
give @s paper[custom_data={hs_planet_offering:8},custom_model_data=63808,custom_name='{"text":"Tinh Cầu Trái Đất","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 8 • /trigger nap set 8","color":"aqua"}']]
tellraw @s {"text":"[ Hồ sơ tiếp theo ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
execute unless entity @s[tag=hs_epic_8] run function ashes:epic/gift/8
function ashes:helios/abbey_original
function ashes:astra/status
