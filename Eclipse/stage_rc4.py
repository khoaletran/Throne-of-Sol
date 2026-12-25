"""Build staging from the supplied RC4, replacing classes compiled from local sources."""
from pathlib import Path
import subprocess,zipfile,hashlib,sys,json,tempfile
e=Path('Eclipse')
w=e/'__pycache__/rc4'
w.mkdir(exist_ok=True,parents=True)
stage=e/'RC4-staging'
stage.mkdir(exist_ok=True)
jar=stage/'solrpg-1.1.10-RC4-mastery.jar'
with zipfile.ZipFile(Path(sys.argv[1])) as z:
 raw=z.read('mod/solrpg-1.1.10-RC4.jar')
 assert hashlib.sha256(raw).hexdigest()=='584474674deeeeca96c5748ab4102f8a3291dceb415383a754b70d6dde28c7aa'
 models=[k for k in z.namelist() if k.startswith('runtime-patch/')]
 assert len(models)==33
 for k in models:assert Path(k[14:]).read_bytes()==z.read(k),k
base=w/'rc4.jar'
base.write_bytes(raw)
args=(w.parent/'v119/compile.args').read_text().split(' -d ')[0].replace('Eclipse/Throne-Of-Sol-1.1.8/solrpg.jar',base.as_posix())
extra_mods=w.parent/'courts6/client/mods'
for p in [extra_mods/'create-1.21.1-6.0.10.jar',extra_mods/'create_optics-1.0.0.jar',extra_mods/'pneumaticcraft-repressurized-8.2.24-mc1.21.1.jar',*(w/'create-libs').glob('*.jar')]:
 ps=p.resolve().as_posix()
 args=args.replace('-cp "','-cp "'+ps+';',1) if '-cp "' in args else args.replace('-cp ','-cp '+ps+';',1)
sources='Armory116 ArmoryGuard ArmoryPose ArmorySwing ArmorySwingDedup Conquest Campaign116 Routes EpicFightCompat Sol SolItems Ritual Courts Trial5 Threat StoryMail Mechanisms MobBalance ShrineTrials Climate LocalWeather PlanetSky Firmament SolarLink PersonalQuests PersonalClient StoryGive RewardTitle SolRewardTitle Builds ArenaPlan ArenaDraw Panel landscape/Sites landscape/PlanetSurface'.split()
sources+=['magic/'+n for n in 'BeastPowersServer BladeItem BladeKatana ChargeSystem CutSpaceServer FrostStep GravityServer MagicDamage Mastery NaturalPowersServer SolBlockModel SolCloneEntity SolMagicBootstrap SolMagicClient SolMagicRegistry SolPlayerMagic SupernaturalPowersServer Training V3BodyNuclearSwordServer V3MagnetMatLawDebtServer V3PowersRenderer'.split()]
classes=Path(tempfile.mkdtemp(dir=w))
(w/'build.args').write_text(args+' -d "'+classes.as_posix()+'"')
jdk=Path.home()/'.jdks/ms-21.0.8/bin'
subprocess.run([jdk/'javac.exe','@'+str(w/'build.args'),*[e/(n+'.java') for n in sources],e/'MasteryTest.java'],check=True)
subprocess.run([jdk/'java.exe','-cp',classes,'sol.magic.MasteryTest'],check=True)
with zipfile.ZipFile(base) as z:data={k:z.read(k) for k in z.namelist()}
for f in classes.rglob('*.class'):
 if f.name!='MasteryTest.class':data[f.relative_to(classes).as_posix()]=f.read_bytes()
for k in models:data[k.split('resources/')[1]]=Path(k[14:]).read_bytes()
for i in range(1,9):
 sky=e/f'resources/sol/sky/cloud{i}.png'
 if sky.exists():data[f'assets/solrpg/textures/sky/cloud{i}.png']=sky.read_bytes()
kael_jar=w/'kael115.jar'
if kael_jar.exists():
 with zipfile.ZipFile(kael_jar) as kz:
  for n in kz.namelist():
   if n.endswith('/'):continue
   if n in ('data/sol/structure/kael.nbt','data/sol/structure/main6-drive.nbt','assets/solrpg/textures/misc/white.png') or n.startswith('data/sol/structure/court-') or n.startswith('assets/simplybows/') or n.startswith('data/simplybows/') or (n.startswith('assets/solrpg/models/item/m') and len(n)==31) or (n.startswith('assets/solrpg/textures/item/m') and len(n)==32):
    data[n]=kz.read(n)
data['solhub.mixins.json']=(e/'solhub.mixins.json').read_bytes()
data['META-INF/neoforge.mods.toml']=(e/'resources/META-INF/neoforge.mods.toml').read_bytes().replace(b'version="0.9.0"',b'version="1.1.10-RC4-mastery"')
with zipfile.ZipFile(jar,'w',8) as z:
 for k,v in data.items():
  if k.endswith('.json'):json.loads(v)
  z.writestr(k,v)
with zipfile.ZipFile(jar) as z:assert z.testzip() is None
print(len(data),hashlib.sha256(jar.read_bytes()).hexdigest())
