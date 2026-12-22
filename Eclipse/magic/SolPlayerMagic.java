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
        int mindPoints = 0;
        int magicPoints = 0;
        long lastSpendTick = 0L;
        int rpgLevel = 1;
        double rpgXp = 0.0;
        float abilityPower = 1.0f;
        CompoundTag mastery=new CompoundTag();
        final int[] cooldowns = new int[5];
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
        boolean dirty = true;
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
            d.activeSlot = Math.clamp(root.getInt("activeSlot"), 0, 4);
            d.mana = root.getFloat("mana");
            d.mindPoints = root.getInt("mindPoints");
            d.magicPoints = root.getInt("magicPoints");
            d.rpgLevel = Math.max(1, root.getInt("rpgLevel"));
            d.rpgXp = Math.max(0.0, root.getDouble("rpgXp"));
            d.infiniteMana = root.getBoolean("infiniteMana");
            d.firstSealGranted = root.getBoolean("firstSealGranted");
            d.pendingSealReward = root.getBoolean("pendingSealReward");
            d.debtTotal = Math.max(0f, root.getFloat("debtTotal"));
            d.debtTicksLeft = Math.max(0, root.getInt("debtTicksLeft"));
            d.debtInstallments = Math.max(0, root.getInt("debtInstallments"));
            d.debtSourceUuid = root.getString("debtSourceUuid");
            String sample = root.getString("diChatSample");
            d.diChatSample = (sample == null || sample.isEmpty()) ? "WOOD" : sample;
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
        root.put("mastery",d.mastery.copy());
        root.putInt("activeSlot", d.activeSlot);
        root.putFloat("mana", d.mana);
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
        try {
            Path file = dataFile(p);
            Files.createDirectories(file.getParent());
            NbtIo.writeCompressed(root, file);
        } catch (Throwable ignored) {}
    }

    private static void recomputeDerived(ServerPlayer p, Data d) {
        int bonus = 0;
        try {
            bonus = sol.Sol.bonusMana(p);
        } catch (Throwable ignored) {}
        d.manaMax = 150.0f + d.rpgLevel * 3.0f + d.mindPoints * 8.0f + bonus;
        float baseRegen = 9.0f + d.mindPoints * 0.5f;
        d.manaRegenPerSec = (bonus >= 55) ? baseRegen * 1.5f : baseRegen;
        d.abilityPower = (1.0f+d.magicPoints*.04f)*(1+.01f*masteryAboveUnlock(d,d.activeSlot));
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

    public static void onLogout(ServerPlayer p) {
        Data d = CACHE.remove(p.getUUID());
        if (d != null) save(p, d);
    }

    public static void updateStats(ServerPlayer p, int mindPoints, int magicPoints) {
        Data d = get(p);
        if (d.mindPoints != mindPoints || d.magicPoints != magicPoints) {
            d.mindPoints = mindPoints;
            d.magicPoints = magicPoints;
            recomputeDerived(p, d);
            d.dirty = true;
            save(p, d);
            sync(p);
        }
    }

    public static String getPowerId(ServerPlayer p) { return get(p).powerId; }

    public static boolean hasPower(ServerPlayer p) {
        String id = get(p).powerId;
        return id != null && !id.isEmpty();
    }

    public static void clearPower(ServerPlayer p) {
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
        BeastPowersServer.revert(p);
        CutSpaceServer.cancelPlayer(p);
        Data d = get(p);
        ChargeSystem.cancel(p);
        Companions.clear(p);
        NaturalPowersServer.cancelPlayer(p);
        GravityServer.cancelPlayer(p);
        SupernaturalPowersServer.cancelPlayer(p);
        V3BodyNuclearSwordServer.cancelPlayer(p);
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
        if (ps == null || ps.skills().isEmpty()) return false;
        for (SolMagicRegistry.SkillSpec s : ps.skills()) {
            if (mastery(p) < s.unlockLevel()) return false;
        }
        return true;
    }

    public static void checkAndGrantFirstSeal(ServerPlayer p) {
        Data d = get(p);
        if (d.firstSealGranted) return;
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
                p.displayClientMessage(Component.literal("§d✦ Hoàn tất trọn bộ năng lực lần đầu — đã nhận 1 §fẤn Chuyển Mệnh§d!"), false);
                System.out.printf("[SOL FateSeal] FIRST_COMPLETION reward delivered player=%s%n", p.getScoreboardName());
            }
        } else {
            p.displayClientMessage(Component.literal("§e[Ấn Chuyển Mệnh] Túi đồ đầy — thưởng 1 Ấn Chuyển Mệnh đang chờ trong kho thưởng."), true);
        }
    }

    public static boolean isFirstSealGranted(ServerPlayer p) { return get(p).firstSealGranted; }
    public static boolean hasPendingSealReward(ServerPlayer p) { return get(p).pendingSealReward; }

    public static void switchPowerKeepProgress(ServerPlayer p, String newPowerId) {
        SolMagicRegistry.PowerSpec spec = SolMagicRegistry.power(newPowerId);
        if (spec == null) return;
        BeastPowersServer.revert(p);
        Data d = get(p);
        ChargeSystem.cancel(p);
        Companions.clear(p);
        NaturalPowersServer.cancelPlayer(p);
        GravityServer.cancelPlayer(p);
        SupernaturalPowersServer.cancelPlayer(p);
        V3BodyNuclearSwordServer.cancelPlayer(p);
        d.powerId = spec.id();
        if (d.activeSlot >= spec.skills().size()) d.activeSlot = 0;
        // Preserve rpgLevel, rpgXp, mindPoints, magicPoints, mana (no free refill), cooldowns (no reset), firstSealGranted
        recomputeDerived(p, d);
        d.dirty = true;
        save(p, d);
        sync(p);
    }

    public static double xpForNext(int level) {
        return 100.0 * Math.max(1, level);
    }

    public static double awardXp(ServerPlayer p, double amount) {
        if (amount <= 0) return 0.0;
        Data d = get(p);
        d.rpgXp += amount;
        while (d.rpgLevel < MAX_LEVEL && d.rpgXp >= xpForNext(d.rpgLevel)) {
            d.rpgXp -= xpForNext(d.rpgLevel);
            d.rpgLevel++;
        }
        d.dirty = true;
        save(p, d);
        sync(p);
        checkAndGrantFirstSeal(p);
        return amount;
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

    static int mastery(ServerPlayer p){var d=get(p);return Math.clamp(d.mastery.getInt(d.powerId)/10,0,50);}
    private static int masteryAboveUnlock(Data d,int slot){
        int m=Math.clamp(d.mastery.getInt(d.powerId)/10,0,50);
        SolMagicRegistry.PowerSpec ps=SolMagicRegistry.power(d.powerId);
        int unlock=(ps!=null&&slot>=0&&slot<ps.skills().size())?ps.skills().get(slot).unlockLevel():0;
        return Math.max(0,m-unlock);
    }
    static int masteryAboveUnlock(ServerPlayer p,int slot){return masteryAboveUnlock(get(p),slot);}
    public static void setMastery(ServerPlayer p, int level) {
        Data d = get(p);
        if (d.powerId == null || d.powerId.isEmpty()) return;
        d.mastery.putInt(d.powerId, Math.clamp(level, 0, 50) * 10);
        recomputeDerived(p, d);
        d.dirty = true;
        save(p, d);
        sync(p);
    }
    static double reach(ServerPlayer p){return reach(p,selected(p));}
    static double reach(ServerPlayer p,int slot){return 1+.01*masteryAboveUnlock(p,slot);}
    static int duration(ServerPlayer p,int base){return duration(p,selected(p),base);}
    static int duration(ServerPlayer p,int slot,int base){return (int)(base*(1+.008*masteryAboveUnlock(p,slot)));}
    static void credit(ServerPlayer p,net.minecraft.world.entity.LivingEntity e){
        if(!(e instanceof net.minecraft.world.entity.monster.Enemy)||!hasPower(p))return;
        var d=get(p);int current=d.mastery.getInt(d.powerId);
        if(current>=500)return;
        d.mastery.putInt(d.powerId,Math.min(500,current+(e.isDeadOrDying()?5:1)));d.dirty=true;
        if(mastery(p)!=current/10)sync(p);
    }
    public static float abilityPower(ServerPlayer p) {
        return abilityPower(p, selected(p));
    }
    public static float abilityPower(ServerPlayer p, int slot) {
        Data d = get(p);
        return (1.0f + d.magicPoints * 0.04f) * (1.0f + 0.01f * masteryAboveUnlock(d, slot));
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
        save(p, d);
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
        save(p, d);
        sync(p);
        return true;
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
        if (ps != null && clamped < ps.skills().size()) {
            if(d.activeSlot!=clamped)ChargeSystem.cancel(p);
            d.activeSlot = clamped;
            d.dirty = true;
            save(p, d);
            sync(p);
        }
    }

    public static void startCooldown(ServerPlayer p, int slot, int ticks) {
        if (slot < 0 || slot >= 5) return;
        Data d = get(p);
        if (ticks <= 0) {
            d.cooldowns[slot] = 0;
        } else {
            float cdMul = Math.max(0.70f, 1.0f - 0.008f * masteryAboveUnlock(d, slot));
            d.cooldowns[slot] = Math.max(1, Math.round(ticks * cdMul));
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
        if (!p.isAlive() || p.isSpectator()) return false;
        Data d = get(p);
        if (d.powerId == null || d.powerId.isEmpty()) {
            fail(p, "Chưa trang bị năng lực SOL");
            return false;
        }
        SolMagicRegistry.PowerSpec ps = SolMagicRegistry.power(d.powerId);
        if (ps == null || slot < 0 || slot >= ps.skills().size()) return false;

        SolMagicRegistry.SkillSpec skill = SolMagicRegistry.variant(ps.skills().get(slot),V3BodyNuclearSwordServer.giant(p));
        // Enforce Power Mastery for skill unlocks (Lv0 always usable immediately)
        if (skill.unlockLevel() > 0 && mastery(p) < skill.unlockLevel()) {
            fail(p, "Cần Thông Thạo " + skill.unlockLevel());
            return false;
        }

        boolean success="sol_cat_khong_gian".equals(ps.id())
            ? CutSpaceServer.activate(p,skill,slot,anchor) : dispatch(p,ps,skill,slot);
        if(success)TempTerrainManager.cast(p,skill.slug(),switch(skill.slug()){
            case "tru_bazan","re_neo","luoi_to"->p.pick(13,0,false).getLocation();
            default->p.position();
        });
        if(success){
            sol.Sol.playEpicCast(p, ps.id(), skill.slug(), skill.castMode());
            PacketDistributor.sendToPlayersNear(p.serverLevel(),null,p.getX(),p.getY(),p.getZ(),96,
                new SolMagicNet.Motion(p.getId(),ps.id(),slot+1,0));
        }
        return success;
    }

    private static boolean dispatch(ServerPlayer p,SolMagicRegistry.PowerSpec ps,SolMagicRegistry.SkillSpec skill,int slot){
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
        if (V3MagnetMatLawDebtServer.POWER_IDS.contains(ps.id())) {
            return V3MagnetMatLawDebtServer.activate(p, ps.id(), skill, slot);
        }

        p.displayClientMessage(Component.literal("§7[SOL Magic] §f" + skill.name() + " §7mới đăng ký dữ liệu (chưa hoàn thiện)."), true);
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
            d.cooldowns[0], d.cooldowns[1], d.cooldowns[2], d.cooldowns[3], d.cooldowns[4]
        ));
        d.dirty = false;
    }

    public static void serverTick(MinecraftServer server) {
        long gameTick = server.overworld().getGameTime();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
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
            } else if (d.mana < d.manaMax && (gameTick - d.lastSpendTick) >= REGEN_DELAY_TICKS) {
                recomputeDerived(p, d);
                d.mana = Math.min(d.manaMax, d.mana + d.manaRegenPerSec / 20.0f);
                changed = true;
            }
            if (changed && (d.dirty || gameTick % 4 == 0)) {
                save(p, d);
                sync(p);
            }
            if (gameTick % 20 == 0) {
                if (d.pendingSealReward) tryDeliverPendingSeal(p);
                else if (!d.firstSealGranted && hasPower(p) && isCurrentPowerComplete(p)) checkAndGrantFirstSeal(p);
            }
        }
    }
}
