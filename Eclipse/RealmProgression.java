package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import sol.magic.MagicDamage;
import sol.magic.Mastery;

/**
 * Three-Realms progression loop:
 * 1. Main-story dimension gates: Nether Hearth Core (Ch.5 Saturn) & Void Solar Seal (Ch.9 Sun), legacy-save safe.
 * 2. 8 Planetary Leyline Shards dropped exclusively in their home planet dimension (ores, mobs, chests).
 * 3. External mod boss Reward Chest drops (15 / 35 / 65 / 100%) straight into every participating player's inventory.
 */
final class RealmProgression {
    private static boolean installed;
    private static final Map<UUID, Map<UUID, Float>> EXT_BOSS_DAMAGE = new HashMap<>();
    private static int tickCounter;

    static void install() {
        if (installed) return;
        installed = true;
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(RealmProgression::onBlockBreak);
        bus.addListener(RealmProgression::onDamagePost);
        bus.addListener(RealmProgression::onMobDeath);
        bus.addListener(RealmProgression::onServerTick);
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent ev) -> { EXT_BOSS_DAMAGE.clear(); tickCounter = 0; });
    }

    /** Returns planet chapter index 0..7 if inside one of the 8 planet realms (Earth uses x≈1600,z≈0 region), else -1. */
    static int planetIndex(Level level, BlockPos pos) {
        if (level == null) return -1;
        ResourceLocation dim = level.dimension().location();
        if ("sol".equals(dim.getNamespace())) {
            return switch (dim.getPath()) {
                case "thuy" -> 0;
                case "kim" -> 1;
                case "hoa" -> 2;
                case "moc" -> 3;
                case "tho" -> 4;
                case "bang" -> 5;
                case "hai" -> 6;
                default -> -1;
            };
        }
        if ("minecraft".equals(dim.getNamespace()) && "overworld".equals(dim.getPath()) && pos != null) {
            if (Math.abs(pos.getX() - 1600) <= 1200 && Math.abs(pos.getZ()) <= 1200) return 7;
        }
        return -1;
    }

    /** Gate 1 (Ch.5 Saturn socket): requires 1x nether_hearth_core unless already unlocked or legacy save (td >= 45). */
    static boolean checkNetherGate(ServerPlayer p) {
        if (p.isCreative() || Sol.score(p, "td").get() >= 45) return true;
        var data = Conquest.persistent(p);
        var ledger = data.getCompound("PlayerPersisted");
        if (ledger.getBoolean("sol_nether_gate")) return true;
        if (consumeItem(p, SolItems.NETHER_HEARTH_CORE.get())) {
            ledger.putBoolean("sol_nether_gate", true);
            data.put("PlayerPersisted", ledger);
            p.playNotifySound(SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.85f, 1.1f);
            p.serverLevel().sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 28, 0.6, 0.6, 0.6, 0.08);
            p.displayClientMessage(Component.translatable("msg.solrpg.gate.unlocked_nether"), true);
            return true;
        }
        p.displayClientMessage(Component.translatable("msg.solrpg.gate.need_nether"), true);
        p.playNotifySound(SoundEvents.IRON_DOOR_CLOSE, SoundSource.PLAYERS, 0.8f, 0.8f);
        return false;
    }

    /** Gate 2 (Ch.9 Sun departure): requires 1x void_solar_seal unless already unlocked or legacy save (sol_xp_enter_sun). */
    static boolean checkEndGate(ServerPlayer p) {
        if (p.isCreative()) return true;
        var data = Conquest.persistent(p);
        var ledger = data.getCompound("PlayerPersisted");
        if (ledger.getBoolean("sol_end_gate") || ledger.getBoolean("sol_xp_enter_sun")) return true;
        if (consumeItem(p, SolItems.VOID_SOLAR_SEAL.get())) {
            ledger.putBoolean("sol_end_gate", true);
            data.put("PlayerPersisted", ledger);
            p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9f, 1.0f);
            p.serverLevel().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 32, 0.7, 0.7, 0.7, 0.12);
            p.displayClientMessage(Component.translatable("msg.solrpg.gate.unlocked_end"), true);
            return true;
        }
        p.displayClientMessage(Component.translatable("msg.solrpg.gate.need_end"), true);
        p.playNotifySound(SoundEvents.IRON_DOOR_CLOSE, SoundSource.PLAYERS, 0.8f, 0.75f);
        return false;
    }

    private static boolean consumeItem(ServerPlayer p, Item target) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.is(target) && st.getCount() > 0) {
                st.shrink(1);
                return true;
            }
        }
        return false;
    }

    private static boolean isSolStoryBoss(Set<String> tags) {
        if (tags.contains("sol_keeper") || tags.contains("sol_boss") || tags.contains("sol_trainer") || tags.contains("sol_free_boss")) return true;
        for (String t : tags) if (t.matches("(keeper|warden|keyboss)[0-8]")) return true;
        return false;
    }

    private static boolean isShardOre(BlockState state) {
        if (state.is(BlockTags.GOLD_ORES) || state.is(BlockTags.IRON_ORES) || state.is(BlockTags.DIAMOND_ORES)
            || state.is(BlockTags.EMERALD_ORES) || state.is(BlockTags.LAPIS_ORES) || state.is(BlockTags.REDSTONE_ORES)
            || state.is(BlockTags.COPPER_ORES) || state.is(BlockTags.COAL_ORES)) return true;
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String p = id.getPath();
        return p.contains("_ore") || p.startsWith("ore_") || p.contains("ancient_debris")
            || p.contains("amethyst") || p.contains("prismarine") || p.equals("magma_block") || p.equals("blue_ice");
    }

    private static void onBlockBreak(BlockEvent.BreakEvent ev) {
        if (!(ev.getPlayer() instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()) return;
        if (!(ev.getLevel() instanceof ServerLevel sl)) return;
        int idx = planetIndex(sl, ev.getPos());
        if (idx < 0 || !isShardOre(ev.getState())) return;
        if (sl.getRandom().nextInt(100) < 20) {
            ItemStack shard = new ItemStack(SolItems.planetShardByChapter(idx), 1);
            ItemEntity drop = new ItemEntity(sl, ev.getPos().getX() + 0.5, ev.getPos().getY() + 0.5, ev.getPos().getZ() + 0.5, shard);
            sl.addFreshEntity(drop);
        }
    }

    private static void onDamagePost(LivingDamageEvent.Post ev) {
        if (ev.getNewDamage() <= 0f || !(ev.getEntity() instanceof Mob m)) return;
        if (!(ev.getSource().getEntity() instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()) return;
        if (isSolStoryBoss(m.getTags())) return;
        boolean nativeBoss = MagicDamage.nativeBoss(m);
        if (!nativeBoss && (!MagicDamage.hostile(m) || m.getMaxHealth() < 150f)) return;
        EXT_BOSS_DAMAGE.computeIfAbsent(m.getUUID(), k -> new HashMap<>())
            .merge(p.getUUID(), ev.getNewDamage(), Float::sum);
    }

    static int externalBossChestChance(int extTier, boolean nativeBoss) {
        return switch (extTier) {
            case 1 -> nativeBoss ? 15 : 0;
            case 2 -> 35;
            case 3 -> 65;
            case 4 -> 100;
            default -> 0;
        };
    }

    private static void onMobDeath(LivingDeathEvent ev) {
        if (ev.isCanceled() || !(ev.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel sl)) return;
        var tags = m.getTags();
        if (isSolStoryBoss(tags)) {
            EXT_BOSS_DAMAGE.remove(m.getUUID());
            return;
        }

        // 1. Planetary Leyline Shards from planet mobs & elites
        int idx = planetIndex(sl, m.blockPosition());
        if (idx >= 0) {
            boolean elite = tags.contains("sol_chief") || tags.contains("sol_elite") || m.getMaxHealth() >= 60f;
            boolean normal = tags.contains("sol_force") || tags.contains("sol_raider") || tags.contains("sol_sealed") || MagicDamage.hostile(m);
            if (elite || (normal && sl.getRandom().nextInt(100) < 15)) {
                int count = elite ? (1 + sl.getRandom().nextInt(2)) : 1;
                ItemEntity drop = new ItemEntity(sl, m.getX(), m.getY() + 0.5, m.getZ(),
                    new ItemStack(SolItems.planetShardByChapter(idx), count));
                sl.addFreshEntity(drop);
            }
        }

        // 2. External mod boss Reward Chests straight into each participating player's inventory
        Map<UUID, Float> dmgMap = EXT_BOSS_DAMAGE.remove(m.getUUID());
        boolean nativeBoss = MagicDamage.nativeBoss(m);
        if (!nativeBoss && (!MagicDamage.hostile(m) || m.getMaxHealth() < 150f)) return;
        int extTier = Mastery.externalBossTier(m.getMaxHealth(), nativeBoss);
        int chance = externalBossChestChance(extTier, nativeBoss);
        if (chance <= 0) return;

        Set<UUID> participants = new HashSet<>();
        float minDmg = Math.min(10f, m.getMaxHealth() * 0.05f);
        if (dmgMap != null) {
            for (var entry : dmgMap.entrySet()) {
                if (entry.getValue() >= minDmg) participants.add(entry.getKey());
            }
        }
        if (ev.getSource().getEntity() instanceof ServerPlayer killer) {
            participants.add(killer.getUUID());
        }

        ResourceLocation dim = sl.dimension().location();
        for (UUID uid : participants) {
            ServerPlayer p = sl.getServer().getPlayerList().getPlayer(uid);
            if (p == null || p.isCreative() || p.isSpectator()) continue;
            if (sl.getRandom().nextInt(100) >= chance) continue;
            int ch;
            if (idx >= 0) ch = idx;
            else if ("minecraft".equals(dim.getNamespace()) && "the_nether".equals(dim.getPath())) ch = 3 + sl.getRandom().nextInt(2);
            else if ("minecraft".equals(dim.getNamespace()) && "the_end".equals(dim.getPath())) ch = 6 + sl.getRandom().nextInt(2);
            else ch = extTier == 1 ? 2 : extTier == 2 ? 4 : extTier == 3 ? 6 : 7;

            ItemStack chest = PlanetaryKatanas.makeChest(ch, "");
            if (!p.getInventory().add(chest)) {
                ItemEntity drop = p.drop(chest, false);
                if (drop != null) { drop.setNoPickUpDelay(); drop.setGlowingTag(true); }
            }
            p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.15f);
            p.displayClientMessage(Component.translatable("msg.solrpg.ext_boss_chest"), true);
        }
    }

    private static void onServerTick(ServerTickEvent.Post ev) {
        if (++tickCounter % 1200 == 0 && !EXT_BOSS_DAMAGE.isEmpty()) {
            // Drop stale UUIDs if a damaged boss despawned without firing LivingDeathEvent
            EXT_BOSS_DAMAGE.keySet().removeIf(uid -> {
                for (ServerLevel l : ev.getServer().getAllLevels()) {
                    if (l.getEntity(uid) != null) return false;
                }
                return true;
            });
        }
    }
}
