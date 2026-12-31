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

    /**
     * Resolves server-sent translation tokens of the form "$key" or "$key|arg1|arg2".
     * Supports multi-line strings (splitting on '\n') and recursive "$..." arguments.
     * Client-only — never call from server code.
     */
    public static String trOrRaw(String s) {
        if (s == null || s.isEmpty() || !s.contains("$")) return s == null ? "" : s;
        String[] lines = s.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            lines[i] = resolveToken(lines[i]);
        }
        return String.join("\n", lines);
    }

    private static String resolveToken(String token) {
        if (token == null || token.length() < 2 || token.charAt(0) != '$') return token == null ? "" : token;
        String[] parts = token.substring(1).split("\\|", -1);
        String key = parts[0];
        if (!I18n.exists(key)) return token;
        if (parts.length == 1) return I18n.get(key);
        Object[] args = new Object[parts.length - 1];
        for (int i = 1; i < parts.length; i++) {
            args[i - 1] = resolveToken(parts[i]);
        }
        return I18n.get(key, args);
    }
}
