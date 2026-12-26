from pathlib import Path
p=Path('Eclipse/Test095/probe.txt')
assert not p.exists()
c=['time set noon','weather clear','gamemode spectator','clean','tp @s 0 85 25 180 3','wait 65','shot','tp @s 50 66 18 180 -6','wait 40','shot']
for i,k in enumerate('thuy kim hoa moc tho bang hai overworld'.split()):
 x=1600 if i==7 else 0
 dim='minecraft:overworld' if i==7 else 'sol:'+k
 h=[80,80,80,158,112,80,80,80][i]
 c += [f'execute in {dim} run tp @s {x+3} {h-4} -28 -131 -11','wait 58','shot',f'tp @s {x+50} {h+2} -78 -174 -9','wait 42','shot']
c+=['tp @s 1600 131 35 180 15','wait 62','shot']
p.write_text('\n'.join(c))

