package sol.magic;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.world.phys.Vec3;
import sol.BossArt.Cast;
import sol.BossPattern.Region;
import static java.lang.Math.*;

/** Stateless ribbons in the local frame of one server region. No tick simulation or world writes. */
final class BossVfx {
    private final VertexConsumer out;
    private final PoseStack pose;
    private final boolean low;
    private final int lod;
    private final int phase;
    private final int beatSeed;
    private final int stripRow;
    private final float uvScroll;
    private final float visibility;
    private final boolean dualPass;
    private double x,y,z,w;

    private BossVfx(VertexConsumer out,PoseStack pose,boolean low,int lod,int phase,int beatSeed,int stripRow,float uvScroll,float visibility){
        this.out=out;this.pose=pose;this.low=low;this.lod=lod;this.phase=phase;this.beatSeed=beatSeed;
        this.stripRow=stripRow;this.uvScroll=uvScroll;
        this.visibility=visibility;
        this.dualPass=lod<=1&&!low&&!SolMagicClient.reducedFlash&&FxOptions.Layer.GLOW.value!=0;
    }

    /** Layer 2: hue-shifted bright core derived from sheath color (keeps 3-value hierarchy). */
    private static int coreOf(int rgb){
        int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
        int nr=Math.min(255,r+(255-r)*68/100);
        int ng=Math.min(255,g+(255-g)*72/100);
        int nb=Math.min(255,b+(255-b)*76/100);
        return (nr<<16)|(ng<<8)|nb;
    }

    /** Layer 13: subtle per-beat tint shift so multi-beat moves read as distinct pulses. */
    private int beatTint(int rgb){
        if(beatSeed<=0)return rgb;
        int step=(beatSeed/5)%3;
        if(step==0)return rgb;
        int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
        if(step==1)return (Math.min(255,r+26)<<16)|(Math.min(255,g+18)<<8)|Math.max(0,b-10);
        return (Math.max(0,r-16)<<16)|(Math.min(255,g+24)<<8)|Math.min(255,b+32);
    }

    // Connect consecutive cross sections using scrolling strips from vfx_aaa_atlas.png (never a 1px flat tint).
    private void section(int i,double a,double b,double c,double width,int rgb,double alpha,boolean lateral){
        if(i>0){
            float dx=lateral?(float)w:0,dy=lateral?0:(float)w;
            float ex=lateral?(float)width:0,ey=lateral?0:(float)width;
            float u0=uvScroll+(i-1)*0.18f,u1=uvScroll+i*0.18f;
            float va=BossVfxMesh.v0(stripRow),vb=BossVfxMesh.v1(stripRow);
            float fa=visibility*(float)clamp(alpha,0,1);
            int tint=beatTint(rgb);
            NaturalPowersRenderer.quad(out,pose.last().pose(),
                (float)x-dx,(float)y-dy,(float)z,(float)x+dx,(float)y+dy,(float)z,
                (float)a+ex,(float)b+ey,(float)c,(float)a-ex,(float)b-ey,(float)c,
                u0,va,u1,vb,(tint>>16&255)/255f,(tint>>8&255)/255f,(tint&255)/255f,fa);
            // Layer 2: thin bright core strip using Row 0 soft core gradient
            if(dualPass&&width>.065){
                float cdx=dx*.28f,cdy=dy*.28f,cex=ex*.28f,cey=ey*.28f;
                int cr=coreOf(tint);
                float off=lateral?0:.008f;
                NaturalPowersRenderer.quad(out,pose.last().pose(),
                    (float)x-cdx,(float)y-cdy+off,(float)z,(float)x+cdx,(float)y+cdy+off,(float)z,
                    (float)a+cex,(float)b+cey+off,(float)c,(float)a-cex,(float)b-cey+off,(float)c,
                    u0,BossVfxMesh.v0(0),u1,BossVfxMesh.v1(0),(cr>>16&255)/255f,(cr>>8&255)/255f,(cr&255)/255f,min(1f,fa*1.12f));
            }
        }
        x=a;y=b;z=c;w=width;
    }

    /** Draw a flat concentric shockwave ring strictly outside minR (Layer 5A + 6B safe-zone). */
    private void flatRing(double radius,double y,double thick,int rgb,double alpha,int segs){
        if(radius<=.08||alpha<=.02)return;
        for(int i=0;i<=segs;i++){
            double ang=2*PI*i/segs;
            section(i,sin(ang)*radius,y,cos(ang)*radius,thick,rgb,alpha,false);
        }
    }

    /** Draw a tilted counter-rotating armillary ring (Layer 1E) strictly preserving center clearance. */
    private void armillary(double radius,double cy,double tiltRad,double spin,int rgb,double alpha,double thick){
        if(lod>=2||radius<=.2||alpha<=.02)return;
        int segs=lod==0?24:14;
        double ct=cos(tiltRad),st=sin(tiltRad);
        for(int i=0;i<=segs;i++){
            double a=spin+2*PI*i/segs;
            double lx=sin(a)*radius,lz=cos(a)*radius;
            section(i,lx,cy+lz*st,lz*ct,thick,rgb,alpha,false);
        }
    }

    static boolean enabled(int row){
        return switch(row){
            case 2,8,16,20,22,38,53,57,62,66,67,69,73,75,82,93,95,102,103,106,109,116,126,134,143,145,150,155 -> true;
            default -> row>0 && row<accents.length && accents[row]!=null;
        };
    }

