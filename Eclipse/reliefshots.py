from pathlib import Path as P
commands=['reload','wait 160','gamemode spectator','clean','time set noon','weather clear']
commands+=['execute in minecraft:overworld at @e[tag=hub,limit=1] positioned ~ ~-1 ~ run function sol:relief9','wait 26','tp @s 0 118 80 180 19','wait 50','shot','tp @s 0 134 7 180 78','wait 32','shot','tp @s 0 74 0 180 0','wait 25','/pos1 -63,25,-68','/pos2 63,199,54','/copy','wait 27','/schem save abbey092','wait 16']
for j in range(8):commands.append(f'execute in minecraft:overworld at @e[tag=ruin{j},limit=1] positioned ~ ~-1 ~ run function sol:trim{j}')
for i,k in enumerate('thuy kim hoa moc tho bang hai overworld nhat'.split()):
 x=1600 if i==7 else 0
 dim='minecraft:overworld' if i==7 else 'sol:'+k
 commands += [f'execute in {dim} run tp @s {x+.5} 117 -48 180 0','wait 52',f'execute positioned {x} 80 0 run function sol:relief{i}','wait 16',
   f'tp @s {x+.5} 124 16 180 8','wait 44','shot',f'tp @s {x-37} 133 12 -157 14','wait 31','shot',f'tp @s {x+.5} 100 -75 180 0','wait 28',f'/pos1 {x-95},16,-175',f'/pos2 {x+95},210,20','/copy','wait 27','/schem save '+k+'092','wait 19']
 if i==8:
  commands[commands.index('tp @s 0.5 124 16 180 8',len(commands)-16)]='tp @s 0 126 -9 180 -4'
  commands[commands.index('tp @s -37 133 12 -157 14',len(commands)-16)]='tp @s -29 136 -15 -158 9'
  commands+=['tp @s 0 90 66 180 0','wait 50','execute positioned 0 80 66 run function sol:relief9','wait 25','/pos1 -63,43,-2','/pos2 63,199,120','/copy','wait 25','/schem save solar092','wait 15']
commands+=['execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0','wait 35','show','gamemode creative','scoreboard players get @s rolls','scoreboard players get @s points','scoreboard players get @s race']
p=P('Eclipse/Test/probe.txt')
assert not p.exists()
p.write_text('\n'.join(commands),encoding='utf8')
