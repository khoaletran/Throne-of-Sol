item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 3
scoreboard players set @s td 23
advancement grant @s only sol:q23
tellraw @s {"text":"Bia đá • Cờ đỏ đã rách, nhưng thú canh vẫn nhớ mùi gió quê nhà.","color":"gold"}

execute if entity @e[tag=ruin2,tag=sol_v2,limit=1] run tellraw @s {"text": "Thành Lũy Cờ Rách • Kéo ba cờ đỏ và hạ các toán phục kích.", "color": "gold"}
