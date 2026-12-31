package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import sol.SolItems;
import java.util.*;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;

/** Client presentation only. Never extrapolate a target from the player's crosshair. */
final class Arsenal {
    record Cut(String id,Vec3 origin,Vec3 dir,long born,int owner,int[] hit,Vec3[] anchors){
        int life(){return switch(id){
            case "katana_mercury"->19;case "katana_venus"->160;case "katana_mars"->49;
            case "katana_jupiter"->34;case "katana_saturn"->100;case "katana_uranus"->40;
            case "katana_neptune"->42;default->160;
        };}
        Vec3 target(int i,float pt){
            var lvl=Minecraft.getInstance().level;
            if(lvl==null)return anchors[i];
            var e=lvl.getEntity(hit[i]);
            if(e!=null)anchors[i]=e.getPosition(pt).add(0,e.getBbHeight()*.56,0);
            return anchors[i];
        }
    }
    static final List<Cut> cuts=new ArrayList<>();
    static void reset(){cuts.clear();MythicFx.clear();KatanaCues.clear();BladeTrace.clear();}
    static int tint(String id){return id.startsWith("katana_")?Accents.dye(id).skin():0x8fa8c8;}
    static void accept(String id,String clip,Vec3 o,Vec3 end,int life,int level,long now){
        if(clip==null||clip.isEmpty())return;
        int[] ids=Arrays.stream(clip.split(",")).mapToInt(Integer::parseInt).toArray();
        if(ids.length==0||(life==6&&ids.length<2))return;
        if(life==7){MythicFx.impact(id,ids[0],o,now);return;}
        if(life==6){KatanaCues.hit(id,ids[0],ids[1],level,now);return;}
        int[] hits=Arrays.copyOfRange(ids,1,ids.length);
        Vec3 dir=end.distanceToSqr(o)<1e-6?new Vec3(0,0,1):end.subtract(o).normalize();
        var c=new Cut(id,o,dir,now,ids[0],hits,new Vec3[hits.length]);
        if(id.equals("katana_mercury"))paths.put(c,new Trace(end,level==2));
        for(int i=0;i<hits.length;i++)c.target(i,1);
        if(cuts.size()>=32)cuts.remove(0);
        if(id.equals("katana_venus"))MythicFx.flowers.put(ids[0],6);
        cuts.add(c);
    }
    static void tick(Minecraft mc){
        long now=mc.level.getGameTime();
        cuts.removeIf(c->now-c.born>=c.life()||now<c.born);
        KatanaCues.tick(mc,now);
        MythicFx.tick(mc,now);
    }
    static void draw(PoseStack ps,MultiBufferSource buf,long now,float pt){
        if(MythicFx.hidden())return;
        MythicFx.draw(ps,buf,now,pt);
        if(MythicSettings.on[5])for(var c:cuts)katana(ps,buf,c,now-c.born+pt);
        KatanaCues.draw(ps,buf,now,pt);
    }
    record Trace(Vec3 end,boolean gold){}
    static final Map<Cut,Trace> paths=new WeakHashMap<>();
    static void blink(Ultra u,Cut c,float t){
        var path=paths.get(c);if(path==null)return;
        Vec3 a=c.origin.add(0,.76,0),b=path.end.add(0,1.16,0);
        double pulse=max(0,1-abs(t-5)/2.5),fade=unit((19-t)/9);
        int edge=path.gold?0xffce69:0x80dfff;
        int count=path.gold?5:3;
        if(t<9)for(int i=0;i<count;i++)
            u.mesh("my6_mercury_silver_echo",c.origin.lerp(path.end,i/(double)count),.7*unit((9-t)/4),yaw(c.dir),0,"loop",t);
        for(int i=0;i<16;i++){
            double f=i/16.;
            Vec3 x=a.lerp(b,f),y=a.lerp(b,f+.0625);
            // Continuous tapered ribbon. Particle quality only affects the motes.
            for(int j=0;j<3;j++){
                double width=fade*(j==0?.105+.21*pulse:j==1?.045+.095*pulse:.016+.033*pulse);
                Vec3 axis=j==0?new Vec3(-c.dir.z,.4,c.dir.x):new Vec3(0,1,0);
                Vec3 left=axis.scale(width*sin(PI*f)),right=axis.scale(width*sin(PI*(f+.0625)));
                u.face(x.subtract(left),y.subtract(right),y.add(right),x.add(left),j==2?0xffffff:edge,
                    fade*(j==0?.23:j==1?.52:.98));
            }
            if(t>=5)u.sprite("silver_ash",x.add(0,sin(i*7.3)*(t-5)*.065,0),.09+.07*pulse,edge,fade,i);
        }
    }
    static void katana(PoseStack ps,MultiBufferSource buf,Cut cut,float t){
        Vec3 o=cut.origin,d=cut.dir;
        float origLife=switch(cut.id){
            case "katana_mercury"->19f;case "katana_venus"->160f;case "katana_saturn"->70f;case "katana_earth"->80f;
            case "katana_jupiter"->18f;case "katana_uranus"->24f;
            case "katana_neptune"->26f;default->(float)cut.life();
        };
        float vt=switch(cut.id){
            case "katana_neptune"->t<16?t*10/16:t-6;
            case "katana_mars"->Math.max(0,t-15);
            default->t*(origLife/cut.life());
        };
        double k=Sculpt.snap(vt/12),fade=unit((cut.life()-t)/5);
        var u=Ultra.open(new MagicScene(ps,buf,(float)fade*MythicFx.weight(cut.owner),vt,origLife),o,cut.id.equals("katana_jupiter")?36:14,cut.owner);
        if(u==null)return;
        u.relic=true;
        if(cut.id.equals("katana_mercury")){blink(u,cut,t);return;}
        MythicFx.hero(u,cut,t);
        if(cut.id.endsWith("venus")){MythicFx.array(u,cut,t);return;}
        if(cut.id.endsWith("mars")&&t<15){
            new Sculpt(u,cut.id).rim(o.add(0,.16,0),MagicScene.radial(0),MagicScene.radial(1.57),1.45-t*.09,.042,t,6.28,0xff7121,.76);
            return;
        }
        MythicFx.special(u,cut,cut.id.endsWith("neptune")||cut.id.endsWith("mars")?vt:t);
        if(cut.id.endsWith("earth")){
            var a=new MasterFx(u,cut.id);
            a.rim(o.add(0,.09,0),MagicScene.radial(0),MagicScene.radial(1.57),6,.068,t*.03,6.28,0x80ef87,.6);
            a.ghost("hoa_rung_thuc",o,1.3*Sculpt.snap(t/10),yaw(d),"loop",.68);
            return;
        }
        if(!cut.id.equals("katana_neptune")){new KatanaArts(u,cut).paint();return;}
        var a=new MasterFx(u,cut.id);
        float yaw=yaw(d);
        Vec3 at;
        switch(cut.id){
            case "katana_neptune" -> {
                at=u.floor(o,o.add(d.scale(4)));
                if(vt<11){
                    double squeeze=1-.45*Sculpt.ease((vt-9)/2);
                    a.ghost("xoay_nuoc_long_3d",at,2.89*k*squeeze,yaw-vt*8,"loop",unit((11-vt)/2)*.82);
                    int count=u.q==0?10:22;
                    for(int i=0;i<count;i++){
                        double f=(i*.618+vt*.078)%1,r=6.5*(1-f)*squeeze;
                        double angle=i*2.4+.9*f-1.6*log(1-.95*f);
                        Vec3 ray=radial(angle);
                        Vec3 foam=at.add(ray.scale(r)).add(0,.24+.16*sin(angle)*r/6.5,0);
                        u.sprite("sea_foam_puff_4f",foam,.16,0xecfcff,sin(PI*f),i);
                    }
                    for(int j=0;j<2;j++){
                        Ultra.path.clear();
                        for(int i=0;i<=u.n;i++){
                            double f=(double)i/u.n,r=(.44+5.96*f)*squeeze;
                            double angle=j*PI+(j==0?1:-1)*(5.8*f-vt*.14);
                            Ultra.path.add(at.add(radial(angle).scale(r)).add(0,.18+(1-f)*.68+.208*r*(1+sin(angle)),0));
                        }
                        u.line(.22,0x1687c8,.76);
                    }
                }
                if(vt>=10)u.wave(at,5,vt-10,0xecfcff);
                breaker(u,at,vt-11,2.70,0);
                breaker(u,at,vt-13,2.22,1);
            }
        }
    }

