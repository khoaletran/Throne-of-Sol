execute unless dimension minecraft:the_nether run tellraw @s {"text":"Hãy xin bản đồ trong Nether.","color":"yellow"}
execute if dimension minecraft:the_nether if score @s hs_route_cd matches 1.. run tellraw @s {"text":"Đợi một lát trước khi xin thêm bản đồ.","color":"gray"}
execute if dimension minecraft:the_nether unless score @s hs_route_cd matches 1.. run function ashes:side/s7/site_generate
