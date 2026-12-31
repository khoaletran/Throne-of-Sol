package sol.magic;

import java.util.Random;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import static java.lang.Math.*;
import static sol.magic.CineTimeline.smooth;

/** Each 512x288 sheet contains six independently cut 144px sprites. */
final class CineBorder {
    private record Shard(int u,int v,float x,float y,float vx,float vy,float angle,float spin,float size,float gravity){}
    private final Shard[] pieces;
    private final SpellMotion.Action a;
    private final ResourceLocation base,cracks,atlas,flow;
    private final int style;
    private static ResourceLocation texture(String key,String name){
        return ResourceLocation.fromNamespaceAndPath("solrpg","textures/cine40/"+key+"/"+name+".png");
    }
    CineBorder(long seed,SpellMotion.Action action){
        a=action;
        style=a.race*10+a.tier;
        String path=style==0?a.key:a.key+"/c"+a.tier;
        base=texture(path,"base");
        flow=style==0?texture(path,"flow"):null;
        cracks=texture(path,"break");
        atlas=texture(path,"shards");
        var r=new Random(seed+style*4099L);
        pieces=new Shard[a.film.shards()];
        for(int i=0;i<pieces.length;i++){
            int group=i%8;
            boolean corner=group<4;
            float x,y;
            if(corner){
                x=.018f+r.nextFloat()*.06f;y=.018f+r.nextFloat()*.067f;
                if((group&1)!=0)x=1-x;
                if((group&2)!=0)y=1-y;
            }else{
                float along=.12f+.76f*r.nextFloat(),inset=.011f+.023f*r.nextFloat();
                x=group==4?inset:group==5?1-inset:along;
                y=group==6?inset:group==7?1-inset:along;
            }
            float vx=(.5f-x)*(.14f+.26f*r.nextFloat())+(r.nextFloat()-.5f)*.088f;
            float vy=(.5f-y)*(.24f+.32f*r.nextFloat())+(r.nextFloat()-.5f)*.14f;
            float gravity=switch(a.race){
                case 3,7,8,9->-.19f;
                case 5->.48f;
                case 2->.03f;
                default->.18f;
            };
            int sprite=(i+floorMod((int)seed,6))%6;
            pieces[i]=new Shard(14+170*(sprite%3),144*(sprite/3),x,y,vx,vy,
                r.nextFloat()*360,r.nextFloat()*380-190,(.048f+r.nextFloat()*.079f)*(corner?1.22f:1),
                gravity*(.6f+r.nextFloat()*.8f));
        }
    }
    private static void layer(GuiGraphics g,ResourceLocation png,int w,int h,int rgb,float alpha){
        if(alpha<=.002f)return;
        g.setColor(((rgb>>16)&255)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f,alpha);
        g.blit(png,0,0,w,h,0f,0f,512,288,512,288);
    }
    void draw(GuiGraphics g,float t){
        float dt=t-a.peak;
        if(dt>=30)return;
        int w=g.guiWidth(),h=g.guiHeight();
        float opacity=SolMagicClient.reducedFlash?.35f:1;
        var ps=g.pose();
        g.flush();
        // The cinematic runs before vanilla HUD layers set up transparent blending.
        boolean wasBlending=org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_BLEND);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ps.pushPose();
        try{
            if(dt<0){
                float zoom=a.film.borderScale(t);
                ps.translate(w*.5f,h*.5f,0);
                ps.scale(zoom,zoom,1);
                ps.translate(-w*.5f,-h*.5f,0);
                float build=(float)smooth(style==0?(t-8)/24:t/a.peak);
                layer(g,base,w,h,0xffffff,opacity*build);
                if(flow!=null){
                    double beat=t*(.14+(a.key.hashCode()&7)*.018);
                    float charge=(float)smooth((t-16)/10);
                    float pulse=(float)(.77+.23*sin(beat));
                    float scale=1+.058f*(1-pulse);
                    ps.pushPose();
                    ps.translate(w*.5f,h*.5f,0);
                    ps.scale(scale,scale,1);
                    ps.translate(-w*.5f,-h*.5f,0);
                    layer(g,flow,w,h,0xffffff,opacity*charge*pulse);
                    ps.popPose();
                }
                float fracture=a.film.crack(t);
                layer(g,cracks,w,h,0xffffff,fracture*opacity);
            }else{
                // A three-tick glint on the shards only. No full-screen flash.
                float u=dt/30f,flash=a.film.flash(t);
                float fade=opacity*(float)(1-smooth((u-.42)/.58));
                g.setColor(1,1,1,fade);
                for(var b:pieces){
                    float flight=u*(1.45f-.45f*u);
                    float x=(b.x+b.vx*flight)*w;
                    float y=(b.y+b.vy*flight+b.gravity*u*u)*h;
                    float size=min(h,w*.75f)*b.size*(1-.42f*u);
                    float phase=b.angle*.0174533f;
                    float wave=(float)sin(phase+u*6.28);
                    float rise=u*u*h,drift=u*wave*w;
                    float dir=b.x<.5f?1:-1;
                    float up=b.y<.5f?1:-1;
                    float turn=b.spin*u;
                    switch(style){
                        case 0 -> {
                            switch(a.key){
                                case "hoa" -> {x+=drift*.11f;y-=h*.56f*u;turn+=260*u;}
                                case "loi" -> {x+=dir*w*.38f*flight;y+=wave*.09f*h*u;turn=42*wave;}
                                case "thuy" -> {y+=h*(.66f*u*u-.48f*u);x+=dir*w*.1f*flight;}
                                case "bong_toi" -> {x=w*(b.x+(.5f-b.x)*flight)+drift*.04f;y=h*(b.y+(.5f-b.y)*flight);size*=1-u;}
                                case "anh_sang" -> {x+=dir*w*.07f*u;y+=up*h*.18f*u;turn*=.23f;}
                                case "bang" -> {y+=rise*.23f;turn*=1.24f;}
                                case "gio" -> {x+=w*(.44f*u+.08f*wave*u);y+=h*.17f*u*wave;turn+=320*u;}
                                case "moc" -> {x+=drift*.08f;y-=h*.27f*u;turn=wave*84*u;}
                                case "thach" -> {x=w*(b.x+b.vx*.14f*u);y+=rise*.65f;size*=1.19f;}
                                case "cat_khong_gian" -> {x+=dir*w*.33f*u;y-=dir*h*.26f*u;turn=0;size*=1.46f;}
                                case "trong_luc" -> {float k=u<.55f?u/.55f:1-(u-.55f)*2.8f;x=w*(b.x+(.5f-b.x)*k);y=h*(b.y+(.5f-b.y)*k);turn+=500*u;}
                                case "khe_gio" -> {x+=dir*w*.37f*flight;y+=up*h*.13f*flight;turn=12*u;}
                                case "dich_chuyen" -> {if(u>.42f)x=w-x;size*=Math.min(1,Math.abs(u-.42f)*10);}
                                case "phan_than" -> {x+=dir*w*.21f*u;turn=5*wave;}
                                case "to_tuyen" -> {x=w*(b.x+b.vx*4*u*(1-u));y=h*(b.y+b.vy*4*u*(1-u));size*=1-u;turn*=.12f;}
                                case "ho_linh" -> {x+=drift*.1f;y-=h*.41f*u;turn+=130*u;}
                                case "fenrir" -> {x+=drift*.066f;y+=h*up*(.09f*flight-.37f*u*u);turn*=.62f;}
                                case "roc" -> {x+=dir*w*.23f*u;y-=h*.53f*u;turn=wave*110*u;}
                                case "nemea" -> {x+=dir*w*.15f*flight;y+=up*h*.24f*flight;size*=1.38f;}
                                case "cu_the" -> {x-=dir*w*.12f*u;y+=rise*.78f;turn*=.39f;size*=1.55f;}
                                case "hat_nhan" -> {float k=Math.max(0,u-(b.u-14)/170f*.14f);x+=dir*w*.31f*k;y+=up*h*.29f*k;turn+=k*360;}
                                case "kiem_linh" -> {x+=dir*w*.19f*flight;y+=up*h*.34f*u;turn=dir*u*42;size*=1.53f;}
                            }
                        }
                        case 12 -> {x+=.046f*drift;y-=.10f*rise;size*=.75f;}
                        case 13 -> {x+=dir*w*.19f*flight;y+=up*h*.15f*flight;turn*=.5f;}
                        case 22 -> {x+=dir*w*.36f*u;y=b.y*h+wave*h*.085f*u;turn=wave*48*u;}
                        case 23 -> {x+=dir*w*.54f*flight;y+=wave*rise*.08f;turn*=1.5f;}
                        case 32 -> {y=h*(b.y+b.vy*u-.45f*u+.73f*u*u);x+=.08f*drift;}
                        case 33 -> {y+=.46f*rise;turn*=.64f;size*=1.14f;}
                        case 42 -> {x+=.04f*drift;turn*=1.37f;}
                        case 43 -> {x+=dir*.17f*w*flight;y+=up*h*.14f*flight;size*=1.36f+.12f*wave;}
                        case 52 -> {x=w*(b.x+.025f*b.vx*u);y=h*(b.y+u*.07f+u*u*(.68f+b.gravity));turn*=.4f;}
                        case 53 -> {x+=dir*w*.17f*flight;y+=up*h*.12f*flight-.16f*rise;size*=1.26f;}
                        case 62 -> {x+=dir*.12f*w*u;y+=up*.21f*h*flight;turn*=.37f;}
                        case 63 -> {x+=drift*.09f;y-=rise*.75f;turn*=.55f;}
                        case 72 -> {x+=drift*.075f;y-=h*.26f*u;turn=wave*114*u;}
                        case 73 -> {x+=drift*.09f;y+=rise*(b.u==354?-.36f:.72f);turn*=1.65f;}
                        case 82 -> {x-=dir*w*u*u*.26f;y-=up*rise*.3f;}
                        case 83 -> {x+=dir*w*.26f*flight;y-=h*u*.37f;turn*=1.6f;}
                        case 92 -> {x+=drift*.135f;y-=h*u*.45f;turn+=u*260;}
                        case 93 -> {x+=dir*w*.21f*flight;y+=up*h*.29f*flight;turn*=1.65f;}
                    }
                    if(style==0&&a.key.equals("phan_than")){
                        for(int j=1;j<=2;j++){
                            g.setColor(1,1,1,fade*(.39f-.12f*j));
                            ps.pushPose();
                            ps.translate(x-dir*j*size*.39f*u,y,0);
                            ps.mulPose(Axis.ZP.rotationDegrees(b.angle+turn));
                            ps.scale(size/144,size/144,1);
                            g.blit(atlas,-72,-72,144,144,(float)b.u,(float)b.v,144,144,512,288);
                            ps.popPose();
                        }
                        g.setColor(1,1,1,fade);
                    }
                    ps.pushPose();
                    ps.translate(x,y,0);
                    ps.mulPose(Axis.ZP.rotationDegrees(b.angle+turn));
                    ps.scale(size/144,size/144,1);
                    g.blit(atlas,-72,-72,144,144,(float)b.u,(float)b.v,144,144,512,288);
                    if(flash>0){
                        g.setColor(1,1,1,flash*opacity);
                        g.blit(atlas,-72,-72,144,144,(float)b.u,(float)b.v,144,144,512,288);
                        g.setColor(1,1,1,fade);
                    }
                    ps.popPose();
                }
            }
        }finally{
            ps.popPose();
            g.setColor(1,1,1,1);
            if(!wasBlending)RenderSystem.disableBlend();
        }
    }
}
