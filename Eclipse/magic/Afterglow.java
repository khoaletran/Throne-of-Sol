package sol.magic;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.tags.FluidTags;
import java.util.ArrayDeque;
import static sol.magic.MagicScene.*;
import static java.lang.Math.*;

/** Local, bounded cues. Never infer a parry from a miss. */
final class Afterglow {
    record Cue(Vec3 p,Vec3 dir,String key,int owner,int slot,int kind,long birth,int life){}
    static final ArrayDeque<Cue> cues=new ArrayDeque<>();
    static long impact=-100;
    static float weight;
    static double coverage;
    static void clear(){cues.clear();impact=-100;weight=0;BladeTrace.clear();}
    static void focus(Vec3 point,int delay){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||SpellMotion.quality()==0||SolMagicClient.reducedFlash)return;
        float w=unit(1-mc.player.position().distanceTo(point)/42);
        long now=mc.level.getGameTime();
        if(w>0&&(now>impact+8||now<impact-8||w>=weight)){
            impact=now+delay;weight=w*w;
        }
    }
    static double punch(double clock){
        double dt=clock-impact;
        return weight*(dt<0?-2.8*Sculpt.ease(1+dt/4):4.6*Sculpt.ease(1-dt/8));
    }
    static void add(Vec3 p,Vec3 from,String key,int owner,int slot,int kind){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||p.distanceToSqr(mc.player.position())>1296||key.equals("rung_thuc"))return;
        if(cues.size()>=24)cues.removeFirst();
        var dir=p.subtract(from).normalize();
        if(dir.lengthSqr()<.01)dir=UP;
        cues.addLast(new Cue(p,dir,key,owner,slot,kind,mc.level.getGameTime(),kind==2?4:kind==1?3:slot>=3?32:6));
    }
    static void render(MagicScene scene,float pt){
        var level=Minecraft.getInstance().level;
        long now=level.getGameTime();
        cues.removeIf(c->now-c.birth>=c.life||now<c.birth);
        for(Cue c:cues){
            float t=now-c.birth+pt;
            if(t>=c.life)continue;
            var u=Ultra.open(new MagicScene(scene.ps(),scene.buf(),1,t,c.life),c.p,4,c.owner);
            if(u==null)continue;
            var a=new MasterFx(u,c.key);
            Vec3 x=Sculpt.basis(c.dir),y=x.cross(c.dir);
            if(c.kind!=0){
                if(c.kind==2)a.rim(c.p,x,y,.64*Sculpt.snap(t/4),.046,0,2*PI,0xffe3ac,1-t/4);
                else if(t<2){
                    var d=x.add(y).scale(.46);
                    a.stroke(c.p.subtract(d),c.p.add(d),Vec3.ZERO,.053,0xfff9da);
                }
                for(int i=-2;i<=2;i++){
                    Vec3 v=c.dir.scale(c.kind==2?-.34:.24).add(x.scale(.084*i)).add(y.scale(.13*sin(i*3.7)));
                    var p=c.p.add(v.scale(t));
                    u.streak(p,p.subtract(v),.038,c.kind==2?0xffd473:a.core);
                }
            }else{
                Vec3 ground=u.floor(c.p,c.p);
                if(abs(ground.y-c.p.y)<4)surface(a,ground,c.dir,c.slot,t);
                if(c.slot>=3&&t<20)bounce(a,c.p,2.73,1-t/20);
                if(c.slot==5)climax(a,c.p,6,t);
            }
        }
    }
    static void surface(MasterFx a,Vec3 p,Vec3 direction,int slot,double age){
        var u=a.u;
        if(u.q==0||u.lod<.5||age>=30)return;
        var level=Minecraft.getInstance().level;
        var pos=BlockPos.containing(p.add(0,-.14,0));
        if(!level.hasChunkAt(pos))return;
        var state=level.getBlockState(pos);
        if(state.isAir())return;
        var s=state.getSoundType();
        boolean water=state.getFluidState().is(FluidTags.WATER)||level.isRainingAt(pos.above());
        boolean metal=s==SoundType.METAL||s==SoundType.COPPER;
        boolean ice=s==SoundType.SNOW||state.is(net.minecraft.tags.BlockTags.ICE);
        boolean soil=s==SoundType.GRASS||s==SoundType.GRAVEL||s==SoundType.WOOD||state.is(net.minecraft.tags.BlockTags.DIRT);
        double life=slot<3?6:water?16:metal?9:30,f=age/life;
        if(f>=1)return;
        if((ice||water)&&age>1&&slot>=3){
            for(int i=0;i<3;i++){
                Vec3 d=radial(i*2.094+age*.076);
                Vec3 at=p.add(d.scale(.44+age*.076)).add(0,.14+.19*f+.063*sin(age*.41+i),0);
                if(Ultra.reserve(1))u.fx.disk(at,.19+.31*f,i*.81,4,ice?0xa6deff:0xd7f9ff,.27*sin(f*PI)*u.a);
            }
        }
        if(water)a.rim(p,radial(0),radial(PI/2),1.6*Sculpt.snap(f),.12*(1-f),0,PI*2,0xcdf5ff,(1-f)*.64);
        for(int i=0;i<(slot>=3?7:4);i++){
            Vec3 ray=radial(2.4*i+.8).add(direction.multiply(.82,0,.82)).normalize();
            double b=f<.62?f/.62:(f-.62)/.38;
            double h=4*b*(1-b)*(f<.62?1:.3)*(water?1.08:soil?.42:.69);
            Vec3 v=ray.scale((1.41+i*.23)*(1-pow(.88,age)));
            Vec3 tip=p.add(v).add(0,h+.046,0);
            double w=(1-f)*.09;
            if(water||metal){
                u.streak(tip,tip.subtract(ray.scale(.28)).add(0,-.18,0),w,water?0xc8ecff:0xffde8c);
                if(water&&a.school.equals("loi")&&i%3==0&&f<.37)a.fork(p,p.add(v.scale(2)),.04,i);
            }else if(soil)u.leaf(tip,tip.add(ray.scale(.32*(1-f))),ray.cross(UP).scale(w),w,0x56391d,0x948449,0xddbf7f);
            else if(ice)a.shard(tip,tip.add(ray.scale(.27)).add(0,w*4,0),w,0xabedff);
            else if(i<3&&u.models<5100)u.mesh("manh_vo_dat",tip,.17*(1-f),(float)(age*18+i*37),23,"loop",age);
        }
    }
    static void bounce(MasterFx a,Vec3 p,double radius,double strength){
        var u=a.u;
        if(u.q==0||strength<=0||u.lod<.5||FxOptions.detail(FxOptions.Layer.GLOW,u.q)==0)return;
        var floor=u.floor(p,p);
        var lvl=Minecraft.getInstance().level;
        if(lvl==null||lvl.getBlockState(BlockPos.containing(floor.add(0,-.14,0))).isAir())return;
        double h=abs(p.y-floor.y);
        double alpha=min(.36,.31*strength*(1+.11*sin(a.t*.52))/(1+.19*h));
        radius*=1+.13*h;
        u.spill(floor,radius,a.skin,alpha);
    }
    static void climax(MasterFx a,Vec3 p,double r,double age){
        if(age<0||age>18)return;
        var u=a.u;
        if(age<2&&!SolMagicClient.reducedFlash&&u.fx.eye.distanceToSqr(p)>9){
            Vec3 axis=u.fx.eye.subtract(p).normalize(),x=Sculpt.basis(axis),y=x.cross(axis);
            var at=p.add(0,1.31,0);
            a.rim(at,x,y,1.24+age,.16,0,2*PI,0x08060e,.78);
            for(int j=0;j<2;j++){
                var ray=(j==0?x:y).scale((j==0?3.2:1.54)*(1-age*.36));
                a.stroke(at.subtract(ray),at.add(ray),Vec3.ZERO,.084,a.core);
            }
        }
        if(u.q>0&&age<14.4)u.band(p.add(0,.28,0),r*(1-pow(1-age/14.4,2)),.136,0,0,0xdaf1ff,.22*(1-age/14.4));
    }
}
