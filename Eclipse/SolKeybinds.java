package sol;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.extensions.IKeyMappingExtension;
import net.neoforged.neoforge.client.settings.KeyModifier;

/**
 * One-time client keybind conflict migration for existing profiles.
 * Guarded by config/sol-keybinds-v2.flag so user customizations are never overwritten afterwards.
 * Unbinds all unused/editor/conflicting mod keys and enforces unique bindings on core gameplay keys.
 */
final class SolKeybinds {
    private static boolean ran = false;

    private static final Map<String, String> CORE_BINDS = Map.ofEntries(
        Map.entry("key.playerlist", "key.keyboard.caps.lock"),
        Map.entry("key.epicfight.switch_mode", "key.keyboard.r"),
        Map.entry("key.epicfight.dodge", "key.keyboard.left.alt"),
        Map.entry("key.epicfight.weapon_innate_skill", "key.keyboard.v"),
        Map.entry("key.solrpg.cast", "key.keyboard.c"),
        Map.entry("key.solrpg.wheel", "key.keyboard.tab"),
        Map.entry("Thi triển kỹ năng", "key.keyboard.c"),
        Map.entry("Vòng chọn kỹ năng SOL", "key.keyboard.tab"),
        Map.entry("Bảng nhân vật", "key.keyboard.k"),
        Map.entry("key.ftbquests.quests", "key.keyboard.l"),
        Map.entry("gui.xaero_open_map", "key.keyboard.m"),
        Map.entry("key.sophisticatedbackpacks.open_backpack", "key.keyboard.b"),
        Map.entry("accessories.key.open_accessories_screen", "key.keyboard.h"),
        Map.entry("key.travelers_lantern.toggle", "key.keyboard.backslash"),
        Map.entry("key.combat_evolution.execution", "key.keyboard.x"),
        Map.entry("key.simplyswords.mainhand_ability", "key.keyboard.z"),
        Map.entry("key.cataclysm.ability", "key.keyboard.y"),
        Map.entry("fdlib.key.end_cutscene", "key.keyboard.j"),
        Map.entry("key.dragon_strike", "key.keyboard.g"),
        Map.entry("key.dragon_fireAttack", "key.keyboard.n"),
        Map.entry("key.dragon_down", "key.keyboard.grave.accent"),
        Map.entry("key.dragon_change_view", "key.keyboard.f7"),
        Map.entry("iris.keybind.shaderPackSelection", "key.keyboard.f12"),
        Map.entry("iris.keybind.toggleShaders", "key.keyboard.left.bracket")
    );

    private static final Set<String> KEEP_EPIC_FIGHT = Set.of(
        "key.epicfight.switch_mode", "key.epicfight.attack", "key.epicfight.guard",
        "key.epicfight.dodge", "key.epicfight.weapon_innate_skill", "key.epicfight.lock_on"
    );

    private static final Set<String> KEEP_VANILLA = Set.of(
        "key.forward", "key.back", "key.left", "key.right",
        "key.jump", "key.sneak", "key.sprint",
        "key.inventory", "key.drop", "key.swapOffhand",
        "key.chat", "key.command", "key.attack", "key.use", "key.pickItem",
        "key.togglePerspective", "key.screenshot", "key.playerlist"
    );

    private static final Set<String> UNBIND_EXACT = Set.of(
        "key.socialInteractions", "key.advancements", "key.saveToolbarActivator", "key.loadToolbarActivator",
        "key.simplyswords.offhand_ability", "key.travelers_lantern.flame",
        "key.ftbquests.cycle_pinned_tracker", "keybind.name.SCREENSHOT_MANAGER",
        "iris.keybind.reload", "iris.keybind.wireframe"
    );

    private static final String[] UNBIND_PREFIXES = {
        "key.ftbquests.gui", "key.ftbteams.",
        "create.keyinfo.", "pneumaticcraft.", "key.ponder.", "key.punchy.",
        "key.twilightforest.", "key.aether.", "key.jade.", "key.entityculling.",
        "key.modernfix.", "key.curios.", "key.simplytooltips.", "key.deeperdarker.",
        "keybind.invmove.", "key.inventoryessentials.", "key.sophisticatedcore.",
        "key.epicfight_curios_compat."
    };

    private SolKeybinds() {}

