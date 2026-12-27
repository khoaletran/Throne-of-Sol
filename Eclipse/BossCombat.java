package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.network.PacketDistributor;
import static sol.Conquest.persistent;
import static sol.BossArt.*;

/** New encounters own their entire attack clock. Existing third-party encounters finish unchanged. */
final class BossCombat {
    static final String[] guards="mercury_door_keeper venus_breath_counter mars_war_boar jupiter_cyclops saturn_ember_guard uranus_dawnless_stag neptune_black_tide_guard earth_root_guard".split(" ");
    static final String[] kings="mercurios vespera ares_varkhan jovian kronar ourion nereion gaia sol_aureon".split(" ");
    static final String[] titles={"Mercurios","Vespera","Ares Varkhan","Jovian","Kronar","Ourion","Nereion","Gaia","Sol-Aureon"};
    static String minor(int i){return switch(i){case 4->"anulus";case 7->"typhon";case 8->"aethon";default->null;};}
    static String model(ServerPlayer p,int i,boolean guard){
        return guard?guards[i]:minor(i)!=null&&!p.getTags().contains("seal"+i)?minor(i):kings[i];
    }
    static boolean custom(Entity m){return m.getTags().contains("sol_ritual_v2");}
    static BlockPos center(ServerPlayer p,int i,boolean guard){
        if(guard)return Sites.anchor(i);
        var l=p.serverLevel();
        var box=new AABB(Courts.x(i)-10,l.getMinBuildHeight(),-155,Courts.x(i)+11,l.getMaxBuildHeight(),-65);
        var marks=l.getEntitiesOfClass(Marker.class,box,a->a.getTags().contains("court"+i));
        return marks.isEmpty()?null:marks.getFirst().blockPosition();
    }
    static boolean occupied(ServerLevel l,BlockPos c,int i,boolean guard){
        return !l.getEntitiesOfClass(Mob.class,new AABB(c).inflate(100),m->m.isAlive()&&
                (guard?Conquest.index(m)==i:Threat.chapter(m)==i)).isEmpty();
    }
    static void summon(ServerPlayer p,int i,boolean guard){
        var l=p.serverLevel();var c=center(p,i,guard);
        if(c==null || !c.closerThan(p.blockPosition(),guard?12:68)||occupied(l,c,i,guard))return;
        String id=model(p,i,guard);
        boolean mini=id.equals(minor(i));
        String title=guard?Conquest.titles[i]:mini?Character.toUpperCase(id.charAt(0))+id.substring(1):titles[i];
        // A non-AI husk provides a persistent, scaled living collision body without legacy mod AI.
        var m=EntityType.HUSK.create(l);
        if(m==null)return;
        m.setInvisible(true);m.setNoAi(true);m.setPersistenceRequired();m.setCustomName(Component.literal(title));
        double base=guard?1.85:mini?2.5:3.2;
        int count=0;
        for(var q:l.players()){
            if(!Threat.active(q)||Ritual.stage(q)!=Ritual.stage(p)||!q.blockPosition().closerThan(c,64))continue;
            if(guard?q.getTags().contains("sol_clear"+i):
                Courts.inCourt(q,i)&&BossRites.unlocked(q,i)&&model(q,i,false).equals(id))count++;
        }
        double desired=BossPattern.body(base,count);
        boolean placed=false;
        // Try alternate floor positions before reducing size in a low or crowded room.
        placement: for(double fit:new double[]{1,.88,.75,.6,.45,0}){
            m.getAttribute(Attributes.SCALE).setBaseValue(Math.max(base,desired*fit));
            m.refreshDimensions();
            for(int r=0;r<=9;r++)for(int a=0;a<(r==0?1:8);a++)for(int dy:new int[]{0,1,-1,2}){
                var b=c.offset((int)Math.round(r*Math.sin(a*Math.PI/4)),dy,(int)Math.round(r*Math.cos(a*Math.PI/4)));
                if(l.getBlockState(b.below()).getCollisionShape(l,b.below()).isEmpty())continue;
                m.moveTo(b.getX()+.5,b.getY(),b.getZ()+.5,0,0);
                if(l.noCollision(m)){placed=true;break placement;}
            }
        }
        if(!placed){Ritual.say(p,"Không đủ khoảng trống quanh tượng.");return;}
        m.addTag("sol_ritual_v2");m.addTag((guard?"warden":mini?"keyboss":"keeper")+i);
        if(guard)m.addTag("sol_keeper");
        double hp=guard?Conquest.health[i]:new int[]{400,450,496,460,500,540,580,620,640}[i]*(mini?.72:1);
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);m.setHealth((float)hp);
        var d=persistent(m);
        d.putDouble("rangeV11",BossPattern.reachScale(m.getScale(),base));
        d.putString("art",id);d.putDouble("cx",c.getX()+.5);d.putDouble("cy",c.getY());d.putDouble("cz",c.getZ()+.5);
        d.putLong("next",l.getGameTime()+42);
        if(!mini&&!guard&&minor(i)==null)for(var q:l.players())
            if(Ritual.stage(q)==Ritual.stage(p)&&Courts.inCourt(q,i)&&BossRites.unlocked(q,i))q.addTag("seal"+i);
        l.addFreshEntity(m);
    }
    // Preserve the literal display name for clients without the campaign HUD.
    static Component caption(Mob m,String id,String skill){
        return m.getName().copy().withStyle(style->style.withInsertion("solboss|"+id+"|"+skill));
    }
    static final Map<UUID,ServerBossEvent> bars=new HashMap<>();
    static final Map<UUID,Cast> casts=new HashMap<>();
    static void forget(Entity e){
        var bar=bars.remove(e.getUUID());
        if(bar!=null)bar.removeAllPlayers();
        casts.remove(e.getUUID());
    }
    static void send(ServerPlayer p,String channel,Object state){
        PacketDistributor.sendToPlayer(p,new Sol.Sync(channel+JSON.toJson(state)));
    }
    static void tick(Mob m,ServerLevel l){
        if(!m.isAlive()){forget(m);return;}
        var d=persistent(m);
        long now=l.getGameTime();
        String id=d.getString("art");
        double range=Math.max(1,d.getDouble("rangeV11"));
        var players=l.players().stream().filter(p->Threat.active(p)&&d.getBoolean("in"+p.getUUID())
            &&Ritual.stage(p)==d.getInt("ritualStep")&&Courts.inside(m,p.position())&&p.distanceToSqr(m)<96*96).toList();
        if(players.isEmpty()){
            if(casts.containsKey(m.getUUID()))
                sync(m,l,new Cast(m.getUUID(),id,now,-1,m.getX(),m.getY(),m.getZ(),0,0,0,1,range));
            forget(m);
            if(!d.contains("emptyAt"))d.putLong("emptyAt",now);
            if(now-d.getLong("emptyAt")>200)m.discard();
            return;
        }
        d.remove("emptyAt");
        var bar=bars.computeIfAbsent(m.getUUID(),k->new ServerBossEvent(caption(m,id,""),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.PROGRESS));
        for(var q:List.copyOf(bar.getPlayers()))if(!players.contains(q))bar.removePlayer(q);
        players.forEach(bar::addPlayer);
        float hp=m.getHealth()/m.getMaxHealth();
        bar.setProgress(Math.clamp(hp,0,1));
        int phase=hp>.66?1:hp>.33?2:3;
        var target=players.stream().min(Comparator.comparingDouble(p->p.distanceToSqr(m))).orElseThrow();
        var cast=casts.get(m.getUUID());
        var moves=rigs.get(id).moves();
        if(cast==null){
            double dx=target.getX()-m.getX(),dz=target.getZ()-m.getZ();
            double angle=Math.atan2(dx,dz);
            m.setYRot((float)-Math.toDegrees(angle));m.yBodyRot=m.getYRot();m.setYHeadRot(m.getYRot());
            if(now<d.getLong("next")||Math.hypot(dx,dz)>4*range){
                if(Math.hypot(dx,dz)>4*range&&now>d.getLong("solPeace")&&!id.equals("gaia")){
                    m.move(MoverType.SELF,new Vec3(Math.sin(angle)*.15*range,0,Math.cos(angle)*.15*range));
                    if(m.horizontalCollision&&m.onGround())m.setDeltaMovement(0,.42,0);
                }
                if(m.tickCount==1||m.tickCount%5==0)sync(m,l,new Cast(m.getUUID(),id,now,-1,m.getX(),m.getY(),m.getZ(),angle,0,0,phase,range));

                if(now<d.getLong("next"))return;
            }
            int count=Math.min(moves.length,(moves.length*phase+2)/3+1);
            int index=Math.floorMod(d.getInt("turn"),count);
            if(Math.hypot(dx,dz)>12*range){
                for(int j=0;j<count;j++){
                    int k=(index+j)%count;
                    String area=moves[k].area();
                    if(area.startsWith("cluster")||area.startsWith("target")||area.startsWith("line")||area.startsWith("rays")){
                        index=k;break;
                    }
                }
            }
            d.putInt("turn",d.getInt("turn")+1);
            if(d.getInt("solPhase")!=phase){
                d.putInt("solPhase",phase);
                if(phase>1){
                    index=count-1;
                    l.sendParticles(net.minecraft.core.particles.ParticleTypes.TOTEM_OF_UNDYING,m.getX(),m.getY()+2,m.getZ(),48,1,1,1,.18);
                }
            }
            cast=new Cast(m.getUUID(),id,now,index,m.getX(),m.getY(),m.getZ(),angle,target.getX(),target.getZ(),phase,range);
            casts.put(m.getUUID(),cast);
        }
        var a=cast.move();long t=now-cast.start();
        if(t>0&&t<=a.lock()&&(t%4==0||t==a.lock())){
            double desired=Math.atan2(target.getX()-cast.x(),target.getZ()-cast.z());
            double delta=Math.atan2(Math.sin(desired-cast.angle()),Math.cos(desired-cast.angle()));
            cast=new Cast(cast.uuid(),id,cast.start(),cast.index(),cast.x(),cast.y(),cast.z(),
                cast.angle()+Math.clamp(delta,-.28,.28),target.getX(),target.getZ(),cast.phase(),range);
            casts.put(m.getUUID(),cast);
            sync(m,l,cast);
        }else if(t%10==0)sync(m,l,cast);
        bar.setName(caption(m,id,a.label()));
        if(t==a.hit()&&a.support())m.heal(m.getMaxHealth()*.035f);
        boolean rushing=Set.of("charge","dash","glide","gallop").contains(a.id());
        if(t>=a.hit()&&!a.support()){
            for(var region:cast.zones()){
                if(!rushing&&t!=a.hit()+region.delay())continue;
                if(rushing&&t>=a.hit()+8)continue;
                for(var p:players){
                    if(rushing&&Math.hypot(m.getX()-p.getX(),m.getZ()-p.getZ())>3.2*range)continue;
                    String hit="touch_"+p.getUUID();
                    if(d.getLong(hit)==cast.start()||Math.abs(p.getY()-cast.y())>4||!region.contains(p.getX(),p.getZ()))continue;
                    d.putLong(hit,cast.start());
                    if(!p.hurt(m.damageSources().mobAttack(m),3+cast.phase()+(a.hit()>=45?3:0)))continue;
                    switch(a.id()){
                        case "incense","spores" -> p.addEffect(new MobEffectInstance(MobEffects.POISON,60,0));
                        case "root_bind","root_squeeze","orbit_time","frost","ice_hoof_stomp","break_chain" ->
                            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,38,2));
                        case "fire_stomp","fire_ring","brand","fire_dive","quills" -> p.igniteForSeconds(2);
                        default -> {
                            double push=Set.of("pull","vortex","nhap_hon").contains(a.id())?-.6:.32;
                            var v=p.position().subtract(m.position()).multiply(1,0,1).normalize().scale(push);
                            p.push(v.x,.17,v.z);p.hurtMarked=true;
                        }
                    }
                }
            }
            if(t<a.hit()+8&&rushing)
                m.move(MoverType.SELF,new Vec3(Math.sin(cast.angle()),0,Math.cos(cast.angle())).scale(cast.zones().getFirst().reach()/8));
        }
        if(t>=a.end()+a.stagger()*(a.id().equals("rain")?5:2)){
            casts.remove(m.getUUID());d.putLong("next",now+32-5*phase);
            bar.setName(caption(m,id,""));
            sync(m,l,new Cast(m.getUUID(),id,now,-1,m.getX(),m.getY(),m.getZ(),cast.angle(),0,0,phase,range));
        }
    }
    static void sync(Mob m,ServerLevel l,Cast c){
        for(var p:l.players())if(p.distanceToSqr(m)<128*128)send(p,"@boss|",c);
    }
}
