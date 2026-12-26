from pathlib import Path
from zipfile import ZipFile
import zlib,sys,io
sys.path.insert(0,'.deps')
import nbtlib
tags=set()
with ZipFile(Path('Eclipse/Ban-giao-096/The-gioi-Creative-096.zip')) as f:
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
    if ent['id']=='minecraft:interaction':tags.update(map(str,ent.get('Tags',[])))
expected={p+s+str(i) for i in range(10) for s in ('sky','deep') for p in ('to','home','core','e','w')}
print(len(expected&tags),'/',len(expected),'gate, return and objective entities')
assert not expected-tags,expected-tags

