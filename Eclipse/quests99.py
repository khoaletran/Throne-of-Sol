# Executed at the end of story99.py during forge.py --crown.
# Rebuilds FTB Quests into themed chapters with verified RPG rewards,
# adds a one-time Starter Equipment Kit, and ensures first spawn is inside Tu viện (sol:tuvien).

# 1. Advancements for Abbey spawn, Sun realm entry, and Race Evolution
wr(root / 'advancement/spawn_abbey.json', js({
    'criteria': {'in_abbey': {'trigger': 'minecraft:location', 'conditions': {'player': [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'location': {'dimension': 'sol:tuvien'}}}]}}}
}))
wr(root / 'advancement/enter_sun.json', js({
    'criteria': {'in_sun': {'trigger': 'minecraft:location', 'conditions': {'player': [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'location': {'dimension': 'sol:nhat'}}}]}}}
}))
adv('evolve_t2')
adv('evolve_t3')

# 2. Abbey first-spawn & Starter Equipment Kit
fn('abbey_enter', """tag @s add abbey_born
function sol:abbey97
execute in sol:tuvien run spawnpoint @s 0 121 7 180
advancement grant @s only sol:spawn_abbey
effect give @s resistance 5 4 true
effect give @s slow_falling 3 0 true""")

fn('starter_kit', """tag @s add starter_kit
give @s ftbquests:book
give @s solrpg:echo_ledger
give @s solrpg:abbey_bell_charm
function sol:starter_pack
give @s minecraft:shield
give @s minecraft:chainmail_helmet
give @s minecraft:chainmail_chestplate
give @s minecraft:chainmail_leggings
give @s minecraft:chainmail_boots
give @s minecraft:iron_pickaxe
give @s minecraft:iron_axe
give @s minecraft:bread 16
give @s minecraft:torch 32
give @s waystones:warp_stone
tellraw @s {"text":"Đã nhận Bộ Trang Bị Khởi Đầu! Hãy mở Sổ Hành Hương (FTB Quests) mục 00 • Tu Viện để chọn 1 trong 6 vũ khí khởi đầu.","color":"aqua"}""")

tick99 = get98('tick')
tick_anchor = 'execute if score #ready td matches 1'
assert tick_anchor in tick99, 'Missing #ready td anchor in tick.mcfunction'
tick99 = tick99.replace(
    tick_anchor,
    'execute if score #hub td matches 1 as @a[tag=!abbey_born] run function sol:abbey_enter\n' + tick_anchor,
    1
)
tick_kept, tick_moved = [], []
for l in tick99.splitlines():
    if ' if loaded ' in l:
        tick_moved.append(l)
    else:
        tick_kept.append(l)
fn('tick', '\n'.join(tick_kept))

fn('start', """function sol:abbey97
execute in sol:tuvien run spawnpoint @s 0 121 7 180
tag @s add abbey_born
scoreboard players set @s td 0
scoreboard players set @s race 0
scoreboard players set @s nav 0
scoreboard players enable @s tdmenu
advancement grant @s only sol:spawn_abbey
execute unless entity @s[tag=starter_kit] run function sol:starter_kit
tellraw @s {"text":"Chào mừng tới Tu Viện Quang Miện. Mở Sổ Hành Hương (FTB Quests), chốt Khế Ước tộc rồi chạm Hộ Vệ Dẫn Đường.","color":"gold"}""")

sec_lines = [
    l for l in get98('second').splitlines()
    if 'need_spawn97' not in l and 'scores={race=' not in l
]
race_env_mc = """effect give @a[scores={race=2}] slow_falling 3 0 true
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s haste 4 1 true
execute as @a[scores={race=3}] at @s if entity @s[y=-64,dy=119] run effect give @s night_vision 15 0 true
execute as @a[scores={race=4}] at @s if dimension sol:bang run effect give @s resistance 3 0 true
execute as @a[scores={race=4},gamemode=survival] at @s if block ~ ~ ~ fire run damage @s 2 minecraft:in_fire
execute as @a[scores={race=6}] at @s if block ~ ~ ~ water run effect give @s dolphins_grace 3 0 true
execute as @a[scores={race=6,lineage6=2..}] at @s if block ~ ~ ~ water run effect give @s water_breathing 4 0 true
execute as @a[scores={race=6,lineage6=3}] at @s if block ~ ~ ~ water run effect give @s regeneration 3 0 true
execute as @a[scores={race=7,lineage7=2..}] at @s if block ~ ~-1 ~ #minecraft:dirt run effect give @s regeneration 3 0 true
execute as @a[scores={race=8,lineage8=2..}] at @s store result score #time_day temp run time query daytime
execute as @a[scores={race=8,lineage8=2..}] if score #time_day temp matches 13000..23500 run effect give @s speed 3 0 true
execute as @a[scores={race=8,lineage8=3}] run effect give @s fire_resistance 4 0 true
execute as @a[scores={race=9,lineage9=2..}] run effect give @s fire_resistance 4 0 true
execute as @a[advancements={sol:spawn_abbey=false}] at @s if dimension sol:tuvien run advancement grant @s only sol:spawn_abbey
execute as @a[advancements={sol:enter_sun=false}] at @s if dimension sol:nhat run advancement grant @s only sol:enter_sun"""
fn('second', '\n'.join(sec_lines + tick_moved) + '\n' + race_env_mc)

load99 = get98('load')
for obj_new in ('lineage7', 'lineage8', 'lineage9'):
    if f'scoreboard objectives add {obj_new} dummy' not in load99:
        load99 += f'\nscoreboard objectives add {obj_new} dummy'
if 'scoreboard objectives add temp dummy' not in load99:
    load99 += '\nscoreboard objectives add temp dummy'
fn('load', load99)

fn('vow', advance(1) + tell('Dẫn Đường • Mặt Trời đang tắt dần và tám chiếc chuông đã câm lặng. Hãy mang tám Huy Hiệu Chuông về Tu Viện — ta sẽ giữ hộ để thắp lại bình minh. Hãy tới Bàn tập phía tây cùng Kael.'))

fn('learn', advance(2) + """give @s minecraft:golden_apple 2
give @s minecraft:iron_chestplate
give @s minecraft:oak_planks 48
epicfight skill add @s guard epicfight:guard
epicfight skill add @s dodge epicfight:roll
epicfight skill add @s guard epicfight:parrying
function sol:seal0
""" + tell('Kael • Đã tập Guard, Roll và Parrying. Nhấn phím dấu huyền dưới Esc để đổi thế chiến đấu. Nhận Áo Giáp Sắt, Táo Vàng và Ấn Sao Thủy.'))

fn('arrive8', get98('arrive8') + 'advancement grant @s only sol:enter_sun\n')

# 3. Rebuild FTB Quests divided by chapters
q_root = ov / 'config/ftbquests/quests'
ch_dir = q_root / 'chapters'
lang_dir = q_root / 'lang'
rt_dir = q_root / 'reward_tables'
if ch_dir.exists():
    for old_f in ch_dir.glob('*.snbt'):
        old_f.unlink()
if lang_dir.exists():
    for old_f in lang_dir.glob('*.snbt'):
        old_f.unlink()
if rt_dir.exists():
    for old_f in rt_dir.glob('*.snbt'):
        old_f.unlink()

seen_ids = set()
_seq = 0x5100000000000001

def reg_id(val):
    assert val not in seen_ids, f'Duplicate FTB ID: {val}'
    seen_ids.add(val)
    return val

def next_id():
    global _seq
    val = f'{_seq:016X}'
    _seq += 1
    return reg_id(val)

def fmt_item(item_id):
    return item_id if ':' in item_id else 'minecraft:' + item_id

def mk_reward(item_id, count=1):
    r = {'id': next_id(), 'type': 'item', 'item': {'id': fmt_item(item_id), 'count': 1}}
    if count > 1:
        r['count'] = count
    return r

def mk_choice_reward(table_id_int):
    return {'id': next_id(), 'type': 'choice', 'table_id': int(table_id_int)}

def build_rewards(rewards):
    out = []
    for it, c in rewards:
        if it == '__choice__':
            out.append(mk_choice_reward(c))
        else:
            out.append(mk_reward(it, c))
    return out

qid_by_adv = {}

def clean_ftb(s):
    return s.replace(' & ', ' và ').replace('&', 'và')

def mk_quest(adv_name, title, desc_lines, icon_id, x, y, rewards, deps=(), shape=None):
    assert (root / f'advancement/{adv_name}.json').exists(), f'Missing advancement sol:{adv_name}'
    qid = next_id()
    qid_by_adv[adv_name] = qid
    q = {
        'id': qid,
        'title': clean_ftb(title),
        'description': [clean_ftb(d) for d in desc_lines],
        'icon': {'id': fmt_item(icon_id)},
        'x': float(x),
        'y': float(y),
        'dependencies': [qid_by_adv[d] for d in deps],
        'tasks': [{
            'id': next_id(),
            'type': 'advancement',
            'icon': {'id': fmt_item(icon_id)},
            'advancement': 'sol:' + adv_name,
            'criterion': ''
        }],
        'rewards': build_rewards(rewards)
    }
    if shape:
        q['shape'] = shape
    return q

