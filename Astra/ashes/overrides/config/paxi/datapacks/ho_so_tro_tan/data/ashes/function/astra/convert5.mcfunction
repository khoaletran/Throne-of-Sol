execute store result score @s ast_count run data get entity @s SelectedItem.count
execute if score @s ast_count matches 1 run item replace entity @s weapon.mainhand with paper[custom_data={hs_planet_offering:5},custom_model_data=63805,custom_name='{"text":"Tinh Cầu Sao Thổ","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 5 • /trigger nap set 5","color":"aqua"}']]
