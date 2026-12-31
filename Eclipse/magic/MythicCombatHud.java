package sol.magic;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import java.util.*;
import static java.lang.Math.*;
import static sol.magic.MythicTransitions.*;

public final class MythicCombatHud {
    static final String V="81/venus_formation/",M="81/mars_overlay/",S="81/shield_bar/",
        E="81/earth_healing/",J="81/jupiter_target/",D="81/mercury_dodge/";
    static final int[] anchors={58,27,-3,230,27,3,38,25,-9,250,25,9,18,28,-16,270,28,16};
    static final int[] leaves={74,22,104,19,184,19,214,22};
    static final double[] pulled=new double[6];
    static final Mask[] dissolve=new Mask[6];
    static long cast=Long.MIN_VALUE;
    static int swords;
    static double pool,lastShield,changedAt,prior,length,from,trail,interrupted=-100;
    static Player owner;
    static boolean interruptedLast;
    static void reset(){cast=Long.MIN_VALUE;marks.clear();interruptedLast=false;interrupted=-100;}
    static void alpha(double a){RenderSystem.setShaderColor(1,1,1,(float)unit(a));}
    static void rect(GuiGraphics g,String file,int x,int y,int w,int h,double a){
        if(a<=.001||w<=0)return;
        alpha(a);g.blit(path(file),x,y,w,h,0f,0f,w,h,w,h);
    }
    static void part(GuiGraphics g,String file,int x,int y,int w,int h,double a){
        if(a<=.001||w<=0)return;
        alpha(a);g.blit(path(file),x,y,w,h,0f,0f,w,h,86,h);
    }
    public static boolean silver(){return MythicSettings.shield;}
    public static void shield(GuiGraphics g,Player p,float cap){
        double value=p.getAbsorptionAmount(),t=p.tickCount+Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        if(owner!=p||t<lastShield||t-lastShield>30){
            owner=p;pool=prior=length=from=trail=value;changedAt=t-30;
        }
        lastShield=t;
        if(value!=prior){
            if(value>prior)pool=value;
            trail=max(length,prior);from=value<prior?prior:length;prior=value;changedAt=t;
        }
        double age=t-changedAt;
        boolean loss=prior<from;
        length=from+(value-from)*ease(age/(loss?2:6));
        if(!MythicSettings.shield||value<=0&&age>=12)return;
        int w=sol.MythicRules.shieldPixels(length,pool),old=sol.MythicRules.shieldPixels(trail,pool);
        RenderSystem.enableBlend();
        var pose=g.pose();pose.pushPose();pose.translate(54,9,0);
        if(loss&&old>w){
            rect(g,S+"shield_damage_trail",w,0,old-w,6,1-ease(age/9));
            rect(g,S+"shield_damage_flash",w,0,old-w,6,.8*(1-ease(age/4)));
        }
        part(g,S+"shield_fill",0,0,w,6,1);
        part(g,S+"shield_shadow",0,0,w,6,.8);
        part(g,S+"shield_highlight",0,0,w,6,.85);
        if(w>2){
            rect(g,S+"shield_left_cap",0,0,2,6,.9);rect(g,S+"shield_right_cap",w-2,0,2,6,.9);
            if(!loss&&age<10){
                int edge=(int)(w*ease(age/10));
                rect(g,S+"shield_gain_sweep",max(0,edge-9),0,min(edge,9),6,pulse(age,10));
            }
        }
        if(loss&&age<11){
            if(value==0)rect(g,S+"shield_break",0,0,old,6,1-ease(age/6));
            for(int i=0;i<(value==0?8:4);i++)
                sprite(g,S+(value==0?"shield_shards":"shield_spark"),w+(old-w)*(i+.5)/(value==0?8:4),3+sin(i*4)*age*.6,4,i*52+age*16,1-ease(age/11),i,value==0?8:4);
        }
        pose.popPose();alpha(1);
    }
    static void formation(GuiGraphics g,double age,double tick,int left,boolean same,boolean finalHit){
        if(!same||age<0||age>172||left==0&&!finalHit&&age<160)return;
        long at=MythicHud.data[12];
        if(cast!=at){
            cast=at;Arrays.fill(pulled,-1000);
            swords=age<6?6:left;
        }
        if(left<swords&&(left>0||finalHit))
            for(int i=6-swords;i<6-left;i++)pulled[i]=tick;
        swords=left;
        for(int i=0;i<6;i++){
            double a=age-i*.7,dt=tick-pulled[i];
            boolean extracting=dt>=0&&dt<11;
            if(a<0||!extracting&&i<6-left&&!(age>=160&&pulled[i]<0&&!finalHit))continue;
            double show=extracting?1-ease((dt-5)/5):ease(a/3)*(1-ease((age-160)/8));
            if(show<=0)continue;
            String blade=V+"blade_0"+(1+i/2);
            int x=anchors[i*3],y=anchors[i*3+1];
            sprite(g,V+"blade_socket",x,y,18,0,show);
            sprite(g,V+"blade_insert_flash",x,y,30,0,pulse(a-3,6)*show);
            var pose=g.pose();pose.pushPose();pose.translate(x,y,0);pose.mulPose(Axis.ZP.rotationDegrees(anchors[i*3+2]));
            double lift=extracting?ease((dt-1)/3):1-ease(a/5);
            if(extracting)rect(g,V+"blade_extract_trail",-16,-66,32,64,pulse(dt,8));
            pose.translate(0,-38*lift,0);
            double scale=i==5&&extracting?.47+.14*lift:.47;
            pose.scale((float)scale,(float)scale,1);pose.translate(-32,-118,0);
            draw(g,path(blade+"_glow"),64,128,show*(extracting?1:.58+.28*sin(tick*.22+i)));
            if(extracting&&dt>3){
                if(dissolve[i]==null)dissolve[i]=new Mask(blade+"_"+i,blade,blade+"_dissolve_mask",true);
                draw(g,dissolve[i].at(1-ease((dt-3)/5)),64,128,show);
            }else draw(g,path(blade),64,128,show);
            pose.popPose();
            if(extracting){
                sprite(g,V+"petal_burst",x,y-44,42,dt*12,pulse(dt-2,8));
                for(int j=0;j<8;j++)sprite(g,V+"sakura_particles",x+sin(j*2.4)*dt*3,y-32-dt*(2+j*.45),13,j*44+dt*12,pulse(dt-2,9),j,8);
                if(i==5&&finalHit){
                    sprite(g,V+"final_blossom_glow",144,-12,78,dt*5,pulse(dt,11));
                    sprite(g,V+"final_blossom",144,-12,54*ease(dt/4),dt*4,pulse(dt,11));
                }
            }
        }
    }
    static void leaves(GuiGraphics g,double age){
        if(age<0||age>174)return;
        double a=ease(age/5)*(1-ease((age-162)/12));
        bar(g,E+"branch_left",a);bar(g,E+"branch_right",a);
        double beat=age%40;
        bar(g,E+"healing_wave",a*pulse(beat,12));bar(g,E+"healing_glow",a*pulse(beat,9));
        for(int i=0;i<4;i++){
            String file=E+"leaf_0"+(i+1);
            int x=leaves[2*i],y=leaves[2*i+1];
            double t=age-(4-i)*40,dim=ease(t/7);
            sprite(g,file+"_empty",x,y,27,0,dim*a*.6);
            sprite(g,file+"_ready",x,y,27,0,(1-dim)*a);
            sprite(g,file+"_pulse",x,y,30,0,pulse(t+3,10)*a);
            if(t>=0&&t<12)for(int j=0;j<6;j++)sprite(g,E+"golden_pollen",x+t*sin(j)*1.6,y-t*(1+j*.4),11,t*5,a*pulse(t,12),j,6);
        }
    }
    static final class Mark {int index;double start,last;Mark(double t){start=t;}}
    static final Map<Integer,Mark> marks=new HashMap<>();
    static void targets(GuiGraphics g,double tick,boolean synced){
        var mc=Minecraft.getInstance();long[] data=MythicHud.data;
        if(synced)for(int i=0;i<4;i++){
            int id=(int)data[18+i];if(id<0)continue;
            var m=marks.computeIfAbsent(id,key->new Mark(tick));m.index=i;m.last=tick;
        }
        marks.entrySet().removeIf(e->tick-e.getValue().last>5||tick<e.getValue().start);
        for(var entry:marks.entrySet()){
            var entity=mc.level.getEntity(entry.getKey());
            if(entity==null||!entity.isAlive()||!mc.player.hasLineOfSight(entity))continue;
            var world=entity.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false)).add(0,entity.getBbHeight()+.48,0);
            var v=sol.EclipseHud.combatPoint(world);
            if(v.w<=0||abs(v.x)>v.w||abs(v.y)>v.w)continue;
            double x=g.guiWidth()*.5*(1+v.x/v.w),y=g.guiHeight()*.5*(1-v.y/v.w);
            Mark m=entry.getValue();double a=ease((tick-m.start)/4)*(1-ease((tick-m.last)/5));
            String name=m.index==0?"target_primary":"target_secondary";
            int size=m.index==0?16:11;
            sprite(g,J+"target_ring",x,y,size+4,tick*4,a*.8);
            sprite(g,J+name+"_glow",x,y,size,0,a*.8);sprite(g,J+name,x,y,size,0,a);
            sprite(g,J+"target_confirm",x,y,20,0,pulse(tick-m.start,7)*a);
            if(tick>m.last){
                sprite(g,J+"target_release",x,y,20,0,a);
                sprite(g,J+"electric_spark",x,y,14,tick*6,a,m.index,4);
            }
            sprite(g,J+"electric_arc_0"+(1+(int)(tick/4)%3),x,y,size+2,0,a*.45);
        }
    }
    static void blink(GuiGraphics g,double t){
        if(t<0||t>=6)return;
        double a=ease(t/1.5)*(1-ease((t-3)/3)),x=g.guiWidth()*.5,y=g.guiHeight()*.5;
        for(int i:new int[]{-1,1}){
            String side=i<0?"left":"right";double px=x+i*(13+9*ease(t/4));
            sprite(g,D+"wind_streak_"+side,px,y,22,0,a);
            sprite(g,D+"wing_"+side+"_glow",px,y,19,i*t*2,a);
            sprite(g,D+"wing_"+side,px,y,17,i*t*2,a);
            sprite(g,D+"silver_flash",px,y,18,0,a*(1-ease(t/3)));
            for(int j=0;j<6;j++)sprite(g,D+"silver_dust",px+i*t*j*.6,y+(j-3)*t*.5,5,j*53,a*ease(t/3),j,6);
        }
    }
    static boolean marsEnabled(Minecraft mc){
        return MythicSettings.overlay&&MythicSettings.opacity>0&&mc.player!=null&&mc.screen==null&&
            !MythicFx.hidden()&&!sol.LowHealthSettings.downed()&&sol.MythicRules.index(sol.SolItems.planetaryKatanaSlug(mc.player.getMainHandItem()))==2;
    }
    static void layer(GuiGraphics g,String file,double a){if(a>.001)draw(g,path(M+file),1024,576,a);}
    static void flame(GuiGraphics g,int x,String file,int frame,double a){
        if(a<=0)return;
        alpha(a);g.blit(path(M+file),x,432,256,144,256f*(frame%4),144f*(frame/4),256,144,1024,432);
    }
    static double heat=-1,previous;
    static Mask molten,chargeMask;
    static void mars(GuiGraphics g,double age,double tick,boolean changed,boolean cancel){
        var player=Minecraft.getInstance().player;
        double target=unit((.75-player.getHealth()/max(1,player.getMaxHealth()))/.65);
        double dt=max(0,tick-previous);previous=tick;
        heat=changed||heat<0?target:heat+clamp(target-heat,-dt/8,dt/8);
        if(cancel&&!interruptedLast&&age<16)interrupted=tick;
        interruptedLast=cancel;
        double a=MythicSettings.opacity/100.,p=heat*4,base=ease(p)*a;
        double fire=ease(p-1)*a,critical=ease(p-3)*a;
        double wind=cancel?0:pulse(age,18)*a,hit=cancel?0:pulse(age-15,10)*a;
        double stop=pulse(tick-interrupted,9)*a;
        if(base+wind+hit+stop<=0)return;
        var pose=g.pose();pose.pushPose();pose.scale(g.guiWidth()/1024f,g.guiHeight()/576f,1);
        layer(g,"obsidian_base",base*.68);
        int frame=(int)(tick*.6)%12;
        for(String side:new String[]{"left","right"}){
            int x=side.equals("left")?0:768;
            layer(g,"smoke_"+side,base*.42);
            layer(g,"armor_"+side,fire);
            layer(g,"horn_"+side,a*ease(p-2));
            flame(g,x,"flame_"+side,frame,fire);
            flame(g,x,"black_flame_"+side,frame,critical);
            layer(g,"charge_stream_"+side,wind*ease(age/12));
        }
        for(int i=1;i<=4;i++)layer(g,"lava_veins_"+(25*i),a*unit(1-abs(p-i)));
        if(critical>0){
            if(molten==null)molten=new Mask("mars_core",M+"lava_core",M+"lava_flow_mask",false);
            draw(g,molten.at(ease(p-3)),1024,576,critical);
        }
        layer(g,"critical_highlight",critical*.8);
        layer(g,"heartbeat_glow",critical*(.4+.4*cos(tick*.4)));
        if(wind>0){
            if(chargeMask==null)chargeMask=new Mask("mars_charge",M+"charge_core",M+"charge_mask",false);
            draw(g,chargeMask.at(ease(age/14)),1024,576,wind);
        }
        layer(g,"charge_peak",wind*ease((age-10)/5));
        layer(g,"impact_flash",hit*.32);layer(g,"impact_fracture",hit);layer(g,"interrupt_dissolve",stop);
        for(int i=0;i<16;i++){
            double phase=(tick*.014+i*.618)%1;
            int side=i%2==0?1:-1;
            double x=512+side*(490-i*9+sin(tick*.06+i)*16);
            sprite(g,M+"embers",x,555-phase*270,16,tick*3+i*45,base*sin(PI*phase),i%8,8);
            sprite(g,M+"ash",x,520-phase*290,20,tick*2,stop+fire*.5,i%6,6);
            sprite(g,M+"obsidian_shards",x,470-unit((age-15)/10)*260,32,i*37+tick*15,hit,i%8,8);
        }
        pose.popPose();
    }
    static void effects(GuiGraphics g,int k,double age,double now,double tick,boolean synced,boolean changed){
        if(changed)marks.clear();
        if(k==3&&MythicSettings.targets&&MythicSettings.hud)targets(g,tick,synced);
        if(MythicSettings.overlay&&MythicSettings.opacity>0){
            if(k==0&&synced)blink(g,now-MythicHud.data[16]);
            if(k==2)mars(g,age,tick,changed,synced&&MythicHud.data[15]==3);
        }
        alpha(1);
    }
}
