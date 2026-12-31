from pathlib import Path as P
import math,json,sys,struct,zlib,zipfile,shutil,re,time
from math import sin,cos,pi,sqrt
R=P(__file__).resolve().parent
out=R/'dist096' if '--vertical' in sys.argv else R/'dist095'
crown='--crown' in sys.argv
wild='--wild' in sys.argv or crown
temples='--temples' in sys.argv or wild
if temples:out=R/'dist097'
if wild:out=R/'dist098'
if crown:out=R/('storybuild' if '--story-build' in sys.argv else 'cache99/stage99' if '--stage99' in sys.argv else 'dist099')
if crown and '--conquest' in sys.argv:out=R/'__pycache__/conquest/dist'
ov=out/'overrides'
dp=ov/'config/paxi/datapacks/eclipse'
root=dp/'data/sol'
src=R/'pack/overrides/config/paxi/datapacks/sol/data/sol/function'
def wr(p,s):
 p.parent.mkdir(exist_ok=True,parents=True)
 data=s.strip()+'\n'
 for attempt in range(5):
  try:
   p.write_text(data,encoding='utf8')
   return
  except OSError:
   if attempt==4:raise
   time.sleep(0.05)
def js(x):return json.dumps(x,ensure_ascii=False,separators=(',',':'))
def fn(k,s):wr(root/f'function/{k}.mcfunction',s)
def read(k):return (src/(k+'.mcfunction')).read_text(encoding='utf8')
def tell(s):return 'tellraw @s '+js(dict(text=s,color='gold'))
def run(c,s):return f'execute {c.strip()} run {s}\n'
def at(stage,s):return run(f'if score @s td matches {stage}',s)
def advance(n):return f'scoreboard players set @s td {n}\nadvancement grant @s only sol:q{n}\n'
def adv(k,t='impossible',cond={},reward=None):
 a=dict(criteria=dict(done=dict(trigger='minecraft:'+t,conditions=cond)))
 if reward:a['rewards']=dict(function='sol:'+reward)
 wr(root/f'advancement/{k}.json',js(a))
def event(tag,typ,dim,reward):
 adv(tag,'player_killed_entity',dict(entity=dict(type=typ,nbt='{Tags:["'+tag+'"]}',location=dict(dimension=dim))),tag)
 fn(tag,'advancement revoke @s only sol:'+tag+'\n'+reward)
wr(dp/'pack.mcmeta',js(dict(pack=dict(pack_format=48,description='Nhật thực • VIII'))))
for k in ['load','tick']:wr(dp/f'data/minecraft/tags/function/{k}.json',js(dict(values=['sol:'+k])))
wr(ov/'options.txt','version:3955\nkey_key.epicfight.skill_gui:key.keyboard.u\nkey_key.awakened.open_screen:key.keyboard.unknown\nonboardAccessibility:false')
wr(ov/'config/sol-step.txt','5')
if (R/'dist/overrides/config/cataclysm-common.toml').exists():shutil.copy(R/'dist/overrides/config/cataclysm-common.toml',ov/'config')
names=['Sao Thủy','Sao Kim','Sao Hỏa','Sao Mộc','Sao Thổ','Sao Thiên Vương','Sao Hải Vương','Trái Đất','Mặt Trời']
ow='minecraft:overworld'
dims=['sol:'+k for k in 'thuy kim hoa moc tho bang hai dat nhat'.split()]
dims[7]=ow
ruins=[(384,128),(-480,256),(192,-640),(720,430),(-820,-320),(-210,920),(970,-610),(-1100,620)]
titles=['Pháo đài Nhật thực','Thành phố hơi đồng','Hào thành Gió đỏ','Lò sấm','Lăng dưới vành','Điện cực quang','Thư khố triều đen','Thánh đường rễ cổ','Đài thiêu nhật']
boss=['awakened:overseer','cataclysm:netherite_monstrosity','awakened:varkos','cataclysm:ender_guardian','cataclysm:ancient_remnant','cataclysm:maledictus','awakened:leviathan','awakened:arbiter','cataclysm:ignis']
stories=[
('Bà giữ sổ thấy thợ đang rót vàng lúc chuông kêu.','Chuông sắt chỉ treo khi vàng nguội.','Quả đã treo mới kêu. Chuông nào?','Đồng/Sắt/Vàng',0,'Ta gửi một tiếng. Kẻ giữ hộ lấy cả lưỡi chuông.'),
('Thợ lò khóa van trên khi trời mưa.','Van giữa dẫn hơi độc vào nhà trẻ.','Trời mưa. Chỉ một van cứu được dân.','Trên/Giữa/Dưới',2,'Hắn cân cả phần nước đã bốc hơi.'),
('Người về nhà buộc cờ đỏ ở tay trái.','Cổng bắc bị chôn, cổng nam còn nguyên.','Nhìn về nam, tay trái chỉ phía nào?','Tây/Đông/Bắc',1,'Những lá cờ về nhà đều trỏ tới một mái.'),
('Đồng truyền sét tới giếng.','Tháp đá bị nứt. Người thợ chỉ giữ cột lành, cách điện.','Cột nào an toàn?','Đồng/Đá/Gỗ',2,'Tên ta vừa được đọc thì sấm lìa tháp.'),
('Mộ vua nằm giữa mộ hai con.','Bóng vành đai quét từ tây sang đông.','Bóng chạm vua ở lượt nào?','Một/Hai/Ba',1,'Lỗ trên vành vừa khít ngọn đèn Tu viện.'),
('Gió bắc thổi tắt đèn đỏ.','Đèn lam đã tắt từ mùa trước.','Đêm gió bắc, đèn nào còn cháy?','Trắng/Lam/Đỏ',0,'Mỗi lần đèn ấy sáng, một làng quên mất bình minh.'),
('Thuỷ triều cao phủ bậc thứ tư.','Bậc thứ sáu đã gãy.','Bậc nguyên thấp nhất còn khô?','Bốn/Sáu/Năm',2,'Ta nghe bảy tiếng gọi đi, chưa một tiếng quay về.'),
('Rễ già ôm cột dựng trước nhà thờ.','Cột phía tây mới thay. Cột đông không có rễ.','Cột nào lưu lời thề xưa?','Tây/Giữa/Đông',1,'Dẫn Đường chính là Mặt Trời. Hắn sẽ thiêu tám cõi để độc chiếm quyền ban ngày.')]
colors=[0xffa036,0xf47631,0xef5031,0xbd75ff,0xffcd77,0x75eaff,0x578bff,0x6bef9a,0xffdf61]
rocks='basalt blackstone red_sandstone tuff sandstone packed_ice dark_prismarine stone blackstone'.split()
walls='deepslate_tiles polished_blackstone_bricks red_nether_bricks polished_basalt deepslate_bricks deepslate_bricks prismarine_bricks mossy_stone_bricks polished_blackstone'.split()
trim='gold_block waxed_cut_copper copper_block amethyst_block gold_block blue_ice amethyst_block oxidized_copper gold_block'.split()
light='shroomlight glowstone ochre_froglight ochre_froglight pearlescent_froglight sea_lantern sea_lantern verdant_froglight glowstone'.split()
glass='orange yellow red purple purple light_blue blue lime orange'.split()
sky=[0x241725,0x692611,0x671927,0x2c1953,0x653d71,0x062853,0x0a1036,0,0x900e07]
ambient=['basalt_deltas','nether_wastes','soul_sand_valley','warped_forest','soul_sand_valley','warped_forest','underwater','cave','crimson_forest']
exec((R/'trials.py').read_text(encoding='utf8'))
for i,dim in enumerate(dims):
 if i==7:continue
 k=dim[4:]
 wr(root/f'dimension/{k}.json',js(dict(type=dim,generator=dict(type='minecraft:noise',settings=dim,biome_source=dict(type='minecraft:fixed',biome=dim)))))
 typ=json.loads((src.parent/'dimension_type/thuy.json').read_text())
 typ.update(fixed_time=[17500,12500,12500,17500,13000,18000,17000,6000,11000][i],ultrawarm=i in [0,1,8],ambient_light=.19,has_skylight=True,effects='minecraft:the_end' if i in [0,6,8] else 'minecraft:overworld')
 wr(root/f'dimension_type/{k}.json',js(typ))
 fluid='lava' if i in [0,1,8] else 'air'
 sea=[54,62,-50,42,-50,-50,72,63,65][i]
 effects=dict(sky_color=sky[i],fog_color=sky[i]+0x110c08,water_color=0x263c72,water_fog_color=0x101630,ambient_sound='minecraft:ambient.'+ambient[i]+('.loop' if i!=7 else ''))
 effects['particle']=dict(probability=.005,options=dict(type='minecraft:'+['ash','white_ash','crimson_spore','reverse_portal','ash','snowflake','warped_spore','ash','white_ash'][i]))
 planet_mobs=[
  [('magma_cube',65,2,4),('piglin',40,2,3),('blaze',35,1,2),('wither_skeleton',30,1,2)],
  [('blaze',55,2,3),('cave_spider',50,2,4),('bogged',45,2,3),('witch',20,1,2)],
  [('husk',70,2,4),('pillager',45,2,3),('skeleton',40,2,3),('vindicator',20,1,2)],
  [('breeze',55,2,3),('phantom',45,1,3),('skeleton',45,2,3),('witch',25,1,2)],
  [('enderman',50,1,3),('husk',55,2,4),('stray',40,2,3),('vindicator',25,1,2)],
  [('stray',75,2,4),('skeleton',40,2,3),('breeze',35,1,2),('phantom',25,1,2)],
  [('drowned',75,2,4),('guardian',35,1,2),('bogged',40,2,3),('witch',20,1,2)],
  [('zombie',60,2,4),('skeleton',50,2,4),('pillager',30,2,3)],
  [('wither_skeleton',70,2,4),('blaze',65,2,3),('magma_cube',45,2,4),('piglin_brute',20,1,2)],
 ][i]
 biome=dict(has_precipitation=False,temperature=-.5 if i in [5,6] else 1.8,downfall=0.0,effects=effects,carvers={},features=[],spawners=dict(monster=[dict(type='minecraft:'+m,weight=w,minCount=mn,maxCount=mx) for m,w,mn,mx in planet_mobs]),spawn_costs={})
 wr(root/f'worldgen/biome/{k}.json',js(biome))
 wr(root/f'worldgen/noise/{k}.json',js(dict(firstOctave=-7,amplitudes=[1,.65,.3,.18])))
 router={x:0.0 for x in 'barrier fluid_level_floodedness fluid_level_spread lava temperature vegetation continents erosion depth ridges vein_toggle vein_ridged vein_gap'.split()}
 noise=dict(type='minecraft:noise',noise=dim,xz_scale=[2.7,1.8,1.2,2.1,1.5,1.95,1.35,1,3.3][i],y_scale=.3)
 gradient=dict(type='minecraft:y_clamped_gradient',from_y=0,to_y=144,from_value=1.1 if i!=6 else .8,to_value=-1.25)
 density=dict(type='minecraft:add',argument1=gradient,argument2=dict(type='minecraft:mul',argument1=[.63,.74,.45,1.3,.30,.86,.55,1,.79][i],argument2=noise))
 if i in ((4,) if temples else (3,4,5,6)):
  density=dict(type='minecraft:min',argument1=density,argument2=dict(type='minecraft:y_clamped_gradient',from_y=20,to_y=66,from_value=-1.4,to_value=.5))
 if i==2:biome['temperature']=-.35;wr(root/f'worldgen/biome/{k}.json',js(biome))
 router.update(final_density=density,initial_density_without_jaggedness=density)
 block=lambda b:dict(Name='minecraft:'+b)
 ns=dict(sea_level=sea,disable_mob_generation=False,aquifers_enabled=False,ore_veins_enabled=False,legacy_random_source=False,default_block=block(rocks[i]),default_fluid=block(fluid),noise=dict(min_y=-64,height=384,size_horizontal=1,size_vertical=2),noise_router=router,spawn_target=[],surface_rule=dict(type='minecraft:block',result_state=block(rocks[i])))
 wr(root/f'worldgen/noise_settings/{k}.json',js(ns))
