advancement grant @s only sol:side2
scoreboard players add @s essence 2
give @s saddle
tellraw @s {"text":"Mảnh thư • Cờ phía đông bị khâu trái.","color":"gold"}
execute unless entity @e[tag=exile2,distance=..64] positioned ~5 ~ ~ run summon cataclysm:ignited_revenant ~ ~1 ~ {Tags:["exile2"],PersistenceRequired:1b}
