"""From repository root: python Eclipse/habitats/make.py"""
from pathlib import Path
import json,subprocess,zipfile
here=Path('Eclipse/habitats')
work=Path('Eclipse/__pycache__/habitats')
assets=work/'assets'
classes=work/'classes'
jdk=Path.home()/'.jdks/ms-21.0.8/bin'
def write(path,obj):
 path.parent.mkdir(exist_ok=True,parents=True)
 path.write_text(obj if isinstance(obj,str) else json.dumps(obj,ensure_ascii=False),encoding='utf8')
def item(name,n=1,w=1):
 return dict(type='minecraft:item',name='minecraft:'+name,weight=w,functions=[dict(function='minecraft:set_count',count=dict(type='minecraft:uniform',min=1,max=n))])
def loot():
 for i,mats in enumerate(['charcoal copper_ingot basalt','copper_ingot honeycomb amethyst_shard','brick iron_nugget flint','redstone copper_ingot lightning_rod','gold_nugget amethyst_shard end_stone','snowball packed_ice coal','prismarine_shard prismarine_crystals kelp','honeycomb moss_block glow_berries','gold_nugget glowstone_dust quartz']):
  rooms={'home':'bread apple torch','workshop':'iron_nugget charcoal copper_ingot','market':'wheat beetroot carrot','store':'string leather coal','study':'paper feather ink_sac'}
  for tier in ['supply','explore','guard','secret','elite','chief',*rooms]:
   if tier=='supply':pool=[item('bread',3),item('torch',7),item('stick',6),item('baked_potato',3)]
   else:pool=[item(m,3) for m in mats.split()]+[item('torch',5),item('cooked_chicken',2)]
   if tier in rooms:pool=[item(m,2) for m in rooms[tier].split()]+[item(m,2) for m in mats.split()]
   pools=[dict(rolls=2,entries=pool)]
   if tier in ['guard','secret','elite','chief']:
    pools.append(dict(rolls=1,entries=[item('iron_ingot',1+i//4,4),item('gold_ingot',1,2),item('emerald',1,1)]))
   if tier in ('elite','chief'):pools.append(dict(rolls=2 if tier=='chief' else 1,entries=[item('gold_ingot'),item('experience_bottle',3),item('amethyst_shard',4)]))
   write(assets/f'data/solhab/loot_table/cache/{i}/{tier}.json',dict(type='minecraft:chest',pools=pools))
def main():
 classes.mkdir(parents=True,exist_ok=True)
 cp=Path('Eclipse/compile.txt').read_text().split('"')[1]
 write(work/'build.args','-proc:none --release 21 -encoding UTF-8 -cp "'+cp+'" -d '+str(classes.as_posix()))
 subprocess.run([jdk/'javac.exe','@'+str(work/'build.args'),*here.glob('*.java')],check=True)
 loot()
 write(assets/'META-INF/neoforge.mods.toml','''modLoader="javafml"
loaderVersion="[4,)"
license="All Rights Reserved"
[[mods]]
modId="solhab"
version="1.2.0"
displayName="Throne of Sol • Sinh cảnh hành tinh"
[[dependencies.solhab]]
modId="solrpg"
type="required"
versionRange="[0,)"
ordering="AFTER"
side="BOTH"
''')
 assert len(list((assets/'data/solhab/structure').glob('*.nbt')))==96
 with zipfile.ZipFile(here/'sol-habitats.jar','w',zipfile.ZIP_DEFLATED) as z:
  for folder in [assets,classes]:
   for p in sorted(folder.rglob('*')):
    if p.is_file():z.write(p,p.relative_to(folder).as_posix())
if __name__=='__main__':main()