    static boolean near(Region r,Cast c,Vec3 eye){
        return eye.distanceToSqr(r.cx(),c.y(),r.cz())<=48*48;
    }

    static void draw(VertexConsumer out,PoseStack ps,Cast cast,Region r,float t,Vec3 eye,Vec3 boss){
        var m=cast.move();
        double dt=t-m.hit()-r.delay(),tail=m.end()-m.hit(),dist=eye.distanceToSqr(r.cx(),cast.y(),r.cz());
        if(t<m.lock()||dt>=tail||t>=m.finish()||!near(r,cast,eye))return;
        int lod=dist<=16*16?0:dist<=36*36?1:2;
        boolean low=lod>=2||SpellMotion.quality()==0||
            Minecraft.getInstance().options.particles().get()!=ParticleStatus.ALL;
        // Layer 6A: softly fade tall visuals crossing the camera-to-player sightline
        float sight=SolBlockModel.sightlineFade(new Vec3(r.cx(),cast.y()+1.5,r.cz()),Math.max(.9,cast.range()*.8));
        float fade=(SolMagicClient.reducedFlash?.44f:.88f)*sight;
        int rowIdx=BossVfxMesh.stripRow(cast.model());
        var fx=new BossVfx(out,ps,low,lod,cast.phase(),r.delay(),rowIdx,t*0.09f,fade);
        ps.pushPose();
        ps.translate(r.x(),cast.y()+.11,r.z());
        // Vertical bolts are centered on the target. Face the ribbon toward
        // the observer so an orbiting camera never sees just its thin edge.
        double yaw=m.row()==53?atan2(eye.x-r.x(),eye.z-r.z()):r.yaw();
        ps.mulPose(com.mojang.math.Axis.YP.rotation((float)yaw));
        double scale=cast.range(),reach=r.reach(),u=clamp(dt/Math.max(1.0,tail),0,1);
        double charge=clamp(1+dt/Math.max(1,m.hit()-m.lock()),0,1);
        switch(m.row()){
            case 8,22 -> {
                if(dt>=0)fx.wake(reach*m.travel(dt),scale,m.row()==8?0xffd386:0x90f5ff,1-u);
            }
            case 53 -> fx.fork(dt,scale,r.delay());
            case 2 -> fx.sweep(reach,r.arc(),charge,u,dt,0xfcb25e,1);
            case 38 -> fx.sweep(reach,r.arc(),charge,u,dt,0xff653b,-1);
            case 62 -> fx.sweep(reach,r.arc(),charge,u,dt,0xffa541,1);
            case 82 -> fx.sweep(reach,r.arc(),charge,u,dt,0xffce76,1);
            case 102 -> fx.sweep(reach,r.arc(),charge,u,dt,0x4cc8ff,-1);
            case 143 -> fx.sweep(reach,r.arc(),charge,u,dt,0xe78456,1);
            case 145 -> fx.sweep(reach,r.arc(),charge,u,dt,0xffec84,-1);
            case 75 -> fx.sweep(reach,r.arc(),charge,u,dt,0xeeb6ff,-1);
            case 16,57,66,67,69,73,95,106,126,150 -> fx.ring(m.row(),r.inner(),reach,charge,u);
            case 20 -> fx.spiral(reach,charge,u,0xe3a2ff);
            case 93 -> fx.spiral(reach,charge,u,0xacdcff);
            case 103 -> fx.spiral(reach,charge,u,0x379ddd);
            case 109 -> fx.spiral(reach,charge,u,0x40dafa);
            case 116,134 -> fx.bud(reach,charge,u);
            case 155 -> fx.beam(reach,scale,dt,u);
            default -> {
                double traveled=clamp((boss.x-r.x())*sin(yaw)+(boss.z-r.z())*cos(yaw),0,reach);
                var acc=m.row()>0&&m.row()<accents.length?accents[m.row()]:null;
                if(acc!=null)fx.motif(acc,r,dt,charge,u,scale,traveled);
            }
        }
        ps.popPose();
    }

    private void wake(double head,double s,int color,double fade){
        // Crossed short ribbons keep the leading point visible from above and from the side.
        for(int axis=0;axis<2;axis++){
            section(0,0,1.15*s,max(0,head-.68*s),.25*s,0xff5420,.94,axis==1);
            section(1,0,1.15*s,head,.035*s,0xfff490,1,axis==1);
        }
        for(int k=-1;k<=1;k+=2)for(int i=0;i<=5;i++){
            double f=i/5.;
            section(i,k*.19*s*f*f,s*(1.15+.12*sin(f*PI)),head-min(head,3*s)*f,
                (.08-.068*f)*s,color,(1-.8*f)*min(1,fade*5),false);
        }
    }

