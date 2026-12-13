from pathlib import Path as P
import json,re,zipfile,tomllib,shutil
out=P('pack')
cfg=out/'overrides/config'
dp=cfg/'paxi/datapacks/sol'
d=dp/'data/sol'
def write(p,s):
 p.parent.mkdir(parents=True,exist_ok=True)
 p.write_text(s.strip()+'\n',encoding='utf8')
def js(x):return json.dumps(x,ensure_ascii=False)
def fn(n,s):write(d/f'function/{n}.mcfunction',s)
def say(s):return 'tellraw @s '+js(dict(text=s,color='gold'))
def grant(n):return 'advancement grant @s only sol:'+n
def run(c,r):return 'execute '+c+' run '+r+'\n'
def stand(x,z,s,tag):
 return f"""summon text_display ~{x} ~2.4 ~{z} {{Tags:["td"],alignment:"center",background:1073741824,billboard:"center",text:'{js(dict(text=s,color="gold"))}'}}
summon interaction ~{x} ~1 ~{z} {{Tags:["td","{tag}"],width:1.4f,height:1.5f,response:1b}}
"""
def adv(n,trigger='impossible',c={},reward=None):
 a=dict(criteria=dict(done=dict(trigger='minecraft:'+trigger,conditions=c)))
 if reward:a['rewards']=dict(function='sol:'+reward)
 write(d/f'advancement/{n}.json',js(a))
