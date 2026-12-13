from pathlib import Path as P
import sys,shutil
sys.path.insert(0,'.deps')
import nbtlib as n
base=P('Eclipse/Test').resolve()
base.mkdir(parents=True,exist_ok=True)
shutil.copytree('Eclipse/dist/overrides',base,dirs_exist_ok=True)
for f in P('Lab/mods').glob('*.jar'):
 if not f.name.startswith(('dodge','probe')):shutil.copy(f,base/'mods')
for f in (P.home()/'curseforge/minecraft/Instances/Ho So Tro Tan - Thai Duong/mods').glob('*.jar'):
 if 'Cataclysm' in f.name or 'lionfishapi' in f.name:shutil.copy(f,base/'mods')
name=sys.argv[1]
args=P('Lab/args.txt').read_text().replace(P('Lab').resolve().as_posix(),base.as_posix()).replace('SecondSeed',name).replace('-Xmx4G','-Xmx5G')
(base/'args.txt').write_text(args+'\n"--width"\n"1280"\n"--height"\n"720"\n')
with (base/'options.txt').open('a') as f:f.write('pauseOnLostFocus:false\nrenderDistance:9\nsimulationDistance:5\nmaxFps:40\nguiScale:3\n')
save=base/'saves'/name
if not save.exists():
 save.mkdir(parents=True)
 a=n.load('StudioSource/level.dat')
 d=a['Data'];d.pop('Player',None)
 d['GameType']=n.Int(1);d['LevelName']=n.String(name)
 d['DataPacks']['Enabled']=n.List[n.String]([n.String(x) for x in ('vanilla','mod_data','mod/yungsapi:locate_replacer','eclipse')])
 d['WorldGenSettings']['dimensions'].pop('sol:thuy',None)
 a.save(save/'level.dat')
