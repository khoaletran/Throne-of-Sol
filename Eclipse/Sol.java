package sol;
import sol.magic.SolPlayerMagic;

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
    static int cap(int i,int prestige){if(i==2)return 30+prestige;
        return 40+prestige;}
    public record Train(String value) implements CustomPacketPayload {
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

    public static void playEpicCast(ServerPlayer p, String powerId, String slug, String castMode) {
        if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) {
            try { EpicFightCompat.playCastAnimation(p, powerId, slug, castMode); } catch (Throwable ignored) {}
        }
    }

    public static void playWeaponAnim(ServerPlayer p, String animKey) {
        if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) {
            try { EpicFightCompat.playWeaponAnimation(p, animKey); } catch (Throwable ignored) {}
        }
    }

    public static int bonusMana(ServerPlayer p){
        if(p.getScoreboard().getObjective("race")==null)return 0;
        int r=score(p,"race").get();
        if(r<1||r>9||p.getScoreboard().getObjective(keys[lineageIdx(r)])==null)return 0;
        return raceMana(r,Math.clamp(score(p,keys[lineageIdx(r)]).get(),1,3));
    }
    static int raceMana(int r,int t){
        int bonus = switch (r) {
            case 1 -> t == 2 ? 8 : t == 3 ? 12 : 0;
            case 4 -> t == 2 ? 10 : t == 3 ? 18 : 0;
            case 7 -> t == 1 ? 18 : t == 2 ? 35 : 55;
            default -> 0;
        };
        return bonus;
    }

    final Map<ServerPlayer, String> last = new WeakHashMap<>();
    static final Map<UUID, Integer> t3Cd = new HashMap<>();
    static final Map<UUID, Integer> t3BuffUntil = new HashMap<>();
    static final Set<UUID> exhausted = java.util.concurrent.ConcurrentHashMap.newKeySet();
    static final Map<UUID, double[]> lastPos = new java.util.concurrent.ConcurrentHashMap<>();
    int step = 5;

    public Sol(IEventBus bus) {
        SolItems.register(bus);
        BossGear.install();
        PlanetaryKatanas.install();
        RealmProgression.install();
        BossRevive.install();
        SolBossEntity.register(bus);
        Finds.register(bus);
        WorldRules.install();
        Campaign116.install();
        AnimalRetaliation.install();
        SolParty.install();
        PartyQuestSync.install();
        BossSpecialEffects.install();
        BossMinions.install();
        if (net.neoforged.fml.ModList.get().isLoaded("waystones") && net.neoforged.fml.ModList.get().isLoaded("balm")) {
            Routes.install();
        }
        Conquest.install();
        if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) {
            TrainingGround.install();
        }
        sol.magic.SolMagicBootstrap.init(bus);
        try {
            if (Files.readString(Path.of("config/sol-step.txt")).trim().equals("3")) step = 3;
        } catch (java.io.IOException ignored) {}

        bus.addListener((RegisterPayloadHandlersEvent e) -> {
            var reg = e.registrar("2");
            reg.playToServer(Train.ID, ByteBufCodecs.stringUtf8(96).map(Train::new,Train::value),(msg,ctx)->{
                if(ctx.player() instanceof ServerPlayer p){
                    if(msg.value().startsWith("revive:")) BossRevive.input(p,msg.value().substring(7));
                    else if(msg.value().startsWith("gear:")) BossGear.handleCommand(p,msg.value().substring(5));
                    else if(msg.value().startsWith("case_claim:")) PlanetaryKatanas.claimCase(p,msg.value().substring(11));
                    else if(msg.value().equals("katana:skill")) PlanetaryKatanas.handleKeySkill(p);
                    else if(!BossRevive.busy(p)) train(p,msg.value());
                }
            });
            reg.playToClient(Sync.ID, ByteBufCodecs.STRING_UTF8.map(Sync::new, Sync::data), (msg, ctx) -> Panel.accept(msg.data()));
            reg.playToServer(Action.ID, ByteBufCodecs.VAR_INT.map(Action::new, Action::id), (msg, ctx) -> {
                if (ctx.player() instanceof ServerPlayer sp && !BossRevive.busy(sp)) handleAction(sp, msg.id());
            });
            sol.magic.SolMagicNet.register(e.registrar("4"));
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
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent ev) -> {
            ensureStandaloneScoreboard(ev.getServer().getScoreboard());
            XaeroCompat.register(ev.getServer());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityMobGriefingEvent ev) -> {
            if (ev.getEntity() != null && protectedAt(ev.getEntity().level(), ev.getEntity().blockPosition())) ev.setCanGrief(false);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.FluidPlaceBlockEvent ev) -> {
            if (protectedAt(ev.getLevel(), ev.getPos())) ev.setCanceled(true);
        });
        Builds.install();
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
            sol.magic.SolMagicBootstrap.registerCommands(d);
            SolParty.registerCommands(d);
            d.register(
                net.minecraft.commands.Commands.literal("solxp")
                    .requires(src -> src.hasPermission(2))
                    .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                        .then(net.minecraft.commands.Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100000))
                            .executes(ctx -> {
                                int amt = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "amount");
                                int count = 0;
                                for (ServerPlayer target : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                    double gained = SolPlayerMagic.awardXp(target, amt);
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
                                            int[] st = readState(t);
                                            apply(t, st);
                                            writeState(t, st, true);
                                            t.displayClientMessage(Component.translatable("solrpg.chat.race_set", Component.translatable("solrpg.race." + race + ".name"), tier), true);
                                            count++;
                                        }
                                        int c = count;
                                        ctx.getSource().sendSuccess(() -> Component.translatable("solrpg.chat.race_set_admin", Component.translatable("solrpg.race." + race + ".name"), c), true);
                                        return count;
                                    }))))
                        .then(net.minecraft.commands.Commands.literal("reset")
                            .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                .executes(ctx -> {
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        score(t, "race").set(0);
                                        last.remove(t);
                                        int[] st = readState(t);
                                        apply(t, st);
                                        writeState(t, st, true);
                                        t.displayClientMessage(Component.translatable("solrpg.chat.race_reset"), true);
                                        count++;
                                    }
                                    int c = count;
                                    ctx.getSource().sendSuccess(() -> Component.translatable("solrpg.chat.race_reset_admin", c), true);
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
                                            ctx.getSource().sendFailure(Component.translatable("solrpg.chat.no_race", t.getScoreboardName()));
                                            continue;
                                        }
                                        score(t, keys[lineageIdx(r)]).set(tier);
                                        if (tier >= 2) cmd(t, "advancement grant @s only sol:evolve_t2");
                                        if (tier >= 3) cmd(t, "advancement grant @s only sol:evolve_t3");
                                        int[] st = readState(t);
                                        apply(t, st);
                                        writeState(t, st, true);
                                        t.displayClientMessage(Component.translatable("solrpg.chat.bloodline_tier", Component.translatable("solrpg.race." + r + ".t" + tier + ".title"), tier), true);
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
                                        double gained = SolPlayerMagic.awardXp(t, amt);
                                        t.displayClientMessage(Component.literal("§e✦ +" + Math.round(gained) + " RPG EXP"), true);
                                        count++;
                                    }
                                    return count;
                                }))))
                    .then(net.minecraft.commands.Commands.literal("level")
                        .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                            .then(net.minecraft.commands.Commands.argument("level", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 50))
                                .executes(ctx -> {
                                    int lvl = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "level");
                                    int count = 0;
                                    for (ServerPlayer t : net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")) {
                                        int oldLvl = score(t, "rank").get();
                                        SolPlayerMagic.setLevel(t, lvl);
                                        if (lvl < oldLvl) {
                                            score(t, "rank").set(lvl);
                                            int spent = score(t, "vit").get() + score(t, "power").get() + score(t, "shell").get() + score(t, "mind").get() + score(t, "hubMagic").get();
                                            score(t, "points").set(Math.max(0, 3 * (lvl - 1) - spent));
                                        }
                                        int[] st = readState(t);
                                        writeState(t, st, true);
                                        t.displayClientMessage(Component.translatable("solrpg.chat.rpg_level", lvl), true);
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
                                            ctx.getSource().sendFailure(Component.translatable("solrpg.chat.no_race", t.getScoreboardName()));
                                            continue;
                                        }
                                        ItemStack st = new ItemStack(up, 1);
                                        if (!t.getInventory().add(st)) t.drop(st, false);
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
                                    ctx.getSource().sendSuccess(() -> Component.translatable("solrpg.chat.td_set", stage, c), true);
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
                                        if (WaystonesCompat.loaded()) Routes.villageExit(t);
                                        count++;
                                    }
                                    return count;
                                })))
                        .then(net.minecraft.commands.Commands.literal("arena")
                            .then(net.minecraft.commands.Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                .executes(ctx -> {
                                    var arena = Sol.trainingArena();
                                    if (arena == null) {
                                        ctx.getSource().sendFailure(Component.translatable("solrpg.chat.no_kael_village"));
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
                                var arena = Sol.trainingArena();
                                if (arena == null) {
                                    ctx.getSource().sendFailure(Component.translatable("solrpg.chat.no_kael_world"));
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
                                ctx.getSource().sendSuccess(() -> Component.translatable("solrpg.chat.kael_rebuilt", arena.toShortString()), true);
                                return 1;
                            })))
                    .then(net.minecraft.commands.Commands.literal("status")
                        .then(net.minecraft.commands.Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.player())
                            .executes(ctx -> {
                                ServerPlayer t = net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx, "target");
                                int r = score(t, "race").get();
                                int tier = (r >= 1 && r <= RACE_COUNT) ? Math.clamp(score(t, keys[lineageIdx(r)]).get(), 1, 3) : 0;
                                int lvl = SolPlayerMagic.getLevel(t);
                                int td = score(t, "td").get();
                                var arena = Sol.trainingArena();
                                String diff = WorldRules.names[WorldRules.mode];
                                String msg = String.format("§6[%s] §eTộc: %s (C%d) §7| §aCấp RPG: %d §7| §bTD: %d §7| §cĐộ khó: %s §7| Võ đài: %s",
                                    t.getScoreboardName(), names[Math.clamp(r, 0, RACE_COUNT)], tier, lvl, td, diff, arena != null ? arena.toShortString() : "Chưa dựng");
                                ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                return 1;
                            })))
            );
        });

        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p) {
                t3Cd.remove(p.getUUID());
                t3BuffUntil.remove(p.getUUID());
                frostReflectCd.remove(p.getUUID());
                exhausted.remove(p.getUUID());
                lastPos.remove(p.getUUID());
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p) {
                t3Cd.remove(p.getUUID());
                t3BuffUntil.remove(p.getUUID());
                frostReflectCd.remove(p.getUUID());
                exhausted.remove(p.getUUID());
                lastPos.remove(p.getUUID());
                var pd=Conquest.persistent(p);
                pd.remove("solEstusStacks");pd.remove("solEstusDecay");pd.remove("solGuardBreakUntil");
                lockFood(p);
                p.server.execute(() -> {
                    if (p.isAlive()) {
                        apply(p, readState(p));
                        p.setHealth(p.getMaxHealth());
                        lockFood(p);
                    }
                });
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p && !p.isCreative() && !p.isSpectator()) {
                var food = ev.getItemStack().get(net.minecraft.core.component.DataComponents.FOOD);
                if (food != null && !food.canAlwaysEat() && p.getHealth() >= p.getMaxHealth()) {
                    ev.setCanceled(true);
                    ev.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p) {
                var stack = ev.getItem();
                var food = stack.get(DataComponents.FOOD);
                if (food != null) {
                    boolean isRotten = stack.is(Items.ROTTEN_FLESH);
                    boolean hasHarmful = isRotten || food.effects().stream().anyMatch(pe -> !pe.effect().getEffect().value().isBeneficial());
                    boolean hasHunger = p.hasEffect(MobEffects.HUNGER);
                    float healMult = StaminaFoodRules.foodHealMultiplier(isRotten, hasHarmful, hasHunger);
                    boolean inBossFight = p.tickCount - SoulFight.engaged.getOrDefault(p, -100) <= 40;
                    var pd = Conquest.persistent(p);
                    long now = p.level().getGameTime();
                    int estusStacks = now >= pd.getLong("solEstusDecay") ? 0 : pd.getInt("solEstusStacks");
                    float estusMult = inBossFight ? BossBalance.estusHealFactor(estusStacks) : 1.0f;
                    float heal = food.nutrition() * (0.5f + p.getMaxHealth() * 0.025f) * healMult * estusMult;
                    if (heal > 0f && p.isAlive()) {
                        p.heal(heal);
                        if (inBossFight) {
                            pd.putInt("solEstusStacks", Math.min(4, estusStacks + 1));
                            pd.putLong("solEstusDecay", now + 500L);
                            if (estusStacks >= 1) {
                                p.displayClientMessage(Component.literal("§6⚗ Chướng khí đấu trường • Hồi phục " + Math.round(estusMult * 100f) + "%"), true);
                            }
                        }
                    }
                    if (isRotten && p.getRandom().nextFloat() < 0.80f) {
                        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
                        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
                    } else if (stack.is(Items.CHICKEN) && p.hasEffect(MobEffects.HUNGER)) {
                        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                    }
                    lockFood(p);
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent ev) -> {
            t3Cd.clear();
            t3BuffUntil.clear();
            frostReflectCd.clear();
            exhausted.clear();
            lastPos.clear();
            ArenaPlan.reset();
            BossCombat.reset();
            BossMinions.reset();
            BossGear.reset();
            BossRevive.clearState();
            sol.magic.SolMagicNet.clearGuardState();
            if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) EpicFightCompat.clearState();
        });

        if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) {
            EpicFightCompat.installServer();
        }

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
                if (ev.getSource().getDirectEntity() instanceof Projectile
                        && !BossGear.isActiveCast()
                        && !sol.magic.Training.isAbility(ev.getSource())) {
                    dmg += bowPowerBonus(score(p, "power").get(), dmg);
                }
                boolean buffActive = t == 3 && t3BuffUntil.getOrDefault(p.getUUID(), -1) > p.tickCount;

                if (melee && score(p, "counter").get() > 0) {
                    dmg += 2 * score(p, "mend").get();
                    score(p, "counter").set(0);
                }
                if (r == 2 && t == 3) { // Điểu Tộc T3 airborne + Thuận Phong next hit
                    if (!p.onGround()) dmg *= 1.20f;
                    if (buffActive) {
                        dmg *= 1.15f;
                        t3BuffUntil.remove(p.getUUID());
                    }
                }
                if (r == 3 && t == 3) { // Người Lùn T3 armor pierce + Bền Bỉ Phường Đúc
                    if (ev.getEntity().getArmorValue() >= 6) dmg *= 1.15f;
                    if (buffActive) dmg *= 1.10f;
                }
                if (r == 4 && t >= 2) ev.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, t == 3 ? 1 : 0)); // Tộc Băng slow
                if (r == 6 && t >= 2 && p.isInWaterOrRain()) dmg += (t == 3 ? 2.5f : 1.5f); // Triều Tộc water bonus
                if (r == 7) { // Tinh Linh: ranged/magic bonus + Mạch Rừng Cổ; melee weakness -10%
                    if (ev.getSource().getDirectEntity() instanceof Projectile || ev.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) {
                        dmg *= (t == 1 ? 1.12f : t == 2 ? 1.20f : 1.28f);
                        if (t == 3) {
                            int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                            if (p.tickCount - lastCd >= 160) {
                                t3Cd.put(p.getUUID(), p.tickCount);
                                SolPlayerMagic.addMana(p, 6f);
                                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0));
                                p.displayClientMessage(Component.translatable("solrpg.chat.proc.grove"), true);
                            }
                        }
                    } else if (melee) {
                        dmg *= 0.90f;
                    }
                }
                if (r == 8) { // Ác Quỷ: Night/darkness bonus + Lifesteal (18% during Khát Máu Nhật Thực)
                    if (t >= 2 && (p.level().isNight() || p.level().getMaxLocalRawBrightness(p.blockPosition()) <= 7)) {
                        dmg *= (t == 2 ? 1.10f : 1.15f);
                    }
                    if (melee) {
                        float steal = t == 1 ? 0.06f : t == 2 ? 0.10f : (buffActive ? 0.18f : 0.13f);
                        p.heal(Math.min(4.0f, dmg * steal));
                    }
                }
                if (r == 9) { // Long Tộc: Long Nộ + Cuồng Long ignite + exhaustion
                    if (p.getHealth() < p.getMaxHealth() * 0.5f) {
                        dmg *= (t == 1 ? 1.10f : t == 2 ? 1.18f : 1.25f);
                    }
                    if (buffActive) ev.getEntity().igniteForSeconds(3);
                }
                ev.setNewDamage(dmg);
            }

            // Defender bonuses & weaknesses
            if (ev.getEntity() instanceof ServerPlayer p && ready(p) && ev.getNewDamage() > 0) {
                int r = score(p, "race").get();
                int t = r >= 1 && r <= RACE_COUNT ? Math.clamp(score(p, keys[lineageIdx(r)]).get(), 1, 3) : 1;
                float dmg = ev.getNewDamage();
                boolean isFire = ev.getSource().is(DamageTypeTags.IS_FIRE);
                boolean isFreeze = ev.getSource().is(DamageTypeTags.IS_FREEZING);

                if (r == 1 && t == 3 && p.getHealth() - dmg < p.getMaxHealth() * 0.30f) {
                    int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                    if (p.tickCount - lastCd >= 600) {
                        t3Cd.put(p.getUUID(), p.tickCount);
                        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1));
                        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
                        p.displayClientMessage(Component.translatable("solrpg.chat.proc.corona"), true);
                    }
                } else if (r == 4) { // Tộc Băng fire weakness & T3 Giáp Hàn Sương
                    if (isFire) dmg *= (t == 1 ? 1.35f : t == 2 ? 1.25f : 1.20f);
                    if (t == 3) {
                        if (ev.getSource().getEntity() instanceof LivingEntity atk && atk != p) {
                            atk.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                            int lastRef = frostReflectCd.getOrDefault(p.getUUID(), -9999);
                            if (p.tickCount - lastRef >= 10) {
                                frostReflectCd.put(p.getUUID(), p.tickCount);
                                atk.hurt(p.damageSources().indirectMagic(p, p), 2.0f);
                            }
                        }
                        if (p.getHealth() - dmg < p.getMaxHealth() * 0.50f) {
                            int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                            if (p.tickCount - lastCd >= 400) {
                                t3Cd.put(p.getUUID(), p.tickCount);
                                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0));
                                p.displayClientMessage(Component.translatable("solrpg.chat.proc.rimefrost"), true);
                            }
                        }
                    }
                } else if (r == 5 && t == 3) { // Thạch Tộc T3 physical reduction + Bức Tường Bazan
                    if (!ev.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) dmg *= 0.88f;
                    if (dmg >= 6.0f) {
                        int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                        if (p.tickCount - lastCd >= 400) {
                            t3Cd.put(p.getUUID(), p.tickCount);
                            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 0));
                            p.displayClientMessage(Component.translatable("solrpg.chat.proc.basalt"), true);
                        }
                    }
                } else if (r == 6) { // Triều Tộc fire weakness & T3 Hồi Triều
                    if (isFire) dmg *= 1.20f;
                    if (t == 3 && p.getHealth() - dmg < p.getMaxHealth() * 0.40f) {
                        int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                        if (p.tickCount - lastCd >= 500) {
                            t3Cd.put(p.getUUID(), p.tickCount);
                            p.heal(4.0f);
                            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
                            p.displayClientMessage(Component.translatable("solrpg.chat.proc.surge"), true);
                        }
                    }
                } else if (r == 8) { // Ác Quỷ fire resistance & T3 Khát Máu Nhật Thực
                    if (isFire) dmg *= (t == 1 ? 0.75f : t == 2 ? 0.55f : 0.35f);
                    if (t == 3 && p.getHealth() - dmg < p.getMaxHealth() * 0.40f) {
                        int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                        if (p.tickCount - lastCd >= 500) {
                            t3Cd.put(p.getUUID(), p.tickCount);
                            t3BuffUntil.put(p.getUUID(), p.tickCount + 120);
                            p.displayClientMessage(Component.translatable("solrpg.chat.proc.bloodthirst"), true);
                        }
                    }
                } else if (r == 9) { // Long Tộc fire resist, frost weakness & T3 Huyết Mạch Cổ Long
                    if (isFire) dmg *= (t == 2 ? 0.50f : t == 3 ? 0.0f : 1.0f);
                    if (isFreeze) dmg *= 1.20f;
                    if (t == 3 && p.getHealth() - dmg < p.getMaxHealth() * 0.45f) {
                        int lastCd = t3Cd.getOrDefault(p.getUUID(), -9999);
                        if (p.tickCount - lastCd >= 500) {
                            t3Cd.put(p.getUUID(), p.tickCount);
                            t3BuffUntil.put(p.getUUID(), p.tickCount + 120);
                            p.displayClientMessage(Component.translatable("solrpg.chat.proc.wyrmblood"), true);
                        }
                    }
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
                        SolPlayerMagic.addMana(p, 10f);
                    }
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerXpEvent.XpChange ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p && ready(p) && ev.getAmount() > 0) {
                if (score(p, "race").get() == 1) {
                    int t = Math.clamp(score(p, "lineage1").get(), 1, 3);
                    double mult = t == 1 ? 1.15 : t == 2 ? 1.25 : 1.35;
                    ev.setAmount((int) Math.ceil(ev.getAmount() * mult));
                }
            }
        });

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
                if(!ev.isCanceled() && ev.getEntity() instanceof net.minecraft.world.entity.Mob boss && sol.magic.Training.finish(boss))return;
                if(!ev.isCanceled() && ev.getSource().getEntity() instanceof ServerPlayer p
                    && ev.getEntity() instanceof net.minecraft.world.entity.Mob mob && ready(p)&&!p.isCreative()&&!p.isSpectator())
                    killXp(p,mob);
            });

        if (FMLEnvironment.dist == Dist.CLIENT) {
            Panel.install(bus);
            sol.magic.SolMagicClient.install(bus);
        }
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
        double gained=SolPlayerMagic.awardXp(p,amount*CampaignXp.human(tier));

        if(gained>0&&(key!=null||amount>=40))p.displayClientMessage(Component.literal("§e✦ +"+Math.round(gained)+" RPG EXP"),true);
    }

    public static int effectiveMobTier(net.minecraft.world.entity.Mob m,int playerLevel){
        return MobBalance.effectiveLevel(mobTier(m),playerLevel);
    }
    public static int externalBossEffectiveTier(net.minecraft.world.entity.Mob m,int playerLevel,int baseTier){
        return isSolStoryBoss(m.getTags())?baseTier:MobBalance.externalBossEffectiveLevel(baseTier,playerLevel);
    }
    public static int effectiveMobZone(net.minecraft.world.entity.Mob m,int effectiveTier){
        return Math.max(mobZone(m),MobBalance.zoneForLevel(effectiveTier));
    }
    static int dimensionZone(String dim){
        return switch(dim){
            case "sol:nhat" -> 8;
            case "minecraft:the_end" -> 7;
            case "deeperdarker:otherside" -> 6;
            case "aether:the_aether" -> 4;
            case "twilightforest:twilight_forest" -> 3;
            case "minecraft:the_nether" -> 2;
            default -> {
                int z=Conquest.realms.indexOf(dim);
                yield z>=0?z:0;
            }
        };
    }
    public static int mobZone(net.minecraft.world.entity.Mob m){
        String dim=m.level().dimension().location().toString();
        int zone=dimensionZone(dim);
        if(dim.equals("minecraft:overworld"))return Campaign116.earth(m)-1;
        return zone;
    }
    private static boolean isSolStoryBoss(java.util.Set<String> tags){
        if(tags.contains("sol_keeper")||tags.contains("sol_chief")||tags.contains("sol_boss")||tags.contains("miniboss"))return true;
        for(String t:tags)if(t.matches("(keeper|warden|keyboss)[0-8]"))return true;
        return false;
    }
    public static int mobTier(net.minecraft.world.entity.Mob m){
        String dim=m.level().dimension().location().toString();
        int zone=mobZone(m);
        int tier=dim.equals("minecraft:overworld")?Campaign116.floor(zone+1):zone<0?1:CampaignXp.FLOOR[Math.clamp(zone,0,8)];
        boolean nativeBoss=sol.magic.MagicDamage.nativeBoss(m);
        if(!isSolStoryBoss(m.getTags())&&(nativeBoss||(sol.magic.MagicDamage.hostile(m)&&m.getMaxHealth()>=150f))){
            int extTier=sol.magic.Mastery.externalBossTier(m.getMaxHealth(),nativeBoss);
            if(extTier>0)tier=Math.max(tier,sol.magic.Mastery.externalBossMinMobTier(extTier));
        }
        return tier;
    }
    public static void killXp(ServerPlayer p,net.minecraft.world.entity.Mob m){
        killXp(p,m,1);
    }
    public static void killXp(ServerPlayer p,net.minecraft.world.entity.Mob m,int participants){
        if(!ready(p))return;
        var tags=m.getTags();
        if(tags.contains("sol_trainer")||m instanceof net.minecraft.world.entity.OwnableEntity own && own.getOwnerUUID()!=null)return;
        // Boss deaths and their matching advancement share a single reward key.
        for(int i=0;i<=8;i++){
            if(tags.contains("keeper"+i)){
                reward(p,"q"+(i==8?81:(i+1)*10),CampaignXp.BOSS[i]);
                return;
            }
            if(i<8&&tags.contains("warden"+i)){
                reward(p,"q"+(10*i+4),CampaignXp.GUARD[i]);
                return;
            }
            if(tags.contains("keyboss"+i)){
                if(i!=8)reward(p,"mini"+i,Math.round(CampaignXp.BOSS[i]*.25));
                return;
            }
        }
        if(tags.contains("sol_keeper")||tags.contains("sol_trainer"))return;
        boolean dungeon=tags.contains("sol_chief")||tags.contains("sol_elite")||tags.contains("sol_force")||tags.contains("sol_raider");
        int source=Conquest.persistent(m).getInt("solXpSource");
        if(source<0&&!dungeon)return;
        double share=CampaignXp.coopMobXpShare(participants);
        if(!dungeon&&!sol.magic.MagicDamage.hostile(m)&&!sol.magic.MagicDamage.nativeBoss(m)){
            if(sol.magic.MagicDamage.trainingAnimal(m))reward(p,null,(source==1?.6:2)*share);
            return;
        }
        String dim=m.level().dimension().location().toString();
        int zone=mobZone(m);
        int level=mobTier(m);
        boolean nativeBoss=sol.magic.MagicDamage.nativeBoss(m);
        if(!dungeon&&!isSolStoryBoss(tags)&&(nativeBoss||(sol.magic.MagicDamage.hostile(m)&&m.getMaxHealth()>=150f))){
            int extTier=sol.magic.Mastery.externalBossTier(m.getMaxHealth(),nativeBoss);
            if(extTier>0){
                reward(p,null,CampaignXp.externalBossForPlayer(zone,level,extTier,SolPlayerMagic.getLevel(p),source==1));
                return;
            }
        }
        int grade=m.getMaxHealth()>=100||tags.contains("sol_chief")||nativeBoss?3:
            m.getMaxHealth()>=50||tags.contains("sol_raider")||tags.contains("sol_elite")?2:
            m.getMaxHealth()>=30||tags.contains("sol_force")?1:0;
        if(dim.equals("minecraft:overworld")&&Campaign116.elite(m,zone+1))grade=Math.min(3,grade+1);
        boolean spawner=source==1;
        reward(p,null,CampaignXp.mobForPlayer(zone,level,grade,SolPlayerMagic.getLevel(p),spawner)*share);
    }

    static boolean trainingEnabled(){return net.neoforged.fml.ModList.get().isLoaded("epicfight");}
    public static boolean inTraining(ServerPlayer p){
        return p!=null && trainingEnabled() && TrainingGround.sessions.containsKey(p.getUUID());
    }
    static net.minecraft.core.BlockPos trainingArena(){
        return trainingEnabled()?TrainingGround.arenaPos():null;
    }
    static boolean protectedAt(net.minecraft.world.level.LevelAccessor a, net.minecraft.core.BlockPos pos) {
        if (!(a instanceof net.minecraft.world.level.Level l)) return false;
        int x = pos.getX(), z = pos.getZ();
        if (l.dimension().location().getNamespace().equals("sol")) return Math.abs(x) <= 98 && z >= -180 && z <= 120;
        if (!l.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) return false;
        if (EarthTree.protectedTree(pos) || Math.abs(x) <= 66 && Math.abs(z) <= 71 || Math.abs(x - 1600) <= 98 && z >= -180 && z <= 116) return true;
        var ka = Sol.trainingArena();
        if (ka != null && Math.abs(x - ka.getX()) <= 18 && Math.abs(z - ka.getZ()) <= 18) return true;
        for (int i=0;i<RUINS.length;i++)
            if(Math.abs(x-RUINS[i][0])<=Sites.protection(i) && Math.abs(z-RUINS[i][1])<=Sites.protection(i))return true;
        return false;
    }

    static void ensureStandaloneScoreboard(Scoreboard b) {
        if (b == null) return;
        for (String extra : new String[]{"choice", "delay", "transit"}) {
            if (b.getObjective(extra) == null) {
                b.addObjective(extra, ObjectiveCriteria.DUMMY, Component.literal(extra), ObjectiveCriteria.RenderType.INTEGER, false, null);
            }
        }
        for (String k : keys) {
            if (b.getObjective(k) == null) {
                b.addObjective(k, ObjectiveCriteria.DUMMY, Component.literal(k), ObjectiveCriteria.RenderType.INTEGER, false, null);
            }
        }
        var tdObj = b.getObjective("td");
        if (tdObj != null) {
            var r = b.getOrCreatePlayerScore(ScoreHolder.forNameOnly("#ready"), tdObj);
            if (r.get() == 0) r.set(1);
        }
        checkedBoards.add(b);
    }

    static void ensureObjectives(ServerPlayer p) {
        var b = p.getScoreboard();
        if (!checkedBoards.add(b)) return;
        ensureStandaloneScoreboard(b);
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
        if(id==2&&tab==2&&td>=1&&dim.equals("minecraft:overworld")){if(trainingEnabled())TrainingGround.start(p,actor);return;}
        if(!dim.equals("sol:tuvien"))return;
        if(id==1&&tab==0&&td==0){cmd(p,"function sol:vow");if(WaystonesCompat.loaded())Routes.villageExit(p);}
        else if(id==6&&tab==0&&td==1){if(WaystonesCompat.loaded())Routes.warpToOverworldKael(p);return;}
        else if(id==3&&tab==0&&td>=10&&td<=70&&td%10==0)cmd(p,"function sol:next"+(td/10-1));
        else if(id==4&&tab==0&&td==80&&score(p,"transit").get()==0){if(RealmProgression.checkEndGate(p))cmd(p,"function sol:depart8");return;}
        else return;
        openNpcGui(p,tab,"Đã ghi nhận");
    }

    static float bowPowerBonus(int power, float baseDmg) {
        if (power <= 0 || baseDmg <= 0f) return 0f;
        int capped = Math.clamp(power, 0, 50);
        return capped * 0.15f * Math.min(1.0f, baseDmg / 6.0f);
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

    static final Map<UUID, Integer> frostReflectCd = new HashMap<>();
    static final ResourceLocation BUILD_MOD_ID = ResourceLocation.parse("solrpg:build");
    static final ResourceLocation RACE_SCALE_MOD_ID = ResourceLocation.parse("solrpg:race_scale");

    static void mod(ServerPlayer p, net.minecraft.core.Holder<Attribute> attr, double n) {
        var a = p.getAttribute(attr);
        if (a == null) return;
        var old = a.getModifier(BUILD_MOD_ID);
        if (old != null && old.amount() == n) return;
        if (old != null) a.removeModifier(BUILD_MOD_ID);
        if (n != 0) a.addTransientModifier(new AttributeModifier(BUILD_MOD_ID, n, AttributeModifier.Operation.ADD_VALUE));
    }

    static void modScale(ServerPlayer p, double multDelta) {
        var a = p.getAttribute(Attributes.SCALE);
        if (a == null) return;
        if (a.getModifier(BUILD_MOD_ID) != null) a.removeModifier(BUILD_MOD_ID);
        var old = a.getModifier(RACE_SCALE_MOD_ID);
        if (old == null ? multDelta == 0 : old.amount() == multDelta) return;
        if (old != null) a.removeModifier(RACE_SCALE_MOD_ID);
        if (multDelta != 0) a.addTransientModifier(new AttributeModifier(RACE_SCALE_MOD_ID, multDelta, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        p.refreshDimensions();
    }

    static void apply(ServerPlayer p, int[] v) {
        int r = v[1];
        int t = (r >= 1 && r <= RACE_COUNT) ? Math.clamp(v[lineageIdx(r)], 1, 3) : 1;
        boolean dragonFury = (r == 9 && t == 3 && t3BuffUntil.getOrDefault(p.getUUID(), -1) > p.tickCount);

        if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) {
            EpicFightCompat.applyStaminaAttributes(p, v[9]);
        }
        double hp = 0, dmg = v[8] * 0.25, aspd = 0, arm = v[7] * 0.25, tough = 0;
        double spd = 0, kb = 0, reach = 0, scale = 0, grav = 0, safeFall = 0, fallMult = 0;
        double stepH = 0, mineEff = 0, waterSpd = 0, subMine = 0;

        switch (r) {
            case 1 -> { // Người
                if (t == 2) { hp += 2; dmg += 1.0; }
                else if (t == 3) { hp += 4; dmg += 1.5; arm += 2.0; }
            }
            case 2 -> { // Điểu Tộc
                hp += (t == 1 ? -4 : t == 2 ? -3 : -2);
                spd += (t == 1 ? 0.008 : t == 2 ? 0.014 : 0.018);
                dmg += (t == 2 ? 1.0 : t == 3 ? 2.0 : 0);
                aspd += (t == 2 ? 0.10 : t == 3 ? 0.18 : 0);
                kb -= 0.15;
                grav += (t == 1 ? -0.015 : t == 2 ? -0.024 : -0.032);
                safeFall += (t == 1 ? 3.0 : t == 2 ? 6.0 : 12.0);
                fallMult += (t >= 2 ? -0.5 : 0);
                if (t >= 2) stepH += 0.5;
            }
            case 3 -> { // Người Lùn
                scale = -0.15; // 0.85x
                reach = -0.6;
                spd -= 0.005;
                arm += (t == 1 ? 2 : t == 2 ? 4 : 6);
                dmg += (t == 2 ? 1.5 : t == 3 ? 2.5 : 0);
                kb += (t == 2 ? 0.25 : t == 3 ? 0.40 : 0);
                mineEff += (t == 1 ? 2.0 : t == 2 ? 4.0 : 6.0);
            }
            case 4 -> { // Tộc Băng
                arm += (t == 1 ? 2 : t == 2 ? 4 : 5);
                tough += (t == 3 ? 2.0 : 0);
                p.setTicksFrozen(0);
            }
            case 5 -> { // Thạch Tộc
                scale = (t == 1 ? 0.06 : t == 2 ? 0.12 : 0.18);
                hp += (t == 1 ? 2 : t == 2 ? 5 : 8);
                arm += (t == 1 ? 3 : t == 2 ? 5 : 7);
                tough += (t == 3 ? 2.0 : 0);
                kb += (t == 1 ? 0.35 : t == 2 ? 0.55 : 0.75);
                spd += (t == 1 ? -0.010 : t == 2 ? -0.008 : -0.006);
                aspd -= 0.10;
            }
            case 6 -> { // Triều Tộc
                hp += (t == 1 ? 2 : t == 2 ? 4 : 6);
                if (p.isInWater()) {
                    spd += (t == 1 ? 0.015 : t == 2 ? 0.025 : 0.035);
                } else if (t <= 2) {
                    spd -= 0.005;
                }
                waterSpd += (t == 1 ? 0.35 : t == 2 ? 0.65 : 1.0);
                subMine += (t >= 2 ? 0.8 : 0.4);
                dmg += (t == 3 ? 1.5 : 0);
            }
            case 7 -> { // Tinh Linh
                scale = (t == 1 ? 0.02 : t == 2 ? 0.04 : 0.05);
                hp += (t == 1 ? -4 : t == 2 ? -3 : -2);
                spd += (t == 2 ? 0.005 : t == 3 ? 0.008 : 0);
                aspd += (t == 3 ? 0.10 : 0);
            }
            case 8 -> { // Ác Quỷ
                hp -= 2;
                dmg += (t == 2 ? 1.0 : t == 3 ? 2.0 : 0);
                if (p.level().isDay() && p.level().canSeeSky(p.blockPosition())) {
                    arm -= (t == 1 ? 2.0 : 1.5);
                }
            }
            case 9 -> { // Long Tộc
                scale = (t == 1 ? 0.03 : t == 2 ? 0.07 : 0.12);
                hp += (t == 1 ? 2 : t == 2 ? 5 : 8);
                dmg += (t == 1 ? 1.0 : t == 2 ? 2.0 : 3.0);
                arm += (t == 3 ? 2.0 : 0);
                if (t <= 2) spd -= 0.005;
                if (dragonFury) aspd += 0.15;
            }
        }

        mod(p, Attributes.MAX_HEALTH, hp+2.0*v[7]);
        mod(p, Attributes.ATTACK_DAMAGE, dmg);
        mod(p, Attributes.ATTACK_SPEED, aspd);
        mod(p, Attributes.ARMOR, arm);
        mod(p, Attributes.ARMOR_TOUGHNESS, tough);
        mod(p, Attributes.MOVEMENT_SPEED, spd);
        mod(p, Attributes.KNOCKBACK_RESISTANCE, kb);
        mod(p, Attributes.BLOCK_INTERACTION_RANGE, reach);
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

    static int countItem(ServerPlayer p, Item item) {
        if (item == null) return 0;
        int total = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (st.is(item)) total += st.getCount();
        }
        return total;
    }

    private static void performEvolution(ServerPlayer p, int race, int targetTier) {
        cmd(p, targetTier == 2 ? "advancement grant @s only sol:evolve_t2" : "advancement grant @s only sol:evolve_t3");
        if (targetTier == 2) {
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9f, 1.1f);
            p.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1, p.getZ(), 40, 0.7, 1.0, 0.7, 0.2);
            BossRites.bannerTr(p, Component.empty(), Component.translatable("solrpg.chat.evolve_t2", Component.translatable("solrpg.race." + race + ".t2.title")));
        } else {
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
            p.serverLevel().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 60, 0.9, 1.2, 0.9, 0.15);
            BossRites.bannerTr(p, Component.empty(), Component.translatable("solrpg.chat.evolve_t3", Component.translatable("solrpg.race." + race + ".t3.title")));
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
        SolPlayerMagic.updateStats(p, v[7], v[8], v[9], v[10], v[18], v[36]);
    }
    final Map<ServerPlayer,Integer> teamView=new WeakHashMap<>();
    void team(ServerPlayer p){
        SolParty.sendState(p);
    }
    void train(ServerPlayer p,String raw){
        if(raw.equals("ritual")){
            if(ready(p)&&p.getScoreboard().getObjective("td")!=null)Ritual.book(p);
            return;
        }
        if(raw.equals("team")){
            if(teamView.getOrDefault(p,0)<=p.tickCount+60){teamView.put(p,p.tickCount+100);team(p);}
            return;
        }
        if(raw.startsWith("party:")){
            SolParty.handleUiAction(p,raw);
            return;
        }
        if(!p.isAlive())return;
        if(!ready(p))ensureStandaloneScoreboard(p.getScoreboard());
        int[] v=readState(p);
        if(v[1]==0)return;
        if(v[37]<3){v[37]=3;v[12]++;writeState(p,v,true);return;}
        String[] parts=raw.split(",",-1);
        if(parts.length!=slots.length+1)return;
        try{
            if(Integer.parseInt(parts[0])!=v[12]){writeState(p,v,true);return;}
            boolean reset=parts[1].equals("reset");
            int spent=0;
            for(int i=0;i<slots.length;i++){
                int n=reset?-v[slots[i]]:Integer.parseInt(parts[i+1]);
                if(!reset&&(n<0||n>cap(i,v[38])-v[slots[i]]||n>v[5]-spent)){writeState(p,v,true);return;}
                spent+=n;v[slots[i]]+=n;
            }
            if(spent==0){writeState(p,v,true);return;}
            if(reset){
                if(v[20]>0)return;
                var item=p.getInventory().items.stream().filter(stack->stack.is(net.minecraft.world.item.Items.AMETHYST_SHARD)&&!stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)).findFirst();
                if(item.isEmpty()){p.displayClientMessage(Component.translatable("solrpg.chat.need_amethyst"),true);return;}
                item.get().shrink(1);
            }
            v[5]-=spent;v[12]++;
            syncSkills(p,v);
            v[39]=Math.round(SolPlayerMagic.regenPerSecond(p)*100);
            apply(p,v);
            writeState(p,v,true);
            p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,0.55f,1.35f);
        }catch(NumberFormatException ignored){}
    }

    private static void lockFood(ServerPlayer p) {
        var fd = p.getFoodData();
        int targetFood = (!p.isCreative() && !p.isSpectator() && exhausted.contains(p.getUUID()))
            ? StaminaFoodRules.FOOD_EXHAUSTED
            : StaminaFoodRules.FOOD_NORMAL;
        if (fd.getFoodLevel() != targetFood) fd.setFoodLevel(targetFood);
        if (fd.getSaturationLevel() != 0f) fd.setSaturation(0f);
        if (fd.getExhaustionLevel() != 0f) fd.setExhaustion(0f);
    }

    private static void tickStaminaAndHunger(ServerPlayer p) {
        UUID id = p.getUUID();
        double x = p.getX(), z = p.getZ();
        double[] prev = lastPos.put(id, new double[]{x, z});
        if (p.isCreative() || p.isSpectator() || !p.isAlive()) {
            exhausted.remove(id);
            return;
        }
        if (!net.neoforged.fml.ModList.get().isLoaded("epicfight")) return;

        double movedSq = 0.0;
        if (prev != null) {
            double dx = x - prev[0], dz = z - prev[1];
            movedSq = dx * dx + dz * dz;
        }
        boolean movingSprint = p.isSprinting()
            && movedSq > 0.0025 && movedSq <= 16.0
            && !p.isPassenger() && !p.getAbilities().flying && !p.isInWater();

        boolean isReady = ready(p);
        int race = isReady ? score(p, "race").get() : 0;
        int endu = isReady ? score(p, "shell").get() : 0;
        boolean inCombat = isReady && score(p, "combat").get() > 0;

        float drain = 0f;
        int awaitTicks = 0;
        if (movingSprint) {
            drain += StaminaFoodRules.sprintDrainPerTick(inCombat, endu, race);
            awaitTicks = Math.max(awaitTicks, StaminaFoodRules.SPRINT_REGEN_AWAIT_TICKS);
        }
        var hunger = p.getEffect(MobEffects.HUNGER);
        if (hunger != null) {
            drain += StaminaFoodRules.hungerDrainPerTick(hunger.getAmplifier());
            awaitTicks = Math.max(awaitTicks, StaminaFoodRules.HUNGER_REGEN_AWAIT_TICKS);
        }

        float[] st = EpicFightCompat.drainStamina(p, drain, awaitTicks);
        if (st != null && st[1] > 0f) {
            boolean was = exhausted.contains(id);
            boolean now = StaminaFoodRules.nextExhausted(was, st[0], st[1]);
            if (now) {
                exhausted.add(id);
                if (p.isSprinting()) p.setSprinting(false);
            } else {
                exhausted.remove(id);
            }
        }
    }

    void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        tickStaminaAndHunger(p);
        lockFood(p);
        if (p.getScoreboard().getObjective("choice") == null || !ready(p)) {
            ensureStandaloneScoreboard(p.getScoreboard());
        }
        var action = score(p, "choice");
        int a = action.get();
        if(p.tickCount%20==0 && teamView.getOrDefault(p,0)>p.tickCount) team(p);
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
                    p.displayClientMessage(Component.translatable("solrpg.chat.vow_sealed", Component.translatable("solrpg.race." + v[1] + ".name")), true);
                }
            } else if (v[20] == 0) {
                if (k == 41) {
                    int li = lineageIdx(v[1]);
                    int curTier = Math.clamp(v[li], 1, 3);
                    if (curTier < 3) {
                        int nextTier = curTier + 1;
                        if (RelicRecipes.stage(nextTier,v[0],v[4])) {
                            if (RelicRecipes.hasProof(p.getInventory(),v[1],nextTier)) {
                                v[li] = nextTier;
                                performEvolution(p, v[1], nextTier);
                                dirty = true;
                            } else {
                                p.displayClientMessage(Component.translatable("solrpg.chat.need_relic_evolve", SolItems.relicItem(v[1], nextTier).getDescription()),true);
                            }
                        } else {
                            p.displayClientMessage(Component.translatable(curTier == 1 ? "solrpg.chat.need_stage_t2" : "solrpg.chat.need_stage_t3"), true);
                        }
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
            // Preserve legacy ranks. New levels come only from earned RPG XP.
            int target=SolPlayerMagic.getLevel(p);
            if(v[37]<2){
                int refund=v[5]+v[7]+v[8]+v[9]+v[18]+v[35]+v[36];
                if(v[37]==1)refund+=(SUBDIVISIONS-1)*(v[7]+v[18]+v[35]+v[36]);
                v[5]=Math.max(refund,3*(v[4]-1));
                for(int idx:slots)v[idx]=0;
                v[19]=v[35]=0; v[37]=2; v[12]++; dirty=true;
            }
            if(v[37]==2){
                for(int idx:slots){v[5]+=v[idx];v[idx]=0;}
                v[5]+=v[35];v[35]=0;v[37]=3;v[12]++;dirty=true;
            }
            while (v[4] < target) {
                v[5] += 3;
                if (++v[4] % step == 0) v[6]++;
                dirty = true;
            }
            if(SolPlayerMagic.getLevel(p)<v[4])SolPlayerMagic.restoreRank(p,v[4]);
            v[39]=Math.round(SolPlayerMagic.regenPerSecond(p)*100);
            syncSkills(p,v);
            apply(p, v);
            spawnTierParticles(p, v[1], v[li]);
        }
        writeState(p, v, dirty);
        if(dirty||p.tickCount%20==0)RelicRecipes.sync(p,v[1]);
    }
}

