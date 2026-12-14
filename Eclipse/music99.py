# Executed at the end of canon99.py during forge.py --crown.
# Generates:
#   1. Paxi Resource Pack ("sol_music") with sounds.json (stream: true) & staged .ogg files
#   2. Datapack music engine (sol:music/*) for periodic ambient & boss-phase music

import shutil as _music_shutil

# 1. PAXI RESOURCE PACK ("sol_music")
# ==============================================================================
music_rp = ov / 'config/paxi/resourcepacks/sol_music'
if music_rp.exists():
    _music_shutil.rmtree(music_rp)

wr(music_rp / 'pack.mcmeta', js({
    'pack': {
        'pack_format': 34,
        'description': 'Throne Of Sol • Nhạc Nền & Boss'
    }
}))

music_tracks = [
    ('music.ambient.abbey', 'sol:music/ambient/abbey'),
    ('music.ambient.inner', 'sol:music/ambient/inner'),
    ('music.ambient.outer', 'sol:music/ambient/outer'),
    ('music.ambient.earth', 'sol:music/ambient/earth'),
    ('music.ambient.sun', 'sol:music/ambient/sun'),
    ('music.boss.seal', 'sol:music/boss/seal'),
    ('music.boss.keeper_p1', 'sol:music/boss/keeper_p1'),
    ('music.boss.keeper_p2', 'sol:music/boss/keeper_p2'),
    ('music.boss.sun_p1', 'sol:music/boss/sun_p1'),
    ('music.boss.sun_p2', 'sol:music/boss/sun_p2'),
    ('music.victory', 'sol:music/victory'),
]

sounds_manifest = {
    key: {'sounds': [{'name': path, 'stream': True}]}
    for key, path in music_tracks
}
music_src = R / 'music'
vocal_oggs = sorted((music_src / 'vocal').glob('*.ogg')) if (music_src / 'vocal').exists() else []
vocal_entries = (
    [{'name': f'sol:music/vocal/{ogg.stem}', 'stream': True} for ogg in vocal_oggs]
    if vocal_oggs else
    [{'name': f'sol:music/vocal/vocal{n}', 'stream': True} for n in (1, 2, 3)]
)
sounds_manifest['music.vocal'] = {'sounds': vocal_entries}
wr(music_rp / 'assets/sol/sounds.json', js(sounds_manifest))

if music_src.exists():
    for ogg in music_src.rglob('*.ogg'):
        rel = ogg.relative_to(music_src)
        dst = music_rp / 'assets/sol/sounds/music' / rel
        dst.parent.mkdir(parents=True, exist_ok=True)
        _music_shutil.copyfile(ogg, dst)
    for doc_name in ('CREDITS.txt', 'README.txt'):
        doc_path = music_src / doc_name
        if doc_path.exists():
            _music_shutil.copyfile(doc_path, music_rp / doc_name)

wr(ov / 'config/paxi/resourcepack_load_order.json', js({
    'loadOrder': ['sol_titles', 'sol_music']
}))

# 2. DATAPACK MUSIC ENGINE (sol:music/*)
# ==============================================================================
fn('load', get98('load').rstrip() + '\nscoreboard objectives add solbgm dummy\nscoreboard objectives add solbgm_t dummy\n')
fn('second', get98('second').rstrip() + '\nexecute as @a at @s run function sol:music/tick\n')

tick_lines = [
    'execute unless score @s solbgm matches -10..10 run scoreboard players set @s solbgm 0',
    'execute unless score @s solbgm_t matches -10..1000 run scoreboard players set @s solbgm_t 45',
    'scoreboard players set #want solbgm 0',
]
for i in range(9):
    tick_lines.append(f'execute if dimension {dims[i]} if entity @e[tag=keyboss{i},distance=..64] run scoreboard players set #want solbgm 1')
