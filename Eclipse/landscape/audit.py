"""Compare the actual preview payload to the current distribution."""
from preview import *
import tomllib
from itertools import product

def sha(p):
    import hashlib
    return hashlib.sha256(p.read_bytes()).hexdigest()

def audit():
    rules=tomllib.loads(read(over/'config/simple_vein_miner.toml'))
    assert rules['blocks']=={'veinmineableTags':['c:ores'],'veinmineableBlocks':[]} and not rules['mining']['veinmineEverything']
    old=base/'overrides'
    jar='mods/solrpg.jar'
    with zipfile.ZipFile(old/jar) as src,zipfile.ZipFile(over/jar) as dst:
        assert dst.testzip() is None
        assert [k for k in src.namelist() if src.read(k)!=dst.read(k)]==['solhub.mixins.json']
        assert set(dst.namelist())-set(src.namelist())=={'sol/Sites.class','sol/Scenery.class','sol/Relief.class','sol/mixin/PlanetSurface.class'}
        assert b'PREPARE_MODEL_TO_RENDER' in dst.read('sol/Panel.class')
    with zipfile.ZipFile(here/'Sol-Landscape-preview.zip') as archive:
        assert archive.testzip() is None
        assert all(archive.read(name)==(out/name).read_bytes() for name in archive.namelist())
    for path in over.rglob('*'):
        if not path.is_file():continue
        key=path.relative_to(over)
        if key.as_posix() in [jar,'config/simple_vein_miner.toml']:continue
        if key.is_relative_to(data):
            assert re.fullmatch(r'(?:build/(?:r[0-7]|hub)|load|setup|nav[0-7]|landscape/(?:legacy|dais|nav[0-7]))\.mcfunction',key.relative_to(data).as_posix())
        else:
            assert 'ftbquests' in key.parts or 'patchouli_books' in key.parts
            assert read(path)==re.sub(r'X(?:384|-480|192|720|-820|-210|970|-1100)\s+Z-?\d+','theo Ấn dẫn đường',read(old/key))
    assert len(list((over/'config/ftbquests').rglob('*.snbt')))==8
    for i,planet in enumerate('mercury venus mars jupiter saturn uranus neptune earth'.split()):
        a=read(old/fn(f'build/r{i}')).splitlines()
        b=read(over/fn(f'build/r{i}')).splitlines()
        assert a[:-2]==b[:-2]
        assert f'if score @s td matches {i*10+4} if items entity @s weapon.mainhand solrpg:key_{planet}[custom_data~{{key{i}:1b}}] run function sol:open{i}' in read(old/fn(f'touch/gate{i}'))
        assert f'function sol:depart{i}' in read(old/fn(f'open{i}'))
        assert f'scoreboard players set @s voyage {i+1}' in read(old/fn(f'arrive{i}'))
        assert f'solrpg:medal_{planet}' in read(old/fn(f'victory{i}'))
        for j in range(3):
            assert f'if score @s td matches {10*i+5+j} run function sol:read{i}_{j}' in read(old/fn(f'touch/s{i}_{j}'))
        for j in range(3):
            assert f'function sol:operate/{i}_{j}' in read(old/fn(f'touch/ans{i}_{j}'))
        nav=read(over/fn(f'landscape/nav{i}'))
        for x,z in [(-5000,3456),(0,-1200),(3444,0)]:
            sub=nav.replace('$(x)',str(x)).replace('$(z)',str(z))
            assert f'facing {x} ~ {z}' in sub and f'X{x} Z{z}' in sub
            assert f'#k td {x}\n' in sub and f'#l td {z}\n' in sub
        cmds='\n'.join(read(p) for p in (old/data/'build').glob(f'p{i}_*.mcfunction'))
        points=[(int(x or 0),int(y or 0),int(z or 0)) for line in cmds.splitlines() if line.startswith(('fill ','setblock ')) for x,y,z in re.findall(r'~(-?\d*) ~(-?\d*) ~(-?\d*)',line)]
        assert points and all(abs(x)<120 and -180<=z<=120 for x,y,z in points)
        print(i,planet,'bounds',[(min(c),max(c)) for c in zip(*points)],'key / stations / medal OK')
    print('JAR',sha(over/jar))
    print('Patch',sha(here/'Sol-Landscape-preview.zip'))

if __name__=='__main__':audit()
