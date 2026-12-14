# Three controls at the old answer plinths. Each transition is compiled into its
# own function so two state changes cannot cascade in the same click.
fauna=[
 [('armadillo','Tê tê đá xám'),('silverfish','Mọt hố va chạm')],
 [('strider','Sải chân lưu huỳnh'),('magma_cube','Bọt lưu huỳnh')],
 [('rabbit','Thỏ bụi đỏ'),('husk','Kẻ lạc bão')],
 [('allay','Linh hồn điện tích'),('breeze','Xoáy đỏ')],
 [('parrot','Vẹt vườn tím'),('shulker','Vỏ đá vành ngoài')],
 [('goat','Dê cực quang'),('stray','Lính đêm dài')],
 [('bat','Dơi tầng sâu'),('bogged','Kẻ giữ áp')],
 [('bee','Ong rừng cổ'),('spider','Nhện rễ già')]]
devices=[
 ('Gương tây/Thu sáng/Gương đông','Chiếu vào cả hai gương rồi thu sáng.','Mỗi gương cần quay hai nấc.','Gương quá nấc quay về tối.'),
 ('Ống dẫn/Van xả/Bộ lọc','Nối ống trước khi nạp lọc.','Nạp lọc hai lần, áp suất tăng mỗi lần.','Xả đúng lúc đủ hai vạch.'),
 ('Cờ đỏ/Bơm nước/Cờ trắng','Chạm máy khoan cạnh bia giếng sau khi đọc đủ ba dấu.','Bão đến từ đông, theo cờ trắng rồi cờ đỏ.','Chạm bơm sau khi thu băng và dò đúng cờ.'),
 ('Cột tây/Cột giữa/Cột đông','Thắp cả ba cột thu sét.','Cột giữa đảo cả ba mạch.','Hai cột ngoài đảo chính nó và cột giữa. Ban đầu cột giữa sáng.'),
 ('Vành ngoài/Khớp vòng/Vành trong','Đưa cả hai vạch về số 0.','Vành ngoài kéo cả vành trong thêm một nấc.','Mỗi vòng có bốn nấc. Chạm khớp khi trùng.'),
 ('Đêm cực/Thiên cầu/Bình minh','Tích hai lần bình minh để tan băng.','Thiên cầu chỉ xoay khi hai ô đã tan.','Sau khi xoay hãy trả ánh sáng cho đêm cực.'),
 ('Cửa tây/Cân áp/Cửa đông','Quan sát luồng gió ở sân.','Mở cửa đón gió tây rồi đón gió đông.','Chỉ cân áp trong khoảng lặng.'),
 ('Gieo hạt/Kênh nước/Thu quả','Mở dòng nước trước mùa gieo.','Gieo rồi tưới lần nữa để cây ra hoa.','Thu quả khi tán lá nở hồng.')]
for n,(labels,*hints) in enumerate(devices):stories[n]=(*(stories[n][:3] if crown else hints),labels,0,stories[n][5])

def console95(i):
 for j in range(3):
  x=(j-1)*10
  put(x,1,-59,['tinted_glass','waxed_copper_grate','chiseled_red_sandstone','waxed_cut_copper','purpur_block','blue_ice','dark_prismarine','chiseled_stone_bricks'][i])
  for u in (-2,2):
   put(x+u,1,-60,wall);put(x+u,2,-60,lan)
  put(x,0,-58,glow)
 if i in (0,1,6):
  for z in (-37,-20):
   for s in (-1,1):
    x=8*s
    box(x-2,-1,z-2,x+2,-1,z+2,brick)
    for u in (-2,2):
     box(x+u,-5,z-2,x+u,-2,z-2,wall)
    if i==1:
     put(x,-5,z,'waxed_copper_grate');put(x,-4,z,'lantern')
    if i==6:box(x-2,-5,z-2,x-2,-2,z+2,pane)
 if i==1:
  for x,z in [(-32,-13),(33,-28),(-38,-43),(47,-8)]:
   put(x+1,-12 if z==-43 else -6,z,'waxed_copper_grate')
 if i==2:put(-37,-12,-43,'packed_ice')
 if i==5:
  for x in (-4,4):box(x,1,-62,x,4,-62,'blue_ice')
 if i==7:
  for x in (-6,6):box(x,0,-64,x,0,-60,'dirt')
 if i==0:
  for x in (-9,9):box(x-2,5,-90,x+2,5,-86,'tinted_glass')

