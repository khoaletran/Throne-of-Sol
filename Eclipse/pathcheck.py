import sys,collections
from pathlib import Path as P
sys.path.insert(0,'.deps')
import nbtlib as n,numpy as np
def check(path):
 s=n.load(path)['Schematic']
 w,h,l=map(int,(s['Width'],s['Height'],s['Length']))
 pal=s['Blocks']['Palette']
 assert len(pal)<128
 blocks=np.asarray(s['Blocks']['Data']).reshape(h,l,w)
 air=np.isin(blocks,[v for k,v in pal.items() if k.split('[')[0] in ['minecraft:air','minecraft:cave_air','minecraft:void_air','minecraft:vine']])
 floor=~air
 floor[np.isin(blocks,[v for k,v in pal.items() if 'lava' in k or 'water[' in k])]=False
 walk=air&np.roll(air,-1,axis=0)&np.roll(floor,1,axis=0)
 y0,z0,x0=(39,168,93) if w==187 else (46,138,57)
 def here(x,y,z):return y-y0,z+z0,x+x0
 start=here(0,91,7)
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
 reached=[any(here(x+dx,y,z+dz) in visited for dx,dz in [(1,0),(-1,0),(0,1),(0,-1)]) for x,y,z in goals]
 print(path.stem,len(visited),''.join('Y' if a else '-' for a in reached),[g for g,r in zip(goals,reached) if not r])
for p in sorted(P('Eclipse/Test/config/worldedit/schematics').glob('*.schem')):
 if p.stem.startswith(('tuvien','abbey','solartemple')) or (len(sys.argv)>1 and sys.argv[1] not in p.stem):continue
 check(p)
