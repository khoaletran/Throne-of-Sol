package sol.magic;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Full server-authoritative Trọng Lực (Gravity) power:
 *  - Passive Trọng Tâm: -25% upward knockback while grounded (never affects fall damage / boss locks).
 *  - S1 Áp Trọng (Lv0, range 16, Ø6): slams targets down + Slowness II.
 *  - S2 Kéo Tâm (Lv6, range 20, Ø14): 30t singularity pull.
 *  - S3 Bước Nhẹ (Lv11, leap trail 9, NO AoE): forward-upward leap + brief light gravity.
 *  - S4 Đảo Trọng (Lv20, Ø22): lift then outward slam.
 *  - S5 Thiên Thạch Giáng (Lv28, R10–22 gameplay / temporary crater).
 */
public final class GravityServer {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(10000);
    private static final List<ActiveGrav> ACTIVE = new ArrayList<>();

    private static final class ActiveGrav {
        final int castId;
        final UUID casterId;
        final ServerLevel level;
        final int skillIndex; // 1..5
        final Vec3 center;
        final double startY;
        final int tier=ChargeSystem.tier(); final MagicDamage damage=new MagicDamage();
        final double radius;
        final int durationTicks;
        int age = 0;
        boolean impacted = false;

        ActiveGrav(int castId, UUID casterId, ServerLevel level, int skillIndex,
                   Vec3 center, double startY, double radius, int durationTicks) {
            this.castId = castId; this.casterId = casterId; this.level = level;
            this.skillIndex = skillIndex; this.center = center; this.startY = startY;
            this.radius = radius; this.durationTicks = durationTicks;
        }
    }

