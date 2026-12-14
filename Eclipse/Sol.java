package sol;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.*;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import java.nio.file.*;
import java.util.*;

@Mod("solrpg")
public class Sol {
    record Sync(String data) implements CustomPacketPayload {
        static final Type<Sync> ID = new Type<>(ResourceLocation.parse("solrpg:state"));
        public Type<Sync> type() { return ID; }
    }
    record Action(int id) implements CustomPacketPayload {
        static final Type<Action> ID = new Type<>(ResourceLocation.parse("solrpg:action"));
        public Type<Action> type() { return ID; }
    }

    static final String[] keys = {
        "td","race","rolls","pending","rank","points","stars","vit","power","shell",
        "swift","worn","epoch","step","heart","mend","endure","breath","mind","mana",
        "combat","essence","lineage1","lineage2","lineage3","lineage4","lineage5","lineage6",
        "counter","castcd","dodgecd","rewardcd","lineage7","lineage8","lineage9"
    };
    static final int[] caps = {50, 40, 40, 50};
    static final int RACE_COUNT = 9;
    static final int[][] RUINS = {{384,128},{-480,256},{192,-640},{720,430},{-820,-320},{-210,920},{970,-610},{-1100,620}};
    static final int[] CD_IDXS = {20, 28, 29, 30, 31};
    static final ResourceLocation[] SIDE_ADVS = {
        ResourceLocation.parse("sol:side0"), ResourceLocation.parse("sol:side1"),
        ResourceLocation.parse("sol:side2"), ResourceLocation.parse("sol:side3"),
        ResourceLocation.parse("sol:side4"), ResourceLocation.parse("sol:side5"),
        ResourceLocation.parse("sol:side6"), ResourceLocation.parse("sol:side7")
    };
    static final Set<Scoreboard> checkedBoards = Collections.newSetFromMap(new WeakHashMap<>());
    static final String[] names = {
        "Chưa có tộc", "Người", "Điểu Tộc", "Người Lùn", "Tộc Băng",
        "Thạch Tộc", "Triều Tộc", "Tinh Linh", "Ác Quỷ", "Long Tộc"
    };
    static final String[][] tierTitles = {
        {"", "", ""},
        {"Kẻ Lữ Hành", "Hiệp Sĩ Quang Miện", "Thánh Sứ Bình Minh"},
        {"Dực Nhân", "Phong Dực Chiến Binh", "Thiên Dực Phượng Lôi"},
        {"Thợ Rèn Hầm Sâu", "Đại Sư Đúc Chuông", "Thiết Vương Địa Tâm"},
        {"Hàn Nhân", "Sương Vệ Cực Quang", "Băng Hoàng Đêm Dài"},
        {"Thạch Nhân", "Cự Thạch Hộ Vệ", "Cổ Vương Bazan"},
        {"Hải Nhân", "Triều Vệ Vực Thẳm", "Hải Vương Cổ Triều"},
        {"Tinh Linh Rừng Cổ", "Mộc Vệ Cổ Thụ", "Thượng Cổ Tinh Linh"},
        {"Tiểu Quỷ Tro", "Ác Quỷ Hắc Viêm", "Ma Vương Nhật Thực"},
        {"Long Nhân Sơ Sinh", "Cổ Long Chiến Sĩ", "Chân Long Vương"}
    };

    static int lineageIdx(int r) {
        return r <= 6 ? 21 + r : 31 + (r - 6);
    }

    static int maxMana(int[] v) {
        int r = v[1], t = (r >= 1 && r <= RACE_COUNT) ? Math.clamp(v[lineageIdx(r)], 1, 3) : 1;
        int bonus = switch (r) {
            case 1 -> t == 2 ? 8 : t == 3 ? 16 : 0;
            case 4 -> t == 2 ? 10 : t == 3 ? 20 : 0;
            case 7 -> t == 1 ? 20 : t == 2 ? 40 : 70;
            default -> 0;
        };
        return 50 + v[18] * 4 + bonus;
    }

    final Map<ServerPlayer, String> last = new WeakHashMap<>();
    final Map<UUID, Integer> humanIndomCd = new HashMap<>();
    int step = 5;

