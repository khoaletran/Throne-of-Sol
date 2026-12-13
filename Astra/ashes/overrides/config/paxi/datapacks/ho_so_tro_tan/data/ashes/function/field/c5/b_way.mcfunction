execute unless dimension aether:the_aether run tellraw @s {"text":"Hãy xin bản đồ trong Aether.","color":"yellow"}
execute if dimension aether:the_aether if score @s hs_route_cd matches 1.. run tellraw @s {"text":"Đợi một lát trước khi xin thêm bản đồ.","color":"gray"}
execute if dimension aether:the_aether unless score @s hs_route_cd matches 1.. run function ashes:field/c5/b_generate
