advancement grant @s only sol:side2
scoreboard players add @s essence 1
give @s solrpg:bloodline_essence 1
give @s solrpg:mien_letter_3 1
give @s saddle
execute unless entity @e[tag=exile2,distance=..64] positioned ~5 ~ ~ run summon cataclysm:ignited_revenant ~ ~1 ~ {Tags:["exile2"],PersistenceRequired:1b}
tellraw @s {"text":"Thư của Miên (3/8) • Mẹ ơi, hôm nay con suýt lạc trong bão cát. Con đi theo hàng cờ đỏ ven đường, đi mãi mới nhận ra ai đó đã khâu ngược hết vải cờ — chúng cứ dắt con quay vòng lại cánh cổng cũ. Con phải xé một góc áo làm dấu riêng để đi tiếp.","color":"aqua"}
