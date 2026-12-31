package sol;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public final class Campaign116 extends SavedData {
    private static final int[] FLOOR={1,5,10,15,21,27,33,40,47,50};
    private final Map<String,Integer> members=new HashMap<>();
    private int stage;
    int stage(){return stage;}
    static Campaign116 data(ServerLevel l){
        return l.getServer().overworld().getDataStorage().computeIfAbsent(
            new Factory<>(Campaign116::new,Campaign116::load,null),"sol_earth_progress");
    }
    static Campaign116 load(CompoundTag n,HolderLookup.Provider reg){
        var x=new Campaign116();
        x.stage=Math.clamp(n.getInt("stage"),0,9);
        var list=n.getCompound("party");
        for(String k:list.getAllKeys())x.members.put(k,Math.clamp(list.getInt(k),0,9));
        return x;
    }
    public CompoundTag save(CompoundTag n,HolderLookup.Provider reg){
        var party=new CompoundTag();members.forEach(party::putInt);
        n.put("party",party);n.putInt("stage",stage);return n;
    }
    static int vote(Collection<Integer> values){
        if(values.isEmpty())return 0;
        int need=(3*values.size()+2)/4;
        int[] counts=new int[10];
        for(int i:values)counts[i]++;
        for(int i=9;i>0;i--)if((need-=counts[i])<=0)return i;
        return 0;
    }
    static int chapter(int td){return td>=81?9:Math.clamp(td/10,0,8);}
    void update(ServerLevel l){
        var board=l.getScoreboard();
        var td=board.getObjective("td");
        if(td==null)return;
        for(var p:l.getServer().getPlayerList().getPlayers()){
            if(p instanceof FakePlayer || p.isSpectator() || p.isCreative())continue;
            int t=Sol.score(p,"td").get();
            if(t<1&&!p.getTags().contains("sol_started"))continue;
            var id=p.getScoreboardName();
            int done=chapter(t);
            if(done>members.getOrDefault(id,-1)){members.put(id,done);setDirty();}
        }
        // Old saves also have offline players who haven't joined since the update.
        var votes=new ArrayList<>(members.values());
        var online=l.getServer().getPlayerList();
        for(var score:board.listPlayerScores(td)){
            var name=score.owner();
            if(score.value()<1||!name.matches("[A-Za-z0-9_]{1,16}")||online.getPlayerByName(name)!=null)continue;
            if(members.containsKey(name))continue;
            votes.add(chapter(score.value()));
        }
        int next=vote(votes);
        if(next<=stage)return;
        stage=next;setDirty();
        var msg=Component.translatable("solrpg.chat.earth_tier", stage, FLOOR[stage]);for(var sp:l.getServer().getPlayerList().getPlayers())sp.displayClientMessage(msg,true);
    }
    static volatile BlockPos starter,arena;
    public static boolean allowed(int x,int z){
        if(Math.hypot(x,z)<232)return false;
        for(var p:new BlockPos[]{starter,arena})if(p!=null && Math.hypot(x-p.getX(),z-p.getZ())<200)return false;
        return true;
    }
    static boolean safe(Mob m){
        var here=m.blockPosition();
        var village=Routes.destination;
        return here.distSqr(m.level().getSharedSpawnPos())<128*128 ||
            village!=null && Math.hypot(m.getX()-village.getX(),m.getZ()-village.getZ())<128;
    }
    static int earth(Mob m){
        if(!(m.level() instanceof ServerLevel l)||l.dimension()!=Level.OVERWORLD||!WorldRules.eligible(m)
            ||m.getTags().contains("sol_trainer")||m.getTags().contains("df_npc")||m.getTags().contains("sol_guard_add")
            ||!sol.magic.MagicDamage.hostile(m)||safe(m)||size(m)>1)return 0;
        return data(l).stage;
    }
    static int floor(int tier){return FLOOR[tier];}
    static final ResourceLocation BUFF=ResourceLocation.parse("solrpg:earth_floor");
    static final ResourceLocation SIZE=ResourceLocation.parse("solrpg:keeper_size");
    static void mod(LivingEntity e,Holder<Attribute> key,ResourceLocation id,double amount,boolean additive){
        var a=e.getAttribute(key);
        if(a==null)return;
        var old=a.getModifier(id);
        if(old==null&&amount==0||old!=null&&Math.abs(old.amount()-amount)<1e-6)return;
        float ratio=e.getHealth()/e.getMaxHealth();
        a.removeModifier(id);
        if(amount!=0)a.addPermanentModifier(new AttributeModifier(id,amount,additive?AttributeModifier.Operation.ADD_VALUE:AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        if(key==Attributes.MAX_HEALTH && e.isAlive())e.setHealth(Math.max(.01f,e.getMaxHealth()*ratio));
    }
    static boolean elite(Mob m,int tier){
        return tier>0 && Math.floorMod(m.getUUID().hashCode(),100)<tier*2;
    }
    static void applyEarth(Mob m){
        int t=earth(m);
        double k=t+(elite(m,t)?1.5:0);
        mod(m,Attributes.MAX_HEALTH,BUFF,.16*k,false);
        mod(m,Attributes.ARMOR,BUFF,Math.min(6,.65*k),true);
        mod(m,Attributes.KNOCKBACK_RESISTANCE,BUFF,Math.min(.25,.025*k),true);
        boolean outsideSafe=m.level() instanceof ServerLevel && m.level().dimension()==Level.OVERWORLD && WorldRules.eligible(m)
            &&!m.getTags().contains("sol_trainer")&&!m.getTags().contains("df_npc")&&!m.getTags().contains("sol_guard_add")
            &&sol.magic.MagicDamage.hostile(m)&&!safe(m)&&size(m)<=1;
        if(outsideSafe){
            double spdBonus=Math.min(0.12,0.05+0.008*k+((m.getY()<0||m.level().isNight())?0.02:0.0));
            mod(m,Attributes.MOVEMENT_SPEED,BUFF,spdBonus,false);
        }else{
            mod(m,Attributes.MOVEMENT_SPEED,BUFF,0.0,false);
        }
    }
    public static int size(Mob m){
        for(String key:m.getTags())if(key.length()==7&&key.startsWith("keeper")&&key.charAt(6)>='0'&&key.charAt(6)<='8')
            return switch(key.charAt(6)){case '3','7','8'->4;default->3;};
        return 1;
    }
    static void keeper(ServerLevel level,Mob m,int scale){
        var attr=m.getAttribute(Attributes.SCALE);
        if(attr==null)return;
        if(attr.getModifier(SIZE)==null){
            mod(m,Attributes.SCALE,SIZE,scale-1,false);
            mod(m,Attributes.FOLLOW_RANGE,SIZE,Math.min(1.5,scale*.35),false);
            m.refreshDimensions();
            if(!level.noCollision(m,m.getBoundingBox())){
                var box=m.getBoundingBox();
                for(int h=1;h<=12;h++)if(level.noCollision(m,box.move(0,h,0))){
                    m.teleportTo(m.getX(),m.getY()+h,m.getZ());break;
                }
            }
        }
        // Server telegraph and damage use the same physical radius.
        if(m.isNoAi()||m.isInvulnerable()||!m.isAlive())return;
        int t=m.tickCount%180;
        if(t<150||t>175||t%5!=0)return;
        double r=m.getBbWidth()*.5+scale*2.0;
        var players=level.getEntitiesOfClass(ServerPlayer.class,m.getBoundingBox().inflate(40),p->p.isAlive()&&!p.isCreative()&&!p.isSpectator());
        if(players.isEmpty())return;
        for(int i=0;i<48;i++){
            double angle=i*Math.PI/24;
            level.sendParticles(t==175?ParticleTypes.CRIT:ParticleTypes.END_ROD,m.getX()+r*Math.cos(angle),m.getY()+.35,m.getZ()+r*Math.sin(angle),1,0,.08,0,0);
        }
        if(t==175)for(var p:players){
            var v=p.position().subtract(m.position());
            if(Math.abs(v.y)>2.2||v.horizontalDistance()>r||!m.hasLineOfSight(p)||m.isAlliedTo(p))continue;
            if(p.hurt(m.damageSources().mobAttack(m),4f)){
                Vec3 dir=v.multiply(1,0,1).normalize();p.push(dir.x*.35,.18,dir.z*.35);p.hurtMarked=true;
            }
        }
    }
    static void install(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent ev)->{
            starter=null;arena=null;
        });
        bus.addListener((ServerTickEvent.Post ev)->{
            var s=ev.getServer();
            if(s.getTickCount()%40==0 && s.getScoreboard().getObjective("td")!=null){
                starter=Routes.destination;
                arena=Sol.trainingArena();
                data(s.overworld()).update(s.overworld());
            }
        });
        bus.addListener((EntityTickEvent.Post ev)->{
            if(!(ev.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l)||!m.isAlive())return;
            if(m.tickCount>2&&m.tickCount%5!=0)return;
            if(BossCombat.custom(m))return;
            int scale=size(m);
            if(scale>1)keeper(l,m,scale);
            if(m.tickCount==1||m.tickCount%60==Math.floorMod(m.getId(),12)*5)applyEarth(m);
        });
        bus.addListener((LivingIncomingDamageEvent ev)->{
            if(ev.getSource().getEntity() instanceof Mob m && m.level() instanceof ServerLevel && m.level().dimension()==Level.OVERWORLD){
                int tier=earth(m);
                if(tier>0)ev.setAmount(ev.getAmount()*(1+.085f*tier+(elite(m,tier)?.12f:0)));
            }
        });
    }
}
