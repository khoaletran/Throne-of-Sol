from pathlib import Path
import sys,shutil
r=Path('Eclipse');t=r/'Test099';old=r/'Test097'
t.mkdir(exist_ok=True)
world=sys.argv[1]
s=t/'saves'/world
if not s.exists():
 s.mkdir(parents=True)
 sys.path.insert(0,'.deps')
 import nbtlib as n
 a=n.load('StudioSource/level.dat');d=a['Data'];d.pop('Player',None)
 d['GameType']=n.Int(1);d['LevelName']=n.String(world)
 d['DataPacks']['Enabled']=n.List[n.String]([n.String(x) for x in ('vanilla','mod_data','mod/yungsapi:locate_replacer','eclipse')])
 d['WorldGenSettings']['dimensions'].pop('sol:thuy',None)
 a.save(s/'level.dat')
shutil.copytree(old/'mods',t/'mods',dirs_exist_ok=True)
shutil.copytree(r/('storybuild' if '--story-build' in sys.argv else 'dist099' if (r/'dist099/manifest.json').exists() else 'dist098')/'overrides',t,dirs_exist_ok=True)
for jar in (r/'jars99').glob('*.jar'):
 if not jar.name.startswith('mowzies') or jar.name.endswith('-1.8.2.jar'):shutil.copyfile(jar,t/'mods'/jar.name)
(t/'args99.txt').write_text((old/'args98.txt').read_text().replace('Test097','Test099').replace('"WildTest"',f'"{world}"').replace('-Xmx5G','-Xmx6G'))
with (t/'options.txt').open('a') as f:f.write('pauseOnLostFocus:false\nrenderDistance:8\nsimulationDistance:5\nmaxFps:40\nguiScale:3\n')
if len(sys.argv)>2:c=Path(sys.argv[2]).read_text(encoding='utf-8-sig').splitlines()
else:
 c=['wait 185','scoreboard players set @s race 1','dismiss','gamemode creative','clean','give @s nexnpc:wand','give @s npscenes:wand','summon easy_npc:humanoid ~4 ~ ~','execute in minecraft:overworld run tp @s 12 212 140 180 0','wait 60','fill -8 211 106 32 211 150 stone']
 for typ in ['cataclysm:the_harbinger','cataclysm:scylla','mowziesmobs:ferrous_wroughtnaut','bosses_of_mass_destruction:gauntlet','bosses_of_mass_destruction:lich','bosses_of_mass_destruction:obsidilith','mowziesmobs:frostmaw','bosses_of_mass_destruction:void_blossom','mowziesmobs:umvuthi']:
  c += [f'summon {typ} 12 212 127 {{Tags:["test99"]}}','wait 15','data get entity @e[tag=test99,limit=1]','kill @e[tag=test99]','wait 8']
 c+=['stop']
(t/'probe.txt').write_text('\n'.join(c))
