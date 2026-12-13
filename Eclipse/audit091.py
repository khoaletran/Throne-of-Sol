from pathlib import Path as P
import sys,json,re,zipfile,collections
sys.path.insert(0,'.deps')
import nbtlib as n, numpy as np
r=P('Eclipse')
out=r/'Ban-giao-091'
root=r/'dist/overrides/config/paxi/datapacks/eclipse/data/sol/function'
reg=zipfile.ZipFile(P.home()/'curseforge/minecraft/Install/versions/1.21.1/1.21.1.jar')
states={f.split('/')[-1][:-5] for f in reg.namelist() if 'assets/minecraft/blockstates/' in f}
allblocks=set()
rows=[]
for f in sorted(root.glob('relief*.mcfunction')):
 blocks=[]
 for line in f.read_text().splitlines():
  t=line.split();b=t[-1].split('[')[0]
  assert b in states,b
  blocks.append(b)
  coords=[int(v[1:] or '0') for v in t[1:-1]]
  a,y,c,x,Y,z=coords if len(coords)==6 else coords*2
  assert (x-a+1)*(Y-y+1)*(z-c+1)<=32768
  if f.stem=='relief9':assert min(a,c)>=-68 and x<=63 and z<=56
  else:assert a>=-96 and x<=95 and c>=-176 and z<=31
 allblocks.update(blocks)
 rows.append((f.stem,len(blocks),len(set(blocks))))
print(rows,len(allblocks))
for file in (r/'dist').rglob('*.json'):json.loads(file.read_text(encoding='utf8'))
qs=json.loads((r/'dist/overrides/config/ftbquests/quests/chapters/eclip.snbt').read_text(encoding='utf8'))['quests']
ids={q['id'] for q in qs}
assert len(ids)==len(qs)==101
for q in qs:
 assert set(q['dependencies'])<=ids
 assert (root.parent/'advancement'/(q['tasks'][0]['advancement'].split(':')[1]+'.json')).is_file()
print('quests OK')
for i in range(9):
 parts=sorted((root/'build').glob(f'p{i}_*.mcfunction'),key=lambda p:int(p.stem.split('_')[-1]))
 assert len(parts)==len((root/'stage'/f'p{i}.mcfunction').read_text().splitlines()),i
 cmds=[l for part in parts for l in part.read_text(encoding='utf8').splitlines() if l.startswith(('setblock','fill'))]
 last=(root/f'relief{i}.mcfunction').read_text().splitlines()
 assert '\n'.join(last) in '\n'.join(cmds)
 if i<8:
  front=(root/f'facade{i}.mcfunction').read_text().splitlines()
  assert cmds[-len(front):]==front
 for line in cmds:
  block=line.split()[-1].split('[')[0]
  assert block in states,block
print('final stream OK')
for p in sorted((r/'Test/config/worldedit/schematics').glob('*094.schem')):
 s=n.load(p)['Schematic']
 pal=s['Blocks']['Palette']
 print(p.stem,len(pal),'states',len([k for k in pal if '_stairs[' in k]),'stairs',len([k for k in pal if '_slab[' in k]),'slabs')
