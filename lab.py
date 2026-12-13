from pathlib import Path as P
import json,shutil,sys
sys.path.insert(0,'.deps')
import nbtlib as nb
root=P.home()/'curseforge/minecraft'
inst=root/'Instances/Ho So Tro Tan - Thai Duong'
base=root/'Install'
lab=P('Lab').resolve()
mods=lab/'mods'
mods.mkdir(exist_ok=True,parents=True)
v='neoforge-21.1.265'
def version(x):return json.loads((base/f'versions/{x}/{x}.json').read_text())
a,b=version(v),version('1.21.1')
cp={}
for d in a['libraries']+b['libraries']:
 p=d['downloads']['artifact']['path']
 if 'natives-' in p and ('natives-windows' not in p or 'arm64' in p or 'x86' in p):continue
 k=d['name'].split(':')
 f=base/'libraries'/p
 if f.exists():cp.setdefault(tuple(k[:2]+k[3:]),str(f))
 else:print('missing',p)
paths=list(cp.values())+[str(base/'versions/1.21.1/1.21.1.jar')]
for f in (inst/'mods').glob('*.jar'):
 if f.name.lower().startswith(('awaken','curios','playeranimation','ftb','architectury','epic-fight','dodge','soph','paxi','yungsapi')):shutil.copyfile(f,mods/f.name)
shutil.copyfile('worldedit.jar',mods/'worldedit-mod-7.3.8.jar')
args=['-Xmx4G','-Djava.library.path='+str(base/'natives'/v)]+[x.replace('$'+'{library_directory}',str(base/'libraries')).replace('$'+'{version_name}','1.21.1').replace('$'+'{classpath_separator}',';') for x in a['arguments']['jvm']]+['-cp',';'.join(paths),a['mainClass'],'--username','MercuryLab','--version',v,'--gameDir',str(lab),'--assetsDir',str(base/'assets'),'--assetIndex',b['assetIndex']['id'],'--accessToken','0','--uuid','00000000000040008000000000000001','--userType','legacy','--versionType','release','--quickPlaySingleplayer','BellWorks']+a['arguments']['game']
(lab/'args.txt').write_text('\n'.join('"'+x.replace('\\','/')+'"' for x in args))
(lab/'options.txt').write_text('version:3955\npauseOnLostFocus:false\nrenderDistance:6\nsimulationDistance:5\nmaxFps:40\nonboardAccessibility:false\n')
save=lab/'saves/BellWorks'
save.mkdir(exist_ok=True,parents=True)
if not (save/'level.dat').exists():
 data=nb.parse_nbt('{DataVersion:3955,Version:{Id:3955,Name:"1.21.1",Snapshot:0b,Series:"main"},version:19133,LevelName:"BellWorks",GameType:1,allowCommands:1b,Difficulty:2b,initialized:1b,SpawnX:0,SpawnY:100,SpawnZ:0,WorldGenSettings:{seed:24680L,generate_features:1b,bonus_chest:0b,dimensions:{}},DataPacks:{Enabled:["vanilla"],Disabled:[]},enabled_features:["minecraft:vanilla"]}')
 for name,source in [('overworld','multi_noise",preset:"minecraft:overworld'),('the_nether','multi_noise",preset:"minecraft:nether'),('the_end','the_end')]:
  data['WorldGenSettings']['dimensions']['minecraft:'+name]=nb.parse_nbt('{type:"minecraft:'+name+'",generator:{type:"minecraft:noise",settings:"minecraft:'+name.replace('the_','')+'",biome_source:{type:"minecraft:'+source+'"}}}')
 nb.File({'Data':data},gzipped=True).save(save/'level.dat')
if P('pack/overrides').exists():shutil.copytree('pack/overrides',lab,dirs_exist_ok=True)
lib=base/'libraries/net/neoforged/neoforge/21.1.265'
P('compile.txt').write_text('-proc:none --release 21 -encoding UTF-8 -cp "'+';'.join([str(x) for x in lib.glob('*.jar')]+paths).replace('\\','/')+'" -d classes Probe.java')
print(len(paths),len(list(mods.glob('*.jar'))))
P('compile.txt').write_text(P('compile.txt').read_text().replace('-cp "','-cp "'+next((base/'libraries/net/minecraft/client').glob('1.21.1-*/*srg.jar')).as_posix()+';'))


