from pathlib import Path as P
import sys,json
from collections import deque
from audit96 import snapshot,np
r=P('Eclipse')
root=r/'dist097/overrides/config/paxi/datapacks/eclipse/data/sol'
fs=root/'function'
keys='thuy kim hoa moc tho bang hai earth'.split()
heights=[80,96,171,86,162,92,96,88]
def simulate(i):
 pal={'air':0};b=np.zeros((240,204,192),dtype='uint16')
 for p in sorted((fs/'build').glob(f'p{i}_*.mcfunction'),key=lambda p:int(p.stem.split('_')[-1])):
  for line in p.read_text(encoding='utf8').splitlines():
   t=line.split()
   if t[0] not in ('fill','setblock'):continue
   coords=[int(v[1:] or 0) for v in t[1:-1]]
   x,y,z,X,Y,Z=coords if len(coords)==6 else coords*2
   assert -96<=x<=X<=95 and -176<=z<=Z<=31 and -99<=y<=Y<=140,(p.name,line)
   assert (X-x+1)*(Y-y+1)*(Z-z+1)<=32768
   b[99+y:100+Y,176+z:177+Z,96+x:97+X]=pal.setdefault(t[-1],len(pal))
 return b,pal,99
def walk(b,pal,y0,i):
 air=np.isin(b,[v for k,v in pal.items() if k.split('[')[0].split(':')[-1] in ['air','cave_air','void_air','vine','cave_vines_plant','short_grass','snow']])
 ground=~air & ~np.isin(b,[v for k,v in pal.items() if k.split('[')[0].endswith(('lava','water','_wall','_fence','chain',':lantern','soul_lantern'))])
 valid=air&np.roll(air,-1,axis=0)&np.roll(ground,1,axis=0)
 def path(y,z,goals):
  start=(y+y0+1,z+176,96)
  assert valid[start],(keys[i],start)
  q=deque([start]);seen={start}
  while q:
   h,v,u=q.popleft()
   for a,c in [(v+1,u),(v-1,u),(v,u+1),(v,u-1)]:
    if not(0<=a<b.shape[1] and 0<=c<b.shape[2]):continue
    for t in (h,h+1,h-1):
     p=t,a,c
     if not 0<t<len(b)-1 or p in seen or not valid[p]:continue
     if t>h and not air[h+2,v,u] or t<h and not air[t+2,a,c]:continue
     seen.add(p);q.append(p)
  return [(x,z) for x,z in goals if not any((y+y0+1,z+176+v,x+96+u) in seen for u,v in [(0,1),(0,-1),(1,0),(-1,0)])]
 goals=[(-26,-12),(27,-27),(-35,-43),(44,-8),(-10,-59),(0,-59),(10,-59),(5,9),(-16 if i%2==0 else 16,7)]
 if i==2:goals.append((-38,-43))
 if i==4:goals.append((16,-96))
 boss=[(0,-84),(8,-86),(0,-107)]
 deep=i in (1,6)
 missing=path(0,7,goals+([(0,-69)] if deep else boss))
 if deep:
  for y in [-20,-42,-64]:
   missing+=path(y,-78,[(-18,-105),(18,-105),(0,-125),(5,-79),(0,-85)]+([(7,-113)] if i==6 and y==-64 else []))
  missing+=path(-91,-78,boss)
 return missing
if __name__=='__main__':
 for i,k in enumerate(keys):
  s=r/f'Test097/config/worldedit/schematics/{k}097c.schem'

  bs,ps,ys=simulate(i)
  ba,pa=snapshot(s)
  ya=99 if i in (1,6) else 49
  ms,ma=walk(bs,ps,ys,i),walk(ba,pa,ya,i)
  assert not ms and not ma,(k,ms,ma)
  def surface(b,pal,y):
   names={int(v):a.split('[')[0].split(':')[-1] for a,v in pal.items()}
   return {(x,z):names[b[y-(91 if i in (1,6) else 0),69+z,96+x]] for x in range(-21,22) for z in range(-21,22) if x*x+z*z<=441}
  target,actual=surface(bs,ps,ys),surface(ba,pa,ya)
  delta={p:(b,actual[p]) for p,b in target.items() if b!=actual[p]}
  assert not delta,(k,len(delta),list(delta.items())[:4])
  print(k,'sim + schem paths OK, inlay',len(target),'blocks match',flush=True)
