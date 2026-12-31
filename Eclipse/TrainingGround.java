package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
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
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.api.animation.types.DodgeAnimation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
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
        int debounce, pattern, impact, rest = 24;
        boolean dodging, sweep, counter;
        int defenseCooldown, opening, lastAttack = -100;

        boolean canDefend() {
            return stage == 3 && impact == 0 && pattern != 3 && opening == 0
                    && defenseCooldown == 0 && !counter;
        }
        Vec3 pauseAt;
        Vec3 facing = Vec3.ZERO;
        boolean beginDodge(boolean active) {
            boolean started = active && !dodging;
            dodging = active;
            return started && stage == 2;
        }

        void finishCut() {
            if (counter) {
                counter = false;
                rest = 24;
                return;
            }
            if (stage == 3 && pattern == 3) opening = 45;
            rest = stage != 3 ? 36 : switch (pattern) {
                case 2 -> 7;
                case 3 -> 45;
                default -> 24;
            };
            if (stage == 3) pattern = (pattern + 1) % 4;
        }

        void resetAttack() {
            counter = false;
            lastAttack = -100;
            defenseCooldown = opening = pattern = impact = 0;
            rest = 24;
        }
        UUID trainerId;
        BlockPos origin;
    }

    static final Map<UUID, Session> sessions = new HashMap<>();

    record GuardCost(int tick,float paid){}
    static final Map<ServerPlayer,GuardCost> guards=new WeakHashMap<>();

    static void install() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(TrainingGround::tickServer);
        bus.addListener((net.neoforged.neoforge.event.tick.EntityTickEvent.Post ev)->{
            Entity e=ev.getEntity();
            if(e.tickCount%10==0 && e.level() instanceof ServerLevel && e.getTags().contains("kael")
                    && e instanceof LivingEntity && !e.isPassenger())settleFeet(e);
        });
        bus.addListener(TrainingGround::defend);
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
            Session s = sessions.get(p.getUUID());
            if (s == null || s.stage != 1) return;
            Entity src = ev.getDamageSource().getEntity();
            if (src == null || !src.getUUID().equals(s.trainerId)) return;
            if (ev.getResult() == AttackResult.ResultType.BLOCKED || ev.isParried()) {
                countGuard(p,s);
            }
        }, -1);

        EpicFightEventHooks.Entity.ON_DODGE.registerEvent(ev -> {
            if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p) {
                var src=ev.getDamageSource().getEntity();
                Session s=sessions.get(p.getUUID());
                if(src!=null && s!=null && s.stage==2 && src.getUUID().equals(s.trainerId))
                    p.displayClientMessage(Component.translatable("solrpg.train.dodge_ok"), true);
            }
        });
        EpicFightEventHooks.Player.CONSUME_SKILL.registerContextAwareEvent((ev,ctx)->{
            if(ev.getResourceType()!=yesman.epicfight.skill.Skill.Resource.STAMINA)return;
            float amount=ev.getAmount();
            boolean isGuard=ev.getSkill() instanceof yesman.epicfight.skill.guard.GuardSkill;
            if(ev.getSkill() instanceof yesman.epicfight.skill.dodge.DodgeSkill)amount*=.9f;
            else if(isGuard){
                boolean light=ev.getEntityPatch().getOriginal() instanceof ServerPlayer holder &&
                    Armory116.kind(holder,"")==Armory116.Kind.LIGHT;
                amount*=(light?1.105f:.85f);
            }
            if(ev.getEntityPatch().getOriginal() instanceof ServerPlayer sp && Sol.ready(sp)){
                float raceMult=StaminaFoodRules.skillCostMultiplier(Sol.score(sp,"race").get());
                if(raceMult!=1.0f && amount>0f)amount*=raceMult;
            }
            ev.setAmount(amount);
            if(isGuard && ev.getEntityPatch().getOriginal() instanceof ServerPlayer p && amount>0f)
                guards.put(p,new GuardCost(p.tickCount,amount));
        },0);
    }

    // Use the actual collision shapes below the feet, including slabs and both stair halves.
    static void settleFeet(Entity e){
        var bb=e.getBoundingBox();
        var below=new net.minecraft.world.phys.AABB(bb.minX+.001,bb.minY-5,bb.minZ+.001,
                bb.maxX-.001,bb.minY+.001,bb.maxZ-.001);
        double top=Double.NEGATIVE_INFINITY;
        for(var shape:e.level().getBlockCollisions(e,below))
            for(var box:shape.toAabbs())
                if(box.intersects(below) && box.maxY<=bb.minY+.001)top=Math.max(top,box.maxY);
        if(!Double.isFinite(top) || bb.minY-top<.001)return;
        double dy=top-bb.minY;
        if(!e.level().noCollision(e,bb.move(0,dy,0).deflate(.0001)))return;
        e.setPos(e.getX(),e.getY()+dy,e.getZ());
        e.setDeltaMovement(e.getDeltaMovement().multiply(1,0,1));
        e.setOnGround(true);
        e.fallDistance=0;
    }

    static void countGuard(ServerPlayer p, Session s) {
        if(s.stage!=1)return;
        if (s.debounce <= 0) {
            s.progress++;
            s.debounce = 15;
            if(p.isBlocking())p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 1.15f);
            p.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1.1, p.getZ(), 18, 0.4, 0.5, 0.4, 0.08);
            p.displayClientMessage(Component.translatable("solrpg.train.guard_ok", s.progress), true);
            if (s.progress >= 3) advanceToStage2(p, s);
        }
    }

    static void readyLesson(ServerPlayer p) {
        var patch=EpicFightCapabilities.getServerPlayerPatch(p);
        if(patch==null)return;
        if(!patch.isEpicFightMode())patch.toEpicFightMode(true);
        patch.setStamina(patch.getMaxStamina());
    }

    static boolean holdingGuard(ServerPlayer p, Zombie trainer) {
        if(p.getLookAngle().multiply(1,0,1).dot(trainer.position().subtract(p.position()))<=0)return false;
        var patch=EpicFightCapabilities.getServerPlayerPatch(p);
        return p.isBlocking() || (patch!=null && patch.isEpicFightMode()
                && patch.getSkill(yesman.epicfight.skill.SkillSlots.GUARD).isActivated());
    }

    static void trackDash(ServerPlayer p, Session s) {
        var patch = EpicFightCapabilities.getServerPlayerPatch(p);
        if (patch == null) return;
        var player = patch.getAnimator().getPlayerFor(null);
        boolean active = player != null && player.getAnimation().get() instanceof DodgeAnimation;
        if (!s.beginDodge(active)) return;
        s.progress++;
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9f, 1.35f);
        p.serverLevel().sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.5, p.getZ(), 16, 0.45, 0.25, 0.45, 0.05);
        p.displayClientMessage(Component.translatable("solrpg.train.dash_ok", s.progress), true);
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
                    l.setBlock(c.offset(dx, dy, dz), air, 18);
                }

                boolean needFoundation = r <= 15.6 || inNorthApse || inSouthApproach;
                if (needFoundation) {
                    for (int dy = -1; dy >= -16; dy--) {
                        BlockPos below = c.offset(dx, dy, dz);
                        var st = l.getBlockState(below);
                        if (st.isFaceSturdy(l, below, net.minecraft.core.Direction.UP) && st.getFluidState().isEmpty()) break;
                        var fblk = dy == -1 ? pb : dy >= -4 ? dsBricks : dy >= -8 ? cobbledDs : tuffBricks;
                        l.setBlock(below, fblk, 18);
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
                    l.setBlock(c.offset(dx, 0, dz), pit, 18);
                } else if (r <= 15.2) {
                    int h = Math.abs((dx * 83492791) ^ (dz * 297121507)) % 10;
                    var walk = h < 5 ? pbBricks : h < 8 ? dsBricks : crackedPb;
                    l.setBlock(c.offset(dx, 0, dz), pb, 18);
                    l.setBlock(c.offset(dx, 1, dz), walk, 18);
                }
            }
        }

        // 4 Recessed Ember Grates at (+-5, 0, +-5)
        for (int gx : new int[]{-5, 5}) {
            for (int gz : new int[]{-5, 5}) {
                for (int ox = -1; ox <= 1; ox++) {
                    for (int oz = -1; oz <= 1; oz++) {
                        if (ox == 0 && oz == 0) {
                            l.setBlock(c.offset(gx, -2, gz), magma, 18);
                            l.setBlock(c.offset(gx, -1, gz), froglight, 18);
                            l.setBlock(c.offset(gx, 0, gz), tintedGlass, 18);
                        } else {
                            l.setBlock(c.offset(gx + ox, 0, gz + oz), chiseledPb, 18);
                        }
                    }
                }
            }
        }

        // 4 Cardinal inward steps from ambulatory ring (dy=1) down to combat pit (dy=0)
        for (int k = -2; k <= 2; k++) {
            l.setBlock(c.offset(k, 1, 10), stair(dsStairBlk, net.minecraft.core.Direction.SOUTH, BOT), 18);
            l.setBlock(c.offset(k, 1, -10), stair(dsStairBlk, net.minecraft.core.Direction.NORTH, BOT), 18);
            l.setBlock(c.offset(10, 1, k), stair(dsStairBlk, net.minecraft.core.Direction.EAST, BOT), 18);
            l.setBlock(c.offset(-10, 1, k), stair(dsStairBlk, net.minecraft.core.Direction.WEST, BOT), 18);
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
                        l.setBlock(c.offset(dx, dy, dz), dy == 4 ? blackGlass : ironBars, 18);
                        continue;
                    }
                    var blk = dy == 2 ? (decayHash == 0 ? obsidian : pb)
                        : dy <= 4 ? (decayHash < 3 ? crackedDsBricks : decayHash < 6 ? tuffBricks : dsBricks)
                        : dy == 5 ? chiseledTuff
                        : dy == 6 ? redNether
                        : pbBricks;
                    l.setBlock(c.offset(dx, dy, dz), blk, 18);
                }
                // Crenellations at dy=8 with subtle asymmetric decay
                if (((dx + dz) & 1) == 0) {
                    if (decayHash == 1 && dx > 8) {
                        l.setBlock(c.offset(dx, 8, dz), cryingObsidian, 18);
                    } else if (decayHash != 2) {
                        l.setBlock(c.offset(dx, 8, dz), pbWall, 18);
                    }
                } else if (decayHash != 3) {
                    l.setBlock(c.offset(dx, 8, dz), slab(pbSlabBlk, net.minecraft.world.level.block.state.properties.SlabType.BOTTOM), 18);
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
                l.setBlock(below, pb, 18);
            }
            for (int dy = 1; dy <= 11; dy++) {
                var blk = (dy == 6 || dy == 10) ? gilded : dy == 11 ? chiseledPb : (dy % 2 == 0 ? basalt : dsBricks);
                l.setBlock(c.offset(px, dy, pz), blk, 18);
            }
            l.setBlock(c.offset(px, 12, pz), pbWall, 18);
            l.setBlock(c.offset(px, 13, pz), ironBars, 18);
            l.setBlock(c.offset(px, 14, pz), lightningRod, 18);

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
            l.setBlock(c.offset(bx1, 7, bz1), stair(dsStairBlk, inwardDir, BOT), 18);
            l.setBlock(c.offset(bx1, 6, bz1), slab(dsTileSlabBlk, net.minecraft.world.level.block.state.properties.SlabType.TOP), 18);
            l.setBlock(c.offset(bx2, 8, bz2), stair(pbStairBlk, inwardDir, BOT), 18);
            l.setBlock(c.offset(bx1, 5, bz1), chain, 18);
            l.setBlock(c.offset(bx1, 4, bz1), soulLanternHang, 18);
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
                        l.setBlock(c.offset(x, dy, z), blk, 18);
                    } else if (dy == 6 && Math.abs(w) == 1) {
                        l.setBlock(c.offset(x, dy, z), ironBars, 18);
                    } else if (dy == 7 && w == 0) {
                        l.setBlock(c.offset(x, dy, z), ironBars, 18);
                    }
                }
            }
            l.setBlock(c.offset(gx, 8, gz), chain, 18);
            l.setBlock(c.offset(gx, 7, gz), soulLanternHang, 18);
            // Flanking gate piers
            for (int side : new int[]{-3, 3}) {
                int sx = gx + tx * side, sz = gz + tz * side;
                for (int dy = 1; dy <= 10; dy++) {
                    l.setBlock(c.offset(sx, dy, sz), dy == 10 ? chiseledPb : (dy == 5 ? gilded : obsidian), 18);
                }
                l.setBlock(c.offset(sx, 11, sz), dsWall, 18);
                l.setBlock(c.offset(sx, 12, sz), soulLantern, 18);
            }
        }

        // South Grand Ceremonial Stairway (dz=15..18, dx=-3..3) + Twin Braziers
        for (int dz = 15; dz <= 18; dz++) {
            int stepY = 16 - dz; // 15->1, 16->0, 17->-1, 18->-2
            for (int dx = -3; dx <= 3; dx++) {
                l.setBlock(c.offset(dx, stepY, dz), stair(pbStairBlk, net.minecraft.core.Direction.NORTH, BOT), 18);
                for (int fy = stepY - 1; fy >= -6; fy--) {
                    l.setBlock(c.offset(dx, fy, dz), pbBricks, 18);
                }
            }
        }
        for (int sx : new int[]{-4, 4}) {
            l.setBlock(c.offset(sx, 1, 16), chiseledPb, 18);
            l.setBlock(c.offset(sx, 2, 16), soulCampfire, 18);
        }

        // 5. Towering North Eclipse Cathedral Apse & Suspended Solar Eclipse Halo (dz=-8..-17)
        // Tier 1 Dais (dz=-8..-9)
        for (int dx = -5; dx <= 5; dx++) {
            l.setBlock(c.offset(dx, 1, -7), stair(pbStairBlk, net.minecraft.core.Direction.SOUTH, BOT), 18);
            for (int dz = -9; dz <= -8; dz++) {
                var blk = (Math.abs(dx) <= 1) ? redNether : (Math.abs(dx) == 5) ? gilded : pb;
                l.setBlock(c.offset(dx, 1, dz), blk, 18);
            }
        }
        // Tier 2 Dais (dz=-10..-14)
        for (int dx = -5; dx <= 5; dx++) {
            l.setBlock(c.offset(dx, 2, -9), stair(pbStairBlk, net.minecraft.core.Direction.SOUTH, BOT), 18);
            for (int dz = -14; dz <= -10; dz++) {
                var blk = (Math.abs(dx) <= 1) ? redNether : (Math.abs(dx) == 5 || dz == -14) ? gilded : pb;
                l.setBlock(c.offset(dx, 1, dz), pbBricks, 18);
                l.setBlock(c.offset(dx, 2, dz), blk, 18);
            }
        }
        // Twin Obsidian Cathedral Spires at (+-6, 2..16, -15)
        for (int sx : new int[]{-6, 6}) {
            for (int dy = 2; dy <= 16; dy++) {
                var blk = (dy == 6 || dy == 11 || dy == 15) ? gilded : (dy % 3 == 0) ? cryingObsidian : obsidian;
                l.setBlock(c.offset(sx, dy, -15), blk, 18);
                l.setBlock(c.offset(sx, dy, -14), dy <= 12 ? basalt : air, 18);
            }
            l.setBlock(c.offset(sx, 17, -15), lightningRod, 18);
        }
        // Apse Backdrop Wall & Pointed Gothic Arch (dx=-5..5, dz=-16..-15, dy=2..17)
        for (int dx = -5; dx <= 5; dx++) {
            int archTop = 16 - Math.abs(dx) / 2;
            for (int dy = 2; dy <= archTop; dy++) {
                boolean banner = Math.abs(dx) == 4 && dy >= 4 && dy <= 11;
                var back = banner ? redNether : (dy <= 4 ? pbBricks : (Math.abs(dx) + dy) % 3 == 0 ? cryingObsidian : obsidian);
                l.setBlock(c.offset(dx, dy, -16), back, 18);
                if (dy == archTop || Math.abs(dx) == 5) {
                    l.setBlock(c.offset(dx, dy, -15), dy == archTop ? gilded : dsBricks, 18);
                }
            }
        }
        // Suspended Solar Eclipse Halo at (0, 11, -15)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 8; dy <= 14; dy++) {
                int d2 = dx * dx + (dy - 11) * (dy - 11);
                if (d2 <= 2) {
                    l.setBlock(c.offset(dx, dy, -15), d2 == 0 ? obsidian : cryingObsidian, 18);
                } else if (d2 <= 11) {
                    var ring = ((dx + dy) & 1) == 0 ? froglight : (Math.abs(dx) == 3 || Math.abs(dy - 11) == 3) ? gilded : shroomlight;
                    l.setBlock(c.offset(dx, dy, -15), ring, 18);
                }
            }
        }
        l.setBlock(c.offset(0, 16, -15), chiseledPb, 18);
        l.setBlock(c.offset(0, 17, -15), pbWall, 18);
        l.setBlock(c.offset(0, 18, -15), lightningRod, 18);

        // Training & Forge Props on North Dais
        l.setBlock(c.offset(-4, 3, -11), net.minecraft.world.level.block.Blocks.ANVIL.defaultBlockState(), 18);
        l.setBlock(c.offset(4, 3, -11), net.minecraft.world.level.block.Blocks.GRINDSTONE.defaultBlockState(), 18);
        l.setBlock(c.offset(-4, 3, -13), net.minecraft.world.level.block.Blocks.SMITHING_TABLE.defaultBlockState(), 18);
        l.setBlock(c.offset(4, 3, -13), net.minecraft.world.level.block.Blocks.LECTERN.defaultBlockState(), 18);

        // 8 Inner Ambulatory Soul-Fire Braziers
        int[][] braziers = {
            {-8, 8}, {8, 8}, {-8, -8}, {8, -8},
            {-11, 4}, {-11, -4}, {11, 4}, {11, -4}
        };
        for (int[] b : braziers) {
            int bx = b[0], bz = b[1];
            l.setBlock(c.offset(bx, 2, bz), chiseledPb, 18);
            l.setBlock(c.offset(bx, 3, bz), soulCampfire, 18);
            l.setBlock(c.offset(bx, 1, bz), ironTrapdoor, 18);
        }

        // Waystone inside South Gate facing North toward Kael & Eclipse Apse
        if (WaystonesCompat.loaded()) Routes.stone(l, c.offset(0, 1, 12), "Võ Đài Kael • Hạ Giới");
        Routes.clearNaturalDrops(l, new net.minecraft.world.phys.AABB(c).inflate(24, 14, 24));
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
        Sol.cmd(p, "execute in minecraft:overworld positioned " + spawnPos.getX() + " " + spawnPos.getY() + " " + spawnPos.getZ() + " run summon easy_npc:humanoid ~0.5 ~ ~0.5 " + nbt);
    }

    static boolean hasMeleeWeapon(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (!st.isEmpty() && (st.getItem() instanceof SwordItem || BuiltInRegistries.ITEM.getKey(st.getItem()).getPath().endsWith("longsword"))) {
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
            p.displayClientMessage(Component.translatable("solrpg.train.overworld_only"), true);
            return;
        }
        cleanup(p, lvl);

        Sol.cmd(p, "epicfight skill add @s guard epicfight:guard");
        readyLesson(p);
        if (!hasMeleeWeapon(p) && p.addTag("sol_kael_sword")) {
            p.getInventory().add(new ItemStack(itemOr("epicfight:iron_longsword", Items.IRON_SWORD)));
        }

        Vec3 dir = p.getLookAngle();
        Vec3 flat = new Vec3(dir.x, 0, dir.z);
        if (flat.lengthSqr() < 0.01) flat = new Vec3(0, 0, 1);
        flat = flat.normalize();
        BlockPos approx = BlockPos.containing(p.getX() + flat.x * 2, p.getY(), p.getZ() + flat.z * 2);
        BlockPos sp = lvl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, approx);
        if (Math.abs(sp.getY() - p.getY()) > 4) sp = p.blockPosition();

        Zombie trainer = EntityType.ZOMBIE.create(lvl);
        if (trainer == null) return;
        trainer.setBaby(false);
        trainer.setPersistenceRequired();
        trainer.addTag("sol_trainer");
        trainer.addTag("astra_npc");
        trainer.addTag("sol_tr_" + p.getUUID());
        trainer.setCustomName(Component.literal("§6Phân Thân Thầy Kael • " + p.getScoreboardName()));
        trainer.setCustomNameVisible(true);
        trainer.setNoAi(true);
        trainer.setSilent(true);
        trainer.setInvulnerable(true);
        trainer.moveTo(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, p.getYRot() + 180f, 0f);
        trainer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_helmet", Items.IRON_HELMET)));
        trainer.setItemSlot(EquipmentSlot.CHEST, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_chestplate", Items.IRON_CHESTPLATE)));
        trainer.setItemSlot(EquipmentSlot.LEGS, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_leggings", Items.IRON_LEGGINGS)));
        trainer.setItemSlot(EquipmentSlot.FEET, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_boots", Items.IRON_BOOTS)));
        trainer.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(itemOr("epicfight:iron_longsword", Items.IRON_SWORD)));
        for (EquipmentSlot slot : EquipmentSlot.values()) trainer.setDropChance(slot, 0.0f);
        trainer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 24000, 0, false, false));
        trainer.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 24000, 0, false, false));
        lvl.addFreshEntity(trainer);

        Session s = new Session();
        s.trainerId = trainer.getUUID();
        s.origin = sp;
        sessions.put(p.getUUID(), s);

        sendTitle(p, "§6BÀI 1/3 • ĐỠ ĐÒN", "§fNhìn thầy, giữ §e[Chuột Phải] §fđỡ 3 đòn");
        p.displayClientMessage(Component.translatable("solrpg.train.lesson1"), true);
    }

    static void advanceToStage2(ServerPlayer p, Session s) {
        
        s.stage = 2;
        Sol.cmd(p,"epicfight skill add @s dodge epicfight:step");
        readyLesson(p);
        Entity trainer=p.serverLevel().getEntity(s.trainerId);
        if(trainer!=null){
            settleFeet(trainer);
            s.pauseAt=trainer.position();
            trainer.setDeltaMovement(Vec3.ZERO);
        }
        s.progress = 0;
        s.resetAttack();
        s.debounce = 15;
        sendTitle(p, "§bBÀI 2/3 • LƯỚT", "§fGiữ hướng §e[WASD] §fvà bấm §e[Alt trái] §f3 lần");
        p.displayClientMessage(Component.translatable("solrpg.train.lesson2"), true);
    }

    static void advanceToStage3(ServerPlayer p, Session s) {
        s.stage = 3;
        s.progress = 0;
        s.resetAttack();
        s.debounce = 0;
        Entity ent = p.serverLevel().getEntity(s.trainerId);
        if (ent instanceof Zombie trainer) {
            trainer.setInvulnerable(false);
            var maxHp = trainer.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null) maxHp.setBaseValue(75.0);
            trainer.setHealth(75.0f);
        }
        sendTitle(p, "§cBÀI 3/3 • THỰC CHIẾN", "§fDùng Đỡ [Chuột Phải], Dash [Left Alt] và đánh bại Thầy Kael!");
        p.displayClientMessage(Component.translatable("solrpg.train.lesson3"), true);
    }

    static void tickServer(ServerTickEvent.Post e) {
        if (sessions.isEmpty()) return;
        MinecraftServer server = e.getServer();
        for (var entry : List.copyOf(sessions.entrySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(entry.getKey());
            Session s = entry.getValue();
            if (p == null || !p.isAlive() || !p.level().dimension().equals(Level.OVERWORLD)) {
                discardTrainer(server.overworld(), s.trainerId);
                sessions.remove(entry.getKey(), s);
                continue;
            }
            ServerLevel lvl = p.serverLevel();
            Entity ent = lvl.getEntity(s.trainerId);
            if (!(ent instanceof Zombie trainer) || !trainer.isAlive() || trainer.distanceToSqr(p) > 1296.0) {
                
                if (ent != null) ent.discard();
                sessions.remove(entry.getKey(), s);
                p.displayClientMessage(Component.translatable("solrpg.train.left_area"), true);
                continue;
            }
            if (s.debounce > 0) s.debounce--;
            trainer.clearFire();
            if(s.stage!=2 && trainer.getDeltaMovement().y<=.001)settleFeet(trainer);
            if(s.stage==2){
                trainer.setDeltaMovement(Vec3.ZERO);
                if(s.pauseAt!=null && trainer.position().distanceToSqr(s.pauseAt)>.0001)trainer.setPos(s.pauseAt);
                trackDash(p,s);
            }else attackTick(p, trainer, s);
            if (p.tickCount % 10 == 0) {
                String hint = switch (s.stage) {
                    case 1 -> "§6Đỡ " + s.progress + "/3 §f• " + (holdingGuard(p,trainer)?"§aĐang đỡ":"Cầm kiếm hoặc khiên • Giữ [Chuột Phải]");
                    case 2 -> "§bLướt " + s.progress + "/3 §f• [Left Alt] + [WASD]";
                    default -> "§cKael §f• " + (int)Math.ceil(trainer.getHealth()) + "/75 HP";
                };
                p.displayClientMessage(Component.literal(hint), true);
            }
        }
    }

    static boolean inArc(double forward, double side, boolean sweep) {
        if (forward <= 0 || forward*forward + side*side > 9) return false;
        return Math.abs(side) <= (sweep ? forward * 1.43 : .65);
    }

    private static void stepMove(Zombie m, double dx, double dz) {
        m.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(dx, 0, dz));
        if (m.horizontalCollision && m.onGround()) {
            double ox = m.getX(), oy = m.getY(), oz = m.getZ();
            m.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(0, 1.05, 0));
            m.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(dx, 0, dz));
            if (Math.hypot(m.getX() - ox, m.getZ() - oz) < 0.02) m.setPos(ox, oy, oz);
        }
        if (!m.onGround()) m.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(0, -0.45, 0));
    }

    static void attackTick(ServerPlayer p, Zombie trainer, Session s) {
        if (s.defenseCooldown > 0) s.defenseCooldown--;
        if (s.opening > 0) s.opening--;
        Vec3 delta = p.position().subtract(trainer.position()).multiply(1, 0, 1);
        // Keep both cuts of the combo on the same heading.
        boolean follow = s.stage == 3 && s.pattern == 3;
        if (s.impact == 0 && !follow && delta.lengthSqr() > .001)
            s.facing = delta.normalize();
        Vec3 dir = s.facing;
        float yaw = (float)Math.toDegrees(Math.atan2(-dir.x, dir.z));
        trainer.setYRot(yaw);
        trainer.setYHeadRot(yaw);
        trainer.setYBodyRot(yaw);
        if (s.impact > 0) {
            if (--s.impact != 0) return;
            boolean hit = inArc(delta.dot(dir), delta.x*dir.z - delta.z*dir.x, s.sweep)
                    && p.getBoundingBox().maxY > trainer.getY() + .65
                    && p.getY() < trainer.getY() + 1.85 && trainer.hasLineOfSight(p);
            s.finishCut();
            // Damage callbacks may reset the lesson.
            if(hit && s.stage==1){
                if(holdingGuard(p,trainer)){
                    // Pass sword impacts through Epic Fight's own GuardSkill and weapon motion registry.
                    if(p.isBlocking())countGuard(p,s);
                    else p.hurt(trainer.damageSources().mobAttack(trainer),1f);
                }
                else p.displayClientMessage(Component.translatable("solrpg.train.hold_guard"),true);
                return;
            }
            if (hit) p.hurt(trainer.damageSources().mobAttack(trainer), s.stage == 3 ? 3.3f : 1f);
            return;
        }
        if (s.rest > 0) s.rest--;
        if (!follow && delta.lengthSqr() > 2.55 * 2.55) {
            if (s.rest <= 20) {
                double speed = s.stage == 1 ? 0.16 : 0.21;
                stepMove(trainer, dir.x * speed, dir.z * speed);
            }
            return;
        }
        if (s.rest > 0 || dir.lengthSqr() == 0) return;
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(trainer, LivingEntityPatch.class);
        if (patch == null) return;
        s.sweep = s.counter || s.stage == 2 || (s.stage == 3 && (s.pattern & 1) != 0);
        // 21.17.3.1: transition + blade contact = .15+.20 or .10+.30 seconds.
        // Broadcast visuals only. Server AttackAnimation would also hit bystanders.
        int extra = follow ? 0 : s.stage == 3 ? 4 : 12;
        patch.playAnimationInClientSide(s.sweep ? Animations.LONGSWORD_AUTO2 : Animations.LONGSWORD_AUTO1, extra / 20f);
        s.impact = extra + (s.sweep ? 7 : 8);
    }

    static void defend(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent ev) {
        if (!(ev.getEntity() instanceof Zombie trainer) || !trainer.getTags().contains("sol_trainer")) return;
        if (!(ev.getSource().getEntity() instanceof ServerPlayer owner)) {
            ev.setCanceled(true);
            return;
        }
        Session s = sessions.get(owner.getUUID());
        if (s == null || s.stage != 3 || !trainer.getUUID().equals(s.trainerId)) {
            ev.setCanceled(true);
            return;
        }
        if (ev.getSource().getDirectEntity() != owner || ev.getAmount() <= 0) return;
        int gap = owner.tickCount - s.lastAttack;
        s.lastAttack = owner.tickCount;
        if (!s.canDefend() || !trainer.onGround() || !trainer.hasLineOfSight(owner)) return;
        Vec3 toward = owner.position().subtract(trainer.position()).multiply(1, 0, 1);
        if (toward.lengthSqr() > 12.25 || toward.normalize().dot(s.facing) < .5) return;
        boolean pressure = gap < 22;
        if (!pressure && trainer.getRandom().nextFloat() >= .35f) return;
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(trainer, LivingEntityPatch.class);
        if (patch == null) return;
        // Step away from close pressure only when the landing is clear and supported.
        Vec3 side = new Vec3(s.facing.z, 0, -s.facing.x);
        if (owner.getDeltaMovement().dot(side) > 0) side = side.scale(-1);
        var landing = trainer.getBoundingBox().move(side);
        boolean dodge = (pressure || toward.lengthSqr() < 3)
                && trainer.level().noCollision(trainer, landing.expandTowards(side.scale(-1)))
                && !trainer.level().noCollision(trainer, landing.move(0, -.25, 0));
        ev.setCanceled(true);
        s.defenseCooldown = 52;
        s.counter = true;
        s.rest = dodge ? 10 : 6;
        if (dodge) {
            stepMove(trainer, side.x * 1.15, side.z * 1.15);
            patch.playAnimationInClientSide(side.x * s.facing.z - side.z * s.facing.x > 0
                    ? Animations.BIPED_STEP_LEFT : Animations.BIPED_STEP_RIGHT, 0);
        } else {
            patch.playAnimationInClientSide(Animations.LONGSWORD_GUARD_HIT, 0);
            trainer.playSound(SoundEvents.SHIELD_BLOCK, .85f, 1.1f);
        }
    }

    static void onLivingDamagePre(LivingDamageEvent.Pre ev) {
        if(ev.getEntity().getTags().contains("sol_trainer")){
            if(!(ev.getSource().getEntity() instanceof ServerPlayer owner)){ev.setNewDamage(0);return;}
            Session match=sessions.get(owner.getUUID());
            if(match==null||match.stage!=3||!ev.getEntity().getUUID().equals(match.trainerId)){ev.setNewDamage(0);return;}
            return;
        }
        if (!(ev.getEntity() instanceof ServerPlayer p)) return;
        Entity src = ev.getSource().getEntity();
        if (src == null || !src.getTags().contains("sol_trainer")) return;
        Session s = sessions.get(p.getUUID());
        if (s == null || !src.getUUID().equals(s.trainerId)) {
            ev.setNewDamage(0.0f);
            return;
        }
        if (s.stage <= 2) {
            ev.setNewDamage(0.0f);
            if (s.stage == 1 && s.debounce <= 0) {
                p.displayClientMessage(Component.translatable("solrpg.train.hold_guard"), true);
            }
        } else if (p.getHealth() - ev.getNewDamage() <= 3.0f) {
            ev.setNewDamage(0.0f);
            p.setHealth(p.getMaxHealth());
            if (src instanceof Zombie trainer) {
                trainer.setHealth(75.0f);
                s.resetAttack();
                Vec3 away = trainer.position().subtract(p.position());
                if (away.lengthSqr() > 0.01) {
                    away = away.normalize();
                    stepMove(trainer, away.x * 2.6, away.z * 2.6);
                }
            }
            p.displayClientMessage(Component.translatable("solrpg.train.well_done"), true);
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
            Sol.cmd(p,"epicfight skill add @s dodge epicfight:step");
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
        if (s != null){discardTrainer(lvl, s.trainerId);}
    }
}
