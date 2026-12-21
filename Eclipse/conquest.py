"""Final campaign pass. Rebuild from the source functions, never from a live save."""
import json, math, re
from pathlib import Path

DIMS='sol:thuy sol:kim sol:hoa sol:moc sol:tho sol:bang sol:hai minecraft:overworld'.split()
NAMES='Lò Chuông Câm|Thánh Đường Hơi Độc|Thành Lũy Cờ Rách|Điện Tro Sấm|Lăng Vành Khuyết|Tu Viện Đêm Trắng|Thánh Điện Triều Đen|Đại Điện Rễ Tù'.split('|')
from shrines import emit
HINTS=[
 "Nhóm hai lò bát giác rồi gõ quả chuông treo phía trên trụ.",
 "Vặn van Thấp, Trung rồi Cao. Sai thứ tự sẽ xả hơi.",
 "Kéo ba cờ đỏ và hạ các toán phục kích.",
 "Chạm trụ 1, trụ 2 rồi trở về đây trong 25 giây.",
 "Xoay hai vòng cho cả hai tia sáng hướng Đông.",
 "Mang lửa Lam về Đài Lam rồi mang lửa Ấm về Đài Bình Minh.",
 "Mở bốn cửa xả để đưa nước về đáy hố.",
 "Chém vỡ ba lõi sáng trên năm rễ để mở lồng."
]

# Existing two-wing saves still dispatch these original touch handlers.
DEVICES='lò đúc|van|cờ|trụ sét|cung đá|đèn|van nước|mạch rễ'.split('|')

