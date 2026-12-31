package sol.magic;

import java.util.*;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.ClipContext;
import net.neoforged.neoforge.network.PacketDistributor;

/** Timed attacks. Each cast owns one damage budget and one server-confirmed window. */
final class SolCasts {
    private static final Map<ServerPlayer,List<SolCasts>> live=new HashMap<>();
    private static final Set<String> repeat=Set.of("hoa_cau","mat_xoay","re_neo","ap_trong","anh_tra");
    private static final Set<String> other=Set.of("hoa_quyen","roi_trieu","bong_moi","hat_gai","doi_chan");
    static boolean handles(String k){return repeat.contains(k)||other.contains(k);}
    final ServerPlayer p;
    final ServerLevel level;
    final String power,k;
    final int slot;
    final MagicDamage damage=new MagicDamage();
    final Set<UUID> struck=new HashSet<>();

    Vec3 center,dir;
    boolean planted;
    final int castTick;
    int age,life;
    boolean released;
    private SolCasts(ServerPlayer player,String slug,int index,Vec3 pos,int duration){
        p=player;castTick=p.tickCount;level=p.serverLevel();k=slug;slot=index;center=pos;life=duration;
        power=SolPlayerMagic.getPowerId(p);dir=CutSpaceServer.horizontalForward(p);
    }
    static void clear(ServerPlayer p){
        var casts=live.remove(p);
        if(casts!=null)for(var cast:casts)if(cast.k.equals("hat_gai"))cast.fx(cast.center,cast.center,0,1);
    }
    static void reset(){live.clear();}
    static boolean active(ServerPlayer p){return live.containsKey(p);}
    static int ready(ServerPlayer p){
        int mask=0;
        for(var c:live.getOrDefault(p,List.of()))if(c.ready())mask|=1<<(c.slot-1);
        return mask;
    }
    private boolean ready(){
        if(!repeat.contains(k)||released||age>=life||!p.isAlive()||level!=p.level())return false;
        return switch(k){
            case "anh_tra" -> p.distanceToSqr(center)<=24*24;
            default -> true;
        };
    }
    private void add(){live.computeIfAbsent(p,key->new ArrayList<>()).add(this);}
    static void tick(){
        if(live.isEmpty())return;
        for(var p:List.copyOf(live.keySet())){
            var list=live.get(p);if(list==null)continue;
            for(var c:List.copyOf(list)){
                if(!p.isAlive()||sol.BossRevive.busy(p)||p.isRemoved()||p.isSpectator()||p.level()!=c.level||!c.power.equals(SolPlayerMagic.getPowerId(p))||c.advance())list.remove(c);
            }
            if(list.isEmpty())live.remove(p,list);
        }
    }
    static void strand(ServerPlayer p,Vec3 start,Vec3 end){
        if(start==null||start.distanceToSqr(end)<.04||start.distanceToSqr(end)>26*26)return;
        var c=new SolCasts(p,"strand",3,start,50);c.dir=end.subtract(start);c.add();
    }
    static void sprout(ServerPlayer p,Vec3 at){
        for(var c:live.getOrDefault(p,List.of()))if(c.k.equals("hat_gai")&&c.planted&&!c.released&&c.center.distanceToSqr(at)<=25)c.released=true;
    }
    static void beast(ServerPlayer p,String power){
        var c=new SolCasts(p,power,5,p.position(),power.equals("sol_roc")?50:32);c.add();
        c.fx(c.center,c.center,10,c.life);
    }
    static boolean cast(ServerPlayer p,SolMagicRegistry.SkillSpec s){
        String k=s.slug();
        for(var c:live.getOrDefault(p,List.of()))if(c.k.equals(k)&&!c.released&&repeat.contains(k)){
            if(!c.ready())return false;
            return c.release(false);
        }
        if(SolPlayerMagic.cooldownLeft(p,s.slot())>0)return false;
        Vec3 at=switch(k){
            case "hoa_cau" -> NaturalPowersServer.projectilePoint(p,24).lerp(p.getEyePosition(),.03).add(0,.45,0);
            case "hat_gai" -> p.getEyePosition();
            case "hoa_quyen","roi_trieu","doi_chan","anh_tra" -> p.position();
            default -> NaturalPowersServer.groundPoint(p,18);
        };
        Vec3 dest=k.equals("anh_tra")?Companions.destination(p,9):at;
        if(at==null||dest==null||k.equals("anh_tra")&&dest.distanceToSqr(at)<.25)return false;
        if(!SolPlayerMagic.consumeMana(p,s.manaCost()))return false;
        int duration=switch(k){
            case "doi_chan" -> 16;
            case "hoa_quyen" -> 10;
            case "hat_gai" -> 160;
            case "bong_moi" -> 100;
            case "anh_tra" -> 90;
            default -> 60;
        };
        var c=new SolCasts(p,k,s.slot()+1,at,duration);
        SolPlayerMagic.startCooldown(p,s.slot(),s.cooldownTicks());
        if(k.equals("roi_trieu")){
            boolean vertical=Math.abs(p.getLookAngle().y)>.23;
            var eye=p.getEyePosition();double reach=vertical?14:9;
            for(var e:c.near(at,reach)){
                Vec3 delta=e.getBoundingBox().getCenter().subtract(eye);
                if(delta.dot(c.dir)<0||!p.hasLineOfSight(e))continue;
                if(vertical?Math.abs(delta.dot(c.dir.cross(new Vec3(0,1,0))))<1.4:delta.normalize().dot(c.dir)>.5)c.hit(e,1);
            }
            c.fx(eye,eye.add(c.dir.scale(reach)),vertical?1:4,12);
            return true;
        }
        if(k.equals("anh_tra")){
            c.slash(at,dest,.5f);
            p.teleportTo(dest.x,dest.y,dest.z);p.fallDistance=0;
            SupernaturalPowersServer.triggerBlinkPassive(p);
            SupernaturalPowersServer.armBlinkKillWindow(p,s.slot());
        }
        if(k.equals("hat_gai")){
            c.dir=p.getLookAngle().normalize();
            c.fx(at,at.add(c.dir.scale(1.4)),.2f,48);
        }
        if(k.equals("re_neo")){
            sprout(p,at);
            c.fx(p.getEyePosition(),at,2,12);
            for(var e:c.near(at,2)){
                c.hit(e,1);c.struck.add(e.getUUID());c.slow(e,40,6);
            }
        }
        c.add();
        return true;
    }
    private List<LivingEntity> near(Vec3 at,double r){
        return MagicDamage.targets(level,new AABB(at,at).inflate(r),e->NaturalPowersServer.validTarget(p,e)
            &&MagicDamage.nearest(e,at).distanceToSqr(at)<=r*r);
    }
    private boolean hit(LivingEntity e,float fraction){
        if(!damage.pulseShare(p,e,slot,fraction))return false;
        SolMagicNet.hit(p,e);
        if(power.equals("sol_hoa"))SkillMarks.fire(p,e,slot);
        return true;
    }
    private void push(LivingEntity e,Vec3 v){
        if(!MagicDamage.boss(e)){e.push(v.x,v.y,v.z);e.hurtMarked=true;}
    }
    private void slow(LivingEntity e,int ticks,int amp){
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,ticks,MagicDamage.boss(e)?0:amp));
    }
    private void fx(Vec3 a,Vec3 b,float radius,int duration){
        var axis=b.subtract(a).normalize();
        PacketDistributor.sendToPlayersNear(level,null,a.x,a.y,a.z,72,
            new SolMagicNet.NaturalVfxPayload(p.getId(),k.equals("hat_gai")?castTick:p.tickCount,power,(byte)slot,a.x,a.y,a.z,b.x,b.y,b.z,
                (float)axis.x,(float)axis.z,radius,radius,duration,level.random.nextLong()));
    }
    private void dot(SimpleParticleType type,Vec3 v){
        level.sendParticles(type,v.x,v.y+.15,v.z,1,.04,.04,.04,0);
    }
    private void ring(SimpleParticleType type,double radius){
        for(int i=0;i<16;i++){
            double a=i*Math.PI/8+age*.08;
            dot(type,center.add(Math.cos(a)*radius,0,Math.sin(a)*radius));
        }
    }
    private void slash(Vec3 a,Vec3 b,float amount){
        var start=a.add(0,.9,0);var end=b.add(0,.9,0);
        for(var e:MagicDamage.targets(level,new AABB(start,end).inflate(1.5),e->NaturalPowersServer.validTarget(p,e)))
            if(MagicDamage.contact(e,start,end,1.25)!=null&&p.hasLineOfSight(e))hit(e,amount);
        fx(start,end,1.5f,10);
    }
    private boolean release(boolean expired){
        if(expired&&!k.equals("hoa_cau")&&!k.equals("ap_trong")&&!k.equals("mat_xoay")&&!k.equals("anh_tra"))return true;
        released=true;life=age;
        dir=CutSpaceServer.horizontalForward(p);
        switch(k){
            case "hoa_cau" -> {
                float heatMul=age>=30?1.25f:1.0f+0.25f*(age/30f);
                double rad=age>=30?6.5:5.0;
                boolean refunded=false;
                for(var e:near(center,rad)){
                    if(hit(e,heatMul)){
                        e.igniteForSeconds(4);
                        if(!refunded&&e.isOnFire()){
                            refunded=true;
                            SolPlayerMagic.reduceCooldown(p,3,80);
                        }
                    }
                }
                level.sendParticles(ParticleTypes.EXPLOSION,center.x,center.y,center.z,3,1,1,1,0);
                fx(center,center,(float)rad,10);
            }
            case "re_neo" -> {
                Vec3 aim=NaturalPowersServer.projectilePoint(p,24).subtract(center).multiply(1,0,1);
                if(aim.lengthSqr()>.16)dir=aim.normalize();
                age=0;life=14;
            }
            case "mat_xoay" -> {
                float mul=expired?.70f:.85f;
                for(var e:near(center,9)){hit(e,mul);MagicDamage.pushOrSlow(e,dir.scale(1.6).add(0,.4,0),35);}
                fx(center,center.add(dir.scale(8)),9,12);
            }
            case "ap_trong" -> {
                for(var e:near(center,4)){hit(e,1);MagicDamage.pushOrSlow(e,new Vec3(0,-1,0),30);}
                ring(ParticleTypes.CRIT,4);
            }
            case "anh_tra" -> {
                if(p.distanceToSqr(center)<=28*28)slash(center,p.position(),expired?.50f:.75f);
            }
        }
        return true;
    }
    static void electricTrail(ServerPlayer p,Vec3 start,Vec3 end){
        var c=new SolCasts(p,"thiem_bo",3,start,12);
        c.dir=end.subtract(start);c.arcHit();c.add();
    }
    private void arcHit(){
        Vec3 end=center.add(dir);
        for(var e:MagicDamage.targets(level,new AABB(center,end).inflate(1),e->NaturalPowersServer.validTarget(p,e))){
            if(MagicDamage.contact(e,center,end,.85)!=null&&struck.add(e.getUUID()))hit(e,1);
        }
    }
    private Vec3 floor(Vec3 from,double depth){
        var ray=level.clip(new ClipContext(from,from.add(0,-depth,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,p));
        return ray.getType()==HitResult.Type.MISS||ray.isInside()?null:ray.getLocation();
    }
    private boolean seedTick(){
        if(!planted){
            Vec3 end=center.add(dir.scale(1.4));
            var block=level.clip(new ClipContext(center,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,p));
            end=block.getLocation();
            LivingEntity victim=null;
            for(var e:MagicDamage.targets(level,new AABB(center,end).inflate(.2),e->NaturalPowersServer.validTarget(p,e))){
                var point=MagicDamage.contact(e,center,end,.17);
                if(point!=null){end=point;victim=e;}
            }
            for(int j=0;j<5;j++)dot(ParticleTypes.HAPPY_VILLAGER,center.lerp(end,j/5.));
            center=end;
            if(victim==null&&block.getType()==HitResult.Type.MISS){
                if(age<48){
                    dir=age<9?dir.add(0,-.016,0):new Vec3(0,-1.4,0);
                    return false;
                }
            }
            if(victim!=null)hit(victim,.6f);
            Vec3 land=floor(center.subtract(dir.normalize().scale(.05)),64);
            if(land==null&&level.dimension()!=net.minecraft.world.level.Level.NETHER){
                int gy=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (int)Math.floor(center.x),(int)Math.floor(center.z));
                if(gy>level.getMinBuildHeight()&&Math.abs(gy-center.y)<=16)land=new Vec3(center.x,gy,center.z);
            }
            if(land==null){fx(center,center,0,1);return true;}
            center=land;planted=true;age=0;life=160;
            fx(center,center,1,life);
        }
        if(age%10==0)dot(ParticleTypes.HAPPY_VILLAGER,center);
        if(!released&&age<life)return false;
        for(var e:near(center,3)){hit(e,1);slow(e,24,1);}
        for(var a:level.players())if(a.distanceToSqr(center)<16&&SolPassives.friend(p,a))Training.heal(p,a,2);
        fx(center.add(0,1,0),center,3,12);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,center.x,center.y+.55,center.z,34,1,.5,1,.12);
        return true;
    }
    private boolean advance(){
        if(++age>life)return true;
        if(repeat.contains(k)&&!released){
            if(age==life){release(true);return true;}
            if(age%4==1)switch(k){
                case "hoa_cau" -> {ring(ParticleTypes.FLAME,.75);level.sendParticles(ParticleTypes.FLAME,center.x,center.y,center.z,14,.38,.38,.38,0);}
                case "mat_xoay" -> {ring(ParticleTypes.CLOUD,9);for(var e:near(center,9))MagicDamage.pushOrSlow(e,center.subtract(e.position()).normalize().scale(.32),20);}
                case "ap_trong" -> {ring(ParticleTypes.PORTAL,4);for(var e:near(center,4))slow(e,12,2);}
                case "anh_tra" -> level.sendParticles(ParticleTypes.PORTAL,center.x,center.y+1,center.z,20,.2,.55,.2,.01);
                case "re_neo" -> ring(ParticleTypes.HAPPY_VILLAGER,.7);
            }
            if(k.equals("mat_xoay")&&(age==15||age==30||age==45)){
                for(var e:near(center,9)){hit(e,.10f);slow(e,20,0);}
            }
            return false;
        }
        switch(k){
            case "strand" -> {
                if(age%5==1){
                    var end=center.add(dir);
                    for(int i=0;i<=12;i++)dot(ParticleTypes.WHITE_ASH,center.lerp(end,i/12.));
                    for(var e:MagicDamage.targets(level,new AABB(center,end).inflate(1),e->NaturalPowersServer.validTarget(p,e)))
                        if(MagicDamage.contact(e,center,end,.55)!=null)slow(e,24,1);
                }
            }
            case "bong_moi" -> {
                if(age%4==1)ring(ParticleTypes.SMOKE,5);
                var victims=near(center,5);
                if(!victims.isEmpty()){
                    for(var e:victims){hit(e,1);slow(e,36,7);push(e,center.subtract(e.position()).normalize().scale(.6).add(0,-.6,0));}
                    fx(center,center,5,20);return true;
                }
            }
            case "hat_gai" -> {return seedTick();}
            case "thiem_bo" -> {
                arcHit();
                for(int i=0;i<10;i++)dot(ParticleTypes.ELECTRIC_SPARK,center.lerp(center.add(dir),i/10.));
            }
            case "sol_fenrir" -> {
                if(age<=12&&age%3==0)ring(ParticleTypes.SOUL_FIRE_FLAME,7);
                if(age==12)dir=CutSpaceServer.horizontalForward(p);
                if(age>=12&&age<22){
                    if(!level.noCollision(p,p.getBoundingBox().move(dir.scale(1.35))))return true;
                    p.setDeltaMovement(dir.scale(1.35).add(0,age==12?.36:0,0));p.hurtMarked=true;
                    for(var e:near(p.position(),2.75))if(struck.add(e.getUUID())&&hit(e,1))SolPassives.bleed(p,e);
                }
            }
            case "sol_nemea" -> {
                if(age>=8&&age%4==0){
                    double radius=(age-4)*.43;
                    ring(ParticleTypes.CRIT,radius);
                    if(age==12||age==20||age==32)for(var e:near(center,radius)){hit(e,age==32?.4f:.3f);push(e,new Vec3(0,.28,0));}
                }
            }
            case "sol_roc" -> {
                if(age%5==0){
                    ring(ParticleTypes.CLOUD,10);
                    for(var e:near(center,10)){
                        if(age<50)push(e,center.subtract(e.position()).normalize().scale(.55).add(0,.15,0));
                        if(age==15||age==30)hit(e,.2f);
                    }
                    if(age==50){
                        for(var e:near(center,10)){hit(e,.6f);slow(e,40,1);}
                        NaturalPowersServer.spawnVisualLightning(level,center.x,center.y,center.z);
                    }
                }
            }
            default -> {
                var at=center.add(dir.scale(age));
                if(k.equals("re_neo")||k.equals("doi_chan")){
                    var next=floor(center.add(dir).add(0,k.equals("doi_chan")?1.8:1.25,0),k.equals("doi_chan")?4.0:3.5);
                    if(next==null)return true;
                    at=next;
                    if(k.equals("re_neo")&&age%2==1)fx(center,next,1.65f,9);
                    center=next;
                }else if(level.getBlockState(net.minecraft.core.BlockPos.containing(at.add(0,.6,0))).isCollisionShapeFullBlock(level,net.minecraft.core.BlockPos.containing(at.add(0,.6,0))))return true;
                boolean root=k.equals("re_neo"),fire=k.equals("hoa_quyen");
                double radius=k.equals("doi_chan")?2.2:1.65;
                level.sendParticles(root?ParticleTypes.HAPPY_VILLAGER:fire?ParticleTypes.FLAME:ParticleTypes.CRIT,
                    at.x,at.y+.4,at.z,16,.5,.35,.5,.08);
                if(age==1&&!root)fx(center,center.add(dir.scale(life)),2,life);
                if(root)sprout(p,at);
                for(var e:near(at,radius)){
                    if(struck.add(e.getUUID()))hit(e,1);
                    if(root)slow(e,40,6);
                    else if(fire)e.igniteForSeconds(3);
                    else if(k.equals("doi_chan")){
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50,1));
                        e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,40,0));
                        if(age%3==1){
                            var side=dir.cross(new Vec3(0,1,0));
                            MagicDamage.pushOrSlow(e,side.scale(e.position().subtract(at).dot(side)<0?-.85:.85).add(0,.36,0),40);
                        }
                    }else if(age%3==1){
                        var side=dir.cross(new Vec3(0,1,0));push(e,side.scale(e.position().subtract(at).dot(side)<0?-.85:.85).add(0,.36,0));
                    }
                }
            }
        }
        return age>=life;
    }
}
