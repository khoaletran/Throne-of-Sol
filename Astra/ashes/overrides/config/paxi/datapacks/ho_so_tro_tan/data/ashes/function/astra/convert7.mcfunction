execute store result score @s ast_count run data get entity @s SelectedItem.count
execute if score @s ast_count matches 1 run item replace entity @s weapon.mainhand with paper[custom_data={hs_planet_offering:7},custom_model_data=63807,custom_name='{"text":"Tinh Cầu Sao Hải Vương","color":"gold","italic":false}',lore=['{"text":"Mang đến bệ 7 • /trigger nap set 7","color":"aqua"}']]
