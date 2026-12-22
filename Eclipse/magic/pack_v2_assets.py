#!/usr/bin/env python3
"""Bake the base archive followed by model corrections and upgrades A-C."""
import json, math, zipfile, sys
from pathlib import Path

source = Path(sys.argv[1]) if __name__ == "__main__" and len(sys.argv)>1 else Path.home()/"Downloads"
ZIP_PATH = source/"SOL-Magic-22-Bo-Toan-Bo-Asset.zip"
PATCH_ZIPS = [source/("SOL-Magic-"+name+".zip") for name in (
    "Patch-3-Model","Upgrade-Dot-A-va-Hat","Patch-Dot-B-va-Slashes","Patch-Dot-C-14-Asset")]
DOT = Path.home()/".gemini/antigravity/brain/ea2728f6-d8d9-4b27-b10b-2c3a91f435aa/.user_uploaded"
for filename in ("media_1797822905499_474796b0.zip","media_1797823168251_59615e70.zip"):
    PATCH_ZIPS.append(source/filename if (source/filename).exists() else DOT/filename)
d1 = source/"BO-SUA-SOL-MODELS-D1.zip"
if d1.exists():
    PATCH_ZIPS.append(d1)
full = source/"BO-SUA-SOL-M04-M25-FULL.zip"
if full.exists():
    PATCH_ZIPS.append(full)
wings = source/"SOL-Canh-Trang-Tri-7-Mau.zip"
if wings.exists():
    PATCH_ZIPS.append(wings)
ROOT = Path(__file__).resolve().parents[1]  # Eclipse/
OUT_MODELS = ROOT / "resources" / "assets" / "solrpg" / "solmodels"
OUT_TEX_MODELS = ROOT / "resources" / "assets" / "solrpg" / "textures" / "solmagic" / "models"
OUT_TEX_RIBBONS = ROOT / "resources" / "assets" / "solrpg" / "textures" / "solmagic" / "ribbons"


def rot_xyz(v, rot_deg):
    """Apply Blockbench element rotation (Euler XYZ degrees around origin)."""
    x, y, z = v
    rx, ry, rz = (math.radians(rot_deg[0]), math.radians(rot_deg[1]), math.radians(rot_deg[2]))
    if rx != 0.0:
        c, s = math.cos(rx), math.sin(rx)
        y, z = y * c - z * s, y * s + z * c
    if ry != 0.0:
        c, s = math.cos(ry), math.sin(ry)
        x, z = x * c + z * s, -x * s + z * c
    if rz != 0.0:
        c, s = math.cos(rz), math.sin(rz)
        x, y = x * c - y * s, x * s + y * c
    return [x, y, z]


def xform_point(local_pt, origin, rot_deg):
    dx, dy, dz = local_pt[0] - origin[0], local_pt[1] - origin[1], local_pt[2] - origin[2]
    rx, ry, rz = rot_xyz((dx, dy, dz), rot_deg)
    # Convert Blockbench units (16 px = 1 block) to Minecraft blocks
    return [
        round((rx + origin[0]) / 16.0, 5),
        round((ry + origin[1]) / 16.0, 5),
        round((rz + origin[2]) / 16.0, 5),
    ]


def xform_mesh_vertex(local_pt, origin, rot_deg):
    rx, ry, rz = rot_xyz(local_pt, rot_deg)
    return [
        round((rx + origin[0]) / 16.0, 5),
        round((ry + origin[1]) / 16.0, 5),
        round((rz + origin[2]) / 16.0, 5),
    ]


def face_normal(p0, p1, p2):
    ax, ay, az = p1[0] - p0[0], p1[1] - p0[1], p1[2] - p0[2]
    bx, by, bz = p2[0] - p0[0], p2[1] - p0[1], p2[2] - p0[2]
    nx = ay * bz - az * by
    ny = az * bx - ax * bz
    nz = ax * by - ay * bx
    ln = math.sqrt(nx * nx + ny * ny + nz * nz)
    if ln < 1e-6:
        return [0.0, 1.0, 0.0]
    return [round(nx / ln, 4), round(ny / ln, 4), round(nz / ln, 4)]


# Blockbench cube face vertex order (matches north/south/west/east/up/down)
CUBE_FACE_DEFS = {
    "north": ([(1, 1, 0), (0, 1, 0), (0, 0, 0), (1, 0, 0)], [(2, 1), (0, 1), (0, 3), (2, 3)]),
    "south": ([(0, 1, 1), (1, 1, 1), (1, 0, 1), (0, 0, 1)], [(0, 1), (2, 1), (2, 3), (0, 3)]),
    "west":  ([(0, 1, 0), (0, 1, 1), (0, 0, 1), (0, 0, 0)], [(0, 1), (2, 1), (2, 3), (0, 3)]),
    "east":  ([(1, 1, 1), (1, 1, 0), (1, 0, 0), (1, 0, 1)], [(0, 1), (2, 1), (2, 3), (0, 3)]),
    "up":    ([(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)], [(0, 1), (2, 1), (2, 3), (0, 3)]),
    "down":  ([(0, 0, 1), (1, 0, 1), (1, 0, 0), (0, 0, 0)], [(0, 1), (2, 1), (2, 3), (0, 3)]),
}