def mk_item_quest(key, item_id, title, desc_lines, x, y, rewards, deps=(), count=1, shape=None, icon_id=None, qmap=None):
    qid = next_id()
    if qmap is not None:
        qmap[key] = qid
    task = {
        'id': next_id(),
        'type': 'item',
        'item': {'id': fmt_item(item_id), 'count': 1}
    }
    if count > 1:
        task['count'] = count
    q = {
        'id': qid,
        'title': clean_ftb(title),
        'description': [clean_ftb(d) for d in desc_lines],
        'icon': {'id': fmt_item(icon_id or item_id)},
        'x': float(x),
        'y': float(y),
        'dependencies': [qmap[d] for d in deps] if qmap is not None else [],
        'tasks': [task],
        'rewards': build_rewards(rewards)
    }
    if shape:
        q['shape'] = shape
    return q

def mk_kill_quest(entity_id, title, desc_lines, icon_id, x, y, rewards, deps=(), value=1, shape=None):
    qid = next_id()
    q = {
        'id': qid,
        'title': clean_ftb(title),
        'description': [clean_ftb(d) for d in desc_lines],
        'icon': {'id': fmt_item(icon_id)},
        'x': float(x),
        'y': float(y),
        'dependencies': list(deps),
        'tasks': [{
            'id': next_id(),
            'type': 'kill',
            'entity': entity_id,
            'value': int(value)
        }],
        'rewards': build_rewards(rewards)
    }
    if shape:
        q['shape'] = shape
    return q

# Reward Tables (ChoiceReward targets)
STARTER_TABLE_HEX = reg_id('0000000000010001')
STARTER_TABLE_INT = int(STARTER_TABLE_HEX, 16)
DIAMOND_TABLE_HEX = reg_id('0000000000010002')
DIAMOND_TABLE_INT = int(DIAMOND_TABLE_HEX, 16)

wr(rt_dir / 'starter_weapon.snbt', js({
    'id': STARTER_TABLE_HEX,
    'title': 'Chọn Vũ Khí Khởi Đầu',
    'icon': {'id': 'epicfight:iron_longsword'},
    'loot_size': 1,
    'order_index': 0,
    'use_title': True,
    'rewards': [
        {'id': next_id(), 'item': {'id': w, 'count': 1}}
        for w in [
            'epicfight:iron_longsword',
            'epicfight:iron_tachi',
            'epicfight:iron_greatsword',
            'epicfight:iron_spear',
            'epicfight:iron_dagger',
            'epicfight:uchigatana',
        ]
    ]
}))

wr(rt_dir / 'diamond_weapon.snbt', js({
    'id': DIAMOND_TABLE_HEX,
    'title': 'Chọn Vũ Khí Kim Cương Epic Fight',
    'icon': {'id': 'epicfight:diamond_longsword'},
    'loot_size': 1,
    'order_index': 1,
    'use_title': True,
    'rewards': [
        {'id': next_id(), 'item': {'id': w, 'count': 1}}
        for w in [
            'epicfight:diamond_longsword',
            'epicfight:diamond_tachi',
            'epicfight:diamond_greatsword',
            'epicfight:diamond_spear',
            'epicfight:diamond_dagger',
        ]
    ]
}))

wr(q_root / 'data.snbt', js({
    'version': 13,
    'progression_mode': 'linear',
    'default_quest_shape': 'circle',
    'default_consume_items': False,
    'default_reward_team': False,
    'drop_book_on_death': False,
    'show_lock_icons': True,
    'grid_scale': 0.5
}))

G0 = reg_id('6100000000000001')
G1 = reg_id('6100000000000002')
G2 = reg_id('6100000000000003')
G3 = reg_id('6100000000000004')
G4 = reg_id('6100000000000005')

wr(q_root / 'chapter_groups.snbt', js({
    'chapter_groups': [
        {'id': G0, 'title': 'KHỞI ĐẦU • TU VIỆN QUANG MIỆN'},
        {'id': G1, 'title': 'HỒI I • LÒNG TIN VÀ VẾT LỆCH'},
        {'id': G2, 'title': 'HỒI II • VẾT NỨT VÀ NGHI NGỜ'},
        {'id': G3, 'title': 'HỒI III • SỰ THẬT VÀ NGAI MẶT TRỜI'},
        {'id': G4, 'title': 'NGOẠI TRUYỆN • TRANG BỊ, BOSS VÀ THÁP ĐÈN'},
    ]
}))

def write_chapter(idx, cid_hex, group_id, filename, title, icon_id, qlist):
    cid = reg_id(cid_hex)
    wr(ch_dir / f'{filename}.snbt', js({
        'id': cid,
        'group': group_id,
        'filename': filename,
        'title': clean_ftb(title),
        'icon': {'id': fmt_item(icon_id)},
        'order_index': idx,
        'default_quest_shape': 'circle',
        'default_hide_dependency_lines': False,
        'quests': qlist
    }))

# Chapter 0: Tu Viện Quang Miện
write_chapter(
    0, '6200000000000001', G0, 'ch00_tu_vien', '00 • Tu Viện Quang Miện', 'ochre_froglight',
    [
        mk_quest(
            'spawn_abbey', 'Đặt chân tới Tu Viện Quang Miện',
            [
                'Bạn tỉnh dậy giữa Tu Viện Quang Miện trên tầng mây.',
                'Bộ Trang Bị Khởi Đầu (Sổ Hành Hương, Balô, Khiên, Giáp Chuỗi, Công cụ & Đá Dịch Chuyển) đã được trao vào túi.',
                'Bấm vào phần thưởng Chọn Vũ Khí Khởi Đầu để chọn 1 trong 6 binh khí Epic Fight (Trường Kiếm, Thái Đao, Đại Kiếm, Trường Thương, Đoản Đao hoặc Uchigatana).'
            ],
            'ftbquests:book', 0.0, 0.0,
            [('__choice__', STARTER_TABLE_INT), ('cooked_beef', 8), ('sophisticatedbackpacks:feeding_upgrade', 1), ('spyglass', 1)],
            deps=(), shape='rsquare'
        ),
        mk_quest(
            'pledge', 'Khế Ước Cửu Tộc',
            [
                'Mở giao diện Khế Ước để chọn 1 trong 9 chủng tộc: Người, Điểu Tộc, Người Lùn, Tộc Băng, Thạch Tộc, Triều Tộc, Tinh Linh, Ác Quỷ hoặc Long Tộc.',
                'Mỗi tộc có 3 cấp tiến hóa (Cơ bản → Trung cấp → Cao cấp), ngoại hình 3D V3.2 riêng, Thánh Vật Tộc và đặc tính bị động.'
            ],
            'solrpg:vow_rebind_scroll', 2.5, 0.0,
            [('cataclysm:belt_of_beginner', 1), ('solrpg:vow_rebind_scroll', 1), ('solrpg:stat_reset_ash', 1), ('experience_bottle', 8)],
            deps=('spawn_abbey',), shape='diamond'
        ),
        mk_quest(
            'evolve_t2', 'Tiến Hóa Huyết Thống • Cấp 2',
            [
                'Mở Bảng Nhân Vật (phím K → tab Cửu Tộc) để tiến hóa lên Cấp 2 (Trung cấp).',
                'Điều kiện: 4 Tinh Chất Huyết Thống (hoặc Kết Tinh Quang Miện / Vật phẩm nâng cấp tộc) + đã qua Hồi I (Sao Hỏa) hoặc đạt Cấp 12.',
                'Ngoại hình 3D V3.2 phát triển và Thánh Vật Tộc tự nâng cấp!'
            ],
            'solrpg:corona_catalyst', 2.5, 2.0,
            [('solrpg:corona_catalyst', 1), ('solrpg:bloodline_essence', 2), ('golden_apple', 2), ('experience_bottle', 12)],
            deps=('pledge',), shape='hexagon'
        ),
        mk_quest(
            'evolve_t3', 'Thức Tỉnh Huyết Thống • Cấp 3',
            [
                'Tiến hóa lên Cấp 3 (Cao cấp) trong tab Cửu Tộc.',
                'Điều kiện: 8 Tinh Chất Huyết Thống (hoặc Lõi Bình Minh Cổ Đại / Vật phẩm nâng cấp tộc) + đã qua Hồi II (Sao Thiên Vương) hoặc đạt Cấp 25.',
                'Mở khóa ngoại hình 3D tối thượng V3.2, hào quang tộc và đặc tính bị động cấp 3!'
            ],
            'solrpg:primordial_dawn_core', 2.5, 4.0,
            [('solrpg:primordial_dawn_core', 1), ('solrpg:bloodline_essence', 4), ('enchanted_golden_apple', 1), ('netherite_ingot', 1)],
            deps=('evolve_t2',), shape='octagon'
        ),
        mk_quest(
            'q1', 'Lời Thề Dưới Mái Quang Miện',
            [
                'Chạm Hộ Vệ Dẫn Đường giữa đại sảnh.',
                "Mặt Trời đang tắt dần và tám chiếc chuông neo đã im tiếng. Hắn nhờ bạn thu hồi tám Huy Hiệu Chuông để 'giữ hộ' bình minh.",
                'Đừng quên nói chuyện với Aurelius ở bên cạnh.'
            ],
            'bell', 5.0, 0.0,
            [('iron_helmet', 1), ('iron_boots', 1), ('sophisticatedbackpacks:pickup_upgrade', 1), ('torch', 16)],
            deps=('pledge',), shape='rsquare'
        ),
        mk_quest(
            'q2', 'Giữ Thế Cùng Kael',
            [
                'Chạm Bàn Tập phía tây để học Guard, Roll và Parrying từ Kael.',
                'Nhấn phím dấu huyền dưới Esc để đổi thế chiến đấu. Nhận Thái Đao Sắt, Áo Giáp Sắt và Ấn Sao Thủy.',
                'Dùng bệ Hạ Giới ở phía nam Tu Viện để xuống Overworld (dùng /trigger tdmenu để xin lại ấn).'
            ],
            'epicfight:iron_tachi', 7.5, 0.0,
            [('iron_leggings', 1), ('bow', 1), ('arrow', 32), ('golden_carrot', 4)],
            deps=('q1',), shape='rsquare'
        ),
    ]
)

