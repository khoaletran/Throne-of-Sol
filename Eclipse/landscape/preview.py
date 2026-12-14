"""Build an isolated 0.9.9 preview. Never install into the user's game."""
from pathlib import Path
import json, re, shutil, subprocess, zipfile

here=Path(__file__).resolve().parent
base=here.parent/'dist099'
lab=here.parent/'__pycache__'/'landscape'
out=lab/'preview'
over=out/'overrides'
data=Path('config/paxi/datapacks/eclipse/data/sol/function')

def write(p,s):
    p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text(s,encoding='utf8',newline='\n')

def read(p):
    return p.read_text(encoding='utf8')

def fn(key):
    return data/(key+'.mcfunction')

def build():
    cp=read(here.parent/'compile.txt').split('"')[1]
    jar=Path('mods/solrpg.jar')
    classes=lab/'classes'
    javac=Path('C:/Program Files/Java/jdk-23/bin/javac.exe')
    subprocess.run([str(javac) if javac.exists() else 'javac','-proc:none','--release','21','-encoding','UTF-8',
        '-cp',str(base/'overrides'/jar)+';'+cp,'-d',str(classes),*map(str,here.glob('*.java'))],check=True)
    (over/'mods').mkdir(exist_ok=True,parents=True)
    write(over/'config/simple_vein_miner.toml','[mining]\nveinmineEverything = false\n\n[blocks]\nveinmineableBlocks = []\nveinmineableTags = ["c:ores"]\n')
    with zipfile.ZipFile(base/'overrides'/jar) as src,zipfile.ZipFile(over/jar,'w',zipfile.ZIP_DEFLATED) as dst:
        for name in src.namelist():
            if name in ('sol/Sites.class','sol/Scenery.class','sol/Relief.class','sol/mixin/PlanetSurface.class'):continue
            raw=src.read(name)
            if name=='solhub.mixins.json':
                mix=json.loads(raw)
                if 'PlanetSurface' not in mix['mixins']:mix['mixins'].append('PlanetSurface')
                raw=json.dumps(mix).encode()
            dst.writestr(name,raw)
        for name in ['Sites','Scenery','Relief','mixin/PlanetSurface']:
            entry='sol/'+name+'.class'
            dst.write(classes/entry,entry)
    manifest=json.loads(read(base/'manifest.json'))
    # Keep the Installed profile's Terralith. No global tree/village overrides or LOD during QA.
    excluded={8855043,8026658,7858908,8787579,6593297,6118136,10154168}
    manifest['files']=[f for f in manifest['files'] if f['fileID'] not in excluded]
    manifest['version']+='-landscape-preview'
    write(out/'manifest.json',json.dumps(manifest,ensure_ascii=False,indent=2))
    listing=read(base/'modlist.html')
    for fid in excluded:
        listing=re.sub(r'<li><a [^>]+/files/'+str(fid)+r'">[^<]*</a></li>','',listing)
    write(out/'modlist.html',listing)
    if (base/'overrides'/fn('landscape/legacy')).exists():
        files=[fn(k) for k in ('load','setup','locate','build/hub','landscape/dais','landscape/legacy')]
        for i in range(8):
            files.extend(fn(k) for k in (f'nav{i}',f'landscape/nav{i}',f'build/r{i}'))
        for folder,pattern in [('config/ftbquests/quests/chapters','ch0[1-8]_*.snbt'),
                               ('patchouli_books/ho_so_tro_tan/en_us/entries','c[1-8]_*.json')]:
            files.extend(path.relative_to(base/'overrides') for path in (base/'overrides'/folder).rglob(pattern))
        for key in files:write(over/key,read(base/'overrides'/key))
    else:
        apply_data(base,over)
    patch=here/'Sol-Landscape-preview.zip'
    with zipfile.ZipFile(patch,'w',zipfile.ZIP_DEFLATED) as z:
        for p in sorted(out.rglob('*')):
            if p.is_file():z.write(p,p.relative_to(out).as_posix())
    print(patch)

