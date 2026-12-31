package sol.magic;

import java.nio.file.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Self-contained server-side SOL Magic & RPG state (NO The Awakening dependency).
 * Stored inside player persistent data under compound "sol_magic" and cloned on respawn.
 */
public final class SolPlayerMagic {
    private static final String TAG_ROOT = "sol_magic";
    private static final int REGEN_DELAY_TICKS = 30;
    private static final int MAX_LEVEL = 50;

    private static final class Data {
        String powerId = "";
        int activeSlot = 0;
        float mana = 150.0f;
        float manaMax = 150.0f;
        float manaRegenPerSec = 9.0f;
        int vitPoints = 0;
        int powerPoints = 0;
        int shellPoints = 0;
        int swiftPoints = 0;
        int mindPoints = 0;
        int magicPoints = 0;
        long lastSpendTick = 0L;
        int rpgLevel = 1;
        double rpgXp = 0.0;
        float abilityPower = 1.0f;
        CompoundTag mastery=new CompoundTag();
        boolean masteryDirty;
        double v2Fraction;
        final int[] cooldowns = new int[5];
        final long[] castNumber = new long[5];
        boolean infiniteMana = false;
        boolean firstSealGranted = false;
        boolean pendingSealReward = false;
        long lastCombatTick = -9999L;
        long rerollLockUntilTick = 0L;
        float debtTotal = 0f;
        int debtTicksLeft = 0;
        int debtInstallments = 0;
        String debtSourceUuid = "";
        String diChatSample = "WOOD";
        String retiredPower="";
        int sentIcons;
        boolean dirty = true;
        boolean diskDirty = false;
        boolean gravityFlight = false;
        long lastSaveTick = 0;
    }

    private static final Map<UUID, Data> CACHE = new HashMap<>();

    private static Path dataFile(ServerPlayer p) {
        return p.server.getWorldPath(LevelResource.ROOT).resolve("sol_magic").resolve(p.getUUID() + ".nbt");
    }

    private static Data get(ServerPlayer p) {
        UUID id = p.getUUID();
        Data d = CACHE.get(id);
        if (d != null) return d;
        d = new Data();
        CompoundTag root = new CompoundTag();
        try {
            Path file = dataFile(p);
            if (Files.exists(file)) {
                CompoundTag loaded = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
                if (loaded != null) root = loaded;
            }
        } catch (Throwable ignored) {}
        if (!root.isEmpty()) {
            d.powerId = root.getString("powerId");d.mastery=root.getCompound("mastery");
            d.retiredPower=root.getString("retiredPower");
            boolean migrating=java.util.Set.of("sol_tu_cuc","sol_di_chat","sol_luat_an","sol_doi_no").contains(d.powerId);
            if(migrating){
                Path original=dataFile(p);
                Path backup=original.resolveSibling(original.getFileName()+".pre22");
                try{
                    if(!Files.exists(backup))Files.copy(original,backup);
                }catch(java.io.IOException failure){
                    throw new IllegalStateException("Không thể sao lưu dữ liệu năng lực cũ",failure);
                }
                d.retiredPower=d.powerId;
                d.powerId="";
                d.dirty=true;
            }
            if(!root.getBoolean("masteryV2")){
                for(String key:d.mastery.getAllKeys())d.mastery.putInt(key,Mastery.migrate(d.mastery.getInt(key)));
                d.masteryDirty=true;
            }
            for(String key:d.mastery.getAllKeys()){
                if(d.mastery.getInt(key)>Mastery.start(50)){
                    d.mastery.putInt(key,Mastery.start(50));
                    d.masteryDirty=true;
                }
            }
            d.activeSlot = Math.clamp(root.getInt("activeSlot"), 0, 4);
            if(d.powerId.isEmpty()||d.activeSlot==4&&BeastPowersServer.POWER_IDS.contains(d.powerId))d.activeSlot=0;
            d.mana = root.getFloat("mana");
            d.vitPoints = root.getInt("vitPoints");
            d.powerPoints = root.getInt("powerPoints");
            d.shellPoints = root.getInt("shellPoints");
            d.swiftPoints = root.getInt("swiftPoints");
            d.mindPoints = root.getInt("mindPoints");
            d.magicPoints = root.getInt("magicPoints");
            d.rpgLevel = Math.max(1, root.getInt("rpgLevel"));
            d.rpgXp = Math.max(0.0, root.getDouble("rpgXp"));
            if(d.rpgXp>=xpForNext(d.rpgLevel)){
                settleLevels(d);
                d.dirty=true;
            }
            d.infiniteMana = root.getBoolean("infiniteMana");
            d.firstSealGranted = root.getBoolean("firstSealGranted");
            d.pendingSealReward = migrating || root.getBoolean("pendingSealReward");
            d.debtTotal = Math.max(0f, root.getFloat("debtTotal"));
            d.debtTicksLeft = Math.max(0, root.getInt("debtTicksLeft"));
            d.debtInstallments = Math.max(0, root.getInt("debtInstallments"));
            d.debtSourceUuid = root.getString("debtSourceUuid");
            String sample = root.getString("diChatSample");
            d.diChatSample = (sample == null || sample.isEmpty()) ? "WOOD" : sample;
            d.gravityFlight = root.getBoolean("gravityFlight");
        } else {
            d.rpgLevel = Math.max(1, readScore(p, "rank", 1));
        }
        recomputeDerived(p, d);
        if (root.isEmpty()) {
            d.mana = d.manaMax;
        } else {
            d.mana = Math.clamp(d.mana, 0f, d.manaMax);
        }
        CACHE.put(id, d);
        return d;
    }

