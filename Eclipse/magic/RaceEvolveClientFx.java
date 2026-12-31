package sol.magic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;
import static sol.magic.CineTimeline.smooth;

final class RaceEvolveClientFx {
    private static final int[] PALETTE={0,0xffc24d,0x5fe7ff,0xf78233,0x8ce9ff,0xc89658,0x19dece,0x70ed8b,0xe92e42,0xff4b21};
    private static final int[] LIGHT={0,0xfffbdc,0xcac3ff,0xffd883,0xb286ff,0xffdc8f,0x9efffc,0xfedb94,0x9a58ff,0xffdc53};
    private static final String[] SCHOOL={"","anh_sang","loi","hoa","bang","thach","thuy","moc","bong_toi","hoa"};
    static int color(int race){return PALETTE[race];}
    static int accent(int race){return LIGHT[race];}
    static void sound(Entity e,SpellMotion.Action a,int age){
        if(age==4){play(e,SoundEvents.WARDEN_HEARTBEAT,.55f,.78f);return;}
        if(age==a.peak+8&&a.tier==3){
            play(e,a.race==6?SoundEvents.CONDUIT_ACTIVATE:a.race==1?SoundEvents.UI_TOAST_CHALLENGE_COMPLETE:SoundEvents.BEACON_ACTIVATE,.48f,1.2f);
        }
        if(age!=a.peak)return;
        SoundEvent impact=switch(a.race){
            case 1->SoundEvents.BEACON_ACTIVATE;
            case 2->SoundEvents.ENDER_DRAGON_FLAP;
            case 3->SoundEvents.ANVIL_LAND;
            case 4->SoundEvents.GLASS_BREAK;
            case 5->SoundEvents.STONE_BREAK;
            case 6->SoundEvents.PLAYER_SPLASH_HIGH_SPEED;
            case 7->SoundEvents.GRASS_BREAK;
            case 8->SoundEvents.WITHER_AMBIENT;
            default->SoundEvents.ENDER_DRAGON_GROWL;
        };
        SoundEvent echo=switch(a.race){
            case 1,7->SoundEvents.AMETHYST_BLOCK_CHIME;
            case 2->SoundEvents.TRIDENT_THUNDER.value();
            case 4->SoundEvents.AMETHYST_CLUSTER_BREAK;
            case 5->SoundEvents.ANVIL_LAND;
            case 6->SoundEvents.CONDUIT_ACTIVATE;
            case 8->SoundEvents.WARDEN_ROAR;
            default->SoundEvents.BLAZE_SHOOT;
        };
        play(e,impact,.66f,a.tier==3?.78f:.96f);
        play(e,echo,.48f,1.15f);
    }
    private static void play(Entity e,SoundEvent s,float gain,float pitch){
        var l=Minecraft.getInstance().level;
        if(l!=null)l.playLocalSound(e.getX(),e.getY(),e.getZ(),s,SoundSource.PLAYERS,gain,pitch,false);
    }
    static void title(GuiGraphics g,SpellMotion.Action a,float t){
        float alpha=a.film.title(t);
        if(alpha<.04)return;
        var mc=Minecraft.getInstance();
        var font=mc.font;
        boolean high=a.tier==3;
        String prefix="solrpg.race."+a.race;
        String name=Component.translatable(prefix+".t"+a.tier+".title").getString();
        boolean vi=mc.getLanguageManager().getSelected().equals("vi_vn");
        String line=(high?(vi?"★ ĐỈNH CAO CẤP 3":"★ TIER III"):(vi?"✦ TIẾN HÓA CẤP 2":"✦ TIER II"))+
            "  ·  "+Component.translatable(prefix+".name").getString();
        int width=max(178,max(font.width(line),font.width(name))+34);
        int tint=((int)(alpha*255)<<24)|accent(a.race);
        var ps=g.pose();
        ps.pushPose();ps.translate(g.guiWidth()/2,max(20,g.guiHeight()-(AwakenFilm.detached()?35:64)),0);
        float size=min(1.05f,(g.guiWidth()-12f)/width);
        ps.scale(size,size,1);
        int r=(int)(width*.5*smooth(alpha));
        g.fillGradient(-r,-16,r,16,((int)(alpha*185)<<24)|0x0b0913,((int)(alpha*224)<<24)|0x121126);
        g.fill(-r,-17,r,-16,tint);g.fill(-r,16,r,17,tint);
        if(alpha>.45f){
            g.drawCenteredString(font,line,0,-11,tint);
            g.drawCenteredString(font,name,0,2,((int)(alpha*255)<<24)|0xfff8eb);
        }
        ps.popPose();
    }
    static void draw(MagicScene scene,Entity e,SpellMotion.Action a,float pt){
        Vec3 floor=e.getPosition(pt).add(0,.09,0);
        var u=Ultra.open(scene,floor,8,e.getId());
        if(u==null)return;
        int id=a.race,c=color(id),gold=accent(id);
        boolean high=a.tier==3;
        double t=scene.age(),x=t-a.peak,spin=t*.055;
        double grow=smooth(t/a.peak);
        double power=smooth(x/12)*(1-a.film.exit(t));
        var v=new MasterFx(u,SCHOOL[id]);
        Vec3 front=Vec3.directionFromRotation(0,e.getYRot()),side=front.cross(UP);
        Vec3 heart=floor.add(0,e.getBbHeight()*.65+AwakenFilm.lift(e,pt),0);
        Vec3 back=heart.subtract(front.scale(.48));
        u.band(floor,.58+grow*.63,.048,.03,spin,c,.7);
        if(Minecraft.getInstance().player==e&&!AwakenFilm.detached()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()){
            if(x>=0)u.band(floor,1.15+2*power,.08,.04,spin,gold,.75);
            return;
        }
        if(x<0){
            double r=1.8-1.6*grow;
            for(int j=0;j<(high?6:4);j++)
                v.twist(floor,r,.15,heart.y-floor.y,.52,spin*2+2*PI*j/(high?6:4),.022+.035*grow,j%2==0?c:gold);
            u.shell(heart,.12+.11*grow,.15+.09*grow,gold,c,.75);
            return;
        }
        if(x<18){
            v.burst(heart,high?22:14,high?4:3,1.75,x/18,gold);
            u.band(floor,.2+x*.25,.12,.02,spin,gold,1-x/18);
        }
        if(power<.01)return;
        double r=power*(high?2.65:1.94),h=power*(high?4.8:3.15);
        int n=high?8:4;
        switch(id){
            case 1 -> {
                for(int j=0;j<(high?3:1);j++)
                    u.band(heart.add(0,.95+j*.35,0),r*(.47+j*.16),.08,.1+j*.14,spin*(j==1?-1:1),j==1?c:gold,.96);
                for(int j=0;j<n;j++){
                    var base=floor.add(radial(spin*.3+j*2*PI/n).scale(r*.82));
                    v.shard(base,base.add(0,h,0),.13*power,c);
                }
                if(high)v.pillar(floor.subtract(front.scale(.8)),back.add(0,h,0),.42,power);
            }
            case 2 -> {
                v.wings(back,side,power*(high?1.25:.84));
                for(int j=0;j<(high?2:1);j++)v.twist(floor,r,.6,h,1.3,spin+j*PI,.09*power,c);
                if(high)for(int i=0;i<6;i++){
                    var p=floor.add(radial(i*PI/3+spin*.35).scale(r));
                    v.fork(p.add(0,h,0),p,.055*power,i);
                }
            }
            case 3 -> {
                u.spill(floor,r,c,.72*power);
                for(int j=0;j<(high?6:2);j++)
                    u.band(floor.add(0,j*.055,0),r*(1-j*.104),.044,.05,spin+j,c,.87);
                v.burst(floor,18,r,1.55,x%19/19,gold);
                if(high)for(int j=0;j<2;j++){
                    var base=floor.subtract(front.scale(.84)).add(0,j*h*.47,0);
                    v.pillar(base,base.add(0,h*.54,0),.55-j*.16,power);
                    v.twist(base,.46,1.1,h*.54,1.2,spin*(1-2*j),.12,c);
                }
            }
            case 4 -> {
                for(int j=0;j<(high?8:6);j++){
                    var ray=radial(j*2*PI/(high?8:6)+spin*.16);
                    var base=floor.add(ray.scale(r)).add(0,high?0:.5+.25*sin(t*.11+j),0);
                    v.shard(base,base.add(ray.scale(.37)).add(0,h*(high?.62+.23*sin(j):.36),0),.29*power,c);
                }
                if(high){
                    for(int j=0;j<3;j++)v.twist(back.add(0,.81+j*.27,0),r,r*.82,1.56,.72,spin*.34+j*.14,.17,j==1?c:gold);
                    v.burst(back.add(0,1.8,0),19,r,1.4,x%26/26,0xefffff);
                }
            }
            case 5 -> {
                v.fault(floor,r,min(.55,x/32),high?8:4);
                if(high)for(int i=0;i<6;i++){
                    var p=floor.add(radial(i*PI/3).scale(r));
                    v.shard(p,p.add(0,h*(.52+.16*sin(i)),0),.46*power,c);
                }
                for(int j=0;j<(high?2:1);j++)for(int i=0;i<4;i++){
                    double theta=spin*(1-2*j)+i*PI/2;
                    var rock=heart.add(radial(theta).scale(r*(1-j*.27))).add(0,.4+j*.8+.52*sin(theta+j),0);
                    v.shard(rock,rock.add(.12,.53*power,.07),.31*power,i%2==0?c:gold);
                }
            }
            case 6 -> {
                for(int j=0;j<(high?3:1);j++){
                    v.twist(floor,r,.5,h,1.45,spin+j*2*PI/3,.14*power,c);
                    u.band(floor.add(0,.12+j*.4,0),r+.23*sin(x*.18+j),.08,.11,spin+j,gold,.8);
                }
                for(int j=0;j<n;j++){
                    var p=floor.add(radial(spin+j*2*PI/n).scale(r*.76)).add(0,h*((x*.026+j*.23)%1),0);
                    u.shell(p,.09,.1,gold,c,.46);
                }
            }
            case 7 -> {
                for(int i=0;i<n;i++){
                    Vec3 ray=radial(i*2*PI/n+spin*.26);
                    Vec3 crown=floor.add(ray.scale(r*.75)).add(0,h*(i%2==0?.72:.56),0);
                    v.stroke(floor.add(ray.scale(r)),crown,ray.scale(-r*.76),.084*power,c);
                    v.petal(crown,ray.add(0,.55,0),r*.47,.24*power,.32);
                    if(high)u.band(crown,.37*power,.034,.6,spin+i,gold,.82);
                }
                v.burst(heart,14,r,1,x%24/24,gold);
            }
            case 8 -> {
                for(int i=0;i<(high?2:1);i++){
                    var center=floor.add(0,i*.75,0);
                    v.dial(center,radial(spin*(1-2*i)),r*(1-.22*i),high?12:6);
                    v.twist(center,r*.74,.38,h*.65,1.5,spin+i*PI,.18,0x33133f);
                }
                if(high)for(int j=0;j<6;j++){
                    var p=floor.add(radial(j*PI/3).scale(r));
                    v.shard(p,p.add(0,h*.82,0),.26*power,0x380c47);
                    v.stroke(p,p.add(0,h*.77,0),radial(j).scale(.53),.05,c);
                }
            }
            case 9 -> {
                for(int j=0;j<(high?2:1);j++){
                    double theta=spin*1.8+j*PI;
                    v.twist(floor,r,.4,h,1.4,theta,.2*power,c);
                    for(int i=0;i<8;i++){
                        double q=i/8.;
                        var ray=radial(theta+q*PI*2.8);
                        var scale=floor.add(ray.scale(r*(1-q)+.4*q)).add(0,h*q,0);
                        v.shard(scale,scale.add(ray.scale(.34)).add(0,.26,0),.12*power,gold);
                    }
                }
                if(high){
                    var pearl=heart.add(0,2.56*smooth(x/43),0);
                    u.shell(pearl,.38*power,.38*power,gold,c,.94);
                    if(x>=43&&x<68)u.band(pearl,(x-43)*.17,.12,0,0,gold,(68-x)/25);
                }
            }
        }
    }
}
