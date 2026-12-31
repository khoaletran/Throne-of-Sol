package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import sol.SolItems;
import java.util.*;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;

final class KatanaCues {
    record Cue(String blade,int owner,int target,int count,long born,int life){}
    static final List<Cue> cues=new ArrayList<>();
    static final Map<Integer,Long> charge=new HashMap<>();
    static final Map<Integer,Grip> grips=new HashMap<>();
    static final class Grip {
        String id;
        boolean sheathed,attack;
        long changed=-100,seen=-100;
        Vec3 tip,guard,mouth;
    }
    static void clear(){grips.clear();cues.clear();charge.clear();}
    static boolean quiet(){return SpellMotion.quality()==0||Minecraft.getInstance().options.particles().get()!=ParticleStatus.ALL;}
    static void hit(String id,int owner,int target,int level,long now){
        if(id.equals("katana_jupiter"))charge.put(owner,now+60);
        if(!MythicSettings.on[4])return;
        int life=switch(id){
            case "katana_mercury"->level==0?60:100;
            case "katana_venus"->level==4?6:100;
            case "katana_uranus"->level==3?6:100;
            case "katana_earth"->14;
            default->6;
        };
        cues.removeIf(c->c.blade.equals(id)&&(id.equals("katana_mercury")?c.owner==owner:c.target==target));
        if(cues.size()>=48)cues.remove(0);
        cues.add(new Cue(id,owner,target,level,now,life));
    }
    static void tick(Minecraft mc,long now){
        cues.removeIf(c->now-c.born>=c.life||now<c.born);
        charge.values().removeIf(t->t<=now);
        grips.entrySet().removeIf(e->mc.level.getEntity(e.getKey())==null);
        for(var p:mc.level.players()){
            String id=SolItems.planetaryKatanaSlug(p.getMainHandItem());
            Grip prev=grips.get(p.getId());
            if(prev!=null&&!p.isInvisible()&&!prev.id.equals(id))MythicFx.unequip(p.getId(),prev,p.position(),now);
            if(id==null||p.isInvisible()||p.distanceToSqr(mc.player)>4096){grips.remove(p.getId());continue;}
            Grip g=grips.computeIfAbsent(p.getId(),k->new Grip());
            boolean sheath=false;
            g.attack=p.swinging;
            if(net.neoforged.fml.ModList.get().isLoaded("epicfight")){
                int st=sol.EpicFightClientCompat.katanaState(p);
                sheath=(st&1)!=0;
                if((st&2)!=0)g.attack=true;
            }
            if(!id.equals(g.id)){g.changed=now;g.tip=g.guard=g.mouth=null;}
            else if(sheath!=g.sheathed){
                g.changed=now;
                mc.level.playLocalSound(p.getX(),p.getY(),p.getZ(),sheath?SoundEvents.IRON_TRAPDOOR_CLOSE:SoundEvents.TRIDENT_THROW.value(),net.minecraft.sounds.SoundSource.PLAYERS,.24f,sheath?1.85f:1.58f,false);
            }
            g.sheathed=sheath;g.id=id;
        }
    }
    static Vec3 tip(int id,Vec3 fallback){
        var g=grips.get(id);
        var lvl=Minecraft.getInstance().level;
        return g!=null&&!g.sheathed&&g.tip!=null&&lvl!=null&&lvl.getGameTime()-g.seen<=2?g.tip:fallback;
    }
    static void draw(PoseStack ps,MultiBufferSource buf,long now,float pt){
        var mc=Minecraft.getInstance();
        for(var entry:grips.entrySet()){
            int id=entry.getKey();var g=entry.getValue();
            var p=mc.level.getEntity(id);if(!(p instanceof LivingEntity le)||g.id==null||p.isInvisible())continue;
            Vec3 foot=p.getPosition(pt),dir=p.getLookAngle(),x=Sculpt.basis(dir);
            Vec3 wrist=now-g.seen<=2&&g.guard!=null?g.guard:foot.add(x.scale(.37)).add(0,1,0).add(dir.scale(.33));
            Vec3 mouth=g.mouth!=null&&g.mouth.distanceToSqr(foot)<3?g.mouth:foot.add(x.scale(-.36)).add(0,.87,0);
            Vec3 point=tip(id,wrist.add(dir.scale(1.14)));
            float t=now-g.changed+pt;
            if(t>=6&&(g.sheathed||!(g.id.equals("katana_mars")||g.id.equals("katana_jupiter"))))continue;
            var u=Ultra.open(new MagicScene(ps,buf,MythicFx.weight(id),t,6),foot,3,id);if(u==null)continue;
            u.relic=true;u.micro=true;
            if(MythicSettings.on[6]&&t>=0&&t<6)drawSteel(u,g.id,mouth,wrist,point,g.sheathed,t);
            if(g.sheathed)continue;
            if(g.id.equals("katana_mars")&&MythicSettings.on[4])MythicFx.heat(u,wrist,point,unit((1-le.getHealth()/max(1,le.getMaxHealth()))/.9));
            if(!MythicSettings.on[1]||quiet()||u.q==0)continue;
            if(g.id.equals("katana_mars")){
                double heat=.26;
                Ultra.path.clear();Ultra.path.add(wrist);Ultra.path.add(wrist.lerp(point,.46));Ultra.path.add(point);
                u.line(.032,0xff501f,heat*.45);
                u.sprite("ember_spark",point.add(0,(now%8+pt)*.035,0),.13,0xffcf58,heat*.4,0);
            }else if(g.id.equals("katana_jupiter")&&!charge.containsKey(id)){
                Ultra.path.clear();Ultra.path.add(wrist);Ultra.path.add(wrist.lerp(point,.6).add(x.scale(.077*sin(now/3))));Ultra.path.add(point);
                u.line(.018,0x906fff,.39);
            }
        }
        if(!MythicSettings.on[4])return;
        for(var c:cues){
            var p=mc.level.getEntity(c.owner);var target=mc.level.getEntity(c.target);
            if(p==null||target==null||p.isInvisible()||target.isInvisible())continue;
            float t=now-c.born+pt;
            var u=Ultra.open(new MagicScene(ps,buf,.74f*MythicFx.weight(c.owner),t,c.life),p.position(),12,c.owner);
            if(u==null)continue;
            u.relic=true;u.micro=true;
            Vec3 foot=p.getPosition(pt),dir=p.getLookAngle(),x=Sculpt.basis(dir);
            var g=grips.get(c.owner);
            Vec3 hand=g!=null&&g.guard!=null&&now-g.seen<=2?g.guard:foot.add(x.scale(.4)).add(0,1,0);
            passive(u,c,foot,hand,target.getPosition(pt).add(0,target.getBbHeight()*.6,0),dir,t);
        }
    }
    static void drawSteel(Ultra u,String id,Vec3 mouth,Vec3 guard,Vec3 tip,boolean sheath,double t){
        int color=Arsenal.tint(id);
        MythicFx.release(u,id,mouth,guard,tip,sheath,t);
        if(sheath){
            if(t<4)new Sculpt(u,id).rim(mouth,radial(0),UP,.26*(1-t/4),.034,t,6.28,color,.74);
        }else{
            if(t<4)u.sprite("light_star",mouth,.37*(1-t/4),color,.77,0);
            var path=Ultra.path;path.clear();
            for(int i=0;i<=6;i++)path.add(guard.lerp(tip,unit((t-2+i*.42)/4)));
            u.line(.048,color,unit((6-t)/2));
        }
    }
    static void passive(Ultra u,Cue c,Vec3 foot,Vec3 hand,Vec3 target,Vec3 dir,float t){
        int n=c.count;Vec3 x=Sculpt.basis(dir);
        var a=new MasterFx(u,c.blade);
        MythicFx.proc(u,c,foot,hand,target,t);
        switch(c.blade){
            case "katana_mercury"->{
                if(n==0)a.stroke(foot.add(0,.16,0),foot.subtract(dir.scale(1.36)).add(0,.12,0),x.scale(.12*sin(t)),.038,a.core);
                else for(int i=0;i<n;i++)a.rim(hand.add(0,i*.07,0),x,dir,.16,.018,t*.04,4.6,a.core,.87);
            }
            case "katana_venus","katana_uranus"->{
                boolean ice=c.blade.endsWith("uranus"),burst=n==(ice?3:4);
                for(int i=0;i<n;i++){
                    Vec3 p=target.add(radial(t*.08+i*2*PI/n).scale(.48+(burst?t*.097:0))).add(0,.14*sin(i+t*.1),0);
                    u.sprite(ice?"frost_crystal":"petal_drift",p,.23,a.skin,.96,i);
                }
                if(burst)a.rim(target,x,dir,.19+t*.13,.04,t,6.28,a.core,.83);
            }
            case "katana_jupiter"->a.fork(hand,target,.033,1);
            case "katana_saturn"->{a.rim(hand,x,UP,.23,.022,-t,6.28,a.skin,.88);a.stroke(hand,hand.add(Sculpt.polar(x,UP,-t).scale(.2)),Vec3.ZERO,.025,a.core);}
            case "katana_neptune"->{
                for(int j=-1;j<=1;j+=2)a.stroke(target.lerp(foot.add(0,1.3,0),t/6),foot.add(0,1.3,0),x.scale(.31*j),.037,a.skin);
            }
            case "katana_earth"->u.sprite("heal_pollen",hand.add(radial(t*.43).scale(.17)).add(0,t*.024,0),.17,a.core,.9,0);
        }
    }
}