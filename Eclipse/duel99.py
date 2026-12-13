from pathlib import Path
from zipfile import ZipFile
import subprocess,sys
r=Path('Eclipse')
world=sys.argv[1]
s=r/'Test099/saves'/world
if not s.exists():
 with ZipFile(r/'Ban-giao-097/Creative-097.zip') as f:
  for k in f.namelist():
   assert k.startswith('Nhat-thuc-097/') and '..' not in k
   p=s/k.removeprefix('Nhat-thuc-097/');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(f.read(k))
c=['wait 140','scoreboard players set @s race 1','dismiss','gamemode creative','clean','wait 35','execute if entity @e[tag=aurelius] run say STORY_OK']
for i in ([int(x) for x in sys.argv[2:]] or list(range(9))):
 h=[81,6,172,87,163,93,6,89,81][i];x=1600 if i==7 else 0;z=-90 if i==8 else -107
 dim='minecraft:overworld' if i==7 else 'sol:'+'thuy kim hoa moc tho bang hai earth nhat'.split()[i]
 b=min(80,10*i+9)
 tap='solar' if i==8 else 'retry'+str(i)
 c+=[f'execute in {dim} run tp @s {x} {h+2} {z+17} 180 0','wait 53',f'execute at @e[tag=court{i},limit=1] run tp @s ~ ~1 ~16 180 0',f'scoreboard players set @s td {b}',f'function sol:touch/{tap}','wait 9',f'execute if entity @e[tag=keyboss{i}] unless entity @e[tag=keeper{i}] run say MINI{i}',f'data get entity @e[tag=keyboss{i},limit=1] Health',f'damage @e[tag=keyboss{i},limit=1] 10000 minecraft:generic_kill by @s','wait 25',f'execute if entity @s[tag=seal{i}] if score @s td matches {b} run say SEAL{i}',f'kill @e[tag=keyboss{i}]',f'tag @s add seal{i}',f'function sol:touch/{tap}','wait 15',f'execute if entity @e[tag=keeper{i}] run say KING{i}',f'data get entity @e[tag=keeper{i},limit=1] Health','shot',f'data modify entity @e[tag=keeper{i},limit=1] Health set value 25f','wait 10',f'execute if entity @e[tag=cohort{i}] run say WAVE{i}',f'damage @e[tag=keeper{i},limit=1] 10000 minecraft:generic_kill by @s','wait 25',f'execute if score @s td matches {b+1} run say WON{i}']
c+=['wait 50','stop']
Path('Eclipse/duels99.txt').write_text('\n'.join(c))
subprocess.run([sys.executable,'Eclipse/lab99.py',world,'Eclipse/duels99.txt'],check=True)
