from pathlib import Path
import zipfile,tomllib,json
for p in [*Path('jars99').glob('*.jar'),*Path('Test097/mods').glob('L_End*')]:
 with zipfile.ZipFile(p) as z:
  t=tomllib.loads(z.read('META-INF/neoforge.mods.toml').decode())
  print(p.name,[(e['modId'],e.get('versionRange')) for a in t.get('dependencies',{}).values() for e in a if e.get('type','required')=='required' and e['modId'] not in ['minecraft','neoforge']])
  for k in z.namelist():
   if k.endswith('/lang/en_us.json') and 'assets/' in k:
    try:
     b=json.loads(z.read(k));print(' '.join(key.split('.')[-1] for key in b if key.startswith('item.') and 'spawn_egg' in key).replace('_spawn_egg','')[:660])
    except:pass
