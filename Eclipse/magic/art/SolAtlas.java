import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import static java.lang.Math.*;

// Rebuild from project root with java Eclipse/magic/art/SolAtlas.java
class SolAtlas {
    static double sat(double t){return max(0,min(1,t));}
    static int rgb(double a,double r,double g,double b){
        return ((int)(255*sat(a))<<24)|((int)(255*sat(r))<<16)|((int)(255*sat(g))<<8)|(int)(255*sat(b));
    }
    static int pixel(int type,double x,double y){
        double r=hypot(x,y),p=atan2(y,x),v=abs(y);
        double w=sin(8*x+4*y+sin(7*y)+.42*sin(12*x-8*y))+.45*sin(15*x+19*y+4*sin(6*x));
        double edge=r+.025*w+.018*sin(8*p+4*r);
        double foam=sin(10*y+1.3*w+sin(x*7))*.5+.5;
        return switch(type){
            case 0->rgb((1-sat((edge-.65)/.34))*(1-sat((r-.95)/.05)),1,1.65-1.72*edge,.98-1.75*r+.11*w);
            case 1->rgb(exp(-v*v*7)*.73+.4*exp(-v*9),1,1,1);
            case 2->rgb(.68+.22*foam+.1*sin(32*y+w*3),.68+.28*pow(foam,6),.86+.14*foam,1);
            case 3->rgb(sat((.8+.145*w-v)*4)*(.67+.32*foam),.89,1,1);
            case 4->rgb(exp(-r*r*5)*(1-r*r),1,1,1);
            case 5->rgb(sat(1-abs(r-.74+.08*w)*6)*sat(w+.85),1,.6+.35*w,.22);
            case 6->rgb(1,1,1,1);
            default->rgb(.95,.79+.13*w,.83+.09*w,.92+.06*w);
        };
    }
    public static void main(String[] args)throws Exception{
        int n=128;var image=new BufferedImage(4*n,2*n,BufferedImage.TYPE_INT_ARGB);
        for(int k=0;k<8;k++)for(int j=0;j<n;j++)for(int i=0;i<n;i++)
            image.setRGB(k%4*n+i,k/4*n+j,pixel(k,(i+.5)*2/n-1,(j+.5)*2/n-1));
        ImageIO.write(image,"png",new File("Eclipse/resources/assets/solrpg/textures/solmagic/sol_layers.png"));
    }
}
