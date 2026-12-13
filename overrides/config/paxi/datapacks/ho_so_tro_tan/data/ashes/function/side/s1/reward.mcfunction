scoreboard players set @s hs_side1 4
tellraw @s {"text":"Lối đò đã sáng. Vảy rồng là chiến lợi phẩm, không phải bằng chứng buộc tội cả bầy.","color":"green"}
give @s minecraft:lingering_potion[minecraft:potion_contents={potion:"minecraft:fire_resistance"}] 2
experience add @s 5 levels
advancement grant @s only ashes:solar/side/s1_done
