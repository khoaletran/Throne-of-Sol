package sol;

import java.util.*;
import static sol.EclipseHud.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid="solrpg",value=Dist.CLIENT)
public final class BossReviveHud {
    private record Member(int id,String name,int phase,int ticks,int hp,int max,int shield,int distance,int total,int assist){}
    private static final List<Member> members=new ArrayList<>();
    private static int phase,left,duration,progress,view,assist;
    private static boolean a,d;
    private static String holding="";
    private static CameraType previous;
    private static float yaw,pitch;
    public static boolean watching(){return phase==2;}
    static boolean busy(){return phase!=0;}
    public static void orbit(double dx,double dy){
        yaw+=(float)dx*.15f;pitch=Math.clamp(pitch+(float)dy*.15f,-80f,80f);
    }
    public static float yaw(){return yaw;}
    public static float pitch(){return pitch;}
    private static int num(String s){return Integer.parseInt(s);}
    static void accept(String data){
        if(data==null)return;
        var v=data.split("[|]");
        if(v.length<7)return;
        try{
            if(phase!=num(v[1])||view!=num(v[5])){yaw=0;pitch=0;}
            phase=num(v[1]);left=num(v[2]);duration=num(v[3]);progress=num(v[4]);view=num(v[5]);assist=num(v[6]);
            members.clear();
            for(int i=7;i<v.length;i++){
                var r=v[i].split(",");
                if(r.length>=8)members.add(new Member(num(r[0]),r[1],num(r[2]),num(r[3]),num(r[4]),num(r[5]),num(r[6]),num(r[7]),r.length>8?num(r[8]):400,r.length>9?num(r[9]):0));
            }
        }catch(NumberFormatException ignored){}
    }
    private static void send(String s){PacketDistributor.sendToServer(new Sol.Train("revive:"+s));}
    private static boolean key(Minecraft m,int key){
        return m.screen==null&&GLFW.glfwGetKey(m.getWindow().getWindow(),key)==GLFW.GLFW_PRESS;
    }
    private static Member focus(Minecraft m){
        if(m.hitResult instanceof EntityHitResult hit)
            for(var q:members)if(q.phase==1&&q.id==hit.getEntity().getId()&&q.distance<=3)return q;
        return null;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var m=Minecraft.getInstance();
        if(m.player==null){
            phase=progress=0;members.clear();holding="";a=d=false;
        }
        if(watching()){
            if(previous==null)previous=m.options.getCameraType();
            m.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            boolean prev=key(m,GLFW.GLFW_KEY_A),next=key(m,GLFW.GLFW_KEY_D);
            if(prev&&!a)send("prev");
            if(next&&!d)send("next");
            a=prev;d=next;
        }else if(previous!=null){
            m.options.setCameraType(previous);previous=null;a=d=false;
        }
        if(m.player==null)return;
        if(phase==1)m.player.setPose(net.minecraft.world.entity.Pose.SWIMMING);
        var q=focus(m);
        String action="";
        if(phase==1&&key(m,GLFW.GLFW_KEY_G))action="give";
        if(!busy()&&m.screen==null&&q!=null&&m.options.keyUse.isDown())action="save:"+q.id;
        if(!action.equals(holding)||!action.isEmpty()&&m.player.tickCount%3==0)send(action.isEmpty()?"stop":action);
        holding=action;
        if(phase==1&&m.player.tickCount%24==0)m.player.playSound(net.minecraft.sounds.SoundEvents.WARDEN_HEARTBEAT,.45f,1);
    }
    @SubscribeEvent public static void click(InputEvent.InteractionKeyMappingTriggered e){
        if(busy()||e.isUseItem()&&focus(Minecraft.getInstance())!=null){e.setCanceled(true);e.setSwingHand(false);}
    }
    private static String tr(String k,Object...args){return I18n.get("solrpg.revive."+k,args);}
    private static final int EMBER=0xffff8950, JADE=0xff71dfba, SAGE=0xff87df71, ASH=0xffafa7ae;
    private static void frame(GuiGraphics g,int x,int y,int w,int h,int edge){
        cut(g,x,y,w,h,DARK);
        cut(g,x+1,y+1,w-2,h-2,edge);
        cut(g,x+2,y+2,w-4,h-4,0xff1d1719);
        box(g,x+4,y+2,w-8,1,0xff493529);
    }
    private static void gaugeLine(GuiGraphics g,int x,int y,int w,int value,int max,int color){
        int n=Math.clamp(w*value/Math.max(1,max),0,w);
        cut(g,x-2,y-2,w+4,8,DARK);
        box(g,x,y,w,4,0xff423136);
        if(n<=0)return;
        box(g,x,y,n,4,color);
        box(g,x,y,n,1,0x66fff6ce);
        box(g,x,y+2,n,1,0x40000000);
        box(g,x,y+3,n,1,0x80000000);
        box(g,x+n-1,y,1,3,IVORY);
    }
    private static void badge(GuiGraphics g,int x,int y,int color,int status){
        disc(g,x,y,8,DARK);disc(g,x,y,7,BRASS);disc(g,x,y,6,0xff221c1a);
        if(status==1)glyph(g,x-3,y-3,color,28,28,127,127,127,28,28);
        else if(status==2)glyph(g,x-3,y-3,color,127,34,20,8,20,62,127);
        else if(status<0)glyph(g,x-3,y-3,color,0,0,0,62,0,0,0);
        else glyph(g,x-3,y-3,color,54,127,127,62,28,8);
    }
    private static void marker(GuiGraphics g,Minecraft m,Member q){
        if(q.phase!=1||m.level==null||!(m.level.getEntity(q.id) instanceof net.minecraft.world.entity.player.Player ally))return;
        if(g.guiWidth()<86||g.guiHeight()<34)return;
        var delta=ally.position().add(0,ally.getBbHeight()+.7,0).subtract(m.gameRenderer.getMainCamera().getPosition());
        var v=NpcScreen.projection.transform(new org.joml.Vector4f((float)delta.x,(float)delta.y,(float)delta.z,1));
        if(v.w<=0)return;
        int px=Math.clamp(Math.round(g.guiWidth()*.5f*(1+v.x/v.w)),42,g.guiWidth()-42);
        int py=Math.clamp(Math.round(g.guiHeight()*.5f*(1-v.y/v.w)),12,g.guiHeight()-20);
        int tint=q.assist>0?JADE:EMBER;
        String line=q.distance+"m · "+((q.ticks+19)/20)+"s";
        int width=m.font.width(line);
        frame(g,px-width/2-6,py-8,width+20,16,BRASS);
        badge(g,px-width/2-5,py,tint,1);
        g.drawString(m.font,line,px-width/2+6,py-4,tint);
    }
    private static net.minecraft.client.multiplayer.PlayerInfo findPlayerInfo(Minecraft m, String name) {
        if (m.getConnection() == null || name == null || name.isEmpty()) return null;
        for (var info : m.getConnection().getOnlinePlayers()) {
            if (name.equalsIgnoreCase(info.getProfile().getName())) return info;
        }
        return null;
    }

