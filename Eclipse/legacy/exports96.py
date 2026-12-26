from pathlib import Path
p=Path('Eclipse/Test096/probe.txt')
assert not p.exists()
c=['gamemode spectator','clean']
for i,dim in [(9,'minecraft:overworld'),(6,'sol:hai'),(4,'sol:tho'),(3,'sol:moc')]:
 z=24 if i==9 else 62
 c += [f'execute in {dim} run tp @s 0 233 {z+31} 180 0','wait 42',f'/pos1 -56,210,{z-46}',f'/pos2 56,282,{z+45}','/copy','wait 15',f'/schem save sky{i}096f','wait 15',f'tp @s -31 258 {z+54} -150 17','wait 30','shot']
c+=['execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0','wait 28','gamemode creative','show']
p.write_text('\n'.join(c))

