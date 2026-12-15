# Story compilation. Keep each conditional branch as a separate function:
# execute ... run only guards ONE command, never a multi-line dialogue.
book=(R.parent/'COT-TRUYEN.md').read_text(encoding='utf-8-sig')
chapters=re.split(r'^### CHƯƠNG \d+ · ',book,flags=re.M)[1:]
chapters[-1],sun=chapters[-1].split('# PHẦN V.')
assert len(chapters)==8
def quote(mark,src=book):
 lines=src.splitlines()
 for j,row in enumerate(lines):
  if mark in row:
   vals=re.findall(r'"([^"]+)"',row) or (re.findall(r'"([^"]+)"',lines[j+1]) if j+1<len(lines) else [])
   if vals:return vals[-1].replace('*','').strip()
 assert False,mark
def line(key):return quote('['+key+']')
def say(s,who='',color='gold'):
 return 'tellraw @s '+js(dict(text=(who+' • ' if who else '')+s,color=color))+'\n'
def button(items):
 return 'tellraw @s '+js(['']+[dict(text='['+label+'] ',color=c,clickEvent=dict(action='run_command',value='/trigger solstory set '+str(n))) for n,label,c in items])+'\n'
def stage(r):return 'if score @s td matches '+str(r)
def done(n):return stage(str(n)+'..')
def adv(k):return 'if entity @s[advancements={sol:'+k+'=true}]'
def append(k,s):fn(k,get98(k).rstrip()+'\n'+s)
def cut(k):
 return ''.join(l+'\n' for l in get98(k).splitlines() if not l.startswith('tellraw @s '))
def speak(who,s):
 return 'dialogue '+('Dan_Duong' if who=='Dẫn_Đường' else who)+' '+s+'\n'+say(s,who.replace('_',' '))
def npc(key):
 who={'DD':'Dẫn Đường','AU':'Aurelius','KA':'Kael'}[key.split('-')[0]]
 return speak(who.replace(' ','_'),line('NPC-'+key))
# Replace vanilla villager Guide & Ghost with Dark-Fantasy armored Easy NPC humanoids
guide_nbt = '{Tags:["guide_actor","df_npc","astra_npc"],VariantType:"PROFESSOR_01",NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,CustomName:\'{"text":"Hộ Vệ Dẫn Đường","color":"gold"}\',CustomNameVisible:1b,ArmorItems:[{id:"fantasy_armor:sunset_wings_boots",count:1},{id:"fantasy_armor:sunset_wings_leggings",count:1},{id:"fantasy_armor:sunset_wings_chestplate",count:1},{id:"fantasy_armor:sunset_wings_helmet",count:1}],HandItems:[{id:"minecraft:ochre_froglight",count:1},{id:"minecraft:bell",count:1}]}'
ghost_nbt = '{Tags:["ghost","df_npc","astra_npc"],VariantType:"PROFESSOR_01",NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,CustomName:\'{"text":"Bóng cũ","color":"aqua"}\',CustomNameVisible:1b,ArmorItems:[{id:"fantasy_armor:evening_ghost_boots",count:1},{id:"fantasy_armor:evening_ghost_leggings",count:1},{id:"fantasy_armor:evening_ghost_chestplate",count:1},{id:"fantasy_armor:evening_ghost_helmet",count:1}],HandItems:[{id:"minecraft:soul_lantern",count:1},{id:"minecraft:air",count:1}]}'

hub_src = get98('build/hub')
hub_src = re.sub(r'summon villager ~ ~1 ~-4 \{[^\n]+\}', 'summon easy_npc:humanoid ~ ~1 ~-4 ' + guide_nbt, hub_src)
fn('build/hub', hub_src)

solar_src = get98('build/solarhub')
solar_src = re.sub(r'summon villager ~ ~1 ~-4 \{[^\n]+\}', 'summon easy_npc:humanoid ~ ~1 ~-4 ' + ghost_nbt, solar_src)
fn('build/solarhub', solar_src)

sec=get98('second')+'''execute in sol:tuvien as @e[type=minecraft:villager,tag=guide_actor] run kill @s
execute in sol:tuvien as @e[tag=guide_actor,tag=!df_npc] run kill @s
execute in sol:tuvien at @e[tag=hub,limit=1] if entity @a[distance=..26] if loaded ~0 ~1 ~-4 unless entity @e[tag=guide_actor,distance=..30] run summon easy_npc:humanoid ~0 ~1 ~-4 ''' + guide_nbt + '''
execute in sol:tuvien as @e[tag=guide_actor] at @s if entity @p[distance=..10] run tp @s ~ ~ ~ facing entity @p eyes
execute in sol:tuvien at @e[tag=hub,limit=1] if entity @a[distance=..64] unless entity @a[distance=..128,scores={td=..79}] run effect give @e[tag=guide_actor,distance=..9] invisibility 3 0 true
'''
fn('story/menu','tag @s add heard99\n')
# At td 80 only the ghost remains in the solar abbey.

answer=''
def branch(num,cond,body):
 global answer
 k='story/talk_'+str(num)+'_'+str(answer.count('\n'))
 fn(k,body+'function sol:story/menu')
 answer+=run('if score @s solstory matches '+str(num)+' '+cond,'function sol:'+k)