# Chapters 1-8: 8 Planets
planets = [
    dict(
        idx=1, cid='6200000000000002', grp=G1, fn='ch01_sao_thuy',
        title='I • Sao Thủy | Thành Nhật Thực', icon='polished_basalt',
        prev_adv='q2',
        q_a1=('Hầm Tro Xưởng Đúc', ['Overworld X384 Z128. Dùng ấn tại Overworld để lần theo đốm sáng và cột lửa tới phế tích.'], 'compass', [('cooked_beef', 6), ('waystones:return_scroll', 1)]),
        q_a2=('Hạ Người Đóng Cửa', ['Gõ trụ đánh thức Vindicator (42 HP) giữ Chìa • Sao Thủy.', 'Về bệ X0 Z0 lên Tu Viện, cầm chìa chạm bệ Sao Thủy.'], 'tripwire_hook', [('iron_ingot', 8), ('epicfight:iron_greatsword', 1)]),
        q_a3=('Đặt chân tới Thành Nhật Thực', ['Nắng thiêu chính ngọ cố định; luôn bám mái đá theo cầu bắc.', 'Nhánh đầu tiên rẽ trái tới Sổ Bà Giữ Lò.'], 'polished_basalt', [('cooked_porkchop', 8), ('sophisticatedbackpacks:copper_backpack', 1)]),
        q_b1=('Sổ Bà Giữ Lò', ['Nhánh tây 1: thợ đúc vẫn đang rót vàng lúc chuông kêu, có người áo trắng đứng sau ống khói.', 'Trở ra cầu, nhánh thứ hai rẽ phải tới Bia Xưởng Đúc.'], 'lectern', [('copper_ingot', 8), ('experience_bottle', 6)]),
        q_b2=('Bia Xưởng Đúc', ['Nhánh đông: chuông sắt chỉ được kéo lên sau khi khuôn vàng đã nguội.', 'Tìm đường xuống giếng tại nhánh thứ ba phía tây.'], 'anvil', [('golden_apple', 2), ('gold_ingot', 6)]),
        q_b3=('Vết Khắc Giếng & Gương Nhật Thực', ['Xuống bậc phía bắc giếng đọc vết khắc cuối.', 'Tại sân Z−59, xoay Gương tây và Gương đông đủ 2/2 rồi bấm Thu sáng.'], 'tinted_glass', [('ender_pearl', 2), ('awakened:relic_focus_lens', 1)]),
        q_b4=('Mở Cửa Lò Chuông', ['Vào đại điện Z−84 đánh thức kẻ canh giữ.', 'Chú ý chuông reo để né khỏi vòng lửa dưới chân.'], 'shield', [('shield', 1), ('cataclysm:black_steel_ingot', 2)]),
        q_b5=('Hạ Overseer & Harbinger • Vệ Tinh Cháy', ['Hạ Overseer, chạm lại bệ và thắng Harbinger • Vệ Tinh Cháy.', 'Bám sát chân tháp tránh tia quét; mang cung khi vệ tinh lên cao.'], 'cataclysm:black_steel_sword', [('cataclysm:black_steel_sword', 1), ('awakened:relic_vital_core', 1), ('diamond', 4)]),
        q_next=('Hồi Âm I • Lưỡi Chuông Mất Tích', ['Về Tu Viện đọc Hồi Âm, nghe Dẫn Đường giải thích và nhận Ấn Sao Kim.'], 'echo_shard', [('cooked_beef', 8), ('sophisticatedbackpacks:stack_upgrade_starter_tier', 1)]),
        side=('Thư của Miên (1/8) • Hai Cái Bóng', ['Rẽ đông tới mái xa cạnh đầu cầu nhận bức thư đầu tiên của Miên.'], [('sophisticatedbackpacks:magnet_upgrade', 1), ('emerald', 6)]),
        relic=('Cổ vật • Gương Đen', ['Từ đài đến, rẽ trái theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.'], [('awakened:catalyst', 1), ('experience_bottle', 8)]),
        vault=None
    ),
    dict(
        idx=2, cid='6200000000000003', grp=G1, fn='ch02_sao_kim',
        title='II • Sao Kim | Địa Cung Hổ Phách', icon='honeycomb_block',
        prev_adv='q12',
        q_a1=('Đền Đồng Gỉ', ['Overworld X-480 Z256. Dùng ấn Sao Kim để tìm đền đồng bị sương vàng ăn mòn.'], 'compass', [('cooked_beef', 6), ('waystones:return_scroll', 2)]),
        q_a2=('Hạ Kẻ Đếm Hơi Thở', ['Đánh bại Evoker canh giữ Chìa • Sao Kim.', 'Về bệ X0 Z0 lên Tu Viện mở cổng Sao Kim.'], 'tripwire_hook', [('cataclysm:black_steel_ingot', 2), ('cataclysm:black_steel_targe', 1)]),
        q_a3=('Bước vào Địa Cung Hổ Phách', ['Bầu trời mưa axit; ghé bệ lọc gần bia để hạ nhiệt độc.', 'Theo cầu bắc, rẽ trái tới Sổ Thợ Van.'], 'honeycomb_block', [('golden_carrot', 6), ('golden_apple', 2)]),
        q_b1=('Sổ Thợ Van', ['Sứ giả Tu Viện khuyên khóa van trên để tránh nước bẩn.', 'Trở ra cầu, rẽ phải tới Bia Nhà Trẻ.'], 'lectern', [('diamond', 2), ('experience_bottle', 8)]),
        q_b2=('Bia Nhà Trẻ', ['Bể nước sạch ở đáy vẫn vơi đi từng đêm dù chẳng ai dùng.', 'Đi nhánh thứ ba phía tây xuống giếng.'], 'anvil', [('golden_apple', 3), ('awakened:energy_bar', 4)]),
        q_b3=('Nhật Ký Đáy Bể & Ống Áp Suất', ['Đọc nhật ký dưới giếng về đường ống đồng nối thẳng lên Tu Viện.', 'Tại sân Z−59: nối Ống dẫn → nạp Bộ lọc 2 vạch → bấm Van xả.'], 'waxed_copper_grate', [('ender_pearl', 3), ('awakened:relic_vital_core', 1)]),
        q_b4=('Xuống Hầm 3 Tầng (Z−69 → Y5)', ['Mở nắp thang Z−71; giải 2 trạm mỗi tầng để mở thang Z−128 xuống đáy Y5.'], 'ladder', [('sophisticatedbackpacks:iron_backpack', 1), ('torch', 16)]),
        q_b5=('Hạ Monstrosity & Nether Gauntlet', ['Hạ Netherite Monstrosity, chạm lại bệ và thắng Nether Gauntlet • Quả đấm địa nhiệt.', 'Giữ lối ra phía nam trống; né sang bên khi cánh tay lao tới.'], 'cataclysm:belt_of_monstrosity', [('cataclysm:belt_of_monstrosity', 1), ('epicfight:diamond_longsword', 1), ('diamond', 4)]),
        q_next=('Hồi Âm II • Nước Bốc Hơi', ['Về Tu Viện đọc Hồi Âm và nhận Ấn Sao Hỏa.'], 'echo_shard', [('cooked_beef', 8), ('bosses_of_mass_destruction:brimstone_nectar', 1)]),
        side=('Thư của Miên (2/8) • Bể Nước Lại Vơi', ['Rẽ đông tới mái xa cạnh đầu cầu nhận thư thứ hai của Miên.'], [('sophisticatedbackpacks:crafting_upgrade', 1), ('emerald', 6)]),
        relic=('Cổ vật • Vườn Lọc Mây', ['Từ đài đến, rẽ phải theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.'], [('awakened:honed_catalyst', 1), ('experience_bottle', 10)]),
        vault=None
    ),
    dict(
        idx=3, cid='6200000000000004', grp=G1, fn='ch03_sao_hoa',
        title='III • Sao Hỏa | Hạm Điện Sa Phong', icon='red_sandstone',
        prev_adv='q22',
        q_a1=('Doanh Trại Cát Đỏ', ['Overworld X192 Z-640. Dùng ấn Sao Hỏa tìm doanh trại trinh sát cũ.'], 'compass', [('cooked_beef', 6), ('waystones:warp_scroll', 2)]),
        q_a2=('Hạ Chiến Thú Cờ Rách', ['Hạ Ravager giữ Chìa • Sao Hỏa.', 'Về Tu Viện mở cổng sang Hạm Điện Sa Phong.'], 'tripwire_hook', [('cataclysm:necklace_of_the_desert', 1), ('iron_ingot', 8)]),
        q_a3=('Đặt chân tới Hạm Điện Sa Phong', ['Bão bụi đỏ gây mù từng đợt; giữ đèn và bám cầu.', 'Nhánh thứ nhất rẽ trái tới Sổ Trinh Sát.'], 'red_sandstone', [('golden_carrot', 8), ('diamond_helmet', 1)]),
        q_b1=('Sổ Trinh Sát', ['Người về nhà buộc cờ đỏ ở tay trái; cổng bắc đã bị cát chôn.', 'Rẽ phải tới Bia Đội Cứu Hộ.'], 'lectern', [('diamond', 2), ('experience_bottle', 10)]),
        q_b2=('Bia Đội Cứu Hộ', ['Hàng cờ mới bị khâu ngược, chỉ thẳng về một mái nhà duy nhất.', 'Tìm đường xuống giếng tại nhánh thứ ba phía tây.'], 'anvil', [('golden_apple', 3), ('cataclysm:ancient_metal_ingot', 2)]),
        q_b3=('Giếng Băng Cổ & Hàng Cờ Bão', ['Chạm máy khoan cạnh bia giếng lấy lõi băng trước.', 'Ra sân Z−59 bấm theo bão từ đông: Cờ trắng → Cờ đỏ → Bơm nước.'], 'packed_ice', [('ender_pearl', 3), ('awakened:relic_duelists_edge', 1)]),
        q_b4=('Mở Cổng Hào Thành', ['Vào đại điện Z−84 đánh thức kẻ canh giữ sau thành cát.'], 'shield', [('diamond_boots', 1), ('cataclysm:black_steel_axe', 1)]),
        q_b5=('Hạ Varkos & Wroughtnaut • Thiết Giáp Sa Mạc', ['Hạ Varkos, chạm lại bệ và thắng Wroughtnaut • Thiết giáp sa mạc.', 'Chờ cú bổ nặng ghim xuống đất rồi vòng ra sau đánh vào lưng.'], 'cataclysm:ancient_spear', [('cataclysm:ancient_spear', 1), ('awakened:relic_power_prism', 1), ('diamond_chestplate', 1)]),
        q_next=('Hồi Âm III • Lá Cờ Một Mái', ['Kết thúc Hồi I; về Tu Viện nghe Aurelius và nhận Ấn Sao Mộc.'], 'echo_shard', [('golden_carrot', 8), ('sophisticatedbackpacks:stack_upgrade_tier_1', 1)]),
        side=('Thư của Miên (3/8) • Cờ Phía Đông Khâu Trái', ['Rẽ đông tới mái xa cạnh đầu cầu nhận thư thứ ba của Miên.'], [('sophisticatedbackpacks:smelting_upgrade', 1), ('emerald', 8)]),
        relic=('Cổ vật • Hành Lang Xương', ['Từ đài đến, rẽ trái theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.'], [('awakened:refined_catalyst', 1), ('experience_bottle', 12)]),
        vault=None
    ),
    dict(
        idx=4, cid='6200000000000005', grp=G2, fn='ch04_sao_moc',
        title='IV • Sao Mộc | Pháo Đài Lôi Tích', icon='amethyst_block',
        prev_adv='q32',
        q_a1=('Đỉnh Sét Cháy', ['Overworld X720 Z430. Phế tích mang mùi tro lửa từ lò Tu Viện — kẻ thù đang đi trước một bước.'], 'compass', [('cooked_beef', 8), ('waystones:warp_scroll', 2)]),
        q_a2=('Hạ Kẻ Cuồng Hỏa', ['Hạ Ignited Berserker canh giữ Chìa • Sao Mộc.', 'Về Tu Viện mở cổng sang Pháo Đài Lôi Tích.'], 'tripwire_hook', [('cataclysm:berserker_soul_amulet', 1), ('cataclysm:blazing_bone', 2)]),
        q_a3=('Bước vào Pháo Đài Lôi Tích', ['Gió tây–đông đẩy mạnh và trọng lực nhẹ.', 'Theo cầu bắc rẽ trái tới Sổ Thợ Sét.'], 'amethyst_block', [('golden_carrot', 8), ('diamond_leggings', 1)]),
        q_b1=('Sổ Thợ Sét', ['Vị khách Tu Viện ghi tên từng người còn sống vào sổ đồng.', 'Rẽ phải tới Bia Tháp Sấm.'], 'lectern', [('diamond', 3), ('experience_bottle', 12)]),
        q_b2=('Bia Tháp Sấm', ['Tên ai vừa được đọc lên thì cột thu sét cạnh nhà người ấy tắt ngấm.', 'Xuống giếng nhánh tây đọc mạch khóa chéo.'], 'anvil', [('golden_apple', 3), ('arrow', 32)]),
        q_b3=('Mạch Giếng & 3 Cột Thu Sét', ['Cột giữa đảo cả 3 mạch; hai cột ngoài đảo chính nó và cột giữa.', 'Thắp sáng cả 3 cột (111) tại sân Z−59 để mở đại điện.'], 'lightning_rod', [('ender_pearl', 4), ('awakened:relic_swift_cells', 1)]),
        q_b4=('Mở Lò Sấm', ['Vào đại điện Z−84. Chuẩn bị cung và nhiều tên trước khi chạm bệ.'], 'bow', [('cataclysm:cursed_bow', 1), ('arrow', 64)]),
        q_b5=('Hạ Ender Guardian & Night Lich', ['Hạ Ender Guardian, chạm lại bệ và thắng Night Lich • Chủ nhân mắt bão.', 'Mang cung và nhiều tên; dịch chuyển ngang khi thấy sao chổi.'], 'bosses_of_mass_destruction:soul_star', [('bosses_of_mass_destruction:soul_star', 2), ('awakened:relic_stamina_matrix', 1), ('epicfight:diamond_tachi', 1)]),
        q_next=('Hồi Âm IV • Tên Bị Đọc Lên', ['Về Tu Viện hỏi kín Aurelius về nét chữ khắc trên chuông và nhận Ấn Sao Thổ.'], 'echo_shard', [('golden_carrot', 10), ('sophisticatedbackpacks:gold_backpack', 1)]),
        side=('Thư của Miên (4/8) • Kẻ Hỏi Tên Người Sống', ['Rẽ đông tới mái xa cạnh đầu cầu nhận thư thứ tư của Miên.'], [('sophisticatedbackpacks:advanced_feeding_upgrade', 1), ('emerald', 8)]),
        relic=('Cổ vật • Cuộn Thu Sét', ['Từ đài đến, rẽ phải theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.'], [('awakened:focused_catalyst', 1), ('experience_bottle', 14)]),
        vault=None
    ),
    dict(
        idx=5, cid='6200000000000006', grp=G2, fn='ch05_sao_tho',
        title='V • Sao Thổ | Vương Điện Vành Đai', icon='gold_block',
        prev_adv='q42',
        q_a1=('Hầm Mộ Tro Vàng', ['Overworld X-820 Z-320. Quanh trụ đá xếp hình vành đai bị khoét khuyết một cung tròn.'], 'compass', [('cooked_beef', 8), ('waystones:warp_scroll', 2)]),
        q_a2=('Hạ Vệ Binh Lửa Tàn', ['Hạ Ignited Revenant giữ Chìa • Sao Thổ.', 'Về Tu Viện mở cổng sang Vương Điện Vành Đai.'], 'tripwire_hook', [('cataclysm:blazing_grips', 1), ('gold_ingot', 6)]),
        q_a3=('Đặt chân tới Vương Điện Vành Đai', ['Lối lát đá trắng tăng tốc chạy; bụi vành đai dày đặc.', 'Nhánh đầu rẽ trái tới Sổ Người Gác Lăng.'], 'gold_block', [('golden_carrot', 8), ('experience_bottle', 10)]),
        q_b1=('Sổ Người Gác Lăng', ['Mộ đức vua nằm giữa mộ hai người con; bóng vành quét từ tây sang đông.', 'Rẽ phải tới Bia Thợ Đá.'], 'lectern', [('diamond', 3), ('awakened:relic_kinetic_band', 1)]),
        q_b2=('Bia Thợ Đá', ['Có một lỗ tròn bị khoét sạch giữa vành đai như bị lấy đi làm kính đèn.', 'Xuống giếng nhánh tây đọc bia đồng hồ.'], 'anvil', [('golden_apple', 4), ('cataclysm:ancient_metal_ingot', 2)]),
        q_b3=('Bia Đồng Hồ & Khớp Vành Đai', ['Vành ngoài kéo cả vành trong thêm 1 nấc (mỗi vòng 4 nấc).', 'Đưa cả hai về số 0 rồi bấm Khớp vòng tại sân Z−59.'], 'clock', [('ender_pearl', 4), ('bosses_of_mass_destruction:charged_ender_pearl', 2)]),
        q_b4=('Xuống Lăng Tầng Sâu', ['Vào đại điện Z−84, chuẩn bị phá trụ phụ khi lõi khép lại.'], 'shield', [('cataclysm:sturdy_boots', 1), ('netherite_scrap', 2)]),
        q_b5=('Hạ Ancient Remnant & Obsidilith', ['Hạ Ancient Remnant, chạm lại bệ và thắng Obsidilith • Trụ vành đai.', 'Khi lõi khép lại, phá các trụ phụ trước; để ý mặt sàn phát sáng.'], 'bosses_of_mass_destruction:obsidian_heart', [('bosses_of_mass_destruction:obsidian_heart', 1), ('awakened:relic_warding_plate', 1), ('netherite_scrap', 3)]),
        q_next=('Hồi Âm V • Lỗ Khuyết Đèn Tu Viện', ['Về Tu Viện đối chất Dẫn Đường về ngọn đèn trên trần và nhận Ấn Sao Thiên Vương.'], 'echo_shard', [('golden_carrot', 10), ('netherite_ingot', 1)]),
        side=('Thư của Miên (5/8) • Chiếc Vành Nhẹ Hẳn Đi', ['Rẽ đông tới mái xa cạnh đầu cầu nhận thư thứ năm của Miên.'], [('sophisticatedbackpacks:advanced_pickup_upgrade', 1), ('emerald', 10)]),
        relic=('Cổ vật • Vườn Vành Đai', ['Từ đài đến, rẽ trái theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.'], [('awakened:precise_catalyst', 1), ('experience_bottle', 16)]),
        vault=('vault4', 'Mảnh Vành Trong', ['Tìm mảnh vành trong tại X16 Z−96, trong điện lục giác trên mây.'], 'cataclysm:bone_reptile_helmet', [('cataclysm:bone_reptile_helmet', 1), ('diamond', 4)])
    ),
    dict(
        idx=6, cid='6200000000000007', grp=G2, fn='ch06_sao_thien_vuong',
        title='VI • Sao Thiên Vương | Cung Tuyết Tâm', icon='blue_ice',
        prev_adv='q52',
        q_a1=('Hầm Băng Lệch Trục', ['Overworld X-210 Z920. Tuyết rơi ngược chiều gió quanh trụ đá băng giá.'], 'compass', [('cooked_beef', 8), ('waystones:warp_scroll', 2)]),
        q_a2=('Hạ Kẻ Quên Bình Minh', ['Hạ Aptrgangr giữ Chìa • Sao Thiên Vương.', 'Về Tu Viện mở cổng sang Cung Tuyết Tâm.'], 'tripwire_hook', [('cataclysm:cursium_ingot', 2), ('iron_ingot', 8)]),
        q_a3=('Bước vào Cung Tuyết Tâm', ['Đêm cực nghiêng trục: nửa đông lạnh chậm, nửa tây nhanh.', 'Theo cầu bắc rẽ trái tới Sổ Đài Cực Quang.'], 'blue_ice', [('golden_carrot', 10), ('cataclysm:cursium_boots', 1)]),
        q_b1=('Sổ Đài Cực Quang', ['Đèn lam chỉ đường tắt đúng hôm ngọn đèn thứ năm ở Tu Viện bật sáng.', 'Rẽ phải tới Bia Làng Tuyết.'], 'lectern', [('diamond', 3), ('experience_bottle', 14)]),
        q_b2=('Bia Làng Tuyết', ['Người già bảo lửa trên kia đang hút ngược hơi ấm từ dưới này lên.', 'Xuống giếng nhánh tây đọc vết khắc trong băng.'], 'anvil', [('golden_apple', 4), ('mowziesmobs:ice_crystal', 1)]),
        q_b3=('Vết Khắc Băng & Trả Đêm Cực', ['Tại sân Z−59: tích Bình minh x2 làm tan băng → xoay Thiên cầu → trả ánh sáng lại cho Đêm cực.'], 'sea_lantern', [('ender_pearl', 4), ('awakened:relic_stamina_matrix', 1)]),
        q_b4=('Mở Cửa Điện Cực Quang', ['Vào đại điện Z−84 đối mặt tướng quân đêm dài và Hàm Băng.'], 'shield', [('cataclysm:cursium_leggings', 1), ('netherite_scrap', 2)]),
        q_b5=('Hạ Maledictus & Frostmaw • Hàm Băng', ['Hạ Maledictus, chạm lại bệ và thắng Frostmaw • Hàm băng.', 'Tránh đứng thẳng trước luồng băng; dùng cột đá cắt đường ngắm của xạ thủ.'], 'cataclysm:soul_render', [('cataclysm:soul_render', 1), ('awakened:relic_flux_conduit', 1), ('netherite_scrap', 3)]),
        q_next=('Hồi Âm VI • Làng Quên Bình Minh', ['Kết thúc Hồi II; về Tu Viện đọc Hồi Âm và nhận Ấn Sao Hải Vương.'], 'echo_shard', [('golden_carrot', 12), ('sophisticatedbackpacks:diamond_backpack', 1)]),
        side=('Thư của Miên (6/8) • Người Cuối Cùng Nhớ Nắng', ['Rẽ đông tới mái xa cạnh đầu cầu nhận thư thứ sáu của Miên.'], [('sophisticatedbackpacks:advanced_magnet_upgrade', 1), ('emerald', 10)]),
        relic=('Cổ vật • Kim Băng', ['Từ đài đến, rẽ phải theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.'], [('awakened:relic_wardens_eye', 1), ('experience_bottle', 16)]),
        vault=None
    ),
    dict(
        idx=7, cid='6200000000000008', grp=G3, fn='ch07_sao_hai_vuong',
        title='VII • Sao Hải Vương | Điện Triều Thẳm', icon='dark_prismarine',
        prev_adv='q62',
        q_a1=('Vòm Biển Cạn', ['Overworld X970 Z-610. Trụ đá ướt muối biển giữa rừng sâu báo hiệu cõi cuối cùng của ngoại hệ.'], 'compass', [('cooked_beef', 10), ('waystones:warp_scroll', 2)]),
        q_a2=('Hạ Kẻ Gác Triều Đen', ['Hạ Deepling Brute canh giữ Chìa • Sao Hải Vương.', 'Về Tu Viện mở cổng sang Điện Triều Thẳm.'], 'tripwire_hook', [('cataclysm:azure_sea_shield', 1), ('cataclysm:crystallized_coral', 2)]),
        q_a3=('Đặt chân tới Điện Triều Thẳm', ['Áp suất nghiền nát và gió đổi nhịp 3 pha.', 'Theo cầu bắc rẽ trái tới Sổ Thủy Triều.'], 'dark_prismarine', [('golden_carrot', 10), ('netherite_ingot', 2)]),
        q_b1=('Sổ Thủy Triều', ['Bậc bốn ngập, bậc sáu gãy — chỉ còn bậc năm khô ráo để nghe tiếng vọng.', 'Rẽ phải tới Danh Sách Đen.'], 'lectern', [('diamond', 4), ('experience_bottle', 16)]),
        q_b2=('Danh Sách Đen', ['Mật lệnh rơi từ Tu Viện ghi rõ thứ tự ngắt lửa bảy cõi, kết thúc ở Trái Đất.', 'Xuống giếng nhánh tây đọc bia cân áp.'], 'anvil', [('golden_apple', 4), ('awakened:relic_tidecaller_pearl', 1)]),
        q_b3=('Bia Cân Áp & Ba Nhịp Gió', ['Tại sân Z−59, quan sát nhịp gió: mở Cửa tây khi Gió tây → mở Cửa đông khi Gió đông → bấm Cân áp lúc Gió lặng.'], 'prismarine_crystals', [('ender_pearl', 4), ('cataclysm:essence_of_the_storm', 1)]),
        q_b4=('Xuống Hầm Vực Sâu 3 Tầng (Z−69 → Y5)', ['Mở nắp thang Z−71; giải 2 trạm mỗi tầng theo thang Z−128 tới đáy vực Y5.'], 'ladder', [('cataclysm:coral_spear', 1), ('enchanted_golden_apple', 2)]),
        q_b5=('Hạ Leviathan & Scylla • Nữ Chúa Vực Sâu', ['Hạ Leviathan, chạm lại bệ và thắng Scylla • Nữ chúa vực sâu.', 'Di chuyển chéo qua sóng; chừa khoảng trống phía sau khi sét đánh.'], 'cataclysm:tidal_claws', [('cataclysm:tidal_claws', 1), ('awakened:relic_titans_heart', 1), ('netherite_ingot', 2)]),
        q_next=('Hồi Âm VII • Bảy Tiếng Không Về', ['Về Tu Viện đọc Hồi Âm và nhận Ấn cuối cùng dẫn về Thánh Đường Trái Đất.'], 'echo_shard', [('golden_carrot', 12), ('sophisticatedbackpacks:everlasting_upgrade', 1)]),
        side=('Thư của Miên (7/8) • Tiếng Thở Sau Lớp Kính', ['Rẽ đông tới mái xa cạnh đầu cầu nhận thư thứ bảy của Miên.'], [('sophisticatedbackpacks:stack_upgrade_tier_2', 1), ('emerald', 12)]),
        relic=('Cổ vật • Đèn Vực Sâu', ['Từ đài đến, rẽ trái theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.'], [('awakened:perfect_catalyst', 1), ('experience_bottle', 18)]),
        vault=('vault6', 'Ký Ức Vực Sâu', ['Tìm mảnh ký ức ở tầng ba tại X7 Z−113.'], 'cataclysm:gauntlet_of_guard', [('cataclysm:gauntlet_of_guard', 1), ('diamond', 4)])
    ),
    dict(
        idx=8, cid='6200000000000009', grp=G3, fn='ch08_trai_dat',
        title='VIII • Trái Đất | Thánh Đường Mộc Tâm', icon='moss_block',
        prev_adv='q72',
        q_a1=('Rễ Đá Cuối Cùng', ['Overworld X-1100 Z620. Trụ đá bị rễ cây cổ thụ quấn chặt thành lồng giam.'], 'compass', [('cooked_beef', 10), ('waystones:warp_scroll', 2)]),
        q_a2=('Hạ Cổ Tượng Giữ Rễ', ['Hạ Ender Golem giữ Chìa • Trái Đất.', 'Về Tu Viện mở cánh cổng thứ tám tới Thánh Đường Mộc Tâm.'], 'tripwire_hook', [('cataclysm:void_core', 1), ('cataclysm:enderite_ingot', 2)]),
        q_a3=('Bước vào Thánh Đường Mộc Tâm', ['Quê hương Overworld tại X1600 — tán cây cổ thụ đang khô héo vì ký sinh tro tàn.', 'Rẽ trái tới Sổ Thánh Đường.'], 'moss_block', [('golden_carrot', 12), ('epicfight:netherite_longsword', 1)]),
        q_b1=('Sổ Thánh Đường', ['Chỉ cột giữa còn nguyên những rễ già ôm lấy lời thề đầu tiên.', 'Rẽ phải tới Bia Lời Thề Gốc.'], 'lectern', [('diamond', 4), ('experience_bottle', 18)]),
        q_b2=('Bia Lời Thề Gốc', ['Tám chiếc chuông có thể tự nuôi nhau — nếu có người dám cắt đứt ngai vàng cũ.', 'Xuống giếng nhánh tây đọc Bia Mùa Sinh Trưởng.'], 'anvil', [('golden_apple', 5), ('awakened:relic_scales_of_judgment', 1)]),
        q_b3=('Bia Mùa Sinh Trưởng & Cây Cổ Thụ', ['Tại sân Z−59: mở Kênh nước → Gieo hạt → tưới Kênh nước lần 2 cho cây nở hoa hồng → Thu quả.'], 'cherry_sapling', [('ender_pearl', 4), ('bosses_of_mass_destruction:crystal_fruit', 4)]),
        q_b4=('Mở Cửa Rễ Cổ', ['Vào đại điện Z−84 đối đầu Arbiter và thanh tẩy Đóa Hoa Ký Sinh.'], 'shield', [('cataclysm:ignitium_helmet', 1), ('enchanted_golden_apple', 2)]),
        q_b5=('Hạ Arbiter & Thanh Tẩy Void Blossom', ['Hạ Arbiter, chạm lại bệ và thắng Void Blossom • Đóa hoa ký sinh.', 'Phá chồi hồi máu trước rồi dồn vào hoa mẹ; đừng đứng yên giữa bào tử.', 'Ở lại bên gốc cây để nghe lời chứng cuối cùng.'], 'cataclysm:ignitium_chestplate', [('cataclysm:ignitium_chestplate', 1), ('awakened:relic_iron_charm', 1), ('enchanted_golden_apple', 2)]),
        q_next=None,
        side=('Thư của Miên (8/8) • Đừng Để Hắn Thắp Đủ Đèn', ['Rẽ đông tới mái xa cạnh đầu cầu nhận bức thư cuối cùng của Miên.'], [('sophisticatedbackpacks:netherite_backpack', 1), ('emerald', 16)]),
        relic=('Cổ vật • Thiên Cầu Rêu', ['Từ đài đến, rẽ phải theo cầu hẹp. Chạm lõi sáng trước khi xuống thành.'], [('awakened:relic_power_prism', 1), ('experience_bottle', 20)]),
        vault=None
    ),
]

