from pathlib import Path as P
p=P('Eclipse/Test/probe.txt')
assert not p.exists()
c=['wait 250','scoreboard players set @s race 1','wait 30','dismiss','gamemode spectator','time set noon','weather clear','clean','tp @s 0 116 72 180 19','wait 80','shot','tp @s 0 134 7 180 78','wait 40','shot','tp @s -22 97 20 -160 3','wait 30','shot']
for i,h in enumerate([80,80,80,158,112,80,80,80,80]):
 x=1600 if i==7 else 0
 c += [f'function sol:depart{i}','wait 270','dismiss','clean']
 angles=[(0,48,23,180,9),(-52,55,12,-150,16),(10,21,-30,165,-14)]
 if i==3:angles=[(0,16,30,180,0),(-88,12,-5,-142,6),(0,-16,-23,180,-12)]
 if i==4:angles=[(0,49,24,180,10),(-78,23,2,-144,11),(44,-42,-116,180,0)]
 if i==6:angles=[(0,47,23,180,7),(44,-53,-115,180,-4),(29,-48,-129,-114,7)]
 if i==2:angles[1]=(20,46,8,156,12)
 if i==8:angles=[(0,46,-9,180,-4),(-29,56,-15,-158,9),(0,44,116,180,15)]
 for j,(u,y,z,a,b) in enumerate(angles):
  c += [f'tp @s {x+u} {h+y} {z} {a} {b}','wait '+str(58 if not j else 36),'shot']
 k='thuy kim hoa moc tho bang hai overworld nhat'.split()[i]
 c += [f'tp @s {x} {h+20} -75 180 0','wait 32',f'/pos1 {x-95},{h-64},-175',f'/pos2 {x+95},{h+130},20','/copy','wait 28','/schem save '+k+'093','wait 20']
p.write_text('\n'.join(c))
