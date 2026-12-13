# Second skyline: the outer cathedral rises behind the playable nave.
def spire(x,z,h,r,bottom=-26):
 stone='polished_blackstone_bricks'
 for w in range(r,1,-1):
  t=h+2*(r-w)
  box(x-w,bottom if w==r else t-2,z-w,x+w,t,z+w,W)
 for w in range(r+1,0,-1):
  t=h+(r+1-w)*5
  box(x-w,t,z-w,x+w,t+4,z+w,stone)
  for axis in (-1,1):
   box(x+axis*w,t,z,x+axis*w,t+4,z,A)
   box(x,t,z+axis*w,x,t+4,z+axis*w,A)
  if w in (r+1,2):box(x-w,t,z-w,x+w,t,z+w,A)
 box(x,t+5,z,x,t+9,z,L);put(x,t+10,z,'lightning_rod')
 for t in [3,h//3,2*h//3,h-11,h-2,h]:
  box(x-r-1,t,z-r-1,x+r+1,t+1,z+r+1,stone if t!=h else A)
  box(x-r,t+1,z-r,x+r,t+1,z+r,W)
 for s in (-1,1):
  for q in (-1,1):
   box(x+s*r,0,z+q*r,x+s*r,h+4,z+q*r,'polished_blackstone')
   box(x+s*r,h+5,z+q*r,x+s*r,h+9,z+q*r,A)
   put(x+s*r,h+10,z+q*r,L)
  for u in range(1,r-1,2):
   px=x+s*u
   box(px,7,z+r,px,h-4,z+r,G)
   for t in range(7,h-5,5):put(px,t,z+r,L)
   box(px,h-10,z+r,px,h-4,z+r,L)
   box(px,h-10,z+r+1,px,h-4,z+r+1,G)
 for u in (-r+1,r-1):
  box(x+u,9,z+r+1,x+u,h-5,z+r+1,'polished_blackstone_wall')
 for j in range(6):
  box(x-2,h-16-j,z+r+2,x+2,h-16-j,z+r+2,'red_nether_bricks')
  put(x,h-16-j,z+r+3,A)
 box(x-2,h-18,z+r+3,x+2,h-18,z+r+3,A)
def beam(x,y,z,X,Y,Z,r,b):
 n=max(abs(x-X),abs(y-Y),abs(z-Z),1)
 for step in range(0,n+1,max(r,1)):
  u,v,w=[round(a+(b-a)*step/n) for a,b in [(x,X),(y,Y),(z,Z)]]
  box(u-r,v-r,w-r,u+r,v+r,w+r,b)
def rose(x,y,z,r):
 for j in range(-r,r+1):
  a=round(sqrt(r*r-j*j))
  box(x-a,y+j,z-1,x+a,y+j,z-1,L)
  box(x-a,y+j,z,x+a,y+j,z,G)
 for a in [r,r-1,r-3,r//2,3]:ring(x,y,z+1,a,A if a!=r-1 else W)
 for j in range(12):
  t=pi*j/6
  beam(x,y,z+2,x+round(r*cos(t)),y+round(r*sin(t)),z+2,0,A)
  put(x+round(r*.68*cos(t)),y+round(r*.68*sin(t)),z+2,L)
def grand(i):
 global W,A,L,G
 for s in [-1,1]:
  # Pierced curtain wall with a second walkable gallery.
  x=s*68
  box(x-4,-38,-150,x+4,2,-19,W)
  box(x-4,17,-148,x+4,18,-19,A)
  box(x-4,19,-148,x+4,19,-19,W)
  for z in range(-140,-18,12):
   box(x-3,2,z-2,x+3,26,z+2,W)
   box(x-3,4,z-1,x+3,14,z+1,L)
   box(x-4,2,z,x+4,29,z,W)
   put(x,30,z,L)
   for q in range(12):
    a=12+min(q,12-q)
    box(x-3,a,z+q,x+3,a+1,z+q,W)
    put(x-s*4,a,z+q,A)
    put(x-s*4,20,z+q,'polished_blackstone_wall')
  for z in [-135,-100,-65,-28]:
   spire(x,z,[47,35,43,56,37,55,36,39,52][i]+(abs(z)%13),5)
  for u in range(4):
   x=s*(15+14*u)
   h=[74,63,48,82,51,66,54,45,93][i]-u*9
   spire(x,-120,h,6)
   beam(x,h,-120,x+s*14,h-23,-119,2,W)
   beam(x,h+2,-117,x+s*14,h-21,-116,0,A)
  for z in range(-103,-60,8):
   x=s*24
   beam(x,29,z,s*37,12,z,1,W)
   beam(x,31,z,s*37,14,z,0,A)
   box(s*37,1,z,s*37,13,z,'polished_blackstone')
   put(s*37,15,z,L)
  # Two storeys of clerestory lights and deep reveals
  for w in range(6,24,4):
   x=s*w
   box(x-1,4,-70,x+1,24,-68,W)
   box(x,6,-67,x,21,-67,L)
   box(x,6,-66,x,21,-66,G)
   for h in [4,14,22]:box(x-1,h,-66,x+1,h,-66,A)
   put(x,23,-66,'lantern')
  for w in [6,16,26]:
   x=s*w
   box(x-1,0,-65,x+1,2,-63,'polished_blackstone_bricks')
   box(x,3,-64,x,8,-64,'polished_basalt')
   put(x,9,-64,'soul_campfire')
  for z in range(-100,-73,7):
   arch(s*17,z,3,10)
   box(s*14,14,z,s*14,22,z,'chain')
   put(s*14,13,z,'lantern[hanging=true]')
  box(s*18,11,-103,s*18,11,-70,A)
  # Side route to the rampart with loot inside a roofed lookout
  a,b=sorted((s*38,s*68))
  box(a,-8,-43,b,-6,-39,W);box(a,-5,-43,b,12,-39,'air')
  for t in range(26):
   x=s*(40+t)
   box(x,-6,-43,x,t-6,-39,W)
   put(x,t-6,-41,A)
  box(s*66-1,19,-43,s*66+1,19,-39,W)
  box(s*67-1,20,-43,s*67+1,24,-39,'air')
  put(s*67,20,-41,'barrel')
  lines.append(f'data merge block ~{s*67} ~20 ~-41 {{Items:[{{Slot:0b,id:"minecraft:golden_apple",count:{i+1}}},{{Slot:1b,id:"minecraft:diamond",count:2}}]}}')
  for z in range(-35,-10,5):
   put(s*4,-5,z,'polished_blackstone_wall')
   put(s*4,-4,z,'lantern')
 # Theme-specific skyline and foreground canopies
 if i==0 or i==8:
  for r in [43,44,46,48]:ring(0,62,-113,r,L if r==44 else A)
  for n in range(24):
   t=n*pi/12
   for r in range(42,54):
    x,y=round(r*cos(t)),62+round(r*sin(t))
    box(x-1,y,-112,x+1,y,-111,A);put(x,y,-110,L)
  if i==8:rose(0,78,-108,28)
  for s in [-1,1]:
   for z in [-60,-27]:
    x=s*60
    box(x-2,-25,z-2,x+2,39,z+2,W)
    for a in range(-8,9):
     for b in range(-5,6):
      put(x+a,41+b//2,z+b,A if a%4==0 or b in [-5,0,5] else 'tinted_glass')
 elif i==1:
  for h,r in [(60,40),(61,40),(66,39)]:ring(0,h,-94,r,L if h==61 else A,False)
  for s in [-1,1]:
   for x in [15,31,47]:
    box(x*s-3,-28,-52,x*s+3,4,-46,W)
    dome(x*s,-49,10)
    for h in range(8,36,6):
     a,b=sorted((x*s,59*s));box(a,h,-56,b,h+1,-55,'waxed_copper_block')
    box(x*s,16,-51,x*s,42,-51,'waxed_cut_copper');put(x*s,43,-51,'campfire')
 elif i==2:
  for j in range(17):
   w=53-3*j
   box(-w,j*4+5,-146,w,j*4+8,-130,'red_sandstone')
   box(-w,j*4+8,-129,w,j*4+8,-129,A)
  for s in [-1,1]:
   for j in range(8):beam(s*(39-j),j*3+8,-45,s*(38-j),j*3+10,-45,1,'bone_block')
 elif i==3:
  for j in range(4):
   for s in [-1,1]:
    x=s*(23+12*j);z=-68-j*12
    for t in range(36):
     h=67-int(11*sin(t*pi/35))-j*5
     put(x+s*t,h,z,'polished_blackstone')
     if t%4==0:put(x+s*t,h-1,z,L)
  for s in [-1,1]:
   beam(0,100,-106,s*11,75,-105,2,L);beam(s*11,75,-105,0,72,-105,2,L);beam(0,72,-105,s*20,45,-105,2,L)
 elif i==4:
  for r in [54,55,60,63,64]:ring(0,64,-96,r,L if r%2 else A,False,.5)
  for x in [-48,48]:
   for t in range(14):box(x-8+t//2,3*t,-55,x+8-t//2,3*t+2,-40,'smooth_sandstone' if t%3 else A)
 elif i==5:
  for n in range(45):
   a=round(83*cos(n*2*pi/45));b=-86+round(70*sin(n*2*pi/45))
   if b>-53 and abs(a)<52:continue
   h=30+n*31%56
   for t in range(9):
    r=8-t
    box(a-r,t*h//9,b-r,a+r,(t+1)*h//9,b+r,'packed_ice' if t%2 else 'blue_ice')
 elif i==6:
  for sign in [-1,1]:
   for n in range(180):
    r=29-n/7;t=n*pi/65
    x=sign*(51+round(r*cos(t)));y=37+round(r*sin(t));z=-80+n//4
    box(x-2,y-2,z-2,x+2,y+2,z+2,'dark_prismarine')
    if n%4==0:put(x,y,z+3,L)
  for r in [23,26,28]:ring(0,63,-103,r,'amethyst_block')
 elif i==7:
  for j in range(14):
   t=j*pi/7
   x,z=round(59*cos(t)),-104+round(39*sin(t));h=62+j%4*6
   beam(0,43,-104,x,h,z,3,'dark_oak_log')
   beam(x,h,z,x+10,h+15,z-3,2,'dark_oak_log')
   for u in [-7,0,7]:
    box(x+u-5,h+2,z-7,x+u+5,h+11,z+7,'dark_oak_leaves[persistent=true]')
    box(x+u,h-14,z+7,x+u,h+2,z+7,'vine[north=true]')
  box(-7,36,-111,7,63,-98,'dark_oak_log')
 rose(0,20,-63,7)
 # Make entrance unmistakable at walking height
 for s in [-1,1]:
  box(5*s,1,-62,5*s,11,-62,L)
  box(6*s,1,-62,6*s,13,-62,'chiseled_polished_blackstone')
  for j in range(6):put(s*(5-j),11+j,-62,L)
 for j in range(-4,5):
  for z in range(-69,-53):
   if abs(j)==4 or (j==0 and z%3==0):put(j,0,z,L if j==0 else A)
def cloister():
 palette(0)
 for sign in [-1,1]:
  for x,z,h in [(53,-51,58),(55,-25,34),(55,8,41),(54,39,33),(34,-60,68),(16,-62,79)]:
   spire(sign*x,z,h,5)
  for x in range(3,54,7):
   arch(sign*x,-52,4,31-x//3)
  for z in range(-39,39,9):
   x=sign*45
   box(x,13,z,x,22,z,W);put(x,23,z,L)
   for v in range(9):
    h=19+min(v,9-v)
    box(x-1,h,z+v,x+1,h+1,z+v,'waxed_oxidized_cut_copper')
   box(x-1,9,z,x+1,9,z+8,A)
  for z in [-30,0,28]:
   x=sign*48
   box(x-9,-24,z-9,x+9,0,z+9,W)
   dome(x,z,9)
  for x in [10,18,36]:
   box(x*sign,1,-38,x*sign,17,-38,'polished_basalt')
   box(x*sign,7,-37,x*sign,17,-37,'purple_concrete')
   put(x*sign,18,-37,'lantern')
 for r in [25,26,28]:ring(0,63,-57,r,L if r==25 else A)
 rose(0,31,-36,10)
 box(-9,0,-66,9,0,-39,W)
 for s in [-1,1]:
  box(8*s,1,-66,8*s,20,-44,W)
  for z in [-63,-56,-49]:
   box(s*7,4,z,s*7,15,z,L)
 box(-8,1,-66,8,28,-65,W)
 rose(0,13,-64,7)
 for n in range(8):
  x,z=pads[n];u,v=front[n]
  for sign in [-1,1]:
   px=x+u*5+sign*4*v;pz=z+v*5+sign*4*u
   box(px,1,pz,px,5,pz,'chiseled_polished_blackstone')
   put(px,6,pz,'lantern')

