"""Build from the verified Strata session. Run after the game has saved and stopped."""
import zipfile,sys,subprocess,hashlib,shutil,json,io,re
from pathlib import Path
sys.path.insert(0,'.deps')
import nbtlib as n
r=Path('Eclipse')
t=r/'Test096'
d=r/'dist096'
o=r/'Ban-giao-096'
o.mkdir(exist_ok=True)
def bundle(name,pairs):
 p=o/name
 with zipfile.ZipFile(p,'w',zipfile.ZIP_DEFLATED,compresslevel=4) as f:
  for file,arc in pairs:f.write(file,arc)
 check(p)
def check(p):
 with zipfile.ZipFile(p) as f:
  assert not f.testzip()
  assert len(f.namelist())==len(set(f.namelist()))
  print(p.name,len(f.namelist()),p.stat().st_size)
def tree(base):
 return [(p,p.relative_to(base).as_posix()) for p in sorted(base.rglob('*')) if p.is_file()]
def write(path,data):
 path.write_text(data,encoding='utf8')
guide=(r/'Guide096.md').read_text(encoding='utf8')
old=(r/'Ban-giao-095/Huong-dan.md').read_text(encoding='utf8').replace('0.9.5','0.9.6').replace('095.zip','096.zip')
write(o/'Huong-dan.md',guide+'\n\n---\n\n'+old)
shutil.copy(o/'Huong-dan.md',d/'overrides/Huong-dan.md')
bundle('Thai-Duong-096.zip',tree(d))
names=['Sao Thủy','Sao Kim','Sao Hỏa','Sao Mộc','Sao Thổ','Sao Thiên Vương','Sao Hải Vương','Trái Đất','Mặt Trời']
scope={'names':names,'dims':[0]*9,'ow':0}
exec((r/'vertical.py').read_text(encoding='utf8'),scope)
names=scope['realms']
slugs='thuy kim hoa moc tho bang hai earth nhat abbey'.split()
order=[9,6,4,3,0,1,2,5,7,8]
if 'pack' in sys.argv:quit()
log=(t/'tour96.log').read_text(encoding='utf8',errors='replace')
report=subprocess.check_output([sys.executable,'Eclipse/audit96.py'],text=True)
assert 'pending' not in report,report
keys=[s+str(i) for i in order for s in ['sky','deep']]
for k in keys:
 assert f'#{k} has -1 [lift]' in log and 'RETURN_'+k in log,k
for tag in ['TOUR_SKY_OK','TOUR_DEEP_OK','TOUR_HUB_OK']:assert tag in log,tag
assert 'Failed to load function sol:' not in log
assert '121 quests' in log
assert log.count('+1 tinh chất. Nhận quà trong FTB Quests.')>=4
bundle('WorldEdit-20-khu-096.zip',[(t/'config/worldedit/schematics'/(k+('096f.schem' if k.startswith('sky') else '096.schem')),slugs[int(k[-1])]+'-'+k[:-1]+'.schem') for k in keys])
write(o/'Kiem-thu.txt','Minecraft Java 1.21.1 • NeoForge 21.1.265\nWorld Strata, bản sao từ môi trường thử 095. Đã nạp 121 nhiệm vụ.\n20/20 khu có trạng thái dựng xong và quay về đúng marker trong game. Đã kích hoạt hai cánh và nhận thưởng tại 4 khu ở Tu viện và Hải Vương.\nĐã thử lệnh menu tới trời Sao Thổ, ngầm Hải Vương và sân Tu viện.\nĐếm vị trí có thể tới trong mô phỏng lệnh xây và bản sao WorldEdit. Từ bến tới 2 cánh, lõi và bệ về đều có đường. Đây là ước lượng theo ô khối. Probe dùng Creative, Spectator và dịch chuyển để kiểm tra. Chưa chơi hết Survival. Cảnh báo kết nối máy chủ web Epic Fight trong log.\n\n'+report)
shots=sorted(p for p in (t/'screenshots').glob('*.png') if p.name>'2026-12-13_15.00')
assert len(shots)>=45,len(shots)
(o/'Anh').mkdir(exist_ok=True)
def picture(idx,file,cap):
 shutil.copy(shots[idx],o/'Anh'/file)
 return f'<figure><a href="Anh/{file}"><img alt="{cap}" src="Anh/{file}" loading="lazy"></a><figcaption>{cap}</figcaption></figure>'