PLANET_SLUGS = ['mercury', 'venus', 'mars', 'jupiter', 'saturn', 'uranus', 'neptune', 'earth']
CURIO_SLUGS = ['black_mirror', 'cloud_filter', 'bone_armor', 'storm_coil', 'ring_garden', 'frost_needle', 'abyss_lamp', 'moss_orrery']
for p in planets:
    i = p['idx'] - 1
    b = 10 * i
    slug = PLANET_SLUGS[i]
    qlist = [
        mk_quest(f'q{b+3}', p['q_a1'][0], p['q_a1'][1], f'solrpg:seal_{slug}', 0.0, 0.0, p['q_a1'][3], deps=(p['prev_adv'],)),
        mk_quest(f'q{b+4}', p['q_a2'][0], p['q_a2'][1], f'solrpg:key_{slug}', 2.0, 0.0, p['q_a2'][3], deps=(f'q{b+3}',)),
        mk_quest(f'q{b+5}', p['q_a3'][0], p['q_a3'][1], p['q_a3'][2], 4.0, 0.0, p['q_a3'][3], deps=(f'q{b+4}',), shape='rsquare'),
        mk_quest(f'q{b+6}', p['q_b1'][0], p['q_b1'][1], p['q_b1'][2], 4.0, 2.0, p['q_b1'][3], deps=(f'q{b+5}',)),
        mk_quest(f'q{b+7}', p['q_b2'][0], p['q_b2'][1], p['q_b2'][2], 6.0, 2.0, p['q_b2'][3], deps=(f'q{b+6}',)),
        mk_quest(f'q{b+8}', p['q_b3'][0], p['q_b3'][1], p['q_b3'][2], 8.0, 2.0, p['q_b3'][3], deps=(f'q{b+7}',), shape='diamond'),
        mk_quest(f'q{b+9}', p['q_b4'][0], p['q_b4'][1], p['q_b4'][2], 10.0, 2.0, p['q_b4'][3], deps=(f'q{b+8}',), shape='diamond'),
        mk_quest(f'q{b+10}', p['q_b5'][0], p['q_b5'][1], p['q_b5'][2], 12.0, 2.0, p['q_b5'][3], deps=(f'q{b+9}',), shape='hexagon'),
    ]
    if p['q_next']:
        qlist.append(mk_quest(f'q{b+12}', p['q_next'][0], p['q_next'][1], f'solrpg:medal_{slug}', 14.0, 2.0, p['q_next'][3], deps=(f'q{b+10}',), shape='rsquare'))
    qlist.append(mk_quest(f'side{i}', p['side'][0], p['side'][1], f'solrpg:mien_letter_{i+1}', 4.0, 4.0, p['side'][2], deps=(f'q{b+5}',), shape='pentagon'))
    qlist.append(mk_quest(f'relic{i}', p['relic'][0], p['relic'][1], f'solrpg:curio_{CURIO_SLUGS[i]}', 6.0, 4.0, p['relic'][2], deps=(f'q{b+5}',), shape='diamond'))
    if p['vault']:
        v_adv, v_title, v_desc, v_icon, v_rew = p['vault']
        v_icon = 'solrpg:memory_inner_ring' if i == 4 else 'solrpg:memory_abyss_echo'
        qlist.append(mk_quest(v_adv, v_title, v_desc, v_icon, 8.0, 4.0, v_rew, deps=(f'q{b+5}',), shape='diamond'))
    write_chapter(p['idx'], p['cid'], p['grp'], p['fn'], p['title'], p['icon'], qlist)

