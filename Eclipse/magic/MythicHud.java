package sol.magic;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.HashMap;
import net.minecraft.resources.ResourceLocation;
import sol.MythicRules;
import sol.SolItems;
import static java.lang.Math.*;

final class MythicHud {
    private static final HashMap<String,ResourceLocation>[] layers=newMaps();
    private static final int[][] anchors={{104,22,144,21,184,22},{84,24,124,24,164,24,204,24},
        {84,24,204,24},{144,24},{144,24},{104,23,144,22,184,23},{144,23},{144,24}};
    private static final int[] sizes={32,34,28,36,34,34,34,34};

    @SuppressWarnings("unchecked")
    private static HashMap<String,ResourceLocation>[] newMaps(){
        HashMap<String,ResourceLocation>[] maps=new HashMap[8];
        for(int i=0;i<8;i++)maps[i]=new HashMap<>();
        return maps;
    }
    private static void layer(GuiGraphics g,int k,String name,int x,int y,int w,int h,double alpha){
        if(alpha<=0)return;
        var texture=layers[k].computeIfAbsent(name,n->ResourceLocation.fromNamespaceAndPath(
            "solrpg","textures/mythic_hud/"+MythicRules.id(k)+"/"+n+".png"));
        RenderSystem.setShaderColor(1,1,1,(float)min(1,alpha));
        int width=w==288?288:48;
        g.blit(texture,x,y,w,h,0f,0f,width,48,width,48);
    }
    private static void strip(GuiGraphics g,int k,String name,double alpha){
        layer(g,k,name,0,0,288,48,alpha);
    }
    static long[] data=new long[22];
    static long received=-100;
    // Slots use the supplied empty -> partial -> full artwork in both directions.
    private static final double[] fills=new double[4];
    private static int tracked=-1,shown=-1;
    private static double swapUntil;
    private static double lastTick,accent;
    private static double approach(double from,double target,double step){
        return from+clamp(target-from,-step,step);
    }
    static void reset(){MythicTransitions.reset();shown=-1;received=-100;data=new long[22];}
    static void receive(String text){
        var mc=Minecraft.getInstance();
        if(mc.level==null)return;
        String[] values=text.split(",");
        if(values.length!=22)return;
        long[] next=new long[22];
        try{for(int i=0;i<22;i++)next[i]=Long.parseLong(values[i]);}
        catch(NumberFormatException ignore){return;}
        data=next;received=mc.level.getGameTime();
    }
    static float height(){return 182f*MythicSettings.widthPercent/600f;}
    static void draw(GuiGraphics g,float pt){
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p==null||mc.level==null||!p.isAlive()||p.isSpectator()||mc.options.hideGui||
            mc.screen!=null||MythicFx.hidden()||sol.LowHealthSettings.downed())return;
        var item=p.getMainHandItem();
        int k=MythicRules.index(SolItems.planetaryKatanaSlug(item));
        if(k<0){MythicTransitions.reset();return;}
        long age=mc.level.getGameTime()-received;
        boolean synced=data[0]==k&&age>=0&&age<45;
        double now=data[10]+age+pt;
        int count=synced?(int)data[1]:0;
        double active=synced?max(0,data[4]-now):0,passive=synced?max(0,data[3]-now):0;
        int[] points=anchors[k];
        int n=points.length/2,size=sizes[k];
        double pulse=.78+.2*sin((mc.level.getGameTime()%120+pt)*PI/15);
        double level=synced?clamp(1-passive/((k==3||k==6)?80:100),0,1):0;
        if(n>1)level=clamp((double)count/n,0,1);
        if(k==2)level=clamp((1-p.getHealth()/max(1,p.getMaxHealth()))/.9,0,1);
        if(k==7&&count==0)level=0;
        boolean cracked=k==5&&synced&&data[6]>0;
        double tick=mc.level.getGameTime()+pt;
        double step=shown!=k||tick<lastTick?1:clamp((tick-lastTick)/6,0,1);
        if(synced&&(k==1||k==5)&&tracked!=data[17]){tracked=(int)data[17];swapUntil=tick+4;}
        if(shown==k&&tick<swapUntil)step=min(1,step*1.5);
        shown=k;
        lastTick=tick;
        boolean special=cracked||active>0||k==6&&p.getAbsorptionAmount()>0||k==3&&level>=1;
        accent=approach(accent,special?1:0,step);
        double total=0;
        for(int i=0;i<n;i++){
            double target=n>1&&k!=2?(i<count?1:0):level;
            fills[i]=approach(fills[i],target,step);
            total+=fills[i];
        }
        level=total/n;
        float height=height();
        double cd=p.getCooldowns().getCooldownPercent(item.getItem(),pt);
        if(!MythicSettings.hud){MythicTransitions.render(g,k,now,tick,cd,synced,cracked);return;}
        var pose=g.pose();
        pose.pushPose();
        RenderSystem.enableBlend();
        try{
            pose.translate(g.guiWidth()/2.-height*3,g.guiHeight()-35-height,0);
            pose.scale(height/48f,height/48f,1);
            strip(g,k,"frame",1);
            strip(g,k,"frame_glow",level*(.55+level*(pulse-.55)));
            if(k==2){
                strip(g,k,"lava_veins",level);
                strip(g,k,"eyes_emissive",level*pulse);
                strip(g,k,"horn_flames",max(0,2*level-1));
                strip(g,k,"overheat_overlay",max(0,5*level-4)*pulse);
            }
            if(k==3)strip(g,k,"electric_arc",pulse*accent);
            if(k==4)strip(g,k,"rewind_glow",pulse*accent);
            if(k==6)strip(g,k,"shield_scales",pulse*accent);
            for(int i=0;i<n;i++){
                int x=points[2*i]-size/2,y=points[2*i+1]-size/2;
                double fill=fills[i];
                double overlay=k==5||k==7?accent:0;
                double blend=fill*2;
                layer(g,k,"icon_empty",x,y,size,size,(1-overlay)*max(0,1-blend));
                layer(g,k,"icon_partial",x,y,size,size,(1-overlay)*(1-abs(blend-1)));
                layer(g,k,"icon_full",x,y,size,size,(1-overlay)*max(0,blend-1));
                if(overlay>0)layer(g,k,k==5?"icon_cracked":"icon_sprout",x,y,size,size,overlay);
                double glow=k==1?fill*fill*level:max(fill*fill,accent);
                layer(g,k,"icon_glow",x,y,size,size,glow*pulse);
            }
        }finally{
            RenderSystem.setShaderColor(1,1,1,1);
            pose.popPose();
        }
        MythicTransitions.render(g,k,now,tick,cd,synced,cracked);
    }
}
