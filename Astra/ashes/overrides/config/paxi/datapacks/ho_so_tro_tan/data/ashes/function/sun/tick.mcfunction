execute unless entity @a[distance=..38,scores={hs_stage=9}] run return 0
execute store result score @s hs_sun_hp run data get entity @s Health 10
execute store result score @s hs_sun_max run attribute @s minecraft:generic.max_health get 10
scoreboard players operation @s hs_sun_hp *= #pct hs_sun_hp
scoreboard players operation @s hs_sun_hp /= @s hs_sun_max
execute if score @s hs_sun_hp matches ..33 unless score @s hs_sun_phase matches 1 run function ashes:helios/phase_two
scoreboard players add @s hs_sun_clock 1
execute if score @s hs_sun_hp matches 34.. if score @s hs_sun_clock matches 160 run function ashes:sun/warn
execute if score @s hs_sun_hp matches 34.. if score @s hs_sun_clock matches 184 run function ashes:sun/warn
execute if score @s hs_sun_hp matches 34.. if score @s hs_sun_clock matches 200.. run function ashes:sun/impact
execute if score @s hs_sun_hp matches ..33 if score @s hs_sun_clock matches 112 run function ashes:sun/warn
execute if score @s hs_sun_hp matches ..33 if score @s hs_sun_clock matches 136 run function ashes:sun/warn
execute if score @s hs_sun_hp matches ..33 if score @s hs_sun_clock matches 152 run function ashes:sun/impact
execute if score @s hs_sun_hp matches ..33 if score @s hs_sun_clock matches 153.. run scoreboard players set @s hs_sun_clock 0
