tag @s add ast_new
scoreboard players set @s hs_stage 6
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"GIỌNG • Nhân chứng nghe một giọng phát ra ở cả tám cổng dù chỉ có một người nói.","color":"gold"}
give @s paper[custom_data={hs_planet_offering:5},custom_model_data=63805,custom_name='{"text":"Tinh Cầu Sao Thổ","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 5 • /trigger nap set 5","color":"aqua"}']]
tellraw @s {"text":"[ Hồ sơ tiếp theo ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"QUỸ ĐẠO THỨC TỈNH • Sao Thổ","color":"aqua"}
execute unless entity @s[tag=hs_epic_5] run function ashes:epic/gift/5
tellraw @s {"text":"[ Mang Ấn về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
function ashes:astra/status
