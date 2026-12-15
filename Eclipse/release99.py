from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib
import io
import json
import shutil

r = Path('Eclipse')
import sys
d = r / ('storybuild' if '--story-build' in sys.argv else 'dist099')
o = r / ('Throne-Of-Sol-099-Story' if '--story-build' in sys.argv else 'Throne-Of-Sol-099')
if '--conquest' in sys.argv:
    d=r/'__pycache__/conquest/dist'
    o=r/'Throne-Of-Sol-Conquest'
o.mkdir(exist_ok=True)

for dst in [o, d / 'overrides']:
    shutil.copy(r / 'Guide099.md', dst / 'Huong-dan.md')

for icon in ['icon.png', 'icon.gif']:
    src_icon = d / 'overrides' / icon
    assert src_icon.exists(), f'Missing {src_icon}'
    shutil.copyfile(src_icon, o / icon)

target = o / 'Throne-Of-Sol-0.9.9-alpha.zip'
pending = target.with_suffix('.zip.tmp')
with ZipFile(pending, 'w', ZIP_DEFLATED, compresslevel=5) as f:
    for p in sorted(d.rglob('*')):
        if p.is_file():
            assert 'probe' not in p.name.lower(), f'Probe file leaked: {p}'
            f.write(p, p.relative_to(d).as_posix())

