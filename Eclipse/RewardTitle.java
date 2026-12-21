package sol;

import java.util.regex.Pattern;

public final class RewardTitle {
    private static final Pattern XP=Pattern.compile("/?solreward\\s+[0-9a-fA-F]{16}\\s+([0-9]+)");
    private RewardTitle(){}
    public static String label(String command){
        if(command==null)return null;
        String text=command.strip();
        if(text.equals("/function sol:starter_bow")||text.equals("function sol:starter_bow"))
            return "Bubbleveil + 32 tên";
        var match=XP.matcher(text);
        return match.matches()?"+"+match.group(1)+" XP RPG":null;
    }
}