final class CampaignXp {
    static final int[] FLOOR={3,7,12,17,23,29,35,41,50};
    static final int[] BOSS={250,562,875,1462,1912,2362,2812,3850,1837};
    static final int[] GUARD={150,338,525,878,1148,1418,1688,2310};
    static final int[] MAIN={550,987,1363,2342,2745,3285,3825,5658};
    static final int[][] MOB={{3,6,15,40},{5,10,25,60},{8,16,40,100},{12,24,60,150},
        {18,36,90,225},{24,48,120,300},{30,60,150,375},{36,72,180,450},{45,90,225,560},{55,110,275,690}};
    static double human(int tier){return switch(tier){case 1->1.05;case 2->1.08;case 3->1.10;default->1;};}
    static double mob(int zone,int grade,int delta,boolean spawner){
        double factor=delta<=-6?1.25:delta<=-3?1.1:delta<=2?1:delta<=4?.6:delta<=6?.25:delta<=8?.1:0;
        return MOB[zone+1][grade]*factor*(spawner?.3:1);
    }
    private static final double COOP_EXP=Math.log(4.0/3.0)/Math.log(2.0);
    static double coopMobXpShare(int participants){
        if(participants<=1)return 1.0;
        return Math.max(0.35,Math.pow(participants,-COOP_EXP));
    }
    static double mobForPlayer(int baseZone,int baseMobTier,int grade,int playerLevel,boolean spawner){
        int effTier=MobBalance.effectiveLevel(baseMobTier,playerLevel);
        double base=4.0+(effTier-1)*0.72+Math.pow(effTier/50.0,1.8)*16.0;
        double gradeMult=switch(grade){case 3->5.5;case 2->3.0;case 1->1.8;default->1.0;};
        int delta=playerLevel-effTier;
        double factor=delta<=-6?1.40:delta<=-3?1.20:delta<=2?1.00:0.65;
        int rawOver=playerLevel-Math.clamp(baseMobTier,1,50);
        double zoneDamp=rawOver<=4?1.00:rawOver<=8?0.70:rawOver<=14?0.45:0.28;
        return base*gradeMult*factor*zoneDamp*(spawner?0.30:1.0);
    }
    static double externalBossForPlayer(int baseZone,int baseMobTier,int bossTier,int playerLevel,boolean spawner){
        int effTier=MobBalance.externalBossEffectiveLevel(baseMobTier,playerLevel);
        int effZone=Math.max(baseZone,MobBalance.zoneForLevel(effTier));
        return externalBoss(effZone,bossTier,playerLevel-effTier,spawner);
    }
    static double externalBoss(int zone,int bossTier,int delta,boolean spawner){
        double floorXp=switch(bossTier){case 1->150;case 2->350;case 3->600;case 4->950;default->0;};
        double mult=switch(bossTier){case 1->1.0;case 2->1.2;case 3->1.5;case 4->1.8;default->1.0;};
        int zIdx=Math.clamp(zone+1,0,MOB.length-1);
        double base=Math.max(floorXp,MOB[zIdx][3]*mult);
        double factor=delta<=-6?1.25:delta<=-3?1.1:delta<=2?1.0:delta<=6?0.75:0.5;
        return base*factor*(spawner?0.3:1.0);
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
