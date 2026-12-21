package sol;

import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;

public final class Climate {
    static final String[] ids={"thuy","kim","hoa","moc","tho","bang","hai","earth","nhat"};
    static final int[] height={81,97,172,87,163,93,97,89,81};
    static final float[] power={1f,.49f,.78f,.48f,.45f,.35f,.28f,1,1};
    static final float[] disc={3,0,.65f,.2f,.1f,.05f,.03f,1,0};
    public static int world(Level l){
        if(l==null)return -1;
        if(l.dimension()==Level.OVERWORLD)return 7;
        var id=l.dimension().location();
        if(id.getNamespace().equals("sol"))for(int i=0;i<ids.length;i++)if(id.getPath().equals(ids[i]))return i;
        return -1;
    }
    static boolean squall(int i,long t){
        int cycle=1400+137*i;
        return Math.floorMod(t+401*i,cycle)<switch(i){case 1->360;case 2->210;case 3->470;case 5->290;case 6->720;case 7->270;default->0;};
    }
    static boolean court(int i,BlockPos b){
        return Math.abs(b.getX()-(i==7?1600:0))<92&&b.getZ()>=-164&&b.getZ()<10;
    }
    static boolean deep(int i,BlockPos b){return i==6&&b.getY()<height[i]-9;}
    public static boolean forest(BlockPos b){return Math.abs(b.getX()-1600)<160&&Math.abs(b.getZ()+55)<190;}
    public static float sunlight(Level l,BlockPos eye){
        int i=world(l);
        if(i<0||i==7&&!forest(eye))return -1;
        if(deep(i,eye))return 0;
        float f=power[i];
        if(i==7){
            double angle=(l.getDayTime()%24000L)*Math.PI/12000;
            f=(float)Math.max(0,Math.sin(angle));
            if(l.isRaining())f*=l.isThundering()?.35f:.7f;
        }
        if(squall(i,l.getGameTime()))f*=i==3?.45f:.7f;
        if(!l.canSeeSky(eye))f*=.45f*l.getBrightness(LightLayer.SKY,eye)/15f;
        return f;
    }
}