for i in range(8):
    tick_lines.append(f'execute if dimension {dims[i]} if entity @e[tag=keeper{i},tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 2')
    tick_lines.append(f'execute if dimension {dims[i]} if entity @e[tag=keeper{i},tag=reinforced,distance=..64] run scoreboard players set #want solbgm 3')
tick_lines.extend([
    'execute if dimension sol:nhat if entity @e[tag=keeper8,tag=!reinforced,distance=..64] run scoreboard players set #want solbgm 4',
    'execute if dimension sol:nhat if entity @e[tag=keeper8,tag=reinforced,distance=..64] run scoreboard players set #want solbgm 5',
    'execute unless score @s solbgm = #want solbgm run function sol:music/switch',
    'scoreboard players remove @s solbgm_t 1',
    'execute if score @s solbgm matches 0 if score @s solbgm_t matches ..0 run function sol:music/play_ambient',
    'execute if score @s solbgm matches 1..5 if score @s solbgm_t matches ..0 run function sol:music/play_boss',
])
fn('music/tick', '\n'.join(tick_lines))

fn('music/switch', '\n'.join([
    'stopsound @s music',
    'scoreboard players operation @s solbgm = #want solbgm',
    'execute if score @s solbgm matches 0 run scoreboard players set @s solbgm_t 90',
    'execute if score @s solbgm matches 1..5 run function sol:music/play_boss',
]))

fn('music/play_boss', '\n'.join([
    'stopsound @s music',
    'execute if score @s solbgm matches 1 run playsound sol:music.boss.seal music @s ~ ~ ~ 0.85 1.0 0.85',
    'execute if score @s solbgm matches 2 run playsound sol:music.boss.keeper_p1 music @s ~ ~ ~ 0.85 1.0 0.85',
    'execute if score @s solbgm matches 3 run playsound sol:music.boss.keeper_p2 music @s ~ ~ ~ 0.9 1.0 0.9',
    'execute if score @s solbgm matches 4 run playsound sol:music.boss.sun_p1 music @s ~ ~ ~ 0.9 1.0 0.9',
    'execute if score @s solbgm matches 5 run playsound sol:music.boss.sun_p2 music @s ~ ~ ~ 0.95 1.0 0.95',
    'scoreboard players set @s solbgm_t 150',
]))

ambient_lines = [
    'stopsound @s music',
    'execute if score #gust bell matches 1..3 run playsound sol:music.vocal music @s ~ ~ ~ 0.7 1.0 0.7',
]
ambient_map = [
    ('sol:tuvien', 'abbey', '0.65'),
    ('sol:thuy', 'inner', '0.65'),
    ('sol:kim', 'inner', '0.65'),
    ('sol:hoa', 'inner', '0.65'),
    ('sol:moc', 'outer', '0.65'),
    ('sol:tho', 'outer', '0.65'),
    ('sol:bang', 'outer', '0.65'),
    ('sol:hai', 'outer', '0.65'),
    ('minecraft:overworld', 'earth', '0.65'),
    ('sol:nhat', 'sun', '0.7'),
]
for dim_id, track, vol in ambient_map:
    ambient_lines.append(f'execute if score #gust bell matches 4..15 if dimension {dim_id} run playsound sol:music.ambient.{track} music @s ~ ~ ~ {vol} 1.0 {vol}')
ambient_lines.extend([
    'scoreboard players set @s solbgm_t 210',
    'scoreboard players operation #mjit solbgm = #gust bell',
    'scoreboard players set #m6 solbgm 6',
    'scoreboard players operation #mjit solbgm *= #m6 solbgm',
    'scoreboard players operation @s solbgm_t += #mjit solbgm',
])
fn('music/play_ambient', '\n'.join(ambient_lines))

for i in range(9):
    fn(f'victory{i}', get98(f'victory{i}').rstrip() + '\n' + '\n'.join([
        'stopsound @s music',
        'scoreboard players set @s solbgm 0',
        'scoreboard players set @s solbgm_t 90',
        'playsound sol:music.victory music @s ~ ~ ~ 0.8 1.0 0.8',
    ]))
