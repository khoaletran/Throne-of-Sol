$ErrorActionPreference='Stop'
& 'C:/Program Files/Java/jdk-23/bin/javac.exe' '@Eclipse/compile.txt'
if($LASTEXITCODE){throw 'javac'}
Copy-Item -Path Eclipse/resources/* -Destination Eclipse/bin -Recurse -Force
& 'C:/Program Files/Java/jdk-23/bin/jar.exe' cf Eclipse/pack/overrides/mods/solrpg.jar -C Eclipse/bin .
if($LASTEXITCODE){throw 'jar'}
Copy-Item -Path Eclipse/pack/overrides/mods/solrpg.jar -Destination Eclipse/dist099/overrides/mods/solrpg.jar -Force
python Eclipse/forge.py --crown
if($LASTEXITCODE){throw 'forge'}
