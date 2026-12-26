import audit96 as a,audit97 as b
from pathlib import Path
import json
r=Path('Eclipse/dist098/overrides/config/paxi/datapacks/eclipse/data/sol')
a.f=b.fs=r/'function'
for i in range(10):
 for k in ('deep','sky'):
  key=k+str(i)
  sky=k=='sky'
  blocks,pal=a.simulate(key,sky)
  cmd=(a.f/f'wild/finish{key}.mcfunction').read_text()
  assert cmd.count('LootTable:')==cmd.count('summon ')==3
  for suffix in ('','_core'):
   assert len(json.loads((r/f'loot_table/wild/{key}{suffix}.json').read_text())['pools'])==3+bool(suffix)
  for x,y,z in [(-36,6,3),(38,6,3),(1,7,-25)]:
   h=y+(22 if sky else 10);u=x+55+sky;v=z+45+sky
   assert not blocks[h+1,v,u],(key,x,y,z)
   blocks[h,v,u]=pal.setdefault('chest',len(pal))
  assert a.walk(blocks,pal,sky)>0
for i in (1,6):
 blocks,pal,y=b.simulate(i)
 miss=b.walk(blocks,pal,y,i)
 assert not miss,(i,miss)
 for x,z,hi,lo in [(0,-71,0,-20),(3,-128,-20,-42),(-3,-128,-42,-64),(3,-128,-64,-91)]:
  v=z+176;u=x+96
  assert blocks[hi+y,v,u]==pal['iron_block']
  for h in range(lo+1,hi):
   assert blocks[h+y,v,u]==pal['ladder[facing=south]'],(i,h,x)
   assert blocks[h+y,v-1,u]!=0
  for h in [lo+1,lo+2]:
   assert not blocks[h+y,v+(x!=0),u+(x==0)]
for p in (a.f/'shaft').glob('*.mcfunction'):
 assert 'tp @' not in p.read_text(encoding='utf8')
print('20 layouts + 60 chest clearances + 40 loot tables + 8 shafts OK')
