def sphere(j,x,z):
 r=[5,6,5,8,6,6,6,6][j]
 cy=7+r
 mats=[
 'polished_andesite smooth_basalt tuff light_gray_concrete gray_concrete',
 'yellow_terracotta orange_terracotta honeycomb_block yellow_concrete ochre_froglight',
 'red_terracotta red_sandstone orange_terracotta brown_terracotta smooth_red_sandstone',
 'terracotta stripped_birch_log white_terracotta brown_terracotta yellow_terracotta',
 'sandstone smooth_sandstone yellow_terracotta calcite end_stone',
 'cyan_concrete light_blue_concrete packed_ice blue_ice snow_block',
 'blue_concrete lapis_block blue_terracotta light_blue_terracotta packed_ice',
 'blue_concrete lapis_block moss_block lime_terracotta snow_block'][j].split()
 for a in range(-r,r+1):
  for b in range(-r,r+1):
   for c in range(-r,r+1):
    d=a*a+b*b+c*c
    if d>(r+.32)**2 or d<(r-1.3)**2:continue
    n=sin(a*.74+c*.3)+cos(b*1.2-c*.48)+sin((a+b)*.56)
    k=min(4,max(0,int(2+n)))
    if j==0 and (a-1)**2+(b+2)**2<=3:k=1
    if j in [1,3,4,6]:k=int(b+sin(.5*a+.31*c)*.9+30)%5
    if j==3 and ((a-2)*.62)**2+(b+2)**2<=3:k=3;m='red_sandstone'
    elif j==7:m=mats[4 if abs(b)>=5 else 2+(a+b)%2 if n>.12 else (a+c)%2]
    elif j==2 and b>=r-1:m='calcite'
    elif j==5:m=mats[min(4,max(0,int(2+.3*a+.5*sin(c))))]
    else:m=mats[k]
    put(x+a,cy+b,z+c,m)
 if j==4:
  for rr in [8,9,11]:ring(x,cy,z,rr,'raw_gold_block' if rr==9 else 'smooth_sandstone',False,.28)
 if j==5:
  for k in range(120):
   t=k*pi/60;put(x+round(2*sin(t)),cy+round(8*sin(t)),z+round(8*cos(t)),'sea_lantern')
 for h,radius,m in [(1,6,W),(2,5,A),(3,4,W),(4,3,'chiseled_polished_blackstone'),(5,3,L)]:
  for q in range(-radius,radius+1):
   p=round(sqrt(radius**2-q*q));box(x-p,h,z+q,x+p,h,z+q,m)
 for h in [1,3,5]:ring(x,h,z,6-h//2,A,False)
 # Gate faces the orrery. Stairs are also a sightline to the badge.
 u,v=front[j]
 for n in range(3):
  px=x+u*(8-n);pz=z+v*(8-n)
  box(px-2*abs(v),1,pz-2*abs(u),px+2*abs(v),1+n,pz+2*abs(u),W)
  put(px,1+n,pz,A)
 plaque(x+u*5,4,z+v*5,'gate'+str(j),f'{j+1} • {names[j]}','gray_stained_glass')
 for a in [-1,1]:
  px=x+u*4+v*a*4;pz=z+v*4+u*a*4
  box(px,1,pz,px,4,pz,'polished_blackstone_bricks');put(px,5,pz,'soul_lantern')
pads=[(-16,-25),(16,-25),(30,-6),(26,17),(11,33),(-13,33),(-29,14),(-30,-7)]
front=[(0,1),(0,1),(-1,0),(-1,0),(0,-1),(0,-1),(1,0),(1,0)]
def hub():
 palette(0)
 box(-47,1,-48,47,25,47,'air')
 box(-47,-6,-48,47,0,47,W)
 for t in [8,9,19,28,29,39,44]:ring(0,0,0,t,A if t not in [8,28,44] else L,False)
 for i in range(16):
  for j in range(2,18 if i%2==0 else 12):
   put(round(j*cos(i*pi/8)),0,round(j*sin(i*pi/8)),L if j%3==0 else A)
 for j in range(8):sphere(j,*pads[j])
 for s in [-1,1]:
  for z in range(-39,45,20):tower(s*43,z,25 if z%3 else 37)
  for z in range(-39,41,10):
   box(s*43,1,z,s*43,17,z,'polished_blackstone')
   for k in range(10):
    h=12+min(k,10-k)
    box(s*43,h,z+k,s*43,h+1,z+k,A)
    if k%5==0:put(s*43,h+2,z+k,L)
  for z in [-41,-38]:
   for k in range(6):arch(s*(3+6*k),z,3,15+(5-k)*3)
  tower(s*10,-43,41);tower(s*25,-43,31)
  for a in range(15):
   x=s*(a+1)
   box(x,27-a,-43,x,46-a,-42,W)
   box(x,46-a,-42,x,46-a,-40,A)
   if a%3==0:box(x,30-a,-41,x,39-a,-41,G)
  box(s*6,1,-41,s*6,32,-39,W)
  box(s*6,3,-38,s*6,32,-38,L)
 arch(0,-38,6,13)
 for r,m in [(10,A),(9,W),(8,L),(6,A),(3,L),(2,L),(1,L)]:ring(0,31,-39,r,m)
 for j in range(12):
  for r in range(3,9):put(round(r*cos(j*pi/6)),31+round(r*sin(j*pi/6)),-38,A)
 for j in range(8):arch(0,-39-j,6,13)
 for z in range(-38,-16):
  box(-4,0,z,4,0,z,'polished_blackstone');put(0,0,z,L)
  if z%4==0:
   for s in [-1,1]:put(s*4,1,z,'lantern')
 marker(0,1,0,'hub')
 lines.append("""summon villager ~ ~1 ~-4 {NoAI:1b,Silent:1b,Invulnerable:1b,CustomName:'{"text":"Hộ Vệ Dẫn Đường"}',CustomNameVisible:1b}""")
 plaque(0,1,-2,'guide','Lời thề',None);plaque(-4,1,0,'train','Bàn tập','smithing_table');plaque(4,1,0,'archive','Hồi âm','lectern')
 put(5,1,4,'ender_chest');put(-5,1,4,'crafting_table')
 plaque(0,1,-37,'last','Cửa đại điện','chiseled_tuff')
 box(-2,-34,47,2,0,47,W);box(-2,-34,48,2,0,48,'ladder[facing=south]')
 for z in range(38,48):box(-3,1,z,3,7,z,'air')
 lines.append('setworldspawn ~ ~1 ~7 180')
def wings(i):
 for sign in [-1,1]:
  for z in [-105,-89,-73,-57]:
   x=sign*53
   box(x-4,-33,z-4,x+4,2,z+4,rocks[i])
   tower(x,z,24+(abs(z)//8+i)%4*5)
  for u in range(24,54):
   x=sign*u;h=12+round(abs(u-38)*.75)
   box(x,h,-64,x,h+2,-62,W);put(x,h+2,-61,A)
   if u%4==0:box(x,h-3,-62,x,h-1,-62,L)
  for u in [30,40,50]:
   arch(sign*u,-58,5,8)
   for h in range(8):box(sign*u,h+2,-57,sign*u,h+2,-57,G if h%3 else L)
  for j in range(5):
   x=sign*(9+j*4);h=26-3*j
   box(x-1,1,-68,x+1,h,-65,W)
   box(x,3,-64,x,h-2,-64,G)
   box(x,h,-65,x,h+6,-65,A);put(x,h+7,-65,L)
  for j in range(4):
   x=sign*(8+6*j);z=-51+8*j
   box(x-3,-20,z-3,x+3,0,z+3,rocks[i])
   tower(x,z,13+j*2)
 for x in range(-18,19,6):
  box(x,1,-109,x,21,-109,W)
  box(x,7,-108,x,17,-108,L)
 for y in [5,11,17]:ring(0,y+7,-108,5,A)
 for r in [3,4,5,6,7]:ring(0,0,-90,r,L if r%2 else W,False)
 for j in range(12):
  for r in range(7,16):put(round(r*cos(j*pi/6)),0,-90+round(r*sin(j*pi/6)),A)
 # Main approach: upper belvedere, down to ground, back up to the sanctuary.
 box(-9,-5,-40,9,17,15,'air')
 for z in range(-39,15):
  y=min(10,max(-6,z+6))
  if z<-12:y=-6
  box(-4,-10,z,4,y,z,W)
  for x in [-4,4]:
   put(x,y,z,A)
   if z%5==0:put(x,y+1,z,L)
  if z%3==0:put(0,y,z,L)
 for x in [-7,7]:
  box(x,-24,9,x,15,9,W);put(x,16,9,L)
 box(-3,-42,14,3,10,14,W);box(-3,-42,15,3,10,15,'ladder[facing=south]')
 box(-8,-8,-39,8,-6,-13,W)
 for z in [-13,-28]:
  for x in range(-8,9):put(x,-6,z,A)
 for z in [-21,-36]:
  for s in [-1,1]:
   box(s*6,-5,z,s*6,1,z,W)
   put(s*6,2,z,L)
  box(-6,2,z-2,6,2,z+2,W)
 for x in range(4,12):box(x,-8,-10,x,-6,-7,W)
 box(4,-5,-10,13,7,-7,'air')
 box(4,-5,-13,7,3,-8,'air')
 box(4,-8,-13,7,-6,-8,W)