    private static boolean inCombat(Minecraft m) {
        if (m.player == null) return false;
        if (net.neoforged.fml.ModList.get().isLoaded("epicfight") && EpicFightClientCompat.inBattleMode(m.player)) return true;
        return m.player.getLastHurtByMob() != null || m.player.hurtTime > 0;
    }

    private static float partyTopPx(int w, int h, boolean compact, boolean watching) {
        if (watching) return 12f;
        float hudScale = (compact || w < 430 || h < 275) ? 0.75f : 1.0f;
        return Math.min(h * 0.58f, 182f * hudScale);
    }

    static float partyScale(int w, int h, int count, boolean compact, boolean watching) {
        float scale = Math.clamp(Math.min(w / 640f, h / 360f), 0.52f, 1.0f);
        if (compact) scale = Math.min(scale, 0.80f);
        int hotbarLeft = w / 2 - 91;
        if (hotbarLeft > 84) {
            float byHotbar = (hotbarLeft - 14f) / 146f;
            scale = Math.min(scale, Math.max(0.52f, byHotbar));
        }
        float topPx = partyTopPx(w, h, compact, watching);
        float availH = Math.max(24f, h - 8f - topPx);
        float needed = Math.max(1, count) * 24f;
        if (needed * scale > availH) {
            scale = Math.max(0.50f, availH / needed);
        }
        return Math.clamp(scale, 0.50f, 1.0f);
    }