    public Sol(IEventBus bus) {
        SolItems.register(bus);
        WorldRules.install();
        Routes.install();
        try {
            if (Files.readString(Path.of("config/sol-step.txt")).trim().equals("3")) step = 3;
        } catch (java.io.IOException ignored) {}

        bus.addListener((RegisterPayloadHandlersEvent e) -> {
            var reg = e.registrar("1");
            reg.playToClient(Sync.ID, ByteBufCodecs.STRING_UTF8.map(Sync::new, Sync::data), (msg, ctx) -> Panel.accept(msg.data()));
            reg.playToServer(Action.ID, ByteBufCodecs.VAR_INT.map(Action::new, Action::id), (msg, ctx) -> {
                if (ctx.player() instanceof ServerPlayer sp) handleAction(sp, msg.id());
            });
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteractSpecific ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p) || !ready(p)) return;
            int npcTab = npcTabOf(ev.getTarget());
            if (npcTab >= 0) {
                ev.setCanceled(true);
                if (ev.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) openNpcGui(p, npcTab, "");
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p) || !ready(p)) return;
            if (npcTabOf(ev.getTarget()) >= 0) ev.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityMobGriefingEvent ev) -> {
            if (ev.getEntity() != null && protectedAt(ev.getEntity().level(), ev.getEntity().blockPosition())) ev.setCanGrief(false);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.FluidPlaceBlockEvent ev) -> {
            if (protectedAt(ev.getLevel(), ev.getPos())) ev.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent ev) -> {
            if (!ev.getPlayer().isCreative() && protectedAt(ev.getLevel(), ev.getPos())) ev.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent ev) -> {
            if (!(ev.getEntity() instanceof net.minecraft.world.entity.player.Player pl && pl.isCreative()) && protectedAt(ev.getLevel(), ev.getPos())) ev.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ExplosionEvent.Detonate ev) ->
            ev.getAffectedBlocks().removeIf(pos -> protectedAt(ev.getLevel(), pos))
        );
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.PistonEvent.Pre ev) -> {
            if (protectedAt(ev.getLevel(), ev.getPos())) ev.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock ev) -> {
            if (!ev.getEntity().isCreative() && protectedAt(ev.getLevel(), ev.getPos()) && !ev.getItemStack().isEmpty()
                    && (ev.getItemStack().getItem() instanceof BucketItem || ev.getItemStack().getItem() instanceof FlintAndSteelItem || ev.getItemStack().getItem() instanceof FireChargeItem))
                ev.setCanceled(true);
        });

        yesman.epicfight.api.event.EpicFightEventHooks.Entity.ON_DODGE.registerEvent(ev -> reward(ev.getEntityPatch(), false));
        yesman.epicfight.api.event.EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME.registerContextAwareEvent((ev, c) -> {
            if (ev.isParried()) reward(ev.getEntityPatch(), true);
        }, -1);

        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post ev) -> {
            if (ev.getNewDamage() <= 0) return;
            if (ev.getEntity() instanceof ServerPlayer p && ready(p)) score(p, "combat").set(32);
            if (ev.getSource().getEntity() instanceof ServerPlayer p && ready(p)) score(p, "combat").set(32);
        });

        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre ev) -> {
            // Attacker bonuses
            if (ev.getSource().getEntity() instanceof ServerPlayer p && ready(p) && ev.getNewDamage() > 0) {
                int r = score(p, "race").get();
                int t = r >= 1 && r <= RACE_COUNT ? Math.clamp(score(p, keys[lineageIdx(r)]).get(), 1, 3) : 1;
                float dmg = ev.getNewDamage();
                boolean melee = ev.getSource().getDirectEntity() == p;

                if (melee && score(p, "counter").get() > 0) {
                    dmg += 2 * score(p, "mend").get();
                    score(p, "counter").set(0);
                }
                if (r == 2 && t == 3 && !p.onGround()) dmg *= 1.25f; // Điểu Tộc T3 airborne bonus
                if (r == 3 && t == 3 && ev.getEntity().getArmorValue() >= 6) dmg *= 1.15f; // Người Lùn T3 armor pierce
                if (r == 4 && t >= 2) ev.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1)); // Tộc Băng slow
                if (r == 6 && t >= 2 && p.isInWaterOrRain()) dmg += (t == 3 ? 3.0f : 1.5f); // Triều Tộc water bonus
                if (r == 7 && (ev.getSource().getDirectEntity() instanceof Projectile || ev.getSource().is(DamageTypeTags.BYPASSES_ARMOR))) {
                    dmg *= (t == 1 ? 1.15f : t == 2 ? 1.25f : 1.35f); // Tinh Linh ranged/magic bonus
                }
                if (r == 8) { // Ác Quỷ: Night/darkness bonus + Lifesteal
                    if (t >= 2 && (p.level().isNight() || p.level().getMaxLocalRawBrightness(p.blockPosition()) <= 7)) dmg *= 1.15f;
                    if (melee) {
                        float steal = t == 1 ? 0.08f : t == 2 ? 0.13f : 0.18f;
                        p.heal(Math.min(4.0f, dmg * steal));
                    }
                }
                if (r == 9) { // Long Tộc: Dragon Wrath + T3 ignite + exhaustion
                    if (p.getHealth() < p.getMaxHealth() * 0.5f) {
                        dmg *= (t == 1 ? 1.15f : t == 2 ? 1.25f : 1.35f);
                    }
                    if (t == 3) ev.getEntity().igniteForSeconds(4);
                    p.causeFoodExhaustion(0.18f);
                }
                ev.setNewDamage(dmg);
            }

            // Defender bonuses & weaknesses
            if (ev.getEntity() instanceof ServerPlayer p && ready(p) && ev.getNewDamage() > 0) {
                int r = score(p, "race").get();
                int t = r >= 1 && r <= RACE_COUNT ? Math.clamp(score(p, keys[lineageIdx(r)]).get(), 1, 3) : 1;
                float dmg = ev.getNewDamage();
                boolean isFire = ev.getSource().is(DamageTypeTags.IS_FIRE);

                if (r == 1 && t == 3 && p.getHealth() - dmg < p.getMaxHealth() * 0.30f) {
                    int lastCd = humanIndomCd.getOrDefault(p.getUUID(), -9999);
                    if (p.tickCount - lastCd >= 600) {
                        humanIndomCd.put(p.getUUID(), p.tickCount);
                        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1));
                        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
                        p.displayClientMessage(Component.literal("§6Ý Chí Quang Miện kích hoạt!"), true);
                    }
                } else if (r == 4) { // Tộc Băng fire weakness & T3 frost thorns
                    if (isFire) dmg *= (t == 1 ? 1.35f : t == 2 ? 1.20f : 1.10f);
                    if (t == 3 && ev.getSource().getEntity() instanceof LivingEntity atk) {
                        atk.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                        atk.hurt(p.damageSources().freeze(), 2.5f);
                    }
                } else if (r == 5 && t == 3 && !ev.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) {
                    dmg *= 0.85f; // Thạch Tộc T3 physical reduction
                } else if (r == 8 && isFire) {
                    dmg *= (t == 1 ? 0.70f : t == 2 ? 0.40f : 0.0f);
                } else if (r == 9 && isFire) {
                    dmg *= (t == 1 ? 0.50f : 0.0f);
                }
                ev.setNewDamage(dmg);
            }
        });

        NeoForge.EVENT_BUS.addListener((LivingDeathEvent ev) -> {
            if (ev.getSource().getEntity() instanceof ServerPlayer p && ready(p)) {
                int r = score(p, "race").get();
                if (r == 8) {
                    int t = Math.clamp(score(p, keys[lineageIdx(r)]).get(), 1, 3);
                    if (t == 3) {
                        p.heal(3.0f);
                        var mana = score(p, "mana");
                        int[] v = readState(p);
                        mana.set(Math.min(maxMana(v), mana.get() + 12));
                        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 0));
                    }
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerXpEvent.XpChange ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p && ready(p) && ev.getAmount() > 0) {
                if (score(p, "race").get() == 1) {
                    int t = Math.clamp(score(p, "lineage1").get(), 1, 3);
                    double mult = t == 1 ? 1.15 : t == 2 ? 1.30 : 1.40;
                    ev.setAmount((int) Math.ceil(ev.getAmount() * mult));
                }
            }
        });

        if (FMLEnvironment.dist == Dist.CLIENT) Panel.install(bus);
    }

    static boolean protectedAt(net.minecraft.world.level.LevelAccessor a, net.minecraft.core.BlockPos pos) {
        if (!(a instanceof net.minecraft.world.level.Level l)) return false;
        int x = pos.getX(), z = pos.getZ();
        if (l.dimension().location().getNamespace().equals("sol")) return Math.abs(x) <= 98 && z >= -180 && z <= 120;
        if (!l.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) return false;
        if (Math.abs(x) <= 66 && Math.abs(z) <= 71 || Math.abs(x - 1600) <= 98 && z >= -180 && z <= 116) return true;
        for (int[] xy : RUINS)
            if (Math.abs(x - xy[0]) <= 16 && Math.abs(z - xy[1]) <= 16) return true;
        return false;
    }

    static void ensureObjectives(ServerPlayer p) {
        var b = p.getScoreboard();
        if (!checkedBoards.add(b)) return;
        for (String k : keys) {
            if (b.getObjective(k) == null) {
                b.addObjective(k, ObjectiveCriteria.DUMMY, Component.literal(k), ObjectiveCriteria.RenderType.INTEGER, false, null);
            }
        }
    }

    static int npcTabOf(net.minecraft.world.entity.Entity e) {
        if (e == null) return -1;
        var tags = e.getTags();
        if (tags.contains("guide_actor") || tags.contains("guide")) return 0;
        if (tags.contains("aurelius") || tags.contains("archive")) return 1;
        if (tags.contains("kael") || tags.contains("train")) return 2;
        if (tags.contains("ghost")) return 5;
        return -1;
    }

    static void openNpcGui(ServerPlayer p, int tab, String msg) {
        ensureObjectives(p);
        int td = score(p, "td").get(), race = score(p, "race").get(), nav = score(p, "nav").get();
        if (tab == 0 && td == 0 && race > 0) {
            cmd(p, "function sol:vow");
            td = score(p, "td").get();
            if (msg.isEmpty()) msg = "Đã lập Lời Thề Quang Miện!";
        } else if (tab == 2 && td < 2 && score(p, "td").get() >= 1) {
            cmd(p, "function sol:learn");
            td = score(p, "td").get();
            if (msg.isEmpty()) msg = "Đã học Guard, Roll, Parrying & nhận Ấn Sao Thủy!";
        }
        PacketDistributor.sendToPlayer(p, new Sync("@npc|" + tab + "|" + td + "|" + race + "|" + nav + "|" + msg));
    }

    static void handleAction(ServerPlayer p, int id) {
        if (!ready(p)) return;
        ensureObjectives(p);
        int td = score(p, "td").get(), race = score(p, "race").get();
        int tab = 4;
        String msg = "";
        switch (id) {
            case 1 -> {
                tab = 0;
                if (td == 0 && race > 0) { cmd(p, "function sol:vow"); msg = "Đã lập Lời Thề Quang Miện!"; }
            }
            case 2 -> {
                tab = 2;
                if (td < 2) { cmd(p, "function sol:learn"); msg = "Đã hoàn tất luyện tập & nhận Ấn Sao Thủy!"; }
            }
            case 3 -> {
                score(p, "tdmenu").set(5);
                cmd(p, "function sol:menu");
                msg = "Đã cấp lại Ấn Hành Tinh hiện tại (nếu đủ điều kiện).";
            }
            case 4 -> {
                score(p, "nav").set(0);
                msg = "Đã tắt dấu chỉ đường.";
            }
            case 5 -> {
                score(p, "tdmenu").set(7);
                cmd(p, "function sol:menu");
                msg = "Đã kiểm tra & cấp lại Chìa Cổng (nếu đủ điều kiện).";
            }
            case 6 -> {
                cmd(p, "function sol:book_ho_so");
                msg = "Đã trao sách Hồ Sơ Tro Tàn (Patchouli).";
            }
            case 7 -> {
                score(p, "tdmenu").set(9);
                cmd(p, "function sol:menu");
                msg = "Đã kiểm tra & cấp lại Ấn Làng / Waystone.";
            }
        }
        openNpcGui(p, tab, msg);
    }

    static boolean ready(ServerPlayer p) { return p.getScoreboard().getObjective("dodgecd") != null; }
    static ScoreAccess score(ServerPlayer p, String k) { var b = p.getScoreboard(); return b.getOrCreatePlayerScore(p, b.getObjective(k)); }
    static void cmd(ServerPlayer p, String command) { p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(2).withSuppressedOutput(), command); }

    static int[] readState(ServerPlayer p) {
        ensureObjectives(p);
        int[] v = new int[keys.length];
        for (int i = 0; i < keys.length; i++) v[i] = score(p, keys[i]).get();
        return v;
    }

    void writeState(ServerPlayer p, int[] v, boolean dirty) {
        for (int i = 0; i < v.length; i++) {
            if (score(p, keys[i]).get() != v[i]) score(p, keys[i]).set(v[i]);
        }
        String data = Arrays.toString(v);
        if (dirty || p.tickCount % 40 == 0 || !data.equals(last.get(p))) {
            last.put(p, data);
            PacketDistributor.sendToPlayer(p, new Sync(data));
        }
    }

    static void reward(yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch<?> patch, boolean parry) {
        if (!(patch.getOriginal() instanceof ServerPlayer p) || !ready(p)) return;
        score(p, "combat").set(32);
        var cd = score(p, parry ? "rewardcd" : "dodgecd");
        if (cd.get() > 0) return;
        int n = score(p, parry ? "mend" : "breath").get(), mode = score(p, parry ? "swift" : "heart").get();
        if (n == 0 || mode == 0) return;
        String title;
        if (parry && mode == 1) { p.heal(n * .6f); title = "Hồi Mạch"; }
        else if (parry) { score(p, "counter").set(20); title = "Phản Kích • 5s"; }
        else if (mode == 1 && patch instanceof yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch<?> pp) {
            pp.setStamina(Math.min(pp.getMaxStamina(), pp.getStamina() + n));
            title = "Điều Tức";
        } else {
            cmd(p, "effect give @s speed " + (1 + n) + " 0 true");
            title = "Lướt Gió";
        }
        cd.set(12);
        p.displayClientMessage(Component.literal(title), true);
    }

    static void mod(ServerPlayer p, net.minecraft.core.Holder<Attribute> attr, double n) {
        var id = ResourceLocation.parse("solrpg:build");
        var a = p.getAttribute(attr);
        if (a == null) return;
        var old = a.getModifier(id);
        if (old != null && old.amount() == n) return;
        if (old != null) a.removeModifier(id);
        if (n != 0) a.addTransientModifier(new AttributeModifier(id, n, AttributeModifier.Operation.ADD_VALUE));
    }

    static void apply(ServerPlayer p, int[] v) {
        int r = v[1];
        int t = (r >= 1 && r <= RACE_COUNT) ? Math.clamp(v[lineageIdx(r)], 1, 3) : 1;

        double hp = v[7], dmg = v[8] * 0.25, aspd = 0, arm = v[9] * 0.5, tough = 0;
        double spd = 0, kb = 0, reach = 0, scale = 0, grav = 0, safeFall = 0, fallMult = 0;
        double stepH = 0, mineEff = 0, waterSpd = 0, subMine = 0;

        switch (r) {
            case 1 -> { // Người
                if (t == 2) { hp += 4; dmg += 1.0; }
                else if (t == 3) { hp += 8; dmg += 2.0; arm += 2.0; }
            }
            case 2 -> { // Điểu Tộc
                hp += (t == 1 ? -4 : t == 2 ? -2 : 0);
                spd += (t == 1 ? 0.008 : t == 2 ? 0.014 : 0.020);
                dmg += (t == 2 ? 1.0 : t == 3 ? 2.5 : 0);
                aspd += (t >= 2 ? 0.25 : 0);
                grav += (t == 1 ? -0.015 : t == 2 ? -0.024 : -0.032);
                safeFall += (t == 1 ? 3.0 : t == 2 ? 6.0 : 12.0);
                fallMult += (t >= 2 ? -0.5 : 0);
                if (t >= 2) stepH += 0.5;
            }
            case 3 -> { // Người Lùn
                scale = -0.15; // 0.85x
                reach = -0.7;
                arm += (t == 1 ? 1 : t == 2 ? 3 : 5);
                dmg += (t == 2 ? 1.5 : t == 3 ? 3.0 : 0);
                kb += (t == 2 ? 0.2 : t == 3 ? 0.4 : 0);
                mineEff += (t == 1 ? 2.0 : t == 2 ? 4.0 : 6.0);
            }
            case 4 -> { // Tộc Băng
                arm += (t == 1 ? 1 : t == 2 ? 3 : 5);
                tough += (t == 3 ? 2.0 : 0);
                p.setTicksFrozen(0);
            }
            case 5 -> { // Thạch Tộc
                scale = (t == 1 ? 0.06 : t == 2 ? 0.12 : 0.18);
                hp += (t == 2 ? 4 : t == 3 ? 10 : 0);
                arm += (t == 1 ? 3 : t == 2 ? 6 : 9);
                tough += (t == 2 ? 1 : t == 3 ? 3 : 0);
                kb += (t == 1 ? 0.3 : t == 2 ? 0.5 : 0.75);
                spd += (t == 1 ? -0.008 : t == 2 ? -0.005 : 0);
            }
            case 6 -> { // Triều Tộc
                if (p.isInWater()) {
                    spd += (t == 1 ? 0.015 : t == 2 ? 0.025 : 0.035);
                } else {
                    spd += (t == 1 ? -0.005 : t == 2 ? -0.002 : 0);
                }
                waterSpd += (t == 1 ? 0.35 : t == 2 ? 0.65 : 1.0);
                subMine += (t >= 2 ? 0.8 : 0.4);
                dmg += (t == 3 ? 1.5 : 0);
            }
            case 7 -> { // Tinh Linh
                scale = (t == 1 ? 0.02 : t == 2 ? 0.04 : 0.05);
                hp += (t == 1 ? -2 : 0);
                spd += (t == 2 ? 0.006 : t == 3 ? 0.010 : 0);
                aspd += (t == 3 ? 0.20 : 0);
            }
            case 8 -> { // Ác Quỷ
                dmg += (t == 2 ? 1.5 : t == 3 ? 3.0 : 0);
                spd += (t == 3 ? 0.008 : 0);
                if (t == 1 && p.level().isDay() && p.level().canSeeSky(p.blockPosition())) arm -= 1.0;
            }
            case 9 -> { // Long Tộc
                scale = (t == 1 ? 0.03 : t == 2 ? 0.07 : 0.12);
                hp += (t == 1 ? 4 : t == 2 ? 8 : 14);
                dmg += (t == 1 ? 1.0 : t == 2 ? 2.5 : 4.0);
                arm += (t == 2 ? 2.0 : t == 3 ? 4.0 : 0);
                tough += (t == 3 ? 2.0 : 0);
                kb += (t == 3 ? 0.25 : 0);
            }
        }

        mod(p, Attributes.MAX_HEALTH, hp);
        mod(p, Attributes.ATTACK_DAMAGE, dmg);
        mod(p, Attributes.ATTACK_SPEED, aspd);
        mod(p, Attributes.ARMOR, arm);
        mod(p, Attributes.ARMOR_TOUGHNESS, tough);
        mod(p, Attributes.MOVEMENT_SPEED, spd);
        mod(p, Attributes.KNOCKBACK_RESISTANCE, kb);
        mod(p, Attributes.BLOCK_INTERACTION_RANGE, reach);
        mod(p, Attributes.SCALE, scale);
        mod(p, Attributes.GRAVITY, grav);
        mod(p, Attributes.SAFE_FALL_DISTANCE, safeFall);
        mod(p, Attributes.FALL_DAMAGE_MULTIPLIER, fallMult);
        mod(p, Attributes.STEP_HEIGHT, stepH);
        mod(p, Attributes.MINING_EFFICIENCY, mineEff);
        mod(p, Attributes.WATER_MOVEMENT_EFFICIENCY, waterSpd);
        mod(p, Attributes.SUBMERGED_MINING_SPEED, subMine);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    static final String[][] RELIC_NAMES = {
        {},
        {"Mảnh Ấn Quang Miện", "Ấn Quang Miện", "Vương Ấn Bình Minh"},
        {"Lông Vũ Gió Nhẹ", "Lông Vũ Mắt Bão", "Dực Vũ Phượng Lôi"},
        {"Búa Đá Hầm Sâu", "Búa Đồng Đúc Chuông", "Búa Vương Địa Tâm"},
        {"Mảnh Băng Cực Quang", "Tinh Thể Cực Quang", "Trái Tim Đêm Dài"},
        {"Mảnh Đá Bazan", "Lõi Vành Đai Sao Thổ", "Vương Lõi Cổ Thạch"},
        {"Vảy Triều Vực", "Ngọc Vực Thẳm", "Vương Ngọc Hải Vương"},
        {"Hạt Mộc Tâm", "Nhánh Cổ Thụ", "Vương Mộc Tinh Linh"},
        {"Mảnh Sừng Quỷ", "Ấn Hắc Viêm", "Vương Ấn Ma Vương"},
        {"Vảy Rồng Tro", "Long Lân Cổ Hỏa", "Chân Long Châu"}
    };

    static void removeOldRelics(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            CustomData cd = st.get(DataComponents.CUSTOM_DATA);
            if (cd != null && cd.copyTag().contains("sol_relic_race")) {
                p.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
    }

    static boolean hasRelic(ServerPlayer p, int race) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            CustomData cd = st.get(DataComponents.CUSTOM_DATA);
            if (cd != null && cd.copyTag().getInt("sol_relic_race") == race) return true;
        }
        return false;
    }

    static void giveRelic(ServerPlayer p, int race, int tier) {
        if (race < 1 || race > RACE_COUNT) return;
        tier = Math.clamp(tier, 1, 3);
        removeOldRelics(p);
        Item base = SolItems.relicItem(race, tier);
        ItemStack stack = new ItemStack(base);
        String name = RELIC_NAMES[race][tier - 1];
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("§6✦ " + name + " §e[Cấp " + tier + "]"));
        stack.set(DataComponents.LORE, new ItemLore(List.of(
            Component.literal("§7Thánh Vật Chủng Tộc • §f" + names[race]),
            Component.literal("§7Đặc tính tộc tự áp dụng theo cấp tiến hóa.")
        )));
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        CompoundTag tag = new CompoundTag();
        tag.putInt("sol_relic_race", race);
        tag.putInt("sol_relic_tier", tier);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        if (!p.getInventory().add(stack)) p.drop(stack, false);
    }

    static int countItem(ServerPlayer p, Item item) {
        if (item == null) return 0;
        int total = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (st.is(item)) total += st.getCount();
        }
        return total;
    }

    static void consumeItem(ServerPlayer p, Item item, int amount) {
        if (item == null || amount <= 0) return;
        int left = amount;
        for (int i = 0; i < p.getInventory().getContainerSize() && left > 0; i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (st.is(item)) {
                int take = Math.min(left, st.getCount());
                st.shrink(take);
                left -= take;
            }
        }
    }

    static void performEvolution(ServerPlayer p, int race, int targetTier, boolean updateScore) {
        if (updateScore) score(p, keys[lineageIdx(race)]).set(targetTier);
        cmd(p, targetTier == 2 ? "advancement grant @s only sol:evolve_t2" : "advancement grant @s only sol:evolve_t3");
        giveRelic(p, race, targetTier);
        if (targetTier == 2) {
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9f, 1.1f);
            p.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1, p.getZ(), 40, 0.7, 1.0, 0.7, 0.2);
            p.displayClientMessage(Component.literal("§6✦ TIẾN HÓA CẤP 2: §e" + tierTitles[race][1]), false);
        } else {
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
            p.serverLevel().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 60, 0.9, 1.2, 0.9, 0.15);
            p.displayClientMessage(Component.literal("§6✦ THỨC TỈNH CẤP 3: §e" + tierTitles[race][2]), false);
        }
    }

    static void spawnTierParticles(ServerPlayer p, int r, int t) {
        if (t < 2 || p.tickCount % (t == 3 ? 10 : 20) != 0) return;
        ServerLevel lvl = p.serverLevel();
        ParticleOptions pt = switch (r) {
            case 1 -> ParticleTypes.END_ROD;
            case 2 -> ParticleTypes.ELECTRIC_SPARK;
            case 3 -> ParticleTypes.FLAME;
            case 4 -> ParticleTypes.SNOWFLAKE;
            case 5 -> ParticleTypes.WAX_ON;
            case 6 -> ParticleTypes.BUBBLE_POP;
            case 7 -> ParticleTypes.HAPPY_VILLAGER;
            case 8 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 9 -> ParticleTypes.FLAME;
            default -> ParticleTypes.END_ROD;
        };
        lvl.sendParticles(pt, p.getX(), p.getY() + 1.0, p.getZ(), t == 3 ? 2 : 1, 0.45, 0.5, 0.45, 0.01);
    }

    void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getScoreboard().getObjective("choice") == null || !ready(p)) return;
        var action = score(p, "choice");
        int a = action.get();
        if (a == 0 && p.tickCount % 5 != 0) return;
        action.set(0);

        int[] v = readState(p);
        if (p.getScoreboard().getOrCreatePlayerScore(ScoreHolder.forNameOnly("#ready"), p.getScoreboard().getObjective("td")).get() != 1) return;

        var lock = score(p, "delay");
        boolean dirty = false;
        if (lock.get() > 0 && p.tickCount % 5 == 0) lock.set(lock.get() - 1);

        if (p.tickCount % 5 == 0) {
            for (int i : CD_IDXS) if (v[i] > 0) v[i]--;
            if (p.tickCount % 20 == 0) {
                int r = v[1];
                int t = (r >= 1 && r <= RACE_COUNT) ? Math.clamp(v[lineageIdx(r)], 1, 3) : 1;
                int regen = v[20] > 0 ? 1 : 4;
                if (r == 7) regen = v[20] > 0 ? (t >= 3 ? 3 : 2) : (t == 3 ? 8 : t == 2 ? 6 : 5);
                v[19] = Math.min(maxMana(v), v[19] + regen);
            }
        }

        if (a > 0 && a / 100 == v[12] + 1 && lock.get() == 0 && p.isAlive()) {
            int k = a % 100;
            if (v[1] == 0) {
                if (k >= 61 && k <= 60 + RACE_COUNT) {
                    v[1] = k - 60;
                    v[2] = 1;
                    v[3] = 0;
                    lock.set(5);
                    dirty = true;
                }
                if (v[1] > 0) {
                    cmd(p, "advancement grant @s only sol:pledge");
                    v[lineageIdx(v[1])] = 1;
                    v[19] = maxMana(v);
                    giveRelic(p, v[1], 1);
                    p.displayClientMessage(Component.literal("§6✦ Đã chốt Khế Ước: §e" + names[v[1]] + " §7• Đặc tính tộc tự áp dụng"), false);
                }
            } else if (k >= 10 && k <= 13 && v[5] > 0) {
                int idx = k == 13 ? 18 : k - 3;
                if (v[idx] < caps[k - 10]) { v[idx]++; v[5]--; dirty = true; }
            } else if (k == 50 && v[19] >= 20 && v[29] == 0 && p.getHealth() < p.getMaxHealth()) {
                v[19] -= 20; v[29] = 40; p.heal(5); dirty = true;
            } else if (v[20] == 0) {
                if (k >= 71 && k <= 70 + RACE_COUNT && v[2] < 3 && k - 70 != v[1]) {
                    v[1] = k - 70;
                    v[3] = 0;
                    v[2]++;
                    v[lineageIdx(v[1])] = Math.max(1, v[lineageIdx(v[1])]);
                    giveRelic(p, v[1], v[lineageIdx(v[1])]);
                    lock.set(5);
                    dirty = true;
                } else if (k == 41) {
                    int li = lineageIdx(v[1]);
                    int curTier = Math.clamp(v[li], 1, 3);
                    if (curTier < 3) {
                        int nextTier = curTier + 1;
                        int needE = curTier == 1 ? 4 : 8;
                        boolean stageOk = curTier == 1 ? (v[0] >= 30 || v[4] >= 12) : (v[0] >= 60 || v[4] >= 25);
                        if (stageOk) {
                            Item upg = SolItems.upgradeItem(v[1], nextTier);
                            Item cat = nextTier == 2 ? SolItems.CORONA_CATALYST.get() : SolItems.PRIMORDIAL_DAWN_CORE.get();
                            int invEss = countItem(p, SolItems.BLOODLINE_ESSENCE.get());
                            if (upg != null && countItem(p, upg) >= 1) {
                                consumeItem(p, upg, 1);
                                v[li] = nextTier;
                                performEvolution(p, v[1], nextTier, false);
                                dirty = true;
                            } else if (v[21] + invEss >= needE) {
                                int fromInv = Math.min(invEss, needE);
                                consumeItem(p, SolItems.BLOODLINE_ESSENCE.get(), fromInv);
                                v[21] -= (needE - fromInv);
                                v[li] = nextTier;
                                performEvolution(p, v[1], nextTier, false);
                                dirty = true;
                            } else if (countItem(p, cat) >= 1 && v[21] + invEss >= needE / 2) {
                                int half = needE / 2;
                                int fromInv = Math.min(invEss, half);
                                consumeItem(p, cat, 1);
                                consumeItem(p, SolItems.BLOODLINE_ESSENCE.get(), fromInv);
                                v[21] -= (half - fromInv);
                                v[li] = nextTier;
                                performEvolution(p, v[1], nextTier, false);
                                dirty = true;
                            } else {
                                p.displayClientMessage(Component.literal("§cCần " + needE + " Tinh Chất (hoặc Vật Phẩm Nâng Cấp tộc) để tiến hóa!"), true);
                            }
                        } else {
                            p.displayClientMessage(Component.literal(curTier == 1 ? "§cCần qua Hồi I (Sao Hỏa) hoặc đạt Cấp 12." : "§cCần qua Hồi II (Sao Thiên Vương) hoặc đạt Cấp 25."), true);
                        }
                    }
                } else if (k == 42) {
                    if (!hasRelic(p, v[1])) {
                        giveRelic(p, v[1], Math.clamp(v[lineageIdx(v[1])], 1, 3));
                        dirty = true;
                    }
                } else if (k == 20 || k == 21) {
                    int i = k == 20 ? 15 : 17;
                    if (v[6] > 0 && v[i] < 5) { v[i]++; v[6]--; dirty = true; }
                } else if (k >= 30 && k <= 33) {
                    int i = k < 32 ? 10 : 14;
                    if (v[i == 10 ? 15 : 17] > 0) { v[i] = 1 + k % 2; dirty = true; }
                }
            }
            if (dirty) v[12]++;
        }

        v[13] = step;
        if (v[1] != 0) {
            int li = lineageIdx(v[1]);
            v[li] = Math.clamp(v[li], 1, 3);
            v[4] = Math.max(1, v[4]);
            int extras = 0;
            for (int i = 0; i < SIDE_ADVS.length; i++) {
                var adv = p.server.getAdvancements().get(SIDE_ADVS[i]);
                if (adv != null && p.getAdvancements().getOrStartProgress(adv).isDone()) extras++;
            }
            int target = Math.min(50, 1 + v[0] / 2 + extras + (v[0] >= 81 ? 1 : 0));
            while (v[4] < target) {
                v[5] += 3;
                if (++v[4] % step == 0) v[6]++;
                dirty = true;
            }
            apply(p, v);
            spawnTierParticles(p, v[1], v[li]);
        }
        writeState(p, v, dirty);
    }
}
