"""Shared by the generated quests and the frozen 1.1.4 pack."""
import json

REWARD_ID = '51000000000B0001'
FUNCTION = 'starter_bow'
ARROWS = 64
COMMANDS = f'give @s minecraft:bow 1\ngive @s minecraft:arrow {ARROWS}\n'

def reward():
    return dict(id=REWARD_ID, type='command', title=f'Cung + {ARROWS} mũi tên',
                icon={'id': 'minecraft:bow'}, command=f'/function sol:{FUNCTION}',
                silent=True, elevate_perms=True)

def update_archive(archive, changes):
    path = 'overrides/config/ftbquests/quests/reward_tables/starter_weapon.snbt'
    table = json.loads(changes.get(path, archive.read(path)))
    assert table['loot_size'] == 1
    for existing in table['rewards']:
        if existing['id'] == REWARD_ID:
            existing.update(reward())
            break
    else:
        table['rewards'].append(reward())
    changes[path] = json.dumps(table, ensure_ascii=False, separators=(',', ':')).encode()
    changes[f'overrides/config/paxi/datapacks/eclipse/data/sol/function/{FUNCTION}.mcfunction'] = COMMANDS.encode()
