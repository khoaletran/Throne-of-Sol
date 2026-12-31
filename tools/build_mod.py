#!/usr/bin/env python3
"""Unified Throne of Sol (solrpg) build, test, pack, and optional test-deploy script.

Replaces private scratch/rebuild.py so all agents build from one reproducible source.
Auto-discovers Java sources and resources instead of maintaining a manual class list.
Never touches the live CurseForge co-op profile (Throne Of Sol/mods/solrpg.jar).
"""
from __future__ import annotations

import argparse
import datetime as dt
import hashlib
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
ECLIPSE = ROOT / "Eclipse"
CACHE = ECLIPSE / "__pycache__"
WORK = CACHE / "rc4"
BASE_JAR = WORK / "rc4.jar"
KAEL_JAR = WORK / "kael115.jar"
COMPILE_ARGS_SRC = CACHE / "v119" / "compile.args"
EXTRA_MODS_DIR = CACHE / "courts6" / "client" / "mods"
CREATE_LIBS_DIR = WORK / "create-libs"

STAGING_JAR = ECLIPSE / "RC4-staging" / "solrpg-1.1.10-RC4-mastery.jar"
DIST_JAR = ROOT / "dist" / "solrpg-TEST-standalone-party.jar"
DOWNLOADS_TEST_JAR = pathlib.Path.home() / "Downloads" / "solrpg-TEST-standalone-party.jar"
CF_TEST_JAR = (
    pathlib.Path.home()
    / "curseforge"
    / "minecraft"
    / "Instances"
    / "test"
    / "mods"
    / "solrpg-TEST-standalone-party.jar"
)

MOD_VERSION = "1.1.10-RC4-mastery"

# Root Eclipse/*.java files that are standalone helpers/tools or unbundled legacy files.
# All active runtime classes and mixins MUST be compiled fresh every build.
EXCLUDED_ROOT_SOURCES = {
    "Balance.java",
    "ExportArena.java",
    "Loadout.java",
    "Probe.java",
    "WeaponBalance.java",
}

# Magic/*.java files excluded from build (none currently — all active magic files compile fresh).
EXCLUDED_MAGIC_SOURCES: set[str] = set()

# Landscape/*.java files excluded from build (none currently — all active landscape files compile fresh).
EXCLUDED_LANDSCAPE_SOURCES: set[str] = set()

# Removed classes that must be stripped if still present in an older staging JAR.
STRIP_CLASS_PREFIXES = (
    "sol/magic/V3MagnetMatLawDebtServer",
)

UNIT_TESTS = [
    ("sol.BossReviveTest", ECLIPSE / "BossReviveTest.java"),
    ("sol.magic.LowHealthTest", ECLIPSE / "LowHealthTest.java"),
    ("sol.magic.CineTimelineTest", ECLIPSE / "CineTimelineTest.java"),
    ("sol.MythicStageTest", ECLIPSE / "MythicStageTest.java"),
    ("sol.SoulV2Test", ECLIPSE / "SoulV2Test.java"),
    ("sol.SoulRulesTest", ECLIPSE / "SoulRulesTest.java"),
    ("sol.BossPatternTest", ECLIPSE / "BossPatternTest.java"),
    ("sol.magic.MasteryTest", ECLIPSE / "MasteryTest.java"),
    ("sol.CampaignXpTest", ECLIPSE / "CampaignXpTest.java"),
    ("sol.ConquestWorldgenTest", ECLIPSE / "ConquestWorldgenTest.java"),
    ("sol.Campaign116Test", ECLIPSE / "Campaign116Test.java"),
    ("sol.MobBalanceTest", ECLIPSE / "MobBalanceTest.java"),
    ("sol.RaceFormsTest", ECLIPSE / "RaceFormsTest.java"),
    ("sol.TrainingGroundTest", ECLIPSE / "TrainingGroundTest.java"),
    ("sol.StaminaFoodRulesTest", ECLIPSE / "StaminaFoodRulesTest.java"),
    ("sol.BossLootTest", ECLIPSE / "BossLootTest.java"),
    ("sol.BossGearTest", ECLIPSE / "BossGearTest.java"),
    ("sol.PlanetaryKatanasTest", ECLIPSE / "PlanetaryKatanasTest.java"),
    ("sol.RealmProgressionTest", ECLIPSE / "RealmProgressionTest.java"),
    ("sol.magic.SkillBalanceTest", ECLIPSE / "SkillBalanceTest.java"),
    ("sol.ExplorerMapGuardTest", ECLIPSE / "ExplorerMapGuardTest.java"),
    ("sol.AnimalRetaliationTest", ECLIPSE / "AnimalRetaliationTest.java"),
    ("sol.PartyQuestSyncTest", ECLIPSE / "PartyQuestSyncTest.java"),
    ("sol.BossSpecialEffectsTest", ECLIPSE / "BossSpecialEffectsTest.java"),
    ("sol.BossMinionsTest", ECLIPSE / "BossMinionsTest.java"),
    ("sol.CoopBalanceTest", ECLIPSE / "CoopBalanceTest.java"),
    ("sol.GuardFxTest", ECLIPSE / "GuardFxTest.java"),
    ("sol.BeastRideTest", ECLIPSE / "BeastRideTest.java"),
    ("sol.AwakenPoolTest", ECLIPSE / "AwakenPoolTest.java"),
]