    // Two curling cross sections. Height is measured from each local floor sample.
    private static final double[] CURL={-.82,-.48,-.39,-.24,0,-.06};
    private static final double[] RISE={0,.35,.74,1,.96,.79};
    private static final int[] WATER={0x051e36,0x0e6ba8,0x1687c8,0x94e5ff,0xecfcff};
    private static void breaker(Ultra u,Vec3 center,double age,double height,int layer){
        if(age<=0||age>=13)return;
        double lift=Sculpt.ease(age/4)*Sculpt.ease((13-age)/5);
        double radius=.88+(4.12-layer*.86)*(1-pow(1-age/13,2.4));
        int n=u.n+u.n/2;
        var mc=Minecraft.getInstance();
        boolean first=mc.options.getCameraType().isFirstPerson();
        Vec3 look=new Vec3(mc.gameRenderer.getMainCamera().getLookVector()).multiply(1,0,1).normalize();
        Vec3[] previous=new Vec3[RISE.length];
        Ultra.path.clear();
        for(int i=0;i<=n;i++){
            double angle=2*PI*i/n;
            Vec3 ray=radial(angle);
            Vec3 foot=u.floor(center,center.add(ray.scale(radius)));
            // Leave an actual opening across the reticle. Iris can turn even a
            // translucent close surface opaque, so exclude the faces themselves.
            Vec3 delta=foot.subtract(u.fx.eye).multiply(1,0,1);
            if(first&&(delta.lengthSqr()<6.25||delta.normalize().dot(look)>.79)){
                if(!Ultra.path.isEmpty())u.line(.115,0xecfcff,.88*lift);
                Ultra.path.clear();previous[0]=null;continue;
            }
            double h=lift*(height+.13*sin(5*angle+age*.57)+.06*cos(9*angle-age*.7));
            boolean connected=previous[0]!=null&&abs(previous[0].y-foot.y)<.6;
            Vec3 lower=null,old=null;
            for(int j=0;j<RISE.length;j++){
                Vec3 p=foot.add(ray.scale(CURL[j]*lift)).add(0,RISE[j]*h,0);
                if(connected&&j>0)
                    u.face(old,lower,p,previous[j],WATER[j-1],lift*(j<3?.39:.58));
                old=previous[j];previous[j]=p;lower=p;
                if(j==3)Ultra.path.add(p);
            }
            if(i<n&&i%3==0){
                double f=(age*.16+i*.618)%1;
                u.sprite("sea_foam_puff_4f",previous[4],.19,0xecfcff,lift*.76,i);
                Vec3 spray=foot.add(ray.scale(.57*f)).add(0,.09+.53*sin(PI*f),0);
                if(lift>.4)u.streak(spray,spray.subtract(ray.scale(.32)).add(0,-.16*cos(PI*f),0),.022,0xecfcff);
            }
        }
        u.line(.115,0xecfcff,.88*lift);
    }

