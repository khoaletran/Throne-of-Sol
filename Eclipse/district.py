# Additional architecture. Local x is east, z is south, y=0 is the nave.
def kit(i):
 global brick,slab,stair,wall,rib,pane,glow,lan
 base='deepslate_tile polished_blackstone_brick red_sandstone polished_blackstone quartz prismarine_brick dark_prismarine stone_brick deepslate_tile'.split()[i]
 brick='deepslate_tiles polished_blackstone_bricks red_sandstone polished_blackstone quartz_bricks prismarine_bricks dark_prismarine stone_bricks deepslate_tiles'.split()[i]
 slab=base+'_slab';stair=base+'_stairs'
 wall='deepslate_tile polished_blackstone_brick red_sandstone polished_blackstone end_stone_brick prismarine prismarine mossy_stone_brick deepslate_tile'.split()[i]+'_wall'
 rib='gold_block waxed_cut_copper smooth_sandstone waxed_exposed_cut_copper gold_block blue_ice oxidized_copper moss_block gold_block'.split()[i]
 pane='orange yellow orange magenta purple light_blue cyan lime yellow'.split()[i]+'_stained_glass'
 glow='shroomlight shroomlight ochre_froglight ochre_froglight pearlescent_froglight sea_lantern sea_lantern verdant_froglight shroomlight'.split()[i]
 lan='soul_lantern' if i in (5,6,7) else 'lantern'

def bay(x,y,z,h,side=False,window=False):
 # A five-wide lancet. Recessed mullion, two archivolts and a hanging light.
 def p(u,v,d,b):
  if side:put(x+d,y+v,z+u,b)
  else:put(x+u,y+v,z+d,b)
 for s in (-1,1):
  face=('north' if s>0 else 'south') if side else ('west' if s>0 else 'east')
  for k in range(h):
   p(s*3,k,0,brick if k not in (1,h-2) else rib)
   p(s*3,k,1,wall if k not in (0,h-2) else brick)
  for j in range(3):
   v=h+j-1
   p(s*(2-j),v-1,0,stair+'[half=top,facing='+face+']')
   p(s*(2-j),v,0,brick)
   p(s*(2-j),v,1,rib if j==2 else stair+'[facing='+face+']')
   p(s*(2-j),v+1,0,slab)
  if window:
   for j in (1,2):
    for v in range(1,h+1-j):p(j*s,v,-1,pane if v%4 else glow)
 if window:
  for v in range(h):p(0,v,-1,wall)
 else:
  p(0,h-1,0,'chain');p(0,h-2,0,lan+'[hanging=true]')
 p(0,h+2,0,glow);p(0,h+3,0,wall)

def needle(x,y,z,h):
 for k in range(h):
  r=2 if k<h-8 else 1 if k<h-4 else 0
  box(x-r,y+k,z-r,x+r,y+k,z+r,rib if k in (1,h-9,h-5) else brick)
  if 3<=k<h-9:
   for a,b in [(0,2),(2,0),(-2,0),(0,-2)]:put(x+a,y+k,z+b,glow if k%5==0 else pane)
 for a,b in [(1,1),(1,-1),(-1,1),(-1,-1)]:
  box(x+a*2,y+h-8,z+b*2,x+a*2,y+h-6,z+b*2,wall);put(x+a*2,y+h-5,z+b*2,lan)
 put(x,y+h,z,glow);put(x,y+h+1,z,'end_rod')

