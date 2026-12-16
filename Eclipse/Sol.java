package sol;
import com.awakenedmod.awakened.core.skill.*;
import com.awakenedmod.awakened.core.PowerService;
import com.awakenedmod.awakened.core.stamina.StaminaSystem;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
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
        "counter","castcd","dodgecd","rewardcd","lineage7","lineage8","lineage9","hubRegen","hubMagic","hubVersion","hubPrestige","hubRate"
    };
    public static final int SUBDIVISIONS=4;
    static final int[] slots = {7,8,9,18,36};
    static final Stat[] stats = {Stat.MAX_HEALTH,null,null,Stat.MAX_STAMINA,Stat.ABILITY_POWER};
    static int cap(int i,int prestige){return 60;}
    record Train(String value) implements CustomPacketPayload {
        static final Type<Train> ID = new Type<>(ResourceLocation.parse("solrpg:train"));
        public Type<Train> type(){return ID;}
    }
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

    public static int race(ServerPlayer p){return ready(p)?score(p,"race").get():0;}
    static int tier(ServerPlayer p,int r){return r<1||r>9?1:Math.clamp(score(p,keys[lineageIdx(r)]).get(),1,3);}
    public static float manaRate(ServerPlayer p){
        int r=race(p);
        return r==3?-.15f:r==7?switch(tier(p,r)){case 1->.15f;case 2->.22f;default->.30f;}:0;
    }

    final Map<ServerPlayer, String> last = new WeakHashMap<>();
    static final Map<UUID, Integer> t3Cd = new HashMap<>();
    static final Map<UUID, Integer> t3BuffUntil = new HashMap<>();
    int step = 5;

    public Sol(IEventBus bus) {
        SolItems.register(bus);
        WorldRules.install();
        Routes.install();
        Conquest.install();
        TrainingGround.install();
        try {
            if (Files.readString(Path.of("config/sol-step.txt")).trim().equals("3")) step = 3;
        } catch (java.io.IOException ignored) {}

        bus.addListener((RegisterPayloadHandlersEvent e) -> {
            var reg = e.registrar("2");
            reg.playToServer(Train.ID, ByteBufCodecs.stringUtf8(96).map(Train::new,Train::value),(msg,ctx)->{
                if(ctx.player() instanceof ServerPlayer p) train(p,msg.value());
            });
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
                if (ev.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND){
                    speakers.put(p,ev.getTarget());
                    openNpcGui(p,npcTab,"");
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p) || !ready(p)) return;
            int tab=npcTabOf(ev.getTarget());
            if(tab>=0){
                ev.setCanceled(true);
                if(ev.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND){
                    speakers.put(p,ev.getTarget());openNpcGui(p,tab,"");
                }
            }
        });
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityMobGriefingEvent ev) -> {
            if (ev.getEntity() != null && protectedAt(ev.getEntity().level(), ev.getEntity().blockPosition())) ev.setCanGrief(false);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.FluidPlaceBlockEvent ev) -> {
            if (protectedAt(ev.getLevel(), ev.getPos())) ev.setCanceled(true);
        });
        Builds.install();
        Loadout.install();
        WeaponBalance.install();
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

        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent ev) -> {
            var d = ev.getDispatcher();
            d.register(net.minecraft.commands.Commands.literal("solreward")
                .requires(src -> src.hasPermission(2))
                .then(net.minecraft.commands.Commands.argument("id",com.mojang.brigadier.arguments.StringArgumentType.word())
                .then(net.minecraft.commands.Commands.argument("amount",com.mojang.brigadier.arguments.IntegerArgumentType.integer(1,100000))
                .executes(ctx -> {
                    var player=ctx.getSource().getPlayerOrException();
                    reward(player,"ftb_"+ctx.getArgument("id",String.class),ctx.getArgument("amount",Integer.class));
                    return 1;
                }))));
            d.register(
                net.minecraft.commands.Commands.literal("solxp")
                    .requires(src -> src.hasPermission(2))
                    .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                        .then(net.minecraft.commands.Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100000))
                            .executes(ctx -> {
                                int amt = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "amount");
                                int count = 0;
                                for (ServerPlayer target : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                    double gained = SkillSystem.award(target, amt);
                                    PowerService.syncSkill(target);
                                    target.displayClientMessage(Component.literal("§e✦ +" + Math.round(gained) + " RPG EXP"), true);
                                    count++;
                                }
                                return count;
                            })))
            );
            d.register(
                net.minecraft.commands.Commands.literal("sol")
                    .requires(src -> src.hasPermission(2))
                    .then(net.minecraft.commands.Commands.literal("race")
                        .then(net.minecraft.commands.Commands.literal("set")
                            .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                .then(net.minecraft.commands.Commands.argument("race", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, RACE_COUNT))
                                    .executes(ctx -> {
                                        int race = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "race");
                                        int count = 0;
                                        for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                            score(t, "race").set(race);
                                            int li = lineageIdx(race);
                                            int tier = Math.clamp(score(t, keys[li]).get(), 1, 3);
                                            score(t, keys[li]).set(tier);
                                            giveRelic(t, race, tier);
                                            int[] st = readState(t);
                                            apply(t, st);
                                            writeState(t, st, true);
                                            t.displayClientMessage(Component.literal("§6✦ Đã đổi tộc sang: §e" + names[race] + " (C" + tier + ")"), false);
                                            count++;
                                        }
                                        int c = count;
                                        ctx.getSource().sendSuccess(() -> Component.literal("Đã đổi tộc sang " + names[race] + " cho " + c + " người chơi."), true);
                                        return count;
                                    }))))
                        .then(net.minecraft.commands.Commands.literal("reset")
                            .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                .executes(ctx -> {
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        score(t, "race").set(0);
                                        removeOldRelics(t);
                                        last.remove(t);
                                        int[] st = readState(t);
                                        apply(t, st);
                                        writeState(t, st, true);
                                        t.displayClientMessage(Component.literal("§e✦ Đã đặt lại tộc — hãy chọn Khế Ước Cửu Tộc mới!"), false);
                                        count++;
                                    }
                                    int c = count;
                                    ctx.getSource().sendSuccess(() -> Component.literal("Đã reset tộc cho " + c + " người chơi."), true);
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("tier")
                        .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                            .then(net.minecraft.commands.Commands.argument("tier", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 3))
                                .executes(ctx -> {
                                    int tier = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "tier");
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        int r = score(t, "race").get();
                                        if (r < 1 || r > RACE_COUNT) {
                                            ctx.getSource().sendFailure(Component.literal(t.getScoreboardName() + " chưa chọn tộc."));
                                            continue;
                                        }
                                        score(t, keys[lineageIdx(r)]).set(tier);
                                        giveRelic(t, r, tier);
                                        if (tier >= 2) cmd(t, "advancement grant @s only sol:evolve_t2");
                                        if (tier >= 3) cmd(t, "advancement grant @s only sol:evolve_t3");
                                        int[] st = readState(t);
                                        apply(t, st);
                                        writeState(t, st, true);
                                        t.displayClientMessage(Component.literal("§6✦ Huyết thống đạt: §e" + tierTitles[r][tier - 1] + " (C" + tier + ")"), false);
                                        count++;
                                    }
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("xp")
                        .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                            .then(net.minecraft.commands.Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100000))
                                .executes(ctx -> {
                                    int amt = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "amount");
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        double gained = SkillSystem.award(t, amt);
                                        PowerService.syncSkill(t);
                                        t.displayClientMessage(Component.literal("§e✦ +" + Math.round(gained) + " RPG EXP"), true);
                                        count++;
                                    }
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("level")
                        .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                            .then(net.minecraft.commands.Commands.argument("level", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 60))
                                .executes(ctx -> {
                                    int lvl = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "level");
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        SkillSystem.setLevel(t, lvl, 0);
                                        score(t,"points").add(3*Math.max(0,lvl-Math.max(1,score(t,"rank").get())));
                                        score(t, "rank").set(lvl);
                                        PowerService.syncSkill(t);
                                        int[] st = readState(t);
                                        writeState(t, st, true);
                                        t.displayClientMessage(Component.literal("§e✦ Cấp RPG: §6" + lvl), true);
                                        count++;
                                    }
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("essence")
                        .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                            .then(net.minecraft.commands.Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 64))
                                .executes(ctx -> {
                                    int amt = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "amount");
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        ItemStack st = new ItemStack(SolItems.BLOODLINE_ESSENCE.get(), amt);
                                        if (!t.getInventory().add(st)) StoryMail.hold(t,st);
                                        count++;
                                    }
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("upgrade")
                        .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                            .then(net.minecraft.commands.Commands.argument("tier", com.mojang.brigadier.arguments.IntegerArgumentType.integer(2, 3))
                                .executes(ctx -> {
                                    int tier = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "tier");
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        int r = score(t, "race").get();
                                        Item up = SolItems.upgradeItem(r, tier);
                                        if (up == null) {
                                            ctx.getSource().sendFailure(Component.literal(t.getScoreboardName() + " chưa chọn tộc."));
                                            continue;
                                        }
                                        ItemStack st = new ItemStack(up, 1);
                                        if (!t.getInventory().add(st)) StoryMail.hold(t,st);
                                        count++;
                                    }
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("stage")
                        .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                            .then(net.minecraft.commands.Commands.argument("td", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 81))
                                .executes(ctx -> {
                                    int stage = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "td");
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        score(t, "td").set(stage);
                                        int[] st = readState(t);
                                        writeState(t, st, true);
                                        count++;
                                    }
                                    int c = count;
                                    ctx.getSource().sendSuccess(() -> Component.literal("Đã đặt tiến độ cốt truyện td=" + stage + " cho " + c + " người chơi."), true);
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("tp")
                        .then(net.minecraft.commands.Commands.literal("abbey")
                            .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                .executes(ctx -> {
                                    var abbeyKey = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, ResourceLocation.parse("sol:tuvien"));
                                    ServerLevel abbey = ctx.getSource().getServer().getLevel(abbeyKey);
                                    if (abbey == null) return 0;
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        t.teleportTo(abbey, 0.5, 121.5, 7.5, 180f, 0f);
                                        count++;
                                    }
                                    return count;
                                })))
                        .then(net.minecraft.commands.Commands.literal("village")
                            .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                .executes(ctx -> {
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        Routes.villageExit(t);
                                        count++;
                                    }
                                    return count;
                                })))
                        .then(net.minecraft.commands.Commands.literal("arena")
                            .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                .executes(ctx -> {
                                    var arena = TrainingGround.arenaPos();
                                    if (arena == null) {
                                        ctx.getSource().sendFailure(Component.literal("Chưa có Võ Đài Kael — hãy xuống Làng Hạ giới trước."));
                                        return 0;
                                    }
                                    ServerLevel ow = ctx.getSource().getServer().overworld();
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        t.teleportTo(ow, arena.getX() + 0.5, arena.getY() + 2.0, arena.getZ() + 11.5, 180f, 0f);
                                        TrainingGround.ensureKaelAtArena(t, ow, arena);
                                        count++;
                                    }
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("arena")
                        .then(net.minecraft.commands.Commands.literal("rebuild")
                            .executes(ctx -> {
                                var arena = TrainingGround.arenaPos();
                                if (arena == null) {
                                    ctx.getSource().sendFailure(Component.literal("Chưa có Võ Đài Kael trong thế giới này."));
                                    return 0;
                                }
                                ServerLevel ow = ctx.getSource().getServer().overworld();
                                TrainingGround.buildDarkFantasyArena(ow, arena);
                                WorldRules.score("#tr_kael_built").set(2);
                                for (var e : ow.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(LivingEntity.class), new AABB(arena).inflate(36.0), ent -> ent.getTags().contains("kael"))) {
                                    e.discard();
                                }
                                if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                    TrainingGround.ensureKaelAtArena(sp, ow, arena);
                                }
                                ctx.getSource().sendSuccess(() -> Component.literal("Đã dựng lại Võ Đài Tro Tàn • Kael tại " + arena.toShortString()), true);
                                return 1;
                            })))
                    .then(net.minecraft.commands.Commands.literal("status")
                        .then(net.minecraft.commands.Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.player())
                            .executes(ctx -> {
                                ServerPlayer t = net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx, "target");
                                int r = score(t, "race").get();
                                int tier = (r >= 1 && r <= RACE_COUNT) ? Math.clamp(score(t, keys[lineageIdx(r)]).get(), 1, 3) : 0;
                                int lvl = SkillSystem.data(t).level();
                                int td = score(t, "td").get();
                                int ess = score(t, "essence").get() + countItem(t, SolItems.BLOODLINE_ESSENCE.get());
                                var arena = TrainingGround.arenaPos();
                                String diff = WorldRules.names[WorldRules.mode];
                                String msg = String.format("§6[%s] §eTộc: %s (C%d) §7| §aCấp RPG: %d §7| §bTD: %d §7| §dTinh chất: %d §7| §cĐộ khó: %s §7| Võ đài: %s",
                                    t.getScoreboardName(), names[Math.clamp(r, 0, RACE_COUNT)], tier, lvl, td, ess, diff, arena != null ? arena.toShortString() : "Chưa dựng");
                                ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                return 1;
                            })))
            );
        });

        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p) {
                Balance.states.remove(p);
                t3Cd.remove(p.getUUID());
                t3BuffUntil.remove(p.getUUID());
            }
        });

        yesman.epicfight.api.event.EpicFightEventHooks.Entity.ON_DODGE.registerEvent(ev -> {
            reward(ev.getEntityPatch(), false);
            if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p && ready(p)) {
                int r = score(p, "race").get();
                if (r == 2 && Math.clamp(score(p, keys[lineageIdx(r)]).get(), 1, 3) == 3) {
                    int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                    if (p.tickCount - lastCd >= 200) {
                        t3Cd.put(p.getUUID(), p.tickCount);
                        t3BuffUntil.put(p.getUUID(), p.tickCount + 80);

                        p.displayClientMessage(Component.literal("§b✦ Thuận Phong kích hoạt!"), true);
                    }
                }
            }
        });
        yesman.epicfight.api.event.EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME.registerContextAwareEvent((ev, c) -> {
            if (ev.isParried()) {
                reward(ev.getEntityPatch(), true);
                if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p && ready(p)) {
                    int r = score(p, "race").get();
                    if (r == 3 && Math.clamp(score(p, keys[lineageIdx(r)]).get(), 1, 3) == 3) {
                        int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                        if (p.tickCount - lastCd >= 240) {
                            t3Cd.put(p.getUUID(), p.tickCount);
                            t3BuffUntil.put(p.getUUID(), p.tickCount + 80);
                            p.heal(2.0f);
                            p.displayClientMessage(Component.literal("§e✦ Bền Bỉ Phường Đúc kích hoạt!"), true);
                        }
                    }
                }
            }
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
                if(ev.getEntity() instanceof net.minecraft.world.entity.Mob mob){
                    int chapter=Threat.chapter(mob);
                    if(chapter>=0 && mob.getTags().contains("keeper"+chapter)
                        && score(p,"td").get()>=(chapter==8?81:10*(chapter+1)))
                        Conquest.persistent(mob).putBoolean("solReplay_"+p.getUUID(),true);
                }
                float dmg = ev.getNewDamage();
                boolean melee = ev.getSource().getDirectEntity() == p;
                boolean buffActive = t == 3 && t3BuffUntil.getOrDefault(p.getUUID(), -1) > p.tickCount;

                if (melee && score(p, "counter").get() > 0) {
                    dmg += 2 * score(p, "mend").get();
                    score(p, "counter").set(0);
                }
                boolean physical=Balance.physical(ev.getSource());
                if(physical && melee){
                    if(r==2 && buffActive){dmg*=1.15f;t3BuffUntil.remove(p.getUUID());}
                    if(r==3 && buffActive && ev.getEntity().getArmorValue()>=6){dmg+=2;t3BuffUntil.remove(p.getUUID());}
                    if(r==7)dmg*=.90f;
                }
                ev.setNewDamage(dmg);
            }
            if(ev.getEntity() instanceof ServerPlayer p && ready(p))Balance.defend(p,ev);
        });
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post ev)->Balance.after(ev));
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,(LivingDeathEvent ev)->{if(!ev.isCanceled())Balance.kill(ev);});
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent ev) -> {
            int source=switch(ev.getSpawnType()){
                case SPAWNER,TRIAL_SPAWNER -> 1;
                case SPAWN_EGG,MOB_SUMMONED,COMMAND,DISPENSER -> -1;
                default -> 0;
            };
            if(source!=0)Conquest.persistent(ev.getEntity()).putInt("solXpSource",source);
        });
        NeoForge.EVENT_BUS.addListener((AdvancementEvent.AdvancementEarnEvent ev) -> {
            var id=ev.getAdvancement().id();
            if(ev.getEntity() instanceof ServerPlayer p && ready(p) && id.getNamespace().equals("sol")){
                int amount=CampaignXp.story(id.getPath());
                if(amount>0) reward(p,id.getPath(),amount);
            }
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,
            (LivingDeathEvent ev) -> {
                if(!ev.isCanceled() && ev.getSource().getEntity() instanceof ServerPlayer p
                    && ev.getEntity() instanceof net.minecraft.world.entity.Mob mob && Threat.active(p))
                    killXp(p,mob);
            });

        if (FMLEnvironment.dist == Dist.CLIENT) Panel.install(bus);
    }

    static void reward(ServerPlayer p,String key,double amount){
        if(amount<=0)return;
        if(key!=null){
            var data=Conquest.persistent(p);
            String persisted="PlayerPersisted";
            var ledger=data.getCompound(persisted);
            if(ledger.getBoolean("sol_xp_"+key))return;
            ledger.putBoolean("sol_xp_"+key,true);
            data.put(persisted,ledger);
        }
        int tier=score(p,"race").get()==1 ? Math.clamp(score(p,"lineage1").get(),1,3) : 0;
        double gained=SkillSystem.award(p,amount*CampaignXp.human(tier));
        PowerService.syncSkill(p);
        if(key!=null)p.displayClientMessage(Component.literal("§e✦ +"+Math.round(gained)+" RPG EXP"),true);
    }

    static void killXp(ServerPlayer p,net.minecraft.world.entity.Mob m){
        var tags=m.getTags();
        if(tags.contains("sol_trainer")||m instanceof net.minecraft.world.entity.OwnableEntity own && own.getOwnerUUID()!=null)return;
        int boss=Threat.chapter(m);
        if(boss>=0){
            if(Conquest.persistent(m).getBoolean("solReplay_"+p.getUUID()))
                reward(p,null,CampaignXp.BOSS[boss]*.15);
            return;
        }
        if(Conquest.index(m)>=0 || tags.contains("sol_keeper") || !(m instanceof net.minecraft.world.entity.monster.Enemy))return;
        int source=Conquest.persistent(m).getInt("solXpSource");
        if(source<0)return;
        String dim=m.level().dimension().location().toString();
        int zone=Conquest.realms.indexOf(dim);
        if(dim.equals("sol:nhat"))zone=8;
        else if(zone==7){
            int td=score(p,"td").get();
            zone=td<2?-1:Math.min(td/10,7);
        }
        else if(zone<0&&!dim.equals("minecraft:the_nether"))return;
        int grade=m.getMaxHealth()>=100?3:m.getMaxHealth()>=50||tags.contains("sol_raider")?2:
            m.getMaxHealth()>=30||tags.contains("sol_force")?1:0;
        int level=zone<0?1:Threat.floor[zone];
        boolean spawner=source==1;
        reward(p,null,CampaignXp.mob(zone,grade,SkillSystem.data(p).level()-level,spawner));
    }

    static boolean protectedAt(net.minecraft.world.level.LevelAccessor a, net.minecraft.core.BlockPos pos) {
        if (!(a instanceof net.minecraft.world.level.Level l)) return false;
        int x = pos.getX(), z = pos.getZ();
        if (l.dimension().location().toString().startsWith("sol:arc")) return true;
        if (l.dimension().location().getNamespace().equals("sol")) return Math.abs(x) <= 98 && z >= -180 && z <= 120;
        if (!l.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) return false;
        if (Math.abs(x) <= 66 && Math.abs(z) <= 71 || Math.abs(x - 1600) <= 98 && z >= -180 && z <= 116) return true;
        var ka = TrainingGround.arenaPos();
        if (ka != null && Math.abs(x - ka.getX()) <= 18 && Math.abs(z - ka.getZ()) <= 18) return true;
        for (int i=0;i<RUINS.length;i++)
            if(Math.abs(x-RUINS[i][0])<=Sites.protection(i) && Math.abs(z-RUINS[i][1])<=Sites.protection(i))return true;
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
        if (tags.contains("guide_actor")) return 0;
        if (tags.contains("kael")) return 2;
        if (tags.contains("ghost")) return 5;
        return -1;
    }

    static final Map<ServerPlayer,net.minecraft.world.entity.Entity> speakers=new WeakHashMap<>();
    static void openNpcGui(ServerPlayer p,int tab,String msg){
        ensureObjectives(p);
        int flags=0;
        for(int i=0;i<8;i++){
            var a=p.server.getAdvancements().get(SIDE_ADVS[i]);
            if(a!=null&&p.getAdvancements().getOrStartProgress(a).isDone())flags|=1<<i;
        }
        for(int i=0;i<4;i++)if(p.getTags().contains("echo99_"+i))flags|=256<<i;
        PacketDistributor.sendToPlayer(p,new Sync("@npc|"+tab+"|"+score(p,"td").get()+"|"+score(p,"race").get()+"|"+flags+"|"+msg));
    }
    static void handleAction(ServerPlayer p,int id){
        if(!p.isAlive())return;
        if(id>=101&&id<=104){WorldRules.choose(p.createCommandSourceStack(),id-100);return;}
        if(!ready(p))return;
        if(id>=200){
            if(score(p,"choice").get()==0)score(p,"choice").set(id-200);
            return;
        }
        var actor=speakers.get(p);
        if(actor==null||!actor.isAlive()||actor.level()!=p.level()||actor.distanceToSqr(p)>49)return;
        int tab=npcTabOf(actor),td=score(p,"td").get();
        String dim=p.level().dimension().location().toString();
        if(score(p,"race").get()==0)return;
        if(id==2&&tab==2&&td>=1&&dim.equals("minecraft:overworld")){TrainingGround.start(p,actor);return;}
        if(!dim.equals("sol:tuvien"))return;
        if(id==1&&tab==0&&td==0){cmd(p,"function sol:vow");Routes.villageExit(p);}
        else if(id==6&&tab==0&&td==1){Routes.warpToOverworldKael(p);return;}
        else if(id==3&&tab==0&&td>=10&&td<=70&&td%10==0)cmd(p,"function sol:next"+(td/10-1));
        else if(id==4&&tab==0&&td==80&&score(p,"transit").get()==0){cmd(p,"function sol:depart8");return;}
        else return;
        openNpcGui(p,tab,"Đã ghi nhận");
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
        if(p.tickCount%40==0 || dirty || !last.containsKey(p)){
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new Sync("@form|"+p.getUUID()+"|"+v[1]+"|"+(v[1]>0?v[lineageIdx(v[1])]:1)));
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

    static void modScale(ServerPlayer p, double multDelta) {
        var a = p.getAttribute(Attributes.SCALE);
        if (a == null) return;
        var legacyId = ResourceLocation.parse("solrpg:build");
        if (a.getModifier(legacyId) != null) a.removeModifier(legacyId);
        var id = ResourceLocation.parse("solrpg:race_scale");
        var old = a.getModifier(id);
        if (old != null && old.amount() == multDelta) return;
        if (old != null) a.removeModifier(id);
        if (multDelta != 0) a.addTransientModifier(new AttributeModifier(id, multDelta, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        p.refreshDimensions();
    }

    static void apply(ServerPlayer p, int[] v) {
        int r = v[1];
        int t = (r >= 1 && r <= RACE_COUNT) ? Math.clamp(v[lineageIdx(r)], 1, 3) : 1;
        boolean dragonFury = (r == 9 && t == 3 && t3BuffUntil.getOrDefault(p.getUUID(), -1) > p.tickCount);

        var stamina=yesman.epicfight.registry.entries.EpicFightAttributes.MAX_STAMINA;
        var regen=yesman.epicfight.registry.entries.EpicFightAttributes.STAMINA_REGEN;
        mod(p,stamina,25-stamina.value().getDefaultValue()+.5*v[9]+(r==1?2*t:0));
        mod(p,regen,regen.value().getDefaultValue()*(.15+.005*v[9]));
        double hp=.75*v[7],dmg=0,aspd=0,arm=0,tough=0,spd=0,kb=0,reach=0,scale=0;
        double grav=0,safeFall=0,fallMult=0,stepH=0,mineEff=0,waterSpd=0,subMine=0;
        switch(r){
            case 1 -> hp+=2*t;
            case 2 -> {
                hp+=t-5;spd=t==1?.008:t==2?.014:.018;kb=-.15;
                fallMult=t==1?-.25:t==2?-.50:-.65;
                if(!p.onGround()&&!p.isInWater()&&!p.isFallFlying()&&p.isShiftKeyDown()&&p.getDeltaMovement().y<0&&p.fallDistance<6){
                    double glide=p.getArmorValue()>=15?.065:.10;
                    var look=p.getLookAngle();
                    p.push(look.x*glide,.08,look.z*glide);p.hurtMarked=true;
                }
            }
            case 3 -> {scale=-.15;reach=-.4;arm=t;dmg+=.4+1.2*t;}
            case 4 -> {arm=t+1;p.setTicksFrozen(0);}
            case 5 -> {hp+=3*t;arm=2*t;kb=t==1?.25:t==2?.4:.6;spd=(t-9)*.001;aspd=-.32;scale=.06*t;}
            case 6 -> {
                hp+=1+t;
                if(!p.isInWater())spd=t==1?-.005:t==2?-.003:0;
                else p.setAirSupply(p.getMaxAirSupply());
                subMine=Attributes.SUBMERGED_MINING_SPEED.value().getDefaultValue()*.25*t;
            }
            case 7 -> hp-=4;
            case 8 -> {
                hp-=6;
                if(p.level().isDay()&&!p.level().isRainingAt(p.blockPosition())&&p.level().canSeeSky(p.blockPosition()))arm=-2;
            }
            case 9 -> {
                scale=t==1?.03:t==2?.07:.12;hp+=2*t;
                String id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).getPath();
                if(id.contains("greatsword")||id.contains("claymore"))dmg+=2*t;
                if(dragonFury)aspd=.6;
            }
        }
        mod(p,net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED,r==6?.1+.30*t:0);
        mod(p, Attributes.MAX_HEALTH, hp);
        mod(p, Attributes.ATTACK_DAMAGE, dmg);
        mod(p, Attributes.ATTACK_SPEED, aspd);
        mod(p, Attributes.ARMOR, arm);
        mod(p, Attributes.ARMOR_TOUGHNESS, tough);
        mod(p, Attributes.MOVEMENT_SPEED, spd);
        mod(p, Attributes.KNOCKBACK_RESISTANCE, kb);
        mod(p, Attributes.BLOCK_INTERACTION_RANGE, 0);
        mod(p, Attributes.ENTITY_INTERACTION_RANGE, reach);
        modScale(p, scale);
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
        if (!p.getInventory().add(stack)) StoryMail.hold(p,stack);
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

    static void syncSkills(ServerPlayer p,int[] v){
        var d=SkillSystem.data(p);
        boolean changed=false;
        int elf=v[1]==7?4+3*(v[lineageIdx(7)]-1):0;
        int[] values={0,0,0,v[18],3*v[36]+4*elf};
        for(int i=0;i<slots.length;i++)if(stats[i]!=null&&d.points(stats[i])!=values[i]){
            d.setPoints(stats[i],values[i]);changed=true;
        }
        if(d.points(Stat.STAMINA_REGEN)!=v[18]){
            d.setPoints(Stat.STAMINA_REGEN,v[18]);changed=true;
        }
        if(changed){
            SkillSystem.applyAttributes(p);
            PowerService.syncSkill(p);
            PowerService.sync(p);
        }
    }
    final Map<ServerPlayer,Integer> teamView=new WeakHashMap<>();
    void team(ServerPlayer p){
        var api=dev.ftb.mods.ftbteams.api.FTBTeamsAPI.api();
        if(!api.isManagerLoaded())return;
        api.getManager().getTeamForPlayer(p).ifPresent(team->{
            StringBuilder out=new StringBuilder("@team|").append(team.getShortName().replace("|"," "));
            for(UUID id:team.getMembers()){
                var member=p.server.getPlayerList().getPlayer(id);
                String name=member==null?p.server.getProfileCache().get(id).map(com.mojang.authlib.GameProfile::getName).orElse(id.toString().substring(0,8)):member.getGameProfile().getName();
                out.append("|").append(id).append(",").append(name);
                if(member!=null)out.append(",").append(score(member,"rank").get()).append(",").append(score(member,"race").get()).append(",").append((int)member.getHealth()).append(",").append((int)member.getMaxHealth());
            }
            PacketDistributor.sendToPlayer(p,new Sync(out.toString()));
        });
    }
    void train(ServerPlayer p,String raw){
        if(raw.equals("journal")&&ready(p)){Ritual.book(p);return;}
        if(raw.equals("team")){
            if(teamView.getOrDefault(p,0)<=p.tickCount+60){teamView.put(p,p.tickCount+100);team(p);}
            return;
        }
        if(!ready(p)||!p.isAlive())return;
        int[] v=readState(p);
        if(v[1]==0||v[37]!=4)return;
        String[] parts=raw.split(",",-1);
        if(parts.length!=slots.length+1)return;
        try{
            if(Integer.parseInt(parts[0])!=v[12])return;
            boolean reset=parts[1].equals("reset");
            int spent=0;
            for(int i=0;i<slots.length;i++){
                int n=reset?-v[slots[i]]:Integer.parseInt(parts[i+1]);
                if(!reset&&(n<0||n>cap(i,v[38])-v[slots[i]]||n>v[5]-spent))return;
                spent+=n;v[slots[i]]+=n;
            }
            if(spent==0)return;
            if(reset&&v[20]>0)return;
            if(reset&&v[0]>=2&&v[19]==0)v[19]=1;
            else if(reset){
                var item=p.getInventory().items.stream().filter(stack->stack.is(net.minecraft.world.item.Items.AMETHYST_SHARD)&&!stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)).findFirst();
                if(item.isEmpty()){p.displayClientMessage(Component.literal("Cần 1 mảnh thạch anh tím."),true);return;}
                item.get().shrink(1);
            }
            v[5]-=spent;v[12]++;
            syncSkills(p,v);apply(p,v);writeState(p,v,true);
        }catch(NumberFormatException ignored){}
    }

    void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getScoreboard().getObjective("choice") == null || !ready(p)) return;
        var action = score(p, "choice");
        int a = action.get();
        if(p.tickCount%20==0 && teamView.getOrDefault(p,0)>p.tickCount) team(p);
        Balance.observe(p);
        if (a == 0 && p.tickCount % 5 != 0) return;
        action.set(0);

        int[] v = readState(p);
        if (p.getScoreboard().getOrCreatePlayerScore(ScoreHolder.forNameOnly("#ready"), p.getScoreboard().getObjective("td")).get() != 1) return;

        var lock = score(p, "delay");
        boolean dirty = false;
        if (lock.get() > 0 && p.tickCount % 5 == 0) lock.set(lock.get() - 1);

        if (p.tickCount % 5 == 0) {
            for (int i : CD_IDXS) if (v[i] > 0) v[i]--;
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
                    v[19] = 0;
                    giveRelic(p, v[1], 1);
                    p.displayClientMessage(Component.literal("§6✦ Đã chốt Khế Ước: §e" + names[v[1]] + " §7• Đặc tính tộc tự áp dụng"), false);
                }
            } else if (v[20] == 0) {
                if (k == 41) {
                    int li = lineageIdx(v[1]);
                    int curTier = Math.clamp(v[li], 1, 3);
                    if (curTier < 3) {
                        int nextTier = curTier + 1;
                        boolean stageOk = curTier == 1 ? (v[0] >= 30 && v[4] >= 15) : (v[0] >= 60 && v[4] >= 28);
                        if (stageOk) {
                            Item upg = SolItems.upgradeItem(v[1], nextTier);
                            if (upg != null && countItem(p, upg) >= 1) {
                                consumeItem(p, upg, 1);
                                v[li] = nextTier;
                                performEvolution(p, v[1], nextTier, false);
                                dirty = true;
                            } else {
                                String upgName = upg != null ? upg.getDescription().getString() : "Vật phẩm nâng cấp";
                                p.displayClientMessage(Component.literal("§cCần chế tạo " + upgName + " (xem công thức trong JEI) để tiến hóa!"), true);
                            }
                        } else {
                            p.displayClientMessage(Component.literal(curTier == 1 ? "§cCần vượt Hồi I (Sao Hỏa) VÀ đạt Cấp 15." : "§cCần vượt Hồi II (Sao Thiên Vương) VÀ đạt Cấp 28."), true);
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
            var skills=SkillSystem.data(p);
            if(v[37]<2){
                // Keep the larger earned budget. Both old systems rewarded the same progression.
                int refund=v[5]+v[7]+v[8]+v[9]+v[18]+v[35]+v[36];
                if(v[37]==1)refund+=(SUBDIVISIONS-1)*(v[7]+v[18]+v[35]+v[36]);
                v[5]=Math.max(Math.max(refund,3*(v[4]-1)),SUBDIVISIONS*skills.totalSpent()+SkillSystem.availablePoints(skills));
                int higher=Math.max(v[4],skills.level());
                v[6]+=higher/step-v[4]/step;
                v[4]=higher;
                v[5]=Math.max(v[5],3*(v[4]-1));
                for(int idx:slots)v[idx]=0;
                v[19]=v[35]=0; v[37]=2; v[12]++; dirty=true;
            }
            if(v[37]==2){
                // v2 used shell for armor and hubRegen as a separate purchase.
                for(int idx:slots){v[5]+=v[idx];v[idx]=0;}
                v[5]+=v[35];v[35]=0;v[37]=3;v[12]++;dirty=true;
            }
            if(v[37]==3){
                for(int idx:slots){v[5]+=v[idx];v[idx]=0;}
                v[37]=4;v[12]++;dirty=true;
            }
            int target=skills.level();
            while (v[4] < target) {
                v[5] += 3;
                if (++v[4] % step == 0) v[6]++;
                dirty = true;
            }
            if(skills.level()<v[4])SkillSystem.setLevel(p,v[4],skills.xp());
            if(v[38]!=skills.prestige()){v[38]=skills.prestige();v[12]++;dirty=true;}
            v[39]=Math.round(StaminaSystem.regenPerSecond(p)*100);
            syncSkills(p,v);
            apply(p, v);
            spawnTierParticles(p, v[1], v[li]);
            var pdata = PowerService.data(p);
            if (pdata.awakened() && !p.getTags().contains("sol_awaken_seen")) {
                p.addTag("sol_awaken_seen");
                var pw = com.awakenedmod.awakened.core.power.PowerRegistry.get(pdata.powerId());
                String pName = pw != null ? pw.displayName().getString() : pdata.powerId();
                p.server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§6§l✦ " + p.getScoreboardName() + " đã thức tỉnh! §e(" + pName + ")"), false
                );
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
                p.displayClientMessage(Component.literal("§6§l[HƯỚNG DẪN THỨC TỈNH]"), false);
                p.displayClientMessage(Component.literal("§e• [C]§f: Kích hoạt / tung kỹ năng Năng Lực Thức Tỉnh"), false);
                p.displayClientMessage(Component.literal("§e• [K] → Năng Lực§f: Xem kỹ năng, tăng Tinh Thông & chọn chiêu"), false);
                p.displayClientMessage(Component.literal("§e• Lưu ý§f: Dùng chiêu tốn §bMana§f (nâng Giới hạn & Hồi Mana trong [K] → Rèn luyện)"), false);
            }
        }
        writeState(p, v, dirty);
    }
}

