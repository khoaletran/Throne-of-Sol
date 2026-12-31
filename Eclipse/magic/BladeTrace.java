package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;
import java.util.*;

/** Sample the rendered weapon pose. Do not extrude when the item or stance changes. */
public final class BladeTrace {
    record Pair(Vec3 guard,Vec3 tip,long tick,String blade){}
    private static final Map<LivingEntity,Pair[]> tracks=new WeakHashMap<>();
    private static final Map<LivingEntity,Pair[]> hands=new WeakHashMap<>();
    static void clear(){tracks.clear();hands.clear();}
    private static Vec3 curve(Vec3 a,Vec3 b,Vec3 c,Vec3 d,double f){
        double s=f*f,h=s*f;
        return b.scale(1-2.5*s+1.5*h).add(c.scale(.5*f+2*s-1.5*h))
            .add(a.scale(s-.5*h-.5*f)).add(d.scale(.5*(h-s)));
    }
    public static boolean sheathed(){
        var player=Minecraft.getInstance().player;
        var grip=player==null?null:KatanaCues.grips.get(player.getId());
        return grip!=null&&grip.sheathed;
    }
    public static void mouth(LivingEntity owner,PoseStack ps){
        var g=KatanaCues.grips.get(owner.getId());
        if(g==null||SolBlockModel.shadowPass())return;
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        g.mouth=camera.getPosition().add(new Vec3(ps.last().pose().transformPosition(new Vector3f(0,.07935f,0))));
    }
    public static void sample(LivingEntity owner,PoseStack ps,MultiBufferSource buf,String id,float scale){
        var mc=Minecraft.getInstance();
        boolean planet=id.startsWith("katana_");
        boolean first=owner==mc.player&&mc.options.getCameraType().isFirstPerson();
        if(owner==null||mc.level==null||owner.level()!=mc.level||SolBlockModel.shadowPass()||owner.isInvisible()||
           !planet&&(first||SpellMotion.quality()==0))return;
        var act=SpellMotion.action(owner.getId());
        if(!planet&&!owner.swinging&&(act==null||!act.key.equals("kiem_linh")||act.age>act.peak+5))return;
        var mesh=SolBlockModel.get(id);
        if(mesh==null)return;
        float[] point=mesh.tips.computeIfAbsent(-101,k->{
            float[] best={0,.2f,0};
            for(var q:mesh.quads)for(var v:q.p)if(v[1]>best[1])best=v;
            return best;
        });
        int tint=Arsenal.tint(id);
        var mat=ps.last().pose();
        var camera=mc.gameRenderer.getMainCamera();
        Vec3 origin=camera.getPosition();
        Vector3f base=mat.transformPosition(new Vector3f(0,(id.startsWith("katana_")?.07f:.20f)*scale,0));
        Vector3f end=mat.transformPosition(new Vector3f(point).mul(scale));
        Vec3 g=origin.add(new Vec3(base)),tip=origin.add(new Vec3(end));
        if(g.distanceToSqr(owner.position())>12||g.distanceToSqr(origin)>1296)return;
        long tick=mc.level.getGameTime();
        var grip=KatanaCues.grips.get(owner.getId());
        boolean batto=false;
        if(planet){
            if(grip!=null){
                if(!first){grip.guard=g;grip.tip=tip;grip.seen=tick;}
                else{
                    // First-person matrices are camera-local. Convert only the stored sockets.
                    var v=new Vector3f(base).rotate(camera.rotation());
                    var w=new Vector3f(end).rotate(camera.rotation());
                    grip.guard=origin.add(new Vec3(v));grip.tip=origin.add(new Vec3(w));grip.seen=tick;
                }
                batto=!grip.sheathed&&tick-grip.changed<8;
            }
            if(!MythicSettings.on[2]||MythicFx.hidden()||batto&&!MythicSettings.on[6]&&!owner.swinging){(first?hands:tracks).remove(owner);return;}
            if(!owner.swinging&&!batto&&(grip==null||!grip.attack)){(first?hands:tracks).remove(owner);return;}
        }
        var list=(first?hands:tracks).computeIfAbsent(owner,k->new Pair[5]);
        var last=list[4];
        if(last!=null&&(!last.blade.equals(id)||tick-last.tick>1||tip.distanceToSqr(last.tip)>16))Arrays.fill(list,null);
        if(list[4]==null||list[4].tick!=tick)System.arraycopy(list,1,list,0,4);
        list[4]=new Pair(g,tip,tick,id);
        if(list[3]==null||end.distanceSquared(base)<.02)return;
        var world=new PoseStack();
        world.translate(-origin.x,-origin.y,-origin.z);
        var u=Ultra.open(new MagicScene(world,buf,planet?MythicFx.weight(owner.getId()):1f,0,0),tip,4,owner.getId());
        if(u==null||!planet&&u.q==0)return;
        u.relic=planet;
        double breadth=!planet?.43:first?.19:u.q==0?.18:batto?.58:.43;
        if(planet&&u.q>0){
            var delta=tip.subtract(list[3].tip);
            if(delta.lengthSqr()>.012)for(int j=0;j<(first?3:4);j++){
                var p=tip.lerp(g,j*.074);
                u.streak(p,p.subtract(delta.scale(.38+j*.14)),.021,tint);
            }
            if(batto)new Sculpt(u,id).rim(tip,MagicScene.UP,Sculpt.basis(owner.getLookAngle()),.21,.021,tick,6.28,tint,.61);
        }
        for(int i=1;i<5;i++){
            Pair b=list[i-1],c=list[i];
            if(b==null)continue;
            Pair a=i>1&&list[i-2]!=null?list[i-2]:b,d=i<4?list[i+1]:c;
            Vec3 prev=b.tip,inner=prev.lerp(b.guard,breadth);
            for(int j=1;j<=4;j++){
                double f=j*.25;
                var p=curve(a.tip,b.tip,c.tip,d.tip,f);
                var h=p.lerp(curve(a.guard,b.guard,c.guard,d.guard,f),breadth);
                double w=(i-1+f)/4;
                u.face(inner,prev,p,h,tint,.60*w);
                if(u.q>0)u.face(prev.lerp(inner,.25),prev,p,p.lerp(h,.25),0xf2f8ff,.89*w);
                if(planet&&u.q>0)MythicFx.trail(u,id,prev,p,inner,h,w,i*4+j);
                prev=p;inner=h;
            }
        }
    }
}
