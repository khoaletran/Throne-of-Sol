data modify storage sol:landscape nav.x set value -210
execute if score #landscape td matches 1 store result storage sol:landscape nav.x int 1 run scoreboard players get #rx5 td
data modify storage sol:landscape nav.z set value 920
execute if score #landscape td matches 1 store result storage sol:landscape nav.z int 1 run scoreboard players get #rz5 td
function sol:landscape/nav5 with storage sol:landscape nav
