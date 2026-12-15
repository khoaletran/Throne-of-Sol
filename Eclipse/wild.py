# Executed after the campaign build. Use the same 20 district geometries without the dock transport.
def get98(key):return (root/f'function/{key}.mcfunction').read_text(encoding='utf8')
def keep98(key,*banned):return '\n'.join(l for l in get98(key).splitlines() if not any(b in l for b in banned))+'\n'
fn('load',get98('load')+'scoreboard objectives add district dummy\nscoreboard players set #size district 384')
second98=keep98('second','run function sol:rise/dock')
tick98=keep98('tick','run function sol:rise/build')
fn('tour',tell('Đi xa khỏi sân chính. Tìm tháp đèn có thang lên đảo hoặc xuống hầm. Không cần bệ dịch chuyển.'))
fn('touch',keep98('touch','tag=tosky','tag=todeep','tag=homesky','tag=homedeep'))
for i in deep97:
 fn('view97/'+str(i),tell('Tới sân và mở cửa sắt sau khi giải thiết bị.'))
 fn('touch/lobby'+str(i),tell('Theo thang đã mở lên mặt đất. Tầng đầu có thang tại Z−71, hai tầng sau ở Z−128.'))
 fn(f'shaft/resume{i}',"setblock 0 96 -71 ladder[facing=south]\n"+tell('Cửa mở ở Z−71. Bám thang xuống, rẽ sang phía đông ở chân thang.'))
 for j in range(4):
  fn(f'shaft/floor{i}_{j}',keep98(f'shaft/floor{i}_{j}','tp @s'))
  if j==3:break
  x=[3,-3,3][j]
  fn(f'shaft/pass{i}_{j}',f'setblock {x} {96+floors97[j]} -128 ladder[facing=south]\n'+get98(f'shaft/pass{i}_{j}')+tell(f'Thang mở tại X{x} Z−128. Bám thang và đi về phía nam khi chạm đáy.'))
  fn(f'touch/down{i}_{j}',get98(f'touch/down{i}_{j}')+f'execute if score @s depth97 matches {j+1}.. run '+tell(f'Thang đã mở ở X{x} Z−128.'))
