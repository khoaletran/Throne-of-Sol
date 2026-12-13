scoreboard players add @s hn_it 1
scoreboard players operation @s hn_div = @s hn_sd
scoreboard players operation @s hn_div /= @s hn_sq
scoreboard players operation @s hn_div += @s hn_sq
scoreboard players operation @s hn_div /= #two hn_it
execute if score @s hn_div >= @s hn_sq run return 1
scoreboard players operation @s hn_sq = @s hn_div
execute if score @s hn_it matches ..17 run function ashes:nav/sqrt
