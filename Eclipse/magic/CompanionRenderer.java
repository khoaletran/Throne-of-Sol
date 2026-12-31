package sol.magic;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.IEventBus;

final class CompanionRenderer extends MobRenderer<SolCloneEntity,PlayerModel<SolCloneEntity>> {
    static void register(IEventBus bus){
        bus.addListener((EntityRenderersEvent.RegisterRenderers e)->{
            e.registerEntityRenderer(Companions.CLONE.get(),CompanionRenderer::new);
            e.registerEntityRenderer(Companions.SPIRIT.get(),Spirit::new);
        });
    }
    CompanionRenderer(EntityRendererProvider.Context c){
        super(c,new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER),false),.38f);
        addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));
        addLayer(new HumanoidArmorLayer<>(this,new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),c.getModelManager()));
        addLayer(new RenderLayer<SolCloneEntity,PlayerModel<SolCloneEntity>>(this){
            public void render(PoseStack ps,MultiBufferSource buf,int light,SolCloneEntity e,float a,float b,float c,float d,float f,float h){
                ps.pushPose();ps.scale(1.018f,1.018f,1.018f);
                getParentModel().renderToBuffer(ps,buf.getBuffer(RenderType.entityTranslucent(getTextureLocation(e))),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0x78aaddff);
                ps.popPose();
            }
        });
    }
    public ResourceLocation getTextureLocation(SolCloneEntity c){
        return c.owner() instanceof AbstractClientPlayer p?p.getSkin().texture():net.minecraft.client.resources.DefaultPlayerSkin.getDefaultTexture();
    }
    @Override public void render(SolCloneEntity c,float yaw,float pt,PoseStack ps,MultiBufferSource buf,int light){
        Vec3 camera=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if(c.getBoundingBox().inflate(.12).contains(camera))return;
        if(c.owner() instanceof AbstractClientPlayer p)
            for(var slot:EquipmentSlot.values())if(slot!=EquipmentSlot.BODY&&c.getItemBySlot(slot)!=p.getItemBySlot(slot))c.setItemSlot(slot,p.getItemBySlot(slot));
        super.render(c,yaw,pt,ps,buf,light);
    }
    static final class Spirit extends EntityRenderer<SolSpiritEntity>{
        Spirit(EntityRendererProvider.Context c){super(c);}
        public ResourceLocation getTextureLocation(SolSpiritEntity s){return net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS;}
        public void render(SolSpiritEntity e,float yaw,float pt,PoseStack ps,MultiBufferSource buf,int light){
            var mc=net.minecraft.client.Minecraft.getInstance();
            int mode=e.getEntityData().get(SolCloneEntity.FORM);
            boolean ward=mode==2||mode==5;
            boolean attack=mode==5||mode==6||mode==8;
            float time=e.tickCount-e.clipStart+pt;
            float life=e.tickCount+pt;
            var owner=e.owner() instanceof net.minecraft.world.entity.LivingEntity lo?lo:null;
            Vec3 tetherVec=null;
            ps.pushPose();
            if(!ward&&owner!=null){
                yaw=owner.getViewYRot(pt);
                var point=mode==8?owner.getEyePosition(pt).add(owner.getViewVector(pt).scale(3.2)).add(0,-.5,0)
                    :SolCloneEntity.followPoint(owner.getPosition(pt),yaw);
                var offset=point.subtract(e.getPosition(pt));
                ps.translate(offset.x,offset.y,offset.z);
                if(!attack&&owner.swinging){attack=true;time=owner.getAttackAnim(pt)*14;}
                // Soul tether from owner shoulder to spirit chest (hide in local F1 to keep sightline clear)
                if(SpellMotion.quality()>0&&!(owner==mc.player&&mc.options.getCameraType().isFirstPerson())){
                    tetherVec=owner.getPosition(pt).add(0,1.25,0).subtract(point);
                }
            }
            // Soul tether ribbon in pre-rotation local space
            if(tetherVec!=null&&tetherVec.lengthSqr()>.08&&tetherVec.lengthSqr()<64){
                var tLayer=new SolLayers(buf,ps.last().pose());
                var tPts=new java.util.ArrayList<Vec3>();
                for(int i=0;i<=10;i++){
                    double u=i/10.0;
                    double arch=Math.sin(u*Math.PI)*(.22+.06*Math.sin(life*.18+u*4));
                    tPts.add(new Vec3(tetherVec.x*u,1.28+(tetherVec.y-1.28)*u+arch,tetherVec.z*u));
                }
                tLayer.strip(tPts,.038,0x67f2fd,.58,true);
            }
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-yaw));
            float targetHeight = ward ? 2.95f : 2.65f;
            float baseScale = targetHeight/SolBlockModel.heightOf("ho_linh_stand",2);
            float bob = (float) Math.sin(life * 0.14) * 0.09f;
            boolean highFx = SpellMotion.quality()>0 && e.distanceToSqr(mc.player)<1296;
            boolean allowGlow = highFx && !SolMagicClient.reducedFlash;
            if (ward) {
                if(highFx){
                    ps.pushPose();ps.translate(0,1.38,-.84);
                    SolBlockModel.renderClip("khien_linh_che_chu",ps,buf,1.36f,180,0,0,.78f,LightTexture.FULL_BRIGHT,true,"loop",time);
                    ps.popPose();
                }
                var halo = new SolLayers(buf, ps.last().pose());
                // Two counter-rotating ward rune rings
                for (int j = 0; j < 4; j++) {
                    var botPts = new java.util.ArrayList<Vec3>();
                    var topPts = new java.util.ArrayList<Vec3>();
                    for (int i = 0; i <= 20; i++){
                        botPts.add(SpellMaterials.ray(j * Math.PI / 2 + i * .073 + life * .022).scale(1.30).add(0, 0.08, 0));
                        topPts.add(SpellMaterials.ray(j * Math.PI / 2 + i * .073 - life * .030).scale(1.05).add(0, 1.15, 0));
                    }
                    halo.strip(botPts, .058, 0x67f2fd, .84, true);
                    halo.strip(topPts, .042, 0xffe49c, .62, true);
                }
            }
            ps.translate(0,ward?.25+bob:bob,0);
            // Spectral tail: 3 gently twisting energy ribbons flowing beneath the spirit torso
            if(highFx){
                var tail=new SolLayers(buf,ps.last().pose());
                for(int r=0;r<3;r++){
                    double ang0=r*(Math.PI*2/3.0)+life*.09;
                    var pts=new java.util.ArrayList<Vec3>();
                    for(int i=0;i<=8;i++){
                        double u=i/8.0;
                        double swirl=ang0+u*1.7;
                        double rad=.16*(1.0-u*.72)+.06*Math.sin(life*.22+u*3);
                        pts.add(new Vec3(Math.cos(swirl)*rad,1.05-u*1.12,Math.sin(swirl)*rad-.06));
                    }
                    tail.strip(pts,.052,r==0?0x67f2fd:0x2b6fff,.52,true);
                }
                // Slowly spinning 3D halo accent behind shoulders
                ps.pushPose();
                ps.translate(0,1.95,-.52);
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(life*1.4f));
                SolBlockModel.renderClip("hao_quang_hop_linh",ps,buf,.48f,0,0,0,.44f,LightTexture.FULL_BRIGHT,true,"loop",life);
                ps.popPose();
            }
            var frame=SpiritAnimState.resolveStand(e,owner,mode,life);
            String action=frame.clip();
            float animAge=frame.age();
            boolean showContact=frame.attacking()&&allowGlow&&SpiritAnimState.nearContact(action,animAge);
            // Attack afterimages + 3D strike arc synced to authored visual contact ticks
            if(frame.attacking()&&allowGlow){
                SolBlockModel.renderClip("ho_linh_stand",ps,buf,baseScale*1.02f,0,0,0,.28f,LightTexture.FULL_BRIGHT,true,action,Math.max(0f,animAge-2f));
                SolBlockModel.renderClip("ho_linh_stand",ps,buf,baseScale*1.05f,0,0,0,.14f,LightTexture.FULL_BRIGHT,true,action,Math.max(0f,animAge-4f));
                if(showContact){
                    var arcLayer=new SolLayers(buf,ps.last().pose());
                    var arcPts=new java.util.ArrayList<Vec3>();
                    for(int i=0;i<=12;i++){
                        double u=i/12.0;
                        double a=-1.05+u*2.10;
                        arcPts.add(new Vec3(Math.sin(a)*1.38,1.35+Math.cos(a)*.28,Math.cos(a)*1.12));
                    }
                    arcLayer.strip(arcPts,.095,action.equals("counter")?0xffe49c:0x8ef8ff,.78,true);
                }
            }
            // Main Spectral Sovereign Stand
            SolBlockModel.renderClip("ho_linh_stand",ps,buf,baseScale,0,0,0,.96f,LightTexture.FULL_BRIGHT,false,action,animAge);
            // Pulsing translucent Ghost Shell aura
            if(allowGlow){
                float pulse=.18f+.08f*(float)Math.sin(life*.22);
                SolBlockModel.renderClip("ho_linh_stand",ps,buf,baseScale*1.045f,0,0,0,pulse,LightTexture.FULL_BRIGHT,true,action,animAge);
            }
            ps.popPose();
        }
    }
}
