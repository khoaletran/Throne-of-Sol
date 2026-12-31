package sol.magic;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.network.PacketDistributor;

public final class CutSpaceServer {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final List<ActiveCast> ACTIVE_CASTS = new ArrayList<>();
    // Passive: Vết Rách Nông — casterUUID -> (targetUUID -> lastGameTime)
    private static final Map<UUID, Map<UUID, Long>> SHALLOW_CUT_USED = new HashMap<>();

    public static void reset() {
        ACTIVE_CASTS.clear();
        SHALLOW_CUT_USED.clear();
    }

    private static final float SKILL2_DAMAGE = 13.0f;
    private static final float SKILL3_DAMAGE = 18.0f;
    private static final float SKILL4_DAMAGE = 13.5f;

    private static final int SKILL5_MAX_TICKS = 180;
    private static final float SKILL5_RADIUS = 20.0f; // Ø40 gameplay
    private static final float SKILL5_VISUAL_RADIUS = 24.0f; // Ø48 outer fx

    private record DropPoint(double x, double startY, double endY, double z, int fireTick, boolean fired) {
        DropPoint withFired() { return new DropPoint(x, startY, endY, z, fireTick, true); }
    }

    private static final class ActiveCast {
        final int castId;
        final MagicDamage damage=new MagicDamage();
        final UUID casterId;
        final ServerLevel level;
        final int skillIndex; // 1..5
        final Vec3 origin;
        final Vec3 forward;
        final Vec3 right;
        final float range;
        final float gameplayWidth;
        final float visualWidth;
        final float heightHalf;
        final int durationTicks;
        final long seed;
        final Set<UUID> hitTargets = new HashSet<>();
        final Map<UUID, Integer> multiHitCount = new HashMap<>();
        final Map<UUID, Integer> multiHitLastTick = new HashMap<>();
        final List<DropPoint> drops = new ArrayList<>();
        int age = 0;
        boolean wallFxSent = false;
        boolean stopped = false;

        ActiveCast(int castId, UUID casterId, ServerLevel level, int skillIndex,
                   Vec3 origin, Vec3 forward, Vec3 right,
                   float range, float gameplayWidth, float visualWidth, float heightHalf,
                   int durationTicks, long seed) {
            this.castId = castId;
            this.casterId = casterId;
            this.level = level;
            this.skillIndex = skillIndex;
            this.origin = origin;
            this.forward = forward;
            this.right = right;
            this.range = range;
            this.gameplayWidth = gameplayWidth;
            this.visualWidth = visualWidth;
            this.heightHalf = heightHalf;
            this.durationTicks = durationTicks;
            this.seed = seed;
        }
    }

    public static Vec3 horizontalForward(ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        double hx = look.x, hz = look.z;
        double len = Math.hypot(hx, hz);
        if (len < 1.0e-4) {
            double yawRad = Math.toRadians(p.getYRot());
            return new Vec3(-Math.sin(yawRad), 0.0, Math.cos(yawRad));
        }
        return new Vec3(hx / len, 0.0, hz / len);
    }

    private static Vec3 horizontalRight(Vec3 forward) {
        return new Vec3(-forward.z, 0.0, forward.x);
    }

    private static float clipRange(ServerLevel level, Vec3 start, Vec3 dir, float maxDist) {
        Vec3 end = start.add(dir.scale(maxDist));
        BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        if (hit.getType() == HitResult.Type.BLOCK) {
            return (float) start.distanceTo(hit.getLocation());
        }
        return maxDist;
    }

    private static boolean hasClearLine(ServerLevel level, Vec3 from, Vec3 to) {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS;
    }

    private static boolean isValidTarget(ServerPlayer caster, Entity e) {
        if (MagicDamage.isAlly(caster, e)) return false;
        if (!(e instanceof LivingEntity le)) return false;
        if (!le.isAlive() || le.isSpectator()) return false;
        if (le.getUUID().equals(caster.getUUID())) return false;
        if (le instanceof TamableAnimal ta && caster.getUUID().equals(ta.getOwnerUUID())) return false;
        if (le instanceof ServerPlayer sp && sp.isCreative()) return false;
        return true;
    }

