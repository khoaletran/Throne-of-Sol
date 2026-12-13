from pathlib import Path
import json,re,sys
o=Path(__file__).parent/('storybuild' if '--story-build' in sys.argv else 'dist099')/'overrides'
d=o/'config/paxi/datapacks/eclipse/data/sol/function'
def f(k):return (d/(k+'.mcfunction')).read_text(encoding='utf8')
a=f('story/archive')
assert 'matches 40..79' in f('story/menu')
assert 'solstory matches 4 if score @s td matches 40..79' in f('story/answer')
assert 'solstory matches 47 if score @s td matches 80..' in a
assert 'solstory matches 71 if score @s td matches 81..' in a
assert next(x for x in a.splitlines() if 'matches 71 ' in x).count('=true')==8
assert 'ngừng điểm' not in f('victory8') and 'đồng loạt ngân vang' in f('victory8')
assert 'Dẫn Đường chính là' in f('victory7')
assert len(re.findall('if score @s race matches',f('vow')))==9
for i in range(8):
 assert 'Dẫn Đường chính là' not in f('story/page_'+str(i+20))
 assert f'solstory matches {30+i} if entity @s[advancements={{sol:side{i}=true}}]' in a
 assert 'Miên' in f('side'+str(i))
 assert 'Bệ điều khiển' in f('story/device'+str(i))
 assert 'tellraw' not in f(f'read{i}_2')
 for j in range(3):
  t=f(f'touch/s{i}_{j}')
  assert 'Bệ điều khiển' not in t
  assert t.count('tellraw')==2 and not any(row.startswith('tellraw') for row in t.splitlines())
 assert 'Đọc lại lời chứng' in f('victory'+str(i))
for p in (d/'story').glob('*.mcfunction'):
 for row in p.read_text(encoding='utf8').splitlines():
  if 'tellraw @s ' in row:
   json.loads(row.split('tellraw @s ')[1])
  for n in re.findall('solstory set ([0-9]+)',row):
   if int(n)>=8:assert 'solstory matches '+n+' ' in a,n
for i in range(9):
 for role in ['wave','mini','king','key']:assert 'tellraw' in f(f'crown/{role}{i}')
for p in (o/'patchouli_books').rglob('*.json'):
 obj=json.loads(p.read_text(encoding='utf8'))
 if 'Dẫn Đường chính là' in str(obj):assert obj['advancement'] in ('sol:q80','sol:q81')
print('Story checks OK')
