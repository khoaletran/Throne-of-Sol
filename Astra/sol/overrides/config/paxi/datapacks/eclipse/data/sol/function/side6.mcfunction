advancement grant @s only sol:side6
scoreboard players add @s essence 2
give @s enchanted_golden_apple
tellraw @s {"text":"Mảnh thư • Có tiếng thở sau lớp kính.","color":"gold"}
execute unless entity @e[tag=exile6,distance=..64] positioned ~5 ~ ~ run summon cataclysm:coralssus ~ ~1 ~ {Tags:["exile6"],PersistenceRequired:1b}
