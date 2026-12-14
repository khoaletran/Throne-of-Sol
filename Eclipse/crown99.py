# Executed by forge.py --crown, after temple and district generation.
mods99={
 'geckolib':(388172,9939003),
 'easy-npc':(559312,10066346),'easy-npc-core':(1308987,10066297),'easy-npc-config-ui':(1214728,10066329),
 'combat-evolution':(1377795,10081971),'epicfight-posture-integration':(1699806,9983207),
 'epicfight-global-stun':(1654577,9089713),'cataclysm-epicfight-stun-compat':(1690660,8855757),
 'mowzies-mobs':(250498,7760267),'mutant-monsters':(852665,7232511),'puzzles-lib':(495476,9331322),
 'bosses-of-mass-destruction-forge':(941573,8448640),'cerbons-api':(955605,6483943),'cloth-config':(348521,10271212),
 'accessories':(938917,9216447),
 'sodium':(394468,6382651),'irisshaders':(455508,6661598),'ferritecore':(429235,7524151),'modernfix':(790626,9861439),'entityculling':(448233,10144400),
 'fancymenu':(367706,10203525),'konkrete':(410295,5453385),'melody':(938643,5453382),
 'patchouli':(306770,7730942),'travelers-titles-neoforge':(1015155,6294123),'cinematic-dialogue':(1763398,9355234),
 'tectonic':(686836,8855043),'tans-huge-trees':(469915,8026658),
 'pandas-falling-trees':(880630,7858908),'pandalib':(975460,8787579),
 'better-village-neoforge':(525480,6593297),'library-ferret-neoforge':(522351,6118136),
 'punchy':(1374153,10142462),'just-zoom':(561885,9325459),'distant-horizons':(508933,10154168)}
links99=''
for slug,(pid,fid) in mods99.items():
 m['files'].append(dict(projectID=pid,fileID=fid,required=True))
 links99+=f'<li><a href="https://www.curseforge.com/minecraft/mc-mods/{slug}/files/{fid}">{slug}</a></li>'
m['version']='0.9.9-alpha'
def mob99(s):
 n,k=s.split('.')
 return dict(c='cataclysm',m='mowziesmobs',b='bosses_of_mass_destruction',u='mutantmonsters',v='minecraft')[n]+':'+k
# boss, encounter name, HP, flanking summons, sky patrol, dungeon patrol, route clue
roster=[
 ('c.the_harbinger','Harbinger • Vệ tinh cháy',400,'c.the_watcher','v.blaze','c.the_prowler','Bám sát chân tháp để tránh tia quét. Mang theo cung khi vệ tinh lên cao.'),
 ('b.gauntlet','Nether Gauntlet • Quả đấm địa nhiệt',450,'v.magma_cube','c.ignited_berserker','c.ignited_revenant','Giữ lối ra phía nam trống. Khi cánh tay lao tới, né sang một bên.'),
 ('m.ferrous_wroughtnaut','Wroughtnaut • Thiết giáp sa mạc',96,'v.husk','v.pillager','c.kobolediator','Chờ cú bổ nặng ghim xuống đất rồi vòng ra sau đánh vào lưng.'),
 ('b.lich','Night Lich • Chủ nhân mắt bão',460,'v.breeze','m.naga','c.the_watcher','Mang cung và nhiều tên. Dịch chuyển ngang khi thấy sao chổi.'),
 ('b.obsidilith','Obsidilith • Trụ vành đai',500,'v.shulker','v.vex','u.mutant_enderman','Khi lõi khép lại, phá các trụ phụ trước. Để ý mặt sàn phát sáng.'),
 ('m.frostmaw','Frostmaw • Hàm băng',540,'v.stray','v.stray','c.aptrgangr','Tránh đứng thẳng trước luồng băng. Dùng cột đá cắt đường ngắm của xạ thủ.'),
 ('c.scylla','Scylla • Nữ chúa vực sâu',580,'c.deepling','v.breeze','c.deepling_priest','Di chuyển chéo qua sóng. Chừa khoảng trống phía sau khi sét đánh.'),
 ('b.void_blossom','Void Blossom • Đóa hoa ký sinh',620,'v.cave_spider','m.lantern','m.foliaath','Phá chồi hồi máu, sau đó tập trung vào hoa mẹ. Đừng đứng yên giữa bào tử.'),
 ('m.umvuthi','Umvuthi • Vua nhật thực',640,'m.umvuthana_raptor','v.blaze','c.ignited_revenant','Ưu tiên hạ người chữa trị. Khi ánh sáng tụ vào tâm, rời xa ngai.')]
# Only use actual hostile guards; the lantern is a friendly extra.
names99=['Overseer','Netherite Monstrosity','Varkos','Ender Guardian','Ancient Remnant','Maledictus','Leviathan','Arbiter','Ignis']
new99=[mob99(r[0]) for r in roster]
cfg=ov/'config'
wr(cfg/'epicfight_globalstun-common.toml','[general]\nmode = "WHITELIST"\n[short_stun]\nentityIds = '+js([e for e in boss+new99 if not e.startswith('cataclysm:')])+'\napplyToProjectiles = false')
wr(cfg/'bosses_of_mass_destruction.json5',js(dict(lichConfig=dict(eternalNighttime=False),obsidilithConfig=dict(spawnPillarOnDeath=False),gauntletConfig=dict(spawnAncientDebrisOnDeath=False))))
tick=get98('tick')
sec=get98('second')
wr(root/'advancement/crown_start.json',js(dict(criteria=dict(done=dict(trigger='minecraft:impossible')))))
fn('load',get98('load')+'scoreboard objectives add crown dummy\n')
def update99(k,old,new):
 v=get98(k);assert old in v,(k,old);fn(k,v.replace(old,new))
