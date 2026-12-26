package sol;
import sol.magic.SpellMotion;
import sol.magic.FxOptions;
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
        {"+15% XP vanilla, +5% XP RPG", "+2 HP, +1 Công, +8 Mana, +25% XP vanilla, +8% XP RPG", "+4 HP, +1.5 Công, +2 Giáp, +12 Mana, +35% XP vanilla, +10% XP RPG, Ý Chí Quang Miện (<30% HP)"},
        {"-4 HP, +8% Tốc, Rơi chậm (Chịu hất +15%)", "-3 HP, +14% Tốc, +1 Công, +10% Tốc đánh, Nhảy cao", "-2 HP, +18% Tốc, +2 Công, +18% Tốc đánh, +20% Công trên không, Thuận Phong (Né)"},
        {"Scale 0.85, +2 Giáp, Đào nhanh Y<56 (Tầm -0.6, Chậm 5%)", "Scale 0.85, +4 Giáp, +1.5 Công, +25% Kháng hất", "Scale 0.85, +6 Giáp, +2.5 Công, +40% Kháng hất, +15% Xuyên giáp, Bền Bỉ (Đỡ/Parry)"},
        {"+2 Giáp, Kháng lạnh (Sợ lửa +35%)", "+4 Giáp, +10 Mana, Đánh làm chậm I (Sợ lửa +25%)", "+5 Giáp, +2 Toughness, +18 Mana, Đánh làm chậm II, Giáp Hàn Sương (Sợ lửa +20%)"},
        {"Scale 1.06, +3 Giáp, +2 HP, +35% Kháng hất (Chậm 10%)", "Scale 1.12, +5 Giáp, +5 HP, +55% Kháng hất (Chậm 8%)", "Scale 1.18, +7 Giáp, +8 HP, +2 Toughness, +75% Kháng hất, Bức Tường Bazan (Đòn >=6)"},
        {"Bơi nhanh, +2 HP (Khô cạn chậm 5%, Sợ lửa +20%)", "Bơi cực nhanh, Thở nước, +4 HP, +1.5 Công khi ướt", "Bá chủ biển sâu, +6 HP, +1.5 Công (+2.5 ướt), Hồi Triều (<40% HP)"},
        {"Scale 1.02, +18 Mana, +12% Cung/Phép (-4 HP, -10% Cận chiến)", "Scale 1.04, +35 Mana, +20% Cung/Phép, +5% Tốc (-3 HP)", "Scale 1.05, +55 Mana, +28% Cung/Phép, +8% Tốc, Hồi Mana x1.5, Mạch Rừng Cổ"},
        {"Hút máu 6%, Kháng lửa 25% (-2 HP, Nắng -2 Giáp)", "Hút máu 10%, Kháng lửa 45%, +1 Công, Đêm +10% Công (Nắng -1.5 Giáp)", "Hút máu 13%, Kháng lửa 65%, +2 Công, Đêm +15% Công, Khát Máu Nhật Thực (<40% HP)"},
        {"Scale 1.03, +2 HP, +1 Công, Long Nộ +10% (Nhanh đói, Sợ băng +20%)", "Scale 1.07, +5 HP, +2 Công, Kháng lửa 50%, Long Nộ +18%", "Scale 1.12, +8 HP, +3 Công, +2 Giáp, Miễn lửa, Long Nộ +25%, Huyết Mạch Cổ Long"}
    };
    static KeyMapping key;
    static boolean compact, cameraInit;
    static final int W=476,H=300;
    static final Map<UUID,int[]> forms=new HashMap<>();
    static String[] team={};
    boolean inviteView;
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
        });
        RaceVisualLayer.register(bus);
        if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) {
            EpicFightCompat.installClientScaleHook();
            NeoForge.EVENT_BUS.addListener(Panel::practiceGuard);
        }
        NeoForge.EVENT_BUS.addListener(Panel::client);
        NeoForge.EVENT_BUS.addListener(Panel::hide);
        NeoForge.EVENT_BUS.addListener(Panel::hud);
        NeoForge.EVENT_BUS.addListener(NpcScreen::project);
        LocalWeather.install();
    }

    static void accept(String data) {
        if (data.startsWith("!")) { Choice.receive(data); return; }
        if(data.startsWith("@pin|")){NpcScreen.receivePin(data);return;}
        if (data.startsWith("@npc|")) { NpcScreen.receive(data); return; }
        if(data.startsWith("@form|")){
            RaceForms.receive(forms,data);
            return;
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

    private static boolean bridgedGuard;
    private static void practiceGuard(ClientTickEvent.Pre event){
        var m=Minecraft.getInstance();
        var key=yesman.epicfight.api.client.input.action.EpicFightInputAction.GUARD.keyMapping();
        boolean held=m.player!=null && m.level!=null && m.screen==null && m.isWindowActive()
                && (m.options.keyUse.isDown() || org.lwjgl.glfw.GLFW.glfwGetMouseButton(m.getWindow().getWindow(),1)==1);
        if(held && (!key.isDown() || bridgedGuard)){
            String name="Phân Thân Thầy Kael • "+m.player.getScoreboardName();
            if(!m.level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class,m.player.getBoundingBox().inflate(8),
                    z->z.hasCustomName() && z.getCustomName().getString().endsWith(name)).isEmpty()){
                key.setDown(true);
                bridgedGuard=true;
                return;
            }
        }
        if(bridgedGuard){key.setDown(false);bridgedGuard=false;}
    }

    static void client(ClientTickEvent.Post e) {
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
        if (p == null || m.options.hideGui || p.isSpectator()) return;
        if (m.screen != null && !(m.screen instanceof sol.magic.SolSkillWheel.WheelScreen)) return;
        boolean raceReady=state!=null && state[1]!=0;
        if (!raceReady && !SolMagicClientState.hasPower()) return;
        var g = e.getGuiGraphics();
        g.pose().pushPose();
        g.pose().translate(0,0,150);
        EclipseHud.render(g, m, raceReady ? state[4] : SolMagicClientState.rpgLevel(), compact);
        g.pose().popPose();
        if(!raceReady || m.screen!=null)return;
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
    boolean shaderOpen,fxOpen;
    Photon photon;
    static final String[] labels={"Sinh lực","Sức mạnh","Sức bền","Trí lực","Ma lực"};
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
    void presets(int y){
        for(int i=0;i<3;i++){
            int idx=i;
            button(163+i*100,y,94,19,FxOptions.presetName(i),SpellMotion.quality()==i,true,()->{
                FxOptions.preset(idx);rebuildWidgets();
            });
        }
    }
    void fxButtons(){
        presets(60);
        for(var option:FxOptions.Layer.values()){
            int i=option.ordinal();
            button(163+(i%2)*150,103+(i/2)*26,144,21,option.label(),!option.inherited(),true,()->{
                option.cycle();rebuildWidgets();
            });
        }
        button(313,181,144,21,SpellMotion.zoomEnabled()?"Đổi FOV • Bật":"Đổi FOV • Tắt",
            SpellMotion.zoomEnabled(),true,()->{SpellMotion.change("fov");rebuildWidgets();});
        btn(163,264,144,"Theo mức chung",true,()->{FxOptions.clearOverrides();rebuildWidgets();});
        btn(313,264,144,"< Quay lại",true,()->{fxOpen=false;rebuildWidgets();});
    }
    protected void init(){
        zoom=Math.min((width-4f)/W,(height-4f)/H);
        left=(int)((width-W*zoom)/2);top=(int)((height-H*zoom)/2);
        if(state==null)return;
        if(epoch!=state[12]){epoch=state[12];Arrays.fill(draft,0);confirm=false;inspectTier=0;}
        for(int i=0;i<tabs.length;i++){
            int j=i;
            button(158+51*i,11,50,18,tabs[i],i==tab,true,()->{
                tab=j;shaderOpen=fxOpen=false;confirm=false;inviteView=false;inspectTier=0;if(j==4)send("team");rebuildWidgets();
            });
        }
        btn(49,165,60,hideArmor?"Hiện giáp":"Ẩn giáp",true,()->{hideArmor=!hideArmor;rebuildWidgets();});
        if(tab==0){
            for(int i=0;i<draft.length;i++){
                int j=i;
                btn(420,51+23*i,18,"−",draft[i]>0,()->edit(j,-1));
                btn(442,51+23*i,18,"+",value(i)<limit(i)&&state[5]>used(),()->edit(j,1));
            }
            btn(159,271,112,confirm?"Dùng 1 mảnh tím":"Đặt lại điểm",state[20]==0&&Arrays.stream(Sol.slots).anyMatch(i->state[i]>0),()->{
                if(confirm)send(epoch+",reset,0,0,0,0");confirm=!confirm;rebuildWidgets();
            });
            btn(321,271,52,"Hủy",confirm||used()>0,()->{confirm=false;Arrays.fill(draft,0);rebuildWidgets();});
            button(377,271,85,17,"Áp dụng",true,used()>0&&!confirm,()->send(epoch+","+String.join(",",Arrays.stream(draft).mapToObj(String::valueOf).toList())));
        }else if(tab==1){
            for(int i=1;i<=3;i++){
                int j=i;
                button(168+100*(i-1),77,84,18,"C"+i+(i==tier()?" • Hiện tại":i<tier()?" • Đã qua":" • Xem thử"),preview()==i,true,()->{inspectTier=j;rebuildWidgets();});
            }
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
            boolean unlocked=SolMagicClientState.mastery>=a.unlockLevel();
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
            if(fxOpen)fxButtons();
            else if(shaderOpen)shaderButtons();
            else{
                btn(347,69,110,"Shader  >",true,()->{shaderOpen=true;rebuildWidgets();});
                presets(192);
                btn(347,164,110,"Chỉnh từng lớp  >",true,()->{fxOpen=true;rebuildWidgets();});
                button(368,222,89,18,SpellMotion.reduced()?"Tạm tắt":SpellMotion.shaking()?"Bật":"Tắt",
                    SpellMotion.shaking()&&!SpellMotion.reduced(),!SpellMotion.reduced(),()->{SpellMotion.change("shake");rebuildWidgets();});
                button(368,247,89,18,SpellMotion.reduced()?"Bật":"Tắt",SpellMotion.reduced(),true,()->{SpellMotion.change("flash");rebuildWidgets();});
                btn(347,134,110,hideArmor?"Hiện giáp":"Ẩn giáp",true,()->{hideArmor=!hideArmor;rebuildWidgets();});
            }
        }else{
            if(team.length<5){
                btn(260,120,100,"Tạo Tổ Đội",true,()->send("party:create"));
                return;
            }
            boolean inParty=team[1].equals("party");
            String leaderId=team[3];
            boolean isLeader=minecraft.player!=null&&leaderId.equals(minecraft.player.getUUID().toString());
            boolean ff=team[4].equals("1");
            if(!inParty){
                inviteView=false;
                java.util.List<String[]> invites=new java.util.ArrayList<>();
                for(int i=5;i<team.length;i++)if(team[i].startsWith("I,"))invites.add(team[i].split(",",-1));
                btn(250,74,120,"Tạo Tổ Đội",true,()->send("party:create"));
                page=Math.clamp(page,0,Math.max(0,(invites.size()-1)/4));
                for(int i=0;i<4&&i+page*4<invites.size();i++){
                    String[] inv=invites.get(i+page*4);
                    if(inv.length<4)continue;
                    int y=118+32*i;
                    String pid=inv[1];
                    button(336,y+5,58,19,"Nhận",true,true,()->send("party:accept:"+pid));
                    button(398,y+5,58,19,"Từ chối",false,true,()->send("party:decline:"+pid));
                }
                btn(160,266,25,"<",page>0,()->{page--;rebuildWidgets();});
                btn(219,266,25,">",(page+1)*4<invites.size(),()->{page++;rebuildWidgets();});
            }else{
                java.util.List<String[]> members=new java.util.ArrayList<>();
                java.util.List<String[]> online=new java.util.ArrayList<>();
                for(int i=5;i<team.length;i++){
                    if(team[i].startsWith("M,"))members.add(team[i].split(",",-1));
                    else if(team[i].startsWith("O,"))online.add(team[i].split(",",-1));
                }
                if(inviteView){
                    page=Math.clamp(page,0,Math.max(0,(online.size()-1)/5));
                    for(int i=0;i<5&&i+page*5<online.size();i++){
                        String[] o=online.get(i+page*5);
                        if(o.length<3)continue;
                        int y=66+32*i;
                        String tid=o[1];
                        button(390,y+5,64,19,"Mời",true,true,()->send("party:invite:"+tid));
                    }
                    btn(160,266,25,"<",page>0,()->{page--;rebuildWidgets();});
                    btn(219,266,25,">",(page+1)*5<online.size(),()->{page++;rebuildWidgets();});
                    btn(370,266,90,"Quay lại",true,()->{inviteView=false;page=0;rebuildWidgets();});
                }else{
                    page=Math.clamp(page,0,Math.max(0,(members.size()-1)/5));
                    for(int i=0;i<5&&i+page*5<members.size();i++){
                        String[] m=members.get(i+page*5);
                        if(m.length<8)continue;
                        int y=64+32*i;
                        String mid=m[1];
                        if(isLeader&&!mid.equals(leaderId)){
                            button(415,y+5,40,19,"Kick",false,true,()->send("party:kick:"+mid));
                        }
                    }
                    btn(160,266,24,"<",page>0,()->{page--;rebuildWidgets();});
                    btn(210,266,24,">",(page+1)*5<members.size(),()->{page++;rebuildWidgets();});
                    button(240,266,54,20,"Mời",false,true,()->{inviteView=true;page=0;rebuildWidgets();});
                    if(isLeader){
                        button(298,266,80,20,ff?"PvP: Bật":"PvP: Tắt",ff,true,()->send("party:ff"));
                        button(382,266,79,20,"Giải tán",false,true,()->send("party:disband"));
                    }else{
                        button(372,266,89,20,"Rời đội",false,true,()->send("party:leave"));
                    }
                }
            }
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
        Choice.model(g,11,3,13,65,142,162,r(),preview(),rotation,hideArmor,30f);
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
        label(g,162,170,"Hồi thể lực   +"+(15+2*value(2))+"%",JADE);
        right(g,460,170,"Sức bền   +"+value(2)+" thể lực",GOLD);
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
        String help=confirm?"Đặt lại toàn bộ bằng 1 mảnh thạch anh tím":state[20]>0?"Giao tranh • Khóa đặt lại":room==0?"Đã đạt giới hạn • Prestige để mở thêm": "Shift ±5   •   Ctrl tối đa   •   +3 điểm mỗi cấp";
        label(g,161,259,help,confirm?GOLD:MUTED);
    }
    record Cost(boolean previous,boolean upgrade,boolean relic,boolean stage,boolean safe){
        boolean ready(){return safe&&stage&&relic;}
    }
    Cost evolution;
    Cost cost(){
        var inv=minecraft.player.getInventory();
        int cur=tier();
        return new Cost(inv.countItem(SolItems.relicItem(r(),cur))>0,
            inv.countItem(SolItems.upgradeItem(r(),cur+1))>0,RelicRecipes.hasProof(inv,r(),cur+1),
            RelicRecipes.stage(cur+1,state[0],state[4]),state[20]==0);
    }
    void paymentRow(GuiGraphics g,int i,net.minecraft.world.item.Item item,boolean enough,boolean done){
        int y=184+19*(i-1);
        g.renderItem(item.getDefaultInstance(),164,y+1);
        label(g,186,y+5,font.plainSubstrByWidth(item.getDescription().getString(),210),enough?PALE:MUTED);
        right(g,456,y+5,done?"Đã ghép":enough?"Đủ":"Thiếu",done||enough?JADE:0xffcf8873);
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
        label(g,162,169,"Vượt "+(cur==1?"Sao Hỏa":"Sao Thiên Vương")+" • RPG "+state[4]+"/"+(cur==1?15:28),e.stage()?JADE:PALE);
        right(g,459,169,e.stage()?"Đủ mốc":"Chưa đủ mốc",e.stage()?JADE:MUTED);
        paymentRow(g,1,SolItems.relicItem(r(),cur),e.previous(),e.relic());
        paymentRow(g,2,SolItems.upgradeItem(r(),cur+1),e.upgrade(),e.relic());
        g.renderItem(SolItems.relicItem(r(),cur+1).getDefaultInstance(),164,223);
        label(g,186,227,"Ghép thành "+Sol.RELIC_NAMES[r()][cur],e.relic()?JADE:GOLD);
        center(g,310,247,!e.safe()?"Tạm khóa khi giao tranh":!e.stage()?"Được chế trước • Chưa đủ điều kiện tiến hóa":e.relic()?"Tiến hóa giữ lại Thánh Vật":"Ghép hai món trên bàn chế tạo • Xem JEI",e.ready()?JADE:GOLD);
        label(g,163,270,"Tự chế C1–C3 • Xem JEI",MUTED);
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
            label(g,163,169,"HIỆU ỨNG KỸ NĂNG",GOLD);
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
        String headTitle=power.name()+(power.title()!=null&&!power.title().isEmpty()?" · "+power.title():"")+" • Cấp "+SolMagicClientState.rpgLevel();
        line(g,39,font.plainSubstrByWidth(headTitle,282));
        int mastery=SolMagicClientState.mastery, need=sol.magic.Mastery.cost(mastery), xp=SolMagicClientState.masteryXp;
        int progress=mastery>=50?10:xp*10/need;
        label(g,163,233,"Mastery  "+mastery+"/50",GOLD);
        label(g,369,233,mastery>=50?"Tối đa":xp+" / "+need+" XP",JADE);
        for(int i=0;i<10;i++){
            int x=163+i*30;
            g.fill(x,247,x+27,255,LINE);
            g.fill(x+1,248,x+26,254,i<progress?JADE:0xff302a23);
            if(i<progress)g.fill(x+1,248,x+26,250,0xffa8f3db);
        }
        if(mastery<50&&skill>=0&&skill<power.skills().size())
            label(g,163,258,sol.magic.Mastery.training(power.skills().get(skill).slug()),MUTED);
        var pass=power.passive();
        g.drawWordWrap(font,Component.literal("Nội tại: "+pass.name()+" — "+pass.description()),162,54,298,PALE);
        for(int i=0;i<Math.min(5,power.skills().size());i++){
            var a=sol.magic.SolMagicClient.display(power,i);
            boolean locked=sol.magic.SkillIcons.beastLock(a)||SolMagicClientState.mastery<a.unlockLevel();
            if(locked)EclipseHud.glyph(g,169,94+29*i,MUTED,28,34,34,127,119,119,127);
            else g.blit(sol.magic.SkillIcons.texture(a),165,90+29*i,0f,0f,16,16,16,16);
            if(i==SolMagicClientState.activeSlot())gem(g,208,98+i*29,GOLD);
        }
        if(skill<0||skill>=power.skills().size())return;
        var a=sol.magic.SolMagicClient.display(power,skill);
        String tag=a.status()==SolMagicRegistry.ImplStatus.COMPLETE?"":" [Dữ liệu]";
        label(g,220,94,font.plainSubstrByWidth(a.name()+tag,238),GOLD);
        var lines=font.split(Component.literal(a.mechanics()),238);
        int skip=Math.min(Math.max(0,lines.size()-7),scroll);
        for(int i=skip;i<Math.min(lines.size(),skip+7);i++)g.drawString(font,lines.get(i),220,107+(i-skip)*10,PALE);
        if(lines.size()>7)label(g,445,171,"↕",GOLD);
        label(g,220,181,"Tiêu hao   "+a.manaCost()+(a.slug().equals("goi_linh")?" Mana/s":" Mana"),JADE);
        int cooldown=sol.magic.SolPlayerMagic.cooldownTicks(a.cooldownTicks(),mastery-power.skills().get(skill).unlockLevel());
        label(g,220,197,"CD   "+num(cooldown/20d)+"s    •    Mastery "+a.unlockLevel(),MUTED);
        label(g,220,214,a.slug().equals("che_chu")?"C đặt/thu linh  •  Shift + C tới linh":switch(a.castMode()){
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
        if(team.length<5){label(g,164,52,"Đang tải tổ đội…",MUTED);return;}
        boolean inParty=team[1].equals("party");
        String leaderId=team[3];
        if(!inParty){
            line(g,42,"TỔ ĐỘI SOL   •   Chưa có đội");
            center(g,310,60,"Tạo tổ đội để bảo vệ đồng đội & đi boss chung",MUTED);
            java.util.List<String[]> invites=new java.util.ArrayList<>();
            for(int i=5;i<team.length;i++)if(team[i].startsWith("I,"))invites.add(team[i].split(",",-1));
            line(g,102,"Lời mời đang chờ ("+invites.size()+")");
            if(invites.isEmpty()){
                center(g,310,160,"Chưa có lời mời nào.",MUTED);
            }else{
                for(int i=0;i<4&&i+page*4<invites.size();i++){
                    String[] inv=invites.get(i+page*4);
                    if(inv.length<4)continue;
                    int y=118+32*i;
                    cut(g,160,y,301,29,0xff151313);
                    label(g,168,y+5,font.plainSubstrByWidth(inv[2],160),GOLD);
                    label(g,168,y+16,"Từ: "+inv[3],MUTED);
                }
            }
            center(g,202,271,""+(page+1),GOLD);
            return;
        }
        java.util.List<String[]> members=new java.util.ArrayList<>();
        java.util.List<String[]> online=new java.util.ArrayList<>();
        for(int i=5;i<team.length;i++){
            if(team[i].startsWith("M,"))members.add(team[i].split(",",-1));
            else if(team[i].startsWith("O,"))online.add(team[i].split(",",-1));
        }
        if(inviteView){
            line(g,42,"MỜI NGƯỜI CHƠI   •   "+online.size()+" online");
            if(online.isEmpty()){
                center(g,310,145,"Không có người chơi tự do nào đang online.",MUTED);
            }else{
                for(int i=0;i<5&&i+page*5<online.size();i++){
                    String[] o=online.get(i+page*5);
                    if(o.length<3)continue;
                    int y=66+32*i;
                    cut(g,160,y,301,29,0xff151313);
                    try{
                        var info=minecraft.getConnection().getPlayerInfo(UUID.fromString(o[1]));
                        if(info!=null)net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g,info.getSkin(),165,y+5,19);
                    }catch(IllegalArgumentException ignored){}
                    label(g,191,y+10,o[2],PALE);
                }
            }
            center(g,202,271,""+(page+1),GOLD);
            return;
        }
        boolean isLeader=minecraft.player!=null&&leaderId.equals(minecraft.player.getUUID().toString());
        line(g,42,font.plainSubstrByWidth(team[2],175)+"   •   "+members.size()+"/8");
        for(int i=0;i<5&&i+page*5<members.size();i++){
            String[] row=members.get(i+page*5);
            if(row.length<8)continue;
            int y=64+32*i;
            cut(g,160,y,301,29,0xff151313);
            try{
                var info=minecraft.getConnection().getPlayerInfo(UUID.fromString(row[1]));
                if(info!=null)net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g,info.getSkin(),165,y+5,19);
            }catch(IllegalArgumentException ignored){}
            boolean lead=row[1].equals(leaderId);
            label(g,191,y+5,(lead?"★ ":"")+row[2],lead?GOLD:PALE);
            if(row[3].equals("1")){
                int raceIdx=Math.clamp(Integer.parseInt(row[5]),0,names.length-1);
                label(g,191,y+16,"Cấp "+row[4]+"   "+names[raceIdx],MUTED);
                int maxX=isLeader&&!lead?409:453;
                right(g,maxX,y+5,row[6]+"/"+row[7]+" HP",JADE);
                bar(g,maxX-96,y+17,96,Double.parseDouble(row[6])/Math.max(1,Double.parseDouble(row[7])),0,0xff51ae72);
            }else right(g,isLeader&&!lead?409:453,y+9,"Ngoại tuyến",MUTED);
        }
        center(g,197,271,""+(page+1),GOLD);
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
        if(tab==5&&fxOpen){
            line(g,41,"HIỆU ỨNG KỸ NĂNG");
            label(g,163,88,"NGUỒN VÀ LỚP TRANG TRÍ",GOLD);
            label(g,163,214,"Chung dùng mức đã chọn ở trên.",PALE);
            label(g,163,229,"Tắt lớp phụ vẫn giữ dấu nguy hiểm.",MUTED);
            label(g,163,244,"Lưu ngay trên máy này.",JADE);
        }else switch(tab){case 1->racePage(g);case 2->skills(g);case 3->passive(g);case 4->party(g);case 5->settingsPage(g);}
        g.pose().popPose();
        if(ux(mx)>=10&&ux(mx)<149&&uy(my)>=265&&uy(my)<287)
            g.renderComponentTooltip(font,java.util.List.of(
                Component.literal("§6EXP nhân vật • Cấp tối đa 50"),
                Component.literal("Hạ quái, boss, thú trưởng thành (+2 XP),"),
                Component.literal("dọn lõi dungeon SOL và làm nhiệm vụ."),
                Component.literal("Mỗi cấp nhận 3 điểm chỉ số."),
                Component.literal("Mastery chỉ tăng khi dùng kỹ năng.")),mx,my);
        if(tab==2&&SolMagicClientState.currentPower()!=null&&ux(mx)>=163&&ux(mx)<461&&uy(my)>=231&&uy(my)<269){
            g.renderComponentTooltip(font,java.util.List.of(
                Component.literal("§6Mastery • Sát thương kỹ năng"),
                Component.literal("Thú trưởng thành chưa có chủ"),
                Component.literal("Trúng +1 XP • Kết liễu +2 XP"),
                Component.literal("Trúng quái +1 XP • Trúng boss +3 XP"),
                Component.literal("Mỗi mục tiêu tính một lần mỗi giây."),
                Component.literal("§eKết liễu thay cho điểm đánh trúng"),
                Component.literal("Quái +5 XP • Mini boss +40 XP"),
                Component.literal("Hộ Vệ +80 XP • Chủ Điện +150 XP"),
                Component.literal("Dịch chuyển thành công +1 XP")),mx,my);
        }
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
}
