package sol;
import static sol.BossReviveRules.*;

public class BossReviveTest {
    public static void main(String[] args){
        int n=0;
        for(int i=0;i<100;i++){
            assert waitTicks(n)==(i==0?200:i==1?300:400);
            n=count(n);
        }
        assert !reset(5999,false)&&reset(6000,false)&&reset(0,true);
        assert next(0,-1,3)==2&&next(2,1,3)==0&&next(0,1,1)==0;
        assert SAVE==80&&GIVE_UP==40&&DOWN==400&&SHIELD==60&&REVIVE_DEBUFF_TICKS==100;
        assert Math.abs(bossHealFraction(1)-0f)<1e-6f;
        assert Math.abs(bossHealFraction(2)-0.04f)<1e-6f;
        assert Math.abs(bossHealFraction(3)-0.05f)<1e-6f;
        assert Math.abs(bossHealFraction(4)-0.06f)<1e-6f;
        assert Math.abs(bossHealFraction(8)-0.10f)<1e-6f;
        assert Math.abs(bossHealFraction(12)-0.10f)<1e-6f;
        System.out.println("Revival timers, debuff duration, boss heal % and camera cycling OK");
    }
}
