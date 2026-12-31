package sol;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import sol.magic.CineTimeline;
import sol.magic.SolMagicNet.*;
import sol.magic.SolMagicRegistry;
import static net.minecraft.commands.Commands.*;
import static com.mojang.brigadier.arguments.IntegerArgumentType.*;

/** Bracket Sol.tick (NORMAL). Never infer evolution merely from a login or a form sync. */
@EventBusSubscriber(modid="solrpg")
public final class RaceEvolveEvents {
    private record Attempt(int race,int tier,int epoch){}
    private static final Map<ServerPlayer,Attempt> pending=new WeakHashMap<>();
    private static final Map<ServerPlayer,Integer> reels=new WeakHashMap<>();
    private static int read(ServerPlayer p,String name){
        var b=p.getScoreboard();
        var obj=b.getObjective(name);
        var score=obj==null?null:b.getPlayerScoreInfo(p,obj);
        return score==null?0:score.value();
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void before(PlayerTickEvent.Post ev){
        if(!(ev.getEntity() instanceof ServerPlayer p))return;
        pending.remove(p);
        int choice=read(p,"choice");
        if(choice<=0||choice%100!=41||!p.isAlive())return;
        int race=read(p,"race"),epoch=read(p,"epoch");
        if(race<1||race>9||choice/100!=epoch+1)return;
        if(read(p,"combat")>0){
            Sol.score(p,"choice").set(0);
            return;
        }
        int tier=Math.max(1,read(p,"lineage"+race));
        if(tier<3)pending.put(p,new Attempt(race,tier,epoch));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void after(PlayerTickEvent.Post ev){
        if(!(ev.getEntity() instanceof ServerPlayer p))return;
        var a=pending.remove(p);
        if(a!=null&&read(p,"race")==a.race&&read(p,"epoch")==a.epoch+1&&read(p,"lineage"+a.race)==a.tier+1){
            reels.remove(p);
            long seed=p.getRandom().nextLong();
            PacketDistributor.sendToPlayer(p,new RaceEvolveFxPayload(p.getId(),a.race,a.tier+1,seed,true,false));
            PacketDistributor.sendToPlayersNear(p.serverLevel(),p,p.getX(),p.getY(),p.getZ(),48,
                new RaceEvolveFxPayload(p.getId(),a.race,a.tier+1,seed,false,false));
        }
        var start=reels.get(p);
        if(start==null)return;
        int t=p.tickCount-start;
        if(t<0)return;
        if(t>=40*160||!p.isAlive()||read(p,"combat")>0||!p.hasPermissions(2)){reels.remove(p);return;}
        if(t%160!=0)return;
        int i=t/160;
        if(i<22){
            var powers=SolMagicRegistry.allPowers();
            if(i<powers.size())PacketDistributor.sendToPlayer(p,new AwakenFxPayload(p.getId(),powers.get(i).id(),1967L,true));
        }else preview(p,1+(i-22)/2,2+i%2);
    }
    private static int preview(ServerPlayer p,int race,int tier){
        if(!CineTimeline.valid(race,tier))return 0;
        PacketDistributor.sendToPlayer(p,new RaceEvolveFxPayload(p.getId(),race,tier,1967L,true,true));
        return 1;
    }
    @SubscribeEvent
    public static void commands(RegisterCommandsEvent ev){
        ev.getDispatcher().register(literal("sol")
            .then(literal("evolvefx").requires(s->s.hasPermission(2))
                .then(argument("race",integer(1,9)).then(argument("tier",integer(2,3))
                    .executes(c->preview(c.getSource().getPlayerOrException(),getInteger(c,"race"),getInteger(c,"tier"))))))
            .then(literal("cine40").requires(s->s.hasPermission(2))
                .executes(c->{var p=c.getSource().getPlayerOrException();reels.put(p,p.tickCount+1);return 1;})
                .then(literal("stop").executes(c->{reels.remove(c.getSource().getPlayerOrException());return 1;}))));
    }
}
