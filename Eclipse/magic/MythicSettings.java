package sol.magic;

import java.util.Properties;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MythicSettings extends Screen {
    static final String[] labels={"Aura nhân vật","Aura kiếm","Vệt chém","Va chạm","Nội tại","Chiêu Z","Rút / thu kiếm"};
    static final boolean[] on={true,true,true,true,true,true,true};
    static boolean hud=true,overlay=true,shield=true,targets=true;
    static int opacity=60,widthPercent=80;
    public static boolean camera(){return AwakenFilm.enabled;}
    private static final String[] extra={"HUD bảo kiếm","Chiều rộng HUD kiếm","Thanh khiên bạc","Dấu sét","Viền chiêu Z","Độ đậm viền","Mật độ hiệu ứng","Hiệu ứng người khác"};
    public static String title(int i){return i<7?labels[i]:extra[i-7];}
    public static String status(int i){
        return switch(i){
            case 8->widthPercent+"%";case 12->opacity+"%";case 13->density+"%";case 14->others+"%";
            default->(switch(i){case 7->hud;case 9->shield;case 10->targets;case 11->overlay;default->on[i];})?"Bật":"Tắt";
        };
    }
    public static void cycle(int i){
        switch(i){
            case 7->hud=!hud;case 8->widthPercent=widthPercent>=100?40:widthPercent+20;
            case 9->shield=!shield;case 10->targets=!targets;case 11->overlay=!overlay;
            case 12->opacity=(opacity+10)%110;case 13->density=(density+10)%110;
            case 14->others=(others+10)%110;default->on[i]=!on[i];
        }
        SpellMotion.saveOptions();
    }
    public static void defaults(int page){
        if(page==2){hud=shield=targets=overlay=true;widthPercent=80;opacity=60;if(!FxOptions.lowHealth())FxOptions.toggleLowHealth();}
        if(page==3){
            if(!camera())SpellMotion.change("camera");
            if(!SpellMotion.shaking())SpellMotion.change("shake");
            if(SpellMotion.reduced())SpellMotion.change("flash");
            if(!SpellMotion.zoomEnabled())SpellMotion.change("fov");
            FxOptions.chestFilm=FxOptions.bladeFilm=true;
            if(!FxOptions.victory())FxOptions.toggleVictory();
        }
        if(page==4){java.util.Arrays.fill(on,true);density=60;others=50;}
        SpellMotion.saveOptions();
    }
    static int density=60,others=50;
    private final Screen parent;
    public MythicSettings(Screen parent){super(Component.literal("Hiệu ứng Mythic"));this.parent=parent;}
    static int value(Properties p,String key,int fallback){
        try{return Math.clamp(Integer.parseInt(p.getProperty(key)),0,100);}
        catch(NumberFormatException e){return fallback;}
    }
    static void read(Properties p){
        for(int i=0;i<7;i++)on[i]=Boolean.parseBoolean(p.getProperty("mythic."+i,"true"));
        widthPercent=Math.max(40,value(p,"mythic.width",80));
        shield=Boolean.parseBoolean(p.getProperty("mythic.shield","true"));
        targets=Boolean.parseBoolean(p.getProperty("mythic.targets","true"));
        overlay=Boolean.parseBoolean(p.getProperty("mythic.overlay","true"));
        opacity=value(p,"mythic.opacity",60);
        hud=Boolean.parseBoolean(p.getProperty("mythic.hud","true"));
        density=value(p,"mythic.density",60);others=value(p,"mythic.others",50);
    }
    static void write(Properties p){
        for(int i=0;i<7;i++)p.setProperty("mythic."+i,""+on[i]);
        p.setProperty("mythic.width",""+widthPercent);
        p.setProperty("mythic.shield",""+shield);p.setProperty("mythic.targets",""+targets);
        p.setProperty("mythic.overlay",""+overlay);p.setProperty("mythic.opacity",""+opacity);
        p.setProperty("mythic.hud",""+hud);
        p.setProperty("mythic.density",""+density);p.setProperty("mythic.others",""+others);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override protected void init(){
        int w=Math.min(157,width/2-5),top=height/2-81;
        for(int i=0;i<10;i++){
            int j=i;
            String text=i<7?labels[i]+" · "+(on[i]?"Bật":"Tắt"):i==7?"Mật độ · "+density+"%":i==8?"Người khác · "+others+"%":
                new String[]{"Chung · Thấp","Chung · Tiêu chuẩn","Chung · Cinematic"}[SpellMotion.quality()];
            addRenderableWidget(Button.builder(Component.literal(text),b->{
                if(j<7)on[j]=!on[j];
                else if(j==7)density=(density+10)%110;
                else if(j==8)others=(others+10)%110;
                else FxOptions.preset((SpellMotion.quality()+1)%3);
                SpellMotion.saveOptions();rebuildWidgets();
            }).bounds(width/2+(i%2==0?-w-2:2),top+i/2*23,w,20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("HUD kiếm · "+(hud?"Bật":"Tắt")),b->{
            hud=!hud;SpellMotion.saveOptions();rebuildWidgets();
        }).bounds(width/2-w-2,top+119,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Viền Z · "+(overlay?"Bật":"Tắt")),b->{
            overlay=!overlay;SpellMotion.saveOptions();rebuildWidgets();
        }).bounds(width/2+2,top+119,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Độ đậm viền · "+opacity+"%"),b->{
            opacity=(opacity+10)%110;SpellMotion.saveOptions();rebuildWidgets();
        }).bounds(width/2-w-2,top+142,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Khiên bạc · "+(shield?"Bật":"Tắt")),b->{
            shield=!shield;SpellMotion.saveOptions();rebuildWidgets();
        }).bounds(width/2+2,top+142,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Dấu sét · "+(targets?"Bật":"Tắt")),b->{
            targets=!targets;SpellMotion.saveOptions();rebuildWidgets();
        }).bounds(width/2-w-2,top+165,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Quay lại"),b->onClose()).bounds(width/2+2,top+165,w,20).build());
    }
    @Override public void render(GuiGraphics g,int x,int y,float pt){
        super.render(g,x,y,pt);
        g.drawCenteredString(font,title,width/2,height/2-96,0xffefce89);
    }
}