# Voxel geometry, local axes. Front faces south.
def box(x,y,z,X,Y,Z,b):
 if y>Y or x>X or z>Z:return
 if (X-x+1)*(Y-y+1)*(Z-z+1)>32000:
  if Y-y>1:
   mid=(Y+y)//2;box(x,y,z,X,mid,Z,b);box(x,mid+1,z,X,Y,Z,b)
  else:
   mid=(X+x)//2;box(x,y,z,mid,Y,Z,b);box(mid+1,y,z,X,Y,Z,b)
  return
 a=f'~{x} ~{y} ~{z}'
 lines.append(f'setblock {a} {b}' if (x,y,z)==(X,Y,Z) else f'fill {a} ~{X} ~{Y} ~{Z} {b}')
def put(x,y,z,b):box(x,y,z,x,y,z,b)
def ring(x,y,z,r,block,vertical=True,tilt=0):
 seen=set()
 for n in range(9*r):
  t=2*pi*n/(9*r);u=round(r*cos(t));v=round(r*sin(t))
  pt=(x+u,y+v if vertical else y+round(tilt*u),z if vertical else z+v)
  if pt not in seen:put(*pt,block);seen.add(pt)
def tower(x,z,h):
 for y,r,b in [(0,4,W),(3,3,'polished_blackstone'),(5,2,W),(h-5,3,A),(h-4,3,W),(h-3,2,L),(h,3,W),(h+1,2,W),(h+4,1,A),(h+8,0,L)]:
  stop={0:2,3:4,5:h-6,h-5:h-5,h-4:h-4,h-3:h-1,h:h,h+1:h+3,h+4:h+7,h+8:h+10}[y]
  box(x-r,y,z-r,x+r,stop,z+r,b)
 for j in [-1,1]:
  for u in [-1,1]:box(x+j*2,5,z+u*2,x+j*2,h-4,z+u*2,A)
 box(x,6,z+2,x,h-6,z+2,L)
def arch(x,z,w,h):
 for sign in [-1,1]:
  for a in range(w+1):
   u=x+sign*(w-a);b=h+round((a/w)**.7*w*1.5)
   box(u,1 if a==0 else b-2,z-1,u,b,z+1,W)
   if a>0:put(u,b-2,z+2,A)
  box(x+sign*w,1,z+2,x+sign*w,h,z+2,A)
  put(x+sign*w,h+1,z+2,L)
def dome(x,z,r):
 for h in range(r+1):
  t=int(sqrt(r*r-h*h))
  if t:ring(x,5+h,z,t,G if h%4 else A,False)
  else:put(x,5+h,z,L)
 for a in range(8):
  u=x+round(r*cos(a*pi/4));v=z+round(r*sin(a*pi/4))
  box(u,1,v,u,5,v,W);put(u,4,v,L)
def plaque(x,y,z,tag,label,block='lodestone'):
 if block:put(x,y,z,block)
 lines.extend([f"""summon text_display ~{x} ~{y+1.6} ~{z} {{alignment:"center",billboard:"center",text:'{js(dict(text=label,color="gold"))}'}}""",f'summon interaction ~{x} ~{y} ~{z} {{Tags:["{tag}"],width:1.56f,height:1.65f,response:1b,Invulnerable:1b}}'])
def marker(x,y,z,t):lines.append(f'summon marker ~{x} ~{y} ~{z} {{Tags:["{t}"]}}')
def road(x,z,X,Z):
 box(x,-1,z,X,0,Z,W)
 if X-x<Z-z:
  for u in [x,X]:box(u,0,z,u,0,Z,A)
 else:
  for u in [z,Z]:box(x,0,u,X,0,u,A)
