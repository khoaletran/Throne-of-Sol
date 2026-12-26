from pathlib import Path
import zipfile
r=Path('Eclipse')
t=r/'Test096'
folder=t/'saves/Nhat-thuc-096'
assert not folder.exists()
with zipfile.ZipFile(r/'Ban-giao-096/The-gioi-Creative-096.zip') as f:
 assert all(n.startswith('Nhat-thuc-096/') and '..' not in n for n in f.namelist())
 f.extractall(t/'saves')
assert (folder/'level.dat').exists()
args=(t/'args.txt').read_text().replace('"Strata"','"Nhat-thuc-096"')
assert '"Nhat-thuc-096"' in args
(t/'checkargs.txt').write_text(args)
c=['wait 75','scoreboard players set @s race 1','wait 20','dismiss','function sol:tour','wait 18']
for i in [4,6,9]:
 for side in ['sky','deep']:
  y=233 if side=='sky' else -37
  c+=[f'function sol:visit/{side}{i}','wait 45',f'execute if entity @s[y={y},dy=1] if block ~ ~-1 ~ deepslate_tiles run say TILE_{side}{i}',f'execute if entity @e[tag=home{side}{i},distance=..6] run say SAVED_{side}{i}']
c+=['function sol:visit/dock9','wait 50','execute if entity @e[tag=tosky9,distance=..7] if entity @e[tag=todeep9,distance=..7] run say SAVED_HUB','wait 10','stop']
(t/'probe.txt').write_text('\n'.join(c))