# Chapter 9: Cõi Mặt Trời
write_chapter(
    9, '620000000000000A', G3, 'ch09_mat_troi', 'IX • Mặt Trời | Đài Thiêu Nhật', 'solrpg:free_dawn',
    [
        mk_quest(
            'enter_sun', 'Cánh Cửa Thứ Tám • Tu Viện Bốc Cháy',
            [
                'Tu Viện đã bị kéo sang cõi Mặt Trời (sol:nhat).',
                'Nói chuyện với Bóng Cũ và đọc bốn Vọng Âm dọc lối bắc — kho lưỡi chuông, sổ quặng sống, gương không bóng và bức thư bỏ trống ngày về của Miên.',
                'Chuẩn bị giáp và đồ hồi phục trước khi bước vào Đài Thiêu Nhật.'
            ],
            'solrpg:sun_echo_clapper', 0.0, 0.0,
            [('cataclysm:bulwark_of_the_flame', 1), ('cataclysm:ignitium_boots', 1), ('enchanted_golden_apple', 3)],
            deps=('q80',), shape='rsquare'
        ),
        mk_quest(
            'q81', 'Ngai Mặt Trời • Tiếng chuông thứ tám',
            [
                'Hạ Ignis • Đao Phủ Quang Miện, chạm lại bệ và đánh bại Umvuthi, Vua Nhật Thực.',
                'Lời dặn của Kael: ưu tiên hạ các tư tế chữa trị trước; khi ánh sáng tụ vào tâm ngai, rời xa ngay lập tức.',
                'Đánh bại Ngài để tám chiếc chuông đồng loạt ngân vang — trả lại bình minh tự do cho cả tám cõi!'
            ],
            'solrpg:free_dawn', 3.5, 0.0,
            [('solrpg:free_dawn', 1), ('nether_star', 1), ('mowziesmobs:sol_visage', 1), ('cataclysm:the_incinerator', 1), ('awakened:cordon_spear', 1)],
            deps=('enter_sun',), shape='hexagon'
        ),
    ]
)

