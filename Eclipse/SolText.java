package sol;

import net.minecraft.client.resources.language.I18n;

/**
 * Client-only translation helper.
 * NEVER call from server-side code — use Component.translatable(key, args) on server.
 */
public final class SolText {
    private SolText() {}

    public static String tr(String key, String fallback, Object... args) {
        if (I18n.exists(key)) return I18n.get(key, args);
        return args.length == 0 ? fallback : String.format(fallback, args);
    }
}
