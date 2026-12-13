from pathlib import Path
import sys,zipfile,shutil,io,gzip,hashlib,json
sys.path.insert(0,'.deps')
import nbtlib as n
r=Path('Eclipse')
d=r/'dist097';t=r/'Test097';o=r/'Ban-giao-097'
o.mkdir(exist_ok=True)
def archive(name,items):
 with zipfile.ZipFile(o/name,'w',zipfile.ZIP_DEFLATED,compresslevel=3) as f:
  for path,arc in items:f.write(path,arc)
def tree(base):return [(p,p.relative_to(base).as_posix()) for p in base.rglob('*') if p.is_file()]
for dest in (o,d/'overrides'):shutil.copy(r/'Guide097.md',dest/'Huong-dan.md')
archive('Thai-Duong-097.zip',tree(d))
keys='thuy kim hoa moc tho bang hai earth abbey'.split()
archive('WorldEdit-097.zip',[(t/f'config/worldedit/schematics/{k}097{suffix}.schem',k+'097.schem') for k in keys for suffix in [('b' if k=='abbey' else 'c')]])
if 'pack' not in sys.argv:
 base=t/'saves/Temples'
 level=n.load(base/'level.dat')
 v=level['Data'];v.pop('Player',None)
 v['LevelName']=n.String('Nhật thực 097 • Điện Hộ Vệ')
 v['GameType']=n.Int(1);v['allowCommands']=n.Byte(1)
 v['GameRules']['doDaylightCycle']=n.String('false');v['DayTime']=n.Long(6000)
 s=n.load(base/'data/scoreboard.dat')
 scores=s['data']['PlayerScores']
 s['data']['PlayerScores']=n.List[n.Compound]([p for p in scores if str(p['Name']).startswith('#')])
 saved={str(p['Name']):int(p['Score']) for p in scores if str(p['Objective'])=='lift'}
 for i in range(10):
  for key in ['sky','deep','dock']:
   assert saved.get('#'+key+str(i))==(1 if key=='dock' else -1),(key,i,saved)
 with zipfile.ZipFile(o/'Creative-097.zip','w',zipfile.ZIP_DEFLATED,compresslevel=2) as f:
  for path,arc in tree(base):
   if arc.split('/')[0] in ('region','entities','poi','dimensions','DIM1','DIM-1') or arc=='data/chunks.dat':f.write(path,'Nhat-thuc-097/'+arc)
  for file,arc in [(level,'level.dat'),(s,'data/scoreboard.dat')]:
   data=io.BytesIO();file.write(data)
   f.writestr('Nhat-thuc-097/'+arc,gzip.compress(data.getvalue()))
for p in o.glob('*.zip'):
 with zipfile.ZipFile(p) as f:
  assert not f.testzip()
  print(p.name,p.stat().st_size,len(f.namelist()))
(o/'SHA256.txt').write_text(''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+'\n' for p in sorted(o.glob('*.zip'))))


