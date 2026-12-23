"""Build the Section II local pack from the frozen, playable 1.0.0 snapshot.
The archive build deliberately keeps the shipped Kael classes."""
import json, re, subprocess, sys, hashlib, io, shutil
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
root=Path(__file__).resolve().parent
base=root/'Throne-Of-Sol-1.0.0/Throne-Of-Sol-1.0.0-LOCAL.zip'
out=root/'Throne-Of-Sol-1.1.4'
work=root/'__pycache__/machines6'
src='overrides/config/paxi/datapacks/eclipse/data/sol/'
fn=src+'function/'
ver='1.1.4-beta'
names=['Gương Nhật Thực','Giếng áp suất','Mạch băng cổ','Mạng thu lôi','Vòng thiên văn','Lăng kính băng','Cửa thủy lực','Mạch sống','Thiên bàn']
clues=['Cân ánh sáng hai bên trước khi thu.','Đường ống phải kín rồi mới nạp áp.','Kiểm tra băng dưới giếng và hướng cờ.','Mỗi cột ngoài đảo chính nó và cột giữa.','Vòng ngoài kéo cả vòng trong.','Hai ô băng phải cùng tan.','Chờ đúng nhịp gió trên HUD.','Đất cần nước cả trước và sau khi gieo.','Thu bốn Vọng âm trong sân chính.']
help2=['Mỗi gương có ba nấc. Cần cả hai ở 2/2.','Lọc tăng áp. Xả khi đồng hồ đạt 2.','Lấy lõi băng ở máy khoan trước khi bơm.','Bật cả ba đèn, cột giữa đảo toàn mạch.','Mỗi vòng bốn nấc. Đưa ngoài về 0 trước.','Khi tan hết, xoay Thiên cầu trước Đêm cực.','Chọn Tây rồi Đông. Cân áp khi gió lặng.','Chờ hoa nở rồi mới thu quả.','Chạm một bệ ở Z 58 rồi đọc chuỗi từ phải sang trái.']
answers=['Từ đầu: Tây ×2 → Đông ×2 → Thu sáng','Ống dẫn → Bộ lọc ×2 → Van xả','Khoan băng → Cờ trắng → Cờ đỏ → Bơm nước','Từ 010: Tây → Đông','Từ 2/1: Ngoài ×2 → Trong → Khớp vòng','Bình minh ×2 → Thiên cầu → Đêm cực','Gió tây: Tây • Gió đông: Đông • Lặng: Cân áp','Nước → Gieo → Nước → Thu quả','◆ Tây • ● Giữa • ▲ Đông. Nhập ngược chuỗi, tới trụ phía bắc.']
def text(t):return json.dumps(dict(text=t,color='gold'),ensure_ascii=False)
def edit_pack(z):
 edits={}
 def read(key):return z.read(fn+key+'.mcfunction').decode().replace('\r','')
 def put(k,s):edits[fn+k+'.mcfunction']=(s.strip()+'\n').encode()
 for k in ['tick','second']:
  put(k,'\n'.join(l for l in read(k).splitlines() if 'sol:arc' not in l and '#arc' not in l and not ('distance=56..' in l and 'run tp @s' in l)))
 scenes=[s.split('] ',1)[1].split(' | ') for s in (root.parent/'COT-TRUYEN.md').read_text('utf8').splitlines() if s.startswith('[V5-')]
 assert len(scenes)==8
 for i in range(9):
  for j,line in enumerate((clues[i],help2[i],answers[i])):
   put(f'main6/hint{i}_{j}','title @s actionbar '+text(names[i]+' • '+line))
  put(f'main6/guide{i}','tellraw @s '+text(('Hạ quân canh ở ba bệ phía bắc. ' if i<8 else '')+clues[i]))
  for k in (['touch/solar'] if i==8 else [f'touch/ans{i}_{j}' for j in range(3)]):
   put(k,'\n'.join(l for l in read(k).splitlines() if 'sol:arc' not in l))
  if i==8:continue
  put(f'main6/grant{i}',read(f'finish/{i}'))
  put(f'finish/{i}','tag @s add check6')
  if i==2:put('touch/drill',read('touch/drill').replace('function sol:drill','tag @s add drill6'))
  for j in range(3):
   key=f'read{i}_{j}'
   lines=[l for l in read(key).splitlines() if 'Bệ phía bắc mở đường vào điện' not in l]
   lines+=['tellraw @s '+text('✦ '+scenes[i][j])]
   put(key,'\n'.join(lines))
 for n in z.namelist():
  if not re.search(r'/chapters/ch0[1-9]_.*snbt$',n):continue
  data=json.loads(z.read(n));i=int(Path(n).name[3])-1
  for q in data['quests']:
   adv=q['tasks'][0].get('advancement')
   if adv==('sol:q81' if i==8 else f'sol:q{i*10+9}'):
    old=[t for t in q.get('description',[]) if not any(a in t for a in ['Sau Giếng','Chết trong điện','Đài Thiêu Nhật','Sau khi tới ngai','✦ '])]
    q['description']=[names[i],('Hạ quân canh tại ba bệ trong sân chính. Khi đèn sáng, vận hành cơ quan.' if i<8 else 'Tìm bốn Vọng âm ngay trong Cõi Mặt Trời. Nhập ngược chuỗi tại ba bệ Z 58.'),clues[i],*old,'Hồi sinh gần cổng. Chỉ khi cả đội gục mới phải giải lại.']
  edits[n]=json.dumps(data,ensure_ascii=False,separators=(',',':')).encode()
 # Preserve old batch numbers for mid-build saves. Each sub-batch runs once.
 put('victory7','\n'.join(l for l in read('victory7').splitlines() if 'begin/p8' not in l))
 for i in range(9):
  put(f'depart{i}',f'scoreboard players set @s transit {i+1}')
 for k in ['tick','second']:
  put(k,'\n'.join(l for l in edits[fn+k+'.mcfunction'].decode().splitlines() if not re.search(r'function sol:(stage/p[0-8]|arrive[0-7])$',l.strip())))
 put('tick',edits[fn+'tick.mcfunction'].decode().replace('if score #p8 td matches 1 run function sol:arrive8','if score #p8 td matches 1 if score #sunPrepared td matches 1 unless score @s combat matches 1.. run function sol:arrive8'))
 for n in z.namelist():
  if not n.startswith(fn):continue
  k=n[len(fn):-11]
  m=re.fullmatch(r'(build/p|conquest/v2/r)([0-8])_(\d+)',k)
  if not m:continue
  planet=m[1]=='build/p'
  key=('#sliceP'+m[2] if planet else '#sliceR')
  lines=[];parts=[];cost=0
  for line in read(k).splitlines():
   if not line or line.startswith(('tellraw','forceload remove')):continue
   weight=1
   if line.startswith('fill '):
    a=[int(v[1:] or 0) for v in line.split()[1:7]]
    weight=__import__('math').prod(abs(a[j]-a[j+3])+1 for j in range(3))
   if (cost+weight>6000 or len(lines)>=100) and lines:
    parts.append(lines);lines=[];cost=0
   lines.append(line);cost+=weight
  parts.append(lines)
  for j,part in enumerate(parts):
   part.append(f'scoreboard players set {key} td {j+1 if j+1<len(parts) else 0}')
   put(k+(f'_s{j}' if j else ''),'\n'.join(part))
 return edits