with ZipFile(pending) as f:
    assert f.testzip() is None, 'Corrupted zip entry found'
    names = set(f.namelist())
    manifest = json.loads(f.read('manifest.json'))
    assert manifest['name'] == 'Throne Of Sol'
    assert manifest['version'] == '0.9.9-alpha'
    core_cfg_path = r / 'curseforge_core.json'
    core_cfg = json.loads(core_cfg_path.read_text(encoding='utf8')) if core_cfg_path.exists() else {}
    core_ready = isinstance(core_cfg.get('projectID'), int) and isinstance(core_cfg.get('fileID'), int)
    expected_mods = 102 + (1 if core_ready else 0)
    assert len(manifest['files']) == expected_mods, f"Expected {expected_mods} mods, got {len(manifest['files'])}"
    fid_map = {entry['projectID']: entry['fileID'] for entry in manifest['files']}
    assert fid_map.get(670011)==8940364
    with ZipFile(io.BytesIO(f.read('overrides/mods/sol-habitats.jar'))) as habitats:
        assert len([q for q in habitats.namelist() if q.endswith('.nbt')])==96
        assert len([q for q in habitats.namelist() if '/loot_table/cache/' in q])==72
        assert habitats.testzip() is None
    pids = set(fid_map.keys())
    assert len(pids) == expected_mods, 'Duplicate projectID found in manifest'
    if core_ready:
        assert fid_map.get(core_cfg['projectID']) == core_cfg['fileID'], 'Missing/mismatched throne-of-sol-core in manifest'
        assert 'overrides/mods/solrpg.jar' not in names, 'overrides/mods/solrpg.jar must be removed when core mod is in manifest'
    for excl_pid in (1495375, 225608, 1304607, 1728155, 1863322, 686836, 469915, 880630, 975460, 525480, 522351):
        assert excl_pid not in pids, f'Excluded projectID {excl_pid} should not be in manifest'
    for req_pid in (306770, 1015155, 1763398, 245755, 531761, 255308, 227639, 1040076, 659887, 509041, 312353, 445274, 317780, 263420, 394468, 455508, 429235, 790626, 448233, 367706, 410295, 938643, 1312687, 1374153, 508933):
        assert req_pid in pids, f'Missing projectID {req_pid} in manifest'
    for pid, exp_fid in {1565092: 10256760, 419699: 9608861, 348521: 10271212, 532610: 9215303, 1750057: 10265851, 938917: 9216447, 394468: 6382651, 455508: 6661598, 429235: 7524151, 790626: 9861439, 448233: 10144400, 367706: 10203525, 410295: 5453385, 938643: 5453382, 1312687: 9255112, 1374153: 10142462, 508933: 10154168}.items():
        assert fid_map.get(pid) == exp_fid, f'Expected {pid} -> {exp_fid}, got {fid_map.get(pid)}'

    jar_bytes = (r / 'pack/overrides/mods/solrpg.jar').read_bytes() if core_ready else f.read('overrides/mods/solrpg.jar')
    with ZipFile(io.BytesIO(jar_bytes)) as jf:
        jnames = set(jf.namelist())
        for cls in ['RaceVisualLayer','Choice','WorldRules','Routes','EclipseHud','TrainingGround','Sites','Scenery','Relief','mixin/PlanetSurface']:
            assert 'sol/'+cls+'.class' in jnames
        assert b'castRaceSkill' not in jf.read('sol/Sol.class')
        assert b'keySkill' not in jf.read('sol/Panel.class')
        assert 'sol-archive.txt' in jnames and jf.read('sol-archive.txt').count(b'\n')>=48
        assert b'drawPoint' in jf.read('sol/NpcScreen.class')
        assert b'@pin|' in jf.read('sol/Routes.class')
        assert 'solhub.mixins.json' in jnames
        assert b'solhub.mixins.json' in jf.read('META-INF/neoforge.mods.toml')
        for mixin in json.loads(jf.read('solhub.mixins.json'))['mixins']:
            assert f'sol/mixin/{mixin}.class' in jnames
        assert 'sol/Sol.class' in jnames
        assert 'sol/Panel.class' in jnames

    assert 'overrides/patchouli_books/ho_so_tro_tan/book.json' in names
    assert 'overrides/patchouli_books/ho_so_tro_tan/en_us/entries/gioi_thieu/cuu_toc.json' in names
    assert 'overrides/config/paxi/resourcepacks/sol_titles/pack.mcmeta' in names
    assert 'overrides/config/paxi/resourcepacks/sol_music/pack.mcmeta' in names
    assert 'overrides/config/paxi/resourcepacks/sol_music/assets/sol/sounds.json' in names
    assert 'overrides/config/fancymenu/customization/title_screen_layout.txt' in names
    assert 'overrides/config/fancymenu/customization/receiving_level_screen_layout.txt' in names
    assert 'overrides/config/fancymenu/customization/level_loading_screen_layout.txt' in names
    assert 'overrides/config/fancymenu/options.txt' in names
    assert "B:show_welcome_screen = 'false';" in f.read('overrides/config/fancymenu/options.txt').decode()
    assert '"customMainMenu": false' in f.read('overrides/config/iceandfire/iaf-client.json').decode()
    for asset in ('bg_sol_abbey.png', 'bg_loading_eclipse.png', 'logo_throne_of_sol.png', 'btn_normal.png', 'btn_hover.png'):
        assert f'overrides/config/fancymenu/assets/{asset}' in names, f'Missing fancymenu asset: {asset}'
    assert 'overrides/shaderpacks/photon_v1.4.zip' not in names, 'photon_v1.4.zip must not be bundled in overrides'
    iris_cfg = f.read('overrides/config/iris.properties').decode()
    assert 'shaderPack=photon_v1.4.zip' in iris_cfg and 'enableShaders=true' in iris_cfg
    ef_cfg = f.read('overrides/config/epicfight-client.toml').decode()
    assert 'camera_auto_switch = true' in ef_cfg and 'use_compute_shader = false' in ef_cfg
    assert 'overrides/config/paxi/datapacks/eclipse/data/sol/function/load.mcfunction' in names
    chapters = [n for n in names if n.startswith('overrides/config/ftbquests/quests/chapters/') and n.endswith('.snbt')]
    assert len(chapters) == 13, f'Expected 13 FTB Quest chapters, got {len(chapters)}'
    assert all('/files/' + str(fid) in f.read('modlist.html').decode() for fid in fid_map.values())
    for path in chapters + ['overrides/patchouli_books/ho_so_tro_tan/en_us/entries/gioi_thieu/cuu_toc.json', 'overrides/Huong-dan.md']:
        body = f.read(path).decode()
        assert '[V]' not in body and 'awakened:relic_gem_' not in body, path
    functions = 'overrides/config/paxi/datapacks/eclipse/data/sol/function/'
    sidebar=f.read('overrides/config/ftblibrary-client.snbt').decode()
    assert sidebar.count('enabled: true')==2 and '"ftbquests:quests": {\n\t\t\t\tenabled: true' in sidebar.replace('\r','')
    assert b'run function sol:nav' not in f.read(functions+'scan.mcfunction')
    assert 'spawnInVillages = "DISABLED"' in f.read('overrides/config/waystones-common.toml').decode()
    assert b'solstory' not in f.read(functions+'tick.mcfunction')
    assert b'leave97' not in f.read(functions+'build/hub.mcfunction')
    assert b'racecd' not in f.read(functions + 'load.mcfunction')
    assert b'gamerule keepInventory true' in f.read(functions + 'load.mcfunction')
    assert b'y=-128,dy=152' not in f.read(functions + 'tick.mcfunction')
    assert b'sol_started' in f.read(functions + 'tick.mcfunction')
    assert b'starter_pack' not in f.read(functions + 'tick.mcfunction')
    sk_txt = f.read(functions + 'starter_kit.mcfunction').decode()
    assert 'waystones:warp_stone' in sk_txt and 'cooked_beef 16' in sk_txt and 'starter_pack' not in sk_txt and 'netherite_backpack' not in sk_txt
    for ch_name in [n for n in names if n.startswith('overrides/config/ftbquests/quests/chapters/ch') and n.endswith('.snbt')]:
        ch_txt = f.read(ch_name).decode()
        assert 'diamond_backpack' not in ch_txt and 'netherite_backpack' not in ch_txt, f'OP backpack in {ch_name}'
    assert b'sol:starter_kit' in f.read(functions + 'vow.mcfunction')
    assert 'add_cooldown(warp_stone, 15)' in f.read('overrides/config/waystones-common.toml').decode()
    assert '"Enable Menu API" = false' in f.read('overrides/config/cumulus_menus-client.toml').decode()
    assert 'overrides/mods/Simple Vein Miner 1.2 - NeoForge 1.21.1.jar' in names
    svm_cfg = f.read('overrides/config/simple_vein_miner.toml').decode()
    assert 'c:ores' in svm_cfg and 'veinmineEverything = false' in svm_cfg
    assert 'distantGeneratorMode = "SURFACE"' in f.read('overrides/config/DistantHorizons.toml').decode()
    opt_txt = f.read('overrides/options.txt').decode()
    assert 'key_key.epicfight.switch_mode:key.keyboard.r' in opt_txt and 'key_key.epicfight.dodge:key.keyboard.left.alt' in opt_txt
    for i in range(8):
        assert functions + f'landscape/nav{i}.mcfunction' in names
        assert f'function sol:landscape/nav{i} with storage sol:landscape nav' in f.read(functions + f'nav{i}.mcfunction').decode()
        assert f'set @s voyage {i+1}' in f.read(functions + f'arrive{i}.mcfunction').decode()
        for step in ['land', 'town', 'recover', 'toggle']:
            assert functions + f'travel/{step}{i}.mcfunction' in names

pending.replace(target)
sha = hashlib.sha256(target.read_bytes()).hexdigest()
(o / 'SHA256.txt').write_text(f'{sha}  {target.name}\n', encoding='utf-8')
print(f'PACKAGED_OK | file={target} | entries={len(names)} | bytes={target.stat().st_size} | sha256={sha}')
if not core_ready:
    print('NOTE: Update Eclipse/curseforge_core.json with projectID & fileID once throne-of-sol-core is approved on CurseForge.')

