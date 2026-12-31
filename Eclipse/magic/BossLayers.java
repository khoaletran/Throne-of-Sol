package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** A single flush warning plane + 20-boss themed Kepler spiral charge (Layers 2, 3, 6C). */
final class BossLayers {
    private static final float U=6.5f/256,V=22.5f/64;

    static int sheathRgb(String model,boolean support){
        if(support)return 0x44FFBF;
        return switch(model){
            case "mercurios","mercury_door_keeper" -> 0xFFC45B;
            case "vespera","venus_breath_counter" -> 0xE394FF;
            case "ares_varkhan","mars_war_boar" -> 0xFF5420;
            case "jovian","jupiter_cyclops" -> 0x9E8CFF;
            case "kronar","anulus" -> 0xFFCE72;
            case "saturn_ember_guard" -> 0xFF8A24;
            case "ourion","uranus_dawnless_stag" -> 0x82E8FF;
            case "nereion","neptune_black_tide_guard" -> 0x35CFFF;
            case "gaia","typhon","earth_root_guard" -> 0x9FFF55;
            case "sol_aureon","aethon" -> 0xFF9C22;
            default -> 0xFFCE72;
        };
    }

    static int coreRgb(String model,boolean support){
        if(support)return 0xD8FFF2;
        return switch(model){
            case "mercurios","mercury_door_keeper" -> 0xFFF3C4;
            case "vespera","venus_breath_counter" -> 0xF5E6FF;
            case "ares_varkhan","mars_war_boar" -> 0xFFD6B8;
            case "jovian","jupiter_cyclops" -> 0xF2FBFF;
            case "kronar","anulus" -> 0xFFF1BD;
            case "saturn_ember_guard" -> 0xFFF0B8;
            case "ourion","uranus_dawnless_stag" -> 0xF0FFFF;
            case "nereion","neptune_black_tide_guard" -> 0xD6F8FF;
            case "gaia","typhon","earth_root_guard" -> 0xF4FFAD;
            case "sol_aureon","aethon" -> 0xFFF9D6;
            default -> 0xFFF4D6;
        };
    }

    private static void rect(VertexConsumer vc,PoseStack ps,float y,float l,float r,float n,float s,int rgb,float alpha){
        NaturalPowersRenderer.quad(vc,ps.last().pose(),l,y,n,l,y,s,r,y,s,r,y,n,
            U,V,U,V,(rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,alpha);
    }

    // Sample the opaque texel of progress.png. The old tiled decal had a transparent center.
    static void floor(VertexConsumer vc,PoseStack ps,float x,float y,float z,float half,int mask,
                      boolean support,boolean locked,float progress,float sweep,boolean mark){
        float l=x-half,r=x+half,n=z-half,s=z+half;
        int rim=support?(locked?0xABFFE3:0x44FFBF):0xFF1515;
        // Partition the tile, including corners. Leave a readable center even on narrow tips.
        for(int pass=0;pass<2&&mask!=0;pass++){
            int rgb=pass==0?0x27171D:rim;
            float w=pass==0?.045f:(locked?.195f:.155f);
            float wx=(mask&3)==3?Math.min(w,half*.52f):w;
            float wz=(mask&12)==12?Math.min(w,half*.52f):w;
            if((mask&1)!=0){rect(vc,ps,y,l,l+wx,n,s,rgb,1);l+=wx;}
            if((mask&2)!=0){rect(vc,ps,y,r-wx,r,n,s,rgb,1);r-=wx;}
            if((mask&4)!=0){rect(vc,ps,y,l,r,n,n+wz,rgb,1);n+=wz;}
            if((mask&8)!=0){rect(vc,ps,y,l,r,s-wz,s,rgb,1);s-=wz;}
        }
        float d=progress-sweep;
        boolean front=progress>0&&progress<1&&d>=0&&d<.06f;
        boolean highlight=front||mark&&progress<1;
        int color=support?(front?0x97FFEF:0x14C391):
            highlight?0xFFF58A:d<0||progress==0?0xFF9900:0xFF201B;
        float alpha=support?.60f:highlight?1f:d<0||progress==0?.60f:.85f;
        if(SolMagicClient.reducedFlash)alpha*=.75f;
        rect(vc,ps,y,l,r,n,s,color,alpha);
    }

    static void charge(VertexConsumer vc,PoseStack ps,net.minecraft.world.phys.Vec3 socket,
                       String model,boolean support,boolean locked,float p,int phase){
        boolean calm=SpellMotion.reduced();
        int q=SpellMotion.quality();
        int count=calm?4:5+3*q+Math.clamp(phase,1,3);
        int rgb=sheathRgb(model,support);
        int core=coreRgb(model,support);
        float sight=SolBlockModel.sightlineFade(socket,0.85);
        // Kepler acceleration + anticipation squeeze in the final 20% before impact
        double spin=calm?0:(p*2.2+p*p*2.4);
        float squeeze=p>.8f?(float)(1.0-.42*((p-.8f)/.2f)):1f;
        boolean drawCore=!calm&&q>=1&&FxOptions.Layer.GLOW.value!=0;
        float alphaBase=(calm?.52f:.46f+.48f*p)*sight;
        ps.pushPose();
        ps.translate(socket.x,socket.y,socket.z);
        for(int i=0;i<count;i++){
            double a=2*Math.PI*i/count+spin;
            float x=(float)Math.cos(a),z=(float)Math.sin(a);
            float r=(.20f+(1-p)*.86f)*squeeze,h=(i%2==0?1:-1)*r*.52f,w=locked?.08f:.048f;
            float b=r+(calm?.18f:.40f);
            NaturalPowersRenderer.quad(vc,ps.last().pose(),
                x*r,h,z*r,x*(r+.12f)-z*w,h+w,z*(r+.12f)+x*w,
                x*b,h*1.55f,z*b,x*(r+.12f)+z*w,h-w,z*(r+.12f)-x*w,
                U,V,U,V,(rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,alphaBase);
            if(drawCore){
                float cw=w*.36f;
                float cb=r+(b-r)*.78f;
                NaturalPowersRenderer.quad(vc,ps.last().pose(),
                    x*r,h,z*r,x*(r+.09f)-z*cw,h+cw,z*(r+.09f)+x*cw,
                    x*cb,h*1.45f,z*cb,x*(r+.09f)+z*cw,h-cw,z*(r+.09f)-x*cw,
                    U,V,U,V,(core>>16&255)/255f,(core>>8&255)/255f,(core&255)/255f,Math.min(1f,alphaBase*1.12f));
            }
        }
        ps.popPose();
    }
}
