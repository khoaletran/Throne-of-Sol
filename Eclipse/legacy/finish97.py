from pathlib import Path as P
import shutil
r=P('Eclipse')
t=r/'Test097';p=t/'probe.txt'
assert not p.exists()
shutil.copytree(r/'dist097/overrides/config/paxi',t/'config/paxi',dirs_exist_ok=True)
c=['reload','wait 145','dismiss','gamemode spectator','clean','time set noon']
for i in [9,5,7,2,4,3,0,1,6]:
 x=1600 if i==7 else 0
 h=[80,96,171,86,162,92,96,88,80,120][i]
 k='thuy kim hoa moc tho bang hai earth nhat abbey'.split()[i]
 dim='minecraft:overworld' if i==7 else 'sol:tuvien' if i==9 else 'sol:'+k
 # The render distance and simulation distance both cover commands at the work origin via build tickets.
 z=-75 if i!=9 else 0
 a='-64 -68 63 56' if i==9 else f'{x-96} -176 {x+95} 31'
 c += [f'execute in {dim} run tp @s {x} {h+1} {z} 180 0',f'forceload add {a}','wait 56',f'execute positioned {x} {h} 0 run function sol:refine{i}','wait 25']
 low=-99 if i in (1,6) else -49
 high=[98,56,76,83,86,124,56,136,96,111][i]
 c+=[f'/pos1 {x-96},{h+low},-176' if i!=9 else '/pos1 -64,72,-68',f'/pos2 {x+95},{h+high},27' if i!=9 else '/pos2 63,231,56','/copy','wait 20',f'/schem save {k}097b','wait 13',f'forceload remove {a}',f'forceload add {x} 0']
 if i!=9:c += [f'forceload add {x} -90',f'forceload add {x} -107']
 if i==9:c+=['forceload add 0 0']
 if i in (1,6):
  angles=[(-21,38,15,-165,16),(-7,-10,-77,-168,12),(7,-32,-76,166,12),(-5,-55,-76,-169,9),(0,-80,-78,180,3)]
 elif i==9:angles=[(-26,50,85,-163,21),(0,-6,84,180,-9)]
 else:
  angles=[(-27,52,6,-166,17),(0,11,-79,180,5)]
  if i==7:angles=[(-48,78,0,-157,7),(0,21,-12,180,-7),(0,13,-78,180,-2)]
  if i==5:angles=[(-47,58,13,-152,14),(0,11,-11,180,-9),(0,14,-79,180,-3)]
  if i==4:angles=[(-28,55,1,-165,21),(-88,-17,-6,-133,-16),(0,14,-77,180,7)]
  if i==2:angles=[(-52,53,-3,-152,20),(65,-9,-14,139,-12),(0,16,-77,180,5)]
 for j,(u,y,v,a,b) in enumerate(angles):
  c += [f'tp @s {x+u} {h+y} {v} {a} {b}','wait '+str(69 if not j else 30),'shot']
p.write_text('\n'.join(c))

