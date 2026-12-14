data modify storage sol:landscape nav.x set value 192
execute if score #landscape td matches 1 store result storage sol:landscape nav.x int 1 run scoreboard players get #rx2 td
data modify storage sol:landscape nav.z set value -640
execute if score #landscape td matches 1 store result storage sol:landscape nav.z int 1 run scoreboard players get #rz2 td
function sol:landscape/nav2 with storage sol:landscape nav
