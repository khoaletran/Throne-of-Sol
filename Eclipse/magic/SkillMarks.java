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
    private float stored;
    private int cooldownTicks = 480;
    private int ticks,count,lastAttack=-1;
    private boolean extended;
    private static boolean resolvingLink;

    static float shadowStoreAdd(float currentStored, float hitDamage, float baseBudget) {
        if (hitDamage <= 0f || baseBudget <= 0f) return currentStored;
        return Math.min(baseBudget * 0.55f, currentStored + hitDamage * 0.35f);
    }

    static float shadowBurstTotal(float baseBudget, float stored) {
        if (baseBudget <= 0f) return 0f;
        return baseBudget * 0.70f + Math.min(baseBudget * 0.55f, Math.max(0f, stored));
    }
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
    static void applyLink(ServerPlayer p, LivingEntity e, int ticks, float baseBudget, int cdTicks) {
        if (!e.isAlive() || e.level() != p.level()) return;
        active.entrySet().removeIf(x -> {
            if (x.getKey().owner != p || x.getKey().kind != LINK) return false;
            x.getValue().send(0);
            return true;
        });
        var key = new Key(p, e, LINK);
        var mark = new SkillMarks(key, ticks, baseBudget);
        mark.cooldownTicks = Math.max(20, cdTicks);
        active.put(key, mark);
        mark.send(ticks);
    }

    static boolean hasLink(ServerPlayer p) {
        for (var m : active.values()) {
            if (m.key.owner == p && m.key.kind == LINK) {
                var e = m.key.target;
                if (e.isAlive() && !e.isRemoved() && e.level() == p.level() && NaturalPowersServer.validTarget(p, e)) return true;
            }
        }
        return false;
    }

    static void recordShadowDamage(ServerPlayer p, LivingEntity target, float actualDamage) {
        if (resolvingLink || actualDamage <= 0f || p == null || target == null) return;
        var m = active.get(new Key(p, target, LINK));
        if (m == null || !m.power.equals(SolPlayerMagic.getPowerId(p))) return;
        m.stored = shadowStoreAdd(m.stored, actualDamage, m.damage);
    }

    static boolean detonateLink(ServerPlayer p) {
        SkillMarks found = null;
        for (var m : List.copyOf(active.values())) {
            if (m.key.owner == p && m.key.kind == LINK) {
                found = m;
                break;
            }
        }
        if (found == null || !active.remove(found.key, found)) return false;
        resolveLink(found, true);
        return true;
    }

    private static void resolveLink(SkillMarks m, boolean manual) {
        var p = m.key.owner;
        var e = m.key.target;
        m.send(-1);
        SolPlayerMagic.startCooldown(p, 3, m.cooldownTicks);
        boolean valid = p.isAlive() && !p.isRemoved() && e.isAlive() && !e.isRemoved() && p.level() == e.level()
            && m.power.equals(SolPlayerMagic.getPowerId(p)) && NaturalPowersServer.validTarget(p, e);
        if (!valid) {
            if (!e.isAlive() && p.isAlive()) {
                SolPlayerMagic.restoreMana(p, 17.0f);
                SolPlayerMagic.reduceCooldown(p, 3, 100);
            }
            return;
        }
        if (p.distanceToSqr(e) > 32.0 * 32.0 && !manual) return;
        float total = shadowBurstTotal(m.damage, m.stored);
        boolean prev = resolvingLink;
        resolvingLink = true;
        try {
            if (MagicDamage.hit(p, e, total, 4)) SolMagicNet.hit(p, e);
            MagicDamage.applyShadowWeaken(e, 40, true);
        } finally {
            resolvingLink = prev;
        }
        var l = p.serverLevel();
        l.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, e.getX(), e.getY(0.5), e.getZ(), 14, 0.35, 0.5, 0.35, 0.06);
        l.playSound(null, e.getX(), e.getY(), e.getZ(), net.minecraft.sounds.SoundEvents.WITHER_HURT, net.minecraft.sounds.SoundSource.PLAYERS, 0.9f, 0.65f);
        if (!e.isAlive() || e.getHealth() < e.getMaxHealth() * 0.35f) {
            SolPlayerMagic.restoreMana(p, 17.0f);
            SolPlayerMagic.reduceCooldown(p, 3, 100);
        }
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
            MagicDamage.hit(p,e,3.5f*SolPlayerMagic.abilityPower(p),1);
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
        if(cold>0)MagicDamage.hit(p,e,4.0f*cold*SolPlayerMagic.abilityPower(p),2);
    }
    static void attack(LivingEntity e){
        for(var m:active.values())if(m.key.kind==DEBT&&m.key.target==e&&m.count<5&&m.lastAttack!=e.tickCount){
            m.lastAttack=e.tickCount;m.count++;m.send(m.ticks);
        }
    }
    static float onWeaponHit(ServerPlayer p,LivingEntity target){
        float bonus=0f;
        for(var m:active.values()){
            if(m.key.owner==p&&m.key.target==target&&m.key.kind!=ARMOR&&!m.extended){
                m.extended=true;
                if(m.key.kind!=DEBT)m.ticks+=30;
                m.send(m.ticks);
                bonus+=1.5f*SolPlayerMagic.abilityPower(p);
                p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                    target.getX(),target.getY(.6),target.getZ(),6,.25,.25,.25,.05);
            }
        }
        return bonus>0?MagicDamage.cap(target,bonus,1,5f):0f;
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
            if(k.kind==LINK){
                boolean valid=p.isAlive()&&!p.isRemoved()&&e.isAlive()&&!e.isRemoved()&&p.level()==e.level()
                    &&m.power.equals(SolPlayerMagic.getPowerId(p))&&NaturalPowersServer.validTarget(p,e);
                boolean tooFar=valid&&p.distanceToSqr(e)>32.0*32.0;
                if(valid&&!tooFar&&--m.ticks>0)continue;
                if(!active.remove(k,m))continue;
                resolveLink(m,false);
                continue;
            }
            boolean valid=p.isAlive()&&!p.isRemoved()&&e.isAlive()&&!e.isRemoved()&&p.level()==e.level()
                &&m.power.equals(SolPlayerMagic.getPowerId(p))&&(k.kind==ARMOR||NaturalPowersServer.validTarget(p,e));
            if(valid&&--m.ticks>0)continue;
            if(!active.remove(k,m))continue;
            boolean settle=valid&&k.kind==DEBT;
            m.send(settle?-1:0);
            if(settle){
                float amount=m.damage*(1+.2f*m.count);
                if(MagicDamage.hit(p,e,amount,2))SolMagicNet.hit(p,e);
            }
        }
    }
}
