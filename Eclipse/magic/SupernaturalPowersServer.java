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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Batch 2 — 5 Supernatural Powers (25 skills + 5 passives):
 *  Khe Giờ, Dịch Chuyển, Phân Thân, Tơ Tuyến, Hộ Linh.
 */
public final class SupernaturalPowersServer {
    public static final Set<String> POWER_IDS = Set.of(
        "sol_khe_gio", "sol_dich_chuyen", "sol_phan_than", "sol_to_tuyen", "sol_ho_linh"
    );

    private static final AtomicInteger NEXT_ID = new AtomicInteger(30000);
    private static final List<DelayedCast> ACTIVE = new ArrayList<>();
    private record Mark(ServerLevel level, String power, Vec3 point, float hp, long until, int slot, int cooldown) {}
    private static final Map<UUID,Mark> marks = new HashMap<>();
    private static final Map<UUID, Long> SILK_MARK = new HashMap<>();
    private static final Map<UUID, Long> SPIRIT_ASSIST_CD = new HashMap<>();
    private static final Map<UUID, Long> SKY_CLOUD_UNTIL = new HashMap<>();
    private static final Map<UUID, long[]> BLINK_KILL_WINDOW = new HashMap<>();
    private static final Map<UUID, Long> BLINK_NEXT_HIT = new HashMap<>();
    private static final Map<UUID, UUID> BLINK_TARGET = new HashMap<>();
    private static final Map<UUID, Long> BLINK_PASSIVE_CD = new HashMap<>();
    private static final Map<UUID, Long> CLONE_MANA_CD = new HashMap<>();
    private static final Map<UUID, Long> SPIRIT_GUARD_CD = new HashMap<>();
    private static final Set<UUID> SPIRIT_MERGE = new HashSet<>();
    private static final Map<UUID, Long> SPIRIT_MERGE_END = new HashMap<>();
    private static final Map<UUID, Long> SPIRIT_MERGE_PROJ_CD = new HashMap<>();
    private static final Map<UUID, Long> SPIRIT_COUNTER_CD = new HashMap<>();

    public static void reset() {
        ACTIVE.clear();
        marks.clear();
        hooks.clear();
        SILK_MARK.clear();
        SPIRIT_ASSIST_CD.clear();
        SKY_CLOUD_UNTIL.clear();
        BLINK_KILL_WINDOW.clear();
        BLINK_NEXT_HIT.clear();
        BLINK_TARGET.clear();
        BLINK_PASSIVE_CD.clear();
        CLONE_MANA_CD.clear();
        SPIRIT_GUARD_CD.clear();
        SPIRIT_MERGE.clear();
        SPIRIT_MERGE_END.clear();
        SPIRIT_MERGE_PROJ_CD.clear();
        SPIRIT_COUNTER_CD.clear();
    }

    private static final class DelayedCast {
        final MagicDamage damage=new MagicDamage();
        final int castId;
        final UUID casterId;
        final ServerLevel level;
        final String powerId;
        final Vec3 origin, target, fwd;
        final float radius;
        final int durationTicks;
        final float charge = ChargeSystem.factor();
        int age = 0,slot;
        final Map<UUID,Float> echo=new HashMap<>();
        final java.util.Set<UUID> slowed=new java.util.HashSet<>();
        DelayedCast(int castId, UUID casterId, ServerLevel level, String powerId,
                    Vec3 origin, Vec3 target, Vec3 fwd, float radius, int durationTicks) {
            this.castId = castId; this.casterId = casterId; this.level = level;
            this.powerId = powerId; this.origin = origin; this.target = target;
            this.fwd = fwd; this.radius = radius; this.durationTicks = durationTicks;
        }
    }

