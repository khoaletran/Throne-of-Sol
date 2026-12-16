import release6 as r,subprocess
from pathlib import Path
root=r.root
jdk=Path('C:/Program Files/Java/jdk-23/bin')
work=root/'__pycache__'/'kael-template'
work.mkdir(exist_ok=True)
from zipfile import ZipFile
with ZipFile(next((root/'Throne-Of-Sol-1.1.4').glob('*Mob-Balance-LOCAL.zip'))) as z:
 (work/'base.jar').write_bytes(z.read('overrides/mods/solrpg.jar'))
cp=f'{work.as_posix()};{(work/"base.jar").as_posix()};{r.machine_cp()}'
args=work/'export.args'
def run(tool,s):
 args.write_text(s)
 subprocess.run([jdk/(tool+'.exe'),'@'+str(args)],cwd=work,check=True)
run('javac',f'-proc:none --release 21 -encoding UTF-8 -cp "{cp}" -d . "{(root/"ExportArena.java").as_posix()}" "{r.arena_source().as_posix()}"')
run('java',f'-cp "{cp}" sol.ExportArena "{(root/"resources/sol/kael.nbt").as_posix()}"')