for i in range(8):
 branch(1,stage(f'{10*i}..{10*i+9}'),npc('DD-C'+str(i)))
for i in range(9):
 branch(2,stage(f'{10*i}..{min(80,10*i+9)}'),say(names[i]+' • '+names99[i]+' giữ ấn. Chạm bệ lần nữa để gọi '+roster[i][1]+'. '+roster[i][-1]))
for n,r,key in [(3,'..49','KA-C0'),(3,'50..59','KA-ACT2'),(3,'60..80','KA-ACT3'),(3,'81..','KA-END'),(7,'..9','AU-C0'),(7,'10..59','AU-ACT1'),(7,'60..69','AU-C6'),(7,'70..79','AU-C7'),(7,'81..','AU-END'),(5,'40..79','AU-ACT2')]:
 branch(n,stage(r),npc(key))
branch(4,stage('40..79'),say('Ông đang rút lửa giết các hành tinh phải không?','Lữ hành','aqua')+npc('DD-CONFRONT1'))
fn('story/answer',answer)
vow=advance(1)+'execute unless entity @s[tag=starter_kit] run function sol:starter_kit\n'+npc('DD-C0')
for row in re.findall(r'^\| [1-9] \| \*\*.*',book,re.M):
 race=int(row[2]);home=int(re.search(r'Chương (\d)',row)[1])-1
 pledge,echo=re.findall(r'"([^"]+)"',row)[-2:]
 cond=f'if score @s race matches {race}'
 vow+=run(cond,say(pledge,'Dẫn Đường').strip())
 append('arrive'+str(home),run(cond,say(echo,'Tiếng vọng','aqua').strip()))
fn('vow',vow+say('Mở Sổ Hành Hương chọn vũ khí rồi dùng Đá Dịch Chuyển xuống Hạ Giới gặp Thầy Kael.'))
index=say('Hồi Âm • Chọn nơi đã đi qua','Aurelius')
archive=''
def page(num,cond,body):
 global archive
 k='story/page_'+str(num)
 fn(k,body+button([(6,'Mục lục','gray')]))
 archive+=run('if score @s solstory matches '+str(num)+' '+cond,'function sol:'+k)
def entry(num,label,cond,body):
 global index
 index+=run(cond,button([(num,label,'aqua')]).strip())
 page(num,cond,body)
entry(10,'Lời thề',done(1),say(line('NPC-DD-C0'),'Dẫn Đường')+say(line('NPC-AU-C0'),'Aurelius'))
for n,key,at_td,label in [(12,'KA-C0',1,'Bàn tập'),(13,'AU-ACT1',10,'Sổ cũ'),(14,'KA-ACT2',50,'Dấu trên khiên'),(15,'AU-C6',60,'Tám bệ cổng'),(16,'KA-ACT3',60,'Lời dặn của Kael'),(17,'AU-C7',70,'Chiếc neo cuối')]:
 who='Kael' if key.startswith('KA') else 'Aurelius'
 entry(n,label,done(at_td),say(line('NPC-'+key),who))
entry(11,'Nét chữ',done(40),say(line('NPC-AU-ACT2'),'Aurelius')+say(line('NPC-DD-CONFRONT1'),'Dẫn Đường'))
for i,ch in enumerate(chapters):
 b=i*10;dim=dims[i];num=i+1
 testimony=line(f'TESTIMONY-{num:02}')
 msg=line(f'SIDE-{num:02}')
 pb_entry('thu_cua_mien',f'thu_{num}',f'Thư {num} • '+names[i],'minecraft:paper',[dict(type='patchouli:text',text=msg)],'side'+str(i),i)
 fn('side'+str(i),cut('side'+str(i))+say(msg,'','aqua'))
 append('found'+str(i),say(line(f'KEY-{num:02}'),'Bia đá'))
 call='touch/call'+str(i)
 original=get98(call).strip()
 condition,spawncmd=original.split(' run summon ',1)
 fn('story/warden'+str(i),'summon '+spawncmd+'\n'+say(quote('Thoại xuất hiện:',ch)))
 fn(call,condition+' run function sol:story/warden'+str(i))
 append('won'+str(i),say(quote('Thoại khi gục:',ch)))
 append('relic'+str(i),say(quote('Cổ vật nhánh phụ',ch)))
 record=say(names[i],'Hồi Âm')
 for j in range(3):
  key=f's{i}_{j}';raw=line(f'P{num}-CLUE-{j+1}')
  if j==2:
   if i==3:
    raw,hint=raw.split(': ',1)
    hint=hint[0].upper()+hint[1:]
   else:raw,hint=raw.split('. ',1)
   raw+='.'
   hint=hint.replace('mở lối xuống hầm sâu','mở lối vào điện')
   k=f'read{i}_2'
   fn(k,cut(k))
   sec+=run(f'as @a[scores={{td={b+8}}},tag=!hint{i}] at @s if dimension {dim} if entity @e[tag=ans{i}_1,distance=..13]',f'function sol:story/device{i}')
   fn(f'story/device{i}',f'tag @s add hint{i}\n'+say(hint,'Bệ điều khiển','aqua'))
   sec+=run(f'as @a[tag=hint{i}] at @s unless entity @e[tag=ans{i}_1,distance=..16]',f'tag @s remove hint{i}')
  fn('touch/'+key,run(f'if dimension {dim} '+stage(b+5+j),f'function sol:read{i}_{j}')+run(done(b+6+j),tell(raw))+run(stage('..'+str(b+4+j)),tell('Còn thiếu lời phía trước.')))
  record+=run(done(b+6+j),tell(raw))
 record+=run(adv('side'+str(i)),button([(30+i,'Thư của Miên','aqua')]).strip())
 record+=run(done(b+10),button([(40+i,'Lời chứng','yellow'),(50+i,'Dẫn Đường','gold')]).strip())
 entry(20+i,names[i],done(b+5),record)
 page(30+i,adv('side'+str(i)),say(msg,'','aqua'))
 page(40+i,done(b+10),say(testimony,'','aqua'))
 page(50+i,done(b+10),say(line('NPC-DD-C'+str(num)),'Dẫn Đường'))
 result=cut('victory'+str(i))+say(testimony,'','aqua')+button([(40+i,'Đọc lại lời chứng','gold')])
 if i==7:result+=npc('DD-C8')
 fn('victory'+str(i),result)

