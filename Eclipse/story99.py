# Keep existing vows and FTB rewards. Branching dialogue follows the campaign score.
fn('load',get98('load')+'scoreboard objectives add solstory trigger\n')
def actor(kind,x,z,tag,name,variant,armor_prefix=None,mainhand='minecraft:air',offhand='minecraft:air',color='gold'):
 armor=''
 if armor_prefix:
  armor=f',ArmorItems:[{{id:"{armor_prefix}_boots",count:1}},{{id:"{armor_prefix}_leggings",count:1}},{{id:"{armor_prefix}_chestplate",count:1}},{{id:"{armor_prefix}_helmet",count:1}}]'
 hand=f',HandItems:[{{id:"{mainhand}",count:1}},{{id:"{offhand}",count:1}}]'
 return f"""summon {kind} ~{x} ~ ~{z} {{Tags:["{tag}","df_npc","astra_npc"],CustomName:'{js(dict(text=name,color=color))}',CustomNameVisible:1b,VariantType:"{variant}",Invulnerable:1b,PersistenceRequired:1b,NoAI:1b,Silent:1b,Rotation:[0f,0f]{armor}{hand}}}"""
sec=get98('second')
sec+='execute as @e[tag=kael] at @s if dimension sol:tuvien run kill @s\n'
sec+='execute as @e[tag=aurelius] at @s if dimension sol:tuvien run kill @s\n'
fn('second',sec)
fn('story/tools',"# Dev NPC tools disabled for release\n")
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

