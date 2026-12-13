from pathlib import Path
import sys,zlib,io
sys.path.insert(0,'.deps')
import nbtlib as n
p=Path('Eclipse/Test097/saves/WildTest')
for f in (p/'entities').glob('r.*.mca'):
 b=f.read_bytes()
 for idx in range(0,4096,4):
  start=int.from_bytes(b[idx:idx+3],'big')*4096
  if not start:continue
  length=int.from_bytes(b[start:start+4],'big')
  data=n.File.parse(io.BytesIO(zlib.decompress(b[start+5:start+4+length])))
  for ent in data['Entities']:
   tags=ent.get('Tags',[])
   if 'field98' in tags or 'wildguard' in tags:print(tags,list(map(float,ent['Pos'])))
print([(str(q['Name']),int(q['Score'])) for q in n.load(p/'data/scoreboard.dat')['data']['PlayerScores'] if q['Objective']=='district'])
