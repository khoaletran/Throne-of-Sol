"""Read-only Anvil comparison. Refuse paths outside the QA lab."""
from preview import lab
import sys,io,zlib,itertools,math,re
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
        if new:
            floor=int(pos[1])-1
            assert blocks(root,x,z+11).get(floor)=='minecraft:ladder'
            print('ruin',i,'floor',floor,'approach', [blocks(root,x,z+12).get(floor+dy) for dy in (1,2,3)])
        coords.append((x,z))
    print(root.name,'key sites',coords,'FTB files',len(list((root/'ftbquests').glob('*.snbt'))))
    if new:
        assert min(math.dist(a,b) for a,b in itertools.combinations(coords+[(0,0)],2))>=800
    abbey=root/'dimensions/sol/tuvien'
    print('Abbey',[(k,v) for k,v in blocks(abbey,3,7).items() if 120<=k<=123])
    if new:
        assert all(blocks(abbey,x,z)[122]=='minecraft:soul_lantern' for x,z in itertools.product((1,5),(5,9)))
        assert all(blocks(abbey,3,7)[y]=='waystones:waystone' for y in (121,122))
    return coords

def old_save():
    src,dst=lab/'legacy',lab/'candidate/oldcheck/saves/legacy'
    assert not (dst/'sol-landscape-v1').exists()
    coords=landmarks(src)
    assert landmarks(dst)==coords
    def stones(folder):
        return {(str(w['World']),tuple(map(int,w['BlockPos'])),tuple(map(int,w['WaystoneUid']))) for w in
                 n.load(folder/'data/waystones.dat')['data']['Waystones']}
    assert stones(src)<=stones(dst)
    print(len(stones(src)),'original Waystone IDs and positions retained')
    for quest in (src/'ftbquests').glob('*.snbt'):
        assert quest.read_bytes()==(dst/'ftbquests'/quest.name).read_bytes()
    print('Original FTB team files byte-identical')
    def compare_patch(a,b,x,z,low,high,dx,dz):
        changes=Counter()
        for u,v in itertools.product(dx,dz):
            c,d=blocks(a,x+u,z+v),blocks(b,x+u,z+v)
            for y in range(low,high+1):
                if c.get(y)!=d.get(y):changes[(c.get(y),d.get(y))]+=1
        print('At',x,z,'changed blocks',sum(changes.values()),changes.most_common(3))
        return not changes
    ok=True
    for x,z in coords:
        y=next(y for y,block in blocks(src,x,z).items() if block=='minecraft:lodestone')-1
        ok &= compare_patch(src,dst,x,z,y-7,y+15,range(-10,11),range(-10,12))
    a,b=(r/'dimensions/sol/tuvien' for r in (src,dst))
    ok &= compare_patch(a,b,3,7,118,126,range(-3,4),range(-3,4))
    assert ok

def compare(seed):
    assert seed in ('18321','91873')
    roots=[lab/m/'saves'/seed for m in ('before','candidate/v2')]
    for root in roots:
        assert int(n.load(root/'level.dat')['Data']['WorldGenSettings']['seed'])==int(seed)
        coords=landmarks(root)
    log=lab/f'candidate/v2/client{seed}.log'
    if not log.exists():log=lab/f'candidate/client{seed}.log'
    lines=log.read_text(encoding='utf8',errors='replace')
    assert '#ready has 1 [td]' in lines
    assert not re.search(r'Exception generating new chunk|Failed to load function sol:|Mixin apply failed.*solhub',lines)
    xs,zs=[[int(v) for v in re.findall('#'+name+r' has (-?\d+) \[td\]',lines)] for name in ('k','l')]
    assert list(zip(xs,zs))==coords,(xs,zs,coords)
    for key in ['SEAL','LOCK']:
        passed=set(re.findall(r'\[LocalQA\] QA_'+key+r'_(\d)',lines))
        print(key,sorted(passed))
        assert len(passed)==8
    print('Min pair distance',min(math.dist(a,b) for a,b in itertools.combinations(coords,2)))
    print('Nearest to origin',min(math.hypot(*p) for p in coords))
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
        elif arg=='copy':old_save()
        elif arg in ('after','before'):landmarks(lab/arg/'saves/18321')
        else:compare(arg)
