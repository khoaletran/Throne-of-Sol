advancement grant @s only sol:side0
scoreboard players add @s essence 2
give @s iron_ingot 8
tellraw @s {"text":"Mảnh thư • Mẹ ơi, bóng con vẫn đứng ở ngoài trưa.","color":"gold"}
execute unless entity @e[tag=exile0,distance=..64] positioned ~5 ~ ~ run summon cataclysm:amethyst_crab ~ ~1 ~ {Tags:["exile0"],PersistenceRequired:1b}