    private static void broadcastVfx(ServerLevel level, Vec3 pos, SolMagicNet.CutVfxPayload payload) {
        PacketDistributor.sendToPlayersNear(level, null, pos.x, pos.y, pos.z, 96.0, payload);
    }

    private static void broadcastHitFx(ServerLevel level, byte kind, Vec3 pos, Vec3 normal) {
        SolMagicNet.CutHitFxPayload fx = new SolMagicNet.CutHitFxPayload(
            kind, pos.x, pos.y, pos.z, (float) normal.x, (float) normal.y, (float) normal.z
        );
        PacketDistributor.sendToPlayersNear(level, null, pos.x, pos.y, pos.z, 64.0, fx);
    }

    private static void broadcastStop(ServerLevel level, Vec3 pos, int castId) {
        PacketDistributor.sendToPlayersNear(level, null, pos.x, pos.y, pos.z, 96.0, new SolMagicNet.CutStopPayload(castId));
    }

    public static void onEntityDeath(UUID targetId) {
        for (Map<UUID, Long> m : SHALLOW_CUT_USED.values()) {
            m.remove(targetId);
        }
    }

    public static boolean hasActiveCast(ServerPlayer p) {
        UUID id = p.getUUID();
        for (ActiveCast c : ACTIVE_CASTS) {
            if (!c.stopped && c.casterId.equals(id)) return true;
        }
        return false;
    }

    public static void cancelPlayer(ServerPlayer p) {
        UUID id = p.getUUID();
        SHALLOW_CUT_USED.remove(id);
        Iterator<ActiveCast> it = ACTIVE_CASTS.iterator();
        while (it.hasNext()) {
            ActiveCast c = it.next();
            if (c.casterId.equals(id)) {
                c.stopped = true;
                broadcastStop(c.level, c.origin, c.castId);
                it.remove();
            }
        }
    }

    static boolean domainActive(ServerPlayer p){
        return ACTIVE_CASTS.stream().anyMatch(c->c.casterId.equals(p.getUUID())&&c.skillIndex==5&&!c.stopped);
    }
    public static boolean activate(ServerPlayer p, SolMagicRegistry.SkillSpec spec, int slot, Vec3 anchor) {
        ServerLevel level = p.serverLevel();
        int skillIndex = slot + 1;

        // Re-pressing Skill 5 (Đoạn Giới) while active cancels it cleanly (no finisher)
        if (skillIndex == 5) {
            boolean cancelled = false;
            Iterator<ActiveCast> it = ACTIVE_CASTS.iterator();
            while (it.hasNext()) {
                ActiveCast c = it.next();
                if (c.casterId.equals(p.getUUID()) && c.skillIndex == 5) {
                    c.stopped = true;
                    broadcastStop(c.level, c.origin, c.castId);
                    it.remove();
                    cancelled = true;
                }
            }
            if (cancelled) {
                p.displayClientMessage(Component.translatable("solrpg.magic.cut.recalled"), true);
                System.out.println("[SOL CutSpace] Skill 5 CANCELLED by player " + p.getScoreboardName());
                return true;
            }
        }

        if (SolPlayerMagic.cooldownLeft(p, slot) > 0) return false;
        Vec3 end = null;
        if (skillIndex == 1) {
            if (anchor == null || p.getEyePosition().distanceToSqr(anchor) > 18.01*18.01) return false;
            end = ChargeSystem.cutPoint(p, 1, anchor);
            if (anchor.distanceToSqr(end) < .04 || !hasClearLine(level,p.getEyePosition(),anchor)
                || !hasClearLine(level,p.getEyePosition(),end)) {
                SolPlayerMagic.fail(p,"Kéo đường dài hơn và tránh vật cản");
                return false;
            }
        }
        float upfront = spec.manaCost();
        if (!SolPlayerMagic.consumeMana(p, upfront)) {
            return false;
        }
        SolPlayerMagic.startCooldown(p, slot, spec.cooldownTicks());

        Vec3 horizontal=horizontalForward(p);
        Vec3 forward=skillIndex<=3?p.getLookAngle().normalize():horizontal;
        Vec3 right=horizontalRight(horizontal);
        Vec3 eyeOrigin=p.getEyePosition();
        int castId = NEXT_ID.getAndIncrement();
        long seed = level.getRandom().nextLong();

        switch (skillIndex) {
            case 1 -> cutSegment(p, level, castId, anchor, end, seed);
            case 2 -> launchSkill2(p, level, castId, eyeOrigin, forward, right, seed);
            case 3 -> launchSkill3(p, level, castId, eyeOrigin, forward, right, seed);
            case 4 -> launchSkill4(p, level, castId, forward, right, seed);
            case 5 -> launchSkill5(p, level, castId, forward, right, seed);
            default -> { return false; }
        }
        return true;
    }

