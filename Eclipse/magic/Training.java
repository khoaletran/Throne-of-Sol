package sol.magic;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

// Server-thread only. Encounter keys disappear with the loaded mob.
public final class Training {
    private static final class State {
        String power="";
        long lastBlock,combat, nextSupport, nextDefense;
        float wounds, healing, blocked, xpFrac;
        final Deque<Long> hits=new ArrayDeque<>();
        final Map<UUID,Long> targets=new HashMap<>();
        final Map<UUID,Integer> mobHits=new HashMap<>();
        final Map<Vec3,Long> route=new LinkedHashMap<>();
        Vec3 anchor,dash;long deadline;
        Object level;
    }
    private record Participant(long until,String power){}
    private static final Map<ServerPlayer,State> states=new WeakHashMap<>();
    private static final Map<Mob,Map<UUID,Participant>> fights=new WeakHashMap<>();
    private static final Set<Mob> paid=Collections.newSetFromMap(new WeakHashMap<>());
    private static long now(ServerPlayer p){return p.serverLevel().getGameTime();}
    private static State state(ServerPlayer p){
        var s=states.computeIfAbsent(p,k->new State());
        var power=SolPlayerMagic.getPowerId(p);
        if(!Objects.equals(s.power,power)||s.level!=p.level()){
            s.anchor=s.dash=null;s.healing=s.blocked=s.wounds=0;s.mobHits.clear();s.power=power;s.level=p.level();
        }
        return s;
    }
    private static boolean valid(ServerPlayer p){return !p.isCreative()&&!p.isSpectator();}
    private static int rank(Mob m){
        var tags=m.getTags();
        if(m instanceof SolCloneEntity||tags.contains("sol_trainer")||m instanceof OwnableEntity o&&o.getOwnerUUID()!=null)return 0;
        int xp=Mastery.killXp(tags,MagicDamage.hostile(m),MagicDamage.nativeBoss(m));
        if(sol.Conquest.persistent(m).getInt("solXpSource")!=0&&
           !tags.stream().anyMatch(t->t.matches("(keeper|warden|keyboss)[0-8]|sol_(chief|elite|force|raider|keeper)")))return 0;
        return xp==0&&MagicDamage.trainingAnimal(m)?2:xp;
    }
    private static void join(Mob m,ServerPlayer p,boolean powered){
        var group=fights.computeIfAbsent(m,k->new HashMap<>());
        var old=group.get(p.getUUID());
        String power=powered?SolPlayerMagic.getPowerId(p):old!=null&&old.until>now(p)?old.power:"";
        group.put(p.getUUID(),new Participant(now(p)+1200,power));
    }
    private static boolean melee(ServerPlayer p){
        return switch(SolPlayerMagic.getPowerId(p)){
            case "sol_kiem_linh" -> V3BodyNuclearSwordServer.isBoundSword(p.getMainHandItem(),p.getUUID(),"");
            case "sol_cu_the" -> V3BodyNuclearSwordServer.enlarged(p);
            case "sol_ho_linh" -> SupernaturalPowersServer.isMerged(p);
            case "sol_fenrir","sol_nemea","sol_roc" -> BeastPowersServer.hasActiveForm(p);
            default -> false;
        };
    }
    private record Order(UUID caster, UUID target,long until){}
    private static final Map<Mob,Order> orders=new WeakHashMap<>();
    static void order(ServerPlayer p,Mob mob,LivingEntity target){
        if(rank(mob)>=5)orders.put(mob,new Order(p.getUUID(),target.getUUID(),now(p)+70));
    }
    static boolean eligible(LivingEntity e){return e instanceof Mob m&&rank(m)>=5;}
    public static void damage(LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0)return;
        var src=event.getSource();
        if(src.getEntity() instanceof Mob controlled&&event.getEntity() instanceof Mob rival){
            var order=orders.get(controlled);
            if(order!=null&&order.target.equals(rival.getUUID())){
                orders.remove(controlled);
                var user=controlled.getServer().getPlayerList().getPlayer(order.caster);
                if(user!=null&&now(user)<order.until&&"sol_to_tuyen".equals(SolPlayerMagic.getPowerId(user)))hit(user,rival,2);
            }
        }
        if(event.getEntity() instanceof SolCloneEntity clone&&clone.owner() instanceof ServerPlayer owner&&src.getEntity() instanceof Mob attacker)hit(owner,attacker,1);
        if(event.getEntity() instanceof ServerPlayer victim&&src.getEntity() instanceof Mob enemy&&rank(enemy)>=5){
            var s=state(victim);
            s.wounds=(s.combat<now(victim)?0:s.wounds)+event.getNewDamage();
            s.combat=now(victim)+200;
        }
        if(!(event.getEntity() instanceof Mob m)||!(src.getEntity() instanceof ServerPlayer p)||!valid(p))return;
        int xp=rank(m);
        if(xp==0||p.isAlliedTo(m))return;
        var s=state(p);
        if(s.combat<now(p))s.wounds=0;
        s.combat=now(p)+200;
        boolean powered=SolPlayerMagic.hasPower(p)&&(src==ability||
            src.getDirectEntity()==p&&src.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)&&melee(p));
        if(xp>=40)join(m,p,powered);
        if(!powered)return;
        if(m.isDeadOrDying()){
            if(xp<40&&paid.add(m)){
                double scaled=Mastery.scaledKillXpExact(xp,sol.Sol.mobZone(m),sol.Sol.mobTier(m),SolPlayerMagic.mastery(p),false);
                giveScaled(p,scaled);
            }
        }else hit(p,m,xp>=40?3:1);
    }
    private static net.minecraft.world.damagesource.DamageSource ability;
    public static boolean isAbility(net.minecraft.world.damagesource.DamageSource src){return src!=null&&src==ability;}
    static boolean hurt(LivingEntity e,net.minecraft.world.damagesource.DamageSource src,float amount){
        if(src!=null && src.getEntity() instanceof ServerPlayer attacker && MagicDamage.isAlly(attacker,e))return false;
        var previous=ability;ability=src;
        try{return e.hurt(src,amount);}finally{ability=previous;}
    }
    static void give(ServerPlayer p,int xp){
        if(valid(p)&&SolPlayerMagic.hasPower(p))SolPlayerMagic.train(p,xp);
    }
    static void giveScaled(ServerPlayer p,double rawXp){
        if(rawXp<=0||!valid(p)||!SolPlayerMagic.hasPower(p))return;
        var s=state(p);
        s.xpFrac+=(float)rawXp;
        int whole=(int)Math.floor(s.xpFrac);
        if(whole>0){
            s.xpFrac-=whole;
            SolPlayerMagic.train(p,whole);
        }
    }
    static void hit(ServerPlayer p,LivingEntity e,int amount){
        if(!e.isAlive()||!(e instanceof Mob m)||rank(m)<5||p.isAlliedTo(m)||!valid(p))return;
        boolean boss=rank(m)>=40;
        if(boss)join(m,p,true);
        double factor=Mastery.masteryFactor(SolPlayerMagic.mastery(p),sol.Sol.mobTier(m),boss);
        if(factor<=0.0)return;
        var s=state(p);long t=now(p);
        if(s.mobHits.size()>128)s.mobHits.clear();
        int count=s.mobHits.getOrDefault(m.getUUID(),0);
        int cap=boss?12:2;
        if(count>=cap)return;
        if(s.targets.getOrDefault(m.getUUID(),0L)>t)return;
        s.targets.values().removeIf(v->v<=t);
        s.targets.put(m.getUUID(),t+20);
        while(!s.hits.isEmpty()&&s.hits.peek()<=t)s.hits.remove();
        amount=Math.min(amount,5-s.hits.size());
        if(amount<=0)return;
        for(int i=0;i<amount;i++)s.hits.add(t+20);
        s.mobHits.put(m.getUUID(),count+1);
        giveScaled(p,amount*factor);
    }
    public static boolean finish(Mob m){
        int xp=rank(m);
        if(xp<40)return false;
        if(!paid.add(m))return true;
        var group=fights.remove(m);
        if(group!=null)group.forEach((id,c)->{
            var p=m.getServer().getPlayerList().getPlayer(id);
            if(p==null||!valid(p)||c.until<=now(p))return;
            sol.Sol.killXp(p,m);
            if(!c.power.isEmpty()&&c.power.equals(SolPlayerMagic.getPowerId(p))){
                double scaled=Mastery.scaledKillXpExact(xp,sol.Sol.mobZone(m),sol.Sol.mobTier(m),SolPlayerMagic.mastery(p),true);
                giveScaled(p,scaled);
            }
        });
        return true;
    }
    static void defend(ServerPlayer p,Entity enemy,float amount){
        if(!(enemy instanceof Mob m)||rank(m)<5||amount<=0||!valid(p))return;
        var s=state(p);
        if(s.nextDefense>now(p))return;
        if(s.lastBlock+200<now(p))s.blocked=0;
        s.lastBlock=now(p);
        s.blocked+=amount;
        if(s.blocked>=4){
            s.blocked=0;s.nextDefense=now(p)+40;
            boolean boss=rank(m)>=40;
            if(boss)join(m,p,true);
            double factor=Mastery.masteryFactor(SolPlayerMagic.mastery(p),sol.Sol.mobTier(m),boss);
            giveScaled(p,2*factor);
        }
    }
    static void heal(ServerPlayer p,LivingEntity ally,float amount){
        float before=ally.getHealth();ally.heal(amount);
        SolPassives.aid(p,ally,ally.getHealth()-before);
        if(!(ally instanceof ServerPlayer a)||!valid(p))return;
        var target=state(a);
        float real=Math.min(target.wounds,ally.getHealth()-before);
        if(real<=0||target.combat<now(p))return;
        target.wounds-=real;
        var s=state(p);
        if(s.nextSupport>now(p))return;
        s.healing+=real;
        if(s.healing>=4){s.healing=0;support(p,a,2);}
    }
    static void support(ServerPlayer p,LivingEntity ally,int xp){
        if(!(ally instanceof ServerPlayer a)||!valid(p)||state(a).combat<now(p))return;
        var s=state(p);
        if(s.nextSupport>now(p))return;
        s.nextSupport=now(p)+40;
        if("sol_anh_sang".equals(SolPlayerMagic.getPowerId(p)))SolPassives.aid(p,ally,1);
        fights.forEach((m,g)->{
            var c=g.get(a.getUUID());
            if(c!=null&&c.until>now(p)&&m.level()==p.level()&&m.isAlive())join(m,p,true);
        });
        give(p,xp);
    }
    static void move(ServerPlayer p){
        if(SolPlayerMagic.mastery(p)>=8)return;
        var s=state(p);var pos=p.position();
        s.route.values().removeIf(v->v<=now(p));
        if(s.route.size()>=6||s.route.keySet().stream().anyMatch(v->v.distanceToSqr(pos)<25))return;
        s.route.put(pos,now(p)+1200);give(p,1);
    }
    static void dash(ServerPlayer p,Vec3 origin){
        var s=state(p);s.dash=origin;s.deadline=now(p)+10;
    }
    static void tick(ServerPlayer p){
        var track=state(p);
        if(track.dash!=null){
            if(now(p)>track.deadline||!p.isAlive())track.dash=null;
            else if(track.dash.distanceToSqr(p.position())>=9){move(p);track.dash=null;}
        }
        if(p.server.getTickCount()%20==0)fights.entrySet().removeIf(e->{
            var m=e.getKey();
            if(m.level()!=p.level())return false;
            e.getValue().values().removeIf(c->c.until<=now(p));
            return m.isRemoved()||m.getHealth()>=m.getMaxHealth()||e.getValue().isEmpty();
        });
        var s=state(p);
        if(!p.isAlive()||p.isPassenger()||!(SolPlayerMagic.flightCostActive(p)||
            V3BodyNuclearSwordServer.enlarged(p)&&p.onGround()||BeastPowersServer.isTransformed(p,"sol_fenrir")||
            BeastPowersServer.isTransformed(p,"sol_roc")&&!p.onGround())){
            s.anchor=null;return;
        }
        if(s.anchor==null)s.anchor=p.position();
        double d=s.anchor.distanceTo(p.position());
        if(d>=20){if(d<25)move(p);s.anchor=p.position();}
    }
}
