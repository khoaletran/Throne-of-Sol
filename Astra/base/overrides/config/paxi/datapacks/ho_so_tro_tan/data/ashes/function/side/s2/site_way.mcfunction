execute unless dimension minecraft:overworld run tellraw @s {"text":"Hãy xin bản đồ trong Overworld.","color":"yellow"}
execute if dimension minecraft:overworld if score @s hs_route_cd matches 1.. run tellraw @s {"text":"Đợi một lát trước khi xin thêm bản đồ.","color":"gray"}
execute if dimension minecraft:overworld unless score @s hs_route_cd matches 1.. run function ashes:side/s2/site_generate
