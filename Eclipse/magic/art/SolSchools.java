import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import static java.lang.Math.*;

// Distances to the contours of 22 SOL manifestations. Coordinates run from -1 to +1.
class SolSchools {
    static String[] ids="hoa loi thuy bong_toi anh_sang bang gio moc thach cat_khong_gian trong_luc khe_gio dich_chuyen phan_than to_tuyen ho_linh fenrir nemea roc cu_the hat_nhan kiem_linh".split(" ");
    static String[] colors="ff6022 648bff 20caff 9e48f6 ffd863 8cefff 58fac8 88ee45 d79b63 ff2546 ba74ff 3fffd2 5cbbff ff9865 f4ccfc 49dedf 69afff ffb832 91f3ff db8259 f188ff 64ecb5".split(" ");
    static double clamp(double x){return min(1,max(0,x));}
    static double wave(double a){return abs(atan2(sin(a),cos(a)));}
    static double seg(double x,double y,double a,double b,double c,double d){
        double u=c-a,v=d-b,t=clamp(((x-a)*u+(y-b)*v)/(u*u+v*v));
        return hypot(x-a-t*u,y-b-t*v);
    }
    static double star(double x,double y,double aspect){return sqrt(abs(x*aspect))+sqrt(abs(y));}
    static double motif(int k,double x,double y){
        double a=atan2(y,x),r=hypot(x,y),u=abs(x),v=abs(y),d=2;
        switch(k){
            case 0:for(int j=-2;j<=2;j++){
                double h=(y+.73)/(1.53-.19*abs(j));
                if(h>0&&h<1)d=min(d,abs(x-j*.245*(1-.43*h)-.115*h*sin(8*h+j))-.21*sin(pow(h,.66)*PI)*(1-h*.52));
            }break;
            case 1:for(int j=0;j<3;j++){
                double p=x+(j-1)*.45,z=y+.16*abs(j-1);
                d=min(d,min(seg(p,z,.21,.85,-.14,.06),min(seg(p,z,-.14,.06,.11,.15),seg(p,z,.11,.15,-.22,-.81)))-.067*(1-v));
            }break;
            case 2:d=min(abs(r-.51-.08*cos(a*3))-.026,abs(sin(1.5*a+5*r))*.18+.38*max(0,r-.69)-.045);break;
            case 3:d=max(r-.74,.63-hypot(x-.23,y-.12));d=min(d,abs(hypot(x,y*2.6)-.53)-.016);break;
            case 4:d=min((star(x,y,1)-.95)*.18,abs(r-.51)-.032);d=min(d,max(abs(sin(a*8))*.13-.018,abs(r-.68)-.13));break;
            case 5:double h=wave((a-PI/2)*6)/6,p=r*cos(h),q=r*sin(h);
                d=min(abs(q)-.024,min(seg(p,q,.38,0,.63,.2),seg(p,q,.58,0,.74,.12))-.022);d=max(d,r-.85);break;
            case 6:for(int j=-1;j<=1;j++)d=min(d,abs(y-.24*j-.19*sin(4*x+j*.8))-.086*max(0,1-x*x*1.55)+max(0,u-.78));break;
            case 7:d=min(seg(u,y,0,-.77,0,.72)-.021,abs(hypot(1.7*(x+.12*sin(4*y)),y)-.7)-.035);
                for(int j=0;j<4;j++)d=min(d,seg(u,y,0,-.6+.29*j,.54-.071*j,-.18+.26*j)-.02);break;
            case 8:for(int j=-2;j<=2;j++)d=min(d,abs(max(abs(x-.29*j),abs(y+.16*abs(j))*.21)-.11)-.024);break;
            case 9:d=min(seg(x,y,-.65,-.7,.58,.77)-.048,seg(x,y,-.72,.36,.73,-.45)-.031);d=min(d,abs(x+.08*sin(16*y))+.17*max(0,v-.69)-.018);break;
            case 10:d=min(abs(hypot(x,y*3.8-x)-.8)-.035,abs(r-.38)-.069);break;
            case 11:d=min(abs(r-.71)-.018,max(abs(r-.58)-.07,abs(sin(6*a))*.15-.023));d=min(d,min(seg(x,y,0,0,.29,.38),seg(x,y,0,0,-.31,.09))-.027);break;
            case 12:d=min(abs(abs(u-.29)+v*.69-.405)-.027,abs(u+v*.6-.45)-.02);break;
            case 13:for(int j=-1;j<=1;j++){double z=y+.19*abs(j),w=x-j*.46;d=min(d,min(hypot(w,z-.35)-.122,abs(hypot(w*1.91,z+.1)-.35)-.023));}break;
            case 14:d=max(r-.84,min(abs(sin(4*a))*r-.012,abs(sin(13*r+.47*cos(8*a)))*.09-.013));break;
            case 15:d=min(seg(u,y,0,-.78,.53,-.17),min(seg(u,y,.53,-.17,.61,.47),seg(u,y,.61,.47,0,.68)))-.041;d=min(d,(star(x,y,1.5)-.69)*.23);break;
            case 16:for(int j=-1;j<=1;j++)d=min(d,abs(x-.32*j-.23*y+.11*y*y)-.063*(1-v)+max(0,v-.72));break;
            case 17:d=min(abs(r-.39)-.045,max(abs(r-.582)-.12-.13*cos(12*a),.43-r));d=min(d,seg(u,y,.06,.08,.24,.15)-.04);break;
            case 18:for(int j=0;j<5;j++)d=min(d,seg(u,y,.04,-.16-j*.106,.86-j*.105,.62-j*.248)-.04);break;
            case 19:for(int j=0;j<4;j++)d=min(d,abs(max(abs(x-.32*(j-1.5)),abs(y-.24+.06*abs(j-1))*.46)-.128)-.021);d=min(d,seg(u,y,.59,-.18,.26,-.74)-.065);break;
            case 20:d=r-.13;for(int j=0;j<3;j++){double l=a+j*PI/3;d=min(d,abs(hypot(r*cos(l),3.3*r*sin(l))-.79)-.03);}break;
            case 21:d=min(abs(u+.12*y-.092)+max(0,v-.69)-.022,seg(x,y,-.52,-.35,.52,-.35)-.046);d=min(d,seg(x,y,0,-.74,0,-.32)-.05);break;
        }
        return max(d,r-.94);
    }
    static int color(int base,double opacity,double light){
        int c=(int)(255*clamp(opacity))<<24;
        for(int s=0;s<24;s+=8){int v=(base>>s)&255;c|=((int)(v+(255-v)*clamp(light)))<<s;}
        return c;
    }
    public static void main(String[] args)throws Exception{
        var dest=new File("Eclipse/resources/assets/solrpg/textures/solmagic/schools");dest.mkdirs();
        for(int k=0;k<ids.length;k++){
            int base=Integer.parseInt(colors[k],16);
            var seal=new BufferedImage(256,256,2);var trail=new BufferedImage(256,64,2);
            for(int i=0;i<256;i++)for(int j=0;j<256;j++){
                double x=(i-127.5)/128,y=(127.5-j)/128,d=motif(k,x,y);
                double h=exp(-max(0,d)*27);
                seal.setRGB(i,j,color(base,.75*clamp(.6-d*110)+.53*h,.83*exp(-abs(d)*100)+.17*h));
                if(j>=64)continue;
                double z=(j-31.5)/32,t=i/256.*PI*2;
                double vein=.3*sin(t*(1+k%4)+k)+.12*cos(t*(k%7+3));
                double core=exp(-abs(z)*12),rim=exp(-abs(z-vein)*16);
                trail.setRGB(i,j,color(base,core+.33*rim+.35*exp(-z*z*5),core*.98+.22*rim));
            }
            ImageIO.write(seal,"png",new File(dest,ids[k]+".png"));
            ImageIO.write(trail,"png",new File(dest,ids[k]+"_trail.png"));
        }
    }
}
