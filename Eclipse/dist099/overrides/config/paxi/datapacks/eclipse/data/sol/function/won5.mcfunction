scoreboard players set @s td 54
advancement grant @s only sol:q54
scoreboard players set @s nav 0
function sol:key5
tellraw @s {"text":"Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ Sao Thiên Vương tại X -13, Y 124, Z 28. Chạm lại để đi.","color":"gold"}
tellraw @s {"text":"Lạnh quá... Nếu ngươi gặp người còn nhớ bình minh trên kia, nói với họ đừng đợi nữa.","color":"gold"}

loot give @s loot sol:conquest/5