REQUIRED_ENTRIES = [
    "sol/Ritual.class",
    "sol/EarthTree.class",
    "data/solrpg/architecture/earth5.bin",
    "sol/PartyProtection.class",
    "sol/Courts.class",
    "sol/Trial5.class",
    "sol/Threat.class",
    "sol/StoryMail.class",
    "sol/Mechanisms.class",
    "sol/MobBalance.class",
    "sol/Sites.class",
    "sol/Conquest.class",
    "sol/Routes.class",
    "sol/ShrineTrials.class",
    "sol/BossMinions.class",
    "sol/Climate.class",
    "sol/LocalWeather.class",
    "sol/PlanetSky.class",
    "sol/mixin/Firmament.class",
    "sol/mixin/PlanetClouds.class",
    "sol/mixin/SolarLink.class",
    "sol/mixin/PersonalQuests.class",
    "sol/mixin/PersonalClient.class",
    "sol/mixin/PersonalInventory.class",
    "sol/mixin/PersonalLogin.class",
    "sol/mixin/PersonalMembers.class",
    "sol/mixin/StoryGive.class",
    "sol/RewardTitle.class",
    "sol/mixin/SolRewardTitle.class",
    "sol/Builds.class",
    "sol/ArenaPlan.class",
    "sol/ArenaPlan$Step.class",
    "sol/ArenaDraw.class",
    "sol/SolParty.class",
    "sol/mixin/SolMixinPlugin.class",
    "sol/ExplorerMapGuard.class",
    "sol/mixin/SafeExplorerMap.class",
    "sol/mixin/SafeStructureSearch.class",
    "sol/AnimalRetaliation.class",
    "sol/PartyQuestSync.class",
    "sol/BossSpecialEffects.class",
    "sol/FtbCompat.class",
    "sol/mixin/BowHands.class",
    "data/sol/structure/main6-drive.nbt",
    "data/sol/structure/den_waystone_5x5.nbt",
    *[f"data/sol/structure/court-{i}.nbt" for i in range(9)],
    "data/sol/structure/kael.nbt",
    *[f"assets/solrpg/textures/sky/cloud{i}.png" for i in range(1, 9)],
    "logo.png",
    "META-INF/sol-build.txt",
]


def find_jdk_bin() -> pathlib.Path:
    candidates = [pathlib.Path.home() / ".jdks" / "ms-21.0.8" / "bin"]
    if os.environ.get("JAVA_HOME"):
        candidates.append(pathlib.Path(os.environ["JAVA_HOME"]) / "bin")
    for c in candidates:
        if (c / "javac.exe").exists() and (c / "java.exe").exists():
            return c
    javac = shutil.which("javac")
    java = shutil.which("java")
    if javac and java:
        return pathlib.Path(javac).parent
    raise SystemExit("ERROR: Could not locate JDK 21 (javac/java).")


def git_info() -> tuple[str, str]:
    def _run(*cmd: str) -> str:
        try:
            r = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True, check=True)
            return r.stdout.strip()
        except Exception:
            return "unknown"

    branch = _run("git", "branch", "--show-current") or "detached"
    commit = _run("git", "rev-parse", "--short", "HEAD")
    return branch, commit