def startup(setup,locate):
    # Sites.tick keeps building shrines independently after the abbey opens.
    early='execute if score #landscape td matches 1 if score #hub td matches 1 run scoreboard players set #ready td 1'
    if early not in setup:
        setup=setup.rstrip()+'\n'+early+'\n'
    lines=[]
    for line in locate.splitlines():
        match=re.search(r' at @e\[tag=ruin([0-7]),type=marker,limit=1\]',line)
        if match:
            i=match[1]
            wait=(line[:match.start()]+f' if score #landscape td matches 1 unless score #r{i} td matches 1 '
                  'run title @s actionbar {"text":"Đang chuẩn bị phế tích. Bạn vẫn giữ Ấn, hãy thử lại sau.","color":"gold"}')
            if wait not in lines:lines.append(wait)
        lines.append(line)
    return setup,'\n'.join(lines)+'\n'

def apply_data(base,over):
    """Apply to newly generated functions before the final reference check."""
    write(over/'config/simple_vein_miner.toml','[mining]\nveinmineEverything = false\n\n[blocks]\nveinmineableBlocks = []\nveinmineableTags = ["c:ores"]\n')
    def original(key):return read(base/'overrides'/fn(key))
    def save(key,s):write(over/fn(key),s)
    load=original('load').splitlines(True)
    legacy=[line for line in load if re.search(r'unless score #r[0-7] td ',line) and 'forceload add' in line]
    assert len(legacy)==8
    save('landscape/legacy',''.join(legacy))
    save('load',''.join(line for line in load if line not in legacy))
    setup=''.join(('execute if score #landscape td matches 0 run ' if re.search(r'run function sol:build/r[0-7]$',line) else '')+line for line in original('setup').splitlines(True))
    setup,locate=startup(setup,original('locate'))
    save('setup',setup)
    save('locate',locate)
    for i in range(8):
        key=f'build/r{i}'
        lines=original(key).splitlines()
        assert lines[-2].startswith('forceload remove') and lines[-1].startswith('forceload add')
        save(key,'\n'.join(lines[:-2]+['execute if score #landscape td matches 0 run '+l for l in lines[-2:]])+'\n')
        nav=original(f'nav{i}').splitlines()
        x,z=[int(line.split()[-1]) for line in nav[:2]]
        # Preserve the exact navigation math, pitch and particles, including legacy saves.
        args=[]
        for tag,val in [('x',x),('z',z)]:
            args.append(f'data modify storage sol:landscape nav.{tag} set value {val}')
            args.append(f'execute if score #landscape td matches 1 store result storage sol:landscape nav.{tag} int 1 run scoreboard players get #r{tag}{i} td')
        save(f'nav{i}','\n'.join(args+[f'function sol:landscape/nav{i} with storage sol:landscape nav'])+'\n')
        macro=[]
        for line in nav:
            if line.startswith(('scoreboard players set #k td ','scoreboard players set #l td ','title ')) or ' facing ' in line:
                line='$'+line.replace(str(x),'$(x)').replace(str(z),'$(z)')
            macro.append(line)
        assert sum(l.startswith('$') for l in macro)==4
        save(f'landscape/nav{i}','\n'.join(macro)+'\n')
    # An open-sided dais. Only occupy empty blocks around the original Waystone.
    dais=[]
    for dx in range(-2,3):
        for dz in range(-2,3):
            if dx==0 or dz==0:continue
            pos=f'~{3+dx} ~1 ~{7+dz}'
            mat='polished_blackstone_brick_slab' if abs(dx)+abs(dz)<4 else 'chiseled_polished_blackstone'
            dais.append(f'execute if block {pos} air run setblock {pos} {mat}')
            if abs(dx)==abs(dz)==2:
                light=pos.replace(' ~1 ',' ~2 ')
                dais.append(f'execute if block {pos} {mat} if block {light} air run setblock {light} soul_lantern')
    save('landscape/dais','\n'.join(dais)+'\n')
    save('build/hub',original('build/hub').replace('scoreboard players set #hub td 1','execute if score #landscape td matches 1 run function sol:landscape/dais\nscoreboard players set #hub td 1'))
    for path in ['config/ftbquests/quests/chapters','patchouli_books/ho_so_tro_tan/en_us/entries']:
        for p in (base/'overrides'/path).rglob('*'):
            if not p.is_file():continue
            s=read(p)
            updated=re.sub(r'X(?:384|-480|192|720|-820|-210|970|-1100)\s+Z-?\d+', 'theo Ấn dẫn đường',s)
            if s!=updated:write(over/p.relative_to(base/'overrides'),updated)
if __name__=='__main__':build()
