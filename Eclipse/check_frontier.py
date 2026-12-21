"""Check exported Frontier resources and internal references in the distributable."""
from pathlib import Path
from zipfile import ZipFile
import json,io,hashlib,re
root=Path(__file__).resolve().parent
target=root/'Throne-Of-Sol-1.1.5/Throne-Of-Sol-1.1.5-Coop-LOCAL.zip'
assert hashlib.sha256(target.read_bytes()).hexdigest()==target.with_suffix('.sha256').read_text().split()[0]
with ZipFile(target) as z:
 assert z.testzip() is None
 prefix='overrides/config/paxi/datapacks/eclipse/data/sol/'
 hub=z.read(prefix+'function/build/hub.mcfunction').decode()
 ids=re.findall(r'place template sol:(abbey/section_[0-9]+)',hub)
 assert len(set(ids))==len(ids)==96
 assert all(prefix+'structure/'+name+'.nbt' in z.namelist() for name in ids)
 assert hub.count('summon easy_npc:humanoid')==1 and hub.count('function sol:conquest/socket')==8
 jar=ZipFile(io.BytesIO(z.read('overrides/mods/solrpg.jar')))
 assert jar.testzip() is None
 assert jar.read('data/sol/structure/kael.nbt')==(root/'resources/sol/kael.nbt').read_bytes()
 with ZipFile(root/'resources/sol/frontier.zip') as parts:
  assert len(parts.namelist())==130
  for name in parts.namelist():
   assert jar.read(name)==parts.read(name)
   if name.endswith('.nbt'):continue
   t=json.loads(parts.read(name))
   def key(group,loc,ext='json'):
    assert 'data/sol/'+group+'/'+loc.removeprefix('sol:')+'.'+ext in parts.namelist(),loc
   if 'start_pool' in t:key('worldgen/template_pool',t['start_pool'])
   for entry in t.get('elements',[]):key('structure',entry['element']['location'],'nbt')
   for entry in t.get('structures',[]):key('worldgen/structure',entry['structure'])
print('PASS: SHA-256, ZIP, JAR, 96 abbey sections, 8 sockets, Kael, 130 worldgen resources')
