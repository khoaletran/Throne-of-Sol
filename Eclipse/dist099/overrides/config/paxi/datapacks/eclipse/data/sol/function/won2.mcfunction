scoreboard players set @s td 24
advancement grant @s only sol:q24
scoreboard players set @s nav 0
function sol:key2
tellraw @s {"text":"Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ Sao Hỏa tại X 25, Y 124, Z -6. Chạm lại để đi.","color":"gold"}
tellraw @s {"text":"Con thú gục xuống, đầu vẫn quay về phía nam — hướng cánh cổng chưa bao giờ mở lại.","color":"gold"}

loot give @s loot sol:conquest/3
