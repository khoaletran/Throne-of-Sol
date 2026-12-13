execute unless dimension deeperdarker:otherside run tellraw @s {"text":"Hãy xin bản đồ trong Otherside.","color":"yellow"}
execute if dimension deeperdarker:otherside if score @s hs_route_cd matches 1.. run tellraw @s {"text":"Đợi một lát trước khi xin thêm bản đồ.","color":"gray"}
execute if dimension deeperdarker:otherside unless score @s hs_route_cd matches 1.. run function ashes:field/c6/b_generate
