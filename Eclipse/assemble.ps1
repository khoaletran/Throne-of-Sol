$ErrorActionPreference='Stop'
& 'C:/Program Files/Java/jdk-23/bin/javac.exe' '@Eclipse/compile.txt' Eclipse/RaceForms.java Eclipse/Gear.java Eclipse/RelicRecipes.java Eclipse/RelicCrafting.java Eclipse/magic/Mastery.java Eclipse/EpicFightCompat.java Eclipse/FtbCompat.java Eclipse/landscape/Relief.java Eclipse/landscape/Scenery.java Eclipse/landscape/Sites.java Eclipse/landscape/PlanetSurface.java Eclipse/Conquest.java Eclipse/ShrineTrials.java Eclipse/magic/SolMagicRegistry.java Eclipse/magic/SolMagicNet.java Eclipse/magic/SolPlayerMagic.java Eclipse/magic/SolMagicClientState.java Eclipse/magic/SolMagicBootstrap.java Eclipse/magic/CutSpaceServer.java Eclipse/magic/SolMagicClient.java Eclipse/magic/CutSpaceRenderer.java Eclipse/magic/NearDeathAwakening.java Eclipse/magic/AwakenClientFx.java Eclipse/magic/FateSealServer.java Eclipse/magic/FateConfirmScreen.java Eclipse/magic/FateRerollClientFx.java Eclipse/magic/SolSkillWheel.java Eclipse/magic/GravityServer.java Eclipse/magic/GravityRenderer.java Eclipse/magic/NaturalPowersServer.java Eclipse/magic/NaturalPowersRenderer.java Eclipse/magic/SupernaturalPowersServer.java Eclipse/magic/BeastPowersServer.java Eclipse/magic/BeastModel.java Eclipse/magic/MagicAudio.java Eclipse/magic/SpellMaterials.java Eclipse/magic/FxOptions.java Eclipse/magic/SkillLayers.java Eclipse/magic/SpellMotion.java Eclipse/magic/SpellPose.java Eclipse/magic/V3BodyNuclearSwordServer.java Eclipse/magic/V3MagnetMatLawDebtServer.java Eclipse/magic/V3PowersRenderer.java Eclipse/magic/ChargeSystem.java Eclipse/magic/ChargeFx.java Eclipse/magic/Companions.java Eclipse/magic/SolCloneEntity.java Eclipse/magic/SolSpiritEntity.java Eclipse/magic/CompanionRenderer.java Eclipse/magic/Rig.java Eclipse/magic/BladeItem.java Eclipse/magic/TempTerrainManager.java Eclipse/magic/MicroPixelFx.java Eclipse/magic/SolLayers.java Eclipse/magic/SolBlockModel.java Eclipse/magic/SolVfxEngine.java Eclipse/magic/MagicScene.java Eclipse/magic/MagicDamage.java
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


