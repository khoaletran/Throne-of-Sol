effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 execute unless items entity @s container.* solrpg:planet_seal_venus[custom_data~{tr_seal:2}] unless items entity @s weapon.offhand solrpg:planet_seal_venus[custom_data~{tr_seal:2}] run give @s solrpg:planet_seal_venus[custom_data={tr_seal:2},custom_name='{"text":"Ấn Hành Tinh • Bến Hổ Phách","italic":false,"color":"aqua"}',lore=['{"text":"Chuột phải đổi hướng làng / đền","italic":false}']]
 title @s actionbar {"translate":"solrpg.dp.travel.land1.5","color":"gold"}
execute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7
title @s title {"translate":"solrpg.dp.travel.land1.7","color":"gold"}
title @s actionbar {"translate":"solrpg.dp.travel.land1.8","color":"gold"}
title @s actionbar {"translate":"solrpg.dp.travel.land1.9","color":"gold"}
execute if score @s race matches 8 run title @s actionbar {"translate":"solrpg.dp.travel.land1.10","color":"aqua"}
