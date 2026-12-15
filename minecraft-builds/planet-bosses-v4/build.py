"""V4 review structures. Coordinates below are relative to the V1 court floor."""
from pathlib import Path
import sys,json,gzip,struct,hashlib,io,os
from math import *
import numpy as np
sys.path.append('../../Eclipse/__pycache__/landscape/lib')
import nbtlib as nb
out=Path('nbt');out.mkdir(exist_ok=True)
districts='--districts' in sys.argv
if districts:
 sys.argv.remove('--districts')
 out=Path('districts');out.mkdir(exist_ok=True)
tmp=Path('../../Eclipse/__pycache__/boss4');tmp.mkdir(exist_ok=True)
names='mercury venus mars jupiter saturn uranus neptune earth'.split()
def block(b):
 if not b:return 0
 if b not in ids:
  d=nb.Compound(Name=nb.String('minecraft:'+b))
  if b.endswith('_leaves'):d['Properties']=nb.Compound(persistent=nb.String('true'))
  palette.append(d);ids[b]=len(palette)
 return ids[b]
def box(x,y,z,X,Y,Z,b):
 a,c,e=np.rint([x,y,z]).astype(int)+off;d,f,g=np.rint([X,Y,Z]).astype(int)+off
 assert 0<=a<=d<w.shape[0] and 0<=c<=f<w.shape[1] and 0<=e<=g<w.shape[2],(x,y,z,X,Y,Z)
 w[a:d+1,c:f+1,e:g+1]=block(b)
def bar(x,y,z,r,h,d,b):box(x-r,y,z-d,x+r,y+h-1,z+d,b)
def steps(a,b):
 n=max(1,round(max(abs(u-v) for u,v in zip(a,b))))
 for k in range(n+1):yield tuple(round(u+(v-u)*k/n) for u,v in zip(a,b))
def beam(a,b,m,r=0):
 for x,y,z in steps(a,b):bar(x,y-r,z,r,2*r+1,r,m)
def rim(x,y,z,r,h,start,end,b,t=1,axis=0):
 last=None
 for k in range(start,end+1):
  a=radians(k);u=round(r*cos(a));v=round(h*sin(a))
  p=[(x+u,y+v,z),(x,y+v,z+u),(x+u,y,z+v)][axis]
  if last:beam(last,p,b,t)
  last=p
def oval(x,y,z,r,d,b,thick=0):
 u,v=np.ogrid[-r:r+1,-d:d+1];mask=(u/max(1,r))**2+(v/max(1,d))**2<=1
 if thick and r>thick and d>thick:mask&=(u/(r-thick))**2+(v/(d-thick))**2>=1
 a,h,c=off+[x,y,z];w[a-r:a+r+1,h,c-d:c+d+1][mask]=block(b)
def route(*pts):paths.append(pts)
def paths_finish(floor,edge,light):
 lanes={}
 for pts in paths:
  for a,b in zip(pts,pts[1:]):
   for k,(x,y,z) in enumerate(steps(a,b)):
    for u in range(-4,5):
     for v in range(-4,5):
      d=u*u+v*v;q=(x+u,z+v)
      layer=lanes.setdefault(q,[])
      old=next((p for p in layer if abs(p[0]-y)<7),None)
      if old is None:layer.append([y,d,k])
      elif old[1]>d:old[:]=[y,d,k]
 for (x,z),layers in lanes.items():
  for y,d,k in layers:
   bar(x,y+1,z,0,5,0,None)
   bar(x,y-1,z,0,2,0,edge if d>=16 else light if d==9 and k%12==0 else floor)
   if d>=16:bar(x,y+1,z,0,1,0,edge)
   if d==16 and k%16==7:bar(x,y+2,z,0,1,0,light)
