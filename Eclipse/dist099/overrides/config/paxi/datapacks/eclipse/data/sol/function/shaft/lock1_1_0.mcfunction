scoreboard players operation @s prevdial = @s step97
execute if score @s prevdial matches 0 run scoreboard players set @s step97 0
execute if score @s prevdial matches 0 run tellraw @s {"text":"Mạch ngắt. Bắt đầu lại tầng này.","color":"gold"}
execute if score @s prevdial matches 0 run fill -1 54 -122 1 54 -122 obsidian
execute if score @s prevdial matches 1 run scoreboard players set @s step97 0
execute if score @s prevdial matches 1 run tellraw @s {"text":"Mạch ngắt. Bắt đầu lại tầng này.","color":"gold"}
execute if score @s prevdial matches 1 run fill -1 54 -122 1 54 -122 obsidian
execute if score @s prevdial matches 2 run scoreboard players add @s step97 1
execute if score @s prevdial matches 2 run tellraw @s {"text":"3/3 • Đã mở bệ phía bắc.","color":"gold"}
execute if score @s prevdial matches 2 run setblock 1 54 -122 sea_lantern
