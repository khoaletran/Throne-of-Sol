package sol;

import net.minecraft.world.entity.LivingEntity;
import java.lang.reflect.Method;

/** Optional native posture mod. No dependency on its classes when absent. */
record SoulPosture(float percent,boolean broken){
    private static final SoulPosture EMPTY=new SoulPosture(0,false);
    private static Method sync,current,max,brokenFlag;
    static {
        try{
            var method=Class.forName("dev.nire9734.epicfightposture.NeoForgePostureServerEvents").getMethod("stateForSync",LivingEntity.class);
            var type=method.getReturnType();
            current=type.getMethod("current");
            max=type.getMethod("max");
            brokenFlag=type.getMethod("broken");
            sync=method;
        }catch(ReflectiveOperationException|LinkageError ignored){}
    }
    static SoulPosture read(LivingEntity boss){
        if(sync==null)return EMPTY;
        try{
            Object state=sync.invoke(null,boss);
            if(state==null)return EMPTY;
            float cap=((Number)max.invoke(state)).floatValue();
            float left=((Number)current.invoke(state)).floatValue();
            return new SoulPosture(cap>0?Math.clamp(100*(1-left/cap),0f,100f):0,(boolean)brokenFlag.invoke(state));
        }catch(ReflectiveOperationException|LinkageError ignored){sync=null;return EMPTY;}
    }
}
