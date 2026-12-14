advancement grant @s only sol:side6
scoreboard players add @s essence 1
give @s solrpg:bloodline_essence 1
give @s solrpg:mien_letter_7 1
give @s enchanted_golden_apple
execute unless entity @e[tag=exile6,distance=..64] positioned ~5 ~ ~ run summon cataclysm:coralssus ~ ~1 ~ {Tags:["exile6"],PersistenceRequired:1b}
tellraw @s {"text":"Thư của Miên (7/8) • Mẹ ơi, ở dưới lớp kính xanh này có tiếng thở rất khẽ, như tiếng đại dương đang hấp hối. Con tìm thấy lối quay về Trái Đất rồi! Nhưng chân con đau quá, đèn lồng cũng chỉ còn một đốm lửa bằng hạt đậu. Con sẽ ráng đi nốt chặng cuối này. Đợi con nhé mẹ.","color":"aqua"}