    private void fork(double dt,double s,int seed){
        if(dt< -6||dt>=6)return;
        // Layer 5C: directional sky guide shaft before bolt impact
        if(dt<0){
            double warn=1+dt/6;
            for(int i=0;i<=2;i++)
                section(i,0,s*i*5.5,0,s*.07*(.4+.6*warn),0xd8d2ff,.28*warn,true);
            return;
        }
        double light=pow(1-dt/6,1.8);
        for(int k=low?0:1;k>=0;k--)for(int i=0;i<=12;i++){
            double f=i/12.,j=sin(i*2.47+seed)*sin(PI*f);
            // Keep the wider violet backing behind the white core at every joint.
            section(i,s*j*.87,s*f*11,s*(j*.39-.04*k),s*(k==0?.115:.31)*(1-.5*f),
                k==0?0xf6fbff:0x816aff,light*(k==0?1:.35),true);
        }
        // Layer 1D: 2 tapered side branches + ground shock ring + god-ray shaft
        if(lod<=1){
            for(int br=0;br<2;br++){
                double by=s*(br==0?3.8:6.9),side=br==0?1:-1;
                for(int i=0;i<=4;i++){
                    double f=i/4.;
                    section(i,side*s*(.25+f*2.2),by-f*s*1.85,s*.18*sin(i*3.1+seed),
                        s*.09*(1-f*.8),br==0?0xc9beff:0x9c88ff,light*.72*(1-f*.5),true);
                }
            }
            flatRing(s*(.85+(1-light)*2.4),.12,s*.09,0xa592ff,light*.65,16);
            BossVfxMesh.godRayShaft(out,pose,0,0,0,s*1.05,s*13.0,0xd6ccff,(float)(light*.55));
        }
    }

    private void sweep(double r,double arc,double charge,double u,double dt,int color,int sign){
        int n=low?10:24;
        // Layer 3: snap acceleration (easeOutExpo feel) on blade release
        double snap=u<=0?charge*charge:clamp(charge+0.12*(1-pow(2,-8*u)),0,1.12);
        double fadeOut=(1-u)*(1-u);
        // Wave 2: 3D beveled diamond-section crescent slash synced to swing release (never hangs before swing)
        if(lod<=1&&dt>=-1.0){
            double bladeArc=arc*.92*clamp(snap,0.18,1.0);
            BossVfxMesh.beveledCrescent(out,pose,r*(.72+.22*charge),bladeArc,
                (.18+.22*charge)*(1-u*.4),.78+.18*u,sign*12.0,color,coreOf(color),
                (float)(charge*fadeOut*.88),stripRow,uvScroll,low?10:18);
        }
        for(int k=low?0:1;k>=0;k--)for(int i=0;i<=n;i++){
            double f=(double)i/n, theta=sign*toRadians(arc)*(snap*f-.5);
            double radius=r*(.64+.27*charge+.055*u-.038*k);
            section(i,sin(theta)*radius,.64+f*.86+.26*u,cos(theta)*radius,
                (.018+sin(f*PI)*(.12+.18*k))*charge,k==0?color:coreOf(color),
                charge*fadeOut*(k==0?.93:.36),false);
        }
    }

    private void ring(int row,double inner,double outer,double charge,double u){
        int color=switch(row){
            case 16 -> 0xca8fff;
            case 57 -> 0xafa1ff;
            case 69 -> 0x72f2ff; // Reversed orbit reads sharply distinct from V067
            case 95 -> 0xbefaff;
            case 106 -> 0x40cdff;
            case 126 -> 0xa5de58;
            case 67,73 -> 0xffce75;
            default -> 0xff832a;
        };
        boolean inward=switch(row){case 57,66,69,73,95,126 -> true;default -> false;};
        int n=low?24:48;
        double phase=charge*.74+.26*(1-pow(1-u,3));
        // Layer 6B: chords of a polygon must stay strictly outside the inner safe circle
        double minR=inner/cos(PI/n)+.08;
        double radius=minR+(outer-minR-.06)*(inward?1-phase:phase);
        int lobes=switch(row){case 16 -> 0;case 67,69 -> 3;case 106 -> 2;default -> 8;};
        for(int i=0;i<=n;i++){
            double angle=2*PI*i/n;
            double wave=.5+.5*cos(lobes*(angle+(inward?1:-1)*phase*2));
            double h=wave*(row==106?.75:row==150?.49:.19);
            section(i,radius*sin(angle),.21+h,radius*cos(angle),.06+h*.32,
                color,charge*(1-u)*(.44+.45*wave),false);
        }
        // Layer 1E: tilted counter-rotating armillary ring for Saturn/Neptune/Solar rings
        if(lod<=1&&(row==67||row==69||row==106||row==150)){
            double tilt=row==69?-.36:.28;
            armillary(radius,.45+.22*phase,tilt,(inward?-1:1)*phase*4.2,coreOf(color),charge*(1-u)*.55,.065);
        }
        // Layer 5A: secondary concentric shockwave ring after impact
        if(u>.02&&lod<=1&&!low){
            double sr=minR+(outer-minR)*min(1,u*1.15);
            flatRing(sr,.14,.08,coreOf(color),(1-u)*.48,low?16:28);
            if(inner<=0.05&&(row==16||row==106||row==150)){
                BossVfxMesh.shockDome(out,pose,0,.05,0,sr,min(3.8,sr*.38),color,coreOf(color),(float)((1-u)*.38),stripRow,uvScroll,3,16);
            }
        }
    }

    private void spiral(double r,double charge,double u,int color){
        int n=low?12:26;
        for(int arm=0;arm<(low?1:2);arm++)for(int i=0;i<=n;i++){
            double f=(double)i/n,theta=PI*(arm+2.4*f-1.3*charge-1.8*u);
            double radius=r*(.96-.82*f)*(.55+.45*charge)*(1-.7*u);
            section(i,sin(theta)*radius,.22+(.34+u)*f*f,cos(theta)*radius,
                .18*sin(PI*f),color,charge*(1-u)*.8,false);
        }
    }

