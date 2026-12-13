# Surface, hanging islands and buried courts.
levels=[80,80,80,158,112,80,80,80,80]
def disk(x,y,z,r,b,h=1):
 for k in range(-r,r+1):
  w=round(sqrt(r*r-k*k))
  box(x-w,y,z+k,x+w,y+h-1,z+k,b)

def crescent(x,y,z,r,mat,edge):
 # A half ellipse with a stepped soffit, imposts and narrow spandrels.
 for j in range(-r,r+1):
  v=y+round(.84*sqrt(r*r-j*j))
  box(x+j,v-2,z-1,x+j,v,z+1,mat)
  put(x+j,v,z+2,edge)
  put(x+j,v-3,z+1,'deepslate_brick_slab[type=top]')
 for a in (x-r,x+r):
  box(a-1,y-11,z-1,a+1,y,z+1,mat)
  for h in (y-10,y-2):box(a-1,h,z-2,a+1,h,z+2,edge)
  put(a,y-3,z+2,'lantern[hanging=true]')

def island(x,z,r,mat):
 for k in range(r):
  w=round(r*(1-k/r)**.56)
  disk(x,-2*k-2,z,w,mat if k%4 else 'polished_basalt',2)
 disk(x,0,z,r,W)
 ring(x,0,z,r-1,A,False)
 for k in range(12):
  t=pi*k/6
  u=x+round((r-2)*cos(t));v=z+round((r-2)*sin(t))
  box(u,-10-k%4*2,v,u,-1,v,'polished_blackstone_brick_wall')
  put(u,-11-k%4*2,v,L)

