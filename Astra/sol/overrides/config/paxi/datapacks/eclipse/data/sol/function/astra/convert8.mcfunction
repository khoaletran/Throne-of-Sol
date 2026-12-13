execute store result score @s ast_count run data get entity @s SelectedItem.count
execute if score @s ast_count matches 1 run item replace entity @s weapon.mainhand with paper[custom_data={hs_planet_offering:8},custom_model_data=63808,custom_name='{"text":"Tinh Cầu Trái Đất","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 8 • /trigger nap set 8","color":"aqua"}']]