    private void bud(double r,double charge,double u){
        int count=low?3:6;
        for(int j=0;j<count;j++)for(int i=0;i<=9;i++){
            double f=i/9.,theta=2*PI*j/count+.5*f,open=charge*(1-.3*u);
            double d=r*(.25+.48*sin(f*PI)-.17*f)*open;
            section(i,d*sin(theta),r*f*open,d*cos(theta),.23*sin(PI*f),
                i<6?0x54eda1:0xffed9a,charge*(1-u),false);
        }
    }

    private void beam(double length,double s,double dt,double u){
        if(dt< -6)return;
        // Layer 5C + 3: directional shaft + anticipation squeeze before firing
        if(dt<0){
            double warn=1+dt/6;
            for(int i=0;i<=2;i++)
                section(i,0,1.34*s,i*length*.5,s*.11*warn,0xffdf88,.34*warn,true);
            double squeeze=s*(1.4-.65*warn);
            armillary(squeeze,1.34*s,0,warn*3.2,0xfff4c1,.62*warn,s*.09);
            return;
        }
        double pulse=pow(1-u,2);
        // Wave 2: 3D tapered 6-sided volumetric core tube (never looks flat from any angle!)
        if(lod<=1){
            BossVfxMesh.hexTube(out,pose,length,1.34*s,s*.34*(.35+.65*pulse),s*.22*(.3+.7*pulse),
                0xff8426,0xfff4c1,(float)(pulse*.82),stripRow,uvScroll*1.8f,6);
        }
        // Second plane preserves the core when looking down the lane.
        for(int i=0;i<=2;i++)
            section(i,0,1.34*s,i*length*.5,s*.21*(.24+pulse),0xffbd54,pulse*.86,true);
        // Twin counter-rotating helical ribbons (Layer 1D)
        int strands=low?1:(phase>=2?3:2);
        for(int st=0;st<strands;st++)for(int i=0;i<=16;i++){
            double f=i/16.,dir=st%2==0?1:-1,angle=dir*(f*PI*3.2-5.4*u)+st*2*PI/strands;
            double radius=s*(.28+.58*sin(f*PI))*pulse;
            section(i,cos(angle)*radius,1.34*s+sin(angle)*radius,f*length,
                s*(st==0?.24:.105)*(.24+pulse),st==0?0xfff4c1:0xff8426,pulse,false);
        }
        // Layer 1D: 3 Mach pressure rings sliding along the beam axis
        if(lod<=1){
            int rings=phase>=3?3:2;
            for(int k=0;k<rings;k++){
                double mf=(u*2.4+k/(double)rings)%1.0;
                double zpos=mf*length;
                double mr=s*(.55+.55*sin(mf*PI))*(.35+.65*pulse);
                int segs=12;
                for(int i=0;i<=segs;i++){
                    double a=2*PI*i/segs;
                    section(i,cos(a)*mr,1.34*s+sin(a)*mr,zpos,s*.075*pulse,0xfff4c1,pulse*.72,false);
                }
            }
        }
    }

