from pathlib import Path
import shutil
t=Path('Eclipse/Test097')
assert not (t/'probe.txt').exists()
shutil.copytree('Eclipse/dist097/overrides/config/paxi',t/'config/paxi',dirs_exist_ok=True)
c=['wait 95','dismiss','gamemode spectator','clean','time set noon']
for i,k in enumerate('thuy kim hoa moc tho bang hai earth'.split()):
 x=1600 if i==7 else 0
 dim='minecraft:overworld' if i==7 else 'sol:'+k
 h=[80,96,171,86,162,92,96,88][i]
 y=5 if i in (1,6) else h
 low=-99 if i in (1,6) else -49
 high=[98,56,76,83,86,124,56,136][i]
 a=f'{x-96} -176 {x+95} 31'
 c += [f'execute in {dim} run tp @s {x} {h+1} -75 180 0',f'forceload add {a}','wait 60',f'execute positioned {x} {h} 0 run function sol:inlay{i}','wait 15']
 c += [f'/pos1 {x-96},{h+low},-176',f'/pos2 {x+95},{h+high},27','/copy','wait 23',f'/schem save {k}097c','wait 17']
 c += [f'tp @s {x} {y+19} -82 180 29','wait 26','shot',f'tp @s {x} {y+(21 if i in (1,6) else 31)} -107 180 90','wait 14','shot',f'forceload remove {a}',f'forceload add {x} 0',f'forceload add {x} -90',f'forceload add {x} -107']
c+=['function sol:abbey97','wait 45','stop']
(t/'probe.txt').write_text('\n'.join(c))
