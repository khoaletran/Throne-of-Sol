execute if dimension unbound:mercury run return run function ashes:planet/leave
execute if dimension unbound:venus run return run function ashes:planet/leave
execute if dimension unbound:mars run return run function ashes:planet/leave
execute if dimension unbound:jupiter run return run function ashes:planet/leave
execute if dimension unbound:saturn run return run function ashes:planet/leave
execute if dimension unbound:uranus run return run function ashes:planet/leave
execute if dimension unbound:neptune run return run function ashes:planet/leave
execute if dimension minecraft:overworld positioned 32768 291 0 if entity @s[distance=..92] run return run function ashes:planet/leave
execute if dimension unbound:low_sun positioned 0 224 0 if entity @s[distance=..92] run return run function ashes:planet/leave
execute unless dimension ashes:archive run tellraw @s {"text":"Bạn đang ở ngoài hồ sơ chiến dịch.","color":"gray"}
execute if dimension ashes:archive run effect give @s minecraft:slow_falling 180 0 true
execute if dimension ashes:archive in minecraft:overworld run tp @s 0.5 302 0.5
execute if dimension ashes:archive in minecraft:overworld run spreadplayers 0 0 0 16 false @s
tag @s remove hs_in_site
tag @s remove hs_tu_vien
execute if dimension unbound:low_sun positioned -192 226 0 if entity @s[distance=..80] run function ashes:planet/leave
