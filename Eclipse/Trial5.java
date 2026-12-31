package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.AABB;
import static sol.Ritual.*;
import static sol.Conquest.persistent;

/** Personal attempt data survives login. Only the last defeated participant clears the arena. */
final class Trial5 {
    static final int[] initial={0,0,0,2,9,0,0,0};
    static String key(int i){return "trial5_"+i;}
    static void hud(ServerPlayer p,String name,String clue){
        p.displayClientMessage(Component.literal("§6✦ §f"+name+" §8│ §e"+clue),true);
    }
    static void echo(ServerPlayer p,int j){
        if(stage(p)!=80||!p.level().dimension().location().toString().equals("sol:nhat"))return;
        var d=persistent(p);int mask=d.getInt(key(8));
        if((mask&1<<j)!=0)return;
        d.putInt(key(8),mask|1<<j);
        for(var q:p.serverLevel().players())if(q!=p&&BossRites.isTeamMate(p,q)&&Courts.enrolled(q,8)&&Courts.inCourt(q,8))
            persistent(q).putInt(key(8),persistent(q).getInt(key(8))|(1<<j));
        BossRites.banner(p,"§d✦ VỌNG ÂM "+(j+1)+"/4","§e"+StoryStations.ECHO_CLUES[j]);
        if(persistent(p).getInt(key(8))==15){
            if(!persistent(p).getBoolean("solar5")&&(BossRites.bits(p,16)&511)==511)BossRites.grant(p,8);
            else say(p,"Bốn Vọng âm đã về. Khảo sát vòng đá quanh ngai cũ.");
        }
    }
    // A shared opening during each keeper fight. Only registered participants may trigger it.
    static void resonance(Mob m,ServerLevel l){
        int i=Threat.chapter(m);
        if(i<0||i>8||!m.getTags().contains("keeper"+i)||!m.isAlive())return;
        var d=persistent(m);
        if(!d.contains("v5origin"))d.putLong("v5origin",m.blockPosition().asLong());
        int t=m.tickCount%360;
        if(t<120||t>300||d.getLong("v5until")>l.getGameTime())return;
        int round=m.tickCount/360;
        if(!d.contains("ringPos")||d.getInt("ringRound")!=round){
            var origin=BlockPos.of(d.getLong("v5origin"));
            var point=origin;
            outer:for(int radius:new int[]{17,14,11,8,5})for(int turn:new int[]{0,1,-1,2,-2,3,-3,4}){
                double angle=(i+round*3+turn)*Math.PI/4;
                var at=origin.offset((int)Math.round(radius*Math.cos(angle)),0,(int)Math.round(radius*Math.sin(angle)));
                if(Courts.walkable(l,at)&&Courts.inside(m,at.getCenter())){point=at;break outer;}
            }
            d.putLong("ringPos",point.asLong());d.putInt("ringRound",round);
        }
        var c=BlockPos.of(d.getLong("ringPos"));
        for(int a=0;a<12;a++)l.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,c.getX()+.5+2*Math.cos(a*Math.PI/6),c.getY()+.35,c.getZ()+.5+2*Math.sin(a*Math.PI/6),1,0,.1,0,0);
        for(var q:l.players())if(Threat.active(q)&&d.getBoolean("in"+q.getUUID())&&q.blockPosition().closerThan(c,3)){
            d.putLong("v5until",l.getGameTime()+200);
            m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,120,1));
            q.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,120,0));
            hud(q,"Cộng hưởng","✦ 6 giây");break;
        }
    }
    static void death(ServerPlayer p){
        int s=stage(p),i=s/10;
        if(s<0||s>80||s!=80&&s%10<8)return;
        var l=p.serverLevel();
        if(!Courts.inCourt(p,i))return;
        int x=i==7?1600:0;
        if(!Courts.enrolled(p,i)||owed(l,p.getStringUUID()).get()>0||Courts.survivor(p,i))return;
        pending.remove(s);
        if(s%10==8||s==80&&!persistent(p).getBoolean("solar5"))return;
        var box=new AABB(x-105,l.getMinBuildHeight(),-192,x+105,l.getMaxBuildHeight(),i==8?84:32);

        for(Entity e:l.getEntities(p,box,t->true)){
            var tags=e.getTags();
            if(tags.contains("keeper"+i)||tags.contains("keyboss"+i)){
                persistent(e).remove("in"+p.getUUID());
                persistent(e).remove("hit"+p.getUUID());
            }

            if(tags.contains("keeper"+i)||tags.contains("keyboss"+i)||tags.contains("cohort"+i)
                ||tags.contains("lane"+i)||tags.contains("hot"+i)
                ||tags.contains("sol_trial")&&persistent(e).getInt("stage")==i*10+8
                ||tags.contains("sol_sentry")&&persistent(e).getInt("trial5")==i+1)e.discard();
        }
        say(p,"Ấn vẫn mở. Chạm lại trụ để tái đấu.");
    }
}
