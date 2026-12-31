package sol;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import sol.magic.SolPlayerMagic;
import static sol.Conquest.persistent;

public final class SoulProgress {
    private static final Map<Mob,Encounter> live=new WeakHashMap<>();
    private record Entry(java.lang.ref.WeakReference<Mob> boss,int until){}
    private static final Map<ServerPlayer,Entry> active=new WeakHashMap<>();
    static void enroll(Mob m,ServerPlayer p){
        if(!campaign(m))return;
        var entry=active.get(p);
        if(entry==null||entry.boss().get()!=m||entry.until()<=p.tickCount)
            active.put(p,new Entry(new java.lang.ref.WeakReference<>(m),p.tickCount+2));
    }
    public static boolean budgeted(ServerPlayer p){
        var e=active.get(p);
        return e!=null&&p.tickCount<=e.until()&&e.boss().get()!=null;
    }
    public static void assist(ServerPlayer p,ServerPlayer ally){
        if(!budgeted(p)||!budgeted(ally)||p==ally)return;
        Mob m=active.get(p).boss().get();
        if(m==null||active.get(ally).boss().get()!=m||!SoulFight.member(m,ally))return;
        var r=record(m,p);
        if(r!=null&&p.tickCount>=r.nextAid){r.nextAid=p.tickCount+40;action(m,p,5);}
    }
    static class Encounter {
        long start;
        Map<UUID,Record> records=new HashMap<>();
        Encounter(long t){start=t;}
    }
    static class Record {
        int dodge,guard,breaks,weak,objectives,paid,nextAid;
        double damage,physical;
        boolean pressure;
        String power;
    }
    static void start(Mob m,long t){live.computeIfAbsent(m,k->new Encounter(t));}
    public static boolean campaign(Mob m){
        return BossCombat.custom(m)&&persistent(m).contains("ritualStep")&&!persistent(m).getBoolean("rematch");
    }
    private static Record record(Mob m,ServerPlayer p){
        if(!campaign(m)||!SoulFight.member(m,p))return null;
        enroll(m,p);
        start(m,m.level().getGameTime());
        var r=live.get(m).records.computeIfAbsent(p.getUUID(),k->new Record());
        if(r.power==null)r.power=SolPlayerMagic.getPowerId(p);
        return r;
    }
    public static void damage(Mob m,ServerPlayer p,float amount){
        var r=record(m,p);
        if(r==null)return;
        r.damage+=amount*Math.max(1,persistent(m).getInt("party19"))/m.getMaxHealth();
        settle(m,p,r,false);
    }
    public static void action(Mob m,ServerPlayer p,int kind){
        var r=record(m,p);
        if(r==null)return;
        switch(kind){
            case 1 -> r.dodge++;
            case 2 -> {r.guard++;r.pressure=true;}
            case 3 -> r.breaks++;
            case 4 -> r.weak++;
            case 5 -> r.objectives++;
        }
        settle(m,p,r,false);
    }
    public static void physical(Mob m,ServerPlayer p,float amount){
        var r=record(m,p);
        if(r!=null)r.physical+=amount/m.getMaxHealth();
    }
    public static void pressure(Mob m,ServerPlayer p,float amount){
        var r=record(m,p);if(r!=null)r.pressure=true;
    }
    static void broken(Mob m){
        var e=live.get(m);if(e==null)return;
        for(var p:m.getServer().getPlayerList().getPlayers()){
            var r=e.records.get(p.getUUID());
            if(r!=null&&r.pressure){r.pressure=false;action(m,p,3);}
        }
    }
    private static void settle(Mob m,ServerPlayer p,Record r,boolean won){
        if(persistent(p).getCompound("PlayerPersisted").getBoolean("v2win_"+persistent(m).getString("art")))return;
        if(!SolPlayerMagic.hasPower(p)||!Objects.equals(r.power,SolPlayerMagic.getPowerId(p)))return;
        String id=persistent(m).getString("art");
        int pool=switch(SoulScale.rank(id)){case 5->150;case 4->80;default->40;};
        int due=SoulBudget.points(pool,r.damage,r.dodge+r.guard,r.breaks,r.weak,r.objectives,won);
        var data=persistent(p);
        var book=data.getCompound("PlayerPersisted");
        String key="v2paid_"+id;
        int delta=due-book.getInt(key);
        if(delta<=0)return;
        book.putInt(key,due);
        data.put("PlayerPersisted",book);
        r.paid+=SolPlayerMagic.encounterAward(p,delta);
    }
    public static void victory(Mob m){
        var e=live.remove(m);
        if(e==null||!campaign(m))return;
        var d=persistent(m);
        String id=d.getString("art");
        for(var p:m.getServer().getPlayerList().getPlayers()){
            var r=e.records.get(p.getUUID());
            if(r==null||!Threat.active(p)||p.level()!=m.level()||!d.getBoolean("in"+p.getUUID())||p.distanceToSqr(m)>96*96)continue;
            if(r.physical<.05&&r.damage<.05&&r.objectives+r.dodge+r.guard+r.breaks+r.weak==0)continue;
            var data=persistent(p);
            var book=data.getCompound("PlayerPersisted");
            if(book.getBoolean("v2win_"+id))continue;
            settle(m,p,r,true);
            Sol.killXp(p,m);
            book=data.getCompound("PlayerPersisted");
            book.putBoolean("v2win_"+id,true);
            data.put("PlayerPersisted",book);
            int chapter=BossBalance.chapterOf(id);
            int xp=switch(SoulScale.rank(id)){
                case 5 -> CampaignXp.BOSS[chapter];
                case 4 -> CampaignXp.GUARD[chapter];
                default -> chapter==8?0:(int)Math.round(CampaignXp.BOSS[chapter]*.25);
            };
            long sec=(m.level().getGameTime()-e.start)/20;
            BossCombat.send(p,"@boss|victory|",new String[]{m.getName().getString(),
                String.format(Locale.ROOT,"%02d:%02d",sec/60,sec%60)+"   •   RPG cơ bản "+xp+"   •   +"+r.paid+" Mastery",
                "Né chuẩn "+r.dodge+"   ·   Đỡ chuẩn "+r.guard+"   ·   Phá thế "+r.breaks,
                "Điểm yếu "+r.weak+"   ·   Cơ chế "+r.objectives});
        }
    }
}