# Chapter 10: Ngoại Truyện • Tháp Đèn & Đảo Hầm
side_quests = []
for i in range(10):
    dep_adv = f'q{10*i+5}' if i < 8 else ('enter_sun' if i == 8 else 'q1')
    sky_bonus = ('waystones:warp_dust', 4) if i < 3 else (('awakened:catalyst', 1) if i < 6 else (('ender_pearl', 4) if i < 8 else ('diamond', 3)))
    deep_bonus = ('iron_ingot', 6) if i < 3 else (('gold_ingot', 6) if i < 6 else (('diamond', 3) if i < 8 else ('netherite_scrap', 2)))
    side_quests.append(mk_quest(
        f'sky{i}', f'{realms[i]} • {upper[i]}',
        [
            'Rời sân chính đi xa hơn 320 khối tìm tháp đèn có cột sáng vươn lên trời (Y232).',
            'Kích hoạt hai cánh tây – đông rồi chạm lõi phía bắc để nhận tinh chất tộc và phần thưởng.'
        ],
        'feather', i * 2.0, 0.0,
        [('golden_carrot', 6), ('experience_bottle', 8), sky_bonus],
        deps=(dep_adv,)
    ))
    side_quests.append(mk_quest(
        f'deep{i}', f'{realms[i]} • {lower[i]}',
        [
            'Rời sân chính đi xa hơn 320 khối tìm tháp đèn có thang tụt xuống Y−38.',
            'Kích hoạt hai cánh tây – đông rồi chạm lõi phía bắc để nhận tinh chất tộc và phần thưởng.'
        ],
        'amethyst_shard', i * 2.0, 2.5,
        [('amethyst_shard', 6), ('experience_bottle', 8), deep_bonus],
        deps=(dep_adv,)
    ))

