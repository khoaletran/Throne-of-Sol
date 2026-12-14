scoreboard players set @s td 4
advancement grant @s only sol:q4
scoreboard players set @s nav 0
function sol:key0
tellraw @s {"text":"Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ Sao Thủy tại X -16, Y 124, Z -20. Chạm lại để đi.","color":"gold"}
tellraw @s {"text":"Hắn lại gửi người mới tới... Cầm chìa đi, rồi tự hỏi xem lưỡi chuông biến đi đâu rồi.","color":"gold"}

loot give @s loot sol:conquest/3
