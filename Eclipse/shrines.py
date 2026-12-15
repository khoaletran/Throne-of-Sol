"""V2/V3 shrine geometry loader: reads directly from minecraft-builds/shrines/nbt/*.nbt."""
import gzip
import json
import struct
from collections import defaultdict
from itertools import groupby
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
NBT_DIR = ROOT / 'minecraft-builds' / 'shrines' / 'nbt'

SPECS = [
    ('01-sao-thuy-lo-chuong-cam.nbt', (42, 6, 39), 0, 34, [(-15, 1, -6, 'Nhóm lò Tây'), (15, 1, -6, 'Nhóm lò Đông'), (0, 3, 0, 'Gõ chuông đồng')]),
    ('02-sao-kim-thanh-duong-hoi-doc.nbt', (47, 6, 45), 0, 27, [(-19, 2, 8, 'Van Thấp'), (0, 2, -20, 'Van Trung'), (19, 2, 8, 'Van Cao')]),
    ('03-sao-hoa-thanh-luy-co-rach.nbt', (51, 8, 41), 0, 39, [(-22, 4, 6, 'Kéo cờ 1'), (20, 6, -10, 'Kéo cờ 2'), (0, 1, -15, 'Kéo cờ 3')]),
    ('04-sao-moc-dien-tro-sam.nbt', (51, 6, 38), 3, 34, [(-24, 4, -10, 'Nối mạch 1'), (24, 4, 10, 'Nối mạch 2')]),
    ('05-sao-tho-lang-vanh-khuyet.nbt', (54, 6, 50), 0, 37, [(-24, 1, -14, 'Vòng Ngoài'), (24, 1, -14, 'Vòng Trong')]),
    ('06-sao-thien-vuong-tu-vien-dem-trang.nbt', (52, 6, 48), 0, 41, [(-26, 1, 0, 'Lửa Lam'), (-5, 1, 0, 'Đài Lam'), (26, 1, 0, 'Lửa Ấm'), (5, 1, 0, 'Đài Bình Minh')]),
    ('07-sao-hai-vuong-thanh-dien-trieu-den.nbt', (54, 10, 46), -5, 38, [(-25, 1, -12, 'Cửa xả 1'), (0, 1, -15, 'Cửa xả 2'), (25, 1, 12, 'Cửa xả 3'), (0, 1, 15, 'Cửa xả 4')]),
    ('08-trai-dat-dai-dien-re-tu.nbt', (55, 6, 54), 0, 34, [(-28, 1, -14, 'Chém Lõi Rễ'), (23, 1, 17, 'Chém Lõi Rễ'), (0, 1, -26, 'Chém Lõi Rễ')]),
]


def _read_nbt(path):
    raw = gzip.decompress(Path(path).read_bytes())
    pos = [0]

    def u8():
        v = raw[pos[0]]; pos[0] += 1; return v

    def i16():
        v = struct.unpack_from('>h', raw, pos[0])[0]; pos[0] += 2; return v

    def i32():
        v = struct.unpack_from('>i', raw, pos[0])[0]; pos[0] += 4; return v

    def i64():
        v = struct.unpack_from('>q', raw, pos[0])[0]; pos[0] += 8; return v

    def f32():
        v = struct.unpack_from('>f', raw, pos[0])[0]; pos[0] += 4; return v

    def f64():
        v = struct.unpack_from('>d', raw, pos[0])[0]; pos[0] += 8; return v

    def s():
        n = struct.unpack_from('>H', raw, pos[0])[0]; pos[0] += 2
        v = raw[pos[0]:pos[0] + n].decode('utf-8', 'replace'); pos[0] += n; return v

    def payload(tid):
        if tid == 1: return u8()
        if tid == 2: return i16()
        if tid == 3: return i32()
        if tid == 4: return i64()
        if tid == 5: return f32()
        if tid == 6: return f64()
        if tid == 7:
            n = i32(); pos[0] += n; return None
        if tid == 8: return s()
        if tid == 9:
            et = u8(); n = i32()
            return [payload(et) for _ in range(n)]
        if tid == 10:
            out = {}
            while True:
                t = u8()
                if t == 0: break
                name = s()
                out[name] = payload(t)
            return out
        if tid == 11:
            n = i32(); pos[0] += 4 * n; return None
        if tid == 12:
            n = i32(); pos[0] += 8 * n; return None
        raise ValueError(f'Unknown NBT tag {tid}')

    assert u8() == 10
    _ = s()
    return payload(10)


