from pathlib import Path
import zipfile,shutil
r=Path('Eclipse')
t=r/'Test097'
folder=t/'saves/Fresh097'
assert not folder.exists()
with zipfile.ZipFile(r/'Ban-giao-097/Creative-097.zip') as z:
 for name in z.namelist():
  assert name.startswith('Nhat-thuc-097/') and '..' not in name
  dest=folder/name.removeprefix('Nhat-thuc-097/')
  dest.parent.mkdir(parents=True,exist_ok=True)
  dest.write_bytes(z.read(name))
assert (folder/'level.dat').is_file()
shutil.copytree(r/'dist097/overrides/config/paxi',t/'config/paxi',dirs_exist_ok=True)
(t/'freshargs.txt').write_text((t/'checkargs.txt').read_text().replace('"Nhat-thuc-097"','"Fresh097"'))
c=['wait 105','scoreboard players set @s race 1','dismiss','wait 40','clean','execute if dimension sol:tuvien if entity @e[tag=hub,distance=..10] run say REOPEN_ABBEY_OK','gamemode spectator','tp @s 0 171 74 180 23','wait 52','shot','tp @s -46 107 82 -152 -13','wait 28','shot','gamemode survival','tp @s 0 110 74','wait 93','execute if dimension minecraft:overworld if entity @e[tag=landing,distance=..10] run say DROP_OK','gamemode creative','execute at @e[tag=landing,limit=1] run tp @s ~ ~ ~-2','wait 16','click','wait 42','execute if dimension sol:tuvien run say GATE_OK']
for i in [2,7,4,0,3,5,1,6]:
 x=1600 if i==7 else 0
 y=[80,96,171,86,162,92,96,88][i]
 c+=[f'function sol:depart{i}','wait 58','gamemode spectator','clean']
 if i in (1,6):
  c += [f'scoreboard players set @s td {i*10+8}',f'function sol:unlock{i}',f'function sol:touch/descend{i}']
  for j,seq in enumerate(['01','110','100'] if i==1 else ['10','010','01']):
   c+=[f'function sol:touch/down{i}_{j}',f'execute if score @s depth97 matches {j} if entity @s[y={[77,55,33][j]},dy=1] run say DENIED_{i}_{j}']
   for b in seq:
    if i==6 and j==2:c+=['scoreboard players set #gust bell '+('12' if b=='0' else '2')]
    c+=[f'function sol:touch/lock{i}_{j}_{b}']
   c+=[f'function sol:touch/down{i}_{j}',f'execute if score @s depth97 matches {j+1} if entity @s[y={[55,33,6][j]},dy=1] run say PASSED_{i}_{j}']
 else:c+=[f'scoreboard players set @s td {i*10+9}']
 if i==2:angle=(4,49,28,-179,20)
 if i==7:angle=(-45,65,54,-161,5)
 if i==4:angle=(-15,44,-31,-171,13)
 if i==0:angle=(-19,40,-23,-167,12)
 if i==3:angle=(-12,36,-26,-173,12)
 if i==5:angle=(-14,42,-1,-168,8)
 if i==1:angle=(-12,24,0,-171,9)
 if i==6:angle=(5,-55,-79,170,9)
 a,h,z,pitch,vert=angle
 c += [f'tp @s {x+a} {y+h} {z} {pitch} {vert}','wait 46','shot']
 h=6 if i in (1,6) else y+1
 c += [f'tp @s {x} {h} -83 180 0','gamemode creative','wait 14','click','wait 25',f'execute at @e[tag=court{i},limit=1] if entity @e[tag=keeper{i},distance=..34] run say KEEPER_{i}_OK','gamemode spectator',f'tp @s {x-6} {h+6} -94 -156 13','wait 16','shot']
c+=['stop']
(t/'probe.txt').write_text('\n'.join(c))

