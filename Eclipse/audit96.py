from pathlib import Path
from collections import deque
import sys,re,json
sys.path.insert(0,'.deps')
import numpy as np,nbtlib
r=Path('Eclipse')
d=r/'dist096/overrides/config/paxi/datapacks/eclipse/data/sol'
f=d/'function'
for p in d.rglob('*.json'):json.loads(p.read_text(encoding='utf8'))
def walk(blocks,palette,sky):
 air=np.isin(blocks,[v for k,v in palette.items() if k.split('[')[0].split(':')[-1] in ['air','cave_air','void_air','vine','cave_vines_plant']])
 ground=~air & ~np.isin(blocks,[v for k,v in palette.items() if k.split(':')[-1] in ('water','lava') or any(w in k for w in ['water[','lava[','wall[','_fence','lantern[','chain['])])
 valid=air&np.roll(air,-1,axis=0)&np.roll(ground,1,axis=0)
 h=22 if sky else 10
 start=h+1,(46 if sky else 45)+31,56 if sky else 55
 assert valid[start],start
 q=deque([start]);seen={start}
 while q:
  y,z,x=q.popleft()
  for u,v in [(z+1,x),(z-1,x),(z,x+1),(z,x-1)]:
   if not(0<=u<blocks.shape[1] and 0<=v<blocks.shape[2]):continue
   for t in (y,y+1,y-1):
    nxt=t,u,v
    if not 0<t<len(blocks)-1 or nxt in seen or not valid[nxt]:continue
    if t>y and not air[y+2,z,x] or t<y and not air[t+2,u,v]:continue
    seen.add(nxt);q.append(nxt)
 for x,y,z in [(-37,6,2),(37,6,2),(0,7,-26),(0,1,34)]:
  assert any((h+y,(46 if sky else 45)+z+b,(56 if sky else 55)+x+a) in seen for a,b in [(1,0),(-1,0),(0,1),(0,-1)]),(x,y,z)
 return len(seen)

def snapshot(file):
 n=nbtlib.load(file)['Schematic']
 w,h,l=map(int,(n['Width'],n['Height'],n['Length']))
 pal=n['Blocks']['Palette']
 raw=np.asarray(n['Blocks']['Data']).view('uint8')
 if len(raw)>w*h*l:
  idx=np.flatnonzero(raw>=128);raw=raw.astype('uint16')
  raw[idx]=(raw[idx]&127)+(raw[idx+1]<<7);raw=np.delete(raw,idx+1)
 return raw.reshape(h,l,w),pal

def simulate(key,sky):
 b=np.zeros((73 if sky else 39,92 if sky else 91,113 if sky else 111),dtype='uint16')
 pal={'air':0}
 stages=(f/'rise'/('build'+key+'.mcfunction')).read_text().splitlines()
 for j in range(1,len(stages)+1):
  for line in (f/'rise'/key/(str(j)+'.mcfunction')).read_text(encoding='utf8').splitlines():
   t=line.split()
   if t[0] not in ('fill','setblock'):continue
   coords=[int(s[1:] or '0') for s in t[1:-1]]
   x,y,z,X,Y,Z=coords if len(coords)==6 else coords*2
   assert -56<=x<=X<=56 and -46<=z<=Z<=45,(key,line)
   h=22 if sky else 10
   assert 0<=y+h<=Y+h<len(b),(key,line)
   b[y+h:Y+h+1,z+45+sky:Z+46+sky,x+55+sky:X+56+sky]=pal.setdefault(t[-1],len(pal))
 return b,pal

if __name__=='__main__':
 for i in [9,6,4,3,0,1,2,5,7,8]:
  for side in ['sky','deep']:
   key=side+str(i);sky=side=='sky'
   file=r/'Test096/config/worldedit/schematics'/(key+('096f.schem' if sky else '096.schem'))
   sky=side=='sky'
   n=walk(*simulate(key,sky),sky)
   print(key,n,'worldedit',walk(*snapshot(file),sky) if file.exists() else 'pending')





