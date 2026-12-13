execute if score @s hs_stage matches 6 if dimension minecraft:overworld unless score @s hs_key matches 6 run return run function ashes:nav/find_6
tellraw @s {"text":"Ấn này chỉ hoạt động khi đúng chương và đúng thế giới ghi trên vật phẩm.","color":"yellow"}
