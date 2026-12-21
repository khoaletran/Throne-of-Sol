"""Planet village appearance and passive traits, for new and existing Sol towns."""
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile

CITIZENS = ('An', 'Lâm', 'Minh', 'Vy')
# Town, More Villagers profession and job site, biome outfit, passive effect.
TOWNS = (
    ('Lò Chuông', 'miner', 'mining_bench', 'savanna', 'fire_resistance'),
    ('Bến Hổ Phách', 'oceanographer', 'oceanography_table', 'desert', 'fire_resistance'),
    ('Cồn Đỏ', 'hunter', 'hunting_post', 'desert', 'speed'),
    ('Đỉnh Sét', 'engineer', 'blueprint_table', 'taiga', 'slow_falling'),
    ('Vành Cát', 'enderian', 'purpur_altar', 'plains', 'slow_falling'),
    ('Trạm Sương', 'miner', 'mining_bench', 'snow', 'resistance'),
    ('Bến Triều', 'oceanographer', 'oceanography_table', 'swamp', 'water_breathing'),
    ('Vườn Rễ', 'woodworker', 'woodworking_table', 'jungle', 'regeneration'),
)

def files():
    yield 'pack.mcmeta', '{"pack":{"pack_format":48,"description":"Throne of Sol • Dân làng hành tinh"}}'
    yield 'data/minecraft/tags/function/load.json', '{"values":["sol_citizens:load"]}'
    root = 'data/sol_citizens/function/'
    yield root+'load.mcfunction', 'schedule function sol_citizens:scan 1s replace'
    # No position filter: villagers can move to another dimension. Match the original name.
    yield root+'scan.mcfunction', (
        'schedule function sol_citizens:scan 5s replace\n'
        'execute as @e[type=minecraft:villager,tag=tr_citizen,tag=astra_npc,tag=!sol_outfit_v1] '
        'at @s run function sol_citizens:identify')
    identify = []
    for i,(town,_,_,skin,effect) in enumerate(TOWNS):
        for person in CITIZENS:
            identify.append(f'execute if entity @s[name="{person} • {town}"] run return run function sol_citizens:town{i}')
        yield root+f'town{i}.mcfunction', (
            f'data modify entity @s VillagerData.type set value "minecraft:{skin}"\n'
            f'effect give @s minecraft:{effect} infinite 0 true\n'
            'tag @s add sol_outfit_v1')
    yield root+'identify.mcfunction', '\n'.join(identify)

def export(path):
    path.parent.mkdir(parents=True,exist_ok=True)
    with ZipFile(path,'w',ZIP_DEFLATED) as pack:
        for name,body in files():
            pack.writestr(name,(body+'\n').encode('utf8'))

if __name__=='__main__':
    export(Path(__file__).parent/'Sol-Citizens-1.21.1.zip')
