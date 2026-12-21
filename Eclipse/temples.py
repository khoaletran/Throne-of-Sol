# The main temples are separate from the optional 096 districts.
import random
levels[:8]=[80,96,171,86,162,92,96,88]
titles[:8]=['Thành Nhật thực','Địa cung Hổ phách','Hạm điện Sa phong','Pháo đài Lôi tích','Vương điện Vành đai','Cung Tuyết tâm','Điện Triều thẳm','Thánh đường Mộc tâm']
abb='sol:tuvien'
deep97=(1,6)
exec((R/'halo5.py').read_text(encoding='utf8'))
def abbey97():
 global lines
 # The monastery is the only structure in its flat void dimension.
 wr(root/'dimension/tuvien.json',js(dict(type=abb,generator=dict(type='minecraft:flat',settings=dict(layers=[dict(block='minecraft:air',height=1)],biome='minecraft:the_void',structure_overrides=[],features=False,lakes=False)))))
 typ=json.loads((root/'dimension_type/tho.json').read_text())
 typ.update(fixed_time=13000,ambient_light=.42,effects='minecraft:overworld')
 wr(root/'dimension_type/tuvien.json',js(typ))
 lines=[c for c in lines if not c.startswith('setworldspawn')]
 for k in range(14):
  r=round(59*(1-k/14)**.65)
  disk(0,-8-2*k,-2,r,'deepslate_tiles' if k%4 else 'polished_blackstone',2)
 for j in range(32):
  a=j*pi/16;x=round(55*cos(a));z=-2+round(55*sin(a))
  box(x,-19-j%5,z,x,-7,z,'deepslate_tile_wall');put(x,-20-j%5,z,'shroomlight')
 box(-2,-35,47,2,-1,48,'air')
 plaque(0,1,13,'leave97','Overworld • Hạ giới','lodestone')
 begin=len(lines);refine97(9);fn('refine9','\n'.join(lines[begin:]))
 if crown:halo5(False)
 build('hub',abb,0,120,0,(-64,-68,63,56),None,lines)
 lines=[]
 box(-10,-4,-8,10,0,12,'stone_bricks')
 box(-10,1,-8,10,12,12,'air')
 for s in (-1,1):
  for z in (-5,10):needle(8*s,0,z,14)
  for x in (3,8):bay(s*x,1,-5,7)
  for z in range(-4,11,3):put(s*9,1,z,'lantern')
 for r in (4,7):ring(0,0,1,r,'gold_block',False)
 for j in range(9):
  box(-2,-j,12+j,2,-j,12+j,'stone_bricks')
  box(-2,1-j,12+j,2,6-j,12+j,'air')
 marker(0,1,0,'landing')
 plaque(0,1,-3,'enter97','Tu viện trên mây','lodestone')
 lines.append('setworldspawn ~ ~1 ~4 180')
 build('rlanding',ow,0,None,0,(-11,-9,11,21),None,lines)

def ribs97(x,y,z,r,h,mat):
 for j in range(16):
  a=j*pi/8
  for k in range(31):
   t=k*pi/60;u=x+round(r*cos(a)*cos(t));v=z+round(r*sin(a)*cos(t))
   put(u,y+round(h*sin(t)),v,glow if k%7==0 else mat)

def lancet97(x,y,z,r,h):
 # Open arch, deeply recessed lit lining and crockets. The opening stays full height at centre.
 for s in (-1,1):
  for j in range(3):
   u=x+s*(r+j);v=z-j
   box(u,y,v,u,y+h+j,v,brick)
   box(u,y+2,v+1,u,y+h-2,v+1,wall if j!=1 else rib)
   for k in range(r+j+1):
    w=u-s*k;top=y+h+j+round(k*.84+k*k*.039)
    box(w,top,v,w,top+2,v,brick if j!=1 else rib)
    put(w,top-1,v,stair+'[half=top,facing='+('east' if s==1 else 'west')+']')
    if k%3==0:put(w,top+3,v,glow)
  needle(x+(r+4)*s,y,z-1,h+12)
 put(x,y+h+r-1,z,glow)
def gear97(x,y,z,r):
 for d in (r-2,r,3):ring(x,y,z,d,rib if d!=r-2 else glow)
 for j in range(16):
  a=j*pi/8;u=x+round(r*cos(a));v=y+round(r*sin(a))
  box(u-1,v-1,z-1,u+1,v+1,z,rib)
  if j%2==0:beam(x,y,z,u,v,z,0,'gold_block')
 put(x,y,z+1,glow)
def stripe97(x,z,X,Z,b,y=0):
 beam(x,y,z,X,y,Z,0,b)

