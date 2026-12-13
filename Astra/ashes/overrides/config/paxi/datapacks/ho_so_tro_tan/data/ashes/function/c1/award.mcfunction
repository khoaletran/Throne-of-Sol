tag @s add ast_new
scoreboard players set @s hs_stage 2
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"GIỜ • Nhật thực bắt đầu ngay sau khi người dẫn đường đặt tay lên khóa.","color":"gold"}
give @s paper[custom_data={hs_planet_offering:1},custom_model_data=63801,custom_name='{"text":"Tinh Cầu Sao Thủy","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 1 • /trigger nap set 1","color":"aqua"}']]
tellraw @s {"text":"[ Hồ sơ tiếp theo ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"QUỸ ĐẠO THỨC TỈNH • Sao Thủy","color":"aqua"}
execute unless entity @s[tag=hs_epic_1] run function ashes:epic/gift/1
tellraw @s {"text":"[ Mang Ấn về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
function ashes:astra/status
