from pathlib import Path as P
commands=['gamemode spectator','clean','tp @s 0 116 72 180 19','wait 110','shot','tp @s -22 97 20 -160 3','wait 48','shot']
for i,k in enumerate('thuy kim hoa moc tho bang hai overworld nhat'.split()):
 x=1600 if i==7 else 0
 dim='minecraft:overworld' if i==7 else 'sol:'+k
 commands += [f'execute in {dim} run tp @s {x+9} 102 -29 166 -13','wait 68','shot']
commands+=['execute in minecraft:overworld at @e[tag=hub,limit=1] run tp @s ~ ~ ~7 180 0','wait 40','show','gamemode creative','wait 15','stop']
p=P('Eclipse/Test/probe.txt')
assert not p.exists()
p.write_text('\n'.join(commands),encoding='utf8')