    public static void install() {
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent ev)->{
            if(!(ev.getSource().getEntity() instanceof ServerPlayer p))return;
            long[] win=BLINK_KILL_WINDOW.get(p.getUUID());
            if(win==null)return;
            long now=p.serverLevel().getGameTime();
            if(now<=win[1]){
                int slot=(int)win[0];
                int left=SolPlayerMagic.cooldownLeft(p,slot);
                if(left>0)SolPlayerMagic.reduceCooldown(p,slot,(left*2)/5);
                BLINK_KILL_WINDOW.remove(p.getUUID());
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("solrpg.magic.blink.refund"),true);
            }else BLINK_KILL_WINDOW.remove(p.getUUID());
        });
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post ev)->{
            if(ev.getNewDamage()>0&&ev.getSource().getEntity() instanceof LivingEntity attacker&&attacker!=ev.getEntity())SkillMarks.attack(attacker);
            if(!(ev.getSource().getEntity() instanceof ServerPlayer p)||ev.getNewDamage()<=0||ev.getEntity()==p)return;
            for(var a:ACTIVE){
                if(!a.casterId.equals(p.getUUID()))continue;
                if(a.powerId.equals("sol_khe_gio")&&((a.slot==5&&a.age<160)||(a.slot==4&&a.age<90&&ev.getEntity().position().distanceToSqr(a.target)<=a.radius*a.radius))){
                    a.echo.merge(ev.getEntity().getUUID(),ev.getNewDamage(),Float::sum);
                }
            }
            if(ev.getSource().getDirectEntity()==p&&!ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)
                    &&!ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.MAGIC)&&"sol_ho_linh".equals(SolPlayerMagic.getPowerId(p))){
                if(SPIRIT_MERGE.contains(p.getUUID())){
                    long clock=p.level().getGameTime();
                    if(clock<SPIRIT_ASSIST_CD.getOrDefault(p.getUUID(),0L))return;
                    SPIRIT_ASSIST_CD.put(p.getUUID(),clock+16);
                    Vec3 eye=p.getEyePosition(),aim=p.getLookAngle().normalize();
                    Vec3 end=eye.add(aim.scale(10.0));
                    MagicDamage.passive(()->hitLine(p,p.serverLevel(),eye,aim,10.0,1.25,8f,null,1));
                    broadcast(p,p.serverLevel(),"sol_ho_linh",NEXT_ID.getAndIncrement(),2,eye,end,aim,1.5f,2.0f,10);
                }else{
                    var spirit=Companions.spirit(p);
                    if(spirit==null||spirit.stationed)return;
                    spirit.strike();
                    long now=p.serverLevel().getGameTime();
                    if(now>=SPIRIT_ASSIST_CD.getOrDefault(p.getUUID(),0L)){
                        SPIRIT_ASSIST_CD.put(p.getUUID(),now+8L);
                        MagicDamage.passive(()->MagicDamage.hit(p,ev.getEntity(),4.5f*SolPlayerMagic.abilityPower(p),1));
                        broadcast(p,p.serverLevel(),"sol_ho_linh",NEXT_ID.getAndIncrement(),2,spirit.position().add(0,1,0),ev.getEntity().getBoundingBox().getCenter(),p.getLookAngle(),1,1.5f,8);
                    }
                }
            }
        });
        // Passive Vệ Chủ (Hộ Linh): -10% first direct hit when spirit active nearby (12s ICD; off during Hợp Linh)
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre ev) -> {
            if (ev.getSource().getEntity() instanceof ServerPlayer atk && ev.getEntity() != atk && ev.getNewDamage() > 0f) {
                Long nextExp = BLINK_NEXT_HIT.get(atk.getUUID());
                if (nextExp != null) {
                    if (atk.serverLevel().getGameTime() <= nextExp && validTarget(atk, ev.getEntity())) {
                        BLINK_NEXT_HIT.remove(atk.getUUID());
                        ev.setNewDamage(ev.getNewDamage() * 1.25f);
                    } else if (atk.serverLevel().getGameTime() > nextExp) {
                        BLINK_NEXT_HIT.remove(atk.getUUID());
                    }
                }
            }
            if (ev.getSource().getDirectEntity() instanceof ServerPlayer atk && SPIRIT_MERGE.contains(atk.getUUID()) && ev.getNewDamage() > 0) {
                ev.setNewDamage(ev.getNewDamage() * 1.35f);
            }
            if (!(ev.getEntity() instanceof ServerPlayer p)) return;
            if (!"sol_ho_linh".equals(SolPlayerMagic.getPowerId(p))) return;
            if (SPIRIT_MERGE.contains(p.getUUID())) {
                Training.defend(p,ev.getSource().getEntity(),ev.getNewDamage()*.4f);
                ev.setNewDamage(ev.getNewDamage() * 0.60f);
                return;
            }
            long now = p.serverLevel().getGameTime();
            var companion=Companions.spirit(p); Vec3 sp=companion==null?null:companion.position();
            if (sp != null && p.position().distanceTo(sp) <= 10.0) {
                if (now >= SPIRIT_GUARD_CD.getOrDefault(p.getUUID(), 0L)) {
                    SPIRIT_GUARD_CD.put(p.getUUID(), now + 200L);
                    Training.defend(p,ev.getSource().getEntity(),ev.getNewDamage()*.15f);
                    ev.setNewDamage(ev.getNewDamage() * 0.85f);
                }
            }
        });
    }

    public static boolean hasActiveCast(ServerPlayer p) {
        for (DelayedCast c : ACTIVE) if (c.casterId.equals(p.getUUID())) return true;
        return false;
    }

    record Hook(ServerLevel level,Vec3 point,UUID target,long until){}
    private static final Map<UUID,Hook> hooks=new HashMap<>();
    private static void clearMark(ServerPlayer p,Mark m){
        broadcast(p,m.level,m.power,0,m.slot+1,m.point,m.point,Vec3.ZERO,0,0,0);
    }
    private static void unfreezeSlowed(DelayedCast c) {
        if (!"sol_khe_gio".equals(c.powerId) || c.slot != 4 || c.slowed.isEmpty()) return;
        for (UUID sid : c.slowed) {
            if (c.level.getEntity(sid) instanceof net.minecraft.world.entity.projectile.Projectile shot) {
                shot.setNoGravity(false);
            }
        }
        c.slowed.clear();
    }
    public static void cancelPlayer(ServerPlayer p) {
        if(hooks.remove(p.getUUID())!=null)
            broadcast(p,p.serverLevel(),"sol_to_tuyen",0,2,p.position(),p.position(),Vec3.ZERO,0,0,0);
        UUID id = p.getUUID();
        SKY_CLOUD_UNTIL.remove(id);
        SPIRIT_ASSIST_CD.remove(id);
        SPIRIT_MERGE_PROJ_CD.remove(id);
        SPIRIT_COUNTER_CD.remove(id);
        BLINK_KILL_WINDOW.remove(id);
        BLINK_NEXT_HIT.remove(id);
        BLINK_PASSIVE_CD.remove(id);
        CLONE_MANA_CD.remove(id);
        SPIRIT_GUARD_CD.remove(id);
        for (var it = ACTIVE.iterator(); it.hasNext(); ) {
            DelayedCast c = it.next();
            if (c.casterId.equals(id)) {
                unfreezeSlowed(c);
                it.remove();
            }
        }
        Mark mark = marks.remove(id);
        if(mark!=null) clearMark(p,mark);
        BLINK_TARGET.remove(id);
        unmerge(p);
    }

    private static boolean validTarget(ServerPlayer caster, Entity e) {
        if(MagicDamage.isAlly(caster,e))return false;
        if(e.isAlliedTo(caster)||caster.isAlliedTo(e))return false;
        if (!(e instanceof LivingEntity le) || !le.isAlive() || le.isSpectator()) return false;
        if (le.getUUID().equals(caster.getUUID())) return false;
        if (le instanceof TamableAnimal ta && caster.getUUID().equals(ta.getOwnerUUID())) return false;
        if (le instanceof ServerPlayer sp && sp.isCreative()) return false;
        return true;
    }

    private static Vec3 aimPoint(ServerPlayer p, double maxRange) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(p.getLookAngle().scale(maxRange));
        BlockHitResult hit = p.serverLevel().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() == HitResult.Type.BLOCK) return hit.getLocation();
        Vec3 fwd = CutSpaceServer.horizontalForward(p);
        Vec3 fb = p.position().add(fwd.scale(Math.min(12.0, maxRange)));
        BlockHitResult down = p.serverLevel().clip(new ClipContext(fb.add(0, 6, 0), fb.add(0, -14, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return down.getType() == HitResult.Type.BLOCK ? down.getLocation() : fb;
    }

    private static void broadcast(ServerPlayer caster, ServerLevel lvl, String powerId, int id, int idx, Vec3 o, Vec3 t, Vec3 fwd, float rHit, float rVis, int dur) {
        PacketDistributor.sendToPlayersNear(lvl, null, o.x, o.y, o.z, 96.0,
            new SolMagicNet.NaturalVfxPayload(caster.getId(), id, powerId, (byte) idx, o.x, o.y, o.z, t.x, t.y, t.z, (float) fwd.x, (float) fwd.z, rHit, rVis, dur, lvl.getRandom().nextLong()));
    }

    private static void hitSphere(DelayedCast cast,ServerPlayer p, ServerLevel lvl, Vec3 c, double r, float dmg, MobEffectInstance eff) {
        AABB box = new AABB(c.x - r, c.y - 3, c.z - r, c.x + r, c.y + 6, c.z + r);
        for (LivingEntity le : MagicDamage.targets(lvl, box, e -> validTarget(p, e))) {
            if (Math.hypot(le.getX() - c.x, le.getZ() - c.z) > r) continue;
            if ((cast==null?MagicDamage.hit(p,le,dmg*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor(),1):cast.damage.pulse(p,le,cast.slot,dmg))) SolMagicNet.hit(p,le);
            if (eff != null) le.addEffect(new MobEffectInstance(eff));
        }
    }

    private static void hitLine(ServerPlayer p, ServerLevel lvl, Vec3 o, Vec3 fwd, double range, double halfW, float dmg, MobEffectInstance eff, int slot) {
        Vec3 dir = fwd.lengthSqr() > 1e-6 ? fwd.normalize() : new Vec3(0, 0, 1);
        AABB box = new AABB(o.x - range, o.y - range, o.z - range, o.x + range, o.y + range, o.z + range);
        for (LivingEntity le : MagicDamage.targets(lvl, box, e -> validTarget(p, e))) {
            if(!p.hasLineOfSight(le)||MagicDamage.contact(le,o,o.add(dir.scale(range)),halfW)==null)continue;
            if (MagicDamage.hit(p,le,dmg*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor(),slot)) SolMagicNet.hit(p,le);
            if (eff != null) le.addEffect(new MobEffectInstance(eff));
        }
    }

    static void triggerBlinkPassive(ServerPlayer p) {
        long now = p.serverLevel().getGameTime();
        if (now >= BLINK_PASSIVE_CD.getOrDefault(p.getUUID(), 0L)) {
            BLINK_PASSIVE_CD.put(p.getUUID(), now + 120L);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20, 0, true, false));
        }
    }
    static void armBlinkKillWindow(ServerPlayer p, int slot) {
        BLINK_KILL_WINDOW.put(p.getUUID(), new long[]{slot, p.serverLevel().getGameTime() + 50L});
    }
    private static void detonateTimeCage(ServerPlayer p, DelayedCast c) {
        unfreezeSlowed(c);
        hitSphere(c, p, c.level, c.target, c.radius, 1f, null);
        for (var entry : c.echo.entrySet()) {
            if (c.level.getEntity(entry.getKey()) instanceof LivingEntity e && validTarget(p, e))
                MagicDamage.hit(p, e, Math.min(entry.getValue() * 0.35f, MagicDamage.skillBase(p, 4) * SolPlayerMagic.abilityPower(p, 3) * 0.85f), 4);
        }
        c.level.playSound(null, c.target.x, c.target.y, c.target.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2f, 0.7f);
    }

    static void refund(ServerPlayer p){
        long now=p.level().getGameTime();
        if(CLONE_MANA_CD.getOrDefault(p.getUUID(),0L)>now)return;
        CLONE_MANA_CD.put(p.getUUID(),now+240);
        SolPlayerMagic.restoreMana(p,.10f*SolPlayerMagic.maxMana(p));
    }
    /** Projectile auto-block cooldown scaling with Mastery 0..50 (6.0s -> 3.0s). */
    public static int spiritProjBlockCd(ServerPlayer p) {
        return Math.max(60, 120 - (int) (SolPlayerMagic.mastery(p) * 1.2f));
    }

    /** Stamina cost multiplier for Epic Fight Guard while Hộ Linh / S5 is active. */
    public static float spiritGuardStaminaMul(ServerPlayer p) {
        if (!"sol_ho_linh".equals(SolPlayerMagic.getPowerId(p))) return 1.0f;
        if (isMerged(p)) return 0.65f;
        var sp = Companions.spirit(p);
        if (sp != null && p.position().distanceToSqr(sp.position()) <= 100.0) return 0.80f;
        return 1.0f;
    }

    /** Called on Epic Fight parry: plays counter clip (24t) + 4.5m knockback shockwave on 5s ICD. */
    public static void triggerSpiritParryCounter(ServerPlayer p) {
        if (!"sol_ho_linh".equals(SolPlayerMagic.getPowerId(p))) return;
        if (!isMerged(p) && Companions.spirit(p) == null) return;
        PacketDistributor.sendToPlayersNear(p.serverLevel(), null,
            p.getX(), p.getY(), p.getZ(), 96.0,
            new SolMagicNet.Motion(p.getId(), "sol_ho_linh", 11, 0));
        long now = p.serverLevel().getGameTime();
        if (now < SPIRIT_COUNTER_CD.getOrDefault(p.getUUID(), 0L)) return;
        SPIRIT_COUNTER_CD.put(p.getUUID(), now + 100L);
        Vec3 o = p.getEyePosition().add(0, -0.35, 0);
        Vec3 dir = p.getLookAngle().normalize();
        double range = 4.5;
        double cosMin = Math.cos(Math.toRadians(60));
        float dmg = 10f * SolPlayerMagic.abilityPower(p);
        for (var e : MagicDamage.targets(p.serverLevel(), p.getBoundingBox().inflate(range), ev -> validTarget(p, ev))) {
            if (MagicDamage.cone(e, o, dir, range, cosMin) == null) continue;
            MagicDamage.passive(() -> MagicDamage.hit(p, e, dmg, 1));
            e.knockback(0.55, p.getX() - e.getX(), p.getZ() - e.getZ());
        }
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0f, 1.2f);
        p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, o.x + dir.x * 1.6, o.y, o.z + dir.z * 1.6, 12, 0.5, 0.3, 0.5, 0.08);
    }

    static boolean isMerged(ServerPlayer p){return SPIRIT_MERGE.contains(p.getUUID());}
    static void wardFx(ServerPlayer p,Vec3 point,int duration){
        broadcast(p,p.serverLevel(),"sol_ho_linh",NEXT_ID.getAndIncrement(),3,point,point,CutSpaceServer.horizontalForward(p),7,7.5f,duration);
    }
    static void merge(ServerPlayer p){
        SPIRIT_MERGE.add(p.getUUID());
        SPIRIT_MERGE_END.put(p.getUUID(), p.level().getGameTime() + 500L);
    }
    static float consumeSilkMark(LivingEntity target, long now) {
        Long exp = SILK_MARK.get(target.getUUID());
        if (exp != null && exp > now) {
            SILK_MARK.remove(target.getUUID());
            return 1.15f;
        }
        return 1.0f;
    }
    static void unmerge(ServerPlayer p){
        SPIRIT_MERGE_END.remove(p.getUUID());
        if(!SPIRIT_MERGE.remove(p.getUUID()))return;
        p.removeEffect(MobEffects.DIG_SPEED);
        p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        SolPlayerMagic.startCooldown(p,4,1300);
        broadcast(p,p.serverLevel(),"sol_ho_linh",NEXT_ID.getAndIncrement(),5,p.position(),p.position(),CutSpaceServer.horizontalForward(p),0,0,0);
    }
    static void iceCage(ServerPlayer p,Vec3 pos){
        broadcast(p,p.serverLevel(),"sol_bang",NEXT_ID.getAndIncrement(),4,pos,pos,CutSpaceServer.horizontalForward(p),1,2,28);
    }
    static void companionFx(ServerPlayer p,int slot,Vec3 a,Vec3 b){
        broadcast(p,p.serverLevel(),SolPlayerMagic.getPowerId(p),NEXT_ID.getAndIncrement(),slot+1,a,b,CutSpaceServer.horizontalForward(p),2,3,24);
    }
    static int icons(ServerPlayer p,String power){
        var id=p.getUUID();
        long now=p.level().getGameTime();
        if(power.equals("sol_to_tuyen")){
            Hook h=hooks.get(id);
            if(h!=null&&h.level==p.level()&&h.until>now){
                if(h.target==null)return 2;
                return h.level.getEntity(h.target) instanceof LivingEntity e&&validTarget(p,e)
                    &&p.hasLineOfSight(e)&&e.distanceTo(p)<=24?2:0;
            }
            return SKY_CLOUD_UNTIL.getOrDefault(id,0L)>now?2:0;
        }
        if(power.equals("sol_khe_gio")){
            for(var c:ACTIVE)if(c.casterId.equals(id)&&c.level==p.level()&&c.powerId.equals("sol_khe_gio")&&c.slot==4&&c.age>=10)return 8;
        }
        var mark=marks.get(id);
        return mark!=null&&mark.power.equals(power)&&mark.level==p.level()&&mark.until>now
            &&Companions.safe(p,mark.point)?1<<mark.slot:0;
    }
    public static boolean activate(ServerPlayer p, String powerId, SolMagicRegistry.SkillSpec spec, int slot) {
        if(powerId.equals("sol_phan_than")||powerId.equals("sol_ho_linh"))return Companions.cast(p,spec);
        Vec3 blink=spec.slug().equals("nhay_buoc")?Companions.destination(p,6+.24*SolPlayerMagic.mastery(p)):null;
        if(spec.slug().equals("nhay_buoc")&&(blink==null||blink.distanceToSqr(p.position())<=.01))return false;
        boolean anchor=spec.slug().equals("quay_ve")||spec.slug().equals("dau_neo");
        var owner=p.getUUID();
        if(spec.slug().equals("keo_chi")){
            Hook hook=hooks.remove(owner);
            if(hook!=null&&hook.level==p.level()&&hook.until>p.level().getGameTime()){
                Vec3 end=hook.point;
                if(hook.target!=null){
                    if(!(hook.level.getEntity(hook.target) instanceof LivingEntity e)||!validTarget(p,e)||!p.hasLineOfSight(e)||e.distanceTo(p)>24)return false;
                    end=e.getBoundingBox().getCenter();
                    Vec3 pull=p.position().subtract(end).normalize().scale(e.getMaxHealth()>120?.45:1.65);
                    if(!MagicDamage.boss(e)){e.push(pull.x,.28,pull.z);e.hurtMarked=true;}
                    float mul=consumeSilkMark(e,hook.level.getGameTime());
                    if(MagicDamage.hit(p,e,12f*SolPlayerMagic.abilityPower(p)*mul,1)) SolMagicNet.hit(p,e);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,1));
                }else{
                    Vec3 dash=p.getLookAngle().normalize().scale(1.45).add(0,0.35,0);
                    p.setDeltaMovement(dash);p.hurtMarked=true;
                    p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,45,0,true,false));
                }
                broadcast(p,hook.level,powerId,NEXT_ID.getAndIncrement(),2,p.getEyePosition(),end,p.getLookAngle(),1,2,12);
                return true;
            }
            Long skyUntil=SKY_CLOUD_UNTIL.get(owner);
            if(skyUntil!=null&&skyUntil>p.level().getGameTime()){
                if(SolPlayerMagic.cooldownLeft(p,slot)>0)return false;
                if(!SolPlayerMagic.consumeMana(p,spec.manaCost()))return false;
                SKY_CLOUD_UNTIL.remove(owner);
                Vec3 aim=p.getLookAngle().normalize();
                Vec3 chest=p.position().add(0,1.15,0);
                p.setDeltaMovement(aim.scale(1.45).add(0,0.42,0));p.hurtMarked=true;
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,50,0,true,false));
                SolPlayerMagic.startCooldown(p,slot,Math.max(spec.cooldownTicks(),24));
                broadcast(p,p.serverLevel(),powerId,NEXT_ID.getAndIncrement(),2,chest,chest.add(aim.scale(14)),aim,1,2,12);
                return true;
            }
        }
        Mark mark=marks.get(owner);
        if(anchor && mark!=null && mark.power.equals(powerId) && mark.slot==slot){
            if(mark.level!=p.serverLevel() || mark.until<=p.level().getGameTime()){
                marks.remove(owner);
                clearMark(p,mark);
                SolPlayerMagic.startCooldown(p,slot,mark.cooldown);
                return false;
            }
            if(!Companions.safe(p,mark.point)){
                SolPlayerMagic.fail(p,"Điểm neo đang bị chắn.");
                return false;
            }
            Vec3 from=p.position(), dest=mark.point;
            marks.remove(owner);
            clearMark(p,mark);
            p.teleportTo(dest.x,dest.y,dest.z);
            p.setDeltaMovement(Vec3.ZERO);
            p.hurtMarked=true;
            p.fallDistance=0;
            if(spec.slug().equals("quay_ve") && p.getHealth()<mark.hp)Training.heal(p,p,(mark.hp-p.getHealth())*.5f);
            SolPlayerMagic.startCooldown(p,slot,mark.cooldown);
            broadcast(p,p.serverLevel(),powerId,NEXT_ID.getAndIncrement(),slot+1,from,dest,p.getLookAngle(),2,3,16);
            return true;
        }
        if(anchor && !Companions.safe(p,p.position())){
            SolPlayerMagic.fail(p,"Hãy đứng trên nền vững để đặt neo.");
            return false;
        }
        if(spec.slug().equals("khoanh_ngung")){
            for(var c:List.copyOf(ACTIVE)){
                if(c.casterId.equals(owner)&&c.level==p.level()&&c.powerId.equals("sol_khe_gio")&&c.slot==4&&c.age>=10){
                    ACTIVE.remove(c);
                    detonateTimeCage(p,c);
                    return true;
                }
            }
        }
        if (SolPlayerMagic.cooldownLeft(p, slot) > 0) return false;
        boolean fieldAim = spec.slug().equals("khoanh_ngung") || spec.slug().equals("thien_la");
        Vec3 surface = fieldAim ? NaturalPowersServer.groundPoint(p,spec.slug().equals("thien_la")?0:18) : null;
        if (fieldAim && surface == null) return false;
        if (!SolPlayerMagic.consumeMana(p, spec.manaCost())) return false;
        if (!anchor) SolPlayerMagic.startCooldown(p, slot, spec.cooldownTicks());

        ServerLevel lvl = p.serverLevel();
        long now = lvl.getGameTime();
        Vec3 fwd = CutSpaceServer.horizontalForward(p);
        Vec3 chest = p.position().add(0, 1.15, 0);
        int id = NEXT_ID.getAndIncrement();
        int idx = slot + 1;

        Vec3 point=aimPoint(p,16);
        float radius=2;
        int duration=18;
        String key=spec.slug();
        if(anchor){
            duration=key.equals("quay_ve")?200:240;
            marks.put(owner,new Mark(lvl,powerId,p.position(),p.getHealth(),now+duration,slot,spec.cooldownTicks()));
            point=p.position();
            lvl.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.7f,1.25f);
        }else switch(key){
            case "dau_gio","khoanh_ngung","nhip_kep","thien_la","tam_diem_lien_tram" -> {
                duration=switch(key){case "nhip_kep"->160;case "dau_gio"->30;case "khoanh_ngung"->90;case "thien_la"->200;case "tam_diem_lien_tram"->24;default->80;};
                radius=switch(key){case "dau_gio"->(float)(3*SolPlayerMagic.reach(p,0));case "nhip_kep"->18f;case "thien_la"->(float)(16*SolPlayerMagic.reach(p,4));case "khoanh_ngung"->9f;case "tam_diem_lien_tram"->6f;default->5+ChargeSystem.tier();};
                if(key.equals("nhip_kep"))point=p.position();
                if(fieldAim)point=surface;
                if(key.equals("tam_diem_lien_tram")){
                    var tEnt=aimed(p,18);
                    point=tEnt!=null?tEnt.position():aimPoint(p,16);
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,16,1,true,false));
                    BLINK_KILL_WINDOW.put(owner,new long[]{4,now+50L});
                }
                if(key.equals("dau_gio")){
                    point=NaturalPowersServer.projectilePoint(p,16);
                    chest=point;
                }
                var field=new DelayedCast(id,owner,lvl,powerId,p.position(),point,fwd,radius,duration);
                field.slot=idx;ACTIVE.add(field);
            }
            case "tre_nhip" -> {
                point=NaturalPowersServer.projectilePoint(p,24);
                chest=point;
                radius=3;
                duration=16;
                for(var le:MagicDamage.targets(lvl,new AABB(point,point).inflate(radius),e->validTarget(p,e))){
                    if(le.getBoundingBox().distanceToSqr(point)<=radius*radius)
                        SkillMarks.apply(p,le,SkillMarks.DEBT,100,MagicDamage.skillBase(p,2)*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor());
                }
                lvl.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_CLUSTER_BREAK,SoundSource.PLAYERS,0.9f,1.3f);
            }
            case "nhay_buoc" -> {
                point=blink;
                p.teleportTo(point.x,point.y,point.z);triggerBlinkPassive(p);
                BLINK_NEXT_HIT.put(owner,now+40L);
            }
            case "dot_kich_khe","anh_tra" -> {
                var e=aimed(p,18);
                if(e!=null){
                    Vec3 dir=CutSpaceServer.horizontalForward(p);
                    if(key.equals("dot_kich_khe")){
                        Vec3 dest=e.position().subtract(dir.scale(1.3));
                        if(!Companions.safe(p,dest))dest=e.position();
                        p.teleportTo(dest.x,dest.y,dest.z);
                        triggerBlinkPassive(p);
                        BLINK_KILL_WINDOW.put(owner,new long[]{slot,now+50L});
                        point=e.position();
                        if(MagicDamage.hit(p,e,17f*SolPlayerMagic.abilityPower(p),idx))SolMagicNet.hit(p,e);
                        var delayed=new DelayedCast(NEXT_ID.getAndIncrement(),owner,lvl,powerId,dest,e.position(),fwd,3.5f,16);
                        delayed.slot=idx;BLINK_TARGET.put(owner,e.getUUID());ACTIVE.add(delayed);
                    }else{
                        Vec3 originPos=p.position();
                        point=e.position();
                        Vec3 dest1=e.position().subtract(dir.scale(1.1));
                        if(!Companions.safe(p,dest1))dest1=e.position();
                        p.teleportTo(dest1.x,dest1.y,dest1.z);
                        e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,30,0));
                        var slash2=new DelayedCast(NEXT_ID.getAndIncrement(),owner,lvl,powerId,originPos,e.position(),fwd,4f,12);
                        slash2.slot=4;BLINK_TARGET.put(owner,e.getUUID());ACTIVE.add(slash2);
                        MagicDamage.hit(p,e,14f*SolPlayerMagic.abilityPower(p,3),4);
                        triggerBlinkPassive(p);
                    }
                }else hitLine(p,lvl,chest,p.getLookAngle().normalize(),10,.9,12,null,2);
            }
            case "xa_to","keo_chi" -> {
                Vec3 aim = p.getLookAngle().normalize();
                if(key.equals("xa_to")){ // Ngũ Sắc Tuyến: 5-string 3D fan + Vướng Tơ mark
                    point=chest.add(aim.scale(14));
                    Vec3 side = aim.cross(new Vec3(0,1,0));
                    if(side.lengthSqr()>1e-4) side=side.normalize(); else side=new Vec3(1,0,0);
                    var rayHits=new HashMap<UUID,Integer>();
                    for(int i=-2;i<=2;i++){
                        Vec3 ray=aim.yRot(i*0.105f);
                        for(var le:MagicDamage.targets(lvl,new AABB(chest,chest.add(ray.scale(14))).inflate(0.9),ev->validTarget(p,ev))){
                            Vec3 rel=le.getBoundingBox().getCenter().subtract(chest);
                            double af=rel.dot(ray);
                            if(af<-0.5||af>14||rel.subtract(ray.scale(af)).length()>0.85+le.getBbWidth()*0.5)continue;
                            if(rayHits.getOrDefault(le.getUUID(),0)>=2)continue;
                            rayHits.merge(le.getUUID(),1,Integer::sum);
                            float mul=consumeSilkMark(le,now);
                            SILK_MARK.put(le.getUUID(),now+80L);
                            le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0));
                            if(MagicDamage.hit(p,le,3.2f*SolPlayerMagic.abilityPower(p,0)*mul,1))SolMagicNet.hit(p,le);
                        }
                        broadcast(p,lvl,powerId,NEXT_ID.getAndIncrement(),idx,chest.add(side.scale(i*0.2)),chest.add(ray.scale(14)),ray,1,1.5f,12);
                    }
                    lvl.playSound(null,p.blockPosition(),SoundEvents.TRIDENT_THROW.value(),SoundSource.PLAYERS,.75f,1.8f);
                }else{ // Mây Tơ / Kéo Rối (Parasite)
                    var e=aimed(p,20);
                    if(e!=null){
                        point=e.getBoundingBox().getCenter();
                        float mul=consumeSilkMark(e,now);
                        MagicDamage.hit(p,e,8f*SolPlayerMagic.abilityPower(p)*mul,2);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,70,0));
                        if(e instanceof net.minecraft.world.entity.Mob m&&!MagicDamage.boss(m)){
                            var rival=lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,m.getBoundingBox().inflate(12),o->o!=m&&validTarget(p,o)).stream().findFirst().orElse(null);
                            if(rival!=null){m.setTarget(rival);Training.order(p,m,rival);}
                        }
                        // For the attached hook only, use the entity ID as the visual reference.
                        id=e.getId();
                        duration=80;
                        hooks.put(owner,new Hook(lvl,point,e.getUUID(),now+80));
                    }else{
                        Vec3 dash=aim.scale(1.45).add(0,0.35,0);
                        p.setDeltaMovement(dash);p.hurtMarked=true;
                        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,45,0,true,false));
                        SKY_CLOUD_UNTIL.put(owner,now+50L);
                        point=chest.add(aim.scale(14));
                        if(aim.y>0.10){
                            SolPlayerMagic.startCooldown(p,slot,24);
                            // Sky movement never refunds mana; flight fatigue is charged each airborne tick.
                        }
                    }
                }
            }
            case "dan_cheo" -> { // Thập Lục Thần Giáo
                point=NaturalPowersServer.projectilePoint(p,26);
                duration=28;radius=7f;
                var field=new DelayedCast(id,owner,lvl,powerId,chest,point,p.getLookAngle().normalize(),radius,duration);
                field.slot=4;ACTIVE.add(field);
                lvl.playSound(null,p.blockPosition(),SoundEvents.TRIDENT_THUNDER.value(),SoundSource.PLAYERS,1.0f,1.5f);
            }
        }
        broadcast(p,lvl,powerId,id,idx,chest,point,fwd,radius,radius+1,duration);
        lvl.playSound(null,p.blockPosition(),powerId.equals("sol_dich_chuyen")?SoundEvents.ENDERMAN_TELEPORT:SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.74f,1);
        System.out.printf("[SOL Supernatural] %s S%d cast=%d player=%s%n", powerId, idx, id, p.getScoreboardName());
        return true;
    }

    private static LivingEntity aimed(ServerPlayer p,double range){
        var eye=p.getEyePosition();var fwd=p.getLookAngle().normalize();
        var exact=MagicDamage.targets(p.level(),p.getBoundingBox().inflate(range),
            e->validTarget(p,e)&&p.hasLineOfSight(e)&&!e.isAlliedTo(p)&&e.distanceTo(p)<=range&&
            e.getBoundingBox().inflate(1.25).clip(eye,eye.add(fwd.scale(range))).isPresent())
            .stream().min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if(exact!=null)return exact;
        double cosMin=Math.cos(Math.toRadians(20.0));
        return MagicDamage.targets(p.level(),p.getBoundingBox().inflate(range),
            e->validTarget(p,e)&&p.hasLineOfSight(e)&&!e.isAlliedTo(p)&&e.distanceTo(p)<=range&&
            e.getBoundingBox().getCenter().subtract(eye).normalize().dot(fwd)>=cosMin)
            .stream().max(java.util.Comparator.comparingDouble(e->e.getBoundingBox().getCenter().subtract(eye).normalize().dot(fwd))).orElse(null);
    }
    static double silkRadius(double max,double age){
        return 4+(Math.max(4,max)-4)*Math.max(0,1-age/220);
    }
    static double silkHeight(double r,double age){
        double u=Math.max(0,1-age/8);
        return Math.max(18,r*1.12)*(1-u*u*u);
    }
    static double silkFloor(net.minecraft.world.level.Level level,Vec3 anchor,double x,double z){
        var pos=new net.minecraft.core.BlockPos.MutableBlockPos();
        int y=(int)Math.floor(anchor.y);
        for(int dy=8;dy>=-24;dy--){
            pos.set((int)Math.floor(x),y+dy,(int)Math.floor(z));
            var state=level.getBlockState(pos);
            if(state.isAir()||state.is(net.minecraft.world.level.block.Blocks.COBWEB))continue;
            var shape=state.getCollisionShape(level,pos);
            if(!shape.isEmpty())return pos.getY()+shape.max(net.minecraft.core.Direction.Axis.Y);
            if(!state.getFluidState().isEmpty())return pos.getY()+state.getFluidState().getHeight(level,pos);
        }
        return anchor.y;
    }
    // The visible dome is the upper half of an ellipsoid. Only boxes spanning its shell touch silk.
    static boolean touchesSilk(AABB b,Vec3 center,double r,double h){
        if(h<=0 || b.maxY<center.y || b.minY>center.y+h)return false;
        double x=Math.abs(b.getCenter().x-center.x), z=Math.abs(b.getCenter().z-center.z);
        double near=Math.hypot(Math.max(0,x-b.getXsize()/2),Math.max(0,z-b.getZsize()/2));
        double far=Math.hypot(x+b.getXsize()/2,z+b.getZsize()/2);
        double low=Math.max(0,(b.minY-center.y)/h), high=Math.min(1,(b.maxY-center.y)/h);
        return near<=r*Math.sqrt(1-low*low)+.075 && far>=r*Math.sqrt(1-high*high)-.075;
    }

    public static void serverTick(MinecraftServer server) {
        for(var id:List.copyOf(SKY_CLOUD_UNTIL.keySet())){
            var p=server.getPlayerList().getPlayer(id);
            if(p==null||!p.isAlive()||!SolPlayerMagic.getPowerId(p).equals("sol_to_tuyen")||
               SKY_CLOUD_UNTIL.get(id)<=p.level().getGameTime()||(p.onGround()&&p.getDeltaMovement().y<=0)){SKY_CLOUD_UNTIL.remove(id);continue;}
            if(!SolPlayerMagic.drainFlight(p)){
                SKY_CLOUD_UNTIL.remove(id);SolPlayerMagic.startCooldown(p,1,80);
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,50,0,true,false));
            }
        }
        if (!SPIRIT_MERGE.isEmpty()) {
            for (UUID uid : List.copyOf(SPIRIT_MERGE)) {
                ServerPlayer mp = server.getPlayerList().getPlayer(uid);
                if (mp == null || !mp.isAlive() || !"sol_ho_linh".equals(SolPlayerMagic.getPowerId(mp))) {
                    if (mp != null) unmerge(mp);
                    else { SPIRIT_MERGE.remove(uid); SPIRIT_MERGE_END.remove(uid); }
                    continue;
                }
                if (mp.level().getGameTime() >= SPIRIT_MERGE_END.getOrDefault(uid, 0L)) {
                    unmerge(mp);
                    continue;
                }
                if (!SolPlayerMagic.drainSustained(mp, 0.25f)) {
                    unmerge(mp);
                    mp.displayClientMessage(net.minecraft.network.chat.Component.translatable("solrpg.magic.spirit.no_mana"), true);
                    continue;
                }
                long now = mp.level().getGameTime();
                if (now >= SPIRIT_MERGE_PROJ_CD.getOrDefault(uid, 0L)) {
                    var proj = mp.serverLevel().getEntitiesOfClass(
                        net.minecraft.world.entity.projectile.Projectile.class,
                        mp.getBoundingBox().inflate(3.5),
                        pr -> pr.getOwner() != mp && !MagicDamage.isAlly(mp, pr.getOwner())
                    ).stream().findFirst().orElse(null);
                    if (proj != null) {
                        proj.discard();
                        SPIRIT_MERGE_PROJ_CD.put(uid, now + spiritProjBlockCd(mp));
                        SolPlayerMagic.restoreMana(mp, 5.0f);
                        mp.serverLevel().playSound(null, proj.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9f, 1.25f);
                        mp.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 8, 0.15, 0.15, 0.15, 0.04);
                        PacketDistributor.sendToPlayersNear(mp.serverLevel(), null, mp.getX(), mp.getY(), mp.getZ(), 96.0,
                            new SolMagicNet.Motion(mp.getId(), "sol_ho_linh", 12, 0));
                    }
                }
                if(mp.tickCount%60==0)broadcast(mp,mp.serverLevel(),"sol_ho_linh",NEXT_ID.getAndIncrement(),5,mp.position(),mp.position(),CutSpaceServer.horizontalForward(mp),2,3,85);
                if (mp.tickCount % 20 == 0) {
                    mp.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 40, 2, true, false));
                }
            }
        }
        for(var it=marks.entrySet().iterator();it.hasNext();){
            var entry=it.next();
            var mp=server.getPlayerList().getPlayer(entry.getKey());
            var mark=entry.getValue();
            if(mp==null){it.remove();continue;}
            if(mp.serverLevel()!=mark.level || mp.level().getGameTime()>=mark.until){
                it.remove();
                clearMark(mp,mark);
                SolPlayerMagic.startCooldown(mp,mark.slot,mark.cooldown);
                mp.displayClientMessage(net.minecraft.network.chat.Component.translatable("solrpg.magic.mark.expired"),true);
            }
        }
        if(server.getTickCount()%200==0&&!SILK_MARK.isEmpty()){
            long nowMark=server.overworld().getGameTime();
            SILK_MARK.values().removeIf(exp->exp<=nowMark);
        }
        for(var c:java.util.List.copyOf(ACTIVE)){
            ServerPlayer p=server.getPlayerList().getPlayer(c.casterId);
            if(p==null||!p.isAlive()||p.serverLevel()!=c.level||!c.powerId.equals(SolPlayerMagic.getPowerId(p))){unfreezeSlowed(c);ACTIVE.remove(c);continue;}
            int t=++c.age;
            var v=c.target;var l=c.level;
            if(t>=c.durationTicks)ACTIVE.remove(c);
            switch(c.powerId){
                case "sol_khe_gio" -> {
                    if(c.slot==1 && (t%5==1 || t==30)){
                        for(var mob:MagicDamage.targets(l,new AABB(v,v).inflate(c.radius),e->validTarget(p,e))){
                            if(mob.getBoundingBox().distanceToSqr(v)>c.radius*c.radius)continue;
                            if(mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,8,1))&&t==1)Training.hit(p,mob,1);
                            if(t==30 && c.damage.pulse(p,mob,1,1))SolMagicNet.hit(p,mob);
                        }
                    }
                    if(c.slot==4){
                        var box=new AABB(v,v).inflate(c.radius);
                        for(var mob:l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,box,e->validTarget(p,e))){
                            if(!MagicDamage.boss(mob)){
                                mob.setDeltaMovement(Vec3.ZERO);mob.hurtMarked=true;
                                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,12,6));
                            }else mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,12,2));
                        }
                        for(var shot:l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,box,e->e.getOwner()!=p&&!MagicDamage.isAlly(p,e.getOwner()))){
                            if(shot.getDeltaMovement().lengthSqr()>0&&shot.getOwner() instanceof LivingEntity shooter)Training.hit(p,shooter,2);
                            shot.setDeltaMovement(Vec3.ZERO);shot.setNoGravity(true);shot.hurtMarked=true;
                            c.slowed.add(shot.getUUID());
                        }
                        if(t==c.durationTicks){
                            detonateTimeCage(p,c);
                        }
                    }
                    if(c.slot==5){
                        var box=new AABB(v,v).inflate(c.radius);
                        if(t%10==1){
                            for(var mob:l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,box,e->validTarget(p,e)))
                                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,18,MagicDamage.boss(mob)?1:3));
                            for(var ally:MagicDamage.targets(l,box,e->SolPassives.friend(p,e))){
                                ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,24,1,true,false));
                                ally.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,24,1,true,false));
                            }
                        }
                        if(t%20==1)SolPlayerMagic.reduceOtherCooldowns(p,4,10);
                        for(var shot:l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,box,e->e.getOwner()!=p&&!MagicDamage.isAlly(p,e.getOwner()))){
                            if(c.slowed.add(shot.getUUID())){
                                if(shot.getOwner() instanceof LivingEntity shooter)Training.hit(p,shooter,2);
                                shot.setOwner(p);
                                shot.setDeltaMovement(shot.getDeltaMovement().scale(-1.2));
                                shot.hurtMarked=true;
                            }
                        }
                        if(t==c.durationTicks){
                            hitSphere(c,p,l,v,c.radius,0.25f,null);
                            float echoCap=MagicDamage.skillBase(p,5)*1.0f*SolPlayerMagic.abilityPower(p,4);
                            for(var entry:c.echo.entrySet()){
                                if(l.getEntity(entry.getKey()) instanceof LivingEntity e&&validTarget(p,e)&&e.distanceTo(p)<48){
                                    MagicDamage.hit(p,e,Math.min(entry.getValue()*0.75f,echoCap),5);
                                    broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),1,e.position().add(0,8,0),e.position(),c.fwd,2,3,16);
                                }
                            }
                            l.playSound(null,v.x,v.y,v.z,SoundEvents.BELL_RESONATE,SoundSource.PLAYERS,1.6f,0.65f);
                        }
                    }
                }
                case "sol_to_tuyen" -> {
                    if(c.slot==4&&(t==10||t==16||t==22)){
                        Vec3 side=c.fwd.cross(new Vec3(0,1,0));
                        if(side.lengthSqr()>1e-4)side=side.normalize();else side=new Vec3(1,0,0);
                        Vec3 imp=t==10?v:t==16?v.add(side.scale(1.4)):v.subtract(side.scale(1.4));
                        if(t==10){
                            TempTerrainManager.crater(p,imp,2.5,1,140,TempTerrainManager.CraterStyle.SCORCHED);
                            l.playSound(null,imp.x,imp.y,imp.z,SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,1.1f,0.9f);
                        }else{
                            l.playSound(null,imp.x,imp.y,imp.z,SoundEvents.TRIDENT_HIT,SoundSource.PLAYERS,0.9f,1.25f);
                        }
                        float spearDmg=11.0f*SolPlayerMagic.abilityPower(p,3)*c.charge;
                        for(var mob:MagicDamage.targets(l,new AABB(imp,imp).inflate(1.6,4,1.6),e->validTarget(p,e))){
                            if(Math.hypot(mob.getX()-imp.x,mob.getZ()-imp.z)>1.6)continue;
                            float mul=consumeSilkMark(mob,l.getGameTime());
                            if(c.damage.shard(p,mob,4,spearDmg*mul))SolMagicNet.hit(p,mob);
                            mob.igniteForSeconds(3);
                        }
                    }
                    if(c.slot==5){
                        double r=silkRadius(c.radius,t), h=silkHeight(r,t);
                        if(t>=20&&t%10==0){
                            for(var mob:MagicDamage.targets(l,new AABB(v.x-r,v.y-4,v.z-r,v.x+r,v.y+6,v.z+r),e->validTarget(p,e))){
                                if(MagicDamage.horizontalSq(mob,v)>r*r)continue;
                                if(c.damage.pulse(p,mob,5,1f/24f))SolMagicNet.hit(p,mob);
                                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,20,0));
                            }
                        }
                        var scan=new AABB(v.x-r-1,v.y-25,v.z-r-1,v.x+r+1,v.y+h+10,v.z+r+1);
                        for(var mob:MagicDamage.targets(l,scan,e->validTarget(p,e))){
                            var radial=mob.position().subtract(v).multiply(1,0,1).normalize().scale(r);
                            double base=silkFloor(l,v,v.x+radial.x,v.z+radial.z);
                            if(!touchesSilk(mob.getBoundingBox(),new Vec3(v.x,base,v.z),r,h+v.y-base))continue;
                            if(t%5==0 || !c.slowed.contains(mob.getUUID())){
                                if(c.damage.pulse(p,mob,5,1f/18))SolMagicNet.hit(p,mob);
                                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,16,1));
                                c.slowed.add(mob.getUUID());
                            }
                            if(t>=10&&!MagicDamage.boss(mob)){
                                var inward=v.subtract(mob.position()).multiply(1,0,1).normalize();
                                mob.push(inward.x*.45,.05,inward.z*.45);
                                mob.hurtMarked=true;
                            }
                        }
                    }
                }
                case "sol_dich_chuyen" -> {
                    if(c.slot==2&&t==16){
                        var tid=BLINK_TARGET.remove(c.casterId);
                        Vec3 boom=tid!=null&&l.getEntity(tid)!=null?l.getEntity(tid).position():v;
                        hitSphere(c,p,l,boom,3.5,0.6f,null);
                        broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),c.slot,boom,boom,c.fwd,3.5f,4f,12);
                    }else if(c.slot==4&&t==8){
                        var tid=BLINK_TARGET.remove(c.casterId);
                        var ent=tid!=null?l.getEntity(tid):null;
                        Vec3 boom=ent!=null?ent.position():v;
                        var old=p.position();
                        hitSphere(c,p,l,boom,4.0,0.5f,null);
                        Vec3 back=c.origin;
                        if(back.y>l.getMinBuildHeight())p.teleportTo(back.x,back.y,back.z);
                        broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),4,old,back,c.fwd,4f,4.5f,12);
                    }else if(c.slot==5&&(t==2||t==6||t==10||t==14||t==18)){
                        int step=(t-2)/4;
                        var targetMob=MagicDamage.targets(l,new AABB(v,v).inflate(c.radius+3),e->validTarget(p,e))
                            .stream().min(java.util.Comparator.comparingDouble(e->e.position().distanceToSqr(v))).orElse(null);
                        Vec3 anchorPt=targetMob!=null?targetMob.position():v;
                        double ang=step*(Math.PI*2.0/5.0);
                        Vec3 goal=anchorPt.add(Math.cos(ang)*2.2,0,Math.sin(ang)*2.2);
                        if(!Companions.safe(p,goal))goal=anchorPt;
                        var old=p.position();
                        p.teleportTo(goal.x,goal.y,goal.z);
                        broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),5,old,goal,c.fwd,5,5,9);
                        hitSphere(c,p,l,anchorPt,c.radius,step==4?0.32f:0.17f,null);
                        l.playSound(null,anchorPt.x,anchorPt.y,anchorPt.z,SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,0.9f,1.2f+step*0.15f);
                    }
                }
            }
        }
    }
}
