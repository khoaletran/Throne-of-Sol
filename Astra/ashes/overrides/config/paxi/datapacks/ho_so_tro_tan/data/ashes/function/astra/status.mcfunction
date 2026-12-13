scoreboard players set @s ast_count 0
execute if entity @s[tag=ast1] run scoreboard players add @s ast_count 1
execute if entity @s[tag=ast2] run scoreboard players add @s ast_count 1
execute if entity @s[tag=ast3] run scoreboard players add @s ast_count 1
execute if entity @s[tag=ast4] run scoreboard players add @s ast_count 1
execute if entity @s[tag=ast5] run scoreboard players add @s ast_count 1
execute if entity @s[tag=ast6] run scoreboard players add @s ast_count 1
execute if entity @s[tag=ast7] run scoreboard players add @s ast_count 1
execute if entity @s[tag=ast8] run scoreboard players add @s ast_count 1
execute if entity @s[tag=ast_sun] run scoreboard players set @s ast_count 8
tellraw @s [{"text":"Đã nạp "},{"score":{"name":"@s","objective":"ast_count"}},{"text":"/8 • Còn thiếu (bấm khi đứng cạnh bệ)","color":"gold"}]
execute if entity @s[tag=ast_sun] run return 0
execute unless entity @s[tag=ast1] run tellraw @s {"text":"1 • Tinh Cầu Sao Thủy  -1541 102 -3","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger nap set 1"}}
execute unless entity @s[tag=ast2] run tellraw @s {"text":"2 • Tinh Cầu Sao Kim  -1529 102 -4","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger nap set 2"}}
execute unless entity @s[tag=ast3] run tellraw @s {"text":"3 • Tinh Cầu Sao Hỏa  -1525 102 9","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger nap set 3"}}
execute unless entity @s[tag=ast4] run tellraw @s {"text":"4 • Tinh Cầu Sao Mộc  -1549 102 -11","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger nap set 4"}}
execute unless entity @s[tag=ast5] run tellraw @s {"text":"5 • Tinh Cầu Sao Thổ  -1520 102 -14","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger nap set 5"}}
execute unless entity @s[tag=ast6] run tellraw @s {"text":"6 • Tinh Cầu Sao Thiên Vương  -1547 102 21","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger nap set 6"}}
execute unless entity @s[tag=ast7] run tellraw @s {"text":"7 • Tinh Cầu Sao Hải Vương  -1508 102 11","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger nap set 7"}}
execute unless entity @s[tag=ast8] run tellraw @s {"text":"8 • Tinh Cầu Trái Đất  -1543 102 8","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger nap set 8"}}
