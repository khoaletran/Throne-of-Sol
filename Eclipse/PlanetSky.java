package sol;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.effect.MobEffects;
import org.joml.Matrix4f;
import static java.lang.Math.*;

public final class PlanetSky {
    static final int[] zen={0x03040b,0x895929,0x3b2839,0x392d48,0x322440,0x074753,0x061124,0x4b88df,0x200d20};
    static final int[] rim={0x282339,0xffd793,0xce6240,0xb99582,0xf9bb78,0x6be8df,0x355771,0xc2d9ef,0xc04616};
    static final double[] cosA=new double[97],sinA=new double[97];
    static {for(int j=0;j<=96;j++){cosA[j]=cos(j*PI/48);sinA[j]=sin(j*PI/48);}}
    final BufferBuilder out;
    final Matrix4f view;
    PlanetSky(Matrix4f v){
        view=v;
        out=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_COLOR);
    }
    void pt(double x,double y,double z,int col,int alpha){
        out.addVertex(view,(float)x,(float)y,(float)z).setColor((alpha<<24)|col);
    }
    void strip(double r,double y,double R,double Y,int bottom,int top,int a,int b){
        for(int j=0;j<96;j+=2){
            int k=j+2;
            pt(r*cosA[j],y,r*sinA[j],bottom,a);pt(r*cosA[k],y,r*sinA[k],bottom,a);pt(R*cosA[k],Y,R*sinA[k],top,b);
            pt(r*cosA[j],y,r*sinA[j],bottom,a);pt(R*cosA[k],Y,R*sinA[k],top,b);pt(R*cosA[j],Y,R*sinA[j],top,b);
        }
    }
    void oval(double x,double y,double z,double rx,double ry,int color,int alpha,int edge,int step){
        double len=hypot(x,z),u=-z/len,v=x/len;
        for(int k=0;k<96;k+=step){
            pt(x,y,z,color,alpha);
            for(int j=k;j<=k+step;j+=step)
                pt(x+rx*cosA[j]*u,y+ry*sinA[j],z+rx*cosA[j]*v,color,edge);
        }
    }
    void band(double height,double width,double slope,double wave,int color,int opacity){
        for(int j=0;j<96;j++){
            for(int v=0;v<6;v++){
                int k=j+((v==1||v==2||v==4)?1:0);
                double h=height+slope*cosA[k]+wave*sin(k*PI/12);
                pt(75*cosA[k],h+(v==2||v>=4?width:0),75*sinA[k],color,opacity);
            }
        }
    }
    void clouds(int i,double time,boolean storm){
        if(i==2)strip(84,0,80,storm?21:9,0xe46032,0xb44d30,storm?202:124,0);
        if(i==3){
            oval(39,20,-64,19,9,0x912d20,220,30,4);
            oval(39,20,-64,11,5,0xffcc90,215,70,4);
            oval(39,20,-64,5,2,0x462336,255,170,4);
        }
        if(i==4){
            strip(73,-16,0,-16,0xffbc85,0xfff5d8,210,255);
            for(int k=0;k<34;k++)band(13+k*.54,.56,31,0,k>=17&&k<=19?0x462e32:k%5==0?0xfff0bd:0xe5ad54,215);
        }
        if(i==5)for(int n=0;n<9;n++)band(23+n*.68,.74,8,3+sin(time*.006),n<5?0x63ffbd:0x89bafe,110-n*9);
        if(i==8){
            for(int n=0;n<14;n++)band(-4+n*.6,.7,4,2+sin(time*.002+n*.15),0xff6c18,45);
            oval(-72,-181,-26,190,207,0xff620b,240,0,2);
            oval(-72,-181,-26,182,199,0xffcf43,255,230,2);
            oval(-72,-181,-26,180,197,0xfffee5,255,255,2);
        }
    }
    static final net.minecraft.resources.ResourceLocation[] texture=new net.minecraft.resources.ResourceLocation[9];
    static {
        for(int n=1;n<9;n++)texture[n]=net.minecraft.resources.ResourceLocation.parse("solrpg:textures/sky/cloud"+n+".png");
    }
    // One rotating cylinder. All eight fractal fields are baked offline.
    static void layer(Matrix4f view,int i,double t,boolean storm){
        if(i==0)return;
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,texture[i]);
        var buf=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        double angle=t*(i==3||i==6?.00085:i==8?.00008:.00019);
        double c=cos(angle),s=sin(angle);
        float shade=i==7?(.3f+.7f*Minecraft.getInstance().level.getSkyDarken(1f)):storm?.82f:1f;
        int tone=(int)(255*shade);
        for(int j=0;j<96;j+=2)for(int v=0;v<4;v++){
            int a=(v==1||v==2)?j+2:j;
            float x=(float)(cosA[a]*c-sinA[a]*s),z=(float)(sinA[a]*c+cosA[a]*s);
            buf.addVertex(view,x*49,v<2?-2:111,z*49).setUv(a/96f,v<2?0:1).setColor(tone,tone,tone,255);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
    }
    public static void forest(Matrix4f view,float partial){
        RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        try{layer(view,7,Minecraft.getInstance().level.getGameTime()+partial,false);}
        finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    public static void draw(Matrix4f view,float partial,Camera camera,int i){
        var m=Minecraft.getInstance();var p=m.player;var l=m.level;
        if(l==null||p==null||p.hasEffect(MobEffects.BLINDNESS)||p.hasEffect(MobEffects.DARKNESS)||Climate.deep(i,camera.getBlockPosition()))return;
        long t=l.getGameTime();double time=t+partial;
        boolean storm=Climate.squall(i,t);
        RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        try{
            var sky=new PlanetSky(view);
            sky.strip(0,-70,85,0,zen[i],rim[i],255,255);
            sky.strip(85,0,48,60,rim[i],zen[i],255,255);
            sky.strip(48,60,0,85,zen[i],zen[i],255,255);
            if(i!=8){
                double y=i==2?16+10*cos(time*PI/12000):i==0?31:26;
                double r=10.5*Climate.disc[i];
                if(i==1)sky.oval(-30,28,-70,40,37,0xffefb3,240,0,3);
                else{
                    sky.oval(-30,y,-70,max(3,r*1.35),max(3,r*1.35),i==2&&y<12?0x91c9f7:0xffda84,220,0,3);
                    if(i==0)sky.oval(-30,y,-70,r+.52,r+.52,0xffc65d,255,255,2);
                    sky.oval(-30,y,-70,r,r,i==5?0xffffff:0xfff9e0,255,255,2);
                }
            }
            BufferUploader.drawWithShader(sky.out.buildOrThrow());
            layer(view,i,time,storm);
            if(i==0||i==1||i==6)return;
            sky=new PlanetSky(view);
            sky.clouds(i,time,storm);
            if(i==3&&storm&&t%157<3&&!Climate.court(i,p.blockPosition()))sky.oval(45,28,-65,34,46,0xf1f6ff,195,0,4);
            BufferUploader.drawWithShader(sky.out.buildOrThrow());
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
}