def transition(i,v,j):
 if i==0:
  if j==1:return -1 if v==8 else v
  return (v+3)%9 if j==0 else v//3*3+(v+1)%3
 if i==1:return ({0:1},{3:-1,2:1},{1:2,2:3,3:1})[j].get(v,v)
 if i==2:return [{1:2},{2:-1},{0:1}][j].get(v,v)
 if i==3:
  w=v^(3,7,6)[j]
  return -1 if w==7 else w
 if i==4:return ((v//4+1)%4*4+(v+1)%4) if j==0 else v//4*4+(v+1)%4 if j==2 else -1 if v==0 else v
 if i==5:return [{3:-1,1:0,2:1},{2:3},{0:1,1:2}][j].get(v,v)
 if i==6:return [{0:1},{2:-1},{1:2}][j].get(v,v)
 return [{1:2},{0:1,2:3},{3:-1}][j].get(v,v)

initial=[0,0,0,2,9,0,0,0]
count=[9,4,3,7,16,4,3,4]
def trial95(i):
 x=1600 if i==7 else 0;y=levels[i]
 anchor=f'positioned {x} {y} 0'
 if i==2:
  hit('drill',run('if dimension sol:hoa if score @s td matches 28 positioned 0 80 0 if block ~-37 ~-12 ~-43 packed_ice','function sol:drill'))
  fn('drill','setblock ~-37 ~-12 ~-43 blue_ice\ngive @s solrpg:mars_ice_core\nplaysound minecraft:block.glass.break master @s ~-37 ~-11 ~-43\n'+tell('Đã lấy lõi băng. Theo cờ trắng rồi cờ đỏ.'))
 if i==1:
  hit('vent',run('if dimension sol:kim if score @s td matches 19','effect give @s resistance 5 0 true')+run('if dimension sol:kim if score @s td matches 19','effect clear @s poison'))
 for v in range(count[i]):
  h=[f'Gương tây {v//3}/2 • Đông {v%3}/2',('Chưa nối','Ống kín','Áp 1','Áp 2')[v%4],f'Cờ {v}/2',f'Mạch tây → đông   {v:03b}',f'Ngoài {v//4} • Trong {v%4}',('Đóng băng','Tan một ô','Tan hai ô','Đã xoay')[v%4],f'Cửa gió {v}/2',('Đất khô','Có nước','Đã gieo','Nở hoa')[v%4]][i]
  status=f'scoreboard players set @s dial {v}\n'+tell(h)+'\n'
  def visual(cmd):
   nonlocal status
   status+=run(anchor,cmd)
  if i in (0,4):
   m=3 if i==0 else 4
   for u,p in [(-10,v//m),(10,v%m)]:
    for k in range(m):visual(f'setblock ~{u+k-1} ~0 ~-61 '+('sea_lantern' if p==k else 'obsidian'))
    if i==0:
     visual(f'fill ~{u-2} ~5 ~-56 ~{u+2} ~5 ~-53 air')
     visual(f'fill ~{u-2+p*2} ~5 ~-56 ~{u-1+p*2} ~5 ~-53 tinted_glass')
  if i==1:
   for k in range(3):visual(f'setblock ~{k-1} ~0 ~-61 '+('shroomlight' if k<v else 'blackstone'))
  if i==3:
   for j in range(3):visual(f'setblock ~{(j-1)*10} ~1 ~-59 '+('ochre_froglight' if v&(4>>j) else 'blackstone'))
  if i==5:
   for j,u in enumerate((-4,4)):visual(f'fill ~{u} ~1 ~-62 ~{u} ~4 ~-62 '+('air' if v>j else 'blue_ice'))
  if i==7 and v:
   for u in (-6,6):
    visual(f'fill ~{u} ~0 ~-64 ~{u} ~0 ~-60 water')
    if v>1:visual(f'setblock ~{u} ~1 ~-62 lily_pad')
    if v==3:
     visual(f'fill ~{u+1} ~1 ~-62 ~{u+1} ~4 ~-62 cherry_log')
     visual(f'fill ~{u-1} ~5 ~-64 ~{u+3} ~6 ~-60 cherry_leaves[persistent=true]')
  fn(f'device/{i}_{v}',status)
 for j in range(3):
  body='scoreboard players operation @s prevdial = @s dial\n'
  cond=''
  if i==6:
   cond=' if score #gust bell matches '+['1..5','11..15','6..10'][j]
   body+=run('unless'+cond[3:],tell('Sai nhịp gió. Đợi tín hiệu tiếp theo.'))
  if i==2 and j==1:
   cond=' unless block ~-37 ~-12 ~-43 packed_ice'
   body+=run(anchor+' if block ~-37 ~-12 ~-43 packed_ice',tell('Chưa khai thác băng cạnh bia dưới giếng.'))
  for v in range(count[i]):
   w=transition(i,v,j)
   body+=run(f'{anchor} if score @s prevdial matches {v}'+cond,'function sol:'+ (f'finish/{i}' if w<0 else f'device/{i}_{w}'))
  fn(f'operate/{i}_{j}',body)
  hit(f'ans{i}_{j}',run(f'if score @s td matches ..{10*i+7}',tell('Tìm đủ ba dấu trước.'))+run(f'if dimension {dims[i]} if score @s td matches {10*i+8}',f'function sol:operate/{i}_{j}'))
 reward=['effect give @s fire_resistance 45 0 true','effect give @s regeneration 20 0 true','setblock ~-8 ~1 ~-60 water_cauldron[level=3]','effect give @s slow_falling 60 0 true','effect give @s speed 50 0 true','fill ~-4 ~0 ~-62 ~4 ~0 ~-62 sea_lantern','effect give @s resistance 60 0 true','give @s golden_carrot 16'][i]
 fn(f'finish/{i}',reward+'\nplaysound minecraft:block.beacon.activate master @s\nfunction sol:unlock'+str(i))

def climate95(i,base):
 if i==0:return base
 if i==1:
  w='scoreboard players add @s heat 1\n'
  for x,y,z in [(-32,-5,-13),(33,-5,-28),(-38,-11,-43),(47,-5,-8),(-8,-5,-37),(8,-5,-37),(-8,-5,-20),(8,-5,-20)]:
   w+=run(f'positioned {x} {80+y} {z} if entity @s[distance=..5]','scoreboard players set @s heat 0')
  return w+run('if score @s heat matches 10..',tell('Khí axit • tới trạm đồng hoặc bia gần nhất.'))+run('if score @s heat matches 20..','damage @s 2 minecraft:magic')+run('if score @s heat matches 20..','scoreboard players set @s heat 14')
 if i==2:return run('if score #gust bell matches 6..10','particle minecraft:ash ~ ~1 ~ 4 2 4 0.1 70')+run('if score #gust bell matches 7..9','effect give @s blindness 2 0 true')
 if i==3:return wind95(0)+'effect give @s slow_falling 3 0 true\n'
 if i==4:return run('if block ~ ~-1 ~ quartz_bricks','effect give @s speed 3 0 true')
 if i==5:return run('if entity @s[x=1,dx=94]','effect give @s slowness 2 0 true')+run('if entity @s[x=-95,dx=94]','effect give @s speed 2 0 true')
 if i==6:return wind95(1)+run('if entity @s[y=-64,dy=110]','effect give @s weakness 2 0 true')+run('if entity @s[y=-64,dy=95]','effect give @s slowness 2 0 true')
 return base

def wind95(sea):
 w=''
 for a,s,msg in [('1..5',1,'Gió tây →'),('6..10',-1,'← Gió đông'),('11..15',0,'Gió lặng')]:
  c='if score #gust bell matches '+a
  w+=run(c,'title @s actionbar '+js(dict(text=msg,color='aqua')))
  if not s:continue
  w+=run(c,f'particle minecraft:cloud ~{-s*2} ~1 ~ {s} 0 0 0.2 0')
  # Move only into clear space over a solid floor. Walls stop the current.
  w+=run(c+f' if block ~{-s} ~1 ~ air if block ~{s} ~ ~ air if block ~{s} ~1 ~ air unless block ~{s} ~-1 ~ air',f'tp @s ~{s*.65} ~ ~')
 return w

def boss95(i,delay,burst,phase):
 if i==0:
  phase(delay,'execute positioned 0 80 0 run fill ~-11 ~5 ~-90 ~11 ~5 ~-86 air replace tinted_glass')
  phase(burst,'execute positioned 0 80 0 run fill ~-2 ~5 ~-83 ~2 ~5 ~-80 tinted_glass')
 elif i==1:
  phase(delay,'particle minecraft:spore_blossom_air ~ ~1 ~ 6 2 6 0.1 120')
  phase(burst,'effect give @a[distance=..6,gamemode=survival] poison 4 0 true')
 elif i==2:phase(delay,'effect give @a[distance=..24,gamemode=survival] blindness 2 0 true')
 elif i==3:phase(delay,'effect give @a[distance=..9,gamemode=survival] levitation 1 1 true')
 elif i==4:
  phase(delay,'scoreboard players add #zone bell 1')
  phase(delay,'execute if score #zone bell matches 7.. run scoreboard players set #zone bell 1')
  for j in range(6):
   a=(j+.5)*pi/3
   c=f'execute if score #zone bell matches {j+1} positioned {44+round(12*cos(a))} 63 {-136+round(12*sin(a))} '
   phase(f'{delay}..{burst-1}',c+'run particle minecraft:witch ~ ~ ~ 3 0.6 3 0.1 40')
   phase(burst,c+'as @a[distance=..6,gamemode=survival] run damage @s 4 minecraft:magic')
 elif i==5:phase(delay,'effect give @a[distance=..8,gamemode=survival] slowness 2 1 true')
 elif i==6:
  phase(delay,'particle minecraft:cloud ~ ~1 ~ 5 1 5 0.2 80')
  phase(burst,'effect give @a[distance=6..22,gamemode=survival] levitation 1 0 true')
 elif i==7:phase(delay,'effect give @a[distance=..6,gamemode=survival] slowness 2 2 true')


