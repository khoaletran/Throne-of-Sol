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
 'punchy':(1374153,10142462),'distant-horizons':(508933,10154168)}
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
 ('c.the_harbinger','Harbinger • Vệ Tinh Nhật Thực',400,'c.the_watcher','v.blaze','c.the_prowler','Bám sát chân tháp để tránh tia quét. Mang theo cung khi vệ tinh lên cao.'),
 ('c.netherite_monstrosity','Netherite Monstrosity • Quái Vật Lò Đồng',450,'v.magma_cube','c.ignited_berserker','c.ignited_revenant','Dọn 3 vệ binh mở màn, giữ lối ra phía nam trống và né cú đập dung nham.'),
 ('m.ferrous_wroughtnaut','Wroughtnaut • Thiết Giáp Sa Mạc',96,'v.husk','v.pillager','c.kobolediator','Chờ cú bổ nặng ghim rìu xuống đất rồi vòng ra sau đánh vào lưng.'),
 ('c.ender_guardian','Ender Guardian • Hộ Vệ Lôi Tích',460,'v.breeze','m.naga','c.the_watcher','Giữ khoảng trống quanh đài; né cú đấm trọng lực và đòn hút vào tâm.'),
 ('c.ancient_remnant','Ancient Remnant • Cổ Thú Vành Đai',500,'v.shulker','v.vex','u.mutant_enderman','Hạ Obsidilith mở ấn trước, sau đó né cú quật đuôi và bão cát của Cổ Thú.'),
 ('c.maledictus','Maledictus • Hồn Tướng Đêm Trắng',540,'v.stray','v.stray','c.aptrgangr','Canh nhịp lao chém và vòng kích băng; tránh đứng thẳng trước mũi thương.'),
 ('c.scylla','Scylla • Nữ Chúa Triều Đen',580,'c.deepling','v.breeze','c.deepling_priest','Dọn 3 vệ binh thủy triều, di chuyển chéo qua sóng và chừa khoảng trống khi sét đánh.'),
 ('c.the_leviathan','The Leviathan • Thủy Quái Hư Không',620,'v.cave_spider','m.lantern','m.foliaath','Hạ Void Blossom mở ấn trước, rồi né luồng tia hư không và cú ngoạm của Leviathan.'),
 ('c.ignis','Ignis • Sol-Aureon, Vua Nhật Thực',640,'m.umvuthana_raptor','v.blaze','c.ignited_revenant','Hạ Umvuthi mở ấn cuối, rồi đối đầu Ignis — giữ cự ly khi ngọn lửa tụ vào tâm.')]
# Only use actual hostile guards; the lantern is a friendly extra.
two_tier={4:'b.obsidilith',7:'b.void_blossom',8:'m.umvuthi'}
open_wave={1,6}
names99=['Harbinger','Netherite Monstrosity','Wroughtnaut','Ender Guardian','Obsidilith','Maledictus','Scylla','Void Blossom','Umvuthi']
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
 mini_mob=mob99(two_tier[i]) if i in two_tier else old
 # Two-tier planets (Ch.5, 8, 9) require defeating Tier 1 (seal) before summoning Tier 2; others summon the Final Boss directly.
 event(seal,mini_mob,dim,run(context,f'function sol:crown/key{i}'))
 fn(f'crown/key{i}',f'tag @s add seal{i}\n'+tell('Đã phá ấn '+names99[i]+'. Chạm lại bệ để gọi '+title+'.')+'\n'+tell(clue)+'\nplaysound minecraft:block.beacon.activate master @s')
 event(king,kind,dim,run(context+f' if entity @s[tag=seal{i}]',f'function sol:victory{i}'))
 fn(f'victory{i}',get98(f'victory{i}')+f'kill @e[tag={sold},distance=..96]\n')
 entry=f'execute {context} unless entity @e[tag={king}] unless entity @e[tag={seal}] at @e[tag=court{i},limit=1] '
 if i in two_tier:
  fn(f'battle{i}',entry+f'if entity @s[tag=seal{i}] run function sol:crown/king{i}\n'+entry+f'unless entity @s[tag=seal{i}] run function sol:crown/mini{i}')
  mini=spawn(mini_mob,seal)+f'\nexecute as @e[tag={seal},limit=1] run attribute @s minecraft:generic.max_health modifier add sol:sentinel -0.48 add_multiplied_total\n'
  mini+=f'execute as @e[tag={seal},limit=1] store result entity @s Health float 0.01 run attribute @s minecraft:generic.max_health get 100\n'
  fn(f'crown/mini{i}',mini+tell('Tầng 1 • '+names99[i]+' — Hạ gục rồi chạm lại bệ.'))
 else:
  fn(f'battle{i}',entry+f'run function sol:crown/king{i}')
  fn(f'crown/mini{i}',tell(roster[i][1]))
 active={0:'Is_Act:1b,',2:'active:1b,alwaysActive:1b,',6:'Act:1b,',7:'Act:1b,'}.get(i,'')
 # Reuse the arena's existing warning cycle. Each living keeper triggers one extra wave.
 start=('tag @s add seal'+str(i)+'\n' if i not in two_tier else '')
 start+=f'kill @e[tag=hot{i}]\nkill @e[tag=lane{i}]\nkill @e[tag={sold}]\nscoreboard players set #phase{i} bell 0\n'
 start+=f'summon {kind} ~ ~{1 if i==3 else 0} ~ {{{active}Tags:["{king}"],PersistenceRequired:1b}}\n'
 if i in open_wave:
  for x in (-9,0,9):
   start+=f'summon {mob99(soldier)} ~{x} ~1 ~3 {{Tags:["{sold}"],Size:1,PersistenceRequired:1b}}\n'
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
  note=(f'Hạ {names99[i]} rồi chạm lại bệ để đấu {title}. ' if i in two_tier else f'Chạm bệ để đối đầu {title}. ')+clue
  fn('arrive'+str(i),get98('arrive'+str(i))+tell(note))
for q in quests:
 k=q['tasks'][0]['advancement'][4:]
 for i in range(9):
  if k=='q'+str(min(81,10*(i+1))):
   step=f'Hạ {names99[i]}, chạm lại bệ và thắng {roster[i][1]}.' if i in two_tier else f'Chạm bệ tại Chủ Điện và hạ {roster[i][1]}.'
   q['description']=[step,roster[i][-1]]
wr(ov/'config/ftbquests/quests/chapters/eclip.snbt',js(dict(id='6110000000000001',group='',filename='eclip',title='VIII • Tiếng chuông',quests=quests)))
fn('tick',tick)
fn('second',sec)

exec((R/'story99.py').read_text(encoding='utf-8-sig'))
