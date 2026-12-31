package sol.magic;

import java.util.Properties;
import net.minecraft.client.Minecraft;

/** Client-only settings. Core silhouettes and gameplay indicators never use these switches. */
public final class FxOptions {
    private FxOptions(){}
    public static boolean chestFilm=true,bladeFilm=true;
    public static void film(boolean blade){
        if(blade)bladeFilm=!bladeFilm;else chestFilm=!chestFilm;
        SpellMotion.saveOptions();
    }
    private static boolean victory=true;
    public static boolean victory(){return victory;}
    public static void toggleVictory(){victory=!victory;SpellMotion.saveOptions();}
    private static boolean lowHealth=true;
    public static boolean lowHealth(){return lowHealth;}
    public static void toggleLowHealth(){
        lowHealth=!lowHealth;
        LowHealthHud.reset();
        SpellMotion.saveOptions();
    }
    public enum Layer {
        SELF("Bản thân"), TEAM("Đồng minh"), OTHER("Người khác"),
        TRAIL("Vệt"), SPARK("Hạt"), GLOW("Quầng sáng"), ECHO("Dư ảnh");
        final String title;
        int value=-1;
        Layer(String name){title=name;}
        boolean source(){return ordinal()<=OTHER.ordinal();}
        String key(){return "detail."+name().toLowerCase(java.util.Locale.ROOT);}
        int level(){return value<0?SpellMotion.quality():value;}
        public String label(){
            String t=sol.SolText.tr("solrpg.fx.layer."+name().toLowerCase(java.util.Locale.ROOT),title);
            String v=value<0?sol.SolText.tr("solrpg.fx.inherit","Chung"):source()?presetName(value):sol.SolText.tr("solrpg.fx.detail."+value,DETAIL[value]);
            return t+" · "+v;
        }
        public void cycle(){value=value==(source()?2:3)?-1:value+1;SpellMotion.saveOptions();}
        public boolean inherited(){return value<0;}
    }
    private static final String[] NAMES={"Nhẹ","Trung bình","Cao"};
    private static final String[] DETAIL={"Tắt","Nhẹ","Trung bình","Cao"};
    static void read(Properties props){
        MythicSettings.read(props);
        chestFilm=Boolean.parseBoolean(props.getProperty("chestFilm","true"));
        bladeFilm=Boolean.parseBoolean(props.getProperty("bladeFilm","true"));
        victory=Boolean.parseBoolean(props.getProperty("victory","true"));
        lowHealth=Boolean.parseBoolean(props.getProperty("lowHealth","true"));
        for(var opt:Layer.values()){
            try{opt.value=Math.clamp(Integer.parseInt(props.getProperty(opt.key(),"-1")),-1,opt.source()?2:3);}
            catch(NumberFormatException ex){opt.value=-1;}
        }
    }
    static void write(Properties props){
        MythicSettings.write(props);
        props.setProperty("chestFilm",""+chestFilm);
        props.setProperty("bladeFilm",""+bladeFilm);
        props.setProperty("victory",Boolean.toString(victory));
        props.setProperty("lowHealth",Boolean.toString(lowHealth));
        for(var opt:Layer.values())props.setProperty(opt.key(),String.valueOf(opt.value));
    }
    static int source(int id){
        var mc=Minecraft.getInstance();
        if(id<0||mc.player==null||mc.level==null)return SpellMotion.quality();
        if(id==mc.player.getId())return Layer.SELF.level();
        var e=mc.level.getEntity(id);
        int requested=e!=null&&mc.player.isAlliedTo(e)?Layer.TEAM.level():Layer.OTHER.level();
        return Math.min(requested,Math.max(0,Layer.SELF.level()-1));
    }
    static int detail(Layer option,int source){
        return option.value<0?source+1:Math.min(source+1,option.value);
    }
    public static String presetName(int i){return sol.SolText.tr("solrpg.fx.preset."+i,NAMES[i]);}
    public static void preset(int i){SpellMotion.change(new String[]{"low","standard","cinematic"}[i]);}
    public static void clearOverrides(){
        for(var opt:Layer.values())opt.value=-1;
        SpellMotion.saveOptions();
    }
}
