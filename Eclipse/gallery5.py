"""Export V4 as bounded vanilla templates. Only new void dimensions receive these blocks."""
from pathlib import Path
import gzip,sys,io,json,struct
import numpy as np
sys.path.append(str(Path(__file__).parent/'__pycache__/landscape/lib'))
import nbtlib as nb
import v5sites

def export(src,dest):
 raw=gzip.decompress(src.read_bytes())
 p=raw.index(b'\x09\x00\x06blocks\x0a')+10
 root=nb.File.parse(io.BytesIO(raw[:p]+bytes(5)))
 plan=json.loads(src.with_suffix('.json').read_text())
 n=int.from_bytes(raw[p:p+4],'big')-len(plan['encounters'])
 assert n>0
 start=p+4
 rest=io.BytesIO(raw[start+36*n:])
 chests=[nb.Compound.parse(rest) for _ in plan['encounters']]
 assert rest.read()==bytes(1)
 records=np.frombuffer(raw,dtype='V36',count=n,offset=start)
 points=np.ndarray((n,3),'>i4',raw,start+11,(36,4))
 v5sites.expand(int(dest.name[-1]),plan,points,raw,start,root["palette"])
 def code(a):return (a[0]//32)*1024+(a[2]//32)*32+a[1]//32
 keys=code(points.astype(np.int32).T)
 order=keys.argsort(kind='stable')
 ids,first=np.unique(keys[order],return_index=True)
 extra={}
 for chest,e in zip(chests,root['entities'],strict=True):
  k=code(list(map(int,chest['pos'])))
  extra.setdefault(k,[]).append((chest,e))
 assert set(extra)<=set(ids)
 del root['blocks']
 root['size']=nb.List[nb.Int]([32]*3)
 cols={}
 dest.mkdir(parents=True,exist_ok=True)
 for k,left,right in zip(ids,first,[*first[1:],n]):
  base=np.array([k//1024,k%32,k//32%32],dtype=int)*32
  x,y,z=map(int,base)
  cols.setdefault((x,z),[]).append(y)
  root['entities']=nb.List[nb.Compound]()
  tail=io.BytesIO()
  for chest,e in extra.get(k,[]):
   for obj,field in [(chest,'pos'),(e,'pos'),(e,'blockPos')]:
    for t,b in enumerate(base):obj[field][t]=type(obj[field][t])(obj[field][t]-int(b))
   chest.write(tail);root['entities'].append(e)
  head=io.BytesIO();root.write(head)
  data=bytearray(records[order[left:right]].tobytes())
  coords=np.ndarray((right-left,3),'>i4',data,11,(36,4))
  coords[:]=coords-base
  assert coords.min()>=0 and coords.max()<32
  count=right-left+len(extra.get(k,[]))
  content=head.getvalue()[:-1]+raw[p-10:p]+struct.pack('>i',count)+data+tail.getvalue()+bytes(1)
  (dest/f'{x}_{y}_{z}.nbt').write_bytes(gzip.compress(content,compresslevel=2,mtime=0))
 return plan,cols

def build(dist):
 base=Path(__file__).resolve().parent.parent/'minecraft-builds/planet-bosses-v4/populated'
 folder=dist/'overrides/config/paxi/datapacks/eclipse/data/sol'
 def save(k,lines):
  p=folder/'function'/f'{k}.mcfunction';p.parent.mkdir(exist_ok=True,parents=True)
  p.write_text('\n'.join(lines)+'\n',encoding='utf8')
 def read(k):return (folder/'function'/f'{k}.mcfunction').read_text(encoding='utf8')
 story=Path(__file__).resolve().parent.parent/'COT-TRUYEN.md'
 scenes=[t.split('] ',1)[1].split(' | ') for t in story.read_text(encoding='utf8').splitlines() if t.startswith('[V5-')]
 assert len(scenes)==8 and all(len(t)==3 for t in scenes)
 save('load',[read('load'),'scoreboard objectives add retry5 dummy'])
 tick=read('tick')

 gates=Path(__file__).with_name('resources').joinpath('sol/gates.txt').read_text().splitlines()[1:]
 for i,name in enumerate('mercury venus mars jupiter saturn uranus neptune earth sun'.split()):
  prefix=f'arc{i}';dim=f'sol:{prefix}';stage=min(80,i*10+8)
  (folder/'dimension'/f'{prefix}.json').write_bytes((folder/'dimension/tuvien.json').read_bytes())
  plan,cols=v5sites.sun(folder/'structure'/prefix) if i==8 else export(base/f'{name}.nbt',folder/'structure'/prefix)
  additional=v5sites.encounters(i,plan)
  v5sites.machines(i,plan,additional)
  original=plan['dimension'];ox=1600 if i==7 else 0
  floor=[80,96,171,86,162,92,96,88,80][i]
  def pos(p):return f'{p[0]+.5} {p[1]} {p[2]+.5}'
  index,a,b,c,side,yaw=map(int,gates[i].split())
  assert index==i and abs(side)>=5
  landing=f'{a+.5} {b+1} {c+.5}'
  # One column at a time. A one-chunk margin allows template neighbour updates.
  name5=f'#arc{i}'; ready=f'if score {name5} bell matches -1'
  dispatch=[]
  for j,((x,z),ys) in enumerate(cols.items(),1):
   rect=f'{x-16} {z-16} {x+47} {z+47}'
   dispatch.append(f'execute if score {name5} bell matches {j} run return run function sol:{prefix}/c{j}')
   commands=[f'execute unless score {name5} nav matches {j} run forceload add {rect}',f'scoreboard players set {name5} nav {j}']+[f'execute unless loaded {x+dx} 64 {z+dz} run return 0' for dx in [0,16] for dz in [0,16]]
   for y in ys:
    commands.append(f'place template sol:{prefix}/{x}_{y}_{z} {x} {y} {z}')
   commands.extend(additional.pop((x,z),[]))
   commands.extend([f'forceload remove {rect}',f'scoreboard players set {name5} bell {j+1 if j<len(cols) else -1}'])
   save(f'{prefix}/c{j}',commands)
  assert not additional,additional.keys()
  save(prefix+'/step',dispatch)
  tick+=f'\nexecute if score {name5} bell matches 1.. in {dim} run function sol:{prefix}/step'
  tick+=f'\nexecute as @a[scores={{td={stage}}}] at @s if dimension {dim} run function sol:{prefix}/visit'
  # Start during the search for clues, including old worlds that never made these dimensions.
  tick+=f'\nexecute unless score {name5} bell matches -1.. as @a[scores={{td={stage-3}..{stage}}},limit=1] run scoreboard players set {name5} bell 1'
  if i==8:
   save(prefix+'/enter',[f'execute if score @s retry5 matches {i+1} run return 0',f'execute {ready} in {dim} run return run tp @s {landing} 180 0','title @s actionbar {"text":"Đang dựng Đài Thiêu Nhật…","color":"gold"}'])
   v5sites.solar_visit(save,read)
   continue
  save(f'read{i}_2' ,[read(f'read{i}_2'),'tellraw @s {"text":"✦ Bệ phía bắc mở đường vào điện. Chết trong lượt thử sẽ phải giải lại.","color":"gold"}'])
  for j in range(3):
   k=f'touch/ans{i}_{j}'
   save(k,[f'execute if dimension {original} if score @s td matches {stage} unless entity @s[tag=arc_done{i}] run return run function sol:{prefix}/enter',read(k)])
  save(prefix+'/enter',[f'execute if score @s retry5 matches {i+1} run return 0',f'execute {ready} in {dim} run return run tp @s {landing} {yaw} 0',
   'title @s actionbar {"text":"Đang dựng điện. Chạm lại bệ sau ít phút.","color":"gold"}'])
  back=f'execute in {original} run tp @s {ox+.5} {floor+1} -54.5 180 0'
  visit=[f'execute if entity @s[tag=arc_done{i}] run return run {back}']
  for j,entry in enumerate(plan['encounters'][4:7]):
   x,y,z=entry['local'];tag=f'fragment{i}_{j}'
   visit += [f'execute unless entity @s[tag={tag}] positioned {pos(entry["local"])} if entity @s[distance=..5] run tellraw @s '+json.dumps({'text':'✦ '+scenes[i][j],'color':'aqua'},ensure_ascii=False),
    f'execute positioned {pos(entry["local"])} if entity @s[distance=..5] run tag @s add {tag}',
    f'execute unless entity @s[tag={tag}] run return run title @s actionbar '+json.dumps({'text':f'✦ Dấu {j+1}/3   •   X {x}   Y {y}   Z {z}   •   Chết sẽ mất lượt','color':'gold'},ensure_ascii=False)]
  save(prefix+'/visit',visit+[f'tag @s add arc_done{i}',back,'tellraw @s {"text":"◆ Tây   ● Giữa   ▲ Đông    •    Giải phóng ba bệ, sau đó chạm theo dấu.","color":"gold"}'])
  print(prefix,len(cols),'columns',flush=True)
 save('tick',[tick])
 v5sites.quests(dist)
