package sol.magic;
import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.neoforge.network.PacketDistributor;

final class ChargeFx {
    record State(SolMagicNet.MagicChargeStatePayload msg,long when){}
    static final Map<Integer,State> active=new HashMap<>();
    private static int held=-1;
    private static final Map<Integer,net.minecraft.client.resources.sounds.SimpleSoundInstance> drags=new HashMap<>();
    private static void stopDrag(int id){
        var loop=drags.remove(id);
        if(loop!=null)Minecraft.getInstance().getSoundManager().stop(loop);
    }
    static boolean punching(int id){
        var state=active.get(id);
        return state!=null&&state.msg.powerId().equals("sol_ho_linh")&&state.msg.slot()==1;
    }
    static void reset(){for(int id:List.copyOf(drags.keySet()))stopDrag(id);active.clear();held=-1;MicroPixelFx.reset();}
    static boolean live(int id){return active.containsKey(id);}
    static float progress(int id){var s=active.get(id);return s==null?0:Math.min(1,s.msg.ticks()/(float)s.msg.maxTicks());}
    static void update(SolMagicNet.MagicChargeStatePayload m){
        var mc=Minecraft.getInstance();
        if(mc.level==null)return;
        var power=SolMagicRegistry.power(m.powerId());
        if(power==null||m.slot()<0||m.slot()>=power.skills().size())return;
        var skill=power.skills().get(m.slot());
        if(m.ticks()==0){
            stopDrag(m.caster());
            if(skill.slug().equals("vet_rach")){
                var loop=new net.minecraft.client.resources.sounds.SimpleSoundInstance(
                    net.minecraft.resources.ResourceLocation.parse("solrpg:magic.rift_drag_hold"),
                    net.minecraft.sounds.SoundSource.PLAYERS,.48f,1,mc.level.random,true,0,
                    net.minecraft.client.resources.sounds.SoundInstance.Attenuation.LINEAR,
                    m.x(),m.y(),m.z(),false);
                mc.getSoundManager().play(loop);
                drags.put(m.caster(),loop);
            }else if(skill.castMode().equals("CHARGE")){
                var caster=mc.level.getEntity(m.caster());
                if(caster!=null)MagicAudio.layer("rise",power.slug(),caster.position(),.27f);
            }
        }
        active.put(m.caster(),new State(m,mc.level.getGameTime()));
    }
    static void stop(SolMagicNet.MagicChargeCancelPayload m){
        var mc=Minecraft.getInstance();
        stopDrag(m.caster());
        var state=active.remove(m.caster());
        if(state==null||mc.level==null)return;
        if(m.reason()==0 && state.msg.maxTicks()>36 && !state.msg.powerId().equals("sol_hat_nhan")){
            var v=state.msg;
            MagicAudio.layer("tail",SolMagicRegistry.power(v.powerId()).slug(),new Vec3(v.x(),v.y(),v.z()),.42f);
        }
        if(state.msg.powerId().equals("sol_cat_khong_gian"))return;
        var e=mc.level.getEntity(m.caster());
        if(e==null)return;
        for(int i=0;i<SpellMotion.budget(12);i++)
            mc.level.addParticle(m.reason()==0?ParticleTypes.END_ROD:ParticleTypes.POOF,e.getX(),e.getY()+1.3,e.getZ(),Math.sin(i)*.14,.08,Math.cos(i)*.14);
    }
    static void input(Minecraft mc,KeyMapping key){
        active.values().removeIf(s->{
            if(Math.abs(mc.level.getGameTime()-s.when)<=8)return false;
            stopDrag(s.msg.caster());
            return true;
        });
        boolean press=false;
        while(key.consumeClick())press=true;
        int slot=SolMagicClientState.activeSlot();
        if(held>=0 && slot!=held){
            // Selection already cancels the old session on the server.
            held=-1;
        }
        if(mc.screen!=null||!mc.player.isAlive()||mc.player.isSpectator()||!SolMagicClientState.hasPower()){
            if(held>=0)PacketDistributor.sendToServer(new SolMagicNet.MagicChargeCancelPayload(mc.player.getId(),(byte)1));
            held=-1;return;
        }
        if(press && held>=0 && !active.containsKey(mc.player.getId()))held=-1;
        if(press&&held<0){
            held=slot;
            PacketDistributor.sendToServer(new SolMagicNet.MagicChargeStartPayload(slot,net.minecraft.client.gui.screens.Screen.hasShiftDown()||mc.options.keyShift.isDown()));
        }
        if(held>=0&&!key.isDown()){
            PacketDistributor.sendToServer(new SolMagicNet.MagicChargeReleasePayload(held));held=-1;
        }
    }
    static void hud(GuiGraphics g){
        var mc=Minecraft.getInstance();
        if(mc.player==null)return;
        var state=active.get(mc.player.getId());
        int x=g.guiWidth()/2,y=g.guiHeight()/2;
        if(state==null){
            if(mc.level==null)return;
            float rp=RelicV2.chargeProgress(mc.level.getGameTime());
            if(rp<0f)return;
            for(int i=0;i<=36;i++){
                double a=Math.PI*(.15+.7*i/36.);
                int u=x+(int)(Math.cos(a)*22),v=y+(int)(Math.sin(a)*22);
                int n=i==8||i==20||i==36?3:1;
                g.fill(u,v,u+n,v+n,i<=36*rp?0xffffda73:0x99645a57);
            }
            g.drawCenteredString(mc.font,rp>=1f?"Sẵn sàng · Thả":"Tụ lực · "+Math.round(100*rp)+"%",x,y+28,0xffffdf97);
            return;
        }
        var m=state.msg;
        if(m.slot()==0 && m.powerId().equals("sol_cat_khong_gian")){
            g.drawCenteredString(mc.font,"A → B   ·   Thả để chém",x,y+26,0xffe7efff);
            return;
        }
        for(int i=0;i<=36;i++){
            double a=Math.PI*(.15+.7*i/36.);
            int u=x+(int)(Math.cos(a)*22),v=y+(int)(Math.sin(a)*22);
            int n=i==8||i==20||i==36?3:1;
            g.fill(u,v,u+n,v+n,i<=36*progress(m.caster())?0xffffda73:0x99645a57);
        }
        if(m.powerId().equals("sol_cu_the")){
            g.drawCenteredString(mc.font,"Giữ · "+Math.round(100*progress(m.caster()))+"%",x,y+28,0xffffdf97);
            return;
        }
        if(m.powerId().equals("sol_anh_sang")&&m.slot()==4){
            g.drawCenteredString(mc.font,m.y()<mc.level.getMinBuildHeight()?"Không có điểm rơi":"Hội Tụ · "+Math.round(100*progress(m.caster()))+"%",x,y+28,0xffffae48);
            return;
        }
        g.drawCenteredString(mc.font,m.maxTicks()>36?"Duy trì":switch(m.tier()){case 1->"I";case 2->"II";case 3->"III";default->"·";},x,y+28,0xffffdf97);
    }
    static String material(String power){
        return switch(power){
            case "hoa"->"fire_0";case "hat_nhan"->"blue_ice";case "bang"->"blue_ice";case "moc"->"oak_log";
            case "thuy"->"water_still";case "thach"->"basalt_side";case "ho_linh"->"prismarine_bricks";
            case "loi","khe_gio","dich_chuyen"->"amethyst_block";case "trong_luc","bong_toi","cat_khong_gian"->"crying_obsidian";
            case "anh_sang","nemea"->"glowstone";case "kiem_linh","cu_the"->"iron_block";
            case "to_tuyen"->"cobweb";
            default->"sea_lantern";
        };
    }
    static void signature(SpellMaterials b,String key,String tile,Vec3 o,Vec3 c,Vec3 dir,Vec3 side,double r,double t,int tint){
        Vec3 y=new Vec3(0,1,0),front=dir.multiply(1,0,1).normalize();
        double phase=t*.11;
        switch(key){
            case "trong_luc" -> {
                boolean fire=false;
                int n=SpellMotion.quality()==0?10:18;
                for(int j=0;j<n/2;j++)for(int i=0;i<n;i++){
                    double lat=j*2*Math.PI/n,ang=i*2*Math.PI/n+phase*.54,step=2*Math.PI/n;
                    var a=SpellMaterials.ray(ang);var z=SpellMaterials.ray(ang+step);
                    Vec3 lo=c.add(0,-r*Math.cos(lat),0),hi=c.add(0,-r*Math.cos(lat+step),0);
                    double l=r*Math.sin(lat),h=r*Math.sin(lat+step);
                    String surface=fire?(j%3==0?"shroomlight":"glowstone"):(i%3==0?"blackstone":"basalt_side");
                    b.panel(surface,lo.add(a.scale(l)),lo.add(z.scale(l)),hi.add(z.scale(h)),hi.add(a.scale(h)),fire?0xff9135:0xddddee,1);
                    if(fire&&i%2==0&&j%2==0)b.tuft("fire_0",lo.add(a.scale(l*1.04)),r*(.49+.3*Math.sin(i+t*.3)),ang,0xffe357,1);
                    if(!fire&&i%4==0&&j%3==1)b.block("obsidian",lo.add(a.scale(l*1.22)),.19*r,ang,0xffffff,1);
                }
            }
            case "loi" -> {
                Vec3 a=c.subtract(side.scale(1.88*r));
                for(int i=1;i<=20;i++){
                    double k=i*.1-1;
                    double j=Math.sin(i*137.21+Math.floor(t*.5)*58.23);
                    Vec3 q=c.add(side.scale(r*k*1.88)).add(0,r*(.3*j+.16*Math.sin(i*.45)),0).add(front.scale(.21*j*r));
                    b.timber("light_blue_stained_glass",a,q,.056*r,.056*r,0,0xaebeff,.53f);
                    b.timber("white_concrete",a,q,.019*r,.019*r,0,0xe4fcff,1);
                    if(i%4==2){
                        var fork=q.add(side.scale(.26*r)).add(0,.54*j*r,0);
                        b.timber("sea_lantern",q,fork,.019*r,.019*r,0,0x88aaff,1);
                        b.timber("white_concrete",fork,fork.add(.26*j*r,-.18*r,0),.011*r,.011*r,0,0x99dfff,1);
                    }
                    a=q;
                }
            }
            case "thuy","gio" -> {
                boolean sea=key.equals("thuy");
                for(int j=0;j<(sea?1:2);j++)for(int i=0;i<32;i++){
                    double h=i/32.,a=phase*(j==0?1:-1)+i*.53+j*3.14;
                    Vec3 q=c.add(SpellMaterials.ray(a).scale(r*(h+.27))).add(0,r*(2*h-1),0);
                    Vec3 v=c.add(SpellMaterials.ray(a+.55).scale(r*(h+.3))).add(0,r*(2*h-.94),0);
                    b.timber(sea?"water_still":"white_stained_glass",q,v,r*(sea?.14:.038),r*.076,0,sea?0x46bdf7:0xafffe9,.9f);
                }
            }
            case "bang" -> {
                for(int i=0;i<6;i++){
                    Vec3 p=c.add(SpellMaterials.ray(i*Math.PI/3+phase*.44).scale(r*1.28));
                    b.crystal(p.add(0,-r,0),y.scale(2.3*r),r*.24,i,1);
                    MicroPixelFx.cloud(b,p,t+i,r*.29,"packed_ice",0xafffff);
                }
            }
            case "bong_toi","cat_khong_gian" -> {
                boolean eclipse=key.equals("bong_toi");
                for(int i=0;i<24;i++){
                    double a=i*Math.PI/12,h=a+Math.PI/12;
                    double width=eclipse?1:.115;
                    Vec3 v=side.scale(r*width*Math.cos(a)).add(0,r*Math.sin(a),0);
                    Vec3 w=side.scale(r*width*Math.cos(h)).add(0,r*Math.sin(h),0);
                    if(!eclipse){
                        v=v.add(side.scale(r*.19*Math.sin(a)*Math.sin(a*4)));
                        w=w.add(side.scale(r*.19*Math.sin(h)*Math.sin(h*4)));
                    }
                    b.panel("black_concrete",c,c.add(v),c.add(w),c,0xffffff,1);
                    b.timber("white_concrete",c.add(v),c.add(w),.028*r,.024*r,0,eclipse?0xe496ff:0xff3850,1);
                    if(eclipse&&i%2==0)b.timber("purple_stained_glass",c.add(v),c.add(v.scale(1.32+.2*Math.sin(t*.3+i))).add(w.scale(.14)),.045*r,.031*r,0,0xde81ff,.7f);
                }
            }
            case "anh_sang" -> {
                b.timber("sea_lantern",c.subtract(dir.scale(r*2)),c.add(dir.scale(2*r)),r*.105,r*.105,0,0xffeca0,1);
                b.crystal(c.add(dir.scale(r*2)),dir.scale(1.3*r),r*.28,phase,1);
                b.timber("gold_block",c.subtract(side.scale(r*.63)),c.add(side.scale(r*.63)),.07*r,.07*r,0,0xffffff,1);
            }
            case "moc" -> {
                for(int i=0;i<3;i++){
                    Vec3 p=c.subtract(dir.scale(r));
                    for(int j=1;j<=10;j++){
                        Vec3 q=c.add(dir.scale((j*.21-1)*r)).add(side.scale(Math.cos(j*.66+2.094*i+phase)*r*.56)).add(0,r*.56*Math.sin(j*.66+2.094*i+phase),0);
                        b.timber("oak_log",p,q,.12*r,.12*r,0,0xffffff,1);
                        if(j%3==0)b.tuft("fern",q,.63*r,i+j,0xaaff73,1);p=q;
                    }
                }
            }
            case "thach" -> {
                for(int i=-3;i<=3;i++){
                    Vec3 q=c.add(side.scale(r*i*.52));
                    b.timber("basalt_side",q.add(0,-r,0),q.add(0,r*(1.5-.29*Math.abs(i)),0),r*.24,r*.35,i,0xffffff,1);
                }
            }
            case "khe_gio" -> {
                for(int i=0;i<12;i++){
                    double a=i*Math.PI/6;
                    Vec3 q=side.scale(Math.sin(a)).add(0,Math.cos(a),0);
                    b.timber("prismarine_bricks",c.add(q.scale(.78*r)),c.add(q.scale(r)),.04*r,.04*r,0,0x77ffda,1);
                }
                for(int j=1;j<=2;j++)b.timber("gold_block",c,c.add(side.scale(Math.sin(phase*j)*r*.42*j)).add(0,Math.cos(phase*j)*r*.42*j,0),r*.034,r*.034,0,0xffffff,1);
            }
            case "dich_chuyen","to_tuyen" -> {
                boolean warp=key.equals("dich_chuyen");
                int n=warp?3:8;
                for(int i=0;i<n;i++){
                    Vec3 q=c.add(SpellMaterials.ray(i*6.283/n+phase*.42).scale(r*1.45));
                    Vec3 next=c.add(SpellMaterials.ray((i+1)*6.283/n+phase*.42).scale(r*1.45));
                    b.timber(tile,q,next,.032*r,.032*r,0,tint,1);
                    if(warp)b.crystal(q,y.scale(r),r*.16,i,1);
                    else b.timber("white_concrete",q,c.add(0,r,0),.019*r,.019*r,0,0xffffff,.96f);
                }
            }
            case "phan_than","ho_linh" -> {
                for(int i=-1;i<=1;i++){
                    Vec3 q=c.add(side.scale(i*r)).add(0,-Math.abs(i)*.36*r,0);
                    b.block(tile,q.add(0,r*.46,0),.22*r,phase,tint,.86f);
                    b.timber(tile,q.add(0,-.53*r,0),q.add(0,.18*r,0),.24*r,.15*r,i,tint,.81f);
                    if(key.equals("ho_linh")&&i!=0)b.timber("prismarine_bricks",q,q.add(side.scale(i*r)).add(0,r,0),.17*r,.08*r,0,tint,1);
                }
            }
            case "fenrir","nemea","roc" -> {
                for(int j:new int[]{-1,1})for(int i=0;i<5;i++){
                    Vec3 q=c.add(side.scale(j*r*(.32+i*.19)));
                    if(key.equals("roc"))b.timber("quartz_block_side",q,q.add(side.scale(r*j*(1+i*.23))).add(0,r*(1.2-i*.31),0),.09*r,.05*r,i,tint,1);
                    else if(key.equals("fenrir"))b.crystal(q.add(0,.5*r,0),dir.add(0,-.9,0).scale(r),.13*r,i,1);
                    else b.timber("gold_block",q,q.add(side.scale(j*r*.32)).add(0,r*(1.4-i*.23),0),.12*r,.16*r,i,tint,1);
                }
            }
            case "cu_the" -> {
                b.block(tile,c,r*.64,phase,tint,1);
                for(int i=0;i<4;i++)b.block("smooth_stone",c.add(front.scale(.65*r)).add(side.scale((i-1.5)*r*.38)),r*.19,0,0xffffff,1);
            }
            case "hat_nhan" -> {
                for(int i=0;i<12;i++){
                    Vec3 d=SpellMaterials.ray(i*Math.PI/6+phase);
                    Vec3 q=o.add(d.scale(1.7*r)).add(0,.1,0);
                    for(int j=1;j<=6;j++){
                        double a=j*Math.PI/12;
                        Vec3 v=o.add(d.scale(Math.cos(a)*1.7*r)).add(0,.1+Math.sin(a)*1.7*r,0);
                        b.timber("light_blue_stained_glass",q,v,.05*r,.05*r,i,0x7ad8ff,.79f);q=v;
                    }
                }
            }
        }
    }
    static void render(PoseStack pose,Vec3 cam,float pt){
        if(active.isEmpty()&&SpellMotion.actions.isEmpty()&&MicroPixelFx.clear())return;
        var mc=Minecraft.getInstance();
        var buf=SolBlockModel.spellBuffers();
        pose.pushPose();pose.translate(-cam.x,-cam.y,-cam.z);
        var blocks=new SpellMaterials(buf,pose.last().pose(),1);
        MicroPixelFx.silhouettes(blocks,pt);
        for(var entry:SpellMotion.actions.entrySet()){
            var action=entry.getValue();
            var caster=mc.level.getEntity(entry.getKey());
            if(action.key.equals("cat_khong_gian")||action.hasMeleeModel()||caster==null||action.age>10||caster.distanceToSqr(cam)>2304)continue;
            var o=caster.getPosition(pt);var dir=caster.getViewVector(pt);var side=dir.cross(new Vec3(0,1,0)).normalize();
            var c=o.add(0,1.35,0).add(dir.scale(1.05));
            double r=.7*Math.sin((action.age+pt)*Math.PI/11);
            SolLayers.stream(buf,pose.last().pose(),action.key,o.add(0,1.13,0),dir,side,(action.age+pt)/11,action.slot);
            switch(action.key){
                case "fenrir","nemea","roc","phan_than","ho_linh"->signature(blocks,action.key,material(action.key),o,c,dir,side,r,action.age,action.color);
                case "kiem_linh"->MicroPixelFx.cloud(blocks,c.add(dir.scale(action.age*.38)),action.age,.58,"iron_block",action.color);
            }
        }
        for(var state:active.values()){
            var m=state.msg;var e=mc.level.getEntity(m.caster());
            if(e==null)continue;
            var p=SolMagicRegistry.power(m.powerId());
            var sk=SolMagicClient.display(p,m.slot(),e);
            var tile=material(p.slug());
            double t=m.ticks()+Math.clamp(mc.level.getGameTime()-state.when+pt,0,2);
            double f=Math.min(1,t/m.maxTicks()),scale=ChargeSystem.scale(f);
            Vec3 origin=e.getPosition(pt),dir=e.getViewVector(pt),side=dir.cross(new Vec3(0,1,0)).normalize();
            Vec3 palm=origin.add(0,e.getEyeHeight()-.19,0).add(dir.scale(.96)).add(side.scale(.49));
            Vec3 c=m.slot()==4?origin.add(0,3.12,0):palm;
            Vec3 mark=new Vec3(m.x(),m.y(),m.z());
            if(!sk.slug().equals("rung_thuc")&&sk.castMode().equals("CHARGE")){
                Vec3 socket=m.slot()==4?c:palm;
                var fx=Ultra.open(new MagicScene(pose,buf,.91f,(float)t,m.maxTicks()),socket,4,m.caster());
                if(fx!=null){
                    var draw=new MasterFx(fx,p.slug());
                    double size=(.18+.57*f)*(m.slot()<2?1:Sculpt.squeeze((m.maxTicks()-t)*(m.slot()==4?1:2.5)));
                    double remaining=m.maxTicks()-t;
                    boolean heavy=m.slot()==4;
                    double squeeze=heavy?Sculpt.squeeze(remaining):m.slot()>=2?Sculpt.squeeze(remaining*2.5):1;
                    draw.spiral(socket,(1.18+1.32*f)*squeeze,1.71*squeeze,.024+.026*f,6+(int)(9*f));
                    if(heavy&&f>.24){
                        double r=(.38+.64*f)*squeeze;
                        draw.rim(socket,side,dir.cross(side),r,.12,-t*.082,4.82,0x08060e,.73);
                        draw.rim(socket,side,dir.cross(side),r*.92,.054,-t*.082,4.37,draw.skin,remaining<3?.25:.83);
                        Afterglow.bounce(draw,origin,2.16*f,remaining<3?.25:f);
                    }
                    if(m.slot()!=4&&f>.06)fx.shell(socket,size*.61,size*.73,draw.core,draw.skin,.31);
                    if(m.slot()==4&&sk.slug().equals("doan_gioi"))fx.prepare(origin,f);
                }
            }
            if(sk.slug().equals("luoi_to")){
                var scene=new MagicScene(pose,buf,.95f);
                scene.clip("ong_phong_to",palm.subtract(dir.scale(.24)),.48f,MagicScene.yaw(dir),
                    MagicScene.pitch(dir),0,t<2?"spawn":"loop",(float)Math.max(0,t-(t<2?0:2)));
                continue;
            }
            if(p.slug().equals("cat_khong_gian")){
                if(m.slot()==0)CutSpaceRenderer.guide(buf,pose,cam,mark,ChargeSystem.cutPoint(e,e==mc.player?1:pt,mark));
                continue;
            }
            int n=SpellMotion.budget(16);
            if(sk.castMode().equals("CHARGE")||sk.castMode().equals("CHANNEL")){
                if(MagicScene.charge(pose,buf,sk.slug(),origin,palm,mark,dir,(float)f,(float)t,m.caster()))continue;
            }
            if(sk.castMode().equals("DRAG")){
                Vec3 end=ChargeSystem.limit(mark,e.pick(20,pt,false).getLocation());
                blocks.timber("white_concrete",mark,end,.021,.021,0,0xffffff,1);
                blocks.timber("black_concrete",mark.add(0,.04,0),end.add(0,.04,0),.016,.016,0,0xffffff,1);
                MicroPixelFx.cloud(blocks,end,t,.19,tile,p.themeColor());continue;
            }
            signature(blocks,p.slug(),tile,origin,c,dir,side,scale*.2,t,p.themeColor());
        }
        buf.endBatch();pose.popPose();
    }
}
