execute unless score @s hs_stage matches 5 run return run advancement revoke @s only ashes:keys/c5_kill
execute unless dimension minecraft:overworld run return run advancement revoke @s only ashes:keys/c5_kill
execute if score @s hs_key matches 5 run return 0
scoreboard players set @s hs_key 5
advancement grant @s only ashes:keys/c5_request
advancement grant @s only ashes:keys/c5_earned
function ashes:keys/c5/give
tellraw @s {"text":"Đã nhận Chìa Cổng Sao Thổ. Sổ lưu quyền mở cổng kể cả khi rơi đồ.","color":"gold"}
tellraw @s {"text":"[ Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"}}

execute if score @s hn_id matches 5 run scoreboard players set @s hn_id 0
