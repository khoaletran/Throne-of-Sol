execute if score @s hs_stage matches 8 if dimension minecraft:overworld unless score @s hs_key matches 8 run return run function ashes:nav/find_8
tellraw @s {"text":"Ấn này chỉ hoạt động khi đúng chương và đúng thế giới ghi trên vật phẩm.","color":"yellow"}
