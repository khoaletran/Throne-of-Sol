package sol.magic;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.resources.ResourceLocation;

/**
 * Full server-authoritative implementation of Batch 1 — 9 Natural Powers (45 skills + 9 passives):
 *  Hỏa, Lôi, Thủy, Bóng Tối, Ánh Sáng, Băng, Gió, Mộc, Thạch.
 * Zero block destruction; Lôi uses visual-only LightningBolt + separate SOL magic damage;
 * Hỏa passive Da Tro strictly excludes Lava damage & lava-burn shortening.
 */
public final class NaturalPowersServer {
    public static final Set<String> POWER_IDS = Set.of(
        "sol_hoa", "sol_loi", "sol_thuy", "sol_bong_toi", "sol_anh_sang",
        "sol_bang", "sol_gio", "sol_moc", "sol_thach"
    );

    private static final AtomicInteger NEXT_ID = new AtomicInteger(20000);
    private static final List<DelayedCast> ACTIVE = new ArrayList<>();
    private static final List<ActiveDash> DASHES = new ArrayList<>();
    private static final Map<UUID, Float> SHIELD_AMOUNT = new HashMap<>();
    private static final Map<UUID, Long> SHIELD_EXPIRE = new HashMap<>();
    private static final Map<UUID, Integer> SHIELD_CD = new HashMap<>();

    private static void endShield(ServerPlayer p) {
        SHIELD_AMOUNT.remove(p.getUUID());
        SHIELD_EXPIRE.remove(p.getUUID());
        Integer cd = SHIELD_CD.remove(p.getUUID());
        if (cd != null && cd > 0) SolPlayerMagic.startCooldown(p, 2, cd);
    }

    public static void reset() {
        ACTIVE.clear();
        DASHES.clear();
        SHIELD_AMOUNT.clear();
        SHIELD_EXPIRE.clear();
        SHIELD_CD.clear();
    }
    private static final class ActiveDash {
        final UUID casterId;
        final ServerLevel level;
        final int slot;
        final float dmg;
        final int igniteSec;
        final Set<UUID> hit = new HashSet<>();
        int ticksLeft;
        ActiveDash(UUID casterId, ServerLevel level, int slot, float dmg, int igniteSec, int ticksLeft) {
            this.casterId = casterId; this.level = level; this.slot = slot;
            this.dmg = dmg; this.igniteSec = igniteSec; this.ticksLeft = ticksLeft;
        }
    }

    private static final class DelayedCast {
        final MagicDamage damage=new MagicDamage();
        final int castId;
        final UUID casterId;
        final ServerLevel level;
        final String powerId;
        final int slot;
        final Vec3 origin, target, fwd;
        final float radius;
        final int durationTicks;
        final int tier=ChargeSystem.tier();
        int age = 0;
        int step = 0;
        float swordPower, stored;
        int release=-1;
        Vec3 epicenter;
        Map<UUID,Integer> waveHits;
        DelayedCast(int castId, UUID casterId, ServerLevel level, String powerId, int slot,
                    Vec3 origin, Vec3 target, Vec3 fwd, float radius, int durationTicks) {
            this.castId = castId; this.casterId = casterId; this.level = level;
            this.powerId = powerId; this.slot = slot; this.origin = origin;
            this.target = target; this.fwd = fwd; this.radius = radius; this.durationTicks = durationTicks;
        }
    }

