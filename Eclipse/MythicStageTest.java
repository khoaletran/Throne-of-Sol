package sol;
import java.util.*;
import static java.lang.Math.*;
public class MythicStageTest {
    public static void main(String[] args){
        var shots=new HashSet<String>();
        int frames=0;
        for(int k=0;k<8;k++)for(double scale:new double[]{.7,1,1.35}){
            for(int i=0;i<=960;i++){
                double t=i*.25;
                var f=new MythicStageTrack(k,t,scale);
                assert Double.isFinite(f.yaw+f.bladeX+f.bladeY+f.zoom+f.pitch+f.handY);
                assert f.zoom>0;
                if(t>=155){
                    assert abs(f.handX-f.bladeX)<1e-6&&abs(f.handY-f.bladeY)<1e-6&&f.handZ==f.bladeZ;
                }
                if(t==120&&scale==1)shots.add(f.yaw+"/"+f.pitch+"/"+f.zoom);
                frames++;
            }
        }
        assert shots.size()==8&&MythicStageTrack.LENGTH==240;
        System.out.println("8 camera tracks, 3 body scales, "+frames+" samples, grip lock OK");
    }
}
