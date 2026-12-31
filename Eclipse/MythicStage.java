package sol;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.*;
import sol.magic.*;
import static java.lang.Math.*;
import static sol.MythicStageTrack.*;

/** Camera, actor and scenery are screen-local. No live entity or level is moved. */
final class MythicStage implements RenderLayerParent<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    final Minecraft mc=Minecraft.getInstance();
    final PlayerModel<AbstractClientPlayer> actor;
    final HumanoidArmorLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>,HumanoidModel<AbstractClientPlayer>> armor;

    final BossArmorLayer boss;
    final AbstractClientPlayer player;
    final int k;
    final String blade;
    final boolean slim;
    final int[] palette={0xb8efff,0xff89ce,0xff5622,0xa2baff,0xffd669,0x87efff,0x32f2d4,0x93f787};
    final int[] sky={0x1c4359,0x502147,0x661e13,0x1d2454,0x412435,0x183459,0x061937,0x14372b};
    final int light=LightTexture.pack(14,14);
    double last=-1;
    MythicStage(String id,AbstractClientPlayer p){
        blade=id;player=p;k=max(0,java.util.Arrays.asList(KEYS).indexOf(id.substring(7)));
        var models=mc.getEntityModels();
        slim=p.getSkin().model()==PlayerSkin.Model.SLIM;
        actor=new PlayerModel<>(models.bakeLayer(slim?ModelLayers.PLAYER_SLIM:ModelLayers.PLAYER),slim);
        armor=new HumanoidArmorLayer<>(this,new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),mc.getModelManager());
        boss=new BossArmorLayer(this);
    }
    public PlayerModel<AbstractClientPlayer> getModel(){return actor;}
    public ResourceLocation getTextureLocation(AbstractClientPlayer p){return p.getSkin().texture();}
    private void actor(PoseStack ps,MultiBufferSource buf,MythicStageTrack f){
        ps.pushPose();
        ps.translate(f.x,f.y+1.5*f.scale,0);
        ps.mulPose(Axis.YP.rotationDegrees(90));
        float size=(float)f.scale;
        ps.scale(size,-size,size);
        actor.head.xRot=(float)(.19+f.lean-(k==3?.98*window(f.t,30,72,160,202):0));
        actor.head.yRot=(float)(.16*sin(f.t*.057)-.28*s(f.t,198,222));
        actor.body.xRot=(float)f.lean;
        actor.rightLeg.xRot=(float)f.step;
        actor.leftLeg.xRot=(float)(-f.step+(k==7?.95*window(f.t,28,47,85,114):0));
        actor.rightArm.xRot=-(float)f.arm;
        actor.rightArm.zRot=0;
        double grip=window(f.t,116,143,174,195);
        actor.leftArm.xRot=(float)(-f.step-(k==3||k==0?.46:f.arm)*grip);
        actor.leftArm.yRot=(float)(k==3||k==0?0:1.06*grip);
        actor.leftArm.zRot=(float)(k==2?1.3*window(f.t,56,62,75,93):0);
        actor.hat.copyFrom(actor.head);actor.jacket.copyFrom(actor.body);
        actor.leftSleeve.copyFrom(actor.leftArm);actor.rightSleeve.copyFrom(actor.rightArm);
        actor.leftPants.copyFrom(actor.leftLeg);actor.rightPants.copyFrom(actor.rightLeg);
        actor.renderToBuffer(ps,buf.getBuffer(RenderType.entityTranslucent(getTextureLocation(player))),light,OverlayTexture.NO_OVERLAY);
        armor.render(ps,buf,light,player,0,0,0,(float)f.t,0,0);
        boss.render(ps,buf,light,player,0,0,0,(float)f.t,0,0);

        ps.popPose();
    }
    void sound(double t,int at,SoundEvent event,float pitch){
        if(last<at&&t>=at&&t-at<10)player.playSound(event,.52f,pitch);
    }
    void draw(GuiGraphics g,float age,String name){
        int w=g.guiWidth(),h=g.guiHeight();
        var f=new MythicStageTrack(k,age,clamp(player.getScale(),.7f,1.35f));
        int color=palette[k];
        sound(age,4,SoundEvents.AMETHYST_BLOCK_CHIME,.72f);
        sound(age,k==2?62:45,switch(k){
            case 0->SoundEvents.PLAYER_ATTACK_SWEEP;case 2->SoundEvents.ANVIL_LAND;
            case 3->SoundEvents.LIGHTNING_BOLT_THUNDER;case 6->SoundEvents.PLAYER_SPLASH;
            case 7->SoundEvents.GRASS_STEP;default->SoundEvents.AMETHYST_BLOCK_CHIME;},.85f);
        if(k!=3&&k!=7)for(int i=0;i<5;i++)sound(age,70+i*11,k==5?SoundEvents.SNOW_STEP:SoundEvents.STONE_STEP,1);
        sound(age,143,SoundEvents.CHAIN_HIT,.8f);
        sound(age,171,switch(k){
            case 5->SoundEvents.GLASS_BREAK;case 2->SoundEvents.FIREWORK_ROCKET_BLAST;
            case 6->SoundEvents.PLAYER_SPLASH;case 3->SoundEvents.LIGHTNING_BOLT_THUNDER;
            default->SoundEvents.AMETHYST_BLOCK_RESONATE;},1.15f);
        sound(age,204,SoundEvents.PLAYER_LEVELUP,.88f);
        last=age;
        g.fillGradient(0,0,w,h,0xff030510,0xff000000|sky[k]);
        int bars=(int)(h*.065);
        // Atmospheric drifting starfield & horizon glow behind the 3D stage.
        int horizonCol=(((int)(64+48*f.burst))<<24)|(color&0xffffff);
        g.fillGradient(0,(int)(h*.42),w,h-bars,0x00000000,horizonCol);
        for(int i=0;i<28;i++){
            int sx=(int)((i*137+age*(i%3==0?.35:.12))%max(1,w));
            int sy=bars+((i*73)%max(1,(int)(h*.52)));
            int sa=(int)(95+95*sin(age*.08+i*1.7));
            int sz=(i%5==0)?2:1;
            g.fill(sx,sy,sx+sz,sy+sz,(sa<<24)|0xf0f6ff);
        }
        g.enableScissor(0,bars,w,h-bars);
        g.flush();
        // Clear depth so sky gradient, 3D stage props, and actor composite cleanly.
        com.mojang.blaze3d.systems.RenderSystem.clear(256,Minecraft.ON_OSX);
        com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
        var ps=g.pose();ps.pushPose();
        float scale=(float)(min(w/1.65,h)*f.zoom);
        double shake=SpellMotion.reduced()?0:sin(age*2.3)*window(age,164,166,168,180)*2.4;
        double shakeY=SpellMotion.reduced()?0:cos(age*3.1)*window(age,164,166,168,176)*1.4;
        ps.translate(w*.5+shake,h*.50+shakeY,120);
        ps.scale(scale,-scale,min(32,scale));
        ps.mulPose(Axis.ZP.rotationDegrees((float)f.roll));
        ps.mulPose(Axis.XP.rotationDegrees((float)f.pitch));
        ps.mulPose(Axis.YP.rotationDegrees((float)f.yaw));
        ps.translate(-f.focus,-f.aim,0);
        var buf=g.bufferSource();
        new MythicStageSet(ps,buf,f,color).render();
        g.flush();
        com.mojang.blaze3d.systems.RenderSystem.clear(256,Minecraft.ON_OSX);
        actor(ps,buf,f);
        ps.pushPose();
        ps.translate(f.bladeX,f.bladeY,f.bladeZ);
        ps.mulPose(Axis.ZP.rotationDegrees((float)f.angle));
        ps.mulPose(Axis.YP.rotationDegrees((float)(18+sin(age*.09)*16)));
        float reveal=(float)switch(k){
            case 1->s(age,83,113);case 4->s(age,95,139);case 7->s(age,75,110);
            default->s(age,5,22);};
        float swordScale=1.19f*(float)f.scale;
        ps.translate(0,.33*swordScale,0);
        SolBlockModel.render(blade,ps,buf,swordScale,0,0,0,reveal,LightTexture.FULL_BRIGHT,reveal<1);
        ps.popPose();ps.popPose();g.flush();g.disableScissor();
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        com.mojang.blaze3d.systems.RenderSystem.clear(256,Minecraft.ON_OSX);
        // Subtle radial rim-glow & climax Impact Frame (2-3 high-contrast frames synced with audio drop).
        if(!SpellMotion.reduced()&&age>=165&&age<=170){
            float imp=(float)(1-abs(age-166.5)/3.5);
            int fa=Math.clamp((int)(imp*88),0,96);
            g.fill(0,bars,w,h-bars,(fa<<24)|0xffffff);
            int flareH=Math.max(2,(int)(imp*18));
            int flareCol=(Math.clamp((int)(imp*180),0,210)<<24)|(color&0xffffff);
            g.fill(0,h/2-flareH,w,h/2+flareH,flareCol);
            g.fill(0,h/2-1,w,h/2+2,(Math.clamp((int)(imp*230),0,255)<<24)|0xffffff);
        }
        // Edge vignette framing for cinematic focus without obscuring the actor.
        int vEdge=Math.max(18,(int)(w*0.09));
        for(int s=0;s<3;s++){
            int va=(3-s)*24;
            int vCol=(va<<24)|0x04050c;
            int x0=s*vEdge/3,x1=(s+1)*vEdge/3;
            g.fill(x0,bars,x1,h-bars,vCol);
            g.fill(w-x1,bars,w-x0,h-bars,vCol);
        }
        g.fill(0,0,w,bars,0xff040509);g.fill(0,h-bars,w,h,0xff040509);
        if(age>199){
            int a=(int)(255*s(age,199,208));
            if(a>5){
                g.fillGradient(0,(int)(h*.69),w,h-bars,(a/12<<24)|0x050510,(a*9/10<<24)|0x03040a);
                g.drawCenteredString(mc.font,"✦  MYTHIC  ✦",w/2,(int)(h*.72),a<<24|0xffda77);
                g.drawCenteredString(mc.font,name,w/2,(int)(h*.79),a<<24|color);
                g.drawCenteredString(mc.font,mc.font.plainSubstrByWidth(LINES[k],w-12),w/2,(int)(h*.845),a<<24|0xffefd8);
            }
        }
        int fade=(int)(255*(1-s(age,0,14)+s(age,231,240)));
        if(fade>0)g.fill(0,0,w,h,fade<<24);
    }
}
