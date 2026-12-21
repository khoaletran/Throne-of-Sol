package sol;
import java.util.*;
public class RaceFormsTest {
    public static void main(String[] args) {
        var map = new HashMap<UUID,int[]>();
        var id = UUID.randomUUID();
        String prefix = "@form|" + id + "|";
        for (int r=1; r<=9; r++) for (int t=1; t<=3; t++) {
            for (String invalid : List.of("0|1","0|0","1|0","-1|2","10|2","3|4","1","x|3")) {
                RaceForms.receive(map,prefix+invalid);
                assert !map.containsKey(id);
                RaceForms.receive(map,prefix+r+"|"+t);
                assert Arrays.equals(RaceForms.visible(map.get(id)),new int[]{r,t});
            }
        }
        assert RaceForms.visible(null)==null && RaceForms.visible(new int[]{0,1})==null;
        assert RaceForms.visible(new int[]{1})==null;
        RaceForms.receive(map,"@form|invalid|0|1");
        assert map.size()==1;
        System.out.println("PASS: remote join, reset, malformed sync, recovery and 27 race forms");
    }
}
