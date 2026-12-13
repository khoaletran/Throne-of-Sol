advancement grant @s only ashes:solar/c4/a
scoreboard players set @s hs_a 1
tellraw @s {"text":"Đã khắc vào sổ • Bảng thông hành: Đoàn chở quặng năm đó đi theo đuốc xanh đến cổng phía đông.","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.7 1.2
execute if score @s hs_a matches 1 if score @s hs_b matches 1 if score @s hs_c matches 1 run function ashes:c4/solve

execute if score @s hn_id matches 14 run scoreboard players set @s hn_id 0
