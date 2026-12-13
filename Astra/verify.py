from pathlib import Path as P
import json,zipfile,io,re
for ns,base in [('sol','Eclipse/dist096'),('ashes','Astra/base')]:
 root=P('Astra')/ns
 a=zipfile.ZipFile(str(root)+'-Astra.zip')
 assert a.testzip()==None and not any('/saves/' in s or 'probe.jar' in s for s in a.namelist())
 assert json.loads(a.read('manifest.json'))['files']==json.loads((P(base)/'manifest.json').read_text(encoding='utf8'))['files']
 for p in (P(base)/'overrides/config/ftbquests').rglob('*.snbt'):
  ids=lambda p:re.findall('[A-Fa-f0-9]{16}',p.read_text(encoding='utf8'))
  assert ids(p)==ids(root/p.relative_to(base))
 rp=zipfile.ZipFile(io.BytesIO(a.read('overrides/resourcepacks/Astra.zip')))
 for line in P(str(root)+'.tsv').read_text(encoding='utf8').splitlines()[1:]:
  name,car,tag,num=line.split('\t')
  model=json.loads(rp.read('assets/tro_tan_art/models/item/'+name+'.json'))
  for v in model['textures'].values():
   if v.startswith('tro_tan_art:'):assert 'assets/tro_tan_art/textures/'+v.split(':')[1]+'.png' in rp.namelist()
  assert any(k['model']=='tro_tan_art:item/'+name and k['predicate']['custom_model_data']==int(num) for k in json.loads(rp.read('assets/minecraft/models/item/'+car+'.json'))['overrides'])
 print(ns,'ZIP, mod IDs, quest IDs, 19 models OK')
for d in [P('Astra/QA/mods'),P.home()/'curseforge/minecraft/Instances/Ho So Tro Tan - Thai Duong/mods']:
 for p in d.glob('*.jar'):
  for n in zipfile.ZipFile(p).namelist():
   if re.fullmatch(r'assets/minecraft/models/item/(goat_horn|tripwire_hook|paper|echo_shard|carrot_on_a_stick).json',n):print(p.name,n)
