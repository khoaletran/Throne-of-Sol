package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

final class SolLayers {
    static final ResourceLocation MAP=ResourceLocation.parse("solrpg:textures/solmagic/sol_layers.png");
    static final Vec3 Y=new Vec3(0,1,0);
    final MultiBufferSource buf;
    final Matrix4f mat;
    final Vec3 eye=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
    SolLayers(MultiBufferSource buf,Matrix4f matrix){
        this.buf=buf;mat=matrix;
    }
    private VertexConsumer out(){
        return buf.getBuffer(RenderType.entityTranslucentEmissive(MAP));
    }
    static ResourceLocation texture(String slug,boolean trail){
        return ResourceLocation.parse("solrpg:textures/solmagic/schools/"+slug+(trail?"_trail":"")+".png");
    }
    static boolean active(String slug){
        var spec=SolMagicRegistry.power("sol_"+slug);return spec!=null&&spec.awakeningPool();
    }
    static void seal(MultiBufferSource buf,Matrix4f mat,String key,Vec3 center,double radius,float alpha){
        if(!active(key)||radius<=0||alpha<=0)return;
        var cam=Minecraft.getInstance().gameRenderer.getMainCamera();
        if(cam.getPosition().distanceToSqr(center)<1.25)return;
        var m=new Matrix4f(mat).translate((float)center.x,(float)center.y,(float)center.z).rotate(cam.rotation());
        var vc=buf.getBuffer(RenderType.entityTranslucent(texture(key,false)));
        float r=(float)radius;
        NaturalPowersRenderer.quad(vc,m,-r,-r,0,r,-r,0,r,r,0,-r,r,0,0,1,1,0,1,1,1,alpha);
    }
    static void stream(MultiBufferSource buf,Matrix4f mat,String key,Vec3 origin,Vec3 dir,Vec3 side,double progress,int slot){
        if(!active(key)||progress<=0||progress>=1)return;
        var vc=buf.getBuffer(RenderType.entityTranslucent(texture(key,true)));
        int n=SpellMotion.quality()==0?10:24;
        double arc=slot==5?3.4:2.1,spread=slot==5?1.83:.85;
        for(int i=0;i<n;i++)for(int vertex=0;vertex<4;vertex++){
            int j=vertex==1||vertex==2?1:0;
            double h=(i+j)/(double)n;
            double theta=(h+progress-.86)*arc;
            Vec3 p=origin.add(side.scale(Math.sin(theta)*spread)).add(dir.scale(.4+spread*Math.cos(theta))).add(0,.24*Math.sin(theta*2),0);
            float f=(float)(Math.sin(Math.PI*h)*Math.sin(Math.PI*progress));
            boolean top=vertex>=2;
            vc.addVertex(mat,(float)p.x,(float)p.y+(top?1:-1)*f*.28f,(float)p.z).setColor(1f,1f,1f,f*.85f)
                .setUv((float)h,top?0:1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0,1,0);
        }
    }
    private void point(VertexConsumer vc,Vec3 p,int k,double u,double v,int rgb,double alpha){
        vc.addVertex(mat,(float)p.x,(float)p.y,(float)p.z).setColor((rgb&0xffffff)|((int)(255*Math.clamp(alpha,0,1))<<24))
            .setUv((float)((k%4+.005+.99*u)*.25),(float)((k/4+.005+.99*v)*.5))
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0,1,0);
    }
    void point(Vec3 p,int k,double u,double v,int rgb,double alpha){
        point(out(),p,k,u,v,rgb,alpha);
    }
    void quad(int k,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int tint,double alpha){
        VertexConsumer vc=out();
        point(vc,a,k,0,1,tint,alpha);point(vc,b,k,1,1,tint,alpha);point(vc,c,k,1,0,tint,alpha);point(vc,d,k,0,0,tint,alpha);
    }
    void disk(Vec3 c,double r,double angle,int k,int color,double opacity){
        if(k==4||k==6){
            sprite(k==6?"faint_spark":"light_star",c,Math.min(.68,r),color,opacity,0);
            return;
        }
        // Separate coplanar rotating shells to prevent depth precision seams.
        c=c.add(eye.subtract(c).normalize().scale(switch(k){case 0->.012;case 5->.023;default->0;}));
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 x=new Vec3(camera.getLeftVector()),y=new Vec3(camera.getUpVector());
        double rc=r*Math.cos(angle),rs=r*Math.sin(angle);
        var u=x.scale(rc).add(y.scale(rs));
        var v=y.scale(rc).subtract(x.scale(rs));
        quad(k,c.subtract(u).subtract(v),c.add(u).subtract(v),c.add(u).add(v),c.subtract(u).add(v),color,opacity);
    }
    void sun(Vec3 c,double r,double time){
        disk(c,r*1.95,0,4,0xff5121,.64);
        disk(c,r,time*.062,0,0xffffff,1);
        disk(c,r*1.26,-time*.091,5,0xffb350,.91);
        disk(c,r*1.15,time*.14,5,0xfff484,.8);
        disk(c,r*.62,0,4,0xffffcf,.94);
        for(int i=0;i<SpellMotion.budget(18);i++){
            double f=(i*.618+time*.036)%1;
            Vec3 v=SpellMaterials.ray(i*2.4+time*.082).scale(r*(1.2-.72*f)).add(0,r*(2*f-.54),0);
            disk(c.add(v),.035+.028*f,0,6,i%3==0?0xff6234:0xffdf65,1-f);
        }
    }
    private static final Map<String,RenderType> sprites=new HashMap<>();
    private static final Map<String,RenderType> shaderSprites=new HashMap<>();
    void sprite(String id,Vec3 p,double r,int rgb,double alpha,double t){
        sprite(id,p,r,rgb,alpha,t,false);
    }
    void sprite(String id,Vec3 p,double r,int rgb,double alpha,double t,boolean relic){
        if(alpha<.015||r<=0)return;
        var cam=Minecraft.getInstance().gameRenderer.getMainCamera();
        var x=new Vec3(cam.getLeftVector()).scale(r);
        var y=new Vec3(cam.getUpVector()).scale(r);
        float w=id.endsWith("_4f")?.25f:1f;
        float u=w<1?((int)(t*.52)&3)*w:0;
        boolean shader=relic&&SolBlockModel.shaders();
        var v=buf.getBuffer(shader?shaderSprites.computeIfAbsent(id,k->RenderType.entityTranslucent(
            ResourceLocation.parse("solrpg:textures/solmagic/particles/"+k+".png"))):sprites.computeIfAbsent(id,k->RenderType.entityTranslucentEmissive(
            ResourceLocation.parse("solrpg:textures/solmagic/particles/"+k+".png"))));
        uv(v,p.subtract(x).subtract(y),u+.002,1,rgb,alpha);
        uv(v,p.add(x).subtract(y),u+w-.002,1,rgb,alpha);
        uv(v,p.add(x).add(y),u+w-.002,0,rgb,alpha);
        uv(v,p.subtract(x).add(y),u+.002,0,rgb,alpha);
    }
    private void uv(VertexConsumer vc,Vec3 p,double u,double v,int rgb,double alpha){
        vc.addVertex(mat,(float)p.x,(float)p.y,(float)p.z).setColor((rgb&0xffffff)|((int)(255*Math.clamp(alpha,0,1))<<24))
          .setUv((float)u,(float)v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0,1,0);
    }
    static final ResourceLocation WEAVE=ResourceLocation.parse("solrpg:textures/solmagic/ribbons/slash_white_core.png");
    static final ResourceLocation WATER=ResourceLocation.parse("solrpg:textures/solmagic/ribbons/water_wave_ribbon.png");
    static final ResourceLocation FIRE=ResourceLocation.parse("solrpg:textures/solmagic/ribbons/fire_flame_ribbon.png");
    void strip(List<Vec3> path,double half,int rgb,double alpha,boolean taper){
        strip(path,half,rgb,alpha,taper,false);
    }
    void strip(List<Vec3> path,double half,int rgb,double alpha,boolean taper,boolean relic){
        var texture=(rgb>>16&255)>(rgb&255)+65?FIRE:(rgb&255)>(rgb>>16&255)+50?WATER:WEAVE;
        boolean fallback=relic&&SolBlockModel.shaders();
        VertexConsumer vc=buf.getBuffer(fallback?RenderType.entityTranslucent(texture):RenderType.entityTranslucentEmissive(texture));
        double shift=Minecraft.getInstance().level==null?0:(Minecraft.getInstance().level.getGameTime()%40)*.025;
        Vec3 last=null,prevLeft=null,prevRight=null;
        double prevU=0,prevAlpha=0;
        int n=path.size()-1;
        for(int i=0;i<=n;i++){
            Vec3 p=path.get(i);
            Vec3 tangent=path.get(Math.min(i+1,n)).subtract(path.get(Math.max(0,i-1)));
            Vec3 m=tangent.cross(eye.subtract(p)).normalize();
            if(last!=null&&last.dot(m)<0)m=m.reverse();
            double q=i/(double)n,fade=taper?Math.min(1,Math.sin(q*Math.PI)*4):1;
            m=m.scale(half*(taper?.05+.95*fade:1));
            // Adjacent quads share both edge positions and their taper.
            Vec3 left=p.subtract(m),right=p.add(m);
            double opacity=alpha*fade;
            if(relic&&Minecraft.getInstance().options.getCameraType().isFirstPerson())
                opacity*=Ultra.clarity(p,half+.29);
            if(i>0){
                uv(vc,prevLeft,shift+prevU,0,rgb,prevAlpha);uv(vc,left,shift+q,0,rgb,opacity);
                uv(vc,right,shift+q,1,rgb,opacity);uv(vc,prevRight,shift+prevU,1,rgb,prevAlpha);
            }
            last=m;prevLeft=left;prevRight=right;prevU=q;prevAlpha=opacity;
        }
    }
    void bolt(Vec3 a,Vec3 b,long seed,double t){
        Random rnd=new Random(seed+827*(long)(t/3));
        var path=new ArrayList<Vec3>();
        double len=a.distanceTo(b),w=Math.clamp(len*.008,.034,.065);
        Vec3 dir=b.subtract(a).normalize(),x=dir.cross(Math.abs(dir.y)>.95?new Vec3(1,0,0):Y).normalize(),y=dir.cross(x);
        for(int i=0;i<=18;i++){
            double f=i/18.,amp=Math.sin(f*Math.PI)*Math.min(len*.085,1.5);
            Vec3 p=a.lerp(b,f).add(x.scale(amp*(rnd.nextDouble()-.5))).add(y.scale(amp*(rnd.nextDouble()-.5)));
            path.add(p);
            if(i%4==2){
                var fork=new ArrayList<Vec3>();fork.add(p);
                for(int j=1;j<=5;j++)fork.add(p.add(x.scale((i%8==2?1:-1)*j*len*.024)).add(dir.scale(len*.033*(j+rnd.nextDouble()))).add(y.scale(amp*rnd.nextDouble()*.45)));
                strip(fork,w*1.85,0x438aff,.6,true);strip(fork,w*.57,0xcbfaff,1,true);
                disk(p,w*5,0,4,0x7ccaff,.9);
            }
        }
        strip(path,w*6,0x254bff,.4,false);
        path.replaceAll(p->p.add(eye.subtract(p).normalize().scale(.025)));
        strip(path,w*2.65,0x5fcaff,.73,false);
        path.replaceAll(p->p.add(eye.subtract(p).normalize().scale(.025)));
        strip(path,w,0xffffff,1,false);
    }
    static Vec3 crest(Vec3 base,Vec3 side,Vec3 dir,int sign,double u,double h,double time){
        double a=h*2.44-.42,span=16*(1-u)+.28;
        double size=(3.15+.92*u+.31*Math.sin(7*u+time*.29+sign))*(.78+.22*Math.sin(Math.PI*u));
        return base.add(side.scale(sign*(span+size*(Math.cos(a)-.91))))
            .add(0,Math.max(0,size*(Math.sin(a)+.41)*1.67),0)
            .add(dir.scale(size*(.52-Math.cos(a))+.45*Math.sin(u*5+time*.23)));
    }
    void wave(Vec3 base,Vec3 side,Vec3 dir,double t,double fade){
        int n=SpellMotion.quality()==0?18:32;
        for(int sign:new int[]{1,-1}){
            for(int layer=0;layer<(n==18?1:2);layer++){
                Vec3 root=base.subtract(dir.scale(layer*.67));
                for(int i=0;i<n;i++)for(int j=0;j<13;j++){
                    double x=i/(double)n,z=(i+1.)/n,h=j/13.,v=(j+1.)/13;
                    int tint=j<3?0x164e8a:j<8?0x2a82d6:j<11?0x68d4f8:0xf0faff;
                    Vec3 a=crest(root,side,dir,sign,x,h,t),b=crest(root,side,dir,sign,z,h,t);
                    quad(j>=11?3:2,a,b,crest(root,side,dir,sign,z,v,t),crest(root,side,dir,sign,x,v,t),tint,fade*(layer==0?.94:.58));
                    if(j==0)quad(2,a,b,b.add(dir.scale(3)),a.add(dir.scale(3)),0x165787,fade*.78);
                }
            }
            for(int i=0;i<n;i++){
                Vec3 p=crest(base,side,dir,sign,i/(double)n,.91,t);
                disk(p.add(0,.27,0),1.26+.24*Math.sin(i+t*.19),i,4,0xeafcff,fade);
                disk(p.add(dir.scale(.41)).add(0,.15,0),.42,i,3,0xeafcff,fade*.87);
                for(int j=0;j<5;j++){
                    double f=(t*.062+i*.618+j*.21)%1;
                    var q=p.add(dir.scale(2.8*f)).add(side.scale(sign*(-1.3*f+Math.sin(i*37+j)*.43))).add(0,1.2*f-5*f*f,0);
                    disk(q,.025+.007*j,j,6,j%3==0?0x1f66b8:j%3==1?0x4eb8f0:0xe8f8ff,fade*(1-f));
                }
            }
        }
    }
    record Burst(Vec3 center,BlockState floor,long start,int pieces){}
    static final Deque<Burst> history=new ArrayDeque<>();
    static void hit(Vec3 pos){
        var mc=Minecraft.getInstance();var l=mc.level;
        if(l==null||mc.player==null||pos.distanceToSqr(mc.player.position())>64*64)return;
        BlockPos q=BlockPos.containing(pos.add(0,.12,0));
        for(int i=0;i<10&&!l.getBlockState(q).isSolidRender(l,q);i++)q=q.below();
        BlockState s=l.getBlockState(q);
        if(!s.isSolidRender(l,q)||s.hasBlockEntity())return;
        Vec3 c=new Vec3(pos.x,q.getY()+1,pos.z);
        if(history.size()>=16)history.removeFirst();
        history.addLast(new Burst(c,s,l.getGameTime(),SpellMotion.quality()==0?12:18));
        for(int i=0;i<SpellMotion.budget(32);i++){
            Vec3 v=SpellMaterials.ray(i*2.4).scale(.17+.05*(i%4));
            l.addParticle(i%3==0?ParticleTypes.DUST_PLUME:ParticleTypes.CLOUD,c.x+v.x*3,c.y+.12,c.z+v.z*3,v.x,.03,v.z);
            l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK,s),c.x,c.y+.16,c.z,v.x,.25+.07*(i%4),v.z);
        }
    }
    static void render(PoseStack ps,Vec3 cam,float pt){
        if(history.isEmpty())return;
        var mc=Minecraft.getInstance();var buf=SolBlockModel.spellBuffers();
        long now=mc.level.getGameTime();
        history.removeIf(e->now<e.start||now-e.start>28);
        ps.pushPose();ps.translate(-cam.x,-cam.y,-cam.z);
        for(var e:history){
            double age=now-e.start+pt;
            for(int i=0;i<e.pieces;i++){
                double life=13+(i*7)%15,u=age/life;
                if(u>=1)continue;
                Vec3 p=e.center.add(SpellMaterials.ray(i*2.4).scale(.85+u*(3+i%6))).add(0,.14+.022*age*(life-age),0);
                float scale=(float)((.21+.084*(i%5))*Math.min(1,(1-u)*6));
                ps.pushPose();ps.translate(p.x,p.y,p.z);
                ps.mulPose(Axis.XP.rotation((float)(age*.19+i)));ps.mulPose(Axis.ZP.rotation((float)(age*.26)));
                ps.scale(scale,scale,scale);ps.translate(-.5,-.5,-.5);
                mc.getBlockRenderer().renderSingleBlock(e.floor,ps,buf,LevelRenderer.getLightColor(mc.level,BlockPos.containing(p)),OverlayTexture.NO_OVERLAY);
                ps.popPose();
            }
        }
        buf.endBatch();ps.popPose();
    }
    static void tick(String key,Vec3 start,Vec3 end,Vec3 dir,int age,int duration){
        var mc=Minecraft.getInstance();var l=mc.level;
        if(FxOptions.Layer.SPARK.value==0||l==null||mc.player==null||mc.player.distanceToSqr(start)>96*96)return;
        double u=age/(double)duration;
        if(key.equals("song_rut")){
            Vec3 side=new Vec3(-dir.z,0,dir.x);
            double adv=Math.max(0,1-age/72.);
            for(int i=0;i<SpellMotion.budget(26);i++){
                double sign=i%2==0?1:-1;
                Vec3 p=start.add(side.scale(26*sign*adv)).add(dir.scale(l.random.nextDouble()*18-9));
                double h=age<72?Math.min(1,age/10.)*(11+4*l.random.nextDouble()):Math.max(0,1-(age-72)/18.)*4;
                l.addParticle(i%2==0?ParticleTypes.CLOUD:ParticleTypes.POOF,p.x,p.y+h,p.z,-sign*side.x*.22,.08,-sign*side.z*.22);
                l.addParticle(ParticleTypes.SPLASH,p.x,p.y+.25,p.z,.05,.18,.05);
            }
        }
        if(key.equals("nhat_viem")||key.equals("hoa_cau")||key.equals("hoa_dan")){
            Vec3 p=firePoint(key,start,end,age,u);
            for(int i=0;i<SpellMotion.budget(6);i++)l.addParticle(ParticleTypes.FLAME,p.x,p.y,p.z,.13*Math.sin(i+age),.04,.13*Math.cos(i+age));
            if(age%4==0)l.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,p.x,p.y,p.z,0,.08,0);
        }
        if(key.equals("lien_loi")||key.equals("thien_loi")||key.equals("dien_cham")){
            for(int i=0;i<6;i++){
                Vec3 p=start.lerp(end,l.random.nextDouble());
                l.addParticle(ParticleTypes.ELECTRIC_SPARK,p.x,p.y,p.z,.15*Math.sin(i),.18,.15*Math.cos(i));
            }
        }
        if(key.equals("dem_trang")||key.equals("bang_toai")||key.equals("manh_suong")||key.equals("han_phong")){
            for(int i=0;i<SpellMotion.budget(5);i++){
                Vec3 p=end.add((l.random.nextDouble()-.5)*4,l.random.nextDouble()*2.5,(l.random.nextDouble()-.5)*4);
                l.addParticle(i%3==0?ParticleTypes.CLOUD:ParticleTypes.SNOWFLAKE,p.x,p.y,p.z,0,.04,0);
            }
        }
        if(key.equals("bao_cheo")){
            for(int i=0;i<SpellMotion.budget(12);i++){
                double ang=age*0.24+i*(Math.PI*2/12);
                double rad=3.5+(i%3)*3.5;
                double yy=end.y+((age*0.45+i*1.3)%14.0);
                l.addParticle(i%3==0?ParticleTypes.SWEEP_ATTACK:ParticleTypes.CLOUD,
                    end.x+Math.cos(ang)*rad,yy,end.z+Math.sin(ang)*rad,-Math.sin(ang)*0.18,0.14,Math.cos(ang)*0.18);
            }
        }
        if(key.equals("luoi_gio")||key.equals("doi_luong")||key.equals("mat_xoay")||key.equals("bao_cheo")||key.equals("phong_bo")){
            for(int i=0;i<SpellMotion.budget(4);i++){
                Vec3 p=start.lerp(end,l.random.nextDouble());
                l.addParticle(i%4==0?ParticleTypes.SWEEP_ATTACK:ParticleTypes.CLOUD,p.x,p.y+.4,p.z,dir.x*.12,.05,dir.z*.12);
            }
        }
        if(key.equals("muc_dem")||key.equals("bong_moi")||key.equals("nhat_thuc")||key.equals("lan_bong")){
            for(int i=0;i<SpellMotion.budget(5);i++){
                Vec3 p=end.add((l.random.nextDouble()-.5)*3,l.random.nextDouble()*2,(l.random.nextDouble()-.5)*3);
                l.addParticle(i%2==0?ParticleTypes.SMOKE:ParticleTypes.PORTAL,p.x,p.y,p.z,0,.06,0);
            }
        }
        if(key.equals("tia_som")||key.equals("xuyen_quang")||key.equals("hoi_tu")||key.equals("tach_quang")||key.equals("man_quang")){
            for(int i=0;i<SpellMotion.budget(4);i++){
                Vec3 p=start.lerp(end,l.random.nextDouble());
                l.addParticle(ParticleTypes.END_ROD,p.x,p.y,p.z,0,.03,0);
            }
        }
        if(key.equals("hat_gai")||key.equals("re_neo")||key.equals("rung_thuc")||key.equals("vo_go")){
            for(int i=0;i<SpellMotion.budget(4);i++){
                Vec3 p=end.add((l.random.nextDouble()-.5)*4,l.random.nextDouble()*2,(l.random.nextDouble()-.5)*4);
                l.addParticle(i%2==0?ParticleTypes.SPORE_BLOSSOM_AIR:ParticleTypes.HAPPY_VILLAGER,p.x,p.y,p.z,0,.04,0);
            }
        }
        if(key.equals("thach_quyen")||key.equals("tru_bazan")||key.equals("doi_chan")||key.equals("dia_thanh")){
            for(int i=0;i<SpellMotion.budget(4);i++){
                Vec3 p=end.add((l.random.nextDouble()-.5)*3,.3,(l.random.nextDouble()-.5)*3);
                l.addParticle(i%2==0?ParticleTypes.ASH:ParticleTypes.CAMPFIRE_COSY_SMOKE,p.x,p.y,p.z,0,.07,0);
            }
        }
        if(key.equals("dau_gio")||key.equals("tre_nhip")||key.equals("khoanh_ngung")||key.equals("nhip_kep")||key.equals("nhay_buoc")||key.equals("dau_neo")){
            for(int i=0;i<SpellMotion.budget(4);i++){
                Vec3 p=end.add((l.random.nextDouble()-.5)*2,l.random.nextDouble()*2,(l.random.nextDouble()-.5)*2);
                l.addParticle(i%2==0?ParticleTypes.PORTAL:ParticleTypes.END_ROD,p.x,p.y,p.z,0,.04,0);
            }
        }
        if(key.equals("xa_to")||key.equals("keo_chi")||key.equals("luoi_to")){
            for(int i=0;i<SpellMotion.budget(3);i++){
                Vec3 p=start.lerp(end,l.random.nextDouble());
                l.addParticle(i%2==0?ParticleTypes.CRIT:ParticleTypes.CLOUD,p.x,p.y+.2,p.z,0,.03,0);
            }
        }
        boolean burst=switch(key){
            case "hoa_cau"->age==duration;
            case "nhat_viem"->age==56;
            case "doi_chan"->age==4||age==14||age==24;
            case "dia_thanh"->age==12||age==26;
            case "anh_tra"->age==6;
            default->false;
        };
        if(burst)hit(end);
    }
    static Vec3 firePoint(String key,Vec3 a,Vec3 b,double age,double u){
        if(key.equals("nhat_viem"))return a.lerp(b,Math.pow(Math.clamp((age-16)/40,0,1),2));
        return a.lerp(b,Math.min(1,u));
    }
}
