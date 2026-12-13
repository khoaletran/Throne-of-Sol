from pathlib import Path as P
import shutil
t=P('Astra/QA').resolve(); src=P('Eclipse/Test096').resolve()
for d in ['mods','saves/Strata']:shutil.copytree(src/d,t/d,dirs_exist_ok=True,ignore=shutil.ignore_patterns("session.lock"))
shutil.copytree('Astra/sol/overrides',t,dirs_exist_ok=True,ignore=shutil.ignore_patterns("session.lock"))
(t/'args.txt').write_text((src/'args.txt').read_text().replace(src.as_posix(),t.as_posix()))
with (t/'options.txt').open('a') as a:a.write('pauseOnLostFocus:false\nrenderDistance:6\nsimulationDistance:5\nmaxFps:40\nguiScale:3\n')
(t/'probe.txt').write_text("""wait 70
dismiss
gamemode creative
time set noon
weather clear
clear @s
tag @s remove ast_sun
scoreboard players set @s td 9
function sol:victory0
function sol:key0
function sol:seal0
give @s paper
give @s tripwire_hook
give @s carrot_on_a_stick
give @s paper[custom_model_data=63809]
give @s echo_shard[custom_model_data=63809]
give @s echo_shard
clean
show
wait 20
bag
wait 12
shot
dismiss
execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~-16 ~4 ~-18 180 22
wait 40
shot
summon item ~ ~1 ~-1 {Item:{id:"minecraft:paper",count:1,components:{"minecraft:custom_model_data":63801}},PickupDelay:300s}
wait 15
shot
item replace entity @s weapon.mainhand with paper[custom_data={hs_planet_offering:1},custom_model_data=63801]
function sol:touch/gate1
execute unless entity @s[tag=ast1] run say WRONG_OK
function sol:touch/gate0
function sol:touch/gate0
execute if entity @s[tag=ast1,scores={ast_count=1}] run say FIRST_OK
wait 18
shot
""",encoding='utf8')

