package sol;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Shared, server-safe tooltip formatter for Throne of Sol equipment.
 * Keeps all gear details aligned to the bronze/ivory palette with clear hierarchy:
 * one rarity/meta line, structured skill & passive blocks, live armor set progress,
 * and muted controls. No client-only classes or formatting codes.
 */
final class GearTooltip {
    static final int PRIMARY = 0xF6EDD2;
    static final int SECONDARY = 0xC1B395;
    static final int MUTED = 0x8E877C;
    static final int GOLD = 0xFFD185;
    static final int JADE = 0x89DFBA;

    private GearTooltip() {}

    private static MutableComponent sep() {
        return Component.literal(" · ").withColor(MUTED);
    }

    static void metaLine(List<Component> tooltip, int grade, int gradeColor, String tagKey) {
        if (tooltip.isEmpty() || grade < 0) return;
        MutableComponent line = Component.translatable("tooltip.solrpg.grade." + grade).withColor(gradeColor);
        if (tagKey != null) {
            line.append(sep()).append(Component.translatable(tagKey).withColor(SECONDARY));
        }
        tooltip.add(1, line);
    }

    static void skillBlock(List<Component> tooltip, String keyCapKey, String nameKey, String costKey, String descKey) {
        tooltip.add(Component.empty());
        MutableComponent head = Component.literal("[").withColor(MUTED)
            .append(Component.translatable(keyCapKey).withColor(GOLD))
            .append(Component.literal("] ").withColor(MUTED))
            .append(Component.translatable(nameKey).withColor(PRIMARY));
        if (costKey != null) {
            head.append(sep()).append(Component.translatable(costKey).withColor(SECONDARY));
        }
        tooltip.add(head);
        tooltip.add(Component.literal("  ").append(Component.translatable(descKey).withColor(SECONDARY)));
    }

    static void passiveBlock(List<Component> tooltip, String descKey) {
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.solrpg.passive_label").withColor(MUTED)
            .append(sep())
            .append(Component.translatable(descKey).withColor(SECONDARY)));
    }

    static void armorSetBlock(List<Component> tooltip, String setId, int equipped) {
        int count = Math.clamp(equipped, 0, 4);
        boolean active2 = count >= 2;
        boolean active4 = count >= 4;
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.solrpg.set_header", count)
            .withColor(active2 ? GOLD : MUTED));
        tooltip.add(Component.literal("  [2/4] ").withColor(active2 ? JADE : MUTED)
            .append(Component.translatable("tooltip.solrpg.armor." + setId + ".2p")
                .withColor(active2 ? PRIMARY : MUTED)));
        tooltip.add(Component.literal("  [4/4] ").withColor(active4 ? JADE : MUTED)
            .append(Component.translatable("tooltip.solrpg.armor." + setId + ".4p")
                .withColor(active4 ? PRIMARY : MUTED)));
    }

    static void controlsLine(List<Component> tooltip, String controlsKey) {
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable(controlsKey).withColor(MUTED));
    }

    static void noteLine(List<Component> tooltip, String key, int color, Object... args) {
        tooltip.add(Component.translatable(key, args).withColor(color));
    }
}
