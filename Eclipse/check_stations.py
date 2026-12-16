from pathlib import Path
from zipfile import ZipFile
import re,collections
z=ZipFile(next((Path(__file__).resolve().parent/'Throne-Of-Sol-1.1.5').glob('*Coop-LOCAL.zip')))
for i in range(9):
 blocks={}
 ns=[n for n in z.namelist() if (f'build/p{i}_' in n if i<8 else n.endswith('build/solarhub.mcfunction'))]
 for n in sorted(ns,key=lambda n:list(map(int,re.findall(r'\d+',n.split('/')[-1])))):
  for line in z.read(n).decode().splitlines():
   t=line.split()
   if not t or t[0] not in ('fill','setblock'):continue
   size=6 if t[0]=='fill' else 3
   a=[int(v[1:] or 0) for v in t[1:size+1]]
   x,y,w,X,Y,W=a if size==6 else a*2
   for h in range(max(0,y),min(Y,3)+1):
    for u in range(max(-32,x),min(X,32)+1):
     for v in range(max(-90,w),min(W,22)+1):blocks[u,h,v]=t[size+1].split(':')[-1]
 mid=-59 if i<8 else -8
 def walk(x,z):
  return blocks.get((x,0,z),'air') not in ('air','water','lava','magma_block') and all(blocks.get((x,y,z),'air')=='air' for y in [1,2])
 result=[]
 for side in [-1,1]:
  start=(side*(10 if i<8 else 4),mid)
  queue=collections.deque([start]);seen={start};best=start;cost=99999
  gx,gz=(side*(20+i%4*2),mid+(-1 if i%2 else 1)*side*(10+i%3*3)) if i<8 else (side*12,mid+(-24 if side<0 else 16))
  while queue:
   a,b=queue.popleft()
   for x,v in [(a-1,b),(a+1,b),(a,b+1),(a,b-1)]:
    if not 1<=x*side<=30 or abs(v-mid)>28 or (x,v) in seen or not walk(x,v):continue
    seen.add((x,v));queue.append((x,v))
    d=(x-gx)**2+(v-gz)**2
    if x*side<(13 if i<8 else 2) or x*x+(v-mid)**2<256 or d>=cost or blocks.get((x,3,v),'air')!='air':continue
    if all(walk(u,w) for u,w in [(x-1,v),(x+1,v),(x,v+1),(x,v-1)]):best=x,v;cost=d
  result.append((best[0],best[1]+(66 if i==8 else 0),len(seen)))
 assert len(ns)>0 and all(x*x+(v-(58 if i==8 else -59))**2>=256 for x,v,_ in result), (i,result)
 print(i,result)
