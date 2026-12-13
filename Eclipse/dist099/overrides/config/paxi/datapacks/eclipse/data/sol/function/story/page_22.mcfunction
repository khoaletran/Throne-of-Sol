tellraw @s {"text":"Hồi Âm • Sao Hỏa","color":"gold"}
execute if score @s td matches 26.. run tellraw @s {"text":"Sổ Trinh Sát • Mọi người về nhà đều buộc cờ đỏ ở tay trái để không lạc nhau trong bão bụi. Hôm cổng bắc bị cát chôn, chỉ còn cổng nam mở — chúng tôi đi theo hàng cờ mới do sứ giả Tu Viện cắm lại.","color":"gold"}
execute if score @s td matches 27.. run tellraw @s {"text":"Bia Đội Cứu Hộ • Đợi mãi không thấy đoàn quay về. Sau cơn bão, chúng tôi lần theo hàng cờ mới ấy — chúng không dẫn về làng. Mọi lá cờ đều bị khâu ngược, chỉ thẳng về một mái nhà duy nhất: cửa quay lại Tu Viện.","color":"gold"}
execute if score @s td matches 28.. run tellraw @s {"text":"Bia Dưới Giếng Băng • Mạch nước duy nhất còn sót là khối băng cổ cạnh bia này.","color":"gold"}
execute if entity @s[advancements={sol:side2=true}] run tellraw @s ["",{"text":"[Thư của Miên] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger solstory set 32"}}]
execute if score @s td matches 30.. run tellraw @s ["",{"text":"[Lời chứng] ","color":"yellow","clickEvent":{"action":"run_command","value":"/trigger solstory set 42"}},{"text":"[Dẫn Đường] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger solstory set 52"}}]
tellraw @s ["",{"text":"[Mục lục] ","color":"gray","clickEvent":{"action":"run_command","value":"/trigger solstory set 6"}}]
