import json, re, shutil
from citizens import CITIZENS, TOWNS, export as export_citizens

EXTRA = [(328085,7963363,"create"),(1783038,9480984,"create-refraction-optics"),(1767458,9755483,"locks-neoforked"),(281849,9363728,"pneumaticcraft-repressurized"),(1722410,9037432,"puzzles"), (670011, 8940364, "nether-depths-upgrade"), (360203, 10049671, 'guard-villagers'), (484954, 7526601, 'more-villagers'), (1689768, 10160440, 'mezzconfig'), (238222, 9882346, 'jei'), (60089, 5637846, 'mouse-tweaks'), (583345, 9056575, 'jade-addons'), (250419, 8693034, 'enchantment-descriptions'), (228525, 7606240, 'bookshelf'), (1023259, 6961457, 'prickle'), (252848, 7892954, 'natures-compass'), (491794, 7892943, 'explorers-compass'), (581854, 7418949, 'invmove'), (410811, 8442866, 'ftb-essentials')]

def integrate(project, out):
 o=out/'overrides'
 shutil.copytree(project/'rpg99',o,dirs_exist_ok=True)
 (o/'mods').mkdir(exist_ok=True)
 shutil.copy2(project/'habitats/sol-habitats.jar',o/'mods/sol-habitats.jar')
 export_citizens(o/'config/paxi/datapacks/Sol-Citizens-1.21.1.zip')
 def read(p):return p.read_text(encoding='utf8')
 def put(p,s):
  p.parent.mkdir(parents=True,exist_ok=True)
  p.write_text(s,encoding='utf8',newline='\n')
 manifest=json.loads(read(out/'manifest.json'))
 html=read(out/'modlist.html')
 for pid,fid,slug in EXTRA:
  manifest['files'].append(dict(projectID=pid,fileID=fid,required=True))
  html=html.replace('</ul>',f'<li><a href="https://www.curseforge.com/minecraft/mc-mods/{slug}/files/{fid}">{slug}</a></li></ul>')
 manifest['files'].append(dict(projectID=1312687,fileID=9255112,required=True))
 html=html.replace('</ul>','<li><a href="https://www.curseforge.com/minecraft/shaders/photon-shader/files/9255112">photon-shader</a></li></ul>')
 core_ready=False
 core_cfg=project/'curseforge_core.json'
 if core_cfg.exists():
  core=json.loads(read(core_cfg))
  if isinstance(core.get('projectID'),int) and isinstance(core.get('fileID'),int):
   core_ready=True
   manifest['files'].append(dict(projectID=core['projectID'],fileID=core['fileID'],required=True))
   html=html.replace('</ul>',f'<li><a href="https://www.curseforge.com/minecraft/mc-mods/{core["slug"]}/files/{core["fileID"]}">{core["slug"]}</a></li></ul>')
 assert len({f['projectID'] for f in manifest['files']})==len(manifest['files'])==(107+(1 if core_ready else 0))
 put(out/'manifest.json',json.dumps(manifest,ensure_ascii=False,indent=2)+'\n')
 put(out/'modlist.html',html)
 def fn(n):return o/'config/paxi/datapacks/eclipse/data/sol/function'/(n+'.mcfunction')
 def write(n,s):put(fn(n),s.rstrip()+'\n')
 write('tick','execute unless score #astra_mode td matches 1..4 run return 0\n'+read(fn('tick')))
 write('load',read(fn('load'))+'\nscoreboard objectives add pack98 dummy')
 write('load',read(fn('load'))+'\n'+'\n'.join('scoreboard objectives add '+k+' dummy' for k in ['voyage','trail','direct','attempt']+[f'land{a}{i}' for a in 'XZ' for i in range(8)]))
 second=read(fn('second'))
 second=re.sub(r'if dimension sol:(thuy|kim|hoa|moc|tho|bang|hai) unless entity @e\[tag=court',r'if dimension sol:\1 if entity @s[x=-98,y=-64,z=-180,dx=196,dy=383,dz=300] unless entity @e[tag=court',second)
 write('second',second)
 loc=[];menu=[]
 PLANET_SEALS=['solrpg:planet_seal_mercury','solrpg:planet_seal_venus','solrpg:planet_seal_mars','solrpg:planet_seal_jupiter','solrpg:planet_seal_saturn','solrpg:planet_seal_uranus','solrpg:planet_seal_neptune','solrpg:planet_seal_earth']
 walls='polished_basalt yellow_terracotta red_sandstone tuff_bricks smooth_sandstone snow_block prismarine_bricks oak_planks'.split()
 roofs='cut_copper oxidized_cut_copper polished_blackstone_bricks weathered_cut_copper purpur_block packed_ice dark_prismarine dark_oak_planks'.split()
 for i,((name,job,table,skin,_),wall,roof) in enumerate(zip(TOWNS,walls,roofs,strict=True)):
  dim=read(fn(f'arrive{i}')).split()[2]
  details='\n'.join(read(fn(f'arrive{i}')).splitlines()[2:])
  pseal=PLANET_SEALS[i]
  write(f'arrive{i}',f'''scoreboard players set @s transit 0
 scoreboard players set @s attempt 0
 scoreboard players set @s direct 0
 scoreboard players set @s voyage {i+1}
 tellraw @s {{"text":"Đang tìm bãi đáp an toàn cách đền 1.500–3.000 m…","color":"gold"}}''')
  give=f"""execute unless items entity @s container.* {pseal}[custom_data~{{tr_seal:{i+1}}}] unless items entity @s weapon.offhand {pseal}[custom_data~{{tr_seal:{i+1}}}] run give @s {pseal}[custom_data={{tr_seal:{i+1}}},custom_name='{{"text":"Ấn Hành Tinh • {name}","italic":false,"color":"aqua"}}',lore=['{{"text":"Chuột phải đổi hướng làng / đền","italic":false}}']]"""
  write(f'travel/land{i}',f'''effect give @s resistance 12 4 true
 effect give @s fire_resistance 30 0 true
 scoreboard players set @s heat 0
 {give}
 tellraw @s {{"text":"{name} • Chạm Waystone ở làng để chuyển hướng đến đền. Chuột phải với Ấn để bỏ qua làng. Mất Ấn mở [K] → Tu Viện • NPC.","color":"gold"}}'''+ '\n'+details)
  loc.append(f'execute if dimension {dim} if score @s td matches {i*10+5}.. if items entity @s weapon.mainhand {pseal}[custom_data~{{tr_seal:{i+1}}}] run return run function sol:travel/toggle{i}')
  menu.append(f'execute if score @s tdmenu matches 9 if dimension {dim} if score @s td matches {i*10+5}.. if entity @s[tag=trLand{i}] run function sol:travel/recover{i}')
  write(f'travel/recover{i}',give)
  write(f'travel/toggle{i}',f'''scoreboard players set @s trail {i+1}
 scoreboard players add @s direct 1
 execute if score @s direct matches 2.. run scoreboard players set @s direct 0''')
  lines=[f'fill ~-7 ~-1 ~-7 ~7 ~-1 ~7 {wall}',f'fill ~-7 ~ ~-7 ~7 ~ ~7 {roof} outline','fill ~-6 ~ ~-6 ~6 ~ ~6 air','fill ~-1 ~-1 ~-6 ~1 ~-1 ~6 smooth_stone','fill ~-6 ~-1 ~-1 ~6 ~-1 ~1 smooth_stone']
  for x,z in [(-6,-6),(6,-6),(-6,6),(6,6),(0,0)]:
   lines.append(f'fill ~{x} ~-15 ~{z} ~{x} ~-2 ~{z} {wall} replace air')
  for x,z in [(0,-7),(0,7),(-7,0),(7,0)]:
   lines+=[f'setblock ~{x} ~ ~{z} air',f'setblock ~{x} ~-1 ~{z} sea_lantern']
  for j,(x,z) in enumerate([(-4,-4),(4,-4),(-4,4),(4,4)]):
   sign=1 if z<0 else -1
   lines += [f'fill ~{x-2} ~ ~{z-2} ~{x+2} ~3 ~{z+2} {wall} hollow',f'fill ~{x-1} ~ ~{z-1} ~{x+1} ~3 ~{z+1} air',f'fill ~{x-2} ~4 ~{z-2} ~{x+2} ~4 ~{z+2} {roof}',f'setblock ~{x} ~3 ~{z} lantern[hanging=true]',f'setblock ~{x} ~1 ~{z-2*sign} glass',f'setblock ~{x} ~ ~{z+2*sign} oak_door[half=lower]',f'setblock ~{x} ~1 ~{z+2*sign} oak_door[half=upper]',f'setblock ~{x-1} ~ ~{z-1} white_bed[part=foot,facing=south]',f'setblock ~{x-1} ~ ~{z} white_bed[part=head,facing=south]']
   role=['morevillagers:'+job,'minecraft:farmer','minecraft:cleric','minecraft:cartographer'][j]
   lines += [f'fill ~{x-1} ~5 ~{z-1} ~{x+1} ~5 ~{z+1} {roof}',f'setblock ~{x} ~6 ~{z} lightning_rod',f'setblock ~{x+2} ~1 ~{z} glass',f'setblock ~{x-2} ~1 ~{z} glass']
   for u in [x-2,x+2]:
    for v in [z-2,z+2]:
     lines.append(f'fill ~{u} ~ ~{v} ~{u} ~3 ~{v} polished_blackstone_bricks')
   for u in [x-1,x+1]:
    lines.append(f'setblock ~{u} ~2 ~{z+2*sign} shroomlight')
   st=['morevillagers:'+table,'composter','brewing_stand','cartography_table'][j]
   lines += [f'setblock ~{x+1} ~ ~{z} {st}',f'''summon villager ~{x+.5} ~ ~{z+.5} {{Tags:["tr_citizen","astra_npc"],PersistenceRequired:1b,VillagerData:{{type:"minecraft:{skin}",profession:"{role}",level:2}},Xp:10,CustomName:'{{"text":"{CITIZENS[j]} • {name}"}}'}}''']
  lines+=['summon guardvillagers:guard ~2 ~ ~ {PersistenceRequired:1b,Tags:["tr_guard","astra_npc"]}','setblock ~-2 ~ ~ bell','setblock ~1 ~-1 ~1 sea_lantern','setblock ~-1 ~-1 ~-1 sea_lantern']
  write(f'travel/town{i}','\n'.join(lines))
 write('locate','\n'.join(loc)+'\n'+read(fn('locate')))
 write('menu','\n'.join(menu)+'\n'+read(fn('menu')))
