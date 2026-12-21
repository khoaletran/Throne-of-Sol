package sol;
import sol.magic.SpellMotion;
import sol.magic.SolMagicClientState;
import sol.magic.SolMagicNet;
import sol.magic.SolMagicRegistry;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.network.PacketDistributor;
import static sol.Choice.*;

import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public class Panel extends Screen {
    static int[] state;
    static final String[] names = Sol.names;
    static final String[] shortNames = {
        "", "Người", "Điểu", "Lùn", "Băng", "Thạch", "Triều", "T.Linh", "Ác Quỷ", "Long"
    };
    static final String[] archetypes = {
        "",
        "Cảm hứng: Himmel / Aragorn • Ý chí Quang Miện",
        "Cảm hứng: Flügel / Hawks • Chúa tể tầng gió",
        "Cảm hứng: Gimli / Senshi • Phường đúc Bát Chung",
        "Cảm hứng: Esdeath / Yuki-onna • Hàn băng cực dạ",
        "Cảm hứng: Golem Cổ / Armored Titan • Pháo đài đá",
        "Cảm hứng: Jinbe / Zora • Bá chủ vực thẳm",
        "Cảm hứng: Frieren / Legolas • Tai dài & Ma đạo",
        "Cảm hứng: Diablo / Rin • Hắc viêm & Hút máu",
        "Cảm hứng: Veldora / Natsu • Long Nộ & Long Tức"
    };
    static final String[][] tierTitles = Sol.tierTitles;
    static final String[][] tierTraits = {
        {"", "", ""},
        {"+2 HP và Stamina, +5% XP, hồi Mana -5%", "+4 HP và Stamina, +8% XP, hồi Mana -5%", "+6 HP và Stamina, +10% XP, hồi Mana -5%, Ý Chí Quang Miện"},
        {"-4 HP, chạy +8%, giảm rơi 25%, cúi để lướt", "-3 HP, chạy +14%, giảm rơi 50%", "-2 HP, chạy +18%, giảm rơi 65%, Thuận Phong"},
        {"+1,6 cận chiến, +1 giáp, đỡ -10%, Mana -15%", "+2,8 cận chiến, +2 giáp, đỡ -18%, Mana -15%", "+4 cận chiến, +3 giáp, đỡ -25%, Bền Bỉ Phường Đúc"},
        {"+2 giáp, kháng băng 30%, lửa +35%", "+3 giáp, kháng băng 45%, lửa +25%, 2 đòn làm chậm", "+4 giáp, kháng băng 60%, lửa +20%, Hàn Sương"},
        {"+3 HP, +2 giáp, kháng đẩy 25%, chạy -8%", "+6 HP, +4 giáp, kháng đẩy 40%, chạy -7%", "+9 HP, +6 giáp, kháng đẩy 60%, chạy -6%, Bức Tường Bazan"},
        {"+2 HP, bơi +40%, thở nước, lửa +20%", "+3 HP, bơi +70%, thở nước, lửa +20%", "+4 HP, bơi +100%, lửa +20%, Hồi Triều"},
        {"-4 HP, Mana +15%, cung +1,2, Ma lực +4%", "-4 HP, Mana +22%, cung +2,4, Ma lực +7%", "-4 HP, Mana +30%, cung +3,6, Ma lực +10%, Mạch Rừng Cổ"},
        {"-6 HP, hút máu 5%, kháng lửa 35%, nắng -2 giáp", "-6 HP, hút máu 8%, kháng lửa 55%, nắng -2 giáp", "-6 HP, hút máu 10%, kháng lửa 75%, Khát Máu Nhật Thực"},
        {"+2 HP, đại kiếm +2, kháng lửa 15%, đói +20%", "+4 HP, đại kiếm +4, kháng lửa 30%, đói +20%", "+6 HP, đại kiếm +6, kháng lửa 45%, Huyết Mạch Cổ Long"}
    };
    static KeyMapping key;
    static boolean compact, cameraInit;
    static final int W=476,H=300;
    static final Map<UUID,int[]> forms=new HashMap<>();
    static String[] team={};
    int tab,inspectTier,skill=-1,page,epoch=-1;
    int[] draft=new int[Sol.slots.length];
    float zoom,rotation=-16;
    int left,top;
    boolean dragging,hideArmor,confirm;
    Panel(int tab){super(Component.literal("Hồ Sơ Tro Tàn"));this.tab=tab;}
    static int tierOf(int[] st, int r) {
        if (st == null || r < 1 || r > 9) return 1;
        int idx = r <= 6 ? 21 + r : 31 + (r - 6);
        return idx < st.length ? Math.clamp(st[idx], 1, 3) : 1;
    }

    static void install(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent e) -> {
            key = new KeyMapping("Bảng nhân vật", 75, "Thái Dương");
            e.register(key);
            e.register(EclipseHud.wheel);
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event)->{
            Screen parent=event.getScreen();
            if(!(parent instanceof net.minecraft.client.gui.screens.options.OptionsScreen)
                    ||!net.neoforged.fml.ModList.get().isLoaded("iris"))return;
            for(int y=5;y+20<=parent.height;y+=22){
                int x=parent.width-76;
                boolean free=true;
                for(var child:event.getListenersList()){
                    if(child instanceof net.minecraft.client.gui.components.AbstractWidget w && w.visible
                        && w.getRight()>x && w.getX()<x+70 && w.getBottom()>y && w.getY()<y+20){
                        free=false;break;
                    }
                }
                if(!free)continue;
                event.addListener(Button.builder(Component.literal("Shader"),b->{
                    try{
                        var screen=Class.forName("net.irisshaders.iris.gui.screen.ShaderPackScreen");
                        Minecraft.getInstance().setScreen((Screen)screen.getConstructor(Screen.class).newInstance(parent));
                    }catch(ReflectiveOperationException ex){
                        b.setMessage(Component.literal("Lỗi Iris"));
                        System.err.println("Iris shader screen: "+ex);
                    }
                }).bounds(x,y,70,20).build());
                break;
            }
        });
        LocalWeather.install();
        RaceVisualLayer.register(bus);
        if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) {
            EpicFightCompat.installClientScaleHook();
        }
        NeoForge.EVENT_BUS.addListener(EclipseHud::key);
        NeoForge.EVENT_BUS.addListener(Panel::client);
        NeoForge.EVENT_BUS.addListener(Panel::hide);
        NeoForge.EVENT_BUS.addListener(Panel::hud);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,EclipseHud::beginBars);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,EclipseHud::endBars);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, EclipseHud::nativeBar);
        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Pre e)->EclipseHud.nativeNames.clear());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e)->EclipseHud.encounters.clear());
        NeoForge.EVENT_BUS.addListener(NpcScreen::project);
    }

    static String[] arrival;
    static long arrivalTime;
    static void accept(String data) {
        if(data.startsWith("@encounter|")){EclipseHud.track(data.split("[|]"));return;}
        if(data.startsWith("@arrival|")){arrival=data.split("[|]");arrivalTime=net.minecraft.Util.getMillis();return;}
        if(data.startsWith("@ritual|")){Minecraft.getInstance().setScreen(new Tablet(data.split("[|]")));return;}
        if (data.startsWith("!")) { Choice.receive(data); return; }
        if(data.startsWith("@pin|")){NpcScreen.receivePin(data);return;}
        if (data.startsWith("@npc|")) { NpcScreen.receive(data); return; }
        if(data.startsWith("@form|")){
            RaceForms.receive(forms, data);return;
        }
        if(data.startsWith("@team|")){team=data.split("[|]");if(Minecraft.getInstance().screen instanceof Panel h&&h.tab==4)h.rebuildWidgets();return;}
        int[] next = Arrays.stream(data.substring(1, data.length() - 1).split(", ")).mapToInt(Integer::parseInt).toArray();
        state = next;
        var m = Minecraft.getInstance();
        if (m.screen instanceof Choice c && c.races && next[1] != c.original) {
            m.setScreen(c.original == 0 ? null : new Panel(1));
        } else if (m.screen instanceof Panel p) p.rebuildWidgets();
    }

    static void resolvePanelKey(Minecraft m) {
        var shift=net.neoforged.neoforge.client.settings.KeyModifier.SHIFT;
        var none=net.neoforged.neoforge.client.settings.KeyModifier.NONE;
        if(!"key.keyboard.k".equals(key.saveString()) ||
            ((net.neoforged.neoforge.client.extensions.IKeyMappingExtension)(Object)key).getKeyModifier()!=none) return;
        for(var other:m.options.keyMappings) {
            if(!other.getName().equals("key.cinematicdialogue.open_panel") || !key.saveString().equals(other.saveString())) continue;
            var ext=(net.neoforged.neoforge.client.extensions.IKeyMappingExtension)(Object)other;
            if(ext.getKeyModifier()==none){
                ext.setKeyModifierAndCode(shift,com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard.k"));
                KeyMapping.resetMapping();
            }
            return;
        }
    }

    static void client(ClientTickEvent.Post e) {
        EclipseHud.input(Minecraft.getInstance());
        var m = Minecraft.getInstance();
        if (m.player == null) { Choice.pending = false; Choice.selected = -1; state = null; NpcScreen.pin=null; forms.clear();team=new String[0]; cameraInit = false; return; }
        if (!cameraInit) { resolvePanelKey(m); cameraInit = true; m.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); }
        if (Choice.pending && m.screen == null) { Choice.pending=false; m.setScreen(new Choice()); return; }
        if (state == null || (Choice.selected <= 0 && state[1]==0) || !m.player.isAlive()) return;
        if (m.screen == null) {
            if (state[1] == 0) m.setScreen(new Choice(0));
            else if (key.consumeClick()) m.setScreen(new Panel(0));

        }
    }

    static void hide(RenderGuiLayerEvent.Pre e) {
        if (state != null && (e.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) || e.getName().equals(VanillaGuiLayers.FOOD_LEVEL) || e.getName().equals(VanillaGuiLayers.ARMOR_LEVEL)))
            e.setCanceled(true);
    }

    static void hud(RenderGuiEvent.Post e) {
        var m = Minecraft.getInstance(); var p = m.player;
        if(p!=null&&!m.options.hideGui&&m.screen==null&&!p.isSpectator())EclipseHud.boss(e.getGuiGraphics(),m);
        if(p!=null&&!m.options.hideGui&&arrival!=null){
            long dt=net.minecraft.Util.getMillis()-arrivalTime;
            if(dt>=4000)arrival=null;
            else {
                var gui=e.getGuiGraphics();
                int x=gui.guiWidth()/2,y=gui.guiHeight()/2-15;
                int alpha=(int)(255*Math.min(1,Math.min(dt/500.,(4000-dt)/1000.)));
                int gold=(alpha<<24)|0xf2c771;
                if(alpha>4){
                    int w=Math.min(x-6,207);
                    gui.fill(x-w,y-32,x+w,y+32,((alpha*4/5)<<24)|0x140f16);
                    for(int k:new int[]{-30,29})gui.fill(x-w+5,y+k,x+w-5,y+k+1,gold);
                    gui.drawCenteredString(m.font,"◆  "+arrival[1]+"  ◆",x,y-23,gold);
                    float scale=Math.min(2f,(2*w-12f)/Math.max(1,m.font.width(arrival[2])));
                    gui.pose().pushPose();gui.pose().translate(x,y-9,0);gui.pose().scale(scale,scale,1);
                    gui.drawCenteredString(m.font,arrival[2],0,0,(alpha<<24)|0xffedd0);
                    gui.pose().popPose();
                    gui.drawCenteredString(m.font,arrival[3],x,y+15,gold);
                }
            }
        }
        if (p == null || state == null || state[1] == 0 || m.options.hideGui || p.isSpectator() || m.screen != null) return;
        var g = e.getGuiGraphics();
        EclipseHud.render(g, m, state[4], compact);
        NpcScreen.track(g,state[0]);
        int r = state[1];
        String detail = names[r]+" C"+tierOf(state,r);
        g.pose().pushPose();
        if(compact || g.guiWidth()<430 || g.guiHeight()<275)g.pose().scale(.75f,.75f,1);
        EclipseHud.cut(g,6,59,m.font.width(detail)+8,13,0xdb17151b);
        g.drawString(m.font,detail,10,62,GOLD);
        g.pose().popPose();

    }

    void press(int k) { NpcScreen.send(200 + ((state[12] + 1) * 100 + k)); }
    static final String[] tabs={"Chỉ số","Chủng tộc","Kỹ năng","Nội tại","Tổ đội","Cài đặt"};
    boolean shaderOpen;
    Photon photon;
    static final String[] labels={"Máu","Công","Sức bền","Mana","Ma lực"};
    static final int[] colors={0xff79cf83,0xffff9967,0xffb1c4d0,0xff69aaff,0xff66dada,0xffdc9aff};
    static final int[][] icons={{54,127,127,127,62,28,8},{3,7,14,92,56,52,64},{127,127,119,119,54,28,8},{8,8,28,62,62,62,28},{8,28,8,107,8,28,8},{8,12,45,103,119,62,28}};
    int r(){return state[1];}
    int tier(){return tierOf(state,r());}
    int used(){return Arrays.stream(draft).sum();}
    int value(int i){return state[Sol.slots[i]]+draft[i];}
    int limit(int i){return Sol.cap(i,state[38]);}
    void send(String raw){PacketDistributor.sendToServer(new Sol.Train(raw));}
    void edit(int i,int direction){
        int count=hasControlDown()?Integer.MAX_VALUE:hasShiftDown()?5:1;
        draft[i]+=direction>0?Math.min(count,Math.min(state[5]-used(),limit(i)-value(i))):-Math.min(count,draft[i]);
        confirm=false;rebuildWidgets();
    }
    void button(int x,int y,int w,int h,String title,boolean lit,boolean enabled,Runnable action){
        Button b=new Button(x,y,w,h,Component.literal(title),btn->action.run(),message->message.get()){
            protected void renderWidget(GuiGraphics g,int mx,int my,float t){
                boolean hot=active&&isHoveredOrFocused();
                cut(g,x,y,w,h,hot?GOLD:lit?JADE:active?LINE:0xff493d32);
                cut(g,x+1,y+1,w-2,h-2,hot?0xff513922:lit?0xff143932:0xff27201b);
                g.drawCenteredString(font,title,x+w/2,y+(h-8)/2,!active?0xff897f71:lit?JADE:hot?GOLD:PALE);
            }
        };
        b.active=enabled;addRenderableWidget(b);
    }
    void btn(int x,int y,int w,String str,boolean on,Runnable a){button(x,y,w,17,str,false,on,a);}
    protected void init(){
        zoom=Math.min((width-4f)/W,(height-4f)/H);
        left=(int)((width-W*zoom)/2);top=(int)((height-H*zoom)/2);
        if(state==null)return;
        if(epoch!=state[12]){epoch=state[12];Arrays.fill(draft,0);confirm=false;inspectTier=0;}
        for(int i=0;i<tabs.length;i++){
            int j=i;
            button(158+51*i,11,50,18,tabs[i],i==tab,true,()->{
                tab=j;shaderOpen=false;confirm=false;inspectTier=0;if(j==4)send("team");rebuildWidgets();
            });
        }
        btn(49,165,60,hideArmor?"Hiện giáp":"Ẩn giáp",true,()->{hideArmor=!hideArmor;rebuildWidgets();});
        if(tab==0){
            for(int i=0;i<draft.length;i++){
                int j=i;
                btn(420,51+23*i,18,"−",draft[i]>0,()->edit(j,-1));
                btn(442,51+23*i,18,"+",value(i)<limit(i)&&state[5]>used(),()->edit(j,1));
            }
            btn(159,271,112,confirm?(state[0]>=2&&state[19]==0?"Hoàn miễn phí":"Dùng 1 mảnh tím"):"Đặt lại điểm",state[20]==0&&Arrays.stream(Sol.slots).anyMatch(i->state[i]>0),()->{
                if(confirm)send(epoch+",reset,0,0,0,0");confirm=!confirm;rebuildWidgets();
            });
            btn(321,271,52,"Hủy",confirm||used()>0,()->{confirm=false;Arrays.fill(draft,0);rebuildWidgets();});
            button(377,271,85,17,"Áp dụng",true,used()>0&&!confirm,()->send(epoch+","+String.join(",",Arrays.stream(draft).mapToObj(String::valueOf).toList())));
        }else if(tab==1){
            for(int i=1;i<=3;i++){
                int j=i;
                button(168+100*(i-1),77,84,18,"C"+i+(i==tier()?" • Hiện tại":i<tier()?" • Đã qua":" • Xem thử"),preview()==i,true,()->{inspectTier=j;rebuildWidgets();});
            }
            btn(161,266,125,"Nhận lại Thánh Vật",state[20]==0,()->press(42));
            if(tier()<3){
                evolution=cost();
                button(319,266,141,17,"Tiến hóa lên C"+(tier()+1),evolution.ready(),evolution.ready(),()->{inspectTier=0;press(41);});
            }
        }else if(tab==2){
            var power=SolMagicClientState.currentPower();
            if(power==null)return;
            int count=power.skills().size();
            if(skill<0||skill>=count)skill=Math.max(0,Math.min(SolMagicClientState.activeSlot(),count-1));
            for(int i=0;i<Math.min(5,count);i++){
                int j=i;
                button(161,85+29*i,46,26,"   "+(i+1),skill==i,true,()->{skill=j;scroll=0;rebuildWidgets();});
            }
            var a=sol.magic.SolMagicClient.display(power,skill);
            boolean unlocked=a.unlockLevel()==0||SolMagicClientState.rpgLevel()>=a.unlockLevel();
            btn(327,266,133,"Chọn kỹ năng",unlocked,()->PacketDistributor.sendToServer(new SolMagicNet.MagicSlotPayload(skill)));
        }else if(tab==3){
            for(int i=0;i<2;i++){
                int j=i,n=state[i==0?15:17],x=164+i*152;
                btn(x+22,151,92,"Nâng cấp",state[20]==0&&state[6]>0&&n<5,()->press(20+j));
                for(int k=0;k<2;k++){
                    int m=k;
                    button(x+9,190+k*29,118,21,new String[]{"Hồi Mạch","Phản Kích","Điều Tức","Lướt Gió"}[2*i+k],state[i==0?10:14]==k+1,n>0&&state[20]==0,()->press(30+2*j+m));
                }
            }
        }else if(tab==5){
            if(shaderOpen)shaderButtons();
            else{
                btn(160,262,140,"Nhật ký khám phá",true,()->send("journal"));
                btn(347,69,110,"Shader  >",true,()->{shaderOpen=true;rebuildWidgets();});
                String[] names={"Nhẹ","Tiêu chuẩn","Điện ảnh"};
                String[] keys={"low","standard","cinematic"};
                for(int i=0;i<3;i++){
                    int idx=i;
                    button(163+i*100,192,94,19,names[i],SpellMotion.quality()==i,true,()->{
                        SpellMotion.change(keys[idx]);rebuildWidgets();
                    });
                }
                button(368,222,89,18,SpellMotion.reduced()?"Tạm tắt":SpellMotion.shaking()?"Bật":"Tắt",
                    SpellMotion.shaking()&&!SpellMotion.reduced(),!SpellMotion.reduced(),()->{SpellMotion.change("shake");rebuildWidgets();});
                button(368,247,89,18,SpellMotion.reduced()?"Bật":"Tắt",SpellMotion.reduced(),true,()->{SpellMotion.change("flash");rebuildWidgets();});
                btn(347,134,110,hideArmor?"Hiện giáp":"Ẩn giáp",true,()->{hideArmor=!hideArmor;rebuildWidgets();});
            }
        }else{
            page=Math.clamp(page,0,Math.max(0,(team.length-3)/6));
            btn(160,266,25,"<",page>0,()->{page--;rebuildWidgets();});
            btn(219,266,25,">",team.length>8+page*6,()->{page++;rebuildWidgets();});
            btn(297,266,165,"Quản lý • FTB Teams",net.neoforged.fml.ModList.get().isLoaded("ftbteams"),()->{onClose();if(net.neoforged.fml.ModList.get().isLoaded("ftbteams"))FtbCompat.openTeamsGui();});
        }
    }
    public void tick(){
        if(tab==4&&minecraft.player.tickCount%60==0)send("team");
        if(tab==1&&tier()<3&&minecraft.player.tickCount%5==0&&!cost().equals(evolution))rebuildWidgets();
    }
    int preview(){return tab==1&&inspectTier>0?inspectTier:tier();}
    static String num(double n){return String.format(Locale.ROOT,"%.2f",n).replaceAll("[.]?0+$","");}
    void label(GuiGraphics g,int x,int y,String str,int col){g.drawString(font,str,x,y,col);}
    void right(GuiGraphics g,int x,int y,String str,int col){label(g,x-font.width(str),y,str,col);}
    void center(GuiGraphics g,int x,int y,String str,int col){g.drawCenteredString(font,str,x,y,col);}
    void line(GuiGraphics g,int y,String title){
        label(g,161,y,title,GOLD);int start=168+font.width(title);
        g.fill(start,y+4,461,y+5,0xff695235);gem(g,459,y+4,JADE);
    }
    void bar(GuiGraphics g,int x,int y,int w,double frac,double next,int col){
        g.fill(x,y,x+w,y+5,0xff54422e);g.fill(x+1,y+1,x+w-1,y+4,0xff100f12);
        int a=(int)((w-2)*Math.clamp(frac,0,1)),b=(int)((w-2)*Math.clamp(next,0,1));
        if(b>a)g.fill(x+1+a,y+1,x+1+b,y+4,JADE);
        g.fill(x+1,y+1,x+1+a,y+4,col);g.fill(x+1,y+1,x+1+a,y+2,0x50ffffff);
        for(int i=9;i<w-2;i+=9)g.fill(x+i,y+1,x+i+1,y+4,0x55100e0c);
    }
    void meter(GuiGraphics g,int y,String name,double cur,double max,double add,int col){
        label(g,16,y,name,col);
        right(g,139,y,max<=0?"—":num(Math.floor(cur*10)/10)+"/"+num(max+add),add>0?JADE:PALE);
        bar(g,16,y+10,123,max<=0?0:cur/(max+add),0,col);
    }
    void profile(GuiGraphics g){
        var p=minecraft.player;
        var power=SolMagicClientState.currentPower();
        float[] efStamina=net.neoforged.fml.ModList.get().isLoaded("epicfight")?EpicFightCompat.playerStamina(p):new float[]{0f,0f};
        cut(g,17,12,121,15,0xffd8bd88);
        center(g,77,16,p.getGameProfile().getName(),0xff372416);
        EclipseHud.disc(g,35,47,16,LINE);EclipseHud.disc(g,35,47,14,0xff172724);
        center(g,35,43,""+state[4],GOLD);
        label(g,56,36,"CẤP NHÂN VẬT",GOLD);
        label(g,56,49,"Prestige "+state[38],MUTED);
        g.fillGradient(13,65,142,162,0xff10191a,0xff29201a);
        ring(g,77,112,43,0xff57412c);ring(g,77,112,39,0xff31453b);
        for(int i=0;i<8;i++)gem(g,77+(int)Math.round(43*Math.cos(i*Math.PI/4)),112+(int)Math.round(43*Math.sin(i*Math.PI/4)),i%2==0?GOLD:JADE);
        cut(g,40,154,75,5,LINE);
        Choice.model(g,11,4,r(),preview(),rotation,hideArmor,34f);
        center(g,31,170,"↔",MUTED);center(g,126,170,"↔",MUTED);
        label(g,16,187,"Tộc",MUTED);right(g,139,187,names[r()]+" • C"+preview(),JADE);
        center(g,77,200,power==null?"Chưa có năng lực":font.plainSubstrByWidth(power.name(),120),GOLD);
        meter(g,215,"Máu",p.getHealth(),p.getMaxHealth(),draft[0]*2,0xff4fb574);
        meter(g,234,"Mana",SolMagicClientState.infiniteMana()?SolMagicClientState.manaMax():SolMagicClientState.mana(),SolMagicClientState.manaMax(),draft[3]*8f,0xff508aea);
        meter(g,253,"Thể lực",efStamina[0],efStamina[1],draft[2],0xffea963b);
        meter(g,272,"EXP",SolMagicClientState.rpgXp(),SolMagicClientState.rpgXpNext(),0,0xffe5b857);
    }
    void trainPage(GuiGraphics g,int mx,int my){
        label(g,161,36,"RÈN LUYỆN",GOLD);
        right(g,460,36,"Còn "+(state[5]-used())+" điểm",JADE);
        var p=minecraft.player;
        String[] desc={"+2 HP • ¼ giáp","+0,25 công","+1 TL • +2% hồi","+8 MP • +0,5/s","+4%"};
        for(int i=0;i<draft.length;i++){
            int y=49+i*23,base=state[Sol.slots[i]];
            cut(g,159,y,304,21,0xff151313);
            EclipseHud.disc(g,171,y+10,8,0xff493721);
            EclipseHud.glyph(g,168,y+7,colors[i],icons[i]);
            label(g,185,y+3,labels[i],PALE);label(g,244,y+3,desc[i],MUTED);
            right(g,413,y+3,(draft[i]>0?base+" → ":"")+value(i)+"/"+limit(i),draft[i]>0?JADE:GOLD);
            bar(g,185,y+14,228,base/(double)limit(i),value(i)/(double)limit(i),colors[i]);
        }
        label(g,162,170,"Hồi Stamina   +"+(15+.5*value(2))+"%",JADE);
        right(g,460,170,"Sức bền   +"+(.5*value(2))+" Stamina",GOLD);
        line(g,193,"THUỘC TÍNH CHIẾN ĐẤU");
        double[] actual={p.getAttributeValue(Attributes.ATTACK_DAMAGE),p.getAttributeValue(Attributes.ATTACK_SPEED),
            SolMagicClientState.abilityPower()*100,state[39]/100d,p.getAttributeValue(Attributes.ARMOR),p.getAttributeValue(Attributes.ARMOR_TOUGHNESS),
            p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)*100,p.getAttributeValue(Attributes.MOVEMENT_SPEED)*1000};
        double[] delta={draft[1]*.25,0,draft[4]*4.0,draft[3]*.5*(r()==7&&tier()==3?1.5:1),draft[0]*.25,0,0,0};
        String[] titles={"Công","Tốc đánh","Ma lực","Hồi Mana","Giáp","Độ cứng giáp","Kháng đẩy","Tốc độ"};
        String[] units={"","/s","%","/s","","","%","%"};
        for(int i=0;i<8;i++){
            int x=160+i/4*153,y=206+i%4*13;
            if(i%2==0)g.fill(x,y-2,x+148,y+10,0xff151313);
            label(g,x+3,y,titles[i],MUTED);
            String val=num(actual[i])+(delta[i]>0?" → "+num(actual[i]+delta[i]):"")+units[i];
            right(g,x+145,y,val,delta[i]>0?JADE:PALE);
        }
        int room=0;for(int i=0;i<draft.length;i++)room+=limit(i)-value(i);
        String help=confirm?(state[0]>=2&&state[19]==0?"Miễn phí lần đầu sau Kael":"Đặt lại toàn bộ bằng 1 mảnh thạch anh tím"):state[20]>0?"Giao tranh • Khóa đặt lại":room==0?"Đã đạt giới hạn 60 điểm mỗi nhánh": "Shift ±5   •   Ctrl tối đa   •   +3 điểm mỗi cấp";
        label(g,161,259,help,confirm?GOLD:MUTED);
    }
    record Cost(int essence,boolean upgrade,boolean catalyst,boolean stage,boolean safe,int need){
        int payment(){return upgrade?1:0;}
        boolean ready(){return safe&&stage&&payment()!=0;}
    }
    Cost evolution;
    net.minecraft.world.item.Item catalyst(){
        return tier()==1?SolItems.CORONA_CATALYST.get():SolItems.PRIMORDIAL_DAWN_CORE.get();
    }
    Cost cost(){
        var inv=minecraft.player.getInventory();
        int cur=tier();
        return new Cost(state[21]+inv.countItem(SolItems.BLOODLINE_ESSENCE.get()),
            inv.countItem(SolItems.upgradeItem(r(),cur+1))>0,inv.countItem(catalyst())>0,
            state[4]>=(cur==1?15:28)&&state[0]>=30*cur,state[20]==0,4*cur);
    }
    void paymentRow(GuiGraphics g,int i,net.minecraft.world.item.Item item,String text,boolean enough){
        int y=184+19*(i-1);
        boolean selected=evolution.payment()==i;
        if(selected)g.fillGradient(161,y,461,y+18,0xff163834,0xff182825);
        g.renderItem(item.getDefaultInstance(),164,y+1);
        label(g,186,y+5,font.plainSubstrByWidth(text,213),enough?PALE:MUTED);
        right(g,456,y+5,selected?"Sẽ dùng":enough?"Đủ":"Thiếu",enough?JADE:0xffcf8873);
    }
    void racePage(GuiGraphics g){
        int t=preview(),cur=tier();
        center(g,310,35,names[r()]+"   •   "+tierTitles[r()][t-1],GOLD);
        for(int i=1;i<=3;i++){
            int x=110+i*100,c=i==t?GOLD:i<=cur?JADE:LINE;
            if(i<3){
                g.fill(x+15,60,x+85,62,i<cur?JADE:LINE);
                gem(g,x+50,61,i<cur?GOLD:LINE);
            }
            EclipseHud.disc(g,x,61,14,c);
            EclipseHud.disc(g,x,61,13,i<=cur?0xff153731:INK);
            g.renderItem(SolItems.relicItem(r(),i).getDefaultInstance(),x-8,53);
        }
        g.fillGradient(161,100,461,148,0xff332a21,0xff241f1c);
        label(g,168,106,t==cur?"Đang dùng":"Xem trước C"+t,JADE);
        right(g,454,106,Sol.RELIC_NAMES[r()][t-1],GOLD);
        g.drawWordWrap(font,Component.literal(tierTraits[r()][t-1]),168,121,285,PALE);
        if(cur==3){
            line(g,160,"HUYẾT THỐNG • C3");
            center(g,310,205,"Đã đạt cấp tiến hóa cao nhất",JADE);
            return;
        }
        var e=evolution;
        line(g,154,"MỞ C"+(cur+1)+"   •   "+tierTitles[r()][cur]);
        label(g,162,169,"Vượt Hồi "+(cur==1?"I":"II")+" VÀ Cấp "+state[4]+"/"+(cur==1?15:28),e.stage()?JADE:PALE);
        right(g,459,169,e.stage()?"Đã mở":"Chưa mở",e.stage()?JADE:MUTED);
        var up=SolItems.upgradeItem(r(),cur+1);
        paymentRow(g,1,up,"Chế tạo "+up.getDescription().getString()+" (xem JEI)",e.upgrade());
        paymentRow(g,2,catalyst(),"Tinh chất hiện có: "+e.essence()+" • Xúc tác: "+(e.catalyst()?"Có":"Chưa"),e.stage());
        center(g,310,247,!e.safe()?"Tạm khóa khi giao tranh":!e.stage()?"Cần vượt Hồi "+(cur==1?"I":"II")+" VÀ đạt Cấp "+(cur==1?15:28):e.payment()==0?"Cần tự chế vật phẩm nâng cấp riêng trong JEI":"Sẵn sàng tiến hóa — tiêu hao vật phẩm nâng cấp",e.ready()?JADE:GOLD);
    }
    // Iris is optional. Only queue changed options for the bundled Photon version.
    static final class Photon {
        static final String PACK="photon_v1.4.zip";
        static final String[] keys={"BLOOM","VL","ENVIRONMENT_REFLECTIONS","ENTITY_SHADOWS","WATER_PARALLAX","WATER_CAUSTICS"};
        static final String[] labels={"Hào quang","Tia sáng","Phản chiếu","Bóng sinh vật","Sóng nước 3D","Vân sáng dưới nước"};
        static final String[] modes={"Nhẹ","Cân bằng","Cao"};
        final Map<String,String> draft=new HashMap<>(), saved=new HashMap<>();
        Class<?> iris;
        boolean available;
        String status="Cần bật Photon 1.4 trong Iris trước.";
        Object call(String method)throws ReflectiveOperationException{return iris.getMethod(method).invoke(null);}
        boolean active()throws ReflectiveOperationException{
            var config=call("getIrisConfig");
            return Optional.of(PACK).equals(config.getClass().getMethod("getShaderPackName").invoke(config))
                && ((Optional<?>)call("getCurrentPack")).isPresent();
        }
        Photon(){
            try{
                iris=Class.forName("net.irisshaders.iris.Iris");
                if(!active())return;
                var file=((java.nio.file.Path)call("getShaderpacksDirectory")).resolve(PACK+".txt");
                var options=new Properties();
                if(java.nio.file.Files.exists(file))try(var stream=java.nio.file.Files.newInputStream(file)){options.load(stream);}
                // Photon 1.4 stores only overrides. The bundled defaults match High.
                saved.putAll(settings(2));
                saved.replaceAll((key,value)->options.getProperty(key,value));
                draft.putAll(saved);
                available=true;
                status="Chọn mức rồi bật lại hiệu ứng bạn muốn giữ.";
            }catch(Exception|LinkageError ex){status="Không đọc được cấu hình Iris / Photon.";}
        }
        static Map<String,String> settings(int mode){
            Map<String,String> draft=new HashMap<>();
            boolean high=mode==2;
            draft.put("INFO",""+mode);
            draft.put("shadowMapResolution",mode==0?"1024":"2048");
            draft.put("SHADER_AO",high?"SHADER_AO_GTAO":"SHADER_AO_SSAO");
            for(String key:List.of("SHADOW_PCF","BLOOM"))draft.put(key,"true");
            for(String key:List.of("SHADOW_VPS","VL"))draft.put(key,""+(mode>0));
            for(String key:List.of("ENTITY_SHADOWS","SHADOW_COLOR","SHADOW_SSRT","ENVIRONMENT_REFLECTIONS","WATER_PARALLAX"))draft.put(key,""+high);
            for(String key:List.of("BLOCK_ENTITY_SHADOWS","AIR_FOG_COLORED_LIGHT_SHAFTS","WATER_CAUSTICS","COLORED_LIGHTS"))draft.put(key,"false");
            return draft;
        }
        void preset(int mode){
            draft.putAll(settings(mode));
            status=modes[mode]+" • Bóng "+draft.get("shadowMapResolution")+" px";
        }
        @SuppressWarnings("unchecked")
        void apply(){
            try{
                if(!active()){available=false;status="Photon không còn hoạt động.";return;}
                var queue=(Map<String,String>)call("getShaderPackOptionQueue");
                if(!queue.isEmpty()){status="Hãy lưu thay đổi trong Iris trước.";return;}
                draft.forEach((key,value)->{if(!value.equals(saved.get(key)))queue.put(key,value);});
                try{call("reload");}finally{queue.clear();}
                if(!active())throw new IllegalStateException("Photon");
                saved.putAll(draft);
                status="Đã áp dụng cho máy này.";
            }catch(Exception|LinkageError ex){
                available=false;
                status="Lỗi nạp shader. Kiểm tra Iris trong cài đặt video.";
                com.mojang.logging.LogUtils.getLogger().warn("Photon reload failed",ex);
            }
        }
    }
    void shaderButtons(){
        btn(370,37,89,"< Cài đặt",true,()->{shaderOpen=false;rebuildWidgets();});
        if(photon==null)photon=new Photon();
        var p=photon;
        if(!p.available)return;
        for(int i=0;i<3;i++){
            int j=i;
            button(162+101*i,64,96,20,Photon.modes[i],p.draft.equals(Photon.settings(i)),true,()->{p.preset(j);rebuildWidgets();});
        }
        for(int i=0;i<Photon.keys.length;i++){
            String key=Photon.keys[i];
            boolean on=Boolean.parseBoolean(p.draft.get(key));
            button(162+152*(i%2),116+29*(i/2),145,23,Photon.labels[i]+(on?"  • Bật":"  • Tắt"),on,true,()->{
                p.draft.put(key,""+!on);p.status="Tùy chỉnh • Chưa áp dụng";rebuildWidgets();
            });
        }
        boolean dirty=!p.draft.equals(p.saved);
        btn(162,263,110,"Hoàn tác",dirty,()->{photon=null;rebuildWidgets();});
        button(338,263,121,17,"Áp dụng",dirty,dirty,()->{p.apply();rebuildWidgets();});
    }
    void settingsPage(GuiGraphics g){
        if(!shaderOpen){
            line(g,43,"ĐỒ HỌA");
            label(g,163,68,"Photon 1.4",PALE);
            label(g,163,82,photon!=null&&!photon.saved.equals(photon.draft)?"Có thay đổi chưa áp dụng":"Chất lượng và hiệu ứng",MUTED);
            line(g,110,"XEM TRƯỚC NHÂN VẬT");
            label(g,163,134,"Hiển thị giáp",PALE);
            label(g,163,148,"Chỉ áp dụng trong menu này",MUTED);
            line(g,172,"HIỆU ỨNG KỸ NĂNG");
            label(g,163,227,"Rung camera",PALE);
            label(g,163,252,"Giảm chớp sáng",PALE);
            label(g,163,274,SpellMotion.reduced()?"Đã tạm tắt rung và thay đổi góc nhìn.":"Áp dụng ngay và lưu trên máy này.",MUTED);
            return;
        }
        label(g,162,42,"SHADER   •   PHOTON 1.4",GOLD);
        if(photon.available){
            line(g,97,"HIỆU ỨNG");
            g.drawWordWrap(font,Component.literal("Mức Nhẹ giữ hào quang và giảm độ nét của bóng. Khi áp dụng, game có thể khựng lúc nạp shader."),163,205,294,MUTED);
        }
        center(g,310,241,photon.status,GOLD);
    }
    int scroll;
    public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        if(tab!=2)return super.mouseScrolled(x,y,horizontal,vertical);
        var power=SolMagicClientState.currentPower();
        if(power==null||skill<0||skill>=power.skills().size())return false;
        int last=Math.max(0,font.split(Component.literal(sol.magic.SolMagicClient.display(power,skill).mechanics()),238).size()-7);
        scroll=Math.clamp(scroll-(int)Math.signum(vertical),0,last);return true;
    }
    void skills(GuiGraphics g){
        var power=SolMagicClientState.currentPower();
        if(power==null){center(g,310,140,"Chưa trang bị năng lực SOL (/solmagic give)",MUTED);return;}
        line(g,39,power.name()+" • Cấp "+SolMagicClientState.rpgLevel()+" • Mastery "+SolMagicClientState.mastery+"/50");
        var pass=power.passive();
        g.drawWordWrap(font,Component.literal("Nội tại: "+pass.name()+" — "+pass.description()),162,54,298,PALE);
        for(int i=0;i<Math.min(5,power.skills().size());i++){
            var a=sol.magic.SolMagicClient.display(power,i);
            boolean locked=a.unlockLevel()>0&&SolMagicClientState.rpgLevel()<a.unlockLevel();
            if(locked)EclipseHud.glyph(g,169,94+29*i,MUTED,28,34,34,127,119,119,127);
            else g.blit(net.minecraft.resources.ResourceLocation.parse(a.icon()),165,90+29*i,0f,0f,16,16,16,16);
            if(i==SolMagicClientState.activeSlot())gem(g,208,98+i*29,GOLD);
        }
        if(skill<0||skill>=power.skills().size())return;
        var a=sol.magic.SolMagicClient.display(power,skill);
        String tag=a.status()==SolMagicRegistry.ImplStatus.COMPLETE?"":" [Dữ liệu]";
        label(g,220,86,font.plainSubstrByWidth(a.name()+tag,238),GOLD);
        var lines=font.split(Component.literal(a.mechanics()),238);
        int skip=Math.min(Math.max(0,lines.size()-7),scroll);
        for(int i=skip;i<Math.min(lines.size(),skip+7);i++)g.drawString(font,lines.get(i),220,101+(i-skip)*10,PALE);
        if(lines.size()>7)label(g,445,171,"↕",GOLD);
        label(g,220,181,"Tiêu hao   "+a.manaCost()+(a.slug().equals("goi_linh")?" Mana/s":" Mana"),JADE);
        label(g,220,197,"Hồi còn   "+num(SolMagicClientState.cooldownLeft(skill)/20d)+"s    •    Cấp "+a.unlockLevel(),MUTED);
        label(g,220,214,switch(a.castMode()){
            case "CHARGE" -> "Giữ C tụ lực  •  Thả để tung chiêu";
            case "CHANNEL" -> "Giữ C duy trì  •  Thả để dừng";
            case "DRAG" -> "Giữ C, kéo tâm ngắm rồi thả";
            case "TOGGLE" -> "Nhấn C bật hoặc tắt";
            case "CHANGE" -> "Nhấn C chuyển trạng thái";
            default -> "Nhấn C  •  Thi triển ngay";
        },GOLD);
    }
    void passive(GuiGraphics g){
        line(g,40,"ĐỘT PHÁ   •   "+state[6]+" điểm");
        center(g,310,58,"Nhận 1 điểm mỗi "+state[13]+" cấp",MUTED);
        g.fill(232,82,385,83,LINE);gem(g,308,82,GOLD);
        for(int i=0;i<2;i++){
            int x=232+i*152,n=state[i==0?15:17],next=Math.min(5,n+1);
            g.fill(x,82,x+1,96,LINE);gem(g,x,95,JADE);
            center(g,x,104,(i==0?"ĐỠ CHUẨN":"NÉ CHUẨN")+"   "+n+"/5",GOLD);
            center(g,x,120,i==0?"HP "+num(n*.6)+" → "+num(next*.6):"Thể lực "+n+" → "+next,PALE);
            center(g,x,134,i==0?"Công "+2*n+" → "+2*next:"Tốc độ "+(n+1)+" → "+(next+1)+"s",MUTED);
            g.fill(x,169,x+1,190,LINE);gem(g,x,178,JADE);
        }
        center(g,310,265,state[20]>0?"Đang giao tranh • Tạm khóa thay đổi":"Viền xanh ngọc đánh dấu nội tại đang dùng",JADE);
    }
    void party(GuiGraphics g){
        if(team.length<2){label(g,164,52,"Đang tải tổ đội…",MUTED);return;}
        line(g,42,font.plainSubstrByWidth(team[1],175)+"   •   "+(team.length-2)+" thành viên");
        for(int i=0;i<6&&i+2+page*6<team.length;i++){
            String[] row=team[i+2+page*6].split(",");
            int y=64+32*i;
            cut(g,160,y,301,29,0xff151313);
            var info=minecraft.getConnection().getPlayerInfo(UUID.fromString(row[0]));
            if(info!=null)net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g,info.getSkin(),165,y+5,19);
            label(g,191,y+5,row[1],PALE);
            if(row.length==6){
                label(g,191,y+16,"Cấp "+row[2]+"   "+names[Integer.parseInt(row[3])],MUTED);
                right(g,453,y+5,row[4]+"/"+row[5]+" HP",JADE);
                bar(g,337,y+17,116,Double.parseDouble(row[4])/Math.max(1,Double.parseDouble(row[5])),0,0xff51ae72);
            }else right(g,453,y+9,"Ngoại tuyến",MUTED);
        }
        center(g,202,271,""+(page+1),GOLD);
    }
    int ux(double a){return (int)((a-left)/zoom);}
    int uy(double b){return (int)((b-top)/zoom);}
    public void render(GuiGraphics g,int mx,int my,float t){
        if(state==null||state[1]==0)return;
        g.fill(0,0,width,height,0xc309090d);
        g.pose().pushPose();g.pose().translate(left,top,0);g.pose().scale(zoom,zoom,1);
        cut(g,0,0,W,H,INK);cut(g,2,2,W-4,H-4,LINE);cut(g,3,3,W-6,H-6,0xff221d19);
        for(int x:new int[]{6,152}){
            int w=x==6?144:318;
            cut(g,x,6,w,H-12,0xff7f603a);cut(g,x+1,7,w-2,H-14,0xff1c1918);
            for(int u:new int[]{x,x+w-1})for(int v:new int[]{6,H-7}){
                gem(g,u,v,GOLD);
                for(int j=1;j<=4;j++)gem(g,u+(u==x?1:-1)*j*6,v+(j%2==0?1:-1),j%2==0?0xff367359:0xff21503e);
            }
        }
        profile(g);
        if(tab==0)trainPage(g,ux(mx),uy(my));
        for(var w:children())if(w instanceof Button b)b.render(g,ux(mx),uy(my),t);
        switch(tab){case 1->racePage(g);case 2->skills(g);case 3->passive(g);case 4->party(g);case 5->settingsPage(g);}
        g.pose().popPose();
        if(tab==0&&ux(mx)>=160&&ux(mx)<461&&uy(my)>=204&&uy(my)<256){
            int i=(uy(my)-204)/13+(ux(mx)>=313?4:0);
            var p=minecraft.player;
            var attribute=switch(i){
                case 0->Attributes.ATTACK_DAMAGE;case 1->Attributes.ATTACK_SPEED;
                case 4->Attributes.ARMOR;case 5->Attributes.ARMOR_TOUGHNESS;
                case 6->Attributes.KNOCKBACK_RESISTANCE;case 7->Attributes.MOVEMENT_SPEED;default->null;};
            var details=new ArrayList<Component>();
            if(attribute!=null&&p.getAttribute(attribute)!=null){
                var inst=p.getAttribute(attribute);
                details.add(Component.literal("Cơ bản   "+num(inst.getBaseValue())));
                for(var mod:inst.getModifiers()){
                    String src=mod.id().getNamespace().equals("solrpg")?"Tộc và rèn luyện":mod.id().getPath().replace('_',' ');
                    boolean pct=mod.operation()!=net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE;
                    details.add(Component.literal(src+"   "+num(mod.amount()*(pct?100:1))+(pct?"%":"")));
                }
            }else details.add(Component.literal(i==2?"Hiệu quả tùy kỹ năng • +4% mỗi điểm":"Mana hồi mỗi giây khi đủ điều kiện"));
            g.renderComponentTooltip(font,details,mx,my);
        }
    }
    public boolean mouseClicked(double a,double b,int k){
        if(k==0&&ux(a)>12&&ux(a)<143&&uy(b)>64&&uy(b)<163){dragging=true;return true;}
        return super.mouseClicked(ux(a),uy(b),k);
    }
    public boolean mouseReleased(double a,double b,int k){dragging=false;return super.mouseReleased(ux(a),uy(b),k);}
    public boolean mouseDragged(double a,double b,int k,double dx,double dy){
        if(dragging){rotation+=dx*2/zoom;return true;}return super.mouseDragged(ux(a),uy(b),k,dx/zoom,dy/zoom);
    }
    public boolean isPauseScreen(){return false;}
    public boolean keyPressed(int k,int scan,int mods){
        if(key.matches(k,scan)){onClose();return true;}return super.keyPressed(k,scan,mods);
    }

    static class Tablet extends Screen {
        final String[] lines;
        final int done,total;
        final int[] delays={0,1800,3600,6000};
        int hint,left,top,w;
        long age;
        Tablet(String[] a){
            super(Component.literal(a[1]));lines=a;age=Long.parseLong(a[4]);
            var counts=a[3].split("[/ ]");
            done=Integer.parseInt(counts[0]);total=Integer.parseInt(counts[1]);
        }
        public boolean isPauseScreen(){return false;}
        public void tick(){age++;}
        void action(int x,int len,String label,boolean primary,Runnable click){
            addRenderableWidget(new Button(x,top+166,len,20,Component.literal(label),b->click.run(),msg->msg.get()){
                protected void renderWidget(GuiGraphics g,int mx,int my,float delta){
                    int y=getY(),u=getX();
                    boolean hot=isHoveredOrFocused();
                    int rim=hot?GOLD:primary?JADE:LINE;
                    cut(g,u,y,len,20,rim);
                    cut(g,u+1,y+1,len-2,18,hot?0xff533820:primary?0xff163b34:0xff2a221f);
                    if(primary)gem(g,u+12,y+10,rim);
                    g.drawCenteredString(font,getMessage(),u+len/2,y+6,hot?GOLD:primary?JADE:PALE);
                }
            });
        }
        protected void init(){
            w=Math.min(340,width-16);left=(width-w)/2;
            top=Math.min(height-204,Math.max(36,(height-198)/2));
            int half=(w-40)/2;
            action(left+16,half,"Gợi ý",true,()->hint=(hint+1)%4);
            action(left+24+half,half,"Đóng bia",false,this::onClose);
        }
        public void render(GuiGraphics g,int mx,int my,float t){
            int x=left,y=top,r=x+w,a=x+16,b=r-16;
            g.fill(0,0,width,height,0xb508080e);
            cut(g,x-2,y-2,w+4,202,INK);
            cut(g,x,y,w,198,LINE);
            cut(g,x+1,y+1,w-2,196,0xff211b1a);
            g.fillGradient(x+4,y+4,r-4,y+194,0xff2b2221,0xff121117);
            for(int u:new int[]{x+3,r-4})for(int v:new int[]{y+3,y+194}){
                gem(g,u,v,GOLD);gem(g,u+(u<x+w/2?7:-7),v,0xff4b9378);
            }
            // Solar seal and chapter heading.
            int cx=a+13,cy=y+23;
            EclipseHud.disc(g,cx,cy,13,LINE);EclipseHud.disc(g,cx,cy,12,INK);
            EclipseHud.disc(g,cx,cy,7,GOLD);EclipseHud.disc(g,cx+2,cy-2,6,0xff192c29);
            gem(g,cx+4,cy-3,JADE);
            for(int d:new int[]{-1,1}){gem(g,cx+13*d,cy,GOLD);gem(g,cx,cy+13*d,GOLD);}
            g.drawString(font,"NHẬT KÝ KHÁM PHÁ",a+36,y+10,MUTED);
            g.pose().pushPose();g.pose().translate(a+36,y+24,0);
            float scale=Math.min(1.25f,(b-a-36f)/Math.max(1,font.width(title)));
            g.pose().scale(scale,scale,1);g.drawString(font,title,0,0,GOLD);g.pose().popPose();
            g.fill(a,y+44,b,y+45,LINE);gem(g,x+w/2,y+44,GOLD);
            g.drawWordWrap(font,Component.literal(lines[2]),a,y+53,b-a,PALE);
            g.drawString(font,"Phong ấn đã phá",a,y+86,JADE);
            String count=done+" / "+total;
            g.drawString(font,count,b-font.width(count),y+86,JADE);
            for(int j=0;j<total;j++){
                int u=a+(b-a+4)*j/total,len=a+(b-a+4)*(j+1)/total-u-4;
                cut(g,u,y+99,len,7,j<done?JADE:LINE);
                cut(g,u+1,y+100,len-2,5,j<done?0xff318f73:INK);
                gem(g,u+len/2,y+102,j<done?PALE:LINE);
            }
            cut(g,a,y+114,b-a,44,0xff594330);cut(g,a+1,y+115,b-a-2,42,0xff17151a);
            long wait=delays[hint]-age;
            String head=hint==0?"Cách kích hoạt":"Gợi ý  "+hint+" / 3";
            String msg=hint==0?"Chạm bệ để gọi quân canh. Hạ hết chúng rồi chạm lại để kích hoạt.":wait>0?"Mở sau "+((wait+19)/20)+" giây.":lines[4+hint];
            g.drawString(font,head,a+10,y+120,GOLD);
            for(int j=1;j<=3;j++)gem(g,b-36+8*j,y+124,j==hint?GOLD:age>=delays[j]?JADE:LINE);
            g.drawWordWrap(font,Component.literal(msg),a+10,y+134,b-a-20,PALE);
            super.render(g,mx,my,t);
        }
    }
}
