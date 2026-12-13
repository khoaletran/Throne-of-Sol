$ErrorActionPreference='Stop'
& 'C:/Program Files/Java/jdk-23/bin/javac.exe' '@Eclipse/compile.txt'
if($LASTEXITCODE){throw 'javac'}
& 'C:/Program Files/Java/jdk-23/bin/jar.exe' cf Eclipse/pack/overrides/mods/solrpg.jar -C Eclipse/bin .
if($LASTEXITCODE){throw 'jar'}
python Eclipse/forge.py
if($LASTEXITCODE){throw 'forge'}