def bake_bbmodel(data):
    res = data.get("resolution") or {"width": 64, "height": 64}
    aw = float(res.get("width", 64)) or 64.0
    ah = float(res.get("height", 64)) or 64.0
    quads = []
    # Keep the Blockbench parent order. Vertices are already in model space.
    groups = {g["uuid"]:g for g in data.get("groups", [])}
    bones, indices, owners, clips = [], {}, {}, {}
    def visit(nodes, parent=-1):
        for node in nodes:
            if isinstance(node,str):
                owners[node]=parent
                continue
            uid=node["uuid"]
            group=groups.get(uid,node)
            indices[uid]=len(bones)
            bones.append({"parent":parent, "pivot":[x/16 for x in group.get("origin",[0,0,0])]})
            visit(node.get("children",[]),indices[uid])
    visit(data.get("outliner",[]))
    for anim in data.get("animations",[]):
        tracks=[{} for _ in bones]
        for uid, animator in anim.get("animators",{}).items():
            if uid not in indices:continue
            for key in animator.get("keyframes",[]):
                channel=key["channel"]
                if channel not in ("position","rotation","scale"):continue
                point=key["data_points"][0]
                xyz=[float(point.get(axis,0) or 0) for axis in "xyz"]
                tracks[indices[uid]].setdefault(channel,[]).append([key["time"]*20,*xyz])
        for bone in tracks:
            for frames in bone.values():frames.sort()
        if any(tracks):
            clips[anim["name"].split(".")[-1]]={"loop":anim.get("loop")=="loop","ticks":anim["length"]*20,"tracks":tracks}

    min_y = 999.0
    max_y = -999.0

    for el in data.get("elements", []):
        if el.get("visibility") is False:
            continue
        etype = el.get("type", "cube")
        origin = el.get("origin") or [0.0, 0.0, 0.0]
        rot = el.get("rotation") or [0.0, 0.0, 0.0]

        if etype == "cube":
            fr = el.get("from") or [0, 0, 0]
            to = el.get("to") or [1, 1, 1]
            faces = el.get("faces") or {}
            xs = (fr[0], to[0])
            ys = (fr[1], to[1])
            zs = (fr[2], to[2])
            for fname, (corners, uv_map) in CUBE_FACE_DEFS.items():
                fobj = faces.get(fname)
                if not fobj or fobj.get("texture") is None:
                    continue
                uv = fobj.get("uv") or [0, 0, aw, ah]
                pts = [xform_point((xs[cx], ys[cy], zs[cz]), origin, rot) for cx, cy, cz in corners]
                uvs = [[round(uv[ui] / aw, 5), round(uv[vi] / ah, 5)] for ui, vi in uv_map]
                nrm = face_normal(pts[0], pts[1], pts[2])
                for p in pts:
                    min_y = min(min_y, p[1])
                    max_y = max(max_y, p[1])
                quads.append({"bone":owners.get(el["uuid"],-1),"p": pts, "u": uvs, "n": nrm})
        elif etype == "mesh":
            verts = el.get("vertices") or {}
            faces = el.get("faces") or {}
            for _, fobj in faces.items():
                vids = fobj.get("vertices") or []
                fuv = fobj.get("uv") or {}
                if len(vids) < 3:
                    continue
                if len(vids) == 3:
                    # Emit degenerate quad (repeat last vertex) so Java only uses QUADS mode
                    order = [vids[0], vids[1], vids[2], vids[2]]
                else:
                    order = vids[:4]
                pts = []
                uvs = []
                ok = True
                for vid in order:
                    raw_v = verts.get(vid)
                    if raw_v is None:
                        ok = False
                        break
                    pts.append(xform_mesh_vertex(raw_v, origin, rot))
                    raw_u = fuv.get(vid) or [0.0, 0.0]
                    uvs.append([round(raw_u[0] / aw, 5), round(raw_u[1] / ah, 5)])
                if not ok:
                    continue
                nrm = face_normal(pts[0], pts[1], pts[2])
                for p in pts:
                    min_y = min(min_y, p[1])
                    max_y = max(max_y, p[1])
                quads.append({"bone":owners.get(el["uuid"],-1),"p": pts, "u": uvs, "n": nrm})

    height = round(max(0.1, max_y - min_y), 4) if quads else 1.0
    return {
        "minY": round(min_y if quads else 0.0, 4),
        "height": height,
        "quads": quads, "bones": bones, "clips": clips,
    }


def main():
    OUT_MODELS.mkdir(parents=True, exist_ok=True)
    OUT_TEX_MODELS.mkdir(parents=True, exist_ok=True)
    OUT_TEX_RIBBONS.mkdir(parents=True, exist_ok=True)

    model_count = 0
    tex_count = 0
    rib_count = 0

    for zp in [ZIP_PATH] + PATCH_ZIPS:
        with zipfile.ZipFile(zp) as z:
            for name in sorted(z.namelist()):
                if name.endswith(".bbmodel"):
                    stem = Path(name).stem
                    data = json.loads(z.read(name).decode("utf-8"))
                    baked = bake_bbmodel(data)
                    (OUT_MODELS / f"{stem}.json").write_text(
                        json.dumps(baked, separators=(",", ":")), encoding="utf-8"
                    )
                    model_count += 1
                elif name.startswith("assets/") and name.endswith(".png"):
                    dst = OUT_TEX_MODELS / Path(name).name
                    dst.write_bytes(z.read(name))
                    tex_count += 1
                elif name.startswith(("particles/","slashes/")) and name.endswith(".png") and name.count("/")==1 and "CONTACT" not in name:
                    dst=OUT_TEX_MODELS.parent/name
                    dst.parent.mkdir(exist_ok=True)
                    dst.write_bytes(z.read(name))
                elif name.startswith("ribbons/") and name.endswith(".png"):
                    dst = OUT_TEX_RIBBONS / Path(name).name
                    dst.write_bytes(z.read(name))
                    rib_count += 1

    print(f"Converted {model_count} models -> {OUT_MODELS}")
    print(f"Staged {tex_count} model/emissive PNGs -> {OUT_TEX_MODELS}")
    print(f"Staged {rib_count} ribbon PNGs -> {OUT_TEX_RIBBONS}")


if __name__ == "__main__":
    main()