    public static void install() {
        // Store impacts and apply temporary shields before passive mitigation.
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p)) return;
            String pid = SolPlayerMagic.getPowerId(p);
            var src = ev.getSource();
            float dmg = ev.getNewDamage();
            if("sol_thach".equals(pid)&&dmg>0){
                for(var c:ACTIVE)if(c.casterId.equals(p.getUUID())&&c.slot==3&&c.powerId.equals(pid)&&c.release<0)
                    c.stored=Math.min(20,c.stored+dmg);
            }

            // Shield absorption (Màng Nước / Vỏ Gỗ / Giáp Đá)
            Long exp = SHIELD_EXPIRE.get(p.getUUID());
            if (exp != null && p.serverLevel().getGameTime() < exp) {
                float sh = SHIELD_AMOUNT.getOrDefault(p.getUUID(), 0f);
                if (sh > 0f) {
                    float effSh;
                    if ("sol_thach".equals(pid)) {
                        effSh = Math.min(0.50f, sh); // Extra mitigation on top of Resistance II (capped)
                    } else if ("sol_thuy".equals(pid)) {
                        effSh = !src.is(DamageTypeTags.IS_PROJECTILE)
                            ? SolPlayerMagic.shieldReduction(p, 0.25f, 0.50f)
                            : SolPlayerMagic.shieldReduction(p, sh, 0.72f);
                    } else {
                        effSh = sh;
                    }
                    dmg *= (1f - effSh);
                    if (!"sol_moc".equals(pid) && !"sol_thuy".equals(pid) && !"sol_bong_toi".equals(pid) && !"sol_thach".equals(pid)) {
                        endShield(p);
                    }
                    p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.6f, 1.4f);
                }
            }

            Training.defend(p,src.getEntity(),ev.getNewDamage()-dmg);
            ev.setNewDamage(dmg);
        });

        // Store damage dealt to targets under Shadow S4 Đoạt Ảnh (Option A)
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post ev) -> {
            if (!(ev.getSource().getEntity() instanceof ServerPlayer p) || ev.getNewDamage() <= 0f || ev.getEntity() == p) return;
            if ("sol_bong_toi".equals(SolPlayerMagic.getPowerId(p))) {
                SkillMarks.recordShadowDamage(p, ev.getEntity(), ev.getNewDamage());
            }
        });

        // Passive Bám Nền (Thạch): +25% knockback resistance while grounded
        NeoForge.EVENT_BUS.addListener((LivingKnockBackEvent ev) -> {
            if (ev.getEntity() instanceof ServerPlayer p && p.onGround()
                && "sol_thach".equals(SolPlayerMagic.getPowerId(p))) {
                ev.setStrength(ev.getStrength() * 0.75f);
            }
        });

    }

    public static boolean hasActiveCast(ServerPlayer p) {
        if(SolCasts.active(p))return true;
        for (DelayedCast c : ACTIVE) if (c.casterId.equals(p.getUUID())) return true;
        return false;
    }

    public static void cancelPlayer(ServerPlayer p) {
        SkillMarks.clear(p);
        SolCasts.clear(p);
        SolPassives.clear(p);
        ACTIVE.removeIf(c -> c.casterId.equals(p.getUUID()));
        DASHES.removeIf(d -> d.casterId.equals(p.getUUID()));
        endShield(p);
    }

    static boolean validTarget(ServerPlayer caster, Entity e) {
        if(MagicDamage.isAlly(caster,e))return false;
        if(e.isAlliedTo(caster)||caster.isAlliedTo(e))return false;
        if (!(e instanceof LivingEntity le) || !le.isAlive() || le.isSpectator()) return false;
        if (le.getUUID().equals(caster.getUUID())) return false;
        if (le instanceof TamableAnimal ta && caster.getUUID().equals(ta.getOwnerUUID())) return false;
        if (le instanceof ServerPlayer sp && sp.isCreative()) return false;
        return true;
    }

    // Projectiles stop at the first visible hit, even when the crosshair points into the sky.
    static Vec3 projectilePoint(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        return nearestTarget(p,eye,p.pick(range,1f,false).getLocation());
    }

    private static Vec3 nearestTarget(ServerPlayer p,Vec3 eye,Vec3 end){
        for (var target : MagicDamage.targets(p.serverLevel(),
                new AABB(eye, end).inflate(.01), e -> validTarget(p, e) && e.isPickable())) {
            var contact=MagicDamage.contact(target,eye,end,0);
            if(contact!=null)end=contact;
        }
        return end;
    }

    // Project the visible aim point onto the surface before locking the vertical drop.
    static Vec3 lightTarget(ServerPlayer p) {return aimedSurface(p,48);}
    private static Vec3 aimedSurface(ServerPlayer p,double range) {
        Vec3 eye=p.getEyePosition();
        var hit=surfaceRay(p,eye,eye.add(p.getLookAngle().scale(range)));
        Vec3 point=nearestTarget(p,eye,hit.getLocation());
        if(point.distanceToSqr(hit.getLocation())<1e-8){
            if(hit.getType()==HitResult.Type.BLOCK){
                if(hit.getDirection()==net.minecraft.core.Direction.UP)return hit.getLocation();
                point=hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(.002));
            }else if(point.y>=eye.y){
                point=eye.add(CutSpaceServer.horizontalForward(p).scale(Math.min(24,range)));
            }
        }
        var down=surfaceRay(p,point,new Vec3(point.x,p.level().getMinBuildHeight()-1,point.z));
        return down.getType()==HitResult.Type.BLOCK&&!down.isInside()?down.getLocation():null;
    }

    static final int LIGHT_HEIGHT=24, LIGHT_DROP=6, LIGHT_LIFE=44;

    // Zero range means an area centered below the caster. A miss in the sky
    // uses the old horizontal reach, clipped against walls before dropping.
    static Vec3 groundPoint(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 from = eye;
        if (range > 0) {
            var hit = surfaceRay(p, eye, eye.add(p.getLookAngle().scale(range)));
            // Aim through a visible target down to its feet before falling back to terrain.
            from = nearestTarget(p,eye,hit.getLocation());
            boolean contact=from.distanceToSqr(hit.getLocation())>1e-8;
            if (!contact && hit.getType() == HitResult.Type.MISS) {
                hit = surfaceRay(p, eye, eye.add(CutSpaceServer.horizontalForward(p).scale(Math.min(12, range))));
                from = hit.getLocation();
            }
            if (!contact && hit.getType() == HitResult.Type.BLOCK) {
                if (hit.getDirection() == net.minecraft.core.Direction.UP) return from;
                // Drop on the exposed side of the wall, never inside it or on its roof.
                from = from.add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(.002));
            }
        }
        var down = surfaceRay(p, from, new Vec3(from.x, p.level().getMinBuildHeight()-1, from.z));
        if (down.getType() == HitResult.Type.BLOCK && !down.isInside()) return down.getLocation();
        SolPlayerMagic.fail(p, "Không tìm thấy mặt đất hoặc mặt nước.");
        return null;
    }

    private static BlockHitResult surfaceRay(ServerPlayer p, Vec3 a, Vec3 b) {
        return p.serverLevel().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,p));
    }

    static void spawnVisualLightning(ServerLevel level, double x, double y, double z) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(x, y, z);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,x,y+.23,z,14,.46,.24,.46,.19);
        level.playSound(null,x,y,z,SoundEvents.LIGHTNING_BOLT_IMPACT,SoundSource.PLAYERS,.65f,1.28f);
    }

    private static void broadcast(ServerPlayer caster, ServerLevel level, String powerId, int castId, int skillIndex,
                                  Vec3 o, Vec3 t, Vec3 fwd, float rHit, float rVis, int dur) {
        PacketDistributor.sendToPlayersNear(level, null, o.x, o.y, o.z, 96.0,
            new SolMagicNet.NaturalVfxPayload(caster.getId(), castId, powerId, (byte) skillIndex,
                o.x, o.y, o.z, t.x, t.y, t.z, (float) fwd.x, (float) fwd.z, rHit, rVis, dur, level.getRandom().nextLong()));
    }

    private static void hitSphere(DelayedCast cast,ServerPlayer p, ServerLevel level, Vec3 c, double r, float dmg, MobEffectInstance eff, int igniteSec) {
        AABB box = new AABB(c.x - r, c.y - 3, c.z - r, c.x + r, c.y + 6, c.z + r);
        for (LivingEntity le : MagicDamage.targets(level, box, e -> validTarget(p, e))) {
            if (cast != null && cast.powerId.equals("sol_hoa") && cast.slot == 1) {
                if (MagicDamage.nearest(le,c).distanceToSqr(c) > r*r) continue;
            } else if (MagicDamage.horizontalSq(le,c)>r*r) continue;
            if ((cast==null?MagicDamage.hit(p,le,dmg*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor(),1):cast.damage.pulse(p,le,cast.slot,dmg))){
                SolMagicNet.hit(p,le);
                if(cast!=null&&cast.powerId.equals(SolPlayerMagic.getPowerId(p))){
                    if(cast.powerId.equals("sol_hoa"))SkillMarks.fire(p,le,cast.slot);
                    if(cast.powerId.equals("sol_loi")&&cast.slot==2)SkillMarks.discharge(p,le);
                }
            }
            if (eff != null && le.addEffect(new MobEffectInstance(eff)))Training.hit(p,le,1);
            if (igniteSec > 0) le.igniteForSeconds(igniteSec);
        }
    }

    private static void hitCone(ServerPlayer p, ServerLevel level, Vec3 origin, Vec3 fwd, double range, double halfAngleDeg, float dmg, MobEffectInstance eff, int igniteSec, double push, int slot) {
        double cosMin = Math.cos(Math.toRadians(halfAngleDeg));
        Vec3 dir = fwd.lengthSqr() > 1e-6 ? fwd.normalize() : new Vec3(0, 0, 1);
        AABB box = new AABB(origin.x - range, origin.y - range, origin.z - range, origin.x + range, origin.y + range, origin.z + range);
        for (LivingEntity le : MagicDamage.targets(level, box, e -> validTarget(p, e))) {
            Vec3 to=MagicDamage.cone(le,origin,dir,range,cosMin);
            if(to==null || !p.hasLineOfSight(le))continue;
            if (MagicDamage.hit(p,le,dmg*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor(),slot)){
                SolMagicNet.hit(p,le);
                if("sol_hoa".equals(SolPlayerMagic.getPowerId(p)))SkillMarks.fire(p,le,2);
                if("sol_bang".equals(SolPlayerMagic.getPowerId(p))&&SolPlayerMagic.selected(p)==1)SkillMarks.apply(p,le,SkillMarks.ICE,80,0);
                if("sol_loi".equals(SolPlayerMagic.getPowerId(p)))SkillMarks.apply(p,le,SkillMarks.STATIC,100,0);
            }
            if (eff != null && le.addEffect(new MobEffectInstance(eff)))Training.hit(p,le,1);
            if (igniteSec > 0) le.igniteForSeconds(igniteSec);
            if (push != 0.0) {
                le.setDeltaMovement(le.getDeltaMovement().add(to.x * push, push > 0 ? Math.max(0.2, to.y * push) : 0.0, to.z * push));
                le.hurtMarked = true;
            }
        }
    }

    static boolean shielding(ServerPlayer p){
        return SHIELD_EXPIRE.getOrDefault(p.getUUID(),0L)>p.level().getGameTime();
    }
    public static boolean activate(ServerPlayer p, String powerId, SolMagicRegistry.SkillSpec spec, int slot) {
        if(spec.castMode().equals("TOGGLE")&&SHIELD_EXPIRE.getOrDefault(p.getUUID(),0L)>p.level().getGameTime()){
            endShield(p);
            broadcast(p,p.serverLevel(),powerId,NEXT_ID.getAndIncrement(),slot+1,p.position(),p.position(),CutSpaceServer.horizontalForward(p),0,0,0);
            if(!powerId.equals("sol_thach"))ACTIVE.removeIf(c->c.casterId.equals(p.getUUID())&&c.slot==slot+1);
            else for(var c:ACTIVE)if(c.casterId.equals(p.getUUID())&&c.slot==3&&c.powerId.equals(powerId)&&c.release<0)
                c.release=c.age+1;
            if(powerId.equals("sol_thach")){
                var e=p.getEffect(MobEffects.DAMAGE_RESISTANCE);
                if(e!=null&&e.isAmbient()&&e.getAmplifier()==1)p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
            }
            if(powerId.equals("sol_bong_toi"))p.removeEffect(MobEffects.INVISIBILITY);
            return true;
        }
        if (SolPlayerMagic.cooldownLeft(p, slot) > 0) return false;
        int groundRange = switch (spec.slug()) {
            case "loi_giang" -> 22;
            case "mat_xoay" -> 18;
            case "bong_moi" -> 16;
            case "muc_dem" -> 15;
            case "hoi_luu","trieu_dao","re_neo","tru_bazan" -> 14;
            case "ghep_canh" -> 12;
            case "thien_loi","song_rut","nhat_thuc","dem_trang","bao_cheo","rung_thuc","doi_chan","dia_thanh" -> 0;
            default -> -1;
        };
        Vec3 ground = groundRange < 0 ? null : groundPoint(p, groundRange);
        if (groundRange >= 0 && ground == null) return false;
        if(spec.slug().equals("bang_toai")){
            ground=aimedSurface(p,20);
            if(ground==null){SolPlayerMagic.fail(p,"Không tìm thấy mặt đất cho Băng Toái.");return false;}
        }
        if(spec.slug().equals("hoi_tu")){
            ground=lightTarget(p);
            if(ground==null){SolPlayerMagic.fail(p,"Không tìm thấy điểm giáng Hội Tụ.");return false;}
        }
        if(spec.slug().equals("doat_anh")){
            if(SkillMarks.detonateLink(p))return true;
            if(SolPlayerMagic.cooldownLeft(p,slot)>0)return false;
            ground=projectilePoint(p,16);
            var victim=linkTarget(p,ground);
            if(victim==null){SolPlayerMagic.fail(p,"Không có mục tiêu để nối bóng.");return false;}
            if(!SolPlayerMagic.consumeMana(p,spec.manaCost()))return false;
            float budget=spec.baseDamage()*SolPlayerMagic.abilityPower(p,slot);
            MagicDamage.applyShadowWeaken(victim,100,false);
            if(MagicDamage.hit(p,victim,budget*0.30f,4))SolMagicNet.hit(p,victim);
            var vc=victim.getBoundingBox().getCenter();
            for(var extra:MagicDamage.targets(p.serverLevel(),new AABB(vc,vc).inflate(3.5),e->e!=victim&&validTarget(p,e))){
                if(MagicDamage.horizontalSq(extra,vc)>3.5*3.5)continue;
                if(MagicDamage.hit(p,extra,budget*0.20f,4))SolMagicNet.hit(p,extra);
            }
            if(victim.isAlive()){
                SkillMarks.applyLink(p,victim,100,budget,spec.cooldownTicks());
            }else{
                SolPlayerMagic.startCooldown(p,slot,Math.max(1,spec.cooldownTicks()-100));
                SolPlayerMagic.restoreMana(p,17.0f);
            }
            p.serverLevel().playSound(null,vc.x,vc.y,vc.z,SoundEvents.WITHER_HURT,SoundSource.PLAYERS,.9f,.55f);
            broadcast(p,p.serverLevel(),"sol_bong_toi",NEXT_ID.getAndIncrement(),4,p.position().add(0,1.15,0),vc,CutSpaceServer.horizontalForward(p),3.5f,4f,16);
            return true;
        }
        if (!SolPlayerMagic.consumeMana(p, spec.manaCost())) return false;
        if (spec.castMode().equals("TOGGLE") && slot == 2) {
            SHIELD_CD.put(p.getUUID(), spec.cooldownTicks());
        } else {
            SolPlayerMagic.startCooldown(p, slot, spec.cooldownTicks());
        }

        ServerLevel level = p.serverLevel();
        Vec3 fwd = CutSpaceServer.horizontalForward(p);
        Vec3 chest = p.position().add(0, 1.15, 0);
        int castId = NEXT_ID.getAndIncrement();
        int idx = slot + 1;

        // Keep dash and ground anchors at body height. Directional spells use the sight line.
        boolean aimed = switch (powerId) {
            case "sol_hoa", "sol_bang", "sol_gio" -> idx <= 2;
            case "sol_anh_sang" -> idx <= 3;
            case "sol_loi", "sol_thuy", "sol_moc", "sol_thach" -> idx == 1;
            default -> false;
        };
        if (aimed) chest = p.getEyePosition();

        switch (powerId) {
            case "sol_hoa" -> castFire(p, level, castId, idx, chest, fwd);
            case "sol_loi" -> castLightning(p, level, castId, idx, chest, fwd, ground);
            case "sol_thuy" -> castWater(p, level, castId, idx, chest, fwd, ground);
            case "sol_bong_toi" -> castShadow(p, level, castId, idx, chest, fwd, ground);
            case "sol_anh_sang" -> castLight(p, level, castId, idx, chest, fwd, ground);
            case "sol_bang" -> castIce(p, level, castId, idx, chest, fwd, ground);
            case "sol_gio" -> castWind(p, level, castId, idx, chest, fwd, ground);
            case "sol_moc" -> castWood(p, level, castId, idx, chest, fwd, ground);
            case "sol_thach" -> castStone(p, level, castId, idx, chest, fwd, ground);
            default -> { return false; }
        }
        System.out.printf("[SOL Natural] %s S%d cast=%d player=%s%n", powerId, idx, castId, p.getScoreboardName());
        return true;
    }

    private static void castFire(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 chest, Vec3 fwd) {
        Vec3 aim = p.getLookAngle().normalize();
        switch (idx) {
            case 1 -> { // Hỏa Đạn
                Vec3 t=projectilePoint(p,14);
                float r=ChargeSystem.tier()==3?3.5f:ChargeSystem.tier()==2?2.5f:.6f;
                ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_hoa",1,chest,t,aim,r,12));
                lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.85f, 1.15f);
                broadcast(p, lvl, "sol_hoa", id, 1, chest, t, aim, r, r, 12);
            }
            case 2 -> { // Hỏa Quyền (3-blade fire fan, NO fist model)
                hitCone(p, lvl, chest, aim, 4+1.5*(ChargeSystem.tier()-1), 28, MagicDamage.skillBase(p, 2), null, 4, 0.45, 2);
                lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.95f, 0.8f);
                broadcast(p, lvl, "sol_hoa", id, 2, chest, chest.add(aim.scale(10)), aim, 10f, 10f, 14);
            }
            case 3 -> { // Hỏa Bộ (dash 8)
                p.setDeltaMovement(fwd.x * 1.45, 0.22, fwd.z * 1.45); p.hurtMarked = true;
                DASHES.add(new ActiveDash(p.getUUID(), lvl, 3, MagicDamage.skillBase(p, 3) * SolPlayerMagic.abilityPower(p, 2) * ChargeSystem.factor(), 3, 10));
                ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_hoa",3,chest,chest.add(fwd.scale(7)),fwd,1,60));
                lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9f, 1.4f);
                broadcast(p, lvl, "sol_hoa", id, 3, chest, chest.add(fwd.scale(8)), fwd, 2f, 11f, 16);
            }
            case 4 -> { // Hỏa Cầu (range 24, explode Ø10)
                Vec3 t = projectilePoint(p, 24);
                float r=ChargeSystem.tier()==3?8:ChargeSystem.tier()==2?6:4.5f;
                Vec3 origin = p.getEyePosition();
                ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_hoa",4,origin,t,aim,r,18));
                broadcast(p, lvl, "sol_hoa", id, 4, origin, t, aim, r, 1.8f+2.7f*ChargeSystem.progress, 18);
            }
            case 5 -> { // Nhật Viêm (scales with Mastery)
                Vec3 t = projectilePoint(p, 24);
                float r = (float) (18.0 * SolPlayerMagic.reach(p, 4));
                lvl.playSound(null, t.x, t.y, t.z, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.7f, 0.75f);
                Vec3 sun=p.position().add(0,14+4*ChargeSystem.progress,0);
                ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_hoa", 5, sun, t, aim, r, 110));
                broadcast(p, lvl, "sol_hoa", id, 5, sun, t, aim, r, 8+12*ChargeSystem.progress, 110);
            }
        }
    }

    private static void castLightning(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 chest, Vec3 fwd, Vec3 ground) {
        Vec3 aim = p.getLookAngle().normalize();
        switch (idx) {
            case 1 -> { // Điện Châm
                Vec3 t = chest.add(aim.scale(16));
                hitCone(p, lvl, chest, aim, 16, 10, MagicDamage.skillBase(p, 1), null, 0, 0, 1);
                lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.55f, 1.85f);
                broadcast(p, lvl, "sol_loi", id, 1, chest, t, aim, 0.5f, 1.0f, 10);
            }
            case 2 -> { // Lôi Giáng (visual-only bolt + separate SOL damage)
                Vec3 t=ground;
                ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_loi",2,chest,t,fwd,2.5f,Math.max(1,ChargeSystem.tier())*8));
                

                lvl.playSound(null, t.x, t.y, t.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.65f, 1.15f);
                broadcast(p, lvl, "sol_loi", id, 2, t.add(0, 14, 0), t, fwd, 2.5f, 3.5f, 14);
            }
            case 3 -> { // Thiểm Bộ (blink 9)
                Vec3 t=Companions.destination(p,8); if(t==null)t=p.position();
                p.teleportTo(t.x,t.y,t.z);
                lvl.playSound(null, t.x, t.y, t.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.75f, 1.5f);
                SolCasts.electricTrail(p,chest,t.add(0,1,0));
                broadcast(p, lvl, "sol_loi", id, 3, chest, t.add(0, 1, 0), fwd, 1f, 2f, 10);
            }
            case 4 -> { // Liên Lôi (chain up to 2 jumps)
                int chained=0;
                Vec3 first = projectilePoint(p, 18);
                Vec3 prev=chest;
                var seen=new java.util.HashSet<UUID>();
                for(int n=0;n<1+2*ChargeSystem.tier();n++){
                    Vec3 v=n==0?first:prev;
                    Vec3 source=prev;
                    var next=MagicDamage.targets(lvl,new AABB(v,v).inflate(10),
                        e->validTarget(p,e)&&!seen.contains(e.getUUID())&&e.position().distanceToSqr(v)<=100
                          &&lvl.clip(new ClipContext(source,e.getEyePosition(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS)
                        .stream().min(java.util.Comparator.comparingDouble(e->e.position().distanceToSqr(v))).orElse(null);
                    if(next==null)break;
                    seen.add(next.getUUID());
                    var point=next.getEyePosition();
                    broadcast(p,lvl,"sol_loi",NEXT_ID.getAndIncrement(),4,prev,point,point.subtract(prev).normalize(),.5f,1,12);
                    if(MagicDamage.hit(p,next,MagicDamage.skillBase(p, 4)*0.85f*SolPlayerMagic.abilityPower(p, 3)*ChargeSystem.factor(),4)){
                        SolMagicNet.hit(p,next);
                        MagicDamage.applyShock(next,12);
                        SkillMarks.discharge(p,next);
                        if(Training.eligible(next)&&++chained==3)Training.give(p,2);
                    }
                    prev=point;
                }
                lvl.playSound(null, first.x, first.y, first.z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.7f, 1.5f);
                if(seen.isEmpty())broadcast(p, lvl, "sol_loi", id, 4, chest, first, fwd, 8f, 10f, 14);
            }
            case 5 -> { // Thiên Lôi (scales with Mastery)
                Vec3 c = ground;
                float r = (float) (16.0 * SolPlayerMagic.reach(p, 4));
                ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_loi", 5, c, c, fwd, r, 100));
                broadcast(p, lvl, "sol_loi", id, 5, c, c, fwd, r, r, 100);
            }
        }
    }

    private static void castWater(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 chest, Vec3 fwd, Vec3 ground) {
        Vec3 aim = p.getLookAngle().normalize();
        switch (idx) {
            case 1 -> { hitCone(p, lvl, chest, aim, 9, 25, MagicDamage.skillBase(p, 1), null, 0, -0.35, 1); lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.PLAYER_SPLASH, SoundSource.PLAYERS, 0.9f, 1.3f); broadcast(p, lvl, "sol_thuy", id, 1, chest, chest.add(aim.scale(9)), aim, 2f, 4f, 12); }
                case 2 -> {
                    Vec3 c=ground;
                    float r=2.5f+1.5f*ChargeSystem.tier();
                    ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_thuy",2,chest,c,fwd,r,40));
                    broadcast(p,lvl,"sol_thuy",id,2,c,c,fwd,r,r,40);
                }
            case 3 -> { if(p.isOnFire())Training.support(p,p,1); p.clearFire(); int life=SolPlayerMagic.duration(p,160); SHIELD_AMOUNT.put(p.getUUID(), 0.35f); SHIELD_EXPIRE.put(p.getUUID(), lvl.getGameTime() + life); lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.WATER_AMBIENT, SoundSource.PLAYERS, 1f, 1.2f); broadcast(p, lvl, "sol_thuy", id, 3, chest, chest, fwd, 1.3f, 1.5f, life); }
                case 4 -> {
                    Vec3 c=ground;
                    float r=4.0f+0.5f*ChargeSystem.tier();
                    ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_thuy",4,chest,c,fwd,r,22));
                    broadcast(p,lvl,"sol_thuy",id,4,c,c,fwd,r,r,22);
                }
            case 5 -> { // Sóng Rút (2 giant tsunamis advancing from 26b out toward fixed cast origin)
                ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_thuy", 5, ground, ground, fwd, 16f, 76));
                lvl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.2f, 0.55f);
                broadcast(p, lvl, "sol_thuy", id, 5, ground, ground, fwd, 16f, 16f, 76);
            }
        }
    }

    private static LivingEntity linkTarget(ServerPlayer p,Vec3 ground){
        return MagicDamage.targets(p.serverLevel(),new AABB(ground,ground).inflate(5),e->validTarget(p,e)
            &&p.hasLineOfSight(e)&&e.distanceToSqr(p)<=18*18&&e.distanceToSqr(ground)<=25).stream()
            .min(java.util.Comparator.comparingDouble(e->e.distanceToSqr(ground))).orElse(null);
    }
    private static void castShadow(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 chest, Vec3 fwd, Vec3 ground) {
        switch (idx) {
            case 1 -> { Vec3 t = ground; hitSphere(null,p, lvl, t, 2.5, MagicDamage.skillBase(p, 1), new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0), 0); for(var le:MagicDamage.targets(lvl,new AABB(t,t).inflate(2.5,3,2.5),e->validTarget(p,e)))if(MagicDamage.horizontalSq(le,t)<=6.25)MagicDamage.applyShadowWeaken(le,50,true); lvl.playSound(null, t.x, t.y, t.z, SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.45f, 1.4f); broadcast(p, lvl, "sol_bong_toi", id, 1, chest, t, fwd, 2.5f, 3.5f, 14); }
            case 2 -> { Vec3 c = ground; ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_bong_toi", 2, chest, c, fwd, 5f, 32)); lvl.playSound(null, c.x, c.y, c.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7f, 0.65f); broadcast(p, lvl, "sol_bong_toi", id, 2, c, c, fwd, 5f, 5.5f, 32); }
            case 3 -> { Vec3 t=Companions.destination(p,7); if(t==null)t=p.position(); p.teleportTo(t.x,t.y,t.z); SHIELD_AMOUNT.put(p.getUUID(),.4f); SHIELD_EXPIRE.put(p.getUUID(),lvl.getGameTime()+60); p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, true, false)); p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false)); lvl.playSound(null, t.x, t.y, t.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.65f, 0.8f); broadcast(p, lvl, "sol_bong_toi", id, 3, chest, t, fwd, 1f, 2f, 12); }
            case 5 -> { // Nhật Thực (8s sinking swamp)
                Vec3 c = ground;
                float r = (float) (16.0 * SolPlayerMagic.reach(p, 4));
                ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_bong_toi", 5, c, c, fwd, r, 160));
                lvl.playSound(null, c.x, c.y, c.z, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.75f, 0.45f);
                broadcast(p, lvl, "sol_bong_toi", id, 5, c, c, fwd, r, r, 160);
            }
        }
    }

    static final int SWORD_COUNT=10, SWORD_INTERVAL=5, SWORD_FLIGHT=8, SWORD_LIFE=16;
    static final float RAIN_RADIUS=1.4f;
    static void rainSword(ServerPlayer p,Vec3 point,int index){
        double a=index*2.399963;
        double rad=index==0?0.0:1.2+(index%3)*0.9;
        Vec3 impactPt=point.add(Math.cos(a)*rad,0,Math.sin(a)*rad);
        Vec3 start=impactPt.add(Math.cos(a)*3.5,12,Math.sin(a)*3.5);
        int id=NEXT_ID.getAndIncrement();
        var cast=new DelayedCast(id,p.getUUID(),p.serverLevel(),"sol_anh_sang",4,start,impactPt,
            impactPt.subtract(start).normalize(),RAIN_RADIUS,SWORD_FLIGHT);
        cast.swordPower=3.5f*SolPlayerMagic.abilityPower(p,3);
        ACTIVE.add(cast);
        broadcast(p,cast.level,cast.powerId,id,4,start,impactPt,cast.fwd,cast.radius,2.2f,SWORD_LIFE);
    }
    static void mirror(ServerPlayer p,Vec3 point){
        Vec3 normal=CutSpaceServer.horizontalForward(p);
        Vec3 center=point.add(0,1.5,0);
        int id=NEXT_ID.getAndIncrement();
        ACTIVE.add(new DelayedCast(id,p.getUUID(),p.serverLevel(),"sol_anh_sang",4,p.position(),center,normal,3,80));
        broadcast(p,p.serverLevel(),"sol_anh_sang",id,4,p.position(),center,normal,3,4,80);
    }
    private static void castLight(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 eye, Vec3 fwd, Vec3 ground) {
        Vec3 aim=p.getLookAngle().normalize();
        if(idx==4){var point=lightTarget(p);if(point!=null)mirror(p,point);return;}
        if(idx==2){
            Vec3 hit=projectilePoint(p,16);
            Vec3 prism=hit.lerp(eye,.01);
            int limit=1+Math.max(1,ChargeSystem.tier());
            // A deployed mirror adds one branch. A victim can only be hit once per cast.
            if(ACTIVE.stream().anyMatch(c->c.level==lvl && c.casterId.equals(p.getUUID()) &&
                    c.powerId.equals("sol_anh_sang") && c.slot==4 && c.swordPower==0 && c.target.distanceToSqr(eye)<256))limit++;
            broadcast(p,lvl,"sol_anh_sang",id,2,eye,prism,aim,0,limit,14);
            var targets=MagicDamage.targets(lvl,new AABB(prism,prism).inflate(6),
                e->validTarget(p,e) && e.getBoundingBox().distanceToSqr(prism)<=36 &&
                lvl.clip(new ClipContext(prism,e.getBoundingBox().getCenter(),ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS);
            targets.sort(Comparator.comparingDouble(e->e.getBoundingBox().distanceToSqr(hit)));
            int n=0;
            for(var mob:targets){
                if(n>=limit)break;
                Vec3 center=mob.getBoundingBox().getCenter();
                float prismBase=MagicDamage.skillBase(p,2);
                float prismDmg=(n==0?prismBase:prismBase*0.75f)*SolPlayerMagic.abilityPower(p,1)*ChargeSystem.factor();
                if(MagicDamage.hit(p,mob,prismDmg,2))SolMagicNet.hit(p,mob);
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING,40,0));
                broadcast(p,lvl,"sol_anh_sang",NEXT_ID.getAndIncrement(),2,prism,center,aim,++n,limit,14);
            }
            lvl.playSound(null,hit.x,hit.y,hit.z,SoundEvents.AMETHYST_CLUSTER_BREAK,SoundSource.PLAYERS,.9f,1.25f);
            return;
        }
        if(idx==5){
            Vec3 sky=ground.add(0,LIGHT_HEIGHT,0), down=new Vec3(0,-1,0);
            ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_anh_sang",5,sky,ground,down,5.0f,LIGHT_LIFE));
            broadcast(p,lvl,"sol_anh_sang",id,5,sky,ground,down,5.0f,10,LIGHT_LIFE);
            lvl.playSound(null,ground.x,ground.y,ground.z,SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,1.3f,1.15f);
            return;
        }
        Vec3 end=p.pick(idx==3?25:18,1,false).getLocation();
        var seen=new HashSet<UUID>();
        DelayedCast mirror=null;
        for(var c:ACTIVE){
            if(c.level!=lvl||!c.casterId.equals(p.getUUID())||!c.powerId.equals("sol_anh_sang")||c.slot!=4||c.swordPower!=0)continue;
            double dot=aim.dot(c.fwd);
            if(Math.abs(dot)<.01)continue;
            double distance=c.target.subtract(eye).dot(c.fwd)/dot;
            Vec3 at=eye.add(aim.scale(distance));
            if(distance>.1&&distance<eye.distanceTo(end)&&at.distanceToSqr(c.target)<=9){mirror=c;end=at;}
        }
        lightRay(p,idx,eye,end,seen);
        if(mirror!=null){
            var reflected=aim.subtract(mirror.fwd.scale(2*aim.dot(mirror.fwd)));
            for(int sign:idx==3?new int[]{-1,1}:new int[]{0}){
                var ray=reflected.yRot(sign*.52f);
                var tip=surfaceRay(p,end,end.add(ray.scale(16))).getLocation();
                lightRay(p,idx,end,tip,seen);
            }
        }
        lvl.playSound(null,eye.x,eye.y,eye.z,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.85f,idx==3?1.2f:1.5f);
    }
    private static void lightRay(ServerPlayer p,int idx,Vec3 eye,Vec3 end,Set<UUID> seen){
        var lvl=p.serverLevel();float width=idx==3?1:.5f;
        Vec3 aim=end.subtract(eye).normalize();
        for(var mob:MagicDamage.targets(lvl,new AABB(eye,end).inflate(width),e->validTarget(p,e))){
            if(MagicDamage.contact(mob,eye,end,width)==null||!seen.add(mob.getUUID()))continue;
            if(MagicDamage.hit(p,mob,MagicDamage.skillBase(p,idx)*SolPlayerMagic.abilityPower(p,idx-1)*ChargeSystem.factor(),idx))SolMagicNet.hit(p,mob);
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING,idx==3?80:60,0));
            if(idx==3&&!MagicDamage.boss(mob)){mob.push(aim.x*.35,.2,aim.z*.35);mob.hurtMarked=true;}
        }
        broadcast(p,lvl,"sol_anh_sang",NEXT_ID.getAndIncrement(),idx,eye,end,aim,width,width*2,idx==3?32:12);
    }

    private static void iceBurst(ServerPlayer p,DelayedCast cast,boolean shatter){
        var center=cast.target;
        var level=cast.level;
        int cages=0;
        for(var e:MagicDamage.targets(level,new AABB(center,center).inflate(cast.radius,3,cast.radius),
                e->validTarget(p,e)&&MagicDamage.horizontalSq(e,center)<=cast.radius*cast.radius)){
            if(surfaceRay(p,center.add(0,.35,0),e.getBoundingBox().getCenter()).getType()==HitResult.Type.BLOCK)continue;
            if(shatter)SkillMarks.shatter(p,e);
            if(!shatter){
                if(cast.waveHits==null)cast.waveHits=new HashMap<>();
                cast.waveHits.put(e.getUUID(),1);
                MagicDamage.applyFreeze(e,36,2);
                if(cages++<6)SupernaturalPowersServer.iceCage(p,e.position());
            }
            if(cast.damage.pulse(p,e,4,shatter?.7f:.3f))SolMagicNet.hit(p,e);
        }
        if(shatter&&cast.waveHits!=null){
            for(var uid:List.copyOf(cast.waveHits.keySet())){
                if(level.getEntity(uid) instanceof LivingEntity marked&&validTarget(p,marked)&&MagicDamage.horizontalSq(marked,center)>cast.radius*cast.radius){
                    SkillMarks.shatter(p,marked);
                    if(cast.damage.pulse(p,marked,4,.7f))SolMagicNet.hit(p,marked);
                }
            }
        }
        level.playSound(null,center.x,center.y,center.z,shatter?SoundEvents.GLASS_BREAK:SoundEvents.GLASS_PLACE,
            SoundSource.PLAYERS,1.1f,shatter?.8f:1.45f);
    }

    private static void castIce(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 chest, Vec3 fwd, Vec3 ground) {
        Vec3 aim = p.getLookAngle().normalize();
        switch (idx) {
            case 1 -> { hitCone(p, lvl, chest, aim, 15, 16, MagicDamage.skillBase(p, 1), new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0), 0, 0, 1); for(var le:MagicDamage.targets(lvl,new AABB(chest,chest).inflate(15),e->validTarget(p,e)))if(MagicDamage.cone(le,chest,aim,15,Math.cos(Math.toRadians(16)))!=null)le.setTicksFrozen(Math.max(le.getTicksFrozen(),70)); lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.55f, 1.55f); broadcast(p, lvl, "sol_bang", id, 1, chest, chest.add(aim.scale(15)), aim, 0.8f, 1.5f, 12); }
            case 2 -> { hitCone(p, lvl, chest, aim, 12, 32, MagicDamage.skillBase(p, 2), new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), 0, 0.35, 2); lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.75f, 1.2f); broadcast(p, lvl, "sol_bang", id, 2, chest, chest.add(aim.scale(12)), aim, 4f, 6f, 16); }
            case 3 -> { p.setDeltaMovement(fwd.x * 1.5, 0.14, fwd.z * 1.5); p.hurtMarked = true; lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 0.85f, 1.4f); broadcast(p, lvl, "sol_bang", id, 3, chest, chest.add(fwd.scale(10)), fwd, 1.5f, 3f, 18); }
            case 4 -> {
                var cast=new DelayedCast(id,p.getUUID(),lvl,"sol_bang",4,p.position(),ground,fwd,5,20);
                ACTIVE.add(cast);
                broadcast(p,lvl,"sol_bang",id,4,p.position(),ground,fwd,cast.radius,6,20);
                iceBurst(p,cast,false);
            }
            case 5 -> { Vec3 c = ground; float r = (float) (16.0 * SolPlayerMagic.reach(p, 4)); ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_bang", 5, c, c, fwd, r, 180)); lvl.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2f, 0.65f); broadcast(p, lvl, "sol_bang", id, 5, c, c, fwd, r, r + 4f, 180); }
        }
    }

    private static void castWind(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 chest, Vec3 fwd, Vec3 ground) {
        Vec3 aim = p.getLookAngle().normalize();
        switch (idx) {
            case 1 -> { hitCone(p, lvl, chest, aim, 17, 18, MagicDamage.skillBase(p, 1), null, 0, 0.35, 1); lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9f, 1.65f); broadcast(p, lvl, "sol_gio", id, 1, chest, chest.add(aim.scale(17)), aim, 2f, 4f, 12); }
            case 2 -> {
                for(var shot:lvl.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,p.getBoundingBox().inflate(6),
                    e->e.getOwner()!=p&&!MagicDamage.isAlly(p,e.getOwner())&&e.position().subtract(chest).dot(fwd)>0)){
                    shot.setDeltaMovement(aim.scale(1.2));shot.hurtMarked=true;
                }
                hitCone(p, lvl, chest, aim, 6, 40, MagicDamage.skillBase(p, 2), null, 0, 0.95, 2); lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.8f, 1.3f); broadcast(p, lvl, "sol_gio", id, 2, chest, chest.add(aim.scale(6)), aim, 3f, 5f, 14); }
            case 3 -> { p.setDeltaMovement(fwd.x * 1.55, 0.3, fwd.z * 1.55); p.hurtMarked = true; lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.75f, 1.6f); broadcast(p, lvl, "sol_gio", id, 3, chest, chest.add(fwd.scale(11)), fwd, 1f, 2.5f, 12); }
            case 4 -> { Vec3 c = ground; ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_gio", 4, c, c, fwd, 9f, 30)); lvl.playSound(null, c.x, c.y, c.z, SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, 0.7f, 1.15f); broadcast(p, lvl, "sol_gio", id, 4, c, c, fwd, 9f, 11f, 30); }
            case 5 -> { Vec3 c = ground;
                for(var friend:MagicDamage.targets(lvl,p.getBoundingBox().inflate(15),e->SolPassives.friend(p,e)&&e!=p)){
                    friend.push(fwd.x*.48,.55,fwd.z*.48);friend.hurtMarked=true;
                    friend.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,65,0));
                }
                float r = (float) (15.0 * SolPlayerMagic.reach(p, 4));
                ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_gio",5,c,c,fwd,r,120)); lvl.playSound(null, c.x, c.y, c.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.3f, 0.65f); broadcast(p, lvl, "sol_gio", id, 5, c, c, fwd, r, r, 120); }
        }
    }

    private static void castWood(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 chest, Vec3 fwd, Vec3 ground) {
        switch (idx) {
            case 1 -> { Vec3 t = projectilePoint(p, 13); hitSphere(null,p, lvl, t, 2.0, MagicDamage.skillBase(p, 1), new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0), 0); lvl.playSound(null, t.x, t.y, t.z, SoundEvents.GRASS_BREAK, SoundSource.PLAYERS, 0.9f, 0.8f); broadcast(p, lvl, "sol_moc", id, 1, chest, t, fwd, 2f, 2.5f, 16); }
                case 2 -> {
                    Vec3 c=ground;
                    float r=1.25f+1.75f*ChargeSystem.tier();
                    ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_moc",2,chest,c,fwd,r,36));
                    broadcast(p,lvl,"sol_moc",id,2,chest,c,fwd,r,r,36);
                }
            case 3 -> { int life=SolPlayerMagic.duration(p,160); ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_moc",3,chest,chest,fwd,1,Math.min(100,life))); SHIELD_AMOUNT.put(p.getUUID(), SolPlayerMagic.shieldReduction(p, 0.40f, 0.68f)); SHIELD_EXPIRE.put(p.getUUID(), lvl.getGameTime() + life); Training.heal(p,p,2.0f*SolPlayerMagic.healPower(p)); lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 0.9f, 0.9f); broadcast(p, lvl, "sol_moc", id, 3, chest, chest, fwd, 1.5f, 1.8f, life); }
            case 4 -> {
                ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_moc",4,chest,ground,fwd,5,32));
                broadcast(p,lvl,"sol_moc",id,4,chest,ground,fwd,5,5,32);
                lvl.playSound(null,p.blockPosition(),SoundEvents.GRASS_BREAK,SoundSource.PLAYERS,1,.65f);
            }
            case 5 -> { Vec3 c = ground; float r = (float) (15.0 * SolPlayerMagic.reach(p, 4)); ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_moc", 5, c, c, fwd, r, 160)); lvl.playSound(null, c.x, c.y, c.z, SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 1.1f, 0.55f); broadcast(p, lvl, "sol_moc", id, 5, c, c, fwd, r, r + 4f, 160); }
        }
    }

    private static void castStone(ServerPlayer p, ServerLevel lvl, int id, int idx, Vec3 chest, Vec3 fwd, Vec3 ground) {
        Vec3 aim = p.getLookAngle().normalize();
        switch (idx) {
            case 1 -> { hitCone(p, lvl, chest, aim, 4.5, 45, MagicDamage.skillBase(p, 1), new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0), 0, 0.65, 1); lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1f, 0.6f); broadcast(p, lvl, "sol_thach", id, 1, chest, chest.add(aim.scale(4.5)), aim, 2.5f, 3.5f, 12); }
                case 2 -> {
                    Vec3 c=ground;
                    float r=2;
                    ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_thach",2,chest,c,fwd,r,24));
                    broadcast(p,lvl,"sol_thach",id,2,chest,c,fwd,r,r,24);
                }
            case 3 -> {
                int life=SolPlayerMagic.duration(p,160);
                SHIELD_AMOUNT.put(p.getUUID(), SolPlayerMagic.shieldReduction(p, 0.0f, 0.50f));
                SHIELD_EXPIRE.put(p.getUUID(),lvl.getGameTime()+life);
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,life,1,true,false));
                SolPlayerMagic.grantShieldHp(p, 4.0f);
                ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_thach",3,p.position(),p.position(),fwd,4,life));
                broadcast(p,lvl,"sol_thach",id,3,p.position(),p.position(),fwd,4,4,life);
            }
                case 4 -> {
                    Vec3 c=ground;
                    float r=2.75f+2.25f*ChargeSystem.tier();
                    ACTIVE.add(new DelayedCast(id,p.getUUID(),lvl,"sol_thach",4,chest,c,fwd,r,28));
                    broadcast(p,lvl,"sol_thach",id,4,chest,c,fwd,r,r,28);
                }
            case 5 -> {
                Vec3 c = ground;
                TempTerrainManager.raiseStonePillar(p, c, 6, 130);
                float r = (float) (16.0 * SolPlayerMagic.reach(p, 4));
                ACTIVE.add(new DelayedCast(id, p.getUUID(), lvl, "sol_thach", 5, c, c, fwd, r, 120));
                lvl.playSound(null, c.x, c.y, c.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.2f, 0.45f);
                broadcast(p, lvl, "sol_thach", id, 5, c, c, fwd, r, r + 2f, 120);
            }
        }
    }

    static void pull(ServerPlayer p,Vec3 at,double r,double force,double up){
        for(var e:p.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,new AABB(at,at).inflate(r),e->validTarget(p,e)&&!MagicDamage.boss(e))){
            var d=at.subtract(e.position());
            if(d.horizontalDistance()>r)continue;
            var v=new Vec3(d.x,0,d.z).normalize().scale(force);
            e.push(v.x,up,v.z);
        }
    }
    private static boolean clear(ServerLevel level,Vec3 origin,LivingEntity target){
        return level.clip(new net.minecraft.world.level.ClipContext(origin,target.getBoundingBox().getCenter(),
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,target))
            .getType()==net.minecraft.world.phys.HitResult.Type.MISS;
    }
    static void timed(ServerPlayer p,DelayedCast c){
        int t=c.age;var l=c.level;var v=c.target;float r=c.radius;
        switch(c.powerId){
            case "sol_hoa" -> {
                if(c.slot==3){
                    if(t%4==1)for(int j=0;j<8;j++){
                        var pt=c.origin.add(c.fwd.scale(j)).add(0,-.84,0);
                        l.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,pt.x,pt.y,pt.z,3,.12,.26,.12,.035);
                        for(var e:MagicDamage.targets(l,new AABB(pt,pt).inflate(.68),e->validTarget(p,e)))
                            e.igniteForSeconds(2);
                    }
                    return;
                }
                if(t==c.durationTicks){
                    if(c.slot==4)TempTerrainManager.crater(p,v,c.tier==3?5:c.tier==2?4:3,2,140,TempTerrainManager.CraterStyle.SCORCHED);
                    hitSphere(c,p,l,v,r,1f,null,c.slot==4?5:c.tier>=2?2:0);
                    l.playSound(null,v.x,v.y,v.z,SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,.75f,1.1f);
                    l.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,v.x,v.y+.5,v.z,30,r*.4,.5,r*.4,.08);
                }
            }
            case "sol_loi" -> {
                if(t%8==0){
                    spawnVisualLightning(l,v.x,v.y,v.z);
                    hitSphere(c,p,l,v,r,1f/Math.max(1,c.tier),null,0);
                    for(var le:MagicDamage.targets(l,new AABB(v,v).inflate(r,4,r),e->validTarget(p,e)))
                        if(MagicDamage.horizontalSq(le,v)<=r*r)MagicDamage.applyShock(le,12);
                }
            }
            case "sol_thuy" -> {
                if(t%4==1)pull(p,v,r,c.slot==2?.35:.08,c.slot==2?.05:.44);
                if(t==8){
                    hitSphere(c,p,l,v,r,c.slot==4?.80f:1f,new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,c.slot==4?40:30,c.slot==4?1:0),0);
                }
                if(c.slot==4&&t==16){
                    double waveR=7.5;
                    hitSphere(c,p,l,v,waveR,.55f,new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50,1),0);
                    for(var ally:MagicDamage.targets(l,new AABB(v,v).inflate(waveR,3,waveR),e->SolPassives.friend(p,e)))
                        if(MagicDamage.horizontalSq(ally,v)<=waveR*waveR)ally.clearFire();
                    l.playSound(null,v.x,v.y,v.z,SoundEvents.PLAYER_SPLASH_HIGH_SPEED,SoundSource.PLAYERS,.9f,.85f);
                }
            }
            case "sol_bong_toi" -> {
                if(c.slot==2){
                    if(t%4==1)pull(p,v,r,.32,.04);
                    if(t==30){
                        hitSphere(c,p,l,v,r,1f,new MobEffectInstance(MobEffects.BLINDNESS,40,0),0);
                        l.playSound(null,v.x,v.y,v.z,SoundEvents.WITHER_HURT,SoundSource.PLAYERS,.9f,.5f);
                    }
                }
            }
            case "sol_anh_sang" -> {
                if(c.swordPower>0){
                    if(t!=SWORD_FLIGHT)return;
                    for(var e:MagicDamage.targets(l,new AABB(c.origin,v).inflate(r+0.7),
                        e->validTarget(p,e))){
                        boolean hitGround=MagicDamage.horizontalSq(e,v)<=r*r && Math.abs(e.getY()-v.y)<=3.5;
                        boolean hitLine=MagicDamage.contact(e,c.origin,v,.7)!=null;
                        if(!hitGround&&!hitLine)continue;
                        if(surfaceRay(p,v.add(0,.35,0),e.getBoundingBox().getCenter()).getType()==HitResult.Type.BLOCK)continue;
                        float dmg=MagicDamage.boss(e)
                            ? MagicDamage.cap(e,c.swordPower*SWORD_COUNT,4,MagicDamage.skillBase(p,4))/SWORD_COUNT
                            : c.swordPower;
                        if(MagicDamage.hit(p,e,dmg,4))SolMagicNet.hit(p,e);
                    }
                    l.playSound(null,v.x,v.y,v.z,SoundEvents.AMETHYST_BLOCK_HIT,SoundSource.PLAYERS,.65f,1.45f);
                    return;
                }
                for(var arrow:l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,new AABB(v,v).inflate(3),e->e.getOwner()!=p&&!MagicDamage.isAlly(p,e.getOwner()))){
                    if(Math.abs(arrow.position().subtract(v).dot(c.fwd))<1.2&&arrow.getDeltaMovement().dot(c.fwd)<0){
                        if(arrow.getOwner() instanceof LivingEntity shooter)Training.hit(p,shooter,2);
                        arrow.setDeltaMovement(c.fwd.scale(.7));arrow.hurtMarked=true;
                    }
                }
            }
            case "sol_bang","sol_thach" -> {
                if(c.slot==3&&c.powerId.equals("sol_thach")){
                    if(c.release<0&&t>=c.durationTicks)c.release=t;
                    if(c.release<0)return;
                    int dt=t-c.release;
                    if(dt==0){
                        c.epicenter=p.position();
                        c.waveHits=new HashMap<>();
                    }
                    if(dt%6==0&&dt<=12){
                        float reach=4+c.stored*.1f;
                        broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),3,c.epicenter,c.epicenter,c.fwd,reach,reach,14);
                        l.playSound(null,p.blockPosition(),SoundEvents.STONE_BREAK,SoundSource.PLAYERS,1,.65f+dt*.035f);
                    }
                    for(int i=0;i<3;i++){
                        int wave=dt-i*6;
                        if(wave<1||wave>13)continue;
                        double radius=(4+c.stored*.1)*wave/13;
                        for(var e:MagicDamage.targets(l,new AABB(c.epicenter,c.epicenter).inflate(radius+1,2,radius+1),
                            e->validTarget(p,e))){
                            double dist=e.position().subtract(c.epicenter).horizontalDistance();
                            if(dist>radius||(wave>1&&dist<=radius*(wave-1)/wave))continue;
                            int mask=c.waveHits.getOrDefault(e.getUUID(),0);
                            if((mask&(1<<i))!=0)continue;
                            if(!clear(l,c.epicenter.add(0,.7,0),e))continue;
                            if(c.damage.pulse(p,e,3,(.5f+c.stored/40)*(i==2?.5f:.25f))){
                                c.waveHits.put(e.getUUID(),mask|(1<<i));
                                SolMagicNet.hit(p,e);
                                if(i==2&&!MagicDamage.boss(e)){
                                    e.knockback(.65,c.epicenter.x-e.getX(),c.epicenter.z-e.getZ());
                                    e.push(0,.32,0);
                                }
                            }
                        }
                    }
                    return;
                }
                if(c.slot==4&&c.powerId.equals("sol_thach")){
                    if(t==4)TempTerrainManager.fissures(p,v);
                    if(t==4||t==14||t==24)hitSphere(c,p,l,v,r*(t+6)/30.,1f/3,null,0);
                    return;
                }
                if(c.slot==4){
                    if(t==20)iceBurst(p,c,true);
                    return;
                }
                if(t%8==1&&t/8<Math.max(1,c.tier)){
                    Vec3 loc=v.add(c.fwd.scale(t*.33));
                    var a=loc.add(0,2,0);
                    var floor=l.clip(new ClipContext(a,loc.add(0,-3,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
                    if(floor.getType()==HitResult.Type.MISS)return;
                    loc=floor.getLocation();
                    broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),c.slot,loc,loc,c.fwd,r,r,16);
                    hitSphere(c,p,l,loc,r,1f/Math.max(1,c.tier),new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,36,1),0);
                    pull(p,loc,r,0,.77);
                }
            }
            case "sol_moc" -> {
                if(c.slot==4){
                    if(t==5||t==12||t==20||t==26){
                        float healed=0;
                        double radius=t==20?4.5:r;
                        for(var e:MagicDamage.targets(l,new AABB(v,v).inflate(radius,3,radius),
                            e->validTarget(p,e)&&e.position().subtract(v).horizontalDistance()<=radius&&clear(l,v.add(0,1,0),e))){
                            if(t<=12&&!MagicDamage.boss(e)){
                                var pull=v.subtract(e.position()).multiply(1,0,1);
                                var force=pull.normalize().scale(Math.min(.75,pull.length()*.35));
                                e.push(force.x,.09,force.z);
                            }
                            if(t==5||t==20)MagicDamage.applyRoot(e,26);
                            else e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,22,MagicDamage.boss(e)?0:3));
                            if(t==12)continue;
                            float hp=e.getHealth();
                            if(c.damage.pulse(p,e,4,t==5?.2f:t==20?.5f:.3f)){
                                SolMagicNet.hit(p,e);
                                healed+=Math.max(0,hp-e.getHealth())*.18f;
                            }
                        }
                        if(healed>0&&c.stored<8f){
                            float grant=Math.min(healed,8f-c.stored);
                            c.stored+=grant;
                            Training.heal(p,p,grant);
                        }
                        l.playSound(null,v.x,v.y,v.z,SoundEvents.WOOD_BREAK,SoundSource.PLAYERS,.9f,t==20?.55f:1.25f);
                    }
                }else if(c.slot==3){if(t%32==0)Training.heal(p,p,1.0f*SolPlayerMagic.healPower(p));}
                else if(t%12==1)hitSphere(c,p,l,v,r,12f/c.durationTicks,new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,24,4),0);
            }
        }
    }
    public static void serverTick(MinecraftServer server) {
        if (!SHIELD_EXPIRE.isEmpty()) {
            for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                Long exp = SHIELD_EXPIRE.get(sp.getUUID());
                if (exp != null && sp.serverLevel().getGameTime() >= exp) endShield(sp);
            }
        }
        if (!DASHES.isEmpty()) {
            for (ActiveDash d : List.copyOf(DASHES)) {
                ServerPlayer p = server.getPlayerList().getPlayer(d.casterId);
                if (p == null || !p.isAlive() || p.serverLevel() != d.level) { DASHES.remove(d); continue; }
                for (LivingEntity le : MagicDamage.targets(d.level, p.getBoundingBox().inflate(1.6), e -> validTarget(p, e))) {
                    if (d.hit.add(le.getUUID())) {
                        if (MagicDamage.hit(p, le, d.dmg, 3)) SolMagicNet.hit(p, le);
                        if (d.igniteSec > 0){le.igniteForSeconds(d.igniteSec);SkillMarks.fire(p,le,3);}
                    }
                }
                if (--d.ticksLeft <= 0) DASHES.remove(d);
            }
        }
        if (ACTIVE.isEmpty()) return;
        for (DelayedCast c : List.copyOf(ACTIVE)) {
            ServerPlayer p = server.getPlayerList().getPlayer(c.casterId);
            if (p == null || !p.isAlive() || p.serverLevel() != c.level || !c.powerId.equals(SolPlayerMagic.getPowerId(p))) { ACTIVE.remove(c); continue; }
            c.age++;
            if(c.slot!=5&&!c.powerId.equals("sol_gio")){
                timed(p,c);
                if(c.age>=(c.release<0?c.durationTicks:c.release+25))ACTIVE.remove(c);
                continue;
            }
            if(c.powerId.equals("sol_gio")&&c.slot==4&&c.age%3==0)pull(p,c.target,c.radius,.34,.25);
            switch (c.powerId) {
                case "sol_hoa" -> { // Nhật Viêm impact at tick 56 + 7 flame pillars at tick 64
                    if(c.age==56){
                        TempTerrainManager.crater(p,c.target,c.tier==3?9:7,c.tier==3?4:3,200,TempTerrainManager.CraterStyle.SCORCHED);
                        hitSphere(c,p, c.level, c.target, c.radius*.65, .65f, null, 6);
                        c.level.playSound(null, c.target.x, c.target.y, c.target.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.4f, 0.48f);
                    }else if(c.age==64){
                        double baseR=Math.max(6.0,c.radius*0.45);
                        float pillarDmg=8.0f*SolPlayerMagic.abilityPower(p,4);
                        for(int i=0;i<7;i++){
                            double ang=i*2.39996+(i%3)*.18;
                            double rad=baseR+(i%3)*2.2;
                            Vec3 col=c.target.add(Math.cos(ang)*rad,0,Math.sin(ang)*rad);
                            for(var e:MagicDamage.targets(c.level,new AABB(col,col).inflate(2.2,6,2.2),ev->validTarget(p,ev))){
                                if(MagicDamage.horizontalSq(e,col)>2.2*2.2)continue;
                                if(c.damage.shard(p,e,5,pillarDmg))SolMagicNet.hit(p,e);
                                e.igniteForSeconds(4);
                            }
                        }
                        c.level.playSound(null, c.target.x, c.target.y, c.target.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0f, 0.72f);
                    }else if(c.age==76||c.age==92){
                        hitSphere(c,p, c.level, c.target, c.radius, .10f, null, 3);
                    }
                }
                case "sol_loi" -> { // Thiên Lôi per-bolt hit
                    if (c.step < (14+4*Math.max(0,c.tier-1))*c.age/100) {
                        double ang = c.step * 2.39996;
                        double rad = (c.step == 0) ? 0.0 : 3.5+8*Math.sqrt(c.level.random.nextDouble());
                        Vec3 pt = c.target.add(Math.cos(ang) * rad, 0, Math.sin(ang) * rad);
                        if(c.step%3==2)TempTerrainManager.crater(p,pt,1.5,1,120,TempTerrainManager.CraterStyle.SCORCHED);
                        broadcast(p,c.level,"sol_loi",NEXT_ID.getAndIncrement(),2,pt.add(0,16,0),pt,c.fwd,2.4f,3.2f,20);
                        spawnVisualLightning(c.level, pt.x, pt.y, pt.z);
                        float boltDmg=8.0f*SolPlayerMagic.abilityPower(p,4);
                        for(var e:MagicDamage.targets(c.level,new AABB(pt,pt).inflate(2.4,5,2.4),ev->validTarget(p,ev))){
                            if(MagicDamage.horizontalSq(e,pt)>2.4*2.4)continue;
                            if(c.damage.shard(p,e,5,boltDmg))SolMagicNet.hit(p,e);
                            MagicDamage.applyShock(e,12);
                        }
                        for(var e:MagicDamage.targets(c.level,new AABB(pt,pt).inflate(6.0),
                                e->validTarget(p,e)&&e.isInWaterOrRain()&&e.distanceToSqr(pt)>5.76&&e.distanceToSqr(pt)<=36.0))
                            if(c.damage.shard(p,e,5,boltDmg*0.5f))SolMagicNet.hit(p,e);
                        c.step++;
                    }
                }
                case "sol_thuy" -> {
                    if(c.age==72){
                        hitSphere(c,p,c.level,c.origin,12.0,1f,new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,1),0);
                        c.level.playSound(null,c.origin.x,c.origin.y,c.origin.z,SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,1.4f,0.52f);
                        break;
                    }
                    if(c.age>72||c.age%4!=0)break;
                    Vec3 side=new Vec3(-c.fwd.z,0,c.fwd.x);
                    double offset=26.0*(1.0-c.age/72.0);
                    for(int sign:new int[]{-1,1}){
                        if(offset==0&&sign==1)continue;
                        Vec3 front=c.origin.add(side.scale(sign*offset));
                        TempTerrainManager.wave(p,front,side.scale(-sign));
                        for(var mob:MagicDamage.targets(c.level,new AABB(front,front).inflate(9,6,9),e->validTarget(p,e))){
                            Vec3 delta=mob.position().subtract(front);
                            if(Math.abs(delta.dot(side))>2.2||Math.abs(delta.dot(c.fwd))>10)continue;
                            if(offset>0&&!MagicDamage.boss(mob))mob.push(-sign*side.x*.78,.32,-sign*side.z*.78);
                            if(c.damage.pulse(p,mob,5,.5f))SolMagicNet.hit(p,mob);
                        }
                    }
                }
                case "sol_bong_toi" -> { // Nhật Thực 8s sinking swamp: 25% opening burst + 12 pulses
                    if (c.age == 1) {
                        hitSphere(c, p, c.level, c.target, c.radius, 0.25f, null, 0);
                        c.level.playSound(null, c.target.x, c.target.y, c.target.z, SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 1.0f, 0.55f);
                    } else if (c.age % 12 == 0 && c.age <= 144) {
                        AABB box = new AABB(c.target.x - c.radius, c.target.y - 4, c.target.z - c.radius, c.target.x + c.radius, c.target.y + 6, c.target.z + c.radius);
                        for (LivingEntity le : MagicDamage.targets(c.level, box, e -> validTarget(p, e))) {
                            if (Math.hypot(le.getX() - c.target.x, le.getZ() - c.target.z) > c.radius) continue;
                            le.setDeltaMovement(le.getDeltaMovement().x * 0.4, Math.min(le.getDeltaMovement().y, -0.22), le.getDeltaMovement().z * 0.4);
                            le.hurtMarked = true;
                            le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 24, MagicDamage.boss(le) ? 1 : 2));
                            MagicDamage.applyShadowWeaken(le, 30, true);
                            if (c.damage.pulse(p, le, 5, 0.75f / 12f)) SolMagicNet.hit(p, le);
                        }
                    }
                }
                case "sol_anh_sang" -> { // Six pulses, starting when the column reaches the surface.
                    int elapsed=c.age-LIGHT_DROP;
                    if(elapsed==0)c.level.playSound(null,c.target.x,c.target.y,c.target.z,SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,1f,1.55f);
                    if (elapsed>=0 && elapsed<36 && elapsed%6==0) {
                        Vec3 o = c.origin, dir = c.target.subtract(o);
                        double len = Math.max(0.1, dir.length());
                        dir = dir.scale(1.0 / len);
                        AABB box = new AABB(o, c.target).inflate(c.radius + 1.0);
                        for (LivingEntity le : MagicDamage.targets(c.level, box, e -> e.isAlive())) {
                            Vec3 rel = le.getBoundingBox().getCenter().subtract(o);
                            double af = rel.dot(dir);
                            if (af < -0.5 || af > len) continue;
                            if (rel.subtract(dir.scale(af)).length() > c.radius + le.getBbWidth() * 0.5) continue;
                            if (SolPassives.friend(p,le)) {
                                if(le.removeEffect(MobEffects.POISON)|le.removeEffect(MobEffects.WEAKNESS)|le.removeEffect(MobEffects.MOVEMENT_SLOWDOWN))Training.support(p,le,1);
                                if(elapsed==0)Training.heal(p,le,4.0f*SolPlayerMagic.healPower(p));
                            } else if (validTarget(p, le)) {
                                if (c.damage.pulse(p, le, 5, 1f / 6f)) SolMagicNet.hit(p, le);
                                le.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
                            }
                        }
                    }
                }
                case "sol_bang" -> { // Đêm Trắng 9s shatter + 6 frost-storm pulses + real freeze
                    if (c.age == 18) {
                        hitSphere(c,p, c.level, c.target, c.radius, 0.34f, null, 0);
                        for(var le:MagicDamage.targets(c.level,new AABB(c.target,c.target).inflate(c.radius,5,c.radius),e->validTarget(p,e)))
                            if(MagicDamage.horizontalSq(le,c.target)<=c.radius*c.radius)MagicDamage.applyFreeze(le,50,2);
                        c.level.playSound(null, c.target.x, c.target.y, c.target.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.3f, 0.7f);
                    } else if (c.age > 18 && c.age % 15 == 3 && c.age <= 108) {
                        hitSphere(c, p, c.level, c.target, c.radius, 0.11f, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 2), 0);
                        for(var le:MagicDamage.targets(c.level,new AABB(c.target,c.target).inflate(c.radius,5,c.radius),e->validTarget(p,e)))
                            if(MagicDamage.horizontalSq(le,c.target)<=c.radius*c.radius)le.setTicksFrozen(Math.max(le.getTicksFrozen(),MagicDamage.boss(le)?90:140));
                    }
                    if (c.age % 20 == 0 && p.position().distanceToSqr(c.target) <= c.radius * c.radius) {
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 35, 1, true, false));
                    }
                }
                case "sol_gio" -> {
                    if(c.slot==4){
                        if(c.age%6==0)hitSphere(c,p,c.level,c.target,c.radius,.2f,null,0);
                        break;
                    }
                    if(c.age%20!=0)break;
                    int beat=c.age/20;
                    c.level.playSound(null,c.target.x,c.target.y,c.target.z,SoundEvents.ENDER_DRAGON_FLAP,
                        SoundSource.PLAYERS,.78f,.75f+beat*.13f);
                    for(var e:MagicDamage.targets(c.level,new AABB(c.target,c.target).inflate(c.radius,6,c.radius),
                        e->validTarget(p,e)&&clear(c.level,c.target.add(0,1,0),e))){
                        var delta=e.position().subtract(c.target).multiply(1,0,1);
                        if(delta.length()>c.radius)continue;
                        if(c.damage.pulse(p,e,5,beat==6?.30f:.14f))SolMagicNet.hit(p,e);
                        if(!(e instanceof net.minecraft.world.entity.Mob)||MagicDamage.boss(e))continue;
                        var radial=delta.length()<.05?c.fwd:delta.normalize();
                        var impulse=radial.scale(beat==6?.82:-Math.min(delta.length()*.2,.24+beat*.085))
                            .add(radial.cross(new Vec3(0,1,0)).scale(beat==2||beat==3?.52:0));
                        e.push(impulse.x,beat==6?.4:beat==3?.28:.06,impulse.z);
                    }
                }
                case "sol_moc" -> { // Rừng Thức 8s: damage enemies + heal allies
                    if (c.age % 16 == 1) {
                        hitSphere(c, p, c.level, c.target, c.radius, 0.1f, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), 0);
                        AABB hbox = new AABB(c.target.x - c.radius, c.target.y - 3, c.target.z - c.radius, c.target.x + c.radius, c.target.y + 6, c.target.z + c.radius);
                        for (LivingEntity ally : MagicDamage.targets(c.level, hbox, e -> e.isAlive() && (SolPassives.friend(p,e)))) {
                            if (Math.hypot(ally.getX() - c.target.x, ally.getZ() - c.target.z) > c.radius) continue;
                            Training.heal(p,ally,2.5f*SolPlayerMagic.healPower(p));
                            if(ally.removeEffect(MobEffects.POISON)|ally.removeEffect(MobEffects.WEAKNESS))Training.support(p,ally,1);
                        }
                    }
                }
                case "sol_thach" -> { // Địa Thành 6s seismic quake from raised pillar
                    if (c.age == 10 || c.age == 60) TempTerrainManager.fissures(p, c.target);
                    if (c.age % 15 == 1) {
                        hitSphere(c, p, c.level, c.target, c.radius, 1f / 8f, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), 0);
                        for(var le:MagicDamage.targets(c.level,new AABB(c.target,c.target).inflate(c.radius,5,c.radius),e->validTarget(p,e)))
                            if(MagicDamage.horizontalSq(le,c.target)<=c.radius*c.radius)le.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,30,0));
                        c.level.playSound(null, c.target.x, c.target.y, c.target.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0f, 0.5f);
                    }
                }
            }
            if (c.age >= c.durationTicks) ACTIVE.remove(c);
        }
    }
}
