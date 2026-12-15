import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.stream.IntStream;
import static java.lang.Math.*;

class View {
 int X,Y,Z,W,H,cut=10000,mode;
 byte[] a;int[][] tex;boolean[] lights;
 double[] eye,f,r,u;
 double scale;
 View(String file)throws Exception{
  try(var in=new DataInputStream(new BufferedInputStream(new FileInputStream(file)))){
   X=in.readInt();Y=in.readInt();Z=in.readInt();int n=in.readInt();
   tex=new int[n+1][256];lights=new boolean[n+1];
   for(int i=1;i<=n;i++){
    lights[i]=in.readBoolean();
    for(int j=0;j<256;j++)tex[i][j]=(in.readUnsignedByte()<<16)+(in.readUnsignedByte()<<8)+in.readUnsignedByte();
   }
   a=in.readNBytes(X*Y*Z);
  }
 }
 int id(int x,int y,int z){
  return x>=0&&x<X&&y>=0&&y<Y&&z>=0&&z<Z&&x<=cut?a[(x*Y+y)*Z+z]&255:0;
 }
 static double[] norm(double x,double y,double z){
  double n=sqrt(x*x+y*y+z*z);return new double[]{x/n,y/n,z/n};
 }
 static int tint(int c,double s){
  return ((int)min(255,((c>>16)&255)*s)<<16)+((int)min(255,((c>>8)&255)*s)<<8)+(int)min(255,(c&255)*s);
 }
 int cast(double x,double y,double z,double dx,double dy,double dz,boolean shadow){
  int i=(int)floor(x),j=(int)floor(y),k=(int)floor(z);
  int sx=dx>0?1:-1,sy=dy>0?1:-1,sz=dz>0?1:-1;
  double ax=1/abs(dx),ay=1/abs(dy),az=1/abs(dz);
  double tx=(dx>0?i+1-x:x-i)*ax,ty=(dy>0?j+1-y:y-j)*ay,tz=(dz>0?k+1-z:z-k)*az;
  int side=1;double t=0;
  for(int n=0;n<(shadow?130:3600);n++){
   int b=id(i,j,k);
   if(b!=0){
    if(shadow)return 1;
    double h=x+t*dx,v=y+t*dy,w=z+t*dz;
    int U=((int)floor((side==0?w:h)*16))&15,V=((int)floor((side==1?w:-v)*16))&15;
    int color=mode==1?0xbababe:tex[b][16*V+U];
    double s=side==1?(sy<0?1.18:.67):side==0?.86:1.02;
    int ii=i-(side==0?sx:0),jj=j-(side==1?sy:0),kk=k-(side==2?sz:0);
    if(id(ii+1,jj,kk)>0)s*=.93;if(id(ii-1,jj,kk)>0)s*=.93;
    if(id(ii,jj+1,kk)>0)s*=.89;if(id(ii,jj,kk+1)>0)s*=.94;if(id(ii,jj,kk-1)>0)s*=.94;
    if(cast(ii+.5,jj+.5,kk+.5,.51,1,.32,true)>0)s*=mode==3?.88:.73;
    if(lights[b]&&mode!=1)s=1.46;
    return tint(color,s*(mode==3?1.24:1.08));
   }
   if((i<0&&sx<0)||(j<0&&sy<0)||(k<0&&sz<0)||(i>=X&&sx>0)||(j>=Y&&sy>0)||(k>=Z&&sz>0))break;
   if(tx<ty&&tx<tz){i+=sx;t=tx;tx+=ax;side=0;}
   else if(ty<tz){j+=sy;t=ty;ty+=ay;side=1;}
   else{k+=sz;t=tz;tz+=az;side=2;}
  }
  return shadow?0:mode==3?0xb7ced6:0xeeeae1;
 }
 void draw(String[] q)throws Exception{
  mode=Integer.parseInt(q[1]);W=Integer.parseInt(q[2]);H=Integer.parseInt(q[3]);
  double[] p=new double[8];for(int i=0;i<8;i++)p[i]=Double.parseDouble(q[4+i]);
  eye=p;f=norm(p[3]-p[0],p[4]-p[1],p[5]-p[2]);r=norm(-f[2],0,f[0]);
  u=new double[]{-f[1]*r[2],f[0]*r[2]-f[2]*r[0],f[1]*r[0]};
  scale=p[6];cut=(int)p[7];
  var image=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
  IntStream.range(0,H).parallel().forEach(y->{
   for(int x=0;x<W;x++){
    double A=(x-W*.5)*scale/W,B=(H*.5-y)*scale/W;
    double l=A*r[0]+B*u[0],m=B*u[1],n=A*r[2]+B*u[2];
    int c=mode==3?cast(p[0],p[1],p[2],f[0]+l+1e-9,f[1]+m+1e-9,f[2]+n+1e-9,false):
     cast(p[0]+l,p[1]+m,p[2]+n,f[0]+1e-9,f[1]+1e-9,f[2]+1e-9,false);
    image.setRGB(x,y,c);
   }
  });
  ImageIO.write(image,"png",new File(q[0]));
 }
 public static void main(String[] args)throws Exception{
  View v=new View(args[0]);
  for(String s:java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[1])))v.draw(s.split(" "));
 }
}
