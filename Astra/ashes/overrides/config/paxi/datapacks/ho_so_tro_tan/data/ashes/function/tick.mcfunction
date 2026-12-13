execute as @a[tag=!ast_new,scores={hs_stage=9..}] run tag @s add ast_sun
tag @a add ast_new
execute as @a[tag=!ast_sun] at @s if dimension unbound:low_sun run function ashes:helios/abbey_original
scoreboard players enable @a nap
execute as @a[scores={nap=1..}] at @s run function ashes:astra/dispatch
scoreboard players reset @a[scores={nap=1..}] nap
execute as @a[tag=!hs_started] run function ashes:first_join
execute as @a[tag=hs_tu_vien] at @s if dimension ashes:archive run function ashes:hub/tick
execute as @a[tag=hs_tu_vien] at @s unless dimension ashes:archive unless dimension unbound:low_sun run tag @s remove hs_tu_vien
scoreboard players enable @a ho_so
scoreboard players enable @a ho_giai
scoreboard players enable @a hs_side
scoreboard players remove @a[scores={hs_route_cd=1..}] hs_route_cd 1
execute as @a at @s if score @s hs_side matches 1..46 run function ashes:side/act
scoreboard players set @a[scores={hs_side=1..}] hs_side 0
execute as @a at @s if score @s ho_so matches 1..25 run function ashes:act
execute as @a at @s if score @s ho_giai matches 1..3 run function ashes:check
scoreboard players set @a[scores={ho_so=1..}] ho_so 0
scoreboard players set @a[scores={ho_so=..-1}] ho_so 0
scoreboard players set @a[scores={ho_giai=1..}] ho_giai 0
scoreboard players set @a[scores={ho_giai=..-1}] ho_giai 0
execute in unbound:low_sun positioned 0 224 0 as @e[type=awakened:arbiter,tag=hs_c9,distance=..56] at @s run function ashes:sun/tick
execute in unbound:mercury positioned 0 210 0 as @e[type=awakened:overseer,tag=hs_c1,distance=..52] at @s run function ashes:elite/c1/tick
execute in unbound:venus positioned 0 210 0 as @e[type=awakened:leviathan,tag=hs_c2,distance=..52] at @s run function ashes:elite/c2/tick
execute in unbound:mars positioned 0 198 0 as @e[type=awakened:archevoker,tag=hs_c3,distance=..52] at @s run function ashes:elite/c3/tick
execute in unbound:jupiter positioned 0 218 0 as @e[type=cataclysm:ignis,tag=hs_c4,distance=..52] at @s run function ashes:elite/c4/tick
execute in unbound:saturn positioned 0 218 0 as @e[type=cataclysm:maledictus,tag=hs_c5,distance=..52] at @s run function ashes:elite/c5/tick
execute in unbound:uranus positioned 0 218 0 as @e[type=cataclysm:the_harbinger,tag=hs_c6,distance=..52] at @s run function ashes:elite/c6/tick
execute in unbound:neptune positioned 0 218 0 as @e[type=cataclysm:ender_guardian,tag=hs_c7,distance=..52] at @s run function ashes:elite/c7/tick
execute in minecraft:overworld positioned 32768 291 0 as @e[type=awakened:varkos,tag=hs_c8,distance=..52] at @s run function ashes:elite/c8/tick
execute as @a[tag=hs_in_site] at @s if dimension unbound:mercury positioned 0 210 0 if entity @s[distance=..85] run function ashes:c1/scan
execute as @a[tag=hs_in_site] at @s if dimension unbound:venus positioned 0 210 0 if entity @s[distance=..85] run function ashes:c2/scan
execute as @a[tag=hs_in_site] at @s if dimension unbound:mars positioned 0 198 0 if entity @s[distance=..85] run function ashes:c3/scan
execute as @a[tag=hs_in_site] at @s if dimension unbound:jupiter positioned 0 218 0 if entity @s[distance=..85] run function ashes:c4/scan
execute as @a[tag=hs_in_site] at @s if dimension unbound:saturn positioned 0 218 0 if entity @s[distance=..85] run function ashes:c5/scan
execute as @a[tag=hs_in_site] at @s if dimension unbound:uranus positioned 0 218 0 if entity @s[distance=..85] run function ashes:c6/scan
execute as @a[tag=hs_in_site] at @s if dimension unbound:neptune positioned 0 218 0 if entity @s[distance=..85] run function ashes:c7/scan
execute as @a[tag=hs_in_site] at @s if dimension minecraft:overworld positioned 32768 291 0 if entity @s[distance=..85] run function ashes:c8/scan
execute as @a[tag=hs_in_site] at @s if dimension unbound:low_sun positioned 0 224 0 if entity @s[distance=..85] run function ashes:c9/scan
execute as @a[tag=hs_in_site] at @s if dimension minecraft:overworld positioned 32768 291 0 unless entity @s[distance=..100] run tag @s remove hs_in_site
execute as @a[tag=hs_tu_vien,tag=ast_sun,scores={hs_stage=9..}] at @s if dimension unbound:low_sun positioned -192 226 0 if entity @s[distance=..80] run function ashes:helios/abbey_tick
execute as @a[tag=hs_tu_vien,tag=ast_sun,scores={hs_stage=9..}] at @s if dimension ashes:archive run function ashes:helios/abbey
execute as @a[tag=hs_in_site,scores={hs_stage=1}] at @s if dimension unbound:mercury run function ashes:planet/1/weather
execute as @a[tag=hs_in_site,scores={hs_stage=2}] at @s if dimension unbound:venus run function ashes:planet/2/weather
execute as @a[tag=hs_in_site,scores={hs_stage=3}] at @s if dimension unbound:mars run function ashes:planet/3/weather
execute as @a[tag=hs_in_site,scores={hs_stage=4}] at @s if dimension unbound:jupiter run function ashes:planet/4/weather
execute as @a[tag=hs_in_site,scores={hs_stage=5}] at @s if dimension unbound:saturn run function ashes:planet/5/weather
execute as @a[tag=hs_in_site,scores={hs_stage=6}] at @s if dimension unbound:uranus run function ashes:planet/6/weather
execute as @a[tag=hs_in_site,scores={hs_stage=7}] at @s if dimension unbound:neptune run function ashes:planet/7/weather
execute as @a[tag=hs_in_site,scores={hs_stage=8}] at @s if dimension minecraft:overworld positioned 32768 291 0 if entity @s[distance=..95] run function ashes:planet/8/weather

execute as @a[scores={hn_use=1..}] at @s run function ashes:nav/use
scoreboard players add #nav hn_wayphase 1
execute if score #nav hn_wayphase matches 10.. as @a[scores={hn_id=1..}] at @s run function ashes:nav/render
execute if score #nav hn_wayphase matches 10.. run scoreboard players set #nav hn_wayphase 0
