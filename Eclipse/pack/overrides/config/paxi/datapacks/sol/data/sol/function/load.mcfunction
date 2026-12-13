scoreboard objectives add td dummy
scoreboard objectives add race dummy
scoreboard objectives add nav dummy
scoreboard objectives add xx dummy
scoreboard objectives add zz dummy
scoreboard objectives add heat dummy
scoreboard objectives add tdmenu trigger
scoreboard objectives add bell dummy
scoreboard objectives add use_td minecraft.used:minecraft.carrot_on_a_stick
execute unless score #hub td matches 1 in minecraft:overworld run forceload add -17 -17 17 17
execute unless score #ruin td matches 1 in minecraft:overworld run forceload add 372 116 396 140
execute unless score #port td matches 1 in sol:thuy run forceload add -10 -10 10 10
execute unless score #inn td matches 1 in sol:thuy run forceload add 62 14 82 34
execute unless score #kiln td matches 1 in sol:thuy run forceload add 132 -36 156 -12
execute unless score #mine td matches 1 in sol:thuy run forceload add 205 5 227 27
execute unless score #court td matches 1 in sol:thuy run forceload add 281 -23 327 23
execute unless score #oasis td matches 1 in sol:thuy run forceload add 103 79 121 97
scoreboard players set #k td 384
scoreboard players set #l td 128
