execute unless score @s hs_stage matches 3 run return run advancement revoke @s only ashes:keys/c3_kill
execute unless dimension minecraft:overworld run return run advancement revoke @s only ashes:keys/c3_kill
execute if score @s hs_key matches 3 run return 0
scoreboard players set @s hs_key 3
advancement grant @s only ashes:keys/c3_request
advancement grant @s only ashes:keys/c3_earned
function ashes:keys/c3/give
tellraw @s {"text":"Đã nhận Chìa Cổng Sao Hỏa. Sổ lưu quyền mở cổng kể cả khi rơi đồ.","color":"gold"}
tellraw @s {"text":"[ Về Tu viện ]","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/trigger ho_so set 12"}}

execute if score @s hn_id matches 3 run scoreboard players set @s hn_id 0
