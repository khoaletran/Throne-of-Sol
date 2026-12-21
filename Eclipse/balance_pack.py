from pathlib import Path
import json
MODS = {
 'simply-bows':(1475770,8715244),
 'simply-entity-equipment':(1643238,8715532),
 'profets-timber':(1709833,9946521),
 'profets-veinminer':(1709829,9965045),
}
OLD={'overrides/config/simple_vein_miner.toml','overrides/mods/Simple Vein Miner 1.2 - NeoForge 1.21.1.jar'}

def patch(manifest,changes,source):
 root=Path(__file__).resolve().parent
 options='overrides/options.txt'
 keys=(root/'rpg99/options.txt').read_bytes().splitlines()
 bindings={line.split(b':')[0]:line for line in keys if line.startswith((b'key_key.awakened.',b'key_key.epicfight.',b'key_Awakening ',b'key_key.combat_evolution.execution',b'key_key.simplyswords.mainhand_ability'))}
 lines=source.read(options).splitlines()
 lines=[bindings.pop(line.split(b':')[0],line) for line in lines]
 changes[options]=b'\n'.join([*lines,*bindings.values(),b''])
 changes['overrides/config/awakened-client.toml']=(root/'rpg99/config/awakened-client.toml').read_bytes()
 guide='overrides/Huong-dan.md'
 tip=next(x for x in (root/'Guide099.md').read_text(encoding='utf8').splitlines() if x.startswith('- **C** thi triển'))
 changes[guide]='\n'.join(tip if 'Alt + 1' in x else x for x in source.read(guide).decode().splitlines()).encode()
 for f in manifest['files']:
  if f['projectID']==1565092:f['fileID']=10282228
 changes['modlist.html']=changes['modlist.html'].replace(b'10256760',b'10282228').replace(b'10179623',b'10282228')
 for path,data in list(changes.items()):
  if '/quests/chapters/ch0' in path and path.endswith('.snbt'):
   chapter=json.loads(data)
   idx=int(path.split('/')[-1][2:4])
   if idx:
    level=['','3–6','7–11','12–16','17–22','23–28','29–34','35–40','41–47','48–50'][idx]
    tip=f'Cấp đề nghị {level}. Có thể thử sớm khi đủ điều kiện cốt truyện.'
    lines=chapter['quests'][0]['description']
    if tip not in lines:lines.insert(0,tip)
    changes[path]=json.dumps(chapter,ensure_ascii=False,separators=(',',':')).encode()
 for slug,(project,file) in MODS.items():
  manifest['files']=[f for f in manifest['files'] if f['projectID']!=project]
  manifest['files'].append(dict(projectID=project,fileID=file,required=True))
  link=f'https://www.curseforge.com/minecraft/mc-mods/{slug}/files/{file}'
  entry=f'<li><a href="{link}">{slug} — {file}</a></li>'.encode()
  changes['modlist.html']=changes['modlist.html'].replace(b'</ul>',entry+b'</ul>',1)
 def config(name,obj):
  changes['overrides/config/'+name]=json.dumps(obj,indent=2).encode()
 config('veinminer.json',dict(max_blocks=16,require_sneak=True,durability=True,animation=True,
  diagonal=True,groups=dict(dirt=False,sand=False,gravel=False,clay=False)))
 config('timber.json',dict(require_axe=1,protect=1,land_blocks=0,animation=1))
 rows=[]
 for mob in ('zombie','husk','zombie_villager','wither_skeleton','skeleton','stray','bogged'):
  if mob in ('skeleton','stray','bogged'):
   items=['simplybows:'+n+'_bow/'+n+'_bow' for n in ('bubble','ice','vine')]
  else:
   items=['simplyswords:iron_'+n for n in ('longsword','spear','greataxe')]
  if mob not in ('skeleton','stray','bogged'):
   items+= [i.replace('iron_', 'diamond_') for i in items]
   items+= [i.replace('iron_', 'netherite_') for i in items[:3]]
  for group,item in enumerate(items):
   rows.append(dict(entity='minecraft:'+mob,chance=.75,weapon={'id':item},item_drop='null',
     conditions=[dict(type='sol:natural_group',group=group)]))
 config('paxi/datapacks/eclipse/data/sol/simplyentityequipment/spawn_equipment/natural.json',rows)
 changes['overrides/Mod-credits.txt']=b"Profet's Timber and Veinminer by Profet\nhttps://www.curseforge.com/minecraft/mc-mods/profets-timber\nhttps://www.curseforge.com/minecraft/mc-mods/profets-veinminer\n"
