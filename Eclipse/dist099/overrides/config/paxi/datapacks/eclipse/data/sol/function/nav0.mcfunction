data modify storage sol:landscape nav.x set value 384
execute if score #landscape td matches 1 store result storage sol:landscape nav.x int 1 run scoreboard players get #rx0 td
data modify storage sol:landscape nav.z set value 128
execute if score #landscape td matches 1 store result storage sol:landscape nav.z int 1 run scoreboard players get #rz0 td
function sol:landscape/nav0 with storage sol:landscape nav
