from pathlib import Path
import shutil
r=Path('Eclipse')
t=r/'Test097'
shots=sorted((t/'screenshots').glob('*.png'))
o=r/'Ban-giao-097'
(o/'Anh').mkdir(exist_ok=True)
entries=[
('abbey','Tu viện','Đảo độc lập · sol:tuvien','Từ sân Tu viện, đi về phía nam đến bệ Hạ giới. Nếu trượt khỏi đảo, nhân vật sẽ trở về sân Overworld khi rơi qua Y24.',[106,107],['Sân quỹ đạo','Mặt dưới đảo']),
('bang','Sao Thiên Vương','Cung Tuyết tâm · Y92','Cổng băng mở vào đường hầm xuyên núi. Chuyển ánh sáng giữa hai cực để làm tan hai trụ băng.',[32,33,118,100,101,119],['Sườn núi','Cổng phía nam','Vòm băng','Lòng cung','Bông tuyết sáu nhánh','Hộ Vệ']),
('earth','Trái Đất','Thánh đường Mộc tâm · Y88','Qua vòm lá vào khoảng rỗng trong thân đại thụ. Mở kênh, gieo, tưới và thu hoạch để khôi phục mạch sống.',[110,36,104,111],['Đại thụ','Cổng rễ','Tán lá khảm trong thân cây','Hộ Vệ']),
('thuy','Sao Thủy','Thành Nhật thực · Y80','Đường qua hào dung nham dẫn tới hai gương điều chỉnh bóng râm. Hai dãy tháp bao lấy đấu trường trước vành nhật thực.',[114,70,90,115],['Pháo đài','Cầu vào thành','Vành nhật thực','Hộ Vệ']),
('moc','Sao Mộc','Pháo đài Lôi tích · Y86','Các cuộn đồng và bánh dẫn nằm trên sườn đá. Mỗi lần chạm cột sẽ đảo một nhóm đèn trên mạch thu sét.',[116,68,96,117],['Hệ thu lôi','Chân thành','Tia sét và các dải mây','Hộ Vệ']),
('tho','Sao Thổ','Vương điện Vành đai · Y162','Vành ngoài nối các vườn treo và nhà kính. Căn hai vòng rồi bước vào sân lục giác trên không.',[63,42,98,113],['Quần thể vườn treo','Mặt dưới đảo','Sáu cung trên sàn','Hộ Vệ']),
('hoa','Sao Hỏa','Hạm điện Sa phong · Y171','Ba đôi khinh khí cầu neo quanh sân sa thạch. Khoan băng ngoài giếng rồi đọc thứ tự cờ khi bão bụi lắng.',[108,39,94,109],['Bến khinh khí cầu','Đáy đền treo','Hoa gió và cổng bậc thang','Hộ Vệ']),
('kim','Sao Kim','Địa cung Hổ phách · Y5','Đọc bảng trong mỗi tầng. Nối đúng hai trạm để mở bệ đi xuống. Tầng cuối có van giải áp bên phải lối vào.',[120,49,50,51,92,121],['Sân kính','Y76 · Ống dẫn','Y54 · Bể nén','Y32 · Làm mát','Y5 · Bốn bể nối ống','Hộ Vệ']),
('hai','Sao Hải Vương','Điện Triều thẳm · Y5','Các tầng có cửa đón gió, cột nước và tinh thể. Ở tầng cuối trước điện, chờ đúng nhịp gió để kích hoạt hai viên ngọc.',[53,54,55,56,102,123],['Cửa dưới băng','Y76 · Cửa gió','Y54 · Mực nước','Y32 · Ngọc và nhịp gió','Y5 · Xoáy nước dưới vòm hóa thạch','Hộ Vệ'])]
notes={
 'abbey':'Ảnh mẫu có nhiều lớp sân và chóp mái phía sau. Bản này gom các bệ dịch chuyển về một sân chính để giữ lối đi ngắn.',
 'bang':'Mẫu trải dài trên sườn tuyết. Theo bố trí mới, phần lớn điện nằm sau cổng băng trong núi.',
 'earth':'Mẫu là thánh đường giữa rừng. Ở đây thân cây bao trọn đấu trường, phần vòm và rễ lộ ra ở mặt trước.',
 'thuy':'Bản dựng giữ thành tối màu và ánh hổ phách. Hai bên thềm còn ít tầng mái và cầu đá hơn mẫu.',
 'moc':'Bánh dẫn và cột thu lôi thay cho một phần các dãy tháp phụ của mẫu. Sân giữa để trống cho trận đánh.',
 'tho':'Vành nghiêng và vườn treo bao quanh sân lục giác. Mật độ tháp và phù điêu phía sau còn thấp hơn mẫu.',
 'hoa':'Thư mục không có ảnh Sao Hỏa. Khinh khí cầu, bến neo và hoa gió là thiết kế mới cho điện trên không.',
 'kim':'Thay vì dàn toàn bộ quần thể trên sườn núi lửa, các phòng đồng và bể nhiệt nằm theo chiều sâu dưới sân vào.',
 'hai':'Các lớp đền trong ảnh được chia thành phòng dưới đất. Bể nước, thạch anh tím và vòm xương đánh dấu từng đoạn.'
}
html="""<!doctype html><html lang="vi"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Nhật thực · Điện Hộ Vệ</title>
<style>*{box-sizing:border-box}body{margin:0;background:#10151c;color:#fbf4e6;font:16px/1.55 system-ui}main{max-width:1500px;margin:auto;padding:4vw}h1,h2{font-family:Georgia,serif;font-weight:400;line-height:1.08;margin:12px 0}h1{font-size:clamp(46px,6vw,96px)}h2{font-size:clamp(30px,4vw,60px)}p{max-width:760px;color:#cbd6e3}small,code,a{color:#e6c18a}nav{display:flex;gap:10px 22px;flex-wrap:wrap;border-block:1px solid #3e4856;padding:16px 0;margin:25px 0}article{margin:44px 0 70px;scroll-margin-top:20px}section{display:grid;grid-template-columns:1fr 1fr;gap:22px}figure{margin:0}img{width:100%;display:block;aspect-ratio:16/9;object-fit:contain;background:#080b10}figcaption{color:#c7cfd8;font-size:14px;margin-top:6px}a:hover{color:white}details{margin-top:20px}summary{cursor:pointer;color:#e6c18a}footer{padding:12px 0 30px} @media(max-width:760px){section{display:block}figure{margin-bottom:18px}}</style><main id="top"><small>THÁI DƯƠNG &nbsp; / &nbsp; NHẬT THỰC 0.9.7</small><h1>Điện Hộ Vệ</h1><p>Ảnh chụp trực tiếp trong Minecraft Java. Nhấp ảnh để xem bản gốc. Trong thế giới Creative dựng sẵn, nhập <code>/function sol:temples</code> để đến điện chính hoặc <code>/function sol:tour</code> để thăm 20 khu phụ.</p><nav>"""
html+=''.join(f'<a href="#{e[0]}">{e[1]}</a>' for e in entries)+'</nav>'
for i,(k,name,location,desc,ids,captions) in enumerate(entries,1):
 html+=f'<article id="{k}"><small>{i:02d} &nbsp; / &nbsp; {location}</small><h2>{name}</h2><p>{desc}</p><section>'
 for j,(idx,caption) in enumerate(zip(ids,captions),1):
  dest=f'Anh/{k}-{j}.png'
  shutil.copy(shots[idx],o/dest)
  html+=f'<figure><a href="{dest}"><img src="{dest}" loading="lazy" alt="{name} · {caption}"></a><figcaption>{caption}</figcaption></figure>'
 html+=f'</section><details><summary>Đối chiếu với ảnh mẫu</summary><p>{notes[k]}</p></details></article>'
html+='<footer><a href="#top">Về đầu trang ↑</a></footer></main></html>'
(o/'Thu-vien.html').write_text(html,encoding='utf8')
print('Images:',html.count('<img'))




