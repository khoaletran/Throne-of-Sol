$ErrorActionPreference='Stop'
python -X utf8 Eclipse/release6.py --legacy-resources
if($LASTEXITCODE){throw 'machine resources'}
& 'C:/Program Files/Java/jdk-23/bin/javac.exe' '@Eclipse/__pycache__/machines6/legacy.args' Eclipse/landscape/Relief.java Eclipse/landscape/Scenery.java Eclipse/landscape/Sites.java Eclipse/landscape/PlanetSurface.java Eclipse/Conquest.java Eclipse/ShrineTrials.java Eclipse/Threat.java Eclipse/Ritual.java Eclipse/Trial5.java Eclipse/Builds.java Eclipse/Courts.java Eclipse/Mechanisms.java
if($LASTEXITCODE){throw 'javac'}
Copy-Item -Path Eclipse/resources/* -Destination Eclipse/bin -Recurse -Force
Copy-Item Eclipse/solhub.mixins.json Eclipse/bin/
if (!(Select-String -Path Eclipse/bin/META-INF/neoforge.mods.toml -SimpleMatch 'solhub.mixins.json')) {
    Add-Content Eclipse/bin/META-INF/neoforge.mods.toml @('','[[mixins]]','config="solhub.mixins.json"')
}
& 'C:/Program Files/Java/jdk-23/bin/jar.exe'  cf Eclipse/pack/overrides/mods/solrpg.jar -C Eclipse/bin . -C Eclipse/__pycache__/machines6/resources data/sol/structure
if($LASTEXITCODE){throw 'jar'}
Copy-Item -Path Eclipse/pack/overrides/mods/solrpg.jar -Destination Eclipse/dist099/overrides/mods/solrpg.jar -Force
. ./Eclipse/v5assets.ps1
python Eclipse/forge.py --crown
if($LASTEXITCODE){throw 'forge'}


