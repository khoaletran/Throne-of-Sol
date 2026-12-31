package sol;

import java.util.*;
import sol.magic.*;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.item.Items;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import static sol.Choice.*;

/** Shared by both character menus, including clients without Epic Fight. */
abstract class ShortcutPanel extends Panel {
    private record Entry(String id, String action) {}
    private record Group(String title, Entry... entries) {}
    private static final List<Group> GROUPS = List.of(
        new Group("solrpg.keys.grp.char",
            new Entry("Bảng nhân vật", "solrpg.keys.open_panel"),
            new Entry("key.solrpg.cast", "solrpg.keys.cast"),
            new Entry("key.solrpg.wheel", "solrpg.keys.wheel_tap"),
            new Entry("key.solrpg.wheel", "solrpg.keys.wheel_hold"),
            new Entry("key.ftbquests.quests", "solrpg.keys.quests"),
            new Entry("gui.xaero_open_map", "solrpg.keys.world_map"),
            new Entry("key.sophisticatedbackpacks.open_backpack", "solrpg.keys.backpack"),
            new Entry("accessories.key.open_accessories_screen", "solrpg.keys.accessories"),
            new Entry("key.travelers_lantern.toggle", "solrpg.keys.lantern"),
            new Entry("key.playerlist", "solrpg.keys.playerlist")),
        new Group("solrpg.keys.grp.combat",
            new Entry("key.epicfight.switch_mode", "solrpg.keys.ef_mode"),
            new Entry("key.epicfight.attack", "solrpg.keys.attack"),
            new Entry("key.epicfight.guard", "solrpg.keys.guard"),
            new Entry("key.epicfight.dodge", "solrpg.keys.dodge"),
            new Entry("key.epicfight.lock_on", "solrpg.keys.lock_on"),
            new Entry("key.epicfight.weapon_innate_skill", "solrpg.keys.innate"),
            new Entry("key.solrpg.weapon_skill", "solrpg.keys.weapon_skill"),
            new Entry("key.combat_evolution.execution", "solrpg.keys.execute"),
            new Entry("key.simplyswords.mainhand_ability", "solrpg.keys.simplyswords"),
            new Entry("key.cataclysm.ability", "solrpg.keys.cataclysm")),
        new Group("solrpg.keys.grp.mounts",
            new Entry("key.dragon_strike", "solrpg.keys.dragon_strike"),
            new Entry("key.dragon_fireAttack", "solrpg.keys.dragon_fire"),
            new Entry("key.dragon_down", "solrpg.keys.dragon_down"),
            new Entry("key.dragon_change_view", "solrpg.keys.dragon_view")),
        new Group("solrpg.keys.grp.util",
            new Entry("fdlib.key.end_cutscene", "solrpg.keys.skip_cutscene"),
            new Entry("key.togglePerspective", "solrpg.keys.perspective"),
            new Entry("iris.keybind.shaderPackSelection", "solrpg.keys.shader_select"),
            new Entry("iris.keybind.toggleShaders", "solrpg.keys.shader_toggle"),
            new Entry("key.jei.focusSearch", "solrpg.keys.jei_search"),
            new Entry("key.screenshot", "solrpg.keys.screenshot"))
    );

