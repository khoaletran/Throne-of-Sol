from pathlib import Path
import re,subprocess,sys,zipfile,hashlib,json
r=Path('Eclipse')
o=r/'Ban-giao-097'
log=(r/'Test097/finalQA97.log').read_text(encoding='utf8',errors='replace')
chat={s.rsplit(']',1)[-1].strip() for s in log.splitlines() if '[CHAT]' in s}
checks=['REOPEN_ABBEY_OK','DROP_OK','GATE_OK','OLD_SKY_OK','OLD_DEEP_OK']
checks += [f'{key}_{i}_OK' for i in range(8) for key in ('PUZZLE','KEEPER')]
checks += [f'{key}_{i}_{j}' for i in (1,6) for j in range(3) for key in ('DENIED','PASSED')]
assert not set(checks)-chat,set(checks)-chat
assert '121 quests' in log
proof=[]
for script in ['audit97','checksave97','gallery97']:
 proof.append(subprocess.check_output([sys.executable,str(r/f'{script}.py')],text=True).strip())
for row in (o/'SHA256.txt').read_text().splitlines():
 sha,name=row.split()
 path=o/name
 assert hashlib.sha256(path.read_bytes()).hexdigest()==sha
 with zipfile.ZipFile(path) as f:
  assert f.testzip()==None
  if name.startswith('Thai'):
   assert 'manifest.json' in f.namelist()
   assert f.read('overrides/Huong-dan.md')==(o/'Huong-dan.md').read_bytes()
   assert not any('tdprobe' in p.lower() for p in f.namelist())
   for k in f.namelist():
    if k.endswith('.json'):json.loads(f.read(k).decode('utf-8-sig'))
  if name.startswith('WorldEdit'):assert len(f.namelist())==9
html=(o/'Thu-vien.html').read_text(encoding='utf8')
paths=re.findall(r'<img src="([^"]+)"',html)
assert len(set(paths))==40,len(paths)
for p in paths:assert (o/p).read_bytes().startswith(b'\x89PNG')
report="""THÁI DƯƠNG / NHẬT THỰC 0.9.7 ALPHA
Kết quả thử cục bộ trong Minecraft Java 1.21.1, NeoForge 21.1.265

Bản sao giải nén từ Creative-097.zip, dùng datapack của bộ cài, có công cụ kiểm thử riêng. Công cụ kiểm thử không nằm trong gói phát hành. FTB Quests đã nạp 121 nhiệm vụ.

• Vào thế giới tại Tu viện, rơi khỏi đảo trong Survival về Overworld và dùng cổng quay lại thành công.
• 8/8 câu đố chính chuyển đúng mốc. Kiểm thử đặt mốc bắt đầu và gọi hàm tương tác theo đáp án, có điều khiển nhịp gió.
• Cả 6 tầng thử thách chặn chuyến đi xuống khi chưa giải và cho qua sau khi giải.
• 8/8 lần nhấp bệ gọi Hộ Vệ trong Creative phát hiện boss trong bán kính 34 khối quanh tâm điện.
• 20 khu phụ có đủ 100 điểm tương tác lưu trong thế giới. Thử dịch chuyển trực tiếp đến đảo Sao Thổ và hầm Sao Hải Vương.
• Kiểm tra đường đi bằng lưới khối của mã dựng và bản WorldEdit. Khớp vật liệu ở 1.373 ô trên mỗi sàn, tổng cộng 10.984 ô.
• Ba tệp ZIP đọc được và khớp SHA-256. Thư viện có 40 ảnh gốc trong game.

Giới hạn
Chưa chơi hết chiến dịch Survival, chưa xác minh cân bằng boss, chưa thử nhiều người hoặc cài mới qua ứng dụng CurseForge. Mô phỏng đường đi không thay thế kiểm tra va chạm trong trò chơi. Nhật ký báo Epic Fight không kết nối được máy chủ web của mod. Phiên chơi cục bộ vẫn chạy.

Đối chiếu chỉ số
0 Sao Thủy, 1 Sao Kim, 2 Sao Hỏa, 3 Sao Mộc, 4 Sao Thổ, 5 Sao Thiên Vương, 6 Sao Hải Vương, 7 Trái Đất.
DENIED là phép thử khóa trước khi giải. PASSED là phép thử qua tầng thành công.

"""
(o/'Kiem-thu.txt').write_text(report+'\n'.join(checks+proof)+'\n',encoding='utf-8-sig')
print(len(checks),'in-game checks passed. Verified zip files and gallery.')