write_chapter(10, '620000000000000B', G4, 'ch10_thap_den', 'Ngoại Truyện • Tháp Đèn & Đảo Hầm', 'sea_lantern', side_quests)

# Chapter 11: Trang Bị • Mod Chế Tạo & Sưu Tập
gear_map = {}
gear_quests = [
    # Row 0: Sophisticated Backpacks & Waystones
    mk_item_quest('g_bp1', 'sophisticatedbackpacks:netherite_backpack', 'Hành trang khởi đầu',
                  ['Giữ balô Netherite được cấp với 144 ô chứa và 10 ô nâng cấp.'],
                  0.0, 0.0, [('sophisticatedbackpacks:stack_upgrade_starter_tier', 1), ('experience_bottle', 6)], qmap=gear_map),
    mk_item_quest('g_bp2', 'sophisticatedbackpacks:stack_upgrade_starter_tier', 'Xếp chồng',
                  ['Nhận mô-đun xếp chồng từ nhiệm vụ trước.'],
                  2.4, 0.0, [('sophisticatedbackpacks:feeding_upgrade', 1), ('sophisticatedbackpacks:pickup_upgrade', 1)], deps=('g_bp1',), qmap=gear_map),
    mk_item_quest('g_bp3', 'sophisticatedbackpacks:pickup_upgrade', 'Thu nhặt',
                  ['Nhận mô-đun tự nhặt đồ.'],
                  4.8, 0.0, [('sophisticatedbackpacks:magnet_upgrade', 1), ('sophisticatedbackpacks:crafting_upgrade', 1)], deps=('g_bp2',), qmap=gear_map),
    mk_item_quest('g_bp4', 'sophisticatedbackpacks:magnet_upgrade', 'Nam châm',
                  ['Nhận mô-đun nam châm cho balô.'],
                  7.2, 0.0, [('sophisticatedbackpacks:everlasting_upgrade', 1), ('diamond', 2)], deps=('g_bp3',), qmap=gear_map),
    mk_item_quest('g_bp5', 'sophisticatedbackpacks:everlasting_upgrade', 'Bảo toàn hành trang',
                  ['Nhận mô-đun bảo vệ balô.'],
                  9.6, 0.0, [('sophisticatedbackpacks:stack_upgrade_tier_2', 1), ('netherite_ingot', 1)], deps=('g_bp4',), shape='hexagon', qmap=gear_map),
    mk_item_quest('g_ws', 'waystones:waystone', 'Mạng Đá Dịch Chuyển',
                  ['Chế tạo hoặc kích hoạt Waystone để kết nối nhanh với Đá Dịch Chuyển (Warp Stone).'],
                  12.0, 0.0, [('waystones:warp_scroll', 4), ('waystones:warp_dust', 8)], shape='rsquare', qmap=gear_map),

    # Row 1: Epic Fight Weapons
    mk_item_quest('g_ef1', 'smithing_table', 'Lò Rèn Võ Học',
                  ['Đặt Bàn Rèn (Smithing Table) để chuẩn bị chế tạo và nâng cấp vũ khí Epic Fight.'],
                  0.0, 2.2, [('epicfight:bokken', 1), ('iron_ingot', 6)], qmap=gear_map),
    mk_item_quest('g_ef2', 'diamond', 'Thăng Cấp Vũ Khí Kim Cương',
                  ['Thu thập 4 Kim Cương để chọn miễn phí 1 vũ khí Kim Cương Epic Fight phù hợp lối đánh của bạn.'],
                  2.4, 2.2, [('__choice__', DIAMOND_TABLE_INT), ('experience_bottle', 8)], deps=('g_ef1',), count=4, shape='diamond', qmap=gear_map),
    mk_item_quest('g_ef3', 'epicfight:uchigatana', 'Kiếm Khách Phương Đông',
                  ['Sở hữu Uchigatana — thanh kiếm nổi tiếng với đòn chém rút kiếm cực nhanh của Epic Fight.'],
                  4.8, 2.2, [('golden_apple', 3), ('experience_bottle', 12)], deps=('g_ef2',), qmap=gear_map),
    mk_item_quest('g_ef4', 'netherite_upgrade_smithing_template', 'Chuẩn Rèn Netherite',
                  ['Tìm Khuôn Rèn Netherite để nâng cấp vũ khí và giáp lên bậc tối thượng.'],
                  7.2, 2.2, [('netherite_scrap', 2), ('diamond', 4)], deps=('g_ef3',), shape='hexagon', qmap=gear_map),

    # Row 2: The Awakening Relics & Exosavant
    mk_item_quest('g_aw1', 'awakened:relic_belt', 'Thắt Lưng Cổ Vật',
                  ['Chế tạo Thắt Lưng Cổ Vật (Relic Belt) của The Awakening để kích hoạt hệ thống ngọc bổ trợ.'],
                  0.0, 4.4, [('awakened:catalyst', 2), ('experience_bottle', 8)], qmap=gear_map),
    mk_item_quest('g_aw2', 'awakened:adamantium_ingot', 'Hợp Kim Adamantium',
                  ['Luyện Adamantium Ingot — vật liệu lõi để rèn trang bị và nâng cấp xúc tác Awakening.'],
                  2.4, 4.4, [('awakened:honed_catalyst', 1), ('awakened:energy_bar', 4)], deps=('g_aw1',), qmap=gear_map),
    mk_item_quest('g_aw3', 'awakened:exosavant_chestplate', 'Giáp Chiến Exosavant',
                  ['Chế tạo Áo Giáp Exosavant từ bộ giáp cơ khí của The Awakening.'],
                  4.8, 4.4, [('awakened:exosavant_helmet', 1), ('awakened:exosavant_boots', 1)], deps=('g_aw2',), qmap=gear_map),
    mk_item_quest('g_aw4', 'awakened:exosavant_warhammer', 'Chiến Chùy Exosavant',
                  ['Rèn Chiến Chùy Exosavant với lực đập phá giáp cực mạnh.'],
                  7.2, 4.4, [('awakened:perfect_catalyst', 1), ('awakened:relic_iron_charm', 1)], deps=('g_aw3',), qmap=gear_map),
    mk_item_quest('g_aw5', 'awakened:iai_blade', 'Lưỡi Đao Iai',
                  ['Sở hữu Iai Blade — thanh đao trứ danh của The Awakening.'],
                  9.6, 4.4, [('awakened:relic_power_prism', 1), ('enchanted_golden_apple', 2)], deps=('g_aw4',), shape='hexagon', qmap=gear_map),

    # Row 3: L_Ender's Cataclysm Gear
    mk_item_quest('g_ct1', 'cataclysm:black_steel_ingot', 'Thép Đen Cataclysm',
                  ['Thu thập Thép Đen (Black Steel Ingot) để mở nhánh vũ khí và khiên Cataclysm.'],
                  0.0, 6.6, [('cataclysm:black_steel_targe', 1), ('experience_bottle', 8)], qmap=gear_map),
    mk_item_quest('g_ct2', 'cataclysm:ancient_metal_ingot', 'Kim Loại Cổ Đại',
                  ['Thu thập Ancient Metal Ingot từ tàn tích sa mạc để chế tác binh khí cổ.'],
                  2.4, 6.6, [('cataclysm:necklace_of_the_desert', 1), ('gold_ingot', 8)], deps=('g_ct1',), qmap=gear_map),
    mk_item_quest('g_ct3', 'cataclysm:cursium_ingot', 'Kim Loại Lời Nguyền Cursium',
                  ['Thu thập Cursium Ingot để rèn bộ giáp băng nguyền của Maledictus.'],
                  4.8, 6.6, [('cataclysm:cursium_upgrade_smithing_template', 1), ('diamond', 4)], deps=('g_ct2',), qmap=gear_map),
    mk_item_quest('g_ct4', 'cataclysm:ignitium_ingot', 'Lửa Rèn Ignitium',
                  ['Thu thập Ignitium Ingot — tinh hoa lửa rèn bộ giáp và vũ khí mạnh bậc nhất Cataclysm.'],
                  7.2, 6.6, [('cataclysm:ignitium_upgrade_smithing_template', 1), ('netherite_ingot', 1)], deps=('g_ct3',), qmap=gear_map),
    mk_item_quest('g_ct5', 'cataclysm:void_forge', 'Lò Rèn Hư Không',
                  ['Sở hữu Void Forge hoặc tiến tới đỉnh cao công nghệ rèn của Cataclysm.'],
                  9.6, 6.6, [('cataclysm:gauntlet_of_maelstrom', 1), ('enchanted_golden_apple', 2)], deps=('g_ct4',), shape='hexagon', qmap=gear_map),

    # Row 4: Mowzie's Mobs & BOMD Gear
    mk_item_quest('g_mw1', 'mowziesmobs:naga_fang_dagger', 'Dao Nanh Naga',
                  ['Chế tạo Dao Nanh Naga tẩm độc từ nanh rắn bay trên đỉnh núi đá.'],
                  0.0, 8.8, [('mowziesmobs:glowing_jelly', 4), ('emerald', 6)], qmap=gear_map),
    mk_item_quest('g_mw2', 'mowziesmobs:ice_crystal', 'Tinh Thể Băng Frostmaw',
                  ['Đoạt Tinh Thể Băng từ Frostmaw để thi triển luồng băng giá.'],
                  2.4, 8.8, [('awakened:relic_flux_conduit', 1), ('diamond', 3)], qmap=gear_map),
    mk_item_quest('g_mw3', 'mowziesmobs:geomancer_robe', 'Áo Địa Thuật Sư',
                  ['Thu thập trang phục Địa Thuật Sư (Geomancer) của Mowzie\'s Mobs.'],
                  4.8, 8.8, [('mowziesmobs:geomancer_belt', 1), ('mowziesmobs:geomancer_sandals', 1)], qmap=gear_map),
    mk_item_quest('g_bm1', 'bosses_of_mass_destruction:earthdive_spear', 'Thương Xuyên Đất',
                  ['Chế tạo Earthdive Spear từ chiến lợi phẩm của Bosses of Mass Destruction.'],
                  7.2, 8.8, [('bosses_of_mass_destruction:charged_ender_pearl', 4), ('diamond', 4)], qmap=gear_map),
    mk_item_quest('g_bm2', 'bosses_of_mass_destruction:void_lily', 'Bông Huệ Hư Không',
                  ['Thu thập Void Lily từ Hang Hoa (Void Blossom) để nhận trái cây pha lê.'],
                  9.6, 8.8, [('bosses_of_mass_destruction:crystal_fruit', 4), ('netherite_scrap', 2)], qmap=gear_map),
]
write_chapter(11, '620000000000000C', G4, 'ch11_trang_bi', 'Trang Bị • Mod Chế Tạo & Sưu Tập', 'cataclysm:the_incinerator', gear_quests)

