from pathlib import Path
import shutil
t=Path('Eclipse/Test097')
shutil.copytree('Eclipse/dist098/overrides',t,dirs_exist_ok=True)
code=Path('Eclipse/test98.py').read_text(encoding='utf-8-sig')
part=code[code.index('for i in [1,6]'):code.index("c+=['gamemode creative','scoreboard")]
c=['wait 120','dismiss','clean','scoreboard players set @s race 1']
exec(part.replace("'wait 194'","'wait 68'"))
c+=['gamemode creative','execute in minecraft:overworld run tp @s 960 154 960','wait 160','data get storage sol:field arg','scoreboard players get #7_2_2 district','execute if block 961 239 935 chest run say RANDOM_SKY','execute if block 961 -31 935 chest run say RANDOM_DEEP','execute as @e[tag=field98] run scoreboard players get @s district','forceload query']
for j,k in enumerate(['deep7','sky9']):
 x=1344+384*j
 c+=['gamemode spectator',f'tp @s {x} 140 960','wait 37',f'forceload add {x-56} 914 {x+56} 1006','wait 122','execute as @e[tag=field98] run scoreboard players get @s district']
 import textwrap; exec(textwrap.dedent(code[code.index(' y=-38'):code.index("c+=['function sol:abbey97'")]))
c+=['function sol:abbey97','wait 30','stop']
(t/'probe.txt').write_text('\n'.join(c))

