scoreboard players operation @s prevdial = @s step97
execute if score @s prevdial matches 0 run scoreboard players set @s step97 0
execute if score @s prevdial matches 0 run tellraw @s {"text":"Mạch ngắt. Bắt đầu lại tầng này.","color":"gold"}
execute if score @s prevdial matches 0 run fill -1 32 -122 1 32 -122 obsidian
execute if score @s prevdial matches 1 unless score #gust bell matches 1..5 run tellraw @s {"text":"Chờ tín hiệu đổi gió.","color":"gold"}
execute if score @s prevdial matches 1 if score #gust bell matches 1..5 run scoreboard players add @s step97 1
execute if score @s prevdial matches 1 if score #gust bell matches 1..5 run tellraw @s {"text":"2/2 • Đã mở bệ phía bắc.","color":"gold"}
execute if score @s prevdial matches 1 if score #gust bell matches 1..5 run setblock 0 32 -122 sea_lantern
