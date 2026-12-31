package sol.magic;

import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;
import static sol.magic.MythicSettings.on;

/** Short-lived particles keep their world-space emission point, including after unequip. */
public final class MythicFx {
    static final String[] IDS="katana_mercury katana_venus katana_mars katana_jupiter katana_saturn katana_uranus katana_neptune katana_earth".split(" ");
    static final String[] TEX="silver_ash petal_drift ember_spark volt_spark clock_flake frost_crystal abyss_bubble_4f leaf_flutter_4f".split(" ");
    static int key(String id){for(int i=0;i<8;i++)if(IDS[i].equals(id))return i;return 0;}
    static int color(int k){return k==4?0xffc453:Arsenal.tint(IDS[k]);}
    record Dust(int owner,int k,Vec3 p,Vec3 v,long born,int life,boolean sprint,double phase){}
    record Strike(int owner,int k,Vec3 p,long born){}
    record Exit(int owner,String blade,Vec3 mouth,Vec3 guard,Vec3 tip,long born){}
    static final ArrayDeque<Exit> exits=new ArrayDeque<>();
    static void unequip(int owner,KatanaCues.Grip grip,Vec3 foot,long now){
        if(grip==null||grip.sheathed||grip.guard==null||grip.tip==null||now-grip.seen>2||!on[6])return;
        if(exits.size()>=32)exits.removeFirst();
        Vec3 mouth=grip.mouth!=null&&foot.distanceToSqr(grip.mouth)<4?grip.mouth:foot.add(0,.86,0);
        exits.add(new Exit(owner,grip.id,mouth,grip.guard,grip.tip,now));
    }
    static final ArrayDeque<Dust> motes=new ArrayDeque<>();
    static final ArrayDeque<Strike> hits=new ArrayDeque<>();
    static final Map<Integer,Double> credit=new HashMap<>();
    static int show=-1,until;
    static long begin;
    static Arsenal.Cut demo;
    record Pulse(int key,int owner,int left,Vec3 from,Vec3 to,long born){}
    private static final Map<Integer,ArrayList<Vec3>> tracks=new HashMap<>();
    static final Deque<Pulse> pulses=new ArrayDeque<>();
    static final Map<Integer,Integer> flowers=new HashMap<>();
    static void action(String clip,Vec3 from,Vec3 to,int left){
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        String[] ids=clip.split(",");
        if(ids.length<2)return;
        int owner,k;
        try{owner=Integer.parseInt(ids[0]);k=Integer.parseInt(ids[1]);}
        catch(NumberFormatException ignored){return;}
        if(k<0||k>=IDS.length)return;
        if(k==1)flowers.put(owner,left);
        if(k==4&&left==1){
            var track=tracks.get(owner);
            if(track!=null)track.add(from);
        }
        if(k==2||k==4||k==1&&left==0)
            Arsenal.cuts.removeIf(c->c.owner()==owner&&c.id().equals(IDS[k]));
        if(pulses.size()>=32)pulses.removeFirst();
        pulses.add(new Pulse(k,owner,left,from,to,mc.level.getGameTime()));
    }
    // Optional baked hero models from the parallel Dot package. No classpath asset is required.
    static void hero(Ultra u,Arsenal.Cut cut,float age){
        int k=key(cut.id());
        if(k==1||u.q==0)return;
        String model="my6_"+sol.MythicRules.id(k)+"_hero";
        var mesh=SolBlockModel.get(model);
        if(mesh==null||mesh.height<=0)return;
        var origin=cut.origin();var dir=cut.dir();
        String clip="attack";
        float frame=age;
        double height;
        switch(k){
            case 0->{origin=origin.add(dir.scale(7*Sculpt.snap((age+.2)/4))).add(0,1,0);height=.72*mesh.height;}
            case 2->{origin=origin.subtract(dir.multiply(1,0,1).normalize().scale(1.85));height=9;}
            case 3->{
                Vec3 at=cut.hit().length>0?cut.target(0,0):null;
                if(at==null)return;
                origin=at.add(0,6*(1-unit(age/8)),0);height=4.5;
            }
            case 4->{height=3.6;clip=age<18?"spawn":"loop";frame=age<18?age:age-18;}
            case 5->{origin=origin.add(dir.scale(8*unit(age/14)));height=3.2;}
            case 6->{origin=origin.add(dir.scale(4));height=5.2;}
            default->{height=6;clip=age<26?"spawn":age>=142?"exit":"loop";frame=age<26?age:age>=142?age-142:age-26;}
        }
        if(k==2&&age>=28){clip="exit";frame=age-28;if(frame>=16)return;}
        if(k==3){clip=age<14?"dive":"retarget";if(age>=14)frame=age-14;}
        if(k==5&&age>=26){clip="exit";frame=age-26;}
        if(k==6&&age>=32){clip="exit";frame=age-32;}
        u.mesh(model,origin,height/mesh.height,yaw(dir),0,clip,frame);
        String prefix="my6_"+sol.MythicRules.id(k)+"_";
        Vec3 start=cut.origin();
        float yaw=yaw(dir);
        switch(k){
            case 0->{
                u.mesh(prefix+"speed_gate",start,.87,yaw,0,"loop",age);
                u.mesh(prefix+"silver_echo",origin.subtract(dir.scale(1.4)),.78,yaw,0,"loop",age);
                if(age>3)u.mesh(prefix+"split_shard",origin,.6,yaw,0,"attack",age-3);
            }
            case 2->{
                if(age>=15){
                    u.mesh(prefix+"lava_fissure",start.add(dir.scale(4)),1.35,yaw,0,"attack",age-15);
                    if(age<28)u.mesh(prefix+"basalt_shard",start.add(dir.scale(5)).add(0,sin((age-15)*PI/13),0),.7,yaw,0,"attack",age-15);
                }
            }
            case 3->{
                u.mesh(prefix+"storm_cloud",origin.add(0,4,0),1.25,yaw,0,"loop",age);
                if(age>=8)u.mesh(prefix+"lightning_fork",origin,1.1,yaw,0,"attack",age-8);
                u.mesh(prefix+"ion_crown",origin,.84,yaw,0,"loop",age);
            }
            case 4->{
                u.mesh(prefix+"time_anchor",start,1,yaw,0,"loop",age);
                u.mesh(prefix+"brass_gear",start.add(1.8,1,0),.82,yaw+age*3,0,"loop",age);
                u.mesh(prefix+"sandglass",start.add(-1.8,1,0),.88,yaw,0,"loop",age);
            }
            case 5->{
                for(int i=1;i<=3;i++)if(age>i*4)u.mesh(prefix+"ice_spire",start.add(dir.scale(i*3)),.64,yaw,0,"spawn",age-i*4);
                for(int i=0;i<min(3,cut.hit().length);i++){
                    var at=cut.target(i,0);
                    if(at!=null)u.mesh(prefix+"ice_prison",at.add(0,-1,0),.87,yaw,0,"loop",age);
                }
                if(age>26)u.mesh(prefix+"crystal_break",origin,1,yaw,0,"attack",age-26);
            }
            case 6->{
                u.mesh(prefix+"maelstrom",origin,1.4,yaw+age*6,0,"loop",age);
                if(age>=16)u.mesh(prefix+"foam_crest",origin,1.5,yaw,0,"attack",age-16);
                var lvl=Minecraft.getInstance().level;
                var owner=lvl==null?null:lvl.getEntity(cut.owner());
                if(owner instanceof net.minecraft.world.entity.LivingEntity who&&who.getAbsorptionAmount()>0)
                    u.mesh(prefix+"tide_shield",who.position(),1,yaw,0,"loop",age);
            }
            case 7->{
                if(age>=26&&age<142)u.mesh(prefix+"canopy",origin.add(0,4.1,0),1,yaw,0,"loop",age);
                u.mesh(prefix+"healing_bloom",origin,.9,yaw,0,"loop",age%40);
                for(int i=0;i<min(3,cut.hit().length)&&age<40;i++){
                    var at=cut.target(i,0);
                    if(at!=null)u.mesh(prefix+"root_snare",at.add(0,-1,0),1,yaw,0,"spawn",age);
                }
            }
        }
    }
    static void array(Ultra u,Arsenal.Cut cut,float age){
        var mc=Minecraft.getInstance();var p=mc.level.getEntity(cut.owner());
        boolean gallery=demo==cut;
        if(!gallery&&(!(p instanceof net.minecraft.world.entity.player.Player who)||!IDS[1].equals(sol.SolItems.planetaryKatanaSlug(who.getMainHandItem()))))return;
        int n=gallery?6:flowers.getOrDefault(cut.owner(),6);
        Vec3 dir=gallery?cut.dir():p.getLookAngle().multiply(1,0,1).normalize();
        Vec3 center=(gallery?cut.origin():p.position()).subtract(dir.scale(.53)).add(0,1.44,0);
        var side=Sculpt.basis(dir);
        u.mesh("my6_venus_bud",center,.48,yaw(dir),0,"loop",age);
        if(age<18)u.mesh("my6_venus_petal_pair",center,.68,yaw(dir)+age*4,0,"spawn",age);
        for(int i=0;i<n;i++){
            double angle=(i-2.5)*.53;
            Vec3 at=center.add(side.scale(sin(angle)*1.19)).add(0,cos(angle)*.91+.06*sin(i+age*.16),0);
            var ps=u.s.ps();ps.pushPose();ps.translate(at.x,at.y,at.z);
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw(dir)));
            ps.mulPose(com.mojang.math.Axis.ZP.rotation((float)angle));
            var flower=SolBlockModel.get("my6_venus_hero");
            if(flower!=null&&flower.height>0)SolBlockModel.renderClip("my6_venus_hero",ps,u.s.buf(), .55f,0,-90,0,(float)(.81*u.a),15728880,true,"loop",age);
            else SolBlockModel.render(IDS[1],ps,u.s.buf(),.47f,0,0,0,(float)(.81*u.a),15728880,true);
            ps.popPose();
            u.sprite("petal_drift",at,.126,0xffbddd,.95,i);
        }
    }
    static void extras(PoseStack ps,MultiBufferSource buf,long now,float pt){
        if(!on[5])return;
        for(var a:pulses){
            float t=now-a.born+pt;
            var u=open(ps,buf,a.to,a.owner,t,unit(1-t/10));
            if(u==null)continue;
            var fx=new MasterFx(u,IDS[a.key]);
            switch(a.key){
                case 1->{
                    var head=a.from.add(0,2.15,0).lerp(a.to,unit(t/5));
                    u.streak(head,a.from.add(0,1.9,0),.03,0xffc0e0);
                    u.sprite("petal_drift",head,.27,0xff8fbe,1,0);
                    if(a.left==0){burst(u,1,a.to,t/10);u.mesh("my6_venus_blossom",a.to,1,0,0,"attack",t);}
                }
                case 3->fx.fork(a.to.add(0,4,.17),a.to,.057,2);
                case 4->{
                    if(a.left==0)break;
                    Vec3 origin=a.left==1?a.from:a.to;
                    double phase=unit(t/9);
                    fx.rim(origin.add(0,.12,0),radial(0),radial(1.57),7*(1-pow(1-phase,3)),.07,t*.06,6.28,0xffcb68,1-phase);
                    for(int i=0;i<12;i++){
                        Vec3 shard=origin.add(radial(i*PI/6).scale(.4+phase*5)).add(0,.3+sin(phase*PI)*(1+i%3),0);
                        u.sprite("clock_flake",shard,.23,i%2==0?0xffd36a:0xb586ff,1-phase,i);
                    }
                    if(a.left!=1)break;
                    var track=tracks.get(a.owner);
                    Vec3 prev=a.from.add(0,1,0);
                    for(int i=0;i<14;i++){
                        double q=unit(phase-i*.023);
                        Vec3 point=a.from.lerp(a.to,q);
                        if(track!=null&&track.size()>1){
                            double pos=(1-q)*(track.size()-1);
                            int j=min(track.size()-2,(int)pos);
                            point=track.get(j).lerp(track.get(j+1),pos-j);
                        }
                        var head=point.add(0,1,0);
                        u.streak(head,prev,.065,0xffc663);
                        if(i%3==0)u.streak(head.add(0,.68,0),head.add(0,-.8,0),.12,0xb586ff);
                        prev=head;
                    }
                }
                case 5->burst(u,5,a.to,t/10);
            }
        }
        var mc=Minecraft.getInstance();
        if(mc.player!=null&&mc.level!=null&&MythicHud.data[0]==5&&MythicHud.data[6]>0&&now-MythicHud.received<30&&IDS[5].equals(sol.SolItems.planetaryKatanaSlug(mc.player.getMainHandItem()))){
            var target=mc.level.getEntity((int)MythicHud.data[6]);
            if(target!=null&&!target.isInvisible()){
                var pos=target.getPosition(pt).add(0,target.getBbHeight()+.34,0);
                var u=open(ps,buf,pos,mc.player.getId(),now%20+pt,1);
                if(u!=null)u.sprite("frost_crystal",pos,.27,0x84ffff,1,1);
            }
        }
    }
    static void clear(){tracks.clear();pulses.clear();flowers.clear();motes.clear();hits.clear();exits.clear();credit.clear();show=-1;demo=null;}
    static boolean hidden(){
        var screen=Minecraft.getInstance().screen;
        return AwakenFilm.playing()||screen instanceof sol.CaseSpinScreen||screen instanceof sol.MythicPreview;
    }
    static float weight(int id){
        var p=Minecraft.getInstance().player;
        return p!=null&&id==p.getId()?1:MythicSettings.others*.01f;
    }
    static void impact(String id,int owner,Vec3 p,long now){
        if(!on[3]||hidden()||weight(owner)==0)return;
        if(hits.size()>=48)hits.removeFirst();
        hits.addLast(new Strike(owner,key(id),p,now));
    }
    static void tick(Minecraft mc,long now){
        pulses.removeIf(a->now-a.born>=10||now<a.born);
        tracks.keySet().removeIf(id->Arsenal.cuts.stream().noneMatch(c->c.owner()==id&&c.id().equals(IDS[4]))
            &&pulses.stream().noneMatch(a->a.owner==id&&a.key==4));
        for(var c:Arsenal.cuts)if(c.id().equals(IDS[4])&&mc.level.getEntity(c.owner()) instanceof net.minecraft.world.entity.player.Player player){
            var track=tracks.computeIfAbsent(c.owner(),id->new ArrayList<>());
            if(track.isEmpty())track.add(c.origin());
            if(track.size()<102)track.add(player.position());
        }
        flowers.keySet().removeIf(i->mc.level.getEntity(i)==null);
        if(hidden()){motes.clear();hits.clear();exits.clear();return;}
        if(show>=0&&(now<begin||now-begin>=(show==0?71:show==1||show==7?218:show==4?158:144))){
            if(now<begin||show+1>=until){show=-1;demo=null;}else start(show+1);
        }
        exits.removeIf(e->now<e.born||now-e.born>=6);
        hits.removeIf(h->now<h.born||now-h.born>=10);
        motes.removeIf(m->{
            var grip=KatanaCues.grips.get(m.owner);
            var who=mc.level.getEntity(m.owner);
            return who==null||who.isInvisible()||now<m.born||now-m.born>=m.life||
                ((grip==null||!IDS[m.k].equals(grip.id))&&now-m.born>=16);
        });
        credit.keySet().retainAll(KatanaCues.grips.keySet());
        if(!on[0]||SpellMotion.quality()==0||MythicSettings.density==0)return;
        for(var p:mc.level.players()){
            int id=p.getId();
            var g=KatanaCues.grips.get(id);
            if(g==null||g.sheathed||p.isInvisible()||p.distanceToSqr(mc.player)>1024||weight(id)==0)continue;
            Vec3 vel=new Vec3(p.getX()-p.xo,0,p.getZ()-p.zo);
            if(vel.lengthSqr()>4)continue;
            boolean moving=vel.lengthSqr()>.0006,run=moving&&p.isSprinting();
            double rate=(g.attack?9:run?6.5:moving?4:2.5)*MythicSettings.density/60.;
            double debt=credit.getOrDefault(id,0.)+rate/20;
            credit.put(id,debt%1);
            if(debt<1)continue;
            int k=key(g.id);
            double a=now*2.39996+id;
            Vec3 dir=vel.normalize(),base=p.position().subtract(dir.scale(.24));
            if(motes.size()>=160)motes.removeFirst();
            motes.addLast(new Dust(id,k,base,dir,now,run?16:moving?23:34,run,a));
        }
    }
    static Ultra open(PoseStack ps,MultiBufferSource buf,Vec3 p,int owner,float age,float opacity){
        var u=Ultra.open(new MagicScene(ps,buf,weight(owner)*opacity,age,40),p,4,owner);
        if(u!=null){u.micro=true;u.relic=true;}
        return u;
    }
    static void draw(PoseStack ps,MultiBufferSource buf,long now,float pt){
        var mc=Minecraft.getInstance();
        extras(ps,buf,now,pt);
        if(show>=0&&demo!=null)gallery(ps,buf,now-begin+pt);
        if(on[6])for(var e:exits){
            float age=now-e.born+pt;
            var u=open(ps,buf,e.guard,e.owner,age,1);
            if(u!=null)KatanaCues.drawSteel(u,e.blade,e.mouth,e.guard,e.tip,true,age);
        }
        if(on[3])for(var h:hits){
            float age=now-h.born+pt;
            var u=open(ps,buf,h.p,h.owner,age,unit(1-age/10));
            if(u!=null)burst(u,h.k,h.p,age/10);
        }
        if(SpellMotion.quality()==0)return;
        if(on[1])for(var e:KatanaCues.grips.entrySet()){
            var g=e.getValue();
            if(g.sheathed||g.guard==null||g.tip==null||now-g.seen>2)continue;
            var u=open(ps,buf,g.guard,e.getKey(),now%600+pt,.85f);
            if(u!=null&&u.q>0)blade(u,key(g.id),g.guard,g.tip,u.t);
        }
        if(on[0]&&MythicSettings.density>0)for(var m:motes){
            float age=now-m.born+pt;
            var g=KatanaCues.grips.get(m.owner);
            boolean active=g!=null&&IDS[m.k].equals(g.id);
            float opacity=active?1:unit(1-age/16);
            boolean first=mc.options.getCameraType().isFirstPerson()&&mc.player.getId()==m.owner;
            var u=open(ps,buf,m.p,m.owner,age,opacity*(first?.25f:1));
            if(u!=null&&u.q>0)dust(u,m,age/m.life,first);
        }
    }
    static void dust(Ultra u,Dust m,double f,boolean first){
        int k=m.k,c=color(k);double a=m.phase,fade=sin(PI*unit(f));
        Vec3 base=m.p.subtract(m.v.scale(.32*f)),side=radial(a);
        double height=first?.72:1.94;
        Vec3 p=base.add(side.scale(.39+.14*sin(6*f+a)));
        double y=switch(k){
            case 0->.08+.42*f;
            case 1,7->height*(1-f);
            case 2->.13+height*f*.7;
            case 3->.14+height*.49*abs(sin(a+f*2));
            case 4->.37+.38*(1+sin(a+f*2));
            case 5->height*.87*(1-f);
            default->.08+height*f;
        };
        p=p.add(.16*sin(a+5*f),y,.09*cos(a+6*f));
        u.sprite(TEX[k],p,k==1||k==7?.125:.093,c,.89*fade,(int)a);
        if(k==3&&f<.39)new MasterFx(u,IDS[k]).fork(p,base.add(0,.12,0),.018,(int)a);
        if(k==7&&cos(a)>.45)u.sprite("heal_pollen",p.add(.13,.12,0),.065,0xf7ff71,fade,1);
        if(!m.sprint||first)return;
        if(k==0&&u.q==2&&cos(a)>.42)SolBlockModel.silverEcho(u,m.p,MagicScene.yaw(m.v),.21*fade);
        if(k==2||k==5||k==6)new Sculpt(u,IDS[k]).rim(base.add(0,.045,0),radial(0),radial(1.57),.1+f*(k==6?.47:.13),.032,a,k==5?4:6.28,c,.63*fade);
        if(k==4)new Sculpt(u,IDS[k]).rim(p,radial(0),UP,.17,.017,-a,4.7,c,fade);
        if(k==4||k==1)u.streak(p,p.add(m.v.scale(.42)),.024,c);
    }
    static void heat(Ultra u,Vec3 guard,Vec3 tip,double heat){
        if(heat<.025)return;
        Vec3 side=Sculpt.basis(tip.subtract(guard).normalize());
        Ultra.path.clear();
        for(int i=0;i<=8;i++){
            Vec3 p=guard.lerp(tip,i/8.).add(side.scale(.034*sin(i*3.6)));
            Ultra.path.add(p);
            if(i%2==1)u.sprite("ember_spark",p.add(0,.09+.08*sin(i+u.t*.35),0),.12*heat,0xff7722,.9*heat,i);
        }
        u.line(.082,0xff3107,heat*.72);u.line(.029,0xffc436,heat);
    }
    static void blade(Ultra u,int k,Vec3 guard,Vec3 tip,double t){
        Vec3 axis=tip.subtract(guard).normalize(),x=Sculpt.basis(axis),y=x.cross(axis);
        if(axis.lengthSqr()<.1)return;
        int c=color(k);
        for(int i=0;i<(u.q==2?5:3);i++){
            double f=(t*.028+i*.381)%1,a=t*.19+i*2.4;
            Vec3 p=guard.lerp(tip,f),r=Sculpt.polar(x,y,a).scale(.078);
            switch(k){
                case 0->u.streak(p,p.subtract(axis.scale(.29)),.015,0xe0faff);
                case 1->u.sprite(TEX[k],p.add(r.scale(1.7)),.09,c,sin(f*PI),i);
                case 2->u.sprite(TEX[k],p.add(0,.13*f,0),.083,0xff8833,sin(PI*f),i);
                case 3->{if(i==0&&sin(t*.31)>.37)new MasterFx(u,IDS[k]).fork(guard,tip,.017,(int)t/3);}
                case 4->{if(i<2)new Sculpt(u,IDS[k]).rim(guard.add(axis.scale(.08*i)),x,y,.135+.05*i,.014,i==0?a:-a,5.1,c,.78);}
                case 5->u.sprite("ice_shard",p.add(0,-.26*f,0),.09,c,sin(f*PI),i);
                case 6->u.sprite("water_droplet",p.add(r),.1,0x70faff,sin(f*PI),i);
                case 7->u.sprite("heal_pollen",p.add(r.scale(1.4)),.077,0xcbff61,sin(f*PI),i);
            }
        }
    }
    static void trail(Ultra u,String id,Vec3 a,Vec3 b,Vec3 h,Vec3 j,double f,int i){
        int k=key(id),c=color(k);
        Vec3 delta=b.subtract(j);
        switch(k){
            case 0->{for(double v:new double[]{.36,.73})u.face(a.lerp(h,v),b.lerp(j,v),b.lerp(j,v+.08),a.lerp(h,v+.08),0xddeeff,f*.94);}
            case 1,7->{if(i%3==0)u.sprite(TEX[k],b.add(delta.scale(.31*sin(i))),.126,c,f,i);}
            case 2->u.face(a,b,b.add(delta.scale(.29*abs(sin(i)))),a.lerp(h,.13),0xffbd34,f*.8);
            case 3->u.streak(a.add(delta.scale(.25*sin(i*36))),b.add(delta.scale(.25*sin((i+1)*36))),.022,0xddeaff);
            case 4->{double v=1-f;u.face(a.lerp(h,v),b.lerp(j,v),j.lerp(b,f*.7),h.lerp(a,f*.7),c,1-f);}
            case 5->u.face(a,b,b.add(delta.scale(.43*abs(sin(i)))),a,0xc4ffff,f*.74);
            case 6->{if(i%2==0)u.sprite("sea_foam_puff_4f",b,.115,0xcaffff,f,i);}
        }
    }

    static void burst(Ultra u,int k,Vec3 p,double f){
        int c=color(k);var a=new MasterFx(u,IDS[k]);
        for(int i=0;i<(u.q==0?3:7);i++){
            Vec3 dir=radial(i*2.4),q=p.add(dir.scale(.11+.52*f));
            double y=sin(i*5)*f;
            switch(k){
                case 0->u.streak(q.add(.23,y+.23,0),q.add(-.23,y-.23,0),.029,0xe0fcff);
                case 1->u.sprite(TEX[k],q.add(0,.26*sin(PI*f),0),.19,c,1,i);
                case 2->a.stroke(p,q.add(0,-f,0),radial(i).scale(.15),.033,0xff8236);
                case 3->{if(i<3)a.fork(p,q.add(0,y,0),.021,i);}
                case 4->u.sprite(TEX[k],q.add(0,y,0),.17,c,1,i);
                case 5->a.pillar(p,q.add(0,.5*f,0),.055,1-f);
                case 6->u.sprite("water_droplet",q.add(0,.48*sin(f*PI),0),.16,0x75eaff,1,i);
                case 7->a.stroke(q.add(0,-.64,0),p.add(0,.5*f,0),dir.scale(.29),.044,c);
            }
        }
    }
    static void proc(Ultra u,KatanaCues.Cue cue,Vec3 foot,Vec3 hand,Vec3 target,float t){
        int k=key(cue.blade());
        var a=new MasterFx(u,IDS[k]);
        if(k==0&&cue.count()==0&&t<10)a.rim(foot.add(0,.13,0),radial(0),radial(1.57),.28+t*.13,.057,t,5.7,color(k),1-t/10);
        if(k==3)a.fork(target.add(.26,4,0),target,.052,4);
        if(k==6)u.sprite("water_droplet",target.lerp(hand,t/6),.24,0x58ddff,1,2);
        if(k==7)for(int i=0;i<6;i++)u.sprite("leaf_flutter_4f",foot.add(radial(i*PI/3).scale(.29*sin(PI*t/14))).add(0,t*.04,0),.16,0xa1ff63,1,i);
    }
    static void release(Ultra u,String id,Vec3 mouth,Vec3 guard,Vec3 tip,boolean sheath,double t){
        int k=key(id);double f=unit(t/6);if(sheath)f=1-f;
        Vec3 p=mouth.lerp(tip,f);
        for(int i=0;i<5;i++){
            Vec3 ray=radial(i*2.4+t*(k==4?-.46:.19));
            Vec3 q=p.add(ray.scale(f*(k==7?.13:.34))).add(0,(k==5?-1:1)*f*i*.059,0);
            if(k==3)new MasterFx(u,id).fork(guard,q,.015,i);
            else if(k==0)u.streak(q,guard,.023,0xecffff);
            else u.sprite(TEX[k],q,.15,color(k),sin(PI*f),i);
        }
    }
    static void special(Ultra u,Arsenal.Cut cast,float t){
        int k=key(cast.id()),c=color(k);
        Vec3 o=cast.origin(),d=cast.dir(),side=Sculpt.basis(d),center=o.add(d.scale(3.5));
        var a=new MasterFx(u,cast.id());
        double f=unit(t/10),fade=unit((29-t)/9);
        if(u.q==0||t>=32)return;
        int n=u.q==2?16:10;
        var mc=Minecraft.getInstance();
        boolean first=mc.player!=null&&mc.options!=null&&mc.player.getId()==cast.owner()&&mc.options.getCameraType().isFirstPerson();
        float f1Alpha=first?0.35f:0.86f;
        switch(k){
            case 1->{
                // Clean blossom aura & ground flower bloom (replaces triangle butterfly shapes)
                Vec3 spot=u.floor(o,center);
                a.ghost("hoa_rung_thuc",spot,1.45*f+0.25,yaw(d)+t*3.2f,"loop",0.72f*fade*f1Alpha);
                a.rim(spot.add(0,.12,0),radial(0),radial(1.57),3.6*f,.055,t*.05,6.28,0xffa6df,fade*f1Alpha);
                for(int i=0;i<n;i++){
                    Vec3 v=radial(i*2.4+t*.09);
                    u.sprite(TEX[k],spot.add(v.scale(1.2+2.4*f)).add(0,.35+.9*(sin(t*.12+i)*.5+.5),0),.26,i%2==0?c:0xffd8f0,.8*fade*f1Alpha,i);
                }
            }
            case 2->{
                // Real volcanic fracture + erupting fire pillar at strike endpoint (replaces stick-figure fire man)
                Vec3 end=u.floor(o,o.add(d.scale(7*f)));
                a.ghost("3d156/v032_mars_terrain_fracture",o.add(d.scale(3.6)),1.65*f,yaw(d),"loop",0.85f*fade*f1Alpha);
                if(t>=4){
                    float burstEnv=(float)(unit((t-4)/6)*fade);
                    a.ghost("cot_lua_bung_3d",end,1.55+0.9*burstEnv,yaw(d)+t*5,"loop",0.88f*burstEnv*f1Alpha);
                }
                for(int i=0;i<n;i++){
                    Vec3 v=radial(i*2.4+t*.08);
                    u.sprite("ember_spark",end.add(v.scale(0.8+1.8*f)).add(0,0.4+t*0.14,0),.22,i%2==0?0xff6e19:0xffe066,fade*f1Alpha,i);
                }
            }
            case 3->{
                // Real lightning pillar & zigzag bolt (handles both targeted chain and directional fallback)
                Vec3 target=cast.hit().length>0?cast.target(0,0):null;
                if(target==null)target=u.floor(o,o.add(d.scale(8.5)));
                a.ghost("cot_set_giang_3d",target,1.75*f+0.3,yaw(d)+t*6,"loop",0.86f*fade*f1Alpha);
                a.ghost("tia_set_zig_zag_3d",o.lerp(target,0.5).add(0,0.8,0),1.4*f+0.2,yaw(d),"loop",0.82f*fade*f1Alpha);
                for(int i=0;i<Math.min(8,n);i++){
                    Vec3 v=radial(i*2.4+t*.15);
                    u.sprite("volt_spark",target.add(v.scale(0.6+1.4*f)).add(0,0.5+sin(t+i)*.6,0),.2,0xe8f4ff,fade*f1Alpha,i);
                }
            }
            case 4->{
                for(int i=0;i<12;i++){
                    Vec3 v=radial(i*PI/6);a.stroke(o.add(v.scale(5.3*f)).add(0,.08,0),o.add(v.scale(6*f)).add(0,.08,0),Vec3.ZERO,.089,c);
                }
                a.stroke(o.add(0,.12,0),o.add(radial(min(9,t)*.47).scale(6*f)).add(0,.12,0),Vec3.ZERO,.093,c);
            }
            case 5->{
                Vec3 prev=o.add(0,2,0);
                for(int i=1;i<=n;i++){
                    Vec3 next=o.add(d.scale(8*f*i/n)).add(0,2+.65*sin(i*.6+t*.17),0);
                    u.face(prev,next,next.add(0,.73,0),prev.add(0,.54,0),Sculpt.mix(0x56ffd2,0xb57bff,(double)i/n),.32*fade*f1Alpha);
                    prev=next;
                }
            }
            case 6->{
                if(t<10)return;
                Vec3 base=o.add(d.scale(4));
                for(int i=0;i<6;i++){
                    Vec3 v=radial(i*PI/3+t*.29);
                    a.stroke(base.add(v.scale(1.12)),base.add(0,5*sin(PI*unit((t-10)/22)),0),v.scale(1.33),.15,0x66efff);
                }
            }
            case 7->{
                // Real blooming flower & emerging roots with healing ring (replaces pipe tree)
                Vec3 base=u.floor(o,o.add(d.scale(2.0)));
                a.ghost("hoa_rung_thuc",base,1.65*f,yaw(d)+t*1.2f,"loop",0.78f*fade*f1Alpha);
                a.ghost("re_moc_troi",base.add(side.scale(1.4)),1.2*f,yaw(d)+25,"loop",0.82f*fade*f1Alpha);
                a.ghost("re_moc_troi",base.subtract(side.scale(1.4)),1.2*f,yaw(d)-25,"loop",0.82f*fade*f1Alpha);
                for(int i=0;i<Math.min(10,n);i++){
                    Vec3 v=radial(i*2.4+t*.06);
                    u.sprite("heal_pollen",o.add(v.scale(1.5+3.5*f)).add(0,.35+.8*(sin(t*.1+i)*.5+.5),0),.22,0xe8ff78,fade*f1Alpha,i);
                }
                a.rim(o.add(0,.09,0),radial(0),radial(1.57),6*f,.063,t*.03,6.28,0xbcff79,fade*f1Alpha);
            }
        }
    }
    public static int preview(int id){
        if(id==-2){show=-1;demo=null;return 1;}
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null)return 0;
        until=id<0?8:id+1;start(max(0,id));return 1;
    }
    static void start(int k){
        var mc=Minecraft.getInstance();var p=mc.player;
        begin=mc.level.getGameTime();show=k;
        Vec3 d=p.getLookAngle().multiply(1,0,1).normalize();
        if(d.lengthSqr()<.5)d=radial(0);
        Vec3 origin=p.position().add(d.scale(3)).add(Sculpt.basis(d).scale(.85)),side=Sculpt.basis(d);
        Vec3[] anchors=new Vec3[4];
        for(int i=0;i<4;i++)anchors[i]=origin.add(d.scale(2+i)).add(side.scale(i%2==0?1:-1)).add(0,1,0);
        demo=new Arsenal.Cut(IDS[k],origin,d,begin,p.getId(),new int[]{-1,-1,-1,-1},anchors);
        p.displayClientMessage(Component.translatable("item.solrpg."+IDS[k]),true);
    }
    static void gallery(PoseStack ps,MultiBufferSource buf,float t){
        var cut=demo;int k=show;
        Vec3 o=cut.origin(),x=Sculpt.basis(cut.dir()),hand=o.add(0,1,0);
        var u=open(ps,buf,o,cut.owner(),t,1);
        if(u==null)return;
        Vec3 tip=hand.add(Sculpt.polar(x,UP,1.45-unit((t-27)/9)*2.12).scale(1.46));
        if(t<53){
            ps.pushPose();
            ps.translate(hand.x,hand.y,hand.z);
            var axis=tip.subtract(hand).normalize();
            ps.mulPose(new org.joml.Quaternionf().rotationTo(0,1,0,(float)axis.x,(float)axis.y,(float)axis.z));
            ps.translate(0,.29,0);
            float visible=on[6]?min(unit(t/4),unit((53-t)/5)):1;
            SolBlockModel.render(IDS[k],ps,buf,1.18f,0,0,0,visible,15728880,visible<1);
            ps.popPose();
            if(on[4]&&k==2)heat(u,hand,tip,unit(t/41));
            if(on[0]&&u.q>0)for(int i=0;i<MythicSettings.density/12.;i++)dust(u,new Dust(cut.owner(),k,o,cut.dir(),0,20,t>18,i*2.4),(t/28+i*.2)%1,false);
            if(on[1])blade(u,k,hand,tip,t);
            if(on[6]&&t<6)release(u,IDS[k],o,hand,tip,false,t);
            if(on[2]&&t>=27&&t<=41)for(int i=0;i<10;i++){
                Vec3 a=hand.add(Sculpt.polar(x,UP,1.45-unit((t-27-i*.52)/9)*2.12).scale(1.46));
                Vec3 b=hand.add(Sculpt.polar(x,UP,1.45-unit((t-27-(i+1)*.52)/9)*2.12).scale(1.46));
                u.face(a,b,b.lerp(hand,.51),a.lerp(hand,.51),color(k),.72-i*.069);
                trail(u,IDS[k],a,b,a.lerp(hand,.51),b.lerp(hand,.51),1-i*.1,i);
            }
            if(on[3]&&t>=32&&t<42)burst(u,k,hand.add(x.scale(1.24)),(t-32)/10);
            if(on[4]&&t>=41&&t<47)KatanaCues.passive(u,new KatanaCues.Cue(IDS[k],cut.owner(),-1,k==1?4:k==5?3:0,0,6),o,hand,cut.anchors()[0],cut.dir(),t-41);
            if(on[6]&&t>=47)release(u,IDS[k],o,hand,tip,true,t-47);
        }else if(on[5]&&t-53<cut.life())Arsenal.katana(ps,buf,cut,t-53);
    }
}
