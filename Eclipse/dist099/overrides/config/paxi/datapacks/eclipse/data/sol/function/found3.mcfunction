item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 4
scoreboard players set @s td 33
advancement grant @s only sol:q33
tellraw @s {"text":"Bia đá • Lửa trên đá này không phải sét trời — là tro từ lò Tu Viện.","color":"gold"}

execute if entity @e[tag=ruin3,tag=sol_v2,limit=1] run tellraw @s {"text": "Điện Tro Sấm • Chạm trụ 1, trụ 2 rồi trở về đây trong 25 giây.", "color": "gold"}