    private final Map<String,KeyMapping> bindings = new HashMap<>();
    private int section=-1,offset,total;
    private long opened;
    private static final String[] NAMES={"Đồ họa","Hiệu ứng","Giao diện","Cinematic","Bảo kiếm","Điều khiển"};
    private static final String[] DESC={"Shader và video","Kỹ năng và VFX","HUD và cảnh báo","Phim và camera","Aura và chiêu Z","Phím tắt"};
    private static final String[] ICON={"graphics","effects","interface","cinematic","mythic","controls"};
    private static final net.minecraft.world.item.Item[] FALLBACK={
        Items.AMETHYST_SHARD,Items.END_CRYSTAL,Items.COMPASS,Items.ENDER_EYE,Items.GOLDEN_SWORD,Items.REPEATER};
    private void openSettings(int id){
        offset=0;section=id;opened=System.nanoTime();
        showGroup(id==5?0:-1);
    }
    private void card(int i){
        int x=161+i%2*151,y=64+i/2*64;
        var icon=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("solrpg","textures/gui/menu_k/icons/"+ICON[i]+".png");
        boolean asset=minecraft.getResourceManager().getResource(icon).isPresent();
        var stack=FALLBACK[i].getDefaultInstance();
        addRenderableWidget(new Button(x,y,146,57,Component.literal(NAMES[i]),b->openSettings(i),m->m.get()){
            double hover;
            long last=System.nanoTime();
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float pt){
                long now=System.nanoTime();
                hover=Math.clamp(hover+(isHoveredOrFocused()?1:-1)*(now-last)/120000000.,0,1);last=now;
                int border=0xff000000|((137+(int)(92*hover))<<16)|((99+(int)(84*hover))<<8)|(54+(int)(47*hover));
                cut(g,x,y,146,57,border);cut(g,x+1,y+1,144,55,hover>.5?0xff33271b:0xff251e18);
                int dx=(int)(4*Math.max(0,1-(now-opened)/180000000.));
                if(asset)g.blit(icon,x+9,y+16,24,24,0f,0f,64,64,64,64);
                else g.renderItem(stack,x+13,y+20);
                label(g,x+40+dx,y+15,NAMES[i],hover>.4?JADE:GOLD);
                label(g,x+40+dx,y+32,DESC[i],MUTED);
            }
        });
    }
    private record Row(String name,String value,boolean lit,Runnable run){}
    private final List<Row> rows=new ArrayList<>();
    private void toggle(String name,boolean value,Runnable run){
        rows.add(new Row(name,value?"Bật":"Tắt",value,run));
    }
    private void options(){
        rows.clear();
        switch(section){
            case 0->{
                rows.add(new Row("Photon 1.4","Shader >",false,()->shaderOpen=true));
                rows.add(new Row("Đồ họa Minecraft","Video >",false,()->minecraft.setScreen(
                    new net.minecraft.client.gui.screens.options.VideoSettingsScreen(this,minecraft,minecraft.options))));
            }
            case 1->{
                rows.add(new Row("Chất lượng kỹ năng",FxOptions.presetName(SpellMotion.quality()),true,()->FxOptions.preset((SpellMotion.quality()+1)%3)));
                rows.add(new Row("Nguồn và lớp hiệu ứng","Chi tiết >",false,()->fxOpen=true));
                rows.add(new Row("Tùy chỉnh từng lớp","Đặt lại",false,FxOptions::clearOverrides));
            }
            case 2->{
                toggle("Cảnh báo máu thấp",FxOptions.lowHealth(),FxOptions::toggleLowHealth);
                setting(7);setting(8);setting(9);setting(10);setting(11);setting(12);
            }
            case 3->{
                toggle("Camera thức tỉnh",MythicSettings.camera(),()->SpellMotion.change("camera"));
                toggle("Mở rương",FxOptions.chestFilm,()->FxOptions.film(false));
                toggle("Nhận bảo kiếm",FxOptions.bladeFilm,()->FxOptions.film(true));
                toggle("Tổng kết chiến thắng",FxOptions.victory(),FxOptions::toggleVictory);
                toggle("Rung camera",SpellMotion.shaking(),()->SpellMotion.change("shake"));
                toggle("Giảm chớp sáng",SpellMotion.reduced(),()->SpellMotion.change("flash"));
                toggle("Thay đổi góc nhìn",SpellMotion.zoomEnabled(),()->SpellMotion.change("fov"));
            }
            case 4->{
                for(int j=0;j<7;j++)setting(j);
                setting(13);setting(14);
                rows.add(new Row("Hiệu ứng tám kiếm","Xem thử",false,()->{onClose();MythicFx.preview(-1);}));
            }
        }
        total=rows.size();
        offset=Math.clamp(offset,0,Math.max(0,total-6));
        super.button(370,36,88,18,"‹ Cài đặt",false,true,()->openSettings(-1));
        for(int i=0;i<6&&i+offset<total;i++){
            Row r=rows.get(i+offset);
            super.button(351,68+31*i,99,20,r.value,r.lit,true,()->{r.run.run();if(minecraft.screen==this)rebuildWidgets();});
        }
        if(total>6){
            super.button(356,263,46,18,"▲",false,offset>0,()->scroll(-1));
            super.button(406,263,46,18,"▼",false,offset<total-6,()->scroll(1));
        }
        if(section>=2)super.button(161,263,95,18,"Mặc định",false,true,()->{
            MythicSettings.defaults(section);rebuildWidgets();
        });
    }
    private void setting(int id){
        String v=MythicSettings.status(id);
        rows.add(new Row(MythicSettings.title(id),v,!v.equals("Tắt"),()->MythicSettings.cycle(id)));
    }
    private void scroll(int delta){offset=Math.clamp(offset+delta,0,Math.max(0,total-6));rebuildWidgets();}
    @Override public boolean mouseScrolled(double x,double y,double h,double v){
        if(tab==5&&section>=0&&section<5&&!fxOpen&&!shaderOpen&&total>6&&ux(x)>=158&&uy(y)>=57&&uy(y)<260){
            scroll(v<0?1:-1);return true;
        }
        return super.mouseScrolled(x,y,h,v);
    }
    private int group = -1;

    ShortcutPanel(int tab) { super(tab); }

    private void showGroup(int index) {
        group = index;
        rebuildWidgets();
    }

    @Override void button(int x,int y,int w,int h,String title,boolean lit,boolean active,Runnable action) {
        // Keep the profile and tab buttons, replacing only the settings controls.
        if (!shaderOpen&&!fxOpen && tab == 5 && x >= 158 && y >= 34) return;
        super.button(x,y,w,h,title,lit,active,action);
    }

    @Override protected void init() {
        if (tab != 5) section=group=-1;
        super.init();
        if (state == null || tab != 5 || shaderOpen || fxOpen) return;
        if(section<0){
            for(int i=0;i<6;i++)card(i);
            super.button(161,262,296,19,"Nhật ký khám phá  >",false,true,()->{send("ritual");onClose();});
            return;
        }
        if(group<0){options();return;}
        bindings.clear();
        for (KeyMapping mapping : minecraft.options.keyMappings)
            bindings.put(mapping.getName(),mapping);
        super.button(371,35,88,17,SolText.tr("solrpg.keys.btn_back","< Cài đặt"),false,true,()->openSettings(-1));
        for (int i=0;i<GROUPS.size();i++) {
            int index=i;
            super.button(161+i*75,57,73,18,SolText.tr(GROUPS.get(i).title(),GROUPS.get(i).title()),group==i,true,()->showGroup(index));
        }
        super.button(369,265,90,19,SolText.tr("solrpg.keys.btn_rebind","Đổi phím"),false,true,
            ()->minecraft.setScreen(new KeyBindsScreen(this,minecraft.options)));
    }

    @Override void settingsPage(GuiGraphics g) {
        if(shaderOpen){super.settingsPage(g);return;}
        if(section<0){line(g,43,"CÀI ĐẶT");return;}
        if(group<0){
            label(g,164,41,NAMES[section].toUpperCase(Locale.ROOT),GOLD);
            for(int i=0;i<6&&offset+i<total;i++){
                label(g,164,74+i*31,rows.get(offset+i).name,PALE);
                g.fill(164,92+i*31,450,93+i*31,0xff433221);
            }
            if(total>6){
                g.fill(455,66,457,252,LINE);
                int y=66+186*offset/total;
                g.fill(455,y,457,y+1116/total,JADE);
            }
            return;
        }
        label(g,163,40,SolText.tr("solrpg.keys.header","HƯỚNG DẪN PHÍM TẮT"),GOLD);
        int y=81;
        for (Entry entry : GROUPS.get(group).entries()) {
            KeyMapping mapping=bindings.get(entry.id());
            if (mapping==null) continue;
            g.fill(162,y,460,y+16,0xff29231e);
            String act=SolText.tr(entry.action(),entry.action());
            label(g,167,y+4,act,PALE);
            String keyName=mapping.isUnbound() ? SolText.tr("solrpg.keys.unbound","Chưa gán") : mapping.getTranslatedKeyMessage().getString();
            int room=280-font.width(act);
            float scale=Math.min(1f,room/(float)Math.max(1,font.width(keyName)));
            g.pose().pushPose();
            g.pose().translate(454,y+8,0);
            g.pose().scale(scale,scale,1);
            right(g,0,-4,keyName,mapping.isUnbound()?MUTED:JADE);
            g.pose().popPose();
            y+=18;
        }
        if (y==81) center(g,310,154,SolText.tr("solrpg.keys.empty","Không có thao tác trong nhóm này."),MUTED);
        label(g,163,270,SolText.tr("solrpg.keys.hint","Xem và đổi tất cả phím trong game."),MUTED);
    }

    @Override public boolean keyPressed(int code,int scan,int mods) {
        if (tab==5&&(section>=0||shaderOpen||fxOpen) && code==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            if(shaderOpen||fxOpen){shaderOpen=fxOpen=false;rebuildWidgets();}else openSettings(-1);
            return true;
        }
        return super.keyPressed(code,scan,mods);
    }
}
