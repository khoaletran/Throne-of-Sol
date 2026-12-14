item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 6
scoreboard players set @s td 53
advancement grant @s only sol:q53
tellraw @s {"text":"Bia đá • Đèn lam tắt rồi, đèn đỏ cũng tắt rồi. Chỉ còn lại màu trắng của tuyết.","color":"gold"}

execute if entity @e[tag=ruin5,tag=sol_v2,limit=1] run tellraw @s {"text": "Tu Viện Đêm Trắng • Mang lửa Lam về Đài Lam rồi mang lửa Ấm về Đài Bình Minh.", "color": "gold"}