def build(dist):
    root=Path(dist)/'overrides/config/paxi/datapacks/eclipse/data/sol'
    def path(key):return root/'function'/(key+'.mcfunction')
    def read(key):return path(key).read_text(encoding='utf8')
    def write(key,s):
        p=path(key)
        p.parent.mkdir(exist_ok=True,parents=True)
        p.write_text(s.strip()+'\n',encoding='utf8')
    def msg(t):return 'tellraw @s '+json.dumps(dict(text=t,color='gold'),ensure_ascii=False)
    inventory={row.split('\t')[0]:row.split('\t')[-1] for row in (Path(__file__).parent/'structure-inventory.tsv').read_text().splitlines()[1:]}
    rows=(Path(__file__).parent/'resources/sol/districts.tsv').read_text().splitlines()[1:]
    assert len(rows)==len(inventory)==117
    for row in rows:
        key,spacing,tier,target,dim,policy=row.split('\t')
        if policy!='exclusive' or not dim.startswith('sol:'):continue
        for tag in inventory[key].split(','):
            assert tag.startswith('#') and not tag.startswith('#minecraft:')
            ns,path_id=tag[1:].split(':')
            file=root.parent/ns/'tags/worldgen/biome'/(path_id+'.json')
            file.parent.mkdir(parents=True,exist_ok=True)
            file.write_text(json.dumps(dict(replace=False,values=[dim])),encoding='utf8')
    def pool(n,ids):
        return dict(rolls=n,entries=[dict(type="minecraft:item",name=item if ':' in item else 'minecraft:'+item) for item in ids.split()])
    for tier in range(1,7):
        pools=[pool(2,'bread cooked_beef arrow iron_ingot')]
        if tier>=2:pools.append(pool(2,'gold_ingot experience_bottle emerald lapis_lazuli'))
        if tier>=3:pools.append(pool(1,'amethyst_shard ender_pearl golden_carrot emerald'))
        if tier>=4:pools.append(pool(tier-3,'diamond golden_apple emerald experience_bottle'))
        if tier>=5:pools.append(pool(1,'solrpg:bloodline_essence diamond emerald_block'))
        if tier==6:pools.append(pool(1,'netherite_scrap diamond_block'))
        weights=[[75,23,2,0,0,0],[50,40,9,1,0,0],[25,40,30,5,0,0],[10,30,40,18,2,0],[5,15,35,35,9,1],[0,10,25,40,22,3]][tier-1]
        prizes=['cooked_beef','gold_ingot','golden_carrot','diamond','netherite_scrap','enchanted_golden_apple']
        pools.append(dict(rolls=1,entries=[dict(type='minecraft:item',name='minecraft:'+item,weight=w) for item,w in zip(prizes,weights) if w]))
        file=root/f'loot_table/conquest/{tier}.json'
        file.parent.mkdir(parents=True,exist_ok=True)
        file.write_text(json.dumps(dict(type="minecraft:chest",pools=pools)),encoding='utf8')

    # NeoForge appends a chance of a bonus cache to named exploration tables only.
    # No replacements, quest tables, mob drops or vendor data.
    groups=[
      "terralith:underground/chest iceandfire:chest/graveyard",
      "iceandfire:chest/fire_dragon_roost iceandfire:chest/ice_dragon_roost mowziesmobs:chests/umvuthana_grove_chest",
      "betterdungeons:skeleton_dungeon/chests/middle betterdungeons:zombie_dungeon/chests/special betterdungeons:spider_dungeon/chests/egg_room iceandfire:chest/cyclops_cave iceandfire:chest/hydra_cave",
      "mowziesmobs:chests/monastery_chest cataclysm:chests/abandoned_treasure cataclysm:chests/desert_treasure repurposed_structures:chests/fortresses/jungle_shrine",
      "cataclysm:chests/acropolis_treasure cataclysm:chests/frosted_prison_treasure",
      "repurposed_structures:chests/ancient_cities/ocean"]
    extra=root/'loot_modifiers'
    extra.mkdir(exist_ok=True)
    entries=[]
    for tier,group in enumerate(groups,1):
        entries.append(f'sol:bonus_{tier}')
        conditions=[dict(condition='minecraft:any_of',terms=[dict(condition='neoforge:loot_table_id',loot_table_id=id) for id in group.split()]),
                    dict(condition='minecraft:random_chance',chance=0.12+tier*.06)]
        doc=dict(type='neoforge:add_table',conditions=conditions,table=f'sol:conquest/{tier}')
        (extra/f'bonus_{tier}.json').write_text(json.dumps(doc),encoding='utf8')
    index=root.parent/'neoforge/loot_modifiers/global_loot_modifiers.json'
    index.parent.mkdir(parents=True,exist_ok=True)
    index.write_text(json.dumps({'replace':False,'entries':entries}),encoding='utf8')
    # Keep the legacy builder for legacy saves and for the independent solar chapter.
    tick=read('tick')
    for i,dim in enumerate(DIMS):
        needle=f'if dimension {dim} run function sol:wild/scan{i}'
        if 'matches 1 unless score #landscape' not in next(l for l in tick.splitlines() if needle in l) and 'unless score #landscape td matches 1 '+needle not in tick:
            tick=tick.replace(needle,'unless score #landscape td matches 1 '+needle)
    write('tick',tick)
    step=read('wild/step')
    step=re.sub(r'^execute if entity @s\[tag=field(sky|deep)([0-9])\]',lambda m:f'execute if dimension {DIMS[min(int(m[2]),7)] if m[2]!="8" else "sol:nhat"} if entity @s[tag=field{m[1]}{m[2]}]',step,flags=re.M)
    write('wild/step',step)
    for i in [*range(8),9]:
        dim=DIMS[min(i,7)]
        for side in ['sky','deep']:
            k=side+str(i)
            write('conquest/start_field'+k,f"""execute unless dimension {dim} run return run kill @s
tag @s add field98
tag @s add field{k}
scoreboard players set @s district 1
forceload add ~-56 ~-46 ~56 ~46""")
            finish=[]
            # Only newly built trials have markers. Unfinished builds resume on the old step counter.

            for zone,x,h,z in [('w',-37,6,2),('e',37,6,2),('core',0,7,-26)]:
                core=',"sol_core"' if zone=='core' else ''
                finish.append(f'summon marker ~{x} ~{h} ~{z} {{Tags:["sol_sealed","vault_{k}"{core}]}}')
                name='touch/'+zone+k
                original=read(name)
                if 'tag=sol_sealed' not in original:
                    write(name,f'execute unless dimension {dim} run return 0\nexecute if entity @e[type=marker,tag=sol_sealed,tag=vault_{k},distance=..6] run return run '+msg("Hãy đánh bại đội canh gác trước.")+'\n'+original)
            write('wild/finish'+k,'\n'.join(finish)+f'\nexecute at @s run function sol:wild/{side}\nforceload remove ~-56 ~-46 ~56 ~46\nkill @s')
    hub=read('build/hub')
    if 'sol:conquest/socket0' not in hub:
        anchor='scoreboard players set #hub td 1'
        assert anchor in hub
        write('build/hub',hub.replace(anchor,''.join(f'function sol:conquest/socket{i}\n' for i in range(8))+anchor))
    # Existing worlds can still have a tagged vanilla guardian waiting to be defeated.
    for i,old in enumerate(('vindicator','evoker','ravager')):
        adv=root/f'advancement/warden{i}.json'
        data=json.loads(adv.read_text(encoding='utf8'))
        original=data['criteria']['done']
        if original['conditions']['entity']['type'].startswith('minecraft:'):
            raise ValueError('Expected the campaign mod guardian')
        legacy=json.loads(json.dumps(original))
        legacy['conditions']['entity']['type']='minecraft:'+old
        data['criteria']['legacy']=legacy
        data['requirements']=[['done','legacy']]
        adv.write_text(json.dumps(data,separators=(',',':')),encoding='utf8')
    touch=read('touch')
    for i in range(8):
        emit(i,write,NAMES[i])
        found=f'found{i}'
        if HINTS[i] not in read(found):
            write(found,read(found)+f'\nexecute if entity @e[tag=ruin{i},tag=sol_v2,limit=1] run '+msg(NAMES[i]+' • '+HINTS[i]))
        for side in ['a','b']:
            key=f'seal_{side}{i}'
            line=f'execute if entity @s[tag={key}] on target at @s run function sol:touch/{key}'
            if line not in touch:touch+='\n'+line
            write('touch/'+key,f"""execute unless dimension minecraft:overworld run return 0
execute unless score @s td matches {i*10+2}..{i*10+3} run return 0
execute if entity @s[tag={key}] run return 0
tag @s add {key}
playsound minecraft:block.amethyst_block.chime master @s
"""+msg("Đã mở "+DEVICES[i]+(" phía tây." if side=='a' else " phía đông.")))
        key=f'touch/call{i}'
        s=read(key)
        if 'sol_wings' not in s:
            cond=f'execute if dimension minecraft:overworld if score @s td matches {i*10+3} if entity @e[tag=ruin{i},tag=sol_wings,distance=..8] unless entity @s[tag=seal_a{i},tag=seal_b{i}] run return run '
            locked=f'execute if dimension minecraft:overworld if entity @e[tag=ruin{i},tag=sol_v2,distance=..8] unless entity @s[tag=sol_clear{i}] run return run '+msg('Trụ đang bị phong ấn. Đọc bia ở lối vào hoặc K → Cài đặt → Nhật ký khám phá.')+'\n'
            write(key,locked+cond+msg(NAMES[i]+' • Chạm hai '+DEVICES[i]+' ở đầu cầu phía đông và tây.')+'\n'+s)
        name=f'story/warden{i}'
        s=read(name)
        if '"sol_keeper"' not in s:
            write(name,s.replace(f'Tags:["warden{i}"]',f'Tags:["warden{i}","sol_keeper"],Health:{[120,160,200,250,300,350,400,450][i]}.0f,attributes:[{{id:"minecraft:generic.max_health",base:{[120,160,200,250,300,350,400,450][i]}.0d}}]'))
        key=f'won{i}'
        s=read(key)
        if 'loot give @s loot sol:conquest' not in s:
            write(key,s+f'\nloot give @s loot sol:conquest/{3+i*3//7}\n')
    touch+='\nexecute if entity @s[tag=sol_tablet] on target at @s run tag @s add sol_read'
    for i in range(9):
        if i<8:
            key=f'touch/call{i}'
            lines=read(key).splitlines()
            assert f'function sol:story/warden{i}' in lines[-1]
            lines.insert(-1,lines[-1].split(' at @e[tag=ruin')[0]+' unless entity @s[tag=sol_cast] run return run tag @s add sol_begin')
            write(key,'\n'.join(lines))
            for j in range(3):
                key=f'touch/ans{i}_{j}'
                body=read(key)
                assert f'function sol:operate/{i}_{j}' in body
                write(key,body.replace(f'function sol:operate/{i}_{j}',f'tag @s add sol_device{i}_{j}'))
            body=read(f'found{i}').splitlines()
            write(f'found{i}','\n'.join(line for line in body if 'tag=sol_v2' not in line)+'\n'+msg('Đọc Bia Cổ Ngữ ở lối vào hoặc mở K → Cài đặt → Nhật ký khám phá.'))
        king=f'crown/king{i}'
        write(king,'\n'.join(line for line in read(king).splitlines() if not line.startswith('title @s title ')))
        key=f'battle{i}'
        lines=read(key).splitlines()
        start=lines[0].split(' at @e[tag=court')[0]
        assert 'if dimension' in start and 'unless entity' in start
        write(key,start+' unless entity @s[tag=sol_cast] run return run tag @s add sol_begin\n'+read(key))
        for role in (['warden'] if i<8 else [])+['keeper','keyboss']:
            key=f'{role}{i}'
            # Managed boss deaths use the server roster. Keep vanilla triggers for legacy entities.
            adv=root/f'advancement/{key}.json'
            data=json.loads(adv.read_text(encoding='utf8'))
            for criterion in data['criteria'].values():
                cond=criterion['conditions']
                pred=cond['entity']
                cond['entity']=[dict(condition='minecraft:entity_properties',entity='this',predicate=pred),
                   dict(condition='minecraft:inverted',term=dict(condition='minecraft:entity_properties',entity='this',predicate=dict(nbt='{Tags:["sol_managed"]}')))]
            adv.write_text(json.dumps(data),encoding='utf8')
    clear='data remove entity @s interaction'
    write('touch',touch.replace(clear,'').strip()+'\n'+clear)
if __name__=='__main__':
    import sys
    build(sys.argv[1])