def church(hub=False):
 z=-21 if hub else -70
 w=15 if hub else 24
 for sign in [-1,1]:
  tower(sign*(w-2),z,24 if hub else 36)
  tower(sign*(w+5),z-18,18 if hub else 30)
  for k in range(3):
   x=sign*(7+k*3)
   h=26-4*k
   box(x-1,1,z,x+1,h,z+2,W)
   box(x,3,z+3,x,h-3,z+3,L)
   box(x,h,z+1,x,h+6,z+1,A)
  for t in range(8):
   x=sign*(7-t)
   box(x,12+t,z,x,25+t,z+1,W)
   box(x,24+t,z+2,x,25+t,z+2,A)
  for a in range(5):
   v=z-a*8-3
   x=sign*w
   box(x-1,0,v-4,x+1,22,v+4,W)
   box(x-1,4,v-2,x+1,17,v+2,G)
   box(x-sign*2,3,v,x-sign*2,22,v,A)
   box(x-sign*3,10,v,x-sign*3,13,v,L)
 arch(0,z+2,6,10)
 ring(0,21,z+3,5,A);ring(0,21,z+3,4,L)
 for j in range(-3,4):
  box(j,21-abs(j),z+3,j,21+abs(j),z+3,G)
  put(j,21,z+4,L)
 box(0,17,z+4,0,25,z+4,L)
 if not hub:
  for x in range(-w,w+1):
   h=35-abs(x)//2
   box(x,h,z-40,x,h+1,z-1,W if x%6 else A)
  box(-w,1,z-41,w,25,z-40,W)
  for u in range(-18,19,6):box(u-1,4,z-40,u+1,21,z-40,L)
  for v in range(z-7,z-40,-8):
   for a in (-1,1):box(a*21,1,v,a*21,25,v,W)
  ring(0,0,-90,16,A,False);ring(0,0,-90,12,L,False)
  ring(0,0,-90,5,A,False)

def palette(i):
 global W,A,L,G
 W,A,L,G=walls[i],trim[i],light[i],glass[i]+'_stained_glass'
