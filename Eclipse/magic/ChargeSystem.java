package sol.magic;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.sounds.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class ChargeSystem {
    private static final Map<UUID,Session> sessions=new HashMap<>();
    static float progress=1;
    private static int castingTier=-1;
    static int tier(){return castingTier<0?2:castingTier;}
    static float factor(){return switch(castingTier){case 0->.60f;case 2->1.35f;case 3->1.75f;default->1f;};}
    static double scale(double progress){return .35+2.25*(1-Math.pow(1-Math.clamp(progress,0,1),2.1));}
    private static final class Session {
        final MagicDamage damage=new MagicDamage();
        final ServerPlayer player;
        final ServerLevel level;
        final String power;
        final SolMagicRegistry.SkillSpec skill;
        final boolean channel,drag,travel,giant,bodyHold;
        Vec3 priorThread;
        final int max;
        int ticks;
        Vec3 target;

        Session(ServerPlayer p,SolMagicRegistry.SkillSpec s){
            giant=V3BodyNuclearSwordServer.giant(p);player=p;level=p.serverLevel();power=SolPlayerMagic.getPowerId(p);skill=s;
            bodyHold=power.equals("sol_cu_the") && (s.slot()==2 || s.slot()==3);
            channel=s.castMode().equals("CHANNEL");
            drag=s.castMode().equals("DRAG");
            travel=s.slug().equals("phong_bo");
            max=travel?100:channel?switch(s.slug()){case "hoi_tu"->80;case "man_quang"->NaturalPowersServer.SWORD_INTERVAL*NaturalPowersServer.SWORD_COUNT;case "luoi_to"->50;case "giu_chot"->44;default->60;}:Math.max(12,Math.round(s.chargeTicks()*V3BodyNuclearSwordServer.chargeWeightMul(player)));
            target=s.slug().equals("vet_rach")?cutPoint(p,1,null):drag?p.pick(20,1,false).getLocation():p.position();
        }
        boolean valid(){
            return giant==V3BodyNuclearSwordServer.giant(player)&&player.isAlive()&&!player.isRemoved()&&!player.isSpectator()&&level==player.level()
                &&power.equals(SolPlayerMagic.getPowerId(player))&&SolPlayerMagic.selected(player)==skill.slot()
                &&SolPlayerMagic.mastery(player)>=skill.unlockLevel()&&player.containerMenu==player.inventoryMenu
                &&(!power.equals("sol_kiem_linh")||sol.SolItems.kiemHonGreat(player.getMainHandItem()));
        }
        int tier(){return ticks>=max?3:ticks>=Math.round(max*0.55f)?2:ticks>=Math.round(max*0.22f)?1:0;}
        void sync(){
            Vec3 v=skill.slug().equals("nhay_buoc")?Companions.destination(player,4+4*Math.max(1,tier())):channel||drag?target:player.position();
            if(skill.slug().equals("hoi_tu")||skill.slug().equals("man_quang")&&ticks==0){
                v=NaturalPowersServer.lightTarget(player);
                if(v==null)v=new Vec3(player.getX(),level.getMinBuildHeight()-1,player.getZ());
            }
            if(v==null)v=player.position();
            PacketDistributor.sendToPlayersNear(level,null,player.getX(),player.getY(),player.getZ(),96,
                new SolMagicNet.MagicChargeStatePayload(player.getId(),power,skill.slot(),ticks,max,tier(),v.x,v.y,v.z));
            if(ticks%8==0||ticks==8||ticks==20||ticks==36)
                level.playSound(null,player.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.48f,.7f+.9f*Math.min(1,ticks/(float)max));
        }
        boolean cut(){
            Vec3 end=limit(target,player.pick(20,1,false).getLocation());
            if(target.distanceToSqr(end)<.04||player.getEyePosition().distanceToSqr(target)>400||
                !SolPlayerMagic.trySpendMana(player,skill.manaCost()))return false;
            SolPlayerMagic.startCooldown(player,skill.slot(),skill.cooldownTicks());
            boolean web=skill.slug().equals("dan_cheo");
            for(var e:MagicDamage.targets(level,new AABB(target,end).inflate(1.35),e->NaturalPowersServer.validTarget(player,e)&&player.hasLineOfSight(e))){
                if(MagicDamage.contact(e,target,end,.75)==null)continue;
                if(MagicDamage.hit(player,e,(web?25:24)*SolPlayerMagic.abilityPower(player))){
                    SolMagicNet.hit(player,e);
                    if(web)e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,SolPlayerMagic.duration(player,50),2));
                    else e.push(.28, .18, -.28);
                }
            }
            var axis=end.subtract(target).normalize();
            PacketDistributor.sendToPlayersNear(level,null,target.x,target.y,target.z,96,
                new SolMagicNet.NaturalVfxPayload(player.getId(),player.tickCount,power,(byte)(skill.slot()+1),
                    target.x,target.y,target.z,end.x,end.y,end.z,(float)axis.x,(float)axis.z,.75f,1.2f,44,level.random.nextLong()));
            for(int i=0;i<=40;i++){
                Vec3 v=target.lerp(end,i/40.);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,v.x,v.y,v.z,2,.04,.04,.04,.03);
                if(web){
                    if(i%2==0)level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,v.x,v.y,v.z,1,.03,.03,.03,.01);
                }else{
                    if(i%6==0)level.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK,v.x,v.y,v.z,1,.05,.05,.05,0);
                    if(i%3==0)level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,v.x,v.y,v.z,1,.04,.04,.04,.02);
                }
            }
            PacketDistributor.sendToPlayersNear(level,null,player.getX(),player.getY(),player.getZ(),96,
                new SolMagicNet.Motion(player.getId(),power,skill.slot()+1,0));
            return true;
        }
        void pulse(boolean finish){
            if(travel){
                player.fallDistance=0;
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,45,0,false,false));
                if(finish){player.stopFallFlying();player.setPose(net.minecraft.world.entity.Pose.STANDING);return;}
                player.startFallFlying();
                player.setPose(net.minecraft.world.entity.Pose.FALL_FLYING);
                player.setDeltaMovement(player.getLookAngle().scale(.68));
                player.hurtMarked=true;target=player.position();
                return;
            }
            if(skill.slug().equals("luoi_to")){
                if(finish)return;
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,8,0,false,false));
                if(ticks%4!=1)return;
                Vec3 eye=player.getEyePosition(),aim=player.getLookAngle().normalize();
                Vec3 end=player.pick(26,1,false).getLocation();
                LivingEntity hitTarget=null;
                for(var mob:MagicDamage.targets(level,new AABB(eye,end).inflate(.8),
                        e->NaturalPowersServer.validTarget(player,e)&&player.hasLineOfSight(e))){
                    var hit=MagicDamage.contact(mob,eye,end,.35);
                    if(hit!=null){end=hit;hitTarget=mob;}
                }
                SolCasts.strand(player,priorThread,end);priorThread=end;
                if(hitTarget!=null){
                    float mul=SupernaturalPowersServer.consumeSilkMark(hitTarget,level.getGameTime());
                    if(MagicDamage.hit(player,hitTarget,4.5f*SolPlayerMagic.abilityPower(player)*mul))SolMagicNet.hit(player,hitTarget);
                    hitTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,20,0));
                }
                PacketDistributor.sendToPlayersNear(level,null,player.getX(),player.getY(),player.getZ(),96,
                    new SolMagicNet.NaturalVfxPayload(player.getId(),player.tickCount,power,(byte)3,
                        eye.x,eye.y,eye.z,end.x,end.y,end.z,(float)aim.x,(float)aim.z,0.8f,1.2f,10,level.random.nextLong()));
                return;
            }
            if(skill.slug().equals("giu_chot")){
                if(finish)return;
                var spirit=Companions.spirit(player);
                if(spirit==null){
                    spirit=Companions.spawn(player,SolCloneEntity.Mode.SPIRIT,0,player.position().add(0,1.5,0),Integer.MAX_VALUE);
                    if(spirit==null)return;
                }
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,8,1,false,false));
                Vec3 aim=player.getLookAngle().normalize(),eye=player.getEyePosition();
                if(spirit.stationed)eye=spirit.position().add(0,.8,0);
                Vec3 front=eye.add(aim.scale(3.2));
                if(!spirit.stationed)spirit.flurryTicks=3;
                if(ticks%8==1)spirit.strike();
                boolean finalBlow=ticks==41;
                if(!finalBlow&&(ticks>33||ticks%4!=1||ticks==17))return;
                double cosMin=Math.cos(Math.toRadians(38));
                for(var e:MagicDamage.targets(level,new AABB(eye,eye).inflate(6.5),ev->NaturalPowersServer.validTarget(player,ev))){
                    if(MagicDamage.cone(e,eye,aim,6,cosMin)==null)continue;
                    if(damage.pulseShare(player,e,2,finalBlow?.4f:.075f))SolMagicNet.hit(player,e);
                    if(!MagicDamage.boss(e))e.push(aim.x*(finalBlow?1.4:.1),.06,aim.z*(finalBlow?1.4:.1));e.hurtMarked=true;
                }
                PacketDistributor.sendToPlayersNear(level,null,front.x,front.y,front.z,96,
                    new SolMagicNet.NaturalVfxPayload(player.getId(),player.tickCount,power,(byte)2,
                        eye.x,eye.y-0.2,eye.z,eye.add(aim.scale(5.5)).x,eye.add(aim.scale(5.5)).y,eye.add(aim.scale(5.5)).z,
                        (float)aim.x,(float)aim.z,3.0f,3.5f,8,level.random.nextLong()));
                return;
            }
            if(skill.slug().equals("man_quang")){
                if(finish){
                    if(target.y>=level.getMinBuildHeight())NaturalPowersServer.mirror(player,target);
                    return;
                }
                player.setDeltaMovement(0,ticks<9?.58:0,0);player.hurtMarked=true;player.fallDistance=0;
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,35,0,false,false));
                var point=NaturalPowersServer.lightTarget(player);
                target=point!=null?point:new Vec3(player.getX(),level.getMinBuildHeight()-1,player.getZ());
                if(point!=null&&(ticks-1)%NaturalPowersServer.SWORD_INTERVAL==0)
                    NaturalPowersServer.rainSword(player,point,(ticks-1)/NaturalPowersServer.SWORD_INTERVAL);
                return;
            }
            boolean frost=skill.slug().equals("han_phong");
            Vec3 dir=player.getLookAngle(),eye=player.getEyePosition();
            if(frost) target=player.pick(11*SolPlayerMagic.reach(player),1,false).getLocation();
            else {
                // Interpolating the height between ledges would suspend the field in air.
                var surface=NaturalPowersServer.groundPoint(player,24*SolPlayerMagic.reach(player));
                if(surface==null)return;
                target=surface;
            }
            if(!frost&&ticks<44)return;
            if(!finish&&ticks%10!=(frost?1:4))return;
            double radius=2;
            if(!frost)for(var friend:MagicDamage.targets(level,new AABB(target,target.add(0,15,0)).inflate(2),e->SolPassives.friend(player,e))){
                friend.removeEffect(MobEffects.POISON);friend.removeEffect(MobEffects.WEAKNESS);friend.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            if(finish&&!frost)return;
            AABB box=frost?new AABB(eye,target).inflate(4):new AABB(target,target.add(0,15,0)).inflate(radius);
            for(var e:MagicDamage.targets(level,box,e->NaturalPowersServer.validTarget(player,e)&&player.hasLineOfSight(e))){
                if(frost?MagicDamage.cone(e,eye,dir.normalize(),11*SolPlayerMagic.reach(player),.93)==null:MagicDamage.horizontalSq(e,target)>radius*radius)continue;
                if(frost)SkillMarks.apply(player,e,SkillMarks.ICE,80,0);
                if(frost)e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,32,Math.min(3,ticks/15)));
                if(damage.pulse(player,e,skill.slot()+1,frost?(finish?.22f:.13f):.25f))SolMagicNet.hit(player,e);
            }
        }
    }
    // Both preview and release pick the nearest visible living body or solid face.
    static Vec3 cutPoint(Entity caster,float pt,Vec3 anchor){
        Vec3 eye=caster.getEyePosition(pt), dir=caster.getViewVector(pt);
        var block=caster.pick(18,pt,false);
        Vec3 point=block.getLocation();
        boolean hit=block.getType()!=HitResult.Type.MISS;
        for(var mob:MagicDamage.targets(caster.level(),new AABB(eye,point).inflate(.1),
                e->e!=caster&&e.isAlive()&&!e.isSpectator()&&e.isPickable()&&!e.isAlliedTo(caster)&&!caster.isAlliedTo(e)&&!(caster instanceof ServerPlayer sp&&MagicDamage.isAlly(sp,e)))){
            var contact=MagicDamage.contact(mob,eye,point,0);
            if(contact!=null){
                point=contact;
                hit=true;
            }
        }
        if(!hit && anchor!=null)point=eye.add(dir.scale(Math.min(18,eye.distanceTo(anchor))));
        // Lift the line slightly off a wall to prevent z fighting.
        if(hit)point=point.lerp(eye,Math.min(1,.035/Math.max(.035,eye.distanceTo(point))));
        if(anchor!=null && point.distanceToSqr(anchor)>324){
            // Clamp along the crosshair ray, never sideways towards the first point.
            Vec3 offset=anchor.subtract(eye);
            double projected=offset.dot(dir);
            double disc=324-offset.lengthSqr()+projected*projected;
            if(disc<0||projected+Math.sqrt(disc)<.1)return anchor;
            point=eye.add(dir.scale(Math.min(18,projected+Math.sqrt(disc))));
        }
        return point;
    }
    static Vec3 limit(Vec3 a,Vec3 b){return a.distanceToSqr(b)>400?a.add(b.subtract(a).normalize().scale(20)):b;}
    static void install(){
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e)->{
            if(e.getEntity() instanceof ServerPlayer p && !p.hasEffect(MobEffects.DAMAGE_RESISTANCE)){
                String pid=SolPlayerMagic.getPowerId(p);
                float poise=V3BodyNuclearSwordServer.giant(p)?24f
                    :(V3BodyNuclearSwordServer.enlarged(p)||BeastPowersServer.isTransformed(p,"sol_nemea"))?14f
                    :("sol_dich_chuyen".equals(pid)||"sol_gio".equals(pid)||"sol_anh_sang".equals(pid)||"sol_fenrir".equals(pid))?6f
                    :9f;
                if(e.getNewDamage()>=poise)cancel(p);
            }else if(e.getEntity() instanceof ServerPlayer p && "sol_thach".equals(SolPlayerMagic.getPowerId(p)) && e.getNewDamage()>=14f){
                cancel(p);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->sessions.clear());
    }
    static void start(ServerPlayer p,int slot){start(p,slot,p.isShiftKeyDown());}
    static void start(ServerPlayer p,int slot,boolean shift){
        var ps=SolMagicRegistry.power(SolPlayerMagic.getPowerId(p));
        if(ps==null||slot<0||slot>=ps.skills().size()||slot!=SolPlayerMagic.selected(p)||sessions.containsKey(p.getUUID()))return;
        var s=SolMagicRegistry.variant(ps.skills().get(slot),V3BodyNuclearSwordServer.giant(p));
        if(ps.id().equals("sol_kiem_linh")){
            s=SolMagicRegistry.swordVariant(s,sol.SolItems.kiemHonGreat(p.getMainHandItem()));
            if(slot!=3||!sol.SolItems.kiemHonGreat(p.getMainHandItem())){
                SolPlayerMagic.activateSlot(p,slot,null,shift);return;
            }
        }
        Session a=new Session(p,s);
        if(!a.valid()){
            if(s.unlockLevel()>SolPlayerMagic.mastery(p))SolPlayerMagic.fail(p,"Cần Thông Thạo "+s.unlockLevel());
            return;
        }
        if(s.slug().equals("che_chu")){
            SolPlayerMagic.activateSlot(p,slot,null,shift);return;
        }
        if(s.slug().equals("giu_chot")&&SupernaturalPowersServer.isMerged(p))return;
        if(a.bodyHold && V3BodyNuclearSwordServer.bodyFollowUp(p,slot)){
            SolPlayerMagic.activateSlot(p,slot);return;
        }
        if(ps.id().equals("sol_cat_khong_gian")&&slot==4&&CutSpaceServer.domainActive(p)){
            SolPlayerMagic.activateSlot(p,slot);return;
        }
        if(ps.id().equals("sol_phan_than")&&slot==4&&Companions.giant(p)!=null){
            SolPlayerMagic.activateSlot(p,slot);return;
        }
        if((!a.channel&&!a.drag&&!s.castMode().equals("CHARGE"))||slot==3&&BeastPowersServer.hasActiveForm(p)){SolPlayerMagic.activateSlot(p,slot);return;}
        if(SolPlayerMagic.cooldownLeft(p,slot)>0){SolPlayerMagic.fail(p,"Chiêu đang hồi");return;}
        if(!SolPlayerMagic.isInfiniteMana(p)&&SolPlayerMagic.getMana(p)<(a.channel?s.manaCost()/a.max:s.manaCost())){SolPlayerMagic.fail(p,"Không đủ Mana");return;}
        sessions.put(p.getUUID(),a);a.sync();
    }
    static boolean busy(ServerPlayer p){return sessions.containsKey(p.getUUID());}
    static void cancel(ServerPlayer p){end(p,false);}
    static void release(ServerPlayer p,int slot){
        Session a=sessions.get(p.getUUID());
        if(a!=null&&slot==a.skill.slot())end(p,true);
    }
    private static void end(ServerPlayer p,boolean release){
        Session a=sessions.remove(p.getUUID());
        if(a==null)return;
        if(a.travel){if(a.ticks>0)SolPassives.wind(p);p.stopFallFlying();p.setPose(net.minecraft.world.entity.Pose.STANDING);}
        release&=a.valid()&&(!a.channel||a.ticks>0)&&(!a.bodyHold||a.skill.slot()==2&&!a.giant||a.ticks>=a.max);
        if(release){
            if(a.channel)a.pulse(true);
            else if(a.drag&&a.skill.slug().equals("vet_rach"))release=SolPlayerMagic.activateSlot(p,a.skill.slot(),a.target);
            else if(a.drag&&a.skill.slug().equals("dan_cheo"))release=a.cut();
            else {
                castingTier=a.bodyHold?1:a.tier();progress=Math.min(1,a.ticks/(float)a.max);
                try{release=SolPlayerMagic.activateSlot(p,a.skill.slot());}
                finally{progress=1;castingTier=-1;}
            }
        }
        PacketDistributor.sendToPlayersNear(a.level,null,p.getX(),p.getY(),p.getZ(),96,
            new SolMagicNet.MagicChargeCancelPayload(p.getId(),(byte)(release?0:1)));
    }
    static void tick(MinecraftServer server){
        for(Session a:List.copyOf(sessions.values())){
            var p=a.player;
            if(!a.valid()||!a.channel&&!SolPlayerMagic.isInfiniteMana(p)&&SolPlayerMagic.getMana(p)<a.skill.manaCost()){cancel(p);continue;}
            if(a.channel&&!(a.travel||a.skill.slug().equals("man_quang")?SolPlayerMagic.drainFlight(p):SolPlayerMagic.drainSustained(p,a.skill.manaCost()/a.max))){end(p,true);continue;}
            a.ticks++;
            if(!a.channel&&!a.drag&&a.max>=40){
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,6,2,false,false));
            }
            if(a.channel){
                if(a.ticks==1){
                    SolPlayerMagic.startCooldown(p,a.skill.slot(),a.skill.cooldownTicks());
                    PacketDistributor.sendToPlayersNear(a.level,null,p.getX(),p.getY(),p.getZ(),96,
                        new SolMagicNet.Motion(p.getId(),a.power,a.skill.slot()+1,0));
                }
                a.pulse(false);
            }
            if(a.ticks%2==0||a.ticks==1)a.sync();
            if(a.bodyHold&&a.skill.slot()==2&&!a.giant&&a.ticks>=120){end(p,false);continue;}
            if(a.bodyHold && (a.skill.slot()!=2||a.giant) && a.ticks>=a.max)end(p,true);
            else if(a.skill.slug().equals("vet_rach") && a.ticks>=120)cancel(p);
            else if(!a.bodyHold&&!a.travel&&a.ticks>=(a.drag?120:a.channel?a.max:a.max+16))end(p,true);
        }
    }
}
