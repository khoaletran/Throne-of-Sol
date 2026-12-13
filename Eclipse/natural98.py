from pathlib import Path
p=Path('Eclipse/Test097/probe.txt')
c=['wait 168','dismiss','gamemode creative','clean','time set noon']
for x,z in [(960,960),(2155,889)]:
 c += [f'execute in minecraft:overworld run tp @s {x} 114 {z}','wait 360','data get storage sol:field arg','execute as @e[tag=field98] run scoreboard players get @s district','forceload query']
 for h in [-38,232]:
  c+=[f'execute if block ~1 {h+7} ~-25 chest run say CHEST_{x}_{h}',f'data get block ~1 {h+7} ~-25 LootTable',f'execute if block ~ {h+(1 if h<0 else 0)} ~34 ladder run say LADDER_{x}_{h}',f'execute if block ~1 {h+7} ~-25 chest positioned ~1 {h+7} ~-25 run loot give @s loot sol:wild/deep9_core']
 c+=['execute if entity @e[tag=wildguard,distance=..240] run say GUARDS',f'tp @s {x} 75 {z+49} 180 25','wait 35','shot']
c+=['function sol:abbey97','wait 25','stop']
p.write_text('\n'.join(c))
