package sol;

public class CampaignXpTest {
    public static void main(String[] args){
        assert "Bubbleveil + 32 tên".equals(RewardTitle.label("/function sol:starter_bow"));
        assert "+75 XP RPG".equals(RewardTitle.label("/solreward 5100000000000011 75"));
        assert RewardTitle.label("/function sol:other")==null;
        int[] goal={6,11,16,22,28,34,40,47,50};
        int[] mobs={300,675,1050,1755,2295,2835,3375,4620,2205};
        int total=0;
        for(int i=0;i<9;i++){
            if(i<8){
                for(int k=1;k<10;k++) total+=CampaignXp.story("q"+(10*i+k));
            }else total+=CampaignXp.story("enter_sun")+1103;
            total+=mobs[i];
            int level=goal[i];
            assert total==25*(level-1)*(level+2):total;
            total+=CampaignXp.story("q"+(i==8?81:10*(i+1)));
        }
        assert total==65537;
        assert CampaignXp.story("q82")==0 && CampaignXp.story("side1")==0;
        int[] delta={-6,-5,-3,-2,2,3,5,6,10,11,15,16};
        double[] expected={125,110,110,100,100,80,80,50,50,25,25,10};
        for(int i=0;i<delta.length;i++)
            assert Math.abs(CampaignXp.mob(1,3,delta[i],false)-expected[i])<1e-8;
        assert Math.abs(CampaignXp.mob(3,2,-6,false)*CampaignXp.human(2)-121.5)<1e-8;
        assert CampaignXp.mob(1,3,0,true)==30;
        System.out.println("PASS: 9 chapters, 12 delta boundaries, human C2, spawner");
    }
}