write(dp/'pack.mcmeta',js(dict(pack=dict(pack_format=48,description='Tro Tàn • Lò chuông'))))
for k in ('load','tick'):write(dp/f'data/minecraft/tags/function/{k}.json',js(dict(values=['sol:'+k])))
mer='sol:thuy'
write(d/'dimension/thuy.json',js(dict(type=mer,generator=dict(type='minecraft:noise',settings='minecraft:overworld',biome_source=dict(type='minecraft:fixed',biome='minecraft:eroded_badlands')))))
write(d/'dimension_type/thuy.json',js(dict(ultrawarm=True,natural=False,piglin_safe=False,respawn_anchor_works=False,bed_works=False,has_raids=False,has_skylight=True,has_ceiling=False,coordinate_scale=1.0,ambient_light=0.15,fixed_time=6000,min_y=-64,height=384,logical_height=384,infiniburn='#minecraft:infiniburn_overworld',effects='minecraft:overworld',monster_spawn_block_light_limit=0,monster_spawn_light_level=0)))
ow='minecraft:overworld'
sites=[('hub',0,0,15),('ruin',384,128,10),('port',0,0,8),('inn',72,24,8),('kiln',144,-24,10),('mine',216,16,9),('court',304,0,21),('oasis',112,88,7)]
load=''.join('scoreboard objectives add '+n+' '+kind+'\n' for n,kind in [('td','dummy'),('race','dummy'),('nav','dummy'),('xx','dummy'),('zz','dummy'),('heat','dummy'),('tdmenu','trigger'),('bell','dummy'),('use_td','minecraft.used:minecraft.carrot_on_a_stick')])
init=''
ready=''
for i,(name,x,z,r) in enumerate(sites):
 dim=ow if i<2 else mer
 load+=run(f'unless score #{name} td matches 1 in {dim}',f'forceload add {x-r-2} {z-r-2} {x+r+2} {z+r+2}')
 checks=' '.join(f'if loaded {x+u} 80 {z+v}' for u in (-r-2,0,r+2) for v in (-r-2,0,r+2))
 init+=run(f'unless score #{name} td matches 1 in {dim} {checks} positioned {x} 0 {z} positioned over motion_blocking_no_leaves positioned ~ ~-1 ~',f'function sol:build/{name}')
 ready+=f'if score #{name} td matches 1 '
 s=f'''fill ~-{r} ~-5 ~-{r} ~{r} ~ ~{r} tuff_bricks
fill ~-{r} ~1 ~-{r} ~{r} ~15 ~{r} air
fill ~-{r} ~ ~-{r} ~{r} ~ ~{r} polished_tuff
summon marker ~ ~1 ~ {{Tags:["td","{name}"]}}
'''
 def block(x,y,z,b):
  global s
  s+=f'setblock ~{x} ~{y} ~{z} {b}\n'
 def box(a,b,c,e,f,g,t):
  global s
  s+=f'fill ~{a} ~{b} ~{c} ~{e} ~{f} ~{g} {t}\n'
 def station(x,z,label,t,b='chiseled_bookshelf'):
  global s
  block(x,1,z,b)
  s+=stand(x,z,label,t)
 def arch(a,z,h,w):
  for j in [-1,1]:
   u=a+j*w
   box(u,1,z,u,h,z,'deepslate_tile_wall')
   block(u,h+1,z,'chiseled_tuff')
   block(u-j,h,z,'polished_blackstone_bricks')
   block(u-j,h-1,z,'lantern[hanging=true]')
  box(a-w+1,h+1,z,a+w-1,h+1,z,'deepslate_tiles')
  block(a,h+2,z,'gilded_blackstone')
 for u in [-r+1,r-1]:
  for v in [-r+1,r-1]:
   box(u,1,v,u,3,v,'mud_brick_wall')
   block(u,4,v,'lantern')
 if name=='hub':
  for z0 in range(-12,13,4):arch(0,z0,6,5)
  for j in range(-5,6):
   h=9-abs(j)//2
   box(j,h,-13,j,h,13,'deepslate_tiles')
  box(-2,0,-14,2,0,14,'calcite')
  box(-1,1,9,1,1,11,'red_carpet')
  for j in range(8):
   u,v=(-7 if j<4 else 7),-9+j%4*6
   block(u,1,v,'polished_blackstone')
   block(u,2,v,'ochre_froglight' if not j else 'gray_stained_glass')
   s+=f"""summon text_display ~{u} ~3 ~{v} {{alignment:"center",background:1073741824,billboard:"center",text:'"{["I • Thủy","II • Kim","III • Hỏa","IV • Mộc","V • Thổ","VI • Thiên Vương","VII • Hải Vương","VIII • Đất"][j]}"'}}\n"""
  s+='summon villager ~ ~1 ~-3 {Invulnerable:1b,NoAI:1b,Silent:1b,CustomName:\'{"text":"Hộ Vệ Dẫn Đường"}\',CustomNameVisible:1b}\n'
  s+=stand(0,-2,'Chạm để nhận lời','guide')
  station(-3,0,'Bàn tập','train','smithing_table')
  station(3,0,'Hồi âm','archive','lectern')
  block(3,1,4,'ender_chest')
  block(-3,1,4,'crafting_table')
  arch(0,-13,4,2)
  box(-1,1,-13,1,4,-13,'orange_stained_glass')
  s+=stand(0,-12,'I • Sao Thủy','gate')
  s+='setworldspawn ~ ~1 ~6 180\n'
 elif name=='ruin':
  for j in (-6,6):
   arch(j,-5,5,2)
   box(j,1,5,j,7,5,'cracked_deepslate_bricks')
   block(j,8,5,'soul_campfire')
  station(0,0,'Gõ cửa hầm tro','call','lodestone')
 elif name in ['port','inn','oasis']:
  for j in (-4,4):arch(0,j,4,4)
  for j in range(-5,6):box(-5,6-abs(j)//3,j,5,6-abs(j)//3,j,'orange_terracotta' if j%2 else 'red_sandstone')
  if name=='port':station(0,-3,'Về Tu viện','back','lodestone')
  if name=='inn':
   s+='summon villager ~-2 ~1 ~-2 {NoAI:1b,Invulnerable:1b}\n'
   station(0,0,'Sổ người trú nắng','trace1','lectern')
   for j in [-3,3]:box(j,1,1,j,1,3,'hay_block')
  if name=='oasis':station(0,0,'Hòm người đưa thư','side','barrel')
 elif name=='kiln':
  for j in [-5,0,5]:
   h=9-abs(j)
   box(j-1,1,-4,j+1,h,-2,'bricks')
   block(j,h+1,-3,'campfire')
   block(j,1,-2,'blast_furnace[lit=true,facing=south]')
  station(0,2,'Khuôn chuông nứt','trace2','anvil')
 elif name=='mine':
  for j in range(5):
   box(-2,-j,-6+j,2,1,7,'air')
   box(-2,-j,-6+j,2,-j,-6+j,'cut_red_sandstone')
  box(-3,-5,-1,3,-5,7,'copper_block')
  box(-3,1,-1,3,1,7,'dark_oak_planks')
  s+=stand(0,5,'Vết khắc dưới giếng','trace3').replace('~2.4','~-2.6').replace('~1 ~5','~-4 ~5')
  block(0,-4,5,'sea_lantern')
 elif name=='court':
  for j in range(-15,16,5):
   arch(j,-17,5,2)
   for u in [-18,18]:box(u,1,j,u,4+abs(j)//3,j,'cut_copper')
  for u,label in enumerate(['Đồng','Sắt','Vàng']):station(-12,5*u-5,label,'answer'+str(u),['copper_block','iron_block','gold_block'][u])
  station(14,0,'Về Tu viện','back','lodestone')
  for u in (-8,8):box(u,0,-16,u,0,16,'shroomlight')
 # stair to ground
 for j in range(1,9):
  box(-1,1-j,r,1,1-j,r,'polished_tuff')
  box(-1,1-j,r+1,1,1-j,r+1,'ladder[facing=south]')
 s+=f'scoreboard players set #{name} td 1\n'
 fn('build/'+name,s)
fn('load',load+'scoreboard players set #k td 384\nscoreboard players set #l td 128')
fn('setup',init+run(ready.strip(),'scoreboard players set #ready td 1'))

quests=[
('Lời thề dưới mái đen','Chọn tộc rồi chạm người dẫn đường. Nhận balô da, 8 bánh và 16 đuốc ở đây.','backpack',8),
('Học giữ thế','Chạm bàn tập phía tây. Đọc sách Guard và Roll. Nhận kiếm và áo tại bàn.','iron_leggings',1),
('Hạt tro','Cầm ấn tay chính, chuột phải ngoài chế độ giao chiến. Đi về X384 Z128, gõ cửa hầm.','cooked_beef',4),
('Người đóng cửa','Hạ người giữ chìa tại phế tích. Về Tu viện X0 Z0, cầm chìa chạm cửa kính cam.','iron_ingot',4),
('Đất không bóng chiều','Từ mái trú Sao Thủy đi đến trạm X72 Z24. Mang khối che nắng.','sandstone',32),
('Nhà trú','Lật sổ rồi đến lò X144 Z−24.','golden_carrot',4),
('Lò câm','Chạm khuôn chuông rồi tìm giếng X216 Z16, xuống từ phía bắc.','iron_boots',1),
('Giếng đếm giờ','Đọc bia. Sang sân X304 Z0 chọn kim loại đã được gõ.','golden_apple',2),
('Chuông chính ngọ','Hạ Overseer trong sân. Rời điểm sáng trước lúc chuông dứt.','diamond',2),
('Miệng chuông','Mang huy hiệu về bằng trụ phía đông sân, mở Hồi âm.','iron_ingot',8),
('Thư lạc • Ngoại truyện','Tìm hòm ở mái phụ X112 Z88 Sao Thủy. Học Heal I, lắp passive để hưởng lợi khi parry hoặc né chuẩn.','emerald',5)]
rows=[]
for i,(title,desc,item,count) in enumerate(quests):
 adv('q'+str(i))
 uid=lambda k:f'{0x1200000000000000+k:016X}'
 rewards=[('sophisticatedbackpacks:backpack',1),('minecraft:bread',8),('minecraft:torch',16)] if not i else [('minecraft:'+item,count)]
 rows.append(js(dict(id=uid(i),title=title,description=[desc],x=float(4 if i==10 else (i%2)*2),y=float(5 if i==10 else i*1.5),dependencies=[uid(4 if i==10 else i-1)] if i else [],tasks=[dict(id=uid(100+i),type='advancement',advancement='sol:q'+str(i),criterion='')],rewards=[dict(id=uid(200+3*i+j),type='item',item=t,count=k) for j,(t,k) in enumerate(rewards)])))
write(cfg/'ftbquests/quests/chapters/mercury.snbt','{id:"6211122223333444",group:"",filename:"mercury",title:"I • Lò chuông",order_index:0,quests:['+',\n'.join(rows)+']}')
def progress(i):return f'scoreboard players set @s td {i+1}\n'+grant('q'+str(i))+'\n'
def menu(items):return 'tellraw @s '+js(['']+[dict(text=' ['+s+'] ',color='aqua',clickEvent=dict(action='run_command',value='/trigger tdmenu set '+str(k))) for k,s in items])
def tp(tag,dim,z=0):return f'execute in {dim} at @e[type=marker,tag={tag},limit=1] run tp @s ~ ~ ~{z} 180 0\n'
races=menu(enumerate(['Người','Điểu tộc','Người Lùn','Tộc Băng'],1))
navmenu=menu([(5,'Xin ấn'),(6,'Tắt dấu'),(7,'Xin chìa')])
fn('start',tp('hub',ow,6)+'''execute at @s run spawnpoint @s ~ ~ ~
scoreboard players set @s td 0
scoreboard players set @s race 0
scoreboard players set @s nav 0
scoreboard players enable @s tdmenu
'''+say('Chọn tộc trong chat rồi chạm Hộ Vệ. /trigger tdmenu để mở lại.')+'\n'+races)
seal='carrot_on_a_stick[custom_data={tdseal:1b},custom_name=\'{"text":"Ấn hạt tro","color":"gold"}\']'
key='tripwire_hook[custom_data={tdkey:1b},custom_name=\'{"text":"Chìa hầm tro"}\']'
def issue(it,tag):return run(f'unless items entity @s container.* minecraft:{it.split("[")[0]}[custom_data~{{{tag}:1b}}]','give @s '+it)
fn('seal',issue(seal,'tdseal')+navmenu)
fn('key',issue(key,'tdkey'))
fn('menu',run('if score @s race matches 0 if score @s tdmenu matches 1..4','scoreboard players operation @s race = @s tdmenu')+run('if score @s race matches 0',races)+run('if score @s race matches 1..',navmenu)+run('if score @s tdmenu matches 5 if score @s td matches 2..3','function sol:seal')+run('if score @s tdmenu matches 6','scoreboard players set @s nav 0')+run('if score @s tdmenu matches 7 if score @s td matches 4','function sol:key')+'scoreboard players set @s tdmenu 0')
def interact(n,body):
 fn('touch/'+n,body)
 global touches
 touches+=run(f'if entity @s[tag={n}] on target at @s',f'function sol:touch/{n}')
touches=''
interact('guide',run('if score @s race matches 0',races)+run('if score @s race matches 1.. if score @s td matches 0','function sol:vow')+navmenu)
fn('vow',progress(0)+say('Dẫn Đường • Chuông im, người ngoài mỏ sẽ chết giữa trưa. Mang tiếng chuông về đây. Ta sẽ giữ hộ. Nhận đồ trong FTB rồi chạm bàn tập.'))
interact('train',run('if score @s td matches 1','function sol:learn'))
fn('learn',progress(1)+'''give @s iron_sword
give @s iron_chestplate
give @s iron_pickaxe
give @s oak_planks 48
give @s epicfight:skillbook[epicfight:skill="epicfight:guard"]
give @s epicfight:skillbook[epicfight:skill="epicfight:roll"]
give @s epicfight:skillbook[epicfight:skill="epicfight:parrying"]
function sol:seal
'''+say('Đọc sách kỹ năng. Cầm ấn tay chính rồi nhấp phải.'))
fn('locate',run('if dimension minecraft:overworld unless entity @e[type=marker,tag=ruin]',say('Chưa tìm được hầm. Ấn vẫn còn.'))+run('unless dimension minecraft:overworld',say('Ấn chỉ nghe tiếng đất quê nhà.'))+run('if dimension minecraft:overworld if score @s td matches 2..3 if items entity @s weapon.mainhand carrot_on_a_stick[custom_data~{tdseal:1b}] at @e[tag=ruin,type=marker,limit=1] if entity @e[tag=call,type=interaction,distance=..2]','function sol:found'))
fn('found','''item replace entity @s weapon.mainhand with air
scoreboard players set @s nav 1
'''+progress(2)+say('Tìm trụ đá giữa tàn tích. /trigger tdmenu để tắt hoặc xin lại.'))
fn('nav','''execute store result score @s xx run data get entity @s Pos[0]
execute store result score @s zz run data get entity @s Pos[2]
scoreboard players operation @s xx -= #k td
scoreboard players operation @s zz -= #l td
scoreboard players operation @s xx *= @s xx
scoreboard players operation @s zz *= @s zz
scoreboard players operation @s xx += @s zz
scoreboard players operation @s zz = @s xx
scoreboard players set #two td 2
scoreboard players set #r td 512
'''+('''scoreboard players operation @s zz = @s xx
scoreboard players operation @s zz /= #r td
scoreboard players operation #r td += @s zz
scoreboard players operation #r td /= #two td
scoreboard players add #r td 1
'''*10)+'''scoreboard players remove #r td 1
title @s actionbar [{"text":"Hầm tro • X384 Z128 • ngang ≈ ","color":"gold"},{"score":{"name":"#r","objective":"td"}},{"text":" m"}]
execute if score #r td matches 61.. positioned ~ ~1.4 ~ facing 384 ~ 128 positioned ^ ^ ^4 run particle minecraft:end_rod ~ ~ ~ 0.08 0.08 0.08 0 6 force @s
'''+''.join(run('if score #r td matches ..60 at @e[type=marker,tag=ruin,limit=1]',f'particle minecraft:flame ~ ~{i} ~ 0.07 0.3 0.07 0 4 force @s') for i in range(26)))
interact('call',run('if dimension minecraft:overworld if score @s td matches 3 unless entity @e[tag=keywarden,distance=..70]',"""summon vindicator ~4 ~ ~ {Tags:["keywarden"],PersistenceRequired:1b,CustomName:'{"text":"Người đóng cửa"}',Health:42f,attributes:[{id:"minecraft:generic.max_health",base:42d}]}"""))
for tag,typ,dim,q,distance in [('keywarden','minecraft:vindicator',ow,3,28),('keeper','awakened:overseer',mer,9,40)]:
 adv(tag,'player_killed_entity',dict(entity=dict(type=typ,nbt='{Tags:["'+tag+'"]}',location=dict(dimension=dim))),tag)
 fn(tag,'advancement revoke @s only sol:'+tag+'\n'+run(f'if dimension {dim} if score @s td matches {q} if entity @e[type=marker,tag={"ruin" if q==3 else "court"},distance=..{distance}]','function sol:win'+str(q)))
fn('win3',progress(3)+'scoreboard players set @s nav 0\nfunction sol:key\n'+say('Chìa đã về tay. Quay lại X0 Z0. Chạm cổng khi cầm chìa.'))
interact('gate',run('if dimension minecraft:overworld if score @s td matches 5..','function sol:travel')+run('if score @s td matches ..4 unless items entity @s weapon.mainhand tripwire_hook[custom_data~{tdkey:1b}]',say('Cửa còn khóa. Cầm chìa hầm tro.'))+run('if score @s td matches 4 if items entity @s weapon.mainhand tripwire_hook[custom_data~{tdkey:1b}]','function sol:open'))
fn('open','execute at @e[tag=hub,type=marker,limit=1] run fill ~-1 ~ ~-13 ~1 ~3 ~-13 cyan_stained_glass\nitem replace entity @s weapon.mainhand with air\n'+progress(4)+'function sol:travel')
fn('travel',tp('port',mer,2)+say('Trú dưới mái khi nắng dâng. Đi tới X72 Z24.'))
interact('back',tp('hub',ow,6))
lore=['Bà giữ sổ • Lúc nghe chuông, tôi thấy thợ đúc vẫn đang rót vàng. Đi tới X144 Z−24.','Khuôn nứt • Chuông sắt được treo sau khi vàng nguội. Tìm giếng X216 Z16.','Người câm khắc • Chỉ một tiếng, từ quả chuông đã treo. Sân X304 Z0. Chuông nào kêu?']
for i,line in enumerate(lore):
 fn('read'+str(i),progress(i+5))
 interact('trace'+str(i+1),run(f'if dimension sol:thuy if score @s td matches {i+5}',f'function sol:read{i}')+run(f'if score @s td matches {i+6}..',say(line))+run(f'if score @s td matches ..{i+4}',say('Lần theo dấu trước trong FTB.')))
for i in range(3):
 interact('answer'+str(i),run('if score @s td matches ..7',say('Thiếu dấu. Hãy xem sổ, khuôn và giếng.'))+run('if dimension sol:thuy if score @s td matches 8..9 unless entity @e[tag=keeper,distance=..90]','function sol:fight' if i==0 else say('Âm rỗng. Kim loại ấy đã treo lúc rót vàng chưa?')))
fn('fight',run('if score @s td matches 8','function sol:unlock')+'execute at @e[type=marker,tag=court,limit=1] run summon awakened:overseer ~ ~1 ~ {Tags:["keeper"],PersistenceRequired:1b}\nscoreboard players set #phase bell 0')
fn('unlock',progress(8))

fn('win9',progress(9)+'''give @s echo_shard[custom_data={tdbadge:1b},custom_name='{"text":"Huy hiệu I • Thủy"}']
give @s paper[custom_name='{"text":"Ta từng gửi một tiếng. Kẻ giữ hộ đã lấy cả lưỡi chuông."}']
execute in minecraft:overworld at @e[tag=hub,type=marker,limit=1] run setblock ~-7 ~1 ~-9 emerald_block
'''+say('Hộ Vệ • Ta từng gửi một tiếng. Kẻ giữ hộ đã lấy cả lưỡi chuông. Trụ đông đưa ngươi về.'))
interact('archive',run('if score @s td matches 10..',say('I • Ta từng gửi một tiếng. Kẻ giữ hộ đã lấy cả lưỡi chuông.'))+run('if score @s td matches 10','scoreboard players set @s td 11'))
interact('side',run('if score @s td matches 5.. unless entity @s[advancements={sol:q10=true}]','function sol:letter'))
fn('letter',grant('q10')+'\ngive @s epicfight:skillbook[epicfight:skill="dodge_parry_reward:heal1"]\n'+say('Mẹ ơi, trên đường về con đếm được hai cái bóng. Một cái vẫn ở ngoài trưa.'))
fn('touch',touches+'data remove entity @s interaction')


fn('pulse','''scoreboard players add #phase bell 1
execute if score #phase bell matches 85 at @a[distance=..32] run summon marker ~ ~ ~ {Tags:["flare"]}
execute if score #phase bell matches 85 run playsound block.bell.use master @a[distance=..35] ~ ~ ~ 2 0.6
execute if score #phase bell matches 85..119 at @e[tag=flare,distance=..45] run particle flame ~ ~0.3 ~ 1.4 0.1 1.4 0.02 38
execute if score #phase bell matches 120 at @e[tag=flare,distance=..45] as @a[distance=..3,gamemode=survival] run damage @s 5 minecraft:in_fire
execute if score #phase bell matches 120.. run kill @e[tag=flare]
execute if score #phase bell matches 120.. run scoreboard players set #phase bell 0''')
fn('sun','''execute store result score @s zz run data get entity @s Pos[1]
execute positioned over motion_blocking store result score @s xx run data get entity @s Pos[1]
scoreboard players add @s zz 1
execute if score @s xx > @s zz run scoreboard players set @s heat 0
execute unless score @s xx > @s zz run scoreboard players add @s heat 1
execute if score @s heat matches 12.. run title @s actionbar {"text":"Nắng xé da • Nấp dưới mái hoặc đặt khối trên đầu!","color":"red"}
execute if score @s heat matches 25.. run damage @s 2 minecraft:in_fire
execute if score @s heat matches 25.. run scoreboard players set @s heat 18''')
fn('second','''scoreboard players set #time bell 0
execute as @a[scores={race=2}] at @s run effect give @s slow_falling 3 0 true
execute as @a[scores={race=2},tag=!wing_set] run attribute @s minecraft:generic.max_health base set 16
tag @a[scores={race=2},tag=!wing_set] add wing_set
execute as @a[scores={race=3},tag=!reach_set] run attribute @s minecraft:player.block_interaction_range base set 3.5
tag @a[scores={race=3},tag=!reach_set] add reach_set
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s haste 4 1 true
execute as @a[scores={race=4}] at @s if biome ~ ~ ~ minecraft:snowy_plains run effect give @s resistance 3 0 true
execute as @a[scores={race=4},gamemode=survival] at @s if block ~ ~ ~ fire run damage @s 2 minecraft:in_fire
execute as @a[gamemode=survival] at @s if dimension sol:thuy unless entity @e[tag=court,distance=..31] run function sol:sun
execute as @a[scores={race=0}] run title @s actionbar {"text":"Mở chat • /trigger tdmenu"}''')
fn('tick','''execute unless score #ready td matches 1 run function sol:setup
execute unless score #ready td matches 1 run effect give @a resistance 5 4 true
execute if score #ready td matches 1 as @a at @s unless score @s td matches 0.. run function sol:start
scoreboard players enable @a tdmenu
execute as @a[scores={tdmenu=1..}] at @s run function sol:menu
execute as @a[scores={use_td=1..}] at @s run function sol:locate
scoreboard players reset @a[scores={use_td=1..}] use_td
execute as @a at @s as @e[type=interaction,distance=..7] if data entity @s interaction run function sol:touch
execute in sol:thuy as @e[tag=keeper,type=awakened:overseer,limit=1] at @s run function sol:pulse
scoreboard players add #time bell 1
execute if score #time bell matches 20.. run function sol:second
execute if score #time bell matches 5 run function sol:scan
execute if score #time bell matches 15 run function sol:scan''')
fn('scan','execute as @a[scores={nav=1}] at @s if dimension minecraft:overworld run function sol:nav')



base=P('.') if P('manifest.json').exists() else out
manifest=json.loads((base/'manifest.json').read_text())
links=dict((int(id),slug) for slug,id in re.findall(r'mc-mods/([^/]+)/files/(\d+)',(base/'modlist.html').read_text(encoding='utf8')))
pins=[10179623,9806453,8674792,6485740,8894736,8492726,10134835,10116940,9434081,8175609,8671097]
fs={e['fileID']:e['projectID'] for e in manifest['files']}
for pid,fid,slug in [(422301,10219337,'sophisticated-backpacks'),(618298,10157968,'sophisticated-core'),(225608,5830452,'worldedit')]:
 pins.append(fid);fs[fid]=pid;links[fid]=slug
manifest.update(name='Hồ Sơ Tro Tàn • Lò chuông (Sao Thủy)',version='0.7.0-slice.1',files=[dict(projectID=fs[f],fileID=f,required=True) for f in pins])
write(out/'manifest.json',json.dumps(manifest,ensure_ascii=False,indent=2))
urls=[f'https://www.curseforge.com/minecraft/mc-mods/{links[f]}/files/{f}' for f in pins]
write(out/'modlist.html','<!doctype html><meta charset=utf-8><ul>'+''.join(f'<li><a href="{u}">{links[f]} • {f}</a></li>' for u,f in zip(urls,pins))+'</ul>')
if P('Lab/mods').exists():
 info=[]
 for f in P('Lab/mods').glob('*.jar'):
  if f.name=='probe.jar':continue
  with zipfile.ZipFile(f) as z:
   meta=tomllib.loads(z.read('META-INF/neoforge.mods.toml').decode())
   deps=[r['modId'] for req in meta.get('dependencies',{}).values() for r in req if r.get('type')=='required']
   info.append(f'| {f.name} | {meta["license"]} | {", ".join(deps)} |')
 write(P('Phien-ban.md'),'# NeoForge 21.1.265 • MC Java 1.21.1 • Java 21\n\n| File thử cục bộ | License khai báo | Required trong TOML |\n|---|---|---|\n'+'\n'.join(info)+'\n\nChỉ phân phối ID qua manifest, không cấp lại quyền với JAR. Xem từng trang file và giấy phép dự án trước khi tái phân phối.\n\n'+'\n'.join(f'- [{links[f]} • {f}]({u})' for u,f in zip(urls,pins)))


