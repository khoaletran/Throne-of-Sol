"""Package the tested SolRPG build on top of the 1.1.5 Kael distribution."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import json
import hashlib

root=Path(__file__).resolve().parent
release=root/'Throne-Of-Sol-1.1.5-Mob-Skills'
release.mkdir(exist_ok=True)
pack=release/'Throne-Of-Sol-1.1.5-Mob-Skills-CurseForge.zip'
patch=release/'Throne-Of-Sol-1.1.5-Mob-Skills-Update.zip'
mod=release/'solrpg.jar'
jar='overrides/mods/solrpg.jar'
book='overrides/patchouli_books/ho_so_tro_tan/en_us/entries/gioi_thieu/cuu_toc.json'
lang='overrides/config/ftbquests/quests/lang/en_us.snbt'
recipe='overrides/config/paxi/datapacks/eclipse/data/solrpg/recipe/'
dist=root/'dist099'
mod.write_bytes((dist/jar).read_bytes())
assert mod.read_bytes()==(root/'pack'/jar).read_bytes()
changes={jar:mod.read_bytes(),book:(dist/book).read_bytes()}
with ZipFile(mod) as z:
    assert z.testzip() is None
    for name,method in [('Panel',b'receive'),('RaceVisualLayer',b'visible')]:
        body=z.read('sol/'+name+'.class')
        assert b'sol/RaceForms' in body and method in body
    assert 'sol/RaceForms.class' in z.namelist()
    assert not any(k.startswith('tdtest/') for k in z.namelist())
    assert 'sol/CampaignXp.class' in z.namelist() and b'solreward' in z.read('sol/Sol.class')
    assert b'training' in z.read('sol/magic/Mastery.class')
    assert b'kael_down' not in z.read('sol/Panel.class') and b'kael_down' not in z.read('sol/Sol.class')
    assert b'epicfight:step' in z.read('sol/TrainingGround.class')
    assert b'settleFeet' in z.read('sol/TrainingGround.class') and b'SPAnimatorControl' not in z.read('sol/TrainingGround.class')
    assert b'getPartEntities' in z.read('sol/magic/MagicDamage.class') and b'contact' in z.read('sol/magic/CutSpaceServer.class')
    assert 'Gear' in json.loads(z.read('solhub.mixins.json'))['mixins']
    assert b'sol$wear' in z.read('sol/mixin/Gear.class')
    for mixin in json.loads(z.read('solhub.mixins.json'))['mixins']:
        assert 'sol/mixin/'+mixin+'.class' in z.namelist()
    for slug in 'human avian dwarf frost stone tide elf demon dragon'.split():
        for tier in range(1,4):
            name=f'relic_{slug}_{tier}'
            spec=json.loads(z.read(f'data/solrpg/recipe/{name}.json'))
            assert spec['result']['id']=='solrpg:'+name
            if tier==1:
                assert all(v['item'].startswith('minecraft:') for v in spec['key'].values())
            else:
                assert [x['item'] for x in spec['ingredients']]==[f'solrpg:relic_{slug}_{tier-1}',f'solrpg:upg_{slug}_t{tier}']
    for f in (dist/recipe).glob('*.json'):
        assert f.read_bytes()==z.read('data/solrpg/recipe/'+f.name)
        assert all(v['item'].startswith('minecraft:') for v in json.loads(f.read_bytes())['key'].values())
        changes[recipe+f.name]=f.read_bytes()
    assert len(changes)==22

with ZipFile(root/'Throne-Of-Sol-1.1.5-Kael-CurseForge.zip') as src:
    text=src.read(lang).decode()
    quests=json.loads((dist/'overrides/config/ftbquests/quests/chapters/ch00_tu_vien.snbt').read_bytes())
    for q in quests['quests']:
        if q['id'] not in ('510000000000000F','5100000000000012','5100000000000015'):continue
        marker='quest.'+q['id']+'.quest_desc: ['
        start=text.index(marker)+len(marker)
        end=text.index('\r\n\t]',start)
        text=text[:start]+''.join('\r\n\t\t'+json.dumps(line,ensure_ascii=False) for line in q['description'])+text[end:]
    changes[lang]=text.replace("Đỡ đòn (Chuột Phải), Dash/Lách (Left Alt) và Đấu thử.","đỡ 3 đòn (giữ Chuột Phải khi cầm kiếm hoặc khiên), lướt 3 lần (Alt trái + WASD) khi phân thân đứng yên rồi đấu thử.").encode()
    learn='overrides/config/paxi/datapacks/eclipse/data/sol/function/learn.mcfunction'
    changes[learn]=(dist/learn).read_bytes()
    assert b'epicfight:step' in changes[learn]
    manifest=json.loads(src.read('manifest.json'))
    manifest['version']='1.1.5-Mob-Skills'
    names=set(src.namelist())
    assert changes.keys()<=names
    with ZipFile(patch,'w',ZIP_DEFLATED) as dst:
        for k,v in changes.items():dst.writestr(k.removeprefix('overrides/'),v)
    changes['manifest.json']=json.dumps(manifest,indent=2,ensure_ascii=False).encode()
    with ZipFile(pack,'w',ZIP_DEFLATED) as dst:
        for k in src.namelist():dst.writestr(k,changes[k] if k in changes else src.read(k))
with ZipFile(pack) as z,ZipFile(patch) as p:
    assert z.testzip() is None and p.testzip() is None
    assert set(z.namelist())==names and len(z.namelist())==len(names)
    assert all(z.read('overrides/'+k)==p.read(k) for k in p.namelist())
    assert z.read(jar)==mod.read_bytes() and json.loads(z.read('manifest.json'))==manifest
    print(len(names),'entries,',len(manifest['files']),'manifest files')
checks=''.join(hashlib.sha256(f.read_bytes()).hexdigest()+'  '+f.name+'\n' for f in [mod,pack,patch])
(release/'SHA256.txt').write_text(checks)
print(checks)
