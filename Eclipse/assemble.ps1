$ErrorActionPreference='Stop'
& 'C:/Program Files/Java/jdk-23/bin/javac.exe' '@Eclipse/compile.txt' Eclipse/landscape/Relief.java Eclipse/landscape/Scenery.java Eclipse/landscape/Sites.java Eclipse/landscape/PlanetSurface.java Eclipse/Conquest.java Eclipse/ShrineTrials.java
if($LASTEXITCODE){throw 'javac'}
Copy-Item -Path Eclipse/resources/* -Destination Eclipse/bin -Recurse -Force
Copy-Item Eclipse/solhub.mixins.json Eclipse/bin/
if (!(Select-String -Path Eclipse/bin/META-INF/neoforge.mods.toml -SimpleMatch 'solhub.mixins.json')) {
    Add-Content Eclipse/bin/META-INF/neoforge.mods.toml @('','[[mixins]]','config="solhub.mixins.json"')
}
& 'C:/Program Files/Java/jdk-23/bin/jar.exe'  cf Eclipse/pack/overrides/mods/solrpg.jar -C Eclipse/bin .
if($LASTEXITCODE){throw 'jar'}
Copy-Item -Path Eclipse/pack/overrides/mods/solrpg.jar -Destination Eclipse/dist099/overrides/mods/solrpg.jar -Force
if(Test-Path .agents/skills/minecraft-builder-skill/node_modules/@mattzh72/lodestone){
node .agents/skills/minecraft-builder-skill/scripts/run-build.mjs Eclipse/habitats/houses.mjs --out-dir Eclipse/habitats/review --data-version 3955
if($LASTEXITCODE){throw 'habitat templates'}
python Eclipse/habitats/make.py
if($LASTEXITCODE){throw 'habitat jar'}
} elseif(!(Test-Path Eclipse/habitats/sol-habitats.jar)){throw 'Missing sol-habitats.jar and builder skill'}
python Eclipse/forge.py --crown
if($LASTEXITCODE){throw 'forge'}
