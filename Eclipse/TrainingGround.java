package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.utils.AttackResult;

final class TrainingGround {
    static final class Session {
        int stage = 1; // 1: Guard, 2: Dash, 3: Sparring
        int progress = 0;
        int cycle = 0;
        int debounce = 0;
        UUID trainerId;
        double fallSpeed;
    }

    static final Map<UUID, Session> sessions = new HashMap<>();

    record GuardCost(int tick,float paid){}
    static final Map<ServerPlayer,GuardCost> guards=new WeakHashMap<>();

    static void install() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(TrainingGround::tickServer);
        bus.addListener((net.neoforged.neoforge.event.entity.player.AttackEntityEvent ev)->{
            if(ev.getEntity() instanceof ServerPlayer p && ev.getTarget().getTags().contains("sol_trainer")
                    && !owns(p,ev.getTarget()))ev.setCanceled(true);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent ev)->{
            Entity src=ev.getSource().getEntity(),target=ev.getEntity();
            if(target.getTags().contains("sol_trainer")&&!owns(src,target)
                    ||src!=null&&src.getTags().contains("sol_trainer")&&!owns(target,src))ev.setCanceled(true);
        });
        bus.addListener(TrainingGround::onLivingDamagePre);
        bus.addListener(TrainingGround::onLivingDeath);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) cleanup(p, p.serverLevel());
        });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) cleanup(p, p.server.getLevel(e.getFrom()));
        });
        bus.addListener((ServerStoppedEvent e) -> sessions.clear());

        EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME.registerContextAwareEvent((ev, ctx) -> {
            if (!(ev.getEntityPatch().getOriginal() instanceof ServerPlayer p)) return;
            GuardCost last=guards.remove(p);
            if(ev.isParried() && last!=null && last.tick()==p.tickCount &&
                    ev.getEntityPatch() instanceof yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch<?> patch){
                patch.setStamina(Math.min(patch.getMaxStamina(),patch.getStamina()+last.paid()*.25f));
            }
            if((ev.getResult()==AttackResult.ResultType.BLOCKED||ev.isParried())&&ev.getDamageSource().getEntity() instanceof net.minecraft.world.entity.Mob attacker)
                Ritual.credit(attacker,p);
            Session s = sessions.get(p.getUUID());
            if (s == null || s.stage != 1) return;
            Entity src = ev.getDamageSource().getEntity();
            if (src == null || !src.getUUID().equals(s.trainerId)) return;
            if (ev.getResult() == AttackResult.ResultType.BLOCKED || ev.isParried()) {
                p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.SHIELD_BLOCK,SoundSource.PLAYERS,1f,1.15f);
                p.displayClientMessage(Component.literal("§a✦ Đỡ thành công! 1/1"),false);
                advanceToStage2(p,s);
            }
        }, -1);

        EpicFightEventHooks.Player.CAST_SKILL.registerContextAwareEvent((ev,ctx)->{
            if(ev.getPlayerPatch().getOriginal() instanceof ServerPlayer p && ev.isExecutable()
                && ev.getSkillContainer().getSkill() instanceof yesman.epicfight.skill.dodge.DodgeSkill)
                tryCountDash(p);
        },-1);
        EpicFightEventHooks.Player.CONSUME_SKILL.registerContextAwareEvent((ev,ctx)->{
            if(ev.getResourceType()!=yesman.epicfight.skill.Skill.Resource.STAMINA)return;
            if(ev.getAmount()>0 && ev.getEntityPatch().getOriginal() instanceof ServerPlayer user && WeaponBalance.held(user)==WeaponBalance.DUAL)ev.setAmount(ev.getAmount()*1.15f);
            if(ev.getSkill() instanceof yesman.epicfight.skill.dodge.DodgeSkill)ev.setAmount(ev.getAmount()*.9f);
            else if(ev.getSkill() instanceof yesman.epicfight.skill.guard.GuardSkill){
                if(ev.getEntityPatch().getOriginal() instanceof ServerPlayer p && ev.getAmount()>0)
                    guards.put(p,new GuardCost(p.tickCount,ev.getAmount()));
                float cost=.85f;
                if(ev.getEntityPatch().getOriginal() instanceof ServerPlayer p&&Sol.race(p)==3)
                    cost*=switch(Sol.tier(p,3)){case 1->.90f;case 2->.82f;default->.75f;};
                ev.setAmount(ev.getAmount()*cost);
            }
        },0);
    }

    static void tryCountDash(ServerPlayer p) {
        Session s = sessions.get(p.getUUID());
        if(s==null||s.stage!=2||s.debounce>0)return;
        s.progress++;
        s.debounce = 2;
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9f, 1.35f);
        p.serverLevel().sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.5, p.getZ(), 16, 0.45, 0.25, 0.45, 0.05);
        p.displayClientMessage(Component.literal("§b✦ Đã dùng né (" + s.progress + "/3)"), false);
        if (s.progress >= 3) advanceToStage3(p, s);
    }

    static BlockPos arenaPos() {
        if (WorldRules.server == null || WorldRules.score("#tr_kael_built").get() < 1) return null;
        return new BlockPos(
            WorldRules.score("#tr_kael_x").get(),
            WorldRules.score("#tr_kael_y").get(),
            WorldRules.score("#tr_kael_z").get()
        );
    }

    static BlockPos ensureArena(ServerPlayer p, ServerLevel overworld, BlockPos villageStone) {
        if (villageStone == null || !overworld.dimension().equals(Level.OVERWORLD)) return null;
        BlockPos arena = arenaPos();
        if (arena == null) {
            var rng = p.getRandom();
            BlockPos chosen = null;
            for (int attempt = 0; attempt < 24; attempt++) {
                double angle = rng.nextDouble() * Math.PI * 2.0;
                double dist = 300.0 + rng.nextDouble() * 200.0;
                int ax = villageStone.getX() + (int) Math.round(Math.cos(angle) * dist);
                int az = villageStone.getZ() + (int) Math.round(Math.sin(angle) * dist);
                overworld.getChunk(ax >> 4, az >> 4);
                BlockPos top = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(ax, 0, az));
                if (top.getY() < 60 || top.getY() > 140 || !overworld.getWorldBorder().isWithinBounds(top)) continue;
                var below = overworld.getBlockState(top.below());
                if (below.getFluidState().isEmpty() && below.isFaceSturdy(overworld, top.below(), net.minecraft.core.Direction.UP)) {
                    chosen = top;
                    break;
                }
            }
            if (chosen == null) {
                chosen = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, villageStone.offset(360, 0, 0));
            }
            buildDarkFantasyArena(overworld, chosen);
            WorldRules.score("#tr_kael_x").set(chosen.getX());
            WorldRules.score("#tr_kael_y").set(chosen.getY());
            WorldRules.score("#tr_kael_z").set(chosen.getZ());
            WorldRules.score("#tr_kael_built").set(2);
            arena = chosen;
        } else if (WorldRules.score("#tr_kael_built").get() < 2) {
            buildDarkFantasyArena(overworld, arena);
            WorldRules.score("#tr_kael_built").set(2);
            for (Entity old : overworld.getEntities(p, new net.minecraft.world.phys.AABB(arena).inflate(36.0), e -> e.getTags().contains("kael"))) {
                old.discard();
            }
        }
        if (villageStone.distSqr(arena) > 10000.0) {
            for (Entity old : overworld.getEntities(p, new net.minecraft.world.phys.AABB(villageStone).inflate(24.0), e -> e.getTags().contains("kael"))) {
                old.discard();
            }
        }
        if (p.blockPosition().closerThan(arena, 96)) {
            ensureKaelAtArena(p, overworld, arena);
        }
        return arena;
    }

    private static net.minecraft.world.level.block.state.BlockState stair(
        net.minecraft.world.level.block.Block blk,
        net.minecraft.core.Direction dir,
        net.minecraft.world.level.block.state.properties.Half half
    ) {
        return blk.defaultBlockState()
            .setValue(net.minecraft.world.level.block.StairBlock.FACING, dir)
            .setValue(net.minecraft.world.level.block.StairBlock.HALF, half);
    }

    private static net.minecraft.world.level.block.state.BlockState slab(
        net.minecraft.world.level.block.Block blk,
        net.minecraft.world.level.block.state.properties.SlabType type
    ) {
        return blk.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, type);
    }

    static void buildDarkFantasyArena(ServerLevel l, BlockPos c) {
        var Blocks = net.minecraft.world.level.block.Blocks.class;
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        var pb = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        var pbBricks = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        var crackedPb = net.minecraft.world.level.block.Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        var chiseledPb = net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        var obsidian = net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState();
        var cryingObsidian = net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN.defaultBlockState();

        var dsTiles = net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES.defaultBlockState();
        var crackedDsTiles = net.minecraft.world.level.block.Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState();
        var dsBricks = net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        var crackedDsBricks = net.minecraft.world.level.block.Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
        var cobbledDs = net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        var tuffBricks = net.minecraft.world.level.block.Blocks.TUFF_BRICKS.defaultBlockState();
        var chiseledTuff = net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS.defaultBlockState();
        var basalt = net.minecraft.world.level.block.Blocks.POLISHED_BASALT.defaultBlockState();

        var gilded = net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE.defaultBlockState();
        var redNether = net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS.defaultBlockState();
        var pbWall = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState();
        var dsWall = net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState();
        var ironBars = net.minecraft.world.level.block.Blocks.IRON_BARS.defaultBlockState();
        var chain = net.minecraft.world.level.block.Blocks.CHAIN.defaultBlockState();
        var ironTrapdoor = net.minecraft.world.level.block.Blocks.IRON_TRAPDOOR.defaultBlockState();
        var blackGlass = net.minecraft.world.level.block.Blocks.BLACK_STAINED_GLASS_PANE.defaultBlockState();
        var lightningRod = net.minecraft.world.level.block.Blocks.LIGHTNING_ROD.defaultBlockState();

        var coarseDirt = net.minecraft.world.level.block.Blocks.COARSE_DIRT.defaultBlockState();
        var mudBricks = net.minecraft.world.level.block.Blocks.MUD_BRICKS.defaultBlockState();
        var magma = net.minecraft.world.level.block.Blocks.MAGMA_BLOCK.defaultBlockState();
        var froglight = net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT.defaultBlockState();
        var shroomlight = net.minecraft.world.level.block.Blocks.SHROOMLIGHT.defaultBlockState();
        var tintedGlass = net.minecraft.world.level.block.Blocks.TINTED_GLASS.defaultBlockState();
        var soulCampfire = net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE.defaultBlockState();
        var soulLanternHang = net.minecraft.world.level.block.Blocks.SOUL_LANTERN.defaultBlockState()
            .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true);
        var soulLantern = net.minecraft.world.level.block.Blocks.SOUL_LANTERN.defaultBlockState();

        var pbStairBlk = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
        var dsStairBlk = net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_STAIRS;
        var pbSlabBlk = net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_SLAB;
        var dsTileSlabBlk = net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
        var TOP = net.minecraft.world.level.block.state.properties.Half.TOP;
        var BOT = net.minecraft.world.level.block.state.properties.Half.BOTTOM;

        // 1. Clearing, Foundation, Sunken Pit & Raised Ambulatory Ring
        for (int dx = -18; dx <= 18; dx++) {
            for (int dz = -18; dz <= 18; dz++) {
                double r = Math.hypot(dx, dz);
                boolean inNorthApse = Math.abs(dx) <= 8 && dz >= -18 && dz <= -9;
                boolean inSouthApproach = Math.abs(dx) <= 4 && dz >= 14 && dz <= 18;
                if (r > 17.8 && !inNorthApse && !inSouthApproach) continue;

                for (int dy = 1; dy <= 20; dy++) {
                    l.setBlockAndUpdate(c.offset(dx, dy, dz), air);
                }

                boolean needFoundation = r <= 15.6 || inNorthApse || inSouthApproach;
                if (needFoundation) {
                    for (int dy = -1; dy >= -16; dy--) {
                        BlockPos below = c.offset(dx, dy, dz);
                        var st = l.getBlockState(below);
                        if (st.isFaceSturdy(l, below, net.minecraft.core.Direction.UP) && st.getFluidState().isEmpty()) break;
                        var fblk = dy == -1 ? pb : dy >= -4 ? dsBricks : dy >= -8 ? cobbledDs : tuffBricks;
                        l.setBlockAndUpdate(below, fblk);
                    }
                }

                if (r <= 10.5) {
                    int h = Math.abs((dx * 73856093) ^ (dz * 19349663)) % 12;
                    var pit = h < 4 ? dsTiles : h < 7 ? crackedDsTiles : h < 9 ? pbBricks : h == 9 ? coarseDirt : mudBricks;
                    if (r <= 2.1) {
                        pit = obsidian;
                    } else if (r <= 3.1) {
                        pit = gilded;
                    } else if ((dx == 0 || dz == 0) && r <= 9.5) {
                        pit = gilded;
                    }
                    l.setBlockAndUpdate(c.offset(dx, 0, dz), pit);
                } else if (r <= 15.2) {
                    int h = Math.abs((dx * 83492791) ^ (dz * 297121507)) % 10;
                    var walk = h < 5 ? pbBricks : h < 8 ? dsBricks : crackedPb;
                    l.setBlockAndUpdate(c.offset(dx, 0, dz), pb);
                    l.setBlockAndUpdate(c.offset(dx, 1, dz), walk);
                }
            }
        }

        // 4 Recessed Ember Grates at (+-5, 0, +-5)
        for (int gx : new int[]{-5, 5}) {
            for (int gz : new int[]{-5, 5}) {
                for (int ox = -1; ox <= 1; ox++) {
                    for (int oz = -1; oz <= 1; oz++) {
                        if (ox == 0 && oz == 0) {
                            l.setBlockAndUpdate(c.offset(gx, -2, gz), magma);
                            l.setBlockAndUpdate(c.offset(gx, -1, gz), froglight);
                            l.setBlockAndUpdate(c.offset(gx, 0, gz), tintedGlass);
                        } else {
                            l.setBlockAndUpdate(c.offset(gx + ox, 0, gz + oz), chiseledPb);
                        }
                    }
                }
            }
        }

        // 4 Cardinal inward steps from ambulatory ring (dy=1) down to combat pit (dy=0)
        for (int k = -2; k <= 2; k++) {
            l.setBlockAndUpdate(c.offset(k, 1, 10), stair(dsStairBlk, net.minecraft.core.Direction.SOUTH, BOT));
            l.setBlockAndUpdate(c.offset(k, 1, -10), stair(dsStairBlk, net.minecraft.core.Direction.NORTH, BOT));
            l.setBlockAndUpdate(c.offset(10, 1, k), stair(dsStairBlk, net.minecraft.core.Direction.EAST, BOT));
            l.setBlockAndUpdate(c.offset(-10, 1, k), stair(dsStairBlk, net.minecraft.core.Direction.WEST, BOT));
        }

        // 2. Recessed Multi-Layer Gothic Colosseum Ring Wall (13.6 <= r <= 15.2, dy=2..8)
        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                double r = Math.hypot(dx, dz);
                if (r < 13.6 || r > 15.2) continue;
                boolean gateLane = Math.abs(dx) <= 2 || Math.abs(dz) <= 2;
                if (gateLane) continue;
                if (dz <= -10 && Math.abs(dx) <= 7) continue; // North Apse occupies north arc

                boolean lancet = Math.abs(dx) >= 6 && Math.abs(dz) >= 6 && ((Math.abs(dx) + Math.abs(dz)) % 4 == 0);
                int decayHash = Math.abs((dx * 31) ^ (dz * 97)) % 17;

                for (int dy = 2; dy <= 7; dy++) {
                    if (lancet && dy >= 3 && dy <= 5) {
                        l.setBlockAndUpdate(c.offset(dx, dy, dz), dy == 4 ? blackGlass : ironBars);
                        continue;
                    }
                    var blk = dy == 2 ? (decayHash == 0 ? obsidian : pb)
                        : dy <= 4 ? (decayHash < 3 ? crackedDsBricks : decayHash < 6 ? tuffBricks : dsBricks)
                        : dy == 5 ? chiseledTuff
                        : dy == 6 ? redNether
                        : pbBricks;
                    l.setBlockAndUpdate(c.offset(dx, dy, dz), blk);
                }
                // Crenellations at dy=8 with subtle asymmetric decay
                if (((dx + dz) & 1) == 0) {
                    if (decayHash == 1 && dx > 8) {
                        l.setBlockAndUpdate(c.offset(dx, 8, dz), cryingObsidian);
                    } else if (decayHash != 2) {
                        l.setBlockAndUpdate(c.offset(dx, 8, dz), pbWall);
                    }
                } else if (decayHash != 3) {
                    l.setBlockAndUpdate(c.offset(dx, 8, dz), slab(pbSlabBlk, net.minecraft.world.level.block.state.properties.SlabType.BOTTOM));
                }
            }
        }

        // 3. 8 Monumental Outer Buttress Towers + 4 Diagonal Corner Towers + Swooping Flying Buttresses
        int[][] outerPiers = {
            {-6, 16}, {6, 16}, {-6, -16}, {6, -16},
            {16, -6}, {16, 6}, {-16, -6}, {-16, 6},
            {-12, 12}, {12, 12}, {-12, -12}, {12, -12}
        };
        for (int[] p : outerPiers) {
            int px = p[0], pz = p[1];
            for (int dy = -6; dy <= 0; dy++) {
                BlockPos below = c.offset(px, dy, pz);
                var st = l.getBlockState(below);
                if (dy < 0 && st.isFaceSturdy(l, below, net.minecraft.core.Direction.UP) && st.getFluidState().isEmpty()) break;
                l.setBlockAndUpdate(below, pb);
            }
            for (int dy = 1; dy <= 11; dy++) {
                var blk = (dy == 6 || dy == 10) ? gilded : dy == 11 ? chiseledPb : (dy % 2 == 0 ? basalt : dsBricks);
                l.setBlockAndUpdate(c.offset(px, dy, pz), blk);
            }
            l.setBlockAndUpdate(c.offset(px, 12, pz), pbWall);
            l.setBlockAndUpdate(c.offset(px, 13, pz), ironBars);
            l.setBlockAndUpdate(c.offset(px, 14, pz), lightningRod);

            // Swooping flying buttress arch inward toward colosseum ring
            int ix = Integer.compare(0, px);
            int iz = Integer.compare(0, pz);
            if (Math.abs(px) > Math.abs(pz)) iz = 0;
            else if (Math.abs(pz) > Math.abs(px)) ix = 0;
            var inwardDir = ix > 0 ? net.minecraft.core.Direction.EAST
                : ix < 0 ? net.minecraft.core.Direction.WEST
                : iz > 0 ? net.minecraft.core.Direction.SOUTH
                : net.minecraft.core.Direction.NORTH;
            int bx1 = px + ix, bz1 = pz + iz;
            int bx2 = px + ix * 2, bz2 = pz + iz * 2;
            l.setBlockAndUpdate(c.offset(bx1, 7, bz1), stair(dsStairBlk, inwardDir, BOT));
            l.setBlockAndUpdate(c.offset(bx1, 6, bz1), slab(dsTileSlabBlk, net.minecraft.world.level.block.state.properties.SlabType.TOP));
            l.setBlockAndUpdate(c.offset(bx2, 8, bz2), stair(pbStairBlk, inwardDir, BOT));
            l.setBlockAndUpdate(c.offset(bx1, 5, bz1), chain);
            l.setBlockAndUpdate(c.offset(bx1, 4, bz1), soulLanternHang);
        }

        // 4. 3 Grand Cardinal Pointed-Arch Gates (South, East, West)
        int[][] gates = {{0, 15, 0, 1}, {15, 0, 1, 0}, {-15, 0, -1, 0}};
        for (int[] g : gates) {
            int gx = g[0], gz = g[1], nx = g[2], nz = g[3];
            int tx = nz, tz = nx; // tangent vector along gate width
            for (int w = -2; w <= 2; w++) {
                int x = gx + tx * w, z = gz + tz * w;
                for (int dy = 2; dy <= 10; dy++) {
                    boolean arch = (Math.abs(w) == 2 && dy >= 7)
                        || (Math.abs(w) == 1 && dy >= 8)
                        || (w == 0 && dy >= 9);
                    if (arch) {
                        var blk = (w == 0 && dy == 9) ? gilded : (Math.abs(w) == 2 && dy <= 8) ? redNether : pbBricks;
                        l.setBlockAndUpdate(c.offset(x, dy, z), blk);
                    } else if (dy == 6 && Math.abs(w) == 1) {
                        l.setBlockAndUpdate(c.offset(x, dy, z), ironBars);
                    } else if (dy == 7 && w == 0) {
                        l.setBlockAndUpdate(c.offset(x, dy, z), ironBars);
                    }
                }
            }
            l.setBlockAndUpdate(c.offset(gx, 8, gz), chain);
            l.setBlockAndUpdate(c.offset(gx, 7, gz), soulLanternHang);
            // Flanking gate piers
            for (int side : new int[]{-3, 3}) {
                int sx = gx + tx * side, sz = gz + tz * side;
                for (int dy = 1; dy <= 10; dy++) {
                    l.setBlockAndUpdate(c.offset(sx, dy, sz), dy == 10 ? chiseledPb : (dy == 5 ? gilded : obsidian));
                }
                l.setBlockAndUpdate(c.offset(sx, 11, sz), dsWall);
                l.setBlockAndUpdate(c.offset(sx, 12, sz), soulLantern);
            }
        }

        // South Grand Ceremonial Stairway (dz=15..18, dx=-3..3) + Twin Braziers
        for (int dz = 15; dz <= 18; dz++) {
            int stepY = 16 - dz; // 15->1, 16->0, 17->-1, 18->-2
            for (int dx = -3; dx <= 3; dx++) {
                l.setBlockAndUpdate(c.offset(dx, stepY, dz), stair(pbStairBlk, net.minecraft.core.Direction.NORTH, BOT));
                for (int fy = stepY - 1; fy >= -6; fy--) {
                    l.setBlockAndUpdate(c.offset(dx, fy, dz), pbBricks);
                }
            }
        }
        for (int sx : new int[]{-4, 4}) {
            l.setBlockAndUpdate(c.offset(sx, 1, 16), chiseledPb);
            l.setBlockAndUpdate(c.offset(sx, 2, 16), soulCampfire);
        }

        // 5. Towering North Eclipse Cathedral Apse & Suspended Solar Eclipse Halo (dz=-8..-17)
        // Tier 1 Dais (dz=-8..-9)
        for (int dx = -5; dx <= 5; dx++) {
            l.setBlockAndUpdate(c.offset(dx, 1, -7), stair(pbStairBlk, net.minecraft.core.Direction.SOUTH, BOT));
            for (int dz = -9; dz <= -8; dz++) {
                var blk = (Math.abs(dx) <= 1) ? redNether : (Math.abs(dx) == 5) ? gilded : pb;
                l.setBlockAndUpdate(c.offset(dx, 1, dz), blk);
            }
        }
        // Tier 2 Dais (dz=-10..-14)
        for (int dx = -5; dx <= 5; dx++) {
            l.setBlockAndUpdate(c.offset(dx, 2, -9), stair(pbStairBlk, net.minecraft.core.Direction.SOUTH, BOT));
            for (int dz = -14; dz <= -10; dz++) {
                var blk = (Math.abs(dx) <= 1) ? redNether : (Math.abs(dx) == 5 || dz == -14) ? gilded : pb;
                l.setBlockAndUpdate(c.offset(dx, 1, dz), pbBricks);
                l.setBlockAndUpdate(c.offset(dx, 2, dz), blk);
            }
        }
        // Twin Obsidian Cathedral Spires at (+-6, 2..16, -15)
        for (int sx : new int[]{-6, 6}) {
            for (int dy = 2; dy <= 16; dy++) {
                var blk = (dy == 6 || dy == 11 || dy == 15) ? gilded : (dy % 3 == 0) ? cryingObsidian : obsidian;
                l.setBlockAndUpdate(c.offset(sx, dy, -15), blk);
                l.setBlockAndUpdate(c.offset(sx, dy, -14), dy <= 12 ? basalt : air);
            }
            l.setBlockAndUpdate(c.offset(sx, 17, -15), lightningRod);
        }
        // Apse Backdrop Wall & Pointed Gothic Arch (dx=-5..5, dz=-16..-15, dy=2..17)
        for (int dx = -5; dx <= 5; dx++) {
            int archTop = 16 - Math.abs(dx) / 2;
            for (int dy = 2; dy <= archTop; dy++) {
                boolean banner = Math.abs(dx) == 4 && dy >= 4 && dy <= 11;
                var back = banner ? redNether : (dy <= 4 ? pbBricks : (Math.abs(dx) + dy) % 3 == 0 ? cryingObsidian : obsidian);
                l.setBlockAndUpdate(c.offset(dx, dy, -16), back);
                if (dy == archTop || Math.abs(dx) == 5) {
                    l.setBlockAndUpdate(c.offset(dx, dy, -15), dy == archTop ? gilded : dsBricks);
                }
            }
        }
        // Suspended Solar Eclipse Halo at (0, 11, -15)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 8; dy <= 14; dy++) {
                int d2 = dx * dx + (dy - 11) * (dy - 11);
                if (d2 <= 2) {
                    l.setBlockAndUpdate(c.offset(dx, dy, -15), d2 == 0 ? obsidian : cryingObsidian);
                } else if (d2 <= 11) {
                    var ring = ((dx + dy) & 1) == 0 ? froglight : (Math.abs(dx) == 3 || Math.abs(dy - 11) == 3) ? gilded : shroomlight;
                    l.setBlockAndUpdate(c.offset(dx, dy, -15), ring);
                }
            }
        }
        l.setBlockAndUpdate(c.offset(0, 16, -15), chiseledPb);
        l.setBlockAndUpdate(c.offset(0, 17, -15), pbWall);
        l.setBlockAndUpdate(c.offset(0, 18, -15), lightningRod);

        // Training & Forge Props on North Dais
        l.setBlockAndUpdate(c.offset(-4, 3, -11), net.minecraft.world.level.block.Blocks.ANVIL.defaultBlockState());
        l.setBlockAndUpdate(c.offset(4, 3, -11), net.minecraft.world.level.block.Blocks.GRINDSTONE.defaultBlockState());
        l.setBlockAndUpdate(c.offset(-4, 3, -13), net.minecraft.world.level.block.Blocks.SMITHING_TABLE.defaultBlockState());
        l.setBlockAndUpdate(c.offset(4, 3, -13), net.minecraft.world.level.block.Blocks.LECTERN.defaultBlockState());

        // 8 Inner Ambulatory Soul-Fire Braziers
        int[][] braziers = {
            {-8, 8}, {8, 8}, {-8, -8}, {8, -8},
            {-11, 4}, {-11, -4}, {11, 4}, {11, -4}
        };
        for (int[] b : braziers) {
            int bx = b[0], bz = b[1];
            l.setBlockAndUpdate(c.offset(bx, 2, bz), chiseledPb);
            l.setBlockAndUpdate(c.offset(bx, 3, bz), soulCampfire);
            l.setBlockAndUpdate(c.offset(bx, 1, bz), ironTrapdoor);
        }

        // Waystone inside South Gate facing North toward Kael & Eclipse Apse
        var gateStone=c.offset(0,1,12);
        if(!Routes.pavilion(l,gateStone,"Võ Đài Kael • Hạ Giới"))
            Routes.stone(l,gateStone,"Võ Đài Kael • Hạ Giới");
    }

    static void ensureKaelAtArena(ServerPlayer p, ServerLevel overworld, BlockPos arena) {
        if (arena == null || !overworld.dimension().equals(Level.OVERWORLD)) return;
        var existing = overworld.getEntities(p, new net.minecraft.world.phys.AABB(arena).inflate(36.0), e -> e.getTags().contains("kael"));
        if (!existing.isEmpty()) {
            if (p.tickCount % 20 == 0) {
                for (Entity e : existing) {
                    if (e.distanceToSqr(p) <= 100.0 && e instanceof LivingEntity le) {
                        le.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
                    }
                }
            }
            return;
        }
        BlockPos spawnPos = arena.offset(0, 3, -10);
        String nbt = "{Tags:[\"kael\",\"df_npc\",\"astra_npc\"],CustomName:'{\"text\":\"Kael • Thầy giữ kiếm\",\"color\":\"gold\"}',CustomNameVisible:1b,VariantType:\"KNIGHT_02\",Invulnerable:1b,PersistenceRequired:1b,NoAI:1b,Silent:1b,Rotation:[0f,0f],"
            + "ArmorItems:[{id:\"fantasy_armor:eclipse_soldier_boots\",count:1},{id:\"fantasy_armor:eclipse_soldier_leggings\",count:1},{id:\"fantasy_armor:eclipse_soldier_chestplate\",count:1},{id:\"fantasy_armor:eclipse_soldier_helmet\",count:1}],"
            + "HandItems:[{id:\"simplyswords:brimstone_claymore\",count:1},{id:\"minecraft:shield\",count:1}]}";
        Sol.cmd(p, "execute in minecraft:overworld positioned " + spawnPos.getX() + " " + spawnPos.getY() + " " + spawnPos.getZ() + " run summon easy_npc:humanoid ~ ~ ~ " + nbt);
    }

    static boolean hasMeleeWeapon(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (!st.isEmpty() && (st.getItem() instanceof SwordItem || BuiltInRegistries.ITEM.getKey(st.getItem()).getNamespace().equals("epicfight"))) {
                return true;
            }
        }
        return false;
    }

    static Item itemOr(String id, Item fallback) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return it == Items.AIR ? fallback : it;
    }

    static void sendTitle(ServerPlayer p, String title, String subtitle) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 45, 10));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title)));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(subtitle)));
    }

    static void start(ServerPlayer p, Entity kael) {
        ServerLevel lvl = p.serverLevel();
        if (!lvl.dimension().equals(Level.OVERWORLD)) {
            p.displayClientMessage(Component.literal("§cChỉ tập luyện cùng Kael tại Hạ Giới (Overworld)."), true);
            return;
        }
        cleanup(p, lvl);

        Sol.cmd(p, "epicfight skill add @s guard epicfight:guard");
        Sol.cmd(p, "epicfight skill add @s dodge epicfight:roll");
        Sol.cmd(p, "epicfight skill add @s guard epicfight:parrying");
        if (!hasMeleeWeapon(p)) {
            p.getInventory().add(new ItemStack(itemOr("epicfight:iron_longsword", Items.IRON_SWORD)));
        }

        Vec3 dir = p.getLookAngle();
        Vec3 flat = new Vec3(dir.x, 0, dir.z);
        if (flat.lengthSqr() < 0.01) flat = new Vec3(0, 0, 1);
        flat = flat.normalize();
        Zombie trainer = EntityType.ZOMBIE.create(lvl);
        if (trainer == null) return;
        Vec3 spawn = trainerSpawn(lvl, p, trainer, flat);
        if (spawn == null) {
            p.displayClientMessage(Component.literal("§eHãy đứng ở chỗ bằng phẳng, có lối trống trước mặt để tập."), false);
            return;
        }
        trainer.setBaby(false);
        trainer.setPersistenceRequired();
        trainer.addTag("sol_trainer");
        trainer.addTag("astra_npc");
        trainer.addTag("sol_tr_" + p.getUUID());
        trainer.setCustomName(Component.literal("§6Kael §7• §f"+p.getGameProfile().getName()));
        trainer.setCustomNameVisible(true);
        trainer.setNoAi(true);
        trainer.setNoGravity(false);
        trainer.setInvulnerable(true);
        trainer.moveTo(spawn.x, spawn.y, spawn.z, p.getYRot() + 180f, 0f);
        trainer.setOnGround(true);
        trainer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_helmet", Items.IRON_HELMET)));
        trainer.setItemSlot(EquipmentSlot.CHEST, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_chestplate", Items.IRON_CHESTPLATE)));
        trainer.setItemSlot(EquipmentSlot.LEGS, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_leggings", Items.IRON_LEGGINGS)));
        trainer.setItemSlot(EquipmentSlot.FEET, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_boots", Items.IRON_BOOTS)));
        trainer.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(itemOr("epicfight:iron_longsword", Items.IRON_SWORD)));
        trainer.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        for (EquipmentSlot slot : EquipmentSlot.values()) trainer.setDropChance(slot, 0.0f);
        trainer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 24000, 0, false, false));
        trainer.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 24000, 0, false, false));
        lvl.addFreshEntity(trainer);

        Session s = new Session();
        s.trainerId = trainer.getUUID();
        sessions.put(p.getUUID(), s);

        sendTitle(p, "§6BÀI 1/3 • ĐỠ ĐÒN", "§fNhấn §e[R] §fsang Chiến đấu • Giữ §e[Chuột Phải] §fkhi thầy vung kiếm!");
        p.displayClientMessage(Component.literal("§6Kael • Bài 1: Nhấn [R] bật Chiến đấu, cầm kiếm và giữ [Chuột Phải] khi ta vung đòn (0 sát thương)."), false);
    }

    static Vec3 trainerSpawn(ServerLevel lvl, ServerPlayer p, Zombie trainer, Vec3 forward) {
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        Set<BlockPos> tried = new HashSet<>();
        for (Vec3 offset : new Vec3[] {forward.scale(2.5), forward.scale(1.5), side.scale(2),
                side.scale(-2), forward.scale(-2)}) {
            BlockPos near = BlockPos.containing(p.position().add(offset));
            if (!tried.add(near) || !lvl.hasChunkAt(near)) continue;
            for (int dy : new int[] {0, -1, 1, -2, 2}) {
                BlockPos floor = near.offset(0, dy - 1, 0);
                var state = lvl.getBlockState(floor);
                if (!state.getFluidState().isEmpty()) continue;
                var shape = state.getCollisionShape(lvl, floor);
                if (shape.isEmpty()) continue;
                double x = floor.getX() + .5, y = floor.getY() + shape.max(Direction.Axis.Y), z = floor.getZ() + .5;
                var body = trainer.getDimensions(trainer.getPose()).makeBoundingBox(x, y, z);
                if (Math.abs(y - p.getY()) <= 2 && !body.intersects(p.getBoundingBox())
                        && !lvl.containsAnyLiquid(body) && lvl.noCollision(trainer, body)
                        && !lvl.noCollision(trainer, body.move(0, -.05, 0))) {
                    return new Vec3(x, y, z);
                }
            }
        }
        return null;
    }

    static void advanceToStage2(ServerPlayer p, Session s) {
        s.stage = 2;
        s.progress = 0;
        s.cycle = 0;
        s.debounce = 0;
        sendTitle(p,"§bBÀI 2/3 • NÉ","§fNhấn §e[Left Alt] §f3 lần, không cần canh đòn");
        p.displayClientMessage(Component.literal("§bKael • Dùng né 3 lần. Ta sẽ đứng chờ."),false);
    }

    static void advanceToStage3(ServerPlayer p, Session s) {
        s.stage = 3;
        s.progress = 0;
        s.cycle = 0;
        s.debounce = 0;
        Entity ent = p.serverLevel().getEntity(s.trainerId);
        if (ent instanceof Zombie trainer) {
            // Manual attacks only. Vanilla AI could target a different trainee.
            trainer.setInvulnerable(false);
            var maxHp = trainer.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null) maxHp.setBaseValue(75.0);
            trainer.setHealth(75.0f);
        }
        sendTitle(p,"§cBÀI 3/3 • THỰC CHIẾN","§fHạ phân thân mang tên bạn");
        p.displayClientMessage(Component.literal("§6Kael • Chỉ cần hạ phân thân của con. Không bắt buộc đỡ hay né."),false);
    }

    static boolean owns(Entity player, Entity trainer) {
        if (!(player instanceof ServerPlayer p)) return false;
        Session s=sessions.get(p.getUUID());
        return s!=null && trainer.getUUID().equals(s.trainerId);
    }

    static void spar(ServerLevel lvl, ServerPlayer p, Zombie trainer, Session s){
        trainer.clearFire();
        // NoAI keeps the clone owner-only; apply downward motion even while it waits.
        s.fallSpeed = trainer.onGround() ? -.08 : Math.max(-.8, (s.fallSpeed - .08) * .98);
        trainer.move(MoverType.SELF, new Vec3(0, s.fallSpeed, 0));
        trainer.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,p.getEyePosition());
        trainer.setYBodyRot(trainer.getYHeadRot());
        if(s.stage==2){
            if(p.tickCount%20==0)p.displayClientMessage(Component.literal("§bNé "+s.progress+"/3  §f[Left Alt] • Không cần canh đòn"),true);
            return;
        }
        double distance=trainer.distanceToSqr(p);
        if(s.cycle<24 && distance>8){
            Vec3 dir=p.position().subtract(trainer.position()).multiply(1,0,1).normalize();
            trainer.move(MoverType.SELF,dir.scale(.15));
            return;
        }
        if(++s.cycle==24){
            var patch=yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(trainer,
                yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch.class);
            trainer.setAggressive(true);
            if(patch!=null)patch.playAnimationSynchronized(yesman.epicfight.gameasset.Animations.BIPED_LIECHTENAUER_READY,0f);
        }
        if(s.cycle==44){
            s.cycle=0;
            trainer.setAggressive(false);
            trainer.swing(InteractionHand.MAIN_HAND);
            if(distance<=12.25&&trainer.hasLineOfSight(p))
                p.hurt(trainer.damageSources().mobAttack(trainer),s.stage==1?1f:3f);
        }
    }

    static void tickServer(ServerTickEvent.Post e) {
        if (sessions.isEmpty()) return;
        MinecraftServer server = e.getServer();
        var it = sessions.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(entry.getKey());
            Session s = entry.getValue();
            if (p == null || !p.isAlive() || !p.level().dimension().equals(Level.OVERWORLD)) {
                if (p != null) discardTrainer(p.serverLevel(), s.trainerId);
                it.remove();
                continue;
            }
            ServerLevel lvl = p.serverLevel();
            Entity ent = lvl.getEntity(s.trainerId);
            if (!(ent instanceof Zombie trainer) || !trainer.isAlive() || trainer.distanceToSqr(p) > 1296.0) {
                if (ent != null) ent.discard();
                it.remove();
                p.displayClientMessage(Component.literal("§eĐã rời khỏi khu vực tập luyện cùng Kael."), true);
                continue;
            }
            if (s.debounce > 0) s.debounce--;
            spar(lvl,p,trainer,s);
        }
    }

    static void onLivingDamagePre(LivingDamageEvent.Pre ev) {
        if(ev.getEntity().getTags().contains("sol_trainer")){
            Entity src=ev.getSource().getEntity();
            if(!owns(src,ev.getEntity())||sessions.get(src.getUUID()).stage!=3)ev.setNewDamage(0);
            return;
        }
        if (!(ev.getEntity() instanceof ServerPlayer p)) return;
        Entity src = ev.getSource().getEntity();
        if (src == null || !src.getTags().contains("sol_trainer")) return;
        Session s = sessions.get(p.getUUID());
        if (!owns(p,src)) {
            ev.setNewDamage(0.0f);
            return;
        }
        if (s.stage <= 2) {
            ev.setNewDamage(0.0f);
            if (s.stage == 1 && s.debounce <= 0) {
                p.displayClientMessage(Component.literal("§eChưa đỡ được! Bật Chiến đấu [R], cầm kiếm và giữ [Chuột Phải]."), true);
            }
        } else if (p.getHealth() - ev.getNewDamage() <= 3.0f) {
            ev.setNewDamage(0.0f);
            p.setHealth(p.getMaxHealth());
            if (src instanceof Zombie trainer) {
                trainer.setHealth(75.0f);
                s.cycle=0;
                trainer.setAggressive(false);
                Vec3 away = trainer.position().subtract(p.position());
                if (away.lengthSqr() > 0.01) {
                    away = away.normalize().scale(4.0);
                    trainer.setDeltaMovement(away.x, 0.25, away.z);
                }
            }
            p.displayClientMessage(Component.literal("§eKael • Khá lắm! Hít thở rồi đánh lại nhé!"), false);
        }
    }

    static void onLivingDeath(LivingDeathEvent ev) {
        LivingEntity dead = ev.getEntity();
        if (!dead.getTags().contains("sol_trainer")) return;
        dead.skipDropExperience();
        UUID ownerId = null;
        for (String tag : dead.getTags()) {
            if (tag.startsWith("sol_tr_")) {
                try { ownerId = UUID.fromString(tag.substring(7)); } catch (IllegalArgumentException ignored) {}
            }
        }
        if (ownerId == null) return;
        Session s = sessions.get(ownerId);
        if(s==null||!dead.getUUID().equals(s.trainerId))return;
        if(s.stage!=3||!(ev.getSource().getEntity() instanceof ServerPlayer victor)||!victor.getUUID().equals(ownerId)){
            ev.setCanceled(true);dead.setHealth(10);return;
        }
        sessions.remove(ownerId);
        if (s == null || !(dead.level() instanceof ServerLevel lvl)) return;
        ServerPlayer p = lvl.getServer().getPlayerList().getPlayer(ownerId);
        if (p == null) return;
        if (Sol.score(p, "td").get() <= 1) {
            Sol.cmd(p, "function sol:learn");
        }
        sendTitle(p, "§6✦ HOÀN THÀNH HUẤN LUYỆN!", "§fĐã nhận Ấn Sao Thủy — Bắt đầu hành trình tại Hạ Giới!");
        lvl.playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
        lvl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1.0, p.getZ(), 45, 0.7, 0.9, 0.7, 0.15);
    }

    static void discardTrainer(ServerLevel lvl, UUID trainerId) {
        if (lvl == null || trainerId == null) return;
        Entity e = lvl.getEntity(trainerId);
        if (e != null) e.discard();
    }

    static void cleanup(ServerPlayer p, ServerLevel lvl) {
        Session s = sessions.remove(p.getUUID());
        if (s != null) discardTrainer(lvl, s.trainerId);
    }
}
