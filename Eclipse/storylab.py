from pathlib import Path
import shutil
r=Path('Eclipse')
t=r/'TestStory'
shutil.copytree(r/'cache99/RpgTest/mods',t/'mods',dirs_exist_ok=True)
shutil.copyfile(r/'Test099/mods/probe.jar',t/'mods/probe.jar')
shutil.copytree(r/'storybuild/overrides',t,dirs_exist_ok=True)
shutil.copytree(r/'Test099/saves/Review99',t/'saves/Review99',dirs_exist_ok=True)
(t/'args99.txt').write_text((r/'Test099/args99.txt').read_text().replace('Test099','TestStory'))
(t/'probe.txt').write_text((r/'storytest.txt').read_text().replace('wait 160','wait 160\nastra 2\nscoreboard players set #astra_mode td 2\nadvancement revoke @s only sol:side7\nwait 35').replace('scoreboard players set @s td 0','scoreboard players set @s td 0\nwait 15'))
with (t/'options.txt').open('a') as f:f.write('\npauseOnLostFocus:false\nrenderDistance:6\nsimulationDistance:5\nmaxFps:40\nguiScale:3\n')
