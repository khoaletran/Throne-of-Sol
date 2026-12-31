package sol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class NpcScreen extends Screen {
    static final int W=420,H=66,ROWS=3;
    static final int GOLD=Choice.GOLD;
    final int who,td,race,flags;
    final java.util.List<String> memories=new java.util.ArrayList<>();
    int page,segment;
    java.util.List<net.minecraft.util.FormattedCharSequence> lines;
    record Action(String label,boolean primary,Runnable run){}
    final java.util.List<Action> actions=new java.util.ArrayList<>();

    public static boolean reading(){
        Screen screen=Minecraft.getInstance().screen;
        return screen instanceof NpcScreen || screen instanceof RitualScreen || screen instanceof RitualScreen.CardScreen;
    }
    float zoom=1f,left,top;
    boolean archive,extra;
    NpcScreen(int who,int td,int race,int flags){
        super(Component.literal(SolText.tr("solrpg.npc.screen_title","Nhiệm vụ")));
        this.who=who;this.td=td;this.race=race;this.flags=flags;
        archive=who==3;
        if(who==0||archive)loadMemories();
    }
    void loadMemories(){
        boolean vi=Minecraft.getInstance().getLanguageManager().getSelected().startsWith("vi");
        String path=vi?"/sol-archive.txt":"/sol-archive_en.txt";
        var stream=NpcScreen.class.getResourceAsStream(path);
        if(stream==null&&!vi)stream=NpcScreen.class.getResourceAsStream("/sol-archive.txt");
        if(stream==null)return;
        try(var in=stream){
            for(String row:new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).lines().toList()){
                if(row.isBlank())continue;
                var f=row.split("[|]",3);
                int mask=Integer.parseInt(f[1]);
                if(td>=Integer.parseInt(f[0])&&(flags&mask)==mask)memories.add(f[2]);
            }
        }catch(java.io.IOException err){throw new IllegalStateException(err);}
    }
    static void receive(String data){
        String[] f=data.split("[|]",6);
        Minecraft.getInstance().setScreen(new NpcScreen(Integer.parseInt(f[1]),Integer.parseInt(f[2]),Integer.parseInt(f[3]),Integer.parseInt(f[4])));
    }
    static void send(int id){PacketDistributor.sendToServer(new Sol.Action(id));}
    void button(int a,int v,int w,String text,boolean lit,Runnable run){
        addRenderableWidget(new Button(a,v,w,18,Component.literal(text),b->run.run(),m->m.get()){
            protected void renderWidget(GuiGraphics g,int mx,int my,float t){
                boolean hot=isHoveredOrFocused();
                Choice.cut(g,getX(),getY(),w,18,hot?GOLD:lit?Choice.JADE:Choice.LINE);
                Choice.cut(g,getX()+1,getY()+1,w-2,16,hot?0xff493722:lit?0xff153932:0xff27211e);
                g.drawCenteredString(font,text,getX()+w/2,getY()+5,lit?Choice.JADE:Choice.PALE);
            }
        });
    }
    void change(){segment=0;rebuildWidgets();}
    int ux(double a){return (int)Math.floor((a-left)/zoom);}
    int uy(double b){return (int)Math.floor((b-top)/zoom);}
    protected void init(){
        actions.clear();
        if(archive){
            if(page>0)actions.add(new Action(SolText.tr("solrpg.npc.btn.prev","Trước"),false,()->{page--;change();}));
            if(page+1<memories.size())actions.add(new Action(SolText.tr("solrpg.npc.btn.next","Sau"),false,()->{page++;change();}));
            if(who==0)actions.add(new Action(SolText.tr("solrpg.npc.btn.back_quest","Về nhiệm vụ"),true,()->{archive=false;change();}));
        }else{
            if(who==0&&td==0&&race>0)actions.add(new Action(SolText.tr("solrpg.npc.btn.pledge","Lập lời thề"),true,()->send(1)));
            if(who==0&&td==1)actions.add(new Action(SolText.tr("solrpg.npc.btn.overworld","Xuống Hạ Giới"),true,()->{onClose();send(6);}));
            if(who==2&&td>=1)actions.add(new Action(td==1?SolText.tr("solrpg.npc.btn.train_start","Bắt đầu tập"):SolText.tr("solrpg.npc.btn.train_retry","Tập lại"),true,()->{onClose();send(2);}));
            if(who==0&&td>=10&&td<=70&&td%10==0)actions.add(new Action(SolText.tr("solrpg.npc.btn.next_seal","Nhận ấn tiếp theo"),true,()->send(3)));
            if(who==0&&td==80)actions.add(new Action(SolText.tr("solrpg.npc.btn.enter_hall","Vào đại điện"),true,()->{onClose();send(4);}));
            if(who==0&&!memories.isEmpty()){
                int seenArch=0;
                try{seenArch=Integer.parseInt(QuestOverlay.prefs.getProperty("seenArchive","0"));}catch(NumberFormatException ignored){}
                boolean newArch=memories.size()>seenArch;
                String archLbl=SolText.tr("solrpg.npc.btn.archive","Hồi âm")+(newArch?" • !":"");
                actions.add(new Action(archLbl,newArch,()->{
                    if(newArch){QuestOverlay.prefs.setProperty("seenArchive",""+memories.size());QuestOverlay.save();}
                    archive=true;change();
                }));
            }
            if(who==0&&td>=40&&td<80){
                int tier=td<50?1:td<70?2:3;
                int seenConf=0;
                try{seenConf=Integer.parseInt(QuestOverlay.prefs.getProperty("seenConfront","0"));}catch(NumberFormatException ignored){}
                boolean newConf=tier>seenConf;
                String confLbl=extra?SolText.tr("solrpg.npc.btn.back","Quay lại"):SolText.tr("solrpg.npc.btn.confront","Đối chất")+(newConf?" • !":"");
                actions.add(new Action(confLbl,!extra&&newConf,()->{
                    if(!extra&&newConf){QuestOverlay.prefs.setProperty("seenConfront",""+tier);QuestOverlay.save();}
                    extra=!extra;change();
                }));
            }
            actions.add(new Action(SolText.tr("solrpg.npc.btn.quests","Sổ nhiệm vụ"),net.neoforged.fml.ModList.get().isLoaded("ftbquests"),()->{onClose();if(net.neoforged.fml.ModList.get().isLoaded("ftbquests"))FtbCompat.openQuestsGui();}));
        }
        zoom=Math.min(1f,Math.min((width-16f)/W,(height*.4f-12)/(H+29)));
        left=(width-W*zoom)/2f;
        top=height-12-H*zoom;
        lines=font.split(Component.literal(body()),W-32);
        segment=Math.min(segment,pages()-1);
        button(W-23,-1,19,"×",false,this::onClose);
        for(int i=0;i<actions.size();i++){
            Action a=actions.get(i);
            button(W-128,-32-(actions.size()-i)*21,128,a.label(),a.primary(),a.run());
        }
    }
    int pages(){return Math.max(1,(lines.size()+ROWS-1)/ROWS);}
    void turn(int delta){segment=Math.clamp(segment+delta,0,pages()-1);}
    String body(){
        if(archive)return memories.isEmpty()?SolText.tr("solrpg.npc.archive_empty","Chưa có lời chứng."):memories.get(page);
        return switch(who){
            case 0->extra?confrontLine(td):guideLine(td)+(td==0?"\n"+raceVow(race):"");
            case 2->kaelLine(td);
            default->SolText.tr("solrpg.npc.shadow","Đừng rút kiếm với ta. Ta chỉ là phần ký ức hắn vứt lại trước khi bước lên ngai — phần duy nhất còn nhớ rằng ánh sáng sinh ra để chia sẻ, không phải để cất vào kho. Đi qua cửa bắc và đọc bốn Vọng Âm trước khi đối diện hắn, để lưỡi kiếm của ngươi không run tay.");
        };
    }
    String goal(){return goal(td,who);}
    static String worldName(int i){
        return i>=0&&i<Routes.worlds.length?SolText.tr("solrpg.planet."+i,Routes.worlds[i]):SolText.tr("solrpg.planet.sun","Mặt Trời");
    }
    static String goal(int td,int who){
        var pl=Minecraft.getInstance().player;
        String dim=pl==null?"":pl.level().dimension().location().toString();
        boolean abbey=dim.equals("sol:tuvien");
        if(!abbey&&td==0)return SolText.tr("solrpg.goal.return_abbey","Dùng Waystone về Tu Viện Quang Miện. Gặp Dẫn Đường.");
        if(td==0)return SolText.tr("solrpg.goal.td0","Gặp Dẫn Đường ở giữa sảnh. Nhấn chuột phải và chọn Lập lời thề. ([K] Nhân vật • [M] Bản đồ)");
        if(td==1)return abbey?SolText.tr("solrpg.goal.td1_abbey","Dùng Waystone Tu Viện (hoặc gặp Dẫn Đường) xuống Làng Hạ giới. ([K] • [M])"):SolText.tr("solrpg.goal.td1_ow","Đi theo chỉ đường (300–500m) tới Võ Đài Tro Tàn gặp Kael ([R] Chiến đấu • [Chuột Phải] Đỡ • [Left Alt] Dash).");
        if(td>=81)return SolText.tr("solrpg.goal.done","Tám chiếc chuông đã ngân cùng một nhịp. Gặp Dẫn Đường để đọc lại lời chứng.");
        if(td==80){
            if(dim.equals("sol:nhat")||who==5){
                if(pinStage==80&&direct==2)return SolText.tr("solrpg.goal.sun_pillar","Đến trụ phía Bắc đối diện Kẻ Giữ Ngai và Sol-Aureon.");
                if(pinStage==80&&direct==1)return SolText.tr("solrpg.goal.sun_ring","Khảo sát vòng đá quanh ngai cũ và ghép 8 di chứng.");
                return SolText.tr("solrpg.goal.sun_echoes","Đọc bốn Vọng Âm trên đường đến đại điện.");
            }
            return SolText.tr("solrpg.goal.sun_enter","Gặp Dẫn Đường tại Tu Viện để vào đại điện.");
        }
        int i=td/10;
        if(td%10>=5&&!dim.equals(Routes.dims[i]))return abbey?
            SolText.tr("solrpg.goal.depart","Nhấn chuột phải vào ổ khóa trên bệ %s để khởi hành.",worldName(i)):
            SolText.tr("solrpg.goal.return_planet","Tìm Waystone để trở lại %s.",worldName(i));
        return switch(td%10){
            case 0,1->abbey?SolText.tr("solrpg.goal.next_seal","Gặp Dẫn Đường. Chọn Nhận ấn tiếp theo."):SolText.tr("solrpg.goal.return_medal","Mang huy hiệu về Tu Viện bằng Đá Dịch Chuyển. Gặp Dẫn Đường.");
            case 2->!dim.equals("minecraft:overworld")?
                (abbey?SolText.tr("solrpg.goal.waystone_ow","Nhấn chuột phải vào Waystone. Chọn Làng Hạ giới."):SolText.tr("solrpg.goal.find_waystone_ow","Tìm Waystone để về Hạ Giới (Overworld).")):
                SolText.tr("solrpg.goal.use_seal","Cầm Ấn %s trên tay chính, nhấn chuột phải để tìm phế tích.",worldName(i));
            case 3->!dim.equals("minecraft:overworld")?
                (abbey?SolText.tr("solrpg.goal.waystone_ow","Nhấn chuột phải vào Waystone. Chọn Làng Hạ giới."):SolText.tr("solrpg.goal.find_waystone_ow","Tìm Waystone để về Hạ Giới (Overworld).")):
                SolText.tr("solrpg.goal.ruin","Giải ấn tại phế tích, gõ trụ giữa sân rồi hạ kẻ giữ chìa.");
            case 4->abbey?SolText.tr("solrpg.goal.put_key","Cầm chìa ở tay chính, nhấn chuột phải lên ổ khóa bệ %s. Chạm lại để đi.",worldName(i)):SolText.tr("solrpg.goal.bring_key","Về Tu Viện bằng Waystone và đặt chìa vào bệ %s.",worldName(i));
            case 5->trail==i+1&&direct==0?SolText.tr("solrpg.goal.trail_village","Theo chấm đến làng. Chạm Waystone hoặc dùng Ấn Hành Tinh để chuyển hướng đến đền."):trail==i+1?SolText.tr("solrpg.goal.trail_temple","Đến đền và chạm Waystone để ghi dấu."):SolText.tr("solrpg.goal.read_ledger","Đến Sổ trong đền. Nhấn chuột phải để đọc lời chứng.");
            case 6->SolText.tr("solrpg.goal.read_stele","Tìm Bia ở sân đền để đọc lời chứng thứ hai.");
            case 7->SolText.tr("solrpg.goal.read_well","Tìm Giếng để đọc lời chứng cuối cùng.");
            case 8->SolText.tr("solrpg.goal.open_seal","Theo cột sáng trong sân để hoàn thành nghi thức mở ấn.");
            default->BossCombat.minor(i)!=null?SolText.tr("solrpg.goal.boss_two","Vào điện, hạ Kẻ Giữ Ấn rồi đối diện %s.",BossCombat.titles[i]):SolText.tr("solrpg.goal.boss_one","Vào điện, chạm trụ cửa Bắc để đối diện %s.",BossCombat.titles[i]);
        };
    }
    static String pinWorld="",guideTitle="";
    static String[] guideLines=new String[0];
    static long guideUntil;
    static int pinStage=-1,direct,trail;
    static void reset(){
        pin=null;pinWorld="";guideTitle="";
        guideLines=new String[0];guideUntil=0;pinStage=-1;direct=0;trail=0;
    }
    static void receiveGuide(String data){
        var mc=Minecraft.getInstance();
        if(data==null||data.isEmpty()||mc.level==null){guideTitle="";guideLines=new String[0];guideUntil=0;return;}
        int sep=data.indexOf('|');
        guideTitle=sep>=0?data.substring(0,sep):"";
        String body=sep>=0?data.substring(sep+1):data;
        guideLines=body.isEmpty()?new String[0]:body.split("\n");
        guideUntil=mc.level.getGameTime()+55;
    }
    static net.minecraft.world.phys.Vec3 pin;
    static void receivePin(String msg){
        if(msg==null)return;
        var a=msg.split("[|]");
        if(a.length<5)return;
        try{
            String nextWorld=a[1];
            int nextStage=Integer.parseInt(a[2]);
            if(!nextWorld.equals(pinWorld)||nextStage!=pinStage){
                guideTitle="";guideLines=new String[0];guideUntil=0;
            }
            pinWorld=nextWorld;pinStage=nextStage;direct=Integer.parseInt(a[3]);trail=Integer.parseInt(a[4]);
            pin=a.length==8?new net.minecraft.world.phys.Vec3(Integer.parseInt(a[5])+.5,Integer.parseInt(a[6]),Integer.parseInt(a[7])+.5):null;
        }catch(NumberFormatException ignored){}
    }
    static final org.joml.Matrix4f projection=new org.joml.Matrix4f();
    static void project(net.neoforged.neoforge.client.event.RenderLevelStageEvent e){
        if(e.getStage()==net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL)
            projection.set(e.getProjectionMatrix()).mul(e.getModelViewMatrix());
    }
    static void drawPoint(GuiGraphics g,int td,int boxLeft,int boxTop,int boxBottom){
        var m=Minecraft.getInstance();
        if(g.guiWidth()<42||g.guiHeight()<57)return;
        if(pin==null||pinStage!=td||!pinWorld.equals(m.level.dimension().location().toString()))return;
        var camera=m.gameRenderer.getMainCamera();
        double distance=m.player.position().distanceTo(pin);
        if(distance<1.4)return;
        var delta=pin.add(0,2.7,0).subtract(camera.getPosition());
        var v=projection.transform(new org.joml.Vector4f((float)delta.x,(float)delta.y,(float)delta.z,1));
        int w=g.guiWidth(),h=g.guiHeight();
        float x=v.x/Math.max(.001f,v.w),y=-v.y/Math.max(.001f,v.w);
        if(v.w<=0){x=v.x<0?-1:1;y=0;}
        float limit=Math.max(1,Math.max(Math.abs(x),Math.abs(y)));
        int px=Math.clamp(Math.round(w*.5f*(1+x/limit)),21,w-21);
        int py=Math.clamp(Math.round(h*.5f*(1+y/limit)),12,h-45);
        if(px>=boxLeft-14&&py<boxBottom+10&&py>boxTop-16)px=Math.max(21,boxLeft-16);
        if(py<94&&px>w-104)px=w-104;
        if(py<66&&px<155)py=66;
        if(Math.abs(px-w/2)<8&&Math.abs(py-h/2)<10)py=h/2-12;
        Choice.cut(g,px-3,py-3,7,7,0xee211910);
        Choice.cut(g,px-2,py-2,5,5,GOLD);
        g.fill(px-1,py-1,px+2,py+2,0xfffff5c8);
        if(distance>=6){
            String meters=Math.round(distance)+" m";
            int a=m.font.width(meters)/2+3;
            boolean npc=pinWorld.equals("sol:tuvien")&&(td<=1||td%10==0);
            boolean overAim=Math.abs(px-w/2)<a+5&&py<h/2&&py+22>=h/2;
            int top=(npc||overAim)&&py>=20?py-17:py+5;
            Choice.cut(g,px-a,top,2*a+1,12,0xbb151112);
            g.drawCenteredString(m.font,meters,px,top+2,Choice.PALE);
        }
    }
    static void track(GuiGraphics g,int stage){
        QuestOverlay.render(g,stage);
    }
    public boolean mouseClicked(double a,double b,int btn){
        int x=ux(a),y=uy(b);
        if(super.mouseClicked(x,y,btn))return true;
        if(btn==0&&x>=0&&x<W&&y>=0&&y<H){turn(1);return true;}
        return false;
    }
    public boolean keyPressed(int key,int scan,int mods){
        if(key==32||key==257||key==335){
            if(segment+1<pages()||getFocused()==null){turn(1);return true;}
        }
        if(key==263||key==266){turn(-1);return true;}
        if(key==262||key==267){turn(1);return true;}
        return super.keyPressed(key,scan,mods);
    }
    public void render(GuiGraphics g,int mx,int my,float tick){
        g.fillGradient(0,height/2,width,height,0x0006080c,0xdd06080c);
        int u=ux(mx),v=uy(my);
        g.pose().pushPose();g.pose().translate(left,top,0);g.pose().scale(zoom,zoom,1);
        String speaker=archive?SolText.tr("solrpg.npc.speaker.archive","HỒI ÂM"):switch(who){case 0->SolText.tr("solrpg.npc.speaker.guide","DẪN ĐƯỜNG");case 2->SolText.tr("solrpg.npc.speaker.kael","KAEL");default->SolText.tr("solrpg.npc.speaker.shadow","BÓNG CŨ");};
        String title=archive?SolText.tr("solrpg.npc.header.archive","ĐÃ GHI LẠI   %s / %s",(memories.isEmpty()?0:page+1),memories.size()):td>=81?SolText.tr("solrpg.npc.header.done","HOÀN THÀNH"):td<2?SolText.tr("solrpg.npc.header.prologue","MỞ ĐẦU   •   TU VIỆN QUANG MIỆN"):SolText.tr("solrpg.npc.header.chapter","CHƯƠNG %s   •   %s",Math.min(9,td/10+1),(td>=80?SolText.tr("solrpg.planet.sun","Mặt Trời"):worldName(td/10)).toUpperCase(java.util.Locale.ROOT));
        String objective=archive?SolText.tr("solrpg.npc.archive_sub","Lời chứng đã mở theo tiến trình của bạn."):goal();
        boolean clipped=font.width(objective)>W-36;
        Choice.cut(g,0,-29,W,16,0xf3122c29);
        Choice.gem(g,10,-21,Choice.JADE);
        g.drawString(font,clipped?font.plainSubstrByWidth(objective,W-44)+"…":objective,21,-25,Choice.JADE);
        Choice.cut(g,0,0,W,H,0xff967448);
        Choice.cut(g,1,1,W-2,H-2,0xf7161517);
        Choice.cut(g,10,-7,font.width(speaker)+24,19,GOLD);
        Choice.cut(g,11,-6,font.width(speaker)+22,17,0xff402e20);
        g.drawString(font,speaker,22,-1,GOLD);
        g.drawString(font,title,W-32-font.width(title),5,Choice.JADE);
        int first=segment*ROWS;
        for(int i=first;i<Math.min(first+ROWS,lines.size());i++)
            g.drawString(font,lines.get(i),16,19+11*(i-first),Choice.PALE);
        String hint=segment+1<pages()?"Space / Enter   "+(segment+1)+"/"+pages()+" ▾":
                pages()>1?"←   "+pages()+"/"+pages():"";
        int end=W-14-font.width(hint);
        g.fill(16,H-8,end-8,H-7,0xff644d35);
        Choice.gem(g,13,H-8,GOLD);
        g.drawString(font,hint,end,H-13,GOLD);
        for(var widget:children())if(widget instanceof Button b)b.render(g,u,v,tick);
        g.pose().popPose();
        if(clipped&&u>=0&&u<W&&v>=-29&&v<-13)
            g.renderTooltip(font,font.split(Component.literal(objective),Math.min(width-32,260)),mx,my);
    }
    public boolean mouseScrolled(double x,double y,double h,double v){
        turn(-(int)Math.signum(v));return true;
    }
    public boolean isPauseScreen(){return false;}
    static String guideLine(int td) {
        if (td < 10) return SolText.tr("solrpg.npc.guide.0","Ngươi có cảm thấy cái lạnh đang bò dưới sàn đá này không? Mặt Trời không tắt — nó đang nuốt ngược ánh sáng từ tám cõi để tự kéo dài mạng sống. Ta bị trói bởi lời thề cũ, không thể rời Tu Viện. Nếu ngươi bước xuống hạ giới, hãy cầm ngọn lửa nhỏ này: lập lời thề trước, rồi xuống gặp Kael ở võ đài tập luyện.");
        if (td < 20) return SolText.tr("solrpg.npc.guide.1","Ngọn đèn thứ nhất đã sáng. Đừng bận tâm lời oán thán của Hộ Vệ Sao Thủy — sống một mình giữa trưa thiêu trăm năm khiến ai cũng sinh nghi. Về phần chiếc lưỡi chuông... chính ta từng nhờ thợ mang đi sửa trước khi cổng đóng.");
        if (td < 30) return SolText.tr("solrpg.npc.guide.2","Hai ngọn đèn. Hơi ấm đã chạm tới tường đông Tu Viện rồi đấy. Ta từng cân từng giọt nước bốc hơi ở Sao Kim — để chia đều cho tám cõi khỏi cạn kiệt. Kẻ ích kỷ nhìn phép đo nào cũng ra lòng tham thôi.");
        if (td < 40) return SolText.tr("solrpg.npc.guide.3","Ba ngọn đèn. Bão cát ở Sao Hỏa đã che mắt họ quá lâu, đến mức cờ chỉ đường về nhà họ cũng tưởng là cạm bẫy. Mỗi lần ngươi trở về, Tu Viện lại sáng hơn. Đừng dừng lại khi bình minh đã gần kề.");
        if (td < 50) return SolText.tr("solrpg.npc.guide.4","Bốn ngọn đèn — đã đi được nửa đường. Đừng bận tâm chuyện vết khắc trên chuông — chỉ là dấu vết cũ từ thuở dựng viện. Cầm ấn Sao Thổ đi ngay đi.");
        if (td < 60) return SolText.tr("solrpg.npc.guide.5","Năm ngọn đèn. Đúng, Tu Viện này lấy lửa từ những chiếc vành Sao Thổ. Nhưng hỏi thật nhé: giữa để tám cõi chết cóng và gom lửa về một nơi đủ sáng để sống tiếp — ngươi nghĩ ta còn lựa chọn nào khác?");
        if (td < 70) return SolText.tr("solrpg.npc.guide.6","Sáu ngọn đèn. Ngươi trách ta làm một ngôi làng quên mất bình minh... Ngươi chưa từng nếm trải cảm giác tự mình lạnh dần từ trong lõi tim đâu. Chỉ còn Hải Vương và Trái Đất thôi.");
        if (td < 80) return SolText.tr("solrpg.npc.guide.7","Bảy tiếng gọi đi, không một tiếng quay về... Phải, vì ta không cho chúng quay về. Nếu để chúng tản ra, ta sẽ tắt ngay đêm nay. Mang chiếc neo cuối cùng ở Trái Đất về đây!");
        if (td < 81) return SolText.tr("solrpg.npc.guide.8","Ta đã cho ngươi cơ hội đứng dưới mái sáng của ta. Ngươi vẫn chọn nghe lời một gốc cây mục. Ta sẽ kéo cả Tu Viện này về tận lò lửa — để ngươi tận mắt thấy khi Mặt Trời không còn nhân nhượng nữa!");
        return SolText.tr("solrpg.npc.guide.9","Ngọn đèn Tu Viện không còn cháy để giữ riêng cho một người nữa. Tám chiếc chuông đã ngân lại cùng một nhịp trên bầu trời.");
    }

    static String raceVow(int r) {
        return switch (r) {
            case 1 -> SolText.tr("solrpg.npc.vow.1","Huyết thống Người: Đôi tay không mang ấn thiên thể ấy mới chạm được vào tám chiếc khóa.");
            case 2 -> SolText.tr("solrpg.npc.vow.2","Huyết thống Điểu Tộc: Đôi cánh ngươi từng chạm mây Sao Mộc. Đừng để gió hóa thành dao băng.");
            case 3 -> SolText.tr("solrpg.npc.vow.3","Huyết thống Người Lùn: Tổ tiên ngươi đã đúc tám chiếc chuông này dưới hầm sâu.");
            case 4 -> SolText.tr("solrpg.npc.vow.4","Huyết thống Tộc Băng: Thứ đang giết tộc ngươi ngoài kia là cái lạnh không bao giờ tan.");
            case 5 -> SolText.tr("solrpg.npc.vow.5","Huyết thống Thạch Tộc: Đá không biết sợ nóng. Hãy giúp ta giữ tám cõi nứt vỡ lại.");
            case 6 -> SolText.tr("solrpg.npc.vow.6","Huyết thống Triều Tộc: Biển của tộc ngươi đã bắt đầu đông cứng từ đáy.");
            case 7 -> SolText.tr("solrpg.npc.vow.7","Huyết thống Tinh Linh: Đôi tai dài của ngươi nghe được cả tiếng rễ cây khô khát.");
            case 8 -> SolText.tr("solrpg.npc.vow.8","Huyết thống Ác Quỷ: Lửa đen của tộc ngươi từng cháy rực dưới địa cung Sao Kim.");
            case 9 -> SolText.tr("solrpg.npc.vow.9","Huyết thống Long Tộc: Huyết mạch Cổ Long không thể cúi đầu trước bóng đêm.");
            default -> "";
        };
    }

    static String confrontLine(int td){
        if(td<50)return SolText.tr("solrpg.npc.confront.0","[Đối chất] \"Ngươi hỏi vết khắc thứ hai trên chuông sao? Người giữ nhà luôn phải đóng chặt cửa khi bão tới. Đừng chất vấn ta trước khi đi hết nửa chặng đường!\"");
        if(td<70)return SolText.tr("solrpg.npc.confront.1","[Đối chất] \"Giết? Không! Ta đang cắt bỏ những cành khô để giữ sống thân cây! Sao Thủy nứt nẻ, Sao Kim ngập độc, Sao Thiên Vương quên cả màu nắng. Một ngọn nến sắp tàn không thể thắp sáng tám căn phòng!\"");
        return SolText.tr("solrpg.npc.confront.2","[Đối chất] \"Đúng, ta đã khóa bảy cánh cửa. Nếu để tám cõi tự chia nhau ánh sáng, chính ta sẽ tắt ngay đêm nay. Mang chiếc neo cuối cùng về đây — hoặc tự mình bước vào lò lửa!\"");
    }

    static String kaelLine(int td) {
        if (td < 40) return SolText.tr("solrpg.npc.kael.0","Ta là Kael. Đừng tin vào phép màu — tin vào bước chân và lưỡi kiếm. Cầm kiếm hoặc khiên, nhìn thầy và giữ [Chuột Phải] đỡ 3 đòn. Thầy sẽ đứng yên để con lướt 3 lần bằng [Alt trái] + [WASD]. Khi giao chiến, hãy để ý vùng cảnh báo đỏ trên sàn để né đòn kịp lúc!");
        if (td < 70) return SolText.tr("solrpg.npc.kael.1","Những Chúa Tể giữ ấn ngoài kia rất kỷ luật: mỗi khi xuống hai phần ba và một phần ba sinh lực, chúng sẽ đổi nhịp đòn mạnh hơn. Đừng tham chém khi vòng cảnh báo đang thu hẹp — lướt ra khỏi rìa rồi phản công ngay sau nhịp nghỉ!");
        if (td < 81) return SolText.tr("solrpg.npc.kael.2","Kẻ đứng sau tấm màn kia từng mạnh hơn tất cả chúng ta cộng lại. Khi hắn tụ sáng để tự hồi máu hoặc tung đòn quét cả vòng ngai, hãy dồn sát thương ngắt nhịp hoặc rời khỏi vùng đỏ trước khi mặt đất bùng lửa.");
        return SolText.tr("solrpg.npc.kael.3","Hắn chết như một vị vua không chịu bước xuống khỏi ngai. Còn ngươi sống sót để mang bình minh về mà không cần ai ban phát. Kiếm của ta ở Tu Viện này cuối cùng cũng được tra vào vỏ rồi.");
    }

}
