"""Build 1.1.8 with a single grade-aware NeoForge loot modifier."""
from release116 import e,w,write_archive,js
from release117 import gear
from pathlib import Path
import zipfile,json,sys,subprocess,hashlib,shutil,re
base=e/'Throne-Of-Sol-1.1.7'
dest=e/'Throne-Of-Sol-1.1.8'
work=w.parent/'v118'
work.mkdir(exist_ok=True,parents=True)
jar=work/'solrpg.jar'
kinds=['weapon','armor','accessory','charm']
items={}
for (old,kind),ids in gear.items():
 for key in ids:
  items[key]=(kinds.index(kind),[0,2,3][old-1])
def group(grade,kind,ns,names):
 for name in names.split():items[ns+':'+name]=(kind,grade)
def suit(grade,ns,prefix):
 group(grade,1,ns,' '.join(prefix+'_'+s for s in ['helmet','chestplate','leggings','boots']))
group(1,0,'simplyswords','iron_katana iron_glaive iron_rapier')
group(1,0,'magistuarmory','iron_bastardsword iron_heavymace')
group(1,0,'wom','iron_staff iron_greataxe')
group(1,1,'magistuarmory','iron_heatershield norman_helmet')
suit(1,'twilightforest','arctic')
group(1,2,'artifacts','flippers lucky_scarf')
group(1,3,'aether','golden_ring golden_pendant')
group(1,3,'artifacts','charm_of_sinking')
group(1,0,'iceandfire','silver_sword')
group(2,0,'aether','zanite_sword')
suit(2,'aether','zanite')
group(3,0,'twilightforest','steeleaf_sword')
group(3,2,'artifacts','bunny_hoppers')
group(3,3,'artifacts','antidote_vessel')
group(4,0,'simplyswords','netherite_longsword netherite_glaive netherite_rapier frostfall bramblethorn')
group(4,0,'aether','gravitite_sword')
suit(4,'twilightforest','knightmetal')
suit(4,'fantasy_armor','eclipse_soldier')
group(4,2,'artifacts','cloud_in_a_bottle obsidian_skull fire_gauntlet')
group(4,3,'artifacts','cross_necklace thorn_pendant')
group(5,0,'simplyswords','mjolnir emberblade thunderbrand')
suit(5,'fantasy_armor','dragonslayer')
group(5,2,'artifacts','vampiric_glove withered_bracelet')
group(5,3,'artifacts','crystal_heart')
# Special boss drops are labeled but never added to chest pools.
group(5,'fixed','cataclysm','the_incinerator final_fractal bulwark_of_the_flame infernal_forge gauntlet_of_guard gauntlet_of_bulwark gauntlet_of_maelstrom void_forge tidal_claws astrape')
group(5,'fixed','wom','gesetz herrscher solar antitheus blackstar')
group(5,'fixed','minecraft','mace')
group(4,'fixed','minecraft','elytra trident')
group(4,'fixed','iceandfire','dragonbone_sword_fire dragonbone_sword_ice dragonbone_sword_lightning')
def build():
 tables={}
 with zipfile.ZipFile(base/'solrpg.jar') as previous:
  for tier in range(1,7):
   condition=json.loads(previous.read(f'data/solrpg/loot_modifiers/finds_{tier}.json'))['conditions'][0]
   for term in condition['terms']:tables[term['loot_table_id']]=tier
 rows=[f'{kind} {rank} {key}' for key,(kind,rank) in sorted(items.items())]+[f'table {v} {k}' for k,v in sorted(tables.items())]
 for rank in range(6):
  for kind in range(4):assert (kind,rank) in items.values()
 classes=work/'classes';classes.mkdir(exist_ok=True)
 args=(w/'compile.args').read_text().split(' -d ')[0].replace('Eclipse/Throne-Of-Sol-1.1.5-Mob-Skills/solrpg.jar',(base/'solrpg.jar').as_posix())
 (work/'compile.args').write_text(args+' -d '+classes.as_posix())
 subprocess.run([Path.home()/'.jdks/ms-21.0.8/bin/javac.exe','@'+str(work/'compile.args'),e/'Sol.java',e/'Finds.java',e/'FindsContext.java'],check=True)
 with zipfile.ZipFile(base/'solrpg.jar') as z:
  data={k:z.read(k) for k in z.namelist() if not k.startswith(('data/solrpg/loot_modifiers/finds_','data/solrpg/tags/item/finds/','data/solrpg/loot_table/finds/'))}
 data.update({f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')})
 data['sol/gear118.txt']=(chr(10).join(rows)+chr(10)).encode()
 data['solhub.mixins.json']=(e/'solhub.mixins.json').read_bytes()
 data['data/neoforge/loot_modifiers/global_loot_modifiers.json']=js(dict(replace=False,entries=['solrpg:expedition_gear']))
 data['data/solrpg/loot_modifiers/expedition_gear.json']=js(dict(type='solrpg:expedition_gear',conditions=[]))
 write_archive(jar,data)
 print(sum(k!='fixed' for k,r in items.values()),'pool items')
def package():
 dest.mkdir(exist_ok=True)
 shutil.copyfile(jar,dest/'solrpg.jar')
 src=next(base.glob('*CurseForge.zip'))
 with zipfile.ZipFile(src) as z:manifest=json.loads(z.read('manifest.json'))
 manifest['version']='1.1.8'
 write_archive(dest/'Throne-Of-Sol-1.1.8-CurseForge.zip',{'overrides/mods/solrpg.jar':jar.read_bytes(),'manifest.json':js(manifest)},src)
 write_archive(dest/'Throne-Of-Sol-1.1.8-Update.zip',{'mods/solrpg.jar':jar.read_bytes()},next(base.glob('*Update.zip')))
 (dest/'SHA256.txt').write_text(''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+chr(10) for p in sorted(dest.iterdir()) if p.suffix in ('.zip','.jar')))
if __name__=='__main__':
 if 'package' in sys.argv:package()
 else:build()