B='basalt';D='deepslate_bricks';C='waxed_cut_copper';O='waxed_oxidized_copper';L='shroomlight';A='orange_stained_glass';F='sea_lantern';T='tuff';P='spruce_planks';G='calcite';K='blackstone';H='dark_oak_wood';I='packed_ice';Q='dark_prismarine';S='smooth_sandstone'
def mercury():
 # The inhabited strip steps up the western wall. Four staggered rows leave light courts.
 for s in [-1,1]:
  for z in range(-62,325):
   x=round(195+9*sin(z/21)+5*sin(z/6))
   h=round(14+21*cos(z/37)+9*sin(z/7))
   bar(s*x,-121,z,4,122+h,0,B)
   for k in range(5):bar(s*(x-7*k),-121,z,4,33+k*5,0,K)
  for x in [60,103,145]:
   bar(x*s,-98,163,22,4,155,D)
 for x in [-148,-108,-68]:
  for j in range(13):
   z=27+j*23;y=-94;h=15+(j*7+x)%12
   bar(x,y,z,14,h,10,'stone_bricks');bar(x,y+1,z,12,h-2,9,None)
   bar(x,y+h//2,z,12,1,9,P)
   for t in range(-11,12):bar(x,y+h+(11-abs(t))//2,z+t,15,1,0,'bricks')
   for a in [-1,1]:
    for v in [-6,6]:
     for b in [3,h//2+2]:
      bar(x+14*a,y+b,z+v,0,4,2,A);bar(x+15*a,y+b-1,z+v,0,1,3,'andesite')
      bar(x+12*a,y+b,z+v,0,1,0,L)
    bar(x+14*a,y+1,z,2,5,2,None);bar(x+15*a,y,z,1,1,3,'polished_andesite')
    bar(x+16*a,y+6,z,1,1,3,C)
   bar(x-7,y+h,z+4,1,12,1,'bricks');bar(x-7,y+h+11,z+4,2,1,2,K)
   if districts:
    use=(j+(x+148)//40)%5
    if use==2:
     bar(x,y+1,z,16,h+14,10,None)
     for v in (-7,7):
      bar(x,y+1,z+v,9,1,2,K)
      for u in (-8,0,8):bar(x+u,y+2,z+v,2,2,1,'coal_block')
    elif use<2:
     side=2*use-1
     bar(x+side*11,y+1,z,6,h+14,10,None)
     bar(x+side*5,y+1,z,0,h-1,10,'stone_bricks')
     bar(x+side*5,y+1,z,0,5,2,None)
     for v in (-7,7):bar(x+side*10,y+1,z+v,0,7,0,C)
     bar(x+side*10,y+8,z,5,1,8,P)
    elif use==3:
     bar(x,y+h//2,z,11,1,8,None)
     bar(x,y+h-3,z,13,1,0,C)
     for u in (-8,8):
      bar(x+u,y+1,z+6,2,3,2,'blast_furnace')
      bar(x+u,y+4,z+6,1,h,1,K)
    else:
     bar(x+8,y+1,z-6,6,6,4,None)
     bar(x+13,y+1,z-9,1,6,1,C)
 # Sawtooth foundries, rails, open loading bays, hot furnace throats
 for z in (55,151,247):
  bar(99,-95,z,49,2,41,D)
  for u in range(51,149,16):
   for v in [-39,39]:
    bar(u,-93,z+v,2,38,2,B);bar(u,-68,z+v,3,3,3,C)
   for k in range(16):bar(u+k,-62+k,z,0,1,40,'waxed_exposed_cut_copper')
   bar(u+15,-61,z,0,14,39,A);bar(u+15,-62,z,0,1,40,K)
   for v in range(-36,40,12):beam((u,-63,z+v),(u+15,-48,z+v),K)
  for v in (-27,27):
   bar(89,-93,z+v,24,14,5,'polished_blackstone_bricks')
   for u in range(69,112,10):
    bar(u,-92,z+v,3,8,6,'bricks');bar(u,-92,z+v,2,5,7,L);bar(u,-84,z+v,1,52,1,B)
  bar(51,-78,z,1,4,39,C)
  for v in [-34,34]:bar(51,-93,z+v,1,15,5,D)
 for z in range(0,300,25):
  bar(174,-66,z,9,2,12,K);bar(182,-65,z,1,2,12,'iron_block')
  beam((181,-86,z),(165,-67,z),B,1);beam((165,-66,z),(165,-45,z+24),C)
  for j in range(4):bar(177,-64,z+j*4,2,3+j,1,'barrel')
 bar(0,-98,158,49,4,51,'polished_andesite')
 for s in [-1,1]:
  for z in [-31,43]:
   x=s*51
   for k in range(8):bar(x,-120+k*4,z,18-k,4,18-k,B)
   for u in [-7,7]:
    for v in [-7,7]:bar(x+u,-88,z+v,2,145,2,B)
   for y in range(-88,40,24):
    bar(x,y,z,10,3,10,C)
    for u in [-7,7]:beam((x+u,y,z-7),(x-u,y+23,z-7),D,1)
   beam((x,55,z),(s*19,-7,round(z*.48)),K,1)
   beam((x,-16,z),(s*17,-9,round(z*.48)),C,2)
  beam((s*51,48,-31),(s*51,48,43),C,2)
  for z in range(55,309,16):
   bar(31*s,-94,z,1,8,1,D);bar(31*s,-86,z,1,2,1,L)
 # Dock retaining walls, loading hoists and furnace-feed gantries
 for s in [-1,1]:
  for z in range(16,313,23):
   for x in (49,123,162):
    bar(s*x,-121,z,3,24,3,B)
    beam((s*x,-117,z),(s*x,-98,z+13),K,1)
  for z in [35,187,274]:
   beam((s*182,-65,z),(s*155,-43,z),C,1)
   bar(s*169,-42,z,19,2,1,B)
   bar(s*152,-62,z,0,21,0,'chain')
   bar(s*152,-64,z,2,3,2,'barrel')
 for z in range(5,314):
  bar(0,-99,z,32,3,0,B)
  for x in [-25,25]:bar(x,-96,z,4,3,0,'polished_blackstone_bricks')
 for z in range(57,321,22):
  for s in [-1,1]:
   bar(23*s,-93,z,1,9,1,B)
   bar(23*s,-84,z,2,1,2,C)
   bar(23*s,-83,z,1,2,1,A)
   bar(23*s,-82,z,0,1,0,L)
   beam((s*23,-90,z),(s*32,-82,z),K,1)
 for v in range(45,296,23):
  for x in (-148,-108,-68):
   for k in range(3):bar(x+16+k,-94-k,v+5,0,1,3,'polished_andesite')

 route((0,-94,316),(0,-94,45),(27,-94,45),(27,-49,125),(27,-49,231),(0,-49,231),(0,0,65),(0,0,48))
 for s in [-1,1]:route((0,-94,159),(s*167,-94,159))
 route((145,-94,158),(174,-64,203),(174,-64,24))
 paths_finish('stone_bricks',K,L)
def venus():
 # Three workplaces fan out from the two galleries, each with its own section.
 for y in (0,20,40):
  for k in range(3):oval(0,y-k,0,72,72,'polished_tuff',15)
  for r in [57,71]:rim(0,y+1,0,r,r,0,360,C,0,2)
 for j in range(24):
  a=j*pi/12;x,z=round(72*cos(a)),round(72*sin(a))
  bar(x,-12,z,2,72,2,T)
  for y in [0,20,40]:bar(x,y+3,z,3,2,3,A);bar(x,y+3,z,0,2,3,L)
 for x in range(-217,-42):
  z=round(x*.72);bar(x,-4,z,0,5,32,'mud_bricks')
  for v in range(-32,33):
   h=15+round(5*cos(v*pi/16))
   bar(x,h-1,z+v,0,2,0,C if x%9==0 or v%16==0 else A)
  for v in [-32,32]:
   bar(x,0,z+v,0,23,0,T if x%9==0 else 'brown_stained_glass')
  for v in [-21,-12,12,21]:
   bar(x,1,z+v,0,3,2,'sandstone');bar(x,4,z+v,0,1,1,'honeycomb_block')
   if x%12==0:bar(x,5,z+v,0,2,1,L)
 for x in range(44,219):
  z=round(-x*.72);bar(x,-16,z,0,2,38,'brown_terracotta')
  for s in [-1,1]:
   for k in range(6):bar(x,-14+k*2,z+s*(27+k*2),0,2,1,T)
   bar(x,-14,z+s*16,0,2,7,O);bar(x,-12,z+s*16,0,1,6,'cyan_stained_glass')
   if x%13==0:bar(x,-11,z+s*17,0,3,8,'cut_sandstone')
   bar(x,-10,z+s*8,0,1,1,O)
  bar(x,-14,z,0,2,6,T)
 for s in [-1,1]:
  bar(s*27,38,150,13,3,81,T)
  for z in range(75,231,13):
   bar(s*36,41,z,2,35,2,'mud_bricks')
   beam((s*36,74,z),(0,83,z),T,1)
   for u in [16,26]:
    y=51+(6 if z>=140 else 0);bar(s*u,41,z,3,y-42,2,T)
    rim(s*u,y,z,4,4,0,360,O,1)
    if z%3==0:rim(s*u,y+6,z,3,3,0,360,C,0);bar(s*u,y+4,z,0,4,0,C)
  for u in [16,26]:
   beam((u*s,51,72),(u*s,51,130),O,2);beam((u*s,51,130),(u*s,57,140),O,2);beam((u*s,57,140),(u*s,57,230),O,2)
  for u in range(37):bar(s*u,85-u//4,150,0,1,81,'brown_terracotta')
 bar(0,38,150,15,3,81,T)
 for z in (102,193):
  for h in range(79,112):
   for s in [-1,1]:
    bar(s*8,h,z,1,1,8,'mud_bricks');bar(0,h,z+s*8,8,1,1,T)
  bar(0,76,z,6,12,6,None)
  for s in [-7,7]:
   for a in [-7,7]:bar(s,112,z+a,1,7,1,T)
  bar(0,119,z,11,2,11,C)
 route((0,40,230),(0,40,48))
 route((-211,0,-152),(-53,0,-38),(-31,0,-22))
 route((211,-12,-152),(110,-12,-79),(53,0,-38),(31,0,-22))
 for s in [-1,1]:
  route((0,40,64),(s*46,20,46),(s*65,0,0),(s*53,0,-38))
 paths_finish('polished_tuff',C,L)
def mars():
 red='red_sandstone';cut='cut_red_sandstone';rust='waxed_exposed_copper'
 # Cliff shells, recessed galleries and independent load-bearing bridge spans
 for s in [-1,1]:
  for z in range(-69,454):
   x=-108+s*(46+round(9*sin(z/32)+6*sin(z/13)))
   h=round(64+10*sin(z*.037+s)+6*sin(z*.14))
   for y in range(-39,h,4):
    u=x+s*round(4*cos(y*.23+z*.09))
    bar(u,y,z,3,4,0,'terracotta' if y%24==-39%24 else red)
   X=-108+s*176
   box(min(X,x)-4,h-3,z,max(X,x)+4,h,z,red)
   bar(X,-39,z,1,h+39,0,'red_terracotta')
  for z in range(-66,451,7):
   edge=-108+s*(46+round(9*sin(z/32)+6*sin(z/13)))
   for h in range(15,46,9):
    if (h+z)%5:bar(edge-s*4,h,z,2,3,4,'terracotta' if h%2 else cut)
  for j,z in enumerate(range(94,440,55)):
   x=-108+s*100
   bar(x,-3,z,49,4,24,cut)
   bar(x,1,z,47,22 if s<0 else 11,22,None)
   for v in [-23,23]:
    bar(x,1,z+v,46,24 if s<0 else 12,1,red)
    for k in range(-35,40,12):
     bar(x+k,2,z+v,3,6,2,'smooth_red_sandstone')
     bar(x+k,3,z+v,2,4,3,'barrel' if s>0 else 'red_wool')
   bar(x,24 if s<0 else 12,z,47,2,22,cut)
   for v in [-17,17]:
    for u in range(55,145,14):
     bar(-108+s*u,0,z+v,1,23 if s<0 else 11,1,'chiseled_red_sandstone')
     bar(-108+s*u,6,z+v,1,1,2,L)
   bar(-108+s*44,0,z,21,9 if s<0 else 6,6,None)
   for v in [-8,8]:bar(-108+s*40,0,z+v,5,12 if s<0 else 8,1,rust)
   bar(-108+s*40,12 if s<0 else 8,z,8,2,11,cut)
   for k in range(13):bar(-108+s*38,k,z+22-k,3,1,0,cut)
   if j%2==0:bar(-108+s*36,5,z-12,0,10,2,'red_wool')
   if districts:
    high=22 if s<0 else 11
    for u in ([5,29] if j%3==0 else [16] if j%3==1 else []):
     bar(x+s*u,1,z,1,high,21,cut)
     for v in (0,12 if j%2 else -12):
      bar(x+s*u,1,z+v,1,5,2,None)
      bar(x+s*u,6,z+v,1,1,0,L)
    if j%2 and j<6:
     bar(x+s*32,0,z+28,5,8,10,cut)
     bar(x+s*32,1,z+28,3,5,11,None)
 for j,z in enumerate([369,259,149]):
  for u in range(-64,65):
   x=u-108
   if j==0:bar(x,-7-abs(u)//6,z,0,8+abs(u)//6,8,red)
   if j==1:
    h=round(27*sqrt(max(0,1-(u/64)**2)))-34
    for v in [-5,5]:bar(x,h,z+v,0,3 if u%8 else -h,1,cut)
   if j==2:
    bar(x,-2,z,0,2,5,P if u%6 else rust)
    if u%12==0:
     for v in [-6,6]:beam((x,-2,z+v),(x+11,-8,z+v),rust,1);bar(x,-9,z+v,0,11,0,K)
 # A blind dog-leg hides the last gate behind solid rock
 bar(0,0,58,49,39,4,red);bar(0,1,58,6,15,5,None)
 for s in [-1,1]:
  bar(9*s,0,63,2,20,3,cut);bar(9*s,5,66,1,9,0,'red_terracotta')
 rim(0,10,63,9,12,0,180,cut,2)
 bar(0,50,0,58,4,57,red)
 route((-208,0,439),(-208,0,369),(-8,0,369),(-8,0,259),(-208,0,259),(-208,0,149),(-8,0,149),(-8,0,99),(22,0,99),(22,0,73),(0,0,73),(0,0,47))
 paths_finish(cut,rust,L)
def jupiter():
 # One folded continuous ridge with inward-sloping buttresses
 for z in range(-70,466):
  c=round(-107*max(0,1-abs(z-205)/212))
  y=0 if z<78 else -59 if 157<=z<=272 else -116 if z>=354 else round(-59*(z-78)/79) if z<157 else -59-round(57*(z-272)/82)
  r=round(76+9*sin(z*.057)+6*sin(z*.15))
  bar(c,y-4,z,r,5,0,'polished_deepslate')
  for h in range(-146,y,5):
   a=r+round((y-h)*.19+6*sin(z*.09+h*.04)+4*cos(z*.4))
   for s in [-1,1]:bar(c+s*a,h,z,4,5,0,B if h%20!=4 else 'tuff')
 # Lower barbican and two offset wickets
 for z in [374,429]:
  for s in [-1,1]:
   bar(39*s,-116,z,28,39,8,D);bar(39*s,-110,z,24,25,6,None)
   for u in range(13,69,9):
    bar(u*s,-116,z+9,2,43,2,K);bar(u*s,-93,z+11,0,8,0,L)
   bar(18*s,-96,z,4,31,10,D)
  bar(0,-84,z,16,6,7,D);rim(0,-97,z+9,13,13,0,180,'polished_basalt',2)
 for z in [177,197,217,237,257]:
  for s in [-1,1]:
   x=-107+s*64
   bar(x,-59,z,2,31,2,B)
   beam((x,-28,z),(-107,-11,z),C,2);beam((x,-29,z),(-107,-29,z),B,1)
   beam((x,-28,z),(-107+s*26,-18,z),B,1)
 for s in [-1,1]:
  for u in range(67):bar(-107+s*u,-10-u//4,216,0,1,43,'deepslate_tiles' if u%14 else C)
  for j in range(3):
   a=(-107+s*(34+j*8),-51,244);b=(s*(44+j*7),4,30)
   beam(a,b,C,2)
   for x,y,z in list(steps(a,b))[::14]:
    bar(x,y-7,z,3,5,2,D);bar(x,y-2,z,3,6,1,'waxed_exposed_copper')
  for z in [-44,29]:
   x=54*s
   beam((x,0,z),(x+19*s,47,z),B,3)
   for k in range(5):bar(x+(16+k)*s,39+3*k,z,6,2,6,C if k%2==0 else 'amethyst_block')
   bar(x+20*s,50,z,1,10,1,'amethyst_block')
 route((0,-116,459),(0,-116,355),(-107,-59,272),(-107,-59,157),(0,0,78),(0,0,48))
 paths_finish('polished_deepslate',D,'ochre_froglight')
def saturn():
 pts=[(-53,-22,367),(-215,-18,384),(-342,-15,308),(-407,-11,186),(-360,-8,60),(-202,-4,-9),(0,0,0)]
 for j,(x,y,z) in enumerate(pts):
  # Different erosion profiles and cross-sections; no shared inverted cone.
  for h in range([29,52,34,65,77,44,92][j]):
   if j==0:bar(x-2*(h//3),y-h,z,76-h,1,24-h//2,S if not h else K)
   if j==1:oval(x+h//3,y-h,z,61-h,48-h//2,S if not h else 'obsidian',4 if h else 0)
   if j==2 and h%3==0:rim(x,y-h,z,53-h//3,54-h//3,-146,116,S if not h else D,2 if h else 4,2)
   if j==3:oval(x,y-h,z,51-h//2,72-h,S if not h else B,3 if h else 0)
   if j==4:
    for s in [-1,1]:oval(x+s*(22+h//5),y-h,z,32-h//3,59-h//2,S if not h else K,4 if h else 0)
   if j==5:bar(x,y-h,z,71-h,1,29-h//2,S if not h else 'polished_blackstone')
   if j==6:oval(x,y-h,z,70-h//2,71-h//2,S if not h else 'blackstone',4 if h else 0)
  if j==0:
   for k in range(-64,70,12):
    bar(x+k,y,z+15,2,11,2,'cut_sandstone');bar(x+k,y+11,z+15,1,2,1,L)
   beam((x+18,y,z-12),(x-8,y+45,z-12),'sandstone',3)
  if j==1:
   for u in range(-36,37):
    h=round(22*sqrt(1-(u/37)**2))
    bar(x+u,y+h,z,0,1,28,'purple_stained_glass' if u%12 else S)
   for v in range(-28,29,7):rim(x,y,z+v,37,22,0,180,S,1)
   for u in [-25,-15,15,25]:bar(x+u,y+1,z,2,2,23,'azalea_leaves')
  if j==2:
   for a in range(-146,117,4):
    t=radians(a);u,v=cos(t),sin(t)
    beam((x+round(52*u),y+5,z+round(52*v)),(x+round((45 if a%20 else 37)*u),y+5,z+round((45 if a%20 else 37)*v)),'gold_block')
   for k in range(8):bar(x,y+k,z-12-4*k,18,1,2,S)
   beam((x,y,z),(x+21,y+43,z),'amethyst_block',2)
  if j==3:
   for h in range(37):
    r=round(sqrt(37**2-h*h));oval(x,y+h,z,r,r,'purple_stained_glass' if h%8 else S,2)
   for u in [-15,15]:rim(x+u,y,z,32,32,0,180,C,1,1)
  if j==4:
   for s in [-1,1]:
    bar(x+27*s,y,z,4,29,4,S)
    rim(x,y+27,z+s*4,29,29,0,360,'purpur_block',1)
   beam((x-24,y+11,z-8),(x+29,y+43,z+12),'tinted_glass',4)
  if j==5:
   for u in range(-56,57,16):
    rim(x+u,y+10,z,22,22,0,180,S,1,1)
    for s in [-1,1]:bar(x+u,y,z+22*s,1,11,1,'cut_sandstone')
  if j==6:
   for v in [-57,-49,-41]:rim(0,12,v,66,78,-8,157,C if v!=-49 else 'end_stone_bricks',3 if v==-49 else 1)
   for a in range(0,158,10):
    bar(66*cos(radians(a)),12+78*sin(radians(a)),-49,3,5,10,'gold_block')
  if j:
   for k,(u,h,v) in enumerate(steps(pts[j-1],pts[j])):
    if j%3==0:bar(u,h-4,v,6,4,6,'end_stone_bricks')
    if k%(10+j)==0:
     for s in [-1,1]:bar(u+s*(6 if j in (3,4) else 0),h-5,v+s*(0 if j in (3,4) else 6),1,9+j,1,S)
     if j%2==0:bar(u,h-4,v,7,2,7,C)
 route(*pts[:-1],(-71,0,4),(-45,0,49),(0,0,49))
 paths_finish(S,'cut_sandstone',L)
def uranus():
 for y in range(-31,151):
  f=sqrt(max(.005,1-((y+31)/183)**1.65))
  for k in range(850):
   a=k*pi/425;d=f*(1+.08*sin(5*a+y*.013)+.043*cos(9*a)+.025*sin(16*a+y*.07))
   x=round(198*d*cos(a)-y*.15+max(0,cos(a))**3*max(0,38-abs(y-68)*.51));z=round(171*d*sin(a)+y*.13)
   bar(x,y,z,2,1,2,'snow_block' if sin(7*a+y*.11)+y*.008>.05 else I if k%47<9 else 'andesite')
 oval(-36,151,20,47,42,'snow_block')
 for j,(r,y) in enumerate([(119,66),(101,33),(83,0)]):
  pts=[]
  for k in range(97):
   a=k*pi/48;d=r+round((3+j*3)*sin((3+j)*a))
   x,z=round(d*sin(a)),round(d*cos(a))
   pts.append((x,y,z))
   if k%9<6:
    bar(x,y-3,z,8,4,8,Q if j==2 else 'stone_bricks')
    if k%3==0:
     u,v=round((d+8)*sin(a)),round((d+8)*cos(a))
     if x>44:bar(u,y,v,2,17,2,G);rim(u,y+9,v,11,9,0,180,G,1,1)
     elif x<-44:
      for h in range(22):bar(u+h//5,y+h,v,2+(h%4==0),1,2,I)
     else:
      for b in [-1,1]:bar(u+b,y,v,0,14,1,'spruce_wood')
      bar(u,y+13,v,3,2,3,P);bar(u,y+11,v+2,0,1,0,L)
  route(*pts)
  if j<2:route(pts[-1],(57,y-17,78),(r-18,y-33,0))
  for v in [-47,0,47]:
   bar(r+14,y-2,v,19,3,16,G);bar(r+33,y,v,1,15,16,G)
   for z in [-14,14]:bar(r+14,y,v+z,20,14,1,G)
   bar(r+14,y+15,v,21,1,16,G)
   for z in [-9,9]:bar(r+26,y+2,v+z,2,3,2,L)
 for y in range(125,168):
  a=round(64*(168-y)/43)
  oval(-48,y,23,a,max(1,round(a*.88)),'snow_block' if y%9 else I,4)
 for j in range(27):
  z=-108+j*8
  for h in range(65+j%7*10):
   r=max(1,11-h//8);bar(-136+round(13*cos(j))+h//6,-30+h,z,r,1,r,I if j%3 else 'blue_ice')
 route((0,66,192),(0,66,119));route((0,0,83),(0,0,48))
 for z in range(126,190):
  bar(0,65,z,8,1,0,'andesite')
  if z%8==0:rim(0,66,z,7,9,0,180,I,1);bar(5,69,z,1,1,1,L)
 paths_finish('polished_andesite',Q,L)
def neptune():
 # Datum y=0 is the final court; no free water in this review overlay.
 levels=[(-177,122,354),(-97,105,284),(-169,88,216),(-92,70,145),(-16,54,98),(0,40,49)]
 for j,(x,y,z) in enumerate(levels):
  r=[126,111,117,98,0,0][j]
  if j<4:
   for h in range(-23,y+1):
    d=round(27+4*cos(h*.13+j))
    if h>=y-2:bar(x,h,z,r,1,d,['smooth_stone','stone_bricks','prismarine','prismarine_bricks'][j])
    else:
     bar(x,h,z-d,r,1,1,'deepslate')
     for s in [-1,1]:bar(x+s*r,h,z,1,1,d,Q)
   for u in range(-r+3,r,14):
    bar(x+u,-23,z+24,2,y+24,2,'prismarine_bricks')
    beam((x+u,y-18,z+25),(x+u,y,z+34),Q,1)
  if j==0:
   for u in range(-115,120,17):
    bar(x+u,y-6,z+27,2,15,2,'stripped_spruce_wood');bar(x+u,y+7,z+27,3,1,3,'iron_block')
    bar(x+u,y,z-13,1,13,1,'prismarine')
   for k in range(21):bar(x,y+14-k//5,z-20+k,119,1,0,'cyan_terracotta')
   for k in range(6):bar(x,y-k,z+29+k*2,94,1,1,'smooth_stone')
  if j==1:
   for u in range(-94,99,24):
    for s in [-1,1]:
     h=9+(u*5+s)%9
     bar(x+u,y,z+s*17,8,h,8,'prismarine')
     bar(x+u,y+1,z+s*17,6,h-2,6,None);bar(x+u,y+1,z+s*10,2,5,3,None)
     bar(x+u,y+h,z+s*17,9,1,9,Q);bar(x+u,y+6,z+s*9,5,2,0,'cyan_stained_glass')
     if districts:
      a=x+u
      if ((u+94)//24+s)%3==0:
       bar(a,y,z+s*28,7,1,6,Q)
       bar(a,y+1,z+s*34,7,1,0,'prismarine_bricks')
       for k in (-7,7):bar(a+k,y+1,z+s*29,0,1,5,Q)
       bar(a,y+1,z+s*19,2,5,10,None)
      elif ((u+94)//24+s)%3==1:
       bar(a,y+1,z+s*12,7,4,3,None)
       for k in (-6,6):bar(a+k,y+1,z+s*10,0,4,0,Q)
      else:
       bar(a,y+1,z+s*17,9,4,1,None)
       bar(a,y,z+s*17,12,1,2,Q)
  if j==2:
   for s in [-1,1]:
    bar(x+s*62,y+24,z,48,2,23,'prismarine_bricks')
    for u in range(19,112,13):
     for v in [-19,19]:
      bar(x+s*u,y,z+v,1,24,2,'prismarine_bricks')
      bar(x+s*u,y+14,z+v,1,1,3,F)
      bar(x+s*u,y+1,z+v-5*(1 if v>0 else -1),4,10,1,'bookshelf')
     rim(x+s*u,y+7,z,19,16,0,180,Q,1,1)
  if j==3:
   for s in [-1,1]:
    bar(x+s*52,y,z,38,3,22,Q);bar(x+s*52,y+3,z,35,2,19,'cyan_stained_glass')
    bar(x+s*52,y+4,z-20,36,9,1,'light_blue_stained_glass')
    for u in range(22,90,13):bar(x+s*u,y+3,z-20,1,11,2,Q)
 # Cantilevered side wharf with stepped winches and recessed boathouses
 for k in range(6):
  x=4+k*31
  bar(x,100,282,15,3,16,'prismarine')
  for v in [-14,14]:
   bar(x,14,282+v,2,102,2,'deepslate_bricks')
   beam((x,73,282+v),(x+15,100,282+v),Q,2)
  if k%2==0:
   rim(x,111,282,14,15,0,180,'prismarine_bricks',1,1)
   bar(x,112,282,1,1,16,C)
   bar(x,103,282,2,6,3,'barrel')
  else:
   for u in [-9,9]:bar(x+u,103,282,2,4,10,'stripped_spruce_wood')
 route((-35,105,284),(4,102,284),(173,102,284))
 # One long arched crossing leads to the dark apse
 for v in [90,106]:
  rim(-6,-19,v,77,63,0,180,Q,2)
  for u in range(-76,77,12):
   h=round(63*sqrt(1-(u/77)**2))-19
   bar(u-6,h,v,1,55-h,1,Q)
  bar(-6,53,v,79,2,3,Q)
 for z in range(-53,56,12):
  rim(0,4,z,61,60,0,180,Q,2)
  for s in [-1,1]:
   bar(s*61,-22,z,3,29,3,'deepslate_tiles');bar(s*57,6,z,1,3,1,'amethyst_block')
 for h in range(-24,1):oval(0,h,0,67,64,'deepslate_tiles',4 if h<0 else 0)
 route(levels[0],levels[1],levels[2],levels[3],(-74,54,98),(62,54,98),(62,40,63),levels[-1])
 route((-74,54,98),(-77,23,58),(-76,0,0),(-31,0,0))
 paths_finish('prismarine_bricks',Q,F)
def earth():
 wood='dark_oak_wood';bark='spruce_wood';raw='stripped_dark_oak_wood'
 # Fluted cambium and tall tears between the buttresses
 for y in range(-127,47):
  for k in range(570):
   a=k*pi/285;r=69+11*(y/110)**2+6*sin(9*a+y*.035)+4*cos(5*a-y*.062)
   if y>14 and sin(5*a)<(y-31)/17:continue
   if -82<y<-23 and sin(a*7+y*.024)>.984:continue
   bar(r*cos(a),y,r*sin(a),2,1,2,raw if k%93<3 else bark if k%31<8 else wood)
 for j,(a,l,r) in enumerate([(0,232,27),(1.25,208,24),(2.36,237,18),(3.27,245,32),(4.9,206,22)]):
  for k in range(l-43):
   t=k/(l-43);u=a+.24*sin(pi*t+j);x=round((k+43)*cos(u));z=round((k+43)*sin(u))
   y=round(-48-74*sqrt(t)+(25*sin(pi*t)**4 if j==1 else 0))
   b=round(r*(1-.82*t))
   for h in range(-b,b+1,3):
    d=round(b*sqrt(max(0,1-(h/b)**2)))
    for s in [-1,1]:
     bar(x-s*d*sin(u),y+h,z+s*d*cos(u),2,3,2,'moss_block' if j==2 and h>0 else wood)
   if j==0 and k%9==0:bar(x,y,z,1,2,1,L)
 rim(-143,-124,84,28,36,12,132,'mossy_stone_bricks',3)
 for s in [-1,1]:bar(-143+s*26,-130,84,4,14,4,'cracked_stone_bricks')
 for j,(x,y,z,r,d) in enumerate([(137,60,-39,106,83),(-88,82,-93,127,107),(-34,48,123,104,84)]):
  for k in range(5):
   a=k*1.25;u=x+round(r*.64*cos(a));v=z+round(d*.65*sin(a))
   elbow=(round(u*.6),22+3*k,round(v*.6))
   beam((round(u*.33),-15,round(v*.33)),elbow,wood,6);beam(elbow,(u,y-3,v),bark,4)
  for h in range(-19,20):
   for u in range(-r,r+1):
    t=1-(u/r)**2-(h/20)**2
    if t<=0:continue
    c=round(12*sin(u*.055+j)+5*sin(h*.17));b=round(d*sqrt(t)*(1+.15*cos(u*.11)+.06*sin(u*.29)))
    m='dark_oak_leaves' if h<0 else 'oak_leaves' if h<12 else 'azalea_leaves'
    for s in [-1,1]:bar(x+u,y+h,z+c+s*b,0,3,4,m)
    if abs(h)>=16 or t<.06:bar(x+u,y+h,z+c,0,1,b,m)
 bar(108,61,34,7,4,5,'flowering_azalea_leaves')
 # Root lintel crossing the approach, cantilever at the heart fork
 rim(0,-125,135,56,41,0,180,wood,8)
 for s in [-1,1]:
  beam((s*59,-29,12),(s*110,0,24),wood,5)
  bar(s*113,-2,24,18,3,14,P)
  for v in [-13,13]:bar(s*113,1,24+v,18,2,0,H)
  route((0,0,49),(s*34,0,49),(s*34,0,24),(s*109,0,24))
 pts=[(0,-116,213),(0,-116,54)]
 for j in range(1,97):
  a=j*pi/24;x,z=round(54*sin(a)),round(54*cos(a));h=-116+round(116*min(j/91,1))
  pts.append((x,h,z))
  beam((x,h-2,z),(round(x*1.36),h-11,round(z*1.36)),wood,2)
  if j%5==0:bar(round(x*1.12),h+3,round(z*1.12),1,2,1,L)
 route(*pts,(0,0,48));paths_finish(P,wood,'verdant_froglight')
def read(d):
 p=d.index(b'\x09\x00\x03pos');n=int.from_bytes(d[p-4:p],'big')
 return np.ndarray((n,3),'>i4',d,p+11,(36,4)).astype(int),np.ndarray(n,'>i4',d,p+31,(36,)).astype(int),p
def build(i):
 global w,off,paths,ids,palette
 name=names[i];paths=[];ids={}
 v1=next(Path('../planet-bosses').glob(f'{i+1:02}*.nbt'))
 d=gzip.decompress(v1.read_bytes());pos,state,p=read(d)
 root=nb.File.parse(io.BytesIO(d[:p-4]+bytes(5)))
 palette=root['palette']
 old=np.array([48,[16,12,26,16,28,16,12,16][i],[34,36,38,34,40,34,36,34][i]])
 off=np.array([520,160,260]);w=np.zeros((860,340,770),np.uint8)
 globals()[name]()
 # Protect V1 in its exact frame, including air. Keep southern approach open.
 a,b,c=off-old;u,v,t=map(int,root['size'])
 w[a:a+u,b:b+v,c:c+t]=0
 y=40 if i in [1,6] else 0
 for z in range(46,63):
  bar(0,y-1,z,4,2,0,['stone_bricks',T,'cut_red_sandstone',D,S,I,Q,P][i])
  bar(0,y+1,z,3,5,0,None)
 if i in (1,6):
  mat=C if i==1 else Q
  for side in [-1,1]:
   bar(side*46,-1,4,21,2,3,mat)
   bar(side*46,1,4,21,4,3,None)
   if i==1:
    route((side*53,0,-38),(side*62,0,4),(side*26,0,4))
    route((side*31,0,-22),(side*53,0,-38))
  if i==6:
   route((-76,0,0),(-26,0,4))
   route((0,40,49),(0,40,66),(-45,40,66),(-74,25,57))
  paths_finish(mat,T if i==1 else D,L if i==1 else F)
 if i==4:
  route((-71,0,4),(-51,0,49),(0,0,49))
  paths_finish(S,'cut_sandstone',L)
 if i==7:
  paths_finish(P,H,'verdant_froglight')

 # Exact combat envelope, including absent voxels in the original.
 radius=[24,25,21,24,23,24,25,24][i]
 for h in range(13):oval(0,h,0,radius,radius,None)
 w[tuple((pos+off-old).T)]=state+1
 assert len(palette)<256
 # Tight physical bounding box, excluding air
 solid=np.array([False]+[b['Name'] not in ('minecraft:air','minecraft:structure_void') for b in palette])
 low=[];high=[]
 for j in range(3):
  k=np.flatnonzero(w.any(axis=tuple(q for q in range(3) if q!=j)));low.append(k[0]);high.append(k[-1]+1)
 w=w[tuple(slice(a,b) for a,b in zip(low,high))].copy();off-=low
 x,y,z=np.nonzero(w);s=w[x,y,z]
 assert np.all(solid[s[[x.argmin(),x.argmax(),y.argmin(),y.argmax(),z.argmin(),z.argmax()]]])
 assert np.array_equal(w[tuple((pos+off-old).T)],state+1)
 root['size']=nb.List[nb.Int](map(int,w.shape));root['DataVersion']=nb.Int(3955)
 root['entities']=nb.List[nb.Compound]();del root['blocks']
 buf=io.BytesIO();root.write(buf)
 target=out/(name+'.nbt')
 with gzip.open(target,'wb',compresslevel=3) as f:
  f.write(buf.getvalue()[:-1]+b'\x09\x00\x06blocks\x0a'+struct.pack('>i',len(s)))
  for start in range(0,len(s),100000):
   sl=slice(start,start+100000);n=len(x[sl])
   data=bytearray(d[p:p+36]*n)
   for k,val in zip([11,15,19,31],[x,y,z,s-1]):np.ndarray(n,'>i4',data,k,(36,))[:]=val[sl]
   f.write(data)
  f.write(b'\0')
 data=gzip.decompress(target.read_bytes());xyz,states,_=read(data)
 assert len(xyz)==len(s) and np.array_equal(w[tuple(xyz.T)],states+1)
 court=np.array([1600 if i==7 else 0,[80,5,171,86,162,92,5,88][i],-107])
 origin=court-off
 lod=[(q+off-old).tolist() for q,n in zip(pos,state) if palette[int(n)]['Name']=='minecraft:lodestone']
 manifest=dict(name=name,size=w.shape,solid=int(solid[s].sum()),sha256=hashlib.sha256(target.read_bytes()).hexdigest(),
  dimension=('sol:thuy sol:kim sol:hoa sol:moc sol:tho sol:bang sol:hai minecraft:overworld').split()[i],
  v1=v1.name,v1offset=(off-old).tolist(),v1records=len(pos),v1radius=[24,25,21,24,23,24,25,24][i],
  lodestonesLocal=lod,courtFloorLocal=off.tolist(),courtFloorWorld=court.tolist(),origin=origin.tolist(),routesRelativeToCourt=paths)
 (out/(name+'.json')).write_text(json.dumps(manifest,indent=1))
 print(name,w.shape,len(s),origin,flush=True)
if __name__=='__main__':
 for name in sys.argv[1:] or names:
  try:build(names.index(name))
  except Exception:
   import traceback;traceback.print_exc()
   raise