def plinth97(x,z,r,h,mat):
 for j in range(0,h,2):
  w=max(1,round(r*(1-j/h)**.65))
  disk(x,-2-j,z,w,mat if j%8 else brick,2)
 disk(x,0,z,r,brick)
 ring(x,0,z,r-2,rib,False)
 for k in range(12):
  t=k*pi/6;u=x+round((r-3)*cos(t));v=z+round((r-3)*sin(t))
  box(u,-h//2,v,u,-1,v,wall);put(u,-h//2-1,v,glow)
def link97(x,z,X,Z,w=2):
 n=max(abs(X-x),abs(Z-z))
 for j in range(n+1):
  u=x+round((X-x)*j/n);v=z+round((Z-z)*j/n)
  box(u-w,-2,v-w,u+w,0,v+w,brick)
  if j%5==0:put(u,0,v,glow)
  if 6<j<n-6:
   for s in (-1,1):
    a=u+(w*s if abs(Z-z)>=abs(X-x) else 0)
    b=v+(w*s if abs(Z-z)<abs(X-x) else 0)
    put(a,1,b,wall)
    if j%6==0:put(a,2,b,lan)

def ground97(i):
 # Flatten only the build footprint. Stepped foundations actually meet the strata below.
 mat='basalt' if i==0 else 'tuff'
 box(-82,1,-159,82,61,16,'air')
 for z in range(-158,17):
  w=round(71+5*sin(z*.23)+4*cos(z*.42))
  box(-w,-42,z,w,0,z,mat)
  for j in range(1,5):
   box(-w-3*j,-45,z,w+3*j,-4*j,z,mat)
 for s in (-1,1):
  for j in range(7):
   x=s*(42+6*j);z=-130+round(19*sin(j*1.8))
   h=(46 if i==3 else 22)+round(10*sin(j))
   for k in range(12):
    r=15-k;u=x-s*k//2
    disk(u,h*k//12,z,r,'blackstone' if k%3 else 'polished_basalt',h//12+2)
  if i==0:
   for x,z,r in [(49,-15,14),(70,-44,10),(62,-84,13)]:
    for k in range(r,1,-1):
     h=-1-(r-k)//2
     disk(x*s,h,z,k,'tuff' if k%3 else 'smooth_basalt')
     disk(x*s,h+1,z,k,'air',2-h)
    disk(x*s,-(r//2),z,3,'magma_block')
   for z in range(-115,-40):
    u=s*(45+round(6*sin(z*.19)))
    box(u-2,-5,z,u+2,1,z,'air');box(u-1,-5,z,u+1,-5,z,'lava')
   for j in range(6):
    x=s*(31+7*j);z=-67-j*9
    needle(x,0,z,25+j*4)
    bay(x,1,z+4,9)
   for z in (-59,-96):
    glasshouse(33*s,0,z,10,'gold_block','yellow_stained_glass')
   for j in range(3):
    x=s*(21+9*j)
    needle(x,0,-132,79-j*13)
    for k in range(30):
     h=66-j*10-round(k*.9+10*sin(pi*k/29))
     put(x+s*k,h,-131,'chain' if k%4 else glow)
   for j in range(8):
    x=s*(23+6*j)
    bay(x,1,-47,10)
   for z in (-26,-42):
    x=s*60
    box(x-1,-3,z-1,x+1,21,z+1,'polished_basalt')
    for k in range(-7,8):
     h=22+(k+7)//3
     box(x+k,h,z-5,x+k,h,z+5,rib if k%3==0 else 'tinted_glass')
  else:
   for j in range(6):
    x=s*(32+j*7);z=-79-j*7
    needle(x,0,z,29+4*j)
    for k in range(5):ring(x,7+k*4,z,4,'waxed_cut_copper',False)
    box(x,27,z+3,x,35+4*j,z+3,'amethyst_block')
    put(x,36+4*j,z+3,'lightning_rod')
   for j in range(3):
    x=s*(29+17*j);z=-62-12*j
    box(x-2,0,z-4,x+2,20,z-3,'basalt')
    gear97(x,16+j*4,z,10-j)
    for k in range(21):
     h=11+j*4+round(4*sin(k*.28))
     u=x-s*k
     box(u,h,z-4,u,h+1,z-3,'waxed_cut_copper')
     put(u,h,z-2,'waxed_copper_grate')
   for k in range(38):
    x=s*(5+2*k);h=round(67-21*sin(pi*k/37)-k*.8)
    for t in (-1,1):
     box(x-1,h+t,-130,x+1,h+t,-129,rib)
     put(x+t,h,-129,'gold_block')
   for j in range(3):
    needle(s*(9+10*j),0,-137,73-j*9)
    box(s*(9+10*j),70-j*9,-136,s*(9+10*j),77-j*9,-136,'lightning_rod')
 if i==0:
  for r in (28,30,33):ring(0,53,-136,r,rib if r!=30 else glow)
  for k in range(24):
   a=k*pi/12
   beam(round(31*cos(a)),53+round(31*sin(a)),-135,round(39*cos(a)),53+round(39*sin(a)),-135,0,rib)
  lancet97(0,1,-131,11,22)
  gear97(0,27,-129,8)
  for j in range(10):
   for s in (-1,1):bay(s*25,1,-74-j*6,12,True)
  for x in (-9,9):box(x-2,5,-90,x+2,5,-86,'tinted_glass')
 else:
  for j in range(9):
   w=32-3*j
   box(-w,j*7,-144,w,j*7+6,-135,'polished_basalt')
   box(-w,j*7+6,-134,w,j*7+6,-134,'waxed_cut_copper')
  gear97(0,37,-132,16)
  for x,y,u,v in [(6,50,-5,36),(-5,36,5,38),(5,38,-6,24)]:beam(x,y,-129,u,v,-129,1,glow)
  for j in range(20):
   t=j*pi/10
   needle(round(29*cos(t)),0,-107+round(29*sin(t)),14+j%3*5) if abs(cos(t))>.24 else None


def floating97(i):
 # Two silhouettes: a terraced sandstone airship and a continuous orbital sanctuary.
 if i==2:
  for w,z,h in [(20,1,15),(29,-30,19),(23,-56,24),(38,-107,34)]:
   for j in range(0,h,2):
    a=round(w*(1-j/h)**.65)
    box(-a,-2-j,z-a,a,-1-j,z+a,'terracotta' if j%6 else 'smooth_red_sandstone')
   box(-w,0,z-w,w,0,z+w,'cut_red_sandstone')
   for s in (-1,1):
    for x in range(-w,w,5):
     put(x,1,z+s*w,wall)
     if x%10==0:put(x,2,z+s*w,lan)
  for s in (-1,1):
   for j in range(3):
    x=s*(44+j*13);z=-26-j*34
    plinth97(x,z,12,21,'red_sandstone')
    link97(0,z,x,z)
    for k in range(-16,17):
     w=round(10*sqrt(1-(k/16)**2))
     disk(x,40+k,z,w,['orange_terracotta','orange_terracotta','red_terracotta','smooth_sandstone'][k//3%4])
     for u in range(8):
      a=u*pi/4
      put(x+round(w*cos(a)),40+k,z+round(w*sin(a)),rib)
    for u in (-4,4):
     for v in (-4,4):
      box(x+u,2,z+v,x+u,28,z+v,'chain')
      put(x+u,4,z+v,glow)
    bay(x,1,z-5,9)
   for k in range(9):
    z=-76-7*k;x=s*(32-k//3)
    h=13+k*3
    box(x-2,0,z-2,x+2,h,z+2,'smooth_red_sandstone')
    box(x-2,h,z-2,x+2,h+2,z+2,'cut_sandstone')
    box(x,h+3,z,x,h+8,z,'spruce_fence');put(x,h+9,z,'red_banner')
    for d in (1,5):box(x-1,h-d,z+3,x+1,h-d,z+3,glow)
   for j in range(5):
    x=s*(4+j*7);bay(x,1,-135,13-j)
  for k in range(13):
   w=34-2*k
   box(-w,k*4,-145,w,k*4+3,-139,'red_sandstone' if k%2 else 'terracotta')
   box(-w,k*4+3,-138,w,k*4+3,-138,'smooth_sandstone')
  for r in (7,10,13):ring(0,24,-137,r,glow if r==10 else rib)
  for x in (-15,15):
   for z in range(-48,0,7):
    box(x,0,z,x,5,z,'spruce_fence');put(x,6,z,'orange_banner');put(x+1,1,z,lan)
 else:
  for z,r in [(3,14),(-30,33),(-63,19),(-107,35)]:plinth97(0,z,r,r+9,'calcite')
  for k in range(360):
   a=k*pi/180;x=round(72*cos(a));z=-80+round(67*sin(a))
   box(x-3,-3,z-3,x+3,0,z+3,'quartz_bricks')
   put(x,0,z,'purpur_block')
   for d in (-4,4):
    u=x+round(d*cos(a));v=z+round(d*sin(a))
    put(u,1,v,wall if k%6 else glow)
   if k%12==0:
    box(x,-16,z,x,-3,z,'purpur_pillar');put(x,-17,z,glow)
   if k%30==0 and abs(x)>8:
    plinth97(x,z,12,22,'quartz_bricks')
    garden(x,0,z,6)
  for s in (-1,1):
   for z in (-34,-80,-115):
    x=s*(71 if z==-80 else 53)
    link97(0,z,x,z)
    glasshouse(x,0,z,10,'quartz_bricks','purple_stained_glass')
    garden(x,0,z,4)
    needle(x+s*10,0,z-8,28)
   for j in range(4):needle(s*(12+6*j),0,-130,65-j*10)
   for j in range(6):bay(s*27,1,-88-6*j,13,True)
  for r in (34,36,39):ring(0,40,-133,r,glow if r==36 else 'gold_block')
  for r in (59,62,64):ring(0,42,-98,r,rib if r!=62 else glow,False,.34)
  lancet97(0,1,-130,11,24)
  for j in range(6):
   a=j*pi/3;b=a+pi/3
   for r in (12,21):
    stripe97(round(r*cos(a)),-107+round(r*sin(a)),round(r*cos(b)),-107+round(r*sin(b)),glow)
   stripe97(0,-107,round(21*cos(a)),-107+round(21*sin(a)),rib)
 link97(0,7,0,-107,4)

def glacier97():
 box(-80,1,-161,80,81,16,'air')
 box(-78,-40,-157,78,0,13,'packed_ice')
 # A hollow massif, open south through a crevasse. The entire arena is inside the ice.
 for z in range(-159,-34):
  t=(z+100)/68;w=round(71*sqrt(max(.04,1-t*t))+4*sin(z*.31))
  for x in range(-w,w,3):
   h=round(6+(1-abs(x/w)**1.7)*(77-56*t*t+12*sin(x*.16)*sin(z*.18))+3*sin(z*.5+x))
   h=max(6,h)
   box(x,0,z,x+2,h,z,'packed_ice' if (x+z)%7 else 'blue_ice')
   box(x,h-3,z,x+2,h+1,z,'snow_block')
 for k in range(42):
  r=round(37*sqrt(1-(k/42)**2))
  disk(0,k+1,-107,r,'air')
  if k in (11,22,31):ring(0,k+1,-107,r-1,'blue_ice',False)
 for z in range(-91,-33):
  w=round(14+4*cos(z*.19))
  box(-w,1,z,w,19,z,'air')
  for k in range(1,7):box(-w+2*k,19+k,z,w-2*k,19+k,z,'air')
 for s in (-1,1):
  for j in range(10):
   x=s*(23+j*5);z=-42+round(10*cos(j*.7));h=18+(j*7)%24
   for k in range(7):
    r=7-k
    disk(x+s*k,h*k//7,z,r,'blue_ice' if k%2 else 'packed_ice',h//7+2)
    put(x+s*k,h*(k+1)//7,z+r,glow)
   put(x+6*s,h+1,z,'snow_block')
  for j in range(6):
   x=s*(9+j*6);z=-42
   bay(x,1,z,12-j)
   needle(x,1,z-3,40-4*j)
  for j in range(6):bay(s*11,1,-50-6*j,11,True)
  for j in range(4):
   x=s*(6+j*6)
   beam(x,1,-36,x-s*2,19+j*3,-38,1,'blue_ice')
   put(x-s*2,20+j*3,-38,glow)
 for k in range(18):
  a=k*pi/9;x=round(29*cos(a));z=-107+round(29*sin(a))
  if abs(x)<9:continue
  for j in range(6):
   disk(x,j*4,z,4-j//2,'blue_ice' if j%2 else 'snow_block',4)
  beam(x,23,z,x//2,36,(z-107)//2,1,'packed_ice')
  box(x,2,z,x,23,z,glow)
  put(x//2,35,(z-107)//2,glow)
 for j in range(6):
  a=j*pi/3
  stripe97(0,-107,round(21*cos(a)),-107+round(21*sin(a)),glow)
  for s in (-1,1):stripe97(round(12*cos(a)),-107+round(12*sin(a)),round(19*cos(a+.4*s)),-107+round(19*sin(a+.4*s)),'snow_block')
 lancet97(0,1,-36,7,13)
 for r in (6,8):ring(0,21,-131,r,glow)
def oldgrowth97():
 box(-82,1,-163,82,97,18,'air')
 box(-76,-32,-159,76,0,16,'moss_block')
 # The bark is a shell with deep, twisting flutes. The nave is hollow from foundation to crown.
 rng=random.Random(97)
 for h in range(0,87,2):
  r=round(40+10*math.exp(-h/14)-.13*h+4*sin(h*.09))
  disk(0,h,-108,r,'dark_oak_log',2)
  disk(0,h,-108,r-6,'air',2)
  for j in range(23):
   t=j*pi*2/23+.004*h;u=round((r+1)*cos(t));v=-108+round((r+1)*sin(t))
   disk(u,h,v,3,'stripped_dark_oak_log' if j%4==0 else 'dark_oak_log',2)
 disk(0,0,-108,37,'mossy_stone_bricks')
 for j in range(23):
  a=j*2*pi/23
  X=round(69*cos(a));Z=-93+round(62*sin(a));H=88+rng.randrange(23)
  beam(round(26*cos(a)),49,-108+round(26*sin(a)),X,H,Z,3,'dark_oak_log')
  for k in range(4):
   u=X+rng.randrange(-9,10);v=Z+rng.randrange(-8,9);y=H+rng.randrange(-4,8)
   beam(X,H,Z,u,y,v,1,'oak_log')
   for l in range(-3,4):
    disk(u,y+l*2,v,round(12*sqrt(1-(l/3.5)**2)),'flowering_azalea_leaves[persistent=true]' if (j+k)%5==0 else 'oak_leaves[persistent=true]',2)
   box(u,y-rng.randrange(10,25),v,u,y-6,v,'cave_vines_plant[berries=true]')
  if abs(cos(a))>.22:
   for k in range(23):
    t=k/22;x=round((36+39*t)*cos(a)+4*sin(k*.4));z=-108+round((36+26*t)*sin(a))
    y=round(35*(1-t)**2)
    disk(x,y,z,6-k//5,'dark_oak_log',4)
    put(x,y+4,z,'moss_block')
 for s in (-1,1):
  for j in range(5):
   x=s*(16+6*j);z=-53+j*8
   for k in range(18):
    u=x+s*k;h=round((32-j*2)*(1-k/17)**2);v=z+k
    disk(u,h,v,4-k//6,'dark_oak_log',3)
    if k%3==0:put(u,h+3,v,glow)
  for j in range(8):bay(s*34,1,-5-6*j,7+j%4,True)
  for z in (-8,-29,-51):garden(s*26,0,z,5)
  for z in (-124,-107,-90):
   x=s*24
   box(x,1,z,x,29,z,'oak_log')
   for k in range(14):
    u=x-s*k
    box(u,28+k,z,u,30+k,z,'stripped_oak_log')
    put(u,27+k,z,glow if k%4==0 else 'azalea_leaves[persistent=true]')
  for k in range(14):
   x=s*(9+k);h=29-k
   box(x,1,-60,x,h,-58,'mossy_stone_bricks')
   box(x,2,-57,x,h,-57,pane if k%3 else glow)
 for j in range(12):
  a=j*pi/6
  for k in range(2,23):
   t=a+.35*sin(k*.24)
   put(round(k*cos(t)),0,-107+round(k*sin(t)),glow if k%4 else 'moss_block')
 box(-7,1,-89,7,23,-42,'air')
 lancet97(0,1,-56,8,21)
 for r in (5,7,10):ring(0,31,-56,r,'verdant_froglight' if r==7 else rib)
 for j in range(10):
  a=j*pi/5
  beam(0,31,-55,round(8*cos(a)),31+round(8*sin(a)),-55,0,'moss_block')


floors97=(-20,-42,-64,-91)
def depths97(i):
 sea=i==6
 mat='dark_prismarine' if sea else 'blackstone'
 # The descent is sealed above and below. No view from the sky into the boss chamber.
 box(-73,-98,-164,73,0,-34,mat)
 box(-72,1,-161,72,50,15,'air')
 box(-72,-21,-33,72,0,14,mat)
 for z in range(-158,-65):
  w=round(59+7*sin(z*.22));h=round(9+5*cos(z*.19))
  box(-w,0,z,w,h,z,'packed_ice' if sea else 'basalt')
 for s in (-1,1):
  for k in range(4):
   x=s*(20+k*14);z=-59-7*k
   if sea:
    for q in range(6):disk(x,3*q,z,7-q,'blue_ice',3)
   else:
    glasshouse(x,1,z,10,'waxed_cut_copper','yellow_stained_glass')
    needle(x+8*s,0,z,23+3*k)
    put(x+8*s,25+3*k,z,'campfire')
  if not sea:
   for z in (-15,-34):glasshouse(39*s,0,z,14,'waxed_cut_copper','orange_stained_glass')
  else:
   for z in (-10,-28):
    for j in range(6):
     x=s*(26+j*8)
     beam(x,0,z,x+3*s,13+j,z-4,2,'packed_ice')
     put(x+3*s,14+j,z-4,'sea_lantern')
 lancet97(0,1,-66,9,14)
 for j,y in enumerate(floors97):
  if j<3:
   # Separate galleries with a central observation tube and two test stations.
   for z in range(-143,-71):
    w=round((53 if sea else 44)+5*sin(z*.24+j))
    box(-w,y+1,z,w,y+16,z,'air')
    box(-w,y,z,w,y,z,brick)
   for s in (-1,1):
    for k in range(9):
     a=s*(35 if sea else 31);z=-79-7*k
     bay(a,y+1,z,10,True,k%3!=1)
     box(a,y+13,z-3,a,y+16,z+3,mat)
     if sea:
      x=a+s*6
      disk(x,y+1,z,3,'cyan_stained_glass',15)
      disk(x,y+1,z,2,'water',15);put(x,y,z,glow)
     else:
      box(a+s*3,y,z,a+s*3,y+16,z,'waxed_cut_copper')
      for h in (3,7,12):ring(a+s*3,y+h,z,2,'waxed_copper_grate',False)
    for k in range(4):
     x=s*(6+k*7)
     bay(x,y+1,-132,10,False,True)
    x=18*s
    for r in (6,8):ring(x,y,-105,r,rib if r==6 else glow,False)
    if sea:
     for k in range(3):
      z=-88-17*k
      disk(x,y+11,z,5,'purple_stained_glass');disk(x,y+12,z,4,glow)
      for q in (-3,0,3):box(x+q,y+6,z,x+q,y+10,z,'end_rod')
    else:
     gear97(x,y+9,-117,6)
     box(x-2,y+1,-120,x+2,y+14,-119,mat)
     box(x,y+1,-118,x,y+9,-118,'waxed_copper_grate')
   for z in range(-128,-74,3):
    for x in (-3,3):put(x,y,z,glow)
   for x in range(-18,19):put(x,y,-105,rib if x%3 else glow)
   for k in range(3):
    for u in (-1,1):
     b=('blue_ice','purple_stained_glass','prismarine')[j] if sea else ('waxed_cut_copper','magma_block','yellow_stained_glass')[j]
     x=u*(7+4*k)
     box(x,y+1,-128,x,y+4+j*2,-128,b);put(x,y+5+j*2,-128,glow)
   if sea and j==1:
    for x in (-25,25):
     disk(x,y,-91,5,'prismarine')
     disk(x,y+1,-91,5,'glass',3);disk(x,y+1,-91,4,'water',3)
     lines.append(f'summon axolotl ~{x} ~{y+2} ~-91 {{PersistenceRequired:1b}}')
   if not sea and j==1:
    for x in (-26,26):
     disk(x,y,-91,5,'blackstone');disk(x,y,-91,4,'lava')
     ring(x,y+1,-91,5,'polished_blackstone_brick_wall',False)
     lines.append(f'summon strider ~{x} ~{y+1} ~-91 {{PersistenceRequired:1b}}')
   nameset=tasks97[i][j]
   for k in range(2):plaque(-18+36*k,y+1,-105,f'lock{i}_{j}_{k}',nameset[1+k],rib)
   plaque(0,y+1,-125,f'down{i}_{j}','↓ '+('Điện Hộ Vệ' if j==2 else 'Tầng '+str(j+2)),'lodestone')
   plaque(5,y+1,-79,f'lobby{i}','Về cửa hầm','chiseled_tuff')
   plaque(0,y+1,-85,f'help{i}_{j}','Chỉ dẫn • '+str(j+1),'lectern')
   if i==6 and j==2:plaque(7,y+1,-113,'vault6','Ký ức vực sâu',glow)
   lines.append(f'summon {("bogged","drowned","guardian")[j] if sea else ("magma_cube","blaze","wither_skeleton")[j]} ~-21 ~{y+1} ~-116 {{PersistenceRequired:1b}}' if not (sea and j==2) else f'summon drowned ~-21 ~{y+1} ~-116 {{PersistenceRequired:1b}}')
  else:
   for z in range(-150,-65):
    w=round(46*sqrt(max(.01,1-((z+108)/45)**2)))
    box(-w,y,z,w,y,z,brick);box(-w,y+1,z,w,y+22,z,'air')
   for r in (7,11,19,24,29,35):ring(0,y,-107,r,glow if r%2 else rib,False)
   for k in range(20):
    t=k*pi/10;x=round(32*cos(t));z=-107+round(32*sin(t))
    if abs(x)<7 and z>-107:continue
    box(x-1,y+1,z-1,x+1,y+19,z+1,mat)
    for q in (2,12,17):disk(x,y+q,z,3,rib)
    box(x,y+3,z+2,x,y+16,z+2,glow)
    beam(x,y+18,z,x//2,y+22,(z-107)//2,1,brick)
   if sea:
    for k in range(43):
     x=k-21;h=y+15+round(3*sin(k*.22));z=-112+round(7*cos(k*.17))
     box(x,h,z-1,x,h+1,z+1,'bone_block[axis=x]')
     if k%3==0:
      for s in (-1,1):beam(x,h,z,x,h-5,z+s*5,0,'bone_block')
    for s in (-1,1):
     for x in (14,27):
      disk(x*s,y+1,-133,4,'light_blue_stained_glass',22);disk(x*s,y+1,-133,3,'water',22)
      for h in (3,10,17):ring(x*s,y+h,-133,4,glow,False)
   else:
    for x in (-19,0,19):gear97(x,y+11,-135,8)
    for r in (9,12,16):ring(0,y+19,-107,r,'waxed_cut_copper' if r==12 else glow,False)
    for x in (-28,28):
     disk(x,y,-108,4,'magma_block');disk(x,y,-108,3,'lava')
    plaque(9,y+1,-86,'vent','Van giải áp','waxed_copper_grate')
 plaque(0,1,-69,f'descend{i}','↓ Tầng thử thách','lodestone')

tasks97={
 1:[('Hơi vào lưới phía đông. Nối ống tây rồi lọc ở đông.','Nối ống','Lọc khí','01'),
    ('Áp suất cần hai nhịp nén trước khi xả.','Xả','Nén','110'),
    ('Khóa van nóng rồi dẫn hơi nguội hai lần.','Dẫn lạnh','Khóa nóng','100')],
 6:[('Gió đổi hướng. Mở cửa đông trước rồi mới sang tây.','Cửa tây','Cửa đông','10'),
    ('Ống cạn có hai vạch, bể sâu có một. Chạm cạn, sâu, cạn.','Cạn','Sâu','010'),
    ('Chờ gió lặng, chạm ngọc tím. Khi gió tây bắt đầu, chạm ngọc lam.','Ngọc tím','Ngọc lam','01')]}
# Flush stonework. Local Z points south. Each diagram uses only solid floor blocks.
def inlay97(i):
 from math import hypot, atan2
 y=-91 if i in deep97 else 0
 shade,edge,gem=[
  ('polished_blackstone','gilded_blackstone','gold_block'),
  ('deepslate_tiles','waxed_weathered_cut_copper','waxed_cut_copper'),
  ('red_terracotta','cut_red_sandstone','smooth_sandstone'),
  ('polished_tuff','purple_terracotta','amethyst_block'),
  ('smooth_quartz','purpur_block','gold_block'),
  ('cyan_terracotta','light_blue_concrete','snow_block'),
  ('dark_prismarine','prismarine_bricks','amethyst_block'),
  ('dark_oak_planks','moss_block','stripped_birch_log[axis=y]')][i]
 def tile(x,z):
  r=hypot(x,z);a=atan2(z,x)
  if i==0: # crescent cut into an eclipsed sun, with alternating rays
   if r<=10:
    return shade if hypot(x-3,z+2)<9 else glow if r>9 else gem
   if abs(r-12)<.48:return gem
   k=round(a*12/pi)
   if abs(a-k*pi/12)<.102*(1-(r-10)/(8 if k%2 else 11)):
    return glow if r>17 or r<12 else gem
   return edge if 18<r<20 and k%2 else shade
  if i==1: # pressure manifolds with illuminated elbows and four copper reservoirs
   u,v=abs(x),abs(z)
   if min(u,v)<2:return glow if min(u,v)==0 and max(u,v)%4==0 else gem
   d=max(abs(u-10),abs(v-10))+min(abs(u-10),abs(v-10))*.45
   if d<2:return glow
   if d<5:return edge if d<4 else gem
   if u==10 or v==10:return glow if (u+v)%3==0 else gem
   return edge if (u+v)%12==0 else shade
  if i==2: # wind rose and a band of stepped sandstone
   u,v=sorted((abs(x),abs(z)))
   if v+u*4<=20:return glow if u==0 else gem if x*z>0 else edge
   if abs(u-v)*3+u+v<=20:return gem if u==v else edge
   if u+v in (19,20,24):return glow if u+v==20 else gem
   return edge if v%4==0 else shade
  if i==3: # cloud strata behind the inlaid lightning bolt
   p=round(2.4*sin(x/5))+z
   if p%9==0:return glow if (x+15)%10==0 else gem
   return edge if p%9 in (1,2) else shade
  if i==4: # the six marked sectors share their angles with the boss pulse
   t=a-round(a*3/pi)*pi/3
   h=r*cos(pi/6-abs(t))
   if abs(h-16)<.6 or abs(h-6)<.5:return glow
   if abs(t)*r<.6:return gem
   if hypot(r*cos(pi/6-abs(t))-12,r*sin(pi/6-abs(t)))<2.2:return glow
   return edge if 13<h<15 or h<5 else shade
  if i==5: # six ice crystal axes with pairs of chevrons
   t=a-round(a*3/pi)*pi/3
   u,v=r*cos(t),r*abs(sin(t))
   if v<.55:return glow
   if v<1.35 or min(abs(u-v-l) for l in (5,10,14))<.65:return gem
   return edge if r<9 or r>18 else shade
  if i==6: # three broken currents flowing into the abyss
   q=(a*3+0.64*r)%(2*pi)
   if r<3:return gem if r<2 else glow
   if q<.55:return glow
   if q<1.5:return gem
   return edge if q>4 else shade
  # Eight leaves with a light midrib and a border of end grain.
  t=a-round(a*4/pi)*pi/4
  u,v=r*cos(t),r*abs(sin(t))
  if r<3:return glow if r<2 else gem
  if v<.53 and r<18:return glow
  w=4.6*sin(pi*(u-3)/16)
  if abs(v-w)<.7:return gem
  return edge if v<w else shade
 for z in range(-21,22):
  w=int(sqrt(441-z*z));start=-w;b=tile(-w,z)
  for x in range(-w+1,w+2):
   nxt=tile(x,z) if x<=w else None
   if b!=nxt:
    box(start,y,z-107,x-1,y,z-107,b);start=x;b=nxt
 if i==3:
  for x,z,u,v in [(6,-123,-5,-106),(-5,-106,5,-108),(5,-108,-5,-91)]:
   for d in range(-2,3):stripe97(x+d,z,u+d,v,'ochre_froglight' if abs(d)==2 else 'gold_block',y)


def temple97(i):
 palette(i);kit(i)
 if i in deep97:depths97(i)
 elif i in (2,4):floating97(i)
 elif i==5:glacier97()
 elif i==7:oldgrowth97()
 else:ground97(i)
 # The puzzle hall and landing remain at the surface even for the two deep temples.
 for z,r in [(5,10),(-59,17)]:
  disk(0,-3,z,r,brick,4);disk(0,1,z,r,'air',5)
  for q in (r-1,r-3):ring(0,0,z,q,rib if q==r-1 else glow,False)
 for j,(x,z) in enumerate([(-26,-12),(27,-27),(-35,-43),(44,-8)]):
  a,b=sorted((0,x))
  box(a,-3,z-2,b,0,z+2,brick);box(a,1,z-2,b,5,z+2,'air')
  disk(x,-5,z,7,brick,6);disk(x,1,z,6,'air',7)
  for q in range(a+1,b,3):put(q,0,z,glow)
  for s in (-1,1):
   box(x+4*s,1,z-4,x+4*s,7,z-4,brick)
   box(x+4*s,1,z+4,x+4*s,7,z+4,brick)
   put(x+4*s,6,z+3,glow)
  box(x-5,8,z-5,x+5,8,z+5,slab)
  bay(x,1,z-4,6,False,True)
  plaque(x,1,z,f's{i}_{j}',('Sổ • I','Bia • II','Giếng • III','Thư phụ')[j],('lectern','anvil',glow,'barrel')[j])
  if j==2 and i==2:
   plaque(-38,1,-43,'drill','Khoan băng','piston[facing=down]');put(-37,0,-43,'packed_ice')
  if i==1:put(x+1,0,z,'waxed_copper_grate')
 for s in (-1,1):
  for z in range(-49,-5,3):put(s*3,0,z,glow)
 x=-16 if i%2==0 else 16
 link97(0,7,x,7)
 disk(x,-3,7,5,brick,4);disk(x,1,7,5,'air',6)
 plaque(x,1,7,'relic'+str(i),'Di vật • '+titles[i],glow)
 for z in range(-69 if i in deep97 else -87,11):
  box(-3,-2,z,3,0,z,brick);box(-3,1,z,3,6,z,'air')
  for x in (-3,3):put(x,0,z,glow if z%4==0 else rib)
 for n,word in enumerate(stories[i][3].split('/')):plaque(-10+n*10,1,-59,'ans%d_%d'%(i,n),word,rib)
 if i==5:
  for x in (-4,4):box(x,1,-62,x,4,-62,'blue_ice')
 if i==7:
  for x in (-6,6):box(x,0,-64,x,0,-60,'dirt')
 if i in deep97:put(0,1,-69,'lodestone')
 else:
  for r in (9,17,22):ring(0,0,-107,r,rib if r==17 else glow,False)
  disk(0,1,-107,21,'air',12)
  if i==3:
   for x,z,u,v in [(6,-123,-5,-106),(-5,-106,5,-108),(5,-108,-5,-91)]:beam(x,0,z,u,0,v,1,'ochre_froglight');stripe97(x,z,u,v,rib)
  if i==4:plaque(16,1,-96,'vault4','Mảnh vành trong',glow)
  if i==0:
   for x in (-9,9):box(x-2,5,-90,x+2,5,-86,'tinted_glass')
  if i==5:
   for r in (5,11,16):ring(0,0,-28,r,glow,False)
 y=-91 if i in deep97 else 0
 disk(0,y,-107,5,brick);ring(0,y,-107,4,glow,False)
 marker(0,y+1,-107,'court'+str(i))
 plaque(0,y+1,-84,'retry'+str(i),'Đánh thức Hộ Vệ','chiseled_tuff')
 if not wild or i not in deep97:plaque(8,y+1,-86,'back','Về Tu viện')
 marker(0,1,7,'port'+str(i));plaque(5,1,9,'back','Về Tu viện')
 # Wildlife and guards have named species per habitat. Aquatic animals get real water.
 for j,(typ,name) in enumerate([
  [('armadillo','Tê tê đá xám'),('silverfish','Mọt hố va chạm')],
  [('magma_cube','Bọt lưu huỳnh'),('blaze','Tinh linh hơi đồng')],
  [('rabbit','Thỏ sa thạch'),('husk','Lính cát khô')],
  [('allay','Linh điện'),('breeze','Gió xoáy')],
  [('parrot','Vẹt vườn tím'),('shulker','Vỏ đá quỹ đạo')],
  [('goat','Dê đỉnh tuyết'),('stray','Kẻ lạc băng')],
  [('polar_bear','Gấu băng'),('bogged','Kẻ giữ áp')],
  [('bee','Ong mật cổ thụ'),('spider','Nhện rễ cây')]][i]):
  x,z=[(-25,-10),(28,-26)][j]
  lines.append(f"""summon {typ} ~{x} ~1 ~{z} {{PersistenceRequired:1b,Tags:["fauna{i}_{j}"],CustomName:'{js(dict(text=name))}'}}""")
 begin=len(lines);refine97(i);fn(f'refine{i}','\n'.join(lines[begin:]) if len(lines)>begin else '# No additional details')


 begin=len(lines);inlay97(i);fn(f'inlay{i}','\n'.join(lines[begin:]))
 if wild and i in deep97:
  begin=len(lines)
  for j,(x,z) in enumerate([(0,-71),(3,-128),(-3,-128),(3,-128)]):
   top=([0]+list(floors97[:3]))[j];bottom=floors97[j]
   mat='dark_prismarine' if i==6 else 'waxed_cut_copper'
   for h in (top,bottom):
    box(x-1,h,z-1,x+1,h,z+1,mat)
    box(x-1,h+1,z-1,x+1,h+4,z+1,'air')
    if j:
     box(x-1,h+1,z+2,x+1,h+3,-122,'air')
     box(x-1,h,z+2,x+1,h,-122,mat)
     box(min(x,0),h+1,-123,max(x,0),h+3,-122,'air')
   if not j:
    box(-1,bottom+1,-78,1,bottom+3,z-1,'air')
    box(-1,bottom,-78,1,bottom,z-1,mat)
   box(x-1,bottom+1,z-1,x+1,top-1,z+1,mat)
   box(x,bottom+1,z,x,top,z,'air')
   box(x,bottom+1,z+1,x,top-1,z+1,'sea_lantern')
   # Backing is north. Leave a walk-out opening at the foot.
   box(x,bottom+1,z,x,top-1,z,'ladder[facing=south]')
   if j:box(x,bottom+1,z+1,x,bottom+3,z+1,'air')
   else:box(x+1,bottom+1,z-1,x+1,bottom+3,z,'air')
   put(x,top,z,'iron_block')
   for s in (-1,1):put(x+s,top,z,'sea_lantern')
  fn(f'stairs{i}','\n'.join(lines[begin:]))

def links97():
 global travel,load,weather,lines
 load+='scoreboard objectives add depth97 dummy\nscoreboard objectives add step97 dummy\n'
 # Respawn on solid ground after dropping through the cloud layer. Clear falling speed damage.
 fn('land97','effect give @s slow_falling 3 0 true\neffect give @s resistance 3 4 true\nexecute in minecraft:overworld at @e[type=marker,tag=landing,limit=1] run tp @s ~ ~ ~4 180 0')
 fn('abbey97','execute in sol:tuvien run tp @s 0.5 121 7.5 180 0')
 # A restored save can tick before the forced Overworld landing entity is loaded.
 weather+='execute in minecraft:overworld at @e[type=marker,tag=landing,limit=1] as @a[tag=need_spawn97] run spawnpoint @s ~ ~ ~4\nexecute in minecraft:overworld if entity @e[type=marker,tag=landing,limit=1] run tag @a[tag=need_spawn97] remove need_spawn97\n'
 hit('enter97','function sol:abbey97')
 hit('leave97','function sol:land97')
 travel+='execute as @a at @s if dimension sol:tuvien if entity @s[y=-128,dy=152] run function sol:land97\n'
 for i in deep97:
  dim=dims[i]
  hit('lobby'+str(i),f'tp @s 0.5 97 -64.5 0 0')
  condition=f'if dimension {dim} if score @s td matches {10*i+9}..'
  hit('descend'+str(i),run(condition,f'function sol:shaft/resume{i}')+run(f'unless score @s td matches {10*i+9}..',tell('Giải thiết bị ở sân trước đã.')))
  fn(f'shaft/resume{i}',f'execute unless score @s depth97 matches 0..3 run scoreboard players set @s depth97 0\n'+''.join(run(f'if score @s depth97 matches {j}',f'function sol:shaft/floor{i}_{j}') for j in range(4)))
  for j,y in enumerate(floors97):
   hint=tasks97[i][j][0] if j<3 else 'Chạm bệ Đánh thức Hộ Vệ.'
   fn(f'shaft/floor{i}_{j}',f'tp @s 0.5 {97+y} -77.5 180 0\nscoreboard players set @s heat 0\n'+tell(f'Tầng {j+1} • '+hint))
   if j==3:break
   hit(f'help{i}_{j}',tell(hint))
   seq=tasks97[i][j][3]
   for k in range(2):
    name=f'lock{i}_{j}_{k}'
    hit(name,run(condition+f' if score @s depth97 matches {j}',f'function sol:shaft/{name}'))
    body='scoreboard players operation @s prevdial = @s step97\n'
    for l,b in enumerate(seq):
     atstep=f'if score @s prevdial matches {l}'
     if str(k)==b:
      if i==6 and j==2:
       timing='11..15' if k==0 else '1..5'
       body+=run(atstep+f' unless score #gust bell matches {timing}',tell('Chờ tín hiệu đổi gió.'))
       atstep+=f' if score #gust bell matches {timing}'
      body+=run(atstep,'scoreboard players add @s step97 1')+run(atstep,tell(f'{l+1}/{len(seq)} • '+('Đã mở bệ phía bắc.' if l+1==len(seq) else 'Đúng nhịp.')))
      body+=run(atstep,f'setblock {l-1} {96+y} -122 sea_lantern')
     else:
      body+=run(atstep,'scoreboard players set @s step97 0')+run(atstep,tell('Mạch ngắt. Bắt đầu lại tầng này.'))+run(atstep,f'fill -1 {96+y} -122 1 {96+y} -122 obsidian')
    fn('shaft/'+name,body)
   hit(f'down{i}_{j}',run(f'unless score @s step97 matches {len(seq)}',tell('Đọc chỉ dẫn và hoàn thành hai trạm trước.'))+run(condition+f' if score @s depth97 matches {j} if score @s step97 matches {len(seq)}',f'function sol:shaft/pass{i}_{j}'))
   fn(f'shaft/pass{i}_{j}',f'scoreboard players set @s step97 0\nscoreboard players set @s depth97 {j+1}\nfunction sol:shaft/floor{i}_{j+1}')
 # The temple and satellite travel menus remain separate for Creative tours.
 menu97=tell('Điện Hộ Vệ • Nhấp tên để tới sân, nhấp Điện để xem nơi đánh boss.')+'\n'
 for i in range(8):
  x=1600 if i==7 else 0
  fn(f'view97/{i}',run(f'if entity @s[gamemode=creative] if score #p{i} td matches 1 in {dims[i]}',f'tp @s {x+.5} {levels[i]+(2 if i not in deep97 else -89)} -87.5 180 0')+run(f'unless score #p{i} td matches 1',tell('Cần mở sân trước.')))
  row=[dict(text=names[i]+'  ',color='gold',clickEvent=dict(action='run_command',value=f'/function sol:depart{i}')),dict(text='[Điện] '+titles[i],color='aqua',clickEvent=dict(action='run_command',value=f'/function sol:view97/{i}'))]
  menu97+='tellraw @s '+js(row)+'\n'
 menu97+='tellraw @s '+js([dict(text='[Tu viện]   ',color='light_purple',clickEvent=dict(action='run_command',value='/function sol:abbey97')),dict(text='[Overworld]   ',color='green',clickEvent=dict(action='run_command',value='/function sol:land97')),dict(text='[Đảo và hầm phụ]',color='aqua',clickEvent=dict(action='run_command',value='/function sol:tour'))])
 fn('temples',menu97)
 # No copy of the monastery in the last realm. An independent solar gate occupies its landing.
 lines=[];palette(8);kit(8)
 disk(0,-7,0,20,'blackstone',8);disk(0,1,0,19,'air',23)
 for r in (7,13,17):ring(0,0,0,r,glow,False)
 for s in (-1,1):
  for z in (-9,8):needle(s*12,0,z,29)
 for z in range(-61,-11):
  h=min(10,(-z-12)//2)
  box(-4,h-2,z,4,h,z,brick);box(-4,h+1,z,4,h+6,z,'air')
  for x in (-4,4):put(x,h,z,rib)
 marker(0,1,0,'sunhub');plaque(0,1,-3,'ghost','Bóng cũ','lodestone')
 plaque(5,1,6,'enter97','Về Tu viện','lodestone')
 if crown:
  halo5(True)
  for j,mark in enumerate(('◆','●','▲')):
   plaque(4*(j-1),1,-8,'sunkey'+str(j),mark,'chiseled_tuff')
   hit('sunkey'+str(j),run('if dimension sol:nhat if score @s td matches 80',f'tag @s add sol_sunkey{j}'))
 fn('build/solarhub','\n'.join(lines))

def final97():
 def edit(k,*replacements):
  p=root/f'function/{k}.mcfunction'
  s=p.read_text(encoding='utf8')
  for old,new in replacements:s=s.replace(old,new)
  fn(k,s)
 edit('setup',('if score #hub td matches 1 if score #r0','if score #hub td matches 1 if score #rlanding td matches 1 if score #r0'))
 edit('start',('execute in minecraft:overworld at @e[type=marker,tag=hub,limit=1] run tp @s ~ ~ ~6 180 0','function sol:abbey97'),('execute at @s run spawnpoint @s ~ ~ ~','tag @s add need_spawn97'))
 fn('touch/back','function sol:abbey97')
 for i in range(8):
  edit(f'victory{i}',('in minecraft:overworld at @e[tag=hub','in sol:tuvien at @e[tag=hub'))
  edit(f'arrive{i}',('Cửa giếng ở phía bắc.','Tìm bia III ở nhánh tây.'))
  edit(f'won{i}',('Về X0 Z0.','Qua bệ Tu viện ở X0 Z0 của Overworld.'))
  if i in deep97:
   fn(f'unlock{i}',advance(i*10+9)+'scoreboard players set @s step97 0\nscoreboard players set @s depth97 0\n'+tell('Chạm bệ xuống hầm ở Z−69. Giải ba tầng để tới Hộ Vệ.'))
  else:fn(f'unlock{i}',advance(i*10+9)+tell('Qua cửa bắc đến Z−84 rồi chạm bệ Đánh thức Hộ Vệ.'))
  # Keep the actual court loaded for the death advancement.
  stage=(root/f'function/stage/p{i}.mcfunction').read_text().splitlines()[0].split('function sol:')[-1]
  p=root/f'function/{stage}.mcfunction'
  wr(p,p.read_text(encoding='utf8')+f'forceload add {1600 if i==7 else 0} -107')
 edit('touch/drill',('positioned 0 80 0','positioned 0 171 0'),('~-37 ~-12','~-37 ~0'))
 edit('drill',('~-37 ~-12','~-37 ~0'),('~-37 ~-11','~-37 ~1'))
 edit('operate/2_1',('~-37 ~-12','~-37 ~0'))
 edit('pulse4',*((f'positioned {44+round(12*cos((j+.5)*pi/3))} 63 {-136+round(12*sin((j+.5)*pi/3))}',f'positioned {round(12*cos((j+.5)*pi/3))} 163 {-107+round(12*sin((j+.5)*pi/3))}') for j in range(6)))
 # Filter stations on the four surface branches; sealed test chambers have their own air supply.
 w='scoreboard players add @s heat 1\n'
 for x,z in [(-26,-12),(27,-27),(-35,-43),(44,-8),(0,-59)]:
  w+=run(f'positioned {x} 97 {z} if entity @s[distance=..7]','scoreboard players set @s heat 0')
 w+=run('if entity @s[y=-64,dy=155]','scoreboard players set @s heat 0')+run('if score @s heat matches 10..','title @s actionbar '+js(dict(text='Khí axit • tìm bệ lọc gần bia',color='yellow')))+run('if score @s heat matches 20..','damage @s 2 minecraft:magic')+run('if score @s heat matches 20..','scoreboard players set @s heat 14')
 fn('weather1',w)
 p=ov/'config/ftbquests/quests/chapters/eclip.snbt'
 obj=json.loads(p.read_text(encoding='utf8'))
 for q in obj['quests']:
  a=q['tasks'][0]['advancement'][4:]
  if a in ('q19','q69'):q['description']=['Chạm bệ Z−69. Đọc chỉ dẫn, giải ba tầng rồi gọi Hộ Vệ ở tầng bốn.']
  elif a=='vault4':q['description']=['Tìm mảnh vành trong tại X16 Z−96, trong điện lục giác trên mây.'];q['title']='Mảnh vành trong'
  elif a=='vault6':q['description']=['Tìm mảnh ký ức ở tầng ba tại X7 Z−113.']
  elif a.startswith('q') and a[1:].isdigit() and int(a[1:])<80:
   if a.endswith('9'):q['description']=['Ở Z−84 chạm bệ Đánh thức Hộ Vệ.']
   if a.endswith('8'):q['description']=['Đọc bia III ở nhánh tây rồi vận hành thiết bị ở Z−59.']
   if a.endswith('4'):q['description']=['Mang chìa về bệ ở X0 Z0 Overworld. Qua đó tới Tu viện và mở cổng.']
 wr(p,js(obj))


def refine97(i):
 # Second pass over the architecture. Keep the central 41-block combat area open.
 if i==9:
  kit(8)
  for s in (-1,1):
   for x,z in [(53,-51),(55,-25),(55,8),(54,39),(34,-60),(16,-62)]:
    u=s*x
    box(u-5,-26,z-5,u+5,-13,z+5,'air')
    for j in range(6):
     r=5-j
     box(u-r,-14-2*j,z-r,u+r,-13-2*j,z+r,brick if j%2 else rib)
    put(u,-25,z,glow)
   for z in (-30,0,28):
    x=s*48
    box(x-9,-24,z-9,x+9,-15,z+9,'air')
    for k in range(10):disk(x,-15-k,z,9-k,brick if k!=6 else rib)
    put(x,-25,z,glow)
   for x in range(7,45,6):bay(x*s,-12,45,8,False,True)
  return
 palette(i);kit(i)
 if i in (5,7):
  ice=i==5
  for j in range(24):
   t=j*pi/12
   if sin(t)>.91:continue
   def pt(r,angle=t):return round(r*cos(angle)),-107+round(r*sin(angle))
   x,z=pt(27)
   u,v=pt(32)
   mat='blue_ice' if ice else 'stripped_dark_oak_log'
   for k in range(6):
    r=4-k//2
    disk(x,1+k*4,z,r,mat if k%3 else brick,4)
   for k in range(3):
    a,b=pt(23+k)
    box(a,1+k*3,b,a,18+k*4,b,glow if k==1 else pane)
   for s in (-1,1):
    a,b=pt(27,t+s*pi/24)
    beam(x,16,z,a,23,b,1,brick);beam(x,15,z,a,22,b,0,glow)
    a,b=pt(30,t+s*.11)
    beam(u,1,v,a,14,b,1,mat)
   a,b=pt(10)
   beam(x,24,z,a,36,b,1,mat)
   beam(x,23,z,a,35,b,0,glow)
   if ice:
    for k in range(8):
     a,b=pt(18+k//2)
     disk(a,36-k,b,max(0,2-k//3),'packed_ice' if k%3 else glow)
   else:
    for h in range(4):disk(x,24+h*2,z,6-h,'flowering_azalea_leaves[persistent=true]' if j%3==0 else 'oak_leaves[persistent=true]',2)
    for k in range(5):
     a,b=pt(22,t+.04*(k-2))
     box(a,13+(j+k)%8,b,a,25,b,'cave_vines_plant[berries=true]')
     put(a,12+(j+k)%8,b,glow)
    a,b=pt(16,t+.3)
    beam(x,23,z,a,37,b,1,'oak_log')
    for u0 in range(-2,3):disk(a,37+u0,b,7-abs(u0),'oak_leaves[persistent=true]')
  for r in (7,9,11):ring(0,34,-107,r,glow if r==9 else rib,False)
  for j in range(8):
   a=j*pi/4;x=round(8*cos(a));z=-107+round(8*sin(a))
   box(x,26,z,x,34,z,'chain')
   put(x,25,z,glow);put(x,24,z,'end_rod')
  for j in range(5):
   bay(6*(j-2),2,-129,13,False,True)
  if ice:
   # Secondary ridges break up the straight base of the snowfield.
   for s in (-1,1):
    for j in range(15):
     x=s*(51+j*2);z=-5-9*j
     for k in range(6):
      r=13-2*k;h=3+j%4
      disk(x,-11+k*h,z,r,'packed_ice' if k%2 else 'blue_ice',h)
      disk(x,-11+(k+1)*h,z,r,'snow_block')
    for j in range(5):needle(s*(12+j*5),0,-32,24-j*3)
   for j in range(6):
    t=j*pi/3
    beam(0,24,-38,round(6*cos(t)),24+round(6*sin(t)),-38,0,glow)
   for j in range(17):
    x=j-8;h=21+round(1.3*(8-abs(x)))
    box(x,h,-40,x,h+3,-37,'blue_ice');put(x,h,-36,glow)
  else:
   for s in (-1,1):
    for j in range(7):
     x=s*(8+j*6);z=-35-j%2*12
     if j>1:bay(x,1,z,7+j%4)
     if j in (1,3,5):garden(x,0,-21,4)
    for k in range(6):
     x=s*(20+7*k);z=-82-k*7
     beam(x,23,z,x+s*9,57,z+29,2,'oak_log')
     for j in range(4):disk(x+s*9,57+j*2,z+29,10-j*2,'flowering_azalea_leaves[persistent=true]',2)
   for k in range(22):
    t=k*pi/11
    beam(0,48,-107,round(26*cos(t)),51,-107+round(26*sin(t)),2,'dark_oak_log')
   disk(0,53,-107,27,'azalea_leaves[persistent=true]',3)
 if i==3:
  box(-15,1,-123,15,2,-91,'air')
  for s in (-1,1):
   for x in (8,16,24):
    bay(s*x,1,-130,10)
   for j in range(3):
    u=s*(21+j*7)
    for k in range(3):
     ring(u,12+5*k,-77,4,'waxed_cut_copper',False)
     box(u,3,-77,u,24,-77,'amethyst_block')
    put(u,25,-77,'lightning_rod')
 if i in (0,2,3,4):
  for s in (-1,1):
   for j in range(6):
    x=s*(8+j*6)
    if i==2:bay(x,1,-71,9-j//2)
    if i==0:
     bay(x,1,-71,10)
     if j%2:needle(x,0,-74,30+j*3)
   if i==4:
    for z in (-89,-110,-124):garden(s*25,0,z,4)
   for z in (-15,-37):
    x=s*8
    if i==0:
     box(x-2,5,z-3,x+2,5,z+3,'tinted_glass')
     for u in (-2,2):box(x+u,1,z,x+u,5,z,wall)


 # Outer courts differ in plan: Mercury's bridged moat, Jupiter's radial
 # collectors, the sails over Mars and the ring gardens of Saturn.
 if i==0:
  for s in (-1,1):
   for z in range(-59,0):
    u=round(8+3*sin(z*.23))
    a,b=sorted((s*5,s*u))
    box(a,-14,z,b,-1,z,'air')
    if min(abs(z-q) for q in (-12,-27,-43,-8))>2:box(a,0,z,b,0,z,'air')
    box(a,-14,z,b,-14,z,'lava')
   for z in range(-53,0,6):bay(s*4,-13,z,9,True)
   for z in range(-50,0):
    if min(abs(z-q) for q in (-12,-27,-43,-8))<3:continue
    put(s*4,1,z,wall)
    if z%5==0:put(s*4,2,z,lan)
   for j in range(5):
    x=s*(11+7*j);z=-28-round(15*math.sin(j*pi/4))
    needle(x,0,z,17+j*4)
    if j>0:
     for k in range(7):
      put(x-s*k,11+j+abs(k-3),z+1,'waxed_cut_copper')
   for z in (-63,-84,-108):
    x=s*55
    for h in range(5):disk(x,h*4,z,6-h,brick,4)
    put(x,20,z,glow);put(x,21,z,'campfire')
   for j in range(4):bay(s*(6+j*6),1,-130,15-j,False,True)
  for x in range(-10,11):
   h=41-abs(x)
   box(x,16,-134,x,h,-133,pane if x%3 else brick)
   put(x,h,-132,glow)
 if i==3:
  for r in (17,22,25):ring(0,0,-29,r,rib if r!=22 else glow,False)
  for j in range(16):
   t=j*pi/8
   x=round(25*cos(t));z=-29+round(25*sin(t))
   if abs(x)<6 or min(abs(z-q) for q in (-12,-27,-43,-8))<3:continue
   for h in range(3):disk(x,3*h,z,3-h,'polished_basalt',3)
   box(x,8,z,x,12,z,'amethyst_block')
   put(x,13,z,'lightning_rod')
  for s in (-1,1):
   for j in range(5):
    x=s*(22+j*10);z=-46-j*8
    box(x-2,0,z-2,x+2,18,z+2,brick)
    for h in (4,9,14,19):disk(x,h,z,3,rib)
    box(x,20,z,x,26,z,'amethyst_block');put(x,27,z,'lightning_rod')
    for k in range(10):
     u=x+s*k;v=z-round(.8*k);h=16-round(4*sin(k*pi/10))
     put(u,h,v,rib);put(u,h-1,v,glow)
   for x in (14,26,40):
    for k in range(7):disk(x*s,k*4,-138,14-k,brick,4)
 if i==2:
  for s in (-1,1):
   for j in range(7):
    x=s*(24+j%2*3);z=-81-j*8
    bay(x,1,z,12+j,True,j%2==1)
    for h in (4,11,18):
     box(x-2,h,z-2,x+2,h,z+2,'smooth_sandstone')
    box(x,17,z,x,25+j,z,'smooth_red_sandstone')
    put(x,26+j,z,glow)
   for k in range(3):
    x=s*(15+k*10);z=-69-k*6
    needle(x,0,z,24+k*9)
    for v in range(12):
     put(x+s*v,20+k*7-round(5*sin(v*pi/11)),z,'chain')
   for k in range(4):
    z=-19-k*10
    for q in range(9):
     x=s*(17+q)
     h=20+k*3-q//3
     box(x,h-6+q//3,z,x,h,z,'red_wool' if q%4 else 'orange_wool')
     put(x,h+1,z,rib)
    box(s*17,1,z,s*17,23+k*3,z,'stripped_spruce_log')
  for j in range(3):lancet97(0,1,-128-j*3,8+j,13+3*j)
 if i==4:
  for s in (-1,1):
   for j in range(6):
    t=.23+j*.41
    x=s*round(71*sin(t));z=-80+round(67*cos(t))
    plinth97(x,z,8,19,'quartz_bricks')
    needle(x,0,z,18+j%3*6)
   for j in range(3):
    x=s*(14+j*6)
    for z in (-82,-126):bay(x,1,z,11-j)
   for x in (13,19,25):
    for j in range(4):
     h=9+j*5
     box(s*x-2,h,-131,s*x+2,h,-128,rib)
   for j in range(4):
    u=s*(6+j*6)
    bay(u,1,-128,17-j*2,False,True)
  for j in range(-10,11):
   h=42-abs(j)
   box(j,14,-132,j,h,-132,'purple_stained_glass' if j%3 else 'purpur_pillar')
   put(j,h+1,-131,glow)
  for r in (5,7):ring(0,26,-127,r,'gold_block')
 if i in deep97:
  sea=i==6
  for s in (-1,1):
   for x in (8,14,20):
    bay(x*s,1,-60,9,False,True)
   for j in range(5):
    x=s*(16+9*j);z=-53-3*j
    needle(x,0,z,25+j%3*6)
    if not sea:
     for k in range(9):
      put(x+s*k,14,z,'waxed_cut_copper');put(x+s*k,13,z,glow)
   if sea:
    for j in range(3):
     x=s*(15+10*j)
     disk(x,-1,-19,5,'prismarine')
     disk(x,0,-19,4,'water')
     put(x,-1,-19,glow)
    for j in range(5):
     x=s*(6+j*6);bay(x,-90,-133,12,False,True)
   else:
    for j in range(5):
     x=s*(10+j*7);z=-40
     bay(x,1,z,8)
    for z in (-16,-31):
     x=s*22
     box(x,0,z,x,26,z,'waxed_cut_copper')
     for h in range(5,26,5):ring(x,h,z,2,'waxed_copper_grate',False)
     put(x,27,z,'campfire')
 # Reopen the three clue paths and the optional letter after adding parapets.
 for x,z in [(-26,-12),(27,-27),(-35,-43),(44,-8)]:
  a,b=sorted((0,x))
  box(a,0,z-1,b,0,z+1,brick)
  for u in range(a,b+1):
   if u!=x:box(u,1,z-1,u,4,z+1,'air')
   if u%4==0:put(u,0,z,glow)

 if i in deep97:
  # Each trial changes the traversable room, not just the combination at the door.
  for j,y in enumerate(floors97[:3]):
   for s in (-1,1):
    if i==1 and j==0:
     for z in range(-119,-82,6):
      bay(s*9,y+1,z,8,True)
      box(s*10,y+10,z-3,s*10,y+11,z+3,'waxed_oxidized_cut_copper')
      box(s*9,y+10,z-3,s*9,y+10,z+3,glow)
    if i==1 and j==1:
     for x in (9,23):
      for z in (-92,-119):
       u=x*s
       disk(u,y+1,z,4,'waxed_cut_copper',12)
       for k in (1,6,12):ring(u,y+k,z,5,'waxed_copper_grate',False)
       box(u-1,y+2,z+4,u+1,y+10,z+4,'orange_stained_glass')
       box(u,y+2,z+3,u,y+10,z+3,glow);put(u,y+13,z,'campfire')
     for r in (5,7,9):ring(0,y+13,-105,r,rib if r!=7 else glow,False)
    if i==1 and j==2:
     for z in (-95,-115):
      for x in range(7,29):
       u=s*x;box(u,y-2,z-3,u,y-1,z+3,'blackstone');box(u,y,z-2,u,y,z+2,'lava')
      bay(s*4,y+1,z,9)
      for x in (9,16,23):
       box(s*x,y+5,z,s*x,y+16,z,'chain');put(s*x,y+4,z,glow)
    if i==6 and j==0:
     for k in range(5):
      x=s*(4+k*6)
      bay(x,y+1,-93,9,False,k%2==1)
      bay(x,y+1,-118,9,False,k%2==0)
    if i==6 and j==1:
     for x in (11,26):
      u=s*x
      disk(u,y+1,-114,6,'light_blue_stained_glass',15)
      disk(u,y+1,-114,5,'water',15)
      for h in range(2,15,4):ring(u,y+h,-114,6,glow,False)
      lines.append(f'summon glow_squid ~{u} ~{y+5} ~-114 {{PersistenceRequired:1b}}')
    if i==6 and j==2:
     for k in range(28):
      x=s*(6+k%6*4);z=-91-(k*11)%32
      h=1+k%6
      box(x,y+16-h,z,x,y+16,z,'amethyst_block')
      put(x,y+15-h,z,glow)
     for k in range(3):
      x=s*(9+k*7);z=-96
      for h in range(5):disk(x,y+1+h*2,z,4-h,'blue_ice',2)
   box(-2,y+1,-125,2,y+5,-86,'air')
   put(0,y+1,-125,'lodestone')
   for u in (-2,2):box(u,y+1,-125,u,y+4,-125,wall);put(u,y+5,-125,glow)
   for y0 in (y+1,y+2):
    box(-17,y0,-106,17,y0,-104,'air')
  if i==6:
   for r in (6,8,11):ring(0,-76,-134,r,'sea_lantern' if r==8 else 'amethyst_block')
   for k in range(11):
    a=k*pi*2/11
    beam(0,-76,-133,round(11*cos(a)),-76+round(11*sin(a)),-133,0,'amethyst_block')
  else:
   for x in (-13,13):bay(x,-90,-130,14,False,True)



