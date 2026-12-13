from pathlib import Path as P
import time,sys
d=P('Eclipse/Test')
def send(items):
 p=d/'probe.txt'
 while p.exists():time.sleep(.5)
 p.with_suffix('.tmp').write_text('\n'.join(items)+'\n')
 p.with_suffix('.tmp').replace(p)
def copy(name,x,y,z,X,Y,Z):
 return [f'/pos1 {x},{y},{z}',f'/pos2 {X},{Y},{Z}','/copy','wait 26','/schem save '+name+'09','wait 24']
for i,k in enumerate('thuy kim hoa moc tho bang hai overworld nhat'.split()):
 if i<int(sys.argv[1]):continue
 x=1600 if i==7 else 0
 c=['wait 360','gamemode spectator','clean',f'tp @s {x+.5} 132 20 180 11','wait 85','shot',f'tp @s {x+47} 139 2 154 16','wait 56','shot',f'tp @s {x+.5} 92 -36 180 -23','wait 36','shot',f'tp @s {x+.5} 100 -75 180 0','wait 30']
 c+=copy(k,x-95,16,-175,x+95,205,20)
 if i==8:
  c+=['tp @s 0 116 117 180 16','wait 60','shot','tp @s 0 90 66 180 0']+copy('solar',-63,43,-2,63,199,120)
  c+=['execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~10 ~ 180 0','wait 70']+copy('abbey',-63,25,-68,63,185,54)
 else:c+=['function sol:depart'+str(i+1)]
 send(c)
