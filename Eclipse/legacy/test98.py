from pathlib import Path
import sys,shutil
r=Path('Eclipse');t=r/'Test097'
world=sys.argv[1]
s=t/'saves'/world
assert not s.exists()
s.mkdir()
shutil.copy('StudioSource/level.dat',s/'level.dat')
sys.path.insert(0,'.deps')
import nbtlib as n
a=n.load(s/'level.dat');d=a['Data'];d.pop('Player',None)
d['GameType']=n.Int(1);d['LevelName']=n.String(world)
d['DataPacks']['Enabled']=n.List[n.String]([n.String(x) for x in ('vanilla','mod_data','mod/yungsapi:locate_replacer','eclipse')])
d['WorldGenSettings']['dimensions'].pop('sol:thuy',None)
a.save(s/'level.dat')
shutil.copytree(r/'dist098/overrides',t,dirs_exist_ok=True)
(t/'args98.txt').write_text((t/'args.txt').read_text().replace('"Temples"',f'"{world}"'))
c=['wait 200','scoreboard players set @s race 1','dismiss','gamemode creative','time set noon','clean','wait 35']
for i in [1,6]:
 c+=['gamemode spectator',f'function sol:depart{i}','wait 194',f'scoreboard players get #p{i} td','tp @s 0 98 -68 180 45','wait 32',f'scoreboard players set @s td {10*i+8}',f'function sol:unlock{i}',f'function sol:touch/descend{i}',f'execute if block 0 96 -71 ladder if entity @s[y=98,dy=1] run say ENTRY{i}','shot']
 for j,seq in enumerate(['01','110','100'] if i==1 else ['10','010','01']):
  x=[3,-3,3][j];y=[76,54,32][j]
  c += [f'tp @s 0 {y+3} -121 180 25',f'function sol:touch/down{i}_{j}',f'execute if block {x} {y} -128 iron_block run say CLOSED{i}_{j}']
  for b in seq:
   if i==6 and j==2:c+=['scoreboard players set #gust bell '+('12' if b=='0' else '2')]
   c+=[f'function sol:touch/lock{i}_{j}_{b}']
  c+=[f'function sol:touch/down{i}_{j}',f'execute if block {x} {y} -128 ladder if entity @s[y={y+3},dy=1] run say OPEN{i}_{j}','wait 10','shot']
c+=['gamemode creative','scoreboard players set #7_2_2x district 192','scoreboard players set #7_2_2z district 192','execute in minecraft:overworld run tp @s 960 154 960','wait 185','scoreboard players get #7_2_2 district','execute if block 961 239 935 chest run say RANDOM_SKY','execute if block 961 -31 935 chest run say RANDOM_DEEP']
for j,k in enumerate(['deep7','sky9']):
 x=1344+384*j
 c+=['gamemode spectator',f'tp @s {x} 140 960','wait 88',f'summon marker {x} 99 960 {{Tags:["field98","field{k}"]}}','scoreboard players set @e[tag=field98] district 1','wait 95']
 y=-38 if j==0 else 232
 c+=[f'execute if block {x} 98 994 ladder run say SHAFT{k}' if not j else f'execute if block {x} 100 994 ladder run say SHAFT{k}',f'data get block {x+1} {y+7} 935 LootTable',f'execute if entity @e[tag=wildguard] run say MOB{k}',f'tp @s {x} {y+11} 949 180 18','wait 35','shot',f'tp @s {x} 105 1007 180 17','wait 35','shot']
c+=['function sol:abbey97','wait 30','stop']
(t/'probe.txt').write_text('\n'.join(c))
