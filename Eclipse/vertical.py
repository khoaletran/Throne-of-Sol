# Executed in forge.py's geometry context. The two levels do not intersect the old builds.
import random
realms=names+['Tu viện']
realm_dims=dims+[ow]
upper=['Đài quan trắc nhật thực','Vườn mây lưu huỳnh','Bến tàu gió đỏ','Thành thu lôi','Quần đảo vườn tím','Thiên cầu cực quang','Hải đăng cuồng phong','Tán rừng trên mây','Vương miện ban trưa','Thư viện thiên văn']
lower=['Mỏ tinh thạch tro','Bơm nhiệt dưới vòm','Sông băng hóa thạch','Buồng cộng hưởng sấm','Địa cung lục giác','Động cực đêm','Thành phố dưới áp suất','Mạch nước rễ cổ','Hầm tro nhật miện','Hầm lưu trữ tám cõi']
def location(i):
 return (1600 if i==7 else 0,24 if i==9 else 62)
def anch(i):
 return ('landing' if globals().get('temples') else 'hub') if i==9 else 'sunhub' if i==8 else 'port'+str(i)

def landmark(i,sky):
 # The rear of each sanctuary can be seen across the whole district.
 for s in (-1,1):
  if sky:
   # Outlying terraces are linked by a stepped, curving walk.
   for x1,z1,x2,z2,y1,y2 in [(32,2,33,17,5,0),(33,17,24,23,0,0),(24,23,15,17,0,0),(32,2,38,-17,5,0),(38,-17,50,-21,0,0),(38,-17,26,-21,0,0),(26,-21,12,-22,0,6)]:
    n=max(abs(x2-x1),abs(z2-z1))
    for j in range(n+1):
     x=s*round(x1+(x2-x1)*j/n);z=round(z1+(z2-z1)*j/n)
     # Stay on the inner rim of the small islands, outside tower footprints.
     y=max(0,min(5,n-j-1)) if y1==5 else round(y1+(y2-y1)*j/n)
     box(x-1,y-1,z-1,x+1,y,z+1,brick)
     box(x-1,y+1,z-1,x+1,y+3,z+1,'air')
     if j%4==0:put(x,y,z,glow)
   if i in (0,2,3):
    for k in range(31):
     x=s*(12+k);h=32-round(11*sin(pi*k/30)+k*.42)
     put(x,h,-24,'chain' if k%3 else glow)
     if k%5==0:box(x,h-4,-24,x,h-1,-24,'chain')
   if i==2:
    for j in range(3):
     x=s*(22+11*j);z=17-j*7
     for k in range(-7,8):
      r=round(4*sqrt(1-(k/7)**2))
      disk(x,27+k,z,r,'red_terracotta' if k%5 else 'smooth_sandstone')
     for q in (-2,2):box(x+q,15,z,x+q,21,z,'chain')
     disk(x,14,z,2,'spruce_planks')
   if i==6:
    for k in range(36):
     t=k*.14;r=15-k*.28
     x=s*round(32+r*cos(t));y=24+round(r*sin(t))
     box(x-1,y-1,-35,x+1,y+1,-34,'dark_prismarine')
     put(x,y,-33,glow)
   if i==7:
    for j in range(5):
     x=s*(16+j*7)
     beam(s*11,18,-26,x,29-j,-32,1,'dark_oak_log')
     for k in range(4):disk(x,27-j+k,-32,7-k,'oak_leaves[persistent=true]')
   if i==9:
    for z in (-31,-21):box(s*7,7,z-2,s*7,11,z+2,'bookshelf')
  else:
   # Each wing has a different profile above the basin and below the roof.
   for j in range(4):
    x=s*(15+8*j);z=13+j%2*3
    if i in (0,5):
     for k in range(14):
      r=(14-k)//4
      u=x+s*k//3
      box(u-r,k-5,z-r,u+r,k-5,z+r,('amethyst_block' if i==0 else 'blue_ice') if k%4 else glow)
      put(u,k-5,z+r+1,pane)
    if i in (1,8):
     disk(x,-6,z,4,'blackstone',4)
     disk(x,-2,z,4,'magma_block')
     disk(x,-2,z,3,'lava')
     box(x,-1,z,x,20,z,'orange_stained_glass')
     for y in range(0,19,4):ring(x,y,z,2,rib,False)
    if i==3:
     for r in (4,5):ring(x,8,z,r,glow if r==4 else 'waxed_copper_block')
     for k in range(6):
      a=k*pi/3
      beam(x,8,z,x+round(4*cos(a)),8+round(4*sin(a)),z,0,'waxed_cut_copper')
     box(x,14,z,x,23,z,'chain')
    if i==4:
     for r in (3,5):
      for k in range(6):
       a=k*pi/3;b=a+pi/3
       beam(x+round(r*cos(a)),8+round(r*sin(a)),z,x+round(r*cos(b)),8+round(r*sin(b)),z,0,glow if r==3 else rib)
     box(x,14,z,x,24,z,'purpur_pillar')
    if i==6:
     disk(x,10,z,4,'purple_stained_glass');disk(x,11,z,3,glow);disk(x,12,z,2,pane)
     for u in (-2,0,2):box(x+u,3+u,z,x+u,9,z,'end_rod')
    if i in (7,9):
     disk(x,-6,z,4,brick,6)
     if i==7:garden(x,0,z,3)
     else:
      for k in (-2,2):box(x+k,0,z-2,x+k,7,z+2,'bookshelf')
      box(x-2,8,z-2,x+2,8,z+2,slab)
      put(x,7,z,glow)
   if i==2:
    for k in range(30):
     u=s*(12+k);v=14+round(5*sin(k*.22))
     box(u,-5,v-2,u,-4,v+2,'blue_ice')
     put(u,-4,v,glow if k%5==0 else 'packed_ice')
