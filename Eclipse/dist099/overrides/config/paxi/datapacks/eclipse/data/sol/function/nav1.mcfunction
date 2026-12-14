data modify storage sol:landscape nav.x set value -480
execute if score #landscape td matches 1 store result storage sol:landscape nav.x int 1 run scoreboard players get #rx1 td
data modify storage sol:landscape nav.z set value 256
execute if score #landscape td matches 1 store result storage sol:landscape nav.z int 1 run scoreboard players get #rz1 td
function sol:landscape/nav1 with storage sol:landscape nav
