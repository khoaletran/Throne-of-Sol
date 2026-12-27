"""Rebuild Sol's campaign art and skill definitions from the two supplied archives."""
import copy, csv, hashlib, json, sys, zipfile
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
# Pose variants retain the authored joint hierarchy and secondary motion.
variants = dict(feathers='staff_swing',disc='eclipse',silk='attack',spear_arc='spear_thrust',
 charge='shield_slam',legion='raise_banners',fork='lightning_punishment',judgment='staff_slam',
 cross='stone_fists',cleave='heavy_scythe_sweep',planet='orbit_time',epoch='break_chain',
 shard='constellation',frost='collapse_sky',meteor='constellation',pull='collapse_sky',
 wave='tidal_spin',vortex='sea_rage',geyser='trident_thrust',rage='sea_rage',
 thorn='root_bind',seed='branch_smash',bloom='release_curse',quills='four_wing_beat',
 vertical='solar_slash',dash='solar_slash',orbs='eclipse',beam='final_sun_eruption',
 fire_ring='eclipse',brand='solar_slash',rain='final_sun_eruption')

def write(path, obj):
    path.write_text(json.dumps(obj,ensure_ascii=False,separators=(',',':'),allow_nan=False),encoding='utf8')

def bake(name, raw):
    model=json.loads(raw)
    mesh=bake_bbmodel(model)
    assert mesh['quads'] and len(mesh['clips'])==len(model.get('animations',[])), name
    # The CSV is a flat inventory, while bake_bbmodel numbers joints in depth-first order.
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

def variant(mesh,bones,key,base,anchor,seconds):
    """Retarget the closest authored motion, preserving child offsets and rest pose."""
    clip=copy.deepcopy(mesh['clips'][base])
    duration=round(seconds*20)
    for track in clip['tracks']:
        for channel in track.values():
            for point in channel:point[0]*=duration/clip['ticks']
    clip.update(ticks=duration,loop=False)
    # Local secondary motion: crouch, weight shift, release, overshoot and settle.
    vertical=key in {'cleave','vertical','judgment','meteor','rain','thorn','geyser'}
    rushing=key in {'dash','charge','beam','fork'}
    sweeping=key in {'silk','spear_arc','wave','fire_ring','planet','quills','vortex'}
    side=-1 if key in {'silk','wave','orbs','frost','planet','brand'} else 1
    root=next((bones.index(b) for b in ['chest','torso','body','trunk_upper','float'] if b in bones),1)
    def layer(index,channel,delta):
        frames=clip['tracks'][index].get(channel,[])
        def sample(t,axis):
            if not frames:return 0.
            if t<=frames[0][0]:return frames[0][axis]
            for a,b in zip(frames,frames[1:]):
                if t<=b[0]:return a[axis]+(b[axis]-a[axis])*(t-a[0])/max(.0001,b[0]-a[0])
            return frames[-1][axis]
        envelope=[(0,0),(.18,.25),(.42,1),(.57,.75),(.7,-.58),(.81,-.28),(1,0)]
        times=sorted({p[0] for p in frames}|{t*duration for t,_ in envelope})
        result=[]
        for t in times:
            w=0
            for (a,u),(b,v) in zip(envelope,envelope[1:]):
                if a<=t/duration<=b:
                    f=(t/duration-a)/(b-a)
                    w=u+(v-u)*f*f*(3-2*f)
                    break
            result.append([t,*[sample(t,k+1)+w*amount for k,amount in enumerate(delta)]])
        clip['tracks'][index][channel]=result
    layer(root,'rotation',(-14 if vertical else 9 if rushing else -5,side*(25 if sweeping else 7),side*4))
    layer(root,'position',(side*(2 if sweeping else 0),-2.5 if rushing else 1,-3 if rushing else 0))
    if anchor!=root:
        layer(anchor,'rotation',(-24 if vertical else 5,side*(18 if sweeping else 9),side*(4 if rushing else 11)))
    mesh['clips'][key]=clip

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
    with zipfile.ZipFile(ART/'SOL-20-MODELS-ASTRA-SOURCE.zip') as z:
        for row in rows(z,'MANIFEST-ALL.csv'):
            name=row['asset_id']
            raw=z.read(row['model'])
            assert hashlib.sha256(raw).hexdigest()==row['sha256']
            mesh=bake(name,raw)
            for k in ('atlas','emissive'):
                (SKINS/(name+'_'+k+'.png')).write_bytes(z.read(row[k]))
            if row['kind']!='entity':continue
            bones=[r['bone'] for r in rows(z,next(n for n in z.namelist() if n.endswith('/'+name+'-RIG.csv')))]
            ordered=[b['name'] for b in mesh['bones']]
            assert sorted(bones)==sorted(ordered) and len(set(ordered))==len(ordered)
            bones=ordered
            clips=mesh['clips']
            moves=[]
            for cue,area in zip([c for c in cues if c['boss']==name],patterns[name].split(),strict=True):
                key=cue['body_clip'].split('.')[-1]
                if key not in clips:
                    variant(mesh,bones,key,variants[key],bones.index(cue['reference_bone']),
                            max(.65,min(1.55,cue['tick_first_contact']/38)))
                pose=key
                fx=cue['impact_asset']
                moves.append(dict(id=key,pose=pose,length=clips[pose]['ticks'],bone=bones.index(cue['reference_bone']),anchor=cue['reference_bone'],
                    area=area,label=cue['skill_name'],kind=cue['impact_type'],size=list(map(float,sizes[fx].split('×'))),
                    lock=cue['tick_lock'],hit=cue['tick_first_contact'],end=cue['tick_stop_fx'],support=cue['support_only']))
                assert (FX/(cue['warn_asset']+'.png')).exists()
                assert (MODELS/(fx+'.json') if cue['impact_type']=='M' else FX/(fx+'.png')).exists()
            write(MODELS/(name+".json"),mesh)
            catalog[name]=dict(moves=moves,clips={k:v['ticks'] for k,v in clips.items()})
    assert len(catalog)==20 and sum(len(x['moves']) for x in catalog.values())==91
    write(OUT/'boss_moves.json',catalog)
    print('Imported 20 rigs, 40 altar/statue assets, 91 attacks and 212 effects')

if __name__=='__main__':
    main()
