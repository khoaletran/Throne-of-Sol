from pathlib import Path as P
import time,sys
d=P('Eclipse/Test')
def send(items):
 p=d/'probe.txt'
 while p.exists():time.sleep(.5)
 p.with_suffix('.tmp').write_text('\n'.join(items)+'\n')
 p.with_suffix('.tmp').replace(p)
def copy(name,x,y,z,X,Y,Z):
 return [f'/pos1 {x},{y},{z}',f'/pos2 {X},{Y},{Z}','/copy','wait 22','/schem save '+name+'090','wait 18']
for i,k in enumerate('thuy kim hoa moc tho bang hai overworld nhat'.split()):
 if i<int(sys.argv[1]):continue
 x=1600 if i==7 else 0
 c=['wait 238','gamemode spectator','clean',f'tp @s {x+.5} 135 31 180 9','wait 58','shot',f'tp @s {x+47} 134 15 156 14','wait 35','shot',f'tp @s {x+.5} 92 -36 180 -23','wait 25','shot',f'tp @s {x+.5} 100 -75 180 0','wait 30']
 c+=copy(k,x-95,16,-175,x+95,210,20)
 if i==8:
  c+=['tp @s 0 116 117 180 16','wait 60','shot','tp @s 0 90 66 180 0']+copy('solar',-63,43,-2,63,199,120)
  c+=['execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~10 ~ 180 0','wait 70','show','gamemode creative','scoreboard players set @s td 80','wait 20','panel','wait 20','shot','btn Passive','wait 15','shot','btn Chủng tộc','wait 15','shot','dismiss']
 else:c+=['function sol:depart'+str(i+1)]
 send(c)
