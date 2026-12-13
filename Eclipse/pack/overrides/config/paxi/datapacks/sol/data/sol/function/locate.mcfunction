execute if dimension minecraft:overworld unless entity @e[type=marker,tag=ruin] run tellraw @s {"text": "Chưa tìm được hầm. Ấn vẫn còn.", "color": "gold"}
execute unless dimension minecraft:overworld run tellraw @s {"text": "Ấn chỉ nghe tiếng đất quê nhà.", "color": "gold"}
execute if dimension minecraft:overworld if score @s td matches 2..3 if items entity @s weapon.mainhand carrot_on_a_stick[custom_data~{tdseal:1b}] at @e[tag=ruin,type=marker,limit=1] if entity @e[tag=call,type=interaction,distance=..2] run function sol:found
