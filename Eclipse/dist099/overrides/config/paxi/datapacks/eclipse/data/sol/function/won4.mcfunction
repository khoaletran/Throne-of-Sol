scoreboard players set @s td 44
advancement grant @s only sol:q44
scoreboard players set @s nav 0
function sol:key4
tellraw @s {"text":"Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ Sao Thổ tại X 11, Y 124, Z 28. Chạm lại để đi.","color":"gold"}
tellraw @s {"text":"Khoảng khuyết trên vành đai... vừa khít với khung đèn trên đầu ngươi ở Tu Viện đấy.","color":"gold"}

loot give @s loot sol:conquest/4
