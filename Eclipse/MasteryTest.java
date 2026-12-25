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
        System.out.println("MasteryTest passed");
    }
}