    private static void party(GuiGraphics g,Minecraft m){
        var f=m.font;
        int w=g.guiWidth(),h=g.guiHeight();
        int count=members.size();
        boolean watch=watching();
        float scale=partyScale(w,h,count,Panel.compact,watch);
        g.pose().pushPose();g.pose().scale(scale,scale,1);
        int cardW=136,cardH=22,x=10;
        int bottomY=(int)((h-8f)/scale);
        int topLimit=(int)(partyTopPx(w,h,Panel.compact,watch)/scale);
        int stride=Math.clamp((bottomY-topLimit)/Math.max(1,count),20,25);
        for(int idx=0;idx<count;idx++){
            var q=members.get(idx);
            int row=bottomY-cardH-idx*stride;
            if(row<topLimit)break;
            int color=q.assist>0?JADE:q.phase<0?ASH:q.phase==1?EMBER:q.phase==2?ASH:q.shield>0?GOLD:q.hp*4<q.max?0xffff6655:SAGE;
            boolean selected=watch&&q.id==view;
            String right=q.phase<0?tr("offline"):q.phase==0?q.hp+"/"+q.max:((q.ticks+19)/20)+"s";
            int rightWidth=f.width(right);
            cut(g,x-1,row-1,cardW+2,cardH+2,DARK);
            cut(g,x,row,cardW,cardH,selected?0xff4c371d:0xdc161318);
            box(g,x+2,row,cardW-4,1,selected?GOLD:q.phase==1?EMBER:BRASS);
            var info=findPlayerInfo(m,q.name);
            if(info!=null){
                box(g,x+2,row+2,18,18,color);
                net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g,info.getSkin(),x+3,row+3,16);
            }else{
                badge(g,x+11,row+11,color,q.phase);
            }
            int tx=x+23,barW=cardW-28;
            g.drawString(f,f.plainSubstrByWidth(q.name,barW-rightWidth-4),tx,row+3,selected?GOLD:IVORY);
            g.drawString(f,right,x+cardW-5-rightWidth,row+3,color);
            int n=q.assist>0?q.assist:q.phase==0?q.hp:q.ticks;
            int max=q.assist>0?80:q.phase==0?q.max:q.phase==2?q.total:400;
            gaugeLine(g,tx,row+14,barW,n,max,color);
            if(selected)Choice.gem(g,x+cardW+2,row+11,GOLD);
        }
        g.pose().popPose();
    }
    private static void prompt(GuiGraphics g,Minecraft m,int center,int y,String label,int value,int max,int color){
        int width=m.font.width(label)+20;
        frame(g,center-width/2,y,width,value>0?23:16,BRASS);
        g.drawCenteredString(m.font,label,center,y+4,color);
        if(value>0)gaugeLine(g,center-width/2+8,y+15,width-16,value,max,color);
    }
    private static void banner(GuiGraphics g,Minecraft m){
        int w=g.guiWidth(),h=g.guiHeight(),x=w/2,y=h-95;
        var f=m.font;
        int color=watching()?GOLD:assist>0?JADE:EMBER;
        if(!watching()){
            g.fillGradient(0,0,w,h/4,0x8a731920,0x00120000);
            g.fillGradient(0,h*3/4,w,h,0x00120000,0x94661922);
        }
        frame(g,x-109,y,218,45,BRASS);
        box(g,x-100,y+1,200,1,color);
        Choice.gem(g,x-100,y+1,color);Choice.gem(g,x+99,y+1,color);
        String title=tr(watching()?"dead":"down");
        int tw=f.width(title)+34;
        frame(g,x-tw/2,y-9,tw,16,BRASS);
        Choice.gem(g,x-tw/2+8,y-1,color);Choice.gem(g,x+tw/2-8,y-1,color);
        g.drawCenteredString(f,title,x,y-5,color);
        int cx=x-84,cy=y+23;
        disc(g,cx,cy,17,DARK);disc(g,cx,cy,16,BRASS);disc(g,cx,cy,15,color);
        disc(g,cx,cy,14,DARK);disc(g,cx,cy,12,0xff241c19);
        glyph(g,cx-3,cy-12,color,8,42,28,127);
        g.pose().pushPose();g.pose().translate(cx,cy-5,0);g.pose().scale(1.35f,1.35f,1);
        g.drawCenteredString(f,""+Math.max(0,(left+19)/20),0,0,IVORY);g.pose().popPose();
        Choice.gem(g,cx,cy+11,color);
        int mid=x+18;
        if(watching()){
            for(var q:members)if(q.id==view){
                String hp=q.hp+"/"+q.max;
                int span=f.width(q.name)+f.width(hp)+18;
                g.drawString(f,q.name,mid-span/2,y+11,IVORY);
                glyph(g,mid-span/2+f.width(q.name)+6,y+12,SAGE,54,127,127,62,28,8);
                g.drawString(f,hp,mid-span/2+f.width(q.name)+18,y+11,SAGE);
            }
            g.drawCenteredString(f,tr("return"),mid,y+22,GOLD);
        }else{
            g.drawCenteredString(f,tr(assist>0?"saved":"await"),mid,y+11,color);
            g.drawCenteredString(f,tr("give"),mid,y+22,IVORY);
        }
        gaugeLine(g,x-60,y+34,156,left,watching()?duration:400,color);
        if(watching())prompt(g,m,x,y+46,tr("switch"),0,1,IVORY);
        else if(assist>0||progress>0)gaugeLine(g,x-84,y+48,168,assist>0?assist:progress,assist>0?80:40,assist>0?JADE:EMBER);
    }
    @SubscribeEvent public static void chat(RenderGuiLayerEvent.Pre e){
        var m=Minecraft.getInstance();
        if(m.screen==null&&e.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.CHAT)&&(busy()||inCombat(m)))
            e.setCanceled(true);
    }
    @SubscribeEvent public static void draw(RenderGuiEvent.Post e){
        var m=Minecraft.getInstance();
        if(m.player==null||m.options.hideGui||m.screen!=null||!busy()&&members.isEmpty())return;
        var g=e.getGuiGraphics();
        if(g.guiWidth()<224||g.guiHeight()<142)return;
        g.pose().pushPose();g.pose().translate(0,0,400);
        for(var q:members)marker(g,m,q);
        party(g,m);
        if(busy())banner(g,m);
        else if(focus(m)!=null||progress>0)prompt(g,m,g.guiWidth()/2,g.guiHeight()/2+16,tr(progress>0?"saving":"help"),progress,80,JADE);
        g.pose().popPose();
    }
}
