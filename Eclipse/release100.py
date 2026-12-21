"""Stage a local 1.0.0 build, or pin approved CurseForge files for submission."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
from io import BytesIO
import argparse, hashlib, json, re, tomllib

root = Path(__file__).resolve().parent
out = root / "Throne-Of-Sol-1.0.0"
out.mkdir(exist_ok=True)
cfg = json.loads((root / "curseforge_core.json").read_text("utf8"))
pid = cfg["projectID"]
parser = argparse.ArgumentParser()
parser.add_argument("--file-id", type=int)
parser.add_argument("--habitats", nargs=2, type=int, metavar=("PROJECT", "FILE"))
parser.add_argument("--vein", nargs=2, type=int, metavar=("PROJECT", "FILE"))
args = parser.parse_args()
core = "overrides/mods/solrpg.jar"
hab = "overrides/mods/sol-habitats.jar"
vein = "overrides/mods/Simple Vein Miner 1.2 - NeoForge 1.21.1.jar"
jar = out / "solrpg-1.0.0-neoforge-1.21.1.jar"
meta = "META-INF/neoforge.mods.toml"
src = root / "Throne-Of-Sol-Conquest/Throne-Of-Sol-0.9.9-alpha.zip"
with ZipFile(src) as pack:
    buf = BytesIO()
    with ZipFile(BytesIO(pack.read(core))) as old, ZipFile(buf,"w") as new:
        for e in old.infolist():
            data = old.read(e)
            if e.filename == meta:
                txt = data.decode().replace("\r","")
                data = re.sub(r'(?m)^version="[^"]+"$', 'version="1.0.0"',txt,count=1).encode()
            new.writestr(e,data)
    with ZipFile(buf) as j:
        assert j.testzip() is None
        mod = tomllib.loads(j.read(meta).decode())["mods"][0]
        assert mod["modId"] == "solrpg" and mod["version"] == "1.0.0"
        for name in ("sol/Trial5.class","sol/Routes.class","sol/gates.txt","data/sol/structure/den_waystone_5x5.nbt"):
            assert j.read(name)
    release = args.file_id is not None
    if release and (not jar.exists() or jar.read_bytes()!=buf.getvalue()):
        parser.error("Core changed. Stage and upload the new JAR before pinning its File ID.")
    if not release:
        jar.write_bytes(buf.getvalue())
        (out/"sol-habitats-1.2.0.jar").write_bytes(pack.read(hab))
    pins = {core:(pid,args.file_id)} if release else {}
    for name,pair in [(hab,args.habitats),(vein,args.vein)]:
        if pair:
            if not release: parser.error("Missing --file-id")
            pins[name]=pair
    m=json.loads(pack.read("manifest.json"))
    m["version"]="1.0.0"
    for project,file in pins.values():
        if min(project,file)<=0 or file==project or any(f["projectID"]==project for f in m["files"]):
            parser.error("Invalid or duplicate project/file")
        m["files"].append(dict(projectID=project,fileID=file,required=True))
    target=out/("Throne-Of-Sol-1.0.0.zip" if release else "Throne-Of-Sol-1.0.0-LOCAL.zip")
    tmp=target.with_suffix(".tmp")
    with ZipFile(tmp,"w",ZIP_DEFLATED,compresslevel=5) as result:
        for name in pack.namelist():
            if name in pins: continue
            data=pack.read(name)
            if name==core: data=buf.getvalue()
            if name=="manifest.json": data=json.dumps(m,ensure_ascii=False,indent=2).encode()
            if name=="modlist.html" and release:
                link=f'https://www.curseforge.com/minecraft/mc-mods/{cfg["slug"]}/files/{args.file_id}'
                data=data.replace(b"</ul>",f'<li><a href="{link}">Throne of Sol Core 1.0.0</a></li></ul>'.encode(),1)
            result.writestr(name,data)
    with ZipFile(tmp) as result:
        assert result.testzip() is None and json.loads(result.read("manifest.json"))==m
        assert (core in result.namelist()) != release
        print("Overrides:",[n for n in result.namelist() if n.endswith(".jar")])
    tmp.replace(target)
    for p in [jar,target]:
        print(p.name,hashlib.sha256(p.read_bytes()).hexdigest())
