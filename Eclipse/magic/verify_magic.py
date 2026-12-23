"""Check SOL Magic release content. Optionally verify archive and client QA logs."""
import argparse
from pathlib import Path
import json
from zipfile import ZipFile

root=Path(__file__).resolve().parents[1]
parser=argparse.ArgumentParser()
parser.add_argument('--jar',type=Path)
parser.add_argument('--assets-only',action='store_true',help='Check packaged assets independently of gameplay cast modes')
parser.add_argument('--cast-log',type=Path,action='append',help='Integrated server test logs with QA-DIRECT and QA-HELD lines')
parser.add_argument('--sound-log',type=Path,action='append',help='Client PlaySoundEvent QA logs, combined across worlds')
parser.add_argument('--icons',type=Path)
parser.add_argument('--log',type=Path,action='append',help='Combine logs from multiple sandbox sessions')
args=parser.parse_args()
builds=[root/folder/'overrides/mods/solrpg.jar' for folder in ('pack','dist099')]
if args.jar:builds=[args.jar,args.jar]
assert builds[0].read_bytes()==builds[1].read_bytes(), 'pack and dist099 differ'
prefix='assets/solrpg/'
with ZipFile(builds[0]) as jar:
    assert jar.testzip() is None
    asset_files={p.relative_to(root/'resources').as_posix():p for p in (root/'resources/assets').rglob('*') if p.is_file()}
    packaged=[n for n in jar.namelist() if n.startswith('assets/') and not n.endswith('/')]
    assert len(packaged)==len(set(packaged)), 'Duplicate asset paths'
    assert set(packaged)==asset_files.keys(),set(packaged)^asset_files.keys()
    for name,path in asset_files.items():
        data=jar.read(name)
        assert data==path.read_bytes(),name
        if name.endswith('.json'):json.loads(data)
        if name.endswith('.ogg'):assert data.startswith(b'OggS') and b'vorbis' in data,name
        if name.endswith('.png'):
            assert data.startswith(b'\x89PNG\r\n\x1a\n') and data[-8:]==b'IEND\xaeB`\x82',name
    print(len(packaged),'assets match source')
    assert b'qaTicks' not in jar.read('sol/magic/SolSkillWheel.class')
    for mixin in json.loads(jar.read('solhub.mixins.json'))['client']:
        assert 'sol/mixin/'+mixin+'.class' in jar.namelist()
    powers=json.loads(jar.read('data/solrpg/solmagic/registry.json'))['powers']
    events=json.loads(jar.read(prefix+'sounds.json'))
    sources={}
    skills=set()
    expected_audio=set()
    test_log='\n'.join(f.read_text(errors='replace') for f in args.log or [])
    scene=jar.read('sol/magic/MagicScene.class')
    assert b'eyes' in jar.read('sol/magic/SolBlockModel.class')
    wings={'dieu_c1','dieu_c2','dieu_c3','ac_quy_c2','ac_quy_c3','long_c2','long_c3'}
    assert all(prefix+'solmodels/'+key+'.json' in jar.namelist() for key in wings)
    assert 'Failed to load texture: solrpg:' not in test_log
    animated=set()
    for model in jar.namelist():
        if not model.startswith(prefix+'solmodels/') or not model.endswith('.json'):continue
        mesh=json.loads(jar.read(model))
        assert mesh['height']>0 and mesh['quads'],model
        bones=mesh.get('bones',[])
        if Path(model).stem in wings:
            assert [b['parent'] for b in bones]==[-1,0,1,0,3],model
            assert bones[1]['pivot'][0]*bones[3]['pivot'][0]<0,model
            assert {1,2,3,4}<={q['bone'] for q in mesh['quads']},model
            assert jar.read(model)==(root/'resources'/model).read_bytes(),model
        assert all(-1<=bone['parent']<i for i,bone in enumerate(bones)),model
        assert all(-1<=q.get('bone',-1)<len(bones) and len(q['p'])==len(q['u'])==4 for q in mesh['quads']),model
        for clip in mesh.get('clips',{}).values():
            assert clip['ticks']>0 and len(clip['tracks'])==len(bones),model
            for track in clip['tracks']:
                for keys in track.values():
                    assert keys==sorted(keys) and all(len(key)==4 for key in keys),model
        if {'spawn','loop','impact'}<=mesh.get('clips',{}).keys():animated.add(Path(model).stem)
        if model.endswith('/ho_linh_stand.json'):assert {'idle','attack','guard'}<=mesh['clips'].keys()
        name=Path(model).stem.removesuffix('_animate')
        for suffix in ('atlas','emissive'):
            assert jar.read(prefix+'textures/solmagic/models/'+name+'_'+suffix+'.png').startswith(b'\x89PNG')
    additions=json.loads((root/'magic/models_m04_m25.json').read_text())
    assert len(additions)==22 and sum(len(x['ticks']) for x in additions.values())==68
    assert set(x['skill'] for x in additions.values()) <= {s['id'] for p in powers if p['awakeningPool'] for s in p['skills']}
    for name, renderer in [(name,info['renderer']) for name,info in additions.items()]+[('ham_nanh_fenrir','MagicScene'), ('vuot_su_tu_nemea','MagicScene'), ('ban_tay_cu_the','V3PowersRenderer')]:
        assert name in animated,name
        referenced=name.encode() in jar.read('sol/magic/'+renderer+'.class')
        if name=='dem_gio_phong_bo':
            assert not referenced, 'Phong Bo must not render the flying board'
        else:
            assert referenced,name
        model=json.loads(jar.read(prefix+'solmodels/'+name+'.json'))
        if name in additions:
            assert {k:v['ticks'] for k,v in model['clips'].items()}==additions[name]['ticks'],name
            assert all(c['loop']==(k in ('loop','hold')) for k,c in model['clips'].items()),name
        if name=='ban_tay_cu_the':
            assert {'grab','hold','release'}<=model['clips'].keys()
        for path in ['solmodels/'+name+'.json', 'textures/solmagic/models/'+name+'_atlas.png', 'textures/solmagic/models/'+name+'_emissive.png']:
            assert jar.read(prefix+path)==(root/'resources'/prefix/path).read_bytes(),path
    for key,count in [('fenrir',7),('nemea',6),('roc',6)]:
        beast=json.loads(jar.read(prefix+'solmodels/'+key+'.json'))
        assert len(beast['clips'])==count and all(k.encode() in jar.read('sol/magic/BeastModel.class') for k in beast['clips'])
    assert {'xa_hoi_dot_dai_hinh','xung_phong_thiet_giap','song_ba_quoc_3d','cu_dam_dia_chan','bui_chan_khong_lo'}<=animated
    assert len(animated)>=64 and {'hoa_cau','viem_de','thien_thach_giang','cu_kiem_giang_lam'}<=animated
    for slash in ('claw_gold','claw_ice','cut_red','cut_white','sword_cyan','wind_jade'):
        for suffix in ('','_emissive'):
            assert jar.read(prefix+'textures/solmagic/slashes/slash_'+slash+suffix+'.png').startswith(b'\x89PNG')
    for tex in ('water_wave_ribbon','fire_flame_ribbon','gravity_ring_purple','shockwave_ring'):
        assert jar.read(prefix+'textures/solmagic/ribbons/'+tex+'.png').startswith(b'\x89PNG')
    for cue in 'crater_blast crater_restore gravity_hum_fujitora meteor_whistle giant_sword_plunge tsunami_roar thunder_barrage ice_shatter_domain silence_drop'.split():
        expected_audio.add('magic.'+cue)
    active=[p for p in powers if p["awakeningPool"]]
    if args.sound_log:
        import re
        played=set()
        for path in args.sound_log:
            log=path.read_text(encoding='utf8',errors='replace')
            assert 'All dimensions are saved' in log and 'Reported exception' not in log,path
            played.update(re.findall(r'QA-SOUND magic\.(\w+)',log))
        expected={s['id'] for p in active for s in p['skills']}
        assert expected<=played, expected-played
        assert {'rift_drag_hold','spirit_fist_contact'}<=played
        print('107 active skill IDs and 2 additional events observed on client')
    for path in args.cast_log or []:
        import re
        log=path.read_text(encoding='utf8',errors='replace')
        expected={skill['slug'] for power in active for skill in power['skills']}
        passed=re.findall(r'QA-(?:DIRECT|HELD) (\w+) (?:true|cd=[1-9]\d*)',log)
        assert set(passed)==expected and len(passed)==107,(path,expected-set(passed))
        assert 'QA-TERRAIN 112 changed=1 chest=true' in log and 'All dimensions are saved' in log,path
        assert re.search(r'QA-TERRAIN 50 changed=[1-9]\d+ chest=true',log),path
        assert 'Failed to load solmodel' not in log and 'Reported exception' not in log,path
        print(path.name,'107 casts with success or cooldown, terrain restored')
    assert len(active)==22 and sum(len(p["skills"]) for p in active)==107
    assert [s['unlockLevel'] for p in active if p['slug']=='phan_than' for s in p['skills']]==[0,0,9,17,25]
    import base64,struct
    cards=json.loads((root/'magic/art/SOL-22.bbmodel').read_text(encoding='utf8'))
    school_png={t['name']:base64.b64decode(t['source'].split(',',1)[1]) for t in cards['textures']}
    assert len(set(school_png.values()))==45 and len(cards['elements'])==45
    for power in active:
        for suffix,size in [('.png',(256,256)),('_trail.png',(256,64))]:
            name=power['slug']+suffix
            data=jar.read(prefix+'textures/solmagic/schools/'+name)
            assert struct.unpack('>II',data[16:24])==size and data[25]==6 and data==school_png[name],name
    assert jar.read(prefix+'textures/solmagic/sol_layers.png')==school_png['sol_layers.png']
    print("22 awakening textures, 22 cast trails and shared atlas match Blockbench project")
    for rig in ("blade","armor","spirit"):
        base=prefix+"textures/solmagic/rig/"+rig
        assert jar.read(base+".png").startswith(b"\x89PNG")
        nodes=[json.loads(jar.read(base+".json"))]
        clips=set()
        for node in nodes:
            assert len(node["points"])%20==0
            clips.update(node["clips"])
            nodes.extend(node["kids"])
        assert any(n["points"] for n in nodes)
        if rig=="spirit":assert len(clips)==18
    for p in powers:
        slug=p['slug']
        v3=slug in ('cu_the','hat_nhan','kiem_linh','tu_cuc','di_chat','luat_an','doi_no')
        if v3:assert p['id'].encode() in jar.read('sol/magic/V3PowersRenderer.class')
        else:assert p['awakeningPool'] and p['id']=='sol_'+slug
        if test_log and p['awakeningPool'] and 'PREVIEW player' in test_log:
            assert 'PREVIEW player=LocalQA power='+p['id'] in test_log,p['id']
        sources[f'icons/powers/{slug}.png']=prefix+f'textures/solmagic/sigils/{slug}.png'
        for layer in ['rise','release','tail','impact']:
            expected_audio.add(f'magic.{layer}_{slug}')
        for s in p['skills']:
            assert s['id'] not in skills
            skills.add(s['id'])
            n=s['slot']+1
            sources[f"icons/skills/{slug}/{n:02}_{s['slug']}.png"]='assets/'+s['icon'].replace(':','/')
            expected_audio.add('magic.'+s['id'])
            if slug=='phan_than' or s['slug']=='bong_moi':
                assert p['id'].encode() in jar.read('sol/magic/SpellMotion.class')
            elif not v3 and slug not in ('trong_luc','cat_khong_gian'):
                assert s['slug'].encode() in scene,s['id']
            if test_log and p["awakeningPool"]:
                assert 'QA-RESULT '+s['id']+' true' in test_log,s['id']
    assert len(skills)==127 and len(powers)==26 and {p["slug"] for p in powers if not p["awakeningPool"]}=={"tu_cuc","di_chat","luat_an","doi_no"}
    from collections import Counter
    time_skills=next(p['skills'] for p in powers if p['slug']=='khe_gio')
    assert [s['castMode'] for s in time_skills[:2]]==['TAP','TAP']
    if not args.assets_only:
        assert Counter(s['castMode'] for p in powers for s in p['skills'])==dict(TAP=59,CHARGE=35,CHANNEL=5,TOGGLE=16,CHANGE=9,DRAG=3)
        body=next(p['skills'] for p in powers if p['slug']=='cu_the')
        assert [s['castMode'] for s in body]==['TAP','TAP','CHARGE','CHARGE','TAP']
        assert all(s['chargeTicks']>0 for s in body)
        blink=next(p['skills'] for p in powers if p['slug']=='dich_chuyen')
        assert [(s['slot'],s['slug'],s['unlockLevel']) for s in blink[1:3]]==[(1,'dot_kich_khe',5),(2,'dau_neo',12)]
        assert all(s['slot']==i for p in powers for i,s in enumerate(p['skills']))
        assert next(p['skills'][2]['baseDamage'] for p in powers if p['slug']=='thach')>0
    cuts=next(p['skills'] for p in powers if p['slug']=='cat_khong_gian')
    assert [s['castMode'] for s in cuts]==['DRAG','CHARGE','CHARGE','CHARGE','CHARGE']
    assert cuts[3]['name']=='Thiên La Trảm'
    assert len({p['passive']['id'] for p in powers})==26
    for name in ('SolCloneEntity','SolSpiritEntity','ChargeSystem','ChargeFx','CompanionRenderer','Companions','TempTerrainManager','MicroPixelFx','Rig'):
        assert b'CHARGE-QA' not in jar.read('sol/magic/'+name+'.class')
    if test_log:
        if 'PREVIEW player' in test_log:
            assert '[SOL Awaken] TRIGGERED' in test_log
            assert '[SOL FateSeal] COMMITTED' in test_log and 'sealConsumed=1' in test_log
        assert 'ERROR]' not in test_log and 'Caused by:' not in test_log
        assert 'QA-GIANT cooldown=0 count=1' in test_log and 'QA-BLAST cooldown=480' in test_log
        assert 'QA-RESULT sol_gia_the true' in test_log
        assert 'QA-RESULT sol_goi_linh true companions=1' in test_log
        assert 'QA-RESULT sol_hop_linh true' in test_log
        assert all(b'QA-RESULT' not in jar.read('sol/magic/'+name+'.class') for name in ('SolPlayerMagic','ChargeSystem','SolMagicBootstrap'))
        assert 'All dimensions are saved' in test_log or 'Releasing all resources during client shutdown' in test_log
    for name in ('ho_linh_anchor','rift_drag_cap','spirit_knuckle_wake','nuclear_charge_limit'):
        path=prefix+'textures/solmagic/ribbons/'+name+'.png'
        assert jar.read(path)==(root/'resources'/path).read_bytes(),name
    expected_audio.update(('magic.spirit_fist_contact','magic.rift_drag_hold'))
    import hashlib
    hashes=set()
    for power in active:
        for skill in power['skills']:
            path=prefix+'sounds/magic/'+skill['id']+'.ogg'
            assert events['magic.'+skill['id']]['sounds']==['solrpg:magic/'+skill['id']]
            data=jar.read(path)
            assert data==(root/'resources'/path).read_bytes(),path
            head=data.index(b'\x01vorbis')
            assert data[head+11]==1 and int.from_bytes(data[head+12:head+16],'little')==48000,path
            hashes.add(hashlib.sha256(data).digest())
    assert len(hashes)==107
    for sound in events['magic.spirit_fist_contact']['sounds']:
        assert jar.read(prefix+'sounds/'+sound.split(':')[1]+'.ogg').startswith(b'OggS')
    for k in expected_audio:
        name=events[k]['sounds'][0].split(':')[1]
        data=jar.read(prefix+'sounds/'+name+'.ogg')
        assert data.startswith(b'OggS') and b'vorbis' in data,k
    for mesh in ('wolf','lion','eagle'):
        model=json.loads(jar.read(prefix+'beasts/'+mesh+'.geometry.json'))
        for part in model['parts']:
            assert part['g'] in model['groups'] and len(part['face_uv'])==6
            assert all(0<=v<=model['atlas'] for uv in part['face_uv'].values() for v in uv)
    for name,path in sources.items():
        assert jar.read(path)[16:24] in (struct.pack(">II",16,16),struct.pack(">II",32,32)),name
    current=[prefix+'textures/solmagic/icons/sol_'+k+'.png' for k in ('xa_hoi_dot','cu_dam_dia_chan','ba_quoc_toi_thuong')]
    for school in active:
        current.append(prefix+'textures/solmagic/sigils/'+school['slug']+'.png')
        current.extend('assets/'+s['icon'].replace(':','/') for s in school['skills'])
    assert len(set(current))==132
    for path in current:
        image=jar.read(path)
        assert image[16:24]==struct.pack(">II",32,32) and image==(root/'resources'/path).read_bytes(),path
    print('132 exact 32x32 PNG matches')
    if args.icons:
        with ZipFile(args.icons) as z:
            icons=[n for n in z.namelist() if n.startswith('icons/') and n.endswith('.png')]
            assert len(icons)==153 and sources.keys()<=set(icons)
            for icon in icons:
                dest=sources.get(icon,prefix+'textures/solmagic/reserve/'+icon)
                if dest not in current:assert jar.read(dest)==z.read(icon),icon
            print('Legacy archive checked for unchanged reserve icons')
    print(len(powers),'powers,',len(skills),'skills,',len(expected_audio),'sounds, 3 beast meshes')