    static void migrateOnce(Minecraft m) {
        if (ran || m == null || m.options == null || m.gameDirectory == null) return;
        ran = true;

        healCreateModifiers(m);
        enableDreamsMenuCutscenes(m);

        Path flag = m.gameDirectory.toPath().resolve("config").resolve("sol-keybinds-v2.flag");
        if (Files.exists(flag)) return;

        boolean changed = false;

        // Pass 1: Enforce core binds and explicitly unbind unused/editor/conflicting mod keys.
        for (KeyMapping km : m.options.keyMappings) {
            String name = km.getName();
            if (CORE_BINDS.containsKey(name)) {
                String want = CORE_BINDS.get(name);
                if (!want.equals(km.saveString()) || getMod(km) != KeyModifier.NONE) {
                    setKey(km, want, true);
                    changed = true;
                }
                continue;
            }
            if (shouldUnbind(name)) {
                if (!km.isUnbound() || getMod(km) != KeyModifier.NONE) {
                    setKey(km, "key.keyboard.unknown", true);
                    changed = true;
                }
            }
        }

        // Pass 2: Safety net — unbind any remaining non-essential key that collides with core/vanilla binds.
        Set<String> claimed = new HashSet<>();
        for (KeyMapping km : m.options.keyMappings) {
            if (isEssential(km.getName()) && !km.isUnbound()) {
                claimed.add(signature(km));
            }
        }
        for (KeyMapping km : m.options.keyMappings) {
            String name = km.getName();
            if (isEssential(name) || KEEP_EPIC_FIGHT.contains(name) || km.isUnbound()) continue;
            if (claimed.contains(signature(km))) {
                setKey(km, "key.keyboard.unknown", true);
                changed = true;
            }
        }

        if (changed) {
            KeyMapping.resetMapping();
            m.options.save();
        }

        try {
            if (flag.getParent() != null) Files.createDirectories(flag.getParent());
            Files.writeString(flag, "migrated=2\n");
        } catch (Throwable ignored) {}
    }

    private static void enableDreamsMenuCutscenes(Minecraft m) {
        try {
            Path cfgDir = m.gameDirectory.toPath().resolve("config");
            Path flag = cfgDir.resolve("sol-dreamsmenu-v1.flag");
            if (Files.exists(flag)) return;
            var gson = new com.google.gson.GsonBuilder().setPrettyPrinting().create();
            Path dm = cfgDir.resolve("dreamsmenu.json");
            if (Files.exists(dm)) {
                var obj = com.google.gson.JsonParser.parseString(Files.readString(dm)).getAsJsonObject();
                obj.addProperty("arrivalCutscene", true);
                obj.addProperty("exitCutscene", true);
                Files.writeString(dm, gson.toJson(obj) + "\n");
            }
            Path dc = cfgDir.resolve("dreamsmenu-cutscene.json");
            if (Files.exists(dc)) {
                var obj = com.google.gson.JsonParser.parseString(Files.readString(dc)).getAsJsonObject();
                obj.addProperty("enabled", true);
                obj.addProperty("everyJoin", true);
                Files.writeString(dc, gson.toJson(obj) + "\n");
            }
            Files.createDirectories(cfgDir);
            Files.writeString(flag, "enabled=1\n");
        } catch (Throwable ignored) {}
    }

    private static boolean isCreateModifier(String name) {
        return name.startsWith("create.keyinfo.") && name.endsWith("_modifier");
    }

    private static void healCreateModifiers(Minecraft m) {
        boolean healed = false;
        for (KeyMapping km : m.options.keyMappings) {
            if (isCreateModifier(km.getName()) && km.isUnbound()) {
                ((IKeyMappingExtension) (Object) km).setKeyModifierAndCode(KeyModifier.NONE, km.getDefaultKey());
                healed = true;
            }
        }
        if (healed) {
            KeyMapping.resetMapping();
            m.options.save();
        }
    }

    private static boolean isEssential(String name) {
        return CORE_BINDS.containsKey(name)
            || KEEP_VANILLA.contains(name)
            || name.startsWith("key.hotbar.")
            || name.equals("key.jei.focusSearch")
            || name.equals("key.solrpg.weapon_skill")
            || isCreateModifier(name);
    }

    private static boolean shouldUnbind(String name) {
        if (isCreateModifier(name)) return false;
        if (UNBIND_EXACT.contains(name)) return true;
        for (String p : UNBIND_PREFIXES) {
            if (name.startsWith(p)) return true;
        }
        if (name.startsWith("gui.xaero_") && !name.equals("gui.xaero_open_map")) return true;
        if (name.startsWith("key.sophisticatedbackpacks.") && !name.equals("key.sophisticatedbackpacks.open_backpack")) return true;
        if (name.startsWith("key.cataclysm.") && !name.equals("key.cataclysm.ability")) return true;
        if (name.startsWith("key.epicfight.") && !KEEP_EPIC_FIGHT.contains(name)) return true;
        if (name.startsWith("key.jei.") && !name.equals("key.jei.focusSearch")) return true;
        return false;
    }

    private static KeyModifier getMod(KeyMapping km) {
        return ((IKeyMappingExtension) (Object) km).getKeyModifier();
    }

    private static String signature(KeyMapping km) {
        return getMod(km).name() + "|" + km.saveString();
    }

    private static void setKey(KeyMapping km, String code, boolean resetModifier) {
        var key = "key.keyboard.unknown".equals(code) ? InputConstants.UNKNOWN : InputConstants.getKey(code);
        if (resetModifier) {
            ((IKeyMappingExtension) (Object) km).setKeyModifierAndCode(KeyModifier.NONE, key);
        } else {
            km.setKey(key);
        }
    }
}
