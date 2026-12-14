package sol;
import static java.lang.Math.*;
import java.util.Arrays;

public final class Geometry {
    public static void main(String[] args){
        int active=0;
        for(int x=-320;x<=320;x++)for(int z=-320;z<=320;z++){
            double w=Relief.weight(x,z);
            if(w==0)continue;
            active++;
            if(abs(x)<=120 || abs(z)<=14 || abs(z+114)<=10 || max(abs(x),abs(z))>=244)
                throw new AssertionError("protected column "+x+" "+z);
        }
        System.out.println("Eligible columns per planet: "+active);
        for(long seed:new long[]{18321L,91873L}){
            for(int i=0;i<8;i++){
                double phase=Relief.phase(seed,i);
                int lo=0,hi=0;
                for(int x=-270;x<=270;x++)for(int z=-270;z<=270;z++){
                    int d=Relief.relief(i,x,z,phase);
                    if(d!=0 && (abs(x)<=120 || abs(z)<=14 || abs(z+114)<=10))throw new AssertionError("route");
                    lo=min(lo,d);hi=max(hi,d);
                }
                if(i<7 && hi==lo || i==7 && hi!=lo)throw new AssertionError("relief");
                System.out.println(seed+" "+i+" delta "+lo+".."+hi);
            }
        }
        for(int seed=0;seed<10000;seed++){
            int[][] sites=new int[8][];
            for(int i=0;i<8;i++){
                for(int a=0;a<5000;a++){
                    int[] p=Relief.candidate(seed,i,a);
                    if(!Arrays.equals(p,Relief.candidate(seed,i,a)))throw new AssertionError("unstable");
                    if(!Relief.separated(p[0],p[1],0,0,sites,i))continue;
                    if(p[0]%384!=0||p[1]%384!=0||hypot(p[0],p[1])<840||
                            hypot(p[0]-1600,p[1])<3160)throw new AssertionError("site");
                    for(int j=0;j<i;j++)if(hypot(sites[j][0]-p[0],sites[j][1]-p[1])<840)
                        throw new AssertionError("distance");
                    sites[i]=p;break;
                }
                if(sites[i]==null)throw new AssertionError("no proposal");
            }
        }
        System.out.println("10,000 candidate layouts passed (before terrain checks)");
    }
}
