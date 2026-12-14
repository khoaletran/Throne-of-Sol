scoreboard players set @s td 74
advancement grant @s only sol:q74
scoreboard players set @s nav 0
function sol:key7
tellraw @s {"text":"Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ Trái Đất tại X -25, Y 124, Z -7. Chạm lại để đi.","color":"gold"}
tellraw @s {"text":"Ngươi thật sự muốn kết thúc chuyện này... Vậy hãy cứu lấy gốc cây cổ trước khi đóa hoa tro nuốt chửng nó.","color":"gold"}

loot give @s loot sol:conquest/6
