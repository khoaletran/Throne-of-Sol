data modify storage sol:landscape nav.x set value 970
execute if score #landscape td matches 1 store result storage sol:landscape nav.x int 1 run scoreboard players get #rx6 td
data modify storage sol:landscape nav.z set value -610
execute if score #landscape td matches 1 store result storage sol:landscape nav.z int 1 run scoreboard players get #rz6 td
function sol:landscape/nav6 with storage sol:landscape nav
