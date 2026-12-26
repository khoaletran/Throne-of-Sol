package sol.magic;

import java.util.Set;

public final class MasteryTest {
    private static void check(int actual,int expected){
        if(actual!=expected)throw new AssertionError(actual+" != "+expected);
    }
    public static void main(String[] args){
        for(int i=0;i<=8;i++){
            check(Mastery.killXp(Set.of("keeper"+i,"sol_chief","sol_keeper"),false,true),150);
            check(Mastery.killXp(Set.of("keyboss"+i),false,false),40);
            if(i<8)check(Mastery.killXp(Set.of("warden"+i,"sol_chief"),false,true),80);
        }
        check(Mastery.killXp(Set.of("sol_keeper"),false,false),80);
        check(Mastery.killXp(Set.of("sol_chief"),true,false),40);
        check(Mastery.killXp(Set.of(),false,true),40);
        check(Mastery.killXp(Set.of(),true,false),5);
        check(Mastery.killXp(Set.of("sol_trainer"),true,true),0);
        check(Mastery.killXp(Set.of("court1","seal0"),false,false),0);
        for(String slug:new String[]{"nhay_buoc","dau_neo"})check(Mastery.castXp(slug),1);
        check(Mastery.castXp("dot_kich_khe"),0);
        for(String slug:new String[]{"cu_hoa","dai_hinh","chup_troi","su_hoa","quay_ve","khai_kiem"})check(Mastery.castXp(slug),0);
        check(Mastery.castXp("vo_go"),0);
        check(Mastery.castXp("phong_bo"),0);
        check(Mastery.start(5),75);
        check(Mastery.start(50),2155);
        for(int old=0;old<=500;old++){
            int xp=Mastery.migrate(old),level=Mastery.level(xp);
            check(level,old/10);
            check(xp-Mastery.start(level),old%10*Mastery.cost(level)/10);
        }
        // Natural mob-tier & delta scaling checks
        if(Mastery.masteryFactor(0,7,false)!=1.25)throw new AssertionError("underlevel normal");
        if(Mastery.masteryFactor(3,3,false)!=1.0)throw new AssertionError("on-tier normal");
        if(Mastery.masteryFactor(7,3,false)!=0.5)throw new AssertionError("+4 normal");
        if(Mastery.masteryFactor(9,3,false)!=0.2)throw new AssertionError("+6 normal");
        if(Mastery.masteryFactor(10,3,false)!=0.0)throw new AssertionError("+7 normal zero");
        if(Mastery.masteryFactor(20,3,true)!=0.5)throw new AssertionError("boss floor 0.5");
        if(Math.abs(Mastery.scaledKillXpExact(5,0,3,3,false)-4.0)>1e-6)throw new AssertionError("mercury base");
        if(Math.abs(Mastery.scaledKillXpExact(5,0,3,10,false)-0.0)>1e-6)throw new AssertionError("mercury farm stop");
        if(Math.abs(Mastery.scaledKillXpExact(5,4,23,23,false)-14.0)>1e-6)throw new AssertionError("saturn base");
        if(Math.abs(Mastery.scaledKillXpExact(150,0,3,20,true)-75.0)>1e-6)throw new AssertionError("keeper boss floor");
        System.out.println("MasteryTest passed");
    }
}
