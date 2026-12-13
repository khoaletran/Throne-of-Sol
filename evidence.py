from pathlib import Path as P
import re,shutil
ev=P('Ban-giao/Minh-chung')
ev.mkdir(exist_ok=True)
for t,n in [('08.49.48','Tu-vien'),('08.50.03','Cot-lua'),('08.46.04','Overseer'),('08.44.33','An')]:
 shutil.copyfile('Lab/screenshots/2026-12-13_'+t+'.png',ev/(n+'.png'))
with (ev/'Kiem-tra.txt').open('w',encoding='utf8') as dst:
 for file in ['qa1.log','qa2.log','qa3.log','Lab/logs/latest.log']:
  print('\n'+file,file=dst)
  for line in P(file).read_text(encoding='utf8',errors='replace').splitlines():
   if re.search(r'Loaded 1 chapter groups|#ready has|Marker has the following|MercuryLab has \d+ \[td\]|Cửa còn khóa|Chìa đã|Thiếu dấu|Âm rỗng|Hộ Vệ •|I • Ta|Trú dưới|Ghi sổ|Khuôn nứt|Người câm|Bà giữ|Mẹ ơi|Tìm trụ|Ấn chỉ|Max Health for|Applied .*damage to|following entity data: .*(tdseal|sophisticatedbackpacks:backpack|sol:thuy|minecraft:overworld)|Found 1 matching|MercuryLab was killed|\[nav\]:|\[td\]:|blocks affected',line) and 'C:\\' not in line:print(line,file=dst)
 for file in ['qa3out.log','Lab/out.log']:
  for line in P(file).read_text(errors='replace').splitlines():
   if line.startswith(('PROBE claim','PROBE close','PROBE drop','CLICK (','PROBE respawn')):print(line,file=dst)
shutil.copyfile('Lab/saves/BellWorks/ftbquests/00000000-0000-4000-8000-000000000001.snbt',ev/'FTB-lab.snbt')

