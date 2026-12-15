from pathlib import Path
import json,shutil
import numpy as np
from collections import deque
counts=[31,33,35,36,38,38,42,44,44]
troops=[60,65,80,75,80,85,95,100,100]
elite=[5,5,6,6,7,7,8,8,8]
mini=[2,2,3,2,3,3,3,3,3]

def expand(i,plan,points,raw,start,pal):
 # Each extension is connected by a flat walk to an existing accessible chest.
 states=np.ndarray((len(points),),'>i4',raw,start+31,(36,))
 names=[str(t['Name']) for t in pal]
 safe=np.array([not any(s in n for s in ('air','lava','water','torch','fence','glass','leaves','wall','stairs','slab','chain','bars','magma','campfire','lantern','grate','cactus')) for n in names])
 grid=np.zeros(plan['size'],np.uint8)
 grid[tuple(points.T)]=1+safe[states].astype('u1')
 walk=(grid==2)&(np.roll(grid,-1,1)==0)&(np.roll(grid,-2,1)==0)&(np.roll(grid,-3,1)==0)
 walk[:,-3:,:]=False
 wide=walk.copy()
 for dx in (-1,0,1):
  for dz in (-1,0,1):wide &= np.roll(walk,(dx,dz),(0,2))
 spots=[tuple(e['local']) for e in plan['encounters']]
 queue=deque((x,y-1,z) for x,y,z in spots);seen=set(queue)
 X,Y,Z=grid.shape
 origin=plan['courtFloorLocal']
 while queue and len(spots)<counts[i]:
  x,y,z=queue.popleft()
  if not (1<x<X-2 and 1<z<Z-2):continue
  if wide[x,y,z] and (x-origin[0])**2+(z-origin[2])**2>34**2 and all((x-a)**2+(y+1-b)**2+(z-c)**2>=100 for a,b,c in spots):
   spots.append((x,y+1,z))
  for dx,dz in [(1,0),(-1,0),(0,1),(0,-1)]:
   p=(x+dx,y,z+dz)
   if p not in seen and walk[p]:seen.add(p);queue.append(p)
 assert len(spots)==counts[i],(i,len(spots))
 plan['spots']=spots

def sun(dest):
 base=Path(__file__).parent/'__pycache__/solar5'
 plan=json.loads((base/'plan.json').read_text())
 cols={}
 dest.mkdir(exist_ok=True,parents=True)
 for tile in plan['tiles']:
  x,y,z=map(int,tile.split('_'))
  cols.setdefault((x,z),[]).append(y)
  shutil.copyfile(base/(tile+'.nbt'),dest/(tile+'.nbt'))
 plan.update(spots=plan['chests'],courtFloorLocal=[272,80,484],dimension='sol:nhat')
 return plan,cols

