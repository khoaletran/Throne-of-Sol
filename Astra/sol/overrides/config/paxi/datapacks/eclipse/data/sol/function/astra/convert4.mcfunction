execute store result score @s ast_count run data get entity @s SelectedItem.count
execute if score @s ast_count matches 1 run item replace entity @s weapon.mainhand with paper[custom_data={hs_planet_offering:4},custom_model_data=63804,custom_name='{"text":"Tinh Cầu Sao Mộc","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 4 • /trigger nap set 4","color":"aqua"}']]
