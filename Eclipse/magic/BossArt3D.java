package sol.magic;

import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import sol.BossArt;
import sol.BossArt.Cast;
import sol.BossPattern.Region;
import sol.magic.SolBlockModel.BakedMesh;

import static java.lang.Math.*;

/** Visuals only. Each prop uses its own local contact tick and the server's region delay. */
final class BossArt3D {
    record Mount(int bone,float[] xyz,float scale){}
    record Rule(int row,String mode,String[] assets,String[] clips,String action,float contact,float scale,Mount[] mounts,boolean replace){}
    record Patch(String[] names,Map<String,SolBlockModel.Clip> clips){}
    private static final Map<String,Rule> bindings=load("bindings",new TypeToken<Map<String,Rule>>(){});
    private static final Map<String,Patch> patches=load("body",new TypeToken<Map<String,Patch>>(){});
    private static final Set<String> installed=new HashSet<>();
    private static final Map<String,BakedMesh> models=new HashMap<>();

    private static <T> Map<String,T> load(String id,TypeToken<Map<String,T>> type){
        try(var in=BossArt3D.class.getResourceAsStream("/assets/solrpg/solmodels/3d156/"+id+".json")){
            if(in!=null)return BossArt.JSON.fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),type.getType());
        }catch(Exception e){com.mojang.logging.LogUtils.getLogger().warn("Skipping 3d156 {}",id,e);}
        return Map.of();
    }
    static Rule rule(Cast c){return bindings.get(c.model()+"/"+c.move().id());}
    static void install(String id,BakedMesh mesh){
        var p=patches.get(id);
        if(p==null||!installed.add(id)||mesh.bones.length!=p.names.length)return;
        for(int i=0;i<p.names.length;i++)if(!p.names[i].equals(mesh.bones[i].name))return;
        p.clips.forEach(mesh.clips::putIfAbsent);
    }
    private static BakedMesh model(String key){
        return models.computeIfAbsent(key,k->SolBlockModel.get(k.contains("/")?k:"3d156/"+k));
    }
    private static void draw(PoseStack ps,MultiBufferSource buf,Vec3 camera,Rule rule,int slot,
                             double x,double y,double z,double angle,float scale,float age,float alpha){
        double near=camera.distanceToSqr(x,y,z);
        if(near<.65||alpha<=0)return;
        var mesh=model(rule.assets[slot]);
        // Fade tall foreground objects between the third-person camera and the player's eyes.
        // The floor anchor alone can be several blocks below the camera even inside a prop.
        var player=net.minecraft.client.Minecraft.getInstance().player;
        if(player!=null&&near<100){
            Vec3 eye=player.getEyePosition();
            double vx=eye.x-camera.x,vz=eye.z-camera.z;
            double f=clamp(((x-camera.x)*vx+(z-camera.z)*vz)/max(.01,vx*vx+vz*vz),0,1);
            double sight=camera.y+(eye.y-camera.y)*f;
            double bottom=y+mesh.minY*scale;
            if(sight>=bottom-.7&&sight<=bottom+mesh.height*scale+1.0){
                double dist=hypot(x-camera.x-vx*f,z-camera.z-vz*f);
                double radius=clamp(mesh.height*scale*.52,.65,1.85);
                float exposure=(float)clamp((dist-radius*.68)/(radius*.93),0,1);
                alpha*=.13f+.87f*exposure;
            }
        }
        ps.pushPose();
        ps.translate(x,y,z);
        SolBlockModel.renderMesh(mesh,ps,buf,scale,(float)toDegrees(angle),0,0,
            alpha*(float)min(1,(near-.65)*.55),LightTexture.FULL_BRIGHT,false,rule.clips[slot],age,null);
        ps.popPose();
    }
    private static final Map<BakedMesh,Map<Integer,BakedMesh>> masked=new IdentityHashMap<>();
    private static BakedMesh withoutBone(BakedMesh base,int bone){
        return masked.computeIfAbsent(base,k->new HashMap<>()).computeIfAbsent(bone,k->{
            var view=new BakedMesh();
            view.atlas=base.atlas;view.emissive=base.emissive;view.hasEmissive=base.hasEmissive;
            view.height=base.height;view.minY=base.minY;view.bones=base.bones;view.clips=base.clips;
            view.quads=Arrays.stream(base.quads).filter(q->q.bone!=bone).toArray(SolBlockModel.Quad[]::new);
            return view;
        });
    }
    // Preserve bone rotation and local scale, including blended animation frames.
    static boolean juvenile(Cast c,float t){
        if(c.index()<0||!c.model().equals("aethon")||!c.move().id().equals("rebirth"))return false;
        var b=rule(c);
        if(b==null||t<c.move().hit()-b.contact||t>=c.move().end()-3)return false;
        var egg=model(b.assets[0]);
        return egg!=null&&egg.clips.containsKey(b.clips[0]);
    }
    static BakedMesh mounted(Cast c,BakedMesh body,PoseStack ps,MultiBufferSource buf,
                             String pose,float age,float yaw,float scale,SolBlockModel.Motion motion,float t){
        var b=rule(c);
        if(b==null||b.mounts==null||t<0||t>=c.move().end())return body;
        var prop=model(b.assets[0]);
        if(prop==null||!prop.clips.containsKey(b.clips[0]))return body;
        float elapsed=t-c.move().hit();
        float local=elapsed<0?b.contact*t/Math.max(1f,c.move().hit()):
            b.contact+(prop.clips.get(b.clips[0]).ticks-b.contact)*elapsed/Math.max(1f,c.move().end()-c.move().hit());
        ps.pushPose();
        boolean released=b.row==62&&elapsed>=0;
        if(released){
            // Reconstruct the locked world transform, never retain a camera-relative matrix.
            var at=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            ps.last().pose().identity().translate((float)(c.x()-at.x),(float)(c.y()-at.y),(float)(c.z()-at.z));
            ps.last().normal().identity();
            yaw=(float)toDegrees(c.angle());
            age=min(c.move().hit(),c.move().length()*.9f);
            motion=null;
        }
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw));
        ps.scale(scale,scale,scale);
        var transforms=SolBlockModel.animate(body,ps,pose,age,motion);
        if(transforms!=null)for(var point:b.mounts){
            int i=point.bone;
            if(i<0||i>=transforms.length)continue;
            ps.pushPose();
            ps.last().pose().set(transforms[i].pose());
            ps.last().normal().set(transforms[i].normal());
            var pivot=body.bones[i].pivot;
            ps.translate(pivot[0]+point.xyz[0],pivot[1]+point.xyz[1],pivot[2]+point.xyz[2]);
            // V11 stores the scepter at 1/40 size. Its beam track restores it to
            // full size, but the separately authored aperture is already full size.
            float mountScale=b.scale*point.scale;
            if(b.row==155)mountScale/=40f;
            SolBlockModel.renderMesh(prop,ps,buf,mountScale,0,b.row==47?-90:0,0,1,
                LightTexture.FULL_BRIGHT,false,b.clips[0],local,null);
            ps.popPose();
            if(b.replace)body=withoutBone(body,i);
        }
        ps.popPose();
        return body;
    }
    static boolean render(Cast c,List<Region> zones,float t,Vec3 camera,PoseStack ps,MultiBufferSource buf){
        var b=rule(c);
        if(b==null||b.assets==null||b.mounts!=null||camera.distanceToSqr(c.x(),c.y(),c.z())>64*64)return false;
        for(int j=0;j<b.assets.length;j++){
            var m=model(b.assets[j]);
            if(m==null||!m.clips.containsKey(b.clips[j]))return false;
        }
        if(b.row==153||b.row==45||b.row==138)BossPhaseVisuals.props(c,zones,t,camera,ps,buf);
        var mesh=model(b.assets[0]);
        float length=mesh.clips.get(b.clips[0]).ticks;
        float range=(float)c.range(),scale=b.scale*range;
        boolean low=SpellMotion.quality()==0||camera.distanceToSqr(c.x(),c.y(),c.z())>32*32;
        for(int i=0;i<zones.size();i++){
            Region r=zones.get(i);
            float dt=t-r.delay()-c.move().hit(),tail=Math.max(1f,c.move().end()-c.move().hit());
            boolean combat=b.mode.equals("combat")||b.mode.equals("throw");
            if(dt< -(combat?c.move().hit():b.contact)||dt>=tail||t>=c.move().finish())continue;
            float u=clamp(dt/tail,0,1);
            float age=dt<0?b.contact+dt:b.contact+u*(length-b.contact);
            float alpha=min(1,min((dt+b.contact+1)/3,(tail-dt)/3));
            double x=r.cx(),z=r.cz(),y=c.y()+.025,a=r.yaw(),dx=sin(a),dz=cos(a);
            switch(b.mode){
                case "combat","throw" -> {
                    var move=c.move();
                    double d=move.propOffset(r);
                    x=r.x()+dx*d;z=r.z()+dz*d;
                    float wind=clamp(1+dt/Math.max(1,move.hit()),0,1);
                    float local=dt<0?wind*b.contact:age;
                    if(b.mode.equals("throw")){
                        x=c.x()+(x-c.x())*wind;z=c.z()+(z-c.z())*wind;
                        y+=range*(1-wind)*(1.8+6*wind);
                    }
                    if(b.row==10){
                        double path=r.reach()*(dt<0?wind:1-u);
                        x=r.x()+dx*path;z=r.z()+dz*path;y+=1.25*range;
                    }
                    if(b.row==44){
                        x=r.x()+dx*d*wind;z=r.z()+dz*d*wind;
                    }
                    if(b.row==108){x+=dx*3.2*range*wind;z+=dz*3.2*range*wind;}
                    float opacity=clamp(min(wind*5,(tail-dt)/3),0,1);
                    draw(ps,buf,camera,b,0,x,y,z,a,scale,local,opacity);
                    for(int slot=1;slot<b.assets.length;slot++){
                        if(slot==2&&i!=0)continue;
                        double extra=slot==2?0:2.4*range;
                        double h=b.row==59?max(0,-dt)*.35:b.row==93?2.1:0;
                        draw(ps,buf,camera,b,slot,x+dz*extra,y+h,z-dx*extra,a,scale,local,opacity);
                    }
                }
                case "chain" -> {
                    double d=r.reach()*.36;
                    ps.pushPose();
                    ps.translate(r.x()+dx*d,y+.62*scale,r.z()+dz*d);
                    SolBlockModel.renderMesh(mesh,ps,buf,scale,(float)toDegrees(a),90,0,alpha,
                        LightTexture.FULL_BRIGHT,false,b.clips[0],age,null);
                    ps.popPose();
                }
                case "triangle" -> {
                    draw(ps,buf,camera,b,1,r.x(),y+range,r.z(),a,range,age,alpha);
                    int count=max(1,(int)round(r.reach()/(1.7*scale)));
                    for(int j=0;j<count;j++){
                        double d=j*r.reach()/count;
                        draw(ps,buf,camera,b,0,r.x()+dx*d,y+range,r.z()+dz*d,a,scale,age,alpha);
                    }
                }
                case "dome" -> {
                    if(i==0)for(int j=0;j<4;j++)
                        draw(ps,buf,camera,b,0,x,y,z,a+j*PI/2,scale,age,alpha);
                    double d=r.reach()*.57;
                    draw(ps,buf,camera,b,1,x+dx*d,y+.65+max(0,-dt)*.55,z+dz*d,a,scale,max(0,age-2),alpha);
                }
                case "eclipse" -> {
                    if(i==0)draw(ps,buf,camera,b,0,c.x(),y+9*range,c.z(),a,scale*1.65f,age,alpha);
                }
                case "egg" -> draw(ps,buf,camera,b,0,x,y,z,a,scale*1.35f,age,alpha*clamp((tail-dt-1)/3,0,1));
                case "endpoint" -> {
                    double frac=b.row==147?1.0:.88;
                    draw(ps,buf,camera,b,0,r.x()+dx*r.reach()*frac,y,r.z()+dz*r.reach()*frac,a,scale,age,alpha);
                }
                case "boss_once" -> {
                    if(i>0)continue;
                    double fx=sin(c.angle()),fz=cos(c.angle());
                    double bx=c.x(),bz=c.z();
                    if(b.row==99){bx+=fx*2.0*range;bz+=fz*2.0*range;}
                    else if(b.row==121){bx+=fx*2.5*range;bz+=fz*2.5*range;}
                    draw(ps,buf,camera,b,0,bx,y,bz,c.angle(),scale,age,alpha);
                }
                case "ring" -> {
                    int bands=b.row==125?2:1;
                    for(int k=0;k<bands;k++){
                        double radius=bands==1?(r.inner()+r.reach())*.5:k==0?r.inner()+.68*scale:r.reach()-.84*scale;
                        int count=clamp(round(2*PI*radius/((bands==1?1.7:3.15)*scale)),4,low?12:20);
                        for(int j=0;j<count;j++){
                            double theta=a+2*PI*(j+k*.5)/count;
                            draw(ps,buf,camera,b,0,x+sin(theta)*radius,y,z+cos(theta)*radius,theta-PI/2,scale,age,alpha);
                        }
                    }
                }
                case "sac" -> {
                    draw(ps,buf,camera,b,0,x,y,z,a,scale,age,alpha);
                    if(dt>=0){
                        // Capture the socket at release, independent of the sac's subsequent recoil.
                        for(int j=0;j<mesh.bones.length;j++){
                            var bone=mesh.bones[j];
                            if(!"release_socket".equals(bone.name))continue;
                            var v=SolBlockModel.attachedPoint(mesh,b.clips[0],b.contact,j,scale,(float)toDegrees(a),null,bone.pivot);
                            draw(ps,buf,camera,b,1,x+v.x,y+v.y,z+v.z,a,scale,dt,alpha);
                            break;
                        }
                    }
                }
                case "ray" -> {
                    if(b.row==70){
                        if(i==0)draw(ps,buf,camera,b,0,c.x(),y,c.z(),a,scale,age,alpha);
                        continue;
                    }
                    int n=b.row==56?1:low?2:3;
                    for(int j=0;j<n;j++){
                        double d=r.reach()*(j+.76)/n;
                        int slot=(i+j)%b.assets.length;
                        draw(ps,buf,camera,b,slot,r.x()+dx*d,y,r.z()+dz*d,a,
                            scale*(b.row==130?.65f:.92f),age,alpha);
                    }
                }
                case "flight" -> {
                    boolean wave=b.row==107;
                    int n=wave?3:1;
                    for(int j=0;j<n;j++){
                        double side=(j-(n-1)*.5)*r.width()/n;
                        double d=r.reach()*u;
                        draw(ps,buf,camera,b,0,r.x()+dx*d+dz*side,y+(wave||b.row==45?0:1.15*range),
                            r.z()+dz*d-dx*side,a,scale,age,alpha);
                    }
                }
                case "bloom","petal" -> {
                    boolean flower=b.row==136;
                    int n=low?1:3;
                    for(int j=0;j<n;j++){
                        double d=flower?r.inner()+(r.reach()-r.inner())*(j+.5)/n:r.reach()*(.28+.58*u);
                        double side=flower?0:(j-(n-1)*.5)*2.3*scale;
                        int slot=flower&&j!=n/2?1:0;
                        draw(ps,buf,camera,b,slot,x+dx*d+dz*side,y,z+dz*d-dx*side,a,scale,age,alpha);
                    }
                }
                case "high" -> {
                    if(i>0)continue;
                    double h=y+6.5*range;
                    draw(ps,buf,camera,b,0,c.x(),h,c.z(),a,scale,age,alpha);
                    if(b.row==156)draw(ps,buf,camera,b,1,c.x(),h,c.z(),a,scale,age,alpha);
                }
                default -> {
                    if(b.row==18){x+=dx*3*range;z+=dz*3*range;}
                    if(b.row==11||b.row==148)y+=1.85*range;
                    if(b.row==94)y+=max(0,-dt)*.65*range;
                    draw(ps,buf,camera,b,0,x,y,z,a,scale,age,alpha);
                }
            }
        }
        return true;
    }
}