# One rolled position per 384-block cell and dimension. The player must approach with
# the full footprint loaded. The save stores each decision before any stage runs.
fn('wild/cell',"""execute store result score #x district run data get entity @s Pos[0]
execute store result score #z district run data get entity @s Pos[2]
scoreboard players operation #x district /= #size district
scoreboard players operation #z district /= #size district
execute store result storage sol:field arg.x int 1 run scoreboard players get #x district
execute store result storage sol:field arg.z int 1 run scoreboard players get #z district
scoreboard players operation #x district *= #size district
scoreboard players operation #z district *= #size district
function sol:wild/roll with storage sol:field arg""")
cell='#$(d)_$(x)_$(z)'
fn('wild/roll',f"""$execute if score {cell} district matches 1 run return 0
$execute unless score {cell}x district matches 1.. store result score {cell}x district run random value 84..299
$execute unless score {cell}z district matches 1.. store result score {cell}z district run random value 84..299
$scoreboard players operation #x district += {cell}x district
$scoreboard players operation #z district += {cell}z district
execute if score #z district matches -319..319 if score #x district matches -319..319 run return 0
execute if dimension minecraft:overworld if score #z district matches -319..319 if score #x district matches 1280..1920 run return 0
execute store result storage sol:field arg.u int 1 run scoreboard players get #x district
execute store result storage sol:field arg.v int 1 run scoreboard players get #z district
function sol:wild/near with storage sol:field arg""")
fn('wild/near',"""$execute positioned $(u) 0 $(v) positioned ~-88 -64 ~-88 if entity @s[dx=176,dy=383,dz=176] positioned $(u) 0 $(v) run function sol:wild/check""")
checks=' '.join(f'if loaded ~{x} 64 ~{z}' for x in [-56,-40,-24,-8,8,24,40,56] for z in [-46,-30,-14,2,18,34,46])
fn('wild/check',f'execute if loaded ~ 64 ~34 positioned ~ ~ ~34 positioned over motion_blocking_no_leaves positioned ~ ~ ~-34 run function sol:wild/start with storage sol:field arg')
fn('wild/start',f"""$scoreboard players set {cell} district 1
""" + "\n".join(f"execute if dimension {d} summon marker run function sol:wild/choose{n}" for n,d in enumerate(realm_dims[:9])))
for i,dim in enumerate(realm_dims[:9]):
 fn('wild/scan'+str(i),f'data modify storage sol:field arg.d set value {i}\nfunction sol:wild/cell')
 tick98+=f'execute if score #clock district matches 1 as @a at @s unless entity @s[gamemode=spectator] if dimension {dim} run function sol:wild/scan{i}\n'
 tick98+=f'execute in {dim} as @e[type=marker,tag=field98] at @s {checks} run function sol:wild/step\n'
 pick='execute store result score @s district run random value 0..'+('3' if i==7 else '1')+'\n'
 for n,k in enumerate(['sky','deep','sky','deep'] if i==7 else ['sky','deep']):
  pick+=f'execute if score @s district matches {n} run tag @s add field{k}{9 if n>=2 else i}\n'
 fn(f'wild/choose{i}',"""execute store result score @s district run data get entity @s Pos[1]
execute unless score @s district matches 24..198 run return run kill @s
tag @s add field98
forceload add ~-56 ~-46 ~56 ~46
"""+pick+'scoreboard players set @s district 1')
fn('second',second98.replace('at @s unless entity @s[y=202','at @s unless block ~ ~ ~ ladder unless entity @s[y=202'))
fn('tick','scoreboard players add #clock district 1\nexecute if score #clock district matches 21.. run scoreboard players set #clock district 1\n'+tick98)
def pool98(rolls,items):
 return dict(rolls=rolls,entries=[dict(type='minecraft:item',name='minecraft:'+k,weight=w,functions=[dict(function='minecraft:set_count',count=dict(type='minecraft:uniform',min=1,max=n))]) for k,w,n in items])
step98=''
for i in range(10):
 for sky in [True,False]:
  key=('sky' if sky else 'deep')+str(i)
  Y=232 if sky else -38
  gift=['gold_ingot','copper_ingot','iron_ingot','lightning_rod','amethyst_shard','blue_ice','prismarine_crystals','honey_bottle','blaze_powder','book'][i]
  loot=[pool98(3,[('bread',5,5),('arrow',5,12),('torch',4,10),('iron_ingot',3,4),('golden_carrot',2,3)]),pool98(1,[(gift,1,3)]),pool98(1,[('feather' if sky else 'lapis_lazuli',4,5),('ender_pearl' if sky else 'emerald',2,2),('diamond',1,1)])]
  for bonus in (False,True):
   extra=[pool98(1,[('diamond',3,2),('golden_apple',4,2),('experience_bottle',5,7)])] if bonus else []
   wr(root/('loot_table/wild/'+key+('_core' if bonus else '')+'.json'),js(dict(type='minecraft:chest',pools=loot+extra)))
  for tag in ('w','e'):fn('touch/'+tag+key,keep98('touch/'+tag+key,'setblock '))
  for old in ['visit/'+key,'rise/go'+key,'rise/begin'+key,'touch/home'+key,'touch/to'+key]:fn(old,'function sol:tour')
  parts=len(get98('rise/build'+key).splitlines())
  step98+=f'execute if entity @s[tag=field{key}] positioned ~ {Y} ~ run function sol:rise/build{key}\n'
  fn('rise/build'+key,'\n'.join(f'execute if score @s district matches {j} run function sol:rise/{key}/{j}' for j in range(parts,0,-1)))
  for j in range(1,parts+1):
   name=f'rise/{key}/{j}'
   cmds=keep98(name,'scoreboard players','forceload ','rise/go','Về đài đến','"home'+key+'"','summon interaction ~0 ~1 ~34','setblock ~0 ~1 ~34','PersistenceRequired:1b,Tags:["guard')
   end='scoreboard players add @s district 1' if j<parts else 'function sol:wild/finish'+key
   fn(name,cmds+end)
  guard=(['vex','blaze','husk','breeze','shulker','stray','bogged','spider','magma_cube','silverfish'] if sky else ['silverfish','magma_cube','husk','breeze','endermite','stray','bogged','cave_spider','blaze','zombie'])[i]
  if guard=='vex':guard='silverfish'
  finish=''
  for x,h,z in [(-37,6,2),(37,6,2),(0,7,-26)]:
   lootid=key+('_core' if x==0 else '')
   finish+=f'setblock ~{x+1} ~{h} ~{z+1} chest[facing=south]{{LootTable:"sol:wild/{lootid}"}}\n'
   finish+=f'summon {guard} ~{x-0.5} ~{h} ~{z+1.5} {{PersistenceRequired:1b,Size:1,Tags:["wildguard"]}}\n'
  fn('wild/finish'+key,finish+'execute at @s run function sol:wild/'+('sky' if sky else 'deep')+'\nforceload remove ~-56 ~-46 ~56 ~46\nkill @s')
