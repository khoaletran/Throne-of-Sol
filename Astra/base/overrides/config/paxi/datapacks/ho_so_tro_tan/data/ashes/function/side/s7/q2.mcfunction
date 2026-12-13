execute unless score @s hs_side7 matches 1 run tellraw @s {"text":"Hãy đọc lời dẫn trong đúng di tích trước khi chọn.","color":"gray"}
execute if score @s hs_side7 matches 1 run tellraw @s {"text":"Lời giải đúng. Bây giờ hãy hạ boss bản địa.","color":"green"}
execute if score @s hs_side7 matches 1 run scoreboard players set @s hs_side7 2
