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
            int mode=e.getEntityData().get(SolCloneEntity.FORM);
            boolean ward=mode==2||mode==5;
            boolean attack=mode==5||mode==6||mode==8;
            float time=e.tickCount-e.clipStart+pt;
            ps.pushPose();
            if(!ward&&e.owner() instanceof net.minecraft.world.entity.LivingEntity owner){
                yaw=owner.getViewYRot(pt);
                var point=mode==8?owner.getEyePosition(pt).add(owner.getViewVector(pt).scale(3.2)).add(0,-.5,0)
                    :SolCloneEntity.followPoint(owner.getPosition(pt),yaw);
                var offset=point.subtract(e.getPosition(pt));
                ps.translate(offset.x,offset.y,offset.z);
                if(!attack&&owner.swinging){attack=true;time=owner.getAttackAnim(pt)*14;}
            }
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-yaw));
            float targetHeight = ward ? 2.95f : 2.65f;
            float bob = (float) Math.sin((e.tickCount + pt) * 0.14) * 0.09f;
            if (ward) {
                var halo = new SolLayers(buf, ps.last().pose());
                for (int j = 0; j < 4; j++) {
                    var points = new java.util.ArrayList<net.minecraft.world.phys.Vec3>();
                    for (int i = 0; i <= 20; i++)
                        points.add(SpellMaterials.ray(j * Math.PI / 2 + i * .073 + e.tickCount * .015).scale(1.25).add(0, 0.08, 0));
                    halo.strip(points, .055, 0x67f2fd, .82, true);
                }
            }
            ps.translate(0,ward?.25+bob:bob,0);
            String action=attack?"attack":ward?"guard":"idle";
            SolBlockModel.renderClip("ho_linh_stand",ps,buf,targetHeight/SolBlockModel.heightOf("ho_linh_stand",2),
                0,0,0,.96f,LightTexture.FULL_BRIGHT,false,action,action.equals("idle")?e.tickCount+pt:time);
            ps.popPose();
        }
    }
}
