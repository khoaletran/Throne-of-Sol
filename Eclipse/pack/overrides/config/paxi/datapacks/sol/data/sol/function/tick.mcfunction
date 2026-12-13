execute unless score #ready td matches 1 run function sol:setup
execute unless score #ready td matches 1 run effect give @a resistance 5 4 true
execute if score #ready td matches 1 as @a at @s unless score @s td matches 0.. run function sol:start
scoreboard players enable @a tdmenu
execute as @a[scores={tdmenu=1..}] at @s run function sol:menu
execute as @a[scores={use_td=1..}] at @s run function sol:locate
scoreboard players reset @a[scores={use_td=1..}] use_td
execute as @a at @s as @e[type=interaction,distance=..7] if data entity @s interaction run function sol:touch
execute in sol:thuy as @e[tag=keeper,type=awakened:overseer,limit=1] at @s run function sol:pulse
scoreboard players add #time bell 1
execute if score #time bell matches 20.. run function sol:second
execute if score #time bell matches 5 run function sol:scan
execute if score #time bell matches 15 run function sol:scan
