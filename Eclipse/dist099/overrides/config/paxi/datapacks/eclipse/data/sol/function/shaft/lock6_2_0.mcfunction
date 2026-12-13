scoreboard players operation @s prevdial = @s step97
execute if score @s prevdial matches 0 unless score #gust bell matches 11..15 run tellraw @s {"text":"Chờ tín hiệu đổi gió.","color":"gold"}
execute if score @s prevdial matches 0 if score #gust bell matches 11..15 run scoreboard players add @s step97 1
execute if score @s prevdial matches 0 if score #gust bell matches 11..15 run tellraw @s {"text":"1/2 • Đúng nhịp.","color":"gold"}
execute if score @s prevdial matches 0 if score #gust bell matches 11..15 run setblock -1 32 -122 sea_lantern
execute if score @s prevdial matches 1 run scoreboard players set @s step97 0
execute if score @s prevdial matches 1 run tellraw @s {"text":"Mạch ngắt. Bắt đầu lại tầng này.","color":"gold"}
execute if score @s prevdial matches 1 run fill -1 32 -122 1 32 -122 obsidian
