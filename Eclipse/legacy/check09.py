import sys,collections
from pathlib import Path as P
sys.path.insert(0,'.deps')
import nbtlib as n,numpy as np
def check(path):
 s=n.load(path)['Schematic']
 w,h,l=map(int,(s['Width'],s['Height'],s['Length']))
 pal=s['Blocks']['Palette']
 data=np.asarray(s['Blocks']['Data']).view('uint8')
 if len(data)!=w*l*h:
  assert len(pal)<16384
  hi=np.flatnonzero(data>=128)
  raw=data.astype('uint16')
  raw[hi]=(raw[hi]&127)+(raw[hi+1]<<7)
  data=np.delete(raw,hi+1)
 blocks=data.reshape(h,l,w)
 air=np.isin(blocks,[v for k,v in pal.items() if k.split('[')[0] in ['minecraft:air','minecraft:cave_air','minecraft:void_air','minecraft:vine']])
 floor=~air
 floor[np.isin(blocks,[v for k,v in pal.items() if 'lava' in k or 'water[' in k])]=False
 walk=air&np.roll(air,-1,axis=0)&np.roll(floor,1,axis=0)
 hub=path.stem.startswith('abbey')
 y0,z0,x0=(25,68,63) if hub else (16,175,95)
 def here(x,y,z):return y-y0,z+z0,x+x0
 start=here(0,64,7) if hub else here(0,91,4 if path.stem.startswith("nhat") else 7)
 q=collections.deque([start]);visited=set(q)
 while q:
  y,z,x=q.popleft()
  for u,v in [(z+1,x),(z-1,x),(z,x+1),(z,x-1)]:
   if not (0<=u<l and 0<=v<w):continue
   for j in [y,y-1,y+1]:
    if j<1 or j+2>=h or not walk[j,u,v] or (j,u,v) in visited:continue
    if j>y and not air[y+2,z,x] or j<y and not air[j+2,u,v]:continue
    visited.add((j,u,v));q.append((j,u,v))
 goals=[(-32,75,-13),(33,75,-28),(-38,69,-43),(47,75,-8),(-10,81,-59),(0,81,-59),(10,81,-59),(0,81,-90),(14,81,-81),(3,91,9)]
 if path.stem.startswith('nhat'):goals=[(0,81,-63),(0,81,-90)]
 if hub:
  goals=[(-4,64,0),(4,64,0),(0,64,-2),(0,64,-37),(-16,67,-20),(16,67,-20),(25,67,-6),(21,67,17),(11,67,28),(-13,67,28),(-24,67,14),(-25,67,-7)]
 elif not path.stem.startswith('nhat'):
  j=next(j for j,k in enumerate('thuy kim hoa moc tho bang hai over'.split()) if path.stem.startswith(k) or j==7 and path.stem=='earth')
  goals.append(([-36,46,-55,64,-57,48,-38,32][j],91,[5,7,3,6,8,5,5,4][j]))
 if path.stem.startswith(("tho","hai")):goals.append((44,21 if path.stem.startswith("hai") else 31,-94))
 if path.stem.startswith(('tho','hai')):
  y=21 if path.stem.startswith('hai') else 31
  goals.extend([(44,y,-116),(44,y,-136),(57,y,-122)])
 reached=[any(here(x+dx,y,z+dz) in visited for dx,dz in [(1,0),(-1,0),(0,1),(0,-1)]) for x,y,z in goals]
 print(path.stem,len(visited),''.join('Y' if a else '-' for a in reached),[g for g,r in zip(goals,reached) if not r])
for p in sorted(P('Eclipse/Test/config/worldedit/schematics').glob('*09?.schem')):
 if p.stem.startswith(('tuvien','solar')) or (len(sys.argv)>1 and sys.argv[1] not in p.stem):continue
 check(p)

