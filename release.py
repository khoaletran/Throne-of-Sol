from pathlib import Path as P
import sys,zipfile,json,shutil,hashlib,re
sys.path.insert(0,'.deps')
import nbtlib as n
out=P('Ban-giao')
out.mkdir(exist_ok=True)
def archive(name,files):
 p=out/(name+'.zip')
 with zipfile.ZipFile(p,'w',compression=zipfile.ZIP_DEFLATED,compresslevel=6) as z:
  for f,d in files:
   if f.is_file():z.write(f,str(d).replace('\\','/'))
 with zipfile.ZipFile(p) as z:
  assert not z.testzip()
  assert not any(s.endswith('.jar') for s in z.namelist())
  print(p,len(z.namelist()),p.stat().st_size)
def tree(p,base=''):
 return [(f,P(base)/f.relative_to(p)) for f in P(p).rglob('*') if f.is_file()]
src=P('StudioSource')
a=n.load(src/'level.dat')
d=a['Data']
d.pop('Player',None)
d['LevelName']=n.String('Lò chuông • Creative 24680')
d['GameType']=n.Int(1)
a.save(src/'level.dat')
s=n.load(src/'data/scoreboard.dat')
sc=s['data']['PlayerScores']
for i in list(sc):
 if not i['Name'].startswith('#'):sc.remove(i)
s.save(src/'data/scoreboard.dat')
keep=['region','entities','poi','data','dimensions','DIM-1','DIM1','level.dat','icon.png']
archive('Creative-24680',[(f,d) for f,d in tree(src,'BellWorks') if d.parts[1] in keep])
schems=tree('Lab/config/worldedit/schematics','schematics')
assert len(schems)==8
for f,_ in schems:assert 'minecraft:polished_tuff' in n.load(f)['Schematic']['Blocks']['Palette']
archive('WorldEdit-8',schems)
import build
shutil.copyfile('Huong-dan.md','pack/overrides/Huong-dan.md')
write=build.write
write(P('Nhiem-vu.md'),'# Bảng nhiệm vụ và thưởng FTB\n\n| Mốc | Hành động | Thưởng |\n|---|---|---|\n'+'\n'.join(f'| {t} | {desc} | {("Balô da, 8 bánh mì, 16 đuốc" if i==0 else str(c)+" × "+item)} |' for i,(t,desc,item,c) in enumerate(build.quests)))
root=P('pack')
for f in root.rglob('*.json'):json.loads(f.read_text(encoding='utf8'))
for f in build.d.rglob('*.mcfunction'):
 for name in re.findall(r'function sol:([a-z_0-9/]+)',f.read_text(encoding='utf8')):assert (build.d/f'function/{name}.mcfunction').exists(),name
assert len(build.manifest['files'])==14
archive('Thai-Duong-070-Sao-Thuy',tree(root))
for f in P('.').glob('*.md'):shutil.copy(f,out/f.name)
archive('Nguon-Sao-Thuy',tree(root,'pack')+[(P(s),s) for s in ('build.py','Huong-dan.md','Thiet-ke.md','Phien-ban.md','Nhiem-vu.md','Kiem-thu.md')])
write(out/'SHA256.txt','\n'.join(hashlib.sha256(f.read_bytes()).hexdigest()+'  '+f.name for f in out.glob('*.zip')))
