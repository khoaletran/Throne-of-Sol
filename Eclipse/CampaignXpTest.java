package sol;

public class CampaignXpTest {
    public static void main(String[] args){
        assert "Cung + 64 mũi tên".equals(RewardTitle.label("/function sol:starter_bow"));
        assert "+75 XP RPG".equals(RewardTitle.label("/solreward 5100000000000011 75"));
        assert RewardTitle.label("/function sol:other")==null;
        int[] goal={6,11,16,22,28,34,40,47,50};
        SoulBudget.configure();
        int total=0;
        for(int i=0;i<9;i++){
            if(i<8){
                for(int k=1;k<10;k++) total+=CampaignXp.story("q"+(10*i+k));
            }else total+=CampaignXp.story("enter_sun")+1103;
            int award=CampaignXp.story("q"+(i==8?81:10*(i+1)));
            assert award==Math.round(SoulBudget.chapter(i)*.2);
            int combatAndExploration=SoulBudget.chapter(i)-award-(i==8?1295:CampaignXp.MAIN[i]+CampaignXp.GUARD[i]);
            assert combatAndExploration>0;
            total+=combatAndExploration+award;
            int level=goal[i];
            assert total==45*(level-1)*level/2:total;
            System.out.println("Chapter "+(i+1)+" level "+level+" cumulative XP "+total+" combat/exploration "+combatAndExploration);
        }
        assert total==55125;
        assert CampaignXp.story("q82")==0 && CampaignXp.story("side1")==0;
        int[] delta={-6,-5,-3,-2,2,3,4,5,6,7,8,9,15};
        double[] expected={125,110,110,100,100,60,60,25,25,10,10,0,0};
        for(int i=0;i<delta.length;i++)
            assert Math.abs(CampaignXp.mob(1,3,delta[i],false)-expected[i])<1e-8;
        assert Math.abs(CampaignXp.mob(3,2,-6,false)*CampaignXp.human(2)-121.5)<1e-8;
        assert CampaignXp.mob(1,3,0,true)==30;
        assert Math.abs(CampaignXp.externalBoss(-1,3,0,false)-600.0)<1e-8;
        assert Math.abs(CampaignXp.externalBoss(-1,3,20,false)-300.0)<1e-8;
        assert Math.abs(CampaignXp.externalBoss(-1,4,0,false)-950.0)<1e-8;
        assert Math.abs(CampaignXp.externalBoss(7,4,0,false)-1008.0)<1e-8;
        assert Math.abs(CampaignXp.externalBoss(0,1,0,true)-45.0)<1e-8;
        double xp10=CampaignXp.mobForPlayer(-1,1,0,10,false);
        double xp20=CampaignXp.mobForPlayer(-1,1,0,20,false);
        double xp30=CampaignXp.mobForPlayer(-1,1,0,30,false);
        double xp40=CampaignXp.mobForPlayer(-1,1,0,40,false);
        double xp50=CampaignXp.mobForPlayer(-1,1,0,50,false);
        assert xp10>0 && xp20>0 && xp30>0 && xp40>0 && xp50>0;
        assert CampaignXp.mobForPlayer(5,35,0,20,false)>CampaignXp.mobForPlayer(-1,1,0,20,false)*2.5;
        assert CampaignXp.mobForPlayer(-1,1,0,20,false)<CampaignXp.mobForPlayer(3,17,0,20,false)*0.5;
        assert CampaignXp.externalBossForPlayer(2,12,2,40,false)>CampaignXp.externalBoss(2,2,28,false);
        assert Math.abs(CampaignXp.coopMobXpShare(1)-1.0)<1e-8;
        assert Math.abs(CampaignXp.coopMobXpShare(2)-0.75)<1e-8;
        assert Math.abs(CampaignXp.coopMobXpShare(4)-0.5625)<1e-8;
        for(int n=2;n<=12;n++){
            assert CampaignXp.coopMobXpShare(n)<=CampaignXp.coopMobXpShare(n-1);
            assert n*CampaignXp.coopMobXpShare(n)>(n-1)*CampaignXp.coopMobXpShare(n-1);
        }
        assert Math.abs(CampaignXp.coopMobXpShare(20)-0.35)<1e-8;
        System.out.println("PASS: 9 chapters, 12 delta boundaries, human C2, spawner, low-zone damp, co-op XP share");
    }
}
