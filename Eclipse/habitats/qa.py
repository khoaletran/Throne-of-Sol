"""Write commands only into a dedicated copy of the landscape test client's save."""
from pathlib import Path
import shutil
root=Path('Eclipse/__pycache__/habitats/client')
assert (root/'mods/tdprobe.jar').is_file() and (root/'saves/18321/sol-landscape-v1').exists()
shutil.copy('Eclipse/habitats/sol-habitats.jar',root/'mods')
fn=root/'config/paxi/datapacks/eclipse/data/sol/function/qa'
fn.mkdir(exist_ok=True)
def write(k,lines):
 (fn/(k+'.mcfunction')).write_text('\n'.join(lines),encoding='utf8')
dims='sol:thuy sol:kim sol:hoa sol:moc sol:tho sol:bang sol:hai minecraft:overworld'.split()
for i,d in enumerate(dims):
 x=600; z=600
 write(f'begin{i}',[f'execute in {d} run forceload add 568 568 632 632',f'function sol:begin/p{i}',f'schedule function sol:qa/town{i} 80t replace'])
 write(f'town{i}',[f'execute in {d} unless loaded 576 229 576 run return run schedule function sol:qa/town{i} 20t replace',
 f'execute in {d} run fill 574 229 574 626 229 626 stone',f'execute in {d} positioned 600 230 600 run function sol:travel/town{i}',f'schedule function sol:qa/count{i} 20t replace'])
 write(f'count{i}',[f'execute unless score #p{i} td matches 1 run return run schedule function sol:qa/count{i} 40t replace',
 f'execute in {d} if block 597 230 595 chest run say LOT{i}_OK',
 f'execute in {d} if block 605 230 595 chest run say FARM{i}_OK',
 f'execute in {d} if block 597 230 605 chest run say CLERIC{i}_OK',
 f'execute in {d} if block 605 230 605 chest run say MAP{i}_OK',
 f'execute in {d} run forceload remove 568 568 632 632',
 f'function sol:qa/begin{i+1}' if i<7 else 'say SOLHAB_FINISHED'])
(root/'probe.txt').write_text('\n'.join(['wait 120','dismiss','gamemode spectator','scoreboard players set #astra_mode td 1','wait 60','function sol:qa/begin0']),encoding='utf8')
