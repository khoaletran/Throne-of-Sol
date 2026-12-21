import re,zipfile,glob,json,io,hashlib
from pathlib import Path
z=zipfile.ZipFile(glob.glob('Eclipse/Throne-Of-Sol-1.1.4/*LOCAL.zip')[0])
old=zipfile.ZipFile(glob.glob('Eclipse/Throne-Of-Sol-1.0.0/*LOCAL.zip')[0])
f='overrides/config/paxi/datapacks/eclipse/data/sol/function/'
for i,(start,steps) in enumerate(zip((0,0,0,2,9,0,0,0),('00221','0221','201','02','0021','2210','021','1012'))):
 state=str(start)
 for j in steps:
  op=z.read(f+'operate/'+str(i)+'_'+j+'.mcfunction').decode()
  matching=[s for s in op.splitlines() if 'prevdial matches '+state+' ' in s]
  assert len(matching)==1
  target=matching[0].split('function sol:')[-1]
  state=target.split('_')[-1]
 assert target=='finish/'+str(i),(i,target)
 assert z.read(f+target+'.mcfunction').strip()==b'tag @s add check6'
 assert 'function sol:unlock'+str(i) in z.read(f+'main6/grant'+str(i)+'.mcfunction').decode()
 print(i,steps,target)
for n in old.namelist():
 if not re.fullmatch(re.escape(f)+r'(?:build/p|conquest/v2/r)[0-8]_\d+.mcfunction',n):continue
 def commands(buf):
  return [l for l in buf.splitlines() if l.startswith((b'fill ',b'setblock ',b'summon '))]
 parts=[z.read(n)]
 while n[:-11]+'_s'+str(len(parts))+'.mcfunction' in z.NameToInfo:
  parts.append(z.read(n[:-11]+'_s'+str(len(parts))+'.mcfunction'))
 assert commands(b'\n'.join(parts))==commands(old.read(n)),n
for i in range(9):
 assert b'begin/' not in z.read(f+f'depart{i}.mcfunction')
 assert f'function sol:stage/p{i}'.encode() not in z.read(f+'second.mcfunction')
def jar(pack):return zipfile.ZipFile(io.BytesIO(pack.read('overrides/mods/solrpg.jar')))
with jar(z) as core:
 assert 'sol/Mechanisms.class' in core.namelist()
 for i in range(9):
  assert core.read(f'data/sol/structure/court-{i}.nbt')==Path(f'Eclipse/__pycache__/drive6/court-{i}.nbt').read_bytes()
for n in jar(old).namelist():
 if n.startswith('sol/TrainingGround'):assert jar(old).read(n)==jar(z).read(n)
print('Main builds & Kael unchanged. Manifest:',json.loads(z.read('manifest.json'))['version'])
