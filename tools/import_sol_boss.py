"""Rebuild Sol's campaign art and skill definitions from both V11 parts and the VFX archive."""
import csv, hashlib, json, sys, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'Eclipse/magic'))
from pack_v2_assets import bake_bbmodel

ART = ROOT / 'art/sol-boss'
OUT = ROOT / 'Eclipse/resources/assets/solrpg'
MODELS = OUT / 'solmodels/boss'
SKINS = OUT / 'textures/solmagic/models/boss'
FX = OUT / 'textures/boss'

# Values are in blocks and degrees. Local forward is +Z. Shape names are
# independent of translated prose and shared by server and preview.
patterns = {
'mercury_door_keeper':'target:3 fan:5:130 lanes:3:12:2:7',
'mercurios':'fan:8:150 rays:1.5:14:5:18 line:4:15 target:4 ring:4:14',
'venus_breath_counter':'ring:3:7 cluster:2.5:3:4 fan:7:100',
'vespera':'line:3:13 rays:2:12:3:28 fan:9:110 target:3.5 orbit:2.5:6:9',
'mars_war_boar':'line:4:16 disk:3.5 fan:10:100',
'ares_varkhan':'line:2.5:11 fan:9:160 disk:5:4 line:5:17 orbit:2.5:3:5.2 lanes:3:22:3:7',
'jupiter_cyclops':'disk:4.5:3 fan:6:145 rays:3:9:4:90',
'jovian':'disk:6:5 cluster:2.5:3:3 ring:4:12 rays:2:16:5:24 orbit:3:8:11:4',
'saturn_ember_guard':'line:3:14 fan:7:155 ring:2:8',
'anulus':'ring:5:9 pair:3.5:5 rays:3:10:4:90 fan:12:285',
'kronar':'fan:11:210 line:4:14 rays:2.5:15:2:40 target:6 ring:6:11 petals:14:120:2',
'uranus_dawnless_stag':'lanes:1.5:9:2:4 line:4:16 rays:2:10:6:60',
'ourion':'rays:1.5:15:3:22 triangle:12:2 disk:5 cluster:3:4:5 ring:4:12 petals:15:40:6',
'neptune_black_tide_guard':'pair:3:4 line:6:8 ring:3:9',
'nereion':'line:3:12 ring:2:9 lanes:8:20:2:13 target:6 cluster:2:4:4 petals:15:135:2:4',
'earth_root_guard':'orbit:2.5:4:5 disk:7 disk:4.5',
'typhon':'disk:5 fans:7:42:3:65 orbit:2.5:5:8 ring:3:10',
'gaia':'rays:2:13:3:35 fan:12:110 rays:1.8:12:8:45 cluster:2.5:4:5 ring:5:13 petals:15:30:8:3',
'aethon':'target:4.5 petals:10:55:4 rays:1.2:14:7:20 ring:3:10',
'sol_aureon':'fan:10:145 line:4:17 line:4:20 orbit:3:5:10 line:5:24 ring:5:12 target:3.5 petals:16:125:2 cluster:2.5:6:6 petals:17:32:8:4'}
def write(path, obj):
    path.write_text(json.dumps(obj,ensure_ascii=False,separators=(',',':'),allow_nan=False),encoding='utf8')

def bake(name, raw):
    model=json.loads(raw)
    mesh=bake_bbmodel(model)
    assert mesh['quads'] and len(mesh['clips'])==len(model.get('animations',[])), name
    # Match every imported channel to the authored joint before adding rest offsets.
    if name in patterns or name.endswith(('_altar','_statue')):
        for anim in model.get('animations',[]):
            clip=mesh['clips'][anim['name'].split('.')[-1]]
            assert clip['ticks']==anim['length']*20 and clip['loop']==(anim['loop']=='loop')
            assert sum(len(f) for t in clip['tracks'] for f in t.values())==sum(
                len(a.get('keyframes',[])) for a in anim['animators'].values()),(name,anim['name'])
    # bake_bbmodel numbers joints in depth-first order.
    groups={g['uuid']:g for g in model.get('groups',[])}
    tree=[]
    def visit(nodes):
        for node in nodes:
            if isinstance(node,str):continue
            tree.append(groups.get(node['uuid'],node))
            visit(node.get('children',[]))
    visit(model.get('outliner',[]))
    assert len(tree)==len(mesh['bones'])
    for j,node in enumerate(tree):
        mesh['bones'][j]['name']=node['name']
        rest=node.get('rotation',[0,0,0])
        if not any(rest):continue
        # Generic Blockbench keyframes are offsets from the authored rest pose.
        if not mesh['clips']:
            mesh['clips']['loop']=dict(loop=True,ticks=20,tracks=[{} for _ in tree])
        for clip in mesh['clips'].values():
            rotation=clip['tracks'][j].setdefault('rotation',[[0,0,0,0]])
            for point in rotation:
                for axis in range(3):point[axis+1]+=rest[axis]
    write(MODELS/(name+'.json'),mesh)
    return mesh

