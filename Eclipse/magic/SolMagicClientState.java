package sol.magic;

public final class SolMagicClientState {
    private static String powerId = "";
    static int icons;
    private static int activeSlot = 0;
    private static float mana = 100f;
    private static float manaMax = 100f;
    private static int rpgLevel = 1;
    private static double rpgXp = 0.0;
    private static double rpgXpNext = 100.0;
    public static int mastery,masteryXp;
    private static float abilityPower = 1.0f;
    private static boolean infiniteMana = false;
    private static final int[] cooldowns = new int[5];
    private static int flashTicks = 0;
    private static String failMessage = "";

    public static void apply(SolMagicNet.MagicStatePayload s) {
        powerId = s.powerId() == null ? "" : s.powerId();
        icons=s.icons();
        activeSlot = Math.clamp(s.activeSlot(), 0, 4);
        mana = s.mana();
        manaMax = Math.max(1f, s.manaMax());
        rpgLevel = Math.max(1, s.rpgLevel());
        rpgXp = s.rpgXp();
        rpgXpNext = Math.max(1.0, s.rpgXpNext());
        abilityPower = s.abilityPower();mastery=s.mastery();masteryXp=s.masteryXp();
        infiniteMana = s.infiniteMana();
        cooldowns[0] = s.cd0();
        cooldowns[1] = s.cd1();
        cooldowns[2] = s.cd2();
        cooldowns[3] = s.cd3();
        cooldowns[4] = s.cd4();
    }

    public static void onFail(String msg) {
        failMessage = msg == null ? "" : msg;
        flashTicks = 40;
    }

    public static void clientTick() {
        if (flashTicks > 0) flashTicks--;
        for (int i = 0; i < 5; i++) {
            if (cooldowns[i] > 0) cooldowns[i]--;
        }
    }

    public static void reset() {
        icons=mastery=masteryXp=0;
        powerId = "";
        activeSlot = 0;
        mana = 100f;
        manaMax = 100f;
        rpgLevel = 1;
        rpgXp = 0.0;
        rpgXpNext = 100.0;
        abilityPower = 1.0f;
        infiniteMana = false;
        for (int i = 0; i < 5; i++) cooldowns[i] = 0;
        flashTicks = 0;
        failMessage = "";
    }

    public static boolean hasPower() { return powerId != null && !powerId.isEmpty(); }
    public static String powerId() { return powerId; }
    public static void selectSlot(int slot) {
        var power=currentPower();
        if(power==null||slot<0||slot>=power.skills().size()||slot==activeSlot)return;
        if(SkillIcons.beastLock(power.skills().get(slot))||SolMagicClient.display(power,slot).unlockLevel()>mastery)return;
        // The selection packet precedes any cast in this tick, even on a remote server.
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new SolMagicNet.MagicSlotPayload(slot));
        activeSlot=slot;
    }
    public static int activeSlot() { return activeSlot; }
    public static float mana() { return mana; }
    public static float manaMax() { return manaMax; }
    public static int rpgLevel() { return rpgLevel; }
    public static double rpgXp() { return rpgXp; }
    public static double rpgXpNext() { return rpgXpNext; }
    public static float abilityPower() { return abilityPower; }
    public static boolean infiniteMana() { return infiniteMana; }
    public static int cooldownLeft(int slot) { return (slot >= 0 && slot < 5) ? cooldowns[slot] : 0; }
    public static int flashTicks() { return flashTicks; }
    public static String failMessage() { return failMessage; }

    public static SolMagicRegistry.PowerSpec currentPower() {
        return hasPower() ? SolMagicRegistry.power(powerId) : null;
    }
}
