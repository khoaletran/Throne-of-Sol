from pathlib import Path
import subprocess,sys
world=sys.argv[1]
subprocess.run([sys.executable,'Eclipse/duel99.py',world],check=True)
t=Path('Eclipse/Test099')
f=t/'config/paxi/datapacks/eclipse/data/sol/function'
c=['wait 145','dismiss','scoreboard players set @s race 1','gamemode creative','clean','tp @s 2 121 3 180 4','wait 62','execute if entity @e[tag=aurelius] if entity @e[tag=kael] run say DIALOGUE_OK','data get entity @e[tag=aurelius,limit=1] VariantType','trigger solstory set 2','wait 14','shot','function sol:story/tools']
for i in [0,1,3,4,5,6,7,8,2]:
 h=[81,6,172,87,163,93,6,89,81][i];x=1600 if i==7 else 0;z=-90 if i==8 else -107
 dim='minecraft:overworld' if i==7 else 'sol:'+'thuy kim hoa moc tho bang hai earth nhat'.split()[i]
 b=min(80,10*i+9)
 tap='solar' if i==8 else 'retry'+str(i)
 c+=[f'execute in {dim} run tp @s {x} {h+2} {z+17} 180 0','wait 46',f'execute at @e[tag=court{i},limit=1] run tp @s ~ ~1 ~12 180 0',f'scoreboard players set @s td {b}',f'tag @s add seal{i}',f'function sol:touch/{tap}','wait 45',f'execute if entity @e[tag=keeper{i}] run say PRESENT{i}',f'data get entity @e[tag=keeper{i},limit=1] Health','shot']
 if i!=2:c += [f'kill @e[tag=keeper{i}]']
c+=['effect give @s resistance 100 4 true','effect give @s regeneration 100 4 true','gamemode survival','tag @s add qa99','wait 640','scoreboard players get @s td','gamemode creative','wait 25','stop']
# QA-only repeated attempts, switching sides of the target while the heavy swing is active.
with (f/'tick.mcfunction').open('a') as w:
 w.write("""
execute in sol:hoa as @a[tag=qa99,scores={td=29}] at @e[tag=keeper2,limit=1] rotated as @e[tag=keeper2,limit=1] if score #clock district matches 1..7 run tp @s ^ ^ ^2
execute in sol:hoa as @a[tag=qa99,scores={td=29}] at @e[tag=keeper2,limit=1] rotated as @e[tag=keeper2,limit=1] if score #clock district matches 8..20 run tp @s ^ ^ ^-2
execute in sol:hoa as @a[tag=qa99,scores={td=29}] at @s if entity @e[tag=keeper2] run damage @e[tag=keeper2,limit=1] 10000 minecraft:player_attack by @s
""")
(t/'probe.txt').write_text('\n'.join(c))
