package sol;

/** Pure Java rules for the 3-state non-glaring Guard / Parry / Guard-Break feedback system. */
public final class GuardFxRules {
    private GuardFxRules() {}

    public static final byte BLOCK = 0;
    public static final byte PARRY = 1;
    public static final byte BREAK = 2;

    public static final double BROADCAST_RANGE = 48.0;
    public static final int MAX_ACTIVE = 24;

    public static int primaryColor(byte kind) {
        return switch (kind) {
            case PARRY -> 0xD9A441;
            case BREAK -> 0xC94438;
            default -> 0x8FA4B8;
        };
    }

    public static int secondaryColor(byte kind) {
        return switch (kind) {
            case PARRY -> 0xEBD28C;
            case BREAK -> 0xE08B3E;
            default -> 0xC8B590;
        };
    }

    public static int sparkAltColor(byte kind) {
        return switch (kind) {
            case PARRY -> 0xCC7B28;
            case BREAK -> 0xD95938;
            default -> 0xA8B6C4;
        };
    }

    public static int totalLife(byte kind) {
        return switch (kind) {
            case PARRY -> 9;
            case BREAK -> 10;
            default -> 6;
        };
    }

    public static int shapeLife(byte kind) {
        return switch (kind) {
            case PARRY -> 6;
            case BREAK -> 7;
            default -> 4;
        };
    }

    public static float startRadius(byte kind) {
        return switch (kind) {
            case PARRY -> 0.18f;
            case BREAK -> 0.22f;
            default -> 0.16f;
        };
    }

    public static float endRadius(byte kind) {
        return switch (kind) {
            case PARRY -> 0.72f;
            case BREAK -> 0.62f;
            default -> 0.34f;
        };
    }

    public static float baseAlpha(byte kind) {
        return switch (kind) {
            case PARRY -> 0.68f;
            case BREAK -> 0.65f;
            default -> 0.40f;
        };
    }

    public static float lineWidth(byte kind) {
        return switch (kind) {
            case PARRY -> 0.030f;
            case BREAK -> 0.028f;
            default -> 0.024f;
        };
    }

    public static float shakeAmp(byte kind) {
        return switch (kind) {
            case PARRY -> 0.38f;
            case BREAK -> 0.65f;
            default -> 0.20f;
        };
    }

    public static int shakeTicks(byte kind) {
        return switch (kind) {
            case PARRY -> 4;
            case BREAK -> 6;
            default -> 3;
        };
    }

    public static int priority(byte kind) {
        return switch (kind) {
            case BREAK -> 3;
            case PARRY -> 2;
            case BLOCK -> 1;
            default -> 0;
        };
    }

    public static boolean shouldEmit(long prevTick, byte prevKind, long nowTick, byte nextKind) {
        return nowTick != prevTick || priority(nextKind) > priority(prevKind);
    }

    public static int sparkCount(byte kind, int quality, boolean reducedFlash) {
        int base = switch (kind) {
            case PARRY -> 11;
            case BREAK -> 7;
            default -> 5;
        };
        if (reducedFlash || quality <= 0) {
            return Math.max(2, (int) Math.round(base * 0.45));
        }
        if (quality >= 2) {
            return base + (kind == PARRY ? 1 : 0);
        }
        return base;
    }

    public static double parryFovDelta(double ageTicks) {
        if (ageTicks < 0.0 || ageTicks >= 4.0) return 0.0;
        if (ageTicks < 1.2) {
            return -0.9 * Math.sin((ageTicks / 1.2) * (Math.PI * 0.5));
        }
        double u = (ageTicks - 1.2) / 2.8;
        double wave = Math.sin(u * Math.PI);
        return -0.9 * Math.pow(1.0 - u, 3.0) + 1.2 * wave * (1.0 - u * 0.35);
    }
}
