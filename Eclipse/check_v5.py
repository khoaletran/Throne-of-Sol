from pathlib import Path
import zipfile, gzip, sys, io, json, re, os, struct
import numpy as np
root=Path.cwd()
path=root/'Eclipse/Throne-Of-Sol-Conquest'
os.chdir('minecraft-builds/planet-bosses-v4')
sys.path.insert(0,'.')
from check import texture,nb
work=root/'Eclipse/__pycache__/habitats'
z=zipfile.ZipFile(path/'Throne-Of-Sol-0.9.9-alpha.zip')
total=[]
for i in range(9):
 base='overrides/config/paxi/datapacks/eclipse/data/sol/'
 cmds='\n'.join(z.read(k).decode() for k in z.namelist() if k.startswith(base+f'function/arc{i}/c'))
 templates=re.findall('place template sol:(\\S+)',cmds)
 boxes=cmds.count('minecraft:chest[facing=south]')
 mobs=[0,0,0]
 for k,r in re.findall('solhab_watch.*?count:(\\d+),rank:(\\d+)',cmds):mobs[int(r)]+=int(k)
 grid=np.zeros((544,256,544),'u1') if i==8 else None
 palette={}
 for t in templates:
  d=gzip.decompress(z.read(base+'structure/'+t+'.nbt'))
  if i<8:
   boxes+=d.count(b'LootTable')
   offset=d.index(b'\x09\x00\x06blocks\x0a')
   meta=nb.File.parse(io.BytesIO(d[:offset]+b'\0'))
   for e in meta['entities']:
    if 'solhab_watch' in e['nbt']['Tags']:mobs[0]+=int(e['nbt']['NeoForgeData']['count'])
  else:
   s=nb.File.parse(io.BytesIO(d))
   x,y,w=map(int,t.split('/')[1].split('_'))
   lut=[palette.setdefault(str(p['Name']),len(palette)+1) for p in s['palette']]
   for q in s['blocks']:
    u,v,r=map(int,q['pos']);grid[x+u,y+v,w+r]=lut[int(q['state'])]
 total.append([len(templates),boxes,*mobs])
 print(i,total[-1],flush=True)
print(np.sum(total,axis=0))
(path/'counts.json').write_text(json.dumps(total))
with (work/'sun.bin').open('wb') as f:
 f.write(struct.pack('>4i',*grid.shape,len(palette)))
 for b in palette:f.write(bytes(['froglight' in b])+texture(b)[0].tobytes())
 f.write(grid.tobytes())
(work/'sun.txt').write_text('sun.png 2 1600 1120 620 655 820 272 84 254 770 1000')
