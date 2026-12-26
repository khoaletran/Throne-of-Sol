package sol.magic;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

final class SkillMarks {
    static final int ICE=1,LINK=2,ARMOR=3,FIRE=4,STATIC=5,DEBT=6;
    private record Key(ServerPlayer owner,LivingEntity target,int kind){}
    private static final Map<Key,SkillMarks> active=new HashMap<>();
    private final Key key;
    private final String power;
    private final float damage;
    private int ticks,count,lastAttack=-1;
    private SkillMarks(Key key,int ticks,float damage){
        this.key=key;this.ticks=ticks;this.damage=damage;
        power=SolPlayerMagic.getPowerId(key.owner);
        count=key.kind==DEBT?0:1;
    }
    private void send(int duration){
        var e=key.target;
        PacketDistributor.sendToPlayersNear(key.owner.serverLevel(),null,e.getX(),e.getY(),e.getZ(),64,
            new SolMagicNet.MarkFx(key.owner.getId(),e.getId(),key.kind,count,duration));
    }
    static void apply(ServerPlayer p,LivingEntity e,int kind,int ticks,float damage){
        if(!e.isAlive()||e.level()!=p.level())return;
        var key=new Key(p,e,kind);
        if(kind==LINK)active.entrySet().removeIf(x->{
            if(x.getKey().owner!=p||x.getKey().kind!=LINK)return false;
            x.getValue().send(0);return true;
        });
        var mark=new SkillMarks(key,ticks,damage);
        var old=active.put(key,mark);
        if(old!=null&&kind==ICE)mark.count=Math.min(3,old.count+1);
        mark.send(ticks);
    }
    static void reset(){active.clear();}
    static boolean armored(ServerPlayer p){return active.containsKey(new Key(p,p,ARMOR));}
    private static int consume(ServerPlayer p,LivingEntity e,int kind){
        var mark=active.remove(new Key(p,e,kind));
        if(mark==null)return 0;
        mark.send(-1);return mark.count;
    }
    static void fire(ServerPlayer p,LivingEntity e,int slot){
        if(slot==1){apply(p,e,FIRE,100,0);return;}
        if(consume(p,e,FIRE)>0){
            p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,e.getX(),e.getY(.5),e.getZ(),12,.3,.3,.3,.05);
            MagicDamage.hit(p,e,2*SolPlayerMagic.abilityPower(p),1);
        }
    }
    static void discharge(ServerPlayer p,LivingEntity e){
        if(consume(p,e,STATIC)==0)return;
        var other=MagicDamage.targets(p.serverLevel(),e.getBoundingBox().inflate(5),t->t!=e&&NaturalPowersServer.validTarget(p,t)
            &&e.hasLineOfSight(t)&&t.distanceToSqr(e)<=25).stream().min(Comparator.comparingDouble(t->t.distanceToSqr(e))).orElse(null);
        var end=other==null?e:other;
        var a=e.getBoundingBox().getCenter();
        var delta=other==null?new net.minecraft.world.phys.Vec3(0,1,0):other.getBoundingBox().getCenter().subtract(a);
        for(int i=0;i<12;i++){
            var at=a.add(delta.scale(i/12.0));
            p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,at.x,at.y,at.z,2,.05,.05,.05,.01);
        }
        MagicDamage.hit(p,end,3*SolPlayerMagic.abilityPower(p),1);
    }
    static void shatter(ServerPlayer p,LivingEntity e){
        int cold=consume(p,e,ICE);
        if(cold>0)MagicDamage.hit(p,e,cold*SolPlayerMagic.abilityPower(p),2);
    }
    static void attack(LivingEntity e){
        for(var m:active.values())if(m.key.kind==DEBT&&m.key.target==e&&m.count<5&&m.lastAttack!=e.tickCount){
            m.lastAttack=e.tickCount;m.count++;m.send(m.ticks);
        }
    }
    static void clearAll(){active.clear();}
    static void clear(ServerPlayer p){
        active.entrySet().removeIf(x->{
            if(x.getKey().owner!=p&&x.getKey().target!=p)return false;
            x.getValue().send(0);return true;
        });
    }
    static void tick(){
        if(active.isEmpty())return;
        // Resolve damage outside the iterator: damage listeners can remove other marks.
        for(var m:List.copyOf(active.values())){
            var k=m.key;var p=k.owner;var e=k.target;
            boolean valid=p.isAlive()&&!p.isRemoved()&&e.isAlive()&&!e.isRemoved()&&p.level()==e.level()
                &&m.power.equals(SolPlayerMagic.getPowerId(p))&&(k.kind==ARMOR||NaturalPowersServer.validTarget(p,e));
            boolean snap=valid&&k.kind==LINK&&p.distanceToSqr(e)>18*18;
            if(valid&&!snap&&--m.ticks>0)continue;
            if(!active.remove(k,m))continue;
            boolean settle=valid&&k.kind==DEBT;
            m.send(snap||settle?-1:0);
            if(snap||settle){
                float amount=snap?m.damage:m.damage*(1+.2f*m.count);
                if(MagicDamage.hit(p,e,amount,snap?4:2))SolMagicNet.hit(p,e);
            }
        }
    }
}
