"""Build an upgrade overlay from an existing campaign. Never write to a CurseForge profile."""
import json
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
NAMES = ['Mercurios','Vespera','Ares Varkhan','Jovian','Kronar','Ourion','Nereion','Gaia','Sol-Aureon']
GATES = {4:'Anulus',7:'Typhon',8:'Aethon'}
SHRINES = ['Lò Chuông Câm','Thánh Đường Hơi Độc','Thành Lũy Cờ Rách','Điện Tro Sấm',
           'Lăng Vành Khuyết','Tu Viện Đêm Trắng','Thánh Điện Triều Đen','Đại Điện Rễ Tù']
TOPICS = ['Bóng trên tám bát đồng','Dấu tay trong hổ phách','Triện mẻ trên cầu','Dây sét đứt',
          'Ngày bị xóa','Hai bàn tay dưới băng','Lá thư chưa mở','Mạch nhựa ngược','Tám phù điêu']
def tasks():
    text=(ROOT/'Eclipse/BossRites.java').read_text(encoding='utf8')
    return re.findall('"([^"]+)"',text.split('String[] task={')[1].split('};')[0])

def quest_text():
    lore=tasks()
    result={}
    for i,name in enumerate(NAMES):
        j=i*10
        summon=('Hạ '+GATES[i]+' rồi chạm trụ một lần nữa. ' if i in GATES else '')+'Đánh bại '+name+'. Nếu cả đội gục, ấn vẫn mở.'
        if i==8:
            result['q81']=(TOPICS[i],[lore[16],'Cúi cạnh mỗi phù điêu để ghép dấu tích.',summon])
            continue
        result[f'q{j+4}']=(SHRINES[i],[lore[i],'Cúi cạnh dấu khắc để đọc. Dùng vật thể trong điện, rồi gọi Hộ Vệ ở trụ giữa. Mang chìa về Tu Viện.'])
        result[f'q{j+8}']=('Lời chứng cuối • '+TOPICS[i],['Đọc dấu tích dưới giếng, rồi tìm những vật chứng còn lại trong công trình.'])
        result[f'q{j+9}']=(TOPICS[i],[lore[8+i],'Cúi cạnh dấu khắc để đối chiếu. Đọc lại nhật ký nếu cần.'])
        result[f'q{j+10}']=(name,(['Đọc bia mỗi tầng, kiểm tra vật chứng và tìm thang phía bắc.'] if i in (1,6) else [])+[summon])
    return result

def language(quests):
    text=(quests/'lang/en_us.snbt').read_text(encoding='utf8')
    mapping=quest_text()
    found=set()
    for f in sorted((quests/'chapters').glob('ch0[1-9]_*.snbt')):
        for chunk in re.split(r'^\t\t\{$',f.read_text(encoding='utf8'),flags=re.M):
            q=re.search(r'advancement: "sol:(q\d+)"',chunk)
            key=re.search(r'^\t\t\tid: "([A-F0-9]+)"',chunk,re.M)
            if not q or not key or q[1] not in mapping:continue
            title,lines=mapping[q[1]]
            prefix='quest.'+key[1]+'.'
            for field,pattern,replacement in [('title',r'"[^\n]*"',json.dumps(title,ensure_ascii=False)),
                    ('quest_desc',r'\[[^\]]*\]','[\n'+'\n'.join('\t\t'+json.dumps(line,ensure_ascii=False) for line in lines)+'\n\t]')]:
                text,num=re.subn(re.escape(prefix+field)+r': '+pattern,lambda _:prefix+field+': '+replacement,text)
                if num!=1:raise ValueError((f,key[1],field,num))
            found.add(q[1])
    if found!=mapping.keys():raise ValueError(mapping.keys()-found)
    return text

def main(config):
    fn=config/'paxi/datapacks/eclipse/data/sol/function'
    overlay={}
    def read(k):return (fn/(k+'.mcfunction')).read_text(encoding='utf8')
    def put(k,s):overlay['config/paxi/datapacks/eclipse/data/sol/function/'+k+'.mcfunction']=s.strip()+'\n'
    def msg(t):return 'tellraw @s '+json.dumps(dict(text=t,color='gold'),ensure_ascii=False)
    for i in range(8):
        if 'sol_begin' not in read(f'touch/call{i}'):raise ValueError('Needs campaign with Ritual.java integration')
        # Keep original advancement, witnesses and loot, omit only legacy machine initialization.
        k=f'read{i}_2'
        put(k,'\n'.join(l for l in read(k).splitlines() if 'function sol:device/' not in l)+'\n'+msg(tasks()[i+8]))
        for j in range(3):
            put(f'touch/ans{i}_{j}',msg('Bệ đã nguội. Hãy xem các dấu khắc và mở nhật ký.'))
        if i in (1,6):
            for j in range(3):
                key=f'shaft/floor{i}_{j}'
                if 'tp @s' in read(key):raise ValueError('Physical stairs required')
                for k in (key,f'touch/help{i}_{j}'):
                    put(k,msg('Đối chiếu bia ở đầu hành lang với vật chứng trong hai cánh.'))
                # Returning saves retain old interactions. A new run needs the server proof as well.
        key='unlock'+str(i)
        put(key,'\n'.join(l for l in read(key).splitlines() if not l.startswith('tellraw '))+'\n'+msg(
            'Hãy xuống thang bên miệng hầm.' if i in (1,6) else 'Đã mở phong ấn. Chạm trụ phía bắc để triệu hồi.'))
    put('touch/drill',msg('Đối chiếu dấu triện trên hai bản quân lệnh.'))
    for i,gate in GATES.items():
        k=f'crown/key{i}'
        lines=read(k).splitlines()
        put(k,'\n'.join(l for l in lines if not l.startswith('tellraw ') or not any(w in l for w in ('Obsidilith','Void Blossom','Umvuthi','Ignis','Leviathan','Ancient Remnant')))+'\n'+msg(gate+' đã ngã xuống. Chạm lại trụ để gọi '+NAMES[i]+'.'))
    overlay['config/ftbquests/quests/lang/en_us.snbt']=language(config/'ftbquests/quests')
    out=ROOT/'dist/SOL-Rituals-campaign-overlay.zip'
    with zipfile.ZipFile(out,'w',compression=zipfile.ZIP_DEFLATED) as z:
        for n,body in overlay.items():z.writestr(n,body.encode('utf8'))
    print(out,len(overlay),'configuration files')
if __name__=='__main__':
    main(Path(sys.argv[1]))
