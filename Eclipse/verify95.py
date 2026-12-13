from pathlib import Path
import shutil
r=Path('Eclipse')
t=r/'Test095'
p=t/'probe.txt'
assert not p.exists()
shutil.copytree(r/'dist095/overrides/config',t/'config',dirs_exist_ok=True)
c=['reload','wait 140','dismiss','clean','gamemode spectator']
for i,k in enumerate('thuy kim hoa moc tho bang hai overworld'.split()):
 x=1600 if i==7 else 0
 dim='minecraft:overworld' if i==7 else 'sol:'+k
 h=[80,80,80,158,112,80,80,80][i]
 c += [f'execute in {dim} run tp @s {x} {h+20} -75 180 0','wait 55',f'execute positioned {x} {h} 0 run function sol:skyline{i}','wait 28',f'/pos1 {x-95},{h-64},-175',f'/pos2 {x+95},{h+130},20','/copy','wait 22','/schem save '+k+'095b','wait 20']
 c += [f'tp @s {x} {h+52} 39 180 13','wait 58','shot',f'tp @s {x-46} {h+29} 11 -149 11','wait 35','shot']
 if i==6:c+=[f'tp @s -62 {h-35} -85 170 7','wait 32','shot']
 c += [f'tp @s {x} {h+2} -57 180 0','wait 18',f'function sol:read{i}_2']
 if i==2:c+=['function sol:touch/drill']
 for button in ['00221','0221','201','02','0021','2210','021','1012'][i]:
  if i==6:c+=['scoreboard players set #gust bell '+{'0':'2','2':'7','1':'12'}[button]]
  c+=[f'function sol:touch/ans{i}_{button}']
 c += ['scoreboard players get @s td']
c+=['execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~48 ~83 180 14','wait 85','shot']
p.write_text('\n'.join(c))

