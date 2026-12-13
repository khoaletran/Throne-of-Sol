from pathlib import Path
p=Path('Eclipse/Test097/probe.txt')
assert not p.exists()
c=['function sol:abbey97','wait 35','gamemode creative','clean']
for i in [9,0,1,2,3,4,5,6,7,8]:
 dim='minecraft:overworld' if i in (7,9) else 'sol:'+'thuy kim hoa moc tho bang hai earth nhat'.split()[i]
 tag='landing' if i==9 else 'sunhub' if i==8 else 'port'+str(i)
 c += [f'execute unless score #dock{i} lift matches 1 in {dim} at @e[tag={tag},limit=1] positioned ~ ~ ~{7 if i>=8 else 0} run function sol:rise/dock{i}',f'scoreboard players get #dock{i} lift']
 for k in ['sky','deep']:
  c+=[f'execute unless score #{k}{i} lift matches -1 in {dim} run function sol:rise/begin{k}{i}','wait '+('54' if k=='sky' else '50'),f'scoreboard players get #{k}{i} lift']
c+=['function sol:abbey97','wait 30','function sol:temples','show','wait 20','shot','save-all flush']
p.write_text('\n'.join(c))