def machine_cp():
 cp=(root/'compile.txt').read_text().split('"')[1]
 cp=';'.join(part if Path(part).exists() else (root/'__pycache__/habitats/client/mods'/Path(part).name).as_posix() for part in cp.split(';'))
 for pattern in ('create-1*.jar','create_optics*.jar','pneumaticcraft*.jar'):
  cp+=';'+next((root/'__pycache__/habitats/client/mods').glob(pattern)).as_posix()
 with ZipFile(next((root/'__pycache__/habitats/client/mods').glob('create-1*.jar'))) as mod:
  for n in mod.namelist():
   if n.endswith('.jar'):
    lib=work/Path(n).name;lib.write_bytes(mod.read(n));cp+=';'+lib.as_posix()
 return cp+';'+ ';'.join(f.as_posix() for f in (root/'__pycache__/xp/mods').glob('*.jar'))
def templates():
 subprocess.run(['node','.agents/skills/minecraft-builder-skill/scripts/run-build.mjs','Eclipse/drive6.mjs','--out-dir','Eclipse/__pycache__/drive6','--data-version','3955'],check=True)
 subprocess.run(['node','.agents/skills/minecraft-builder-skill/scripts/run-build.mjs','Eclipse/court6.mjs','--out-dir','Eclipse/__pycache__/drive6','--data-version','3955'],check=True)
