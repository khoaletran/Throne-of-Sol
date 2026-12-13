# Built in forge.py's geometry context. All coordinates are relative to the nave.
def sanctuary(i):
 for r in (3,7,8):ring(0,0,0,r,A if r!=7 else L,False)
 for s in (-1,1):
  for z,h in [(-8,13),(7,6)]:
   x=s*8
   box(x-1,1,z-1,x+1,h-3,z+1,W)
   box(x,2,z+2,x,h-4,z+2,L)
   box(x-1,h-3,z-1,x+1,h-3,z+1,A)
   box(x,h-2,z,x,h,z,W);put(x,h+1,z,L)
  for k in range(9):
   h=9+(8-k)//2
   box(s*k,h,-9,s*k,h+1,-8,W);put(s*k,h,-7,A)
  box(s*2,0,1,s*2,0,10,A)
  box(s*5,1,-8,s*5,10,-8,W)
 ring(0,8,-8,4,A)
 for j in range(i+1):put(j-i//2,3,-8,L)
 for a in range(8):
  t=a*pi/4+i*pi/16
  beam(0,8,-8,round(3*cos(t)),8+round(3*sin(t)),-8,0,G)
 put(0,8,-7,L)

def glasshouse(x,y,z,r,metal,glass):
 # Solid shell, eight meridians, a planted floor and a south-facing door.
 for dz in range(-r,r+1):
  w=round(sqrt(r*r-dz*dz))
  box(x-w,y-2,z+dz,x+w,y,z+dz,W)
  box(x-w,y+1,z+dz,x+w,y+r+2,z+dz,'air')
  if abs(dz)<r-2 and w>4:
   for s in (-1,1):
    a=x+s*(w-3)
    put(a,y+1,z+dz,'moss_block')
    put(a,y+2,z+dz,'flowering_azalea' if dz%3 else L)
 for h in range(r+1):
  q=round(sqrt(r*r-h*h))
  for dz in range(-q,q+1):
   a=round(sqrt(q*q-dz*dz))
   prev=round(sqrt(max(0,r*r-(h+1)**2-dz*dz)))
   w=min(a,prev,round(sqrt(max(0,q*q-(abs(dz)+1)**2))))
   for s in (-1,1):
    u,v=sorted((s*a,s*w))
    box(x+u,y+3+h,z+dz,x+v,y+3+h,z+dz,metal if h in (0,1,r) else glass)
 for j in range(8):
  t=j*pi/4
  a,b=x+round(r*cos(t)),z+round(r*sin(t))
  box(a,y+1,b,a,y+4,b,W);put(a,y+5,b,L)
  for k in range(1,2*r+1):
   f=pi*k/(4*r)
   put(x+round(r*cos(t)*cos(f)),y+3+round(r*sin(f)),z+round(r*sin(t)*cos(f)),metal)
 ring(x,y+1,z,r,W,False);ring(x,y+2,z,r,glass,False)
 box(x-1,y+1,z+r-1,x+1,y+4,z+r+1,'air')
 box(x,y+1,z,x,y+4,z,metal);put(x,y+5,z,L)
 ring(x,y+5,z,3,metal,False,.45)

def standard(x,y,z,cloth,emblem):
 box(x-3,y,z,x+3,y,z,'gold_block')
 for j in range(-2,3):
  h=y-14+abs(j)
  box(x+j,h,z,x+j,y-1,z,cloth);put(x+j,h,z,'gold_block')
 for u,v in emblem:put(x+u,y-6+v,z+1,'gold_block')

def abbey_details():
 for s in (-1,1):
  for x in [11,25]:
   standard(x*s,25,-34,'purple_concrete',[(0,k) for k in range(-3,4)]+[(k,0) for k in range(-2,3)])
  for j in range(10):
   x=s*(16+j*3)
   y=53-j*2
   box(x-1,y,-44,x+1,y+1,-42,W)
   box(x-1,y+2,-42,x+1,y+2,-42,A)
   if j%2==0:box(x,0,-43,x,y,-43,'polished_blackstone_bricks')
  for z in range(-30,36,8):
   x=s*39
   box(x-1,1,z-1,x+1,1,z+1,'moss_block')
   box(x,2,z,x,9,z,'spruce_log')
   for k in range(3):
    r=2-k;box(x-r,3+k*3,z-r,x+r,5+k*3,z+r,'spruce_leaves[persistent=true]')
   put(x,12,z,L)
 for i,(x,z) in enumerate(pads):
  u,v=front[i]
  for a in (-1,1):
   px,pz=x+5*u+2*a*v,z+5*v+2*a*u
   box(px,2,pz,px,5,pz,A);put(px,6,pz,L)
  for j in range(8,19):
   put(round(x*j/20),0,round(z*j/20),A if j%4 else L)
 for r,b in [(1,L),(2,A),(4,L),(5,A),(13,A),(23,A),(35,A)]:ring(0,0,0,r,b,False)
 # Armillary above the east library
 box(48,13,0,48,21,0,A)
 for r in (8,9):ring(48,28,0,r,A)
 ring(48,28,0,11,A,False,.45)
 for h in range(-4,5):
  r=round(sqrt(16-h*h))
  if r:ring(48,28+h,0,r,L,False)
  else:put(48,28+h,0,L)
 for j in range(16):
  t=j*pi/8
  beam(round(25*cos(t)),63+round(25*sin(t)),-56,round(32*cos(t)),63+round(32*sin(t)),-56,0,A)

def crypt(i):
 # Switchback stairs connect each floor to a continuous east aisle.
 deep=i==6
 n=6 if deep else 5
 mat='dark_prismarine' if deep else 'cut_sandstone'
 trim='sea_lantern' if deep else 'gold_block'
 box(16,-n*10-3,-110,60,0,-70,'deepslate_tiles')
 box(16,0,-110,24,0,-70,W)
 box(15,1,-84,32,5,-78,'air')
 box(16,0,-84,32,0,-78,W)
 for j in range(n):
  y=-10*(j+1)
  box(18,y+1,-108,58,y+9,-72,'air')
  box(18,y,-108,58,y,-72,mat)
  for x in (21,36,52):
   for z in (-104,-95,-86,-75):
    box(x,y+1,z,x,y+9,z,W)
    for h in (1,7,9):box(x-1,y+h,z-1,x+1,y+h,z+1,trim if h==7 else mat)
    for s in (-1,1):
     for t in range(4):put(x+s*t,y+6+t,z,mat)
  cx=44
  for r in (3,6,8):ring(cx,y,-94,r,trim if r!=6 else W,False)
  for k in range(8):
   a=k*pi/4;x=cx+round(6*cos(a));z=-94+round(6*sin(a))
   h=2+(j+k)%5
   box(x,y+1,z,x,y+h,z,'amethyst_block' if deep else 'chiseled_sandstone')
   put(x,y+h+1,z,L)
  if deep:
   box(38,y+1,-107,50,y+8,-106,'blue_ice')
   for x in range(39,51,3):box(x,y+1,-105,x,y+8,-105,L)
  else:
   for h in range(4):box(40+h,y+1+h,-98+h,48-h,y+1+h,-90-h,mat)
  for k in range(10):
   x=23+k if j%2==0 else 32-k
   h=y+9-k
   lane=-81 if j%2==0 else -76
   box(x,h+1,lane-1,x,h+6,lane+1,'air')
   box(x,h,lane-1,x,h,lane+1,W);put(x,h,lane-1,trim)
  for x in (22,33):
   box(x,y+1,-83,x,y+7,-75,'air');put(x,y,-81,L)
  if j==n-1:
   box(43,y+1,-95,45,y+4,-89,'air')
   plaque(44,y+1,-94,'vault'+str(i),'Ký ức dưới đáy',trim)
 # Restore the original court edge beneath the portal and a level stair landing.
 box(16,0,-83,22,0,-79,W)
 box(17,1,-83,22,6,-79,'air')

def vista(i):
 dark='polished_blackstone_bricks'
 copper='waxed_cut_copper'
 gold='gold_block'
 # A second, pointed portal frames the approach to the nave.
 for s in (-1,1):
  for j in range(3):
   x=s*(8+2*j)
   box(x,1,-61-j,x,23+j,-61-j,dark)
   box(x,4,-60-j,x,21+j,-60-j,L if j==1 else A)
   beam(x,22+j,-61-j,0,34+3*j,-61-j,1,dark)
   beam(x,22+j,-59-j,0,34+3*j,-59-j,0,A)
  standard(s*17,26,-60,['red','red','orange','black','purple','cyan','blue','green','red'][i]+'_concrete',
   [(0,k) for k in range(-3,4)]+[(k,0) for k in range(-2,3)] if i!=3 else [(2-k//2,3-k) for k in range(8)])
  for z in range(-105,-74,6):
   x=s*20
   box(x,22,z,x,26,z,L)
   beam(x,26,z,0,34,z,0,A)
  for z in range(-37,-12,6):
   x=s*5
   box(x,-6,z,x,-3,z,dark);put(x,-2,z,L)
 if i==0:
  for s in (-1,1):
   for x,z in [(38,-82),(52,-105)]:
    glasshouse(x*s,19,z,11,gold,'orange_stained_glass')
    for dx in (-8,8):box(x*s+dx,-8,z,x*s+dx,19,z,dark)
   for j in range(55):
    x=s*(21+j);h=99-round(37*sin(j*pi/54)+j*.7)
    box(x-1,h,-105,x+1,h+1,-104,dark)
    if j%3==0:put(x,h,-103,copper)
   for z in (-26,-59):
    x=60*s
    for j in range(-8,9):
     h=48+j//2
     box(x+j,h,z-5,x+j,h,z+5,gold if j%4==0 else 'black_stained_glass')
     for q in (-5,0,5):put(x+j,h,z+q,gold)
    box(x,40,z,x,48,z,dark)
  for a in range(12):
   t=a*pi/6
   beam(round(4*cos(t)),21+round(4*sin(t)),-58,round(10*cos(t)),21+round(10*sin(t)),-58,0,L)
 elif i==1:
  for s in (-1,1):
   for x,z,r in [(39,-55,15),(50,-94,13)]:
    x*=s
    box(x-9,-9,z-9,x+9,15,z+9,dark)
    glasshouse(x,16,z,r,copper,'yellow_stained_glass')
    for v in (-1,1):
     a=x+v*(r+1)
     box(a,1,z,a,16,z,copper);box(a,1,z+1,a,15,z+1,L)
     box(min(a,x),15,z,max(a,x),16,z,copper)
   for k in range(5):
    x=s*(74+k*3)
    h=32+9*(k%3)
    box(x-1,-22,-89,x+1,h,-87,dark)
    for y in range(4,h,6):box(x-1,y,-89,x+1,y,-87,copper)
    put(x,h+1,-88,'campfire')
  for k in range(16):
   t=k*pi/8;x=round(40*cos(t));z=-94+round(40*sin(t))
   box(x,44+k%4*3,z,x,60,z,'chain');put(x,43+k%4*3,z,L)
 elif i==2:
  for s in (-1,1):
   for k in range(70):
    z=-140+k
    h=round(32+14*cos(k*.19)+8*sin(k*.54))
    x=s*(76+round(4*sin(k*.33)))
    for y in range(-26,h,6):box(x-9,y,z,x+9,y+5,z,['terracotta','red_sandstone','orange_terracotta','brown_terracotta'][(y//6)%4])
   x=s*44
   box(x-5,-9,-118,x+5,6,-68,'red_sandstone')
   box(x-3,1,-114,x+3,5,-68,'air')
   for z in range(-112,-67,7):arch(x,z,3,4);put(x,5,z,L)
 elif i==3:
  for s in (-1,1):
   x=s*41
   for r in (11,12,14):ring(x,24,-51,r,copper if r!=12 else gold)
   for k in range(12):
    t=k*pi/6
    beam(x,24,-51,x+round(13*cos(t)),24+round(13*sin(t)),-51,1,copper)
   for z in (-42,-92,-138):
    x=81*s
    for j in range(10):box(x-j,-21+2*j,z-j,x+j,-20+2*j,z+j,'basalt')
    box(x-8,-1,z-8,x+8,0,z+8,dark)
    for y in range(1,35,6):
     box(x-1,y,z-1,x+1,y+5,z+1,'amethyst_block')
     box(x-2,y,z-2,x+2,y,z+2,copper)
    put(x,37,z,L);put(x,38,z,'lightning_rod')
  for r in [13,15,21]:ring(0,87,-98,r,'orange_stained_glass' if r!=15 else L,False,.25)
 elif i==4:
  for r in [46,48,51]:ring(0,56,-115,r,gold if r!=48 else L)
  for s in (-1,1):
   for z in [-45,-95]:
    x=49*s
    glasshouse(x,24,z,12,'quartz_bricks','purple_stained_glass')
    for j in range(-10,11,5):box(x+j,0,z,x+j,24,z,dark)
   for k in range(81):
    t=pi*k/80
    x=s*round(61*sin(t));z=-88+round(46*cos(t))
    box(x-2,15,z-2,x+2,16,z+2,dark)
    if k%5==0:
     box(x,-10,z,x,17,z,'quartz_pillar');put(x,18,z,L)
  crypt(i)
 elif i==5:
  for s in (-1,1):
   for k in range(12):
    x=s*(12+5*k);z=-75-k%3*12
    h=83-4*k
    for j in range(12):
     w=5-j//2;u=x+s*j
     box(u-w,h-36+3*j,z-w,u+w,h-34+3*j,z+w,['packed_ice','blue_ice','light_blue_stained_glass'][j%3])
     put(u,h-34+3*j,z+w+1,L)
  for k in range(6):
   t=k*pi/3
   for r in range(16):
    x=round(r*cos(t));z=-90+round(r*sin(t));put(x,0,z,L)
    if r in [6,10]:
     for s in (-1,1):beam(x,0,z,x+round(5*cos(t+s*.8)),0,z+round(5*sin(t+s*.8)),0,L)
 elif i==6:
  for k in range(15):
   for j in range(30):
    t=k*2*pi/15+j*.029;r=9+j*1.18
    x=round(r*cos(t));y=55+round(r*sin(t));z=-76-j//3
    box(x-2,y-2,z-4,x+2,y+2,z,'dark_prismarine')
    box(x-1,y-1,z,x+1,y+1,z+1,'amethyst_block')
    put(x,y,z+2,L if j%3==0 else 'blue_stained_glass')
  for x in (-4,0,4):box(x,32,-58,x,39+(x==0)*4,-58,L)
  box(-4,32,-58,4,32,-58,L);box(0,25,-58,0,32,-58,L)
  crypt(i)
 elif i==7:
  for s in (-1,1):
   for k in range(9):
    x=s*(37+5*k);z=-75-7*(k%4);h=25+(k*7)%17
    box(x-2,-14,z-2,x+2,h,z+2,'dark_oak_log')
    for j in range(6):
     a=9-j
     box(x-a,h+j*2,z-a,x+a,h+j*2+1,z+a,'flowering_azalea_leaves[persistent=true]')
    for j in (-6,6):box(x+j,h-13,z+8,x+j,h,z+8,'vine[north=true]')
  ring(0,58,-66,19,'waxed_oxidized_copper');ring(0,58,-66,21,gold)
  ring(0,58,-66,24,copper,False,.42)
 else:
  for s in (-1,1):
   for j in range(90):
    x=s*(42+round(42*sin(j*pi/90)))
    h=23+j
    z=-127+j
    box(x-3,h,z-3,x+3,h+1,z+3,'magma_block')
    box(x-1,h,z+3,x+1,h+1,z+4,L)
   for z in range(-50,6,2):put(s*3, min(10,max(-6,z+6)) if z>=-39 else -min(6,(z+54)//2),z,L)

 # Reinstate the mine through the new footings. South ledge opens onto stairs at the north end.
 if i!=8:
  box(-35,-6,-54,-32,-6,-44,W)
  box(-35,-5,-54,-32,-1,-44,'air')
  for t in range(6):
   box(-40,-5-t,-54+t,-36,-1,-54+t,'air')
   box(-40,-6-t,-54+t,-36,-6-t,-54+t,A)
  box(-40,-12,-48,-36,-12,-40,W)
  box(-40,-11,-48,-36,-5,-40,'air')
  put(-38,-11,-43,L)
 # Raised central lancet, illuminated inner tracery and layered cap stones.
 for s in (-1,1):
  for a in (11,21):
   x=a*s
   h=48 if a==11 else 37
   box(x-2,26,-70,x+2,h,-66,dark)
   for q in (-1,1):
    box(x+q,29,-65,x+q,h-2,-65,L)
    box(x+2*q,25,-65,x+2*q,h+6,-65,'polished_blackstone_wall')
    put(x+2*q,h+7,-65,L)
   for k in range(3):
    w=2-k
    box(x-w,h+k*5,-68-w,x+w,h+4+k*5,-68+w,dark)
    put(x,h+k*5,-65,A)
   box(x,h+15,-68,x,h+19,-68,A)
 for j in range(-13,14):
  h=61-abs(j)*2
  box(j,31,-72,j,h,-69,dark)
  box(j,h-2,-68,j,h,-68,'polished_deepslate')
  put(j,h-2,-67,A)
  if abs(j)%4==0:box(j,38,-68,j,h-5,-68,L)
 rose(0,42,-66,9)
 if i==3:
  for k in range(18):box(3-k//3,50-k,-62,4-k//3,50-k,-62,'ochre_froglight')
  box(-4,42,-62,4,42,-62,'ochre_froglight')
 if i==6:
  for x in (-4,0,4):box(x,37,-61,x,46+(x==0)*4,-61,L)
  box(-4,37,-61,4,37,-61,L);box(0,32,-61,0,37,-61,L)
def outpost(i):
 # Optional expedition from the arrival terrace. A different profile and route per world.
 s=(-1,1,-1,1,-1,1,-1,1)[i]
 x=s*[36,46,55,64,57,48,38,32][i]
 z=[5,7,3,6,8,5,5,4][i]
 b=['obsidian','waxed_oxidized_cut_copper','red_sandstone','polished_basalt','quartz_bricks','packed_ice','dark_prismarine','mossy_stone_bricks'][i]
 for k in range(6,abs(x)+1):
  h=10+round(3*sin(min(1,(k-6)/(abs(x)-19))*pi))*(-1 if i%2 else 1)
  u=s*k
  box(u,h-2,z-2,u,h,z+2,W)
  box(u,h+1,z-2,u,h+6,z+2,'air')
  for q in (-2,2):
   put(u,h,z+q,A)
   if k%6==0:
    box(u,h-12,z+q,u,h+1,z+q,b);put(u,h+2,z+q,L)
 box(min(4*s,6*s),8,z-2,max(4*s,6*s),10,z+2,W)
 box(min(4*s,7*s),11,z-2,max(4*s,7*s),17,z+2,'air')
 for k in range(11):
  w=2+k
  box(x-w,-10+k*2,z-w,x+w,-9+k*2,z+w,b if k%3 else W)
 box(x-12,10,z-12,x+12,10,z+12,W)
 box(x-12,11,z-12,x+12,35,z+12,'air')
 ring(x,10,z,10,A,False)
 if i in (1,4,7):
  glasshouse(x,10,z,11,b,G)
  box(min(x,x-12*s),11,z-2,max(x,x-12*s),15,z+2,'air')
 if i==0:
  for j in range(-10,11):
   y=28+j//2
   box(x+j,y,z-7,x+j,y,z+7,'tinted_glass' if j%5 else A)
   for q in (-7,0,7):put(x+j,y,z+q,A)
  for q in (-7,7):box(x,11,z+q,x,28,z+q,b)
 elif i==2:
  for k in range(6):
   for j in (-1,1):
    u=x+s*(2*k-6)
    beam(u,10,z+j*10,u,19,z+j*7,1,'bone_block')
    beam(u,19,z+j*7,u,23,z,1,'bone_block')
 elif i==3:
  for r in (6,8,10):ring(x,23,z,r,'waxed_copper_block',False,.4)
  for q in (-7,7):
   box(x,11,z+q,x,24,z+q,b);put(x,25,z+q,'lightning_rod')
 elif i==5:
  for q in (-1,1):
   for j in range(7):
    u=x-9+j*3
    beam(u,10,z+q*8,u+3,15+j*3,z+q*8,1,'blue_ice')
    put(u+3,16+j*3,z+q*8,L)
 elif i==6:
  for q in (-8,8):
   box(x-2,11,z+q-2,x+2,30,z+q+2,b)
   for y in (15,22,29):box(x-3,y,z+q-3,x+3,y,z+q+3,L)
   ring(x,32,z+q,4,'purple_stained_glass',False)
 box(min(x,x-12*s),10,z-2,max(x,x-12*s),10,z+2,W)
 box(min(x,x-12*s),11,z-2,max(x,x-12*s),14,z+2,'air')
 plaque(x,11,z,'relic'+str(i),relics[i],L)
relics=['Gương đen','Vườn lọc mây','Hành lang xương','Cuộn thu sét','Vườn vành đai','Kim băng','Đèn vực sâu','Thiên cầu rêu']

# Colour pass runs after all masonry, including the underground stairs.
def chroma(i):
 palette(i)
 base,edge,lit,pane=[
  ('blackstone','waxed_cut_copper','shroomlight','orange'),
  ('waxed_oxidized_copper','waxed_cut_copper','glowstone','lime'),
  ('red_sandstone','yellow_terracotta','ochre_froglight','red'),
  ('crying_obsidian','waxed_cut_copper','pearlescent_froglight','magenta'),
  ('purpur_block','gold_block','pearlescent_froglight','purple'),
  ('blue_ice','snow_block','sea_lantern','cyan'),
  ('blue_concrete','amethyst_block','sea_lantern','blue'),
  ('moss_block','waxed_oxidized_cut_copper','verdant_froglight','lime'),
  ('red_nether_bricks','gold_block','shroomlight','red')][i]
 glass=pane+'_stained_glass'
 hot=i in (0,1,8)
 for s in (-1,1):
  # Fluted twin lanterns. Lava columns are completely enclosed before placing any fluid.
  x=s*27
  for h in range(0,42,7):
   w=4 if h in (0,35) else 3
   box(x-w,h,-56-w,x+w,h+1,-56+w,edge)
   box(x-3,h+2,-59,x+3,h+6,-53,base)
   for q in (-3,3):
    box(x+q,h+2,-52,x+q,h+6,-52,'polished_blackstone_bricks')
    put(x+q,h+5,-51,lit)
  box(x-3,41,-59,x+3,43,-53,edge)
  box(x-2,44,-58,x+2,47,-54,base)
  box(x-1,48,-57,x+1,51,-55,lit)
  box(x,52,-56,x,60,-56,edge)
  box(x-2,2,-54,x+2,40,-52,base)
  box(x-1,2,-52,x+1,40,-52,'glass' if hot else glass)
  box(x-1,2,-53,x+1,40,-53,'lava' if hot else lit)
  for y in (8,17,26,35):
   box(x-2,y,-51,x+2,y,-51,edge)
   put(x,y,-50,lit)
  # Coloured ribs follow the slope of the gate.
  for j in range(11):
   u=s*(11-j)
   box(u,24+j,-58,u,25+j,-58,base)
   put(u,23+j,-58,lit if j%3==0 else edge)
  for j in (7,13,20):
   u=s*j
   box(u,5,-61,u,20,-61,base)
   box(u,6,-60,u,19,-60,lit)
   box(u,6,-59,u,19,-59,glass)
  for z in range(-52,-13):
   y=-min(6,(z+54)//2)
   put(s*3,y,z,edge if z%4==0 else lit)
   if z>-40:put(s*2,y,z,base)
  # Close foreground ornamental basins, with glass covers and nonflammable lining.
  for z in (-34,-20):
   x=s*15
   box(x-5,-12,z-4,x+5,-6,z+4,base)
   box(x-4,-5,z-3,x+4,-5,z+3,'glass' if hot else glass)
   box(x-4,-6,z-3,x+4,-6,z+3,'lava' if hot else lit)
   for q in (-5,5):
    box(x+q,-5,z-4,x+q,-5,z+4,edge)
    for v in (-4,4):put(x+q,-4,z+v,lit)
   for v in (-4,4):box(x-4,-5,z+v,x+4,-5,z+v,edge)
  # Different silhouettes to either side of the nave, visible from the arrival deck.
  if i in (0,8):
   for k in range(7):
    x=s*(33+k*4);z=-69-k*3
    h=(19+6*k if i==0 else 71-6*k)
    beam(x,14,z,x+s*7,h,z,2,'obsidian')
    beam(x,14,z+3,x+s*7,h,z+3,0,'magma_block')
    put(x+s*7,h+2,z,lit)
  elif i==1:
   for y in (19,26,33):
    x=s*41
    box(x-6,y,-40,x+6,y,-40,'waxed_oxidized_copper')
    for q in (-6,6):box(x+q,y-6,-40,x+q,y,-40,'waxed_cut_copper')
    put(x,y,-39,lit)
  elif i==2:
   for k in range(15):
    x=s*(38+k*2);z=-57-k
    for j in range(7+k%5):
     box(x-2,j*5,z-4,x+2,j*5+4,z,['terracotta','orange_terracotta','red_sandstone','brown_terracotta','yellow_terracotta'][j%5])
    box(x-1,4,z+1,x+1,9+k%4*4,z+1,'chiseled_red_sandstone')
    put(x,10+k%4*4,z+1,lit)
  elif i==3:
   for j in range(5):
    x=s*(35+j*6);z=-72
    h=37+6*j
    box(x-1,20,z-1,x+1,h,z+1,'crying_obsidian')
    box(x,23,z+2,x,h,z+2,'magenta_stained_glass')
    ring(x,h,z,3,'amethyst_block',False);put(x,h+1,z,lit)
    if j<4:
     beam(x,h,z,x+s*4,h+8,z,0,lit)
     beam(x+s*4,h+8,z,x+s*6,h+6,z,0,lit)
  elif i==4:
   for j in range(7):
    x=s*(33+j*5);z=-39-j*2
    box(x,10,z,x,24,z,'cherry_log')
    for h in range(3):
     r=4-h
     box(x-r,21+h*2,z-r,x+r,22+h*2,z+r,'cherry_leaves[persistent=true]')
    put(x,20,z+2,lit)
  elif i==5:
   for j in range(9):
    x=s*(33+j*4)
    beam(x,9,-56,x+s*5,20+j*4,-56,2,'blue_ice')
    beam(x,9,-53,x+s*5,20+j*4,-53,0,'sea_lantern')
    put(x+s*5,23+j*4,-56,'snow_block')
  elif i==6:
   for j in range(7):
    x=s*(32+j*5);z=-42-j*3;h=19+j%3*9
    for r in (2,3,4):ring(x,h+4-r,z,r,'purple_stained_glass',False)
    box(x-1,h-1,z-1,x+1,h+1,z+1,lit)
    for q in (-2,0,2):box(x+q,h-8-abs(q),z,x+q,h-1,z,'end_rod')
  elif i==7:
   for j in range(8):
    x=s*(35+j*4);z=-51-j*3
    h=26+j*3
    box(x-1,3,z-1,x+1,h,z+1,'dark_oak_log')
    for k in range(3):
     w=7-k
     box(x-w,h+k*2,z-w,x+w,h+k*2+1,z+w,'flowering_azalea_leaves[persistent=true]' if j%2 else 'oak_leaves[persistent=true]')
    box(x,h-11,z+5,x,h,z+5,'chain');put(x,h-12,z+5,lit)
 for r in (7,9):
  ring(0,42,-62,r,edge if r==9 else lit)
 for j in range(12):
  t=j*pi/6
  beam(round(3*cos(t)),42+round(3*sin(t)),-62,round(6*cos(t)),42+round(6*sin(t)),-62,0,glass)

 # North wall of the solar copy intersects the top of the stair.
 if i==8:
  for z in range(-3,5):
   h=z+6
   box(-3,h+1,z,3,h+6,z,'air')
   box(-3,h-1,z,3,h,z,W)
   for x in (-3,3):put(x,h,z,L)
