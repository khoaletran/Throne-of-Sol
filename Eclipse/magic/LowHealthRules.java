package sol.magic;

/** Client ticks, nominal 20 Hz. Ratios use actual HP, excluding absorption. */
final class LowHealthRules {
    private static final float[] HP={0,.01f,.05f,.10f,.15f,.20f,.30f};
    private static final float[] ALPHA={.95f,.90f,.70f,.50f,.35f,.20f,0};
    private static final float[] DEPTH={.22f,.20f,.15f,.11f,.08f,.05f,.03f};
    private static float interpolate(float hp,float[] values){
        for(int i=1;i<HP.length;i++)if(hp<=HP[i]){
            float f=(hp-HP[i-1])/(HP[i]-HP[i-1]);
            return values[i-1]+(values[i]-values[i-1])*f;
        }
        return values[values.length-1];
    }
    static float ratio(float hp,float max){
        return hp>0&&max>0&&Float.isFinite(max)?Math.min(1,hp/max):1;
    }
    static int bpm(float hp){
        return hp>=.20f?0:hp>=.15f?60:hp>=.10f?80:hp>=.05f?110:140;
    }
    static float alpha(float hp){return hp>=.30f?0:interpolate(hp,ALPHA);}
    static float depth(float hp){return interpolate(hp,DEPTH);}
    static float pulse(float hp,float phase,boolean reduced){
        if(reduced||hp>=.20f)return 0;
        double p=phase-Math.floor(phase);
        return Math.clamp((.20f-hp)*10,0,1)*(float)(Math.exp(-600*(p-.12)*(p-.12))+
            .62*Math.exp(-460*(p-.38)*(p-.38)));
    }
    float previous=1,shown=1,phase,advance;
    private float target=1,step;
    private int left;
    private boolean audible;

    boolean tick(float health){
        previous=shown;
        float next=Math.min(.30f,health);
        if(shown>.30f)previous=shown=.30f;
        if(next!=target){
            target=next;
            left=target<shown?3:12;
            step=(target-shown)/left;
        }
        if(left>0)shown=--left==0?target:shown+step;
        phase+=advance;
        boolean beat=phase>=1;
        if(beat)phase-=1;
        if(health<.10f&&!audible){phase=0;beat=true;}
        audible=health<.10f;
        advance=bpm(health)/1200f;
        return beat&&audible;
    }
}