def is_java_running() -> bool:
    if os.name == "nt":
        r = subprocess.run(
            ["tasklist", "/FO", "CSV", "/NH"],
            capture_output=True,
            text=True,
            check=False,
        )
        out = r.stdout.lower()
        return '"java.exe"' in out or '"javaw.exe"' in out
    r = subprocess.run(["pgrep", "-f", "java"], capture_output=True, check=False)
    return r.returncode == 0


def discover_sources() -> list[pathlib.Path]:
    sources: list[pathlib.Path] = []
    for p in sorted(ECLIPSE.glob("*.java")):
        if p.name.endswith("Test.java") or p.name in EXCLUDED_ROOT_SOURCES:
            continue
        sources.append(p)
    for p in sorted((ECLIPSE / "landscape").glob("*.java")):
        if p.name.endswith("Test.java") or p.name in EXCLUDED_LANDSCAPE_SOURCES:
            continue
        sources.append(p)
    for p in sorted((ECLIPSE / "magic").glob("*.java")):
        if p.name.endswith("Test.java") or p.name in EXCLUDED_MAGIC_SOURCES:
            continue
        sources.append(p)
    return sources


def build_compile_args(classes_dir: pathlib.Path, mods_dir: str | None = None) -> pathlib.Path:
    args = COMPILE_ARGS_SRC.read_text(encoding="utf-8").split(" -d ")[0]
    if mods_dir:
        args = args.replace(
            "C:/Users/Hi/curseforge/minecraft/Instances/Throne Of Sol/mods",
            pathlib.Path(mods_dir).as_posix().rstrip("/"),
        )
    args = args.replace("Eclipse/Throne-Of-Sol-1.1.8/solrpg.jar", BASE_JAR.as_posix())
    extra_jars = [
        EXTRA_MODS_DIR / "create-1.21.1-6.0.10.jar",
        EXTRA_MODS_DIR / "create_optics-1.0.0.jar",
        EXTRA_MODS_DIR / "pneumaticcraft-repressurized-8.2.24-mc1.21.1.jar",
        *sorted(CREATE_LIBS_DIR.glob("*.jar")),
    ]
    for p in extra_jars:
        if not p.exists():
            continue
        ps = p.resolve().as_posix()
        if '-cp "' in args:
            args = args.replace('-cp "', f'-cp "{ps};', 1)
        else:
            args = args.replace("-cp ", f"-cp {ps};", 1)
    args_path = WORK / "build.args"
    args_path.write_text(f'{args} -d "{classes_dir.as_posix()}"', encoding="utf-8")
    return args_path


def extract_cp_from_args(args_path: pathlib.Path) -> str:
    txt = args_path.read_text(encoding="utf-8")
    marker = "-cp "
    idx = txt.find(marker)
    if idx == -1:
        return ""
    rest = txt[idx + len(marker):].lstrip()
    if rest.startswith('"'):
        end = rest.find('"', 1)
        return rest[1:end] if end != -1 else rest[1:]
    return rest.split(" ", 1)[0]


