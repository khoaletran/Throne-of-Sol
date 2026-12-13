advancement grant @s only ashes:solar/c5/a
scoreboard players set @s hs_a 1
tellraw @s {"text":"Đã khắc vào sổ • Bia tập xướng: Lời thề thật có ba nhịp, riêng nhịp cuối luôn là tên người nói.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c5/solve

execute if score @s hn_id matches 15 run scoreboard players set @s hn_id 0
