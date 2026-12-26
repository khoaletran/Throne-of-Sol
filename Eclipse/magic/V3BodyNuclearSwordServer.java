package sol.magic;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import sol.SolItems;

/**
 * SOL Magic V3 prototype server logic for:
 *   01 · Cự Thể (sol_cu_the)
 *   02 · Hạt Nhân (sol_hat_nhan)
 *   03 · Kiếm Linh (sol_kiem_linh)
 * Strictly server-authoritative, zero block breaking, zero boss phase locking.
 */
public final class V3BodyNuclearSwordServer {
    public static final Set<String> POWER_IDS = Set.of("sol_cu_the", "sol_hat_nhan", "sol_kiem_linh");

    private static final ResourceLocation MOD_CU_THE_SCALE = ResourceLocation.parse("solrpg:cu_the_scale");
    private static final ResourceLocation MOD_CU_THE_KB = ResourceLocation.parse("solrpg:cu_the_kb");
    private static final ResourceLocation MOD_CU_THE_SLOW = ResourceLocation.parse("solrpg:cu_the_slow");
    private static final ResourceLocation MOD_CU_THE_ASPD = ResourceLocation.parse("solrpg:cu_the_aspd");
    private static final double BASE_SCALE = 1.0;
    private static final double CU_HOA_FULL_SCALE = 1.78;   // ~3.2 blocks tall
    private static final double CU_HOA_LOW_SCALE = 1.33;    // ~2.4 blocks tall
    private static final double DAI_HINH_SCALE = 4.44;      // ~8.0 blocks tall

    private static int nextCastId = 50000;

    // ─── Cự Thể state ───
    private static final class BodyState {
        boolean active = false;
        boolean giantUlt = false;
        Vec3 lastStride;
        double distance;
        int strides;
        double targetScale = 1.0;
        int startupTicks = 0;
        int durationTicks = 0;
        int catchWindowTicks = 0;
        int catchHoldTicks = 0;
        Entity caughtProjectile = null;
        int rollTicks = 0;
        Vec3 rollDir = Vec3.ZERO;
        final Set<UUID> rollHit = new HashSet<>();

        float rushDamage; double lastX,lastZ,speed;
    }

    // ─── Hạt Nhân state ───
    private static final class NuclearState {
        float heat = 0f;
        float shellAbsorbed = 0f;
        int shellTicks = 0;
        float shellAbsorbCap = 0f;
        Vec3 reactorPos = Vec3.ZERO;
        ServerLevel reactorLevel = null;
        int reactorTicks = 0;
        float reactorAP = 1f;
        int quangaDelay = 0;
        int quangaPhase = 0;
        Vec3 quangaPos = Vec3.ZERO;
        ServerLevel quangaLevel = null;
        int falloutTicks = 0;
        float blastAP,fieldAP; int tamBaoCharge = 0;
        Vec3 tamBaoCenter = Vec3.ZERO;
        ServerLevel tamBaoLevel = null;
        int tamBaoCastId = 0;
        int tamBaoSilence = 0;
        final Map<UUID, Long> irradiated = new HashMap<>();
    }
    private static float heatMul(NuclearState ns) { return 1.0f + 0.25f * (Math.clamp(ns.heat, 0f, 100f) / 100f); }
    private static float irrMul(NuclearState ns, LivingEntity e, long now) {
        Long exp = ns.irradiated.get(e.getUUID());
        return (exp != null && exp > now) ? 1.20f : 1.0f;
    }
    private static void addHeat(ServerPlayer p, NuclearState ns, float amt) {
        ns.heat = Math.clamp(ns.heat + amt, 0f, 100f);
        if (ns.heat >= 80f) p.displayClientMessage(Component.literal("§c[Hạt Nhân] Quá nhiệt " + Math.round(ns.heat) + "% — dùng Xả Áp (Ô 3)!"), true);
    }
    private static void detonateReactor(ServerPlayer p, NuclearState ns, boolean boosted) {
        if (ns.reactorTicks <= 0 || ns.reactorLevel == null) return;
        Vec3 pos = ns.reactorPos;
        ServerLevel lvl = ns.reactorLevel;
        ns.reactorTicks = 0;
        ns.reactorLevel = null;
        SolPlayerMagic.startCooldown(p, 1, 200);
        boolean trained=false;
        float base = MagicDamage.baseDamage(p, 2) * (boosted ? 1.5f : 1.0f) * ns.reactorAP * heatMul(ns);
        TempTerrainManager.crater(p, pos, 6, 2, 160, TempTerrainManager.CraterStyle.SCORCHED);
        for (LivingEntity e : MagicDamage.targets(lvl, new AABB(pos, pos).inflate(10.0), ev -> NaturalPowersServer.validTarget(p, ev))) {
            if (MagicDamage.nearest(e,pos).distanceToSqr(pos) > 100.0) continue;
            if(!MagicDamage.hit(p, e, base * irrMul(ns, e, lvl.getGameTime()), 2))continue;
            if(!trained&&Training.eligible(e)){Training.give(p,2);trained=true;}
            e.push(e.position().subtract(pos).normalize().x * 0.9, 0.35, e.position().subtract(pos).normalize().z * 0.9);
            e.hurtMarked = true;
            SolMagicNet.hit(p, e);
        }
        lvl.playSound(null, BlockPos.containing(pos), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.3f, 0.72f);
        emitVfx(p, "sol_hat_nhan", 1, 2, pos, pos, new Vec3(0, 1, 0), 10.0f, 10.5f, 18, "burst");
    }
    private static void releaseVent(ServerPlayer p, NuclearState ns, float ap) {
        Vec3 origin = p.position().add(0, 1.0, 0);
        float dmg = Math.min(30f, MagicDamage.baseDamage(p, 3) + ns.shellAbsorbed * 0.85f) * ap * heatMul(ns);
        ns.shellTicks = 0; ns.shellAbsorbCap = 0f; ns.shellAbsorbed = 0f; ns.heat = 0f;
        SolPlayerMagic.startCooldown(p, 2, 240);
        damageRadius(p.serverLevel(), p, origin, 8.0, dmg, 1.35, 3);
        p.level().playSound(null, p.blockPosition(), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 1.2f, 0.7f);
        emitVfx(p, "sol_hat_nhan", 2, 1, origin, origin, new Vec3(0, 1, 0), 8.0f, 8.5f, 18, "vent");
    }

    // ─── Kiếm Linh state ───
    private enum SwordLoc { NONE, IN_HAND, FLYING, PLANTED, ARRAY_CENTER }

    private static final class SwordState {
        String swordId = "";
        boolean great, riding, hadMayfly, hadFlying;
        float priorFlySpeed=.05f;
        int buffTicks,buffHits,comboStep,comboWait,comboLock,comboCooldown,animationTicks;
        int buffLastHitTick=-1;
        MagicDamage comboDamage,ultimateDamage;
        float ultimateAP;
        final Set<UUID> shockHit=new HashSet<>();
        SwordLoc loc = SwordLoc.NONE;
        ServerLevel level = null;
        Vec3 pos = Vec3.ZERO;
        Vec3 vel = Vec3.ZERO;
        int flyTicks = 0;
        final Set<UUID> flyHit = new HashSet<>();
        int pickupIcdTicks = 0;
        int parryWindowTicks = 0;
        int parryRecoveryTicks = 0;
        int sweep; Vec3 direction;
        int heartWindupTicks = 0;
        float heartAP = 1f;
        Vec3 heartDir = Vec3.ZERO;
        ServerLevel heartLevel = null;
        float swordAP; int arrayWindupTicks = 0;
        int arrayWaveTicks = 0;
        int arrayWaveCount = 0;
        int arrayCastId = 0;
        Vec3 arrayCenter = Vec3.ZERO;
        ServerLevel arrayLevel = null;
    }

    private static final Map<UUID, BodyState> BODY = new HashMap<>();
    private static final Map<UUID, NuclearState> NUC = new HashMap<>();
    private static final Map<UUID, SwordState> SWORD = new HashMap<>();

    private static BodyState body(UUID id) { return BODY.computeIfAbsent(id, k -> new BodyState()); }
    private static NuclearState nuc(UUID id) { return NUC.computeIfAbsent(id, k -> new NuclearState()); }
    private static SwordState sword(UUID id) { return SWORD.computeIfAbsent(id, k -> new SwordState()); }

