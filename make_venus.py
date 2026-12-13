import sys, math
from pathlib import Path
sys.path.insert(0,'.deps')
import nbtlib as n
from nbtlib import Compound, List, Int, String
blocks={}
def put(x,y,z,b):
 if -47<=x<=47 and -43<=z<=43 and 205<=y<=275: blocks[(x,y,z)]=b
def box(x1,y1,z1,x2,y2,z2,b):
 for x in range(x1,x2+1):
  for y in range(y1,y2+1):
   for z in range(z1,z2+1): put(x,y,z,b)
D='minecraft:polished_blackstone_bricks'; B='minecraft:deepslate_tiles'; C='minecraft:waxed_oxidized_cut_copper'; G='minecraft:gold_block'; L='minecraft:shroomlight'; GL='minecraft:orange_stained_glass'; S='minecraft:polished_basalt'
# Tiered basalt island and walkable central arena.
for x in range(-47,48):
 for z in range(-43,44):
  if (x/46)**2+(z/42)**2<=1:
   for y in range(205,209): put(x,y,z,'minecraft:basalt' if y<208 else D)
   put(x,209,z,B if (x+z)%7 else 'minecraft:polished_blackstone')
# Outer circular balustrade, broken at southern entrance.
for a in range(360):
 t=math.radians(a); x=round(39*math.cos(t)); z=round(35*math.sin(t))
 if z>30 and abs(x)<5: continue
 for y in range(210,214): put(x,y,z,D)
 put(x,214,z,C)
 if a%15==0:
  for y in range(210,216): put(x,y,z,S)
  put(x,216,z,L)
# Axial entrance and illuminated floor.
box(-3,209,28,3,209,43,C)
for z in range(0,44):
 for x in (-2,2): put(x,209,z,G if z%3==0 else C)
 if z%4==0: put(0,209,z,L)
# central sun medallion flush with floor, leaving space for the boss
for x in range(-8,9):
 for z in range(-8,9):
  r=math.hypot(x,z)
  if 6.5<r<7.5: put(x,209,z,G)
  elif r<2: put(x,209,z,L)
# Rear monumental stepped silhouette, framing a high illuminated arch.
for x in range(-25,26):
 h=max(5,33-abs(x))
 for y in range(210,210+h):
  if abs(x)<=5 and y<226: continue
  for z in range(-32,-28): put(x,y,z,D if x%4 else S)
 put(x,210+h,-30,C)
for x in (-7,7): box(x,210,-28,x,229,-27,C)
for x in range(-7,8):
 y=230-abs(x)//2
 put(x,y,-27,G); put(x,y+1,-27,C)
for x in range(-4,5):
 for y in range(211,225-abs(x)//2): put(x,y,-31,GL if (x+y)%3 else L)
# Giant golden solar halo, high enough to remain clear of arena.
for a in range(360):
 t=math.radians(a); x=round(19*math.cos(t)); y=round(242+19*math.sin(t))
 for z in (-34,-33): put(x,y,z,G)
 if a%30==0:
  for r in range(16,23): put(round(r*math.cos(t)),round(242+r*math.sin(t)),-33,L if r==22 else G)
box(-1,231,-35,1,266,-32,C)
# Four glass greenhouse domes, with planted interiors.
for cx,cz in [(-25,-14),(25,-14),(-26,17),(26,17)]:
 for x in range(-9,10):
  for z in range(-9,10):
   r=math.hypot(x,z)
   if r<=8:
    put(cx+x,209,cz+z,'minecraft:moss_block' if r<6 else C)
    if r<5 and (x*13+z*7)%11==0: put(cx+x,210,cz+z,'minecraft:red_mushroom')
    h=round(math.sqrt(max(0,64-r*r)))
    if h>=1: put(cx+x,210+h,cz+z,C if x==0 or z==0 or (x+z)%7==0 else 'minecraft:glass')
    if 7.3<r<8.5:
     for y in range(210,213): put(cx+x,y,cz+z,D)
# Symmetrical geothermal chimneys.
for x in (-38,38):
 for z in (-23,23):
  box(x-2,210,z-2,x+2,213,z+2,D)
  for y in range(214,236):
   for dx in range(-1,2):
    for dz in range(-1,2): put(x+dx,y,z+dz,L if dx==0 and dz==0 else (C if y%5==0 else D))
  box(x-2,236,z-2,x+2,237,z+2,C)
  put(x,238,z,'minecraft:campfire[lit=true]')
# Arcaded wings and warm lights.
for side in (-1,1):
 for z in range(-25,26,8):
  x=side*33
  box(x-1,210,z-1,x+1,218,z+1,D)
  put(x,219,z,L)
 for z in range(-27,29):
  put(side*33,220,z,C); put(side*32,221,z,G if z%6==0 else B)
# Red banners evoked in blockwork at the main facade.
for x in (-13,13):
 box(x-2,212,-27,x+2,222,-27,'minecraft:red_terracotta')
 box(x,215,-26,x,219,-26,G); box(x-2,217,-26,x+2,217,-26,G)
# Save four independently placeable structure templates.
out=Path('overrides/config/paxi/datapacks/ho_so_tro_tan/data/ashes/structure/planet')
for i,(x0,z0,sx,sz) in enumerate([(-47,-43,47,43),(0,-43,48,43),(-47,0,47,44),(0,0,48,44)]):
 selected=[(p,b) for p,b in blocks.items() if x0<=p[0]<x0+sx and z0<=p[2]<z0+sz]
 names=sorted(set(b for _,b in selected)); palette=[]
 for name in names:
  if '[' in name:
   base,props=name[:-1].split('['); entry=Compound({'Name':String(base),'Properties':Compound({k:String(v) for k,v in (p.split('=') for p in props.split(','))})})
  else: entry=Compound({'Name':String(name)})
  palette.append(entry)
 idx={name:i for i,name in enumerate(names)}
 data=Compound({'DataVersion':Int(4189),'size':List[Int]([sx,71,sz]),'palette':List[Compound](palette),'blocks':List[Compound]([Compound({'pos':List[Int]([x-x0,y-205,z-z0]),'state':Int(idx[b])}) for (x,y,z),b in selected]),'entities':List[Compound]([])})
 n.File(data,gzipped=True).save(out/f'venus_{i}.nbt')
 print(i,len(selected))
