"""Verify the Minecraft loot probe, then compare shipped and tested jars."""
from release119 import work,jar,dest
import re,zipfile,json
log=(work/'qa/client.log').read_text(errors='ignore')
assert 'LOOT119 seen=128 missing=[]' in log and 'BAD118' not in log
rows={}
for line in log.splitlines():
 if not line.startswith('LOOT119 ') or ' hits=' not in line:continue
 k=line.split()[1]
 rows[k]=tuple(map(int,re.findall('[0-9]+',line.split('hits=')[1])))
assert len(rows)==24,len(rows)
lines=['# Throne of Sol 1.1.9 • Kiểm thử rương','',
'Đã chạy 4.000 lượt mỗi bảng trên thế giới thử riêng với Minecraft 1.21.1, NeoForge, Create, PneumaticCraft và Lootr. Mỗi chồng là một mục trong danh sách trước khi Minecraft chia vào ô. Tỉ lệ đo đếm cả vật phẩm có cùng mã được mod khác thêm vào. Sáu bảng Conquest dùng để đo riêng lượt SOL.',
'','| Bảng | Có trang bị trong danh mục | Số chồng | Số món trang bị tối đa |','|---|---:|---:|---:|']
for k,row in rows.items():
 h,m,o,*rest=row
 ranks=rest[:6]
 low,high,cap,dup,pipe,part,machine,device,metal,keys=rest[6:]
 if k.startswith('sol:conquest/'):
  i=int(k[-1])-1
  assert abs(h/40-[15,25,35,50,60,70][i])<2.5,(k,row)
  assert (low,high,cap)==[(5,7,1),(7,9,1),(9,12,2),(12,15,2),(15,19,3),(19,23,4)][i]
  assert dup==0 and o==4000
  if i<2:assert m==0
  if i>=4:assert ranks[0]==0
  if i<4:assert ranks[5]==0
 if k.startswith('soltest:'):
  assert keys==metal==4000,(k,row)
  if 'rewards/' in k or 'blocks/' in k:assert (pipe,part,machine,device,h,low,high)==(8000,4000,4000,4000,0,7,7)
  if k=='soltest:chests/test':assert pipe==machine==0 and 130<part<280 and 300<device<500
  if k.endswith('factory'):assert 4400<pipe<5200
  if k.endswith('mineshaft'):assert 650<pipe<950
 lines.append(f'| {k} | {h} | {low}–{high} | {cap} |')
lines+=['','## Kiểm tra bộ lọc công nghệ','','Mỗi lượt thử có hai ống, một bánh răng, một máy ép, một bình khí, một thỏi kẽm và một chìa khóa. Các số bên dưới là lượng còn lại sau 4.000 lượt.','','| Loại | Ống | Bánh răng | Máy ép | Bình khí | Kẽm | Chìa khóa |','|---|---:|---:|---:|---:|---:|---:|']
for key,row in rows.items():
 if key.startswith('soltest:'):lines.append('| '+key+' | '+' | '.join(map(str,row[-6:]))+' |')
assert jar.read_bytes()==(work/'qa/mods/solrpg.jar').read_bytes()==(dest/'solrpg.jar').read_bytes()
for name in ['CurseForge','Update']:
 with zipfile.ZipFile(next(dest.glob('*'+name+'.zip'))) as z:
  assert z.testzip() is None and len(z.namelist())==len(set(z.namelist()))
  if name=='CurseForge':assert json.loads(z.read('manifest.json'))['version']=='1.1.9'
  assert z.read(('overrides/' if name=='CurseForge' else '')+'mods/solrpg.jar')==jar.read_bytes()
with zipfile.ZipFile(jar) as z:
 assert z.testzip() is None and 'sol/mixin/ChestRoll.class' in z.namelist()
 assert 'data/solrpg/loot_modifiers/expedition_gear.json' not in z.namelist()
(dest/'Kiem-thu-1.1.9.md').write_text(chr(10).join(lines),encoding="utf-8")
print('Verified 96,000 rolls and both packages')
