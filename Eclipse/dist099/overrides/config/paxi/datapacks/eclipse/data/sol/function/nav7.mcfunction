data modify storage sol:landscape nav.x set value -1100
execute if score #landscape td matches 1 store result storage sol:landscape nav.x int 1 run scoreboard players get #rx7 td
data modify storage sol:landscape nav.z set value 620
execute if score #landscape td matches 1 store result storage sol:landscape nav.z int 1 run scoreboard players get #rz7 td
function sol:landscape/nav7 with storage sol:landscape nav
