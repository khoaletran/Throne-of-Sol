"""Prepare local throwaway QA clients. All writes under the ignored landscape lab."""
from preview import lab,here,over,write,read
import sys,json,shutil,subprocess,zipfile
from pathlib import Path
sys.path.insert(0,str(lab/'lib'))
import nbtlib as n
home=Path.home()/'curseforge/minecraft'
install=home/'Install'
profile=home/'Instances/Throne Of Sol'
version='neoforge-21.1.265'
def meta(v):
    return json.loads(read(install/'versions'/v/(v+'.json')))
neo=meta(version)
vanilla=meta(neo['inheritsFrom'])
libraries=install/'libraries'
deps={}
for spec in neo['libraries']+vanilla['libraries']:
    if spec.get('rules') and not any(r['action']=='allow' and r.get('os',{}).get('name','windows')=='windows' for r in spec['rules']):continue
    name=spec['name'].split(':')
    if len(name)>3 and name[3] not in ['api','natives-windows']:continue
    path=libraries/spec['downloads']['artifact']['path']
    if not path.is_file():print('Missing',path);continue
    deps.setdefault(tuple(name[:2]+name[3:]),path)
cp=';'.join(p.as_posix() for p in [*deps.values(),install/'versions'/version/(version+'.jar')])
args=[a.replace('${library_directory}',libraries.as_posix()).replace('${classpath_separator}',';').replace('${version_name}',version) for a in neo['arguments']['jvm']]
mode=sys.argv[1]
assert mode in ['before','after','copy','candidate','candidate/v2','candidate/oldcheck']
game=lab/mode
name=sys.argv[2]
assert name in ['18321','91873','legacy']
world=game/'saves'/name
for folder in ['mods','config','defaultconfigs','patchouli_books']:
    if (profile/folder).exists() and not (game/folder).exists():shutil.copytree(profile/folder,game/folder)
if mode!='before':shutil.copytree(over,game,dirs_exist_ok=True)
if not world.exists():
    if name=='legacy':
        shutil.copytree(lab/'legacy',world)
    else:
        world.mkdir(parents=True)
        src=n.load(lab/'legacy/level.dat')
        d=src['Data']
        for key in ['Player','CustomBossEvents','ScheduledEvents','WanderingTraderId','ServerBrands']:d.pop(key,None)
        d['WorldGenSettings']['seed']=n.Long(name)
        d['GameType']=n.Int(0)
        d['allowCommands']=n.Byte(1)
        d['LevelName']=n.String(name)
        d['Time']=n.Long(0)
        d['DayTime']=n.Long(0)
        src.save(world/'level.dat')
write(game/'options.txt','version:3955\nonboardAccessibility:false\nrenderDistance:4\nsimulationDistance:5\npauseOnLostFocus:false\nmaxFps:30\nsoundCategory_master:0.0\n')
classes=lab/'probe'
probe=read(here.parent/'Probe.java').replace(' int delay=0;', ' volatile boolean ready; int checks; int delay=0;')
probe=probe.replace(' queue.remove();\n System.out.println', ''' if(s.startsWith("awaitSites")&&!ready && checks++<240){
   var srv=m.getSingleplayerServer();
   srv.execute(()->{
     var b=srv.getScoreboard();
     var obj=b.getObjective("td");
     if(obj==null)return;
     var score=b.getPlayerScoreInfo(net.minecraft.world.scores.ScoreHolder.forNameOnly(s.equals("awaitSites")?"#ready":s.substring(11)),obj);
     ready=score!=null && score.value()==1;
   });
   delay=20;return;
 }
 if(s.startsWith("awaitSites")){ready=false;checks=0;queue.remove();return;}
 queue.remove();
 System.out.println''')
assert 'awaitSites' in probe
write(lab/'Probe.java',probe)
subprocess.run(['C:/Program Files/Java/jdk-23/bin/javac.exe','-proc:none','--release','21','-encoding','UTF-8','-cp',read(here.parent/'compile.txt').split('"')[1],'-d',str(classes),str(lab/'Probe.java')],check=True)
with zipfile.ZipFile(game/'mods/tdprobe.jar','w') as z:
    z.writestr('META-INF/neoforge.mods.toml','modLoader="javafml"\nloaderVersion="[4,)"\nlicense="Private"\n[[mods]]\nmodId="tdprobe"\nversion="1.0"\ndisplayName="Local QA"\n')
    z.write(classes/'tdtest/Probe.class','tdtest/Probe.class')
args+=['-Xmx6G','-XX:ActiveProcessorCount=6','-Djava.library.path='+(install/'natives'/version).as_posix(),'-cp',cp,neo['mainClass'],*neo['arguments']['game'],'--username','LocalQA','--version',version,'--gameDir',game.as_posix(),'--assetsDir',(install/'assets').as_posix(),'--assetIndex',vanilla['assetIndex']['id'],'--uuid','00000000-0000-4000-8000-000000000001','--accessToken','0','--userType','legacy','--versionType','release','--quickPlaySingleplayer',name,'--width','720','--height','480']
write(game/'args.txt','\n'.join(json.dumps(s) for s in args))
cmd=['wait 100','dismiss']
if name!='legacy':
    cmd+=['astra 2','wait 45','dismiss']
    for i,dim in enumerate('sol:thuy sol:kim sol:hoa sol:moc sol:tho sol:bang sol:hai minecraft:overworld'.split()):
        ox=1600 if i==7 else 0
        cmd+=[f'execute in {dim} run forceload add {ox+160} 48 {ox+191} 79',f'execute in {dim} run forceload add {ox-192} -80 {ox-161} -49',f'execute in {dim} run forceload add {ox} 7','wait 15']
    cmd+=['wait 700','awaitSites','scoreboard players get #ready td']
    for i in range(8):
        if mode.startswith('candidate'):
            cmd+=[f'scoreboard players set @s td {10*i+2}',f'awaitSites #r{i}','wait 20']
        cmd+=[f'execute in minecraft:overworld run function sol:nav{i}',f'scoreboard players get #k td',f'scoreboard players get #l td']
    if mode.startswith('candidate'):
        # Synthetic command fixtures on disposable players only. No teleport or boss skip.
        planets='mercury venus mars jupiter saturn uranus neptune earth'.split()
        for i,key in enumerate(planets):
            wrong=(i+1)%8
            cmd+=[f'scoreboard players set @s td {10*i+2}',
                  f'item replace entity @s weapon.mainhand with solrpg:seal_{key}[custom_data={{seal{i}:1b}}]',
                  'execute in minecraft:overworld run function sol:locate',
                  f'execute if score @s td matches {10*i+3} if score @s nav matches {i+1} run say QA_SEAL_{i}',
                  f'scoreboard players set @s td {10*i+4}',
                  f'item replace entity @s weapon.mainhand with solrpg:key_{planets[wrong]}[custom_data={{key{wrong}:1b}}]',
                  f'function sol:touch/gate{i}',
                  f'execute if score @s td matches {10*i+4} unless score @s transit matches 1.. run say QA_LOCK_{i}',
                  'item replace entity @s weapon.mainhand with air']
        cmd+=['scoreboard players set @s td 0','scoreboard players set @s nav 0']
    cmd+=['wait 200']
cmd+=['stop']
write(game/'probe.txt','\n'.join(cmd))
write(game/f'probe{name}.txt','\n'.join(cmd))
shutil.copyfile(game/'args.txt',game/f'args{name}.txt')
