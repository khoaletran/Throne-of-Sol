from pathlib import Path
from zipfile import ZipFile
import zlib,sys,io
sys.path.insert(0,'.deps')
import nbtlib
tags=set(); interactions=set(); abbey=set()
with ZipFile(Path('Eclipse/Ban-giao-097/Creative-097.zip')) as f:
 for entry in f.namelist():
  if '/entities/r.' not in entry:continue
  b=f.read(entry)
  for idx in range(0,4096,4):
   start=int.from_bytes(b[idx:idx+3],'big')*4096
   if not start:continue
   length=int.from_bytes(b[start:start+4],'big')
   assert b[start+4]==2
   data=nbtlib.File.parse(io.BytesIO(zlib.decompress(b[start+5:start+4+length])))
   for ent in data['Entities']:
    et=set(map(str,ent.get('Tags',[])))
    tags.update(et)
    if '/dimensions/sol/tuvien/' in entry:abbey.update(et)
    if ent['id']=='minecraft:interaction':interactions.update(et)
expected={p+s+str(i) for i in range(10) for s in ('sky','deep') for p in ('to','home','core','e','w')}
print(len(expected&interactions),'/',len(expected),'gate, return and objective entities')
assert not expected-interactions,expected-interactions




assert 'hub' in abbey and not expected&abbey and 'landing' not in abbey
required={'landing','hub','enter97','leave97','drill','descend1','descend6'}
for i in range(8):
 required.update(f'{k}{i}' for k in ['retry','court','port','gate'])
 required.update(f'fauna{i}_{j}' for j in range(2))
 required.update(f'ans{i}_{j}' for j in range(3))
 required.update(f's{i}_{j}' for j in range(3))
 if i in (1,6):
  for j in range(3):required.update([f'down{i}_{j}',f'help{i}_{j}',f'lock{i}_{j}_0',f'lock{i}_{j}_1'])
assert not required-tags,required-tags
print(len(required),'required tags present, isolated abbey OK')
