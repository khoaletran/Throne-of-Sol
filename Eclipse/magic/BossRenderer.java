package sol.magic;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.util.*;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;
import sol.BossArt;
import sol.BossPattern.Region;
import sol.SolBossEntity;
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
    private static final Map<UUID,BossEffects> cues=new HashMap<>();
    private static final Map<UUID,List<Tile>> tiles=new HashMap<>();
    private static final Map<UUID,Vec3> sockets=new HashMap<>();
    private static Shrine altar;
    private static long seen,wake;
    private static java.lang.ref.WeakReference<Object> world=new java.lang.ref.WeakReference<>(null);
    private static void checkWorld(){
        var level=Minecraft.getInstance().level;
        if(level!=world.get()){world=new java.lang.ref.WeakReference<>(level);casts.clear();BossPhaseVisuals.clear();BossVfxMesh.clear();BossCinemaFx.reset();cues.clear();motions.clear();tiles.clear();sockets.clear();altar=null;}
    }
    public static void receive(String data){
        checkWorld();
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(data.startsWith("@boss|victory|")){
            VictoryHud.show(JSON.fromJson(data.substring("@boss|victory|".length()),String[].class));
            return;
        }
        if(data.startsWith("@boss|")){
            Cast c=JSON.fromJson(data.substring(6),Cast.class);
            if(!c.equals(casts.put(c.uuid(),c)))tiles.remove(c.uuid());
            if(altar!=null&&altar.model().equals(c.model()))altar=null;
        }else if(data.startsWith("@altar|")){
            var next=JSON.fromJson(data.substring(7),Shrine.class);
            seen=level.getGameTime();
            if(altar==null||!altar.waking())wake=seen;
            altar=next;
        }
    }
    static void registerRenderers(IEventBus modBus){
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e)->
            SolBossEntity.forEachType(type->e.registerEntityRenderer(type,ctx->new net.minecraft.client.renderer.entity.EntityRenderer<>(ctx){
                @Override public ResourceLocation getTextureLocation(SolBossEntity entity){
                    return net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS;
                }
                @Override public void render(SolBossEntity entity,float yaw,float pt,PoseStack ps,MultiBufferSource buf,int light){
                    // Rendered solely by BossRenderer via SolBlockModel to prevent vanilla/EpicFight mesh leaks.
                }
            })));
    }
    static void install(){
        BossCinemaFx.install();
        NeoForge.EVENT_BUS.addListener((RenderLivingEvent.Pre<?,?> event)->{
            var e=event.getEntity();
            if(e instanceof SolBossEntity){event.setCanceled(true);return;}
            var c=casts.get(e.getUUID());
            if(c==null||e.level()!=world.get())return;
            event.setCanceled(true);
        });
    }
    // Render independently of the host's combat renderer, which can replace the living pass.
    private static void drawBoss(net.minecraft.world.entity.LivingEntity e,Cast c,PoseStack ps,MultiBufferSource buf,float partial){
            String name="boss/"+c.model();
            var mesh=SolBlockModel.get(name);
            if(mesh==null)return;
            BossPhaseVisuals.install(c.model(),mesh);
            BossArt3D.install(c.model(),mesh);
            float pt=partial,age=e.tickCount+pt;
            var rig=rigs.get(c.model());
            if(rig==null||rig.clips().isEmpty())return;
            var clips=rig.clips();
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
            }else if((c.index()==-2||c.index()==-3)&&mesh.clips.containsKey(c.index()==-2?"guard_react":"exposed_recover")){
                pose=c.index()==-2?"guard_react":"exposed_recover";
                age=mesh.clips.get(pose).ticks*Math.clamp((c.age(e.level().getGameTime()-c.start()+pt))/(float)Math.max(1,c.tx()),0,1);
            }else if(e.tickCount<36&&c.index()<0){
                for(String key:List.of("awaken","stand","leave_throne","rebirth"))if(clips.containsKey(key)){
                    pose=key;age=age/36*clips.get(key);break;
                }
            }else if(c.index()>=0){
                var a=c.move();pose=a.pose();
                float time=c.age(e.level().getGameTime()-c.start()+pt);
                // Keep the artist's timing through contact, fit only the recovery to the FX tail.
                float length=a.length(),contact=Math.min(a.hit(),length*.9f);
                var rule=BossPhaseVisuals.rule(c);
                if(rule!=null&&rule.clip()!=null&&mesh.clips.containsKey(rule.clip())){
                    pose=rule.clip();length=mesh.clips.get(pose).ticks;
                    contact=Math.clamp(rule.contact(),0,length);
                }
                var art=BossArt3D.rule(c);
                if(art!=null&&art.action()!=null&&mesh.clips.containsKey(art.action())){
                    pose=art.action();length=mesh.clips.get(pose).ticks;contact=art.contact();
                }
                if(a.contact()>0&&mesh.clips.containsKey(a.pose())){
                    pose=a.pose();length=mesh.clips.get(pose).ticks;contact=a.contact();
                }
                age=time<a.hit()?contact*Math.max(0,time)/Math.max(1f,a.hit()):
                    contact+(length-contact)*Math.clamp((time-a.hit())/Math.max(1f,a.end()-a.hit()),0,1);
                age=Math.max(0f,age-BossCinemaFx.freezeOffset(c.uuid()));
            }else if(e.hurtTime>0&&clips.containsKey("hurt")){
                pose="hurt";age=(10-e.hurtTime+pt)*clips.get(pose)/10;
            }else if(e.getPosition(1).distanceToSqr(e.getPosition(0))>.0001){
                for(String k:WALK)if(clips.containsKey(k)){pose=k;break;}
            }
            var motion=motions.computeIfAbsent(c.uuid(),k->new SolBlockModel.Motion(mesh.bones.length));
            yaw=motion.update(mesh,pose,age,e.tickCount+pt,yaw,c.index()>=0);
            if(c.index()>=0){
                var boneIdx=c.move().bone();
                if(mesh.bones!=null&&boneIdx>=0&&boneIdx<mesh.bones.length){
                    var socket=SolBlockModel.socket(mesh,pose,age,boneIdx,scale,yaw,motion);
                    var tipPos=pos.add(socket);
                    sockets.put(c.uuid(),tipPos);
                    var baseOff=SolBlockModel.attachedPoint(mesh,pose,age,boneIdx,scale,yaw,motion,mesh.bones[boneIdx].pivot);
                    BossVfxMesh.recordWeaponBone(c.uuid(),pos.add(baseOff),tipPos,e.level().getGameTime());
                }
            }
            var body=BossPhaseVisuals.body(c,mesh);
            if(c.index()>=0&&e.isAlive())body=BossArt3D.mounted(c,body,ps,buf,pose,age,yaw,scale,motion,c.age(e.level().getGameTime()-c.start()+pt));
            if(!e.isAlive()||!BossArt3D.juvenile(c,c.age(e.level().getGameTime()-c.start()+pt)))
                SolBlockModel.renderMesh(body,ps,buf,scale,yaw,0,0,1,LightTexture.FULL_BRIGHT,false,pose,age,motion);
            if(e.isAlive())BossPhaseVisuals.bud(c,ps,buf,mesh,pose,age,scale,yaw,motion,e.level().getGameTime(),pt);
            ps.popPose();
    }
    // Shared by cells of one region. Reuse the projected grid across frames.
    private static final class Timing {
        boolean support,locked;
        float remaining,progress;
    }
    private static final Long2ObjectOpenHashMap<Tile> visible=new Long2ObjectOpenHashMap<>();
    private record Tile(double x,double y,double z,float half,float u,float v,float du,float dv,int edges,int delay,float sweep,long key,boolean mark,Timing timing){}
    private static List<Tile> project(Cast c){
        var list=new ArrayList<Tile>();
        var level=Minecraft.getInstance().level;
        // Clip every grid cell independently so gaps remain empty and steps keep their top face.
        for(var zone:c.zones()){
            double radius=zone.width()>0?Math.hypot(zone.reach(),zone.width())*.5:zone.reach();
            // Common lattice for overlaps between both large and small attacks.
            double grid=.5;
            var timing=new Timing();
            float half=(float)(grid*0.5);
            float step=(float)(grid/(2*radius));
            for(double x=Math.floor(zone.cx()-radius)+grid*.5;x<zone.cx()+radius;x+=grid)
            for(double z=Math.floor(zone.cz()-radius)+grid*.5;z<zone.cz()+radius;z+=grid){
                if(!zone.contains(x,z))continue;
                for(int dy:new int[]{0,-1,1,-2,2,-3,3,-4,4,-5}){
                    var p=BlockPos.containing(x,c.y()+dy,z);
                    var shape=level.getBlockState(p).getCollisionShape(level,p);
                    if(shape.isEmpty())continue;
                    double y=p.getY()+shape.max(Direction.Axis.Y);
                    if(Math.abs(y-c.y())>4)continue;
                    int edge=(zone.contains(x-grid,z)?0:1)|(zone.contains(x+grid,z)?0:2)
                        |(zone.contains(x,z-grid)?0:4)|(zone.contains(x,z+grid)?0:8);
                    list.add(new Tile(x,y+.012,z,half,(float)(.5+(x-zone.cx()-grid*.5)/(2*radius)),(float)(.5+(z-zone.cz()-grid*.5)/(2*radius)),step,step,edge,zone.delay(),BossWarning.position(zone,x,z),
                        BlockPos.asLong((int)Math.floor(x*2),(int)Math.round(y*16),(int)Math.floor(z*2)),
                        BossWarning.marker(zone,x,z,c.move().rush()),timing));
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
    private static void warn(PoseStack ps,MultiBufferSource buf,Cast c,float t,Entity mob){
        var a=c.move();
        boolean rush=a.rush();
        var grid=tiles.computeIfAbsent(c.uuid(),key->project(c));
        Timing last=null;
        for(var tile:grid){
            int hit=a.hit()+tile.delay;
            if(t>=hit+Math.max(1,a.active())){
                if(!rush||t>=hit+8)continue;
                double dx=tile.x-mob.getX(),dz=tile.z-mob.getZ(),reach=3.2*c.range();
                if(dx*dx+dz*dz>reach*reach)continue;
            }
            Timing current=tile.timing;
            if(last!=current){
                current.support=a.support();
                current.locked=t>=a.lock();
                current.remaining=hit-t;
                current.progress=BossWarning.progress(t,a.hit(),tile.delay);
                last=current;
            }
            Tile old=visible.get(tile.key);
            if(old==null||BossWarning.priority(current.support,current.remaining,tile.sweep,
                    old.timing.support,old.timing.remaining,old.sweep))visible.put(tile.key,tile);
        }
        var socket=sockets.get(c.uuid());
        if(socket!=null&&t<a.hit())BossLayers.charge(buffer(buf,"progress"),ps,socket,c.model(),a.support(),t>=a.lock(),
            BossWarning.progress(t,a.hit(),0),c.phase());
    }
    private static void impact(PoseStack ps,MultiBufferSource buf,Cast c,Region r,float t,Vec3 camera){
        var a=c.move();
        if(a.id().startsWith("v")&&a.id().length()==4){
            float age=t-a.hit()-r.delay();
            if(age<0||age>=7)return;
            var vc=buffer(buf,"progress");
            double d=a.propOffset(r);
            BossLayers.charge(vc,ps,new Vec3(r.x()+Math.sin(r.yaw())*d,c.y()+.55,r.z()+Math.cos(r.yaw())*d),
                c.model(),a.support(),true,1-age/7,c.phase());
            return;
        }
        if(a.row()==155&&BossVfx.near(r,c,camera))return;
        String id=c.model()+"_"+a.id()+"_fx";
        float f=(t-r.delay()-a.hit())/Math.max(1f,a.end()-a.hit());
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
                String clip="act";
                if(c.phase()>=2&&id.equals("jovian_storm_fx")){
                    var eye=SolBlockModel.get("phase/"+id);
                    if(eye!=null&&eye.clips.containsKey("phase_eye")){
                        mesh=BossPhaseVisuals.skin(eye,"jovian_storm_fx_phase_eye");
                        clip="phase_eye";
                    }
                }
                var action=mesh.clips.get(clip);
                SolBlockModel.renderMesh(mesh,ps,buf,scale,yaw,0,0,alpha,LightTexture.FULL_BRIGHT,true,clip,u*(action==null?18:action.ticks),null);
            }
        }else{
            ps.translate(pos.x,pos.y,pos.z);
            int frame=Math.min(7,(int)(u*8));
            if(a.kind().equals("B")){
                // Clip impact tiles as well as warnings, including safe sectors and holes.
                var vc=buffer(buf,id);
                for(var tile:tiles.getOrDefault(c.uuid(),List.of())){
                    if(tile.delay!=r.delay()||!r.contains(tile.x,tile.z))continue;
                    floor(vc,ps,tile.x-pos.x,tile.y-pos.y+.02,tile.z-pos.z,tile.half,(frame+tile.u)/8f,tile.v,tile.du/8,tile.dv,alpha);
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
        if(altar==null&&casts.isEmpty()){
            boolean any=false;
            for(Entity e:mc.level.entitiesForRendering())if(e instanceof SolBossEntity){any=true;break;}
            if(!any)return;
        }
        var buf=mc.renderBuffers().bufferSource();
        ps.pushPose();ps.translate(-camera.x,-camera.y,-camera.z);
        // Marks are now rendered procedurally by PuzzleVfxRenderer (no spinning vanilla items).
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
            }else if(SolBlockModel.get("props/prop_summon_pillar")!=null){
                String pClip=a.waking()?"waking":"idle";
                float pAge=a.waking()?Math.min(90f,now-wake+pt):(now+pt);
                SolBlockModel.renderClip("props/prop_summon_pillar",ps,buf,1f,0,0,0,1,LightTexture.FULL_BRIGHT,false,pClip,pAge);
                ps.translate(0,2.6+.35*f,0);
            }
            SolBlockModel.render("boss/"+a.model()+"_statue",ps,buf,1f,0,0,0,1-f,LightTexture.FULL_BRIGHT,false);
            ps.popPose();
        }
        visible.clear();
        var active=new HashSet<UUID>();
        for(Entity e:mc.level.entitiesForRendering()){
            var c=casts.get(e.getUUID());
            if(c==null&&e instanceof SolBossEntity sb){
                String modelId=sb.getModel();
                if(!modelId.isEmpty()&&rigs.containsKey(modelId)){
                    double angle=sb.getYawLock()!=0f?sb.getYawLock():Math.toRadians(sb.getYRot());
                    c=new Cast(sb.getUUID(),modelId,now,-1,sb.getX(),sb.getY(),sb.getZ(),angle,0,0,1,1.0);
                    casts.put(sb.getUUID(),c);
                }
            }
            if(c==null||!(e instanceof net.minecraft.world.entity.LivingEntity living))continue;
            drawBoss(living,c,ps,buf,pt);
            active.add(c.uuid());
            if(!e.isAlive())continue;
            BossVfxMesh.onPhaseCheck(c,camera,now);
            BossVfxMesh.tickBodyAura(c,e.getPosition(pt),camera,now);
            BossVfxMesh.drawWeaponTrail(buf,ps,c.uuid(),c.model(),c.index()>=0&&c.move().support(),c.phase(),camera,now);
            if(c.index()<0)continue;
            float t=c.age(now-c.start()+pt);
            if(t<0||t>c.move().end()+30)continue;
            var fx=cues.get(c.uuid());
            if(fx==null||fx.start!=c.start()){fx=new BossEffects(c);cues.put(c.uuid(),fx);}
            var zones=c.zones();
            fx.sound(c,t,zones,camera);
            fx.vfx(c,t,zones,camera,sockets.get(c.uuid()));
            warn(ps,buf,c,t,e);
            if(BossVfx.enabled(c.move().row())){
                var accents=BossVfxMesh.additive(buf);
                var position=e.getPosition(pt);
                for(var zone:zones)BossVfx.draw(accents,ps,c,zone,t,camera,position);
            }
            // Wave 3: fake shader-independent ground light pool & projected terrain residual decals
            int pRgb=BossLayers.sheathRgb(c.model(),c.move().support());
            int pRow=BossVfxMesh.stripRow(c.model());
            if(t>=c.move().hit()-4&&t<=c.move().end()+24){
                var poolTiles=tiles.get(c.uuid());
                int tileStep=poolTiles!=null&&poolTiles.size()>140?2:1;
                for(var zone:zones){
                    float dt=t-c.move().hit()-zone.delay();
                    float tail=Math.max(1f,c.move().end()-c.move().hit());
                    if(dt>=0&&dt<tail&&zone.inner()<=0.05){
                        BossVfxMesh.groundLightPool(buf,ps,zone.cx(),c.y(),zone.cz(),Math.min(7.5,zone.reach()*.85),pRgb,(1f-dt/tail)*.28f);
                    }else if(dt>=tail&&dt<tail+24&&poolTiles!=null&&SpellMotion.quality()>0){
                        var resVc=BossVfxMesh.additive(buf);
                        float erode=Math.clamp((dt-tail)/24f,0f,1f);
                        for(int ti=0;ti<poolTiles.size();ti+=tileStep){
                            var tile=poolTiles.get(ti);
                            if(tile.delay!=zone.delay()||!zone.contains(tile.x,tile.z))continue;
                            BossVfxMesh.projectedResidualTile(resVc,ps,(float)tile.x,(float)tile.y+.016f,(float)tile.z,tile.half,pRgb,.32f,pRow,erode);
                        }
                    }
                }
            }
            if(BossArt3D.render(c,zones,t,camera,ps,buf))continue;
            BossPhaseVisuals.props(c,zones,t,camera,ps,buf);
            for(var r:zones)impact(ps,buf,c,r,t,camera);
        }
        BossVfxMesh.renderPhaseEffects(buf,ps,camera,now,pt);
        if(!visible.isEmpty()){
            var flat=buffer(buf,"progress");
            for(Tile tile:visible.values()){
                Timing timing=tile.timing;
                BossLayers.floor(flat,ps,(float)tile.x,(float)tile.y,(float)tile.z,
                    tile.half,tile.edges,timing.support,timing.locked,timing.progress,tile.sweep,tile.mark);
            }
            visible.clear();
        }
        casts.entrySet().removeIf(e->!active.contains(e.getKey())&&now-e.getValue().start()>30);
        BossPhaseVisuals.retain(casts.keySet());BossVfxMesh.retain(casts.keySet());cues.keySet().retainAll(casts.keySet());motions.keySet().retainAll(casts.keySet());tiles.keySet().retainAll(casts.keySet());sockets.keySet().retainAll(casts.keySet());
        if(!SolBlockModel.shaders())buf.endBatch();ps.popPose();
    }
}
