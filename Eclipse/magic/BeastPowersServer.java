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
    public static ResourceLocation formId(String power) {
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
        boolean mayFly,wasFlying;
        double startY;
        float diveDamage;
        UUID riderId;
        final Map<Integer,Long> ram=new HashMap<>();
    }
    private static final Map<UUID,Form> forms=new HashMap<>();
    private static final List<ActiveDash> DASHES = new ArrayList<>();
    private static final class ActiveDash {
        final UUID casterId;
        final ServerLevel level;
        final float dmg;
        boolean dive;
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
    private static void syncPassengers(ServerPlayer beast, ServerPlayer extraRider) {
        var pkt = new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(beast);
        if (beast.connection != null) beast.connection.send(pkt);
        if (extraRider != null && extraRider != beast && extraRider.connection != null) extraRider.connection.send(pkt);
    }
    public static void ejectPassengersSafe(ServerPlayer beast, boolean grantSlowFall) {
        if (beast == null) return;
        List<ServerPlayer> riders = new ArrayList<>();
        for (Entity e : List.copyOf(beast.getPassengers())) {
            if (e instanceof ServerPlayer rp) riders.add(rp);
        }
        Form f = forms.get(beast.getUUID());
        if (f != null) f.riderId = null;
        if (riders.isEmpty()) return;
        beast.ejectPassengers();
        var pkt = new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(beast);
        if (beast.connection != null) beast.connection.send(pkt);
        for (ServerPlayer rp : riders) {
            if (rp.connection != null) rp.connection.send(pkt);
            if (grantSlowFall && rp.isAlive()) {
                rp.fallDistance = 0f;
                rp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, sol.BeastRideRules.ROC_SAFE_FALL_TICKS, 0, true, false));
            }
        }
    }
    private static boolean tryMount(ServerPlayer rider, ServerPlayer beast) {
        if (rider == beast || !rider.isAlive() || !beast.isAlive() || rider.isSpectator() || beast.isSpectator()) return false;
        if (!hasActiveForm(beast)) return false;
        if (!sol.SolParty.sameParty(rider, beast)) return false;
        boolean handOrSneak = rider.getMainHandItem().isEmpty() || rider.isShiftKeyDown();
        if (!handOrSneak) return false;
        boolean eitherBusy = sol.BossRevive.busy(rider) || sol.BossRevive.busy(beast);
        boolean eitherTraining = sol.Sol.inTraining(rider) || sol.Sol.inTraining(beast);
        if (eitherBusy || eitherTraining || rider.isPassenger()) return false;
        if (!beast.getPassengers().isEmpty()) {
            rider.displayClientMessage(Component.literal("§eĐồng đội đã có người cưỡi rồi."), true);
            return true;
        }
        if (hasActiveForm(rider) || V3BodyNuclearSwordServer.enlarged(rider)) {
            rider.displayClientMessage(Component.literal("§eCần ở dạng thường mới cưỡi được đồng đội."), true);
            return true;
        }
        if (!sol.BeastRideRules.canMount(true, true, false, false, false, false, false, false, true)) return false;
        if (!rider.startRiding(beast, true)) return false;
        Form f = forms.get(beast.getUUID());
        if (f != null) f.riderId = rider.getUUID();
        syncPassengers(beast, rider);
        beast.serverLevel().playSound(null, beast.getX(), beast.getY() + 1.0, beast.getZ(),
            SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.7f, 1.1f);
        rider.displayClientMessage(Component.literal("§aĐã cưỡi lên " + beast.getScoreboardName() + " §7(Giữ Shift để xuống)"), true);
        beast.displayClientMessage(Component.literal("§e" + rider.getScoreboardName() + " đang cưỡi trên lưng bạn"), true);
        return true;
    }
    private static void bonus(ServerPlayer p,net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr,double value,boolean percent){
        var a=p.getAttribute(attr);
        if(a==null)return;
        var id=ResourceLocation.parse("solrpg:beast_bonus");
        if(value==0)a.removeModifier(id);
        else if(a.getModifier(id)==null)a.addTransientModifier(new AttributeModifier(id,value,percent?AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL:AttributeModifier.Operation.ADD_VALUE));
    }
    public static void reset() {
        forms.clear();
        DASHES.clear();
        FORM_POWER.clear();
        hunt.clear();
    }
    private static final Map<UUID, String> FORM_POWER = new HashMap<>();

    record Quarry(UUID target,long expiry){}
    private static final Map<UUID,Quarry> hunt=new HashMap<>();
    public static void install() {
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->{SolCasts.reset();SolPassives.reset();});
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer victim)) return;
            Entity atk = ev.getSource().getEntity();
            if (atk == null && ev.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile proj) {
                atk = proj.getOwner();
            }
            if (atk instanceof ServerPlayer sp && (sp.getVehicle() == victim || victim.getVehicle() == sp)) {
                ev.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract ev) -> {
            if (ev.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
            if (!(ev.getEntity() instanceof ServerPlayer rider) || !(ev.getTarget() instanceof ServerPlayer beast)) return;
            if (tryMount(rider, beast)) {
                ev.setCanceled(true);
                ev.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre e)->{
            if(e.getEntity() instanceof ServerPlayer victim&&SkillMarks.armored(victim)){
                float reduction=isTransformed(victim,"sol_nemea")?.55f:.25f;
                Training.defend(victim,e.getSource().getEntity(),e.getNewDamage()*reduction);
                e.setNewDamage(e.getNewDamage()*(1-reduction));
            }else if(e.getEntity() instanceof ServerPlayer victim&&isTransformed(victim,"sol_nemea")){
                Training.defend(victim,e.getSource().getEntity(),e.getNewDamage()*.15f);
                e.setNewDamage(e.getNewDamage()*.85f);
            }
            if(!e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                ||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)||!hasActiveForm(p)||e.getEntity()==p||MagicDamage.isAlly(p,e.getEntity()))return;
            var f=forms.get(p.getUUID());
            var power=FORM_POWER.get(p.getUUID());
            var prey=hunt.get(p.getUUID());
            boolean marked=prey!=null&&prey.target.equals(e.getEntity().getUUID())&&prey.expiry>p.level().getGameTime();
            e.setNewDamage(e.getNewDamage()*("sol_fenrir".equals(power)?(marked?1.32f:1.2f):1.1f));
            if(f.hits>0&&f.lastHit==p.tickCount)return;
            if(power.equals("sol_nemea")&&p.tickCount-f.lastHit>45)f.hits=0;
            f.lastHit=p.tickCount;
            int clip=power.equals("sol_fenrir")?8+(f.hits++%3):8+(f.hits++%2);
            int fx=1;
            Vec3 from=p.getEyePosition(),to=e.getEntity().getBoundingBox().getCenter(),dir=CutSpaceServer.horizontalForward(p);
            if(power.equals("sol_fenrir")){
                fx=2;
                e.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,0));
            }else if(power.equals("sol_nemea")&&f.hits%3==0){
                clip=7;fx=2;
                MagicDamage.passive(()->hitCone(p,p.serverLevel(),from,dir,6,65,8,null,1));
                p.level().playSound(null,p.blockPosition(),SoundEvents.RAVAGER_ROAR,SoundSource.PLAYERS,1,.8f);
            }
            PacketDistributor.sendToPlayersNear(p.serverLevel(),null,from.x,from.y,from.z,96,new SolMagicNet.Motion(p.getId(),power,clip,0));
            if(!power.equals("sol_roc"))broadcast(p,p.serverLevel(),power,NEXT_ID.getAndIncrement(),fx,from,to,dir,2,3,10);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingFallEvent e)->{
            if(e.getEntity() instanceof ServerPlayer p&&(isTransformed(p,"sol_roc")
                ||(p.getVehicle() instanceof ServerPlayer beast&&isTransformed(beast,"sol_roc"))))
                e.setDamageMultiplier(0);
        });
        NeoForge.EVENT_BUS.addListener((LivingKnockBackEvent ev)->{
            if(ev.getEntity() instanceof ServerPlayer p&&isTransformed(p,"sol_nemea")&&SkillMarks.armored(p))ev.setCanceled(true);
            else if(ev.getEntity() instanceof ServerPlayer p&&"sol_roc".equals(SolPlayerMagic.getPowerId(p)))ev.setStrength(ev.getStrength()*.85f);
        });
    }

    public static boolean isTransformed(ServerPlayer p,String powerId){return powerId.equals(FORM_POWER.get(p.getUUID()));}
    public static boolean hasActiveForm(ServerPlayer p){return forms.containsKey(p.getUUID());}

    public static void revert(ServerPlayer p) {
        UUID id = p.getUUID();
        boolean rocAir = "sol_roc".equals(FORM_POWER.get(id)) && !p.onGround();
        ejectPassengersSafe(p, rocAir);
        hunt.remove(id);
        DASHES.removeIf(d->d.casterId.equals(id));
        var previous=forms.remove(id);
        if(previous!=null){
            SolCasts.clear(p);

            if("sol_roc".equals(FORM_POWER.get(id))){
                p.getAbilities().mayfly=previous.mayFly||p.isCreative()||p.isSpectator();
                p.getAbilities().flying=previous.wasFlying&&p.getAbilities().mayfly;p.onUpdateAbilities();
                if(p.isAlive()&&!p.onGround())p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,sol.BeastRideRules.ROC_SAFE_FALL_TICKS,0,true,false));
            }
            float hp=p.getHealth()/p.getMaxHealth();
            bonus(p,Attributes.MAX_HEALTH,0,true);bonus(p,Attributes.ATTACK_SPEED,0,true);
            if(p.isAlive())p.setHealth(p.getMaxHealth()*hp);
            if(SolPlayerMagic.selected(p)==4)SolPlayerMagic.setActiveSlot(p,0);
            for(var attr:List.of(Attributes.MOVEMENT_SPEED,Attributes.JUMP_STRENGTH,Attributes.STEP_HEIGHT,Attributes.KNOCKBACK_RESISTANCE))bonus(p,attr,0,false);
            int clip=0;
            if("sol_fenrir".equals(FORM_POWER.get(id)))clip=360;
            else if("sol_nemea".equals(FORM_POWER.get(id)))clip=400;
            else clip=480;
            SolPlayerMagic.startCooldown(p,3,clip);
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

    private static void hitCone(ServerPlayer p, ServerLevel lvl, Vec3 o, Vec3 fwd, double range, double halfAngleDeg, float dmg, MobEffectInstance eff, int slot) {
        double cosMin = Math.cos(Math.toRadians(halfAngleDeg));
        Vec3 dir = fwd.lengthSqr() > 1e-6 ? fwd.normalize() : new Vec3(0, 0, 1);
        AABB box = new AABB(o.x - range, o.y - range, o.z - range, o.x + range, o.y + range, o.z + range);
        for (LivingEntity le : MagicDamage.targets(lvl, box, e -> validTarget(p, e))) {
            Vec3 to=MagicDamage.cone(le,o,dir,range,cosMin);
            if(to==null||!p.hasLineOfSight(le))continue;
            float scale=ChargeSystem.factor()*SolPlayerMagic.abilityPower(p);
            if("sol_fenrir".equals(SolPlayerMagic.getPowerId(p))){
                if(eff!=null&&eff.getEffect()==MobEffects.GLOWING){
                    hunt.put(p.getUUID(),new Quarry(le.getUUID(),lvl.getGameTime()+150));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,120,0));
                }
                var marked=hunt.get(p.getUUID());
                if(halfAngleDeg==45&&isTransformed(p,"sol_fenrir")&&marked!=null&&marked.expiry>lvl.getGameTime()&&marked.target.equals(le.getUUID()))scale*=1.35f;
            }
            if (MagicDamage.hit(p,le,dmg*scale,slot)){
                SolMagicNet.hit(p,le);
                if(halfAngleDeg==45&&isTransformed(p,"sol_fenrir"))SolPassives.bleed(p,le);
                if("sol_nemea".equals(SolPlayerMagic.getPowerId(p))&&isTransformed(p,"sol_nemea")&&!MagicDamage.boss(le))le.push(dir.x*.7,.2,dir.z*.7);
                var quarry=hunt.get(p.getUUID());
                if(halfAngleDeg==45&&quarry!=null&&quarry.expiry>lvl.getGameTime()&&quarry.target.equals(le.getUUID())&&Training.eligible(le)){
                    Training.hit(p,le,2);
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
            p.displayClientMessage(Component.translatable("solrpg.magic.beast.human"), true);
            System.out.printf("[SOL Beast] %s REVERT player=%s%n", powerId, p.getScoreboardName());
            return true;
        }

        if(idx==5&&!isTransformed(p,powerId)){SolPlayerMagic.fail(p,"Cần hóa thú để dùng S5.");return false;}
        if (SolPlayerMagic.cooldownLeft(p, slot) > 0) return false;
        if (idx == 4) {
            if (!SolPlayerMagic.isInfiniteMana(p) && SolPlayerMagic.getMana(p) < 10f) {
                SolPlayerMagic.fail(p, "Cần tối thiểu 10 Ma lực để kích hoạt.");
                return false;
            }
            float factor = switch (powerId) { case "sol_nemea" -> 1.24f; case "sol_roc" -> 1.14f; default -> 1.16f; };
            if (!lvl.noCollision(p, p.getDimensions(p.getPose()).scale(factor).makeBoundingBox(p.position()))) {
                p.displayClientMessage(Component.translatable("solrpg.magic.beast.no_space"), true);
                return false;
            }
        }
        if (!SolPlayerMagic.consumeMana(p, spec.manaCost())) return false;
        if (idx == 4) {
            if (p.isPassenger()) p.stopRiding();
            forms.put(p.getUUID(), new Form());
        } else SolPlayerMagic.startCooldown(p, slot, spec.cooldownTicks());

        boolean beast = isTransformed(p, powerId);
        int id = NEXT_ID.getAndIncrement();
        long now = lvl.getGameTime();

        if(idx==5){SolCasts.beast(p,powerId);return true;}
        if(idx==4){
            boolean wolf=powerId.equals("sol_fenrir"),lion=powerId.equals("sol_nemea");
            float ratio=p.getHealth()/p.getMaxHealth();
            bonus(p,Attributes.MAX_HEALTH,wolf?.1:lion?.25:.05,true);
            p.setHealth(ratio*p.getMaxHealth());
            bonus(p,Attributes.MOVEMENT_SPEED,wolf?.25:lion?0:.1,true);
            if(wolf)bonus(p,Attributes.ATTACK_SPEED,.15,true);
            if(lion)bonus(p,Attributes.KNOCKBACK_RESISTANCE,.4,false);
            if(powerId.equals("sol_roc")){
                var form=forms.get(p.getUUID());
                form.mayFly=p.getAbilities().mayfly;form.wasFlying=p.getAbilities().flying;

            }
        }
        switch (powerId) {
            case "sol_fenrir" -> {
                switch (idx) {
                    case 1 -> { // Truy Dấu (+25% duration from passive Mũi Săn)
                        double r = beast ? 24.0 : 18.0;
                        Vec3 aim = p.getLookAngle().normalize();
                        hitCone(p, lvl, chest, aim, r, 24, beast ? 9f : 6f, new MobEffectInstance(MobEffects.GLOWING, 150, 0), 1);
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.WOLF_HOWL, SoundSource.PLAYERS, 0.7f, 1.3f);
                        broadcast(p, lvl, powerId, id, 1, chest, chest.add(aim.scale(r)), aim, 2f, beast ? 5.5f : 3f, 14);
                    }
                    case 2 -> {
                        double reach=beast?6.5:4;
                        hitCone(p,lvl,chest,p.getLookAngle(),reach,45,beast?18:13,null,2);
                        broadcast(p,lvl,powerId,id,2,chest,chest.add(fwd.scale(reach)),fwd,3,4,14);
                    }
                    case 3 -> {
                        p.setDeltaMovement(fwd.scale(beast?1.7:1.1).add(0,beast?.45:.22,0));p.hurtMarked=true;
                        DASHES.add(new ActiveDash(p.getUUID(),lvl,(beast?25:18)*SolPlayerMagic.abilityPower(p),
                            beast?new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,26,7):null,beast?13:9));
                        broadcast(p,lvl,powerId,id,3,chest,chest.add(fwd.scale(beast?16:9)),fwd,3,5,14);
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
                        hitCone(p, lvl, chest, aim, r, 42.5, beast ? 10f : 7f, null, 1);
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.6f);
                        broadcast(p, lvl, powerId, id, 1, chest, chest.add(aim.scale(r)), aim, (float) r, beast ? 8f : (float) r + 1f, 14);
                    }
                    case 2 -> {
                        SkillMarks.apply(p,p,SkillMarks.ARMOR,80,0);
                        float roarR=beast?7f:5f;
                        float roarDmg=(beast?10f:8f)*SolPlayerMagic.abilityPower(p,1);
                        for(var e:MagicDamage.targets(lvl,p.getBoundingBox().inflate(roarR),e->validTarget(p,e)&&p.distanceToSqr(e)<=roarR*roarR&&p.hasLineOfSight(e))){
                            MagicDamage.hit(p,e,roarDmg,2);
                        }
                        lvl.playSound(null,chest.x,chest.y,chest.z,SoundEvents.ARMOR_EQUIP_GOLD.value(),SoundSource.PLAYERS,1f,.8f);
                    }
                    case 3 -> {
                        float radius=beast?12:8;
                        for(var e:MagicDamage.targets(lvl,p.getBoundingBox().inflate(radius),e->validTarget(p,e)&&p.distanceToSqr(e)<=radius*radius&&p.hasLineOfSight(e))){
                            MagicDamage.hit(p,e,(beast?20f:12f)*SolPlayerMagic.abilityPower(p,2),3);
                            if(beast)MagicDamage.applyRoot(e,26);
                            else e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,45,1));
                        }
                        broadcast(p,lvl,powerId,id,2,chest,chest,fwd,radius,radius,20);
                    }
                    case 4 -> { // Sư Hóa
                        FORM_POWER.put(p.getUUID(), powerId);
                        
                        applyBeastScale(p, 0.24);

                        lvl.playSound(null, p.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.1f, 0.6f);
                        broadcast(p, lvl, powerId, id, 4, p.position(), p.position(), fwd, 4f, 6f, 24);
                    }
                }
            }
            case "sol_roc" -> {
                switch (idx) {
                    case 1 -> {
                        int side=beast?2:1;
                        var seen=new HashSet<UUID>();
                        for(int i=-side;i<=side;i++){
                            var aim=p.getLookAngle().yRot(i*.18f);
                            var end=chest.add(aim.scale((beast?32:22)*(i==0?1:.8)));
                            end=lvl.clip(new net.minecraft.world.level.ClipContext(chest,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getLocation();
                            for(var e:MagicDamage.targets(lvl,new AABB(chest,end).inflate(.55),e->validTarget(p,e))){
                                if(MagicDamage.contact(e,chest,end,.45)!=null&&seen.add(e.getUUID()))
                                    MagicDamage.hit(p,e,(beast?9:6)*SolPlayerMagic.abilityPower(p),1);
                            }
                            broadcast(p,lvl,powerId,id+i+side,1,chest,end,aim,.5f,1,i==0?9:13);
                        }
                    }
                    case 2 -> { // Đón Gió
                        p.setDeltaMovement(beast?p.getLookAngle().scale(1.7):fwd.scale(.9).add(0,.82,0)); p.hurtMarked = true;
                        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, beast ? 80 : 40, 0, true, false));
                        DASHES.add(new ActiveDash(p.getUUID(), lvl, (beast ? 16f : 11f) * SolPlayerMagic.abilityPower(p), null, 8));
                        lvl.playSound(null, chest.x, chest.y, chest.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.9f, 1.25f);
                        broadcast(p, lvl, powerId, id, 2, p.position(), p.position().add(fwd.scale(beast ? 15 : 8)), fwd, 2f, beast ? 6f : 3f, 18);
                    }
                    case 3 -> { // Bổ Xuống
                        if(beast){
                            Form f=forms.get(p.getUUID());f.startY=p.getY();f.dive=60;p.getAbilities().flying=false;p.onUpdateAbilities();f.diveDamage=25f*SolPlayerMagic.abilityPower(p);
                            p.setDeltaMovement(fwd.x*.9,-1.7,fwd.z*.9);p.hurtMarked=true;
                            break;
                        }
                        var aim=p.getLookAngle();
                        p.setDeltaMovement(aim.x*1.2,-.95,aim.z*1.2);p.hurtMarked=true;
                        var dive=new ActiveDash(p.getUUID(),lvl,18f*SolPlayerMagic.abilityPower(p),null,35);dive.dive=true;DASHES.add(dive);
                        broadcast(p,lvl,powerId,id,3,chest,chest.add(aim.scale(9)),fwd,3,5,16);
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
            for (ActiveDash d : List.copyOf(DASHES)) {
                ServerPlayer p = server.getPlayerList().getPlayer(d.casterId);
                if (p == null || !p.isAlive() || p.serverLevel() != d.level) { DASHES.remove(d); continue; }
                if(d.dive){
                    if(p.onGround()||p.isInWater()){
                        for(var e:MagicDamage.targets(d.level,p.getBoundingBox().inflate(3),e->validTarget(p,e)&&p.distanceToSqr(e)<9)){
                            MagicDamage.hit(p,e,d.dmg,3);
                            if(!MagicDamage.boss(e))e.push(0,.32,0);
                        }
                        broadcast(p,d.level,"sol_roc",NEXT_ID.getAndIncrement(),3,p.position().add(0,2,0),p.position(),CutSpaceServer.horizontalForward(p),3,5,14);
                        DASHES.remove(d);
                    }else if(--d.ticksLeft<=0)DASHES.remove(d);
                    continue;
                }
                for (LivingEntity le : MagicDamage.targets(d.level, p.getBoundingBox().inflate(1.6), e -> validTarget(p, e))) {
                    if (d.hit.add(le.getUUID())) {
                        if (MagicDamage.hit(p, le, d.dmg, 3)) SolMagicNet.hit(p, le);
                        if(d.eff!=null&&!MagicDamage.boss(le))le.addEffect(new MobEffectInstance(d.eff));
                        if(isTransformed(p,"sol_roc")&&!MagicDamage.boss(le))le.push(p.getLookAngle().x,.22,p.getLookAngle().z);
                    }
                }
                if (--d.ticksLeft <= 0) DASHES.remove(d);
            }
        }
        for(var p:server.getPlayerList().getPlayers()){
            Form f=forms.get(p.getUUID());
            if(f==null)continue;
            String key=FORM_POWER.get(p.getUUID());
            if(!p.isAlive()||!key.equals(SolPlayerMagic.getPowerId(p))){revert(p);continue;}
            ServerPlayer rider=(p.getFirstPassenger() instanceof ServerPlayer rp)?rp:null;
            boolean airborne=key.equals("sol_roc")&&!p.onGround();
            if(rider!=null){
                boolean invalid=!rider.isAlive()||rider.serverLevel()!=p.serverLevel()
                    ||sol.BossRevive.busy(rider)||sol.BossRevive.busy(p)
                    ||hasActiveForm(rider)||V3BodyNuclearSwordServer.enlarged(rider)
                    ||!sol.SolParty.sameParty(rider,p);
                if(invalid){
                    ejectPassengersSafe(p,airborne);
                    rider=null;
                }else{
                    f.riderId=rider.getUUID();
                    if(key.equals("sol_roc"))rider.fallDistance=0f;
                }
            }else if(f.riderId!=null){
                ServerPlayer oldRider=server.getPlayerList().getPlayer(f.riderId);
                f.riderId=null;
                syncPassengers(p,oldRider);
                if(oldRider!=null&&oldRider.isAlive()){
                    if(airborne){
                        oldRider.fallDistance=0f;
                        oldRider.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,sol.BeastRideRules.ROC_SAFE_FALL_TICKS,0,true,false));
                    }
                    p.displayClientMessage(Component.literal("§7"+oldRider.getScoreboardName()+" đã xuống lưng."),true);
                }
            }
            float drain=sol.BeastRideRules.manaPerTick(key,airborne,rider!=null);
            if(!SolPlayerMagic.drainSustained(p,drain)){revert(p);continue;}
            var dir=CutSpaceServer.horizontalForward(p);

            if(key.equals("sol_nemea")&&p.isSprinting()){
                f.ram.values().removeIf(t->t<=p.tickCount);
                var area=p.getBoundingBox().move(dir.scale(1)).inflate(.55);
                for(var m:p.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,area,m->m.getBbHeight()<2.5&&m.getBbWidth()<1.6&&validTarget(p,m)&&!MagicDamage.boss(m))){
                    if(f.ram.putIfAbsent(m.getId(),(long)p.tickCount+14)!=null)continue;
                    MagicDamage.hit(p,m,8*SolPlayerMagic.abilityPower(p),2);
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
                        MagicDamage.hit(p,m,dmg,3);
                    TempTerrainManager.crater(p,p.position(),3.5,1,120,TempTerrainManager.CraterStyle.STONE);
                    broadcast(p,p.serverLevel(),key,NEXT_ID.getAndIncrement(),3,p.position().add(0,3,0),p.position(),dir,5,9,20);
                    continue;
                }
                p.setDeltaMovement(dir.x*.9,-1.7,dir.z*.9);
            }else if(f.wing==1)p.setDeltaMovement(dir.x*.34,.52,dir.z*.34);
            else if(!p.onGround())p.setDeltaMovement(dir.scale(f.wing==2?1.12:.46).add(0,f.wing==2?-.2:-.09,0));
            else continue;
            p.hurtMarked=true;
        }
    }
}