    // Logical event names in the existing packets differ from Blockbench keys.
    static String clip(String id,float age,int life,String original){
        return switch(id){
            case "vespera_guard_pair" -> "guard";
            case "vespera_reflected_beam","jovian_quick_bolt" -> "travel";
            case "vespera_shattered_glass" -> "throw";
            case "jovian_lightning_wall" -> "active";
            case "jovian_world_rod" -> age<9?"plant":"active";
            case "ourion_constellation_links" -> "trace";
            case "ourion_ice_meteor" -> "fall_shell_break";
            case "ourion_frost_shard" -> "fold_release";
            case "gaia_root_lash","gaia_thorn_seed" -> "act";
            case "gaia_resin_circle" -> age<10?"open":life-age<10?"fade":"active";
            case "guardian_key_mace_v","guardian_venom_bell_v","guardian_storm_hammer_v","guardian_tide_shield_v" -> "v_effect";
            case "ares_warbanner_spear_v" -> age<10?"plant":"banner_loop";
            case "mercurios_disc_v" -> "release_return";
            case "nereion_abyss_trident_v" -> "release_whirlpool";
            default -> original;
        };
    }
    static void effect(PoseStack ps,MultiBufferSource buf,BossGearClient.ActiveFx fx,float age){
        String name=fx.model();
        if(!name.startsWith("equipment/")||age>fx.duration())return;
        String id=name.substring(10);
        if(VerdictFx.draw(ps,buf,id,fx,age))return;
        if(RelicArt.render(ps,buf,id,fx,age))return;
        var mesh=SolBlockModel.get(name);
        if(mesh==null)return;
        String clip=clip(id,age,fx.duration(),fx.clip());
        var anim=mesh.clips==null?null:mesh.clips.get(clip);
        float f=unit(age/fx.duration());
        float local=switch(clip){
            case "open","plant" -> age/(id.startsWith("jovian")?9:10);
            case "fade" -> 1-(fx.duration()-age)/10;
            case "banner_loop" -> (age-10)/190;
            default -> f;
        };
        float time=anim==null||anim.loop?age:anim.ticks*unit(local);
        if(clip.equals("banner_loop"))time=age-10;
        Vec3 o=fx.start(),b=fx.end(),axis=b.subtract(o);
        double dist=axis.length();
        var u=Ultra.open(new MagicScene(ps,buf,unit((fx.duration()-age)/3),age,fx.duration()),o.lerp(b,.5),dist*.5+12,-1);
        if(u==null)return;
        u.relic=!id.startsWith("guardian_");
        boolean beam=id.equals("vespera_reflected_beam"),wall=id.equals("jovian_lightning_wall"),link=id.equals("ourion_constellation_links");
        boolean disc=id.equals("mercurios_disc_v"),ice=id.equals("ourion_ice_meteor");
        String family=id.startsWith("jovian")?"loi":id.startsWith("vespera")?"anh_sang":id.startsWith("gaia")?"moc":
            id.startsWith("ourion")?"bang":id.startsWith("kronar")?"khe_gio":id.startsWith("nereion")?"thuy":"kiem_linh";
        if(id.startsWith("ares")||id.startsWith("sol_eclipse"))family="hoa";
        if(id.startsWith("mercurios"))family="anh_sang";
        var a=new MasterFx(u,family);
        float heading=dist>.01?yaw(axis):-fx.yaw();
        float pitch=dist>.01&&!ice?pitch(axis):0;
        double halfDisc=fx.duration()*.55,backDisc=Math.max(1.0,fx.duration()-halfDisc);
        double fallIce=fx.duration()*.52,burstIce=Math.max(1.0,fx.duration()-fallIce);
        double travel=disc?(age<=halfDisc?sin(PI*age/(halfDisc*2)):1-Sculpt.ease((age-halfDisc)/backDisc)):
                ice?pow(unit(age/fallIce),2.2):f;
        Vec3 p=o.lerp(b,travel);
        if(ice&&age>=fallIce)time=anim==null?age:anim.ticks*(.76f+.24f*unit((age-fallIce)/burstIce));
        // Draw the packet model first so optional scenery cannot consume its budget.
        Vec3 anchor=p;

        if(dist>.05&&(wall||link||beam)){
            // Beam is authored along +Z. Wall and constellation span local X.
            Vec3 from=beam?o.add(axis.normalize().scale(min(.72,dist*.22))):o;
            p=beam?from:o.lerp(b,.5);
            ps.pushPose();
            ps.translate(p.x,p.y,p.z);
            ps.mulPose(Axis.YP.rotationDegrees(heading));
            ps.mulPose(Axis.XP.rotationDegrees(pitch));
            if(beam)ps.scale(fx.scale(),fx.scale(),(float)(from.distanceTo(b)/1.76));
            else{
                ps.mulPose(Axis.YP.rotationDegrees(-90));
                ps.scale((float)(dist/(wall?2.04:1.4)),wall?2.52f:1,1);
            }
            SolBlockModel.renderClip(name,ps,buf,1,0,0,0,.88f,15728880,true,clip,time);
            ps.popPose();
            RelicV2.cast(a,id,fx,anchor,heading);
            if(wall)a.fork(o.add(0,1.47,0),b.add(0,1.47,0),.105,3);
            else a.stroke(from,b,link?UP.scale(.21):Vec3.ZERO,beam?.13:.071,a.skin);
            u.sprite(link?"frost_crystal":"light_star",b,.51,a.core,.94,0);
            return;
        }
        if(id.equals("jovian_quick_bolt"))p=p.subtract(axis.normalize().scale(min(1.73,dist*f)));
        if(id.equals("vespera_guard_pair")){
            for(int j:new int[]{-1,1})u.mesh(name,p.add(radial(toRadians(heading)+j*1.19).scale(.98)),1.26,heading+j*27,0,clip,time);
        }else if(id.equals("vespera_shattered_glass")){
            for(int i=0;i<9;i++)u.mesh(name,o.add(radial(i*2.4).scale(2.63*f)).add(0,sin(i*4)*f,0),1.41,heading+i*40,age*9,clip,time);
        }else{
            double size=switch(id){
                case "gaia_resin_circle" -> 6/1.66;
                case "ares_warbanner_spear_v" -> 1.54;
                case "gaia_root_lash" -> 1.53;
                case "ourion_frost_shard" -> 2.15;
                case "gaia_thorn_seed" -> 2.3;
                case "jovian_world_rod" -> 1.35;
                case "nereion_abyss_trident_v" -> 1.48;
                case "ourion_ice_meteor" -> 1.37*Sculpt.ease(age/9)*unit((18-age)/2);
                case "mercurios_disc_v" -> 1.85*1.55*RelicCrests.sunScale(age);
                default -> 1;
            };
            if(id.equals("ares_warbanner_spear_v")){
                p=p.add(0,7*(1-pow(unit(age/10),2.2)),0);
                size*=1-.28*Sculpt.ease((age-6)/4)*unit((12-age)/2);
            }
            if(!id.equals("gaia_resin_circle"))u.mesh(name,p,size*fx.scale(),heading,pitch,clip,time);
        }
        if(!id.startsWith("guardian_"))RelicV2.cast(a,id,fx,anchor,heading);
        if(id.equals("nereion_abyss_trident_v")){
            Vec3 side=axis.normalize().cross(UP).normalize();
            for(int i=-4;i<=4;i++){
                var lip=p.add(side.scale(i*.62)).add(0,.36+1.4*sin(PI*(i+4)/8),0);
                u.sprite("sea_foam_puff_4f",lip,.63,0xcbf4ff,.91,i+4);
            }
        }
        if(ice&&age>=fallIce){u.wave(b,3.2,(age-fallIce)*1.5,a.core);return;}
        if(dist>.05){
            Vec3 dir=axis.normalize().scale(disc&&age>halfDisc?-1:1);
            var tail=p.subtract(dir.scale(min(dist*f,ice?4:1.85)));
            if(id.equals("jovian_quick_bolt"))a.fork(tail,p,.11,2);
            else a.stroke(tail,p,disc?UP.scale(.27):Vec3.ZERO,ice?.35:.14,a.skin);
            if(ice&&age>=fallIce)u.wave(b,3.2,(age-fallIce)*1.9,a.core);
            u.sprite(Fields.motes(family),p,.36,a.core,.85,1);
        }else if(id.equals("gaia_resin_circle")){
            for(int i=0;i<6;i++){
                var v=radial(i*PI/3);
                
                u.sprite("heal_pollen",p.add(v.scale(5.6)).add(0,(age*.043+i*.62)%1,0),.17,a.core,.79,i);
            }
        }else if(id.equals("jovian_world_rod"))u.sprite("electric_arc_4f",p.add(0,2,0),.53,a.core,.96,1);
        else if(id.startsWith("guardian_")){
            u.wave(p,2.8,age*1.1,a.skin);
            if(age>4)u.wave(p,1.9,(age-4)*1.2,a.core);
            double burst=Sculpt.ease(age/8);
            for(int i=0;i<8;i++){
                Vec3 ray=radial(i*PI/4+age*.04);
                Vec3 from=p.add(ray.scale(.35+.8*burst)).add(0,.22,0);
                u.streak(from,from.add(ray.scale(.85)).add(0,.35*(1-f),0),.042,a.core);
            }
            if(age<14)u.sprite(Fields.motes(family),p.add(0,.55,0),.68*(1-age/16),a.core,.92,0);
        }
    }
}
