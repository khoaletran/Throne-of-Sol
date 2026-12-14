"""Final pass for the 0.9.9 quest-only interface and the existing quest data."""
import json,re,shutil
from pathlib import Path

def apply(out):
    config=out/'overrides/config'
    root=config/'paxi/datapacks/eclipse/data/sol/function'
    sidebar=Path(__file__).with_name('quest-sidebar.snbt')
    shutil.copyfile(sidebar,config/'ftblibrary-client.snbt')
    way=config/'waystones-common.toml'
    way.write_text(re.sub(r'spawnInVillages = "[A-Z]+"','spawnInVillages = "DISABLED"',way.read_text('utf8')),'utf8')
    for key in ['start','setup','load']:
        path=root/(key+'.mcfunction')
        data=path.read_text('utf8').replace('if score #rlanding td matches 1 ','')
        data=''.join(row for row in data.splitlines(True) if '#rlanding' not in row and row.strip()!='function sol:abbey97')
        path.write_text(data,'utf8')
    # Preserve all original discovery conditions when moving chat pages to the journal.
    entries=[]
    for rule in (root/'story/archive.mcfunction').read_text('utf8').splitlines():
        if 'run function sol:story/page_' not in rule:continue
        page=root/(rule.split('sol:')[-1]+'.mcfunction')
        for row in page.read_text('utf8').splitlines():
            if 'tellraw @s {' not in row:continue
            cond=rule+' '+row.split('tellraw')[0]
            stage=max([0]+list(map(int,re.findall(r'@s td matches (\d+)',cond))))
            bits=sum(1<<int(i) for i in set(re.findall(r'sol:side(\d)=true',cond)))
            for i in set(re.findall(r'tag=echo99_(\d)',cond)):bits|=256<<int(i)
            text=json.loads(row.split('tellraw @s ')[-1])['text'].replace('\n',' ')
            if text.startswith('Hồi Âm •'):continue
            entries.append((stage,bits,text))
    assert len(entries)>=48 and sum('Thư của Miên' in t for a,b,t in entries)>=8
    dest=Path(__file__).with_name('resources')/'sol-archive.txt'
    dest.write_text(''.join(f'{a}|{b}|{t}\n' for a,b,t in sorted(entries,key=lambda x:x[0])),'utf8')
    retired=r'leave97|enter97|guide|train|archive|gate[0-7]|last|back'
    for p in root.rglob('*.mcfunction'):
        name=p.relative_to(root).as_posix()[:-11]
        text=p.read_text('utf8')
        if not any(k in text for k in ['trigger','solstory','tdmenu','summon interaction','[K]','land97','sol:touch/','sol:story/index','Bàn tập','Bàn Tập','run_command']) and name not in ['learn','vow','menu','start','touch/ghost']:continue
        rows=text.splitlines()
        remove=set()
        for j,line in enumerate(rows):
            if re.search(r'summon interaction .*Tags:\["('+retired+r')"\]',line):
                remove.add(j)
                if rows[j-1].startswith('summon text_display'):remove.add(j-1)
                if rows[j-2].startswith('setblock ') and rows[j-2].endswith(('lodestone','lectern','smithing_table','gray_stained_glass','chiseled_tuff')):remove.add(j-2)
        result=[]
        for j,line in enumerate(rows):
            if j in remove:continue
            if 'run_command' in line or '/trigger' in line or 'tdmenu' in line:continue
            if name in ('load','tick') and ('solstory' in line or 'enable @a choice' in line):continue
            if name in ('vow','learn','start') and ('tellraw' in line or 'dialogue ' in line):continue
            if name=='tick':line=line.replace('function sol:land97','function sol:abbey97')
            if name=='touch' and re.search(r'tag=('+retired+r'|ghost)\]',line):continue
            if name in ('touch/guide','touch/archive','touch/train','touch/ghost','touch/enter97','touch/leave97','touch/back','menu','story/index','story/answer'):continue
            line=line.replace(' Mất Ấn mở [K] → Tu Viện • NPC.','')
            result.append(line)
        updated='\n'.join(result or ['# Handled by the quest interface.']).rstrip()+'\n'
        if updated!=text:p.write_text(updated,'utf8')
    scan=root/'scan.mcfunction'
    data=scan.read_text('utf8')
    updated=''.join(line for line in data.splitlines(True) if 'run function sol:nav' not in line)
    if updated!=data or not updated:scan.write_text(updated or '# Guided by the HUD.\n','utf8')
    for p in (config/'ftbquests/quests/chapters').glob('*.snbt'):
        text=p.read_text('utf8')
        s=text.replace('Chạm Bàn Tập phía tây','Xuống Làng Hạ giới gặp Kael').replace('từ Kael.','.').replace('Parrying .','Parrying.')
        s=re.sub(r'Dùng bệ Hạ Giới[^"]*','Tại Waystone Tu Viện, chọn Làng Hạ giới rồi dùng Ấn Sao Thủy để tìm phế tích.',s)
        s=re.sub(r'Về bệ X0 Z0[^"]*|Về Tu Viện mở (?:cánh )?cổng[^"]*','Về Tu Viện bằng Waystone. Cầm đúng chìa ở tay chính và nhấn chuột phải vào ổ khóa bệ hành tinh. Nhấn lần nữa để khởi hành.',s)
        s=s.replace('chọn Hạ giới rồi dùng','chọn Làng Hạ giới rồi dùng')
        s=s.replace('Chạm Hộ Vệ Dẫn Đường giữa đại sảnh.', 'Nhấn chuột phải vào Dẫn Đường giữa sảnh. Chọn Lập lời thề.')
        s=re.sub(r'(Về Tu Viện|về Tu Viện)([^"]*?) và nhận Ấn (Sao |cuối cùng)',r'\1\2. Gặp Dẫn Đường và chọn Nhận ấn tiếp theo để lấy Ấn \3',s)
        s=s.replace('Dẫn Đường giữa sảnh (X 0, Z -4).','Dẫn Đường giữa sảnh.')
        if s!=text:p.write_text(s,'utf8')
if __name__=='__main__':
    apply(Path(__file__).parent/'dist099')
