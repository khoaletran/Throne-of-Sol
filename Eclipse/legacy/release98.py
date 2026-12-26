from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,shutil,json
r=Path('Eclipse')
d=r/'dist098'
o=r/'Throne-Of-Sol-098'
o.mkdir(exist_ok=True)
for dst in [o,d/'overrides']:shutil.copy(r/'Guide098.md',dst/'Huong-dan.md')
target=o/'Throne-Of-Sol-0.9.8-alpha.zip'
with ZipFile(target,'w',ZIP_DEFLATED,compresslevel=5) as f:
 for p in d.rglob('*'):
  if p.is_file():
   assert 'probe' not in p.name
   f.write(p,p.relative_to(d).as_posix())
with ZipFile(target) as f:
 assert f.testzip()==None
 manifest=json.loads(f.read('manifest.json'))
 assert manifest['name']=='Throne Of Sol'
 assert {245755,531761} <= {entry['projectID'] for entry in manifest['files']}
 for icon in ['icon.png','icon.gif']:
  assert f.read('overrides/'+icon)==(r/'ThroneOfSol'/icon).read_bytes()
  shutil.copyfile(r/'ThroneOfSol'/icon,o/icon)
 assert f.read('overrides/config/paxi/datapacks/eclipse/pack.png')==f.read('overrides/icon.png')
 assert json.loads(f.read('manifest.json'))['version']=='0.9.8-alpha'
 assert len([k for k in f.namelist() if '/loot_table/wild/' in k])==40
 print(target,len(f.namelist()),target.stat().st_size)
(o/'SHA256.txt').write_text(hashlib.sha256(target.read_bytes()).hexdigest()+'  '+target.name+'\n')
shots=sorted((r/'Test097/screenshots').glob('*.png'))
for j,k in [(137,'Cua-Sao-Kim'),(142,'Cua-Sao-Hai-Vuong'),(144,'Ham'),(146,'Dao')]:
 shutil.copy(shots[j],o/(k+'.png'))

