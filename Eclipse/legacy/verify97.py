# Dedicated Creative QA clone only. Test each puzzle, floor lock and boss with server functions.
from pathlib import Path
import zipfile,sys
t=Path('Eclipse/Test097')
p=t/'probe.txt'
assert not p.exists()
if 'open' in sys.argv:
 folder=t/'saves/Nhat-thuc-097'
 assert not folder.exists()
 with zipfile.ZipFile('Eclipse/Ban-giao-097/Creative-097.zip') as f:
  assert all(n.startswith('Nhat-thuc-097/') and '..' not in n for n in f.namelist())
  f.extractall(t/'saves')
 (t/'checkargs.txt').write_text((t/'args.txt').read_text().replace('"Temples"','"Nhat-thuc-097"'))
 opts=(t/'options.txt').read_text()
 opts='\n'.join(line for line in opts.splitlines() if not line.startswith(('renderClouds:','renderDistance:')))
 (t/'options.txt').write_text(opts+'\nrenderClouds:"false"\nrenderDistance:11\n')
c=['wait 95','scoreboard players set @s race 1','dismiss','gamemode creative','clean','time set noon','wait 30','execute if dimension sol:tuvien run say ABBEY_REOPEN','function sol:land97','wait 40','execute if entity @e[tag=landing,distance=..10] run say LANDING_REOPEN','function sol:visit/sky4','wait 72','execute if entity @e[tag=homesky4,distance=..7] run say OLD_SKY_OK','function sol:visit/deep6','wait 65','execute if entity @e[tag=homedeep6,distance=..7] run say OLD_DEEP_OK']
for i in [1,6,2,4,5,7,3,0]:
 x=1600 if i==7 else 0
 h=[80,96,171,86,162,92,96,88][i]
 c += [f'function sol:depart{i}','wait 60','clean',f'scoreboard players set @s td {10*i+5}']
 if i in (2,4,7,0,3):
  u,y,z,a,b={2:(-9,62,25,-175,20),4:(1,53,18,180,16),7:(-23,67,36,-170,5),0:(0,52,16,180,13),3:(0,44,11,180,12)}[i]
  c += ['gamemode spectator',f'tp @s {x+u} {h+y} {z} {a} {b}','wait 56','shot',f'tp @s {x} {h+1} -57 180 0','gamemode creative']
 c += [f'function sol:touch/s{i}_{j}' for j in range(3)]
 if i==2:c+=['function sol:touch/drill']
 for b in ['00221','0221','201','02','0021','2210','021','1012'][i]:
  if i==6:c+=['scoreboard players set #gust bell '+{'0':'2','2':'7','1':'12'}[b]]
  c+=[f'function sol:touch/ans{i}_{b}']
 c += [f'execute if score @s td matches {10*i+9} run say PUZZLE_{i}_OK']
 if i in (1,6):
  c += ['tp @s 0 97 -68 180 0','wait 14','click','wait 15',f'function sol:touch/down{i}_0',f'execute if score @s depth97 matches 0 if entity @s[y=77,dy=1] run say LOCK_{i}_OK']
  for j,seq in enumerate(['01','110','100'] if i==1 else ['10','010','01']):
   for b in seq:
    if i==6 and j==2:c+=['scoreboard players set #gust bell '+('12' if b=='0' else '2')]
    c+=[f'function sol:touch/lock{i}_{j}_{b}']
   c+=[f'function sol:touch/down{i}_{j}',f'execute if score @s depth97 matches {j+1} if entity @s[y={[55,33,6][j]},dy=1] run say FLOOR_{i}_{j+1}_OK']
 y=6 if i in (1,6) else h+1
 c += [f'tp @s {x} {y} -83 180 0','wait 11','click','wait 28',f'execute at @e[tag=court{i},limit=1] if entity @e[tag=keeper{i},distance=..30] run say BOSS_{i}_OK','shot']
c+=['function sol:abbey97','wait 40','stop']
p.write_text('\n'.join(c))

