package sol.magic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import static java.lang.Math.*;
import static sol.magic.ChestFlight.ease;

public final class MythicFilm {
    private record Sample(ChestFlight.Hand pose,long time){}
    private static Sample left,right,picked;
    static void reset(){left=right=picked=null;}
    // Capture before the server consumes the item. Only real first-person renders reach here.
    public static void hand(PoseStack ps,boolean isLeft){
        Matrix4f m=new Matrix4f(RenderSystem.getProjectionMatrix()).mul(ps.last().pose());
        Vector3f c=m.transformProject(new Vector3f(0,.18734375f,0));
        Vector3f top=m.transformProject(new Vector3f(0,.3746875f,0));
        float x=(1+c.x)*.5f,y=(1-c.y)*.5f,scale=abs(top.y-c.y)/.3746875f;
        if(!(x>0&&x<1&&y>0&&y<1&&scale>.05f&&scale<2))return;
        var sample=new Sample(new ChestFlight.Hand(x,y,scale,isLeft),System.nanoTime());
        if(isLeft)left=sample;else right=sample;
    }
    static void pick(InteractionHand hand){
        var mc=Minecraft.getInstance();
        boolean l=(mc.player.getMainArm()==HumanoidArm.LEFT)^(hand==InteractionHand.OFF_HAND);
        var frame=l?left:right;
        long now=System.nanoTime();
        picked=new Sample(mc.options.getCameraType().isFirstPerson()&&frame!=null&&now-frame.time<500000000L?
            frame.pose:new ChestFlight.Hand(l?.21f:.79f,.81f,.48f,l),now);
    }
    public static ChestFlight.Hand take(){
        if(picked==null||System.nanoTime()-picked.time>5000000000L){
            var p=Minecraft.getInstance().player;
            pick(p.getOffhandItem().is(sol.SolItems.SOL_REWARD_CHEST.get())&&!p.getMainHandItem().is(sol.SolItems.SOL_REWARD_CHEST.get())?
                InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);
        }
        var start=picked.pose;reset();return start;
    }
    public static void chest(GuiGraphics g,float t,ChestFlight.Hand start){
        int w=g.guiWidth(),h=g.guiHeight(),x=w/2;
        boolean reduced=SpellMotion.reduced();
        var pose=ChestFlight.at(start,w,h,t,reduced);
        float end=ease((t-58)/12),size=pose.size();
        int mouth=round(pose.y()-.04390625f*size);
        g.fill(0,0,w,h,(round(105*ease(t/18))<<24)|0x050812);
        if(t>6&&t<28&&!reduced)for(int i=0;i<12;i++){
            float dt=(i*.71f+1);
            if(t<6+dt)continue;
            var tail=ChestFlight.at(start,w,h,t-dt,false);
            int px=round(tail.x()+size*.09f*(float)sin(i*11)),py=round(tail.y()+size*(.13f+.05f*(float)cos(i*8)));
            g.fill(px,py,px+1,py+2,(round(190*(1-ease((t-18)/10)))<<24)|0xffd975);
        }
        var ps=g.pose();ps.pushPose();
        ps.translate(pose.x(),pose.y(),150);
        ps.scale(1,-1,1);
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(pose.yaw()));
        ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(pose.pitch()));
        ps.translate(0,-.18734375f*size,0);
        // The lid is stationary for the first nine keys. Release the latch at tick 40.
        SolBlockModel.renderClip("equipment/sol_reward_chest",ps,g.bufferSource(),size,0,0,0,1,15728880,false,
            t<34?"idle":t<54?"open":"hold_open",max(0,(t-34)*1.5f));
        if(t>=42){
            ps.translate(0,.23125*size,0);
            SolBlockModel.renderClip("equipment/reward_chest_open_vfx",ps,g.bufferSource(),size,0,0,0,reduced?.45f:1,15728880,true,"open_reward",(t-42)*1.5f);
        }
        g.flush();ps.popPose();
        ps.pushPose();ps.translate(0,0,350);
        if(t>=28&&t<43){
            int a=round((reduced?80:185)*ease((t-28)/11)*(1-ease((t-40)/3)));
            int span=round(.21f*size*ease((t-28)/9)),r=max(2,round(size*.028f));
            g.fillGradient(x-span,mouth-r,x+span,mouth,0x00ffbd47,(a<<24)|0xffde75);
            g.fillGradient(x-span,mouth,x+span,mouth+r,(a<<24)|0xffde75,0x00ffbd47);
            if(t>=37)g.fill(x-r,mouth+r,x+r,mouth+r+1,(a<<24)|0xfff6de);
        }
        if(t>42){
            float power=ease((t-42)/5)*(1-end);
            int beam=round(size*.19f*power);
            for(int i=1;i<=5;i++){
                int radius=beam*i/5;
                g.fillGradient(x-radius,0,x+radius,mouth,0x00ffdf82,(round((reduced?18:49)*power)<<24)|0xffec98);
            }
            if(!reduced){
                float ring=ease((t-45)/12);
                if(ring>0&&ring<1)for(int i=0;i<64;i++){
                    int px=x+round(size*ring*.55f*(float)cos(i*PI/32)),py=mouth+round(size*ring*.14f*(float)sin(i*PI/32));
                    g.fill(px,py,px+2,py+1,(round(165*(1-ring))<<24)|0xffe899);
                }
                g.fill(0,0,w,h,(round(63*max(0,1-abs(t-46)/4))<<24)|0xffecb1);
            }
        }
        if(end>0)g.fill(0,0,w,h,(round(255*end)<<24)|0x07090d);
        ps.popPose();
    }
}
