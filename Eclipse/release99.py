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
o.mkdir(exist_ok=True)

for dst in [o, d / 'overrides']:
    shutil.copy(r / 'Guide099.md', dst / 'Huong-dan.md')

for icon in ['icon.png', 'icon.gif']:
    src_icon = d / 'overrides' / icon
    assert src_icon.exists(), f'Missing {src_icon}'
    shutil.copyfile(src_icon, o / icon)

target = o / 'Throne-Of-Sol-0.9.9-alpha.zip'
with ZipFile(target, 'w', ZIP_DEFLATED, compresslevel=5) as f:
    for p in sorted(d.rglob('*')):
        if p.is_file():
            assert 'probe' not in p.name.lower(), f'Probe file leaked: {p}'
            f.write(p, p.relative_to(d).as_posix())

with ZipFile(target) as f:
    assert f.testzip() is None, 'Corrupted zip entry found'
    names = set(f.namelist())
    manifest = json.loads(f.read('manifest.json'))
    assert manifest['name'] == 'Throne Of Sol'
    assert manifest['version'] == '0.9.9-alpha'
    assert len(manifest['files']) == 94, f"Expected 94 mods, got {len(manifest['files'])}"
    fid_map = {entry['projectID']: entry['fileID'] for entry in manifest['files']}
    pids = set(fid_map.keys())
    assert len(pids) == 94, 'Duplicate projectID found in manifest'
    for excl_pid in (1495375, 225608, 1304607, 1728155, 1863322):
        assert excl_pid not in pids, f'Excluded projectID {excl_pid} should not be in manifest'
    for req_pid in (306770, 1015155, 1763398, 245755, 531761, 255308, 227639, 1040076, 659887, 509041, 312353, 445274, 317780, 263420, 394468, 429235, 790626, 448233):
        assert req_pid in pids, f'Missing projectID {req_pid} in manifest'
    for pid, exp_fid in {1565092: 10256760, 419699: 9608861, 348521: 10271212, 532610: 9215303, 1750057: 10265851, 938917: 9216447, 394468: 10139633, 429235: 7524151, 790626: 9861439, 448233: 10144400}.items():
        assert fid_map.get(pid) == exp_fid, f'Expected {pid} -> {exp_fid}, got {fid_map.get(pid)}'

    jar_bytes = f.read('overrides/mods/solrpg.jar')
    with ZipFile(io.BytesIO(jar_bytes)) as jf:
        jnames = set(jf.namelist())
        for cls in ['RaceVisualLayer','Choice','WorldRules','Routes','EclipseHud']:
            assert 'sol/'+cls+'.class' in jnames
        assert b'castRaceSkill' not in jf.read('sol/Sol.class')
        assert b'keySkill' not in jf.read('sol/Panel.class')
        assert 'sol/Sol.class' in jnames
        assert 'sol/Panel.class' in jnames

    assert 'overrides/patchouli_books/ho_so_tro_tan/book.json' in names
    assert 'overrides/patchouli_books/ho_so_tro_tan/en_us/entries/gioi_thieu/cuu_toc.json' in names
    assert 'overrides/config/paxi/resourcepacks/sol_titles/pack.mcmeta' in names
    assert 'overrides/config/paxi/datapacks/eclipse/data/sol/function/load.mcfunction' in names
    chapters = [n for n in names if n.startswith('overrides/config/ftbquests/quests/chapters/') and n.endswith('.snbt')]
    assert len(chapters) == 13, f'Expected 13 FTB Quest chapters, got {len(chapters)}'
    assert all('/files/' + str(fid) in f.read('modlist.html').decode() for fid in fid_map.values())
    for path in chapters + ['overrides/patchouli_books/ho_so_tro_tan/en_us/entries/gioi_thieu/cuu_toc.json', 'overrides/Huong-dan.md']:
        body = f.read(path).decode()
        assert '[V]' not in body and 'awakened:relic_gem_' not in body, path
    functions = 'overrides/config/paxi/datapacks/eclipse/data/sol/function/'
    assert b'racecd' not in f.read(functions + 'load.mcfunction')
    assert b'sophisticatedbackpacks:netherite_backpack' in f.read(functions + 'starter_pack.mcfunction')
    assert b'inventorySlotCount = 144' in f.read('overrides/config/sophisticatedbackpacks-server.toml')
    for i in range(8):
        assert f'set @s voyage {i+1}' in f.read(functions + f'arrive{i}.mcfunction').decode()
        for step in ['land', 'town', 'recover', 'toggle']:
            assert functions + f'travel/{step}{i}.mcfunction' in names

sha = hashlib.sha256(target.read_bytes()).hexdigest()
(o / 'SHA256.txt').write_text(f'{sha}  {target.name}\n', encoding='utf-8')
print(f'PACKAGED_OK | file={target} | entries={len(names)} | bytes={target.stat().st_size} | sha256={sha}')

