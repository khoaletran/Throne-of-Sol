from pathlib import Path
import sys
t=Path('Eclipse/Test096')
p=t/'probe.txt'
assert not p.exists()
c=['wait 42','dismiss','gamemode creative','time set noon','weather clear','clean']
for i in map(int,sys.argv[1:]):
 x=1600 if i==7 else 0
 z=24 if i==9 else 62
 tag='hub' if i==9 else 'sunhub' if i==8 else 'port'+str(i)
 dim='minecraft:overworld' if i in (7,9) else 'sol:'+'thuy kim hoa moc tho bang hai dat nhat'.split()[i]
 c+=[f'execute in {dim} at @e[tag={tag},limit=1] run tp @s ~ ~ ~{7 if i>=8 else 0} 180 8','wait 32']
 if i==9:c+=['tp @s ~ ~ ~2 180 10','wait 16','shot','tp @s ~ ~ ~-2 180 0']
 for sky in (True,False):
  key=('sky' if sky else 'deep')+str(i)
  y=232 if sky else -38
  c+=['tp @s ~'+('-2' if sky else '2')+' ~ ~-1 180 10','wait 7','click','wait 64',f'scoreboard players get #{key} lift','gamemode spectator','clean']
  if sky:c+=[f'tp @s {x-19} 276 {z+81} -167 23','wait 32','shot']
  else:c+=[f'tp @s {x+2} -25 {z+28} 176 15','wait 27','shot']
  c+=[f'tp @s {x} {y+3} {z+10} 180 -5','wait 19','shot']
  c+=[f'tp @s {x} {y+1} {z+31} 180 0',f'/pos1 {x-55-sky},{y-(22 if sky else 10)},{z-45-sky}',f'/pos2 {x+55+sky},{y+(50 if sky else 28)},{z+45}','/copy','wait 10','/schem save '+key+('096f' if sky else '096'),'wait 12']
  c+=['gamemode creative']
  if i in (9,6):
   for dx,dy,dz in [(-36,6,2),(36,6,2),(0,7,-24)]:
    c+=[f'tp @s {x+dx} {y+dy} {z+dz}','wait 8','click']
  c+=[f'tp @s {x} {y+1} {z+33}','wait 8','click','wait 18',f'execute if entity @e[tag={tag},distance=..10] run say RETURN_{key}']
p.write_text('\n'.join(c))


