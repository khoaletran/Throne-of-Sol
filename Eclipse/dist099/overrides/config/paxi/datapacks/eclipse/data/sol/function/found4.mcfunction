item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 5
scoreboard players set @s td 43
advancement grant @s only sol:q43
tellraw @s {"text":"Bia đá • Khoảng trống trên vành đai không phải thiên thạch đục — mà là vết cắt tròn đều.","color":"gold"}

execute if entity @e[tag=ruin4,tag=sol_v2,limit=1] run tellraw @s {"text": "Lăng Vành Khuyết • Xoay hai vòng cho cả hai tia sáng hướng Đông.", "color": "gold"}
