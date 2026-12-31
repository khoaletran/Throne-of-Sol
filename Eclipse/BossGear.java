package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import sol.magic.MagicDamage;
import sol.magic.SolPlayerMagic;

/**
 * Server-side combat skills & armor set bonuses for all 17 exclusive boss items:
 * - 4 Lord Magic Relics: LMB primary spell + RMB signature skill (Mana).
 * - 5 Lord Weapons + 4 Guardian Handhelds: Epic Fight LMB + [V] / Hold [V] skill (Mana).
 * - 4 Guardian Armor Sets: 2-piece & 4-piece passives.
 */
final class BossGear {
    private static final ResourceLocation WORLDROOT_HP_MOD = ResourceLocation.fromNamespaceAndPath("solrpg", "worldroot_hp");
    private static final ResourceLocation WORLDROOT_KB_MOD = ResourceLocation.fromNamespaceAndPath("solrpg", "worldroot_kb");
    private static final ResourceLocation WAR_BOAR_SPD_MOD = ResourceLocation.fromNamespaceAndPath("solrpg", "war_boar_spd");

    private static final ThreadLocal<Boolean> ACTIVE_CAST = ThreadLocal.withInitial(() -> false);
    private static boolean installed;

    static boolean isActiveCast() { return Boolean.TRUE.equals(ACTIVE_CAST.get()); }

    // Per-player timers & states
    private static final Map<UUID, Map<String, Long>> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Long> V_CHARGE_START = new HashMap<>();
    private static final Map<UUID, String> V_CHARGE_ITEM = new HashMap<>();
    private static final Map<UUID, Long> RMB_CHARGE_START = new HashMap<>();
    private static final Map<UUID, Integer> SOL_HIT_STREAK = new HashMap<>();
    private static final Map<UUID, Long> AFTER_DODGE_UNTIL = new HashMap<>();
    private static final Map<UUID, Long> WAR_BOAR_WAVE_CD = new HashMap<>();
    private static final Map<UUID, Long> EMBER_RING_CD = new HashMap<>();
    private static final Map<UUID, Long> WORLDROOT_SHIELD_CD = new HashMap<>();
    private static final Map<UUID, List<UUID>> OURION_LOCKS = new HashMap<>();

    // Target marks
    private static final Map<UUID, Long> STATIC_MARK = new HashMap<>();       // Jovian static mark
    private static final Map<UUID, long[]> FROST_STACKS = new HashMap<>();    // [stacks, expireTick]
    private static final Map<UUID, Long> ARMOR_BREAK_UNTIL = new HashMap<>(); // Guardian key mace
    private static int serverTickCount;

    // Delayed world effects
    record Zone(ServerLevel level, UUID owner, String kind, Vec3 pos, Vec3 pos2, float yaw, long expireTick, int interval, long[] nextTick, boolean[] flag) {}
    private static final List<Zone> ZONES = new ArrayList<>();

