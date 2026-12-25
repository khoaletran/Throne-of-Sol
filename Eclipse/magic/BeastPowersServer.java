package sol.magic;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Batch 3 — 3 Beast Powers (Fenrir, Nemea, Roc — 12 skills + 3 passives).
 * Skills 1-3 work in human form AND adapt range/width when transformed via slot 4 (shared cooldowns).
 * NEVER overwrites UUID, inventory, or player race; NEVER grants infinite flight.
 * Reverts safely on expiry, death, logout, dimension change, or power switch.
 */
public final class BeastPowersServer {
    public static final Set<String> POWER_IDS = Set.of("sol_fenrir", "sol_nemea", "sol_roc");
    static ResourceLocation formId(String power) {
        return ResourceLocation.parse("solrpg:beast_scale/" + power);
    }
    private static void clearScale(ServerPlayer p) {
        var scale = p.getAttribute(Attributes.SCALE);
        if (scale != null) for (String key : POWER_IDS) {
            var id = formId(key);
            if (scale.getModifier(id) != null) {
                scale.removeModifier(id);
                p.refreshDimensions();
            }
        }
    }
    private static final AtomicInteger NEXT_ID = new AtomicInteger(40000);
    private static final class Form {
        long lastHit,wingTick;
        int hits,wing,dive;
        double startY;
        float diveDamage;
        final Map<Integer,Long> ram=new HashMap<>();
    }
    private static final Map<UUID,Form> forms=new HashMap<>();
    private static final List<ActiveDash> DASHES = new ArrayList<>();
    private static final class ActiveDash {
        final UUID casterId;
        final ServerLevel level;
        final float dmg;
        final MobEffectInstance eff;
        final Set<UUID> hit = new HashSet<>();
        int ticksLeft;
        ActiveDash(UUID casterId, ServerLevel level, float dmg, MobEffectInstance eff, int ticksLeft) {
            this.casterId = casterId; this.level = level; this.dmg = dmg; this.eff = eff; this.ticksLeft = ticksLeft;
        }
    }
    static void wing(ServerPlayer p,int mode){
        Form f=forms.get(p.getUUID());
        if(f==null||!isTransformed(p,"sol_roc")||mode<0||mode>2)return;
        f.wing=mode;f.wingTick=p.tickCount;
    }
    private static void bonus(ServerPlayer p,net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr,double value,boolean percent){
        var a=p.getAttribute(attr);
        if(a==null)return;
        var id=ResourceLocation.parse("solrpg:beast_bonus");
        if(value==0)a.removeModifier(id);
        else if(a.getModifier(id)==null)a.addTransientModifier(new AttributeModifier(id,value,percent?AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL:AttributeModifier.Operation.ADD_VALUE));
    }
    private static final Map<UUID, String> FORM_POWER = new HashMap<>();

