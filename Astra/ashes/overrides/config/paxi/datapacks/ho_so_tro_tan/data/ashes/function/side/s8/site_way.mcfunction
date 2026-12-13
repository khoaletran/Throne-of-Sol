execute unless dimension minecraft:the_end run tellraw @s {"text":"Hãy xin bản đồ trong End.","color":"yellow"}
execute if dimension minecraft:the_end if score @s hs_route_cd matches 1.. run tellraw @s {"text":"Đợi một lát trước khi xin thêm bản đồ.","color":"gray"}
execute if dimension minecraft:the_end unless score @s hs_route_cd matches 1.. run function ashes:side/s8/site_generate