    private static int readScore(ServerPlayer p, String name, int fallback) {
        Scoreboard sb = p.getScoreboard();
        Objective obj = sb.getObjective(name);
        if (obj == null) return fallback;
        var sc = sb.getPlayerScoreInfo(p, obj);
        return sc == null ? fallback : sc.value();
    }

    private static void save(ServerPlayer p, Data d) {
        CompoundTag root = new CompoundTag();
        root.putString("powerId", d.powerId == null ? "" : d.powerId);
        root.putString("retiredPower",d.retiredPower);
        root.putBoolean("masteryV2",true);
        root.put("mastery",d.mastery.copy());
        root.putInt("activeSlot", d.activeSlot);
        root.putFloat("mana", d.mana);
        root.putInt("vitPoints", d.vitPoints);
        root.putInt("powerPoints", d.powerPoints);
        root.putInt("shellPoints", d.shellPoints);
        root.putInt("swiftPoints", d.swiftPoints);
        root.putInt("mindPoints", d.mindPoints);
        root.putInt("magicPoints", d.magicPoints);
        root.putInt("rpgLevel", d.rpgLevel);
        root.putDouble("rpgXp", d.rpgXp);
        root.putBoolean("infiniteMana", d.infiniteMana);
        root.putBoolean("firstSealGranted", d.firstSealGranted);
        root.putBoolean("pendingSealReward", d.pendingSealReward);
        root.putFloat("debtTotal", d.debtTotal);
        root.putInt("debtTicksLeft", d.debtTicksLeft);
        root.putInt("debtInstallments", d.debtInstallments);
        root.putString("debtSourceUuid", d.debtSourceUuid == null ? "" : d.debtSourceUuid);
        root.putString("diChatSample", d.diChatSample == null ? "WOOD" : d.diChatSample);
        root.putBoolean("gravityFlight", d.gravityFlight);
        try {
            Path file = dataFile(p);
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            NbtIo.writeCompressed(root, tmp);
            try {
                Files.move(tmp, file, java.nio.file.StandardCopyOption.ATOMIC_MOVE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            d.diskDirty = false;
            d.lastSaveTick = p.serverLevel().getGameTime();
        } catch (Throwable ex) {
            System.err.println("[SOL Magic] Failed to save " + p.getUUID() + ": " + ex.getMessage());
        }
    }

    public static void setGravityFlight(ServerPlayer p, boolean val) {
        Data d = get(p);
        if (d.gravityFlight == val) return;
        d.gravityFlight = val;
        d.diskDirty = true;
        save(p, d);
    }

    public static boolean consumeStaleGravityFlight(ServerPlayer p) {
        Data d = get(p);
        if (!d.gravityFlight) return false;
        d.gravityFlight = false;
        d.diskDirty = true;
        save(p, d);
        return true;
    }

    private static void recomputeDerived(ServerPlayer p, Data d) {
        int bonus = 0;
        try {
            bonus = sol.Sol.bonusMana(p);
        } catch (Throwable ignored) {}
        int masteryLv = Mastery.level(d.mastery.getInt(d.powerId));
        d.manaMax = 150.0f + d.rpgLevel * 3.0f + d.mindPoints * 8.0f + masteryLv * 2.2f + bonus;
        float baseRegen = 9.0f + d.mindPoints * 0.5f;
        d.manaRegenPerSec = (bonus >= 55) ? baseRegen * 1.5f : baseRegen;
        d.abilityPower = (1.0f + d.magicPoints * 0.04f + secondaryDamageBonus(d.powerId, d.vitPoints, d.powerPoints, d.swiftPoints, d.mindPoints)) * (1 + .01f * masteryAboveUnlock(d, d.activeSlot));
        if (d.mana > d.manaMax) d.mana = d.manaMax;
    }

    public static void onClone(ServerPlayer oldP, ServerPlayer newP) {
        Data d = CACHE.get(oldP.getUUID());
        if (d != null) {
            save(oldP, d);
            CACHE.put(newP.getUUID(), d);
        } else {
            get(newP);
        }
        sync(newP);
    }

    public static void reset() {
        CACHE.clear();
        FLIGHT_COST.clear();
    }
    public static void onLogout(ServerPlayer p) {
        FLIGHT_COST.remove(p.getUUID());
        Data d = CACHE.remove(p.getUUID());
        if (d != null) save(p, d);
    }

    public static void updateStats(ServerPlayer p, int mindPoints, int magicPoints) {
        Data d = get(p);
        updateStats(p, d.vitPoints, d.powerPoints, d.shellPoints, d.swiftPoints, mindPoints, magicPoints);
    }

    public static void updateStats(ServerPlayer p, int vitPoints, int powerPoints, int shellPoints, int swiftPoints, int mindPoints, int magicPoints) {
        Data d = get(p);
        if (d.vitPoints != vitPoints || d.powerPoints != powerPoints || d.shellPoints != shellPoints
                || d.swiftPoints != swiftPoints || d.mindPoints != mindPoints || d.magicPoints != magicPoints) {
            d.vitPoints = vitPoints;
            d.powerPoints = powerPoints;
            d.shellPoints = shellPoints;
            d.swiftPoints = swiftPoints;
            d.mindPoints = mindPoints;
            d.magicPoints = magicPoints;
            recomputeDerived(p, d);
            d.dirty = true;
            save(p, d);
            sync(p);
        }
    }

    /** Secondary stat contribution to skill damage (always smaller than Ma Luc +4%/pt). */
    public static float secondaryDamageBonus(String id, int vit, int power, int swift, int mind) {
        if (id == null) id = "";
        float bonus;
        if (id.equals("sol_fenrir") || id.equals("sol_nemea") || id.equals("sol_cu_the")
                || id.equals("sol_kiem_linh") || id.equals("sol_thach")
                || id.equals("sol_roc") || id.equals("sol_cat_khong_gian")
                || id.startsWith("katana_") || id.startsWith("guardian_")
                || id.startsWith("mercurios_") || id.startsWith("ares_")
                || id.startsWith("kronar_") || id.startsWith("nereion_") || id.startsWith("sol_eclipse_")) {
            bonus = Math.max(0, power) * 0.012f;
        } else {
            bonus = Math.max(0, mind) * 0.010f;
        }
        if (id.equals("sol_thach") || id.equals("sol_moc") || id.equals("sol_thuy")) {
            bonus += Math.max(0, vit) * 0.006f;
        }
        return bonus;
    }

    public static float healPowerRaw(int magic, int mind) {
        return Math.min(2.6f, 1.0f + Math.max(0, magic) * 0.035f + Math.max(0, mind) * 0.012f);
    }

    public static float healPower(ServerPlayer p) {
        Data d = get(p);
        return healPowerRaw(d.magicPoints, d.mindPoints);
    }

    public static float shieldReductionRaw(float baseMitigation, int magic, float bonusMaxHp, int shell, float cap) {
        float val = baseMitigation + Math.max(0, magic) * 0.0045f + Math.max(0f, bonusMaxHp) * 0.0025f + Math.max(0, shell) * 0.0030f;
        return Math.clamp(val, baseMitigation, cap);
    }

    public static float shieldReduction(ServerPlayer p, float baseMitigation, float cap) {
        Data d = get(p);
        return shieldReductionRaw(baseMitigation, d.magicPoints, p.getMaxHealth() - 20f, d.shellPoints, cap);
    }

    public static float shieldHpRaw(float baseShield, int magic, float bonusMaxHp) {
        return Math.min(24f, baseShield * (1.0f + Math.max(0, magic) * 0.03f) + Math.max(0f, bonusMaxHp) * 0.12f);
    }

    public static float shieldHp(ServerPlayer p, float baseShield) {
        Data d = get(p);
        return shieldHpRaw(baseShield, d.magicPoints, p.getMaxHealth() - 20f);
    }

    public static void grantShieldHp(ServerPlayer p, float baseShield) {
        p.setAbsorptionAmount(Math.max(p.getAbsorptionAmount(), shieldHp(p, baseShield)));
    }

    static void beginChannel(ServerPlayer p,int slot){get(p).castNumber[slot]++;}
    public static long castNumber(ServerPlayer p,int slot){return get(p).castNumber[slot];}

    public static String getPowerId(ServerPlayer p) { return get(p).powerId; }

    public static boolean hasPower(ServerPlayer p) {
        String id = get(p).powerId;
        return id != null && !id.isEmpty();
    }

    public record DuplicateCounts(Map<String, Integer> party, Map<String, Integer> online) {}

    static String savedPowerId(MinecraftServer server, UUID uuid) {
        if (server == null || uuid == null) return "";
        Data cached = CACHE.get(uuid);
        if (cached != null) return cached.powerId == null ? "" : cached.powerId;
        ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
        if (sp != null) return getPowerId(sp);
        try {
            Path file = server.getWorldPath(LevelResource.ROOT).resolve("sol_magic").resolve(uuid + ".nbt");
            if (Files.exists(file)) {
                CompoundTag loaded = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
                if (loaded != null) return loaded.getString("powerId");
            }
        } catch (Throwable ignored) {}
        return "";
    }

    public static DuplicateCounts collectDuplicateCounts(ServerPlayer p) {
        Map<String, Integer> party = new HashMap<>();
        Map<String, Integer> online = new HashMap<>();
        if (p == null || p.server == null) return new DuplicateCounts(party, online);
        UUID self = p.getUUID();
        Set<UUID> partyMembers = sol.SolParty.membersOf(p);
        for (UUID mid : partyMembers) {
            if (mid.equals(self)) continue;
            String pid = savedPowerId(p.server, mid);
            if (pid != null && !pid.isEmpty()) party.merge(pid, 1, Integer::sum);
        }
        for (ServerPlayer other : p.server.getPlayerList().getPlayers()) {
            UUID oid = other.getUUID();
            if (oid.equals(self) || partyMembers.contains(oid)) continue;
            String pid = getPowerId(other);
            if (pid != null && !pid.isEmpty()) online.merge(pid, 1, Integer::sum);
        }
        return new DuplicateCounts(party, online);
    }

    public static SolMagicRegistry.PowerSpec pickWeightedPower(ServerPlayer p, List<SolMagicRegistry.PowerSpec> pool) {
        if (pool == null || pool.isEmpty()) return null;
        if (pool.size() == 1) return pool.get(0);
        DuplicateCounts counts = collectDuplicateCounts(p);
        List<String> ids = new ArrayList<>(pool.size());
        for (SolMagicRegistry.PowerSpec ps : pool) ids.add(ps.id());
        int idx = sol.AwakenPoolRules.pickWeightedIndex(
            ids, counts.party(), counts.online(), p.serverLevel().getRandom().nextDouble());
        return idx >= 0 && idx < pool.size() ? pool.get(idx) : pool.get(0);
    }

    public static void clearPower(ServerPlayer p) {
        FrostStep.off(p);
        BeastPowersServer.revert(p);
        CutSpaceServer.cancelPlayer(p);
        Data d = get(p);
        ChargeSystem.cancel(p);
        Companions.clear(p);
        NaturalPowersServer.cancelPlayer(p);
        GravityServer.cancelPlayer(p);
        SupernaturalPowersServer.cancelPlayer(p);
        V3BodyNuclearSwordServer.cancelPlayer(p);
        d.powerId = "";
        d.activeSlot = 0;
        Arrays.fill(d.cooldowns, 0);
        d.dirty = true;
        save(p, d);
        sync(p);
    }

    public static boolean setPower(ServerPlayer p, String powerId) {
        SolMagicRegistry.PowerSpec spec = SolMagicRegistry.power(powerId);
        if (spec == null) return false;
        FrostStep.off(p);
        BeastPowersServer.revert(p);
        CutSpaceServer.cancelPlayer(p);
        Data d = get(p);
        int[] savedCooldowns = d.cooldowns.clone();
        ChargeSystem.cancel(p);
        Companions.clear(p);
        NaturalPowersServer.cancelPlayer(p);
        GravityServer.cancelPlayer(p);
        SupernaturalPowersServer.cancelPlayer(p);
        CutSpaceServer.cancelPlayer(p);
        V3BodyNuclearSwordServer.cancelPlayer(p);
        System.arraycopy(savedCooldowns, 0, d.cooldowns, 0, d.cooldowns.length);
        d.powerId = spec.id();
        d.activeSlot = 0;
        Arrays.fill(d.cooldowns, 0);
        recomputeDerived(p, d);
        d.mana = d.manaMax;
        d.dirty = true;
        save(p, d);
        sync(p);
        return true;
    }

    public static int getLevel(ServerPlayer p) { return get(p).rpgLevel; }

    public static void setLevel(ServerPlayer p, int lvl) {
        Data d = get(p);
        d.rpgLevel = Math.clamp(lvl, 1, MAX_LEVEL);
        d.rpgXp = 0.0;
        d.dirty = true;
        save(p, d);
        sync(p);
        checkAndGrantFirstSeal(p);
    }

    public static void restoreRank(ServerPlayer p,int rank){
        var d=get(p);
        if(rank<=d.rpgLevel)return;
        d.rpgLevel=Math.min(rank,MAX_LEVEL);
        save(p,d);
        sync(p);
    }

    public static void markCombat(ServerPlayer p) {
        Data d = get(p);
        d.lastCombatTick = p.serverLevel().getGameTime();
    }

    public static void clearCombatForQa(ServerPlayer p) {
        Data d = get(p);
        d.lastCombatTick = -9999L;
    }

    public static long combatCooldownTicksLeft(ServerPlayer p) {
        Data d = get(p);
        long now = p.serverLevel().getGameTime();
        long elapsed = now - d.lastCombatTick;
        return elapsed < 200L ? (200L - elapsed) : 0L;
    }

    public static boolean isRerollLocked(ServerPlayer p) {
        Data d = get(p);
        return ChargeSystem.busy(p)||p.serverLevel().getGameTime() < d.rerollLockUntilTick;
    }

    public static void lockReroll(ServerPlayer p, int ticks) {
        Data d = get(p);
        d.rerollLockUntilTick = p.serverLevel().getGameTime() + ticks;
    }

    public static boolean isCurrentPowerComplete(ServerPlayer p) {
        Data d = get(p);
        if (d.powerId == null || d.powerId.isEmpty()) return false;
        SolMagicRegistry.PowerSpec ps = SolMagicRegistry.power(d.powerId);
        if (ps == null || ps.skills().size() != 5) return false;
        for (SolMagicRegistry.SkillSpec s : ps.skills()) {
            if (mastery(p) < s.unlockLevel()) return false;
        }
        return true;
    }

    public static void checkAndGrantFirstSeal(ServerPlayer p) {
        Data d = get(p);
        if (d.firstSealGranted || d.pendingSealReward) return;
        if (!hasPower(p) || !isCurrentPowerComplete(p)) return;
        d.firstSealGranted = true;
        d.pendingSealReward = true;
        d.dirty = true;
        save(p, d);
        System.out.printf("[SOL FateSeal] FIRST_COMPLETION reward queued player=%s power=%s level=%d%n",
            p.getScoreboardName(), d.powerId, d.rpgLevel);
        tryDeliverPendingSeal(p);
    }

    public static void tryDeliverPendingSeal(ServerPlayer p) {
        Data d = get(p);
        if (!d.pendingSealReward) return;
        if (p.getInventory().getFreeSlot() >= 0) {
            net.minecraft.world.item.ItemStack seal = new net.minecraft.world.item.ItemStack(sol.SolItems.AN_CHUYEN_MENH.get(), 1);
            if (p.getInventory().add(seal)) {
                d.pendingSealReward = false;
                d.dirty = true;
                save(p, d);
                p.displayClientMessage(Component.translatable("solrpg.magic.first_complete"), true);
                System.out.printf("[SOL FateSeal] FIRST_COMPLETION reward delivered player=%s%n", p.getScoreboardName());
            }
        } else {
            p.displayClientMessage(Component.translatable("solrpg.magic.fate_full"), true);
        }
    }

    public static boolean isFirstSealGranted(ServerPlayer p) { return get(p).firstSealGranted; }
    public static boolean hasPendingSealReward(ServerPlayer p) { return get(p).pendingSealReward; }

    public static void switchPowerKeepProgress(ServerPlayer p, String newPowerId) {
        SolMagicRegistry.PowerSpec spec = SolMagicRegistry.power(newPowerId);
        if (spec == null) return;
        FrostStep.off(p);
        BeastPowersServer.revert(p);
        Data d = get(p);
        int[] savedCooldowns = d.cooldowns.clone();
        ChargeSystem.cancel(p);
        Companions.clear(p);
        NaturalPowersServer.cancelPlayer(p);
        GravityServer.cancelPlayer(p);
        SupernaturalPowersServer.cancelPlayer(p);
        CutSpaceServer.cancelPlayer(p);
        V3BodyNuclearSwordServer.cancelPlayer(p);
        System.arraycopy(savedCooldowns, 0, d.cooldowns, 0, d.cooldowns.length);
        d.powerId = spec.id();
        if (d.activeSlot >= spec.skills().size()) d.activeSlot = 0;
        // Preserve rpgLevel, rpgXp, mindPoints, magicPoints, mana (no free refill), cooldowns (no reset), firstSealGranted
        recomputeDerived(p, d);
        d.dirty = true;
        save(p, d);
        sync(p);
    }

    public static double xpForNext(int level) {
        return 45.0 * Math.max(1, level);
    }

    public static double awardXp(ServerPlayer p, double amount) {
        if (amount <= 0) return 0.0;
        Data d = get(p);
        if(d.rpgLevel>=MAX_LEVEL)return 0;
        d.rpgXp += amount;
        amount-=settleLevels(d);
        d.dirty = true;
        save(p, d);
        sync(p);
        checkAndGrantFirstSeal(p);
        return amount;
    }

    private static double settleLevels(Data d){
        while (d.rpgLevel < MAX_LEVEL && d.rpgXp >= xpForNext(d.rpgLevel)) {
            d.rpgXp -= xpForNext(d.rpgLevel);
            d.rpgLevel++;
        }
        if(d.rpgLevel==MAX_LEVEL){
            double overflow=d.rpgXp;
            d.rpgXp=0;
            return overflow;
        }
        return 0;
    }

    public static float maxMana(ServerPlayer p) {
        Data d = get(p);
        recomputeDerived(p, d);
        return d.manaMax;
    }

    public static float regenPerSecond(ServerPlayer p) {
        Data d = get(p);
        recomputeDerived(p, d);
        return d.manaRegenPerSec;
    }

    public static float getMana(ServerPlayer p) { return get(p).mana; }

    static int mastery(ServerPlayer p){var d=get(p);return Mastery.level(d.mastery.getInt(d.powerId));}
    private static int masteryAboveUnlock(Data d,int slot){
        int m=Mastery.level(d.mastery.getInt(d.powerId));
        SolMagicRegistry.PowerSpec ps=SolMagicRegistry.power(d.powerId);
        int unlock=(ps!=null&&slot>=0&&slot<ps.skills().size())?ps.skills().get(slot).scalingLevel():0;
        return Math.clamp(m-unlock,0,20);
    }
    static int masteryAboveUnlock(ServerPlayer p,int slot){return masteryAboveUnlock(get(p),slot);}
    public static void setMastery(ServerPlayer p, int level) {
        Data d = get(p);
        if (d.powerId == null || d.powerId.isEmpty()) return;
        d.mastery.putInt(d.powerId, Mastery.start(level));
        recomputeDerived(p, d);
        d.dirty = true;
        save(p, d);
        sync(p);
    }
    static double reach(ServerPlayer p){return reach(p,selected(p));}
    static double reach(ServerPlayer p,int slot){return 1+.01*masteryAboveUnlock(p,slot);}
    static int duration(ServerPlayer p,int base){return duration(p,selected(p),base);}
    static int duration(ServerPlayer p,int slot,int base){return (int)(base*Math.min(1.20,1.0+0.005*Math.max(0,masteryAboveUnlock(p,slot))));}
    public static int masteryTotal(ServerPlayer p){
        var d=get(p);
        return d.mastery.getInt(d.powerId);
    }
    public static int encounterAward(ServerPlayer p,int amount){
        if(!hasPower(p)||amount<=0)return 0;
        int before=masteryTotal(p);
        award(get(p),amount);
        return masteryTotal(p)-before;
    }
    static void train(ServerPlayer p,int xp){
        // Active story encounters have one capped pool. Do not stack generic practice XP on top.
        if(xp<=0||!hasPower(p)||sol.SoulProgress.budgeted(p))return;
        var d=get(p);
        int best=0;
        for(var k:d.mastery.getAllKeys())best=Math.max(best,Mastery.level(d.mastery.getInt(k)));
        double scaled=xp*sol.SoulBudget.catchup(best,mastery(p))+d.v2Fraction;
        d.v2Fraction=scaled-Math.floor(scaled);
        award(d,(int)scaled);
    }
    private static void award(Data d,int amount){
        int current=d.mastery.getInt(d.powerId);
        if(amount<=0||current>=Mastery.start(50))return;
        d.mastery.putInt(d.powerId,Math.min(Mastery.start(50),current+amount));
        d.masteryDirty=true;
    }
    public static float abilityPower(ServerPlayer p) {
        return abilityPower(p, selected(p));
    }
    public static float abilityPower(ServerPlayer p, int slot) {
        Data d = get(p);
        return (1.0f + d.magicPoints * 0.04f + secondaryDamageBonus(d.powerId, d.vitPoints, d.powerPoints, d.swiftPoints, d.mindPoints)) * (1.0f + 0.01f * masteryAboveUnlock(d, slot));
    }
    public static float weaponPower(ServerPlayer p) {
        return sol.MythicRules.skillScale(get(p).powerPoints);
    }

    public static float relicMagicPower(ServerPlayer p) {
        return sol.MythicRules.skillScale(get(p).magicPoints);
    }

    public static boolean trySpendMana(ServerPlayer p, float cost) {
        return consumeMana(p, cost);
    }

    public static void restoreMana(ServerPlayer p, float delta) {
        addMana(p, delta);
    }

    public static void addMana(ServerPlayer p, float delta) {
        Data d = get(p);
        recomputeDerived(p, d);
        d.mana = Math.clamp(d.mana + delta, 0f, d.manaMax);
        d.dirty = true;
        sync(p);
    }

    public static boolean isInfiniteMana(ServerPlayer p) { return get(p).infiniteMana; }

    public static void setInfiniteMana(ServerPlayer p, boolean val) {
        Data d = get(p);
        d.infiniteMana = val;
        if (val) d.mana = d.manaMax;
        d.dirty = true;
        save(p, d);
        sync(p);
    }

    public static boolean consumeMana(ServerPlayer p, float cost) {
        Data d = get(p);
        if (d.infiniteMana) return true;
        if (d.mana < cost) {
            fail(p, "Không đủ Ma Lực");
            return false;
        }
        d.mana -= cost;
        d.lastSpendTick = p.serverLevel().getGameTime();
        d.dirty = true;
        sync(p);
        sync(p);
        return true;
    }

    private static final Map<UUID,int[]> FLIGHT_COST=new HashMap<>();
    static float flightManaPerTick(int ticks){return (3+2*(ticks/100))/20f;}
    static boolean drainFlight(ServerPlayer p){
        int[] s=FLIGHT_COST.computeIfAbsent(p.getUUID(),k->new int[3]);
        s[1]=0;s[2]=(int)p.server.getTickCount();
        if(!drainSustained(p,flightManaPerTick(s[0])))return false;
        s[0]=Math.min(s[0]+1,72000);
        return true;
    }
    static boolean flightCostActive(ServerPlayer p){
        int[] s=FLIGHT_COST.get(p.getUUID());
        return s!=null&&p.server.getTickCount()-s[2]<=1;
    }
    private static void tickFlightRecovery(ServerPlayer p){
        int[] s=FLIGHT_COST.get(p.getUUID());if(s==null)return;
        if(flightCostActive(p)||!p.onGround()){s[1]=0;return;}
        if(++s[1]>=200)FLIGHT_COST.remove(p.getUUID());
    }

    public static boolean drainSustained(ServerPlayer p, float perTick) {
        Data d = get(p);
        if (d.infiniteMana) return true;
        if (d.mana < perTick) {
            d.mana = 0f;
            d.dirty = true;
            sync(p);
            return false;
        }
        d.mana -= perTick;
        d.lastSpendTick = p.serverLevel().getGameTime();
        d.dirty = true;
        return true;
    }

    static int selected(ServerPlayer p){return get(p).activeSlot;}
    public static void setActiveSlot(ServerPlayer p, int slot) {
        Data d = get(p);
        int clamped = Math.clamp(slot, 0, 4);
        SolMagicRegistry.PowerSpec ps = SolMagicRegistry.power(d.powerId);
        if(clamped==4&&BeastPowersServer.POWER_IDS.contains(d.powerId)&&!BeastPowersServer.isTransformed(p,d.powerId))return;
        if (ps != null && clamped < ps.skills().size()) {
            if(d.activeSlot!=clamped)ChargeSystem.cancel(p);
            d.activeSlot = clamped;
            d.dirty = true;
            save(p, d);
            sync(p);
        }
    }

    public static int cooldownTicks(int ticks,int aboveUnlock){
        return ticks<=0?0:Math.max(1,Math.round(ticks*Math.max(.85f,1-.005f*Math.max(0,aboveUnlock))));
    }
    public static void startCooldown(ServerPlayer p, int slot, int ticks) {
        if (slot < 0 || slot >= 5) return;
        Data d = get(p);
        if (ticks <= 0) {
            d.cooldowns[slot] = 0;
        } else {
            d.cooldowns[slot]=cooldownTicks(ticks,masteryAboveUnlock(d,slot));
        }
        d.dirty = true;
        sync(p);
    }

    public static void reduceCooldown(ServerPlayer p, int slot, int ticks) {
        if (slot < 0 || slot >= 5 || ticks <= 0) return;
        Data d = get(p);
        if (d.cooldowns[slot] <= 0) return;
        d.cooldowns[slot] = Math.max(0, d.cooldowns[slot] - ticks);
        d.dirty = true;
        sync(p);
    }

    public static void reduceOtherCooldowns(ServerPlayer p, int skipSlot, int ticks) {
        if (ticks <= 0) return;
        Data d = get(p);
        boolean changed = false;
        for (int i = 0; i < 5; i++) {
            if (i == skipSlot || d.cooldowns[i] <= 0) continue;
            d.cooldowns[i] = Math.max(0, d.cooldowns[i] - ticks);
            changed = true;
        }
        if (changed) {
            d.dirty = true;
            sync(p);
        }
    }

    public static int cooldownLeft(ServerPlayer p, int slot) {
        if (slot < 0 || slot >= 5) return 0;
        return get(p).cooldowns[slot];
    }

    public static boolean activateSlot(ServerPlayer p, int slot) {
        return activateSlot(p,slot,null);
    }

    static boolean activateSlot(ServerPlayer p,int slot,net.minecraft.world.phys.Vec3 anchor) {
        return activateSlot(p,slot,anchor,p.isShiftKeyDown());
    }
    static boolean activateSlot(ServerPlayer p,int slot,net.minecraft.world.phys.Vec3 anchor,boolean shift) {
        if (!p.isAlive() || p.isSpectator()) return false;
        Data d = get(p);
        if (d.powerId == null || d.powerId.isEmpty()) {
            fail(p, "Chưa trang bị năng lực SOL");
            return false;
        }
        SolMagicRegistry.PowerSpec ps = SolMagicRegistry.power(d.powerId);
        if (ps == null || slot < 0 || slot >= ps.skills().size()) return false;

        SolMagicRegistry.SkillSpec skill = SolMagicRegistry.variant(ps.skills().get(slot),V3BodyNuclearSwordServer.giant(p));
        if ("sol_kiem_linh".equals(ps.id())) skill=SolMagicRegistry.swordVariant(skill,sol.SolItems.kiemHonGreat(p.getMainHandItem()));
        // Enforce Power Mastery for skill unlocks (Lv0 always usable immediately)
        if (skill.unlockLevel() > 0 && mastery(p) < skill.unlockLevel()) {
            fail(p, "Cần Thông Thạo " + skill.unlockLevel());
            return false;
        }

        var before=p.position();

        // Synchronous hits must see the same number as later pulses from this cast.
        d.castNumber[slot]++;
        boolean success=SolCasts.handles(skill.slug())?SolCasts.cast(p,skill):skill.slug().equals("che_chu")?Companions.castWard(p,skill,Companions.spirit(p),shift)
            :"sol_kiem_linh".equals(ps.id())?V3BodyNuclearSwordServer.castKiemLinh(p,skill,slot,shift)
            :"sol_cat_khong_gian".equals(ps.id())
            ? CutSpaceServer.activate(p,skill,slot,anchor) : dispatch(p,ps,skill,slot);
        if(!success)d.castNumber[slot]--;
        if(success)SolPassives.cast(p,skill);
        if(success&&!SolCasts.handles(skill.slug()))TempTerrainManager.cast(p,skill.slug(),switch(skill.slug()){
            case "tru_bazan","re_neo","luoi_to"->p.pick(13,0,false).getLocation();
            default->p.position();
        });
        if(success){
            if(Mastery.castXp(skill.slug())>0&&p.position().distanceToSqr(before)>=36)Training.move(p);
            if(skill.slug().equals("hoa_bo")||skill.slug().equals("thiem_bo"))Training.dash(p,before);
            sol.Sol.playEpicCast(p, ps.id(), skill.slug(), skill.castMode());
            PacketDistributor.sendToPlayersNear(p.serverLevel(),null,p.getX(),p.getY(),p.getZ(),96,
                new SolMagicNet.Motion(p.getId(),ps.id(),slot+1,0));
        }
        return success;
    }

    private static boolean dispatch(ServerPlayer p,SolMagicRegistry.PowerSpec ps,SolMagicRegistry.SkillSpec skill,int slot){
        if(skill.slug().equals("truot_bang"))return FrostStep.toggle(p);
        if ("sol_trong_luc".equals(ps.id())) {
            return GravityServer.activate(p, skill, slot);
        }
        if (NaturalPowersServer.POWER_IDS.contains(ps.id())) {
            return NaturalPowersServer.activate(p, ps.id(), skill, slot);
        }
        if (SupernaturalPowersServer.POWER_IDS.contains(ps.id())) {
            return SupernaturalPowersServer.activate(p, ps.id(), skill, slot);
        }
        if (BeastPowersServer.POWER_IDS.contains(ps.id())) {
            return BeastPowersServer.activate(p, ps.id(), skill, slot);
        }
        if (V3BodyNuclearSwordServer.POWER_IDS.contains(ps.id())) {
            return V3BodyNuclearSwordServer.activate(p, ps.id(), skill, slot);
        }

        p.displayClientMessage(Component.translatable("solrpg.magic.wip_skill", skill.name()), true);
        return false;
    }

    public static float getDebtTotal(ServerPlayer p) { return get(p).debtTotal; }
    public static int getDebtTicksLeft(ServerPlayer p) { return get(p).debtTicksLeft; }
    public static int getDebtInstallments(ServerPlayer p) { return get(p).debtInstallments; }
    public static String getDebtSourceUuid(ServerPlayer p) { return get(p).debtSourceUuid == null ? "" : get(p).debtSourceUuid; }
    public static void setDebt(ServerPlayer p, float total, int ticksLeft, int installments, String sourceUuid) {
        Data d = get(p);
        d.debtTotal = Math.max(0f, total);
        d.debtTicksLeft = Math.max(0, ticksLeft);
        d.debtInstallments = Math.max(0, installments);
        d.debtSourceUuid = sourceUuid == null ? "" : sourceUuid;
        if (d.debtTotal <= 0.001f) {
            d.debtTotal = 0f;
            d.debtTicksLeft = 0;
            d.debtInstallments = 0;
            d.debtSourceUuid = "";
        }
        d.dirty = true;
        save(p, d);
    }

    public static String getDiChatSample(ServerPlayer p) {
        String s = get(p).diChatSample;
        return (s == null || s.isEmpty()) ? "WOOD" : s;
    }
    public static void setDiChatSample(ServerPlayer p, String sample) {
        Data d = get(p);
        d.diChatSample = (sample == null || sample.isEmpty()) ? "WOOD" : sample;
        d.dirty = true;
        save(p, d);
    }

    public static void fail(ServerPlayer p, String msg) {
        p.displayClientMessage(Component.literal("§c" + msg), true);
        PacketDistributor.sendToPlayer(p, new SolMagicNet.MagicFailPayload(msg));
    }

    public static void sync(ServerPlayer p) {
        Data d = get(p);
        recomputeDerived(p, d);
        d.sentIcons=SkillIcons.state(p,d.powerId);
        PacketDistributor.sendToPlayer(p, new SolMagicNet.MagicStatePayload(
            d.powerId == null ? "" : d.powerId,
            d.activeSlot,
            d.mana,
            d.manaMax,
            d.rpgLevel,
            d.rpgXp,
            xpForNext(d.rpgLevel),
            d.abilityPower,mastery(p),
            d.infiniteMana,
            d.cooldowns[0], d.cooldowns[1], d.cooldowns[2], d.cooldowns[3], d.cooldowns[4], d.mastery.getInt(d.powerId)-Mastery.start(mastery(p)),
            d.sentIcons
        ));
        d.dirty = false;
    }

    public static void serverTick(MinecraftServer server) {
        long gameTick = server.overworld().getGameTime();
        SkillMarks.tick();
        SolCasts.tick();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            SolPassives.tick(p);
            tickFlightRecovery(p);
            Training.tick(p);
            Data d = get(p);
            boolean changed = false;
            for (int i = 0; i < 5; i++) {
                if (d.cooldowns[i] > 0) {
                    d.cooldowns[i]--;
                    changed = true;
                }
            }
            if (d.infiniteMana && d.mana < d.manaMax) {
                d.mana = d.manaMax;
                changed = true;
            } else if (d.mana < d.manaMax && !flightCostActive(p) && (gameTick - d.lastSpendTick) >= REGEN_DELAY_TICKS) {
                recomputeDerived(p, d);
                d.mana = Math.min(d.manaMax, d.mana + d.manaRegenPerSec / 20.0f);
                changed = true;
            }
            if (d.masteryDirty || d.dirty || (changed && gameTick % 4 == 0)) {
                if (d.masteryDirty || d.diskDirty || (gameTick - d.lastSaveTick) >= 200) {
                    save(p, d);
                }
                d.masteryDirty = false;
                d.dirty = false;
                sync(p);
            } else if (d.sentIcons!=SkillIcons.state(p,d.powerId)) sync(p);
            if (gameTick % 20 == 0) {
                if (d.pendingSealReward) tryDeliverPendingSeal(p);
                else if (!d.firstSealGranted && hasPower(p) && isCurrentPowerComplete(p)) checkAndGrantFirstSeal(p);
            }
        }
    }
}