    private static void cutSegment(ServerPlayer p, ServerLevel level, int castId, Vec3 a, Vec3 b, long seed) {
        TempTerrainManager.incision(p,a,b);
        var obstruction=level.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        if(obstruction.getType()==HitResult.Type.BLOCK)b=obstruction.getLocation();
        Vec3 mid=a.lerp(b,.5), axis=b.subtract(a).normalize();
        float length=(float)a.distanceTo(b);
        MagicDamage damage=new MagicDamage();
        level.playSound(null,mid.x,mid.y,mid.z,SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,1f,1.55f);
        broadcastVfx(level,mid,new SolMagicNet.CutVfxPayload(castId,(byte)1,
            mid.x,mid.y,mid.z,0,0,0,(float)axis.x,(float)axis.y,(float)axis.z,
            0,length,length,.35f,9,seed,""));
        for(LivingEntity target:MagicDamage.targets(level,new AABB(a,b).inflate(.35),e->isValidTarget(p,e))){
            Vec3 center=MagicDamage.contact(target,a,b,.35);
            if(center==null)continue;
            if(!hasClearLine(level,p.getEyePosition(),center))continue;
            float dmg=1;
            // Passive: Vết Rách Nông — Skill 1 only, full HP target, once per target per combat
            if (target.getHealth() >= target.getMaxHealth() - 0.01f) {
                long now = level.getGameTime();
                Map<UUID, Long> used = SHALLOW_CUT_USED.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
                Long lastTime = used.get(target.getUUID());
                if (lastTime == null || now - lastTime > 300L) {
                    dmg *= 1.08f;
                    used.put(target.getUUID(), now);
                    System.out.printf("[SOL CutSpace] Passive Vết Rách Nông +8%% triggered on %s%n", target.getName().getString());
                }
            }

            if(damage.pulse(p,target,1,dmg))
                broadcastHitFx(level,SolMagicNet.CutHitFxPayload.KIND_COLD_SPARK,center,axis);
        }
    }

