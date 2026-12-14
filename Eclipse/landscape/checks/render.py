"""Prepare an external, disposable DH + Photon profile after the terrain checks."""
from pathlib import Path
import os,shutil,subprocess,zipfile,tempfile,sys
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from preview import lab,here,read,write,over
from inspect_save import landmarks

source=lab/'candidate/v2'
seed='91873'
for value in ['18321','91873']:
    landmarks(source/'saves'/value)
assert (source/'mods/solrpg.jar').read_bytes()==(over/'mods/solrpg.jar').read_bytes()
temp=Path(tempfile.gettempdir())/'sol-mod-audit-099'
dh=temp/'DistantHorizons-3.4.1-1.21.1-fabric-neoforge.jar'
photon=Path.home()/'curseforge/minecraft/Instances/Throne Of Sol/shaderpacks/photon_v1.4.zip'
assert dh.is_file() and photon.is_file()
game=temp/'sol-render-test'
game.mkdir(exist_ok=False)
for folder in ['mods','config','defaultconfigs','patchouli_books','saves/'+seed]:
    if (source/folder).exists():shutil.copytree(source/folder,game/folder)
shutil.copy2(dh,game/'mods')
(game/'shaderpacks').mkdir()
shutil.copy2(photon,game/'shaderpacks')
write(game/'config/iris.properties','enableShaders=true\nshaderPack=photon_v1.4.zip\n')
shutil.copy2(source/'options.txt',game)
args=read(source/f'args{seed}.txt').replace(source.as_posix(),game.as_posix())
assert game.as_posix() in args
write(game/'args.txt',args)
probe=read(lab/'Probe.java').replace('if(s.equals("dismiss"))m.setScreen(null);',
    'if(s.equals("dais")){m.setScreen(null);m.player.setYRot(-90f);m.player.setXRot(12f);} else if(s.equals("dismiss"))m.setScreen(null);')
write(game/'Probe.java',probe)
subprocess.run(['C:/Program Files/Java/jdk-23/bin/javac.exe','-proc:none','--release','21','-encoding','UTF-8','-cp',read(here.parent/'compile.txt').split('"')[1],'-d',str(game),str(game/'Probe.java')],check=True)
with zipfile.ZipFile(source/'mods/tdprobe.jar') as src,zipfile.ZipFile(game/'mods/tdprobe.jar','w') as dst:
    info='META-INF/neoforge.mods.toml'
    dst.writestr(info,src.read(info))
    dst.write(game/'tdtest/Probe.class','tdtest/Probe.class')
write(game/'probe.txt','wait 150\ndismiss\nscoreboard players set @s race 1\nwait 30\ndais\nclean\nwait 60\ndais\nwait 12\nshot\nwait 100\nstop\n')
print(game)
