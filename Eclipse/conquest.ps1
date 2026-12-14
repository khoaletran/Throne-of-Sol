$ErrorActionPreference='Stop'
$bin='C:/Program Files/Java/jdk-23/bin'
$work='Eclipse/__pycache__/conquest'
New-Item -ItemType Directory -Force -Path "$work/classes" | Out-Null
(Get-Content Eclipse/compile.txt -Raw).Replace('-d Eclipse/bin',"-d $work/classes") | Set-Content "$work/compile.txt" -Encoding utf8NoBOM
& "$bin/javac.exe" "@$work/compile.txt" Eclipse/landscape/Relief.java Eclipse/landscape/Scenery.java Eclipse/landscape/Sites.java Eclipse/landscape/PlanetSurface.java Eclipse/Conquest.java Eclipse/ShrineTrials.java
if($LASTEXITCODE){throw 'javac'}
python -X utf8 Eclipse/forge.py --crown --conquest
if($LASTEXITCODE){throw 'forge'}
$jar="$work/dist/overrides/mods/solrpg.jar"
Copy-Item Eclipse/pack/overrides/mods/solrpg.jar $jar -Force
& "$bin/jar.exe" uf $jar -C "$work/classes" sol -C Eclipse solhub.mixins.json
if($LASTEXITCODE){throw 'jar'}
python -X utf8 Eclipse/release99.py --conquest
if($LASTEXITCODE){throw 'release'}