def dais(x,y,z,r,sky):
 if sky:
  for j in range(0,r+3,2):
   w=max(1,round((r-1)*(1-j/(r+3))**.63))
   disk(x,-j-3,z,w,bed if j%6 else brick,2)
  for j in range(10):
   t=pi*j/5;u=x+round((r-2)*cos(t));v=z+round((r-2)*sin(t))
   box(u,-10-j%4,v,u,-2,v,wall);put(u,-11-j%4,v,glow)
 disk(x,-1,z,r,brick,y+2)
 for d in [r-1,r-3,max(2,r//2)]:
  ring(x,y,z,d,glow if d==r-3 else rib,False)
 for j in range(12):
  t=j*pi/6
  if j%3==0:continue
  u=x+round((r-1)*cos(t));v=z+round((r-1)*sin(t))
  put(u,y+1,v,wall);put(u,y+2,v,lan)

def span(x,z,X,Z,h):
 # Parabolic trusses and a balustrade, with a continuous three-wide walking deck.
 dx=0 if x==X else (1 if X>x else -1)
 dz=0 if z==Z else (1 if Z>z else -1)
 n=max(abs(X-x),abs(Z-z))
 for k in range(n+1):
  a=x+k*dx;b=z+k*dz
  y=max(0,h-(n-k-6)) if k<n-6 else h
  y=min(h,y)
  box(a-abs(dz)*2,y-1,b-abs(dx)*2,a+abs(dz)*2,y,b+abs(dx)*2,brick)
  box(a-abs(dz),y+1,b-abs(dx),a+abs(dz),y+4,b+abs(dx),'air')
  if y>0 and k<=n-6:
   face='east' if dx==1 else 'west' if dx==-1 else 'north'
   box(a-abs(dz),y,b-abs(dx),a+abs(dz),y,b+abs(dx),stair+'[facing='+face+']')
  else:put(a,y,b,glow if k%5==0 else rib)
  if k<5 or k>=n-6:continue
  for s in (-1,1):
   u=a+s*2*dz;v=b+s*2*dx
   put(u,y+1,v,wall)
   if k%5==0:put(u,y+2,v,lan)
   h2=round(6*(1-sin(pi*k/n)))
   box(u,-2-h2,v,u,y-1,v,brick)
   put(u,-3-h2,v,rib)

def crown(i,x,y,z,r):
 if i in (1,4,8,9):
  for k in range(r+1):
   q=round(sqrt(r*r-k*k))
   ring(x,y+k,z,q,pane if k%4 else rib,False)
   if k>r//2:
    for d in range(q+1,round(sqrt(r*r-(k-1)**2))+1):ring(x,y+k,z,d,pane,False)
  for j in range(12):
   a=j*pi/6
   for k in range(21):
    t=k*pi/40;u=round(r*cos(t))
    put(x+round(u*cos(a)),y+round(r*sin(t)),z+round(u*sin(a)),rib if j%3 else glow)
  put(x,y+r+1,z,glow)
 elif i==7:
  for j in range(9):
   a=j*2.4;u=x+round(r*cos(a));v=z+round(r*sin(a))
   beam(x,y,z,u,y+5+j%4,v,1,'dark_oak_log')
   for k in range(4):disk(u,y+5+j%4+k,v,6-k,'flowering_azalea_leaves[persistent=true]' if j%2 else 'oak_leaves[persistent=true]')
   box(u,y-2,v,u,y+4,v,'cave_vines_plant[berries=true]')
 else:
  for j in range(-r,r+1):
   h=y+r-abs(j)
   box(x+j,h-1,z-r,x+j,h,z+r,brick if j%3 else pane)
   box(x+j,h+1,z-r,x+j,h+1,z+r,slab if j else rib)
   box(x+j,y,z+r,x+j,h,z+r,pane if j%3 else brick)
   put(x+j,h,z+r+1,glow if j%2 else rib)
  if i in (0,5,6):ring(x,y+r,z,r+4,rib if i==0 else glow)
  if i==3:
   for k in (-6,0,6):
    box(x+k,y+r-4,z,x+k,y+r+8-abs(k),z,'waxed_cut_copper')
    put(x+k,y+r+9-abs(k),z,'lightning_rod')

def upper_city(i):
 # Arrival island, transit rotunda, two observation wings and the high court.
 for x,y,z,r in [(0,0,31,10),(0,0,2,13),(-37,5,2,12),(37,5,2,12),(0,6,-26,16)]:
  dais(x,y,z,r,True)
 for s in (-1,1):
  for j in range(3):
   x=s*(26+j*12);z=-25+j%2*4
   dais(x,0,z,6,True)
   if i in (4,7):garden(x,0,z)
   else:needle(x,0,z,15+j*6+(i%3)*3)
  for z in (-32,-26,-20):bay(s*9,7,z,9,True,z!=-26)
  for u in (3,9):
   bay(s*u,7,-17,10,False,u==9)
   bay(s*u,7,-35,11,False,True)
  needle(s*11,6,-25,27+i%4*3)
  needle(s*9,6,-17,19)
  for j in range(4):
   x=s*(35+5*(j%2));z=-4+j//2*12
   box(x,6,z,x,13,z,brick);put(x,12,z+1,glow)
  crown(i,s*37,14,2,7)
  for z in (26,35):needle(6*s,0,z,13)
  for k in range(3):
   x=s*(15+9*k);z=21+k%2*6
   dais(x,0,z,5,True)
   if i in (1,4,7):garden(x,0,z,3)
   else:needle(x,0,z,10+k*4)
  if i in (1,3):
   for r in (6,8):ring(s*37,14,-5,r,'waxed_cut_copper')
   for j in range(8):
    a=j*pi/4;beam(s*37,14,-5,s*37+round(8*cos(a)),14+round(8*sin(a)),-5,0,glow)
  if i==2:
   for x in (28,43):
    box(s*x,6,5,s*x,14,5,'dark_oak_fence')
    put(s*x,15,5,'orange_banner')
  if i in (5,6):
   for k in range(5):
    x=s*(30+k*4)
    beam(x,0,-22,x+s*5,13+3*k,-23,1,'blue_ice' if i==5 else 'dark_prismarine')
    put(x+s*5,14+3*k,-23,glow)
 crown(i,0,19,-26,10)
 for j in range(12):
  a=j*pi/6
  if j%3==0:continue
  x=round(11*cos(a));z=2+round(11*sin(a))
  box(x,1,z,x,8,z,brick);put(x,9,z,glow);put(x,10,z,wall)
 for r in (10,11,12):ring(0,8,2,r,rib if r!=11 else glow,False)
 if i in (4,9):
  for r in (28,30,34):ring(0,23,-12,r,'gold_block' if r!=30 else glow,False,.34)
 if i==0:
  for k in range(16):
   a=k*pi/8;beam(round(15*cos(a)),29+round(15*sin(a)),-26,round(19*cos(a)),29+round(19*sin(a)),-26,0,glow)
 if i==8:
  for r in (14,17,19):ring(0,29,-25,r,'gold_block')
 for s in (-1,1):span(0,2,37*s,2,5)
 span(0,31,0,2,0);span(0,2,0,-26,6)

def undercity(i):
 # Fully enclosed geode, with a sunken basin, tall galleries and an upper crossing.
 rng=random.Random(706+i)
 box(-55,-10,-45,55,28,45,bed)
 for z in range(-43,44):
  w=min(52,round(33+19*math.sqrt(1-(z/44)**2)+2*sin(z*.42+i)))
  h=21+round(3*cos(z*.23+i))
  box(-w,-6,z,w,h,z,'air')
  box(-w,-6,z,w,-6,z,basin)
  for s in (-1,1):
   for k in range(5):
    a,b=sorted((w*s,(w-2*k-2)*s))
    box(a,h-8+2*k,z,b,h,z,bed if k%2 else brick)
    box(a,-5,z,b,-4-k//2,z,bed)
 for j in range(95):
  x=rng.randint(-44,44);z=rng.randint(-39,39);h=rng.randint(3,10)
  for k in range(h):
   r=(h-k)//4
   box(x-r,23-k,z-r,x+r,23-k,z+r,bed if k<h-2 else pane)
  put(x,23-h,z,glow)
 for x,y,z,r in [(0,0,31,10),(0,0,2,13),(-37,5,2,11),(37,5,2,11),(0,6,-26,14)]:
  disk(x,-7,z,r-1,bed,7);dais(x,y,z,r,False)
 for s in (-1,1):
  for k in range(6):
   x=s*(15+k*6)
   box(x-3,-7,-33,x+3,0,-18,brick)
   bay(x,1,-19,9)
   bay(x,1,-30,9,False,True)
   box(x-3,13,-32,x+3,13,-18,slab+'[type=top]')
   if k%2:box(x,1,-29,x,11,-29,glow)
  for z in range(-16,30,6):
   x=41*s
   bay(x,1,z,11,True,True)
   box(x-4,-7,z-3,x+4,0,z+2,brick)
  for j in range(10):
   x=s*(14+j*3);z=25+round(4*sin(j*.9));h=4+j%6
   disk(x,-7,z,4,bed,6)
   if i in (1,3,8):
    box(x,-1,z,x,h,z,'waxed_cut_copper')
    box(x,h,z,x,h,z+4,'waxed_copper_grate');put(x,h,z+5,glow)
   elif i in (7,9):
    if j%3==0:garden(x,-2,z,3)
    beam(x,18,z,x-s*4,0,z-6,1,'dark_oak_log')
   else:
    for k in range(h):
     r=(h-k)//3;u=x+s*k//3
     box(u-r,k-2,z-r,u+r,k-2,z+r,pane if k%3 else glow)
  for z in (-32,-20):
   x=8*s
   box(x,7,z,x,16,z,brick);box(x,8,z+1,x,14,z+1,glow)
  for z in (21,27,33):bay(s*6,1,z,8,True)
  for j in range(3):
   x=(4+4*j)*s
   box(x,7,-34,x,15-j,-34,brick);put(x,16-j,-34,glow)
  if i==6:
   for x in (19,32):
    disk(x*s,-5,-9,4,'cyan_stained_glass',25)
    disk(x*s,-5,-9,3,'water',24)
    for y in range(-4,19,4):ring(x*s,y,-9,4,glow,False)
  if i==2:
   for k in range(8):
    x=s*(15+4*k);z=-12+round(2*sin(k))
    beam(x,-6,z,x,3,z,1,'bone_block')
    beam(x,3,z,x-s*3,7,z+3,0,'bone_block')
  if i==9:
   for z in (-27,-23):
    box(17*s-1,1,z,17*s+1,6,z,'bookshelf')
 for r in (5,7,8):ring(0,12,-33,r,rib if r!=7 else glow)
 for j in range(8):
  t=j*pi/4
  beam(0,12,-32,round(6*cos(t)),12+round(6*sin(t)),-32,0,pane)
 # Two rear galleries link to the high court via paired staircases.
 for s in (-1,1):
  for k in range(7):
   u=s*(11+k)
   box(u,0,-26,u,6-k,-24,brick)
   box(u,7-k,-26,u,10-k,-24,'air')
  span(0,2,37*s,2,5)
 span(0,31,0,2,0);span(0,2,0,-26,6)

def vertical_build(i,sky):
 global lines,bed,basin
 style=i if i<9 else 8
 palette(style);kit(style)
 bed=['smooth_basalt','blackstone','red_sandstone','basalt','end_stone','packed_ice','dark_prismarine','mossy_cobblestone','blackstone','deepslate_tiles'][i]
 basin=['magma_block','magma_block','blue_ice','amethyst_block','purple_stained_glass','blue_ice','water','water','magma_block','polished_blackstone'][i]
 lines=[]
 if sky:upper_city(i)
 else:undercity(i)
 landmark(i,sky)
 key=('sky' if sky else 'deep')+str(i)
 label=(upper if sky else lower)[i]
 X,Z=location(i);Y=232 if sky else -38
 dim=realm_dims[i]
 # Station furniture and route markers. Each plinth has air to either side.
 for x,y,z in [(0,0,32),(-37,5,2),(37,5,2),(0,6,-26)]:
  box(x-2,y+1,z-2,x+2,y+4,z+2,'air')
  box(x-2,y,z-2,x+2,y,z+2,brick)
  ring(x,y,z,2,glow,False)
 plaque(0,1,34,'home'+key,'Về đài đến','lodestone')
 for s,tag,name in [(-1,'w','Tây'),(1,'e','Đông')]:
  plaque(s*37,6,2,tag+key,name+' • '+('Thu ánh sao' if sky else 'Mở mạch địa tầng'),'amethyst_block' if sky else 'emerald_block')
  for z in (-1,5):
   put(s*37,6,z,wall);put(s*37,7,z,lan)
  typ=(['phantom','blaze','husk','breeze','shulker','stray','bogged','spider','magma_cube','silverfish'] if sky else ['silverfish','magma_cube','husk','breeze','endermite','stray','bogged','cave_spider','blaze','zombie'])[i]
  if s==1:lines.append(f'summon {typ} ~40 ~6 ~4 {{PersistenceRequired:1b,Tags:["guard{key}"]}}')
 plaque(0,7,-26,'core'+key,label+' • Kết tinh','beacon')
 lines.append(f"""summon text_display ~ ~3 ~2 {{alignment:"center",billboard:"center",text:'{js(dict(text="← Tây     ↑ Lõi     Đông →",color="aqua"))}'}}""")
 # Stage generation in the target dimension. A persistent score resumes a stopped job.
 parts=[lines[n:n+420] for n in range(0,len(lines),420)]
 area=f'{X-56} {Z-46} {X+55} {Z+46}'
 check=' '.join(f'if loaded {a*16} {Y} {b*16}' for a in range((X-56)//16,(X+55)//16+1) for b in range((Z-46)//16,(Z+46)//16+1))
 target=f'in {dim} positioned {X} {Y} {Z}'
 fn('rise/go'+key,f'tp @s {X+.5} {Y+1} {Z+31.5} 180 0\nscoreboard players set @s heat 0\ntitle @s title '+js(dict(text=label,color='gold'))+'\n'+tell('Chạm hai bệ ở cánh tây và đông, rồi lên cầu thang bắc để nhận thưởng. Bệ về ở sau lưng.'))
 fn('rise/begin'+key,f'forceload add {area}\nscoreboard players set #{key} lift 1\n'+tell('Đang mở '+label+'. Hãy chờ cạnh bệ.'))
 go=run(f'if score #{key} lift matches -1',f'function sol:rise/go{key}')
 go+=run(f'unless score #{key} lift matches -1 unless score #{key} lift matches 1.. unless score #busy{i} lift matches 1',f'function sol:rise/ask{key}')
 fn('rise/ask'+key,f'scoreboard players set #busy{i} lift 1\nfunction sol:rise/begin{key}')
 hit('to'+key,run('if dimension '+dim,'function sol:rise/open'+key))
 fn('rise/open'+key,go)
 for j,part in enumerate(parts,1):
  if j<len(parts):end=f'scoreboard players set #{key} lift {j+1}'
  else:
   # Restore the normal retained chunks after releasing the build tickets.
   end=f'scoreboard players set #{key} lift -1\nscoreboard players set #busy{i} lift 0\nforceload remove {area}\nforceload add {X} 0\n'
   if i!=9:end+=f'forceload add {X} 66\n'
   end+=f'execute at @e[type=marker,tag={anch(i)},limit=1] as @a[distance=..14] run function sol:rise/go{key}'
  fn(f'rise/{key}/{j}','\n'.join(part)+'\n'+end)
 fn('rise/build'+key,''.join(run(f'if score #{key} lift matches {j}',f'function sol:rise/{key}/{j}') for j in range(len(parts),0,-1)))
 hit('home'+key,run(f'in {dim} at @e[type=marker,tag={anch(i)},limit=1]',f'tp @s ~ ~ ~{7 if i>=8 else 0} 180 0')+'scoreboard players set @s heat 0')
 quest(key,realms[i]+' • '+label,'Từ đài đến chạm bệ '+('trái lên trời' if sky else 'phải xuống lòng đất')+'. Theo cầu đến hai cánh rồi đến lõi phía bắc.',[('golden_carrot' if sky else 'amethyst_shard',5)],True)
 dep='pledge' if i==9 else 'q80' if i==8 else 'q'+str(i*10+5)
 quests[-1]['dependencies']=[next(q['id'] for q in quests if q['tasks'][0]['advancement']=='sol:'+dep)]
 for tag,side,x in [('w','tây',-37),('e','đông',37)]:
  hit(tag+key,f'tag @s add {tag}{key}\nsetblock {X+x} {Y+6} {Z+2} sea_lantern\nplaysound minecraft:block.amethyst_block.chime master @s\n'+tell('Đã thắp cánh '+side+'.'))
 hit('core'+key,run(f'unless entity @s[tag=w{key}]',tell('Còn thiếu cánh tây.'))+run(f'unless entity @s[tag=e{key}]',tell('Còn thiếu cánh đông.'))+run(f'if entity @s[tag=w{key},tag=e{key}] unless entity @s[advancements={{sol:{key}=true}}]',f'function sol:rise/award{key}'))
 fn('rise/award'+key,f'advancement grant @s only sol:{key}\ngive @s solrpg:bloodline_essence 1\nplaysound minecraft:ui.toast.challenge_complete master @s\n'+tell(label+' • +1 Tinh Chất Huyết Thống. Nhận quà trong FTB Quests.'))
 return run(f'if score #{key} lift matches 1.. {target} {check}',f'function sol:rise/build{key}')

def vertical():
 global lines,load,stages,weather
 load+='scoreboard objectives add lift dummy\n'
 tour=tell('Nhật thực • Chọn điểm đến đã dựng. Dùng lại /function sol:tour để chuyển khu.')+'\n'
 for i,dim in enumerate(realm_dims):
  for sky in (True,False):stages+=vertical_build(i,sky)
  row=[dict(text=realms[i]+'   ',color='white')]
  for key,title,color in [('sky','[Trời]','aqua'),('deep','[Ngầm]','light_purple'),('dock','[Sân]','gold')]:
   name=key+str(i)
   row.append(dict(text=title+'  ',color=color,clickEvent=dict(action='run_command',value='/function sol:visit/'+name)))
   ready='1' if key=='dock' else '-1'
   cmd=f'execute in {dim} at @e[type=marker,tag={anch(i)},limit=1] run tp @s ~ ~ ~{7 if i>=8 else 0} 180 0' if key=='dock' else f'execute in {dim} run function sol:rise/go{name}'
   fn('visit/'+name,run(f'if entity @s[gamemode=creative] if score #{name} lift matches {ready}',cmd)+run(f'unless score #{name} lift matches {ready}',tell('Khu chưa dựng. Tới sân rồi chạm bệ trước.')))
  tour+='tellraw @s '+js(row)+'\n'
  lines=[]
  for x,tag,label,b in [(-3,'sky','↑ Trên trời','diamond_block'),(3,'deep','↓ Lòng đất','amethyst_block')]:
   box(x,0,-1,x,3,-1,'air')
   put(x,-1,-1,'sea_lantern')
   plaque(x,0,-1,'to'+tag+str(i),label,b)
  lines.append(f'scoreboard players set #dock{i} lift 1')
  fn(f'rise/dock{i}','\n'.join(lines))
  weather+=run(f'unless score #dock{i} lift matches 1 in {dim} at @e[type=marker,tag={anch(i)},limit=1] if entity @a[distance=..16] positioned ~ ~ ~{7 if i>=8 else 0}',f'function sol:rise/dock{i}')
 # Surface hazards do not follow passengers into the two districts.
 weather=weather.replace('at @s if dimension','at @s unless entity @s[y=202,dy=117] unless entity @s[y=-64,dy=52] if dimension')
 fn('tour',tour)


