"""Read-only Anvil comparison. Refuse paths outside the QA lab."""
from preview import lab
import sys,io,zlib,hashlib,itertools,math
sys.path.insert(0,str(lab/'lib'))
import nbtlib as n
from collections import Counter
from functools import lru_cache

@lru_cache(maxsize=128)
def chunk(folder,cx,cz):
    path=folder/f'r.{cx//32}.{cz//32}.mca'
    with path.open('rb') as stream:
        stream.seek(4*((cx%32)+32*(cz%32)))
        offset=int.from_bytes(stream.read(3),'big')
        assert offset,(folder,cx,cz)
        stream.seek(offset*4096)
        length=int.from_bytes(stream.read(4),'big')
        assert stream.read(1)==b'\x02'
        return n.File.parse(io.BytesIO(zlib.decompress(stream.read(length-1))))

def blocks(root,x,z):
    c=chunk(root/'region',x//16,z//16)
    assert c['Status']=='minecraft:full',c['Status']
    col={}
    for sec in c['sections']:
        if 'block_states' not in sec:continue
        b=sec['block_states']
        palette=[str(v['Name']) for v in b['palette']]
        bits=max(4,(len(palette)-1).bit_length())
        width=64//bits
        for y in range(16):
            idx=y*256+(z%16)*16+x%16
            k=(int(b['data'][idx//width])>>(bits*(idx%width)))&((1<<bits)-1) if 'data' in b else 0
            if palette[k]!='minecraft:air':col[int(sec['Y'])*16+y]=palette[k]
    return col

def landmarks(root):
    sc=n.load(root/'data/scoreboard.dat')['data']
    scores={str(r['Name']):int(r['Score']) for r in sc['PlayerScores'] if r['Objective']=='td'}
    new=(root/'sol-landscape-v1').exists()
    assert scores['#ready']==1 and scores['#hub']==1
    forced=set(map(int,n.load(root/'data/chunks.dat')['data']['Forced']))
    coords=[]
    legacy=[(384,128),(-480,256),(192,-640),(720,430),(-820,-320),(-210,920),(970,-610),(-1100,620)]
    for i,xy in enumerate(legacy):
        assert scores[f'#r{i}']==1
        x,z=(scores[f'#rx{i}'],scores[f'#rz{i}']) if new else xy
        assert any((p&0xffffffff)==(x//16&0xffffffff) and p>>32==z//16 for p in forced)
        ents=chunk(root/'entities',x//16,z//16)['Entities']
        found={str(t):ent['Pos'] for ent in ents for t in ent.get('Tags',[]) if t in (f'ruin{i}',f'call{i}')}
        assert len(found)==2,(i,found)
        pos=found[f'call{i}']
        assert list(pos)==list(found[f'ruin{i}'])
        assert math.floor(pos[0])==x and math.floor(pos[2])==z
        assert blocks(root,x,z)[int(pos[1])]=='minecraft:lodestone'
        coords.append((x,z))
    print(root.name,'key sites',coords,'FTB files',len(list((root/'ftbquests').glob('*.snbt'))))
    if new:
        assert min(math.dist(a,b) for a,b in itertools.combinations(coords+[(0,0)],2))>=800
    abbey=root/'dimensions/sol/tuvien'
    print('Abbey',[(k,v) for k,v in blocks(abbey,3,7).items() if 120<=k<=123])
    if new:
        assert blocks(abbey,1,5)[122]=='minecraft:soul_lantern'
    return coords

def compare(seed):
    assert seed in ('18321','91873')
    roots=[lab/m/'saves'/seed for m in ('before','candidate')]
    for root in roots:
        assert int(n.load(root/'level.dat')['Data']['WorldGenSettings']['seed'])==int(seed)
        landmarks(root)
    for dim in 'thuy kim hoa moc tho bang hai earth'.split():
        ox=1600 if dim=='earth' else 0
        a,b=[r/'dimensions/sol'/dim if not ox else r for r in roots]
        def diff(x,z):
            return blocks(a,x+ox,z)!=blocks(b,x+ox,z)
        changes=Counter()
        for x,z in itertools.product(range(16),repeat=2):
            old=blocks(a,x+ox,z)
            new=blocks(b,x+ox,z)
            changes.update(y for y in set(old)|set(new) if old.get(y)!=new.get(y))
        print(seed,dim,'portal chunk differences by Y',dict(sorted(changes.items())))
        if changes:
            assert ox==1600 and max(changes)<56, (dim,changes)
        count=sum(diff(x,z) for x in range(160,192) for z in range(48,80))
        count+=sum(diff(x,z) for x in range(-192,-160) for z in range(-80,-48))
        print(seed,dim,'changed sample columns',count,'/2048')

if __name__=='__main__':
    for arg in sys.argv[1:]:
        if arg=='legacy':landmarks(lab/'legacy')
        elif arg=='copy':landmarks(lab/'candidate/saves/legacy')
        elif arg in ('after','before'):landmarks(lab/arg/'saves/18321')
        else:compare(arg)

