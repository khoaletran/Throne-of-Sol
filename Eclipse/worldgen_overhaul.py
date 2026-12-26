import json
import pathlib
import shutil
import zipfile

SRC_DIR = pathlib.Path(r"C:\Users\Hi\curseforge\minecraft\Instances\Throne Of Sol\config\paxi\datapacks\eclipse\data\sol\worldgen\structure_set\expedition")
OUT_DIR = pathlib.Path("Eclipse/worldgen-overhaul")
ZIP_OUT = pathlib.Path(r"C:\Users\Hi\Downloads\Sol-Worldgen-Overhaul-1.21.1.zip")

# 6-group density targets for all 8 non-Earth planets (Earth/Overworld untouched!).
# Format: structure_name -> (spacing_chunks, separation_chunks, group_label)
TARGETS = {
    # Group 1 — 300b: small houses, camps, ruins
    "small_deepslate_house": (19, 11, "G1-300b"),
    "jungle_ruins":          (19, 11, "G1-300b"),
    "illager_camp":          (19, 11, "G1-300b"),
    "red_sand":              (19, 11, "G1-300b"),
    "frozen_pond":           (19, 11, "G1-300b"),
    "palm_island":           (19, 11, "G1-300b"),
    "conduit_ruin":          (19, 11, "G1-300b"),
    # Group 2 — 500b: watchtowers & outposts
    "badlands_miner_outpost": (32, 20, "G2-500b"),
    "shrine_tower":           (32, 20, "G2-500b"),
    "shrine_combat_tier_5":   (32, 20, "G2-500b"),
    # Group 3 — 700b: temples & medium dungeons (surface & underground)
    "foundry":            (44, 28, "G3-700b"),
    "abandoned_temple":   (44, 28, "G3-700b"),
    "illager_fort":       (44, 28, "G3-700b"),
    "large_tower":        (44, 28, "G3-700b"),
    "creeping_crypt":     (44, 28, "G3-700b"),
    "stray_fort":         (44, 28, "G3-700b"),
    "undead_pirate_ship": (44, 28, "G3-700b"),
    # Group 4 — 1000b: fortresses & sky citadels
    "jungle":              (64, 42, "G4-1000b"),
    "castle_ruin":         (64, 42, "G4-1000b"),
    "keep_kayra":          (64, 42, "G4-1000b"),
    "monastery":           (64, 42, "G4-1000b"),
    "volcano":             (64, 42, "G4-1000b"),
    "heavenly_challenger": (64, 42, "G4-1000b"),
    # Group 5 — 1500b: major dungeon / palace
    "shiraz_palace": (94, 64, "G5-1500b"),
}

ALLOWED_PLANETS = {"thuy", "kim", "hoa", "moc", "tho", "bang", "hai", "nhat"}


def main() -> None:
    assert SRC_DIR.exists(), f"Missing {SRC_DIR}"
    if OUT_DIR.exists():
        shutil.rmtree(OUT_DIR)
    OUT_DIR.mkdir(parents=True, exist_ok=True)

    meta = {
        "pack": {
            "pack_format": 48,
            "description": "Throne of Sol — 8-Planet Worldgen Overhaul (6-Group Density, Earth Untouched)"
        }
    }
    (OUT_DIR / "pack.mcmeta").write_text(json.dumps(meta, indent=2, ensure_ascii=False), encoding="utf-8")

    count = 0
    for f in sorted(SRC_DIR.rglob("*.json")):
        rel = f.relative_to(SRC_DIR)
        planet = rel.parts[0]
        assert planet in ALLOWED_PLANETS, f"Unexpected planet: {planet}"
        name = f.stem
        assert name in TARGETS, f"Missing target for {planet}/{name}"
        spacing, sep, label = TARGETS[name]
        data = json.loads(f.read_text(encoding="utf-8"))
        old_sp = data["placement"]["spacing"]
        old_sep = data["placement"]["separation"]
        data["placement"]["spacing"] = spacing
        data["placement"]["separation"] = sep
        dst = OUT_DIR / "data" / "sol" / "worldgen" / "structure_set" / "expedition" / rel
        dst.parent.mkdir(parents=True, exist_ok=True)
        dst.write_text(json.dumps(data, indent=2, ensure_ascii=False), encoding="utf-8")
        print(f"  {planet:4s}/{name:24s} [{label:8s}] {old_sp:3d}/{old_sep:2d} -> {spacing:2d}/{sep:2d} chunks ({spacing*16}b)")
        count += 1

    assert count == 24, f"Expected 24 expedition sets, got {count}"

    with zipfile.ZipFile(ZIP_OUT, "w", compression=zipfile.ZIP_DEFLATED) as z:
        for file in sorted(OUT_DIR.rglob("*")):
            if file.is_file():
                z.write(file, file.relative_to(OUT_DIR).as_posix())
    with zipfile.ZipFile(ZIP_OUT, "r") as z:
        assert z.testzip() is None
    print(f"GENERATED: {ZIP_OUT} ({count} structure_sets, {ZIP_OUT.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
