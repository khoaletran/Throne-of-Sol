from pathlib import Path
import shutil
t=Path('Eclipse/Test097')
shutil.copytree('Eclipse/dist098/overrides',t,dirs_exist_ok=True)
# Probe-only command to approach the coordinates actually drawn for the cell.
p=t/'config/paxi/datapacks/eclipse/data/sol/function/probe98.mcfunction'
p.write_text('$tp @s $(u) 155 $(v)\n')
c=['wait 120','dismiss','gamemode creative','clean','time set noon']
for j in [2,5,6]:
 x=j*384+192
 if j==2:c+=['scoreboard players reset #7_2_2 district']
 c+=[f'execute in minecraft:overworld run tp @s {x} 155 960','wait 44','function sol:wild/scan7','data get storage sol:field arg','function sol:probe98 with storage sol:field arg','wait 206',f'scoreboard players get #7_{j}_2 district','execute positioned ~ ~ ~34 positioned over motion_blocking_no_leaves run summon marker ~ ~ ~ {Tags:["testheight"]}','data get entity @e[tag=testheight,limit=1] Pos','kill @e[tag=testheight]','execute as @e[tag=field98] run scoreboard players get @s district','forceload query']
 for h in [-38,232]:
  c+=[f'execute if block ~1 {h+7} ~-25 chest run say CHEST_{j}_{h}',f'data get block ~1 {h+7} ~-25 LootTable',f'execute if block ~ {h+(1 if h<0 else 0)} ~34 ladder run say LADDER_{j}_{h}']
 c+=['execute if entity @e[tag=wildguard,distance=..240] run say GUARDS','gamemode spectator','tp @s ~ 126 ~51 180 40','wait 23','shot','gamemode creative']
c+=['function sol:abbey97','wait 25','stop']
(t/'probe.txt').write_text('\n'.join(c))