def _format_state(entry):
    name = entry['Name'].removeprefix('minecraft:')
    props = entry.get('Properties')
    if not props:
        return name
    pairs = ','.join(f'{k}={v}' for k, v in sorted(props.items()))
    return f'{name}[{pairs}]'


def design(i):
    fn, (ox, oy, oz), base, entry, nodes = SPECS[i]
    data = _read_nbt(NBT_DIR / fn)
    palette = [_format_state(p) for p in data['palette']]
    blocks = {}
    cols = defaultdict(list)
    for b in data['blocks']:
        m = palette[b['state']]
        if m == 'air' or m == 'structure_void':
            continue
        x = b['pos'][0] - ox
        y = b['pos'][1] - oy
        z = b['pos'][2] - oz
        blocks[x, y, z] = m
        cols[x, z].append((y, m))

    # Identify primary walkable floor block per (x, z) (prefer y <= 8 with >=2 air blocks above)
    walk = {}
    for (x, z), items in cols.items():
        items.sort()
        chosen = None
        for y, m in items:
            if y > 8 or m in ('magma_block', 'water', 'lodestone', 'bell[attachment=ceiling]'):
                continue
            if (x, y + 1, z) not in blocks and (x, y + 2, z) not in blocks:
                chosen = (y, m)
        if chosen is not None:
            walk[x, z] = chosen
        else:
            walk[x, z] = items[0]
    return walk, blocks, nodes, base, entry