html="""<!doctype html><html lang="vi"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Nhật thực • Trên trời và lòng đất</title>
<style>*{box-sizing:border-box}body{background:#111520;color:#f0eee6;font:16px/1.55 system-ui;max-width:1420px;margin:auto;padding:4vw}h1,h2{font-weight:500;font-family:Georgia}h1{font-size:clamp(34px,5vw,72px);line-height:1.08;margin:20px 0}h2{font-size:36px;margin:32px 0 12px}a,small{color:#f5bf76}section,header{display:grid;gap:20px;grid-template-columns:1fr 1fr}figure{margin:0}figcaption{padding:6px 0;color:#bed2ed}nav{display:flex;flex-wrap:wrap;gap:18px;border-block:1px solid #363c48;padding:20px 0;margin-top:22px}img{width:100%;display:block}header{align-items:center}.minor{font-size:14px;color:#aebed1}code{color:#ffdc96}@media(max-width:800px){section,header{display:block}}</style>
<header><div><small>THÁI DƯƠNG &nbsp; / &nbsp; 0.9.6 ALPHA</small><h1>Trên trời<br>và lòng đất</h1><p>Quay về hướng bắc tại sân. Chạm bệ kim cương bên trái để lên trời hoặc bệ tím bên phải để xuống ngầm. Bệ trở về nằm sau lưng khi đến nơi.</p><p>Trong world Creative dựng sẵn, nhập <code>/function sol:tour</code> và mở chat để chọn khu.</p><p class="minor">Ảnh chụp trong Minecraft Java. Chọn ảnh để xem kích thước gốc.</p></div>"""
html+=picture(0,'ben.png','Tu viện • Hai bệ cạnh điểm xuất phát')+'</header><nav>'
html+=''.join(f'<a href="#{slugs[i]}">{names[i]}</a>' for i in [9,*range(9)])+'</nav>'
for i in [9,*range(9)]:
 a=1+4*order.index(i)
 html+=f'<h2 id="{slugs[i]}">{names[i]}</h2><section>'
 for j,idx in enumerate([41+order.index(i) if i in order[:4] else a,a+2,a+1,a+3]):
  html+=picture(idx,f'{slugs[i]}-{j+1}.png',[scope['upper'][i],scope['lower'][i],'Lối vào trên trời','Cầu trong lòng đất'][j])
 html+='</section>'
write(o/'Thu-vien.html',html+'</html>')
if 'gallery' in sys.argv:quit()
# No test profile, identity, advancement or client data is included.
base=t/'saves/Strata'
level=n.load(base/'level.dat')
v=level['Data']
v.pop('Player',None)
v['LevelName']=n.String('Nhật thực 096 • Tham quan')
v['GameType']=n.Int(1);v['allowCommands']=n.Byte(1)
v['GameRules']['doDaylightCycle']=n.String('false')
v['DayTime']=n.Long(6000)
s=n.load(base/'data/scoreboard.dat')
scores=s['data']['PlayerScores']
s['data']['PlayerScores']=n.List[n.Compound]([p for p in scores if str(p['Name']).startswith('#')])
saved={str(p['Name']):int(p['Score']) for p in scores if str(p['Objective'])=='lift'}
assert all(saved.get('#'+k)==-1 for k in keys),saved
assert all(saved.get('#dock'+str(i))==1 for i in range(10))
target=o/'The-gioi-Creative-096.zip'
with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=2) as f:
 for path,arc in tree(base):
  top=arc.split('/')[0]
  if top in ('region','entities','poi','dimensions','DIM1','DIM-1') or arc=='data/chunks.dat':
   f.write(path,'Nhat-thuc-096/'+arc)
 for file,arc in [(level,'level.dat'),(s,'data/scoreboard.dat')]:
  data=io.BytesIO()
  file.write(data)
  import gzip
  f.writestr('Nhat-thuc-096/'+arc,gzip.compress(data.getvalue()))
check(target)
with zipfile.ZipFile(target) as f:
 for arc in ['level.dat','data/scoreboard.dat']:n.File.parse(io.BytesIO(gzip.decompress(f.read('Nhat-thuc-096/'+arc))))
write(o/'SHA256.txt',''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+'\n' for p in sorted(o.glob('*.zip'))))