def arena_source():
 # Reuse the arena drawing only. Preserve the shipped combat implementation.
 code=(root/'TrainingGround.java').read_text('utf8')
 draw=code[code.index('    private static net.minecraft.world.level.block.state.BlockState stair'):code.index('        // Waystone inside South Gate')]
 draw=draw.replace('static void buildDarkFantasyArena','void draw').replace('l.setBlockAndUpdate(', 'add(')
 draw=re.sub(r'var st = l.getBlockState\(below\);.*?break;', '',draw,flags=re.S)
 draw=draw.replace('add(below, fblk);','foundation(below,fblk,dy==-1);').replace('add(below, pb);','foundation(below,pb,dy==-6);')
 path=work/'ArenaDraw.java'
 path.write_text('package sol; import java.util.*; import net.minecraft.core.*; import net.minecraft.server.level.*; class ArenaDraw extends ArenaPlan {\n'+draw+'}}',encoding='utf8')
 return path
def update_xp(z,changes):
 # The frozen pack already has FTB reward IDs. Keep every unrelated ID intact.
 for name in z.namelist():
  if '/ftbquests/quests/chapters/' not in name or not name.endswith('.snbt'):continue
  chapter=json.loads(changes.get(name,z.read(name)))
  for quest in chapter['quests']:
   main=any(re.fullmatch(r'sol:(q[0-9]+|enter_sun)',task.get('advancement','')) for task in quest['tasks'])
   for reward in list(quest.get('rewards',[])):
    cmd=reward.get('command','')
    if not cmd.startswith('/solxp @p '):continue
    if main:quest['rewards'].remove(reward)
    else:reward['command']=f"/solreward {reward['id']} {int(cmd.split()[-1])}"
  changes[name]=json.dumps(chapter,ensure_ascii=False,separators=(',',':')).encode()
 key=fn+'crown/key8.mcfunction'
 changes[key]=changes.get(key,z.read(key)).rstrip()+b'\nsolreward seal8 1103\n'