// Pure reward arithmetic shared with the campaign regression test.
final class CampaignXp {
    static final int[] BOSS={250,562,875,1462,1912,2362,2812,3850,1837};
    static final int[] GUARD={150,338,525,878,1148,1418,1688,2310};
    static final int[] MAIN={550,987,1363,2342,2745,3285,3825,5658};
    static final int[][] MOB={{3,6,15,40},{5,10,25,60},{8,16,40,100},{12,24,60,150},
        {18,36,90,225},{24,48,120,300},{30,60,150,375},{36,72,180,450},{45,90,225,560},{55,110,275,690}};
    static double human(int tier){return switch(tier){case 1->1.05;case 2->1.08;case 3->1.10;default->1;};}
    static double mob(int zone,int grade,int delta,boolean spawner){
        double factor=delta<=-6?1.25:delta<=-3?1.1:delta<=2?1:delta<=5?.8:delta<=10?.5:delta<=15?.25:.1;
        return MOB[zone+1][grade]*factor*(spawner?.3:1);
    }
    static int story(String id){
        if(id.equals("enter_sun"))return 192;
        if(!id.matches("q[1-9][0-9]?"))return 0;
        int n=Integer.parseInt(id.substring(1));
        if(n==81)return BOSS[8];
        if(n>80)return 0;
        int i=n/10,k=n%10;
        if(k==0)return BOSS[i-1];
        if(k==4)return GUARD[i];
        if(k==1&&i>0)return 0;
        // q1..9 then q12..19 etc., excluding the guardian. Last step takes rounding residue.
        int count=i==0?8:7;
        return MAIN[i]/count+(k==9?MAIN[i]%count:0);
    }
}
