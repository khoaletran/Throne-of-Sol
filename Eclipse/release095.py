from pathlib import Path as P
import zipfile,json,shutil,re,subprocess,sys,hashlib
r=P('Eclipse')
d=r/'dist095'
o=r/'Ban-giao-095'
o.mkdir(exist_ok=True)
t=r/'Test095'
def bundle(name,files):
 with zipfile.ZipFile(o/name,'w',zipfile.ZIP_DEFLATED,compresslevel=7) as f:
  for file,arc in files:f.write(file,arc)
 with zipfile.ZipFile(o/name) as f:
  assert not f.testzip()
  print(name,len(f.namelist()),(o/name).stat().st_size)
def tree(base):
 return [(p,p.relative_to(base).as_posix()) for p in sorted(base.rglob('*')) if p.is_file()]
doc=(r/'Play.md').read_text(encoding='utf8').replace('0.9.1','0.9.5').replace('091.zip','095.zip').replace('Cảnh báo môi trường sẽ hết tích lũy khi tìm được mái.','Chỉ Sao Thủy dùng bóng râm để xóa nhiệt.').replace('chọn đúng bệ','vận hành ba bệ').replace('Vỏ xoắn trên biển','Trạm gió và giếng áp suất')
doc=doc.replace('## Các nhánh khám phá',(r/'Guide095.md').read_text(encoding='utf8')+'\n## Các nhánh khám phá')
(o/'Huong-dan.md').write_text(doc,encoding='utf8')
shutil.copy(o/'Huong-dan.md',d/'overrides/Huong-dan.md')
bundle('Thai-Duong-095.zip',tree(d))
log=subprocess.check_output([sys.executable,'Eclipse/audit95.py'],text=True)
assert 'pending' not in log,log
raw=(t/'logs/latest.log').read_text(encoding='utf8',errors='replace')
scores=re.findall(r'has (\d+) \[td\]',raw)
assert scores[-8:]==[str(i*10+9) for i in range(8)],scores
assert not re.search(r'Failed to load function sol:',raw)
(o/'Kiem-thu.txt').write_text(log+'\nMinecraft 1.21.1 / NeoForge 21.1.265 • Một world thử riêng.\nĐiểm td sau khi gọi hàm xử lý ba bệ trong game: '+', '.join(scores[-8:])+'.\nĐã nạp 101 nhiệm vụ FTB. Chưa chơi trọn Survival. Đường đi ước tính từ khối trong schematic, không mô phỏng đầy đủ va chạm, quái hoặc sát thương. Thử Hải Vương bằng cách đặt nhịp gió trước từng lần bấm. Client có cảnh báo kết nối web của Epic Fight.\n',encoding='utf8')
keys='abbey thuy kim hoa moc tho bang hai overworld nhat'.split()
names=['Tu viện Hệ Mặt Trời','Sao Thủy','Sao Kim','Sao Hỏa','Sao Mộc','Sao Thổ','Sao Thiên Vương','Sao Hải Vương','Trái Đất','Mặt Trời']
bundle('WorldEdit-095.zip',[(t/'config/worldedit/schematics'/(key+('095' if key in ('abbey','nhat') else '095b')+'.schem'),key+'095.schem') for key in keys])
shots=sorted((t/'screenshots').glob('*.png'))
assert len(shots)>=65,len(shots)
groups=[[45,1,46,47],[28,4,48,49],[30,31,7,50],[32,33,52,53],[35,34,54,55],[36,37,56,57],[38,39,58,59],[40,42,60,61],[64,43,62,63],[27,26]]
gallery=o/'Anh'
gallery.mkdir(exist_ok=True)
html="""<!doctype html><html lang="vi"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Nhật thực • 0.9.5</title><style>body{background:#12141b;color:#f8eedb;margin:5vw;font:17px/1.6 system-ui}h1,h2{font-family:Georgia;font-weight:normal}h1{font-size:clamp(38px,6vw,90px);margin:0}h2{font-size:31px;margin:32px 0 10px}small,a{color:#efbc73}section{display:grid;grid-template-columns:1fr 1fr;gap:12px}img{width:100%;display:block}nav a{margin-right:20px}@media(max-width:780px){section{display:block}img{margin-bottom:10px}}</style><small>THÁI DƯƠNG &nbsp; / &nbsp; 0.9.5 ALPHA</small><h1>Nhật thực</h1>Ảnh chụp Minecraft Java 1.21.1 trong thế giới thử. Chọn ảnh để xem ở kích thước gốc.<nav>"""
html+=''.join(f'<a href="#{k}">{n}</a>' for k,n in zip(keys,names))+'</nav>'
for k,n,ids in zip(keys,names,groups):
 html+=f'<h2 id="{k}">{n}</h2><section>'
 for j,idx in enumerate(ids):
  dest=f'Anh/{k}-{j+1}.png'
  shutil.copy(shots[idx],o/dest)
  html+=f'<a href="{dest}"><img loading="lazy" alt="{n} {j+1}" src="{dest}"></a>'
 html+='</section>'
(o/'Thu-vien.html').write_text(html,encoding='utf8')
(o/'SHA256.txt').write_text(''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+'\n' for p in sorted(o.glob('*.zip'))))


