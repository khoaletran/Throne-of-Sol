package sol.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.item.*;
@Mixin(net.minecraft.client.renderer.entity.ItemRenderer.class)
abstract class BladeItem {
    @Inject(method="render",at=@At("HEAD"),cancellable=true)
    private void blade(ItemStack stack,ItemDisplayContext context,boolean left,PoseStack ps,MultiBufferSource buf,int light,int overlay,net.minecraft.client.resources.model.BakedModel model,CallbackInfo ci){
        // R3 handheld 3D Reward Chest + R2 opening VFX (fallback to 2D icon in GUI/GROUND/FIXED)
        if(stack.is(sol.SolItems.SOL_REWARD_CHEST.get())){
            boolean icon=context==ItemDisplayContext.GUI||context==ItemDisplayContext.FIXED||context==ItemDisplayContext.GROUND;
            if(icon)return;
            ps.pushPose();
            if(context.firstPerson()){
                ps.translate(left?-.10:.10,-.20,-.28);
                ps.mulPose(Axis.YP.rotationDegrees(left?25f:-25f));
                ps.mulPose(Axis.XP.rotationDegrees(12f));
            }else{
                ps.translate(0,-.08,.12);
            }
            if(context.firstPerson())sol.magic.MythicFilm.hand(ps,left);
            sol.magic.SolBlockModel.renderClip("equipment/sol_reward_chest",ps,buf,1,0,0,0,1,light,false,"idle",0);
            ps.popPose();ci.cancel();return;
        }
        String pKatana=sol.SolItems.planetaryKatanaSlug(stack);
        String pSaya=sol.SolItems.planetarySayaSlug(stack);
        if(pKatana!=null||pSaya!=null){
            boolean isSaya=pSaya!=null;
            String id=isSaya?pSaya:pKatana;
            var mesh=sol.magic.SolBlockModel.get(id);
            if(mesh==null)return;
            boolean icon=context==ItemDisplayContext.GUI||context==ItemDisplayContext.FIXED||context==ItemDisplayContext.GROUND;
            ps.pushPose();
            float scale;
            if(icon){
                scale=(context==ItemDisplayContext.GROUND?.70f:1.06f)/Math.max(.1f,mesh.height);
                ps.mulPose(Axis.ZP.rotationDegrees(-43f));
                ps.translate(0,-(mesh.minY+mesh.height*.5f)*scale,0);
            }else if(isSaya&&!context.firstPerson()){
                ps.translate(left?.0014:-.0014,.0586,.07465);
                ps.mulPose(Axis.XP.rotationDegrees(71.91f));
                ps.mulPose(Axis.YP.rotationDegrees(left?-87.25f:87.25f));
                ps.mulPose(Axis.ZP.rotationDegrees(left?145.41f:124.59f));
                scale=1.15f;
                ps.translate(0,-.069f*scale,0);
            }else if(context.firstPerson()){
                ps.translate(left?-.07:.07,isSaya?-.25:-.145,-.23);
                ps.mulPose(Axis.YP.rotationDegrees(left?90f:-90f));
                ps.mulPose(Axis.ZP.rotationDegrees(left?20f:-20f));
                if(!isSaya)ps.mulPose(Axis.YP.rotationDegrees(180f));
                scale=.90f;
            }else{


                ps.mulPose(Axis.YP.rotationDegrees(left?90f:-90f));
                ps.mulPose(Axis.ZP.rotationDegrees(left?-10f:10f));
                if(!isSaya)ps.mulPose(Axis.YP.rotationDegrees(180f));
                scale=1.15f;
            }
            if(!icon&&!isSaya&&(!context.firstPerson()||!sol.magic.BladeTrace.sheathed()))
                ps.translate(0,.125f*scale,0);
            if(!isSaya&&context.firstPerson()){
                if(sol.magic.BladeTrace.sheathed()){
                    ps.translate(0,-.069f*scale,0);
                    sol.magic.SolBlockModel.render("saya_"+id.substring(7),ps,buf,scale,0,0,0,1,light,false);
                    sol.magic.SolBlockModel.renderKatanaHilt(id,ps,buf,scale,light,.072f);
                    ps.popPose();ci.cancel();return;
                }
                sol.magic.BladeTrace.sample(net.minecraft.client.Minecraft.getInstance().player,ps,buf,id,scale);
            }
            sol.magic.SolBlockModel.render(id,ps,buf,scale,0f,0f,0f,1.0f,light,false);
            ps.popPose();ci.cancel();return;
        }
        boolean saya=sol.SolItems.kiemHonSaya(stack),great=sol.SolItems.kiemHonGreat(stack);
        String bossModel=sol.SolItems.bossGearModelId(stack);
        if(bossModel!=null){
            boolean icon=context==ItemDisplayContext.GUI||context==ItemDisplayContext.FIXED||context==ItemDisplayContext.GROUND;
            if(icon)return; // Use Bò Sữa's approved R2 2D inventory sprites.

            var mesh=sol.magic.SolBlockModel.get(bossModel);
            if(mesh==null)return;
            String rawId=sol.SolItems.bossGearId(stack);
            if("vespera_mirror_grimoire".equals(rawId)){ci.cancel();return;} // Vespera renders as 2 floating mirrors only.
            boolean first=context.firstPerson();
            float sign=left?-1:1;
            float scale=switch(rawId){
                case "gaia_root_grimoire" -> 1.08f;
                case "ares_warbanner_spear","nereion_abyss_trident" -> .59f;
                case "guardian_key_mace","guardian_storm_hammer","guardian_venom_bell" -> .56f;
                case "guardian_tide_shield" -> .61f;
                case "jovian_storm_grimoire","vespera_mirror_grimoire","ourion_star_grimoire" -> .78f;
                default -> .64f;
            };
            var player=net.minecraft.client.Minecraft.getInstance().player;
            ps.pushPose();
            if(rawId.startsWith("guardian_")){
                boolean shield=rawId.equals("guardian_tide_shield"),bell=rawId.equals("guardian_venom_bell"),key=rawId.equals("guardian_key_mace");
                if(shield){
                    if(first){
                        scale*=.62f;
                        ps.translate(.08*sign,-.12,-.26);
                        if(player!=null&&player.isBlocking())ps.translate(-.10*sign,.06,.04);
                        ps.mulPose(Axis.YP.rotationDegrees(180f-12f*sign));
                    }else{
                        ps.translate(.04*sign,-.04,.04);
                        ps.mulPose(Axis.YP.rotationDegrees(left?-90f:90f));
                    }
                }else{
                    // Match Epic Fight hand-space axes of working greatsword/axe weapons (no XP 58/78/ZP -32 flip).
                    if(first){
                        scale*=.73f;
                        ps.translate(.045*sign,-.14,-.21);
                        ps.mulPose(Axis.XP.rotationDegrees(-16));
                    }else{
                        ps.translate(0,bell?-.10:-.13,0);
                    }
                    if(key)ps.mulPose(Axis.YP.rotationDegrees(90f*sign));
                    else if(bell)ps.mulPose(Axis.YP.rotationDegrees(180f));
                }
            }else{
                // Epic Fight has already applied the active moveset's correction matrix.
                // Do not apply a second world pitch or an outward swing to its Tool axis.
                boolean book=rawId.endsWith("_grimoire");
                boolean disc=rawId.equals("mercurios_disc");
                boolean scythe=rawId.equals("kronar_chrono_scythe");
                if(first){
                    scale*=book?.68f:.73f;
                    ps.translate(.045*sign,-.14,-.21);
                    ps.mulPose(Axis.XP.rotationDegrees(book?-36:-16));
                }else{
                    ps.translate(0,-.13,0);
                    if(book)ps.mulPose(Axis.XP.rotationDegrees(-28));
                }
                float roll=book?(first?-34:0):disc?(first?-18:0):scythe?90:-90;
                ps.mulPose(Axis.YP.rotationDegrees(sign*roll));
                if(book){
                    // grip_socket, expressed in exported model metres.
                    ps.translate(.03125*scale,.25625*scale,.11875*scale);
                }
            }
            sol.magic.SolBlockModel.renderClip(bossModel,ps,buf,scale,0,0,0,1,light,false,"idle",player==null?0:player.tickCount);
            if("ourion_star_grimoire".equals(rawId)&&first){
                ps.pushPose();
                ps.translate(0,.42*scale,0);
                sol.magic.SolBlockModel.renderClip("equipment/ourion_ice_star_aura",ps,buf,scale*.62f,0,0,0,.92f,
                    net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,true,"orbit",player==null?0:player.tickCount);
                ps.popPose();
            }
            ps.popPose();ci.cancel();return;
        }
        if(!saya&&!sol.SolItems.kiemHonBlade(stack))return;
        int tier=sol.SolItems.kiemHonTier(stack);
        String id="kiem_hon_"+(saya?"saya":great?"greatsword":"katana")+"_c"+tier;
        var mesh=sol.magic.SolBlockModel.get(id);
        if(mesh==null)return;
        boolean icon=context==ItemDisplayContext.GUI||context==ItemDisplayContext.FIXED||context==ItemDisplayContext.GROUND;
        if(great&&!icon){
            var tag=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if(tag!=null&&tag.copyTag().getBoolean("sol_ride")){ci.cancel();return;}
        }
        ps.pushPose();
        float scale;
        if(icon){
            // Mesh origin is at the grip (or saya mouth), never the texture centre.
            scale=(context==ItemDisplayContext.GROUND?.70f:1.06f)/Math.max(.1f,mesh.height);
            ps.mulPose(Axis.ZP.rotationDegrees(-43f));
            ps.translate(0,-(mesh.minY+mesh.height*.5f)*scale,0);
        }else if(saya&&!context.firstPerson()){
            // Epic Fight's sheath is rendered in the corrected offhand/chest space.
            // Standard sheath upper cap (mouth) = centre of the native gold collar.
            // Its lower end extends down the hip, opposite to the held blade.
            ps.translate(left?.0014:-.0014,.0586,.07465);
            ps.mulPose(Axis.XP.rotationDegrees(71.91f));
            ps.mulPose(Axis.YP.rotationDegrees(left?-87.25f:87.25f));
            ps.mulPose(Axis.ZP.rotationDegrees(left?145.41f:124.59f));
            scale=1.15f;
        }else if(context.firstPerson()){
            // Apply an explicit grip anchor in ItemRenderer's incoming hand space.
            // Model blade axis +Y replaces the native diagonal sprite axis.
            ps.translate(left?-.07:.07,-.25,-.23);
            ps.mulPose(Axis.YP.rotationDegrees(left?90f:-90f));
            ps.mulPose(Axis.ZP.rotationDegrees(left?20f:-20f));
            if(!great&&!saya)ps.mulPose(Axis.YP.rotationDegrees(180f));
            scale=.90f;
        }else{
            // Vanilla and Epic Fight both use THIRD_PERSON_* here; use their
            // native item-space grip anchor instead of centering the custom mesh.
            ps.translate(0,-.18,.08);
            ps.mulPose(Axis.YP.rotationDegrees(left?90f:-90f));
            ps.mulPose(Axis.ZP.rotationDegrees(left?-10f:10f));
            if(!great&&!saya)ps.mulPose(Axis.YP.rotationDegrees(180f));
            scale=1.15f;
        }
        sol.magic.SolBlockModel.render(id,ps,buf,scale,0f,0f,0f,1.0f,light,false);
        ps.popPose();ci.cancel();
    }
}
