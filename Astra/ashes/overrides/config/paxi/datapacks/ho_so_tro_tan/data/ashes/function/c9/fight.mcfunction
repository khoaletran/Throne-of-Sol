execute unless entity @s[tag=ast_sun] run return run function ashes:astra/status
execute unless score @s hs_open matches 1 run tellraw @s {"text":"Cổng còn khóa.","color":"yellow"}
execute if score @s hs_open matches 1 unless dimension unbound:low_sun run tellraw @s {"text":"Hãy qua cổng tới Mặt Trời trước.","color":"yellow"}
execute if score @s hs_open matches 1 if dimension unbound:low_sun unless score #planet9 hs_wait matches 1 run tellraw @s {"text":"Đợi khu đổ bộ sẵn sàng.","color":"yellow"}
execute if score @s hs_open matches 1 if score #planet9 hs_wait matches 1 if dimension unbound:low_sun positioned 0 224 0 if entity @s[distance=..7] run function ashes:c9/spawn
execute if score @s hs_open matches 1 if score #planet9 hs_wait matches 1 if dimension unbound:low_sun positioned 0 224 0 unless entity @s[distance=..7] run tellraw @s {"text":"Hãy đứng sát đài giữa khu đánh boss.","color":"gray"}