for i,ch in enumerate(chapters+[sun]):
 if i<8:
  lines=[quote(k,ch) for k in ('*Xuất hiện:','*Bị hạ:','**Phase 1 (','**Phase 2 (')]
 else:
  lines=[quote('Thoại xuất hiện:',sun),quote('Thoại khi gục:',sun),line('BOSS-SUN-P1'),line('BOSS-SUN-P2')]
 for role,phrase in zip(('mini','key','king','wave'),lines):
  cmd=say(phrase)
  if role=='wave':cmd='execute as @a[distance=..64] run '+cmd
  append('crown/'+role+str(i),cmd)
fn('crown/sun_p3','tag @s add sun_p3\nexecute as @a[distance=..64] run '+say(line('BOSS-SUN-P3'),'','red'))
fn('pulse8',get98('pulse8').replace('..320','..416')+run('if score @s bell matches 1..192 unless entity @s[tag=sun_p3]','function sol:crown/sun_p3'))
ghost=say(line('NPC-GHOST-C9'),'Bóng Cũ','aqua')
fn('touch/ghost',run(done(80),ghost.strip()))
entry(60,'Bóng Cũ',done(80),ghost)
for j in range(4):
 s=say(line('SUN-ECHO-'+str(j+1)),'','light_purple')
 fn('story/echo'+str(j),f'tag @s add echo99_{j}\ntag @s add sol_echo5_{j}\n'+s)
 fn(f'touch/s8_{j}',run('if dimension sol:nhat '+done(80),f'function sol:story/echo{j}'))
 entry(61+j,'Vọng âm '+str(j+1),f'if entity @s[tag=echo99_{j}]',s)
end=say(line('BOSS-SUN-END'))+say(line('ENDING-MAIN'),'','aqua')
entry(70,'Bình Minh Tự Do',done(81),end)
fn('victory8',cut('victory8')+end+button([(6,'Hồi Âm','aqua')]))
letters=done(81)+' if entity @s[advancements={'+','.join(f'sol:side{i}=true' for i in range(8))+'}]'
entry(71,'Mẩu giấy của Miên',letters,say(line('ENDING-MIEN'),'','aqua'))
# Keep the chat index within the ten visible lines even at the end.
groups=['','', '']
for row in index.splitlines()[1:]:
 n=int(re.search(r'solstory set (\d+)',row)[1])
 groups[0 if n<20 else 1 if n<60 else 2]+=row+'\n'
for j,title in enumerate(['Tu Viện','Tám hành tinh','Đài Thiêu Nhật']):
 page(8+j if j<2 else 18,done(1 if j<2 else 80),groups[j])
fn('story/index',say('Hồi Âm • Chọn một mục')+button([(8,'Tu Viện','gold'),(9,'Tám hành tinh','aqua')])+run(done(80),button([(18,'Đài Thiêu Nhật','red')]).strip()))
fn('story/archive',archive)
fn('touch/archive','function sol:story/index\n'+''.join(run(stage(10*(i+1)),f'function sol:next{i}') for i in range(7)))
fn('second',sec)
append('tick','''execute as @a[scores={solstory=1..5}] at @s if dimension sol:tuvien if entity @e[tag=hub,distance=..14] run function sol:story/answer
execute as @a[scores={solstory=7}] at @s if dimension sol:tuvien if entity @e[tag=hub,distance=..14] run function sol:story/answer
execute as @a[scores={solstory=6}] run function sol:story/index
execute as @a[scores={solstory=8..71}] run function sol:story/archive
scoreboard players reset @a[scores={solstory=..-1}] solstory
scoreboard players reset @a[scores={solstory=1..}] solstory
scoreboard players enable @a solstory''')

exec((R/'music99.py').read_text(encoding='utf8'))



