# Foreground detailing. Directions point to the full-height back of each stair.
def relief(i):
 hub=i==9
 palette(0 if hub else i)
 primary,mid,tip,roof,stone=[
  ('red','orange','yellow','waxed_cut_copper','deepslate_brick'),
  ('green','lime','yellow','waxed_oxidized_cut_copper','polished_blackstone_brick'),
  ('red','orange','white','red_sandstone','sandstone'),
  ('purple','magenta','orange','waxed_exposed_cut_copper','polished_blackstone_brick'),
  ('purple','pink','white','purpur','quartz'),
  ('blue','light_blue','white','prismarine_brick','quartz'),
  ('blue','purple','cyan','dark_prismarine','prismarine_brick'),
  ('green','lime','yellow','mossy_stone_brick','stone_brick'),
  ('red','orange','white','red_nether_brick','polished_blackstone_brick'),
  ('purple','orange','yellow','waxed_oxidized_cut_copper','deepslate_brick')][i]
 def stair(mat,face,half='bottom'):return f'{mat}_stairs[facing={face},half={half}]'
 def slab(mat,half='bottom'):return f'{mat}_slab[type={half}]'
 def crown(x,z,h):
  for s in (-1,1):
   for q in (-1,1):
    # Stepped octagonal roof profile, with a narrow patinated hip at each corner.
    for w in range(6,1,-1):
     y=h+(6-w)*5
     a=x+s*w;b=z+q*w
     box(a,y,b,a,y+4,b,'air')
     for u,v,face in [(a-s,b,'north' if q==1 else 'south'),(a,b-q,'west' if s==1 else 'east')]:
      box(u,y,v,u,y+3,v,roof+'s' if roof.endswith('brick') else 'purpur_block' if roof=='purpur' else roof)
      put(u,y+4,v,stair(roof,face))
    a=x+s*5;b=z+q*5
    box(a,h+3,b,a,h+8,b,'polished_blackstone_brick_wall')
    put(a,h+9,b,L);put(a,h+10,b,'lightning_rod')
   # Lit pilasters on both the approach and courtyard sides.
   for u,v,dx,dz,face in [(x,z+5,1,0,'north'),(x+s*5,z,0,1,'west' if s==1 else 'east')]:
    if dx and s==1:continue
    for j in (-3,0,3):
     a=u+j*dx;b=v+j*dz
     ox=s*dz;oz=dx
     for y in [h-29,h-14]:
      box(a,y,b,a,y+8,b,L)
      for k,t in enumerate((primary,mid,tip)):
       box(a+ox,y+3*k,b+oz,a+ox,y+3*k+2,b+oz,t+'_stained_glass')
      put(a+ox,y-1,b+oz,slab(roof,'top'))
      put(a+ox,y+9,b+oz,stair(stone,face))
      for q in (-1,1):
       xx=a+ox+q*dx;zz=b+oz+q*dz
       box(xx,y,zz,xx,y+7,zz,'deepslate_tile_wall')
       put(xx,y+8,zz,stair(stone,face,'top'))
    for y in (h-16,h-1,h+1):
     for j in range(-4,5):
      a=u+2*ox+j*dx;b=v+2*oz+j*dz
      put(a,y,b,slab(roof,'top') if j%2 else stair(roof,face,'top'))
      if y==h-1 and j%2==0:put(a,y+1,b,'lantern')
 for s in (-1,1):
  if hub:
   for x,z,h in [(54,39,33),(55,8,41),(55,-25,34),(34,-60,68),(16,-62,79)]:crown(s*x,z,h)
  else:
   for z in (-28,-65,-100):
    crown(s*68,z,[47,35,43,56,37,55,36,39,52][i]+abs(z)%13)
  # Two offset mouldings around a pointed opening, with alternating top and bottom stairs.
  z=-35 if hub else -57
  for j in range(10):
   x=s*(10-j);y=(14 if hub else 22)+j
   f='west' if s==1 else 'east'
   put(x,y,z,stair(stone,f))
   put(x,y-1,z,stair(stone,'east' if s==1 else 'west','top'))
   put(x,y+1,z-1,stair(roof,f))
   if j%3==0:put(x,y+1,z,slab(roof))
  for q in (7,10):
   x=s*q
   top=13 if hub else 21
   for v in (-1,1):
    box(x+v,4,z-1,x+v,top-2,z-1,'polished_blackstone_brick_wall')
    put(x+v,3,z-1,stair(stone,'north'))
    put(x+v,top-1,z-1,stair(stone,'north','top'))
   for y in range(4,top):
    put(x,y,z-1,L)
    put(x,y,z,[primary,mid,tip][min(2,(y-4)*3//(top-4))]+'_stained_glass')
   for y in (3,top):put(x,y,z,slab(roof,'top'))
  if not hub:
   # Small flying buttresses and staggered bands around the lava/glass lanterns.
   x=27*s
   for d in (-1,1):
    for y in range(3,39,9):
     a=x+d*4
     box(a,y,-52,a,y+5,-52,'deepslate_brick_wall')
     put(a,y+6,-52,stair(stone,'north','top'))
     put(a,y+7,-52,slab(roof,'top'))
     put(a,y+8,-52,'lantern')
    for j in range(8):
     a=x+d*(4+j);y=31-round(1.25*j+.065*j*j)
     box(a,y-2,-55,a,y,-53,'polished_blackstone_bricks')
     put(a,y+1,-53,stair(roof,'west' if d==1 else 'east'))
     put(a,y-3,-53,stair(stone,'east' if d==1 else 'west','top'))
    box(x+d*11,0,-54,x+d*11,20,-54,'polished_blackstone_bricks')
   for y in (1,10,19,28,37,43):
    box(x-3,y,-51,x+3,y,-51,slab(roof,'top'))
   for z in range(-38,-14):
    x=s*4
    if z%5:put(x,-5,z,slab(stone))
    else:
     put(x,-5,z,'chiseled_polished_blackstone')
     put(x,-4,z,'lantern')
   for z in range(-53,-41,2):
    y=-((z+54)//2)
    box(-2,y,z,2,y,z,stair(stone,'north'))
   # True stair blocks on the long descent instead of full-block jumps.
   for z in range(-12,4):
    box(-2,z+7,z,2,z+7,z,stair(stone,'south'))
  else:

   for z in range(-29,37,8):
    x=s*36
    put(x,1,z,'polished_blackstone_brick_wall');put(x,2,z,'lantern')
    for j in (-1,1):put(x,1,z+j,slab(roof))
 # A radial rose of glass with stone ribs. The field is recessed behind the tracery.
 y,z,r=(31,-32,8) if hub else (42,-60,8)
 for j in range(-r,r+1):
  for k in range(-r,r+1):
   dist=sqrt(j*j+k*k)
   if dist>r+.25:continue
   theta=math.atan2(k,j)
   rib=abs(sin(6*theta))*dist<1.25
   tone=tip if dist<3 else mid if dist<5.8+cos(theta*12) else primary
   put(j,y+k,z-1,L)
   put(j,y+k,z,'polished_blackstone' if rib and dist>2 else tone+'_stained_glass')
   if rib and dist>2:put(j,y+k,z+1,'gold_block' if dist>7 else 'polished_blackstone_brick_wall')
 ring(0,y,z+1,r+1,A)
 for s in (-1,1):
  for j in range(1,8):
   h=round(sqrt(81-j*j))
   put(s*j,y+h+1,z+1,slab(roof))
   put(s*j,y-h-1,z+1,slab(roof,'top'))
 put(0,y,z+1,L)
def accents(i):
 # A locally shaded base, middle band and pale highlight per material.
 mats=[
 'blackstone polished_basalt deepslate_tiles waxed_exposed_cut_copper waxed_cut_copper orange_terracotta',
 'waxed_oxidized_copper waxed_weathered_copper waxed_exposed_copper waxed_copper_block honeycomb_block yellow_terracotta',
 'brown_terracotta red_terracotta red_sandstone orange_terracotta yellow_terracotta smooth_sandstone',
 'blackstone crying_obsidian purple_terracotta purple_concrete amethyst_block purpur_block',
 'polished_blackstone_bricks purple_terracotta purpur_block pink_terracotta calcite smooth_quartz',
 'blue_terracotta lapis_block blue_ice packed_ice light_blue_concrete snow_block',
 'blackstone blue_terracotta blue_concrete lapis_block dark_prismarine prismarine_bricks',
 'mud_bricks mossy_cobblestone mossy_stone_bricks moss_block waxed_weathered_copper waxed_oxidized_copper',
 'blackstone red_nether_bricks red_terracotta orange_terracotta yellow_terracotta gold_block',
 'deepslate_tiles polished_deepslate polished_tuff waxed_oxidized_cut_copper waxed_weathered_cut_copper gold_block'][i].split()
 def gradient(x,y,z,h):
  for k in range(6):
   a=y+h*k//6;b=y+h*(k+1)//6-1
   if a<=b:box(x,a,z,x,b,z,mats[k])
 for s in (-1,1):
  for q in (-1,1):
   if i!=9:
    for x,z,h in [(27,-51,41),(11,-64,47),(21,-64,37)]:
     gradient(s*x+q*2,2,z,h-2)
   else:
    for x,z,h in [(10,-40,40),(25,-40,32),(34,-54,58)]:gradient(s*x+q*2,2,z,h-2)
  if i==9:continue
  for z in (-28,-65,-100):
   h=[47,35,43,56,37,55,36,39,52][i]+abs(z)%13
   for j in (-4,4):
    gradient(68*s+j,3,z+5,h-4)
    gradient(63*s,3,z+j,h-4)
  # Side chapel mullions, no blocks in the aisle.
  for z in range(-105,-73,7):
   x=s*22
   for q in (-1,1):gradient(x,2,z+q,20)
   box(x,4,z,x,19,z,L)
   for h in (3,11,19):put(x-s,h,z,'deepslate_tile_slab[type=top]')
 if i<8:
  x=[-36,46,-55,64,-57,48,-38,32][i];z=[5,7,3,6,8,5,5,4][i]
  for q in (-1,1):
   for s in (-1,1):
    gradient(x+s*8,11,z+q*8,12)
    put(x+s*8,23,z+q*8,'deepslate_brick_slab[type=top]')
    put(x+s*8,24,z+q*8,'lantern')
    for a,b in [(-32,-13),(33,-28),(-38,-46),(47,-8)]:
     gradient(a+s*7,-5,b+q*6,9)
     put(a+s*7,4,b+q*6,'deepslate_brick_slab[type=top]')
     put(a+s*7,5,b+q*6,'lantern')
 if i in (4,6):
  for j in range(5 if i==4 else 6):
   y=-10*(j+1)
   for x in (21,36,52):
    for z in (-104,-95,-86,-75):
     gradient(x,y+1,z,6)
     for q in (-1,1):
      put(x+q,y+2,z,'deepslate_brick_stairs[facing='+('east' if q<0 else 'west')+']')
   for a in range(12):
    t=a*pi/6
    x=44+round(8*cos(t));z=-94+round(8*sin(t))
    put(x,y,z,mats[(j+a)%6])
 return mats
def shrine_trim(i):
 palette(i)
 for s in (-1,1):
  for z in (-8,7):
   x=8*s
   for h,b in enumerate([W,'polished_deepslate',A,L]):
    put(x,h+1,z+1,b)
   for q in (-1,1):
    put(x+q,1,z+2,'deepslate_brick_stairs[facing=north]')
    put(x+q,4,z+2,'deepslate_brick_stairs[facing=north,half=top]')
  for j in range(7):
   put(s*j,14-j//2,-7,'polished_blackstone_brick_slab[type='+('top' if j%2==0 else 'bottom')+']')