for i,(typ,title,hp,soldier,sky,deep,clue) in enumerate(roster):
 old=boss[i];kind=new99[i];dim=dims[i];stage=min(80,10*i+9)
 seal='keyboss'+str(i);king='keeper'+str(i);sold='cohort'+str(i)
 context=f'if dimension {dim} if score @s td matches {stage} if entity @e[tag=court{i},distance=..68]'
 # Mini-boss clear is per player, survives death and relog. Quest progress only on the second kill.
 event(seal,old,dim,run(context,f'function sol:crown/key{i}'))
 fn(f'crown/key{i}',f'tag @s add seal{i}\n'+tell('Đã giữ ấn của '+names99[i]+'. Chạm lại bệ để gọi '+title+'.')+'\n'+tell(clue)+'\nplaysound minecraft:block.beacon.activate master @s')
 event(king,kind,dim,run(context+f' if entity @s[tag=seal{i}]',f'function sol:victory{i}'))
 fn(f'victory{i}',get98(f'victory{i}')+f'kill @e[tag={sold},distance=..96]\n')
 entry=f'execute {context} unless entity @e[tag={king}] unless entity @e[tag={seal}] at @e[tag=court{i},limit=1] '
 fn(f'battle{i}',entry+f'if entity @s[tag=seal{i}] run function sol:crown/king{i}\n'+entry+f'unless entity @s[tag=seal{i}] run function sol:crown/mini{i}')
 # Use multiplicative health scaling for the returning bosses, respecting their mod's own base values.
 mini=spawn(old,seal)+f'\nexecute as @e[tag={seal},limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total\n'
 mini+=f'execute as @e[tag={seal},limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100\n'
 fn(f'crown/mini{i}',mini+tell('Kẻ giữ ấn • '+names99[i]+' — Hạ gục rồi chạm lại bệ.'))
 active={0:'Is_Act:1b,',2:'active:1b,alwaysActive:1b,',5:'active:1b,has_crystal:1b,',6:'Act:1b,'}.get(i,'')
 # Reuse the arena's existing warning cycle. Each living keeper triggers one extra wave.
 start=f'kill @e[tag=hot{i}]\nkill @e[tag=lane{i}]\nkill @e[tag={sold}]\nscoreboard players set #phase{i} bell 0\n'
 start+=f'summon {kind} ~ ~{4 if i==3 else 0} ~ {{{active}Tags:["{king}"],PersistenceRequired:1b}}\n'
 start+=f'execute as @e[tag={king},limit=1] run attribute @s minecraft:generic.max_health base set {hp}\nexecute as @e[tag={king},limit=1] run data modify entity @s Health set value {hp}f\n'
 start+='title @s title '+js(dict(text=title,color='gold'))+'\n'+tell(clue)
 fn(f'crown/king{i}',start)
 tick=tick.replace(f'tag={king},type={old}',f'tag={king},type={kind}')
 pulse=get98('pulse'+str(i)).replace('matches ..'+str([150,300,210,166,200,180,150,150,250][i]),'matches ..'+str(hp//2))
 fn(f'pulse{i}',pulse+f'execute if score @s bell matches 1..{hp//2} unless entity @s[tag=reinforced] at @e[tag=court{i},limit=1] run function sol:crown/wave{i}')
 wave='tag @s add reinforced\n'+f'execute as @a[distance=..48] run '+tell('Vòng vây • Viện binh đến từ hai cánh!')+'\n'
 for x in (-13,13):
  wave+=f'summon {mob99(soldier)} ~{x} ~1 ~3 {{Tags:["{sold}"],Size:1,PersistenceRequired:1b}}\n'
 fn(f'crown/wave{i}',wave)
 # A combatant that escapes the floor must not lock out the next attempt.
 for tag in [king,seal]:
  sec+=f'execute in {dim} at @e[tag=court{i},limit=1] as @e[tag={tag},distance=56..] run tp @s ~ ~1 ~\n'
 for layer,guard in [('sky',sky),('deep',deep)]:
  key=layer+str(i);name='wild/finish'+key
  text99=get98(name);y=7
  if guard=='m.lantern':guard='v.spider'
  text99=text99.replace('execute at @s run function sol:wild/',f'summon {mob99(guard)} ~2 ~7 ~-24 {{Tags:["wildelite"],PersistenceRequired:1b,Awaken:1b}}\nexecute at @s run function sol:wild/')
  fn(name,text99)
 if i<8:
  fn('arrive'+str(i),get98('arrive'+str(i))+tell(names99[i]+' giữ ấn của '+title+'. '+clue))
for q in quests:
 k=q['tasks'][0]['advancement'][4:]
 for i in range(9):
  if k=='q'+str(min(81,10*(i+1))):
   q['description']=['Hạ '+names99[i]+', chạm lại bệ và thắng '+roster[i][1]+'.',roster[i][-1]]
wr(ov/'config/ftbquests/quests/chapters/eclip.snbt',js(dict(id='6110000000000001',group='',filename='eclip',title='VIII • Tiếng chuông',quests=quests)))
fn('tick',tick)
fn('second',sec)

exec((R/'story99.py').read_text(encoding='utf-8-sig'))
