package sol.magic;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import sol.MythicRules;
import java.util.*;
import static java.lang.Math.*;

/** Coordinates use the supplied 288x48 panel and 1024x576 clock layout. */
final class MythicTransitions {
    private static final Map<String,ResourceLocation> paths=new HashMap<>();
    private static final Map<String,Mask> masks=new HashMap<>();
    private static final int[] lengths={14,160,25,32,100,32,32,160};
    private static final String[] cracks={"25","50","75","100"};
    private static final String[] bolts={"lightning_arc_01","lightning_arc_02","lightning_arc_03"};
    private static double last,readyAt=-100,charge,ready,brokenAt=-100,bladeAt=-100;
    private static int held=-1,remaining;
    private static boolean cooling,weak;
    static void reset(){MythicCombatHud.reset();held=-1;}
    static ResourceLocation path(String name){
        return paths.computeIfAbsent(name,n->ResourceLocation.fromNamespaceAndPath("solrpg","textures/"+(n.startsWith("81/")?"mythic81/"+n.substring(3):"mythic8/"+n)+".png"));
    }
    // Keep only non-transparent pixels in the CPU update list. Upload once per changed mask step.
    static final class Mask {
        int[] xy,rgba,threshold;
        int w,size,previous=-1;
        ResourceLocation id;
        DynamicTexture tex;
        Mask(String key){
            this(key,key.endsWith("energy")?key:key+"_fill",key+"_mask",false);
        }
        Mask(String key,String fill,String maskPath,boolean invert){
            var mc=Minecraft.getInstance();
            try(var f=mc.getResourceManager().open(path(fill));
                var m=mc.getResourceManager().open(path(maskPath));
                var art=NativeImage.read(f);var mask=NativeImage.read(m)){
                w=art.getWidth();int h=art.getHeight();
                for(int y=0;y<h;y++)for(int x=0;x<w;x++)if((art.getPixelRGBA(x,y)>>>24)>0)size++;
                xy=new int[size];rgba=new int[size];threshold=new int[size];
                int i=0;
                for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                    int c=art.getPixelRGBA(x,y);if((c>>>24)==0)continue;
                    int mark=mask.getPixelRGBA(x,y);
                    xy[i]=y*w+x;rgba[i]=c;
                    threshold[i]=(mark>>>24)==0?(int)(255*(1-abs(2.*x/w-1))):mark&255;
                    if(invert)threshold[i]=255-threshold[i];
                    i++;
                }
                var pixels=new NativeImage(w,h,true);
                tex=new DynamicTexture(pixels);
                id=ResourceLocation.fromNamespaceAndPath("solrpg","dynamic/my8/"+key);
                mc.getTextureManager().register(id,tex);
            }catch(java.io.IOException ex){id=path(fill);}
        }
        ResourceLocation at(double progress){
            int step=(int)round(271*unit(progress));
            if(tex==null||previous==step)return id;
            previous=step;var dst=tex.getPixels();
            if(dst!=null){
                for(int i=0;i<size;i++){
                    int alpha=(rgba[i]>>>24)*clamp(step-threshold[i],0,16)/16;
                    dst.setPixelRGBA(xy[i]%w,xy[i]/w,(rgba[i]&0xffffff)|(alpha<<24));
                }
                tex.upload();
            }
            return id;
        }
    }
    static double unit(double v){return clamp(v,0,1);}
    static double ease(double v){v=unit(v);return v*v*(3-2*v);}
    static double pulse(double t,double duration){return ease(t/3)*ease((duration-t)/5);}
    static void draw(GuiGraphics g,ResourceLocation id,int w,int h,double opacity){
        if(opacity<=.001)return;
        RenderSystem.setShaderColor(1,1,1,(float)unit(opacity));
        g.blit(id,0,0,w,h,0f,0f,w,h,w,h);
    }
    static void sprite(GuiGraphics g,String file,double x,double y,double size,double degrees,double alpha){
        sprite(g,file,x,y,size,degrees,alpha,0,1);
    }
    static void sprite(GuiGraphics g,String file,double x,double y,double size,double degrees,double alpha,int index,int count){
        if(alpha<=.001||size<=0)return;
        var pose=g.pose();pose.pushPose();
        pose.translate(x,y,0);pose.mulPose(Axis.ZP.rotationDegrees((float)degrees));
        pose.scale((float)size/48,(float)size/48,1);
        RenderSystem.setShaderColor(1,1,1,(float)unit(alpha));
        g.blit(path(file),-24,-24,48,48,index*48f,0f,48,48,count*48,48);
        pose.popPose();
    }
    static void bar(GuiGraphics g,String key,double opacity){
        if(opacity>.001)draw(g,path(key),288,48,opacity);
    }
    private static void screen(GuiGraphics g,String key,double opacity){
        if(opacity>.001)draw(g,path("saturn_overlay/"+key),1024,576,opacity);
    }
    static void render(GuiGraphics g,int k,double now,double tick,double cd,boolean synced,boolean cracked){
        long[] d=MythicHud.data;
        boolean same=synced&&d[11]==k;
        double age=same?now-d[12]:10000;
        double exit=same&&d[15]>0?now-d[14]:10000;
        boolean back=d[15]==1;
        boolean changed=k!=held||tick<last||tick-last>40;
        double dt=changed?10:max(0,tick-last);
        last=tick;held=k;
        double target=same?d[13]/1000.:0;
        charge+=clamp(target-charge,-dt/6,dt/6);
        double lock=synced?unit((d[5]-now)/160.):0;
        boolean busy=cd>0||lock>0;
        if(changed){readyAt=brokenAt=bladeAt=-100;ready=busy?0:1;}
        else{
            if(cooling&&!busy)readyAt=tick;
            if(weak&&!cracked&&synced)brokenAt=tick;
            if(remaining>0&&d[2]==0&&age<160&&synced)bladeAt=tick;
        }
        weak=cracked;cooling=busy;remaining=(int)d[2];
        ready+=clamp((busy?0:1)-ready,-dt/5,dt/5);
        double active=pulse(age,lengths[k]);
        if(k==1&&remaining==0||k==2&&d[15]==3)active=0;
        if(k==4)active=same&&d[4]>now?ease(age/6):ease((10-exit)/10);
        double finish=pulse(exit,10);
        double warning=ease((age-80)/6)*(.65+.35*cos(tick*1.4));
        RenderSystem.enableBlend();
        if(k!=2&&MythicSettings.overlay&&MythicSettings.opacity>0)
            overlay(g,k,age,active,exit,back,warning,tick);
        MythicCombatHud.effects(g,k,age,now,tick,synced,changed);
        if(!MythicSettings.hud){RenderSystem.setShaderColor(1,1,1,1);return;}
        String r=MythicRules.id(k)+"/";
        float h=MythicHud.height();
        var pose=g.pose();pose.pushPose();
        pose.translate(g.guiWidth()/2.,g.guiHeight()-35-h*.5,0);
        float scale=h/48f;
        pose.scale(scale,scale,1);pose.translate(-144,-24,0);
        bar(g,r+"z_idle",.5);
        bar(g,r+"z_ready",ready*(.76+.2*sin(tick*.14)));
        bar(g,r+"z_cooldown_base",(1-ready)*.75);
        if(ready<1)draw(g,masks.computeIfAbsent(r+"z_cooldown",Mask::new).at(1-max(cd,lock)),288,48,1-ready);
        bar(g,r+"z_active",active*.8);
        double recovered=tick-readyAt;
        bar(g,r+"z_recovered",pulse(recovered,10));
        sprite(g,r+"z_spark",288*unit(recovered/10),24,36,30*recovered,pulse(recovered,10));
        double f=unit(age/lengths[k]);
        switch(k){
            case 0->{
                bar(g,r+"wing_open",active);bar(g,r+"speed_flash",pulse(age,7));
                bar(g,r+"wind_trail",active*(1-f));
                for(int sign:new int[]{-1,1})sprite(g,r+"silver_feather",144+sign*(62+80*f),22-12*f,28,sign*90*f,active);
            }
            case 1->{
                bar(g,r+"sakura_branch_energy",active);bar(g,r+"sakura_petals",active*(.6+.3*sin(tick*.2)));
                MythicCombatHud.formation(g,age,tick,remaining,same,d[15]==4);
            }
            case 2->{
                double q=active*ease((19-age)/4);
                bar(g,r+"charge_left",q);bar(g,r+"charge_right",q);
                bar(g,r+"charge_core",q*ease(age/14));
                bar(g,r+"impact_crack",active*pulse(age-15,10));
                sprite(g,r+"war_ember",144,24-24*f,20,180*f,active);
            }
            case 3->{
                bar(g,r+"electric_charge",active);
                for(int i=0;i<3;i++)bar(g,r+bolts[i],active*pulse(age-10*i,12));
                bar(g,r+"thunder_flash",active*.55*pow(cos(age*PI/11),6));
            }
            case 4->{
                pose.translate(144,24,0);pose.scale((float)(1+.18*active),(float)(1+.10*active),1);pose.translate(-144,-24,0);
                bar(g,r+"time_frame",active);bar(g,r+"time_frame_glow",active*.75);
                bar(g,r+"time_energy_left",active*(1-f));bar(g,r+"time_energy_right",active*(1-f));
                bar(g,r+"time_warning",active*warning);
                for(int i=1;i<=4;i++)bar(g,r+"time_crack_0"+i,active*unit(1-abs(charge*4-i)));
                double angle=-360*unit((exit<12?age-exit:age)/100)+(back?720*ease(exit/10):0);
                sprite(g,r+"gear_left",68,24,26,angle,active);sprite(g,r+"gear_right",220,24,26,-angle,active);
                sprite(g,r+"clock_face",144,24,36,0,active);
                sprite(g,r+"clock_hand_short",144,24,36,angle/6,active);
                sprite(g,r+"clock_hand_long",144,24,36,angle,active);
                sprite(g,r+"clock_center",144,24,22,0,active);
                bar(g,r+"rewind_flash",finish*.8);
                for(int i=0;i<6;i++)sprite(g,r+"rewind_particle",144+(i-2.5)*48*(1-ease(exit/10)),19+i*2,20,angle,finish);
            }
            case 5->{
                bar(g,r+"ice_growth_left",active);bar(g,r+"ice_growth_right",active);
                bar(g,r+"ice_crack",cracked?.75:0);bar(g,r+"ice_shatter",pulse(tick-brokenAt,10));
                for(int i=-2;i<=2;i++)sprite(g,r+"ice_shards",144+i*9*(tick-brokenAt),17+2*(tick-brokenAt),22,i*22*tick,pulse(tick-brokenAt,10));
            }
            case 6->{
                bar(g,r+"water_wave",active);
                sprite(g,r+"water_vortex",144,24,48,720*f,active);
                sprite(g,r+"pearl_reflection",144,24,34,0,active);
                bar(g,r+"shield_scales_glow",Minecraft.getInstance().player.getAbsorptionAmount()>0?.65:0);
                for(int i=0;i<5;i++)sprite(g,r+"water_bubble",48+i*48,44-44*((f+i*.2)%1),18,0,active);
            }
            case 7->{
                bar(g,r+"root_growth",active);bar(g,r+"life_energy",active*(.5+.25*cos(age*.16)));
                MythicCombatHud.leaves(g,age);
                double beat=age%40;
                bar(g,r+"healing_pulse",pulse(beat,14)*active);
                for(int i=0;i<6;i++)sprite(g,r+(i%2==0?"healing_leaf":"golden_pollen"),32+i*45,35-beat,22,beat*4+i*45,pulse(beat,28)*active);
            }
        }
        pose.popPose();RenderSystem.setShaderColor(1,1,1,1);
    }
    private static void overlay(GuiGraphics g,int k,double t,double active,double exit,boolean back,double warning,double tick){
        double alpha=MythicSettings.opacity/100.;
        if(k==5)active=pulse(tick-brokenAt,15);
        if(k==6&&Minecraft.getInstance().player.getAbsorptionAmount()<=0)return;
        if(k!=4&&active<=0||k==4&&active<=0&&exit>=12)return;
        var pose=g.pose();pose.pushPose();
        float sx=g.guiWidth()/1024f,sy=g.guiHeight()/576f;
        pose.scale(sx,sy,1);
        if(k!=4){
            String file=MythicRules.id(k)+"/"+switch(k){
                case 0->"wind_trail";case 1->"sakura_petals";case 2->"war_ember";case 3->"lightning_arc_01";
                case 5->"ice_shards";case 6->"water_bubble";default->"healing_leaf";};
            double age=k==7?t%40:k==5?tick-brokenAt:t;
            double a=active*alpha*ease(((k==0?5:k==2?16:22)-age)/3);
            if(k==0||k==1||k==3){
                for(int side=0;side<2;side++){
                    pose.pushPose();pose.translate(side==0?0:1024,144,0);pose.mulPose(Axis.ZP.rotationDegrees(90));
                    pose.scale(1,side==0?-1:1,1);bar(g,file,a*.36);pose.popPose();
                }
            }else for(int i=0;i<12;i++){
                double x=25+i*7+10*sin(i+age*.2);
                sprite(g,file,i%2==0?x:1024-x,534-i*31-age*4,18+i%4*6,i*76+age*3,a*.54);
            }
        }else{
            String r="saturn_overlay/";
            double f=unit((exit<12?t-exit:t)/100),leave=ease(exit/10),a=active*alpha;
            double angle=-360*f+(back?720*leave:0);
            screen(g,"border/border_base",a*.54);
            screen(g,"clock/clock_corner",a*.72);
            screen(g,"clock/orbit_lines",a*.66);
            screen(g,"clock/roman_marks",a*.78);
            screen(g,"border/border_gold",a*.6);
            draw(g,masks.computeIfAbsent(r+"border/border_energy",Mask::new).at(1-f),1024,576,a*.95);
            sprite(g,r+"gears/gear_large",964,48,152,angle*.47,a);
            sprite(g,r+"gears/gear_medium",876,36,92,-angle*.71,a);
            sprite(g,r+"gears/gear_small",978,134,64,-angle,a);
            sprite(g,r+"gears/gear_broken",936,546,116,angle*.38,a);
            sprite(g,r+"gears/gear_inner_ring",54,54,172,angle*.35,a);
            sprite(g,r+"clock/clock_hand_long",54,54,182,angle,a);
            sprite(g,r+"clock/clock_hand_short",54,54,182,angle/6,a);
            sprite(g,r+"clock/clock_center",54,54,52,0,a);
            for(int i=0;i<4;i++)screen(g,"cracks/damage_crack_"+cracks[i],a*unit(1-abs(charge*4-(i+1))));
            screen(g,"border/border_warning",a*warning);
            double start=pulse(t,9),end=pulse(exit,12);
            screen(g,"rewind/activation_flash",alpha*.27*start);
            screen(g,"border/border_rewind",alpha*end);
            pose.pushPose();pose.translate(512,288,0);pose.scale(sy/sx,1,1);pose.translate(-512,-288,0);
            double size=exit<12?(back?880*(1-leave):850*leave):820*ease(t/9);
            sprite(g,r+"rewind/rewind_ring",512,288,size,angle,alpha*.58*max(start,end));
            sprite(g,r+"rewind/rewind_ring_inner",512,288,size*.78,-angle,alpha*.5*max(start,end));
            pose.popPose();
            for(int i=0;i<16;i++){
                double x=i%2==0?25+i*3:999-i*3,y=40+(i*97)%480;
                sprite(g,r+"particles/temporal_dust",x+sin(tick*.07+i)*12,y+18*cos(tick*.05+i),20,angle+i*27,a,i%6,6);
                double q=back?1-leave:1+leave*.6;
                sprite(g,r+"particles/time_shards",512+(x-512)*q,288+(y-288)*q,34,angle+i*63,end*alpha,i%8,8);
            }
        }
        pose.popPose();
    }
}