def rows(z,n):
    return list(csv.DictReader(z.read(n).decode('utf-8-sig').splitlines()))

def main():
    for folder in (MODELS,SKINS,FX):
        folder.mkdir(exist_ok=True,parents=True)
    with zipfile.ZipFile(ART/'SOL_VFX_212_ASTRA_SOURCE.zip') as z:
        for n,digest in json.loads(z.read('SHA256-ASSETS.json')).items():
            assert hashlib.sha256(z.read(n)).hexdigest()==digest,n
        sizes={r['Asset ID']:r['Kích thước block / phạm vi'] for r in rows(z,'manifest.csv')}
        for n in z.namelist():
            if not n.startswith('export/'):continue
            p=Path(n)
            if n.endswith('.bbmodel'):bake(p.stem,z.read(n))
            elif n.endswith('.png'):
                ((SKINS if p.parent.name=='m' else FX)/p.name).write_bytes(z.read(n))
        cues=json.loads(z.read('ASTRA-CUE-MAPPING.json'))
    catalog={}
    # Only read art files, never execute bundled scripts.
    source=Path(sys.argv[1]) if len(sys.argv)>1 else ART
    expected={k+suffix for k in patterns for suffix in ('','_altar','_statue')}
    for part in (1,2):
        with zipfile.ZipFile(source/f'SOL-V11-ALL-20-SOURCE-{part}.zip') as z:
            for path in sorted(z.namelist()):
                if not path.endswith('.bbmodel'):continue
                name=Path(path).stem
                expected.remove(name)
                mesh=bake(name,z.read(path))
                for k in ('atlas','emissive'):
                    filename=f'{name}_{k}.png'
                    (SKINS/filename).write_bytes(z.read(Path(path).with_name(filename).as_posix()))
                if name not in patterns:continue
                bones=[b['name'] for b in mesh['bones']]
                clips=mesh['clips']
                moves=[]
                for cue,area in zip([c for c in cues if c['boss']==name],patterns[name].split(),strict=True):
                    key=cue['body_clip'].split('.')[-1]
                    assert key in clips and bones.count(cue['reference_bone'])==1,(name,key)
                    pose=key
                    fx=cue['impact_asset']
                    moves.append(dict(id=key,pose=pose,length=clips[pose]['ticks'],bone=bones.index(cue['reference_bone']),anchor=cue['reference_bone'],
                        area=area,label=cue['skill_name'],kind=cue['impact_type'],size=list(map(float,sizes[fx].split('×'))),
                        lock=cue['tick_lock'],hit=cue['tick_first_contact'],end=cue['tick_stop_fx'],support=cue['support_only']))
                    assert (FX/(cue['warn_asset']+'.png')).exists()
                    assert (MODELS/(fx+'.json') if cue['impact_type']=='M' else FX/(fx+'.png')).exists()
                catalog[name]=dict(moves=moves,clips={k:v['ticks'] for k,v in clips.items()})
    assert not expected,expected
    print(sum(len(v['clips']) for v in catalog.values()),'authored character clips')
    assert len(catalog)==20 and sum(len(x['moves']) for x in catalog.values())==91
    write(OUT/'boss_moves.json',catalog)
    print('Imported 20 rigs, 40 altar/statue assets, 91 attacks and 212 effects')

if __name__=='__main__':
    main()
