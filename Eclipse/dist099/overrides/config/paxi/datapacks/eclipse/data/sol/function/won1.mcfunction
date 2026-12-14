scoreboard players set @s td 14
advancement grant @s only sol:q14
scoreboard players set @s nav 0
function sol:key1
tellraw @s {"text":"Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ Sao Kim tại X 16, Y 124, Z -20. Chạm lại để đi.","color":"gold"}
tellraw @s {"text":"Chìa đã gỉ vì mưa axit... cũng như lời thề của kẻ sai ngươi đi vậy.","color":"gold"}

loot give @s loot sol:conquest/3
