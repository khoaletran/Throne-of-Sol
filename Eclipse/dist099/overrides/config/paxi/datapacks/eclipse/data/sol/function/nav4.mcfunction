data modify storage sol:landscape nav.x set value -820
execute if score #landscape td matches 1 store result storage sol:landscape nav.x int 1 run scoreboard players get #rx4 td
data modify storage sol:landscape nav.z set value -320
execute if score #landscape td matches 1 store result storage sol:landscape nav.z int 1 run scoreboard players get #rz4 td
function sol:landscape/nav4 with storage sol:landscape nav