    // Each entry is authored against one V11 row. Negative turns reverse the motion.
    private enum Motif {
        CLASP, HALO, SEAM, RISE, SHOWER, ORBIT, DIAL, GERM, GATE,
        RUSH, RETURN, SPIKE, BRAID, CURRENT, ARCWIRE, FLIGHT, CHARIOT, SURF, AXE,
        FAN, JAWS, CREST, VEIL, PETALS, ECLIPSE, CORONA, TIDE
    }
    private record Accent(Motif motif,int rgb,int count,double height,double turns){}
    private static final Accent[] accents=new Accent[157];
    private static void accent(int row,Motif kind,int rgb,int count,double height,double turns){
        if(accents[row]!=null)throw new IllegalStateException("Duplicate VFX "+row);
        accents[row]=new Accent(kind,rgb,count,height,turns);
    }
    static {
        // Mercury: latches, converging brass guides and sweeping pinions.
        accent(1,Motif.CLASP,0xffb558,4,1.2,.12);
        accent(3,Motif.GATE,0xfab34e,3,2.8,0);
        accent(4,Motif.RISE,0xffd77a,3,1.8,-.45);
        accent(5,Motif.GATE,0xea8240,5,1.5,.3);
        accent(6,Motif.GATE,0xffcd70,4,3.2,-.5);
        accent(7,Motif.FAN,0xffe99a,5,1.5,.3);
        accent(9,Motif.RUSH,0xfee1a0,2,1.8,.4);
        accent(10,Motif.RETURN,0xffcd66,2,1.25,1);
        accent(11,Motif.ORBIT,0xc993ff,2,1.85,-.8);
        accent(12,Motif.FAN,0xf5bc62,6,2.3,-.5);
        accent(13,Motif.CREST,0xfff5b0,2,1.25,.28);
        accent(14,Motif.CLASP,0xffcf82,6,2.5,-.35);
        accent(15,Motif.ECLIPSE,0xefac55,3,2.7,-.46);
        // Venus: aromatic plumes, glass fractures and reflected echoes.
        accent(17,Motif.RISE,0xe493ff,2,3.5,.52);
        accent(18,Motif.CREST,0xffb5db,3,1.1,-.22);
        accent(19,Motif.HALO,0xff98d7,2,.84,.12);
        accent(21,Motif.DIAL,0xcd94f0,8,1.8,-.31);
        accent(23,Motif.VEIL,0xf49edb,2,2.05,.86);
        accent(24,Motif.ORBIT,0xddbbff,2,2.35,.4);
        accent(25,Motif.RETURN,0xffcded,2,1.4,-.5);
        accent(26,Motif.CLASP,0xc8a6ff,3,3.2,.45);
        accent(27,Motif.BRAID,0xf397e2,3,1.25,1.5);
        accent(28,Motif.VEIL,0xe9c8ff,2,2.6,-.42);
        accent(29,Motif.SPIKE,0xb3ebff,2,1.1,.52);
        accent(30,Motif.ORBIT,0xcfa3ff,2,1.9,-.32);
        // Mars: horns, stamped metal, banners and advancing fronts.
        accent(31,Motif.RUSH,0xff8745,2,.82,.16);
        accent(32,Motif.SEAM,0xf99b50,7,.48,.22);
        accent(33,Motif.CREST,0xff7b50,3,1.9,.23);
        accent(34,Motif.JAWS,0xffdc99,2,2.15,.25);
        accent(35,Motif.RUSH,0xffc271,2,1.5,-.45);
        accent(36,Motif.RUSH,0xf67a37,4,.54,.75);
        accent(37,Motif.SPIKE,0xffca93,3,1.35,.1);
        accent(39,Motif.HALO,0xff703a,2,.73,.26);
        accent(40,Motif.CLASP,0xffb77a,5,2.3,.24);
        accent(41,Motif.RUSH,0xff6036,3,1.1,.55);
        accent(42,Motif.RISE,0xfe713c,2,4.1,.14);
        accent(43,Motif.SHOWER,0xfba75f,3,5.4,.34);
        accent(44,Motif.JAWS,0xea6340,3,1.42,-.12);
        accent(45,Motif.CHARIOT,0xff8535,2,.64,.32);
        // Jupiter: stepped conduction, heavy recoil and a hollow storm eye.
        accent(46,Motif.SEAM,0xffd385,8,.88,-.18);
        accent(47,Motif.CREST,0xffac5a,2,1.38,.45);
        accent(48,Motif.ARCWIRE,0xdcc4ff,1,1.45,.6);
        accent(49,Motif.SHOWER,0xfcc077,4,3.7,-.29);
        accent(50,Motif.RISE,0xffdc82,2,2.6,-.26);
        accent(51,Motif.SEAM,0xbb9bff,9,1.2,.73);
        accent(52,Motif.SEAM,0xc9d5ff,6,1.7,-.66);
        accent(54,Motif.RISE,0xb5d5ff,3,4.6,1.25);
        accent(55,Motif.TIDE,0xa496ff,3,2.3,.83);
        accent(56,Motif.ARCWIRE,0xd7e9ff,2,1.15,.9);
        accent(58,Motif.ARCWIRE,0x9eaaff,2,2.1,-.45);
        accent(59,Motif.ARCWIRE,0xc3a5ff,1,3.8,1.2);
        accent(60,Motif.SHOWER,0xe6deff,2,7.1,.08);
        // Saturn: cinder rails, rock plates, timepiece and harvest.
        accent(61,Motif.RUSH,0xffad40,2,1.31,.25);
        accent(63,Motif.TIDE,0xff8234,6,.62,-.34);
        accent(64,Motif.CURRENT,0xee8441,2,.6,.6);
        accent(65,Motif.RISE,0xffbd43,4,1.51,.33);
        accent(68,Motif.SEAM,0xf9cc75,5,.52,-.14);
        accent(70,Motif.AXE,0xfad269,1,1.72,.48);
        accent(71,Motif.ORBIT,0xfbd477,2,1.26,1.16);
        accent(72,Motif.FAN,0xffe58f,9,2.6,.35);
        accent(74,Motif.SPIKE,0xffd685,2,1.74,-.6);
        accent(76,Motif.AXE,0xf4b3ff,1,3.85,.35);
        accent(77,Motif.BRAID,0xe9b7ff,2,.87,3.5);
        accent(78,Motif.DIAL,0xd2baff,6,.52,-.75);
        accent(79,Motif.DIAL,0xffde98,12,.86,.65);
        accent(80,Motif.TIDE,0xe9afff,4,1.58,-.72);
        accent(81,Motif.DIAL,0xffcf87,12,1.62,-.24);
        accent(83,Motif.VEIL,0xd999ff,3,4.65,.35);
        // Uranus: antler paths, ice shelves and a fractured firmament.
        accent(84,Motif.SPIKE,0x92fffe,2,1.52,-.5);
        accent(85,Motif.RUSH,0x94f3ff,3,.77,.78);
        accent(86,Motif.CURRENT,0x71ffdc,1,1.8,.78);
        accent(87,Motif.RUSH,0xb0dfff,2,2.53,-.34);
        accent(88,Motif.SEAM,0x9efaff,4,.63,.17);
        accent(89,Motif.FAN,0x9fdcff,5,2.85,-.42);
        accent(90,Motif.FLIGHT,0x96dfff,2,1.15,-.24);
        accent(91,Motif.CURRENT,0xd4f7ff,1,1.05,.07);
        accent(92,Motif.HALO,0x98e9ff,3,1.55,.4);
        accent(94,Motif.SHOWER,0x97bcff,3,6.8,-.5);
        accent(96,Motif.ORBIT,0xcbb7ff,2,1.6,.72);
        accent(97,Motif.ORBIT,0xbeffff,3,3.7,-.25);
        accent(98,Motif.VEIL,0xa1dbff,2,5.65,-.32);
        // Neptune: paired pincers, abyssal jets and curling wave fronts.
        accent(99,Motif.CLASP,0x65cdf9,3,1.67,-.17);
        accent(100,Motif.GATE,0x77bbff,3,1.67,.75);
        accent(101,Motif.TIDE,0x6ceeff,3,1.47,.4);
        accent(104,Motif.JAWS,0x69dafa,2,1.77,.05);
        accent(105,Motif.SPIKE,0x8ff6ff,3,1.1,.52);
        accent(107,Motif.SURF,0x99ffff,2,2.7,.68);
        accent(108,Motif.HALO,0x5ec7ef,2,.52,-.35);
        accent(110,Motif.RISE,0x9affff,3,4.8,.67);
        accent(111,Motif.CURRENT,0x4adaff,2,.98,-.83);
        accent(112,Motif.SURF,0x7aeafa,3,1.98,-.61);
        accent(113,Motif.CREST,0x8efcff,3,3.05,-.62);
        // Earth: broken strata, seeds, contracting tendrils and radial blooms.
        accent(114,Motif.SEAM,0xb3ee78,4,.75,.21);
        accent(115,Motif.SEAM,0xfccc79,10,1.26,-.47);
        accent(117,Motif.CLASP,0x98ec8c,4,2.36,.08);
        accent(118,Motif.GERM,0x8bdd77,3,1.58,-.52);
        accent(119,Motif.SEAM,0xd9ad5f,8,1.8,.14);
        accent(120,Motif.GERM,0xe2ff77,5,2.84,.52);
        accent(121,Motif.JAWS,0xe0d176,2,1.13,.22);
        accent(122,Motif.JAWS,0xf4b672,3,1.25,-.35);
        accent(123,Motif.RISE,0xd3f579,2,2.4,.91);
        accent(124,Motif.GERM,0xc4f866,3,2.35,-.23);
        accent(125,Motif.TIDE,0xbfe667,5,1.66,-.44);
        accent(127,Motif.JAWS,0xd7ff7d,2,1.55,.37);
        accent(128,Motif.BRAID,0x94eb6a,2,.66,1.32);
        accent(129,Motif.FAN,0x9ccc59,5,2.21,.24);
        accent(130,Motif.SPIKE,0xb5e256,2,.93,.85);
        accent(131,Motif.GERM,0xb2e86a,4,1.73,.58);
        accent(132,Motif.GERM,0xb4e98e,6,3.21,-.24);
        accent(133,Motif.TIDE,0xb2f48f,6,1.96,.53);
        accent(135,Motif.GERM,0xfdd67c,5,3.55,.87);
        accent(136,Motif.PETALS,0xf4dd91,2,2.72,.34);
        // Aethon and Sol: feathers, rebirth, brands, eclipse and solar crown.
        accent(137,Motif.SHOWER,0xff8d34,5,5.2,.61);
        accent(138,Motif.FLIGHT,0xffb042,1,1.15,.27);
        accent(139,Motif.RUSH,0xff802d,2,2.06,-.81);
        accent(140,Motif.FAN,0xffab4e,3,2.83,.45);
        accent(141,Motif.BRAID,0xff9344,2,1.23,1.14);
        accent(142,Motif.TIDE,0xffbf49,5,3.1,.58);
        accent(144,Motif.CURRENT,0xffbe62,1,1.9,-.52);
        accent(146,Motif.AXE,0xffd161,1,4.45,.62);
        accent(147,Motif.RUSH,0xffe896,2,1.53,.18);
        accent(148,Motif.ORBIT,0xffbe34,2,1.92,.91);
        accent(149,Motif.DIAL,0xff9a32,10,1.54,.41);
        accent(151,Motif.AXE,0xffac40,1,2.31,-.33);
        accent(152,Motif.DIAL,0xffc566,8,.93,.52);
        accent(153,Motif.ECLIPSE,0xf67b47,2,2.08,.32);
        accent(154,Motif.SHOWER,0xffc566,3,7.72,.18);
        accent(156,Motif.CORONA,0xffdc6b,2,5.68,.41);
    }

