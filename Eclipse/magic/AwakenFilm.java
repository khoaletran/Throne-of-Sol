package sol.magic;

import net.minecraft.client.*;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraft.util.Mth;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;

/** No entity translation, camera-type write, input capture or server time changes. */
public final class AwakenFilm {
    static boolean enabled=true;
    public record View(Vec3 pos,float yaw,float pitch){}
    static double ease(double x){double f=unit(x);return f*f*(3-2*f);}
    static double height(double t){return (.92+.055*sin((t-12)*.19))*ease((t-4)/11)*ease((68-t)/12);}
    public static double lift(Entity e,float pt){
        var a=SpellMotion.awakening(e.getId());
        return a==null||a.interrupted||e.isPassenger()||!e.isAlive()?0:height(a.filmFrame(a.age+pt))*(a.race==0?1:.28);
    }
    static boolean playing(){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.getCameraEntity()!=mc.player||mc.screen!=null)return false;
        var a=SpellMotion.awakening(mc.player.getId());
        return a!=null&&!a.interrupted&&a.age<a.length&&mc.player.isAlive();
    }
    static boolean detached(){
        var mc=Minecraft.getInstance();
        var a=mc.player==null?null:SpellMotion.awakening(mc.player.getId());
        return a!=null&&!a.skipped&&a.initial!=null&&a.age<a.length&&mc.getCameraEntity()==mc.player;
    }
    public static View view(Entity entity,float pt,Camera cam){
        Minecraft mc=Minecraft.getInstance();
        var p=mc.player;
        if(p==null||entity!=p||mc.level==null)return null;
        var a=SpellMotion.awakening(p.getId());
        if(a==null||a.interrupted||a.age>=a.length)return null;
        var o=mc.options;
        if(a.initial==null){a.initial=o.getCameraType();a.facing=p.yBodyRot;a.hurt=p.hurtTime;}
        // UltraFlat reopens its unanswered race picker before every camera setup.
        boolean picker=Boolean.getBoolean("sol.ultra.capture")&&mc.hasSingleplayerServer()&&
            mc.screen!=null&&mc.screen.getClass().getName().equals("sol.Choice");
        boolean cancel=(mc.screen!=null&&!picker)||!p.isAlive()||p.isSleeping()||p.isPassenger()||
            p.isFallFlying()||p.isSpectator()||p.hurtTime>a.hurt||o.getCameraType()!=a.initial||
            o.keyAttack.isDown()||o.keyUse.isDown()||o.keyUp.isDown()||o.keyDown.isDown()||
            o.keyLeft.isDown()||o.keyRight.isDown()||o.keyJump.isDown();
        if(cancel||a.skipped||!enabled||SpellMotion.quality()==0||SpellMotion.reduced()){
            a.interrupted=cancel;a.skipped=true;return null;
        }
        a.hurt=p.hurtTime;
        double t=a.age+pt, x=t-a.peak,out=a.film.exit(t);
        double f=ease((x-10)/(a.race==0?40:a.film.returnAt()-a.peak-10));
        var shot=a.race==0?CineTimeline.orbit(a.key,f):CineTimeline.race(a.race,a.tier==3,f);
        double gather=ease(t/a.peak),pull=ease(x/(a.race==8?7:14));
        double angle=.55*(1-gather)+shot.angle()*(.32*gather+.68*pull);
        double dist=(a.tier==3?2.5:2.3)*(1-gather)+(a.tier==3?1.95:1.9)*gather;
        dist+=(shot.distance()-dist)*pull;
        double h=.27-.83*gather+(shot.height()+.56)*pull;
        if(SpellMotion.shaking()&&x>=0&&x<8)h+=sin(x*2.8)*(1-x/8)*(a.race==3||a.race==5?.17:.08);
        Vec3 eye=eye(p,pt);
        Vec3 aim=p.getPosition(pt).add(0,lift(p,pt)+p.getBbHeight()*(.7-.12*gather+.11*pull),0);
        var front=Vec3.directionFromRotation(0,a.facing);
        if(a.arcScale<0)a.arcScale=fitArc(p,eye,front,a);
        angle*=a.arcScale;
        h*=.4+.6*a.arcScale;
        Vec3 offset=front.yRot((float)angle).scale(dist).add(0,h,0);
        // Return on an arc so that the camera never travels through the torso.
        double tail=ease((out-.45)/.55);
        Vec3 home=cam.getPosition().subtract(aim);
        if(o.getCameraType().isFirstPerson())home=Vec3.directionFromRotation(0,cam.getYRot()).scale(-1.75);
        double desired=atan2(home.x,home.z)-atan2(offset.x,offset.z);
        if(out>0&&Double.isNaN(a.returnTurn))a.returnTurn=atan2(sin(desired),cos(desired));
        if(out>0)offset=offset.yRot((float)(a.returnTurn*ease(out/.8)));
        Vec3 at=aim.add(offset).lerp(cam.getPosition(),tail);
        aim=aim.lerp(eye,out);
        at=clip(p,eye,at);
        if(out==0&&at.distanceToSqr(eye)<1.55){
            // A low ceiling or a pillar may still intersect a moving shot.
            Vec3 safe=clip(p,eye,eye.add(front.scale(2.25)));
            if(safe.distanceToSqr(eye)<1.55){a.skipped=true;return null;}
            at=safe;
        }
        var dir=aim.subtract(at);
        float back=(float)ease(out/.88);
        return new View(at,Mth.rotLerp(back,-yaw(dir),cam.getYRot()),Mth.rotLerp(back,pitch(dir),cam.getXRot()));
    }
    private static Vec3 clip(Entity p,Vec3 eye,Vec3 target){
        var block=p.level().clip(new ClipContext(eye,target,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,p));
        if(block.getType()==HitResult.Type.MISS)return target;
        return eye.add(target.subtract(eye).normalize().scale(max(0,eye.distanceTo(block.getLocation())-.25)));
    }
    // Pick a smaller arc once, instead of snapping between candidate angles every frame.
    private static double fitArc(Entity p,Vec3 eye,Vec3 front,SpellMotion.Action a){
        for(int step=4;step>0;step--){
            double scale=step*.25;
            boolean fits=true;
            for(int i=0;i<=6;i++){
                var shot=a.race==0?CineTimeline.orbit(a.key,i/6.):CineTimeline.race(a.race,a.tier==3,i/6.);
                Vec3 delta=front.yRot((float)(shot.angle()*scale)).scale(shot.distance());
                var point=eye.add(delta).add(0,shot.height()*(.4+.6*scale)+(a.race==0?.5:-.15),0);
                if(clip(p,eye,point).distanceToSqr(eye)<3.24){fits=false;break;}
            }
            if(fits)return scale;
        }
        return 0;
    }
    private static Vec3 eye(Entity p,float pt){return p.getEyePosition(pt);}
    static void pose(PlayerModel<?> m,float t){
        float open=(float)(ease((t-14)/5)*ease((68-t)/14));
        float hold=(float)(ease(t/6)*ease((68-t)/12));
        if(hold<=0)return;
        m.head.xRot=Mth.lerp(hold,m.head.xRot,.48f-open*.99f);
        m.head.yRot*=1-hold;
        m.body.xRot=.17f*hold-.32f*open;
        m.rightArm.xRot=m.leftArm.xRot=-1.17f*hold+1.39f*open;
        m.rightArm.yRot=m.leftArm.yRot=0;
        m.rightArm.zRot=-.32f*hold+2.28f*open;
        m.leftArm.zRot=-m.rightArm.zRot;
        m.rightLeg.zRot=.36f*open;m.leftLeg.zRot=-m.rightLeg.zRot;
        m.leftLeg.xRot=.17f*hold;m.rightLeg.xRot=-.13f*hold;
        m.hat.copyFrom(m.head);m.jacket.copyFrom(m.body);
        m.leftSleeve.copyFrom(m.leftArm);m.rightSleeve.copyFrom(m.rightArm);
        m.leftPants.copyFrom(m.leftLeg);m.rightPants.copyFrom(m.rightLeg);
    }
    static void draw(MagicScene scene,Entity e,String key,float pt){
        Vec3 feet=e.getPosition(pt);
        var u=Ultra.open(scene,feet,7,e.getId());
        if(u==null)return;
        double t=u.t;
        var mc=Minecraft.getInstance();
        boolean close=mc.player==e&&!detached()&&mc.options.getCameraType().isFirstPerson();
        if(close){u.band(feet.add(0,.06,0),1.2+.3*sin(t*.18),.06,0,t*.1,Accents.dye(key).skin(),.48);return;}
        var a=new MasterFx(u,t<17?"":key);
        var front=Vec3.directionFromRotation(0,e instanceof net.minecraft.world.entity.LivingEntity p?p.yBodyRot:e.getYRot());
        Vec3 side=front.cross(UP),body=feet.add(0,lift(e,pt),0),c=body.add(0,1.21,0),back=c.subtract(front.scale(.64));
        Vec3 heart=c.add(front.scale(.31));
        Reveal.frame(a,e,feet,c,front,side,t<17?0:ease((t-17)/10)*ease((69-t)/14),pt);
        if(t<17){
            double r=1-ease(t/17);
            int tint=Accents.dye(key).skin();
            u.band(feet.add(0,.05,0),.45+1.5*r,.055,.1,t*.08,tint,1-r);
            for(int i=0;i<4;i++)a.twist(heart.add(0,-1.07*r,0),1.56*r,.07,1.07*r,.37,t*.19+i*PI/2,.045,a.skin);
            u.shell(heart,.08+.14*r,.13+.19*r,a.core,a.skin,.8);
            return;
        }
        double k=ease((t-17)/10)*ease((69-t)/14),x=t-17;
        a.burst(heart,14,3.2,1.2,x/9,a.core);
        if(x<10)u.shell(heart,.18+x*.17,.25+x*.19,a.core,a.skin,.48*(1-x/10));
        if(t>53){
            double wave=ease((t-53)/15);
            u.band(feet.add(0,.08,0),.25+wave*3.6,.085,0,0,a.skin,1-wave);
        }
        if(k<.01)return;
        for(int j=-1;j<=1;j+=2){
            var hand=c.add(side.scale(j*.98)).add(0,.43,0);
            if(x<15)a.stroke(heart,hand,front.scale(.18),.056,a.core);
            switch(key){
                case "hoa" -> {for(int i=0;i<4;i++)a.stroke(body,back.add(side.scale(j*(1.2+i*.34)*k)).add(0,(2.74-i*.47)*k,0),side.scale(j*(1.53+.32*sin(t*.2+i))*k),(.24-i*.035)*k,i==1?a.core:a.skin);}
                case "loi" -> {Vec3 p=hand;for(int i=0;i<6;i++){Vec3 tip=p.add(side.scale(j*(i%2==0?.83:-.31)*k)).add(0,(.39+.16*sin(i+t*.38))*k,0);a.stroke(p,tip,Vec3.ZERO,.075,a.skin);if(i==2)a.shard(tip,tip.add(side.scale(j*.82)),.07,a.core);p=tip;}}
                case "thuy" -> a.twist(body,2.71*k,.57,2.84*k,1.1,t*.113+j*PI/2,.29*k,a.skin);
                case "bong_toi" -> {for(int i=0;i<5;i++)a.stroke(feet.add(side.scale(j*1.89)),back.add(side.scale(j*(1+i*.35))).add(0,(1.74-.15*abs(i-2))*k,0),side.scale(j*.72*k),.23*k,a.core);}
                case "anh_sang" -> {a.shard(feet.add(side.scale(1.58*j)),back.add(side.scale(j*1.58)).add(0,4*k,0),.15*k,a.core);a.petal(back,side.scale(j).add(0,.45,0),2.78*k,.48*k,.59);}
                case "bang" -> {for(int i=0;i<5;i++){var start=feet.add(side.scale(j*(.91+i*.44)));a.shard(start,start.add(side.scale(j*.54)).add(0,(4.52-.71*i)*k,0),.36*k,a.skin);}}
                case "gio" -> {for(int i=0;i<3;i++)a.twist(body.add(0,i*.31,0),.41,3.27*k,1.81*k,.72,t*.16+j*PI/2,.082*k,a.skin);}
                case "moc" -> {for(int i=0;i<4;i++)a.petal(back,side.scale(j*(1.7-.36*i)).add(0,i-.66,0),2.88*k,.42*k,.63);}
                case "thach" -> {for(int i=0;i<4;i++){var base=feet.add(side.scale(j*(1.05+.48*i))).add(0,k*.77,0);a.shard(base,base.add(side.scale(j*.46)).add(0,k*(2.9-.48*i),0),.48*k,a.skin);}}
                case "cat_khong_gian" -> {var ray=side.scale(3.25*k).add(0,j*1.44*k,0);a.stroke(back.subtract(ray),back.add(ray),Vec3.ZERO,.16,a.skin);a.stroke(back.subtract(ray).add(front.scale(.03)),back.add(ray).add(front.scale(.03)),Vec3.ZERO,.09,a.core);}

                case "phan_than" -> a.twist(body.add(side.scale(j*2*k)),.36,.64,1.8*k,.81,j*t*.1,.09,a.skin);
                case "to_tuyen" -> {for(int i=0;i<5;i++)a.stroke(hand,back.add(side.scale(-j*3.91*k)).add(0,(i-2)*1.38*k,0),UP.scale(.12*sin(i+t*.34)),.032,a.core);}
                case "ho_linh" -> a.stroke(back.add(0,1.37*k,0),hand,side.scale(j*1.32*k),.32*k,a.skin);
                case "fenrir" -> a.claws(hand,hand.add(side.scale(j*1.82*k)).add(0,-1,0),UP,.18);
                case "cu_the" -> {var wrist=back.add(side.scale(j*2.67*k));a.stroke(back,wrist,UP.scale(.77*k),.68*k,a.skin);for(int i=0;i<4;i++)a.shard(wrist.add(side.scale(i*.21*j)),wrist.add(side.scale((i*.21+.3)*j)).add(0,.93*k,0),.16*k,a.core);}
                case "hat_nhan" -> a.twist(c.add(0,-1.16,0),2.15*k,1.93*k,2.48,.39,j*PI/2+t*.11,.31*k,a.skin);
                case "kiem_linh" -> {var d=side.scale(j*1.85*k).add(0,2.14*k,0);var h=back.subtract(d);a.stroke(h,back.add(d),Vec3.ZERO,j>0?.24*k:.08*k,a.skin);a.stroke(h.add(0,.05,0),back.add(d).add(0,.05,0),Vec3.ZERO,.041,a.core);a.stroke(h.subtract(side.scale(.43)),h.add(side.scale(.43)),Vec3.ZERO,.13,a.skin);}
            }
        }
        switch(key){
            case "trong_luc" -> u.gravity_accretion_disk_3d(back,2.3*k);
            case "khe_gio" -> {for(int i=0;i<3;i++)u.band(back,1.93*k,.08,i*.77,-t*.048,a.edge,.87);for(int i=0;i<12;i++){double v=i*PI/6;Vec3 ray=side.scale(cos(v)).add(0,sin(v),0);a.shard(back.add(ray.scale(1.71*k)),back.add(ray.scale(2*k)),.09*k,a.skin);}}
            case "nemea" -> {a.mane(back.add(0,.39,0),side,k*2.13);a.armor(body,side);}
            case "fenrir" -> a.jaws(back,side,1.87*k);
            case "roc" -> {a.wings(back,side,k*(1+.09*sin(x*.25)));
                for(int i:new int[]{-1,1})a.stroke(back,back.add(side.scale(i*k*3.38)).add(0,k*2.68,0),UP.scale(.45),.13*k,a.core);a.burst(body,12,3,.65,(x%15)/15,a.core);}
            case "hat_nhan" -> u.shell(heart,.15,.16,a.core,a.skin,.94);
        }
    }
}
