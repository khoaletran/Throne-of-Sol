from pathlib import Path as P
commands=['reload','wait 160','gamemode spectator','clean','time set noon','weather clear']
for i,k in enumerate('thuy kim hoa moc tho bang hai overworld nhat'.split()):
 x=1600 if i==7 else 0
 dim='minecraft:overworld' if i==7 else 'sol:'+k
 commands += [f'execute in {dim} run tp @s {x+.5} 117 -48 180 0','wait 52',f'execute positioned {x} 80 0 run function sol:colour{i}','wait 16',
   f'tp @s {x+.5} 124 16 180 8','wait 44','shot',f'tp @s {x-37} 133 12 -157 14','wait 31','shot',f'tp @s {x+.5} 100 -75 180 0','wait 28',f'/pos1 {x-95},16,-175',f'/pos2 {x+95},210,20','/copy','wait 27','/schem save '+k+'091','wait 19']
commands+=['execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0','wait 35','show','gamemode creative','scoreboard players get @s rolls','scoreboard players get @s points','scoreboard players get @s race']
p=P('Eclipse/Test/probe.txt')
assert not p.exists()
p.write_text('\n'.join(commands),encoding='utf8')