    public static void install() {
        NeoForge.EVENT_BUS.addListener((LivingKnockBackEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p && p.onGround()
                && "sol_trong_luc".equals(SolPlayerMagic.getPowerId(p))) {
                // Passive Trọng Tâm: -25% vertical push while grounded
                ev.setStrength(ev.getStrength() * 0.75f);
            }
        });
    }

    public static boolean hasActiveCast(ServerPlayer p) {
        for (ActiveGrav g : ACTIVE) if (g.casterId.equals(p.getUUID())) return true;
        return false;
    }

    private record Platform(ServerLevel level, boolean hadMayfly){}
    private static final Map<UUID,Platform> platforms=new HashMap<>();
    private static void land(ServerPlayer p){
        Platform base=platforms.remove(p.getUUID());
        if(base!=null){
            SolPlayerMagic.setGravityFlight(p, false);
            p.getAbilities().setFlyingSpeed(0.05f);
            if(!p.isCreative()&&!p.isSpectator()){
                p.getAbilities().mayfly=base.hadMayfly();
                p.getAbilities().flying=false;
            }
            p.onUpdateAbilities();
            p.setPose(net.minecraft.world.entity.Pose.STANDING);
            SolPlayerMagic.startCooldown(p, 2, 120);
            p.fallDistance=0;
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,50,0,true,false));
        }
    }
    public static void onLogin(ServerPlayer p) {
        if (SolPlayerMagic.consumeStaleGravityFlight(p) && !platforms.containsKey(p.getUUID())) {
            p.getAbilities().setFlyingSpeed(0.05f);
            if (!p.isCreative() && !p.isSpectator()) {
                p.getAbilities().mayfly = false;
                p.getAbilities().flying = false;
            }
            p.onUpdateAbilities();
        }
    }

    public static void cancelPlayer(ServerPlayer p) {
        land(p);
        ACTIVE.removeIf(g -> g.casterId.equals(p.getUUID()));
    }

    private static boolean validTarget(ServerPlayer caster, Entity e) {
        if (MagicDamage.isAlly(caster, e)) return false;
        if (!(e instanceof LivingEntity le) || !le.isAlive() || le.isSpectator()) return false;
        if (le.getUUID().equals(caster.getUUID())) return false;
        if (le instanceof TamableAnimal ta && caster.getUUID().equals(ta.getOwnerUUID())) return false;
        if (le instanceof ServerPlayer sp && sp.isCreative()) return false;
        return true;
    }

    private static void broadcast(ServerLevel level, Vec3 pos, int castId, int skillIndex, double startY, float rHit, float rVis, int dur) {
        PacketDistributor.sendToPlayersNear(level, null, pos.x, pos.y, pos.z, 96.0,
            new SolMagicNet.GravityVfxPayload(castId, (byte) skillIndex, pos.x, pos.y, pos.z, (float) startY, rHit, rVis, dur, level.getRandom().nextLong()));
    }

    static boolean airborne(ServerPlayer p){return platforms.containsKey(p.getUUID());}
    public static boolean activate(ServerPlayer p, SolMagicRegistry.SkillSpec spec, int slot) {
        if(slot==2&&platforms.containsKey(p.getUUID())){land(p);return true;}
        if (SolPlayerMagic.cooldownLeft(p, slot) > 0) return false;
        int range = switch(slot){case 0 -> 16; case 1 -> 20; case 4 -> 28; default -> 0;};
        Vec3 ground = slot == 2 ? null : NaturalPowersServer.groundPoint(p,range);
        if (slot != 2 && ground == null) return false;
        if (!SolPlayerMagic.consumeMana(p, spec.manaCost())) return false;
        if (slot != 2) SolPlayerMagic.startCooldown(p, slot, spec.cooldownTicks());

        ServerLevel level = p.serverLevel();
        int skillIndex = slot + 1;
        int castId = NEXT_ID.getAndIncrement();

        switch (skillIndex) {
            case 1 -> { // Áp Trọng — Ø6 slam at aim point (range 16)
                Vec3 c = ground;
                level.playSound(null, c.x, c.y, c.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7f, 0.55f);
                broadcast(level, c, castId, 1, c.y + 5.0, 3.0f, 3.8f, 22);
                AABB box = new AABB(c.x - 3.0, c.y - 2.0, c.z - 3.0, c.x + 3.0, c.y + 4.0, c.z + 3.0);
                for (LivingEntity le : MagicDamage.targets(level, box, e -> validTarget(p, e))) {
                    if(new MagicDamage().pulse(p,le,1,1)) SolMagicNet.hit(p,le);
                    le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                    if(ChargeSystem.tier()==3)le.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,12,4));
                    le.setDeltaMovement(le.getDeltaMovement().x * 0.4, -0.75, le.getDeltaMovement().z * 0.4);
                    le.hurtMarked = true;
                }
                System.out.printf("[SOL Gravity] S1 Áp Trọng cast=%d center=(%.1f,%.1f,%.1f)%n", castId, c.x, c.y, c.z);
            }
            case 2 -> { // Kéo Tâm — Ø14 pull singularity (range 20)
                Vec3 c = ground;
                level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.85f, 0.52f);
                level.playSound(null, c.x, c.y, c.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.55f, 0.6f);
                ACTIVE.add(new ActiveGrav(castId, p.getUUID(), level, 2, c, c.y, 3+2*ChargeSystem.tier(), 30));
                broadcast(level, c, castId, 2, c.y, 3+2*ChargeSystem.tier(), 3+2*ChargeSystem.tier(), 28);
                System.out.printf("[SOL Gravity] S2 Kéo Tâm cast=%d center=(%.1f,%.1f,%.1f) r=7%n", castId, c.x, c.y, c.z);
            }
            case 3 -> { // Bước Nhẹ — Fujitora floating rock platform flight (ON/OFF)
                boolean hadMayfly = p.getAbilities().mayfly;
                platforms.put(p.getUUID(), new Platform(level, hadMayfly));
                SolPlayerMagic.setGravityFlight(p, true);
                p.teleportTo(p.getX(), p.getY() + 0.8, p.getZ());
                p.getAbilities().mayfly = true;
                p.getAbilities().flying = true;
                p.getAbilities().setFlyingSpeed(0.075f);
                p.onUpdateAbilities();
                p.setDeltaMovement(p.getDeltaMovement().x, 0.28, p.getDeltaMovement().z);
                p.hurtMarked = true;
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.65f, 1.35f);
                broadcast(level, p.position(), p.getId(), 3, p.getY(), 1.5f, 2.5f, 22);
                System.out.printf("[SOL Gravity] S3 Bước Nhẹ cast=%d%n", castId);
            }
            case 4 -> { // Đảo Trọng — Ø22 radial lift + repel (faster 28t)
                Vec3 c = ground;
                level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 0.65f, 1.3f);
                ACTIVE.add(new ActiveGrav(castId, p.getUUID(), level, 4, c, c.y, 11.0, 44));
                broadcast(level, c, castId, 4, c.y, 11.0f, 13.0f, 44);
                System.out.printf("[SOL Gravity] S4 Đảo Trọng cast=%d center=(%.1f,%.1f,%.1f) r=11%n", castId, c.x, c.y, c.z);
            }
            case 5 -> { // Thiên Thạch Giáng — R8–18, fall from Y+95
                Vec3 c = ground;
                double startY=c.y+95;
                float radius=ChargeSystem.tier()==3?18:ChargeSystem.tier()==2?14:10;
                level.playSound(null, c.x, c.y, c.z, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.65f, 0.45f);
                ACTIVE.add(new ActiveGrav(castId, p.getUUID(), level, 5, c, startY, radius, 120));
                broadcast(level, c, castId, 5, startY, radius, 36.0f, 120);
                System.out.printf("[SOL Gravity] S5 Thiên Thạch Giáng cast=%d center=(%.1f,%.1f,%.1f) startY=%.1f rHit=%.1f rVis=36%n",
                    castId, c.x, c.y, c.z, startY,radius);
            }
        }
        return true;
    }

    public static void reset() {
        ACTIVE.clear();
        platforms.clear();
    }
    public static void serverTick(MinecraftServer server) {
        for(var id:List.copyOf(platforms.keySet())){
            var p=server.getPlayerList().getPlayer(id);var base=platforms.get(id);
            if(p==null){platforms.remove(id);continue;}
            if(!p.isAlive()||p.level()!=base.level||!SolPlayerMagic.getPowerId(p).equals("sol_trong_luc")||
                !SolPlayerMagic.drainFlight(p)){land(p);continue;}
            if(!p.getAbilities().mayfly||(!p.getAbilities().flying&&!p.onGround())){
                p.getAbilities().mayfly=true;
                if(!p.onGround())p.getAbilities().flying=true;
                p.getAbilities().setFlyingSpeed(0.075f);
                p.onUpdateAbilities();
            }
            p.setPose(net.minecraft.world.entity.Pose.STANDING);
            p.fallDistance=0;
            if(p.tickCount%12==0)broadcast(base.level,p.position(),p.getId(),3,p.getY(),1.5f,2.5f,16);
        }
        if (ACTIVE.isEmpty()) return;
        for (ActiveGrav g : List.copyOf(ACTIVE)) {
            ServerPlayer caster = server.getPlayerList().getPlayer(g.casterId);
            if (caster == null || !caster.isAlive() || caster.serverLevel() != g.level) {
                ACTIVE.remove(g);
                continue;
            }
            g.age++;
            switch (g.skillIndex) {
                case 2 -> { // Pull toward center
                    AABB box = new AABB(g.center.x - g.radius, g.center.y - 5, g.center.z - g.radius,
                                        g.center.x + g.radius, g.center.y + 5, g.center.z + g.radius);
                    Vec3 pullTarget = g.center.add(0, 0.8, 0);
                    for (LivingEntity le : MagicDamage.targets(g.level, box, e -> validTarget(caster, e))) {
                        Vec3 to = pullTarget.subtract(le.position());
                        double d = to.length();
                        if (MagicDamage.nearest(le,pullTarget).distanceToSqr(pullTarget)>g.radius*g.radius)continue;
                        if(!MagicDamage.boss(le)){
                            Vec3 pull = d<.6?Vec3.ZERO:to.normalize().scale(0.16);
                            le.setDeltaMovement(le.getDeltaMovement().add(pull));
                            le.hurtMarked = true;
                        }
                        if (g.age == 12 || g.age == 24) {
                            if(g.damage.pulse(caster,le,2,.5f)) SolMagicNet.hit(caster,le);
                        }
                    }
                }
                case 4 -> { // Đảo Trọng: lift + 30% dmg at tick 6, violent slam + 85% at tick 28
                    AABB box = new AABB(g.center.x - g.radius, g.center.y - 4, g.center.z - g.radius,
                                        g.center.x + g.radius, g.center.y + 6, g.center.z + g.radius);
                    if (g.age == 6) {
                        for (LivingEntity le : MagicDamage.targets(g.level, box, e -> validTarget(caster, e))) {
                            if (g.damage.pulseShare(caster, le, 4, 0.30f)) SolMagicNet.hit(caster, le);
                            le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 1));
                            if (!MagicDamage.boss(le)) {
                                le.setDeltaMovement(le.getDeltaMovement().x, 0.82 + 0.13 * g.tier, le.getDeltaMovement().z);
                                le.hurtMarked = true;
                            }
                        }
                    } else if (g.age == 28 && !g.impacted) {
                        g.impacted = true;
                        g.level.playSound(null, g.center.x, g.center.y, g.center.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.85f, 0.55f);
                        for (LivingEntity le : MagicDamage.targets(g.level, box, e -> validTarget(caster, e))) {
                            Vec3 away = le.position().subtract(g.center);
                            double hLen = Math.hypot(away.x, away.z);
                            double nx = hLen > 0.1 ? away.x / hLen : 1.0;
                            double nz = hLen > 0.1 ? away.z / hLen : 0.0;
                            if (g.damage.pulseShare(caster, le, 4, 0.85f)) SolMagicNet.hit(caster, le);
                            MagicDamage.pushOrSlow(le, new Vec3(nx * .24, -1.95, nz * .24), 30);
                        }
                    }
                }
                case 5 -> { // Thiên Thạch Giáng impact follows the charge tier
                    if (g.age == (g.tier==3?68:g.tier==2?74:82) && !g.impacted) {
                        TempTerrainManager.crater(caster,g.center,g.tier==3?13:g.tier==2?10:8,4,240,TempTerrainManager.CraterStyle.METEOR);
                        g.impacted = true;
                        g.level.playSound(null, g.center.x, g.center.y, g.center.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.4f, 0.42f);
                        g.level.playSound(null, g.center.x, g.center.y, g.center.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.2f, 0.45f);
                        AABB box = new AABB(g.center.x - g.radius, g.center.y - 6, g.center.z - g.radius,
                                            g.center.x + g.radius, g.center.y + 10, g.center.z + g.radius);
                        for (LivingEntity le : MagicDamage.targets(g.level, box, e -> validTarget(caster, e))) {
                            double dist = Math.sqrt(MagicDamage.horizontalSq(le,g.center));
                            if (dist > g.radius) continue;
                            float falloff = (float) (1.0 - 0.35 * (dist / g.radius));
                            
                            if(g.damage.pulse(caster,le,5,falloff)) SolMagicNet.hit(caster,le);
                            if(!MagicDamage.boss(le)){
                                le.setDeltaMovement(le.getDeltaMovement().x, 0.65, le.getDeltaMovement().z);
                                le.hurtMarked = true;
                            }
                            System.out.printf("[SOL Gravity] S5 HIT cast=%d target=%s falloff=%.2f dist=%.1f%n",
                                g.castId, le.getName().getString(), falloff, dist);
                        }
                    }
                }
            }
            if (g.age >= g.durationTicks) ACTIVE.remove(g);
        }
    }
}