def main() -> int:
    parser = argparse.ArgumentParser(description="Build, test, and package solrpg mod JAR.")
    parser.add_argument(
        "--deploy-test",
        action="store_true",
        help="Copy dist JAR to Downloads and CurseForge test instance (refuses if Java is running).",
    )
    parser.add_argument(
        "--agent",
        default=os.environ.get("SOL_AGENT", "local"),
        help="Agent or developer label recorded inside META-INF/sol-build.txt.",
    )
    parser.add_argument(
        "--mods-dir",
        default=os.environ.get("SOL_MODS_DIR"),
        help="Optional override path for the NeoForge mods directory in compile.args.",
    )
    cli = parser.parse_args()

    for path in (BASE_JAR, KAEL_JAR, COMPILE_ARGS_SRC, STAGING_JAR):
        if not path.exists():
            raise SystemExit(f"ERROR: Missing required build input: {path}")

    jdk_bin = find_jdk_bin()
    javac = str(jdk_bin / ("javac.exe" if os.name == "nt" else "javac"))
    java = str(jdk_bin / ("java.exe" if os.name == "nt" else "java"))

    sources = discover_sources()
    test_files = [p for _, p in UNIT_TESTS if p.exists()]
    print(f"Base JAR: {BASE_JAR.relative_to(ROOT)} ({hashlib.sha256(BASE_JAR.read_bytes()).hexdigest()[:12]})")
    print(f"Discovered {len(sources)} mod sources, {len(test_files)} unit tests.")

    with tempfile.TemporaryDirectory(dir=WORK) as tmp:
        classes = pathlib.Path(tmp)
        args_path = build_compile_args(classes, cli.mods_dir)
        cmd = [javac, f"@{args_path}", *[str(p) for p in sources], *[str(p) for p in test_files]]
        res = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True)
        if res.returncode != 0:
            if res.stdout:
                print(res.stdout)
            if res.stderr:
                print(res.stderr, file=sys.stderr)
            return res.returncode
        print("javac: PASS")

        # Run all unit tests
        dep_cp = extract_cp_from_args(args_path)
        sep = ";" if os.name == "nt" else ":"
        test_cp = f"{classes}{sep}{dep_cp}" if dep_cp else str(classes)
        for main_cls, src_path in UNIT_TESTS:
            if not src_path.exists():
                raise SystemExit(f"ERROR: Missing unit test {src_path}")
            t = subprocess.run([java, "-ea", "-cp", test_cp, main_cls], cwd=ROOT, capture_output=True, text=True)
            if t.returncode != 0:
                print(f"TEST FAIL ({main_cls}):\n{t.stdout}\n{t.stderr}", file=sys.stderr)
                return t.returncode
            print(f"test {main_cls}: PASS ({t.stdout.strip()})")

        # Start from existing staging JAR to preserve untouched base entries
        with zipfile.ZipFile(STAGING_JAR, "r") as z:
            data = {k: z.read(k) for k in z.namelist() if not k.endswith("/")}

        # Remove stale test classes, deleted classes, and all sol/ classes rebuilt from Eclipse/
        for k in list(data.keys()):
            if k.endswith(".class") and (
                "Test.class" in k
                or "Test$" in k
                or k.startswith("sol/")
                or any(k.startswith(pref) for pref in STRIP_CLASS_PREFIXES)
            ):
                del data[k]

        # Pack freshly compiled classes (excluding *Test*.class)
        for f in classes.rglob("*.class"):
            rel = f.relative_to(classes).as_posix()
            if "Test.class" in rel or "Test$" in rel:
                continue
            data[rel] = f.read_bytes()

        # The staging JAR can contain the old shared C2/C3 atlases.
        for arc in list(data):
            if arc.startswith("assets/solrpg/textures/cine40/"):
                del data[arc]

        # Auto-pack all resources under Eclipse/resources/assets and Eclipse/resources/data
        packed_resources: dict[str, bytes] = {}
        for sub in ("assets", "data"):
            sub_dir = ECLIPSE / "resources" / sub
            if not sub_dir.exists():
                continue
            for f in sorted(sub_dir.rglob("*")):
                if not f.is_file():
                    continue
                arc = f.relative_to(ECLIPSE / "resources").as_posix()
                raw = f.read_bytes()
                if arc.endswith(".json"):
                    json.loads(raw)
                data[arc] = raw
                packed_resources[arc] = raw

        # Pack sol-archive.txt and Eclipse/resources/sol/* (excluding sky/ mapped above)
        archive_txt = ECLIPSE / "resources" / "sol-archive.txt"
        if archive_txt.exists():
            data["sol-archive.txt"] = archive_txt.read_bytes()
        sol_res_dir = ECLIPSE / "resources" / "sol"
        if sol_res_dir.exists():
            for f in sorted(sol_res_dir.rglob("*")):
                if not f.is_file():
                    continue
                rel = f.relative_to(sol_res_dir).as_posix()
                if rel.startswith("sky/"):
                    continue
                data[f"sol/{rel}"] = f.read_bytes()

        # Sky clouds cloud1..8.png
        for i in range(1, 9):
            sky = ECLIPSE / "resources" / "sol" / "sky" / f"cloud{i}.png"
            if not sky.exists():
                raise SystemExit(f"ERROR: Missing sky texture {sky}")
            data[f"assets/solrpg/textures/sky/cloud{i}.png"] = sky.read_bytes()

        # Structures & legacy SimplyBows/item assets from kael115.jar
        with zipfile.ZipFile(KAEL_JAR, "r") as kz:
            for n in kz.namelist():
                if n.endswith("/"):
                    continue
                if (
                    n in (
                        "data/sol/structure/kael.nbt",
                        "data/sol/structure/main6-drive.nbt",
                        "assets/solrpg/textures/misc/white.png",
                    )
                    or n.startswith("data/sol/structure/court-")
                    or n.startswith("assets/simplybows/")
                    or n.startswith("data/simplybows/")
                    or (n.startswith("assets/solrpg/models/item/m") and len(n) == 31)
                    or (n.startswith("assets/solrpg/textures/item/m") and len(n) == 32)
                ):
                    data[n] = kz.read(n)

        # Mixins config, mod logo & mods.toml
        logo_path = ECLIPSE / "resources" / "logo.png"
        if logo_path.exists():
            data["logo.png"] = logo_path.read_bytes()
        data["solhub.mixins.json"] = (ECLIPSE / "solhub.mixins.json").read_bytes()
        toml_raw = (ECLIPSE / "resources" / "META-INF" / "neoforge.mods.toml").read_bytes()
        toml_patched, toml_count = re.subn(
            rb'(?m)^version="[^"]*"',
            f'version="{MOD_VERSION}"'.encode("utf-8"),
            toml_raw,
            count=1,
        )
        if toml_count != 1:
            raise SystemExit("ERROR: Could not patch version in META-INF/neoforge.mods.toml")
        data["META-INF/neoforge.mods.toml"] = toml_patched

        # Build metadata
        branch, commit = git_info()
        now = dt.datetime.now().astimezone().isoformat(timespec="seconds")
        build_meta = (
            f"version={MOD_VERSION}\n"
            f"branch={branch}\n"
            f"commit={commit}\n"
            f"built_at={now}\n"
            f"agent={cli.agent}\n"
            f"java_sources={len(sources)}\n"
            f"packed_resources={len(packed_resources)}\n"
        )
        data["META-INF/sol-build.txt"] = build_meta.encode("utf-8")

        # Validate all JSON entries in output JAR and write atomically
        tmp_jar = STAGING_JAR.with_suffix(".jar.tmp")
        with zipfile.ZipFile(tmp_jar, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=8) as z:
            for k in sorted(data.keys()):
                v = data[k]
                if k.endswith(".json"):
                    json.loads(v)
                z.writestr(k, v)

        # Verify integrity, required entries, and 0 stale/missing resources
        with zipfile.ZipFile(tmp_jar, "r") as z:
            bad = z.testzip()
            if bad is not None:
                raise SystemExit(f"ERROR: Corrupt zip entry {bad}")
            names = set(z.namelist())
            missing = [r for r in REQUIRED_ENTRIES if r not in names]
            if missing:
                raise SystemExit(f"ERROR: Missing required entries: {missing}")
            stale = [
                arc for arc, expected in packed_resources.items()
                if arc not in names or z.read(arc) != expected
            ]
            if stale:
                raise SystemExit(f"ERROR: Stale/missing resources ({len(stale)}): {stale[:10]}")

        STAGING_JAR.parent.mkdir(parents=True, exist_ok=True)
        DIST_JAR.parent.mkdir(parents=True, exist_ok=True)
        tmp_jar.replace(STAGING_JAR)
        shutil.copy2(STAGING_JAR, DIST_JAR)

    sha = hashlib.sha256(DIST_JAR.read_bytes()).hexdigest()
    size = DIST_JAR.stat().st_size
    print(f"BUILT: {DIST_JAR.relative_to(ROOT)} ({size:,} bytes, {len(data)} entries, {len(packed_resources)} resources)")
    print(f"COMMIT: {branch}@{commit} | SHA256: {sha}")

    if cli.deploy_test:
        if is_java_running():
            print("WARN: java/javaw is currently running; refusing to overwrite test instance JAR.", file=sys.stderr)
            return 2
        DOWNLOADS_TEST_JAR.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(DIST_JAR, DOWNLOADS_TEST_JAR)
        print(f"DEPLOYED: {DOWNLOADS_TEST_JAR}")
        if CF_TEST_JAR.parent.exists():
            shutil.copy2(DIST_JAR, CF_TEST_JAR)
            print(f"DEPLOYED: {CF_TEST_JAR}")
        else:
            print(f"SKIP: {CF_TEST_JAR.parent} does not exist.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