fn('wild/step',step98)
for sky in [True,False]:
 mat='stone_bricks' if sky else 'deepslate_bricks'
 form=f"""fill ~-4 ~-3 ~30 ~4 ~-1 ~38 {mat}
fill ~5 ~-3 ~32 ~9 ~-1 ~36 {mat}
fill ~5 ~ ~32 ~9 ~4 ~36 air
fill ~-4 ~ ~30 ~4 ~6 ~38 air
fill ~-4 ~5 ~30 ~4 ~5 ~38 {mat}
fill ~-3 ~6 ~31 ~3 ~6 ~37 polished_deepslate_slab
"""
 for x in (-3,3):
  for z in (31,37):
   form+=f'fill ~{x} ~ ~{z} ~{x} ~7 ~{z} {mat}\nsetblock ~{x} ~4 ~{z} sea_lantern\nsetblock ~{x} ~8 ~{z} sea_lantern\n'
 # Back wall at z+33, ladder at z+34. Both ends open to the south.
 low,high=('~','232') if sky else ('-37','~-1')
 form+=f"""fill ~-1 {low} ~33 ~1 {high} ~35 {mat}
fill ~ {low} ~35 ~ {high} ~35 sea_lantern
fill ~ {low} ~34 ~ {high} ~34 air
fill ~ {low} ~34 ~ {high} ~34 ladder[facing=south]
"""
 if sky:form+='fill ~ ~ ~35 ~ ~3 ~35 air\nfill ~-1 233 ~33 ~1 236 ~36 air'
 else:form+='fill ~ -37 ~35 ~ -34 ~35 air\nfill ~-1 -38 ~35 ~1 -38 ~36 deepslate_bricks\nfill ~-1 -37 ~36 ~1 -34 ~36 air'
 fn('wild/'+('sky' if sky else 'deep'),form)
for i in range(10):
 fn(f'rise/dock{i}','function sol:tour')
 fn(f'visit/dock{i}','function sol:tour')
for q in quests:
 k=q['tasks'][0]['advancement'][4:]
 if k.startswith(('deep','sky')):q['description']=['Tìm tháp đèn ở xa sân chính và dùng thang. Kích hoạt hai cánh rồi đến lõi phía bắc.']
 if k in ('q19','q69'):q['description']=['Mở cửa ở Z−69. Leo thang xuống Z−71. Mỗi tầng giải hai trạm, mở khóa tại Z−125 và theo thang Z−128.']
wr(ov/'config/ftbquests/quests/chapters/eclip.snbt',js(dict(id='6110000000000001',group='',filename='eclip',title='VIII • Tiếng chuông',quests=quests)))





