"""Rebuild only the balance layer on the existing 1.1.4 XP Test ZIP."""
import io
import hashlib
import json
import subprocess
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile, ZIP_DEFLATED

import balance_pack
import release6
import starter_bow


def build():
    root = Path(__file__).resolve().parent
    base = root / 'Throne-Of-Sol-1.1.4'
    cache = root / '__pycache__' / 'xp'
    jdk = Path('C:/Program Files/Java/jdk-23/bin')
    out = root / 'Throne-Of-Sol-1.1.5'
    out.mkdir(exist_ok=True)
    target = out / 'Throne-Of-Sol-1.1.5-Coop-LOCAL.zip'
    key = 'overrides/mods/solrpg.jar'
    sources = 'landscape/Scenery landscape/Relief landscape/checks/Geometry Courts Trial5 Sol SolItems RelicRecipes RelicCrafting Gear Climate SolarLink Firmament PlanetSky LocalWeather PersonalClient PersonalQuests StoryGive StoryMail Panel RaceForms RaceVisualLayer RaceFormsTest EclipseHud HubMana RewardTitle Threat MobBalance Conquest Ritual WorldRules ArenaPlan Routes NpcScreen landscape/Sites Loadout Balance WeaponBalance TrainingGround CampaignXpTest MobBalanceTest'.split()
    with TemporaryDirectory(dir=cache) as temp, ZipFile(base / 'Throne-Of-Sol-1.1.4-XP-test-LOCAL.zip') as src:
        work = Path(temp)
        jar = work / 'solrpg.jar'
        jar.write_bytes(src.read(key))
        classes = work / 'classes'
        args = work / 'build.args'
        args.write_text(f'-proc:none --release 21 -encoding UTF-8 -cp "{jar.as_posix()};{release6.machine_cp()}" -d "{classes.as_posix()}"')
        subprocess.run([jdk/'javac.exe', '@'+str(args), *(root/(s+'.java') for s in sources)], check=True)
        subprocess.run([jdk/'java.exe', '-ea', '-cp', classes, 'sol.CampaignXpTest'], check=True)
        subprocess.run([jdk/'java.exe', '-ea', '-cp', classes, 'sol.MobBalanceTest'], check=True)
        subprocess.run([jdk/'java.exe', '-ea', '-cp', classes, 'sol.RaceFormsTest'], check=True)
        subprocess.run([jdk/'java.exe', '-ea', '-cp', classes, 'sol.Geometry'], check=True)
        updates = {p.relative_to(classes).as_posix(): p.read_bytes()
                   for p in classes.rglob('*.class') if p.name not in ('Geometry.class','CampaignXpTest.class','MobBalanceTest.class','RaceFormsTest.class')}
        with ZipFile(root/'resources/sol/frontier.zip') as extra:
            updates.update({name:extra.read(name) for name in extra.namelist()})
        updates['data/sol/structure/kael.nbt'] = (root/'resources/sol/kael.nbt').read_bytes()
        for name in ('bee','blossom','bubble','earth','echo','ice','vine'):
            item = f'{name}_bow/{name}_bow.json'
            updates['data/simplybows/capabilities/weapons/'+item] = b'{"type":"epicfight:bow","attributes":{"common":{"impact":0.5}}}'
            updates['assets/simplybows/item_skins/'+item] = b'{"renderer":"minecraft:ranged","transforms":{"offhand":{"Tool_L":{"translation":[0.07,0,-0.15],"rotation":[-90,-8,0],"scale":[1,1,1]},"Chest":{"translation":[-0.2,0,0.1],"rotation":[40,100,90],"scale":[1,1,1]}}}}'
        for texture in (root/'resources/sol/sky').glob('cloud*.png'):
            updates['assets/solrpg/textures/sky/'+texture.name]=texture.read_bytes()
        for recipe in (root/'resources/data/solrpg/recipe').glob('*.json'):
            updates['data/solrpg/recipe/'+recipe.name]=recipe.read_bytes()
        updates['solhub.mixins.json'] = (root / 'solhub.mixins.json').read_bytes()
        buf = io.BytesIO()
        with ZipFile(jar) as original, ZipFile(buf, 'w', ZIP_DEFLATED) as result:
            for name in original.namelist():
                if name not in updates:
                    result.writestr(name, original.read(name))
            for name, content in updates.items():
                result.writestr(name, content)
        changes = {n: src.read(n) for n in src.namelist()
                   if n == 'modlist.html' or '/quests/chapters/ch0' in n}
        for path in changes:
            if '/quests/chapters/' in path:
                changes[path]=changes[path].replace(' (300–500m)'.encode(),b'')
        prefix = 'overrides/config/paxi/datapacks/eclipse/data/sol/'
        with ZipFile(root/'resources/sol/abbey.zip') as abbey:
            assert abbey.comment == hashlib.sha256(src.read(prefix+'function/build/hub.mcfunction')).hexdigest().encode()
            for name in abbey.namelist():
                changes[prefix+name] = abbey.read(name)
        changes[key] = buf.getvalue()
        starter_bow.update_archive(src, changes)
        manifest = json.loads(src.read('manifest.json'))
        balance_pack.patch(manifest, changes, src)
        opts = 'overrides/options.txt'
        changes[opts] = changes.get(opts,src.read(opts)).decode().replace(
            'key_key.awakened.activate:key.keyboard.unknown','key_key.awakened.activate:key.keyboard.c').replace(
            'key_Awakening • Thi triển / vòng chọn:key.keyboard.c','key_Awakening • Vòng chọn:key.keyboard.tab').encode()
        changes[opts] = changes[opts].replace(b'key_iris.keybind.shaderPackSelection:key.keyboard.unknown', b'key_iris.keybind.shaderPackSelection:key.keyboard.f12')
        changes['overrides/essential/config.toml'] = b'[general.experience]\nessential_menu_layout = 1\ncloser_placement_of_minimal_essential_menu = false\n'
        import re
        for name,value in [('renderDistance',10),('simulationDistance',6)]:
            changes[opts]=re.sub(rb'(?m)^'+name.encode()+rb':[^\n]*\n?',b'',changes[opts]).rstrip()+f'\n{name}:{value}\n'.encode()
        changes['overrides/config/DistantHorizons.toml'] = src.read('overrides/config/DistantHorizons.toml')+b'\n[common.multiThreading]\nnumberOfThreads = 3\nthreadRunTimeRatio = "0.65"\n[client.advanced.graphics.genericRendering]\nenableCloudRendering = false\n'
        for filename in ('Controlling-neoforge-1.21.1-19.0.7.jar','Searchables-neoforge-1.21.1-1.0.2.jar'):
            changes['overrides/mods/'+filename]=(out/'Coop'/filename).read_bytes()
        manifest['files']=[f for f in manifest['files'] if f['projectID'] not in (1750057,445274,312353)]
        manifest['files'].append(dict(projectID=312353,fileID=8791899,required=True))
        changes['modlist.html']=re.sub(rb'<li><a href="[^"]*/(?:unbound|relics-mod)/files/[^"]*">[^<]*</a></li>',b'',changes['modlist.html'])
        changes[opts]=re.sub(rb'(?m)^key_[^:\n]*(?:unbound|relics)[^\n]*\n',b'',changes[opts])
        for k in 'thuy kim hoa moc tho bang hai nhat'.split():
            n=prefix+'worldgen/biome/'+k+'.json'
            biome=json.loads(src.read(n))
            biome['effects'].pop('particle',None)
            biome['effects'].pop('ambient_sound',None)
            biome['has_precipitation']=False
            changes[n]=json.dumps(biome,separators=(',',':')).encode()
        for slug,project,file in [('inventory-essentials',368825,8286040),('travelers-lantern',1717907,10271814),('visual-workbench',500273,8793655)]:
            manifest['files']=[a for a in manifest['files'] if a['projectID']!=project]
            manifest['files'].append(dict(projectID=project,fileID=file,required=True))
            entry=f'<li><a href="https://www.curseforge.com/minecraft/mc-mods/{slug}/files/{file}">{slug}</a></li>'
            changes['modlist.html']=changes['modlist.html'].replace(b'</ul>',entry.encode()+b'</ul>',1)
        pack='Shrimps-Immersive-Interfaces-0.4.zip'
        changes['overrides/resourcepacks/'+pack]=(out/'Extras'/pack).read_bytes()
        lines=changes[opts].decode().splitlines()
        packs=json.loads(next((v[14:] for v in lines if v.startswith('resourcePacks:')),'[]'))
        if 'file/'+pack not in packs:packs.append('file/'+pack)
        lines=[v for v in lines if not v.startswith('resourcePacks:')]+['resourcePacks:'+json.dumps(packs)]
        lines=[v for v in lines if not v.startswith('key_key.playerlist:')]
        lines.append('key_key.playerlist:key.keyboard.caps.lock')
        lines.append('key_key.travelers_lantern.toggle:key.keyboard.backslash')
        changes[opts]=('\n'.join(lines)+'\n').encode()
        manifest['version'] = '1.1.5-Coop'
        changes['manifest.json'] = json.dumps(manifest, indent=2).encode()
        tmp = work / target.name
        with ZipFile(tmp, 'w', ZIP_DEFLATED) as dst:
            for name in src.namelist():
                if name not in changes and name not in balance_pack.OLD:
                    dst.writestr(name, src.read(name))
            for name, content in changes.items():
                dst.writestr(name, content)
        with ZipFile(tmp) as check:
            assert check.testzip() is None
            assert not balance_pack.OLD.intersection(check.namelist())
            assert len(manifest['files']) == len({f['projectID'] for f in manifest['files']})
            with ZipFile(io.BytesIO(check.read(key))) as compiled:
                assert compiled.testzip() is None
                for name in ('Courts','Trial5','Sites','Threat','MobBalance','MobBalance$Stats','WorldRules','Conquest','Ritual','ArenaPlan','Routes','RaceForms','Panel','RaceVisualLayer','RaceVisualLayer$EpicFightLayer'):
                    entry = f'sol/{name}.class'
                    assert compiled.read(entry) == updates[entry]
                assert 'sol/MobBalanceTest.class' not in compiled.namelist()
        tmp.replace(target)
        target.with_suffix('.sha256').write_text(hashlib.sha256(target.read_bytes()).hexdigest()+'  '+target.name+'\n')
        print(target)


if __name__ == '__main__':
    build()
