package sol;

import static java.lang.Math.*;
import java.util.Random;

// Pure geometry shared with the offline regression tests. Coordinates relative to O.
final class Relief {
    static double ramp(double x) {
        x = max(0, min(1, x));
        return x*x*(3-2*x);
    }

    static double weight(int x, int z) {
        // Keep the entire N-S approach and two transverse routes, including air.
        int edge = max(abs(x),abs(z));
        return ramp((abs(x)-120)/32.0)*ramp((244-edge)/32.0)
             * ramp((abs(z)-14)/20.0)*ramp((abs(z+114)-10)/20.0);
    }

    static double phase(long seed, int i) {
        return new Random(seed ^ (0xD1B54A32D192ED03L * (i+1))).nextDouble()*2*PI;
    }

    static int relief(int i,int x,int z,double phase) {
        double fade=weight(x,z);
        if(fade==0) return 0;
        double r=hypot(x,z+45);
        double wave=sin(x*.065+phase+sin(z*.041))+cos(z*.083-phase);
        double fold=abs(sin(x*.075+1.3*sin(z*.052+phase)));
        double peak=max(0,cos(x*.13+phase)*sin(z*.119)+.18*wave);
        double delta=switch(i) {
            case 0 -> 4*floor(8*pow(fold,.55))-5; // dry meanders, basalt benches
            case 1 -> 3*floor(2.4*wave)+4;        // sulphur shelves
            case 2 -> 6*sin(z*.17+wave)+18*ramp(wave+.3)-9*pow(1-fold,5);
            case 3 -> 14*wave+58*pow(min(1,peak),4)+6;
            case 4 -> 4*floor(3*cos(r*.15+phase)+3)+
                      (x>0 && z<50 ? 0 : 32*ramp((12-abs(r-182))/9));
            case 5 -> 2*wave-17*pow(1-fold,8);
            case 6 -> -13-26*pow(1-fold,3)+72*pow(min(1,peak),6);
            default -> 0; // Overworld terrain belongs to Terralith
        };
        return (int)round(fade*delta);
    }

    // Relative to the village. Jitter within the clear core of the district lattice.
    static int[] candidate(long seed,int index,int attempt,int vx,int vz) {
        Random rng=new Random(seed ^ (index+1)*0x9E3779B97F4A7C15L ^ attempt*0xD1B54A32D192ED03L);
        int x=384*(Math.floorDiv(vx,384)+rng.nextInt(-8,10));
        int z=384*(Math.floorDiv(vz,384)+rng.nextInt(-8,10));
        return new int[]{x+rng.nextInt(-24,25),z+rng.nextInt(-24,25)};
    }

    static boolean separated(int x,int z,int vx,int vz,int[][] sites,int count) {
        double range=hypot(x-vx,z-vz);
        if(range<1000 || range>3000 || hypot(x,z)<840 || hypot(x-1600,z)<1100)return false;
        for(int k=0;k<count;k++)if(hypot(x-sites[k][0],z-sites[k][1])<1000)return false;
        return true;
    }
}