def garden(x,y,z,r=4):
 disk(x,y,z,r,'moss_block')
 for k in range(9):
  a=k*2.4;u=x+round((r-1)*cos(a));v=z+round((r-1)*sin(a))
  put(u,y+1,v,['allium','pink_tulip','flowering_azalea','azure_bluet'][k%4])
 box(x,y+1,z,x,y+5,z,'cherry_log')
 for k in range(5):
  a=k*2.4;u=x+round(2*cos(a));v=z+round(2*sin(a))
  beam(x,y+4,z,u,y+5+k%3,v,0,'cherry_log')
  for t in range(3):disk(u,y+5+k%3+t,v,2-t//2,'cherry_leaves[persistent=true]')
  put(u,y+4+k%3,v,glow)

def abbey95():
 kit(8)
 for s in (-1,1):
  x=50*s
  box(x-4,-4,-42,x+4,0,43,brick)
  box(x-3,1,-40,x+3,13,41,'air')
  for z in range(-37,41,6):
   bay(x-3*s,1,z,8,True)
   bay(x+3*s,1,z,9,True,True)
   for j in range(-3,4):
    h=12-abs(j)
    box(x+j,h,z-3,x+j,h,z+2,slab if j else rib)
   if z%18==5:needle(x+5*s,0,z,26+z%9)
  for z in (-28,2,26):
   a,b=sorted((39*s,50*s))
   box(a,1,z-1,b,5,z+1,'air');box(a,0,z-1,b,0,z+1,brick)
  for j in range(4):bay(s*(20+6*j),1,39,7)
  for j in range(3):needle(s*(14+j*10),0,-36,39-6*j)
 for r in (12,15,22,24,34,36):ring(0,0,0,r,glow if r%3==0 else rib,False)
 for k in range(24):
  a=k*pi/12
  for j in range(9,18 if k%3 else 24):
   put(round(j*cos(a)),0,round(j*sin(a)),glow if k%3==0 else 'waxed_cut_copper')
 for x in (-8,8):
  for z in (-11,11):
   disk(x,0,z,2,rib);put(x,1,z,wall);put(x,2,z,lan)

def plaza(i):
 # Arrival stair, low radial pavement and two tiers of open galleries.
 box(-25,-5,-46,25,27,-11,'air')
 for z in range(-49,-6):
  w=round(sqrt(max(0,21**2-(z+28)**2)))+2
  box(-w,-8,z,w,-6,z,brick)
  for x in range(-w,w+1):
   d=math.hypot(x,z+28); t=math.atan2(z+28,x)
   if abs(x)<=2 or abs(z+28)<=1:continue
   if int(d) in (6,15,20):put(x,-6,z,rib if int(d)!=15 else glow)
   elif d<19 and abs(sin((6 if i in (4,5) else 8)*t+(d*.14 if i in (6,7) else 0)))<.17:put(x,-6,z,glow if d<12 else pane)
   elif (x*37+z*23)%11==0:put(x,-6,z,W)
 for z in range(-54,6):
  y=max(-6, min(10,z+6), -((z+54)//2))
  box(-3,-8,z,3,y,z,brick);box(-3,y+1,z,3,y+6,z,'air')
  if -12<z<=4:box(-2,y,z,2,y,z,stair+'[facing=south]')
  elif -54<=z<-42 and z%2:box(-2,y,z,2,y,z,stair+'[facing=north]')
  for s in (-1,1):
   put(s*3,y,z,rib if z%4 else glow)
   if z%5==0 and z not in (-45,-30,-15):put(s*3,y+1,z,wall);put(s*3,y+2,z,lan)
 for s in (-1,1):
  for j in range(10):
   z=-108+6*j;x=s*52
   box(x-5,-8,z-3,x+5,0,z+2,brick)
   box(x-5,1,z-3,x+5,24,z+2,'air')
   bay(x-4*s,1,z,8,True);bay(x+4*s,1,z,8,True,True)
   box(x-5,12,z-3,x+5,12,z+2,brick)
   for u in (-5,5):box(x+u,13,z-3,x+u,13,z+2,wall)
   if j%3==0:needle(x+5*s,13,z,16+(9-j)*2)
   else:bay(x+3*s,13,z,5,True)
  # Stair climbs through the west/east balcony. Link back to nave and outer ring.
  for j in range(12):
   z=-61-j
   box(s*52-1,j+1,z,s*52+1,j+1,z,stair+'[facing=north]')
   box(s*52-1,j+2,z,s*52+1,j+5,z,'air')
  for z in (-58,-85,-103):
   a,b=sorted((s*25,s*67))
   box(a,0,z-2,b,0,z+2,brick);box(a,1,z-2,b,5,z+2,'air')
   for v in (-2,2):box(a,0,z+v,b,0,z+v,rib)
  for j in range(5):
   x=s*(26+6*j)
   bay(x,1,-51,9-j//2)
   box(x-3,-8,-53,x+3,0,-50,brick)
   if j%2==0:needle(x,0,-55,31-3*j)
  for z in (-38,-20):
   x=s*22
   needle(x,-6,z,16+(z==-38)*5)
   for k in range(3):
    u=x+s*(4+k*6)
    box(u-3,-8,z,u+3,-6,z,brick)
    bay(u,-5,z,6)
  # Small lights, with different spacing on plinths and balusters.
  for z in range(-46,-10):
   if min(abs(z-q) for q in (-41,-28,-13))<3:continue
   u=s*(round(sqrt(max(0,441-(z+28)**2)))+1)
   put(u,-5,z,wall if z%6 else brick)
   if z%6==0:put(u,-4,z,lan)

def region95(i):
 palette(i);kit(i)
 plaza(i)
 # Projecting portal with splayed jambs and tall light wells flanking a small seal.
 box(-11,21,-57,11,60,-47,'air')
 for s in (-1,1):
  for j in range(3):
   x=s*(9+j);z=-49-j
   box(x,0,z,x,34+j,z,brick)
   box(x,4,z+1,x,33,z+1,wall if j!=1 else rib)
   for k in range(10+j):
    u=x-k*s;h=34+j+round(k*1.45)
    box(u,h,z,u,h+2,z,rib if j==1 else brick)
    put(u,h-1,z,stair+'[half=top,facing='+('east' if s<0 else 'west')+']')
  for j in range(2):bay(s*(4+6*j),21,-54,11,False,True)
  needle(s*13,20,-54,29+(i*3)%13)
 for x in range(-9,10):
  h=48-round(abs(x)*1.45)
  box(x,22,-56,x,h,-55,pane if x%3 else brick)
  if x%3:box(x,23,-57,x,h,-57,glow)
 for r in (4,6):ring(0,39,-52,r,rib if r==6 else glow)
 for k in range(8):
  t=k*pi/4
  beam(0,39,-51,round(5*cos(t)),39+round(5*sin(t)),-51,0,rib)
 if i in (0,1):
  # Bridge ribs and contained fissures. The panel above each Mercury shelter rotates.
  for s in (-1,1):
   for j in range(6):
    x=s*(10+j*6)
    bay(x,-21,-11,11)
    box(x-3,-9,-12,x+3,-7,-10,brick)
    box(x-3,-26,-12,x+3,-22,-10,'basalt')
   for z in range(-48,-15):
    x=s*(50+round(4*sin(z*.34)))
    box(x-5,-21,z,x+5,-11,z,'basalt')
    box(x-3,-10,z,x+3,0,z,'air')
    box(x-2,-11,z,x+2,-11,z,'magma_block')
    box(x-1,-11,z,x+1,-11,z,'lava')
   if i==0:
    for x,z,r in [(76,-16,14),(83,-52,9),(72,-141,16)]:
     for k in range(r,0,-1):
      y=-round(9*(1-(k/r)**2))
      disk(x*s,y,z,k,'tuff' if k%3 else 'basalt',2)
      disk(x*s,y+2,z,k,'air',15)
     disk(x*s,-7,z,3,'magma_block')
    for z in (-65,-102):
     glasshouse(s*37,0,z,9,'gold_block','gray_stained_glass')
     for q in (-5,5):bay(s*37+q,1,z+8,5)
    for k in range(5):
     x=s*(34+k*11);z=-116+k*8
     needle(x,0,z,45-4*k)
     box(x,26-k*2,z,x,41-k*2,z,'chain')
   else:
    for z in (-64,-113):
     x=s*73
     glasshouse(x,9,z,16,'waxed_cut_copper','yellow_stained_glass')
     for u in range(-12,13,6):bay(x+u,0,z+14,7,False,True)
     for j in range(21):
      u=x-s*j;h=21-max(0,j-15)
      box(u,h,z+7,u,h+1,z+8,'waxed_cut_copper' if j%4 else 'waxed_oxidized_cut_copper')
      put(u,h,z+9,glow if j%4 else 'waxed_copper_grate')
     box(x-s*20,1,z+7,x-s*20,16,z+8,rib)
     for y in range(2,15,3):put(x-s*20,y,z+9,'waxed_copper_grate')
    for x in (28,42):
     glasshouse(x*s,0,-76,10,rib,pane)
     bay(x*s,1,-66,6)
 if i==2:
  for s in (-1,1):
   for z in range(-105,-45,7):
    x=66*s
    box(x-3,1,z-3,x+3,8,z+3,'air')
    box(x-3,0,z-3,x+3,0,z+3,'cut_red_sandstone')
    bay(x,1,z,6)
    box(x+2,1,z+2,x+2,4,z+2,'dark_oak_fence')
    put(x+2,5,z+2,'red_banner[rotation=4]')
   for z in (-36,-24,-15):
    x=10*s
    box(x,-5,z,x,0,z,'spruce_fence');put(x,1,z,'orange_banner')
    put(x+1,-5,z,lan)
   for j in range(8):
    x=s*(60+j*4);z=-24+round(5*sin(j))
    for k in range(7):
     disk(x,k*2-8,z,6-k,['terracotta','red_sandstone','orange_terracotta','yellow_terracotta'][k%4],2)
  put(-37,-12,-43,'packed_ice')
 if i in (3,4,5,6):
  # Broken arc of floating skerries, with graded stone tails.
  for s in (-1,1):
   for j in range(5):
    x=s*(35+10*j);z=-143-j%2*10;r=8-j%3
    for k in range(r):
     disk(x,-k*2,z,r-k,rocks[i] if k%3 else brick,2)
    put(x,-r*2+1,z,glow)
    if i==4:garden(x,2,z)
    else:needle(x,1,z,19+j*4)
 if i==3:
  for s in (-1,1):
   for x,z in [(37,-64),(69,-56)]:
    for r in (6,8,9):ring(x*s,14,z,r,rib if r!=8 else glow)
    for j in range(12):
     t=j*pi/6;u=x*s+round(10*cos(t));v=14+round(10*sin(t))
     box(u-1,v-1,z-1,u+1,v+1,z,rib)
     if j%2==0:beam(x*s,14,z,u,v,z,0,'waxed_cut_copper')
    box(x*s-1,13,z-2,x*s+1,15,z+1,glow)
   for j in range(31):
    x=s*(7+2*j);y=round(78-46*j/30-11*sin(j*pi/30))
    for t in range(-2,3):
     u=x+(t if j%2 else 0);v=-82+(0 if j%2 else t)
     for q in (-1,1):put(u,y+q*(2-abs(t)//2),v,rib)
    for q in (-1,1):put(x+q*2*(j%2),y,-82+q*2*(1-j%2),rib)
   for j in range(8):
    x=s*(32+j*7)
    for k in range(8):disk(x,k*5,-127,10-k,'basalt' if k%2 else 'blackstone',5)
  for x,z,X,Z in [(4,-40,-4,-27),(-4,-27,4,-29),(4,-29,-4,-16)]:beam(x,-6,z,X,-6,Z,0,glow)
 if i==4:
  for k in range(360):
   t=k*pi/180;x=round(81*cos(t));z=-90+round(65*sin(t))
   if z>-51 and abs(x)<43:continue
   box(x-2,-2,z-2,x+2,0,z+2,brick)
   put(x,0,z,rib)
   if k%12==0:
    box(x,-14,z,x,-3,z,'purpur_pillar');put(x,-15,z,glow)
   if k%24==0:
    disk(x,0,z,6,brick);garden(x,1,z)
  for s in (-1,1):
   for z in (-34,-72,-111):
    x=s*(72 if z!=-34 else 48)
    disk(x,0,z,9,brick)
    if z==-34:glasshouse(x,0,z,8,rib,'pink_stained_glass')
    garden(x,1,z)
  for j in range(6):
   a=j*pi/3;b=a+pi/3
   for r in (13,21):
    beam(44+round(r*cos(a)),-50,-136+round(r*sin(a)),44+round(r*cos(b)),-50,-136+round(r*sin(b)),0,glow)
   beam(44,-50,-136,44+round(21*cos(a)),-50,-136+round(21*sin(a)),0,rib)
 if i==5:
  for k in range(360):
   t=k*pi/180
   x=round(54*cos(t)+7*sin(t));y=56+round(49*sin(t));z=-92+round(10*cos(t))
   put(x,y,z,glow if k%9==0 else 'blue_ice')
  for s in (-1,1):
   for j in range(20):
    x=s*(30+j*3);z=-51+round(20*sin(j*.16));h=8+(j*13)%22
    for k in range(5):
     r=4-k;u=x+s*k
     box(u-r,-4+k*h//5,z-r,u+r,-4+(k+1)*h//5,z+r,'packed_ice' if s==1 else 'blue_ice')
     put(u,-4+(k+1)*h//5,z+r,glow if s==-1 else 'snow_block')
  for j in range(6):
   a=pi*j/3
   beam(0,-6,-28,round(15*cos(a)),-6,-28+round(15*sin(a)),0,glow)
   for s in (-1,1):beam(round(9*cos(a)),-6,-28+round(9*sin(a)),round(14*cos(a+s*.32)),-6,-28+round(14*sin(a+s*.32)),0,'snow_block')
 if i==6:
  # Cutaway on the west side. Stair flights alternate ends of the pressure galleries.
  box(-86,-61,-137,-27,0,-61,'dark_prismarine')
  for j in range(6):
   y=-10*(j+1)
   box(-82,y+1,-134,-31,y+9,-65,'air')
   box(-82,y,-134,-31,y,-65,brick)
   for z in range(-129,-66,6):
    bay(-79,y+1,z,6,True,True)
    bay(-48,y+1,z,6,True)
    box(-44,y,z,-33,y,z,glow if z%4==1 else 'amethyst_block')
   for x in (-72,-62,-52):
    box(x,y+1,-66,x,y+9,-66,'cyan_stained_glass')
    put(x,y+1,-66,glow)
   for k in range(11):
    z=-70-k if j%2==0 else -80+k
    x=-60+j*4
    box(x-1,y+10-k,z,x+1,y+10-k,z,brick)
    box(x-1,y+11-k,z,x+1,y+15-k,z,'air')
   for x in (-73,-54):
    disk(x,y+6,-104,3,'purple_stained_glass');disk(x,y+7,-104,2,glow)
    for u in (-2,0,2):box(x+u,y+2,-104,x+u,y+5,-104,'end_rod')
  box(-46,-59,-138,20,-54,-134,'air');box(-46,-60,-138,20,-60,-134,brick)
  for x in range(-45,20,5):put(x,-60,-136,glow)
  for x in (-68,-34):
   box(x-1,-60,-124,x+1,0,-122,'cyan_stained_glass')
   box(x,-60,-123,x,-1,-123,'water')
   put(x,0,-123,glow)
 if i==7:
  for s in (-1,1):
   for j in range(7):
    x=s*(15+6*j);z=-51-j*5
    for k in range(29):
     u=x+round(s*(k*.95+3*sin(k*.26)));v=z+k
     h=round((38+j*3)*(1-k/28)**2)
     r=2 if k<14 else 1
     box(u-r,h,v-r,u+r,h+2*r,v+r,'dark_oak_log[axis=z]')
     if k%3==0:
      put(u,h+2*r+1,v,'moss_carpet')
      box(u,h-1-k%6,v+r,u,h-1,v+r,'cave_vines_plant[berries=true]')
    for k in range(5):
     u=x+s*(6+3*k)
     beam(x,46,z,u,56+k*3,z+6*k,1,'dark_oak_log')
     beam(u,56+k*3,z+6*k,u+s*6,61+k*3,z+6*k-3,0,'dark_oak_log')
   for z in (-34,-22):
    garden(16*s,-6,z,3)
   for j in range(17):
    x=s*round(j*.55+2*sin(j*.34));z=-20-j
    put(x,-6,z,'verdant_froglight')
    if j%4==0:beam(x,-6,z,x+5*s,-6,z-4,0,'moss_block')
 # Keep the well, three approaches and central shrine clear after terrain work.
 for x,z in [(-32,-13),(33,-28),(47,-8)]:
  a,b=sorted((x,0))
  box(a,-6,z-1,b,-6,z+1,brick);box(a,-5,z-1,b,-2,z+1,'air')
  put(x,-5,z,'lectern' if x<0 else 'anvil' if z==-28 else 'barrel')
  for q in range(a+3,b,5):put(q,-6,z,glow)
 box(-40,-11,-48,-36,-5,-40,'air');box(-40,-12,-48,-36,-12,-40,brick)
 for j in range(7):
  box(-40,-6-j,-54+j,-36,-6-j,-54+j,brick)
  box(-40,-5-j,-54+j,-36,0,-54+j,'air')
 box(-38,-6,-54,-32,-6,-53,brick);box(-38,-5,-54,-32,-2,-53,'air')
 box(-34,-6,-53,-32,-6,-13,brick);box(-34,-5,-53,-32,-2,-14,'air')
 put(-38,-11,-43,glow)
 if i==2:put(-37,-12,-43,'packed_ice')
 for z in range(-12,6):
  y=z+6 if z<5 else 10
  box(-3,y,z,3,y,z,brick);box(-3,y+1,z,3,y+5,z,'air')
  box(-2,y,z,2,y,z,stair+'[facing=south]' if z<5 else brick)
 # Distinct fauna, with a protected habitat and patrol away from arrival.
 for j,(typ,name) in enumerate(fauna[i]):
  x,z=(16,-25) if j==0 else (-16,-34)
  box(x-1,-5,z-1,x+1,-2,z+1,'air')
  lines.append(f"""summon {typ} ~{x} ~-5 ~{z} {{Tags:["biota{i}_{j}"],PersistenceRequired:1b,CustomName:'{js(dict(text=name))}',CustomNameVisible:1b}}""")
 console95(i)


def skyline95(i):
 # Continuous parapet along a shallow ellipse. Buttresses meet the bridge piers.
 kit(i)
 for s in (-1,1):
  for j in range(12):
   x=s*(6+6*j);z=-3-round(32*(j/11)**2)
   base=-6 if j<9 else -5+2*(j-9)
   if j<8:
    bay(x,-21,z,10)
    box(x-3,-25,z-1,x+3,-22,z+1,rocks[i])
   box(x-3,base-3,z-3,x+3,base,z+3,brick)
   box(x-3,base+1,z+3,x+3,base+1,z+3,wall)
   box(x-3,base,z+4,x+3,base,z+4,slab+'[type=top]')
   for q in (-2,2):
    put(x+q,base+2,z+3,lan)
    box(x+q,base-3,z+4,x+q,base-1,z+4,rib)
   if j in (2,5,8,11):
    needle(x,base,z,13+j)
    if i in (0,1,3):put(x,base+15+j,z,'campfire')
   elif j in (9,10):
    bay(x,base+1,z,7)
   if i in (3,4,5,6):
    for k in range(5):
     r=4-k
     box(x-r,base-5-3*k,z-r,x+r,base-3-3*k,z+r,brick if k%2 else rocks[i])
    put(x,base-18,z,glow)
  for j in range(3):
   x=s*(6+j*6)
   bay(x,-5,-48,6,False,True)
   box(x-2,-6,-49,x+2,-6,-47,brick)
  if i==0:
   for z in (-75,-38):
    x=s*72
    for u in (-5,5):
     beam(x,15,z,x+u,33+(u+9)//2,z,0,rib)
     for v in (-5,5):
      box(x+u,0,z+v,x+u,16,z+v,brick)
      box(x+u,17,z+v,x+u,21,z+v,wall);put(x+u,22,z+v,glow)
    for k in range(3):bay(x-6+k*6,1,z+5,9,False,True)
  if i==1:
   for x in (31,64):
    x*=s
    for j in range(14):
     h=9+j//3
     put(x,h,-39-j,'waxed_cut_copper');put(x,h-1,-39-j,glow)
    box(x,0,-39,x,10,-39,rib)
    for y in range(0,11,2):put(x,y,-38,'waxed_copper_grate')
  if i==2:
   for j in range(44):
    x=(49+j)*s
    for k in range(10):
     z=-32-3*k
     h=round(4+k*4+5*sin(j*.31)+4*cos(k*.7+j*.42))
     box(x,h+1,z-2,x,76,z,'air')
     if h>9:box(x,h-3,z-2,x,h,z,['red_sandstone','orange_terracotta','terracotta'][k%3])
    for z in range(-30,-13):
     h=round((4+4*sin(j*.57)+3*cos(j*.23))*(1-(z+30)/19))
     box(x,-8,z,x,h,z,'red_sandstone')
     put(x,h+1,z,'red_sandstone_slab' if j%2 else 'red_sand')
  if i==3:
   x=41*s
   for v in range(-14,15):
    w=round(sqrt(196-v*v))
    box(x-w,24+v,-52,x+w,24+v,-49,'air')
   for r in (4,11,13):ring(x,24,-50,r,glow if r==11 else rib)
   for j in range(8):
    a=j*pi/4
    beam(x,24,-50,x+round(13*cos(a)),24+round(13*sin(a)),-50,0,'gold_block')
   for j in range(16):
    a=j*pi/8;u=x+round(14*cos(a));h=24+round(14*sin(a))
    box(u-1,h-1,-51,u+1,h+1,-50,rib)
   put(x,24,-49,glow)
  if i==4:
   for x,z in [(27,-9),(57,-23),(79,-46)]:
    x*=s
    for k in range(9):disk(x,-4-2*k,z,9-k,'purpur_block' if k%3 else brick,2)
    garden(x,-2,z,5)
  if i==5:
   for j in range(5):
    x=s*(13+j*11);z=-5-j*4
    for u in range(-3,4):
     h=6-abs(u)*2
     box(x+u,-12,z,x+u,h,z,'packed_ice');put(x+u,h+1,z,glow)
  if i==6:
   for j in range(4):
    x=s*(22+j*14);z=-11-j*4
    for k in range(4):disk(x,-1+k,z,5-k,pane if k%2 else 'purple_stained_glass')
    disk(x,-1,z,3,glow)
    for u in range(-3,4,2):box(x+u,-13+u,z,x+u,-2,z,'end_rod')
  if i==7:
   for j in range(5):
    x=s*(18+j*12);z=-7-j*5
    garden(x,-6,z)
    for k in range(12):
     u=x+s*k
     box(u,-9-k//3,z-k,u,-5+round(3*sin(k*.5)),z-k,'dark_oak_log')
 if i==1:plaque(9,1,-86,'vent','Van giải áp','waxed_copper_grate')
 if i==2:plaque(-36,-11,-43,'drill','Khoan lõi băng','piston[facing=down]')
 if i==3:
  for x,y,u,v in [(3,45,-3,39),(-3,39,3,39),(3,39,-3,33)]:beam(x,y,-49,u,v,-49,0,'ochre_froglight')
 if i==6:
  for u in (-4,0,4):
   box(u,34,-48,u,45+(u==0)*3,-48,'sea_lantern')
  box(-4,34,-48,4,34,-48,'sea_lantern')

  # A lit pressure shaft links the six western galleries visually.
  for j in range(6):
   y=-60+10*j
   for x in (-71,-54):
    for z in (-118,-90):
     for r in (3,6,8):ring(x,y,z,r,glow if r==6 else 'amethyst_block',False)
     for u in (-5,5):bay(x+u,y+1,z-6,5,False,True)
   for z in range(-131,-75,6):
    for x in (-77,-65,-53):
     box(x,y+8,z,x,y+9,z+2,'purple_stained_glass')
     put(x,y+7,z,'sea_lantern')
  disk(-65,-59,-108,4,'cyan_stained_glass',59)
  disk(-65,-59,-108,3,'water',59)
  for y in range(-60,0,5):ring(-65,y,-108,4,glow,False)
 # Preserve lower paths beneath the gardens, including full headroom at both desks.
 for x,z,b in [(-32,-13,'lectern'),(47,-8,'barrel'),(33,-28,'anvil')]:
  a,c=sorted((x,0))
  box(a,-6,z-1,c,-6,z+1,brick)
  box(a,-5,z-1,c,-2,z+1,'air')
  box(x-1,-5,z-1,x+1,-2,z+1,'air')
  put(x,-5,z,b)
  for k in range(a+2,c,4):put(k,-6,z,glow)

