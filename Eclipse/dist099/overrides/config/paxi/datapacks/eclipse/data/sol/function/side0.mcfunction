advancement grant @s only sol:side0
scoreboard players add @s essence 1
give @s solrpg:bloodline_essence 1
give @s solrpg:mien_letter_1 1
give @s iron_ingot 8
execute unless entity @e[tag=exile0,distance=..64] positioned ~5 ~ ~ run summon cataclysm:amethyst_crab ~ ~1 ~ {Tags:["exile0"],PersistenceRequired:1b}
tellraw @s {"text":"Thư của Miên (1/8) • Mẹ ơi, con kẹt lại Sao Thủy mất rồi. Trưa nay đứng dưới mái đá, con đếm được hai cái bóng dưới chân mình — một cái đi theo con, một cái vẫn đứng yên nhìn về phía cổng Tu Viện. Mẹ nhớ để phần cơm chiều nhé.","color":"aqua"}