# Chapter 12: Ngoại Truyện • Săn Boss Thế Giới
side_bosses = [
    # Row 0: Mutant Monsters
    mk_kill_quest('mutantmonsters:mutant_zombie', 'Xác Sống Đột Biến',
                  ['Săn Mutant Zombie lang thang ban đêm ở Overworld. Cẩn thận cú đập chấn động mặt đất.'],
                  'mutantmonsters:hulk_hammer', 0.0, 0.0, [('mutantmonsters:hulk_hammer', 1), ('cooked_beef', 8)]),
    mk_kill_quest('mutantmonsters:mutant_skeleton', 'Xương Đột Biến',
                  ['Hạ Mutant Skeleton — xạ thủ khổng lồ với loạt tên xuyên giáp.'],
                  'mutantmonsters:mutant_skeleton_skull', 2.4, 0.0, [('mutantmonsters:mutant_skeleton_skull', 1), ('arrow', 48)]),
    mk_kill_quest('mutantmonsters:mutant_creeper', 'Creeper Đột Biến',
                  ['Tiêu diệt Mutant Creeper và né cú nhảy nổ diện rộng.'],
                  'mutantmonsters:creeper_shard', 4.8, 0.0, [('mutantmonsters:creeper_shard', 1), ('diamond', 3)]),
    mk_kill_quest('mutantmonsters:mutant_enderman', 'Enderman Đột Biến',
                  ['Đối đầu Mutant Enderman — cẩn thận đòn ném khối và phân thân.'],
                  'mutantmonsters:endersoul_hand', 7.2, 0.0, [('mutantmonsters:endersoul_hand', 1), ('ender_pearl', 6)]),

    # Row 1: Mowzie's Mobs & Cataclysm Minibosses
    mk_kill_quest('mowziesmobs:foliaath', 'Foliaath • Hoa Ăn Thịt',
                  ['Hạ Foliaath ẩn mình trong rừng rậm nhiệt đới (Jungle).'],
                  'mowziesmobs:foliaath_seed', 0.0, 2.2, [('mowziesmobs:foliaath_seed', 2), ('golden_apple', 2)]),
    mk_kill_quest('mowziesmobs:naga', 'Naga • Rắn Bay Núi Đá',
                  ['Săn Naga bay lượn ở vùng núi cao (Stony Peaks / Windswept Hills).'],
                  'mowziesmobs:naga_fang', 2.4, 2.2, [('mowziesmobs:naga_fang', 4), ('mowziesmobs:naga_fang_dagger', 1)]),
    mk_kill_quest('cataclysm:amethyst_crab', 'Cua Thạch Anh Tím',
                  ['Hạ Amethyst Crab trong các hang động thạch anh tím (Lush / Amethyst Geode).'],
                  'cataclysm:amethyst_crab_shell', 4.8, 2.2, [('cataclysm:amethyst_crab_shell', 2), ('diamond', 3)]),
    mk_kill_quest('cataclysm:coralssus', 'Cự Thú San Hô Coralssus',
                  ['Hạ Coralssus canh giữ tàn tích dưới đáy đại dương.'],
                  'cataclysm:coral_bardiche', 7.2, 2.2, [('cataclysm:coral_bardiche', 1), ('diamond', 4)]),

    # Row 2: The Awakening & Cataclysm Elites
    mk_kill_quest('awakened:archevoker', 'The Arch-Evoker • Đại Pháp Sư',
                  ['Hạ The Arch-Evoker của mod The Awakening — cẩn thận phân thân và bùa nổ.'],
                  'awakened:archevoker_staff', 0.0, 4.4, [('awakened:archevoker_staff', 1), ('awakened:focused_catalyst', 1)]),
    mk_kill_quest('awakened:enforcer', 'Cordon Enforcer • Kẻ Thi Hành',
                  ['Đánh bại Cordon Enforcer — chiến binh cơ giới hạng nặng của The Awakening.'],
                  'awakened:adamantium_ingot', 2.4, 4.4, [('awakened:adamantium_ingot', 4), ('awakened:relic_flux_conduit', 1)]),
    mk_kill_quest('cataclysm:the_prowler', 'The Prowler • Lưỡi Cưa Thép',
                  ['Hạ The Prowler trong nhà máy cổ (Ancient Factory) ở Overworld.'],
                  'cataclysm:meat_shredder', 4.8, 4.4, [('cataclysm:meat_shredder', 1), ('cataclysm:witherite_ingot', 1)]),
    mk_kill_quest('cataclysm:kobolediator', 'Kobolediator • Chiến Binh Cổ Mộ',
                  ['Đánh bại Kobolediator trong lăng mộ sa mạc Cataclysm.'],
                  'cataclysm:ancient_metal_ingot', 7.2, 4.4, [('cataclysm:ancient_metal_ingot', 4), ('golden_apple', 4)]),

    # Row 3: 5 Legendary Side Bosses
    mk_kill_quest('minecraft:elder_guardian', 'Elder Guardian • Thần Đền Biển',
                  ['Chinh phục Đền Đại Dương và hạ Elder Guardian.'],
                  'heart_of_the_sea', 0.0, 6.6, [('heart_of_the_sea', 1), ('cataclysm:azure_sea_shield', 1)], shape='hexagon'),
    mk_kill_quest('minecraft:warden', 'Warden • Kẻ Gác Thành Cổ',
                  ['Đối đầu Warden tại Deep Dark / Ancient City. Mang theo nhiều hồi phục và khiên tốt.'],
                  'echo_shard', 2.4, 6.6, [('echo_shard', 8), ('awakened:relic_wardens_eye', 1), ('netherite_ingot', 1)], shape='hexagon'),
    mk_kill_quest('minecraft:wither', 'Wither • Tử Thần Ba Đầu',
                  ['Triệu hồi và hạ gục Wither để lấy Nether Star.'],
                  'wither_skeleton_skull', 4.8, 6.6, [('nether_star', 1), ('cataclysm:wither_assault_shoulder_weapon', 1), ('enchanted_golden_apple', 2)], shape='hexagon'),
    mk_kill_quest('minecraft:ender_dragon', 'Ender Dragon • Rồng Tận Thế',
                  ['Bước qua End Portal và đánh bại Rồng End.'],
                  'dragon_head', 7.2, 6.6, [('elytra', 1), ('dragon_breath', 8), ('enchanted_golden_apple', 2)], shape='hexagon'),
    mk_kill_quest('cataclysm:the_leviathan', 'Abyssal Leviathan • Thủy Quái Vực Thẳm',
                  ['Thử thách tối thượng dưới đáy Sunken City của Cataclysm: hạ gục Abyssal Leviathan thật sự!'],
                  'cataclysm:abyssal_egg', 9.6, 6.6, [('cataclysm:abyssal_egg', 1), ('cataclysm:tidal_claws', 1), ('netherite_ingot', 2)], shape='hexagon'),
]
write_chapter(12, '620000000000000D', G4, 'ch12_boss_ngoai_truyen', 'Ngoại Truyện • Săn Boss Thế Giới', 'wither_skeleton_skull', side_bosses)
