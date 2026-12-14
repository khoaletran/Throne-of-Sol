execute in sol:tuvien run spawnpoint @s 0 121 7 180
tag @s add sol_started
tag @s add abbey_born
scoreboard players set @s td 0
scoreboard players set @s race 0
scoreboard players set @s nav 0
advancement grant @s only sol:spawn_abbey
execute unless entity @s[tag=starter_kit] run function sol:starter_kit
