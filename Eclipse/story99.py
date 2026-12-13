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
exec((R/'quests99.py').read_text(encoding='utf-8'))
exec((R/'narrative99.py').read_text(encoding='utf-8'))

