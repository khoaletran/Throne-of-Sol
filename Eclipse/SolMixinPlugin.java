package sol.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Automatically disables optional third-party mod mixins when those mods are absent,
 * allowing solrpg.jar to boot cleanly standalone on plain NeoForge 1.21.1.
 */
public final class SolMixinPlugin implements IMixinConfigPlugin {
    private static boolean has(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() { return null; }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        int dot = mixinClassName.lastIndexOf('.');
        String simple = dot >= 0 ? mixinClassName.substring(dot + 1) : mixinClassName;
        return switch (simple) {
            case "ArmoryGuard", "ArmoryPose", "ArmorySwing", "BladeKatana", "BowHands" ->
                has("epicfight");
            case "PersonalQuests", "PersonalLogin", "PersonalMembers", "PersonalInventory", "PersonalClient", "SolRewardTitle" ->
                has("ftbquests") && has("ftbteams");
            case "ArmorySwingDedup" -> has("simplyswords");
            case "KeeperSea" -> has("cataclysm");
            case "SolarLink" -> has("awakened");
            default -> true;
        };
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() { return null; }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
