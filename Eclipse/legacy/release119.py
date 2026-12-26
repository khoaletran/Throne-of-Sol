"""Build 1.1.9 with final exploration chest processing."""
from release116 import e,w,write_archive,js

from pathlib import Path
import zipfile,json,sys,subprocess,hashlib,shutil,re
base=e/'Throne-Of-Sol-1.1.8'
dest=e/'Throne-Of-Sol-1.1.9'
work=w.parent/'v119'
work.mkdir(exist_ok=True,parents=True)
jar=work/'solrpg.jar'
def build():
 classes=work/'classes';classes.mkdir(exist_ok=True)
 args=(w/'compile.args').read_text().split(' -d ')[0].replace('Eclipse/Throne-Of-Sol-1.1.5-Mob-Skills/solrpg.jar',(base/'solrpg.jar').as_posix())
 (work/'compile.args').write_text(args+' -d '+classes.as_posix())
 subprocess.run([Path.home()/'.jdks/ms-21.0.8/bin/javac.exe','@'+str(work/'compile.args'),e/'Finds.java',e/'FindsContext.java',e/'ChestRoll.java'],check=True)
 with zipfile.ZipFile(base/'solrpg.jar') as z:
  data={k:z.read(k) for k in z.namelist() if k not in ('data/neoforge/loot_modifiers/global_loot_modifiers.json','data/solrpg/loot_modifiers/expedition_gear.json')}
 data.update({f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')})
 data['solhub.mixins.json']=(e/'solhub.mixins.json').read_bytes()
 write_archive(jar,data)
def package():
 dest.mkdir(exist_ok=True)
 shutil.copyfile(jar,dest/'solrpg.jar')
 src=next(base.glob('*CurseForge.zip'))
 with zipfile.ZipFile(src) as z:manifest=json.loads(z.read('manifest.json'))
 manifest['version']='1.1.9'
 write_archive(dest/'Throne-Of-Sol-1.1.9-CurseForge.zip',{'overrides/mods/solrpg.jar':jar.read_bytes(),'manifest.json':js(manifest)},src)
 write_archive(dest/'Throne-Of-Sol-1.1.9-Update.zip',{'mods/solrpg.jar':jar.read_bytes()},next(base.glob('*Update.zip')))
 (dest/'SHA256.txt').write_text(''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+chr(10) for p in sorted(dest.iterdir()) if p.suffix in ('.zip','.jar')))
if __name__=='__main__':
 if 'package' in sys.argv:package()
 else:build()
