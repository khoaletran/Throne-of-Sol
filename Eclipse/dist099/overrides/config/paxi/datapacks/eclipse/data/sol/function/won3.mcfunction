scoreboard players set @s td 34
advancement grant @s only sol:q34
scoreboard players set @s nav 0
function sol:key3
tellraw @s {"text":"Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ Sao Mộc tại X 21, Y 124, Z 17. Chạm lại để đi.","color":"gold"}
tellraw @s {"text":"Lửa của Ngài đang tắt... đừng để kẻ gác sét nói với ngươi tên thật của Ngài...","color":"gold"}

loot give @s loot sol:conquest/4
