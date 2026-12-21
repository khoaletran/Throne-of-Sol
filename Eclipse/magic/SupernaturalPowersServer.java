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
    private static final Map<UUID, Vec3> TIME_MARK = new HashMap<>();
    private static final Map<UUID, Long> TIME_MARK_EXP = new HashMap<>();
    private static final Map<UUID, Float> TIME_MARK_HP = new HashMap<>();
    private static final Map<UUID, Integer> TIME_MARK_SLOT = new HashMap<>();
    private static final Map<UUID, Integer> TIME_MARK_CD = new HashMap<>();
    private static final Map<UUID, Long> SILK_MARK = new HashMap<>();
    private static final Map<UUID, Long> SPIRIT_ASSIST_CD = new HashMap<>();
    private static final Map<UUID, Long> SKY_CLOUD_UNTIL = new HashMap<>();
    private static final Map<UUID, long[]> BLINK_KILL_WINDOW = new HashMap<>();
    private static final Map<UUID, UUID> BLINK_TARGET = new HashMap<>();
    private static final Map<UUID, Long> BLINK_PASSIVE_CD = new HashMap<>();
    private static final Map<UUID, Vec3> CLONE_POS = new HashMap<>();
    private static final Map<UUID, Long> CLONE_EXP = new HashMap<>();
    private static final Map<UUID, Long> CLONE_MANA_CD = new HashMap<>();
    private static final Map<UUID, Vec3> SPIRIT_POS = new HashMap<>();
    private static final Map<UUID, Long> SPIRIT_EXP = new HashMap<>();
    private static final Map<UUID, Long> SPIRIT_GUARD_CD = new HashMap<>();
    private static final Set<UUID> SPIRIT_MERGE = new HashSet<>();

    private static final class DelayedCast {
        final MagicDamage damage=new MagicDamage();
        final int castId;
        final UUID casterId;
        final ServerLevel level;
        final String powerId;
        final Vec3 origin, target, fwd;
        final float radius;
        final int durationTicks;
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
                if(left>0)SolPlayerMagic.reduceCooldown(p,slot,left/2);
                BLINK_KILL_WINDOW.remove(p.getUUID());
                p.displayClientMessage(net.minecraft.network.chat.Component.literal("§b[Dịch Chuyển] Kết liễu — hoàn 50% hồi chiêu!"),true);
            }else BLINK_KILL_WINDOW.remove(p.getUUID());
        });
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post ev)->{
            if(!(ev.getSource().getEntity() instanceof ServerPlayer p)||ev.getNewDamage()<=0||ev.getEntity()==p)return;
            for(var a:ACTIVE){
                if(!a.casterId.equals(p.getUUID()))continue;
                if(a.powerId.equals("sol_khe_gio")&&((a.slot==5&&a.age<160)||(a.slot==4&&a.age<90&&ev.getEntity().position().distanceToSqr(a.target)<=a.radius*a.radius))){
                    a.echo.merge(ev.getEntity().getUUID(),ev.getNewDamage(),Float::sum);
                }
            }
            if(ev.getSource().getDirectEntity()==p&&"sol_ho_linh".equals(SolPlayerMagic.getPowerId(p))){
                if(SPIRIT_MERGE.contains(p.getUUID())){
                    Vec3 eye=p.getEyePosition(),aim=p.getLookAngle().normalize();
                    Vec3 end=eye.add(aim.scale(10.0));
                    hitLine(p,p.serverLevel(),eye,aim,10.0,1.25,10f,null);
                    broadcast(p,p.serverLevel(),"sol_ho_linh",NEXT_ID.getAndIncrement(),5,eye,end,aim,1.5f,2.0f,10);
                }else if(Companions.spirit(p)!=null){
                    long now=p.serverLevel().getGameTime();
                    if(now>=SPIRIT_ASSIST_CD.getOrDefault(p.getUUID(),0L)){
                        SPIRIT_ASSIST_CD.put(p.getUUID(),now+24L);
                        MagicDamage.hit(p,ev.getEntity(),5f*SolPlayerMagic.abilityPower(p));
                        broadcast(p,p.serverLevel(),"sol_ho_linh",NEXT_ID.getAndIncrement(),2,Companions.spirit(p).position(),ev.getEntity().getBoundingBox().getCenter(),p.getLookAngle(),1,1.5f,8);
                    }
                }
            }
        });
        // Passive Nhịp Sớm (Khe Giờ): -15% enemy Slowness duration
        NeoForge.EVENT_BUS.addListener((MobEffectEvent.Added ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p)) return;
            if (!"sol_khe_gio".equals(SolPlayerMagic.getPowerId(p))) return;
            MobEffectInstance inst = ev.getEffectInstance();
            if (inst.getEffect() == MobEffects.MOVEMENT_SLOWDOWN && inst.getDuration() > 20) {
                int red = Math.max(15, Math.round(inst.getDuration() * 0.85f));
                p.addEffect(new MobEffectInstance(inst.getEffect(), red, inst.getAmplifier(), inst.isAmbient(), inst.isVisible()));
            }
        });
        // Passive Vệ Chủ (Hộ Linh): -10% first direct hit when spirit active nearby (12s ICD; off during Hợp Linh)
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre ev) -> {
            if (ev.getSource().getDirectEntity() instanceof ServerPlayer atk && SPIRIT_MERGE.contains(atk.getUUID()) && ev.getNewDamage() > 0) {
                ev.setNewDamage(ev.getNewDamage() * 1.35f);
            }
            if (!(ev.getEntity() instanceof ServerPlayer p)) return;
            if (!"sol_ho_linh".equals(SolPlayerMagic.getPowerId(p))) return;
            if (SPIRIT_MERGE.contains(p.getUUID())) {
                ev.setNewDamage(ev.getNewDamage() * 0.60f);
                return;
            }
            long now = p.serverLevel().getGameTime();
            var companion=Companions.spirit(p); Vec3 sp=companion==null?null:companion.position();
            if (sp != null && p.position().distanceTo(sp) <= 10.0) {
                if (now >= SPIRIT_GUARD_CD.getOrDefault(p.getUUID(), 0L)) {
                    SPIRIT_GUARD_CD.put(p.getUUID(), now + 240L);
                    ev.setNewDamage(ev.getNewDamage() * 0.90f);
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
    public static void cancelPlayer(ServerPlayer p) {
        hooks.remove(p.getUUID());
        UUID id = p.getUUID();
        ACTIVE.removeIf(c -> c.casterId.equals(id));
        TIME_MARK.remove(id); TIME_MARK_EXP.remove(id);
        TIME_MARK_SLOT.remove(id); TIME_MARK_CD.remove(id);
        BLINK_TARGET.remove(id);
        CLONE_POS.remove(id); CLONE_EXP.remove(id);
        SPIRIT_POS.remove(id); SPIRIT_EXP.remove(id); unmerge(p);
    }

    private static boolean validTarget(ServerPlayer caster, Entity e) {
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
        for (LivingEntity le : lvl.getEntitiesOfClass(LivingEntity.class, box, e -> validTarget(p, e))) {
            if (Math.hypot(le.getX() - c.x, le.getZ() - c.z) > r) continue;
            if ((cast==null?MagicDamage.hit(p,le,dmg*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor()):cast.damage.pulse(p,le,cast.slot,dmg))) SolMagicNet.hit(p,le);
            if (eff != null) le.addEffect(new MobEffectInstance(eff));
        }
    }

    private static void hitLine(ServerPlayer p, ServerLevel lvl, Vec3 o, Vec3 fwd, double range, double halfW, float dmg, MobEffectInstance eff) {
        Vec3 dir = fwd.lengthSqr() > 1e-6 ? fwd.normalize() : new Vec3(0, 0, 1);
        AABB box = new AABB(o.x - range, o.y - range, o.z - range, o.x + range, o.y + range, o.z + range);
        for (LivingEntity le : lvl.getEntitiesOfClass(LivingEntity.class, box, e -> validTarget(p, e))) {
            Vec3 rel = le.getBoundingBox().getCenter().subtract(o);
            double af = rel.dot(dir);
            if (af < -0.5 || af > range) continue;
            double perp = rel.subtract(dir.scale(af)).length();
            if (perp > halfW + le.getBbWidth() * 0.6) continue;
            if (MagicDamage.hit(p,le,dmg*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor())) SolMagicNet.hit(p,le);
            if (eff != null) le.addEffect(new MobEffectInstance(eff));
        }
    }

    private static void triggerBlinkPassive(ServerPlayer p) {
        long now = p.serverLevel().getGameTime();
        if (now >= BLINK_PASSIVE_CD.getOrDefault(p.getUUID(), 0L)) {
            BLINK_PASSIVE_CD.put(p.getUUID(), now + 120L);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20, 0, true, false));
        }
    }

    static void refund(ServerPlayer p){
        long now=p.level().getGameTime();
        if(CLONE_MANA_CD.getOrDefault(p.getUUID(),0L)>now)return;
        CLONE_MANA_CD.put(p.getUUID(),now+240);
        SolPlayerMagic.restoreMana(p,.10f*SolPlayerMagic.maxMana(p));
    }
    static boolean isMerged(ServerPlayer p){return SPIRIT_MERGE.contains(p.getUUID());}
    static void merge(ServerPlayer p){SPIRIT_MERGE.add(p.getUUID());}
    static float consumeSilkMark(LivingEntity target, long now) {
        Long exp = SILK_MARK.get(target.getUUID());
        if (exp != null && exp > now) {
            SILK_MARK.remove(target.getUUID());
            return 1.15f;
        }
        return 1.0f;
    }
    static void unmerge(ServerPlayer p){
        if(!SPIRIT_MERGE.remove(p.getUUID()))return;
        p.removeEffect(MobEffects.DIG_SPEED);
        p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        SolPlayerMagic.startCooldown(p,4,840);
        broadcast(p,p.serverLevel(),"sol_ho_linh",NEXT_ID.getAndIncrement(),5,p.position(),p.position(),CutSpaceServer.horizontalForward(p),0,0,0);
    }
    static void iceCage(ServerPlayer p,Vec3 pos){
        broadcast(p,p.serverLevel(),"sol_bang",NEXT_ID.getAndIncrement(),4,pos,pos,CutSpaceServer.horizontalForward(p),1,2,28);
    }
    static void companionFx(ServerPlayer p,int slot,Vec3 a,Vec3 b){
        broadcast(p,p.serverLevel(),SolPlayerMagic.getPowerId(p),NEXT_ID.getAndIncrement(),slot+1,a,b,CutSpaceServer.horizontalForward(p),2,3,24);
    }
    public static boolean activate(ServerPlayer p, String powerId, SolMagicRegistry.SkillSpec spec, int slot) {
        if(powerId.equals("sol_phan_than")||powerId.equals("sol_ho_linh"))return Companions.cast(p,spec);
        if(spec.slug().equals("nhay_buoc")&&Companions.destination(p,6+.24*SolPlayerMagic.mastery(p))==null)return false;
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
                    e.push(pull.x,.28,pull.z);e.hurtMarked=true;
                    float mul=consumeSilkMark(e,hook.level.getGameTime());
                    if(MagicDamage.hit(p,e,12f*SolPlayerMagic.abilityPower(p)*mul)) SolMagicNet.hit(p,e);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,1));
                }else{
                    Vec3 dash=p.getLookAngle().normalize().scale(1.45).add(0,0.35,0);
                    p.setDeltaMovement(dash);p.hurtMarked=true;
                    p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,45,0,true,false));
                }
                broadcast(p,hook.level,powerId,NEXT_ID.getAndIncrement(),2,p.getEyePosition(),end,p.getLookAngle(),1,2,12);
                return true;
            }
            Long skyUntil=SKY_CLOUD_UNTIL.remove(owner);
            if(skyUntil!=null&&skyUntil>p.level().getGameTime()){
                Vec3 aim=p.getLookAngle().normalize();
                Vec3 chest=p.position().add(0,1.15,0);
                p.setDeltaMovement(aim.scale(1.45).add(0,0.42,0));p.hurtMarked=true;
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,50,0,true,false));
                SolPlayerMagic.startCooldown(p,slot,24);
                broadcast(p,p.serverLevel(),powerId,NEXT_ID.getAndIncrement(),2,chest,chest.add(aim.scale(14)),aim,1,2,12);
                return true;
            }
        }
        if(anchor&&TIME_MARK_EXP.getOrDefault(owner,0L)>p.level().getGameTime()){
            var dest=TIME_MARK.get(owner);
            if(dest==null||!Companions.safe(p,dest))return false;
            var from=p.position();
            p.teleportTo(dest.x,dest.y,dest.z);
            Float savedHp=TIME_MARK_HP.remove(owner);
            if(savedHp!=null&&p.getHealth()<savedHp)p.heal((savedHp-p.getHealth())*0.5f);
            TIME_MARK.remove(owner);TIME_MARK_EXP.remove(owner);
            TIME_MARK_SLOT.remove(owner);TIME_MARK_CD.remove(owner);
            SolPlayerMagic.startCooldown(p, slot, spec.cooldownTicks());
            broadcast(p,p.serverLevel(),powerId,NEXT_ID.getAndIncrement(),slot+1,from,dest,p.getLookAngle(),1,2,16);
            return true;
        }
        if (SolPlayerMagic.cooldownLeft(p, slot) > 0) return false;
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
            TIME_MARK.put(owner,p.position());
            TIME_MARK_HP.put(owner,p.getHealth());
            TIME_MARK_EXP.put(owner,now+(idx==3?200:240));
            TIME_MARK_SLOT.put(owner,slot);
            TIME_MARK_CD.put(owner,spec.cooldownTicks());
            point=p.position();
            lvl.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.7f,1.25f);
        }else switch(key){
            case "dau_gio","khoanh_ngung","nhip_kep","thien_la","tam_diem_lien_tram" -> {
                duration=switch(key){case "nhip_kep"->160;case "dau_gio"->30;case "khoanh_ngung"->90;case "thien_la"->240;case "tam_diem_lien_tram"->24;default->80;};
                radius=switch(key){case "dau_gio"->(float)(3*SolPlayerMagic.reach(p));case "nhip_kep"->21f;case "thien_la"->(float)(18*SolPlayerMagic.reach(p));case "khoanh_ngung"->9f;case "tam_diem_lien_tram"->6f;default->5+ChargeSystem.tier();};
                if(key.equals("nhip_kep")||key.equals("thien_la"))point=p.position();
                if(key.equals("khoanh_ngung"))point=aimPoint(p,18);
                if(key.equals("tam_diem_lien_tram")){
                    var tEnt=aimed(p,18);
                    point=tEnt!=null?tEnt.position():aimPoint(p,16);
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,16,3,true,false));
                    BLINK_KILL_WINDOW.put(owner,new long[]{4,now+50L});
                }
                if(key.equals("dau_gio")){
                    var e=aimed(p,16);
                    if(e!=null){point=e.position();BLINK_TARGET.put(owner,e.getUUID());}
                }
                var field=new DelayedCast(id,owner,lvl,powerId,p.position(),point,fwd,radius,duration);
                field.slot=idx;ACTIVE.add(field);
            }
            case "tre_nhip" -> { // Đoạt Tuổi (reduce CD 1.5s per hit target)
                Vec3 aim=p.getLookAngle().normalize();
                point=chest.add(aim.scale(24));
                AABB box=new AABB(chest,point).inflate(1.2);
                int hits=0;
                for(var le:lvl.getEntitiesOfClass(LivingEntity.class,box,e->validTarget(p,e))){
                    Vec3 rel=le.getBoundingBox().getCenter().subtract(chest);
                    double af=rel.dot(aim);
                    if(af<-0.5||af>24||rel.subtract(aim.scale(af)).length()>1.25+le.getBbWidth()*0.5)continue;
                    float missing=Math.max(0f,le.getMaxHealth()-le.getHealth());
                    float dmg=(16f+Math.min(18f,missing*0.10f))*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor();
                    if(MagicDamage.hit(p,le,dmg)){SolMagicNet.hit(p,le);hits++;}
                }
                if(hits>0)SolPlayerMagic.reduceOtherCooldowns(p,1,hits*30);
                lvl.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_CLUSTER_BREAK,SoundSource.PLAYERS,0.9f,1.3f);
            }
            case "nhay_buoc" -> {
                point=Companions.destination(p,6+.24*SolPlayerMagic.mastery(p));
                p.teleportTo(point.x,point.y,point.z);triggerBlinkPassive(p);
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
                        BLINK_KILL_WINDOW.put(owner,new long[]{2,now+50L});
                        point=e.position();
                        MagicDamage.hit(p,e,17f*SolPlayerMagic.abilityPower(p),3);
                        var delayed=new DelayedCast(NEXT_ID.getAndIncrement(),owner,lvl,powerId,dest,e.position(),fwd,3.5f,16);
                        delayed.slot=3;BLINK_TARGET.put(owner,e.getUUID());ACTIVE.add(delayed);
                    }else{
                        point=e.position();
                        Vec3 dest1=e.position().subtract(dir.scale(1.1));
                        if(!Companions.safe(p,dest1))dest1=e.position();
                        p.teleportTo(dest1.x,dest1.y,dest1.z);
                        e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,30,0));
                        var slash2=new DelayedCast(NEXT_ID.getAndIncrement(),owner,lvl,powerId,dest1,e.position(),fwd,4f,12);
                        slash2.slot=4;BLINK_TARGET.put(owner,e.getUUID());ACTIVE.add(slash2);
                        MagicDamage.hit(p,e,14f*SolPlayerMagic.abilityPower(p),4);
                        triggerBlinkPassive(p);
                    }
                }else hitLine(p,lvl,chest,p.getLookAngle().normalize(),10,.9,12,null);
            }
            case "xa_to","keo_chi" -> {
                Vec3 aim = p.getLookAngle().normalize();
                if(key.equals("xa_to")){ // Ngũ Sắc Tuyến: 5-string 3D fan + Vướng Tơ mark
                    point=chest.add(aim.scale(14));
                    Vec3 side = aim.cross(new Vec3(0,1,0));
                    if(side.lengthSqr()>1e-4) side=side.normalize(); else side=new Vec3(1,0,0);
                    for(int i=-2;i<=2;i++){
                        Vec3 ray=aim.yRot(i*0.105f);
                        for(var le:lvl.getEntitiesOfClass(LivingEntity.class,new AABB(chest,chest.add(ray.scale(14))).inflate(0.9),ev->validTarget(p,ev))){
                            Vec3 rel=le.getBoundingBox().getCenter().subtract(chest);
                            double af=rel.dot(ray);
                            if(af<-0.5||af>14||rel.subtract(ray.scale(af)).length()>0.85+le.getBbWidth()*0.5)continue;
                            float mul=consumeSilkMark(le,now);
                            SILK_MARK.put(le.getUUID(),now+80L);
                            if(MagicDamage.hit(p,le,(i==0?10f:5.5f)*SolPlayerMagic.abilityPower(p)*mul))SolMagicNet.hit(p,le);
                        }
                        broadcast(p,lvl,powerId,NEXT_ID.getAndIncrement(),idx,chest.add(side.scale(i*0.2)),chest.add(ray.scale(14)),ray,1,1.5f,12);
                    }
                    lvl.playSound(null,p.blockPosition(),SoundEvents.TRIDENT_THROW.value(),SoundSource.PLAYERS,.75f,1.8f);
                }else{ // Mây Tơ / Kéo Rối (Parasite)
                    var e=aimed(p,20);
                    if(e!=null){
                        point=e.getBoundingBox().getCenter();
                        float mul=consumeSilkMark(e,now);
                        MagicDamage.hit(p,e,8f*SolPlayerMagic.abilityPower(p)*mul);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,70,0));
                        if(e instanceof net.minecraft.world.entity.Mob m&&!MagicDamage.boss(m)){
                            var rival=lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,m.getBoundingBox().inflate(12),o->o!=m&&validTarget(p,o)).stream().findFirst().orElse(null);
                            if(rival!=null)m.setTarget(rival);
                        }
                        hooks.put(owner,new Hook(lvl,point,e.getUUID(),now+80));
                    }else{
                        Vec3 dash=aim.scale(1.45).add(0,0.35,0);
                        p.setDeltaMovement(dash);p.hurtMarked=true;
                        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,45,0,true,false));
                        SKY_CLOUD_UNTIL.put(owner,now+50L);
                        point=chest.add(aim.scale(14));
                        if(aim.y>0.10){
                            SolPlayerMagic.startCooldown(p,slot,24);
                            SolPlayerMagic.restoreMana(p,12f);
                        }
                    }
                }
            }
            case "dan_cheo" -> { // Thập Lục Thần Giáo (16 Holy Bullets)
                point=aimPoint(p,26);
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
        var exact=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),
            e->validTarget(p,e)&&p.hasLineOfSight(e)&&!e.isAlliedTo(p)&&e.distanceTo(p)<=range&&
            e.getBoundingBox().inflate(1.25).clip(eye,eye.add(fwd.scale(range))).isPresent())
            .stream().min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if(exact!=null)return exact;
        double cosMin=Math.cos(Math.toRadians(20.0));
        return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),
            e->validTarget(p,e)&&p.hasLineOfSight(e)&&!e.isAlliedTo(p)&&e.distanceTo(p)<=range&&
            e.getBoundingBox().getCenter().subtract(eye).normalize().dot(fwd)>=cosMin)
            .stream().max(java.util.Comparator.comparingDouble(e->e.getBoundingBox().getCenter().subtract(eye).normalize().dot(fwd))).orElse(null);
    }
    public static void serverTick(MinecraftServer server) {
        if (!SPIRIT_MERGE.isEmpty()) {
            for (UUID uid : List.copyOf(SPIRIT_MERGE)) {
                ServerPlayer mp = server.getPlayerList().getPlayer(uid);
                if (mp == null || !mp.isAlive() || !"sol_ho_linh".equals(SolPlayerMagic.getPowerId(mp))) {
                    if (mp != null) unmerge(mp); else SPIRIT_MERGE.remove(uid);
                    continue;
                }
                if (!SolPlayerMagic.drainSustained(mp, 0.45f)) {
                    unmerge(mp);
                    mp.displayClientMessage(net.minecraft.network.chat.Component.literal("§7[Hộ Linh] Hết Mana — tách hợp thể."), true);
                    continue;
                }
                if (mp.tickCount % 20 == 0) {
                    mp.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 40, 2, true, false));
                    mp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, true, false));
                }
            }
        }
        if (!TIME_MARK_EXP.isEmpty()) {
            for (UUID uid : List.copyOf(TIME_MARK_EXP.keySet())) {
                ServerPlayer mp = server.getPlayerList().getPlayer(uid);
                if (mp == null) {
                    TIME_MARK.remove(uid); TIME_MARK_EXP.remove(uid);
                    TIME_MARK_SLOT.remove(uid); TIME_MARK_CD.remove(uid);
                    continue;
                }
                if (mp.serverLevel().getGameTime() >= TIME_MARK_EXP.get(uid)) {
                    int s = TIME_MARK_SLOT.getOrDefault(uid, 1);
                    int cd = TIME_MARK_CD.getOrDefault(uid, 150);
                    TIME_MARK.remove(uid); TIME_MARK_EXP.remove(uid);
                    TIME_MARK_SLOT.remove(uid); TIME_MARK_CD.remove(uid);
                    SolPlayerMagic.startCooldown(mp, s, cd);
                    mp.displayClientMessage(net.minecraft.network.chat.Component.literal("§7Dấu đã hết hạn."), true);
                }
            }
        }
        for(var c:java.util.List.copyOf(ACTIVE)){
            ServerPlayer p=server.getPlayerList().getPlayer(c.casterId);
            if(p==null||!p.isAlive()||p.serverLevel()!=c.level||!c.powerId.equals(SolPlayerMagic.getPowerId(p))){ACTIVE.remove(c);continue;}
            int t=++c.age;
            var v=c.target;var l=c.level;
            if(t>=c.durationTicks)ACTIVE.remove(c);
            switch(c.powerId){
                case "sol_khe_gio" -> {
                    if(c.slot==1&&t==30){
                        var id=BLINK_TARGET.remove(c.casterId);
                        var target=id==null?null:l.getEntity(id);
                        hitSphere(c,p,l,target==null?v:target.position(),3,1,null);
                    }
                    if(c.slot==4){
                        var box=new AABB(v,v).inflate(c.radius);
                        for(var mob:l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,box,e->validTarget(p,e))){
                            if(!MagicDamage.boss(mob)){
                                mob.setDeltaMovement(Vec3.ZERO);mob.hurtMarked=true;
                                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,12,6));
                            }else mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,12,2));
                        }
                        for(var shot:l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,box,e->e.getOwner()!=p)){
                            shot.setDeltaMovement(Vec3.ZERO);shot.setNoGravity(true);shot.hurtMarked=true;
                            c.slowed.add(shot.getUUID());
                        }
                        if(t==c.durationTicks){
                            for(var shot:l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,box,e->c.slowed.contains(e.getUUID()))){
                                shot.setNoGravity(false);
                            }
                            hitSphere(c,p,l,v,c.radius,1f,null);
                            for(var entry:c.echo.entrySet()){
                                if(l.getEntity(entry.getKey()) instanceof LivingEntity e&&validTarget(p,e))
                                    MagicDamage.hit(p,e,entry.getValue()*0.35f);
                            }
                            l.playSound(null,v.x,v.y,v.z,SoundEvents.GLASS_BREAK,SoundSource.PLAYERS,1.2f,0.7f);
                        }
                    }
                    if(c.slot==5){
                        var box=new AABB(v,v).inflate(c.radius);
                        if(t%10==1){
                            for(var mob:l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,box,e->validTarget(p,e)))
                                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,18,MagicDamage.boss(mob)?1:3));
                            for(var ally:l.getEntitiesOfClass(LivingEntity.class,box,e->e==p||p.isAlliedTo(e))){
                                ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,24,1,true,false));
                                ally.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,24,1,true,false));
                            }
                        }
                        if(t%20==1)SolPlayerMagic.reduceOtherCooldowns(p,4,20);
                        for(var shot:l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,box,e->e.getOwner()!=p)){
                            if(c.slowed.add(shot.getUUID())){
                                shot.setOwner(p);
                                shot.setDeltaMovement(shot.getDeltaMovement().scale(-1.2));
                                shot.hurtMarked=true;
                            }
                        }
                        if(t==c.durationTicks){
                            for(var entry:c.echo.entrySet()){
                                if(l.getEntity(entry.getKey()) instanceof LivingEntity e&&validTarget(p,e)&&e.distanceTo(p)<48){
                                    MagicDamage.hit(p,e,entry.getValue());
                                    broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),1,e.position().add(0,8,0),e.position(),c.fwd,2,3,16);
                                }
                            }
                            l.playSound(null,v.x,v.y,v.z,SoundEvents.BELL_RESONATE,SoundSource.PLAYERS,1.6f,0.65f);
                        }
                    }
                }
                case "sol_to_tuyen" -> {
                    if(c.slot==4&&t==16){
                        TempTerrainManager.crater(p,v,3.5,2,160,TempTerrainManager.CraterStyle.SCORCHED);
                        for(var mob:l.getEntitiesOfClass(LivingEntity.class,new AABB(v,v).inflate(c.radius),e->validTarget(p,e))){
                            float mul=consumeSilkMark(mob,l.getGameTime());
                            if(c.damage.pulse(p,mob,4,0.6f*mul))SolMagicNet.hit(p,mob);
                            mob.igniteForSeconds(3);
                        }
                        l.playSound(null,v.x,v.y,v.z,SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,1.1f,0.9f);
                    }
                    if(c.slot==4&&t==24){
                        for(var mob:l.getEntitiesOfClass(LivingEntity.class,new AABB(v,v).inflate(c.radius),e->validTarget(p,e))){
                            if(c.damage.pulse(p,mob,4,0.4f))SolMagicNet.hit(p,mob);
                        }
                    }
                    if(c.slot==5){
                        double r=Math.max(4.0, c.radius - (c.radius - 4.0) * Math.min(1.0, t / 220.0));
                        AABB scan = new AABB(v.x - r - 2.5, v.y - 4, v.z - r - 2.5, v.x + r + 2.5, v.y + 22, v.z + r + 2.5);
                        for(var mob:l.getEntitiesOfClass(LivingEntity.class,scan,e->validTarget(p,e))){
                            Vec3 delta=mob.position().subtract(v);
                            double dist=delta.horizontalDistance();
                            if(delta.y<-2.0)continue;
                            if(t>=10 && dist>=r-1.2 && dist<=r+1.5 && dist>0.05){
                                double nx=delta.x/dist, nz=delta.z/dist;
                                mob.push(-nx*0.45, 0.05, -nz*0.45);
                                mob.hurtMarked=true;
                            }
                            if(t%5==0 && Math.abs(dist-r)<=2.2){
                                if(c.damage.pulse(p,mob,5,1f/18))SolMagicNet.hit(p,mob);
                                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,16,1));
                            }
                            if(t%15==0 && dist<=r){
                                if(c.damage.pulse(p,mob,5,1f/24))SolMagicNet.hit(p,mob);
                            }
                            if(t==235 && dist<=r+1.5){
                                if(c.damage.pulse(p,mob,5,0.35f))SolMagicNet.hit(p,mob);
                            }
                        }
                    }
                }
                case "sol_dich_chuyen" -> {
                    if(c.slot==3&&t==16){
                        var tid=BLINK_TARGET.remove(c.casterId);
                        Vec3 boom=tid!=null&&l.getEntity(tid)!=null?l.getEntity(tid).position():v;
                        hitSphere(c,p,l,boom,3.5,0.6f,null);
                        broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),3,boom,boom,c.fwd,3.5f,4f,12);
                    }else if(c.slot==4&&t==8){
                        var tid=BLINK_TARGET.remove(c.casterId);
                        var ent=tid!=null?l.getEntity(tid):null;
                        Vec3 boom=ent!=null?ent.position():v;
                        Vec3 dir=CutSpaceServer.horizontalForward(p);
                        Vec3 dest2=boom.add(dir.scale(1.5));
                        if(!Companions.safe(p,dest2))dest2=boom;
                        var old=p.position();
                        p.teleportTo(dest2.x,dest2.y,dest2.z);
                        hitSphere(c,p,l,boom,4.0,0.5f,null);
                        broadcast(p,l,c.powerId,NEXT_ID.getAndIncrement(),4,old,dest2,c.fwd,4f,4.5f,12);
                    }else if(c.slot==5&&(t==2||t==6||t==10||t==14||t==18)){
                        int step=(t-2)/4;
                        var targetMob=l.getEntitiesOfClass(LivingEntity.class,new AABB(v,v).inflate(c.radius+3),e->validTarget(p,e))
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
