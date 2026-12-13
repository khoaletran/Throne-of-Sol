from pathlib import Path as P
c=['reload','wait 160','clean']
for i,h in enumerate([80,80,80,158,112,80,80,80]):
 x=1600 if i==7 else 0
 k='thuy kim hoa moc tho bang hai overworld'.split()[i]
 dim='minecraft:overworld' if i==7 else 'sol:'+k
 c+=[f'execute in {dim} run tp @s {x} {h+40} -60 180 0','wait 45',f'execute positioned {x} {h} 0 run function sol:facade{i}','wait 30']
 angles=[(0,47,22,180,10),(-52,58,14,-150,14),(9,25,-26,166,-17)]
 if i==3:angles=[(0,38,36,180,4),(-93,14,0,-144,7),(-50,-15,13,-160,-11)]
 if i==4:angles=[(0,49,28,180,10),(-75,32,18,-146,13),(44,-42,-116,180,0)]
 if i==6:angles=[(0,46,27,180,8),(-50,47,19,-152,12),(44,-53,-115,180,-4)]
 for j,(u,y,z,a,b) in enumerate(angles):
  c += [f'tp @s {x+u} {h+y} {z} {a} {b}','wait '+str(45 if not j else 31),'shot']
 c += [f'tp @s {x} {h+20} -75 180 0','wait 28',f'/pos1 {x-95},{h-64},-175',f'/pos2 {x+95},{h+130},20','/copy','wait 26','/schem save '+k+'094','wait 18']
c+=['execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0','wait 45','show','gamemode creative']
p=P('Eclipse/Test/probe.txt')
assert not p.exists()
p.write_text('\n'.join(c))