    static final ResourceLocation GIANT_REACH=ResourceLocation.parse("solrpg:giant_reach");
    static boolean giant(ServerPlayer p){
        var b=BODY.get(p.getUUID());return b!=null&&b.active&&b.giantUlt;
    }
    static boolean enlarged(ServerPlayer p){
        var b=BODY.get(p.getUUID());return b!=null&&b.active;
    }
    static boolean bodyFollowUp(ServerPlayer p,int slot){
        var b=BODY.get(p.getUUID());
        if(b==null)return false;
        return b.active && slot==(b.giantUlt?4:0)
            || !b.active && slot==1 && b.caughtProjectile!=null && b.catchHoldTicks>0;
    }
    static float chargeWeightMul(ServerPlayer p){
        return giant(p)?2.0f:enlarged(p)?1.5f:1.0f;
    }
    private static double sizeScale(BodyState bs) {
        return (bs != null && bs.active) ? bs.targetScale : 1.0;
    }
    private static float dmgScale(BodyState bs) {
        double s = sizeScale(bs);
        return (float) (s <= 1.01 ? 1.0 : s < 2.5 ? 1.0 + (s - 1.0) * 0.45 : 1.85 + (s - DAI_HINH_SCALE) * 0.1);
    }
    private static double rangeScale(BodyState bs) {
        double s = sizeScale(bs);
        return s <= 1.01 ? 1.0 : s < 2.5 ? 1.0 + (s - 1.0) * 0.55 : 2.0;
    }
    private static void stats(ServerPlayer p,boolean active,boolean giant){
        float ratio=p.getHealth()/p.getMaxHealth();
        for(var attr:List.of(Attributes.MAX_HEALTH,Attributes.ENTITY_INTERACTION_RANGE)){
            var a=p.getAttribute(attr);
            if(a==null)continue;
            a.removeModifier(GIANT_REACH);a.removeModifier(MOD_CU_THE_SCALE);
            if(active)a.addTransientModifier(new AttributeModifier(giant?GIANT_REACH:MOD_CU_THE_SCALE,
                attr==Attributes.MAX_HEALTH?(giant?.50:.20):(giant?.60:.25),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        if(p.isAlive())p.setHealth(p.getMaxHealth()*ratio);
    }
    public static void install() {
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.item.ItemTossEvent ev) -> {
            if (SolItems.kiemHonBlade(ev.getEntity().getItem())) {
                ev.setCanceled(true);
                ev.getEntity().discard();
                ev.getPlayer().displayClientMessage(Component.literal("§7[Kiếm Linh] Kiếm đã tan biến — không thể vứt hoặc chuyển giao."), true);
            }
        });
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e)->{
            if(e.getEntity() instanceof ServerPlayer p){
                var b=BODY.get(p.getUUID());
                if(b!=null)e.setAmount(e.getAmount()*(b.rollTicks>0?.6f:1f)*(b.active?(b.giantUlt?.8f:.9f):1f));
            }
            if(e.getSource().getDirectEntity() instanceof ServerPlayer p&&e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)){
                var b=BODY.get(p.getUUID());
                if(b!=null&&b.active)e.setAmount(e.getAmount()*(b.giantUlt?1.35f:1.15f));
                if(SolItems.kiemHonBlade(p.getMainHandItem())){
                    var ks=SWORD.get(p.getUUID());
                    if(ks!=null&&(ks.riding||ks.animationTicks>0)){e.setCanceled(true);return;}
                    if(ks!=null&&ks.buffTicks>0&&(ks.buffHits>0||ks.buffLastHitTick==p.tickCount)&&!SolItems.kiemHonGreat(p.getMainHandItem()))
                        e.setAmount(e.getAmount()*1.15f);
                    float ap=SolPlayerMagic.abilityPower(p);
                    float mShare=0.35f*(SolPlayerMagic.mastery(p)/50.0f);
                    e.setAmount(e.getAmount()*(1.0f+(ap-1.0f)*mShare));
                    if(e.getAmount()>0f&&!MagicDamage.isAlly(p,e.getEntity())&&!(e.getEntity() instanceof net.minecraft.world.entity.decoration.ArmorStand)){
                        SolPlayerMagic.restoreMana(p,3.5f);
                        if(ap>1.05f&&e.getEntity() instanceof LivingEntity le){
                            p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,le.getX(),le.getY()+le.getBbHeight()*0.5,le.getZ(),4,0.25,0.25,0.25,0.05);
                        }
                    }
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p)) return;
            UUID id = p.getUUID();
            // Hạt Nhân · Vỏ Kìm — absorb hit & store energy for Xả Áp burst
            NuclearState ns = NUC.get(id);
            if (ns != null && ns.shellTicks > 0 && ns.shellAbsorbCap > 0f && ev.getAmount() > 0f) {
                float incoming = ev.getAmount();
                float absorbed = Math.min(incoming, ns.shellAbsorbCap);
                float overflow = Math.max(0f, incoming - absorbed);
                Training.defend(p,ev.getSource().getEntity(),absorbed);
                ns.shellAbsorbed += absorbed;
                ns.shellAbsorbCap -= absorbed;
                Vec3 v = p.getDeltaMovement();
                p.setDeltaMovement(v.x * 0.6, v.y, v.z * 0.6);
                p.hurtMarked = true;
                if (ns.shellAbsorbCap <= 0.01f) {
                    releaseVent(p, ns, SolPlayerMagic.abilityPower(p));
                }
                if (overflow <= 0.01f) {
                    ev.setCanceled(true);
                    return;
                } else {
                    ev.setAmount(overflow);
                }
            }
            // Kiếm Linh Lv19 · Kiếm Đỡ — 0.25s parry window (80% mitigation + counter opportunity)
            SwordState ss = SWORD.get(id);
            if (ss != null && ss.parryWindowTicks > 0 && ev.getAmount() > 0f) {
                if (ev.getSource().getEntity() instanceof LivingEntity attacker && !attacker.equals(p)) {
                    ss.parryWindowTicks = 0;
                    ev.setAmount(ev.getAmount() * 0.20f);
                    float ap = SolPlayerMagic.abilityPower(p)*ChargeSystem.factor();
                    attacker.hurt(p.damageSources().playerAttack(p), 5.0f * ap);
                    Vec3 push = attacker.position().subtract(p.position()).normalize().scale(0.55);
                    attacker.push(push.x, 0.18, push.z);
                    attacker.hurtMarked = true;
                    emitVfx(p, "sol_kiem_linh", 3, 2, p.position().add(0, 1.2, 0), attacker.position().add(0, 1.0, 0), p.getLookAngle(), 2.5f, 2.8f, 10, "parry_ok");
                    p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7f, 1.65f);
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post ev) -> {
            if(ev.getNewDamage()>0&&ev.getSource().getDirectEntity() instanceof ServerPlayer owner&&
               ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)&&SolItems.kiemHonKatana(owner.getMainHandItem())){
                var ks=SWORD.get(owner.getUUID());
                if(ks!=null&&ks.buffTicks>0&&ks.buffHits>0&&ks.animationTicks==0&&ks.buffLastHitTick!=owner.tickCount){
                    ks.buffLastHitTick=owner.tickCount;ks.buffHits--;
                    Vec3 hit=ev.getEntity().position().add(0,ev.getEntity().getBbHeight()*.5,0);
                    float echoPitch=1.35f+(3-ks.buffHits)*0.12f;
                    owner.level().playSound(null,ev.getEntity().blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,0.65f,echoPitch);
                    owner.level().playSound(null,ev.getEntity().blockPosition(),SoundEvents.PLAYER_ATTACK_CRIT,SoundSource.PLAYERS,0.5f,1.45f);
                    emitVfx(owner,"sol_kiem_linh",1,1,hit,hit.add(owner.getLookAngle()),owner.getLookAngle(),1,1,12,"katana_echo_"+(3-ks.buffHits));
                    if(ks.buffHits<=0){ks.buffTicks=0;SolPlayerMagic.startCooldown(owner,1,180);}
                }
            }
            if (!(ev.getEntity() instanceof ServerPlayer p)) return;
            // Taking real damage interrupts Tâm Bạo charge & Kiếm Trận windup
            NuclearState ns = NUC.get(p.getUUID());
            if (ns != null && ns.tamBaoCharge > 0) {
                cancelTamBao(p, ns, "Bị ngắt khi đang gồng Tâm Bạo.");
            }
        });
    }

    public static boolean hasActiveCast(ServerPlayer p) {
        UUID id = p.getUUID();
        BodyState bs = BODY.get(id);
        if (bs != null && (bs.active || bs.rollTicks > 0 || bs.catchWindowTicks > 0)) return true;
        NuclearState ns = NUC.get(id);
        if (ns != null && (ns.tamBaoCharge > 0 || ns.quangaPhase > 0 || ns.shellTicks > 0)) return true;
        SwordState ss = SWORD.get(id);
        if (ss != null && (ss.riding || ss.buffTicks>0 || ss.comboStep>0 || ss.arrayWindupTicks > 0 || ss.arrayWaveTicks > 0 || ss.heartWindupTicks > 0)) return true;
        return false;
    }

    public static void reset() {
        BODY.clear();
        NUC.clear();
        SWORD.clear();
    }
    public static void cancelPlayer(ServerPlayer p) {
        UUID id = p.getUUID();
        BodyState bs = BODY.remove(id);
        if (bs != null) {
            revertScale(p, bs);
            if(bs.catchWindowTicks>0 || bs.catchHoldTicks>0)
                emitVfx(p,"sol_cu_the",1,3,p.position(),p.position(),p.getLookAngle(),0,0,1,"cancel");
            bs.catchWindowTicks = 0;
            bs.catchHoldTicks = 0;
            bs.caughtProjectile = null;
            bs.rollTicks = 0;

        }
        NuclearState ns = NUC.get(id);
        if (ns != null) {
            if (ns.tamBaoCharge > 0) cancelTamBao(p, ns, null);
            ns.shellTicks = 0;
            ns.quangaDelay = 0;
            ns.quangaPhase = 0;
            NUC.remove(id);
        }
        SwordState ss = SWORD.remove(id);
        if(ss!=null){
            stopRide(p,ss);
            finishCombo(p,ss);
            if(ss.arrayWindupTicks>0||ss.arrayWaveTicks>0)
                emitVfx(p,"sol_kiem_linh",4,3,p.position(),p.position(),Vec3.ZERO,0,0,1,"cancel");
        }
    }

    public static boolean activate(ServerPlayer p, String powerId, SolMagicRegistry.SkillSpec skill, int slot) {
        return switch (powerId) {
            case "sol_cu_the" -> castCuThe(p, skill, slot);
            case "sol_hat_nhan" -> castHatNhan(p, skill, slot);
            case "sol_kiem_linh" -> castKiemLinh(p, skill, slot,p.isShiftKeyDown());
            default -> false;
        };
    }

    // ═══════════════════════════════════════════════════════════════
    //  01 · CỰ THỂ (sol_cu_the)
    // ═══════════════════════════════════════════════════════════════
    private static boolean castCuThe(ServerPlayer p, SolMagicRegistry.SkillSpec skill, int slot) {
        BodyState bs = body(p.getUUID());
        if(bs.giantUlt&&slot>=1&&slot<=3){
            if(bs.startupTicks>0||SolPlayerMagic.cooldownLeft(p,slot)>0||!SolPlayerMagic.trySpendMana(p,skill.manaCost()))return false;
            SolPlayerMagic.startCooldown(p,slot,skill.cooldownTicks());
            if(slot==3)wave(p,bs);
            else shock(p,slot==2);
            return true;
        }
        return switch (slot) {
            case 0 -> { // Lv0 Cự Hóa
                if (bs.active && !bs.giantUlt) {
                    // Early shrink allowed without resetting CD
                    revertScale(p, bs);
                    p.displayClientMessage(Component.literal("§7[Cự Thể] Đã thu nhỏ sớm."), true);
                    p.level().playSound(null, p.blockPosition(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.8f, 0.7f);
                    yield true;
                }
                if (bs.active && bs.giantUlt) {
                    SolPlayerMagic.fail(p, "Đang ở Đại Hình.");
                    yield false;
                }
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) {
                    SolPlayerMagic.fail(p, "Chiêu đang hồi.");
                    yield false;
                }
                double chosen = checkHeadroomScale(p, CU_HOA_FULL_SCALE) ? CU_HOA_FULL_SCALE
                    : checkHeadroomScale(p, CU_HOA_LOW_SCALE) ? CU_HOA_LOW_SCALE : -1.0;
                if (chosen < 0) {
                    SolPlayerMagic.fail(p, "Trần quá thấp để Cự Hóa.");
                    yield false;
                }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                if (bs.active && !bs.giantUlt) revertScale(p, bs);
                bs.active = true;
                bs.giantUlt = false;
                stats(p,true,false);
                bs.targetScale = chosen;
                bs.startupTicks = 9; // 0.45s
                bs.durationTicks = 0; // unlimited while burning mana/s
                applyBodyScale(p, 1.0, false);
                p.level().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.9f, 0.65f);
                emitVfx(p, "sol_cu_the", 0, 0, p.position(), p.position(), p.getLookAngle(), (float) (chosen * 1.4), (float) (chosen * 1.8), 24, chosen < CU_HOA_FULL_SCALE ? "low" : "full");
                yield true;
            }
            case 1 -> {
                if(bs.active){
                    double rScale = rangeScale(bs);
                    float dScale = dmgScale(bs);
                    var dir=CutSpaceServer.horizontalForward(p);
                    var at=p.position().add(dir.scale(2.6 * rScale));
                    var mob=MagicDamage.targets(p.level(),new AABB(at,at).inflate(2.5 * rScale),
                        m->m instanceof net.minecraft.world.entity.Mob&&NaturalPowersServer.validTarget(p,m)&&p.hasLineOfSight(m)).stream().min(java.util.Comparator.comparingDouble(m->MagicDamage.nearest(m,at).distanceToSqr(at))).orElse(null);
                    if(mob==null||SolPlayerMagic.cooldownLeft(p,slot)>0||!SolPlayerMagic.trySpendMana(p,skill.manaCost()))yield false;
                    SolPlayerMagic.startCooldown(p,slot,skill.cooldownTicks()+(bs.active&&!bs.giantUlt?20:0));
                    if(!MagicDamage.boss(mob)&&p.level().noCollision(mob,mob.getBoundingBox().move(at.subtract(mob.position()))))mob.teleportTo(at.x,at.y,at.z);
                    var center=MagicDamage.boss(mob)?MagicDamage.nearest(mob,at).getCenter():mob.position();
                    double slamR = 8;
                    damageRadius(p.serverLevel(),p,center,slamR,28f*SolPlayerMagic.abilityPower(p),.65,4);
                    TempTerrainManager.crater(p,center,Math.min(4.0,slamR),1,120,TempTerrainManager.CraterStyle.STONE);
                    emitVfx(p,"sol_cu_the",1,2,center,center,dir,(float)slamR,(float)(slamR+0.5),18,"slam");
                    yield true;
                }
                if (bs.caughtProjectile != null && bs.catchHoldTicks > 0) {
                    // Throw caught projectile back along look angle
                    Entity proj = bs.caughtProjectile;
                    bs.caughtProjectile = null;
                    bs.catchHoldTicks = 0;
                    if (proj.isAlive()) {
                        Vec3 eye = p.getEyePosition().add(p.getLookAngle().scale(1.2));
                        Vec3 dir = p.getLookAngle().normalize().scale(1.75);
                        proj.setPos(eye.x, eye.y, eye.z);
                        proj.setDeltaMovement(dir);
                        if (proj instanceof Projectile pr) pr.setOwner(p);
                        proj.hurtMarked = true;
                        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9f, 0.7f);
                        emitVfx(p, "sol_cu_the", 1, 2, eye, eye.add(dir.scale(4)), p.getLookAngle(), 1.8f, 2.0f, 7, "throw");
                    }else emitVfx(p,"sol_cu_the",1,3,p.position(),p.position(),p.getLookAngle(),0,0,1,"cancel");
                    yield true;
                }
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) {
                    SolPlayerMagic.fail(p, "Chiêu đang hồi.");
                    yield false;
                }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks() + (bs.active && !bs.giantUlt ? 20 : 0));
                Vec3 start=p.getEyePosition().add(0,-.45,0),aim=p.getLookAngle().normalize();
                for(var target:MagicDamage.targets(p.level(),new AABB(start,start.add(aim.scale(4))).inflate(2.6),
                        v->NaturalPowersServer.validTarget(p,v)&&p.hasLineOfSight(v))){
                    if(MagicDamage.cone(target,start,aim,4,.79)==null)continue;
                    if(MagicDamage.hit(p,target,12f*SolPlayerMagic.abilityPower(p,1),2)){
                        SolMagicNet.hit(p,target);
                        if(!MagicDamage.boss(target))target.push(aim.x*.65,.22,aim.z*.65);
                    }
                }
                p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK,start.x+aim.x*2,start.y+aim.y*2,start.z+aim.z*2,2,.3,.25,.3,0);
                bs.catchWindowTicks = 5; // 0.25s catch window
                bs.catchHoldTicks = 0;
                bs.caughtProjectile = null;
                p.level().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.7f, 0.8f);
                emitVfx(p, "sol_cu_the", 1, 0, p.getEyePosition().add(p.getLookAngle().scale(1.5)), p.position(), p.getLookAngle(), bs.active ? 2.6f : 1.7f, bs.active ? 2.8f : 1.8f, 8, "catch");
                yield true;
            }
            case 2 -> { // Lv12 Luân Thành (low rolling dash 10–13 blocks, 1 hit per target)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) {
                    SolPlayerMagic.fail(p, "Chiêu đang hồi.");
                    yield false;
                }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks() + (bs.active && !bs.giantUlt ? 20 : 0));
                Vec3 flat = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z);
                if (flat.lengthSqr() < 1e-4) flat = new Vec3(0, 0, 1);
                double rScale = rangeScale(bs);
                float dScale = dmgScale(bs);
                bs.rollDir = flat.normalize();
                bs.rollTicks=16;bs.rushDamage=18f*dScale*ChargeSystem.factor()*SolPlayerMagic.abilityPower(p);bs.speed=((4+12*ChargeSystem.progress)*rScale)/16.;
                bs.rollHit.clear();
                p.level().playSound(null, p.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 0.9f, 0.6f);
                emitVfx(p, "sol_cu_the", 2, 1, p.position(), p.position().add(bs.rollDir.scale(16*bs.speed)), bs.rollDir, (float)(1.5*rScale), (float)(2.6*rScale), 18, "roll");
                yield true;
            }
            case 3 -> {
                if(SolPlayerMagic.cooldownLeft(p,slot)>0||!SolPlayerMagic.trySpendMana(p,skill.manaCost()))yield false;
                SolPlayerMagic.startCooldown(p,slot,skill.cooldownTicks()+(bs.active&&!bs.giantUlt?40:0));
                wave(p,bs);yield true;
            }
            case 4 -> { // Lv28 Đại Hình (~8 blocks tall, direct cast, ~1s startup, 7s duration)
                if (bs.active && bs.giantUlt) {
                    revertScale(p, bs);
                    p.displayClientMessage(Component.literal("§7[Cự Thể] Đã thu khỏi Đại Hình."), true);
                    yield true;
                }
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) {
                    SolPlayerMagic.fail(p, "Chiêu đang hồi.");
                    yield false;
                }
                if (!checkHeadroomScale(p, DAI_HINH_SCALE)) {
                    SolPlayerMagic.fail(p, "Không đủ không gian trần cho Đại Hình (~8 block).");
                    yield false;
                }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                if (bs.active && !bs.giantUlt) revertScale(p, bs);
                bs.active = true;
                bs.giantUlt = true;
                bs.targetScale = DAI_HINH_SCALE;
                bs.startupTicks = 20; // 1.0s startup
                bs.durationTicks = 0; // unlimited while burning mana/s
                bs.rollTicks=0;

                stats(p,true,true);
                p.level().playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.6f, 0.55f);
                emitVfx(p, "sol_cu_the", 4, 0, p.position(), p.position(), p.getLookAngle(), 6.5f, 8.0f, 36, "giant_charge");
                yield true;
            }
            default -> false;
        };
    }

    private static void shock(ServerPlayer p,boolean stomp){
        BodyState bs = BODY.get(p.getUUID());
        double rScale = rangeScale(bs);
        float dScale = dmgScale(bs);
        var at=p.position();
        int radius=(int)Math.round((stomp?7.0:4.5)*rScale);
        if(stomp)TempTerrainManager.crater(p,at,Math.min(7.5,3.0*rScale),3,160,TempTerrainManager.CraterStyle.STONE);
        for(var e:p.level().getEntitiesOfClass(Entity.class,p.getBoundingBox().inflate(radius),e->e!=p&&e.distanceToSqr(at)<=radius*radius)){
            Vec3 d=e.position().subtract(at).multiply(1,0,1).normalize();
            if(e instanceof Projectile proj&&!stomp){proj.setOwner(p);proj.setDeltaMovement(d.scale(1.7).add(0,.7,0));}
            else if(e instanceof LivingEntity m&&NaturalPowersServer.validTarget(p,m)){
                MagicDamage.hit(p,m,(stomp?19f:13f)*dScale*SolPlayerMagic.abilityPower(p));
                if(!stomp)m.igniteForSeconds(3);
                m.push(d.x*1.5,stomp?1.1:.55,d.z*1.5);
            }else continue;
            e.hurtMarked=true;
        }
        emitVfx(p,"sol_cu_the",stomp?2:1,2,at,at,new Vec3(0,1,0),radius,radius,26,stomp?"stomp":"steam");
        p.level().playSound(null,p.blockPosition(),stomp?SoundEvents.GENERIC_EXPLODE.value():SoundEvents.FIRE_EXTINGUISH,SoundSource.PLAYERS,1,.65f);
    }
    private static void wave(ServerPlayer p,BodyState b){
        boolean big=b.giantUlt;
        double rScale = rangeScale(b);
        float dScale = dmgScale(b);
        var dir=p.getLookAngle().normalize();
        double r=big?3.5:1.5*rScale;
        var a=p.position().add(0,big?3.5:b.active?1.9:1,0);
        double length=Math.min(44.0,(20.0+2.0*ChargeSystem.tier())*rScale);
        var end=TempTerrainManager.breachWave(p,a,dir,length,Math.min(2.8,1.15*sizeScale(b)));
        float baseDmg=big?28f:24f;
        float dmg=baseDmg*dScale*ChargeSystem.factor()*SolPlayerMagic.abilityPower(p);
        for(var m:MagicDamage.targets(p.level(),new AABB(a,end).inflate(r),m->NaturalPowersServer.validTarget(p,m))){
            var box=m.getBoundingBox().inflate(r);
            if((box.contains(a)||box.clip(a,end).isPresent()) && p.hasLineOfSight(m)){
                MagicDamage.hit(p,m,dmg);m.push(dir.x,.4,dir.z);
            }
        }

        emitVfx(p,"sol_cu_the",3,1,a,end,dir,(float)r,(float)r,22,"wave");
        p.level().playSound(null,p.blockPosition(),SoundEvents.WARDEN_SONIC_BOOM,SoundSource.PLAYERS,1,.85f);
    }
    private static boolean checkHeadroomScale(ServerPlayer p, double scale) {
        double w = 0.6 * scale;
        double h = 1.8 * scale;
        AABB box = new AABB(p.getX() - w / 2.0, p.getY() + 0.05, p.getZ() - w / 2.0, p.getX() + w / 2.0, p.getY() + h, p.getZ() + w / 2.0);
        return !p.serverLevel().getBlockCollisions(p,box).iterator().hasNext();
    }

    private static void applyBodyScale(ServerPlayer p, double scale, boolean giant) {
        AttributeInstance sc = p.getAttribute(Attributes.SCALE);
        if (sc != null) {
            sc.removeModifier(MOD_CU_THE_SCALE);
            if (Math.abs(scale - BASE_SCALE) > 0.01) {
                sc.addTransientModifier(new AttributeModifier(MOD_CU_THE_SCALE, scale - BASE_SCALE, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        AttributeInstance kb = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb != null) {
            kb.removeModifier(MOD_CU_THE_KB);
            if (scale > 1.1) {
                kb.addTransientModifier(new AttributeModifier(MOD_CU_THE_KB, giant?.8:.3, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        AttributeInstance spd = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) {
            spd.removeModifier(MOD_CU_THE_SLOW);
            if(giant)spd.addTransientModifier(new AttributeModifier(MOD_CU_THE_SLOW,-.15,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void revertScale(ServerPlayer p, BodyState bs) {
        if (bs.active) {
            if (bs.giantUlt) {
                p.level().playSound(null, p.blockPosition(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.9f, 0.65f);
            }
            SolPlayerMagic.startCooldown(p, bs.giantUlt ? 4 : 0, bs.giantUlt ? 1100 : 320);
        }
        stats(p,false,false);
        bs.active = false;
        bs.giantUlt = false;
        bs.targetScale = 1.0;
        bs.startupTicks = 0;
        bs.durationTicks = 0;
        AttributeInstance sc = p.getAttribute(Attributes.SCALE);
        if (sc != null) sc.removeModifier(MOD_CU_THE_SCALE);
        AttributeInstance kb = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb != null) kb.removeModifier(MOD_CU_THE_KB);
        AttributeInstance spd = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.removeModifier(MOD_CU_THE_SLOW);
        AttributeInstance aspd = p.getAttribute(Attributes.ATTACK_SPEED);
        if (aspd != null) aspd.removeModifier(MOD_CU_THE_ASPD);
    }

    // ═══════════════════════════════════════════════════════════════
    //  02 · HẠT NHÂN (sol_hat_nhan)
    // ═══════════════════════════════════════════════════════════════
    private static boolean castHatNhan(ServerPlayer p, SolMagicRegistry.SkillSpec skill, int slot) {
        NuclearState ns = nuc(p.getUUID());
        float ap = SolPlayerMagic.abilityPower(p)*ChargeSystem.factor();
        return switch (slot) {
            case 0 -> { // Lv0 Tia Gamma (24m hitscan + Nhiễm Xạ + detonates Lò Phản Ứng)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 start = p.getEyePosition();
                Vec3 dir = p.getLookAngle().normalize();
                Vec3 hitPos = raycastStop(p.serverLevel(), p, start, start.add(dir.scale(24.0)));
                long now = p.serverLevel().getGameTime();
                for (LivingEntity e : MagicDamage.targets(p.serverLevel(), new AABB(start, hitPos).inflate(1.1), ev -> NaturalPowersServer.validTarget(p, ev))) {
                    AABB b = e.getBoundingBox().inflate(0.5);
                    if (!b.contains(start) && b.clip(start, hitPos).isEmpty()) continue;
                    MagicDamage.hit(p, e, 6f * ap * heatMul(ns), 1);
                    ns.irradiated.put(e.getUUID(), now + 100L);
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                    SolMagicNet.hit(p, e);
                }
                if (ns.reactorTicks > 0 && ns.reactorLevel == p.serverLevel()) {
                    Vec3 rel = ns.reactorPos.subtract(start);
                    double af = rel.dot(dir);
                    if (af > 0 && af <= 24.5 && rel.subtract(dir.scale(af)).length() <= 2.5) {
                        detonateReactor(p, ns, true);
                    }
                }
                addHeat(p, ns, 15f);
                p.level().playSound(null, BlockPos.containing(hitPos), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9f, 1.55f);
                emitVfx(p, "sol_hat_nhan", 0, 1, start, hitPos, dir, 2.0f, 2.2f, 14, "bolt");
                yield true;
            }
            case 1 -> { // Lò Phản Ứng (CHANGE: place reactor OR detonate early)
                if (ns.reactorTicks > 0 && ns.reactorLevel == p.serverLevel()) {
                    detonateReactor(p, ns, false);
                    yield true;
                }
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                Vec3 pos = NaturalPowersServer.groundPoint(p, 18.0);
                if (pos == null) yield false;
                pos = pos.add(0, 1.2, 0);
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                ns.reactorPos = pos; ns.reactorLevel = p.serverLevel(); ns.reactorTicks = 160; ns.reactorAP = ap;
                addHeat(p, ns, 20f);
                p.level().playSound(null, BlockPos.containing(pos), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9f, 1.1f);
                emitVfx(p, "sol_hat_nhan", 1, 0, pos, pos, new Vec3(0, 1, 0), 6.0f, 6.5f, 160, "reactor");
                yield true;
            }
            case 2 -> { // Vỏ Kìm & Xả Áp (TOGGLE)
                if (ns.shellTicks > 0) {
                    releaseVent(p, ns, ap);
                    yield true;
                }
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                ns.shellTicks = 80; ns.shellAbsorbed = 0f; ns.shellAbsorbCap = 18f * ap;
                p.level().playSound(null, p.blockPosition(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 0.85f, 1.35f);
                emitVfx(p, "sol_hat_nhan", 2, 0, p.position().add(0, 1.0, 0), p.position(), p.getLookAngle(), 1.5f, 1.8f, 80, "shell");
                yield true;
            }
            case 3 -> { // Cột Phân Hạch (R9, 28b tall)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                Vec3 target = NaturalPowersServer.groundPoint(p, 24.0);
                if (target == null) yield false;
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                ns.quangaPos = target; ns.quangaLevel = p.serverLevel();
                ns.quangaDelay = 8; ns.falloutTicks = 80;
                ns.fieldAP = ap * heatMul(ns); ns.quangaPhase = 1;
                addHeat(p, ns, 25f);
                p.level().playSound(null, BlockPos.containing(target), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9f, 0.85f);
                emitVfx(p, "sol_hat_nhan", 3, 0, target, target, new Vec3(0, 1, 0), 9.0f, 9.5f, 8, "pillar");
                yield true;
            }
            case 4 -> { // Tâm Bạo · Đại Nổ Hạt Nhân
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (ns.tamBaoCharge > 0 || ns.tamBaoSilence > 0) { SolPlayerMagic.fail(p, "Đang kích hoạt Tâm Bạo."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                ns.tamBaoCenter = p.position();
                ns.tamBaoLevel = p.serverLevel();
                ns.blastAP = ap * heatMul(ns);
                ns.tamBaoCharge = 12;
                ns.tamBaoSilence = 0;
                ns.tamBaoCastId = ++nextCastId;
                p.level().playSound(null, BlockPos.containing(ns.tamBaoCenter), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 1.0f, 0.65f);
                emitVfx(p, "sol_hat_nhan", 4, 0, ns.tamBaoCenter, ns.tamBaoCenter, new Vec3(0, 1, 0), 22.0f, 44.0f, 12, "charge");
                yield true;
            }
            default -> false;
        };
    }

    private static void cancelTamBao(ServerPlayer p, NuclearState ns, String msg) {
        ns.tamBaoCharge = 0;
        if (msg != null) p.displayClientMessage(Component.literal("§7[Hạt Nhân] " + msg), true);
        emitVfx(p, "sol_hat_nhan", 4, 3, ns.tamBaoCenter, ns.tamBaoCenter, new Vec3(0, 1, 0), 0f, 0f, 6, "cancel");
    }

    // ═══════════════════════════════════════════════════════════════
    //  03 · KIẾM LINH (sol_kiem_linh)
    // ═══════════════════════════════════════════════════════════════
    static boolean isBoundSword(ItemStack st, UUID owner, String swordId) {
        if(st.isEmpty()||!SolItems.kiemHonBlade(st))return false;
        CustomData cd=st.get(DataComponents.CUSTOM_DATA);
        if(cd==null)return false;
        CompoundTag t=cd.copyTag();
        return owner.toString().equals(t.getString("sol_owner"))&&(swordId.isEmpty()||swordId.equals(t.getString("sol_sword_id")));
    }
    private static int findBound(ServerPlayer p){
        for(int i=0;i<p.getInventory().getContainerSize();i++)
            if(isBoundSword(p.getInventory().getItem(i),p.getUUID(),""))return i;
        return -1;
    }
    private static void removeOwned(ServerPlayer p){
        for(int i=0;i<p.getInventory().getContainerSize();i++)
            if(isBoundSword(p.getInventory().getItem(i),p.getUUID(),""))p.getInventory().setItem(i,ItemStack.EMPTY);
    }
    private static ItemStack makeBoundSword(ServerPlayer p, SwordState ss){
        int mastery=SolPlayerMagic.mastery(p),tier=mastery>=40?3:mastery>=20?2:1;
        ItemStack st=new ItemStack(SolItems.kiemHonItem(ss.great,tier));
        CompoundTag tag=new CompoundTag();tag.putString("sol_owner",p.getUUID().toString());tag.putString("sol_sword_id",ss.swordId);
        st.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        st.set(DataComponents.CUSTOM_NAME,Component.literal((ss.great?"Đại Kiếm":"Katana")+" · Cấp "+tier));
        return st;
    }
    static int iconState(ServerPlayer p,String power){
        if(power.equals("sol_cu_the"))return giant(p)?16:enlarged(p)?1:bodyFollowUp(p,1)?2:0;
        if(power.equals("sol_hat_nhan")){
            var n=NUC.get(p.getUUID());
            return n==null?0:(n.shellTicks>0?4:0)|(n.reactorTicks>0&&n.reactorLevel==p.level()?2:0);
        }
        int index=findBound(p);
        if(index<0)return 0;
        var ss=SWORD.get(p.getUUID());
        boolean great=SolItems.kiemHonGreat(p.getInventory().getItem(index));
        int state=1|(great?SkillIcons.GREAT:0);
        if(ss==null||!isBoundSword(p.getMainHandItem(),p.getUUID(),""))return state;
        if(ss.riding)return state|2;
        if(!great&&ss.buffTicks>0&&ss.buffHits>0)return state|SkillIcons.BUFF;
        if(great&&ss.comboWait>0&&ss.comboLock<=0&&ss.comboStep>0&&ss.comboStep<3)
            return state|(ss.comboStep==1?SkillIcons.SECOND:SkillIcons.THIRD);
        return state;
    }
    public static int comboBeat(ServerPlayer p){var ss=SWORD.get(p.getUUID());return ss==null?0:ss.comboStep;}
    private static void finishCombo(ServerPlayer p,SwordState ss){
        if(ss.comboStep>0){SolPlayerMagic.startCooldown(p,2,Math.max(20,ss.comboCooldown));}
        ss.comboStep=ss.comboWait=ss.comboLock=0;ss.comboDamage=null;
    }
    private static void setRideTag(ServerPlayer p,boolean riding){
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack st=p.getInventory().getItem(i);if(!isBoundSword(st,p.getUUID(),""))continue;
            CompoundTag tag=st.get(DataComponents.CUSTOM_DATA).copyTag();if(riding)tag.putBoolean("sol_ride",true);else tag.remove("sol_ride");
            st.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        }
        p.getInventory().setChanged();
    }
    private static void stopRide(ServerPlayer p, SwordState ss){
        if(!ss.riding)return;
        ss.riding=false;setRideTag(p,false);
        p.getAbilities().mayfly=ss.hadMayfly||p.isCreative()||p.isSpectator();
        p.getAbilities().flying=ss.hadFlying&&p.getAbilities().mayfly;
        p.getAbilities().setFlyingSpeed(ss.priorFlySpeed);p.onUpdateAbilities();
        p.fallDistance=0;
        if(p.isAlive()&&!p.getAbilities().flying)p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,50,0,true,false));
        p.level().playSound(null,p.blockPosition(),SoundEvents.WIND_CHARGE_BURST.value(),SoundSource.PLAYERS,0.55f,0.75f);
        SolPlayerMagic.startCooldown(p,1,120);
        emitVfx(p,"sol_kiem_linh",1,3,p.position(),p.position(),Vec3.ZERO,0,0,1,"cancel");
    }
    static boolean castKiemLinh(ServerPlayer p, SolMagicRegistry.SkillSpec skill,int slot,boolean shift){
        SwordState ss=sword(p.getUUID());
        if(slot==0){
            if(SolPlayerMagic.cooldownLeft(p,0)>0)return false;
            int existing=findBound(p);
            if(existing>=0&&SolItems.kiemHonGreat(p.getInventory().getItem(existing))==shift){
                boolean wasGreat=SolItems.kiemHonGreat(p.getInventory().getItem(existing));
                stopRide(p,ss);finishCombo(p,ss);ss.buffTicks=ss.buffHits=0;ss.heartWindupTicks=0;
                if(ss.arrayWindupTicks>0||ss.arrayWaveTicks>0){ss.arrayWindupTicks=ss.arrayWaveTicks=0;emitVfx(p,"sol_kiem_linh",4,3,p.position(),p.position(),Vec3.ZERO,0,0,1,"cancel");}
                removeOwned(p);ss.loc=SwordLoc.NONE;SolPlayerMagic.startCooldown(p,0,20);
                p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_BREAK,SoundSource.PLAYERS,0.5f,wasGreat?0.85f:1.3f);
                return true;
            }
            int dest=existing>=0?existing:p.getMainHandItem().isEmpty()?p.getInventory().selected:p.getInventory().getFreeSlot();
            if(dest<0){SolPlayerMagic.fail(p,"Cần một ô trống để triệu hồi kiếm.");return false;}
            if(!SolPlayerMagic.trySpendMana(p,skill.manaCost()))return false;
            stopRide(p,ss);finishCombo(p,ss);ss.buffTicks=ss.buffHits=0;ss.heartWindupTicks=0;
            if(ss.arrayWindupTicks>0||ss.arrayWaveTicks>0){ss.arrayWindupTicks=ss.arrayWaveTicks=0;emitVfx(p,"sol_kiem_linh",4,3,p.position(),p.position(),Vec3.ZERO,0,0,1,"cancel");}
            removeOwned(p);ss.great=shift;ss.swordId=UUID.randomUUID().toString();ss.loc=SwordLoc.IN_HAND;
            p.getInventory().setItem(dest,makeBoundSword(p,ss));
            SolPlayerMagic.startCooldown(p,0,skill.cooldownTicks());
            if(ss.great){
                p.level().playSound(null,p.blockPosition(),SoundEvents.ANVIL_PLACE,SoundSource.PLAYERS,0.55f,0.72f);
                p.level().playSound(null,p.blockPosition(),SoundEvents.WIND_CHARGE_BURST.value(),SoundSource.PLAYERS,0.65f,0.75f);
                emitVfx(p,"sol_kiem_linh",0,1,p.position().add(0,1,0),p.position(),p.getLookAngle(),0,1.8f,18,"summon_great");
            }else{
                p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,0.7f,1.45f);
                p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,0.6f,1.6f);
                emitVfx(p,"sol_kiem_linh",0,1,p.position().add(0,1,0),p.position(),p.getLookAngle(),0,1.5f,16,"summon_katana");
            }
            return true;
        }
        if(!isBoundSword(p.getMainHandItem(),p.getUUID(),"")){SolPlayerMagic.fail(p,"Cần cầm kiếm đã triệu hồi.");return false;}
        ss.great=SolItems.kiemHonGreat(p.getMainHandItem());
        if(ss.riding){if(slot==1){stopRide(p,ss);return true;}return false;}
        if(ss.heartWindupTicks>0||ss.arrayWindupTicks>0||ss.arrayWaveTicks>0)return false;
        if(slot!=2&&ss.comboStep>0)finishCombo(p,ss);
        if(SolPlayerMagic.cooldownLeft(p,slot)>0)return false;
        float ap=SolPlayerMagic.abilityPower(p,slot)*ChargeSystem.factor();
        Vec3 dir=CutSpaceServer.horizontalForward(p);
        if(slot==1&&ss.great){
            if(!SolPlayerMagic.drainFlight(p))return false;
            ss.hadMayfly=p.getAbilities().mayfly;ss.hadFlying=p.getAbilities().flying;ss.priorFlySpeed=p.getAbilities().getFlyingSpeed();
            ss.riding=true;ss.level=p.serverLevel();ss.buffTicks=ss.buffHits=0;setRideTag(p,true);
            p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.getAbilities().setFlyingSpeed(.075f);p.onUpdateAbilities();
            p.setDeltaMovement(0,.18,0);p.hurtMarked=true;
            p.level().playSound(null,p.blockPosition(),SoundEvents.WIND_CHARGE_BURST.value(),SoundSource.PLAYERS,0.8f,0.95f);
            p.level().playSound(null,p.blockPosition(),SoundEvents.TRIDENT_HIT,SoundSource.PLAYERS,0.55f,1.15f);
            emitVfx(p,"sol_kiem_linh",1,1,p.position(),p.position(),dir,0,SolItems.kiemHonTier(p.getMainHandItem()),14,"sword_ride");
            return true;
        }
        if(slot==2&&ss.great){
            if(ss.comboLock>0)return false;
            if(!SolPlayerMagic.trySpendMana(p,skill.manaCost()/3f))return false;
            if(ss.comboStep==0){ss.comboDamage=new MagicDamage();ss.comboCooldown=skill.cooldownTicks();}
            int beat=++ss.comboStep;ss.comboWait=60;ss.comboLock=10;ss.animationTicks=25;
            Vec3 from=p.position().add(0,.8,0),end=from.add(dir.scale(beat==1?7:beat==2?5:1.6));
            for(var e:MagicDamage.targets(p.serverLevel(),new AABB(from,end).inflate(5),ev->NaturalPowersServer.validTarget(p,ev))){
                if(!p.hasLineOfSight(e))continue;
                boolean hit=beat==1?MagicDamage.contact(e,from,raycastStop(p.serverLevel(),p,from,end),1.2)!=null:
                    beat==2?MagicDamage.cone(e,from,dir,5,.40)!=null:MagicDamage.horizontalSq(e,end)<=3.4*3.4&&Math.abs(e.getY()-p.getY())<3;
                if(hit&&ss.comboDamage.pulseShare(p,e,3,beat==1?.25f:beat==2?.35f:.40f)){
                    SolMagicNet.hit(p,e);
                    if(beat==3&&!MagicDamage.boss(e)){e.push(0,.32,0);e.hurtMarked=true;}
                }
            }
            if(beat==1){
                p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,1.0f,0.78f);
                p.level().playSound(null,p.blockPosition(),SoundEvents.TRIDENT_THROW.value(),SoundSource.PLAYERS,0.7f,0.85f);
            }else if(beat==2){
                p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,1.1f,0.92f);
                p.level().playSound(null,p.blockPosition(),SoundEvents.WIND_CHARGE_BURST.value(),SoundSource.PLAYERS,0.8f,0.9f);
            }else{
                p.level().playSound(null,BlockPos.containing(end),SoundEvents.ANVIL_LAND,SoundSource.PLAYERS,0.9f,0.68f);
                p.level().playSound(null,BlockPos.containing(end),SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,0.75f,0.72f);
            }
            emitVfx(p,"sol_kiem_linh",2,1,from,end,dir,beat==3?3.4f:beat==2?5f:1.2f,beat==3?3.4f:beat==2?5f:1.2f,beat==3?18:14,"great_combo_"+beat);
            if(beat==3){SolPlayerMagic.startCooldown(p,2,ss.comboCooldown);ss.comboWait=1;}
            return true;
        }
        Vec3 dest=slot==2?Companions.destination(p,7):null;
        if(slot==2&&(dest==null||dest.distanceToSqr(p.position())<.01))return false;
        Vec3 ground=slot==4?NaturalPowersServer.groundPoint(p,22):null;
        if(slot==4&&ground==null)return false;
        if(slot==1&&!ss.great&&ss.buffTicks>0&&ss.buffHits>0)return false;
        if(!SolPlayerMagic.trySpendMana(p,skill.manaCost()))return false;
        if(slot!=1)SolPlayerMagic.startCooldown(p,slot,skill.cooldownTicks());
        if(slot==1){
            ss.buffTicks=120;ss.buffHits=3;ss.buffLastHitTick=-1;
            p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_RESONATE,SoundSource.PLAYERS,0.8f,1.55f);
            p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,0.6f,1.65f);
            emitVfx(p,"sol_kiem_linh",1,0,p.position(),p.position(),dir,0,1,16,"katana_focus");
        }
        if(slot==2){
            Vec3 from=p.position().add(0,.9,0),end=dest.add(0,.9,0);
            ss.animationTicks=24;slash(p,from,end,2,ap);p.teleportTo(dest.x,dest.y,dest.z);
            p.level().playSound(null,BlockPos.containing(dest),SoundEvents.PLAYER_ATTACK_CRIT,SoundSource.PLAYERS,0.75f,1.6f);
        }
        if(slot==3){
            ss.animationTicks=30;
            if(ss.great){
                Vec3 from=p.position().add(0,1,0),end=raycastStop(p.serverLevel(),p,from,from.add(dir.scale(16)));
                for(var e:MagicDamage.targets(p.serverLevel(),new AABB(from,end).inflate(4),ev->NaturalPowersServer.validTarget(p,ev))){
                    if(!p.hasLineOfSight(e)||MagicDamage.contact(e,from,end,3.0)==null)continue;
                    if(MagicDamage.hit(p,e,skill.baseDamage()*ap,4)){SolMagicNet.hit(p,e);if(!MagicDamage.boss(e)){e.push(dir.x*.8,.15,dir.z*.8);e.hurtMarked=true;}}
                }
                p.level().playSound(null,p.blockPosition(),SoundEvents.WIND_CHARGE_BURST.value(),SoundSource.PLAYERS,1.15f,0.65f);
                p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,1.1f,0.68f);
                p.level().playSound(null,p.blockPosition(),SoundEvents.ANVIL_PLACE,SoundSource.PLAYERS,0.55f,0.75f);
                emitVfx(p,"sol_kiem_linh",3,1,from,end,dir,3,3,24,"great_wave");
            }else{
                ss.heartWindupTicks=10;ss.heartAP=ap;ss.heartDir=dir;ss.heartLevel=p.serverLevel();
                Vec3 from=p.getEyePosition(),end=raycastStop(p.serverLevel(),p,from,from.add(dir.scale(16)));
                p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,0.8f,1.3f);
                p.level().playSound(null,p.blockPosition(),SoundEvents.END_PORTAL_FRAME_FILL,SoundSource.PLAYERS,0.6f,1.65f);
                emitVfx(p,"sol_kiem_linh",3,0,from,end,dir,1.2f,1.2f,10,"katana_draw");
            }
        }
        if(slot==4){
            ss.swordAP=ap;ss.arrayCenter=ground;ss.arrayLevel=p.serverLevel();ss.arrayWindupTicks=40;ss.ultimateDamage=new MagicDamage();ss.shockHit.clear();
            p.level().playSound(null,BlockPos.containing(ground),SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,1.2f,0.62f);
            p.level().playSound(null,BlockPos.containing(ground),SoundEvents.BELL_RESONATE,SoundSource.PLAYERS,1.0f,0.58f);
            emitVfx(p,"sol_kiem_linh",4,0,ground,ground,new Vec3(0,1,0),14,14,40,"descent");
        }
        return true;
    }

    // ---------------------------------------------------------------
    public static void serverTick(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            UUID id = p.getUUID();
            if (p.tickCount % 10 == 0 && !"sol_kiem_linh".equals(SolPlayerMagic.getPowerId(p))) {
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                    if (SolItems.kiemHonBlade(p.getInventory().getItem(i))) {
                        p.getInventory().setItem(i, ItemStack.EMPTY);
                    }
                }
            }
            tickBody(p, BODY.get(id));
            tickNuclear(p, NUC.get(id));
            tickSword(p, SWORD.get(id));
        }
    }

    private static void tickBody(ServerPlayer p, BodyState bs) {
        if (bs == null) return;
        if (bs.active) {
            if (bs.startupTicks > 0) {
                bs.startupTicks--;
                double progress = 1.0 - (bs.startupTicks / (bs.giantUlt ? 20.0 : 9.0));
                applyBodyScale(p, 1.0 + (bs.targetScale - 1.0) * progress, bs.giantUlt);
                if(bs.startupTicks==0){

                    bs.lastStride=p.position();
                    bs.strides=0;
                    bs.distance=0;
                }
                if (bs.startupTicks == 0 && bs.giantUlt) {
                    // Opening pressure wave + crater at feet
                    shock(p,false);
                    TempTerrainManager.crater(p, p.position(), 4.5, 2, 140, TempTerrainManager.CraterStyle.STONE);
                    p.level().playSound(null, p.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.7f, 0.6f);
                    emitVfx(p, "sol_cu_the", 4, 1, p.position(), p.position(), new Vec3(0, 1, 0), 5.0f, 6.5f, 20, "giant_open");
                }
            } else {
                // Safe ceiling check while enlarged
                if (!checkHeadroomScale(p, bs.targetScale)) {
                    revertScale(p, bs);
                    p.displayClientMessage(Component.literal("§e[Cự Thể] Không gian thu hẹp — tự thu nhỏ an toàn."), true);
                    return;
                }
                if (!SolPlayerMagic.drainSustained(p, bs.giantUlt ? 0.45f : 0.15f)) {
                    String formName = bs.giantUlt ? "Đại Hình" : "Cự Hóa";
                    revertScale(p, bs);
                    p.displayClientMessage(Component.literal("§7[Cự Thể] Hết Mana — thu khỏi " + formName + "."), true);
                    return;
                }
                applyBodyScale(p, bs.targetScale, bs.giantUlt);
                if(bs.giantUlt&&p.onGround()&&Math.hypot(p.getX()-bs.lastX,p.getZ()-bs.lastZ)>2){
                    bs.lastX=p.getX();bs.lastZ=p.getZ();
                    emitVfx(p,"sol_cu_the",4,2,p.position(),p.position(),p.getLookAngle(),1,1,12,"step");
                }
            }
        }
        // Chụp Trời catch window
        if (bs.catchWindowTicks > 0) {
            bs.catchWindowTicks--;
            double r = bs.active ? 3.2 : 2.1;
            Vec3 center = p.getEyePosition().add(p.getLookAngle().scale(1.4));
            for (Projectile proj : p.serverLevel().getEntitiesOfClass(Projectile.class, new AABB(center, center).inflate(r))) {
                if (!isCatchableProjectile(proj) || p.equals(proj.getOwner())) continue;
                bs.caughtProjectile = proj;
                if(proj.getOwner() instanceof LivingEntity owner)Training.hit(p,owner,2);
                bs.catchWindowTicks = 0;
                bs.catchHoldTicks = 40; // 2s hold window
                emitVfx(p,"sol_cu_the",1,1,center,center,p.getLookAngle(),0,0,bs.catchHoldTicks,"grip");
                proj.setDeltaMovement(Vec3.ZERO);
                proj.hurtMarked = true;
                p.level().playSound(null, p.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.9f, 0.7f);
                p.displayClientMessage(Component.literal("§e[Chụp Trời] Đã bắt! Bấm lại trong 2s để trả."), true);
                break;
            }
        } else if (bs.catchHoldTicks > 0) {
            bs.catchHoldTicks--;
            if (bs.caughtProjectile != null && bs.caughtProjectile.isAlive()) {
                Vec3 holdPos = p.getEyePosition().add(p.getLookAngle().scale(1.2));
                bs.caughtProjectile.setPos(holdPos.x, holdPos.y, holdPos.z);
                bs.caughtProjectile.setDeltaMovement(Vec3.ZERO);
            }else if(bs.caughtProjectile!=null){
                emitVfx(p,"sol_cu_the",1,3,p.position(),p.position(),p.getLookAngle(),0,0,1,"cancel");
                bs.caughtProjectile=null;
            }
            if (bs.catchHoldTicks == 0) {
                if (bs.caughtProjectile != null) bs.caughtProjectile.discard();
                bs.caughtProjectile = null;
            }
        }
        // Luân Thành roll / sprint charge
        if (bs.rollTicks > 0) {
            bs.rollTicks--;
            p.setSprinting(true);
            Vec3 look = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z);
            if (look.lengthSqr() > 1e-4) {
                look = look.normalize();
                double dot = bs.rollDir.dot(look);
                if (dot < 0.7) bs.rollDir = bs.rollDir.scale(0.85).add(look.scale(0.15)).normalize();
                else bs.rollDir = bs.rollDir.scale(0.6).add(look.scale(0.4)).normalize();
            }
            double speed = bs.speed;
            AABB path=p.getBoundingBox().expandTowards(bs.rollDir.scale(speed)).deflate(.0001);

            if (p.serverLevel().getBlockCollisions(p,path).iterator().hasNext()) {
                bs.rollTicks = 0;
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 1, false, false));
                p.level().playSound(null, p.blockPosition(), SoundEvents.STONE_HIT, SoundSource.PLAYERS, 0.9f, 0.7f);
            } else {
                p.setDeltaMovement(bs.rollDir.x * speed, p.getDeltaMovement().y, bs.rollDir.z * speed);
                p.hurtMarked = true;
                double hitR = 1.5 * rangeScale(bs);
                for (LivingEntity e : MagicDamage.targets(p.serverLevel(), p.getBoundingBox().inflate(hitR))) {
                    if (!NaturalPowersServer.validTarget(p,e) || bs.rollHit.contains(e.getUUID())) continue;
                    bs.rollHit.add(e.getUUID());
                    MagicDamage.hit(p,e,bs.rushDamage);
                    if(MagicDamage.boss(e)){bs.rollTicks=0;p.setDeltaMovement(Vec3.ZERO);break;}
                    e.push(bs.rollDir.x * 0.55, 0.25, bs.rollDir.z * 0.55);
                    e.hurtMarked = true;
                    SolMagicNet.hit(p, e);
                }
            }
        }
    }

    private static boolean isCatchableProjectile(Projectile proj) {
        return proj instanceof AbstractArrow
            || proj instanceof Snowball
            || proj instanceof ThrownEgg
            || proj instanceof SmallFireball
            || proj instanceof ThrownPotion
            || proj instanceof LlamaSpit;
    }

    private static void tickNuclear(ServerPlayer p, NuclearState ns) {
        if (ns == null) return;
        float ap = SolPlayerMagic.abilityPower(p);
        if (ns.heat > 0f && p.tickCount % 20 == 0) {
            if (ns.heat > 80f && p.getHealth() > 2.0f) {
                p.hurt(p.damageSources().onFire(), 1.0f);
            }
            ns.heat = Math.max(0f, ns.heat - 2.0f);
        }
        if (ns.reactorTicks > 0 && ns.reactorLevel != null) {
            ns.reactorTicks--;
            AABB box = new AABB(ns.reactorPos, ns.reactorPos).inflate(6.0);
            for (Projectile proj : ns.reactorLevel.getEntitiesOfClass(Projectile.class, box, e -> e.getOwner() != p && !MagicDamage.isAlly(p, e.getOwner()))) {
                Vec3 to = ns.reactorPos.subtract(proj.position());
                if (to.lengthSqr() > 0.2) { proj.setDeltaMovement(to.normalize().scale(0.45)); proj.hurtMarked = true; }
            }
            if (ns.reactorTicks % 16 == 0) {
                for (LivingEntity e : MagicDamage.targets(ns.reactorLevel, box, ev -> NaturalPowersServer.validTarget(p, ev))) {
                    if (MagicDamage.nearest(e,ns.reactorPos).distanceToSqr(ns.reactorPos) > 36.0) continue;
                    MagicDamage.hit(p, e, 2.5f * ns.reactorAP, 2);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 0));
                }
            }
            if (ns.reactorTicks == 0) detonateReactor(p, ns, false);
        }
        if (ns.shellTicks > 0) {
            ns.shellTicks--;
            if (ns.shellTicks == 0) releaseVent(p, ns, ap);
        }
        // Cột Phân Hạch + phóng xạ 4s
        if (ns.quangaPhase > 0 && ns.quangaLevel != null) {
            ns.quangaDelay--;
            if (ns.quangaDelay <= 0) {
                TempTerrainManager.crater(p, ns.quangaPos, 7.0, 2, 180, TempTerrainManager.CraterStyle.SCORCHED);
                damageRadius(ns.quangaLevel, p, ns.quangaPos, 9.0, 26f * ns.fieldAP, 0.55, 5);
                ns.quangaLevel.playSound(null, BlockPos.containing(ns.quangaPos), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.1f, 0.78f);
                emitVfx(p, "sol_hat_nhan", 3, 1, ns.quangaPos, ns.quangaPos, new Vec3(0, 1, 0), 9.0f, 9.5f, 80, "pillar_hit");
                ns.quangaPhase = 0;
            }
        } else if (ns.falloutTicks > 0 && ns.quangaLevel != null) {
            ns.falloutTicks--;
            if (ns.falloutTicks % 20 == 0) {
                for (LivingEntity e : MagicDamage.targets(ns.quangaLevel, new AABB(ns.quangaPos, ns.quangaPos).inflate(9.0), ev -> NaturalPowersServer.validTarget(p, ev))) {
                    if (MagicDamage.nearest(e,ns.quangaPos).distanceToSqr(ns.quangaPos) > 81.0) continue;
                    MagicDamage.hit(p, e, 2.5f * ns.fieldAP, 4);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 0));
                }
            }
        }
        // Tâm Bạo · Đại Nổ Hạt Nhân
        if (ns.tamBaoCharge > 0) {
            if (p.serverLevel() != ns.tamBaoLevel) {
                cancelTamBao(p, ns, "Đã rời chiều không gian — hủy Tâm Bạo.");
                return;
            }
            if (--ns.tamBaoCharge == 0) {
                ns.tamBaoSilence = 6; // 0.3s hush before detonation
            }
        } else if (ns.tamBaoSilence > 0) {
            if (--ns.tamBaoSilence == 0 && ns.tamBaoLevel != null) {
                Vec3 c = ns.tamBaoCenter;
                ServerLevel l = ns.tamBaoLevel;
                long now = l.getGameTime();
                TempTerrainManager.crater(p, c, 12.0, 5, 280, TempTerrainManager.CraterStyle.SCORCHED);
                for (LivingEntity e : MagicDamage.targets(l, new AABB(c, c).inflate(28.0), ev -> NaturalPowersServer.validTarget(p, ev))) {
                    double dist = Math.sqrt(MagicDamage.horizontalSq(e,c));
                    if (dist > 28.0) continue;
                    float mul = irrMul(ns, e, now);
                    Vec3 away = e.position().subtract(c);
                    Vec3 n = away.lengthSqr() > 1e-4 ? new Vec3(away.x, 0, away.z).normalize() : new Vec3(0, 0, 1);
                    if (dist <= 14.0) {
                        MagicDamage.hit(p, e, 100f * ns.blastAP * mul, 5);
                        e.push(n.x * 1.8, 0.55, n.z * 1.8);
                    } else {
                        float fall = (float) (1.0 - 0.5 * ((dist - 14.0) / 14.0));
                        MagicDamage.hit(p, e, 38f * ns.blastAP * mul * fall, 5);
                        e.push(n.x * 2.2, 0.45, n.z * 2.2);
                        e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                    }
                    e.hurtMarked = true;
                    SolMagicNet.hit(p, e);
                }
                ns.heat = 0f;
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0, false, false));
                emitVfx(p, "sol_hat_nhan", 4, 2, c, c, new Vec3(0, 1, 0), 14.0f, 28.0f, 120, "wave");
            }
        }
    }

    private static void tickSword(ServerPlayer p,SwordState ss){
        if(ss==null){
            for(int i=0;i<p.getInventory().getContainerSize();i++){
                ItemStack st=p.getInventory().getItem(i);
                if(!isBoundSword(st,p.getUUID(),""))continue;
                var cd=st.get(DataComponents.CUSTOM_DATA);
                if(cd!=null&&cd.copyTag().getBoolean("sol_ride")){
                    setRideTag(p,false);
                    if(!p.isCreative()&&!p.isSpectator()){
                        p.getAbilities().flying=false;p.getAbilities().mayfly=false;p.onUpdateAbilities();
                        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,50,0,true,false));
                    }
                    break;
                }
            }
            return;
        }
        if(!p.isAlive()||!"sol_kiem_linh".equals(SolPlayerMagic.getPowerId(p))){cancelPlayer(p);return;}
        if(ss.heartWindupTicks>0&&ss.heartLevel!=p.serverLevel())ss.heartWindupTicks=0;
        if((ss.arrayWindupTicks>0||ss.arrayWaveTicks>0)&&ss.arrayLevel!=p.serverLevel()){ss.arrayWindupTicks=ss.arrayWaveTicks=0;ss.ultimateDamage=null;ss.shockHit.clear();}
        if(ss.animationTicks>0)ss.animationTicks--;
        if(ss.comboLock>0)ss.comboLock--;
        if(ss.comboStep>0&&--ss.comboWait<=0){
            if(ss.comboStep==3){ss.comboStep=0;ss.comboDamage=null;ss.comboLock=0;}
            else finishCombo(p,ss);
        }
        if(ss.buffTicks>0&&--ss.buffTicks<=0){ss.buffHits=0;SolPlayerMagic.startCooldown(p,1,180);}
        if(ss.riding){
            if(ss.level!=p.serverLevel()||!SolItems.kiemHonGreat(p.getMainHandItem())||!isBoundSword(p.getMainHandItem(),p.getUUID(),"")||!SolPlayerMagic.drainFlight(p)){
                stopRide(p,ss);
            }else{
                if(!p.getAbilities().flying||!p.getAbilities().mayfly){p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.onUpdateAbilities();}
                p.fallDistance=0;
                if(p.tickCount%8==0)emitVfx(p,"sol_kiem_linh",1,1,p.position(),p.position(),CutSpaceServer.horizontalForward(p),0,SolItems.kiemHonTier(p.getMainHandItem()),12,"sword_ride");
            }
        }
        if(ss.heartWindupTicks>0&&--ss.heartWindupTicks==0){
            if(!isBoundSword(p.getMainHandItem(),p.getUUID(),"")||!SolItems.kiemHonKatana(p.getMainHandItem()))return;
            Vec3 dir=ss.heartDir,start=p.getEyePosition(),end=raycastStop(p.serverLevel(),p,start,start.add(dir.scale(16)));
            var source=new DamageSource(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
               .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,ResourceLocation.parse("solrpg:heart_cut"))),p,p);
            float hb=MagicDamage.baseDamage(p,4)*0.92f;
            for(var e:MagicDamage.targets(p.serverLevel(),new AABB(start,end).inflate(1.2,4.0,1.2),ev->NaturalPowersServer.validTarget(p,ev))){
                if(!p.hasLineOfSight(e)||MagicDamage.boxes(e).stream().noneMatch(b->b.inflate(1.2,4.0,1.2).clip(start,end).isPresent()||b.inflate(1.2,4.0,1.2).contains(start)))continue;
                int prev=e.invulnerableTime;e.invulnerableTime=0;
                if(Training.hurt(e,source,MagicDamage.cap(e,hb*ss.heartAP,4,hb))){SolMagicNet.hit(p,e);}
                else e.invulnerableTime=prev;
            }
            p.level().playSound(null,p.blockPosition(),SoundEvents.TRIDENT_THUNDER.value(),SoundSource.PLAYERS,0.75f,1.7f);
            p.level().playSound(null,p.blockPosition(),SoundEvents.GLASS_BREAK,SoundSource.PLAYERS,0.6f,1.6f);
            p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,1.0f,1.55f);
            emitVfx(p,"sol_kiem_linh",3,1,start,end,dir,1.2f,1.2f,24,"heart_slash");
        }
        if(ss.arrayWindupTicks>0&&--ss.arrayWindupTicks==0&&ss.arrayLevel==p.serverLevel()){
            TempTerrainManager.crater(p,ss.arrayCenter,8,3,200,TempTerrainManager.CraterStyle.STONE);
            for(var e:MagicDamage.targets(ss.arrayLevel,new AABB(ss.arrayCenter,ss.arrayCenter).inflate(6),ev->NaturalPowersServer.validTarget(p,ev))){
                if(MagicDamage.horizontalSq(e,ss.arrayCenter)>36)continue;
                if(ss.ultimateDamage.pulseShare(p,e,5,.60f))SolMagicNet.hit(p,e);
            }
            ss.arrayWaveTicks=12;
            ss.arrayLevel.playSound(null,BlockPos.containing(ss.arrayCenter),SoundEvents.ANVIL_LAND,SoundSource.PLAYERS,2,.52f);
            ss.arrayLevel.playSound(null,BlockPos.containing(ss.arrayCenter),SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,1.4f,0.62f);
            emitVfx(p,"sol_kiem_linh",4,1,ss.arrayCenter,ss.arrayCenter,new Vec3(0,1,0),14,14,30,"giant_impact");
        }
        if(ss.arrayWaveTicks>0&&ss.arrayLevel==p.serverLevel()){
            double radius=14.0*(13-ss.arrayWaveTicks)/12.0;
            for(var e:MagicDamage.targets(ss.arrayLevel,new AABB(ss.arrayCenter,ss.arrayCenter).inflate(radius,3,radius),ev->NaturalPowersServer.validTarget(p,ev))){
                if(MagicDamage.horizontalSq(e,ss.arrayCenter)>radius*radius||!ss.shockHit.add(e.getUUID()))continue;
                if(ss.ultimateDamage.pulseShare(p,e,5,.40f)){
                    SolMagicNet.hit(p,e);
                    if(!MagicDamage.boss(e)){Vec3 push=e.position().subtract(ss.arrayCenter).multiply(1,0,1).normalize();e.push(push.x*.7,.15,push.z*.7);e.hurtMarked=true;}
                }
            }
            ss.arrayWaveTicks--;
        }
    }
    private static void slash(ServerPlayer p,Vec3 a,Vec3 b,int slot,float ap){
        if(slot==2){
            p.level().playSound(null,BlockPos.containing(a),SoundEvents.TRIDENT_THROW.value(),SoundSource.PLAYERS,0.85f,1.5f);
            p.level().playSound(null,BlockPos.containing(a),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,0.9f,1.4f);
        }
        emitVfx(p,"sol_kiem_linh",slot,1,a,b,b.subtract(a).normalize(),1,2,14,"edge");
        for(var e:MagicDamage.targets(p.level(),new AABB(a,b).inflate(1),e->NaturalPowersServer.validTarget(p,e))){
            if(MagicDamage.contact(e,a,b,.85)==null)continue;
            var source=slot==3?new net.minecraft.world.damagesource.DamageSource(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE,ResourceLocation.parse("solrpg:heart_cut"))),p,p):p.damageSources().indirectMagic(p,p);
            float amount=slot==3?Math.min(14f,MagicDamage.boss(e)?.12f*e.getMaxHealth():14f):(slot==1?13f/3:MagicDamage.baseDamage(p,3))*ap;
            if(slot==2){
                if(MagicDamage.hit(p,e,amount,3)){SolMagicNet.hit(p,e);}
            }else if(Training.hurt(e,source,MagicDamage.cap(e,amount,slot+1,amount))){SolMagicNet.hit(p,e);}
        }
    }

    // ─── Helpers ───
    private static void damageRadius(ServerLevel level, ServerPlayer caster, Vec3 center, double radius, float dmg, double knock, int slot) {
        for (LivingEntity e : MagicDamage.targets(level, new AABB(center, center).inflate(radius))) {
            if (!NaturalPowersServer.validTarget(caster,e)) continue;
            if (MagicDamage.nearest(e,center).distanceToSqr(center) > radius * radius) continue;
            MagicDamage.hit(caster,e,dmg,slot);
            if (knock > 0.01 && !MagicDamage.boss(e)) {
                Vec3 d = e.position().subtract(center);
                Vec3 n = d.lengthSqr() > 1e-4 ? new Vec3(d.x, 0, d.z).normalize() : new Vec3(0, 0, 1);
                e.push(n.x * knock, 0.22, n.z * knock);
                e.hurtMarked = true;
            }
            SolMagicNet.hit(caster, e);
        }
    }

    private static Vec3 raycastStop(ServerLevel level, Entity shooter, Vec3 from, Vec3 to) {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
        return hit.getType() != HitResult.Type.MISS ? hit.getLocation() : to;
    }



    private static LivingEntity firstLivingOnRay(ServerLevel level, ServerPlayer caster, Vec3 from, Vec3 to, double pad) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity e : MagicDamage.targets(level, new AABB(from, to).inflate(pad))) {
            if (!NaturalPowersServer.validTarget(caster,e)) continue;
            var hit = MagicDamage.contact(e,from,to,pad);
            if (hit!=null) {
                double d = hit.distanceToSqr(from);
                if (d < bestDist) { bestDist = d; best = e; }
            }
        }
        return best;
    }

    private static void emitVfx(ServerPlayer p, String powerId, int slot, int phase, Vec3 o, Vec3 t, Vec3 f, float rHit, float rVis, int dur, String extra) {
        PacketDistributor.sendToPlayersNear(p.serverLevel(), null, o.x, o.y, o.z, 96.0,
            new SolMagicNet.V3VfxPayload(p.getId(), ++nextCastId, powerId, (byte) slot, (byte) phase,
                o.x, o.y, o.z, t.x, t.y, t.z, (float) f.x, (float) f.y, (float) f.z, rHit, rVis, dur, p.getRandom().nextLong(), extra));
    }
}