    record Quarry(UUID target,long expiry){}
    private static final Map<UUID,Quarry> hunt=new HashMap<>();
    public static void install() {
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre e)->{
            if(e.getEntity() instanceof ServerPlayer victim&&isTransformed(victim,"sol_nemea")){
                Training.defend(victim,e.getSource().getEntity(),e.getNewDamage()*.4f);
                e.setNewDamage(e.getNewDamage()*.6f);
            }
            if(!e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                ||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)||!hasActiveForm(p)||e.getEntity()==p)return;
            var f=forms.get(p.getUUID());
            var power=FORM_POWER.get(p.getUUID());
            if(f.hits>0&&f.lastHit==p.tickCount)return;
            if(power.equals("sol_nemea")&&p.tickCount-f.lastHit>45)f.hits=0;
            f.lastHit=p.tickCount;
            int clip=5+(f.hits++%2);
            int fx=1;
            Vec3 from=p.getEyePosition(),to=e.getEntity().getBoundingBox().getCenter(),dir=CutSpaceServer.horizontalForward(p);
            if(power.equals("sol_fenrir")){
                fx=2;
                e.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,0));
            }else if(power.equals("sol_nemea")&&f.hits%3==0){
                clip=7;fx=2;
                MagicDamage.passive(()->hitCone(p,p.serverLevel(),from,dir,6,65,8,null));
                p.level().playSound(null,p.blockPosition(),SoundEvents.RAVAGER_ROAR,SoundSource.PLAYERS,1,.8f);
            }
            PacketDistributor.sendToPlayersNear(p.serverLevel(),null,from.x,from.y,from.z,96,new SolMagicNet.Motion(p.getId(),power,clip,0));
            if(!power.equals("sol_roc"))broadcast(p,p.serverLevel(),power,NEXT_ID.getAndIncrement(),fx,from,to,dir,2,3,10);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingFallEvent e)->{
            if(e.getEntity() instanceof ServerPlayer p&&isTransformed(p,"sol_roc"))e.setDamageMultiplier(0);
        });
        NeoForge.EVENT_BUS.addListener((LivingKnockBackEvent ev)->{
            if(ev.getEntity() instanceof ServerPlayer p&&isTransformed(p,"sol_nemea"))ev.setCanceled(true);
            else if(ev.getEntity() instanceof ServerPlayer p&&p.onGround()&&"sol_nemea".equals(SolPlayerMagic.getPowerId(p)))ev.setStrength(ev.getStrength()*.85f);
        });
    }

    public static boolean isTransformed(ServerPlayer p,String powerId){return powerId.equals(FORM_POWER.get(p.getUUID()));}
    public static boolean hasActiveForm(ServerPlayer p){return forms.containsKey(p.getUUID());}

    public static void revert(ServerPlayer p) {
        UUID id = p.getUUID();
        hunt.remove(id);
        if(forms.remove(id)!=null){
            for(var attr:List.of(Attributes.MOVEMENT_SPEED,Attributes.JUMP_STRENGTH,Attributes.STEP_HEIGHT,Attributes.KNOCKBACK_RESISTANCE))bonus(p,attr,0,false);
            int cd="sol_fenrir".equals(FORM_POWER.get(id))?360:400;
            SolPlayerMagic.startCooldown(p,3,cd);
        }
        FORM_POWER.remove(id);
        clearScale(p);
    }

    private static void applyBeastScale(ServerPlayer p, double addMult) {
        var scale = p.getAttribute(Attributes.SCALE);
        if (scale == null) return;
        clearScale(p);
        scale.addTransientModifier(new AttributeModifier(formId(FORM_POWER.get(p.getUUID())), addMult, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        p.refreshDimensions();
    }

    private static boolean validTarget(ServerPlayer caster, Entity e) {
        if (MagicDamage.isAlly(caster, e)) return false;
        if (!(e instanceof LivingEntity le) || !le.isAlive() || le.isSpectator()) return false;
        if (le.getUUID().equals(caster.getUUID())) return false;
        if (le instanceof TamableAnimal ta && caster.getUUID().equals(ta.getOwnerUUID())) return false;
        if (le instanceof ServerPlayer sp && sp.isCreative()) return false;
        return true;
    }

    private static void broadcast(ServerPlayer caster, ServerLevel lvl, String powerId, int id, int idx, Vec3 o, Vec3 t, Vec3 fwd, float rHit, float rVis, int dur) {
        PacketDistributor.sendToPlayersNear(lvl, null, o.x, o.y, o.z, 96.0,
            new SolMagicNet.NaturalVfxPayload(caster.getId(), id, powerId, (byte) idx, o.x, o.y, o.z, t.x, t.y, t.z, (float) fwd.x, (float) fwd.z, rHit, rVis, dur, lvl.getRandom().nextLong()));
    }

    private static void hitCone(ServerPlayer p, ServerLevel lvl, Vec3 o, Vec3 fwd, double range, double halfAngleDeg, float dmg, MobEffectInstance eff) {
        double cosMin = Math.cos(Math.toRadians(halfAngleDeg));
        Vec3 dir = fwd.lengthSqr() > 1e-6 ? fwd.normalize() : new Vec3(0, 0, 1);
        AABB box = new AABB(o.x - range, o.y - range, o.z - range, o.x + range, o.y + range, o.z + range);
        for (LivingEntity le : MagicDamage.targets(lvl, box, e -> validTarget(p, e))) {
            Vec3 to=MagicDamage.cone(le,o,dir,range,cosMin);
            if(to==null)continue;
            float scale=ChargeSystem.factor()*SolPlayerMagic.abilityPower(p);
            if("sol_fenrir".equals(SolPlayerMagic.getPowerId(p))){
                if(eff!=null&&eff.getEffect()==MobEffects.GLOWING){
                    hunt.put(p.getUUID(),new Quarry(le.getUUID(),lvl.getGameTime()+150));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,120,0));
                }
                var marked=hunt.get(p.getUUID());
                if(halfAngleDeg==45&&marked!=null&&marked.expiry>lvl.getGameTime()&&marked.target.equals(le.getUUID()))scale*=1.35f;
            }
            if (MagicDamage.hit(p,le,dmg*scale)){
                SolMagicNet.hit(p,le);
                var quarry=hunt.get(p.getUUID());
                if(halfAngleDeg==45&&quarry!=null&&quarry.expiry>lvl.getGameTime()&&quarry.target.equals(le.getUUID())&&Training.eligible(le)){
                    hunt.remove(p.getUUID());Training.give(p,2);
                }
            }
            if (eff != null) le.addEffect(new MobEffectInstance(eff));
        }
    }

    public static boolean activate(ServerPlayer p, String powerId, SolMagicRegistry.SkillSpec spec, int slot) {
        ServerLevel lvl = p.serverLevel();
        Vec3 fwd = CutSpaceServer.horizontalForward(p);
        Vec3 chest = p.position().add(0, 1.15, 0);
        int idx = slot + 1;

        // Slot 4 toggles Beast Form (revert cleanly on re-press)
        if (idx == 4 && isTransformed(p, powerId)) {
            revert(p);
            p.displayClientMessage(Component.literal("§7Đã hoàn nguyên về dạng người."), true);
            System.out.printf("[SOL Beast] %s REVERT player=%s%n", powerId, p.getScoreboardName());
            return true;
        }

        if (SolPlayerMagic.cooldownLeft(p, slot) > 0) return false;
        if (idx == 4) {
            float factor = switch (powerId) { case "sol_nemea" -> 1.24f; case "sol_roc" -> 1.14f; default -> 1.16f; };
            if (!lvl.noCollision(p, p.getDimensions(p.getPose()).scale(factor).makeBoundingBox(p.position()))) {
                p.displayClientMessage(Component.literal("Không đủ chỗ để Hóa Thú."), true);
                return false;
            }
        }
        if (!SolPlayerMagic.consumeMana(p, spec.manaCost())) return false;
        if(idx==4)forms.put(p.getUUID(),new Form());
        else SolPlayerMagic.startCooldown(p,slot,idx==2&&isTransformed(p,"sol_fenrir")?Math.round(spec.cooldownTicks()*.7f):spec.cooldownTicks());

        boolean beast = isTransformed(p, powerId);
        int id = NEXT_ID.getAndIncrement();
        long now = lvl.getGameTime();

        switch (powerId) {
            case "sol_fenrir" -> {
                switch (idx) {
                    case 1 -> { // Truy Dấu (+25% duration from passive Mũi Săn)
                        double r = beast ? 24.0 : 18.0;
                        Vec3 aim = p.getLookAngle().normalize();
                        hitCone(p, lvl, chest, aim, r, 24, beast ? 9f : 6f, new MobEffectInstance(MobEffects.GLOWING, 150, 0));
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.WOLF_HOWL, SoundSource.PLAYERS, 0.7f, 1.3f);
                        broadcast(p, lvl, powerId, id, 1, chest, chest.add(aim.scale(r)), aim, 2f, beast ? 5.5f : 3f, 14);
                    }
                    case 2 -> { // Vồ Sườn
                        double dist = beast ? 16.0 : 9.0;
                        p.setDeltaMovement(fwd.x * (beast ? 1.55 : 1.15)*ChargeSystem.factor(), 0.28, fwd.z * (beast ? 1.55 : 1.15)*ChargeSystem.factor()); p.hurtMarked = true;
                        DASHES.add(new ActiveDash(p.getUUID(), lvl, (beast ? 18f : 13f) * ChargeSystem.factor() * SolPlayerMagic.abilityPower(p), null, 10));
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.WOLF_GROWL, SoundSource.PLAYERS, 0.9f, 1.1f);
                        broadcast(p, lvl, powerId, id, 2, chest, chest.add(fwd.scale(dist)), fwd, beast ? 3.5f : 2f, beast ? 7f : 4f, 16);
                    }
                    case 3 -> { // Xé Mồi
                        double r = beast ? 6.5 : 4.0;
                        Vec3 aim = p.getLookAngle().normalize();
                        hitCone(p, lvl, chest, aim, r, 45, beast ? 25f : 18f, null);
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0f, 0.9f);
                        broadcast(p, lvl, powerId, id, 3, chest, chest.add(aim.scale(r)), aim, (float) r, beast ? 8f : (float) r + 1f, 14);
                    }
                    case 4 -> { // Lang Hóa (NO arena damage on transform!)
                        FORM_POWER.put(p.getUUID(), powerId);
                        
                        applyBeastScale(p, 0.16);
                        bonus(p,Attributes.JUMP_STRENGTH,.32,false);bonus(p,Attributes.STEP_HEIGHT,.65,false);
                        lvl.playSound(null, p.blockPosition(), SoundEvents.WOLF_HOWL, SoundSource.PLAYERS, 1.1f, 0.8f);
                        broadcast(p, lvl, powerId, id, 4, p.position(), p.position(), fwd, 3f, 5f, 24);
                    }
                }
            }
            case "sol_nemea" -> {
                switch (idx) {
                    case 1 -> { // Vuốt Nặng
                        double r = beast ? 7.5 : 4.0;
                        Vec3 aim = p.getLookAngle().normalize();
                        hitCone(p, lvl, chest, aim, r, 42.5, beast ? 10f : 7f, null);
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.6f);
                        broadcast(p, lvl, powerId, id, 1, chest, chest.add(aim.scale(r)), aim, (float) r, beast ? 8f : (float) r + 1f, 14);
                    }
                    case 2 -> { // Uy Gầm
                        double r = beast ? 22.0 : 12.0;
                        Vec3 aim = p.getLookAngle().normalize();
                        hitCone(p, lvl, chest, aim, r, 42.5, beast ? 18f : 12f, new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.1f, 0.75f);
                        broadcast(p, lvl, powerId, id, 2, chest, chest.add(aim.scale(r)), aim, (float) r * 0.5f, beast ? 14f : (float) r * 0.6f, 18);
                    }
                    case 3 -> { // Áp Đảo
                        double d = beast ? 14.0 : 8.0;
                        TempTerrainManager.crater(p,chest.add(fwd.scale(d)),beast ? 4.0 : 2.5,1,120,TempTerrainManager.CraterStyle.STONE);
                        p.setDeltaMovement(fwd.x * (beast ? 1.35 : 0.95)*ChargeSystem.factor(), 0.42, fwd.z * (beast ? 1.35 : 0.95)*ChargeSystem.factor()); p.hurtMarked = true;
                        DASHES.add(new ActiveDash(p.getUUID(), lvl, (beast ? 25f : 18f) * ChargeSystem.factor() * SolPlayerMagic.abilityPower(p), new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), 10));
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.9f, 0.6f);
                        broadcast(p, lvl, powerId, id, 3, chest, chest.add(fwd.scale(d)), fwd, beast ? 5.5f : 2.5f, beast ? 10f : 6f, 18);
                    }
                    case 4 -> { // Sư Hóa
                        FORM_POWER.put(p.getUUID(), powerId);
                        
                        applyBeastScale(p, 0.24);
                        bonus(p,Attributes.KNOCKBACK_RESISTANCE,1,false);
                        lvl.playSound(null, p.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.1f, 0.6f);
                        broadcast(p, lvl, powerId, id, 4, p.position(), p.position(), fwd, 4f, 6f, 24);
                    }
                }
            }
            case "sol_roc" -> {
                switch (idx) {
                    case 1 -> { // Mắt Săn
                        double r = beast ? 32.0 : 22.0;
                        Vec3 aim = p.getLookAngle().normalize();
                        hitCone(p, lvl, chest, aim, r, 20, beast ? 9f : 6f, new MobEffectInstance(MobEffects.GLOWING, 120, 0));
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.PHANTOM_AMBIENT, SoundSource.PLAYERS, 0.8f, 1.4f);
                        broadcast(p, lvl, powerId, id, 1, chest, chest.add(aim.scale(r)), aim, 2f, beast ? 6f : 3f, 14);
                    }
                    case 2 -> { // Đón Gió
                        p.setDeltaMovement(fwd.x * (beast ? 1.45 : 1.05), beast ? 0.78 : 0.56, fwd.z * (beast ? 1.45 : 1.05)); p.hurtMarked = true;
                        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, beast ? 80 : 40, 0, true, false));
                        DASHES.add(new ActiveDash(p.getUUID(), lvl, (beast ? 16f : 11f) * SolPlayerMagic.abilityPower(p), null, 8));
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.9f, 1.25f);
                        broadcast(p, lvl, powerId, id, 2, p.position(), p.position().add(fwd.scale(beast ? 15 : 8)), fwd, 2f, beast ? 6f : 3f, 18);
                    }
                    case 3 -> { // Bổ Xuống
                        if(beast){
                            Form f=forms.get(p.getUUID());f.startY=p.getY();f.dive=60;f.diveDamage=25f*SolPlayerMagic.abilityPower(p);
                            p.setDeltaMovement(fwd.x*.58,-1.7,fwd.z*.58);p.hurtMarked=true;
                            break;
                        }
                        double d = 15.0;
                        p.setDeltaMovement(fwd.x * 1.35, 0.12, fwd.z * 1.35); p.hurtMarked = true;
                        DASHES.add(new ActiveDash(p.getUUID(), lvl, 18f * ChargeSystem.factor() * SolPlayerMagic.abilityPower(p), null, 10));
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0f, 1.2f);
                        broadcast(p, lvl, powerId, id, 3, chest, chest.add(fwd.scale(d)), fwd, beast ? 3f : 2f, 5f, 16);
                    }
                    case 4 -> { // Ưng Hóa
                        FORM_POWER.put(p.getUUID(), powerId);
                        
                        applyBeastScale(p, 0.14);
                        p.fallDistance=0;
                        lvl.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.1f, 0.9f);
                        broadcast(p, lvl, powerId, id, 4, p.position(), p.position(), fwd, 3.5f, 5.5f, 24);
                    }
                }
            }
            default -> { return false; }
        }
        System.out.printf("[SOL Beast] %s S%d (beast=%s) cast=%d player=%s%n", powerId, idx, beast, id, p.getScoreboardName());
        return true;
    }

    public static void serverTick(MinecraftServer server) {
        if (!DASHES.isEmpty()) {
            Iterator<ActiveDash> dit = DASHES.iterator();
            while (dit.hasNext()) {
                ActiveDash d = dit.next();
                ServerPlayer p = server.getPlayerList().getPlayer(d.casterId);
                if (p == null || !p.isAlive() || p.serverLevel() != d.level) { dit.remove(); continue; }
                for (LivingEntity le : MagicDamage.targets(d.level, p.getBoundingBox().inflate(1.6), e -> validTarget(p, e))) {
                    if (d.hit.add(le.getUUID())) {
                        if (MagicDamage.hit(p, le, d.dmg)) SolMagicNet.hit(p, le);
                        if (d.eff != null) le.addEffect(new MobEffectInstance(d.eff));
                    }
                }
                if (--d.ticksLeft <= 0) dit.remove();
            }
        }
        for(var p:server.getPlayerList().getPlayers()){
            Form f=forms.get(p.getUUID());
            if(f==null)continue;
            String key=FORM_POWER.get(p.getUUID());
            if(!p.isAlive()||!key.equals(SolPlayerMagic.getPowerId(p))||!SolPlayerMagic.drainSustained(p,key.equals("sol_roc")?.375f:key.equals("sol_fenrir")?.30f:.30f)){revert(p);continue;}
            var dir=CutSpaceServer.horizontalForward(p);
            if(key.equals("sol_fenrir"))bonus(p,Attributes.MOVEMENT_SPEED,p.isSprinting()?.65:0,true);
            if(key.equals("sol_nemea")&&p.isSprinting()){
                f.ram.values().removeIf(t->t<=p.tickCount);
                var area=p.getBoundingBox().move(dir.scale(1)).inflate(.55);
                for(var m:p.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,area,m->m.getBbHeight()<2.5&&m.getBbWidth()<1.6&&validTarget(p,m)&&!MagicDamage.boss(m))){
                    if(f.ram.putIfAbsent(m.getId(),(long)p.tickCount+14)!=null)continue;
                    MagicDamage.hit(p,m,8*SolPlayerMagic.abilityPower(p));
                    m.push(dir.x*1.5,.55,dir.z*1.5);m.hurtMarked=true;
                }
            }
            if(!key.equals("sol_roc"))continue;
            p.fallDistance=0;
            if(p.tickCount-f.wingTick>12)f.wing=0;
            if(f.dive>0){
                if(--f.dive==0||p.onGround()){
                    f.dive=0;
                    if(!p.onGround())continue;
                    float dmg=f.diveDamage*(1+(float)Math.clamp((f.startY-p.getY())*.04,0,.65f));
                    for(var m:MagicDamage.targets(p.level(),p.getBoundingBox().inflate(4),m->validTarget(p,m)&&m.distanceToSqr(p)<=16))
                        MagicDamage.hit(p,m,dmg);
                    TempTerrainManager.crater(p,p.position(),3.5,1,120,TempTerrainManager.CraterStyle.STONE);
                    broadcast(p,p.serverLevel(),key,NEXT_ID.getAndIncrement(),3,p.position().add(0,3,0),p.position(),dir,5,9,20);
                    continue;
                }
                p.setDeltaMovement(dir.x*.58,-1.7,dir.z*.58);
            }else if(f.wing==1)p.setDeltaMovement(dir.x*.34,.52,dir.z*.34);
            else if(!p.onGround())p.setDeltaMovement(dir.scale(f.wing==2?1.12:.46).add(0,f.wing==2?-.2:-.09,0));
            else continue;
            p.hurtMarked=true;
        }
    }
}
