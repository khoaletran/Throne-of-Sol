from pathlib import Path as P
from collections import deque
import sys, re, json
r=P('Eclipse')
build=r/'dist095/overrides/config/paxi/datapacks/eclipse/data/sol/function'
exec((r/'check09.py').read_text().split('for p in sorted')[0].replace(' print(path.stem',' assert all(reached), (path.stem,[g for g,r in zip(goals,reached) if not r])\n print(path.stem'))
stories=[(0,0,0,0,0,'')]*8
exec((r/'trials.py').read_text(encoding='utf8'))
for i,limit in enumerate(count):
 for v in range(limit):
  q=deque([v]);seen={v}
  while q:
   a=q.popleft()
   if a==-1:break
   for j in range(3):
    b=transition(i,a,j)
    assert -1<=b<limit
    if b not in seen:seen.add(b);q.append(b)
  assert -1 in seen,(i,v)
for i in range(9):
 parts=list((build/'build').glob(f'p{i}_*.mcfunction'))
 assert len(parts)==len((build/f'stage/p{i}.mcfunction').read_text().splitlines())
for p in build.parent.rglob('*.json'):json.loads(p.read_text(encoding='utf8'))
print('Reachable from',sum(count),'device states. Valid stages and JSON.')
import nbtlib as n
s=r/'Test095/config/worldedit/schematics'
for k in 'abbey thuy kim hoa moc tho bang hai overworld nhat'.split():
 p=s/(k+('095' if k in ('abbey','nhat') else '095b')+'.schem')
 if p.exists():check(p)
 else:print('pending',k)