    private void motif(Accent a,Region r,double dt,double charge,double u,double s,double travel){
        double radius=r.reach(),h=a.height*s,turn=a.turns;
        double power=charge*charge*(3-2*charge),out=1-pow(1-u,3);
        double fade=(dt<0?.46*power:1-.84*u)*min(1,(1-u)*4);
        if(fade<=.002)return;
        int count=low&&a.count>2?(a.count+1)/2:a.count;
        int n=low?5:10;
        double width=r.width()*.42;
        double arc=toRadians(r.arc());
        // Keep strips within the parent sector, including the chord between samples.
        double inner=r.inner()>0?r.inner()/cos(PI/12)+.03:.04;
        double span=radius-inner;
        for(int k=0;k<count;k++){
            double slot=(k+.5)/count,side=2*slot-1,angle=slot*2*PI,sign=k%2==0?1:-1;
            double drift=2*PI*turn*(power*.42+out*.58);
            int color=a.rgb;
            double alpha=fade;
            switch(a.motif){
                case GATE -> {
                    // Twin jaws descending in sequence along one lane.
                    double distance=radius*slot;
                    double open=1-clamp(power*1.28-slot*.28,0,1);
                    for(int j=-1;j<=1;j+=2)for(int i=0;i<=4;i++){
                        double f=i*.25;
                        section(i,j*width*(1-f*(1-open)*.91),.14+h*(1-f*f)*(.38+.62*open),
                            distance+radius*.05*turn*f,.085*s,color,alpha*(.43+.4*f),false);
                    }
                }
                case RUSH,RETURN,FLIGHT,CHARIOT -> {
                    boolean rush=a.motif==Motif.RUSH,back=a.motif==Motif.RETURN;
                    if(!back&&dt<0)continue;
                    if(rush){
                        if(dt>=8)continue;
                        alpha*=min(1,(8-dt)*.5);
                    }
                    double head=rush?travel:back?radius*(dt<0?charge:1-u):radius*u;
                    double end=clamp(head+(back&&dt>=0?1:-1)*min(radius*.38,5*s),0,radius);
                    if(abs(head-end)<.025)continue;
                    for(int i=0;i<=n;i++){
                        double f=(double)i/n,bend=sin(PI*f);
                        double level=rush?h*(.28+.72*bend):h*(1+.13*turn*bend);
                        // Chariot tracks follow the wheels, outside the opaque axle.
                        boolean wheels=a.motif==Motif.CHARIOT;
                        if(wheels)level=.22*s;
                        section(i,wheels?sign*width*.91:width*side*(.45+f*.5),level,head+(end-head)*f,
                            s*(.018+.12*(1-f)),color,alpha*(1-f*.73),false);
                    }
                }
                case SPIKE,BRAID,CURRENT,ARCWIRE,AXE -> {
                    double tip=radius*(.22+.77*power);
                    for(int i=0;i<=n;i++){
                        double f=(double)i/n,bulge=sin(PI*f),phase=2*PI*f*turn+angle-drift;
                        double lateral=side*width,level=h,thick=.09;
                        switch(a.motif){
                            case SPIKE -> {
                                lateral*=1-f*.8;
                                level=h*(.32+bulge*(.7+turn*side*.4));
                                thick=.055+.115*(1-f);
                            }
                            case BRAID -> {
                                lateral=width*cos(phase)*bulge;
                                level=h*(.8+.44*sin(phase)*bulge);
                            }
                            case CURRENT -> {
                                lateral=width*(side+.29*cos(phase));
                                level=h*(.65+.43*sin(phase));
                                thick=.06+.11*bulge;
                            }
                            case ARCWIRE -> {
                                double jitter=sin(i*9.43+slot*17+turn*51+r.yaw()*3);
                                lateral=width*(side+.38*jitter*bulge);
                                level=h*(.73+.38*jitter);
                                thick=.067+.044*bulge;
                            }
                            case AXE -> {
                                level=.18+h*bulge*(1-power*.89)*(1-u);
                                thick=.13+.27*bulge;
                            }
                            default -> throw new AssertionError();
                        }
                        section(i,lateral,level,tip*f,s*thick*bulge,color,alpha,false);
                    }
                }
                case SURF -> {
                    double front=radius*(turn<0?1-u:u);
                    if(dt<0)continue;
                    for(int i=0;i<=n;i++){
                        double f=(double)i/n,crest=sin(PI*f);
                        double z=clamp(front-sign*slot*s+crest*turn*s,0,radius);
                        section(i,width*(2*f-1),h*(.26+slot*crest*(1.09+.19*cos(drift+f*10))),
                            z,.18*s*crest,color,alpha,false);
                    }
                }
                case JAWS,FAN,PETALS,CORONA -> {
                    for(int i=0;i<=n;i++){
                        double f=(double)i/n,b=sin(PI*f);
                        double theta=arc*.45*side,level=h*b,rad=inner+span*(.08+.87*f)*(.35+.65*power);
                        switch(a.motif){
                            case JAWS -> {
                                theta=arc*.45*side*(1-.94*f*power);
                                level=h*(.22+b*(1-.7*out));
                            }
                            case FAN -> {
                                theta+=arc*.08*turn*b;
                                level=h*(.17+b*(1-.48*abs(side))+.25*f*out);
                            }
                            case PETALS -> {
                                theta=sign*arc*.39*b*(.66+.34*power);
                                level=h*(.08+b*(.52+.48*out)+.4*f);
                            }
                            case CORONA -> {
                                theta=sign*arc*(.07+.19*b);
                                // Stagger the two rays so the crest reads as a crown, not a flower.
                                level=h*(.08+(.86+.14*sign)*(1-f)*(1-out)+out*b*(.65+.3*sign));
                            }
                            default -> throw new AssertionError();
                        }
                        section(i,rad*sin(theta),level,rad*cos(theta),s*.15*b,color,alpha,false);
                    }
                }
                case VEIL,CREST -> {
                    int segments=max(n,(int)ceil(arc*5));
                    double rad=inner+span*(.15+.79*(slot*.55+.45*power));
                    for(int i=0;i<=segments;i++){
                        double f=(double)i/segments,theta=(f-.5)*arc*.98,b=sin(PI*f);
                        boolean curtain=a.motif==Motif.VEIL;
                        double wave=cos(theta*4+drift+slot*3);
                        double height=curtain?h*(.32+.55*(1-out)+wave*.12):h*(.2+.48*b+.14*wave);
                        section(i,rad*sin(theta),height,rad*cos(theta),b*(curtain?h*.155:.14*s),
                            color,alpha*(curtain?.46:.89),false);
                    }
                }
                case TIDE,ECLIPSE -> {
                    boolean eclipse=a.motif==Motif.ECLIPSE;
                    double sector=arc/count;
                    int steps=max(n,(int)ceil(sector*5));
                    for(int i=0;i<=steps;i++){
                        double f=(double)i/steps,b=sin(PI*f);
                        double theta=(slot-.5)*arc+sector*.46*(2*f-1);
                        if(r.arc()>=360)theta+=drift;
                        double rad=inner+span*(eclipse?.3+.11*b:.5+.36*sin(drift+f*PI));
                        double y=eclipse?9*s+h*(b-.5):.21+h*b*(.45+.55*power);
                        section(i,rad*sin(theta),y,rad*cos(theta),.16*s*b,color,alpha,false);
                    }
                }
                case HALO -> {
                    int steps=low?14:24;
                    double radial=.65*power+.35*out;
                    if(turn<0)radial=1-radial;
                    double rad=radius*(.17+.76*radial)*(1-slot*.52);
                    for(int i=0;i<=steps;i++){
                        double theta=2*PI*i/steps;
                        section(i,rad*sin(theta),.13+h*slot*(1-out),rad*cos(theta),
                            s*(.056+.08*slot),color,alpha*(1-slot*.5),false);
                    }
                }
                case SEAM -> {
                    // Branches rise briefly at contact, then settle below the original prop.
                    double extent=radius*(.72+.21*cos(3*angle))*(dt<0?.22*power:.7+.3*out);
                    for(int i=0;i<=5;i++){
                        double f=i*.2,theta=angle+turn*.23*sin(i*5+angle);
                        double rad=extent*(.18+.82*f);
                        section(i,rad*sin(theta),.07+h*sin(f*PI)*(dt<0?.08:1-out),
                            rad*cos(theta),s*(.13-.12*f),color,alpha,false);
                    }
                }
                case CLASP,GERM,RISE,SHOWER -> {
                    for(int i=0;i<=n;i++){
                        double f=(double)i/n,b=sin(f*PI),theta=angle,rad,level;
                        switch(a.motif){
                            case CLASP -> {
                                rad=radius*(.83-.62*power*f);
                                level=h*(.13+.54*b+.28*f);
                                theta+=turn*f;
                            }
                            case GERM -> {
                                rad=radius*(.12+.46*b+.18*f)*(.58+.42*power);
                                level=h*f*(.3+.7*power)*(1-.55*out);
                                theta+=turn*f*2;
                            }
                            case RISE -> {
                                theta+=drift+turn*f*2*PI;
                                rad=radius*(.1+.18*f+.06*b);
                                level=h*f*(.33+.67*power);
                            }
                            case SHOWER -> {
                                rad=radius*(.26+.34*f);
                                theta+=turn*f;
                                level=h*((1-power)+f*(.14+.46*(1-out)));
                            }
                            default -> throw new AssertionError();
                        }
                        // Near-vertical streaks need a transverse cross section.
                        boolean falling=a.motif==Motif.SHOWER;
                        section(i,rad*sin(theta),level+.12,rad*cos(theta),s*b*(falling?.105:.14),color,alpha,falling);
                    }
                }
            case ORBIT -> {
                    int steps=low?10:18;
                    for(int i=0;i<=steps;i++){
                        double f=(double)i/steps,theta=angle+drift+f*PI*1.42;
                        double rad=radius*(.51+.17*power);
                        section(i,rad*sin(theta),h*(.86+sign*.61*sin(theta+drift)),
                            rad*cos(theta),s*.105*sin(PI*f),color,alpha,false);
                    }
                    // Layer 1E: counter-rotating gyroscopic ring on orbital moves
                    if(k==0&&lod<=1)armillary(radius*.62,h*.86,.32*sign,-drift*1.4,coreOf(color),alpha*.58,s*.055);
                }
                case DIAL -> {
                    double theta=angle+turn*PI*(1-pow(1-power,3));
                    for(int i=0;i<=3;i++){
                        double rad=radius*(.67+.085*i);
                        section(i,rad*sin(theta),.14+h*(.2+.66*(1-out))*i/3,
                            rad*cos(theta),s*(i==3?.02:.115),color,alpha,false);
                    }
                }
            }
        }
        // Layer 5A + 3: dual concentric shockwave ring after impact on heavy motif families
        if(dt>=0&&lod<=1&&!low&&(a.motif==Motif.HALO||a.motif==Motif.CORONA||a.motif==Motif.GERM||a.motif==Motif.CLASP||a.motif==Motif.TIDE)){
            double e=1-pow(1-u,3);
            double waveR=inner+span*(.12+.84*e);
            flatRing(waveR,.14,.065*s,coreOf(a.rgb),(1-u)*.48,low?16:28);
            if(phase>=2&&u>.12)flatRing(inner+span*(.08+.62*e),.22,.05*s,a.rgb,(1-u)*.38,18);
        }
    }
}
