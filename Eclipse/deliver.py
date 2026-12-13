from pathlib import Path as P
import zipfile as z,hashlib,json,shutil,sys
r=P('Eclipse')
out=r/'Ban-giao-090'
out.mkdir(exist_ok=True)
def bundle(name,pairs):
 with z.ZipFile(out/name,'w',z.ZIP_DEFLATED,compresslevel=7) as f:
  for a,b in pairs:f.write(a,b)
 with z.ZipFile(out/name) as f:assert not f.testzip()
def tree(a):return [(p,p.relative_to(a).as_posix()) for p in a.rglob('*') if p.is_file()]
d=r/'dist'
shutil.copy(r/'Play.md',out/'Huong-dan.md')
shutil.copy(r/'Play.md',d/'overrides/Huong-dan.md')
bundle('Thai-Duong-090.zip',tree(d))
(r/'compile.example.txt').write_text((r/'compile.txt').read_text().replace(P.cwd().as_posix(),'<PROJECT>').replace(P.home().as_posix(),'<HOME>'))
files=['compile.example.txt','Nguon.md','Sol.java','Panel.java','forge.py','hall.py','monuments.py','vista.py','relief.py','medals.py','check09.py','sim.py','assemble.ps1','Play.md']
bundle('Ma-nguon.zip',[(r/p,'Eclipse/'+p) for p in files]+[(a,'Eclipse/pack/'+b) for a,b in tree(r/'pack') if not b.endswith('.jar') or b.endswith('/solrpg.jar')]+[(a,'Eclipse/bin/'+b) for a,b in tree(r/'bin') if not b.endswith('.class')]+[(P('manifest.json'),'manifest.json')])
mods=sorted(p.name for p in (r/'Test/mods').glob('*.jar') if p.name!='probe.jar')
(out/'Phien-ban.md').write_text('# Minecraft Java 1.21.1 • NeoForge 21.1.265 • Java 21\n\nThe Awakening 1.25.11 • Project 1565092 • [File 10179623](https://www.curseforge.com/minecraft/mc-mods/the-awakening/files/10179623)\n\nSolRPG 0.9.0 được đóng gói cùng 15 mục của manifest. Danh sách JAR trong client thử, bỏ qua mod kiểm thử.\n\n'+'\n'.join('- '+m for m in mods)+'\n\nCấu hình nằm trong overrides/config của ZIP import. Paxi nạp datapack eclipse, FTB Quests nạp eclip.snbt. sol-step.txt đặt 5.\n',encoding='utf8')
if 'base' in sys.argv:quit()
views=[
 ('Tu viện','Bản đồ tám hành tinh','#ffc452','abbey'),
 ('Sao Thủy','Pháo đài Nhật thực','#fd7336','thuy'),
 ('Sao Kim','Vườn kính địa nhiệt','#d5b440','kim'),
 ('Sao Hỏa','Hào thành Gió đỏ','#ff744c','hoa'),
 ('Sao Mộc','Lò sấm và cuộn thu sét','#cb8fed','moc'),
 ('Sao Thổ','Đại điện Vành Đai','#efa8cd','tho'),
 ('Sao Thiên Vương','Điện Cực Quang','#96e4ff','bang'),
 ('Sao Hải Vương','Thư khố triều đen','#7977ff','hai'),
 ('Trái Đất','Thánh đường rễ cổ','#80ce85','overworld'),
 ('Mặt Trời','Cung Nhật Miện','#ff613d','nhat')]
shots=sorted(p for p in (r/'Test/screenshots').glob('*.png') if p.name>='2026-12-13_10.50.57.png')
def old(t):return r/'Test/screenshots'/('2026-12-13_10.'+t+'.png')
assert len(shots)==31,len(shots)
shots=[shots[20],shots[1],shots[21]]+sum(([shots[i*2],shots[i*2+1],shots[21+i]] for i in range(1,10)),[])
assert len(set(shots))==30
folder=out/'Anh';folder.mkdir(exist_ok=True)
data=[]
for j,(name,detail,color,key) in enumerate(views):
 paths=[]
 for q in range(3):
  p=folder/f'{j:02}-{key}-{q+1}.png'
  shutil.copy(shots[j*3+q],p)
  paths.append('Anh/'+p.name)
 data.append([name,detail,color,paths])
(out/'Thu-vien.html').write_text((r/'gallery.html').read_text(encoding='utf8').replace('DATASET',json.dumps(data,ensure_ascii=False)),encoding='utf8')
for i,t in enumerate(['40.31','40.35','40.37','40.39','44.44','44.46','44.47','45.22','45.26','44.34']):
 shutil.copy(old(t),folder/('phu-%02d.png'%i))
bundle('Anh-client.zip',[(out/'Thu-vien.html','Thu-vien.html')]+[(p,'Anh/'+name) for p,name in tree(folder)])
w=r/'Test/config/worldedit/schematics'
schems=[w/(key+'092'+'.schem') for *_,key in views]+[w/'solar092.schem']
bundle('WorldEdit.zip',[(f,f.name) for f in schems])
(out/'SHA256.txt').write_text('\n'.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name for p in sorted(out.glob('*.zip'))))
print([(p.name,p.stat().st_size) for p in out.glob('*.zip')])


