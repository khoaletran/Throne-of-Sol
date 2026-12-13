execute unless dimension twilightforest:twilight_forest run tellraw @s {"text":"Hãy xin bản đồ trong Twilight Forest.","color":"yellow"}
execute if dimension twilightforest:twilight_forest if score @s hs_route_cd matches 1.. run tellraw @s {"text":"Đợi một lát trước khi xin thêm bản đồ.","color":"gray"}
execute if dimension twilightforest:twilight_forest unless score @s hs_route_cd matches 1.. run function ashes:side/s4/site_generate