def depths(i):
 sea=i==6
 y=-60 if sea else -50
 rock='dark_prismarine' if sea else 'cut_sandstone'
 rim='amethyst_block' if sea else 'gold_block'
 lamp='sea_lantern' if sea else 'shroomlight'
 # Buried drum with a vaulted roof and a transverse connection from the lowest landing.
 box(12,y-3,-168,76,y+35,-105,'deepslate_tiles')
 for k in range(0,31,2):
  r=round(29*sqrt(1-(k/33)**2))
  disk(44,y+k+1,-136,r,'air',2)
  if k%6==0:ring(44,y+k+1,-136,r,rock,False)
 disk(44,y,-136,29,rock)
 for r in (5,10,12,19,21,26):ring(44,y,-136,r,lamp if r in (10,21) else rim,False)
 for j in range(20):
  t=j*pi/10
  if abs(cos(t))<.24 and sin(t)>0:continue
  x=44+round(24*cos(t));z=-136+round(24*sin(t))
  box(x-1,y+1,z-1,x+1,y+17,z+1,W)
  box(x,y+4,z,x,y+16,z,lamp)
  for k in (2,13,16):disk(x,y+k,z,2,rim)
  for k in range(12):
   u=44+round((24-k)*cos(t));v=-136+round((24-k)*sin(t))
   put(u,y+17+round(11*sin(k*pi/24)),v,lamp if k%4==0 else rock)
 # Suspended fossil over the dais.
 for j in range(39):
  x=25+j;z=-140+round(5*sin(j*.18));h=y+16+round(3*cos(j*.23))
  box(x,h,z-1,x,h+1,z+1,'bone_block[axis=x]')
  if j%3==0:
   for s in (-1,1):
    beam(x,h,z,x,h-2,z+s*4,0,'bone_block')
    beam(x,h-2,z+s*4,x,h-5,z+s*3,0,'bone_block')
 box(61,y+12,-140,66,y+15,-135,'bone_block')
 box(62,y+13,-135,64,y+14,-135,lamp)
 # Multi-storey light well on the west side of the stairs.
 for j in range(-y//10):
  h=-10*j
  box(19,h,-100,30,h+6,-90,'air')
  for u in (18,31):
   box(u,h-9,-100,u,h,-90,rock)
   for z in (-99,-95,-91):box(u,h-8,z,u,h-2,z,lamp)
  for v in (-101,-89):
   box(18,h,v,31,h,v,rim)
   box(18,h+1,v,31,h+1,v,'polished_blackstone_brick_wall')
  for u in (19,30):box(u,h+1,-100,u,h+1,-90,'polished_blackstone_brick_wall')
 box(42,y+1,-115,46,y+6,-95,'air')
 box(42,y,-115,46,y,-95,rock)
 for z in range(-115,-94,3):put(44,y,z,lamp)
 crescent(44,y+10,-113,6,W,rim)
 marker(44,y+1,-136,'court'+str(i))
 plaque(44,y+1,-116,'retry'+str(i),'Đánh thức Hộ Vệ','chiseled_tuff')
 plaque(57,y+1,-122,'back','Về Tu viện')
 for x in (23,29):
  box(x,1,-81,x,4,-81,'air')
 # The entrance stays open.
 box(15,1,-83,32,6,-79,'air')
 box(16,0,-83,22,0,-79,W)

def landscape(i):
 palette(i)
 # Remove the repeated outer curtain and rebuild the silhouette outwards from the nave.
 if i<8:
  for s in (-1,1):
   a,b=sorted((s*61,s*93))
   box(a,1,-151,b,108,-17,'air')
   box(a,-38,-151,b,0,-55,'air' if i in (3,4) else rocks[i])
  box(-63,1,-151,63,110,-112,'air')
 if i in (3,4):
  # Free the underside of each span, leaving the Saturn access shaft intact.
  box(-94,-43,-169,13,-10,-53,'air')
  if i==3:box(14,-43,-169,94,-10,-53,'air')
  for s in (-1,1):
   a,b=sorted((35*s,59*s))
   box(a,0,-139,b,90,-55,'air')
   for z in (-70,-117):
    x=65*s
    island(x,z,17,'blackstone' if i==3 else 'calcite')
    if i==4:glasshouse(x,0,z,13,'quartz_bricks','purple_stained_glass')
    else:
     for r in (4,7,10):ring(x,22,z,r,'waxed_cut_copper',False)
     for q in (-6,6):
      box(x+q-1,1,z-1,x+q+1,32,z+1,'polished_basalt')
      box(x+q,4,z+2,x+q,30,z+2,'amethyst_block')
      put(x+q,33,z,'lightning_rod')
    for j in range(31,65):
     h=round(-3*sin((j-31)*pi/34))
     box(s*j,h-1,z-2,s*j,h,z+2,W)
     if j%4==0:
      for v in (-2,2):put(s*j,h+1,z+v,L)
   if i==3:
    for j in range(61):
     h=round(76-52*j/60-18*sin(j*pi/60))
     x=s*(6+j)
     box(x-1,h-1,-106,x+1,h+1,-105,'waxed_cut_copper' if j%4 else 'gilded_blackstone')
     put(x,h,-104,L)
    for k in range(5):
     x=s*(9+4*k)
     box(x-2,22,-109,x+2,76-k*6,-103,'polished_basalt')
     box(x,30,-102,x,72-k*6,-102,'crying_obsidian')
  if i==4:
   for k in range(360):
    t=k*pi/180;x=round(74*cos(t));z=-93+round(53*sin(t))
    if z>-54 and abs(x)<32:continue
    box(x-2,0,z-2,x+2,1,z+2,'quartz_bricks')
    if k%10==0:
     box(x,-12,z,x,2,z,'purpur_pillar');put(x,3,z,L)
   for r in (50,52,56):ring(0,55,-119,r,'gold_block' if r!=52 else L)
 if i==0:
  for r in (45,47,49):ring(0,57,-115,r,L if r==47 else A)
  for s in (-1,1):
   for k in range(3):
    x=s*(37+18*k);z=-111+6*k
    spire(x,z,53-10*k,4)
    crescent(x-s*9,25-k*3,z+4,9,W,A)
   for z in (-75,-38):
    x=s*72
    box(x-2,-25,z-2,x+2,32,z+2,W)
    for j in range(-9,10):
     h=33+(j+9)//2
     box(x+j,h,z-6,x+j,h,z+6,'tinted_glass' if j%3 else A)
     for q in (-6,0,6):put(x+j,h,z+q,A)
 if i==1:
  for s in (-1,1):
   for z in (-113,-64):
    x=73*s
    disk(x,-24,z,17,W,33)
    glasshouse(x,9,z,16,'waxed_weathered_cut_copper','yellow_stained_glass')
    for q in (-10,10):
     u=x+q
     box(u,0,z+14,u,22,z+14,'waxed_cut_copper')
     box(u,2,z+15,u,21,z+15,'shroomlight')
   for j in range(4):
    x=s*(61+7*j)
    h=42+j%3*9
    box(x-2,-4,-96,x+2,h,-92,W)
    for y in range(4,h,5):box(x-2,y,-96,x+2,y,-92,'waxed_cut_copper')
    put(x,h+1,-94,'campfire')
  for r in (38,39,40):ring(0,66,-87,r,L if r==39 else A,False)
 if i==2:
  for s in (-1,1):
   for z in range(-148,-31):
    w=round(56+7*sin(z*.12)+4*cos(z*.31))
    h=round(47+13*sin(z*.16)+7*cos(z*.4))
    a,b=sorted((s*w,s*92))
    for j in range(-15,h,5):
     box(a,j,z,b,min(j+4,h),z,['red_sandstone','terracotta','brown_terracotta','orange_terracotta','red_terracotta'][j//5%5])
   for z in (-118,-88,-62):
    crescent(66*s,14,z,8,'smooth_red_sandstone','cut_sandstone')
    a,b=sorted((s*62,s*70))
    box(a,1,z-22,b,13,z+4,'air')
    box(a,0,z-22,b,0,z,'chiseled_red_sandstone')
    for v in range(z-22,z,4):put(66*s,12,v,L)
   a,b=sorted((s*26,s*68))
   box(a,1,-66,b,6,-62,'air');box(a,0,-66,b,0,-62,W)
   for j in range(13):
    w=49-3*j
    box(-w,j*4,-141,w,j*4+3,-113,'red_sandstone')
    box(-w,j*4+3,-112,w,j*4+3,-112,'smooth_sandstone')
 if i==5:
  for s in (-1,1):
   for j in range(18):
    x=s*(32+j*3);z=-104+round(31*sin(j*.24))
    h=82-3*j
    for k in range(11):
     r=6-k//2;u=x+s*k
     box(u-r,k*h//11,z-r,u+r,(k+1)*h//11,z+r,['packed_ice','blue_ice','light_blue_stained_glass'][k%3])
     put(u,(k+1)*h//11,z+r+1,L)
   for j in range(5):crescent(s*(32+12*j),12,-59,6,W,'packed_ice')
 if i==6:
  for s in (-1,1):
   for k in range(170):
    t=k*pi/65;r=26-k*.12
    x=s*(62+round(r*cos(t)));y=31+round(r*sin(t));z=-93+k//4
    box(x-2,y-2,z-2,x+2,y+2,z+2,'dark_prismarine')
    if k%5==0:put(x,y,z+3,'sea_lantern')
   for z in (-118,-83):
    x=76*s
    box(x-2,-22,z-2,x+2,31,z+2,'blue_ice')
    disk(x,31,z,6,W,2);glasshouse(x,33,z,5,'dark_prismarine','cyan_stained_glass')
 if i==7:
  for s in (-1,1):
   for j in range(12):
    x=s*(39+4*j);z=-123+round(36*sin(j*.52));h=28+j%5*5
    box(x-2,-12,z-2,x+2,h,z+2,'dark_oak_log')
    for k in range(6):disk(x,h+2*k,z,12-k,'flowering_azalea_leaves[persistent=true]' if j%3==0 else 'oak_leaves[persistent=true]',2)
    for q in (-1,1):beam(x,21,z,x+q*10,0,z+7,2,'stripped_dark_oak_log')
 if i in (4,6):
  crypt(i)
  depths(i)
 if i==8:
  for s in (-1,1):
   for z in range(24,107,11):
    x=39*s
    box(x-2,1,z-2,x+2,16+z%13,z+2,'cracked_polished_blackstone_bricks')
    box(x,1,z+3,x,11,z+3,'magma_block')
 # Cut traversable routes through the new outer wings.
 if i<8:
  for s in (-1,1):
   a,b=sorted((s*32,s*68))
   box(a,-5,-42,b,1,-40,'air');box(a,-6,-42,b,-6,-40,W)
   for j in range(7):
    x=(56+j)*s
    box(x,-6,-42,x,-6+j,-40,W)
   a,b=sorted((s*62,s*68))
   box(a,0,-72,b,0,-40,W);box(a,1,-72,b,5,-40,'air')
  # West stair remains linked to the well rim.
  box(-35,-6,-54,-32,-6,-40,W);box(-35,-5,-54,-32,-1,-40,'air')

def frontispiece(i):
 palette(i)
 dark='polished_blackstone_bricks'
 # Stand proud of the nave. Keep the low gate, clue plinths and bridge clear.
 def medallion(r,b,z=-53):
  for k in range(-r,r+1):
   w=round(sqrt(r*r-k*k))
   box(-w,42+k,z-3,w,42+k,z,b)
 def ray(a,r,R,z,b,w=0):
  beam(round(r*cos(a)),42+round(r*sin(a)),z,round(R*cos(a)),42+round(R*sin(a)),z,w,b)
 if i==0:
  # Chained sun and a fluted black needle.
  for s in (-1,1):
   for j in range(58):
    y=89-round(25*sin(pi*j/57)+.73*j);x=s*(7+j)
    box(x,y,-88,x,y+1,-87,'polished_blackstone')
    if j%4==0:put(x,y,-86,'waxed_cut_copper')
   for j in range(5):
    x=s*(3+j*5);h=90-j*9
    box(x-2,33,-92,x+2,h,-89,'deepslate_tiles')
    box(x,43,-88,x,h-2,-88,'shroomlight')
    box(x,h,-91,x,h+9,-91,'polished_blackstone_wall')
  medallion(6,dark)
  for k in range(16):ray(k*pi/8,2,6 if k%2==0 else 4,-52,L)
  for r in (3,5,6):ring(0,42,-51,r,A)
 elif i==1:
  for s in (-1,1):
   # Hooded figures holding warm lights beside the stair.
   x=s*16
   for j in range(6):
    w=5-j//2
    box(x-w,2+j*3,-54,x+w,4+j*3,-49,'polished_tuff')
    for q in (-1,1):box(x+q*w,2+j*3,-48,x+q*w,4+j*3,-48,'tuff_brick_wall')
   for k in range(-4,5):
    h=28-abs(k)
    box(x+k,19,-54,x+k,h,-48,'tuff_bricks')
    put(x+k,h+1,-48,'polished_tuff_slab')
   box(x-2,20,-48,x+2,24,-48,'blackstone')
   for q in (-1,1):
    beam(x+q*5,18,-50,x+q*2,14,-45,1,'polished_tuff')
    put(x+q,22,-47,'orange_stained_glass')
   disk(x,14,-45,3,'waxed_oxidized_cut_copper')
   disk(x,15,-45,2,'shroomlight');put(x,16,-45,'campfire')
  for r in (30,31,33):ring(0,76,-84,r,'shroomlight' if r==31 else 'waxed_cut_copper',False)
 elif i==2:
  # Battered desert pylons, deep horizontal lintels and sunken drum.
  for j in range(12):
   w=32-2*j
   box(-w,19+j*3,-67,w,21+j*3,-52,'red_sandstone' if j%3 else 'terracotta')
   box(-w,21+j*3,-51,w,21+j*3,-51,'cut_red_sandstone')
  for s in (-1,1):
   for j in range(9):
    x=s*(10+j*2)
    box(x,3,-54,x+1,22,-51,'chiseled_red_sandstone')
    put(x,22,-50,L)
   for j in range(5):
    x=s*22;w=6-j
    box(x-w,9*j,-55,x+w,8+9*j,-49,'smooth_red_sandstone')
    box(x-w,8+9*j,-48,x+w,8+9*j,-48,'red_sandstone_slab')
    box(x,9*j,-48,x,8+9*j,-48,'yellow_terracotta')
  for r in (6,9,11):ring(0,34,-50,r,'ochre_froglight' if r==6 else 'smooth_sandstone')
  box(-11,16,-51,11,17,-49,'cut_sandstone')
 elif i==3:
  medallion(7,'blackstone')
  for r in (5,6,7):ring(0,42,-52,r,'waxed_cut_copper' if r!=16 else 'gold_block')
  for j in range(12):ray(j*pi/6,5,8,-51,'waxed_exposed_cut_copper',1)
  for a,b,c,d in [(6,55,-5,41),(-5,41,5,43),(5,43,-6,29)]:
   beam(a,b,-50,c,d,-50,1,'ochre_froglight')
  for s in (-1,1):
   for j in range(21):
    x=s*(11+j*2);h=61-j
    box(x-2,h-6,-85,x+2,h+6,-79,'basalt')
    if j%3==0:box(x,h-6,-78,x,h+6,-78,'polished_blackstone_bricks')
   for k in range(6):
    w=11-k
    box(-w,62+k*4,-84,w,65+k*4,-72,'polished_basalt')
   left,right=sorted((2*s,6*s))
   box(left,73,-71,right,74,-71,L)
   beam(6*s,82,-76,11*s,91,-76,1,'gold_block')
   box(11*s,91,-76,11*s,95,-76,'lightning_rod')
 elif i==4:
  for s in (-1,1):
   for j in range(27):
    x=s*(26-j);y=29+j*2
    box(x,y-4,-70,x,y,-67,'quartz_pillar')
    put(x,y,-66,'quartz_stairs[facing='+('west' if s>0 else 'east')+']')
    put(x,y-3,-66,'pearlescent_froglight')
   for k in range(5):
    x=s*(8+k*5);h=73-7*k
    box(x-1,28,-76,x+1,h,-73,'purpur_pillar')
    box(x,h,-75,x,h+11,-75,'polished_blackstone_wall');put(x,h+12,-75,L)
  for r in (4,5,7):ring(0,42,-54,r,'gold_block' if r!=10 else 'amethyst_block')
  ring(0,42,-54,8,'gold_block',False,.38)
 elif i==5:
  medallion(6,'blue_ice')
  for k in range(6):
   a=pi*k/3
   ray(a,0,6,-51,'sea_lantern',1)
   for j in (3,4):
    for s in (-1,1):
     x=round(j*cos(a));y=42+round(j*sin(a))
     beam(x,y,-51,x+round(5*cos(a+s*.93)),y+round(5*sin(a+s*.93)),-51,0,'snow_block')
  for j in range(-14,15):
   x=j*2
   h=75-abs(j)*3
   beam(x,29,-71,x+9,h,-70,2,'packed_ice')
   beam(x,29,-68,x+9,h,-67,0,'sea_lantern')
   box(x+9,h,-70,x+9,h+5,-70,'blue_ice')
 elif i==6:
  # Revolved shell with offset ridges, narrow lit seams and a recessed centre.
  for k in range(16):
   for j in range(9):
    a=k*pi/8+j*.026;r=2+j
    x=round(r*cos(a));y=54+round(r*sin(a));z=-47-j//4
    if y<26 and abs(x)<16:continue
    box(x-3,y-2,z-7,x+3,y+2,z-2,'dark_prismarine')
    box(x-1,y-1,z-1,x+1,y+1,z,'purpur_block' if k%2 else 'amethyst_block')
    put(x,y,z+1,L if j%4==0 else 'light_blue_stained_glass')
  for x in (-5,0,5):
   box(x,31,-43,x,42+(x==0)*5,-43,L)
   put(x,43+(x==0)*5,-43,'end_rod')
  box(-5,31,-43,5,31,-43,L)
 elif i==7:
  for s in (-1,1):
   for j in range(37):
    x=s*(28-j//2);y=2*j
    box(x-3,y,-62,x+3,y+2,-56,'dark_oak_log')
    if j%6==0:
     beam(x,y,-59,x+s*14,y+12,-56,2,'stripped_dark_oak_log')
     for h in range(4):disk(x+s*14,y+11+h*2,-56,9-h,'flowering_azalea_leaves[persistent=true]',2)
   for k in range(9):
    x=s*k*4
    for j in range(4):disk(x,74+j*3-k,-59,13-j*2,'oak_leaves[persistent=true]',3)
  for r in (6,7):ring(0,42,-50,r,'waxed_oxidized_copper')
  ring(0,42,-50,8,'gold_block',False,.47)
 if i in (3,4):
  # Strip out the old rectangular substructure. Rebuild tapering keels below the flying plates.
  box(-94,-43,-51,94,-11,18,'air')
  box(-94,-43,-160,12,-9,-52,'air')
  if i==3:box(13,-43,-160,94,-9,-52,'air')
  for s in (-1,1):
   a,b=sorted((s*59,s*79))
   box(a,-10,-41,b,0,-18,'air')
   for k in range(9):
    x=s*(11+5*k);z=-24-k%3*11
    box(x,-10,z,x,-8,z,'polished_blackstone')
   for z in (-70,-117):
    x=s*65
    for k in range(1,14):
     disk(x,-3*k-2,z,16-k,'polished_basalt' if k%3 else W,3)
    for j in range(8):
     t=j*pi/4
     u=x+round(13*cos(t));v=z+round(13*sin(t))
     box(u,-14,v,u,-1,v,'polished_blackstone_brick_wall')
     put(u,-15,v,L)
   for z in (-36,-23,-8):
    for k in range(9):
     x=s*(k+5);y=-11-round(sqrt(k)*4)
     box(x,y,z,x,-10,z,W);put(x,y-1,z,L)
   for z in (-70,-117):
    for u in range(34,50):
     x=s*u
     y=-4-round(7*sin((u-34)*pi/16))
     box(x,y,z-1,x,-5,z+1,W);put(x,y-1,z+2,A)
  for k in range(12):
   disk(0,-10-k*2,-87,31-k*2,'basalt' if k%3 else W,2)
  if i==3:
   for s in (-1,1):
    for j in range(3):
     x=s*(34+j*12);z=-20-j*6
     for k in range(7):disk(x,-12-k*2,z,9-k,'polished_basalt' if k%2 else W,2)
     put(x,-25,z,L)
 if i==2:
  for s in (-1,1):
   for j in range(26):
    x=s*(48+j%7*6);z=-43-(j*17)%68
    h=11+(j*11)%34
    for k in range(6):
     r=7-k
     box(x-r,h*k//6,z-r,x+r,h*(k+1)//6,z+r,['red_sandstone','orange_terracotta','terracotta','red_terracotta','cut_red_sandstone','yellow_terracotta'][k])
     box(x-r,h*(k+1)//6,z+r+1,x+r,h*(k+1)//6,z+r+1,'red_sandstone_slab[type=top]')
   a,b=sorted((s*26,s*68))
   box(a,1,-66,b,6,-62,'air');box(a,0,-66,b,0,-62,W)
   a,b=sorted((s*62,s*68))
   box(a,0,-72,b,0,-40,W);box(a,1,-72,b,5,-40,'air')
   for j in range(7):
    x=(56+j)*s
    box(x,-6,-42,x,-6+j,-40,W);box(x,-5+j,-42,x,3+j,-40,'air')
 if i in (3,4):
  box(-42,-14,-55,-34,-12,-39,W)
  for t in range(6):box(-40,-12,-54+t,-36,-6-t,-54+t,A)
  box(-40,-12,-48,-36,-12,-40,W)
  put(-38,-11,-43,L)

