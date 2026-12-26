"""Build the exploration equipment supplement on top of 1.1.6."""
from release116 import e, w, inputs, js, write_archive
from pathlib import Path
import zipfile,hashlib,json,re,sys
base=e/'Throne-Of-Sol-1.1.6'
dest=e/'Throne-Of-Sol-1.1.7'
work=e/'__pycache__/v117'
work.mkdir(exist_ok=True,parents=True)
mods=Path.home()/'curseforge/minecraft/Instances/Throne Of Sol/mods'
gear={}
def add(rank,kind,ns,names):
 gear.setdefault((rank,kind),[]).extend(ns+':'+name for name in names.split())
def suit(rank,ns,prefix):
 add(rank,'armor',ns,' '.join(prefix+'_'+piece for piece in ['helmet','chestplate','leggings','boots']))
add(1,'weapon','simplyswords','iron_longsword iron_rapier iron_katana iron_spear iron_glaive iron_cutlass')
add(1,'weapon','magistuarmory','iron_bastardsword iron_pike iron_estoc iron_shortsword iron_heavymace')
add(1,'weapon','wom','iron_staff iron_greataxe')
add(1,'armor','magistuarmory','norman_helmet iron_buckler iron_heatershield')
suit(1,'magistuarmory','chainmail')
suit(1,'twilightforest','arctic')
add(1,'accessory','artifacts','snorkel flippers anglers_hat lucky_scarf')
add(1,'charm','aether','iron_ring golden_ring iron_pendant golden_pendant')
add(1,'charm','artifacts','onion_ring charm_of_sinking')
add(2,'weapon','simplyswords','diamond_katana diamond_twinblade diamond_halberd diamond_greathammer diamond_scythe')
add(2,'weapon','magistuarmory','diamond_claymore diamond_guisarme diamond_estoc')
add(2,'weapon','iceandfire','silver_sword amphithere_macuahuitl')
add(2,'weapon','twilightforest','ironwood_sword steeleaf_sword')
suit(2,'twilightforest','ironwood')
suit(2,'fantasy_armor','old_knight')
suit(2,'iceandfire','deathworm_yellow')
add(2,'accessory','artifacts','night_vision_goggles running_shoes digging_claws bunny_hoppers')
add(2,'accessory','wom','celerity_bracelet emerald_earrings')
add(2,'charm','artifacts','panic_necklace charm_of_shrinking antidote_vessel')
add(2,'charm','aether','zanite_ring zanite_pendant')
add(3,'weapon','cataclysm','black_steel_sword coral_spear')
add(3,'weapon','wom','diamond_greataxe diamond_staff')
add(3,'weapon','iceandfire','dragonbone_sword')
add(3,'weapon','simplyswords','netherite_longsword netherite_glaive netherite_rapier')
suit(3,'fantasy_armor','silver_knight')
suit(3,'fantasy_armor','ronin')
suit(3,'twilightforest','steeleaf')
add(3,'accessory','artifacts','power_glove feral_claws cloud_in_a_bottle')
add(3,'accessory','wom','obsidian_bracelet diamond_armbracelet')
add(3,'charm','artifacts','cross_necklace flame_pendant shock_pendant thorn_pendant')
add(3,'charm','aether','ice_ring ice_pendant')
def build():
 tables={};data={}
 def put(name,obj):data['data/'+name+'.json']=js(obj)
 def chest(tier,names):
  for name in names.split():tables[name]=tier
 chest(1,'minecraft:chests/abandoned_mineshaft minecraft:chests/shipwreck_supply minecraft:chests/pillager_outpost')
 chest(2,'minecraft:chests/simple_dungeon minecraft:chests/desert_pyramid minecraft:chests/jungle_temple minecraft:chests/underwater_ruin_big minecraft:chests/shipwreck_treasure minecraft:chests/ruined_portal')
 chest(3,'minecraft:chests/buried_treasure minecraft:chests/nether_bridge minecraft:chests/stronghold_corridor minecraft:chests/stronghold_crossing')
 chest(4,'minecraft:chests/woodland_mansion minecraft:chests/bastion_other minecraft:chests/bastion_bridge')
 chest(5,'minecraft:chests/bastion_treasure minecraft:chests/ancient_city minecraft:chests/end_city_treasure')
 with zipfile.ZipFile(next(base.glob('*CurseForge.zip'))) as z:
  for k in z.namelist():
   if '/sol/loot_table/wild/' in k:chest(5 if '_core' in k else 3,'sol:wild/'+Path(k).stem)
   if '/sol/loot_modifiers/bonus_' in k:
    for c in json.loads(z.read(k))['conditions'][0]['terms']:chest(int(Path(k).stem[-1]),c['loot_table_id'])
 for i in range(1,7):chest(i,'sol:conquest/'+str(i))
 jars=[w/name for _,_,name in inputs.values()]+[x for x in mods.glob('*.jar') if x.name.lower().startswith(('iceandfire','aether-','twilightforest-','l_ender','yungsbetterdungeons'))]
 for jar in jars:
  with zipfile.ZipFile(jar) as z:
   for k in z.namelist():
    hit=re.fullmatch('data/([^/]+)/loot_table/(.+)[.]json',k)
    if not hit:continue
    ns,path=hit.groups()
    if ns not in ('nova_structures','dungeons_arise','mss','aether','iceandfire','twilightforest','cataclysm','betterdungeons'):continue
    if ns!='mss' and not re.search('(^|/)chests?/',path):continue
    if re.search('empty|_config|casket|starter|_map$|map_chest|_key$|decoration|dispenser|trap|spawner',path):continue
    key=ns+':'+path
    if key in tables:continue
    tier=3
    if re.search('supply|cart|barrel|kitchen|food|tavern|houses_common|junk|storage|farm|pantry',path):tier=1
    elif re.search('boss|treasure|legendary|vault|_top$|_final|/gold/',path):tier=5
    elif re.search('rare|armory|undead|crypt|cathedral|arena|dragon_cave|palace',path):tier=4
    elif ns in ('mss','nova_structures','iceandfire','betterdungeons'):tier=2
    chest(tier,key)
 # Each tag expands into weighted single-item alternatives. Optional entries
 # keep the standalone jar loadable if a content mod is absent.
 for (rank,kind),items in gear.items():
  put(f'solrpg/tags/item/finds/{rank}_{kind}',dict(replace=False,values=[dict(id=x,required=False) for x in items]))
 ids=[]
 for tier,(chance,weights) in enumerate([(0.08,[100,0,0]),(.13,[85,15,0]),(.19,[55,45,0]),(.25,[25,65,10]),(.32,[10,60,30]),(.40,[0,45,55])],1):
  names=sorted(k for k,v in tables.items() if v==tier)
  ids.append(f'solrpg:finds_{tier}')
  put(f'solrpg/loot_modifiers/finds_{tier}',dict(type='neoforge:add_table',conditions=[
    dict(condition='minecraft:any_of',terms=[dict(condition='neoforge:loot_table_id',loot_table_id=x) for x in names]),
    dict(condition='minecraft:random_chance',chance=chance)],table=f'solrpg:finds/{tier}'))
  entries=[]
  for (rank,kind),items in gear.items():
   weight=weights[rank-1]*dict(weapon=35,armor=30,accessory=20,charm=15)[kind]
   if weight:entries.append(dict(type='minecraft:tag',name=f'solrpg:finds/{rank}_{kind}',expand=True,weight=round(weight*10/len(items))))
  put(f'solrpg/loot_table/finds/{tier}',dict(type='minecraft:chest',pools=[dict(rolls=1,entries=entries)]))
 put('neoforge/loot_modifiers/global_loot_modifiers',dict(replace=False,entries=ids))
 (work/'tables.json').write_bytes(js(tables))
 print(len(tables),'tables',sum(map(len,gear.values())),'items')
 write_archive(work/'solrpg.jar',data,base/'solrpg.jar')
def package():
 dest.mkdir(exist_ok=True)
 jar=(work/'solrpg.jar').read_bytes()
 (dest/'solrpg.jar').write_bytes(jar)
 src=next(base.glob('*CurseForge.zip'))
 with zipfile.ZipFile(src) as z:manifest=json.loads(z.read('manifest.json'))
 manifest['version']='1.1.7'
 write_archive(dest/'Throne-Of-Sol-1.1.7-CurseForge.zip',{'overrides/mods/solrpg.jar':jar,'manifest.json':js(manifest)},src)
 write_archive(dest/'Throne-Of-Sol-1.1.7-Update.zip',{'mods/solrpg.jar':jar},next(base.glob('*Update.zip')))
 (dest/'SHA256.txt').write_text(''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+chr(10) for p in sorted(dest.iterdir()) if p.suffix in ('.zip','.jar')))
if __name__=='__main__':
 if 'package' in sys.argv:package()
 else:build()
