$execute if score #$(d)_$(x)_$(z) district matches 1 run return 0
$execute unless score #$(d)_$(x)_$(z)x district matches 1.. store result score #$(d)_$(x)_$(z)x district run random value 84..299
$execute unless score #$(d)_$(x)_$(z)z district matches 1.. store result score #$(d)_$(x)_$(z)z district run random value 84..299
$scoreboard players operation #x district += #$(d)_$(x)_$(z)x district
$scoreboard players operation #z district += #$(d)_$(x)_$(z)z district
execute if score #z district matches -319..319 if score #x district matches -319..319 run return 0
execute if dimension minecraft:overworld if score #z district matches -319..319 if score #x district matches 1280..1920 run return 0
execute store result storage sol:field arg.u int 1 run scoreboard players get #x district
execute store result storage sol:field arg.v int 1 run scoreboard players get #z district
function sol:wild/near with storage sol:field arg