    static final class RelicItem extends Item {
        public final String gearId;
        public final boolean hover;
        RelicItem(String gearId, boolean hover, Rarity rarity) {
            super(new Item.Properties().stacksTo(1).rarity(rarity)
                .attributes(SwordItem.createAttributes(
                    gearId.equals("guardian_venom_bell") ? Tiers.DIAMOND : Tiers.NETHERITE,
                    3, -2.5f)));
            this.gearId = gearId;
            this.hover = hover;
        }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp && !BossRevive.busy(sp)) {
                BossGear.onRightClick(sp, sl, gearId);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            String base = "tooltip.solrpg." + gearId;
            boolean bell = gearId.equals("guardian_venom_bell");
            GearTooltip.skillBlock(tooltip, "tooltip.solrpg.key.lmb", base + ".lmb_name", bell ? null : base + ".lmb_cost", base + ".lmb_desc");
            GearTooltip.skillBlock(tooltip, bell ? "tooltip.solrpg.key.z" : "tooltip.solrpg.key.rmb", base + ".rmb_name", base + ".rmb_cost", base + ".rmb_desc");
            GearTooltip.controlsLine(tooltip, bell ? "tooltip.solrpg.weapon.controls" : "tooltip.solrpg.relic.controls");
        }
    }

    static void install() {
        if (installed) return;
        installed = true;
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(BossGear::onServerTick);
        bus.addListener(BossGear::onPlayerTick);
        bus.addListener(BossGear::onIncomingDamage);
        bus.addListener(BossGear::onDamagePre);
        bus.addListener(BossGear::onDamagePost);
        bus.addListener(BossGear::onLogout);
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent ev) {
        clearPlayer(ev.getEntity().getUUID());
    }

    static void clearPlayer(UUID uid) {
        COOLDOWNS.remove(uid);
        V_CHARGE_START.remove(uid);
        V_CHARGE_ITEM.remove(uid);
        RMB_CHARGE_START.remove(uid);
        SURF.remove(uid);
        SOL_HIT_STREAK.remove(uid);
        AFTER_DODGE_UNTIL.remove(uid);
        WAR_BOAR_WAVE_CD.remove(uid);
        EMBER_RING_CD.remove(uid);
        WORLDROOT_SHIELD_CD.remove(uid);
        OURION_LOCKS.remove(uid);
    }

    static void reset() {
        COOLDOWNS.clear();
        V_CHARGE_START.clear();
        V_CHARGE_ITEM.clear();
        RMB_CHARGE_START.clear();
        SURF.clear();
        SOL_HIT_STREAK.clear();
        AFTER_DODGE_UNTIL.clear();
        WAR_BOAR_WAVE_CD.clear();
        EMBER_RING_CD.clear();
        WORLDROOT_SHIELD_CD.clear();
        OURION_LOCKS.clear();
        STATIC_MARK.clear();
        FROST_STACKS.clear();
        ARMOR_BREAK_UNTIL.clear();
        ZONES.clear();
    }

    static boolean isReady(UUID uid, String key, long now) {
        var map = COOLDOWNS.get(uid);
        return map == null || now >= map.getOrDefault(key, 0L);
    }

    static boolean checkCdRaw(UUID uid, String key, long now, int ticks) {
        var map = COOLDOWNS.computeIfAbsent(uid, k -> new HashMap<>());
        long ready = map.getOrDefault(key, 0L);
        if (now < ready) return false;
        map.put(key, now + ticks);
        return true;
    }

    static void rollbackCd(UUID uid, String key) {
        var map = COOLDOWNS.get(uid);
        if (map != null) map.remove(key);
    }

    static int armorPieces(LivingEntity e, String setId) {
        int count = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (setId.equals(SolItems.bossArmorSet(e.getItemBySlot(slot)))) count++;
        }
        return count;
    }

    static boolean checkCd(ServerPlayer p, String key, long now, int ticks) {
        return checkCdRaw(p.getUUID(), key, now, ticks);
    }

    static boolean spendMana(ServerPlayer p, float cost) {
        float finalCost = armorPieces(p, "dawnless") >= 2 ? cost * 0.88f : cost;
        return SolPlayerMagic.consumeMana(p, finalCost);
    }

    static float manaCostFor(String setId, int pieces, float base) {
        return ("dawnless".equals(setId) && pieces >= 2) ? base * 0.88f : base;
    }

    static void fx(ServerLevel l, Vec3 pos, String model, String clip, float yaw, float scale, int ticks, Vec3 end) {
        String payload = String.format(Locale.ROOT, "@gear|%s|%s|%.2f|%.2f|%.2f|%.1f|%.2f|%d|%.2f|%.2f|%.2f",
            model, clip, pos.x, pos.y, pos.z, yaw, scale, ticks, end.x, end.y, end.z);
        for (ServerPlayer q : l.players()) {
            if (q.distanceToSqr(pos) <= 56 * 56) {
                PacketDistributor.sendToPlayer(q, new Sol.Sync(payload));
            }
        }
    }

    static void fx(ServerLevel l, Vec3 pos, String model, String clip, float yaw, float scale, int ticks) {
        fx(l, pos, model, clip, yaw, scale, ticks, pos);
    }

    private static boolean validTarget(ServerPlayer owner, LivingEntity e) {
        return e != owner && e.isAlive() && !e.isSpectator() && !MagicDamage.isAlly(owner, e);
    }

    private static float deal(ServerPlayer p, LivingEntity target, float dmg) {
        return deal(p, target, dmg, false);
    }

    private static float deal(ServerPlayer p, LivingEntity target, float dmg, boolean magicRelic) {
        if (target == null || !validTarget(p, target)) return 0f;
        ACTIVE_CAST.set(true);
        try {
            double mult = 1.0;
            long now = p.level().getGameTime();
            if (ARMOR_BREAK_UNTIL.getOrDefault(target.getUUID(), 0L) > now) mult *= 1.18;
            if (isInAresBanner(p.serverLevel(), p.position(), now)) mult *= 1.18;
            if (isInGaiaCircle(p.serverLevel(), p.position(), now)) mult *= 1.15;
            float powerScale = magicRelic ? SolPlayerMagic.relicMagicPower(p) : SolPlayerMagic.weaponPower(p);
            float scaled = (float) (dmg * powerScale * mult);
            scaled = MagicDamage.cap(target, scaled, 3, dmg);
            DamageSource src = p.damageSources().magic();
            if (target.hurt(p.damageSources().playerAttack(p), scaled)) {
                return scaled;
            }
            if (target.hurt(src, scaled)) return scaled;
            return 0f;
        } finally {
            ACTIVE_CAST.set(false);
        }
    }

    private static boolean isInAresBanner(ServerLevel l, Vec3 pos, long now) {
        for (Zone z : ZONES) {
            if (z.level == l && z.kind.equals("ares_banner") && z.expireTick > now && z.pos.distanceToSqr(pos) <= 100) return true;
        }
        return false;
    }

    private static boolean isInGaiaCircle(ServerLevel l, Vec3 pos, long now) {
        for (Zone z : ZONES) {
            if (z.level == l && z.kind.equals("gaia_circle") && z.expireTick > now && z.pos.distanceToSqr(pos) <= 36) return true;
        }
        return false;
    }

    private static LivingEntity rayTarget(ServerPlayer p, double range, double inflate) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(p.getLookAngle().scale(range));
        LivingEntity best = null;
        double bestDist = range * range;
        for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(eye, end).inflate(inflate + 0.8), q -> validTarget(p, q))) {
            var hit = e.getBoundingBox().inflate(inflate).clip(eye, end);
            if (hit.isPresent()) {
                double d = eye.distanceToSqr(hit.get());
                if (d < bestDist) { bestDist = d; best = e; }
            }
        }
        return best;
    }

    private static Vec3 aimPoint(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(p.getLookAngle().scale(range));
        BlockHitResult bhr = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return bhr.getType() == HitResult.Type.MISS ? end : bhr.getLocation();
    }

    static int addFrostRaw(UUID uid, long now, int amount) {
        long[] st = FROST_STACKS.getOrDefault(uid, new long[]{0L, 0L});
        int stacks = st[1] > now ? (int) Math.min(3L, st[0] + amount) : Math.min(3, amount);
        FROST_STACKS.put(uid, new long[]{stacks, now + 100L});
        return stacks;
    }

    private static void addFrost(LivingEntity target, long now, int amount) {
        int stacks = addFrostRaw(target.getUUID(), now, amount);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, Math.min(2, stacks - 1)));
    }

    static void handleCommand(ServerPlayer p, String cmd) {
        if (p == null || BossRevive.busy(p) || p.isSpectator()) return;
        ServerLevel l = p.serverLevel();
        long now = l.getGameTime();
        String mainId = SolItems.bossGearId(p.getMainHandItem());
        String offId = SolItems.bossGearId(p.getOffhandItem());
        String activeId = mainId != null ? mainId : offId;

        switch (cmd) {
            case "lmb" -> {
                if (mainId != null && SolItems.isMagicRelic(p.getMainHandItem())) castRelicLmb(p, l, mainId, now);
            }
            case "rmb_start" -> {
                if ("ourion_star_grimoire".equals(mainId)&&isReady(p.getUUID(),mainId+"_rmb",now)) {
                    RMB_CHARGE_START.put(p.getUUID(),now);
                    OURION_LOCKS.put(p.getUUID(),new ArrayList<>());
                }
            }
            case "rmb_release" -> {
                Long start = RMB_CHARGE_START.remove(p.getUUID());
                if (start == null) return;
                if ("ourion_star_grimoire".equals(mainId)) {
                    releaseOurionMeteor(p, l, now);
                } else {
                    OURION_LOCKS.remove(p.getUUID());
                }
            }
            case "v_press" -> {
                if (activeId == null) return;
                if (activeId.equals("nereion_abyss_trident") || activeId.equals("sol_eclipse_blade")) {
                    V_CHARGE_START.put(p.getUUID(), now);
                    V_CHARGE_ITEM.put(p.getUUID(), activeId);
                    p.displayClientMessage(Component.literal("§e✦ Đang tụ lực [V]..."), true);
                    return;
                }
                castWeaponV(p, l, activeId, now, 0);
            }
            case "v_release" -> {
                Long st = V_CHARGE_START.remove(p.getUUID());
                String item = V_CHARGE_ITEM.remove(p.getUUID());
                if (st == null || item == null || !item.equals(activeId)) return;
                long held = Math.max(0, now - st);
                castWeaponV(p, l, item, now, held);
            }
        }
    }

    static void onRightClick(ServerPlayer p, ServerLevel l, String gearId) {
        long now = l.getGameTime();
        switch (gearId) {
            case "jovian_storm_grimoire" -> castField(p,l,now,true);
            case "vespera_mirror_grimoire" -> castField(p,l,now,false);
            case "gaia_root_grimoire" -> castGaiaCircle(p, l, now);
            default -> {}
        }
    }

    private static void castRelicLmb(ServerPlayer p, ServerLevel l, String id, long now) {
        switch (id) {
            case "vespera_mirror_grimoire" -> {
                if (!checkCd(p, "vespera_lmb", now, 11) || !spendMana(p, 6f)) return;
                Sol.playWeaponAnim(p, "relic_lmb");
                LivingEntity hit = rayTarget(p, 22, 0.45);
                Vec3 end = hit != null ? hit.getEyePosition() : aimPoint(p, 22);
                fx(l, p.getEyePosition(), "equipment/vespera_reflected_beam", "beam_fire", p.getYRot(), 1.0f, 10, end);
                l.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.6f, 1.5f);
                if (hit != null) {
                    deal(p, hit, 7f, true);
                    // Light bounce to 1 nearby target
                    for (LivingEntity near : l.getEntitiesOfClass(LivingEntity.class, hit.getBoundingBox().inflate(5), e -> e != hit && validTarget(p, e))) {
                        deal(p, near, 3.5f, true);
                        fx(l, hit.getEyePosition(), "equipment/vespera_reflected_beam", "beam_fire", p.getYRot(), 0.7f, 8, near.getEyePosition());
                        break;
                    }
                }
            }
            case "jovian_storm_grimoire" -> {
                if (!checkCd(p, "jovian_lmb", now, 11) || !spendMana(p, 7f)) return;
                Sol.playWeaponAnim(p, "relic_lmb");
                LivingEntity hit = rayTarget(p, 24, 0.5);
                Vec3 end = hit != null ? hit.getEyePosition() : aimPoint(p, 24);
                fx(l, p.getEyePosition(), "equipment/jovian_quick_bolt", "bolt_snap", p.getYRot(), 1.0f, 8, end);
                l.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.35f, 1.8f);
                if (hit != null) {
                    deal(p, hit, 8f, true);
                    STATIC_MARK.put(hit.getUUID(), now + 60);
                }
            }
            case "ourion_star_grimoire" -> {
                if (!checkCd(p, "ourion_lmb", now, 12) || !spendMana(p, 7f)) return;
                Sol.playWeaponAnim(p, "relic_lmb");
                LivingEntity hit = rayTarget(p, 26, 0.5);
                Vec3 end = hit != null ? hit.getEyePosition() : aimPoint(p, 26);
                fx(l, p.getEyePosition(), "equipment/ourion_frost_shard", "shard_fly", p.getYRot(), 1.0f, 10, end);
                l.playSound(null, p.blockPosition(), SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 0.55f, 1.6f);
                if (hit != null) {
                    deal(p, hit, 9f, true);
                    addFrost(hit, now, 1);
                }
            }
            case "gaia_root_grimoire" -> {
                if (!checkCd(p, "gaia_lmb", now, 13) || !spendMana(p, 8f)) return;
                Sol.playWeaponAnim(p, "relic_lmb");
                Vec3 eye = p.getEyePosition();
                LivingEntity close = rayTarget(p, 6, 0.9);
                float hpScale = SolPlayerMagic.healPower(p);
                if (close != null) {
                    fx(l, p.position().add(0, 1, 0), "equipment/gaia_root_lash", "lash_sweep", p.getYRot(), 1.0f, 10);
                    float healed = 0f;
                    for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(5.5), q -> validTarget(p, q))) {
                        healed += deal(p, e, 10f, true) * 0.08f;
                    }
                    if (healed > 0f) p.heal(Math.min(4f * hpScale, healed * hpScale));
                } else {
                    LivingEntity hit = rayTarget(p, 20, 0.55);
                    Vec3 end = hit != null ? hit.getEyePosition() : aimPoint(p, 20);
                    fx(l, eye, "equipment/gaia_thorn_seed", "seed_fly", p.getYRot(), 1.0f, 10, end);
                    if (hit != null) {
                        float dmg = deal(p, hit, 10f, true);
                        if (dmg > 0f) p.heal(Math.min(3f * hpScale, dmg * 0.08f * hpScale));
                    }
                }
                l.playSound(null, p.blockPosition(), SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.PLAYERS, 0.7f, 0.8f);
            }
        }
    }

    private record Surf(ServerLevel level,Vec3 start,Vec3 dir,long born,Set<UUID> hit){}
    private static final Map<UUID,Surf> SURF=new HashMap<>();

    static final int FIELD_INTERVAL=12;
    static int fieldDelay(boolean storm){return storm?30:10;}
    static int fieldLast(boolean storm){return fieldDelay(storm)+(storm?0:4*FIELD_INTERVAL);}
    static float fieldRadius(boolean storm){return storm?5f:4.5f;}
    static float fieldDamage(boolean storm,boolean marked){return storm?(marked?34f:28f):5.5f;}

    static boolean insideField(double dx,double dz,double radius){
        return dx*dx+dz*dz<=radius*radius;
    }

    static boolean insideWave(double forward,double lateral){
        return forward>=-.65&&forward<=1.65&&Math.abs(lateral)<=2.65;
    }

    private static boolean clearRay(ServerLevel l,Vec3 from,Vec3 to,ServerPlayer owner){
        return l.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner)).getType()==HitResult.Type.MISS;
    }

    private static void castField(ServerPlayer p,ServerLevel l,long now,boolean storm){
        String key=storm?"jovian_wall":"vespera_mirror_grimoire_rmb";
        if(!isReady(p.getUUID(),key,now))return;
        Vec3 eye=p.getEyePosition(), aimed=aimPoint(p,storm?16:18);
        var target=rayTarget(p,storm?16:18,.35);
        if(target!=null&&clearRay(l,eye,target.getEyePosition(),p))aimed=target.position();
        else if(aimed.distanceToSqr(eye)>.01)aimed=aimed.add(eye.subtract(aimed).normalize().scale(.12));
        Vec3 top=aimed.add(0,.08,0);
        var ground=l.clip(new ClipContext(top,top.add(0,-8,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,p));
        if(ground.getType()==HitResult.Type.MISS||!l.getWorldBorder().isWithinBounds(ground.getBlockPos())){
            p.displayClientMessage(Component.literal("§7Hãy nhắm vào mặt đất hoặc mục tiêu."),true);
            return;
        }
        Vec3 center=ground.getLocation().add(0,.06,0);
        Vec3 ceiling=l.clip(new ClipContext(center,center.add(0,12,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();
        if(storm&&ceiling.y-center.y<3){
            p.displayClientMessage(Component.literal("§7Không đủ khoảng trống để gọi cầu sấm."),true);
            return;
        }
        if(!checkCd(p,key,now,storm?640:520))return;
        if(!spendMana(p,storm?85:65)){
            rollbackCd(p.getUUID(),key);
            p.displayClientMessage(Component.literal("§cKhông đủ Mana!"),true);
            return;
        }
        Sol.playWeaponAnim(p, "relic_rmb");
        String kind=storm?"jovian_thunderfall":"vespera_mirror_field";
        int delay=fieldDelay(storm);
        ZONES.add(new Zone(l,p.getUUID(),kind,center,center,p.getYRot(),now+fieldLast(storm),FIELD_INTERVAL,new long[]{now+delay},new boolean[]{false}));
        fx(l,center,"equipment/"+kind,"cast",p.getYRot(),fieldRadius(storm),storm?46:68,storm?ceiling:center);
        l.playSound(null,BlockPos.containing(center),storm?SoundEvents.TRIDENT_THUNDER.value():SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.65f,storm?.67f:1.36f);
    }

    private static void fieldHit(Zone z,ServerPlayer owner,boolean storm,long now){
        Vec3 c=z.pos;
        double r=fieldRadius(storm);
        for(var e:z.level.getEntitiesOfClass(LivingEntity.class,new AABB(c,c).inflate(r,3,r),v->validTarget(owner,v))){
            if(!insideField(e.getX()-c.x,e.getZ()-c.z,r)||!clearRay(z.level,c.add(0,1,0),e.getEyePosition(),owner))continue;
            boolean marked=storm&&STATIC_MARK.getOrDefault(e.getUUID(),0L)>now;
            deal(owner,e,fieldDamage(storm,marked),true);
            if(marked){
                STATIC_MARK.remove(e.getUUID());
                fx(z.level,e.position(),"equipment/jovian_discharge","spark",0,1,7,e.getEyePosition());
            }
        }
        z.level.playSound(null,BlockPos.containing(c),storm?SoundEvents.LIGHTNING_BOLT_IMPACT:SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,storm?.95f:.33f,storm?.83f:1.65f);
    }

    // Velocity only. The player's actual position drives both the sweep and client crest.
    private static void surfTick(ServerPlayer p,long now){
        var ride=SURF.get(p.getUUID());
        if(ride==null)return;
        Vec3 d=ride.dir,c=p.position();
        if(ride.level!=p.serverLevel()||!p.isAlive()||p.isSpectator()||p.isPassenger()||BossRevive.busy(p)||now<ride.born||c.distanceToSqr(ride.start)>144){
            SURF.remove(p.getUUID());
            return;
        }
        for(var e:ride.level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(3.2,1,3.2),v->validTarget(p,v))){
            Vec3 v=e.position().subtract(c);
            if(!insideWave(v.dot(d),v.x*d.z-v.z*d.x)||ride.hit.contains(e.getUUID())||
                    !clearRay(ride.level,p.getEyePosition(),e.getEyePosition(),p))continue;
            ride.hit.add(e.getUUID());
            deal(p,e,p.isInWaterOrRain()?38f:30f);
            if(!MagicDamage.boss(e)){
                e.push(d.x*1.24,.39,d.z*1.24);
                e.hurtMarked=true;
            }
        }
        double remaining=10-c.subtract(ride.start).dot(d);
        double speed=Math.min(.88,remaining);
        var level=ride.level;
        boolean stop=remaining<.12||now-ride.born>=12||
            !level.noCollision(p,p.getBoundingBox().expandTowards(d.scale(speed)))||
            !level.getWorldBorder().isWithinBounds(BlockPos.containing(c.add(d.scale(speed))));
        double vy=p.getDeltaMovement().y;
        if(stop){
            SURF.remove(p.getUUID());
            p.setDeltaMovement(0,vy,0);
            fx(level,c,"equipment/nereion_break",Integer.toString(p.getId()),p.getYRot(),1,8,c.add(d));
        }else{
            p.setDeltaMovement(d.x*speed,now-ride.born<=1&&p.onGround()?.27:vy,d.z*speed);
        }
        p.hurtMarked=true;
    }

    private static void releaseOurionMeteor(ServerPlayer p, ServerLevel l, long now) {
        List<UUID> locked = OURION_LOCKS.remove(p.getUUID());
        List<LivingEntity> targets = new ArrayList<>();
        if (locked != null) {
            for (UUID uid : locked) {
                if (l.getEntity(uid) instanceof LivingEntity le && validTarget(p, le)) targets.add(le);
            }
        }
        if (targets.isEmpty()) {
            LivingEntity fallback = rayTarget(p, 26, 2.0);
            if (fallback != null) targets.add(fallback);
        }
        if (targets.isEmpty()) return;
        if (!checkCd(p, "ourion_star_grimoire_rmb", now, 700)) return;
        if (!spendMana(p, 95f)) {
            rollbackCd(p.getUUID(), "ourion_star_grimoire_rmb");
            p.displayClientMessage(Component.literal("§cKhông đủ Mana!"), true);
            return;
        }
        Sol.playWeaponAnim(p, "relic_rmb");
        for (int i = 0; i < targets.size(); i++) {
            LivingEntity t = targets.get(i);
            Vec3 dest = t.position();
            if (i + 1 < targets.size()) {
                fx(l, dest.add(0, 1.0, 0), "equipment/ourion_constellation_links", "link_glow", 0, 1.0f, 20, targets.get(i + 1).position().add(0, 1.0, 0));
            }
            fx(l, dest.add(0, 12, 0), "equipment/ourion_ice_meteor", "fall_impact", 0, 1.2f, 22, dest);
            ZONES.add(new Zone(l, p.getUUID(), "ourion_meteor", dest, dest, 0, now + 16, 16, new long[]{now + 16}, new boolean[]{false}));
        }
        l.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.4f);
    }

    private static void castGaiaCircle(ServerPlayer p, ServerLevel l, long now) {
        if (!checkCd(p, "gaia_rmb", now, 760) || !spendMana(p, 105f)) return;
        Sol.playWeaponAnim(p, "relic_rmb");
        Vec3 pos = aimPoint(p, 16);
        fx(l, pos, "equipment/gaia_resin_circle", "bloom_loop", 0, 1.0f, 160);
        ZONES.add(new Zone(l, p.getUUID(), "gaia_circle", pos, pos, 0, now + 160, 20, new long[]{now}, new boolean[]{false}));
        l.playSound(null, BlockPos.containing(pos), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9f, 0.9f);
    }

    private static void castVenomBell(ServerPlayer p, ServerLevel l, long now) {
        if (!checkCd(p, "venom_bell", now, 340) || !spendMana(p, 40f)) return;
        Sol.playWeaponAnim(p, "guardian_venom_bell");
        fx(l, p.position().add(0, 0.8, 0), "equipment/guardian_venom_bell_v", "ring", p.getYRot(), 1.0f, 18);
        l.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.0f, 0.85f);
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(5), q -> validTarget(p, q))) {
            deal(p, e, 16f, true);
            e.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0));
            if (!MagicDamage.boss(e)) {
                Vec3 push = e.position().subtract(p.position()).normalize().scale(0.8);
                e.push(push.x, 0.25, push.z); e.hurtMarked = true;
            }
        }
    }

    static final int VERDICT_DELAY=14;
    static final float VERDICT_RADIUS=4.5f;

    private static void castVerdict(ServerPlayer p,ServerLevel level,long now){
        if(!isReady(p.getUUID(),"sol_v",now))return;
        Vec3 eye=p.getEyePosition(),aim=aimPoint(p,14);
        var target=rayTarget(p,14,.32);
        if(target!=null&&eye.distanceToSqr(target.getEyePosition())<=196&&clearRay(level,eye,target.getEyePosition(),p)){
            aim=target.position();
        }else aim=aim.add(eye.subtract(aim).normalize().scale(.12));
        Vec3 top=aim.add(0,.17,0);
        var floor=level.clip(new ClipContext(top,top.add(0,-12,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,p));
        Vec3 c=floor.getLocation().add(0,.06,0);
        if(floor.getType()==HitResult.Type.MISS||!level.getWorldBorder().isWithinBounds(BlockPos.containing(c))
                ||!clearRay(level,eye,c.add(0,.1,0),p)){
            p.displayClientMessage(Component.literal("§7Hãy chọn một điểm đáp nhìn thấy được."),true);
            return;
        }
        Vec3 peak=level.clip(new ClipContext(c,c.add(0,13,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();
        if(peak.y-c.y<4){
            p.displayClientMessage(Component.literal("§7Cần ít nhất 4 block phía trên điểm giáng kiếm."),true);
            return;
        }
        if(!checkCd(p,"sol_v",now,840))return;
        if(!spendMana(p,115f)){
            rollbackCd(p.getUUID(),"sol_v");
            return;
        }
        Sol.playWeaponAnim(p, "sol_eclipse_blade");
        long hit=now+VERDICT_DELAY;
        ZONES.add(new Zone(level,p.getUUID(),"sol_verdict",c,peak,p.getYRot(),hit,1,new long[]{hit},new boolean[]{false}));
        fx(level,c,"equipment/sol_eclipse_blade_v","verdict",p.getYRot(),VERDICT_RADIUS,36,peak);
        level.playSound(null,p.blockPosition(),SoundEvents.BELL_RESONATE,SoundSource.PLAYERS,1f,.7f);
    }

    private static void strikeVerdict(Zone z,ServerPlayer owner){
        Vec3 c=z.pos;
        double r=VERDICT_RADIUS;
        if(!clearRay(z.level,z.pos2.add(0,-.08,0),c,owner))return;
        boolean bossHit=false;
        for(var e:z.level.getEntitiesOfClass(LivingEntity.class,new AABB(c,c).inflate(r,3,r),v->validTarget(owner,v))){
            if(!insideField(e.getX()-c.x,e.getZ()-c.z,r)
                    ||!clearRay(z.level,c.add(0,.85,0),e.getEyePosition(),owner))continue;
            if(deal(owner,e,44f)>0){
                e.igniteForSeconds(5);
                bossHit|=MagicDamage.boss(e);
            }
        }
        if(bossHit)SolPlayerMagic.addMana(owner,15f);
        z.level.playSound(null,BlockPos.containing(c),SoundEvents.ANVIL_LAND,SoundSource.PLAYERS,.9f,.63f);
    }

    private static void castWeaponV(ServerPlayer p, ServerLevel l, String id, long now, long heldTicks) {
        Vec3 look = p.getLookAngle();
        switch (id) {
            case "mercurios_disc" -> {
                if (!checkCd(p, "mercurios_v", now, 480) || !spendMana(p, 60f)) return;
                Sol.playWeaponAnim(p, "mercurios_disc");
                Vec3 end = p.getEyePosition().add(look.scale(14));
                fx(l, p.getEyePosition(), "equipment/mercurios_disc_v", "spin_return", p.getYRot(), 1.1f, 22, end);
                l.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.9f, 1.2f);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p.getEyePosition(), end).inflate(1.8), q -> validTarget(p, q))) {
                    deal(p, e, 12f);
                }
                ZONES.add(new Zone(l, p.getUUID(), "mercurios_return", end, p.position().add(0, 1, 0), p.getYRot(), now + 12, 12, new long[]{now + 12}, new boolean[]{false}));
            }
            case "ares_warbanner_spear" -> {
                if (!checkCd(p, "ares_v", now, 600) || !spendMana(p, 75f)) return;
                Sol.playWeaponAnim(p, "ares_warbanner_spear");
                Vec3 pos = aimPoint(p, 8);
                fx(l, pos, "equipment/ares_warbanner_spear_v", "plant_wave", p.getYRot(), 1.0f, 200);
                ZONES.add(new Zone(l, p.getUUID(), "ares_banner", pos, pos, p.getYRot(), now + 200, 40, new long[]{now + 10}, new boolean[]{false}));
                l.playSound(null, BlockPos.containing(pos), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7f, 0.8f);
            }
            case "kronar_chrono_scythe" -> {
                if (!checkCd(p, "kronar_v", now, 600) || !spendMana(p, 85f)) return;
                Sol.playWeaponAnim(p, "kronar_chrono_scythe");
                Vec3 pos = p.position().add(look.x * 3, 1.0, look.z * 3);
                fx(l, pos, "equipment/kronar_chrono_scythe_v", "echo_slash", p.getYRot(), 1.2f, 28);
                l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.65f);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(4.0), q -> validTarget(p, q))) {
                    deal(p, e, 16f);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                }
                SolPlayerMagic.reduceOtherCooldowns(p, -1, 40);
                ZONES.add(new Zone(l, p.getUUID(), "kronar_echo", pos, pos, p.getYRot(), now + 20, 20, new long[]{now + 20}, new boolean[]{false}));
            }
            case "nereion_abyss_trident" -> {
                if (heldTicks < 10) { p.displayClientMessage(Component.literal("§7Giữ [Z] lâu hơn để tung Sóng Triều Đen."), true); return; }
                if(p.isPassenger()||p.isSpectator()||(!p.onGround()&&!p.isInWater())){
                    p.displayClientMessage(Component.literal("§7Hãy đứng trên đất hoặc xuống nước để cưỡi sóng."),true);
                    return;
                }
                if(!checkCd(p,"nereion_v",now,680))return;
                if(!spendMana(p,95f)){rollbackCd(p.getUUID(),"nereion_v");return;}
                Sol.playWeaponAnim(p, "nereion_abyss_trident");
                double h=Math.toRadians(p.getYRot());
                Vec3 dir=new Vec3(-Math.sin(h),0,Math.cos(h));
                SURF.put(p.getUUID(),new Surf(l,p.position(),dir,now,new HashSet<>()));
                fx(l,p.position(),"equipment/nereion_surf",Integer.toString(p.getId()),p.getYRot(),1,13,p.position().add(dir.scale(10)));
                l.playSound(null,p.blockPosition(),SoundEvents.PLAYER_SPLASH_HIGH_SPEED,SoundSource.PLAYERS,1f,.78f);
                // PlayerTick.Post applies the initial impulse once, even on a same-tick release.
            }
            case "sol_eclipse_blade" -> {
                if (heldTicks < 16) { p.displayClientMessage(Component.literal("§7Giữ [Z] lâu hơn để gọi Nhật Thực."), true); return; }
                castVerdict(p,l,now);
            }
            case "guardian_key_mace" -> {
                if (!checkCd(p, "key_mace_v", now, 320) || !spendMana(p, 35f)) return;
                Sol.playWeaponAnim(p, "guardian_key_mace");
                Vec3 pos = p.position().add(look.x * 3, 0.4, look.z * 3);
                fx(l, pos, "equipment/guardian_key_mace_v", "wave", p.getYRot(), 1.0f, 16);
                l.playSound(null, p.blockPosition(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.PLAYERS, 0.9f, 0.7f);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p.position(), pos.add(look.scale(3))).inflate(2.0), q -> validTarget(p, q))) {
                    deal(p, e, 14f);
                    ARMOR_BREAK_UNTIL.put(e.getUUID(), now + 100);
                }
            }
            case "guardian_venom_bell" -> castVenomBell(p, l, now);
            case "guardian_storm_hammer" -> {
                if (!checkCd(p, "storm_hammer_v", now, 400) || !spendMana(p, 45f)) return;
                Sol.playWeaponAnim(p, "guardian_storm_hammer");
                LivingEntity hit = rayTarget(p, 12, 1.0);
                if (hit != null) {
                    fx(l, hit.position().add(0, 1.0, 0), "equipment/guardian_storm_hammer_v", "strike", p.getYRot(), 1.0f, 14);
                    deal(p, hit, 20f);
                    hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                    l.playSound(null, hit.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.7f, 1.2f);
                } else {
                    Vec3 strikePos = aimPoint(p, 10);
                    fx(l, strikePos.add(0, 0.5, 0), "equipment/guardian_storm_hammer_v", "strike", p.getYRot(), 1.15f, 14);
                    l.playSound(null, BlockPos.containing(strikePos), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.7f, 1.2f);
                    for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(strikePos, strikePos).inflate(2.5), q -> validTarget(p, q))) {
                        deal(p, e, 20f);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                    }
                }
            }
            case "guardian_tide_shield" -> {
                if (!checkCd(p, "tide_shield_v", now, 440) || !spendMana(p, 50f)) return;
                Sol.playWeaponAnim(p, "guardian_tide_shield");
                Vec3 pos = p.position().add(look.x * 2.5, 0.8, look.z * 2.5);
                fx(l, pos, "equipment/guardian_tide_shield_v", "clamp", p.getYRot(), 1.0f, 16);
                l.playSound(null, p.blockPosition(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.9f, 0.9f);
                SolPlayerMagic.grantShieldHp(p, 6f);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(2.6), q -> validTarget(p, q))) {
                    deal(p, e, 22f);
                    if (!MagicDamage.boss(e)) {
                        e.push(look.x * 0.9, 0.25, look.z * 0.9); e.hurtMarked = true;
                    }
                }
            }
        }
    }

    static void onDodge(ServerPlayer p) {
        long now = p.level().getGameTime();
        if (armorPieces(p, "war_boar") >= 2) AFTER_DODGE_UNTIL.put(p.getUUID(), now + 60);
        if (armorPieces(p, "war_boar") >= 4 && now >= WAR_BOAR_WAVE_CD.getOrDefault(p.getUUID(), 0L)) {
            WAR_BOAR_WAVE_CD.put(p.getUUID(), now + 160);
            for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(3.5), q -> validTarget(p, q))) {
                deal(p, e, 7f);
                if (!MagicDamage.boss(e)) {
                    Vec3 push = e.position().subtract(p.position()).normalize().scale(0.9);
                    e.push(push.x, 0.2, push.z); e.hurtMarked = true;
                }
            }
        }
        if (armorPieces(p, "dawnless") >= 4) {
            for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(3.0), q -> validTarget(p, q))) {
                addFrost(e, now, 1);
            }
            p.serverLevel().sendParticles(ParticleTypes.SNOWFLAKE, p.getX(), p.getY() + 0.5, p.getZ(), 14, 1.0, 0.3, 1.0, 0.02);
        }
    }

    static void onParry(ServerPlayer p) {
        long now = p.level().getGameTime();
        if (armorPieces(p, "ember_guard") >= 4 && now >= EMBER_RING_CD.getOrDefault(p.getUUID(), 0L)) {
            EMBER_RING_CD.put(p.getUUID(), now + 120);
            for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4.0), q -> validTarget(p, q))) {
                deal(p, e, 9f);
                e.igniteForSeconds(3);
            }
            p.serverLevel().sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 0.5, p.getZ(), 20, 1.5, 0.2, 1.5, 0.05);
        }
    }

    private static void onServerTick(ServerTickEvent.Post ev) {
        if (++serverTickCount % 600 == 0 && ev.getServer().overworld() != null) {
            long gt = ev.getServer().overworld().getGameTime();
            STATIC_MARK.entrySet().removeIf(e -> e.getValue() <= gt);
            FROST_STACKS.entrySet().removeIf(e -> e.getValue()[1] <= gt);
            ARMOR_BREAK_UNTIL.entrySet().removeIf(e -> e.getValue() <= gt);
            AFTER_DODGE_UNTIL.entrySet().removeIf(e -> e.getValue() <= gt);
            WAR_BOAR_WAVE_CD.entrySet().removeIf(e -> e.getValue() <= gt);
            EMBER_RING_CD.entrySet().removeIf(e -> e.getValue() <= gt);
            WORLDROOT_SHIELD_CD.entrySet().removeIf(e -> e.getValue() <= gt);
            COOLDOWNS.entrySet().removeIf(entry -> {
                entry.getValue().entrySet().removeIf(c -> c.getValue() <= gt);
                return entry.getValue().isEmpty();
            });
        }
        if (ZONES.isEmpty()) return;
        Iterator<Zone> it = ZONES.iterator();
        while (it.hasNext()) {
            Zone z = it.next();
            ServerLevel l = z.level;
            long now = l.getGameTime();
            ServerPlayer owner = l.getServer().getPlayerList().getPlayer(z.owner);
            if (owner == null || !owner.isAlive() || owner.serverLevel() != l || now > z.expireTick) {
                it.remove();
                continue;
            }
            if (now < z.nextTick[0]) continue;
            z.nextTick[0] = now + z.interval;
            switch (z.kind) {
                case "jovian_thunderfall" -> {fieldHit(z,owner,true,now);it.remove();}
                case "vespera_mirror_field" -> fieldHit(z,owner,false,now);
                case "ourion_meteor" -> {
                    long[] st = new long[]{0L, 0L};
                    for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(z.pos, z.pos).inflate(3.2), q -> validTarget(owner, q))) {
                        long[] f = FROST_STACKS.getOrDefault(e.getUUID(), st);
                        int bonus = f[1] > now ? (int) (f[0] * 4L) : 0;
                        deal(owner, e, 26f + bonus, true);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                        FROST_STACKS.remove(e.getUUID());
                    }
                    it.remove();
                }
                case "gaia_circle" -> {
                    for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(z.pos, z.pos).inflate(6.0), q -> q.isAlive())) {
                        if (e instanceof ServerPlayer ally && (ally == owner || SolParty.sameParty(owner, ally))) {
                            ally.heal(1.5f * SolPlayerMagic.healPower(owner));
                            fx(l,ally.position(),"equipment/gaia_pollen",Integer.toString(ally.getId()),0,1,20);
                        } else if (validTarget(owner, e)) {
                            deal(owner, e, 6f, true);
                            if (!MagicDamage.boss(e)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 4));
                        }
                    }
                }
                case "ares_banner" -> {
                    if (!z.flag[0]) {
                        z.flag[0] = true;
                        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(z.pos, z.pos).inflate(6.0), q -> validTarget(owner, q))) {
                            deal(owner, e, 18f);
                        }
                    }
                }
                case "sol_verdict" -> {
                    it.remove();
                    if(!owner.isSpectator()&&!BossRevive.busy(owner))strikeVerdict(z,owner);
                }
                case "kronar_echo" -> {
                    for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(z.pos, z.pos).inflate(4.2), q -> validTarget(owner, q))) {
                        deal(owner, e, 16f);
                    }
                    it.remove();
                }
                case "mercurios_return" -> {
                    for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(z.pos, z.pos2).inflate(1.8), q -> validTarget(owner, q))) {
                        deal(owner, e, 12f);
                        ARMOR_BREAK_UNTIL.put(e.getUUID(), now + 80);
                    }
                    it.remove();
                }
            }
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post ev) {
        if (!(ev.getEntity() instanceof ServerPlayer p)) return;
        long now = p.level().getGameTime();

        surfTick(p,now);
        // Ourion lock-on while holding RMB
        if (RMB_CHARGE_START.containsKey(p.getUUID()) && "ourion_star_grimoire".equals(SolItems.bossGearId(p.getMainHandItem()))) {
            if (p.tickCount % 4 == 0) {
                List<UUID> locked = OURION_LOCKS.computeIfAbsent(p.getUUID(), k -> new ArrayList<>());
                if (locked.size() < 3) {
                    LivingEntity t = rayTarget(p, 26, 1.2);
                    if (t != null && !locked.contains(t.getUUID())) {
                        locked.add(t.getUUID());
                        p.displayClientMessage(Component.literal("§b✦ Đã khóa mục tiêu (" + locked.size() + "/3)"), true);
                    }
                }
            }
        }
        if (p.tickCount % 20 != 0) return;

        // Armor set passive attributes & effects
        int wr = armorPieces(p, "worldroot_guard");
        var maxHp = p.getAttribute(Attributes.MAX_HEALTH);
        var kbRes = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (maxHp != null) {
            maxHp.removeModifier(WORLDROOT_HP_MOD);
            if (wr >= 2) maxHp.addTransientModifier(new AttributeModifier(WORLDROOT_HP_MOD, 4.0, AttributeModifier.Operation.ADD_VALUE));
        }
        if (kbRes != null) {
            kbRes.removeModifier(WORLDROOT_KB_MOD);
            if (wr >= 2) kbRes.addTransientModifier(new AttributeModifier(WORLDROOT_KB_MOD, 0.35, AttributeModifier.Operation.ADD_VALUE));
        }
        if (wr >= 4 && p.getHealth() < p.getMaxHealth()) p.heal(0.5f * SolPlayerMagic.healPower(p));

        int wb = armorPieces(p, "war_boar");
        var spd = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) {
            spd.removeModifier(WAR_BOAR_SPD_MOD);
            if (wb >= 2) spd.addTransientModifier(new AttributeModifier(WAR_BOAR_SPD_MOD, 0.08, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        if (armorPieces(p, "ember_guard") >= 2) {
            p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false, false));
        }
        if (p.isInWaterOrRain() && p.getOffhandItem().is(SolItems.GUARDIAN_TIDE_SHIELD.get())) {
            p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 0, true, false, false));
        }
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent ev) {
        if (!(ev.getEntity() instanceof ServerPlayer p)) return;
        long now = p.level().getGameTime();
        if (armorPieces(p, "worldroot_guard") >= 4 && p.getHealth() - ev.getAmount() <= p.getMaxHealth() * 0.25f
                && now >= WORLDROOT_SHIELD_CD.getOrDefault(p.getUUID(), 0L)) {
            WORLDROOT_SHIELD_CD.put(p.getUUID(), now + 1500);
            SolPlayerMagic.grantShieldHp(p, 8f);
            p.displayClientMessage(Component.literal("§a✦ Khiên Mầm Cổ kích hoạt!"), true);
        }
    }

    private static void onDamagePre(LivingDamageEvent.Pre ev) {
        if (SolItems.castingWeapon()) return;
        if (!(ev.getSource().getEntity() instanceof ServerPlayer p)) return;
        long now = p.level().getGameTime();
        float dmg = ev.getNewDamage();
        if (AFTER_DODGE_UNTIL.getOrDefault(p.getUUID(), 0L) > now) {
            AFTER_DODGE_UNTIL.remove(p.getUUID());
            dmg *= 1.15f;
        }
        String weapon = SolItems.bossGearId(p.getMainHandItem());
        if ("nereion_abyss_trident".equals(weapon) && p.isInWaterOrRain()) dmg *= 1.20f;
        if ("kronar_chrono_scythe".equals(weapon)) {
            ev.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
            SolPlayerMagic.reduceOtherCooldowns(p, -1, 10);
        }
        if ("sol_eclipse_blade".equals(weapon)) {
            ev.getEntity().igniteForSeconds(3);
            int streak = SOL_HIT_STREAK.getOrDefault(p.getUUID(), 0) + 1;
            if (streak >= 4) { streak = 0; SolPlayerMagic.addMana(p, 12f); }
            SOL_HIT_STREAK.put(p.getUUID(), streak);
        }
        if (armorPieces(p, "dawnless") >= 4) addFrost(ev.getEntity(), now, 1);
        ev.setNewDamage(dmg);
    }

    private static void onDamagePost(LivingDamageEvent.Post ev) {
        if (ev.getNewDamage() <= 0 || !(ev.getEntity() instanceof ServerPlayer p)) return;
        if (ev.getSource().getEntity() instanceof LivingEntity attacker && attacker != p) {
            if (armorPieces(p, "ember_guard") >= 4) attacker.igniteForSeconds(2);
            if (p.isBlocking() && (p.getOffhandItem().is(SolItems.GUARDIAN_TIDE_SHIELD.get()) || p.getMainHandItem().is(SolItems.GUARDIAN_TIDE_SHIELD.get()))) {
                attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            }
        }
    }
}
