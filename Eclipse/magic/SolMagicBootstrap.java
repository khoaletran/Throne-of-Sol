package sol.magic;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class SolMagicBootstrap {
    public static void init(IEventBus modBus) {
        SolMagicRegistry.load();
        ChargeSystem.install();
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent ev) -> {
            SkillMarks.clearAll();
            SolPlayerMagic.reset();
            CutSpaceServer.reset();
            GravityServer.reset();
            NaturalPowersServer.reset();
            SupernaturalPowersServer.reset();
            BeastPowersServer.reset();
            V3BodyNuclearSwordServer.reset();
            NearDeathAwakening.reset();
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event)->{
            // A Z/relic hit can have a vanilla playerAttack source even in an awakened form.
            boolean weapon=sol.SolItems.castingWeapon()&&!Training.isAbility(event.getSource())
                &&event.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer;
            if(event.getNewDamage()>0&&event.getEntity() instanceof net.minecraft.world.entity.Mob m
               &&sol.SoulProgress.campaign(m)&&event.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer p){
                boolean power=Training.isAbility(event.getSource())||!weapon&&switch(SolPlayerMagic.getPowerId(p)){
                    case "sol_kiem_linh" -> V3BodyNuclearSwordServer.isBoundSword(p.getMainHandItem(),p.getUUID(),"");
                    case "sol_cu_the" -> V3BodyNuclearSwordServer.enlarged(p);
                    case "sol_ho_linh" -> SupernaturalPowersServer.isMerged(p);
                    case "sol_fenrir","sol_nemea","sol_roc" -> BeastPowersServer.hasActiveForm(p);
                    default -> false;
                };
                if(power)sol.SoulProgress.damage(m,p,event.getNewDamage());
                else sol.SoulProgress.physical(m,p,event.getNewDamage());
            }
            if(!weapon)Training.damage(event);
        });
        TempTerrainManager.install();
        Companions.register(modBus);
        SolPassives.install();
        NearDeathAwakening.install();
        FateSealServer.install();
        GravityServer.install();
        NaturalPowersServer.install();
        SupernaturalPowersServer.install();
        BeastPowersServer.install();
        V3BodyNuclearSwordServer.install();

        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post ev) -> {
            ChargeSystem.tick(ev.getServer());
            SolPlayerMagic.serverTick(ev.getServer());
            CutSpaceServer.serverTick(ev.getServer());
            GravityServer.serverTick(ev.getServer());
            NaturalPowersServer.serverTick(ev.getServer());
            SupernaturalPowersServer.serverTick(ev.getServer());
            BeastPowersServer.serverTick(ev.getServer());
            V3BodyNuclearSwordServer.serverTick(ev.getServer());

        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.Clone ev) -> {
            if (ev.getEntity() instanceof ServerPlayer newP && ev.getOriginal() instanceof ServerPlayer oldP) {
                SolPlayerMagic.onClone(oldP, newP);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p) {
                GravityServer.onLogin(p);
                SolPlayerMagic.sync(p);
            }
        });
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p) {
                CutSpaceServer.cancelPlayer(p);
                GravityServer.cancelPlayer(p);
                NaturalPowersServer.cancelPlayer(p);
                ChargeSystem.cancel(p);
                Companions.clear(p);
                SupernaturalPowersServer.cancelPlayer(p);
                BeastPowersServer.revert(p);
                V3BodyNuclearSwordServer.cancelPlayer(p);
            } else {
                CutSpaceServer.onEntityDeath(ev.getEntity().getUUID());
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p) {
                CutSpaceServer.cancelPlayer(p);
                GravityServer.cancelPlayer(p);
                NaturalPowersServer.cancelPlayer(p);
                ChargeSystem.cancel(p);
                Companions.clear(p);
                SupernaturalPowersServer.cancelPlayer(p);
                BeastPowersServer.revert(p);
                V3BodyNuclearSwordServer.cancelPlayer(p);
                NearDeathAwakening.clear(p.getUUID());
                SolPlayerMagic.onLogout(p);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p) {
                CutSpaceServer.cancelPlayer(p);
                GravityServer.cancelPlayer(p);
                NaturalPowersServer.cancelPlayer(p);
                ChargeSystem.cancel(p);
                Companions.clear(p);
                SupernaturalPowersServer.cancelPlayer(p);
                BeastPowersServer.revert(p);
                V3BodyNuclearSwordServer.cancelPlayer(p);
            }
        });
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> d) {
        d.register(
            Commands.literal("solmagic")
                .then(Commands.literal("mastery")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("level", IntegerArgumentType.integer(0, 50))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            int lv = IntegerArgumentType.getInteger(ctx, "level");
                            SolPlayerMagic.setMastery(p, lv);
                            ctx.getSource().sendSuccess(() -> Component.literal("§a[SOL Magic] Đã đặt Thông Thạo năng lực hiện tại = " + lv), false);
                            return 1;
                        })))
                .then(Commands.literal("list")
                    .executes(ctx -> {
                        ctx.getSource().sendSuccess(() -> Component.literal("§e[SOL Magic V8] §f" + SolMagicRegistry.summary()), false);
                        return 1;
                    }))
                .then(Commands.literal("clear")
                    .requires(src -> src.hasPermission(2))
                    .executes(ctx -> {
                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                        SolPlayerMagic.clearPower(p);
                        ctx.getSource().sendSuccess(() -> Component.literal("§7[SOL Magic] Đã xóa năng lực hiện tại."), false);
                        return 1;
                    }))
                .then(Commands.literal("awaken_test")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("power", StringArgumentType.word())
                        .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(SolMagicRegistry.allPowers().stream().map(SolMagicRegistry.PowerSpec::id), b))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            String raw = StringArgumentType.getString(ctx, "power");
                            if (!NearDeathAwakening.triggerPreview(p, raw)) {
                                ctx.getSource().sendFailure(Component.literal("Không tìm thấy năng lực SOL: " + raw));
                                return 0;
                            }
                            return 1;
                        })))
                .then(Commands.literal("qa_pool")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("on").executes(ctx -> {
                        FateSealServer.qaExpandPool = true;
                        ctx.getSource().sendSuccess(() -> Component.literal("§e[SOL FateSeal] QA Pool: BẬT (Cắt KG, Trọng Lực, Fenrir)"), false);
                        return 1;
                    }))
                    .then(Commands.literal("off").executes(ctx -> {
                        FateSealServer.qaExpandPool = false;
                        ctx.getSource().sendSuccess(() -> Component.literal("§7[SOL FateSeal] QA Pool: TẮT"), false);
                        return 1;
                    })))
                .then(Commands.literal("confirm_seal")
                    .requires(src -> src.hasPermission(2))
                    .executes(ctx -> {
                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                        FateSealServer.confirmReroll(p, true);
                        return 1;
                    }))
                .then(Commands.literal("clear_combat")
                    .requires(src -> src.hasPermission(2))
                    .executes(ctx -> {
                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                        SolPlayerMagic.clearCombatForQa(p);
                        return 1;
                    }))
                .then(Commands.literal("stop")
                    .executes(ctx -> {
                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                        ChargeSystem.cancel(p);
                        Companions.clear(p);
                        FrostStep.off(p);BeastPowersServer.revert(p);
                        NaturalPowersServer.cancelPlayer(p);
                        SupernaturalPowersServer.cancelPlayer(p);
                        GravityServer.cancelPlayer(p);
                        CutSpaceServer.cancelPlayer(p);
                        V3BodyNuclearSwordServer.cancelPlayer(p);
                        p.displayClientMessage(Component.literal("§7[SOL Magic] Đã ngắt chiêu hiện tại."), true);
                        return 1;
                    }))
                .then(Commands.literal("infinite")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("on").executes(ctx -> {
                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                        SolPlayerMagic.setInfiniteMana(p, true);
                        ctx.getSource().sendSuccess(() -> Component.literal("§b[SOL Magic] Vô hạn Ma Lực: BẬT"), false);
                        return 1;
                    }))
                    .then(Commands.literal("off").executes(ctx -> {
                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                        SolPlayerMagic.setInfiniteMana(p, false);
                        ctx.getSource().sendSuccess(() -> Component.literal("§7[SOL Magic] Vô hạn Ma Lực: TẮT"), false);
                        return 1;
                    })))
                .then(Commands.literal("cast")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("slot", IntegerArgumentType.integer(1, 5))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            int slot = IntegerArgumentType.getInteger(ctx, "slot") - 1;
                            SolPlayerMagic.activateSlot(p, slot);
                            return 1;
                        })))
                .then(Commands.literal("give")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("targets", EntityArgument.players())
                        .then(Commands.argument("power", StringArgumentType.word())
                            .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(SolMagicRegistry.allPowers().stream().map(SolMagicRegistry.PowerSpec::id), b))
                            .executes(ctx -> {
                                String raw = StringArgumentType.getString(ctx, "power");
                                String id = raw.startsWith("sol_") ? raw : "sol_" + raw;
                                SolMagicRegistry.PowerSpec pw = SolMagicRegistry.power(id);
                                if (pw == null) {
                                    ctx.getSource().sendFailure(Component.literal("Không tìm thấy năng lực SOL: " + id));
                                    return 0;
                                }
                                int n = 0;
                                for (ServerPlayer t : EntityArgument.getPlayers(ctx, "targets")) {
                                    SolPlayerMagic.setPower(t, id);
                                    n++;
                                }
                                final int count = n;
                                ctx.getSource().sendSuccess(() -> Component.literal("§aĐã trao năng lực §f" + pw.name() + "§a (" + id + ") cho " + count + " người chơi."), true);
                                return count;
                            }))))
        );
    }
}
