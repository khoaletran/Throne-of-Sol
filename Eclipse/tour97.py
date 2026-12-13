from pathlib import Path
import sys
p=Path('Eclipse/Test097/probe.txt')
assert not p.exists()
c=[]
if 'hub' in sys.argv:
 c+=['wait 200','scoreboard players set @s race 1','dismiss','gamemode creative','time set noon','clean','wait 35','execute if dimension sol:tuvien run say SPAWN_ABBEY','function sol:abbey97','wait 35','tp @s 0 21 0','wait 46','execute if dimension minecraft:overworld if entity @e[tag=landing,distance=..9] run say VOID_OK','tp @s 0 ~ -2','wait 16','click','wait 45','execute if dimension sol:tuvien run say ASCEND_OK','gamemode spectator','execute in sol:tuvien run tp @s -28 174 100 -165 21','wait 67','shot','tp @s 0 108 103 180 -7','wait 36','shot','tp @s 0 121 7 180 0','wait 27','/pos1 -64,72,-68','/pos2 63,231,56','/copy','wait 15','/schem save abbey097','wait 14']
 if 'only' in sys.argv:c+=['function sol:land97']
for i in [int(v) for v in sys.argv[1:] if v.isdecimal()]:
 x=1600 if i==7 else 0
 h=[80,96,171,86,162,92,96,88,80][i]
 k='thuy kim hoa moc tho bang hai earth nhat'.split()[i]
 c+=['dismiss','gamemode spectator',f'function sol:depart{i}','wait '+str(210 if i in (7,5,8) else 150),'clean',f'scoreboard players get #p{i} td']
 angles=[(-15,55,43,-173,17),(0,18,-79,180,10)]
 if i==0:angles=[(-21,54,34,-171,15),(0,12,-77,180,6)]
 if i==1:angles=[(-22,38,33,-165,12),(0,-10,-80,180,10),(0,-32,-80,180,10),(0,-54,-80,180,10),(0,-78,-79,180,10)]
 if i==2:angles=[(-56,62,57,-158,20),(57,-12,35,157,-12),(0,16,-74,180,3)]
 if i==3:angles=[(-19,55,32,-172,16),(-9,9,-79,-168,0)]
 if i==4:angles=[(-33,64,65,-166,19),(-75,-14,41,-150,-13),(0,15,-76,180,7)]
 if i==5:angles=[(-36,61,40,-157,18),(0,11,-13,180,-4),(0,14,-78,180,2)]
 if i==6:angles=[(-22,38,35,-165,15),(0,-10,-80,180,10),(0,-32,-80,180,10),(0,-54,-80,180,10),(0,-78,-79,180,10)]
 if i==7:angles=[(-35,84,59,-167,13),(0,20,-14,180,-5),(0,12,-78,180,0)]
 if i==8:angles=[(0,31,110,180,9),(0,17,-75,180,8)]
 for j,(u,y,z,a,b) in enumerate(angles):
  c+=[f'tp @s {x+u} {h+y} {z} {a} {b}','wait '+str(75 if not j else 31),'shot']
 if i!=8:
  low= -99 if i in (1,6) else -49
  high=[98,56,76,83,86,124,56,136][i]
  c+=[f'tp @s {x} {h+1} -75 180 0','wait 40',f'/pos1 {x-96},{h+low},-176',f'/pos2 {x+95},{h+high},27','/copy','wait 21',f'/schem save {k}097','wait 18']
p.write_text('\n'.join(c))

