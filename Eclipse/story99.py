# Keep existing vows and FTB rewards. Branching dialogue follows the campaign score.
fn('load',get98('load')+'scoreboard objectives add solstory trigger\n')
def actor(kind,x,z,tag,name,variant):
 return f"""summon {kind} ~{x} ~ ~{z} {{Tags:["{tag}"],CustomName:'{js(dict(text=name,color="gold"))}',CustomNameVisible:1b,VariantType:"{variant}",Invulnerable:1b,PersistenceRequired:1b,NoAI:1b,Silent:1b,Rotation:[0f,0f]}}"""
sec=get98('second')
for tag,x,z,name,skin in [('aurelius',2,-2,'Aurelius • Người chép sử','PROFESSOR_01'),('kael',-6,0,'Kael • Thầy giữ kiếm','KNIGHT_01')]:
 sec+=f'execute in sol:tuvien at @e[tag=hub,limit=1] if entity @a[distance=..26] if loaded ~{x} ~ ~{z} unless entity @e[tag={tag},distance=..30] run '+actor('easy_npc:humanoid',x,z,tag,name,skin)+'\n'
 sec+=f'execute in sol:tuvien as @e[tag={tag}] at @s if entity @p[distance=..10] run tp @s ~ ~ ~ facing entity @p eyes\n'
sec+='''execute in sol:tuvien as @a at @s if dimension sol:tuvien if entity @e[tag=aurelius,distance=..6] unless entity @s[tag=heard99] run function sol:story/menu
execute as @a[tag=heard99] at @s unless entity @e[tag=aurelius,distance=..10] run tag @s remove heard99
'''
fn('second',sec)
menu99=[dict(text='Aurelius  ',color='gold')]
for n,label in enumerate(['Vì sao có hai kẻ giữ điện?', 'Ta sắp gặp ai?', 'Hỏi Kael về thế đánh'],1):
 menu99.append(dict(text='['+label+']  ',color='aqua',clickEvent=dict(action='run_command',value='/trigger solstory set '+str(n))))
fn('story/menu','tag @s add heard99\n'+tell('Aurelius • Ta đã chép tên tám Hộ Vệ lên chuông. Đêm qua có kẻ khắc thêm một cái tên dưới mỗi dòng.')+'\ntellraw @s '+js(menu99))
fn('story/answer','execute if score @s solstory matches 1 run '+tell('Aurelius • Người giữ ấn từng là chủ điện. Đánh bại họ, giữ lấy ấn rồi chạm bệ lần nữa. Nếu gục ngã, ấn vẫn theo con.')+'\n'+
 ''.join(f'execute if score @s solstory matches 2 if score @s td matches {10*i}..{10*i+9 if i<8 else 80} run '+tell(names[i]+' • '+names99[i]+' giữ ấn. '+roster[i][1]+'. '+roster[i][-1])+'\n' for i in range(9))+
 'execute if score @s solstory matches 2 if score @s td matches 81.. run '+tell('Aurelius • Tám chiếc chuông đã ngừng điểm. Con có nghe tiếng chim ngoài hiên không?')+'\nexecute if score @s solstory matches 3 run '+tell('Kael • Còn nửa sinh lực, Hộ Vệ gọi hai cánh quân. Khi chuông reo, tránh cả vòng sáng lẫn đường chéo qua chỗ con vừa đứng.')+'\ntellraw @s '+js(menu99))
fn('tick',get98('tick')+'''execute as @a[scores={solstory=1..3}] at @s if dimension sol:tuvien if entity @e[tag=aurelius,distance=..10] run function sol:story/answer
scoreboard players set @a[scores={solstory=1..}] solstory 0
scoreboard players enable @a solstory''')
fn('touch/guide',get98('touch/guide')+'function sol:story/menu')
fn('story/tools',"""execute if entity @s[gamemode=creative] run give @s nexnpc:wand
execute if entity @s[gamemode=creative] run give @s npscenes:wand""")
# Wild packs keep the three original guard positions and add a habitat-specific elite.
for i,pair in enumerate([('c.the_watcher','v.silverfish'),('v.blaze','v.magma_cube'),('v.husk','c.koboleton'),('v.breeze','v.breeze'),('v.shulker','c.endermaptera'),('v.stray','c.draugr'),('c.deepling_angler','c.deepling_brute'),('v.spider','v.cave_spider'),('v.blaze','c.ignited_berserker'),('v.vex','v.silverfish')]):
 for layer,raw in zip(('sky','deep'),pair):
  name='wild/finish'+layer+str(i)
  p=get98(name)
  if i==9:
   mob='u.mutant_skeleton' if layer=='deep' else 'v.evoker'
   p=p.replace('execute at @s run function sol:wild/',f'summon {mob99(mob)} ~2 ~7 ~-24 {{Tags:["wildelite"],PersistenceRequired:1b}}\nexecute at @s run function sol:wild/')
  p=re.sub(r'^summon [^ ]+ (.*"wildguard".*)$',lambda a:'summon '+mob99(raw)+' '+a[1],p,flags=re.M)
  fn(name,p)
# Fixed threat instead of an infinite stream of healers for the final solar encounter.
wr(cfg/'mowziesmobs-common.toml','[mobs.umvuthi]\nspawn_healers_threshold = 125\n')