def _compress_3d(blocks):
    # 1) Group contiguous X runs per (z, y, mat)
    x_runs = defaultdict(list)
    for (x, y, z), m in blocks.items():
        x_runs[z, y, m].append(x)

    xy_boxes = defaultdict(list)
    for (z, y, m), xs in x_runs.items():
        for _, grp in groupby(enumerate(sorted(xs)), lambda p: p[1] - p[0]):
            run = [v for _, v in grp]
            xy_boxes[z, run[0], run[-1], m].append(y)

    # 2) Merge contiguous Y runs per (z, x0, x1, mat)
    xyz_boxes = defaultdict(list)
    for (z, x0, x1, m), ys in xy_boxes.items():
        for _, grp in groupby(enumerate(sorted(ys)), lambda p: p[1] - p[0]):
            run = [v for _, v in grp]
            xyz_boxes[x0, x1, run[0], run[-1], m].append(z)

    # 3) Merge contiguous Z runs per (x0, x1, y0, y1, mat) respecting 32768 fill limit
    cmds = []
    for (x0, x1, y0, y1, m), zs in sorted(xyz_boxes.items()):
        area_xy = (x1 - x0 + 1) * (y1 - y0 + 1)
        max_dz = max(1, 32768 // area_xy)
        for _, grp in groupby(enumerate(sorted(zs)), lambda p: p[1] - p[0]):
            run = [v for _, v in grp]
            idx = 0
            while idx < len(run):
                z0 = run[idx]
                take = min(max_dz, len(run) - idx)
                z1 = run[idx + take - 1]
                if x0 == x1 and y0 == y1 and z0 == z1:
                    cmds.append(f'setblock ~{x0} ~{y0} ~{z0} {m}')
                else:
                    cmds.append(f'fill ~{x0} ~{y0} ~{z0} ~{x1} ~{y1} ~{z1} {m}')
                idx += take
    return cmds


def emit(i, write, name):
    walk, blocks, nodes, base, entry = design(i)
    commands = []

    # Clear air above the shrine footprint in compact Z-merged strips
    clear_cols = defaultdict(list)
    for (x, z), (y, _) in walk.items():
        top = max((by for (bx, by, bz) in [(x, y, z)] if True), default=y)
        clear_cols[z, max(y + 1, 1), 16].append(x)

    # Use bounding box air-clear per (x,z) column up to maxY+4 (only where structure has blocks)
    col_bounds = {}
    for (x, y, z) in blocks:
        prev = col_bounds.get((x, z))
        if prev is None:
            col_bounds[x, z] = [y, y]
        else:
            if y < prev[0]: prev[0] = y
            if y > prev[1]: prev[1] = y
    clear_runs = defaultdict(list)
    for (x, z), (lo, hi) in col_bounds.items():
        top = max(hi + 3, 14)
        bot = max(-8, lo)
        clear_runs[z, bot, top].append(x)
    clear_blocks = {}
    for (z, bot, top), xs in clear_runs.items():
        for _, grp in groupby(enumerate(sorted(xs)), lambda p: p[1] - p[0]):
            run = [v for _, v in grp]
            commands.append(f'fill ~{run[0]} ~{bot} ~{z} ~{run[-1]} ~{top} ~{z} air')

    # Merge clear commands across Z where identical (x0, x1, bot, top)
    # Re-emit clear cleanly via _compress_3d? No, Z-grouping above is ~100-400 commands already; compress Z too!
    commands.clear()
    z_clear = defaultdict(list)
    for (z, bot, top), xs in clear_runs.items():
        for _, grp in groupby(enumerate(sorted(xs)), lambda p: p[1] - p[0]):
            run = [v for _, v in grp]
            z_clear[run[0], run[-1], bot, top].append(z)
    for (x0, x1, y0, y1), zs in sorted(z_clear.items()):
        max_dz = max(1, 32768 // ((x1 - x0 + 1) * (y1 - y0 + 1)))
        for _, grp in groupby(enumerate(sorted(zs)), lambda p: p[1] - p[0]):
            run = [v for _, v in grp]
            idx = 0
            while idx < len(run):
                z0 = run[idx]
                take = min(max_dz, len(run) - idx)
                z1 = run[idx + take - 1]
                commands.append(f'fill ~{x0} ~{y0} ~{z0} ~{x1} ~{y1} ~{z1} air')
                idx += take

    commands.extend(_compress_3d(blocks))

    for k, (x, y, z, title) in enumerate(nodes):
        assert blocks.get((x, y, z), 'air') != 'air', (i, x, y, z)
        label = json.dumps(dict(text=title, color='gold'), ensure_ascii=False)
        commands.append(f'summon text_display ~{x + 0.5} ~{y + 1.35} ~{z + 0.5} {{Tags:["sigil_{i}_{k}"],billboard:"center",text:\'{label}\'}}')

    commands.extend([
        f'setblock ~2 ~1 ~{entry} chiseled_polished_blackstone',
        f'setblock ~2 ~2 ~{entry} gilded_blackstone',
        f'setblock ~2 ~3 ~{entry} soul_lantern',
        f'summon interaction ~2 ~1 ~{entry} {{Tags:["td","sol_tablet"],width:1.35f,height:2.2f,response:1b}}',
        f"""summon text_display ~2 ~4 ~{entry} {{Tags:["td"],billboard:"center",text:'{{"text":"✦ Bia Cổ Ngữ","color":"gold"}}'}}"""
    ])
    chunks = [commands[k:k + 210] for k in range(0, len(commands), 210)]
    for k, cmd in enumerate(chunks):
        write(f'conquest/v2/r{i}_{k}', '\n'.join(cmd))
    y = base + 1
    write(f'conquest/v2/r{i}_{len(chunks)}', f"""summon marker ~ ~{y} ~ {{Tags:["td","ruin{i}","sol_v2"]}}
summon interaction ~ ~{y} ~ {{Tags:["td","call{i}"],width:1.25f,height:1.25f,response:1b}}
scoreboard players set #r{i} td 1""")
    print('V3-NBT', name, len(walk), 'columns', len(chunks), 'batches', entry, 'entrance')
