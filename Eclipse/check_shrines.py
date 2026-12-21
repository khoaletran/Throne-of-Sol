from shrines import design
from collections import deque
import math
import json
from pathlib import Path
from zipfile import ZipFile
from io import BytesIO
import sys

root=Path(__file__).parent
source=(root/'ShrineTrials.java').read_text(encoding='utf8')
controls=json.loads(source.split('controls=')[1].split(';')[0].replace('{','[').replace('}',']'))
sites=(root/'landscape/Sites.java').read_text(encoding='utf8')
entrances=json.loads('['+sites.split('entrance={')[1].split('}')[0]+']')

def check(i):
    walk,blocks,nodes,y,end=design(i)
    assert [list(n[:3]) for n in nodes]==controls[i]
    assert entrances[i]==end and walk[0,end][0]==0
    assert blocks[0,y+1,0]=='lodestone'
    assert all((4,h,0) not in blocks for h in range(y+1,y+4)),('spawn',i)
    if i==6:
        assert not any(m=='water' or m.startswith('water[') for m in blocks.values()),'Neptune must start dry (0 static water)'
        for x in (-5,5):
            for z in (-5,5):
                assert all((x,h,z) not in blocks for h in range(-4,7))
    heights={}
    for (x,z),(h,m) in walk.items():
        for j in range(h,h+2):
            if j>h and (x,j,z) not in blocks:continue
            if any((x,j+a,z) in blocks for a in (1,2)):continue
            if blocks.get((x,j,z),m)=='magma_block':continue
            heights[x,z]=j
            break
    q=deque([(0,end)])
    dist={q[0]:0}
    while q:
        x,z=q.popleft()
        for b in [(x+1,z),(x-1,z),(x,z+1),(x,z-1)]:
            if b in dist or b not in heights or abs(heights[b]-heights[x,z])>1:continue
            dist[b]=dist[x,z]+1
            q.append(b)
    for x,h,z,label in nodes+([] if i==7 else [(0,y+1,0,'center')]):
        assert any(math.dist((a,b,heights[a,b]+2),(x,z,h))<2.9 for a,b in dist),(i,label)
    if i==7:
        assert any((x,0) in dist for x in (-3,3))
    print(i+1,len(dist),len(walk),nodes)

def check_package(path):
    base='overrides/config/paxi/datapacks/eclipse/data/sol/function/'
    with ZipFile(path) as pack:
        assert pack.testzip() is None
        assert not any('tdprobe' in f for f in pack.namelist())
        with ZipFile(BytesIO(pack.read('overrides/mods/solrpg.jar'))) as jar:
            assert {'sol/ShrineTrials.class','sol/Ritual.class','sol/Panel$Tablet.class'}<=set(jar.namelist())
            assert b'sol/Conquest' in jar.read('sol/Sol.class')
            assert b'sol/ShrineTrials' in jar.read('sol/Conquest.class')
        for i in range(8):
            gate=pack.read(base+f'touch/call{i}.mcfunction').decode()
            assert f'sol_clear{i}' in gate.splitlines()[0] and 'sol_wings' in gate
            prefix=base+f'conquest/v2/r{i}_'
            count=sum(f.startswith(prefix) for f in pack.namelist())
            assert count>1
            for j in range(count):
                commands=pack.read(prefix+str(j)+'.mcfunction').decode()
                assert len(commands.splitlines())<=210
                assert (f'#r{i} td 1' in commands)==(j==count-1)
            assert 'sol_v2' in commands and f'call{i}' in commands
            assert 'sol_begin' in gate and 'sol_cast' in gate
            assert any('sol_tablet' in pack.read(prefix+str(j)+'.mcfunction').decode() for j in range(count))
            for j in range(3):
                body=pack.read(base+f'touch/ans{i}_{j}.mcfunction').decode()
                assert f'sol_device{i}_{j}' in body and 'run function sol:operate' not in body
        for i in range(9):
            battle=pack.read(base+f'battle{i}.mcfunction').decode()
            assert 'sol_begin' in battle.splitlines()[0] and 'sol_cast' in battle.splitlines()[0]
            for role in (['warden'] if i<8 else [])+['keyboss','keeper']:
                adv=json.loads(pack.read(base.replace('function/','advancement/')+f'{role}{i}.json'))
                for criterion in adv['criteria'].values():
                    cond=criterion['conditions']['entity']
                    assert any(t['condition']=='minecraft:inverted' and 'sol_managed' in str(t) for t in cond)
    print('Conquest ZIP OK')

if __name__=='__main__':
    for i in range(8):check(i)
    if len(sys.argv)>1:check_package(sys.argv[1])
