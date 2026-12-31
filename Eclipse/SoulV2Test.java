package sol;

public class SoulV2Test {
    public static void main(String[] args){
        int[] n={1,2,3,4,5,6,8,10,12};
        double[] pools={1,2.6,4.5,6.6,8.8,11.0,15.4,19.8,24.2};
        double[] atk={1.00,1.18,1.35,1.50,1.62,1.72,1.88,2.02,2.15};
        for(int i=0;i<n.length;i++){
            assert Math.abs(SoulScale.hp(5,n[i])-pools[i])<1e-8;
            assert Math.abs(SoulScale.attack(n[i])-atk[i])<1e-8;
        }
        assert SoulScale.hp(5,1,2.0)==1.0 && SoulScale.attack(1,2.0)==1.0;
        assert Math.abs(SoulScale.hp(5,2,1.5)-3.4)<1e-8;
        assert Math.abs(SoulScale.attack(2,1.5)-1.27)<1e-8;
        for(int j=0;j<7;j++)for(int i=2;i<=12;i++)assert SoulScale.hp(j,i)>SoulScale.hp(j,i-1);
        assert SoulScale.posture(2)==210&&SoulScale.posture(4)==480&&SoulScale.posture(12)==1600;
        assert SoulBudget.catchup(50,1)==1.75&&SoulBudget.catchup(50,50)==1;
        assert SoulBudget.points(150,1,2,1,1,2,true)==150;
        assert SoulBudget.points(150,1,0,0,0,0,false)==60;
        assert SoulBudget.points(150,0,0,0,0,10,true)==105;
        assert SoulBudget.points(150,0,0,0,0,16,true)==150;
        for(int pool:new int[]{40,80,150}){
            int best=0,paid=0;
            for(double dmg:new double[]{.2,.2,.1,.8,1,1.5,2,10}){
                int due=SoulBudget.points(pool,dmg,4,2,2,5,false);
                paid+=Math.max(0,due-best);best=Math.max(best,due);
                assert paid<=pool*.8;
            }
            assert paid==pool*.8;
        }
        System.out.println("7 ranks, 12 sizes, capped awards and retry, catch-up OK");
    }
}
