execute unless entity @s[tag=ast_sun] run return run function ashes:astra/status
scoreboard players set @s hs_open 1
tellraw @s {"text":"Hợp lý. Phong ấn đã mở. Đến đài giữa sân khi sẵn sàng.","color":"green"}
tellraw @s {"text":"[ Mở trận boss ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 4"},"hoverEvent":{"action":"show_text","contents":"Bấm để chọn"}}
