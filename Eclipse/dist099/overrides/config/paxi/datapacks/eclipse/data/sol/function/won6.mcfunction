scoreboard players set @s td 64
advancement grant @s only sol:q64
scoreboard players set @s nav 0
function sol:key6
tellraw @s {"text":"Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ Sao Hải Vương tại X -24, Y 124, Z 14. Chạm lại để đi.","color":"gold"}
tellraw @s {"text":"Khoan đã... ánh mắt ngươi không giống tay sai của hắn... Nếu ngươi thật sự định dừng hắn lại... hãy cầm lấy chìa và lắng nghe Nữ Chúa.","color":"gold"}

loot give @s loot sol:conquest/5
