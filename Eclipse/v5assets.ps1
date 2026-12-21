$ErrorActionPreference='Stop'
node .agents/skills/minecraft-builder-skill/scripts/run-build.mjs Eclipse/solar5.mjs --out-dir Eclipse/__pycache__/solar5 --data-version 3955
if($LASTEXITCODE){throw 'solar'}
node .agents/skills/minecraft-builder-skill/scripts/run-build.mjs Eclipse/habitats/houses.mjs --out-dir Eclipse/habitats/review --data-version 3955
if($LASTEXITCODE){throw 'houses'}
python Eclipse/habitats/make.py
if($LASTEXITCODE){throw 'habitats'}
