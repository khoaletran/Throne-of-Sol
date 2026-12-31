package sol.magic;

/** Hand coordinates and scale are normalized so resizing does not shift the landing. */
public final class ChestFlight {
    public record Hand(float x,float y,float scale,boolean left){}
    public record Pose(float x,float y,float size,float yaw,float pitch){}
    static float ease(float v){v=Math.clamp(v,0f,1f);return v*v*(3-2*v);}
    public static Pose at(Hand hand,int w,int h,float t,boolean reduced){
        float lift=ease(t/6),fly=ease((t-6)/14),remaining=1-fly;
        float x=w*(.5f+(hand.x-.5f)*remaining);
        float y=h*(.5f+(hand.y-.5f-.055f*lift)*remaining-.035f*4*fly*remaining);
        float size=hand.scale*h*remaining+Math.min(h*.65f,w*.68f)*fly;
        float turn=1-ease((t-3)/16);
        if(!reduced){
            if(t>20&&t<28)y+=h*.005f*(float)Math.sin((t-20)*Math.PI/4);
            if(t>=28&&t<40)y+=h*.004f*(float)(Math.sin((t-28)*Math.PI*1.5)*ease((t-28)/10));
            if(t>=40&&t<48)y+=h*.014f*(float)Math.sin((t-40)*Math.PI/8);
        }
        return new Pose(x,y,size,(hand.left?25:-25)*turn,12*turn);
    }
}
