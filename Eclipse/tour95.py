from pathlib import Path
import sys
p=Path('Eclipse/Test095/probe.txt')
assert not p.exists()
c=[]
if 'hub' in sys.argv:
 c+=['wait 140','scoreboard players set @s race 1','wait 20','dismiss','gamemode spectator','time set noon','weather clear','clean','execute at @e[tag=hub,limit=1] run tp @s ~ ~51 ~75 180 23','wait 60','shot','execute at @e[tag=hub,limit=1] run tp @s ~ ~88 ~6 180 85','wait 32','shot','execute at @e[tag=hub,limit=1] run tp @s ~ ~ ~ 180 0','wait 20','/pos1 -63,25,-68','/pos2 63,199,54','/copy','wait 20','/schem save abbey095']
for i in range(int(sys.argv[1]),int(sys.argv[2])):
 h=[80,80,80,158,112,80,80,80,80][i]
 x=1600 if i==7 else 0
 k='thuy kim hoa moc tho bang hai overworld nhat'.split()[i]
 c += [f'function sol:depart{i}','wait 240','dismiss','clean']
 angles=[(0,63,59,180,16),(-63,50,21,-145,18),(0,6,-14,180,-9)]
 if i==6:angles[1]=(-52,-34,-76,170,4)
 if i==4:angles[1]=(-82,26,15,-142,7)
 if i==8:angles=[(0,47,115,180,13),(0,55,4,180,13)]
 for j,(u,y,z,a,b) in enumerate(angles):
  c += [f'tp @s {x+u} {h+y} {z} {a} {b}','wait '+str(64 if not j else 34),'shot']
 c += [f'tp @s {x} {h+20} -75 180 0','wait 32',f'/pos1 {x-95},{h-64},-175',f'/pos2 {x+95},{h+130},20','/copy','wait 26','/schem save '+k+'095','wait 22']
p.write_text('\n'.join(c))

