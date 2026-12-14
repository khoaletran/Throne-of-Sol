data modify storage sol:landscape nav.x set value 720
execute if score #landscape td matches 1 store result storage sol:landscape nav.x int 1 run scoreboard players get #rx3 td
data modify storage sol:landscape nav.z set value 430
execute if score #landscape td matches 1 store result storage sol:landscape nav.z int 1 run scoreboard players get #rz3 td
function sol:landscape/nav3 with storage sol:landscape nav
