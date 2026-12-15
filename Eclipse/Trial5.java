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
    static final String[][] rooms={
        {"Khuôn đồng","Bánh răng"},{"Ống nén","Van xả"},{"Quân kỳ","Đội hình"},
        {"Mạch thu lôi","Nhịp sét"},{"Kim bóng","Quỹ đạo"},{"Gương băng","Lăng kính"},
        {"Bể chứa","Cửa triều"},{"Rễ cổ","Nhựa sống","Mạch ký sinh"}
    };
    static final int[] initial={0,0,0,2,9,0,0,0};
    static final String[] signs={"◆","●","▲"};
    static final String[] echoes={"Lò và van","Cờ và sét","Sao và gương","Triều và rễ"};
    static final int[][] sun={{-32,75,-13},{33,75,-28},{-38,69,-43},{47,75,-8}};
    static String key(int i){return "trial5_"+i;}
    static int random(ServerPlayer p,int i){
        var d=persistent(p);String k=key(i)+"seed";
        if(!d.contains(k))d.putInt(k,p.getRandom().nextInt(6));
        return d.getInt(k);
    }
    static int digit(int seed,int n){return Math.floorMod(seed%3+(seed<3?1:-1)*n,3);}
    static void hud(ServerPlayer p,String name,String clue){
        p.displayClientMessage(Component.literal("§6✦ §f"+name+" §8│ §e"+clue),true);
    }
    // Inputs are the three physical consoles, ordered west to east. The last phase uses the existing machine.
    static boolean operate(ServerPlayer p,int i,int j){
        var d=persistent(p);String k=key(i);
        int r=d.getInt(k),v=d.getInt(k+"v"),seed=random(p,i);
        if(r>=rooms[i].length)return false;
        String title=rooms[i][r]+" "+(r+1)+"/"+(rooms[i].length+1);
        boolean intro=!d.contains(k+"v"),done=false;
        String clue;
        int a=digit(seed,r),b=digit(seed,r+1),c=digit(seed,r+2);
        if(i==1||i==6){
            int target=4+a+2*r;
            int[] change=i==1?new int[]{3,-2,1}:new int[]{5,-3,-1};
            if(!intro)v=Math.clamp(v+change[j],0,10);
            done=v==target;
            clue=(i==1?"+3   −2   +1":"+5   −3   −1")+"    "+v+" / "+target;
        }else if(i==3&&r==0||i==7&&r==2){
            int target=1+seed;
            if(!intro)v^=new int[]{3,7,6}[j];
            done=v==target;
            clue="011  111  110    "+bits(v)+" → "+bits(target);
        }else if(i==4||i==5||i==0&&r==1){
            int goal=1+seed;
            if(!intro)v=Math.floorMod(v+new int[]{1,3,-1}[j],8);
            done=v==goal;
            clue="+45°  +135°  −45°    "+v*45+"° → "+goal*45+"°";
        }else{
            int[] order=r==0?new int[]{a,b,c}:new int[]{c,a,b,a};
            if(!intro)v=j==order[v]?v+1:0;
            done=v==order.length;
            StringBuilder text=new StringBuilder("◆  ●  ▲    ");
            for(int n=0;n<order.length;n++)text.append(n<v?"§a":"§e").append(signs[order[n]]).append(" ");
            clue=text.toString();
        }
        // Show the evolving instrument over the console without changing collision blocks.
        var l=p.serverLevel();
        int x=i==7?1600:0,y=Routes.y[i]+3;
        for(int t=0;t<24;t++){
            double angle5=t*Math.PI/12, u=t/23.0;
            double dx=0,dy=0;
            switch(i){
                case 0 -> {dx=Math.cos(angle5)*(2+t%2*.35);dy=Math.sin(angle5)*(2+t%2*.35);}
                case 1 -> {dx=(t/8-1)*3;dy=(t%8)*.14*(1+v);}
                case 2 -> {dx=(t/8-1)*3;dy=t%8<=v*2?2:0;}
                case 3 -> {dx=u*18-9;dy=((v>>(t/8))&1)*2+p.getRandom().nextDouble()*.35;}
                case 4 -> {dx=5*Math.cos(angle5);dy=2*Math.sin(angle5+v*Math.PI/4);}
                case 5 -> {dx=u*8-4;dy=Math.abs(dx)*Math.cos(v*Math.PI/4);}
                case 6 -> {dx=u*12-6;dy=v*.35+Math.sin(angle5)*.22;}
                case 7 -> {dx=(t%2==0?1:-1)*u*5;dy=u*(v+1);}
            }
            l.sendParticles(p,done?net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER:net.minecraft.core.particles.ParticleTypes.END_ROD,false,x+.5+dx,y+dy,-60.5,2,.05,.05,.05,0);
        }
        if(done){
            d.putInt(k,r+1);d.remove(k+"v");
            hud(p,title,r+1==rooms[i].length?"✓ Chạm lại để vận hành cơ quan chính":"✓ "+rooms[i][r+1]);
            Sol.cmd(p,"playsound minecraft:block.amethyst_block.chime master @s ~ ~ ~ 0.8 1.4");
        }else{
            d.putInt(k+"v",v);hud(p,title,clue);
        }
        return true;
    }
    static String bits(int x){return Integer.toBinaryString(8+x).substring(1);}
    static boolean sunReady(ServerPlayer p){
        var d=persistent(p);int mask=d.getInt(key(8));
        if(mask==15){
            if(d.getBoolean("solar5"))return true;
            hud(p,"Hồi chuông","Ba bệ ở X 0 · Z 58");
            return false;
        }
        int j=Integer.numberOfTrailingZeros(15^mask);
        hud(p,echoes[j],"X "+sun[j][0]+"   Z "+sun[j][2]);
        return false;
    }
    static void sunDial(ServerPlayer p,int j){
        var d=persistent(p);
        if(d.getInt(key(8))!=15){sunReady(p);return;}
        if(d.getBoolean("solar5")){hud(p,"Đã nối chuông","Đến trụ phía bắc");return;}
        int n=d.getInt("sunIndex"),seed=random(p,8);
        StringBuilder signs5=new StringBuilder();
        for(int k=0;k<4;k++)signs5.append(signs[digit(seed,k*k+k/2)]).append(" ");
        if(!d.contains("sunIndex")){d.putInt("sunIndex",0);hud(p,"Đọc ngược",signs5.toString());return;}
        int k=3-n;
        n=j==digit(seed,k*k+k/2)?n+1:0;
        d.putInt("sunIndex",n);
        if(n==4){d.putBoolean("solar5",true);hud(p,"Đã nối chuông","Đến trụ phía bắc");}
        else hud(p,"Đọc ngược "+n+"/4",signs5.toString());
    }
    static void echo(ServerPlayer p,int j){
        if(stage(p)!=80||!p.level().dimension().location().toString().equals("sol:nhat"))return;
        var d=persistent(p);int mask=d.getInt(key(8));
        if((mask&1<<j)!=0)return;
        d.putInt(key(8),mask|1<<j);
        if(sunReady(p))hud(p,"Bốn Vọng âm","Đến trụ phía bắc");
    }
    static void useWing(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!p.level().dimension().location().toString().equals("sol:arc8")
            ||e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND||stage(p)!=80)return;
        var b=e.getPos();
        int r=(b.getZ()==174?2:0)+(b.getX()>272?1:0);
        int x=r%2==0?72:472,z=r<2?366:174;
        if(b.getY()!=81||b.getZ()!=z||Math.abs(b.getX()-x)>3||(b.getX()-x)%3!=0)return;
        e.setCanceled(true);
        String tag="fragment8_"+r;
        for(int k=0;k<r;k++)if(!p.getTags().contains("fragment8_"+k))return;
        if(p.getTags().contains(tag)){hud(p,echoes[r],"✓");return;}
        int j=(b.getX()-x)/3+1,seed=random(p,8);
        String k="wing5_"+r;
        var d=persistent(p);
        int v=d.getInt(k);
        boolean start=!d.contains(k);
        String clue;
        int target=4+seed;
        if(r==0||r==3){
            if(!start)v=Math.clamp(v+(r==0?new int[]{3,-2,1}:new int[]{5,-3,-1})[j],0,10);
            clue=(r==0?"+3 −2 +1":"+5 −3 −1")+"   "+v+" / "+target;
        }else if(r==1){
            if(!start)v^=new int[]{3,7,6}[j];
            target=1+seed;clue="011 111 110   "+bits(v)+" → "+bits(target);
        }else{
            if(!start)v=Math.floorMod(v+new int[]{1,3,-1}[j],8);
            target=1+seed;clue="+45° +135° −45°   "+v*45+"° → "+target*45+"°";
        }
        d.putInt(k,v);
        if(v==target){
            p.addTag(tag);Sol.cmd(p,"playsound minecraft:block.bell.use master @s");
            hud(p,echoes[r],"✓");
        }else hud(p,echoes[r],clue);
    }
    // A shared opening during each keeper fight. Only registered participants may trigger it.
    static void resonance(Mob m,ServerLevel l){
        int i=Threat.chapter(m);
        if(i<0||i>8||!m.getTags().contains("keeper"+i)||!m.isAlive())return;
        var d=persistent(m);
        if(!d.contains("v5origin"))d.putLong("v5origin",m.blockPosition().asLong());
        int t=m.tickCount%360;
        if(t<120||t>300||d.getLong("v5until")>l.getGameTime())return;
        double angle=(i+m.tickCount/360)*Math.PI/4;
        var c=BlockPos.of(d.getLong("v5origin")).offset((int)Math.round(9*Math.cos(angle)),0,(int)Math.round(9*Math.sin(angle)));
        for(int a=0;a<12;a++)l.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,c.getX()+.5+2*Math.cos(a*Math.PI/6),c.getY()+.35,c.getZ()+.5+2*Math.sin(a*Math.PI/6),1,0,.1,0,0);
        for(var q:l.players())if(Threat.active(q)&&d.getBoolean("in"+q.getUUID())&&q.blockPosition().closerThan(c,3)){
            d.putLong("v5until",l.getGameTime()+200);
            m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,120,1));
            q.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,120,0));
            hud(q,"Cộng hưởng","✦ 6 giây");break;
        }
    }
    static boolean waiting(ServerPlayer p,int i){
        if(i<0||i>8||p.getScoreboard().getObjective("retry5")==null||Sol.score(p,"retry5").get()!=i+1)return false;
        for(var q:p.server.getPlayerList().getPlayers())if(q!=p&&Threat.active(q)&&stage(q)/10==i
            &&(q.level().dimension().location().toString().equals("sol:arc"+i)||q.getTags().contains("arc_done"+i))){
            hud(p,"Đã bị loại","Đợi đồng đội kết thúc lượt");return true;
        }
        Sol.score(p,"retry5").set(0);return false;
    }
    static void death(ServerPlayer p){
        int s=stage(p),i=s/10;
        if(s<0||s>80||s!=80&&s%10<8)return;
        var l=p.serverLevel();
        boolean gallery=l.dimension().location().toString().equals("sol:arc"+i);
        if(!gallery&&(i==8?!l.dimension().location().toString().equals("sol:nhat"):!Routes.same(l,i)))return;
        int x=i==7?1600:0;
        if(!gallery&&(Math.abs(p.getX()-x)>105||p.getZ()<-192||p.getZ()>(i==8?84:32)))return;
        if(!gallery&&s==80&&!p.getTags().contains("arc_done8")&&!persistent(p).contains(key(8))&&!p.getTags().contains("seal8")&&!pending.containsKey(s))return;
        pending.remove(s,p.getUUID());
        owed(l,p.getStringUUID()).set(0);
        String k=key(i);
        var d=persistent(p);
        for(int n=0;n<4;n++)d.remove("wing5_"+n);
        d.remove("solar5");d.remove("sunIndex");
        d.remove(k);d.remove(k+"v");d.remove(k+"seed");
        p.removeTag("arc_done"+i);
        for(int n=0;n<5;n++)p.removeTag("fragment"+i+"_"+n);
        p.removeTag("seal"+i);p.removeTag("sol_begin");p.removeTag("sol_cast");
        for(int j=0;j<3;j++){p.removeTag(lock(i,true,j));p.removeTag("sol_device"+i+"_"+j);}
        if(i<8){
            Sol.score(p,"td").set(i*10+8);
            Sol.score(p,"dial").set(initial[i]);
        }
        boolean liveTeam=p.server.getPlayerList().getPlayers().stream().anyMatch(q->q!=p&&Threat.active(q)
            &&(stage(q)==s||i<8&&stage(q)==10*i+9)
            &&(q.level().dimension().location().toString().equals("sol:arc"+i)||q.getTags().contains("arc_done"+i)));
        if(!liveTeam)Sol.cmd(p,"scoreboard players add #run5_"+i+" td 1");
        else Sol.cmd(p,"scoreboard players set @s retry5 "+(i+1));
        if(gallery)return;
        var box=new AABB(x-105,l.getMinBuildHeight(),-192,x+105,l.getMaxBuildHeight(),i==8?84:32);
        boolean others=l.players().stream().anyMatch(q->q!=p&&q.isAlive()&&Threat.active(q)&&stage(q)==s&&box.contains(q.position()));
        for(Entity e:l.getEntities(p,box,t->true)){
            var tags=e.getTags();
            if(tags.contains("keeper"+i)||tags.contains("keyboss"+i)){
                persistent(e).remove("in"+p.getUUID());
                persistent(e).remove("hit"+p.getUUID());
            }
            if(others)continue;
            if(tags.contains("keeper"+i)||tags.contains("keyboss"+i)||tags.contains("cohort"+i)
                ||tags.contains("lane"+i)||tags.contains("hot"+i)
                ||tags.contains("sol_trial")&&persistent(e).getInt("stage")==i*10+8
                ||tags.contains("sol_sentry")&&persistent(e).getInt("trial5")==i+1)e.discard();
        }
        if(!others&&i<8)Sol.cmd(p,"function sol:device/"+i+"_"+initial[i]);
        p.sendSystemMessage(Component.literal("§6Phong ấn đã khép. §fGiải lại thử thách để gọi Chủ Điện."));
    }
}
