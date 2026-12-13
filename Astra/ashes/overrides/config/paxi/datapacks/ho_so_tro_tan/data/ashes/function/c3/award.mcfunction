tag @s add ast_new
scoreboard players set @s hs_stage 4
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"LỆNH • Bản gốc ra lệnh cắt quỹ đạo, không ra lệnh cứu hộ. Tên người ký đã bị cạo.","color":"gold"}
give @s paper[custom_data={hs_planet_offering:3},custom_model_data=63803,custom_name='{"text":"Tinh Cầu Sao Hỏa","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 3 • /trigger nap set 3","color":"aqua"}']]
tellraw @s {"text":"[ Hồ sơ tiếp theo ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"QUỸ ĐẠO THỨC TỈNH • Sao Hỏa","color":"aqua"}
execute unless entity @s[tag=hs_epic_3] run function ashes:epic/gift/3
tellraw @s {"text":"[ Mang Ấn về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
function ashes:astra/status
