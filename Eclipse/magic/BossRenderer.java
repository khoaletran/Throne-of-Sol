package sol.magic;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;
import sol.BossArt;
import sol.BossPattern.Region;
import static sol.BossArt.*;

/** Visual data is transient and scoped to one level. Damage is never inferred from animation. */
public final class BossRenderer {
    private static final Map<UUID,SolBlockModel.Motion> motions=new HashMap<>();
    private static final List<String> IDLE=List.of("rig_regal_idle","studio_guard_idle","rig_breath_watch",
        "v7_1_ancient_tree_breath_cycle","v7_1_ethereal_hover_full","studio_ancient_idle","sol_hover_guard",
        "sol_hover_dance","rig_hover_breath","studio_four_wing_cadence","motion_triple_threat","motion_lantern_guard",
        "idle","idle_orbit","stance","still","defense","hover","sit_idle","swim","glide");
    private static final List<String> WALK=List.of("sol_walk_quadruped","sol_flight_glide","v7_1_four_leg_walk_ik",
        "studio_walk","v7_1_heavy_walk_cycle","royal_march","titan_stride","hover_patrol","rig_walk_four_beat",
        "rig_astral_drift","motion_swim_glide","motion_crawl_forward","studio_lumber_walk","motion_root_crawl",
        "rig_walk_grounded","studio_banked_soar","walk","walk_heavy","glide","swim","gallop");
    private static final Map<UUID,Cast> casts=new HashMap<>();
    private static final Map<UUID,List<Tile>> tiles=new HashMap<>();
    private static final Map<UUID,Vec3> sockets=new HashMap<>();
    private static Evidence[] marks=new Evidence[0];
    private static long markTime;
    private static Shrine altar;
    private static long seen,wake;
    private static java.lang.ref.WeakReference<Object> world=new java.lang.ref.WeakReference<>(null);
    private static void checkWorld(){
        var level=Minecraft.getInstance().level;
        if(level!=world.get()){world=new java.lang.ref.WeakReference<>(level);casts.clear();motions.clear();tiles.clear();sockets.clear();altar=null;marks=new Evidence[0];}
    }
    public static void receive(String data){
        checkWorld();
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(data.startsWith("@marks|")){
            marks=JSON.fromJson(data.substring(7),Evidence[].class);
            markTime=level.getGameTime();
        }else if(data.startsWith("@boss|")){
            Cast c=JSON.fromJson(data.substring(6),Cast.class);
            if(!c.equals(casts.put(c.uuid(),c)))tiles.remove(c.uuid());
            if(altar!=null&&altar.model().equals(c.model()))altar=null;
            marks=new Evidence[0];
        }else{
            var next=JSON.fromJson(data.substring(7),Shrine.class);
            seen=level.getGameTime();
            if(altar==null||!altar.waking())wake=seen;
            altar=next;
        }
    }
    static void install(){
        NeoForge.EVENT_BUS.addListener((RenderLivingEvent.Pre<?,?> event)->{
            var e=event.getEntity();var c=casts.get(e.getUUID());
            if(c==null||e.level()!=world.get())return;
            event.setCanceled(true);
        });
    }
    // Render independently of the host's combat renderer, which can replace the living pass.
    private static void drawBoss(net.minecraft.world.entity.LivingEntity e,Cast c,PoseStack ps,MultiBufferSource buf,float partial){
            String name="boss/"+c.model();
            var mesh=SolBlockModel.get(name);
            if(mesh==null)return;
            float pt=partial,age=e.tickCount+pt;
            var clips=rigs.get(c.model()).clips();
            String pose=clips.keySet().iterator().next();
            for(String key:IDLE){
                if(clips.containsKey(key)){pose=key;break;}
            }
            float yaw=(float)Math.toDegrees(c.angle());
            float scale=e.getBbHeight()/mesh.height;

            ps.pushPose();
            var pos=e.getPosition(pt);ps.translate(pos.x,pos.y,pos.z);
            if(e.deathTime>0){
                for(String key:List.of("death","collapse","purification"))if(clips.containsKey(key))pose=key;
                age=(e.deathTime+pt)*clips.get(pose)/20;
            }else if(e.tickCount<36&&c.index()<0){
                for(String key:List.of("awaken","stand","leave_throne","rebirth"))if(clips.containsKey(key)){
                    pose=key;age=age/36*clips.get(key);break;
                }
            }else if(c.index()>=0){
                var a=c.move();pose=a.pose();
                float time=e.level().getGameTime()-c.start()+pt;
                // Keep the artist's timing through contact, fit only the recovery to the FX tail.
                float contact=Math.min(a.hit(),a.length()*.9f);
                age=time<a.hit()?contact*Math.max(0,time)/a.hit():
                    contact+(a.length()-contact)*Math.clamp((time-a.hit())/(a.end()-a.hit()),0,1);
            }else if(e.hurtTime>0&&clips.containsKey("hurt")){
                pose="hurt";age=(10-e.hurtTime+pt)*clips.get(pose)/10;
            }else if(e.getPosition(1).distanceToSqr(e.getPosition(0))>.0001){
                for(String k:WALK)if(clips.containsKey(k)){pose=k;break;}
            }
            var motion=motions.computeIfAbsent(c.uuid(),k->new SolBlockModel.Motion(mesh.bones.length));
            yaw=motion.update(mesh,pose,age,e.tickCount+pt,yaw,c.index()>=0);
            if(c.index()>=0){
                var socket=SolBlockModel.socket(mesh,pose,age,c.move().bone(),scale,yaw,motion);
                sockets.put(c.uuid(),pos.add(socket));
            }
            SolBlockModel.renderClip(name,ps,buf,scale,yaw,0,0,1,LightTexture.FULL_BRIGHT,false,pose,age,motion);
            ps.popPose();
    }
    private record Tile(double x,double y,double z,float u,float v,float du,float dv,boolean border,int delay){}
    private static List<Tile> project(Cast c){
        var list=new ArrayList<Tile>();
        var level=Minecraft.getInstance().level;
        // Clip every half block independently so gaps remain empty and steps keep their top face.
        for(var zone:c.zones()){
            double radius=zone.width()>0?Math.hypot(zone.reach(),zone.width())*.5:zone.reach();
            for(double x=Math.floor(zone.cx()-radius)+.25;x<zone.cx()+radius;x+=.5)
            for(double z=Math.floor(zone.cz()-radius)+.25;z<zone.cz()+radius;z+=.5){
                if(!zone.contains(x,z))continue;
                for(int dy:new int[]{0,-1,1,-2,2,-3,3,-4,4,-5}){
                    var p=BlockPos.containing(x,c.y()+dy,z);
                    var shape=level.getBlockState(p).getCollisionShape(level,p);
                    if(shape.isEmpty())continue;
                    double y=p.getY()+shape.max(Direction.Axis.Y);
                    if(Math.abs(y-c.y())>4)continue;
                    boolean edge=!zone.contains(x-.5,z)||!zone.contains(x+.5,z)||!zone.contains(x,z-.5)||!zone.contains(x,z+.5);
                    float step=(float)(.25/radius);
                    list.add(new Tile(x,y+.035,z,(float)(.5+(x-zone.cx()-.25)/(2*radius)),(float)(.5+(z-zone.cz()-.25)/(2*radius)),step,step,edge,zone.delay()));
                    break;
                }
            }
        }
        return list;
    }
    private static VertexConsumer buffer(MultiBufferSource buf,String id){
        return buf.getBuffer(RenderType.entityTranslucent(ResourceLocation.parse("solrpg:textures/boss/"+id+".png")));
    }
    private static void floor(VertexConsumer vc,PoseStack ps,double x,double y,double z,float r,float u,float v,float du,float dv,float alpha){
        float a=(float)x,b=(float)y,d=(float)z;
        NaturalPowersRenderer.quad(vc,ps.last().pose(),a-r,b,d-r,a-r,b,d+r,a+r,b,d+r,a+r,b,d-r,u,v,u+du,v+dv,1,1,1,alpha);
    }
    private static void warn(PoseStack ps,MultiBufferSource buf,Cast c,float t){
        var a=c.move();
        var grid=tiles.computeIfAbsent(c.uuid(),key->project(c));
        for(int pass=0;pass<3;pass++){
            var vc=buffer(buf,switch(pass){
                case 0->c.model()+"_"+a.id()+"_warn";
                case 1->a.support()?"support":"danger";
                default->"progress";
            });
            boolean rush=Set.of("dash","charge","glide","gallop").contains(a.id());
            for(var tile:grid){
                float f=Math.clamp(t/(a.hit()+tile.delay),0,1);
                if((f>=1&&(!rush||t>=a.hit()+8))||pass==1&&!tile.border||pass==2&&(tile.border||Math.abs(Math.hypot(tile.u-.5,tile.v-.5)-(.5-f*.5))>.024))continue;
                floor(vc,ps,tile.x,tile.y+.008*pass,tile.z,.251f,pass==0?tile.u:0,pass==0?tile.v:0,
                    pass==0?tile.du:1,pass==0?tile.dv:1,pass==0?.48f+.36f*f:.97f);
            }
        }
    }
    private static void impact(PoseStack ps,MultiBufferSource buf,Cast c,Region r,float t,Vec3 camera){
        var a=c.move();String id=c.model()+"_"+a.id()+"_fx";
        float f=(t-r.delay()-a.hit())/(a.end()-a.hit());
        if(f>=1||f<0&&(!"SRM".contains(a.kind())||t<a.hit()+r.delay()-4))return;
        float u=Math.max(0,f),alpha=Math.min(1,(1-u)*3);
        Vec3 pos=new Vec3(r.cx(),c.y()+.1,r.cz());
        float yaw=(float)Math.toDegrees(r.yaw());
        boolean trail=a.kind().equals("S")||a.kind().equals("R");
        if(trail&&a.size()[0]<10)pos=sockets.getOrDefault(c.uuid(),pos.add(0,1,0));
        ps.pushPose();
        if(a.kind().equals("M")){
            if(r.width()>0)pos=pos.add(Math.sin(r.yaw())*r.reach()*(u-.5),.85,Math.cos(r.yaw())*r.reach()*(u-.5));
            else if(a.id().contains("meteor")||a.id().equals("rain")||a.id().equals("stone_fists"))pos=pos.add(0,Math.max(0,-f)*26,0);
            var mesh=SolBlockModel.get("boss/"+id);
            if(mesh!=null){
                float scale=a.size()[1]*(float)c.range()/mesh.height;
                ps.translate(pos.x,pos.y-mesh.minY*scale,pos.z);
                var action=mesh.clips.get("act");
                SolBlockModel.renderClip("boss/"+id,ps,buf,scale,yaw,0,0,alpha,LightTexture.FULL_BRIGHT,true,"act",u*(action==null?18:action.ticks));
            }
        }else{
            ps.translate(pos.x,pos.y,pos.z);
            int frame=Math.min(7,(int)(u*8));
            if(a.kind().equals("B")){
                // Clip impact tiles as well as warnings, including safe sectors and holes.
                var vc=buffer(buf,id);
                for(var tile:tiles.getOrDefault(c.uuid(),List.of())){
                    if(tile.delay!=r.delay()||!r.contains(tile.x,tile.z))continue;
                    floor(vc,ps,tile.x-pos.x,tile.y-pos.y+.02,tile.z-pos.z,.251f,(frame+tile.u)/8f,tile.v,tile.du/8,tile.dv,alpha);
                }
            }else{
                if(!trail)yaw=(float)Math.toDegrees(Math.atan2(camera.x-pos.x,camera.z-pos.z));
                ps.mulPose(Axis.YP.rotationDegrees(yaw+(trail?90:0)));
                if(trail)ps.mulPose(Axis.ZP.rotationDegrees(a.kind().equals("S")?32-75*u:0));
                float w=a.size()[0]*.5f*(float)c.range(),h=a.size()[1]*(float)c.range(),y=trail?-h*.5f:0;
                for(int pass=0;pass<(a.kind().equals("S")?2:1);pass++)
                    NaturalPowersRenderer.quad(buffer(buf,id+(pass==0?"":"_emissive")),ps.last().pose(),
                        -w,y,0,w,y,0,w,y+h,0,-w,y+h,0,trail?0:frame/8f,1,trail?1:(frame+1)/8f,0,1,1,1,alpha);
            }
        }
        ps.popPose();
    }
    static void render(PoseStack ps,Vec3 camera,float pt){
        checkWorld();
        var mc=Minecraft.getInstance();
        if(mc.level==null)return;
        long now=mc.level.getGameTime();
        if(now-seen>14)altar=null;
        if(now-markTime>24)marks=new Evidence[0];
        if(altar==null&&casts.isEmpty()&&marks.length==0)return;
        var buf=mc.renderBuffers().bufferSource();
        ps.pushPose();ps.translate(-camera.x,-camera.y,-camera.z);
        for(var mark:marks){
            var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(mark.item()));
            ps.pushPose();
            double pulse=(now%32+pt)/32;
            double dir=mark.direction();
            double flow=mark.flow()*(pulse-.5)*2;
            ps.translate(mark.x()+flow*Math.sin(dir),mark.y()+Math.sin(pulse*2*Math.PI)*.1,mark.z()+flow*Math.cos(dir));
            ps.mulPose(Axis.YP.rotationDegrees((now%120+pt)*3));
            float size=mark.found()?.55f:1.15f;
            ps.scale(size,size,size);
            mc.getItemRenderer().renderStatic(item.getDefaultInstance(),net.minecraft.world.item.ItemDisplayContext.FIXED,
                LightTexture.FULL_BRIGHT,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,ps,buf,mc.level,0);
            ps.popPose();
        }
        if(altar!=null){
            var a=altar;
            float f=a.waking()?Math.clamp((now-wake+pt)/90,0,1):0;
            ps.pushPose();ps.translate(a.x(),a.y(),a.z());
            float light=.38f+a.progress()*.005f;
            floor(buffer(buf,a.model()+"_seal"),ps,0,.06,0,4+f,0,0,1,1,light);
            if(f>0)floor(buffer(buf,"unseal"),ps,0,.09,0,4+f,0,0,1,1,f);
            String base="boss/"+a.model()+"_altar";
            var altarMesh=SolBlockModel.get(base);
            if(altarMesh!=null){
                String clip=altarMesh.clips.isEmpty()?"idle":altarMesh.clips.keySet().iterator().next();
                SolBlockModel.renderClip(base,ps,buf,1f,0,0,0,1,LightTexture.FULL_BRIGHT,false,clip,40*f);
                ps.translate(0,altarMesh.height+.35*f,0);
            }
            SolBlockModel.render("boss/"+a.model()+"_statue",ps,buf,1f,0,0,0,1-f,LightTexture.FULL_BRIGHT,false);
            ps.popPose();
        }
        var active=new HashSet<UUID>();
        for(Entity e:mc.level.entitiesForRendering()){
            var c=casts.get(e.getUUID());
            if(c==null||!(e instanceof net.minecraft.world.entity.LivingEntity living))continue;
            drawBoss(living,c,ps,buf,pt);
            active.add(c.uuid());
            if(!e.isAlive()||c.index()<0)continue;
            float t=now-c.start()+pt;
            if(t<0||t>c.move().end()+30)continue;
            warn(ps,buf,c,t);
            for(var r:c.zones())impact(ps,buf,c,r,t,camera);
        }
        casts.entrySet().removeIf(e->!active.contains(e.getKey())&&now-e.getValue().start()>30);
        motions.keySet().retainAll(casts.keySet());tiles.keySet().retainAll(casts.keySet());sockets.keySet().retainAll(casts.keySet());
        buf.endBatch();ps.popPose();
    }
}
