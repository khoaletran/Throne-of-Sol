tag @s add ast_new
scoreboard players set @s hs_stage 3
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"ẤN • Cùng một dấu sáng có trên lời mời và hòm tịch thu Tinh Cầu.","color":"gold"}
give @s paper[custom_data={hs_planet_offering:2},custom_model_data=63802,custom_name='{"text":"Tinh Cầu Sao Kim","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 2 • /trigger nap set 2","color":"aqua"}']]
tellraw @s {"text":"[ Hồ sơ tiếp theo ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"QUỸ ĐẠO THỨC TỈNH • Sao Kim","color":"aqua"}
execute unless entity @s[tag=hs_epic_2] run function ashes:epic/gift/2
tellraw @s {"text":"[ Mang Ấn về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
function ashes:astra/status