    private static void launchSkill2(ServerPlayer p, ServerLevel level, int castId,
                                     Vec3 origin, Vec3 forward, Vec3 right, long seed) {
        float actualRange = clipRange(level, origin, forward, 18.0f);
        ActiveCast c = new ActiveCast(castId, p.getUUID(), level, 2, origin, forward, right,
            actualRange, 8.0f, 8.4f, 2.0f, 13, seed);
        ACTIVE_CASTS.add(c);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.1f, 1.25f);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.95f, 1.75f);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.35f, 1.8f);
        broadcastVfx(level, origin, new SolMagicNet.CutVfxPayload(
            castId, (byte) 2,
            origin.x, origin.y, origin.z,
            (float) forward.x, (float) forward.y, (float) forward.z,
            (float) right.x, (float) right.y, (float) right.z,
            actualRange, 8.0f, 8.4f, 4.0f, 13, seed, ""
        ));
        System.out.printf("[SOL CutSpace] S2 Phân Tuyến (X) cast=%d origin=(%.2f,%.2f,%.2f) fwd=(%.2f,%.2f,%.2f) range=%.2f%n",
            castId, origin.x, origin.y, origin.z, forward.x, forward.y, forward.z, actualRange);
    }

    private static void launchSkill3(ServerPlayer p, ServerLevel level, int castId,
                                     Vec3 origin, Vec3 forward, Vec3 right, long seed) {
        float actualRange = clipRange(level, origin, forward, 28.0f);
        // Gameplay width 25.0 (within spec 24-26), visual width 42.0 (separate!)
        ActiveCast c = new ActiveCast(castId, p.getUUID(), level, 3, origin, forward, right,
            actualRange, 25.0f, 42.0f, 0.85f, 18, seed);
        ACTIVE_CASTS.add(c);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.8f, 1.65f);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.38f, 1.45f);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.4f, 1.3f);
        broadcastVfx(level, origin, new SolMagicNet.CutVfxPayload(
            castId, (byte) 3,
            origin.x, origin.y, origin.z,
            (float) forward.x, (float) forward.y, (float) forward.z,
            (float) right.x, (float) right.y, (float) right.z,
            actualRange, 25.0f, 42.0f, 0.85f, 18, seed, ""
        ));
        System.out.printf("[SOL CutSpace] S3 Khe Gãy cast=%d origin=(%.2f,%.2f,%.2f) fwd=(%.2f,%.2f,%.2f) range=%.2f hitW=25 visW=42%n",
            castId, origin.x, origin.y, origin.z, forward.x, forward.y, forward.z, actualRange);
    }

    private static void launchSkill4(ServerPlayer p, ServerLevel level, int castId,
                                     Vec3 forward, Vec3 right, long seed) {
        Vec3 eye = p.getEyePosition();
        Vec3 aimEnd = eye.add(p.getLookAngle().scale(24.0));
        BlockHitResult aimHit = level.clip(new ClipContext(eye, aimEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 center = (aimHit.getType() == HitResult.Type.BLOCK)
            ? aimHit.getLocation()
            : p.position().add(forward.scale(14.0));

        // Clamp horizontal distance from caster to max 24
        double dx = center.x - p.getX(), dz = center.z - p.getZ();
        double dist = Math.hypot(dx, dz);
        if (dist > 24.0) {
            center = new Vec3(p.getX() + dx / dist * 24.0, center.y, p.getZ() + dz / dist * 24.0);
        }

        Random rng = new Random(seed);
        int count = 5 + ChargeSystem.tier();
        ActiveCast c = new ActiveCast(castId, p.getUUID(), level, 4, center, forward, right,
            9.0f, 18.0f, 22.0f, 0.0f, 8 + count * 3 + 10, seed);

        // Crowd-clear identity: distribute drops across distinct enemies in Ø18 (max 2 per enemy)
        final Vec3 webCenter = center;
        var pack = MagicDamage.targets(level, new AABB(webCenter, webCenter).inflate(9.0, 5.0, 9.0),
            e -> isValidTarget(p, e) && MagicDamage.horizontalSq(e, webCenter) <= 81.0);
        pack.sort(Comparator.comparingDouble(e -> MagicDamage.horizontalSq(e, webCenter)));
        var assigned = new HashMap<UUID, Integer>();

        StringBuilder extra = new StringBuilder();
        for (int i = 0; i < count; i++) {
            double px, pz;
            LivingEntity chosen = null;
            if (!pack.isEmpty()) {
                for (int pass = 0; pass < pack.size(); pass++) {
                    var cand = pack.get((i + pass) % pack.size());
                    if (assigned.getOrDefault(cand.getUUID(), 0) < 2) {
                        chosen = cand;
                        assigned.put(cand.getUUID(), assigned.getOrDefault(cand.getUUID(), 0) + 1);
                        break;
                    }
                }
            }
            if (chosen != null) {
                px = chosen.getX() + (rng.nextDouble() - 0.5) * 0.6;
                pz = chosen.getZ() + (rng.nextDouble() - 0.5) * 0.6;
            } else {
                double ang = (Math.PI * 2.0 * i / count) + (rng.nextDouble() - 0.5) * 0.45;
                double rad = i == 0 ? 0 : 2.0 + rng.nextDouble() * 6.5; // inside Ø18 (r=9)
                px = center.x + Math.cos(ang) * rad;
                pz = center.z + Math.sin(ang) * rad;
            }

            // Find ground Y downward from center.y + 6
            BlockHitResult down = level.clip(new ClipContext(
                new Vec3(px, center.y + 6.0, pz),
                new Vec3(px, center.y - 10.0, pz),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()
            ));
            double endY = (down.getType() == HitResult.Type.BLOCK) ? down.getLocation().y + 0.05 : center.y;

            // Clamp startY strictly under any ceiling/roof (max +14 above endY)
            BlockHitResult up = level.clip(new ClipContext(
                new Vec3(px, endY + 0.5, pz),
                new Vec3(px, endY + 14.0, pz),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()
            ));
            double startY = (up.getType() == HitResult.Type.BLOCK) ? up.getLocation().y - 0.15 : endY + 14.0;
            startY = Math.max(endY, startY);

            int fireTick = 8 + i * 3;
            c.drops.add(new DropPoint(px, startY, endY, pz, fireTick, false));
            if (i > 0) extra.append(';');
            extra.append(String.format(Locale.ROOT, "%.2f,%.2f,%.2f,%.2f,%d", px, startY, endY, pz, fireTick));
        }
        ACTIVE_CASTS.add(c);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.PLAYERS, 0.8f, 0.7f);
        broadcastVfx(level, center, new SolMagicNet.CutVfxPayload(
            castId, (byte) 4,
            center.x, center.y, center.z,
            (float) forward.x, 0f, (float) forward.z,
            (float) right.x, 0f, (float) right.z,
            11.0f, 22.0f, 22.0f, 14.0f, c.durationTicks, seed, extra.toString()
        ));
        System.out.printf("[SOL CutSpace] S4 Thiên La Trảm cast=%d center=(%.2f,%.2f,%.2f) drops=%d%n",
            castId, center.x, center.y, center.z, count);
    }

    private static void launchSkill5(ServerPlayer p, ServerLevel level, int castId,
                                     Vec3 forward, Vec3 right, long seed) {
        Vec3 center = p.position();
        ActiveCast c = new ActiveCast(castId, p.getUUID(), level, 5, center, forward, right,
            SKILL5_RADIUS, SKILL5_RADIUS * 2f, SKILL5_VISUAL_RADIUS * 2f, 12.0f, SKILL5_MAX_TICKS, seed);
        ACTIVE_CASTS.add(c);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.75f, 0.55f);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.45f, 0.65f);
        broadcastVfx(level, center, new SolMagicNet.CutVfxPayload(
            castId, (byte) 5,
            center.x, center.y, center.z,
            (float) forward.x, 0f, (float) forward.z,
            (float) right.x, 0f, (float) right.z,
            SKILL5_RADIUS, SKILL5_RADIUS * 2f, SKILL5_VISUAL_RADIUS * 2f, 12.0f, SKILL5_MAX_TICKS, seed, ""
        ));
        System.out.printf("[SOL CutSpace] S5 Đoạn Giới OPEN cast=%d center=(%.2f,%.2f,%.2f) rHit=%.1f rVis=%.1f%n",
            castId, center.x, center.y, center.z, SKILL5_RADIUS, SKILL5_VISUAL_RADIUS);
    }

    public static void serverTick(MinecraftServer server) {
        if (ACTIVE_CASTS.isEmpty()) return;
        for (ActiveCast c : List.copyOf(ACTIVE_CASTS)) {
            if (c.stopped) {
                ACTIVE_CASTS.remove(c);
                continue;
            }
            ServerPlayer caster = server.getPlayerList().getPlayer(c.casterId);
            if (caster == null || !caster.isAlive() || caster.serverLevel() != c.level || !"sol_cat_khong_gian".equals(SolPlayerMagic.getPowerId(caster))) {
                c.stopped = true;
                broadcastStop(c.level, c.origin, c.castId);
                ACTIVE_CASTS.remove(c);
                continue;
            }

            c.age++;
            boolean keep = switch (c.skillIndex) {
                case 2, 3 -> tickHorizontalSlash(caster, c);
                case 4 -> tickWeb(caster, c);
                case 5 -> tickDomain(caster, c);
                default -> false;
            };
            if (!keep) {
                if (c.skillIndex == 5) {
                    broadcastStop(c.level, c.origin, c.castId);
                    System.out.printf("[SOL CutSpace] S5 Đoạn Giới END cast=%d age=%d (no finisher)%n", c.castId, c.age);
                }
                ACTIVE_CASTS.remove(c);
            }
        }
    }

    private static boolean tickHorizontalSlash(ServerPlayer caster, ActiveCast c) {
        if (c.age > c.durationTicks) return false;
        double progress = Math.min(1.0, (double) c.age / c.durationTicks);
        double travel = progress * c.range;
        Vec3 currCenter = c.origin.add(c.forward.scale(travel));
        double halfW = c.gameplayWidth * 0.5;

        Vec3 up=c.right.cross(c.forward).normalize();
        // Sweep both ends of the blade over this tick, including pitched and vertical casts.
        Vec3 previous=c.origin.add(c.forward.scale(Math.max(0,travel-c.range/(double)c.durationTicks)));
        double hh=c.heightHalf+.35;
        AABB box=new AABB(previous,currCenter).inflate(
            Math.abs(c.right.x)*halfW+Math.abs(up.x)*hh+1,
            Math.abs(up.y)*hh+1,
            Math.abs(c.right.z)*halfW+Math.abs(up.z)*hh+1);
        float baseDmg = (c.skillIndex == 2) ? SKILL2_DAMAGE : SKILL3_DAMAGE;
        byte fxKind = (c.skillIndex == 2) ? SolMagicNet.CutHitFxPayload.KIND_RED_SPARK
            : SolMagicNet.CutHitFxPayload.KIND_STONE_DUST;

        for (LivingEntity target : MagicDamage.targets(c.level, box, e -> isValidTarget(caster, e))) {
            if (c.hitTargets.contains(target.getUUID())) continue;

            // Project target center onto (forward, right, up) relative to origin
            for(AABB bounds:MagicDamage.boxes(target)){
            Vec3 rel = bounds.getCenter().subtract(c.origin);
            double alongFwd = rel.dot(c.forward);
            double alongRight = rel.dot(c.right);

            double depth=(Math.abs(c.forward.x)*bounds.getXsize()+Math.abs(c.forward.y)*bounds.getYsize()+Math.abs(c.forward.z)*bounds.getZsize())*.5;
            if(alongFwd < -depth || alongFwd>travel+depth)continue;
            if (Math.abs(alongRight) > halfW + (Math.abs(c.right.x)*bounds.getXsize()+Math.abs(c.right.y)*bounds.getYsize()+Math.abs(c.right.z)*bounds.getZsize())*.5) continue;

            // Check 3D perpendicular distance from the slash plane
            double alongUp = rel.dot(up);
            double extent=(Math.abs(up.x)*bounds.getXsize()+Math.abs(up.y)*bounds.getYsize()+Math.abs(up.z)*bounds.getZsize())*.5;
            if(Math.abs(alongUp)>hh+extent)continue;

            // LOS occlusion check from caster slice plane center
            Vec3 rayFrom = c.origin.add(c.forward.scale(Math.clamp(alongFwd,0,Math.max(0,travel-.01))));
            if (!hasClearLine(c.level, rayFrom, bounds.getCenter())) continue;

            // Single hit guaranteed per target per cast (even at X intersection of Skill 2!)
            c.hitTargets.add(target.getUUID());
            float dmg = baseDmg;

            c.damage.pulse(caster,target,c.skillIndex,1f);
            broadcastHitFx(c.level, fxKind, bounds.getCenter(), c.forward.scale(-1));
            System.out.printf("[SOL CutSpace] S%d HIT cast=%d target=%s dmg=%.2f travel=%.2f y=%.2f%n",
                c.skillIndex, c.castId, target.getName().getString(), dmg, alongFwd, c.origin.y);
            break;
            }
        }

        if (!c.wallFxSent && c.age >= c.durationTicks) {
            c.wallFxSent = true;
            Vec3 endPos = c.origin.add(c.forward.scale(c.range));
            if (!hasClearLine(c.level, c.origin.add(c.forward.scale(Math.max(0.0, c.range - 0.6))), endPos.add(c.forward.scale(0.35)))) {
                broadcastHitFx(c.level, SolMagicNet.CutHitFxPayload.KIND_STONE_DUST, endPos, c.forward.scale(-1));
            }
        }
        return c.age < c.durationTicks;
    }

    private static boolean tickWeb(ServerPlayer caster, ActiveCast c) {
        boolean anyPending = false;
        for (int i = 0; i < c.drops.size(); i++) {
            DropPoint dp = c.drops.get(i);
            if (dp.fired) continue;
            if (c.age >= dp.fireTick) {
                c.drops.set(i, dp.withFired());
                c.level.playSound(null, dp.x, dp.endY, dp.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.7f, 1.55f);
                AABB hitBox = new AABB(dp.x - 1.6, dp.endY - 0.5, dp.z - 1.6, dp.x + 1.6, dp.startY + 0.5, dp.z + 1.6);
                Vec3 impactPos = new Vec3(dp.x, dp.endY + 0.25, dp.z);
                broadcastHitFx(c.level, SolMagicNet.CutHitFxPayload.KIND_STONE_DUST, impactPos, new Vec3(0, 1, 0));

                for (LivingEntity target : MagicDamage.targets(c.level, hitBox, e -> isValidTarget(caster, e))) {
                    int cnt = c.multiHitCount.getOrDefault(target.getUUID(), 0);
                    int last = c.multiHitLastTick.getOrDefault(target.getUUID(), -99);
                    if (cnt >= 2 || c.age - last < 4 || !hasClearLine(c.level, caster.getEyePosition(), target.getBoundingBox().getCenter())) continue;
                    c.multiHitCount.put(target.getUUID(), cnt + 1);
                    c.multiHitLastTick.put(target.getUUID(), c.age);
                    if (c.damage.pulseShare(caster, target, 4, 0.45f)) SolMagicNet.hit(caster, target);
                    broadcastHitFx(c.level, SolMagicNet.CutHitFxPayload.KIND_RED_SPARK, target.getBoundingBox().getCenter(), new Vec3(0, 1, 0));
                    System.out.printf("[SOL CutSpace] S4 HIT cast=%d drop=%d target=%s (count=%d)%n",
                        c.castId, i, target.getName().getString(), cnt + 1);
                }
            } else {
                anyPending = true;
            }
        }
        return anyPending || c.age < c.durationTicks;
    }

    // Same 18 staggered strokes on the server and at every graphics preset.
    record Stroke(Vec3 start,Vec3 end) {}
    static final int LANES=18;
    static float strokeWidth(int lane){return lane%3==2?.092f:lane%3==0?.23f:.29f;}
    static Stroke stroke(Vec3 center,long seed,int lane,int cycle){
        var rng=new java.util.Random(seed+lane*0x9E3779B97F4A7C15L+cycle*0x632BE59BD9B4E019L);
        double a=rng.nextDouble()*Math.PI*2;
        Vec3 along=new Vec3(Math.cos(a),0,Math.sin(a));
        double offset=(lane%6-2.5)*5.6+(rng.nextDouble()-.5)*4;
        double half=Math.sqrt(SKILL5_RADIUS*SKILL5_RADIUS-offset*offset);
        Vec3 mid=center.add(-along.z*offset,.85+rng.nextDouble()*.85,along.x*offset);
        Vec3 span=along.scale(half).add(0,(rng.nextDouble()-.5)*2.6,0);
        return new Stroke(mid.subtract(span),mid.add(span));
    }

    private static boolean tickDomain(ServerPlayer caster,ActiveCast c){
        if(c.age>=c.durationTicks||caster.position().subtract(c.origin).horizontalDistance()>SKILL5_RADIUS)return false;
        if(c.age<6)return true;
        if(c.age%10==6)c.level.playSound(null,c.origin.x,c.origin.y+2,c.origin.z,SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,.7f,1.2f);
        for(int i=0;i<LANES;i++){
            int elapsed=c.age-6-i%10;
            if(elapsed<0||elapsed%10!=0)continue;
            var line=stroke(c.origin,c.seed,i,elapsed/10);
            var zone=new AABB(line.start(),line.end()).inflate(.7);
            for(var target:MagicDamage.targets(c.level,zone,e->isValidTarget(caster,e))){
                if(MagicDamage.horizontalSq(target,c.origin)>SKILL5_RADIUS*SKILL5_RADIUS)continue;
                var contact=MagicDamage.contact(target,line.start(),line.end(),strokeWidth(i));
                if(contact==null)continue;
                Vec3 at=contact;
                if(!hasClearLine(c.level,c.origin.add(0,1.8,0),at))continue;
                if(c.damage.pulse(caster,target,5,1f/LANES)){
                    SolMagicNet.hit(caster,target);
                    broadcastHitFx(c.level,SolMagicNet.CutHitFxPayload.KIND_RED_SPARK,at,line.end().subtract(line.start()).normalize());
                }
            }
        }
        return true;
    }
}