def build():
 work.mkdir(exist_ok=True,parents=True);out.mkdir(exist_ok=True)
 jdk=Path('C:/Program Files/Java/jdk-23/bin')
 templates()
 with ZipFile(base) as z:
  changes=edit_pack(z)
  update_xp(z,changes)
  from starter_bow import update_archive
  update_archive(z,changes)
  for prefix,jar,files in [('sol','solrpg',['Sol','SolItems','RelicRecipes','RelicCrafting','Gear','Climate','SolarLink','Firmament','PlanetSky','LocalWeather','PersonalClient','PersonalQuests','StoryGive','StoryMail','Panel','RaceForms','RaceVisualLayer','EclipseHud','HubMana','RewardTitle','Balance','WeaponBalance','Loadout','Threat','MobBalance','WorldRules','TrainingGround','Conquest','Routes','Ritual','Trial5','Courts','Builds','ArenaPlan','Mechanisms','landscape/Scenery','landscape/Relief','landscape/Sites']),('solhab','sol-habitats',['habitats/'+p.stem for p in (root/'habitats').glob('*.java')])]:
   key=f'overrides/mods/{jar}.jar'
   source=work/(jar+'.jar');source.write_bytes(z.read(key))
   cp=machine_cp()
   classes=work/prefix
   classes.mkdir(exist_ok=True)
   args=work/'java.args'
   args.write_text(f'-proc:none --release 21 -encoding UTF-8 -cp "{source.as_posix()};{cp}" -d "{classes.as_posix()}"')
   subprocess.run([jdk/'javac.exe','@'+str(args),*[root/(f+'.java') for f in files],*([arena_source()] if prefix=='sol' else [])],check=True)
   updates={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
   if prefix=='sol':
    with ZipFile(root/'resources/sol/frontier.zip') as extra:
     updates.update({name:extra.read(name) for name in extra.namelist()})
    updates['data/sol/structure/kael.nbt']=(root/'resources/sol/kael.nbt').read_bytes()
    for recipe in (root/'resources/data/solrpg/recipe').glob('*.json'):
        updates['data/solrpg/recipe/'+recipe.name]=recipe.read_bytes()
    updates['solhub.mixins.json']=(root/'solhub.mixins.json').read_bytes()
    for i in range(9):updates[f'data/sol/structure/court-{i}.nbt']=(root/f'__pycache__/drive6/court-{i}.nbt').read_bytes()
    items=(root/'resources/sol/darkfantasy.tsv').read_text('utf8').splitlines()[1:]
    assert len(items)==110
    for row in items:
     item=row.split('\t')[1].split(':')[1]
     for path in (f'assets/solrpg/models/item/{item}.json',f'assets/solrpg/textures/item/{item}.png'):
      updates[path]=(root/'resources'/path).read_bytes()
    updates['sol/districts.tsv']=(root/'resources/sol/districts.tsv').read_bytes()
    updates['data/sol/structure/main6-drive.nbt']=(root/'__pycache__/drive6/main6-drive.nbt').read_bytes()
   buf=io.BytesIO()
   with ZipFile(source) as old,ZipFile(buf,'w',ZIP_DEFLATED) as new:
    for n in old.namelist():
     if n in updates:continue
     b=old.read(n)
     if n=='META-INF/neoforge.mods.toml':
      b=re.sub(rb'(?m)^version="[^"]+"',b'version="'+(ver.encode() if prefix=='sol' else b'1.3.0-beta')+b'"',b)
     new.writestr(n,b)
    for n,b in updates.items():new.writestr(n,b)
   changes[key]=buf.getvalue()
   (out/(jar+'-'+(ver if prefix=='sol' else '1.3.0-beta')+'.jar')).write_bytes(changes[key])
  manifest=json.loads(z.read('manifest.json'));manifest['version']=ver
  manifest['files']=[f for f in manifest['files'] if f['projectID']!=1767458]
  changes['modlist.html']=re.sub(rb'<li><a href="[^"]*/locks-neoforked/[^"]*">[^<]*</a></li>',b'',z.read('modlist.html'))
  assert b'locks-neoforked' not in changes['modlist.html']
  import balance_pack
  balance_pack.patch(manifest,changes,z)
  changes['manifest.json']=json.dumps(manifest,indent=2,ensure_ascii=False).encode()
  target=out/('Throne-Of-Sol-'+ver+'-LOCAL.zip')
  tmp=target.with_suffix('.tmp')
  with ZipFile(tmp,'w',ZIP_DEFLATED,compresslevel=5) as result:
   for n in z.namelist():
    if n in balance_pack.OLD or n in changes or n.startswith((src+'function/arc',src+'structure/arc')):continue
    result.writestr(n,z.read(n))
   for n,b in changes.items():result.writestr(n,b)
  with ZipFile(tmp) as result:
   assert result.testzip() is None
   f={n[len(fn):-11]:result.read(n).decode() for n in result.namelist() if n.startswith(fn) and n.endswith('.mcfunction')}
   for k,v in f.items():
    assert 'sol:arc' not in v,k
    for name in re.findall(r'function sol:([a-z_0-9/]+)',v):assert name in f,(k,name)
   for i in range(8):
    for j in range(3):assert f'sol_device{i}_{j}' in f[f'touch/ans{i}_{j}']
   assert 'sol:battle8' in f['touch/solar']
   for n in result.namelist():
    if n.endswith('.jar'):assert ZipFile(io.BytesIO(result.read(n))).testzip() is None
  tmp.replace(target)
  (out/'HUONG-DAN.md').write_text('# Throne of Sol 1.1.4 beta • Sân chính\n\nImport ZIP LOCAL vào profile riêng. Minecraft 1.21.1, NeoForge 21.1.465, Java 21. Sao lưu thế giới trước khi chuyển bản. Không chép riêng JAR vào gói cũ.\n\nHạ quân canh để mở ba bệ. Thao tác ngay trong sân, không qua Điện Ký Ức. Chỉ cả đội gục mới phải giải lại. Chết khi còn đồng đội vẫn được ghi nhận.\n\n## Đáp án từ trạng thái đầu\n\n'+'\n'.join(f'{i+1}. **{n}** — {a}' for i,(n,a) in enumerate(zip(names,answers)))+'\n',encoding='utf8')
  (out/'SHA256.txt').write_text(hashlib.sha256(target.read_bytes()).hexdigest()+'  '+target.name+'\n')
  print(target,len(f),'functions')
if __name__=='__main__':
 if sys.argv[1:]==['--legacy-resources']:
  work.mkdir(exist_ok=True,parents=True)
  templates()
  arena_source()
  args=(root/'compile.txt').read_text()
  (work/'legacy.args').write_text(args.replace(args.split('"')[1],machine_cp())+' Eclipse/ArenaPlan.java Eclipse/__pycache__/machines6/ArenaDraw.java',encoding='utf8')
  folder=work/'resources/data/sol/structure'
  folder.mkdir(parents=True,exist_ok=True)
  for name in ['main6-drive']+[f'court-{i}' for i in range(9)]:
   shutil.copyfile(root/f'__pycache__/drive6/{name}.nbt',folder/f'{name}.nbt')
 else:build()