exec((R/'hall.py').read_text(encoding='utf8'))
def planet(i):
 palette(i)
 # Sloped bridge to the basilica. Two lateral transepts run above the ravine.
 box(-34,1,-114,34,32,-54,'air')
 box(-34,-24,-114,34,0,-54,rocks[i])
 box(-34,0,-114,34,0,-54,W)
 box(-8,1,-54,8,27,19,'air')
 for z in range(-54,15):
  y=-min(6,max(0,(z+54)//2))
  box(-5,y-2,z,5,y,z,W)
  for x in [-4,4]:put(x,y,z,A)
  if z%6==0:
   box(-5,y-32,z,5,y-1,z,rocks[i])
   for x in [-5,5]:
    box(x,y+1,z,x,y+3,z,W);put(x,y+4,z,L)
 box(-9,-25,-6,9,-6,12,rocks[i]);box(-9,-6,-6,9,-6,12,W)
 box(-2,-40,12,2,-6,12,W);box(-2,-40,13,2,-6,13,'ladder[facing=south]')
 for j,(x,z) in enumerate([(-32,-13),(33,-28),(-38,-46),(47,-8)]):
  u=1 if x>0 else -1
  box(min(0,x)-3,1,z-3,max(0,x)+3,19,z+3,'air')
  box(min(0,x),-8,z-3,max(0,x),-6,z+3,W)
  box(min(0,x),-5,z-3,max(0,x),2,z+3,'air')
  for v in [z-3,z+3]:box(min(0,x),-6,v,max(0,x),-6,v,A)
  box(x-9,-26,z-9,x+9,-6,z+9,rocks[i]);box(x-9,-5,z-9,x+9,19,z+9,'air')
  box(x-9,-6,z-9,x+9,-6,z+9,W)
  if j==0 or j==3:dome(x,z,8)
  if j==1:
   for a in [-6,0,6]:
    h=14 if a==0 else 9
    box(x+a-1,-5,z-6,x+a+1,h,z-4,W);put(x+a,h+1,z-5,'soul_campfire')
    box(x+a,-5,z-3,x+a,2,z-3,L)
   arch(x,z+6,6,3)
  if j==2:
   for t in range(6):
    box(x-2,-6-t,z-8+t,x+2,-5,z+6,'air')
    box(x-2,-6-t,z-8+t,x+2,-6-t,z-8+t,A)
   box(x-2,-12,z-2,x+2,-12,z+6,W)
   box(x-3,-4,z-2,x+3,-4,z+6,G)
  if j in [0,3]:
   for a in [-7,7]:box(x+a,-5,z-3,x+a,5,z+3,W)
   box(x-6,-5,z-7,x+6,5,z-7,G)
   lines.append(f'summon villager ~{x+3} ~-5 ~{z-2} {{NoAI:1b,Invulnerable:1b,Silent:1b}}')
  if i<8:
   plaque(x,-11 if j==2 else -5,z+3 if j==2 else z,f's{i}_{j}',('Sổ trú ẩn','Bia lò','Giếng ký ức','Thư thất lạc')[j],('lectern','anvil',L,'barrel')[j])
  else:plaque(x,-11 if j==2 else -5,z+3 if j==2 else z,f's8_{j}','Vọng âm','soul_lantern')
 # Shelter and protected approach
 for z in [-6,-23,-38]:
  box(-6,1,z-2,6,1,z+2,W)
  for u in [-6,6]:box(u,-6,z,u,1,z,L)
 for x in [-1,1]:
  tower(x*31,-61,18+2*i)
  for z in [-78,-98]:tower(x*32,z,16+i)
 church()
 if i in [0,8]:
  for r in [25,26,27]:ring(0,39,-73,r,L if r==26 else A)
  for t in range(16):
   for radius in range(23,31):put(round(radius*cos(t*pi/8)),39+round(radius*sin(t*pi/8)),-72,L)
  for s in [-1,1]:
   for j in range(26):put(s*(15+j),60-round(j*.7+10*sin(j*pi/25)),-72,'blackstone')
 elif i==1:
  for x in [-44,44]:
   dome(x,-62,12)
   for z in [-65,-84,-106]:
    tower(x,z,22);put(x,33,z,'campfire')
   box(min(x,0),13,-76,max(x,0),14,-75,'waxed_copper_block')
  ring(0,45,-78,37,L,False)
 elif i==2:
  for j in range(9):
   for sign in [-1,1]:
    x=sign*(45-j*2)
    box(x-2,j*3,-107,x+2,j*3+3,-65,'red_sandstone')
    box(x-2,j*3+3,-106,x+2,j*3+3,-65,A)
  for k in range(8):arch(0,-60-k*6,18,15)
 elif i==3:
  for u in [-1,1]:
   for v in [-82,-62]:
    tower(u*38,v,33)
    for j in range(28):put(u*(11+j),31+int(13*abs(j-13)/14),v,L)
  for j in range(24):box(-3+j//3,31+j,-69,1+j//3,31+j,-69,L)
 elif i==4:
  for r in [34,36,42]:ring(0,32,-77,r,A if r==36 else L,False,.44)
  for j in range(1,6):
   h=-6*j
   box(-15,h,-137,15,h+5,-115,'air')
   box(-15,h,-137,15,h,-115,W)
   for x in [-14,0,14]:box(x,h+1,-137,x,h+5,-137,L)
   for k in range(6):
    x=-13+(j-1)*5
    box(x,h+5-k,-116-k,x+2,h+10-k,-116-k,'air')
    box(x,h+5-k,-116-k,x+2,h+5-k,-116-k,A)
  box(-13,0,-116,-11,5,-99,'air');box(-13,-1,-116,-11,-1,-99,W)
 elif i==5:
  for k in range(31):
   x=round(40*cos(k*pi/15));z=-79+round(32*sin(k*pi/15))
   if z>-58 and abs(x)<15:continue
   for h in range(5):box(x-4+h,7*h,z-4+h,x+4-h,7*h+7+k%4,z+4-h,'blue_ice' if h%2 else 'packed_ice')
 elif i==6:
  for j in range(600):
   r=4+28*j/600;t=j*pi/90
   x=round(r*cos(t));y=39+round(r*sin(t))
   box(x-1,y-1,-83,x+1,y+1,-81,G);put(x,y,-80,L)
  for x in [-39,39]:
   dome(x,-55,10)
   for z in [-66,-87,-100]:box(x-2,-18,z,x+2,16,z+3,'blue_ice')
 elif i==7:
  box(-5,0,-107,5,54,-102,'dark_oak_log')
  for n in range(16):
   for j in range(34):
    x=round(j*cos(n*pi/8));z=-103+round(j*sin(n*pi/8));y=38+j//2+n%4
    box(x-1,y,z-1,x+1,y+2,z+1,'dark_oak_log')
    if j>22 and j%4==0:box(x-3,y+1,z-3,x+3,y+4,z+3,'dark_oak_leaves[persistent=true]')
   for j in range(28):
    x=round(j*cos(n*pi/8));z=-104+round(j*sin(n*pi/8));y=round(15*(1-j/28)**2)
    if abs(x)>17 or z<-103:box(x-1,y,z-1,x+1,y+1,z+1,'stripped_dark_oak_log')
 if i not in (4,6):marker(0,1,-90,'court'+str(i))
 marker(0,11,7,'port'+str(i))
 if i<8:
  for n,word in enumerate(stories[i][3].split('/')):plaque(-10+n*10,1,-59,'ans%d_%d'%(i,n),word,A)
  plaque(14,1,-81,'back','Về Tu viện')
  if i not in (4,6):plaque(0,1,-66,'retry'+str(i),'Gọi lại Hộ Vệ','chiseled_tuff')
 else:plaque(0,1,-63,'solar','Đối diện Dẫn Đường',L)

# Construction splits by command count. Keep only destination chunks loaded.
load=read('load').split('execute unless')[0]+''.join(f'scoreboard objectives add {k} dummy\n' for k in 'rolls pending rank points stars vit power shell swift worn epoch step heart mend endure breath delay rewardcd essence mind mana combat lineage1 lineage2 lineage3 lineage4 lineage5 lineage6 counter castcd dodgecd'.split())+'scoreboard objectives add choice trigger\n'
init=''
def build(name,dim,x,y,z,rect,retain,cmds):
 global load,init
 x1,z1,x2,z2=rect
 fixed=y!=None
 place=f'in {dim} positioned {x} {y or 0} {z} '+('' if fixed else 'positioned over motion_blocking_no_leaves positioned ~ ~-1 ~ ')
 check=' '.join(f'if loaded {u*16} 80 {v*16}' for u in range(x1//16,x2//16+1) for v in range(z1//16,z2//16+1))
 load+=run(f'unless score #{name} td matches 1 in {dim}',f'forceload add {x1} {z1} {x2} {z2}') if name=='hub' or name.startswith('r') else ''
 if name=='hub' or name.startswith('r'):
  init+=run(f'unless score #{name} td matches 1 in {dim} {check}',f'execute {place}run function sol:build/{name}')
  fn('build/'+name,'\n'.join(cmds)+f'\nscoreboard players set #{name} td 1\nforceload remove {x1} {z1} {x2} {z2}\nforceload add {x} {z}')
 else:
  parts=[cmds[i:i+500] for i in range(0,len(cmds),500)]
  fn('begin/'+name,f'execute in {dim} run forceload add {x1} {z1} {x2} {z2}\nscoreboard players set #{name} bell 1\n'+tell('Cổng đang kết hình. Hãy ở lại Tu viện.'))
  fn('stage/'+name,''.join(run(f'if score #{name} bell matches {j+1} {place}',f'function sol:build/{name}_{j}') for j in reversed(range(len(parts)))))
  for j,part in enumerate(parts):
   end=f'scoreboard players set #{name} bell {j+2}' if j+1<len(parts) else f'scoreboard players set #{name} td 1\nscoreboard players set #{name} bell 0\nforceload remove {x1} {z1} {x2} {z2}\nforceload add {x} {z+5}\nforceload add {x} {z-90}\nforceload add {x} {z+66}\ntellraw @a {js(dict(text="Cổng đã mở.",color="aqua"))}'
   if name in ('p4','p6') and j==len(parts)-1:end+='\nforceload add 44 -136'
   fn(f'build/{name}_{j}','\n'.join(part)+'\n'+end)
  return run(f'if score #{name} bell matches 1.. in {dim} {check}',f'function sol:stage/{name}')
exec((R/'monuments.py').read_text(encoding='utf8'))
exec((R/'vista.py').read_text(encoding='utf8'))
exec((R/'land.py').read_text(encoding='utf8'))
exec((R/'relief.py').read_text(encoding='utf8'))
exec((R/'district.py').read_text(encoding='utf8'))
lines=[];relief(9);accents(9)
fn('relief9','\n'.join(lines))
detail=lines
lines=[];hub();cloister();abbey_details();lines.extend(detail);abbey95()
if temples:
 exec((R/'temples.py').read_text(encoding='utf8'))
 abbey97()
else:build('hub',ow,0,None,0,(-64,-68,63,56),None,lines)

for i,(x,z) in enumerate(ruins):
 cmds=read('build/ruin').replace('"ruin"',f'"ruin{i}"').replace('"call"',f'"call{i}"').replace('Gõ cửa hầm tro',f'Gõ ấn • {names[i]}').splitlines()[:-1]
 # Keep the original foundation, marker, pedestal and ladder.
 lines=cmds[:next(j for j,c in enumerate(cmds) if c.startswith('summon marker'))+1]
 palette(i)
 sanctuary(i)
 n=len(lines);shrine_trim(i)
 fn(f'trim{i}','\n'.join(lines[n:]))
 lines.extend(cmds[cmds.index('setblock ~0 ~1 ~0 lodestone'):])
 build('r'+str(i),ow,x,None,z,(x-12,z-12,x+12,z+12),None,lines)
fn('setup',init+run(' '.join(f'if score #{k} td matches 1' for k in ['hub']+['r'+str(n) for n in range(8)]),'scoreboard players set #ready td 1'))
stages=''
for i,dim in enumerate(dims):
 lines=[]
 if temples and i<8:
  temple97(i)
  offset=1600 if i==7 else 0
  stages+=build('p'+str(i),dim,offset,levels[i],0,(offset-96,-176,offset+95,31),None,lines)
  continue
 planet(i)
 wings(i)
 grand(i)
 vista(i)
 if i<8:outpost(i)
 for xx,zz in [(-32,-13),(33,-28),(-38,-46),(47,-8)]:
  sign=1 if xx>0 else -1
  box(min(sign*7,xx-sign*3),-5,zz-2,max(sign*7,xx-sign*3),-1,zz+2,'air')
  box(min(sign*7,xx-sign*3),-6,zz-2,max(sign*7,xx-sign*3),-6,zz+2,W)
 plaque(3,11,9,'back','Về Tu viện') if i!=8 else None
 # steps along restored centreline and ramps from mine branch
 for z in range(-54,-39):
  y=-min(6,max(0,(z+54)//2))
  box(-3,-9,z,3,y,z,W);box(-3,y+1,z,3,y+5,z,'air');put(0,y,z,A)
 for x in range(-10,0):
  y=-6+min(2,(x+10)//3)
  box(x,-8,-47,x,y,-45,W)
 offset=1600 if i==7 else 0
 if i==8:
  lines+=['execute positioned ~ ~ ~66 run function sol:build/solarhub']
  # Hub sits south of approach with its own exit
 old=lines;lines=[]
 chroma(i)
 fn('colour'+str(i),'\n'.join(lines))
 old.extend(lines);lines=[]
 relief(i);accents(i)
 fn('relief'+str(i),'\n'.join(lines))
 lines=old+lines
 landscape(i)
 start_detail=len(lines)
 frontispiece(i)
 if i<8:
  region95(i)
  detail_start=len(lines)
  skyline95(i)
  fn(f'skyline{i}','\n'.join(lines[detail_start:]))
 if i<8:fn(f'facade{i}','\n'.join(lines[start_detail:]))
 stages+=build('p'+str(i),dim,offset,levels[i],0,(offset-96,-176,offset+95,127 if i==8 else 31),None,lines)
fn('build/solarhub', (root/'function/build/hub.mcfunction').read_text(encoding='utf8').split('scoreboard players set #hub')[0].replace('setworldspawn ~ ~1 ~7 180','').replace('"hub"','"sunhub"').replace('summon villager','summon villager').replace('Hộ Vệ Dẫn Đường','Bóng cũ').replace('"guide"','"ghost"')+'''\nfill ~-4 ~1 ~-52 ~4 ~20 ~-38 air
fill ~-4 ~ ~-51 ~4 ~ ~-18 polished_blackstone
fill ~-3 ~ ~-51 ~3 ~10 ~-51 ladder[facing=south]
fill ~-3 ~ ~-52 ~3 ~10 ~-52 polished_blackstone
fill ~-3 ~1 ~-51 ~3 ~10 ~-51 ladder[facing=south]
fill ~-3 ~10 ~-62 ~3 ~10 ~-52 polished_blackstone
fill ~-3 ~11 ~-62 ~3 ~18 ~-52 air
''')
fn('start','\n'.join(read('start').splitlines()[:6])+'\n'+tell('Khế ước mở khi Tu viện sẵn sàng. Sau khi chốt, chạm người dẫn đường.'))
fn('vow',advance(1)+tell('Dẫn Đường • Im chuông rồi, người ở mỏ sẽ chết giữa trưa. Đem tiếng chuông về, ta sẽ giữ hộ. Nhận đồ FTB, chạm Bàn tập phía tây.'))
fn('learn',advance(2)+'''give @s iron_sword
give @s iron_chestplate
give @s iron_pickaxe
give @s oak_planks 48
epicfight skill add @s guard epicfight:guard
epicfight skill add @s dodge epicfight:roll
epicfight skill add @s guard epicfight:parrying
function sol:seal0
'''+tell('Đã tập Guard, Roll và Parrying. R đổi thế. Dùng ấn tay chính khi ở thế thường.'))
touch=''
def hit(tag,body):
 global touch
 fn('touch/'+tag,body)
 touch+=run(f'if entity @s[tag={tag}] on target at @s',f'function sol:touch/{tag}')
menu=read('menu').splitlines()[2]+'\n'
hit('guide',run('if score @s race matches 1.. if score @s td matches 0','function sol:vow')+menu)
hit('train',at(1,'function sol:learn'))
hit('ghost',tell('Bóng cũ • Hãy đi qua cửa bắc. Hắn đã mang cả chuông đi.'))
hit('back',run('if score @s td matches ..79 in minecraft:overworld at @e[type=marker,tag=hub,limit=1]','tp @s ~ ~ ~7 180 0')+run('if score @s td matches 80.. in sol:nhat at @e[type=marker,tag=sunhub,limit=1]','tp @s ~ ~ ~7 180 0'))
quests=[];prev=None
def quest(n,title,desc,rewards,side=False):
 global prev
 ident=lambda a:f'{0x4500000000000000+a:016X}'
 adv(n)
 qid=ident(len(quests)*10)
 quests.append(dict(id=qid,title=title,description=[desc],x=float(5 if side else 0),y=float(len(quests)*1.4),dependencies=[prev] if prev else [],tasks=[dict(id=ident(len(quests)*10+1),type='advancement',advancement='sol:'+n,criterion='')],rewards=[dict(id=ident(len(quests)*10+2+j),type='item',item=item if ':' in item else 'minecraft:'+item,count=c) for j,(item,c) in enumerate(rewards)]))
 if not side:prev=qid
quest('pledge','Khế ước','Chốt tộc. Chạm người dẫn đường trong Tu viện.',[])
quest('q1','Lời thề','Nhận đồ rồi đến Bàn tập phía tây.',[('sophisticatedbackpacks:backpack',1),('bread',8),('torch',16)])
quest('q2','Giữ thế','Tập ở Tu viện. Dùng ấn ở Overworld. /trigger tdmenu để xin lại.',[('iron_leggings',1)])
menu+=run('if score @s tdmenu matches 6','scoreboard players set @s nav 0')
locate=run('unless dimension minecraft:overworld',tell('Chỉ dùng ấn trong Overworld.'))
scan='';archive='';travel='';pulses='';weather=''
SEALS=['solrpg:seal_mercury','solrpg:seal_venus','solrpg:seal_mars','solrpg:seal_jupiter','solrpg:seal_saturn','solrpg:seal_uranus','solrpg:seal_neptune','solrpg:seal_earth']
KEYS=['solrpg:key_mercury','solrpg:key_venus','solrpg:key_mars','solrpg:key_jupiter','solrpg:key_saturn','solrpg:key_uranus','solrpg:key_neptune','solrpg:key_earth']
MEDALS=['solrpg:medal_mercury','solrpg:medal_venus','solrpg:medal_mars','solrpg:medal_jupiter','solrpg:medal_saturn','solrpg:medal_uranus','solrpg:medal_neptune','solrpg:medal_earth']
CURIOS=['solrpg:curio_black_mirror','solrpg:curio_cloud_filter','solrpg:curio_bone_armor','solrpg:curio_storm_coil','solrpg:curio_ring_garden','solrpg:curio_frost_needle','solrpg:curio_abyss_lamp','solrpg:curio_moss_orrery']
def item(base,tag,name,model=0):
 return f"""{base}[custom_data={{{tag}:1b}},custom_name='{js(dict(text=name,color="gold",italic=False))}'"""+(f',custom_model_data={model}' if model and not base.startswith('solrpg:') else '')+']'
def issue(base,tag,name):return run(f'unless items entity @s container.* {base}[custom_data~{{{tag}:1b}}]','give @s '+item(base,tag,name))
def tagcheck(tag,base='tripwire_hook'):return f'if items entity @s weapon.mainhand {base}[custom_data~{{{tag}:1b}}]'
def spawn(typ,tag):
 extra={'cataclysm:kobolediator':'Sleep:0b,Awaken:1b,','cataclysm:the_prowler':'Awaken:1b,','cataclysm:ancient_remnant':'has_necklace:1b,'}.get(typ,'')
 return f'summon {typ} ~ ~1 ~ {{{extra}Tags:["{tag}"],PersistenceRequired:1b}}'
def startworld(i):
 return run(f'unless score #p{i} td matches 1 unless score #p{i} bell matches 1..',f'function sol:begin/p{i}')+f'scoreboard players set @s transit {i+1}\n'
def tp(i,tag,z):
 return f'execute in {dims[i]} at @e[type=marker,tag={tag},limit=1] run tp @s ~ ~ ~{z} 180 0\n'

for i,(x,z) in enumerate(ruins):
 b=10*i;dim=dims[i];name=names[i];story=stories[i];kt='key'+str(i);st='seal'+str(i)
 for j,(q,desc,reward) in enumerate([
 ('Tàn tích',f'Overworld X{x} Z{z}. Dùng ấn, tự đến gõ trụ.',('cooked_beef',5)),
 ('Giữ chìa','Hạ đúng kẻ giữ cửa. Về Tu viện X0 Z0, cầm chìa chạm bệ '+name+'.',('iron_ingot',6)),
 (titles[i],'Qua cổng. Đi theo cầu về bắc. Nhánh thứ nhất rẽ trái đến sổ.',('golden_carrot',5)),
 ('Sổ trú ẩn','Ở mái tây, đọc sổ rồi trở ra cầu. Nhánh thứ hai rẽ phải.',('iron_boots' if not i else 'diamond',1)),
 ('Bia lò','Đọc bia phía đông. Tìm đường xuống giếng tại nhánh thứ ba phía tây.',('golden_apple',2)),
 ('Giếng ký ức','Xuống bậc phía bắc giếng, chạm bia. Dùng ba thiết bị ở sân trước theo các gợi ý.',('ender_pearl',2)),
 ('Cửa chính','Vào đại điện. Né vùng sáng và quan sát đợt thứ hai.',('shield',1)),
 ('Lời chứng','Hạ Hộ Vệ. Về bằng trụ trong điện rồi chạm Hồi âm.' if i<7 else 'Nhận lời chứng cuối.',('diamond' if i<4 else 'netherite_scrap',3))],3):
  if j==9 and i in (4,6):desc='Từ điện đi về đông, xuống cầu thang gấp khúc tới tầng cuối. Qua lõi về bắc, chạm bệ Đánh thức Hộ Vệ.'
  quest(f'q{b+j}',f'{i+1} • {name} / {q}',desc,[reward])
  if j==5:quest(f'side{i}',name+' • Thư phụ','Rẽ đông tới mái xa cạnh đầu cầu. Thư chỉ nhận một lần.',[('emerald',5)],True)
 if i<7:quest(f'q{b+10}',name+' • Huy hiệu','Về Tu viện đọc lại lời chứng ở Hồi âm.',[('gold_ingot',4)])
 if i<7:quest(f'q{b+12}',names[i+1]+' • Khởi hành','Chạm Hồi âm rồi dùng ấn mới ở Overworld.',[('cooked_beef',8)])
 fn(st,issue(SEALS[i],st,'Ấn • '+name)+menu.splitlines()[0])
 fn(kt,issue(KEYS[i],kt,'Chìa • '+name))
 menu+=run(f'if score @s tdmenu matches 5 if score @s td matches {b+2}..{b+3}',f'function sol:{st}')+run(f'if score @s tdmenu matches 7 if score @s td matches {b+4}',f'function sol:{kt}')
 locate+=run('if dimension minecraft:overworld if score @s td matches '+f'{b+2}..{b+3}'+f' if items entity @s weapon.mainhand {SEALS[i]}[custom_data~{{{st}:1b}}] at @e[tag=ruin{i},type=marker,limit=1] if entity @e[tag=call{i},type=interaction,distance=..2]',f'function sol:found{i}')
 fn(f'found{i}',f'item replace entity @s weapon.mainhand with air\nscoreboard players set @s nav {i+1}\n'+advance(b+3)+tell('Đi theo đốm trắng. Cột lửa đánh dấu trụ. /trigger tdmenu để tắt.'))
 fn('nav'+str(i),f'scoreboard players set #k td {x}\nscoreboard players set #l td {z}\n'+read('nav').replace('384',str(x)).replace('128',str(z)).replace('tag=ruin,',f'tag=ruin{i},').replace('Hầm tro',name))
 scan+=run(f'as @a[scores={{nav={i+1}}}] at @s if dimension minecraft:overworld',f'function sol:nav{i}')
 guard=['vindicator','evoker','ravager','cataclysm:ignited_berserker','cataclysm:ignited_revenant','cataclysm:aptrgangr','cataclysm:deepling_brute','cataclysm:ender_golem'][i]
 if crown and i<3:guard=['cataclysm:kobolediator','awakened:archevoker','cataclysm:the_prowler'][i]
 guard=guard if ':' in guard else 'minecraft:'+guard
 hit('call'+str(i),run(f'if dimension {ow} if score @s td matches {b+3} unless entity @e[tag=warden{i},distance=..100] at @e[tag=ruin{i},limit=1] positioned ~4 ~ ~',spawn(guard,f'warden{i}')))
 event(f'warden{i}',guard,ow,run(f'if dimension {ow} if score @s td matches {b+3} if entity @e[tag=ruin{i},distance=..30]',f'function sol:won{i}'))
 fn(f'won{i}',advance(b+4)+f'scoreboard players set @s nav 0\nfunction sol:{kt}\n'+tell('Về X0 Z0. Cầm chìa chạm bệ '+name+'.'))
 hit('gate'+str(i),run(f'if score @s td matches {b+5}..79',f'function sol:depart{i}')+run(f'if score @s td matches {b+4} {tagcheck(kt,KEYS[i])}',f'function sol:open{i}')+run(f'if score @s td matches ..{b+4}',tell('Cổng khóa. Hãy cầm đúng chìa.')))
 u,v=pads[i];du,dv=front[i];u+=5*du;v+=5*dv
 fn('open'+str(i),'item replace entity @s weapon.mainhand with air\n'+advance(b+5)+f'execute at @e[tag=hub,limit=1] run setblock ~{u} ~3 ~{v} cyan_stained_glass\nfunction sol:depart{i}')
 if crown:
  # The coordinates come from the same pads and faces as the physical orrery.
  socket=f'{u} 124 {v}'
  near=f'if dimension sol:tuvien if entity @s[x={u+.5},y=124.5,z={v+.5},distance=..7] if block {socket} lodestone'
  free='unless score @s combat matches 1.. unless score @s transit matches 1.. unless score @s voyage matches 1..'
  label=js(dict(text=f'{i+1} • {name}',color='gold',bold=True))
  fn(f'conquest/socket{i}',f"""execute unless dimension sol:tuvien run return 0
setblock {socket} lodestone
execute positioned {u+.5} 125.4 {v+.5} unless entity @e[type=text_display,tag=sol_socket{i},distance=..1] run summon text_display ~ ~ ~ {{Tags:["sol_socket{i}"],billboard:"center",text:'{label}'}}""")
  fn(f'touch/gate{i}',f"""execute {near} {free} if score @s td matches {b+5}..79 run return run function sol:depart{i}
execute {near} {free} if score @s td matches {b+4} {tagcheck(kt,KEYS[i])} run return run function sol:open{i}
"""+tell('Bệ '+name+' • Cần đúng chìa và đúng chương.'))
  fn(f'open{i}',f"""execute unless dimension sol:tuvien run return 0
execute unless entity @s[x={u+.5},y=124.5,z={v+.5},distance=..7] run return 0
execute unless block {socket} lodestone run return 0
execute unless score @s td matches {b+4} run return 0
execute unless items entity @s weapon.mainhand {KEYS[i]}[custom_data~{{{kt}:1b}}] run return 0
item replace entity @s weapon.mainhand with air
{advance(b+5)}playsound minecraft:block.beacon.activate master @s
particle minecraft:totem_of_undying {u+.5} 125 {v+.5} 0.35 0.4 0.35 0.05 30 normal @s
"""+tell('Đã đặt chìa • '+name+'. Nhấn chuột phải vào ổ khóa lần nữa để khởi hành.'))
  fn(f'won{i}',advance(b+4)+f'scoreboard players set @s nav 0\nfunction sol:{kt}\n'+tell(f'Về Tu Viện bằng Waystone. Cầm chìa và chạm ổ khóa bệ {name} tại X {u}, Y 124, Z {v}. Chạm lại để đi.'))
 fn('depart'+str(i),startworld(i))
 for j in range(3):
  hit(f's{i}_{j}',run(f'if dimension {dim} if score @s td matches {b+5+j}',f'function sol:read{i}_{j}')+run(f'if score @s td matches {b+6+j}..',tell(story[j]))+run(f'if score @s td matches ..{b+4+j}',tell('Còn thiếu lời phía trước.')))
  fn(f'read{i}_{j}',advance(b+6+j)+(f'function sol:device/{i}_{initial[i]}\n'+tell(' • '.join(story[:3])) if j==2 else ''))
 trial95(i)
 hit(f's{i}_3',run(f'if score @s td matches {b+5}.. unless entity @s[advancements={{sol:side{i}=true}}]',f'function sol:side{i}'))
 fn(f'side{i}',f'advancement grant @s only sol:side{i}\nscoreboard players add @s essence 1\ngive @s solrpg:bloodline_essence 1\ngive @s solrpg:mien_letter_{i+1} 1\ngive @s '+['iron_ingot 8','diamond 5','saddle','gold_ingot 8','diamond_chestplate','diamond_sword','enchanted_golden_apple','netherite_ingot'][i]+'\n'+tell('Mảnh thư • '+['Mẹ ơi, bóng con vẫn đứng ở ngoài trưa.','Hôm nay bể chứa lại vơi.','Cờ phía đông bị khâu trái.','Hắn chỉ hỏi tên những người còn sống.','Chiếc vành bây giờ nhẹ quá.','Người cuối cùng nhớ nắng đã đi rồi.','Có tiếng thở sau lớp kính.','Đừng để hắn thắp đủ đèn.'][i]))
 fn(f'unlock{i}',advance(b+9)+(tell('Qua cửa giữa, rẽ đông cạnh trụ về. Xuống tầng cuối, đi về bắc qua lõi sáng và chạm bệ Đánh thức Hộ Vệ.') if i in (4,6) else f'function sol:battle{i}'))
 hit('retry'+str(i),run(f'if score @s td matches {b+9} unless entity @e[tag=keeper{i},distance=..110]',f'function sol:battle{i}'))
 event(f'keeper{i}',boss[i],dim,run(f'if dimension {dim} if score @s td matches {b+9} if entity @e[tag=court{i},distance=..48]',f'function sol:victory{i}'))
 win=advance(b+10)+'give @s '+item(MEDALS[i],'medal'+str(i),'Huy hiệu • '+name)+'\n'+tell(story[5])+f'\nexecute in {ow} at @e[tag=hub,limit=1] run setblock ~{u} ~3 ~{v} emerald_block\n'
 if i<7:
  archive+=at(b+10,f'function sol:next{i}')
  fn(f'next{i}',advance(b+12)+f'function sol:seal{i+1}')
 else:win+='effect give @s darkness 7 0 true\nexecute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0\n'+startworld(8)
 fn('victory'+str(i),win)
 archive+=run(f'if score @s td matches {b+10}..',tell(name+' • '+story[5]))

quest('q80','Cánh cửa thứ tám','Tu viện chuyển cõi. Đi về bắc qua gian chính tới đại điện.',[('enchanted_golden_apple',2)])
quest('q81','Sau bình minh','Hạ Mặt Trời.',[('nether_star',1)])
for i in range(8):
 label=relics[i]
 direction='trái' if i%2==0 else 'phải'
 quest('relic'+str(i),label,f'Từ đài đến, rẽ {direction} theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.',[('experience_bottle',8)],True)
 quests[-1]['dependencies']=[next(q['id'] for q in quests if q['tasks'][0]['advancement']=='sol:q'+str(i*10+5))]
 hit('relic'+str(i),run(f'if dimension {dims[i]} if score @s td matches {10*i+5}.. unless entity @s[advancements={{sol:relic{i}=true}}]',f'function sol:relic{i}'))
 fn('relic'+str(i),f'advancement grant @s only sol:relic{i}\ngive @s {CURIOS[i]} 1\ngive @s solrpg:bloodline_essence 1\n'+tell(label+' • +1 Tinh Chất Huyết Thống'))
for i in (4,6):
 quest('vault'+str(i),['Hầm ngọc dưới vành','Ký ức vực sâu'][i==6], 'Từ trụ về trong điện, đi về đông xuống cầu thang gấp khúc. Tìm lõi sáng ở tầng cuối.',[('diamond',4)],True)
 quests[-1]['dependencies']=[next(q['id'] for q in quests if q['tasks'][0]['advancement']=='sol:q'+str(i*10+5))]
 hit('vault'+str(i),run(f'if dimension {dims[i]} if score @s td matches {10*i+5}.. unless entity @s[advancements={{sol:vault{i}=true}}]',f'function sol:vault{i}'))
 fn('vault'+str(i),f'advancement grant @s only sol:vault{i}\nscoreboard players add @s essence 1\ngive @s solrpg:bloodline_essence 1\ngive @s '+('solrpg:memory_inner_ring' if i==4 else 'solrpg:memory_abyss_echo')+' 1\n'+tell('Mảnh ký ức • +2 tinh chất tộc'))
hit('archive',archive)
hit('last',run('if score @s td matches 80..','function sol:depart8')+run('if score @s td matches ..79',tell('Tám bệ còn chưa sáng.')))
fn('depart8',startworld(8))
for j in range(4):hit(f's8_{j}',tell(['Cả kho chứa những lưỡi chuông.','Quặng còn in tên người sống.','Một mặt gương không phản chiếu ai.','Bức thư bỏ trống ngày trở về.'][j]))
hit('solar',run('if score @s td matches 80 if dimension sol:nhat unless entity @e[tag=keeper8,distance=..110]','function sol:battle8'))
event('keeper8',boss[8],dims[8],run('if score @s td matches 80 if dimension sol:nhat unless entity @e[tag=keeper8,distance=..110] if entity @e[tag=court8,distance=..48]','function sol:victory8'))
fn('victory8',advance(81)+'give @s '+item('solrpg:free_dawn','dawn','Bình minh tự do')+'\n'+tell('Chuông ngân ở tám nơi cùng lúc. Không còn ai giữ hộ ngày mai.'))
for i,dim in enumerate(dims):
 travel+=run(f'as @a[scores={{transit={i+1}}}] if score #p{i} td matches 1',f'function sol:arrive{i}')
 fn(f'arrive{i}',tp(i,'port'+str(i) if i!=8 else 'sunhub',0 if i!=8 else 7)+'scoreboard players set @s transit 0\nexecute at @s run playsound minecraft:block.portal.travel ambient @s ~ ~ ~ 0.35 0.7\ntitle @s title '+js(dict(text=names[i],color='gold'))+'\n'+tell(titles[i]+' • '+('Trái → phải → trái. Cửa giếng ở phía bắc.' if i<8 else 'Hắn đang đợi sau cửa bắc.')))
 fn(f'battle{i}',run(f'unless entity @e[tag=keeper{i},distance=..110]',f'kill @e[tag=hot{i}]')+run(f'unless entity @e[tag=keeper{i},distance=..110]',f'kill @e[tag=lane{i}]')+run(f'if dimension {dim} unless entity @e[tag=keeper{i},distance=..110] at @e[tag=court{i},limit=1]',spawn(boss[i],f'keeper{i}'))+f'scoreboard players set #phase{i} bell 0')
 pulses+=run(f'in {dim} as @e[tag=keeper{i},type={boss[i]},limit=1] at @s if entity @a[distance=..50]',f'function sol:pulse{i}')
 radius=[3,4,3,5,4,3,4,5,5][i];wind=40-i
 part=['flame','soul_fire_flame','ash','electric_spark','end_rod','snowflake','reverse_portal','happy_villager','flame'][i]
 delay=100-i*5
 burst=delay+wind
 lines=[f'scoreboard players add #phase{i} bell 1','execute store result score @s bell run data get entity @s Health 1']
 def phase(n,s):lines.append(run(f'if score #phase{i} bell matches {n}',s).strip())
 boss95(i,delay,burst,phase)
 phase(delay,'playsound minecraft:block.bell.use master @a[distance=..46] ~ ~ ~ 4 0.6')
 phase(delay,'title @a[distance=..46] actionbar '+js(dict(text=['Vết cháy','Hơi axit','Mắt bão','Hồ quang','Đứt vành','Băng vỡ','Sóng ngầm','Rễ xiết','Thiêu nhật'][i]+f' • Rời vòng {radius} m!',color='red')))
 half=[150,300,210,166,200,180,150,150,250][i]
 # A second phase locks a line through the previous foot position. Movement perpendicular to the line avoids both hits.
 phase(delay,f'execute if score @s bell matches ..{half} at @a[distance=..45] run summon marker ~ ~ ~ {{Tags:["lane{i}"]}}')
 for q in [-9,-6,-3,3,6,9]:
  a,b=[(q,0),(0,q),(q,q),(q,-q)][i%4]
  phase(f'{delay}..{burst-1}',f'execute at @e[tag=lane{i},distance=..90] positioned ~{a} ~ ~{b} run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6')
  phase(burst,f'execute at @e[tag=lane{i},distance=..90] positioned ~{a} ~ ~{b} as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic')
 phase(burst,f'kill @e[tag=lane{i}]')
 phase(delay,f'execute at @a[distance=..45] run summon marker ~ ~ ~ {{Tags:["hot{i}"]}}')
 for j in range(12):
  phase(f'{delay}..{burst-1}',f'execute at @e[tag=hot{i},distance=..90] run particle {part} ~{radius*cos(j*pi/6):.2f} ~0.25 ~{radius*sin(j*pi/6):.2f} 0.12 0.3 0.12 0.02 2')
 phase(burst,f'execute at @e[tag=hot{i},distance=..90] as @a[distance=..{radius},gamemode=survival] run damage @s {4+i//2} minecraft:magic')
 phase(burst,f'kill @e[tag=hot{i}]')
 phase(burst+1,f'execute if score @s bell matches ..{half} run scoreboard players set #phase{i} bell {delay-32}')
 phase(f'{burst+2}..',f'scoreboard players set #phase{i} bell 0')
 fn(f'pulse{i}','\n'.join(lines))
 if i!=7:
  weather+=run(f'as @a[gamemode=survival] at @s if dimension {dim} unless entity @e[tag=court{i},distance=..32] unless entity @e[tag=port{i},distance=..10]',f'function sol:weather{i}')
  w=read('sun').replace('Nắng xé da • Nấp dưới mái hoặc đặt khối trên đầu!', ['Nắng • nấp mái','Mưa axit • vào vòm','Bụi đỏ • tìm mái','Sét • nấp cầu','Bụi vành • vào hầm','Băng • tìm mái','Áp suất • tìm mái','','Lửa • nấp mái'][i])
  if i in [2,3,4,5,6]:w=w.replace('damage @s 2 minecraft:in_fire','effect give @s '+{2:'blindness',3:'levitation',4:'mining_fatigue',5:'slowness',6:'weakness'}[i]+' 3 0 true')
  w=w.replace('execute positioned over motion_blocking store result score @s xx run data get entity @s Pos[1]', 'scoreboard players set @s xx -500\nexecute positioned over motion_blocking positioned ~ ~-3 ~ if entity @s[dy=-384] run scoreboard players set @s xx 500')
  fn('weather'+str(i),climate95(i,w))
for i,typ in [(0,"cataclysm:amethyst_crab"),(2,"cataclysm:ignited_revenant"),(6,"cataclysm:coralssus")]:
 k=f"side{i}"
 path=root/f"function/{k}.mcfunction"
 sidebody=path.read_text(encoding="utf8")
 path.write_text(sidebody+run(f"unless entity @e[tag=exile{i},distance=..64] positioned ~5 ~ ~",spawn(typ,"exile"+str(i))),encoding="utf8")
 event("exile"+str(i),typ,dims[i],run(f"if dimension {dims[i]}","give @s "+["diamond 3","golden_apple 3","netherite_scrap 1","emerald 8","emerald 8","emerald 8","heart_of_the_sea"][i]))
if '--vertical' in sys.argv or temples:
 exec((R/'vertical.py').read_text(encoding='utf8'))
 vertical()
if temples:links97()
fn('touch',touch+'data remove entity @s interaction')
fn('locate',locate);fn('scan',scan);fn('menu',menu+'scoreboard players set @s tdmenu 0')
fn('second','''scoreboard players set #time bell 0
scoreboard players add #gust bell 1
execute if score #gust bell matches 16.. run scoreboard players set #gust bell 1
effect give @a[scores={race=2}] slow_falling 3 0 true
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s haste 4 1 true
execute as @a[scores={race=4}] at @s if dimension sol:bang run effect give @s resistance 3 0 true
execute as @a[scores={race=4},gamemode=survival] at @s if block ~ ~ ~ fire run damage @s 2 minecraft:in_fire
execute as @a[scores={race=6}] at @s if block ~ ~ ~ water run effect give @s dolphins_grace 3 0 true
'''+weather)
fn('load',load+'scoreboard objectives add transit dummy\nscoreboard objectives add dial dummy\nscoreboard objectives add prevdial dummy')
fn('tick',read('tick').replace('scoreboard players enable @a tdmenu','scoreboard players enable @a choice\nscoreboard players enable @a tdmenu').replace('execute in sol:thuy as @e[tag=keeper,type=awakened:overseer,limit=1] at @s run function sol:pulse',stages+travel+pulses))
wr(ov/'config/ftbquests/quests/chapters/eclip.snbt',js(dict(id='6110000000000001',group='',filename='eclip',title='VIII • Tiếng chuông',quests=quests)))
if temples:final97()
m=json.loads((R/'pack/manifest.json').read_text(encoding='utf8'))
m.update(name='Thái Dương • Nhật thực',version='0.9.6-alpha' if '--vertical' in sys.argv else '0.9.5-alpha')
if temples:m['version']='0.9.7-alpha'
if wild:
 exec((R/'wild.py').read_text(encoding='utf8'))
 m['version']='0.9.8-alpha'
 m['name']='Throne Of Sol'
 wr(dp/'pack.mcmeta',js(dict(pack=dict(pack_format=48,description=m['name']+' • VIII'))))
 shutil.copyfile(R/'ThroneOfSol/icon.png',dp/'pack.png')
 for icon in ['icon.png','icon.gif']:
  shutil.copyfile(R/'ThroneOfSol'/icon,ov/icon)
 for project,file in [(245755,10031522),(531761,10032224)]:
  m['files'].append(dict(projectID=project,fileID=file,required=True))
if crown:exec((R/'crown99.py').read_text(encoding='utf-8-sig'))
excluded_pids={1495375,225608,1304607} if crown else {1304607}
m['files']=[f for f in m['files'] if f['projectID'] not in excluded_pids]
extra_root_links=''
if crown:
 root_mf=json.loads((R.parent/'manifest.json').read_text(encoding='utf8'))['files']
 root_lis=re.findall(r'<li>.*?</li>', (R.parent/'modlist.html').read_text(encoding='utf8'))
 seen_pids={f['projectID'] for f in m['files']}
 for idx_r,rf in enumerate(root_mf):
  pid_r=rf['projectID']
  if pid_r not in seen_pids and pid_r not in excluded_pids:
   m['files'].append(rf);seen_pids.add(pid_r)
   if idx_r<len(root_lis):extra_root_links+=root_lis[idx_r]
 latest_fids={1565092:10256760,419699:9608861,348521:10271212,532610:9215303,1750057:10265851,938917:9216447}
 for entry_m in m['files']:
  if entry_m['projectID'] in latest_fids:entry_m['fileID']=latest_fids[entry_m['projectID']]
else:
 m['files']+= [f for f in json.loads((R.parent/'manifest.json').read_text())['files'] if f['fileID'] in [8931182,8345326]]
wr(out/'manifest.json',js(m))
html=(R/'pack/modlist.html').read_text(encoding='utf8')
if crown:
 html=re.sub(r'<li>[^<]*<a [^>]*5830452.*?</li>','',html).replace('</ul>',links99+extra_root_links+'</ul>')
 for old_f,new_f in [('6785734','9215303'),('10176568','10265851'),('10179623','10256760'),('8492726','9608861')]:
  html=html.replace('/files/'+old_f,'/files/'+new_f)
if wild:html=html.replace('<ul>','<title>Throne Of Sol</title><h1>Throne Of Sol</h1><img src="overrides/icon.gif" width="184" alt="Throne Of Sol"><ul>').replace('</ul>',''.join(f'<li><a href="https://www.curseforge.com/minecraft/mc-mods/{slug}/files/{fid}">{slug} {fid}</a></li>' for slug,fid in [('waystones',10031522),('balm',10032224)])+'</ul>')
wr(out/'modlist.html',re.sub('<li>[^<]*<a [^>]*8671097.*?</li>','',html).replace('</ul>','</ul>' if crown else ''.join(f'<li><a href="https://www.curseforge.com/minecraft/mc-mods/{slug}/files/{fid}">{slug} {fid}</a></li>' for slug,fid in [('lendercataclysm',8931182),('lionfish-api',8345326)])+'</ul>'))
core_cfg_path=R/'curseforge_core.json'
core_cfg=json.loads(core_cfg_path.read_text(encoding='utf8')) if core_cfg_path.exists() else {}
core_ready=crown and isinstance(core_cfg.get('projectID'),int) and isinstance(core_cfg.get('fileID'),int)
if core_ready:
 if (ov/'mods/solrpg.jar').exists():(ov/'mods/solrpg.jar').unlink()
else:
 (ov/'mods').mkdir(exist_ok=True,parents=True)
 shutil.copy(R/'pack/overrides/mods/solrpg.jar',ov/'mods')
assert len(m['files'])==(87 if crown else 17 if wild else 15) and len({f['projectID'] for f in m['files']})==len(m['files'])
if crown:
 from rpg99 import integrate
 integrate(R,out)
 from questhub import apply as quest_interface
 quest_interface(out)
 from landscape.preview import apply_data
 apply_data(out,ov)
 from conquest import build as conquest_build
 conquest_build(out)
 from gallery5 import build as export_v4
 export_v4(out)
for f in root.rglob('*.mcfunction'):
 for t in re.findall(r'function sol:([a-z_0-9/]+)',f.read_text(encoding='utf8')):assert (root/f'function/{t}.mcfunction').exists(),t
print(len(quests),len(list(root.rglob('*.mcfunction'))))











