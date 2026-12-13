from pathlib import Path as P
import shutil
t=P('Astra/QB').resolve();src=P('Lab').resolve()
for d in ['mods','saves/SecondSeed']:shutil.copytree(src/d,t/d,dirs_exist_ok=True,ignore=shutil.ignore_patterns('session.lock'))
shutil.copyfile('Eclipse/Test096/mods/probe.jar',t/'mods/probe.jar')
shutil.copytree('Astra/ashes/overrides',t,dirs_exist_ok=True)
(t/'args.txt').write_text((src/'args.txt').read_text().replace(src.as_posix(),t.as_posix())+'\n"--width"\n"1280"\n"--height"\n"720"\n')
with (t/'options.txt').open('a') as a:a.write('pauseOnLostFocus:false\nrenderDistance:6\nsimulationDistance:5\nmaxFps:35\nguiScale:3\n')
(t/'probe.txt').write_text("""wait 75
dismiss
gamemode creative
clear @s
scoreboard players set @s hs_stage 1
tag @s remove ast_sun
function ashes:keys/c1/map
function ashes:keys/c1/give
function ashes:c1/award
give @s goat_horn
give @s tripwire_hook
give @s paper
give @s goat_horn[custom_model_data=63819]
give @s goat_horn[custom_model_data=63820]
give @s echo_shard[custom_model_data=63809]
function ashes:helios/abbey_original
wait 70
clean
show
gamemode survival
bag
wait 12
shot
dismiss
gamemode creative
tp @s -1541 103 -1 180 25
wait 20
shot
item replace entity @s weapon.mainhand with paper[custom_data={hs_planet_offering:1},custom_model_data=63801]
trigger nap set 2
wait 8
execute unless entity @s[tag=ast1] run say WRONG_OK
trigger nap set 1
wait 8
execute if entity @s[tag=ast1,scores={ast_count=1}] run say FIRST_OK
shot
""",encoding='utf8')