def encounters(i,plan):
 # First 4 pre-existing sentries account for 18. Spawn in small packs at distinct sites.
 sites=plan['spots']
 assert len(sites)==counts[i]
 packs=list(range(4,len(sites))) if i<8 else list(range(len(sites)))
 budget=troops[i]-(18 if i<8 else 0)
 result={}
 for j,(x,y,z) in enumerate(sites):
  out=result.setdefault((x//32*32,z//32*32),[])
  tier='chief' if j<mini[i] else 'elite' if j<mini[i]+elite[i] else 'secret' if j%6==0 else 'explore'
  if i==8 or j>=24:
   out.append(f'setblock {x} {y} {z} minecraft:chest[facing=south]{{LootTable:"solhab:cache/{i}/{tier}"}}')
  elif tier in ('elite','chief'):
   out.append(f'data merge block {x} {y} {z} {{LootTable:"solhab:cache/{i}/{tier}"}}')
  def marker(role,n,rank):
   out.append(f'summon marker {x+.5} {y} {z+.5} {{Tags:["solhab_v4","solhab_{role}"],NeoForgeData:{{count:{n},rank:{rank}}}}}')
  if j in packs:marker('watch',budget//len(packs)+int(packs.index(j)<budget%len(packs)),0)
  if j<mini[i]+elite[i]:marker('watch',1,2 if j<mini[i] else 1)
  if i==8 and j<28 or i<8 and 24<=j<28:marker('quiet' if j%2 else 'defensive',1,0)
 return result

def solar_visit(save,read):
 key='touch/solar'
 save(key,['execute if dimension sol:nhat if score @s td matches 80 unless entity @s[tag=arc_done8] run return run function sol:arc8/enter',read(key)])
 js=lambda s:json.dumps({'text':s,'color':'gold'},ensure_ascii=False)
 lines=[]
 for j,(x,z,label) in enumerate([(72,369,'Lò và van'),(472,369,'Cờ và sét'),(72,177,'Sao và gương'),(472,177,'Triều và rễ'),(272,65,'Ngai Thiêu Nhật')]):
  tag=f'fragment8_{j}'
  if j<4:
   lines.append(f'execute unless entity @s[tag={tag}] positioned {x} 81 {z} if entity @s[distance=..10] run return 0')
   lines.append(f'execute unless entity @s[tag={tag}] run return run title @s actionbar '+js(f'✦ {label} • X {x} Z {z} • Chạm ba khối dưới vòm'))
   continue
  lines.extend([f'execute positioned {x} 81 {z} if entity @s[distance=..7] run tag @s add {tag}',f'execute unless entity @s[tag={tag}] run return run title @s actionbar '+js(f'✦ {label}   •   X {x}   Z {z}')])
 lines+=['tag @s add arc_done8','execute in sol:nhat run tp @s 0.5 81 66.5 180 0','tellraw @s '+js('Tìm bốn Vọng âm và nhập ngược chuỗi ở ba bệ Z 58.')]
 save('arc8/visit',lines)

def machines(i,plan,additional):
 # Install a small powered instrument on each landing, outside the central path.
 x,h,z=plan['courtFloorLocal']
 def place(x,y,z,m):
  additional.setdefault((x//32*32,z//32*32),[]).append(f'setblock {x} {y} {z} {m}')
 def drive(x,y,z,theme):
  for u in range(5):
   place(x+u,y,z,'minecraft:polished_blackstone_bricks')
  place(x,y+1,z,'create:creative_motor[facing=east]')
  if theme in (4,5):
   place(x+1,y+1,z,'create_optics:laser_emitter[facing=east]')
   place(x+2,y+1,z,'minecraft:air')
   place(x+3,y+1,z,'minecraft:air')
   place(x+4,y+1,z,'create_optics:optical_sensor[facing=west]')
   place(x+4,y+2,z,'create_optics:dispersion_prism[axis=y]')
  else:
   place(x+1,y+1,z,'create:cogwheel[axis=x]')
   place(x+1,y+2,z,'create:cogwheel[axis=x]')
   place(x+2,y+1,z,'create:shaft[axis=x]')
   place(x+3,y+1,z,'create:cogwheel[axis=x]')
   place(x+4,y+1,z,['minecraft:blast_furnace','pneumaticcraft:pressure_tube','minecraft:chiseled_red_sandstone','minecraft:lightning_rod','minecraft:gold_block','minecraft:blue_ice','pneumaticcraft:pressure_tube','minecraft:flowering_azalea_leaves','minecraft:gilded_blackstone'][theme])
 if i==8:
  for j,(a,b,c) in enumerate(plan['nodes']):
   drive(a-2,b+2,c-3,[1,3,5,6][j])
   for k in range(3):
    place(a+(k-1)*3,81,c-3,['minecraft:diamond_block','minecraft:gold_block','minecraft:amethyst_block'][k])
    place(a+(k-1)*3,80,c-3,'minecraft:sea_lantern')
 else:
  drive(x+7,h+1,z+6,i)

def quests(dist):
 labels=['Khuôn đồng và bánh răng','Ống nén và van xả','Quân kỳ và đội hình','Mạch điện và nhịp sét','Kim bóng và quỹ đạo','Gương và lăng kính','Bể chứa và cửa triều','Rễ, nhựa sống và mạch ký sinh']
 for f in (dist/'overrides/config/ftbquests/quests/chapters').glob('ch0[1-9]_*.snbt'):
  i=int(f.name[3])-1
  data=json.loads(f.read_text(encoding='utf8'))
  for q in data['quests']:
   adv=q['tasks'][0].get('advancement')
   if i<8 and adv==f'sol:q{10*i+9}':
    q['description']=['✦ '+labels[i], 'Sau Giếng, chạm bệ ở Z −59 để vào điện. Tìm ba dấu theo tọa độ. Trở về, đánh quân canh rồi giải mã từ tây sang đông với ◆ ● ▲.']+q['description']+['Chết trong điện hoặc trận Chủ Điện sẽ phải giải lại.']
   if adv=='sol:q81':
    q['description']=['Chạm trụ phía bắc để vào Đài Thiêu Nhật. Mỗi cánh có ba khối cạnh cổng vòm. Chạm tay không để nhận đề, rồi giải theo thứ tự kim cương, vàng, thạch anh tím.','Sau khi tới ngai, thu bốn Vọng âm tại Cõi Mặt Trời. Nhập ngược dấu trên ba bệ Z 58.']+q['description']
   if i<8 and adv==f'sol:q{(i+1)*10}':
    q['description'].append('Đứng trên dấu sáng trong trận để phá thế thủ. '+('Hạ Kẻ Giữ Ấn rồi chạm lại trụ.' if i in (4,7) else 'Giữ vị trí trong 5 giây để gọi Chủ Điện.'))
  f.write_text(json.dumps(data,ensure_ascii=False,separators=(',',':')),encoding='utf8')
