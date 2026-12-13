tag @s add ast_new
scoreboard players set @s hs_stage 7
scoreboard players set @s hs_a 0
scoreboard players set @s hs_b 0
scoreboard players set @s hs_c 0
scoreboard players set @s hs_open 0
tag @s remove hs_in_site
tellraw @s {"text":"VANG • Mỗi lần Tinh Cầu rời Hộ Vệ, một tiếng chuông khác tắt. Tinh Cầu là neo nối hành tinh với quỹ đạo.","color":"gold"}
give @s paper[custom_data={hs_planet_offering:6},custom_model_data=63806,custom_name='{"text":"Tinh Cầu Sao Thiên Vương","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 6 • /trigger nap set 6","color":"aqua"}']]
tellraw @s {"text":"[ Hồ sơ tiếp theo ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 1"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
tellraw @s {"text":"QUỸ ĐẠO THỨC TỈNH • Sao Thiên Vương","color":"aqua"}
execute unless entity @s[tag=hs_epic_6] run function ashes:epic/gift/6
tellraw @s {"text":"[ Mang Ấn về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
function ashes:astra/status
