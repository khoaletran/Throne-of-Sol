from pathlib import Path as P
import zipfile as z,io,shutil,json,re
a=z.ZipFile('../Goi-Gui-Astra-Tich-Hop-Vat-Pham.zip')
b=z.ZipFile(io.BytesIO(a.read(a.namelist()[2])))
art=z.ZipFile(io.BytesIO(b.read('Tai-Nguyen-Thai-Duong-1.21.1.zip')))
van=z.ZipFile(P.home()/'curseforge/minecraft/Install/versions/1.21.1/1.21.1.jar')
rows=[l.split('\t') for l in b.read('item_mapping.tsv').decode().splitlines()[1:]]
def put(p,s):
 p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s,encoding='utf8')
def read(p):return p.read_text(encoding='utf8')
for modern in [True,False]:
 ns='sol' if modern else 'ashes'
 root=P('Astra')/ns
 shutil.copytree('Eclipse/dist096' if modern else 'Astra/base',root,dirs_exist_ok=True)
 o=root/'overrides'
 data=o/'config/paxi/datapacks'/('eclipse' if modern else 'ho_so_tro_tan')/'data'/ns
 f=data/'function'
 def fn(name):return f/(name+'.mcfunction')
 def write(name,s):put(fn(name),s.strip()+'\n')
 def prepend(name,s):write(name,s+'\n'+read(fn(name)))
 def append(name,s):write(name,read(fn(name)).rstrip()+'\n'+s)
 mp=root/'manifest.json';m=json.loads(read(mp));m['version']+='-astra.1';put(mp,json.dumps(m,ensure_ascii=False))
 mapping=['model\tcarrier\tcustom_data\tCMD']
 carriers={}
 for id,name,_,cmd,_ in rows:
  k=int(cmd)-63800
  if k<=8:car,tag='paper',f'hs_planet_offering:{k}'
  elif k==9:car,tag='echo_shard','hs_sun_core:1b'+(',dawn:1b' if modern else '')
  elif k<=17:car,tag='tripwire_hook',f'hs_planet_key:{k-9}'+(f',key{k-10}:1b' if modern else '')
  else:car,tag=('carrot_on_a_stick','seal0..7:1b + hs_nav:1..8' if k==18 else 'reserved') if modern else ('goat_horn','hs_nav:1..8' if k==18 else 'hs_nav:11..17,21..27')
  mapping.append('\t'.join([id,car,tag,cmd]))
  carriers.setdefault(car,[]).append((int(cmd),'tro_tan_art:item/'+id))
 put(P('Astra')/(ns+'.tsv'),'\n'.join(mapping))
 with z.ZipFile(o/'resourcepacks/Astra.zip' if (o/'resourcepacks').is_dir() else (o.joinpath('resourcepacks').mkdir() or o/'resourcepacks/Astra.zip'),'w',8) as rp:
  rp.writestr('pack.mcmeta',json.dumps({'pack':{'pack_format':34,'description':'Astra • Thái Dương'}}))
  for path in art.namelist():
   if path.startswith('assets/tro_tan_art/') and 'unmodified' not in path:rp.writestr(path,art.read(path))
  for car,pairs in carriers.items():
   path='assets/minecraft/models/item/'+car+'.json'
   model=json.loads(van.read(path));prev=model.pop('overrides',[])
   fallback='tro_tan_art:item/base_'+car
   rp.writestr('assets/tro_tan_art/models/item/base_'+car+'.json',json.dumps(model))
   if modern and car=='echo_shard':
    pairs=[(r['predicate']['custom_model_data'],r['model']) for r in json.loads(z.ZipFile(o/'mods/solrpg.jar').read(path))['overrides']]+pairs
   entries=dict(pairs)
   for n,_ in pairs:entries.setdefault(n+1,fallback)
   model['overrides']=prev[:]
   for n,target in sorted(entries.items()):
    pred={'custom_model_data':n}
    model['overrides'].append(dict(predicate=pred,model=target))
    if target==fallback:
     for r in prev:model['overrides'].append(dict(predicate=pred|r['predicate'],model=r['model']))
   for n in range(63800,63822):assert (dict(sorted(entries.items())).get(n,fallback) if n in entries else next((t for v,t in sorted(entries.items(),reverse=True) if v<=n),fallback))==dict(pairs).get(n,fallback)
   rp.writestr(path,json.dumps(model))
 opt=o/'options.txt'
 old=read(opt) if opt.exists() else ''
 put(opt,re.sub('(?m)^resourcePacks:.*','',old).rstrip()+'\nresourcePacks:["vanilla","mod_resources","file/Astra.zip"]\n')
 obj='td' if modern else 'hs_stage'
 end=80 if modern else 9
 dim='sol:nhat' if modern else 'unbound:low_sun'
 hub='minecraft:overworld' if modern else 'ashes:archive'
 call='function '+ns+':astra/'
 append('load','scoreboard objectives add nap trigger\nscoreboard objectives add ast_count dummy')
 tick=f"""execute as @a[tag=!ast_new,scores={{{obj}={end}..}}] run tag @s add ast_sun
tag @a add ast_new
execute as @a[tag=!ast_sun] at @s if dimension {dim} run """+('function sol:astra/return_hub' if modern else 'function ashes:helios/abbey_original')+f"""
scoreboard players enable @a nap
execute as @a[scores={{nap=1..}}] at @s run {call}dispatch
scoreboard players reset @a[scores={{nap=1..}}] nap"""
 prepend('tick',tick)
 status=['scoreboard players set @s ast_count 0']
 missing=[];dispatch=[];upgrade=[]
 for j in range(8):
  i=j+1;name=rows[j][1];limit=i*10 if modern else i+1
  reward=f'give @s paper[custom_data={{hs_planet_offering:{i}}},custom_model_data={63800+i},custom_name=\'{{"text":"{name}","color":"gold","italic":false}}\',lore=[\'{{"text":"Mang đến bệ {i} • /trigger nap set {i}","color":"aqua"}}\']]'
  award=f'victory{j}' if modern else f'c{i}/award'
  s=read(fn(award))
  legacy=re.search(r'(?m)^give @s (.*)$',s)[1]
  if modern:legacy=f'echo_shard[custom_data~{{medal{j}:1b}}]'
  else:legacy=legacy[:-1]+',!custom_data,!custom_model_data]'
  dispatch.append(f'execute if score @s nap matches 98 if score @s {obj} matches {limit}.. unless entity @s[tag=ast{i}] unless entity @s[tag=ast_sun] if items entity @s weapon.mainhand {legacy} run {call}convert{i}')
  write(f'astra/convert{i}',f'execute store result score @s ast_count run data get entity @s SelectedItem.count\nexecute if score @s ast_count matches 1 run item replace entity @s weapon.mainhand with '+reward.removeprefix('give @s '))
  if i==8:
   s=s.split('execute unless score #p8' if modern else 'scoreboard players set @s hs_open 1')[0]+('' if modern else 'execute unless entity @s[tag=hs_epic_8] run function ashes:epic/gift/8\nfunction ashes:helios/abbey_original\n')
  s=re.sub('(?m)^give @s (?:echo_shard|minecraft:paper).*$',lambda _:reward,s)
  assert reward in s
  write(award,'tag @s add ast_new\n'+s+call+'status')
  if modern:
   for kind,field,n in [('key','hs_planet_key',63809+i),('seal','hs_nav',63818)]:
    p=kind+str(j);write(p,read(fn(p)).replace('custom_data={',f'custom_model_data={n},custom_data={{{field}:{i},'))
    upgrade.append(('tripwire_hook' if kind=='key' else 'carrot_on_a_stick',kind+str(j)+':1b',n))
   coords=re.search(r'setblock (.*?) emerald_block',s)[1]
   near=f'in minecraft:overworld at @e[type=marker,tag=hub,limit=1] positioned {coords}'
   prepend(f'touch/gate{j}',f'execute if items entity @s weapon.mainhand paper[custom_data~{{hs_planet_offering:{i}}}] run return run {call}deposit{i}\nexecute if items entity @s weapon.mainhand paper run return run {call}status')
  else:
   coords=read(fn(f'hub/orbit/{i}_on')).splitlines()[0].split(' ',1)[1].rsplit(' ',1)[0]
   near='positioned '+coords
   key=f'tripwire_hook[custom_data~{{hs_planet_key:{i}}}]'
   prepend(f'c{i}/travel',f'execute if dimension ashes:archive unless items entity @s weapon.mainhand {key} run return run tellraw @s {{"text":"Cầm đúng Chìa Cổng. Mất chìa? /trigger nap set {20+i}","color":"yellow"}}')
   dispatch.append(f'execute if score @s nap matches {20+i} if score @s hs_stage matches {i} if score @s hs_key matches {i} unless items entity @s container.* {key} unless items entity @s weapon.offhand {key} run return run function ashes:keys/c{i}/give')
  status.append(f'execute if entity @s[tag=ast{i}] run scoreboard players add @s ast_count 1')
  missing.append(f'execute unless entity @s[tag=ast{i}] run tellraw @s {{"text":"{i} • {name}  {coords}","color":"yellow","clickEvent":{{"action":"run_command","value":"/trigger nap set {i}"}}}}')
  dispatch.append(f'execute if score @s nap matches {i} if dimension {hub} {near} if entity @s[distance=..4] run return run {call}deposit{i}')
  dispatch.append(f'execute if score @s nap matches {10+i} if score @s {obj} matches {limit}.. unless entity @s[tag=ast{i}] unless entity @s[tag=ast_sun] unless items entity @s container.* paper[custom_data~{{hs_planet_offering:{i}}}] unless items entity @s weapon.offhand paper[custom_data~{{hs_planet_offering:{i}}}] run return run {reward}')
  write(f'astra/deposit{i}',f"""execute if entity @s[tag=ast_sun] run return 0
execute if entity @s[tag=ast{i}] run return 0
execute unless score @s {obj} matches {limit}.. run return 0
execute unless items entity @s weapon.mainhand paper[custom_data~{{hs_planet_offering:{i}}}] run return run {call}status
execute unless function {ns}:astra/mark{i} run return 0
execute store result score @s ast_count run clear @s paper[custom_data~{{hs_planet_offering:{i}}}] 1
execute unless score @s ast_count matches 1 run tag @s remove ast{i}
{call}status
execute if score @s ast_count matches 8 unless entity @s[tag=ast_sun] run {call}unlock""")
  write(f'astra/mark{i}',f'return run tag @s add ast{i}')
 write('astra/status','\n'.join(status+['execute if entity @s[tag=ast_sun] run scoreboard players set @s ast_count 8','tellraw @s [{"text":"Đã nạp "},{"score":{"name":"@s","objective":"ast_count"}},{"text":"/8 • Còn thiếu (bấm khi đứng cạnh bệ)","color":"gold"}]','execute if entity @s[tag=ast_sun] run return 0']+missing))
 write('astra/unlock','tag @s add ast_sun\n'+('function sol:depart8' if modern else 'scoreboard players set @s hs_open 1\nfunction ashes:helios/abbey'))
 guard='execute unless entity @s[tag=ast_sun] run return run '+call+'status'
 if modern:
  write('astra/return_hub','effect give @s slow_falling 20 0 true\nexecute in minecraft:overworld run tp @s 0.5 85 7.5\nexecute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~ ~7')
  for p in ['arrive8','depart8']:prepend(p,guard)
  prepend('tick','execute as @a[tag=ast_new,tag=!ast_sun,scores={transit=9}] run scoreboard players set @s transit 0')
 else:
  for p in ['c9/travel','c9/unlock','c9/fight','planet/9/gate','helios/abbey']:prepend(p,guard)
  prepend('hub/travel','execute unless entity @s[tag=ast_sun] run return run function ashes:helios/abbey_original')
  write('tick',read(fn('tick')).replace('@a[tag=hs_tu_vien,scores={hs_stage=9..}]','@a[tag=hs_tu_vien,tag=ast_sun,scores={hs_stage=9..}]'))
  for p in f.rglob('*.mcfunction'):
   s=read(p)
   for car,field in [('goat_horn','hs_nav'),('tripwire_hook','hs_planet_key')]:
    match=re.search('give @s minecraft:'+car+r'\[.*?custom_data=\{'+field+r':(\d+)\}',s)
    if match:
     i=int(match[1]);n=63809+i if field=='hs_planet_key' else 63818+int(i>8)
     upgrade.append((car,field+':'+str(i),n))
     s=s.replace('give @s minecraft:'+car+'[',f'give @s minecraft:{car}[minecraft:custom_model_data={n},')
   put(p,s)
  assert len(upgrade)==30,len(upgrade)
 for car,tag,n in upgrade:
  put(data/f'item_modifier/astra/{n}.json',json.dumps({'function':'minecraft:set_components','components':{'minecraft:custom_model_data':n}}))
  dispatch.append(f'execute if score @s nap matches 99 if items entity @s weapon.mainhand {car}[custom_data~{{{tag}}},!custom_model_data] run item modify entity @s weapon.mainhand {ns}:astra/{n}')
 write('astra/dispatch','\n'.join(dispatch+[call+'status']))
 final='victory8' if modern else 'c9/award'
 write(final,re.sub('(?m)^give @s echo_shard.*','',read(fn(final)))+'\nexecute unless entity @s[tag=ast_core] run give @s echo_shard[custom_model_data=63809,custom_data={hs_sun_core:1b'+(',dawn:1b' if modern else '')+'},custom_name=\'{"text":"Lõi Mặt Trời","color":"gold"}\']\ntag @s add ast_core')
 for p in list(o.rglob('*.snbt'))+list(f.rglob('*.mcfunction')):
  s=read(p);t=s.replace('Huy hiệu','Tinh Cầu').replace('huy hiệu','Tinh Cầu')
  if 'astra' in p.parts:continue
  t=t.replace('HUY HIỆU','TINH CẦU').replace('Đã đủ tám hành tinh. Về Tu viện, chọn Cổng Hành Tinh để sang Quang Miện.','Nạp đủ tám Tinh Cầu tại Tu viện. Xem bệ còn thiếu bằng /trigger nap set 99.').replace('Đủ tám Tinh Cầu: cả Tu viện đổi cõi.', 'Nạp đủ tám Tinh Cầu vào đúng bệ để Tu viện đổi cõi.').replace('Đủ tám hành tinh là mở trận Mặt Trời.', 'Nạp đủ tám Tinh Cầu để mở trận Mặt Trời.')
  if t!=s:put(p,t)
 shutil.make_archive('Astra/'+ns+'-Astra','zip',root)

