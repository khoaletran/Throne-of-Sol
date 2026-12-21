"""Run after build.py --districts. Append chests and encounter markers to complete NBT."""
import check
from build import *
import random
from collections import deque

def populate(name,plan,a,pal,seen,walk):
 i=names.index(name)
 rng=random.Random(4550+i)
 offset=np.array(plan['courtFloorLocal'])
 start=tuple(map(int,offset))
 lo=np.array(plan['v1offset'])
 high=lo+np.array(check.load(Path('../planet-bosses')/plan['v1'])[0].shape)
 targets=[tuple(offset+q) for path in plan['routesRelativeToCourt'] for q in path]
 excluded=set()
 for x,y,z in targets:
  for u in range(-3,4):
   for v in range(-3,4):excluded.add((x+u,z+v))
 safe={j+1 for j,t in enumerate(pal) if not any(b in str(t['Name']) for b in ['air','glass','leaves','lava','water','torch','bars','chain','campfire','slab','wall','lantern','stairs','fence','barrel','chest','cactus','magma'])}
 def clear(x,y,z):
  return (x,y,z) in seen and y+3<a.shape[1] and a[x,y,z] in safe and not a[x,y+1:y+4,z].any()
 def ok(p):
  x,y,z=p
  if (x,z) in excluded or abs(x-start[0])<6 and abs(z-start[2])<65:return False
  if lo[0]-2<=x<=high[0]+2 and lo[2]-2<=z<=high[2]+2 and lo[1]-3<=y<=high[1]+2:return False
  return all(clear(x+u,y,z+v) for u in (-1,0,1) for v in (-1,0,1))
 candidates=sorted(seen);rng.shuffle(candidates)
 points=[]
 for distance in [38,24,15,10]:
  for p in candidates:
   if len(points)==24:break
   x,y,z=p
   if any((x-u)**2+(y-h)**2+(z-v)**2<distance**2 for u,h,v in points):continue
   if not ok(p):continue
   if len(points)<4 and (distance<24 or sum(clear(x+u,y,z+v) for u in range(-3,4) for v in range(-3,4))<32):continue
   points.append(p)
 assert len(points)>=12,(name,len(points))
 # Each chest is surrounded by an unbroken 3x3 ring. Verify travel again after placement.
 blocked=set(points)
 visited={start};queue=deque([start])
 while queue:
  x,y,z=queue.popleft()
  for u,v in ((x-1,z),(x+1,z),(x,z-1),(x,z+1)):
   for h in (y,y+1,y-1):
    q=(u,h,v)
    if q in seen and q not in visited and q not in blocked and (h<=y or not a[x,y+3,z]) and (h>=y or not a[u,h+3,v]):
     visited.add(q);queue.append(q)
 assert all((x,y,z+1) in visited for x,y,z in points)
 assert all(any((x+u,y+h,z+v) in visited for u in range(-3,4) for v in range(-3,4) for h in (-1,0,1)) for x,y,z in targets)
 d=gzip.decompress((check.out/(name+'.nbt')).read_bytes())
 p=d.index(b'\x09\x00\x03pos');n=int.from_bytes(d[p-4:p],'big')
 root=nb.File.parse(io.BytesIO(d[:p-4]+bytes(5)));del root['blocks']
 idx=len(root['palette'])
 root['palette'].append(nb.Compound(Name=nb.String('minecraft:chest'),Properties=nb.Compound(facing=nb.String('south'),type=nb.String('single'),waterlogged=nb.String('false'))))
 extra=io.BytesIO();records=[]
 for j,(x,h,z) in enumerate(points):
  y=h+1
  kind='guard' if j<4 else 'secret' if j<6 else 'explore'
  role='watch' if j<4 else 'defensive' if j%2 else 'quiet'
  pos=nb.List[nb.Int]([x,y,z])
  loot=nb.Compound(id=nb.String('minecraft:chest'),LootTable=nb.String(f'solhab:cache/{i}/{kind}'))
  nb.Compound(pos=pos,state=nb.Int(idx),nbt=loot).write(extra)
  tag=nb.Compound(id=nb.String('minecraft:marker'),Tags=nb.List[nb.String](['solhab_'+role,'solhab_v4']),NeoForgeData=nb.Compound(count=nb.Int(4+j%2 if j<4 else 1)))
  root['entities'].append(nb.Compound(pos=nb.List[nb.Double]([x+.5,y,z+.5]),blockPos=pos,nbt=tag))
  records.append(dict(local=[x,y,z],loot=kind,mob=role))
 buf=io.BytesIO();root.write(buf)
 result=Path('populated');result.mkdir(exist_ok=True)
 target=result/(name+'.nbt')
 with gzip.open(target,'wb',compresslevel=3) as f:
  f.write(buf.getvalue()[:-1]+d[p-14:p-4]+struct.pack('>i',n+len(points)))
  f.write(memoryview(d)[p:-1]);f.write(extra.getvalue());f.write(b'\0')
 raw=gzip.decompress(target.read_bytes())
 k=raw.index(b'\x09\x00\x06blocks\x0a')+10
 assert int.from_bytes(raw[k:k+4],'big')==n+len(points)
 assert memoryview(raw)[k+4:k+4+n*36]==memoryview(d)[p:-1]
 meta=nb.File.parse(io.BytesIO(raw[:k]+bytes(5)))
 assert len(meta['entities'])==len(points)
 tail=io.BytesIO(raw[k+4+n*36:])
 for rec in records:
  b=nb.Compound.parse(tail)
  assert list(b['pos'])==rec['local'] and b['nbt']['LootTable'].endswith('/'+rec['loot'])
 assert tail.read()==bytes(1)
 plan.update(encounters=records,sha256=hashlib.sha256(target.read_bytes()).hexdigest())
 (result/(name+'.json')).write_text(json.dumps(plan,indent=1))
 print(name,len(points),'chests',len(visited),'reachable',flush=True)

for name in sys.argv[1:] or names:
 check.out=Path('districts' if name in ('mercury','mars','neptune') else 'nbt')
 check.prep(name,populate)
