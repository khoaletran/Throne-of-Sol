package sol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class NpcScreen extends Screen {
    static final int W=310,H=212;
    static final int GOLD=Choice.GOLD;
    final int who,td,race,flags;
    final java.util.List<String> memories=new java.util.ArrayList<>();
    int x,y,offset,page,lines;
    boolean archive,extra;
    NpcScreen(int who,int td,int race,int flags){
        super(Component.literal("Nhiệm vụ"));
        this.who=who;this.td=td;this.race=race;this.flags=flags;
        archive=who==3;
        if(who==0||archive)loadMemories();
    }
    void loadMemories(){
        try(var in=NpcScreen.class.getResourceAsStream("/sol-archive.txt")){
            if(in!=null)for(String row:new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).lines().toList()){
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
        addRenderableWidget(new Button(x+a,y+v,w,18,Component.literal(text),b->run.run(),m->m.get()){
            protected void renderWidget(GuiGraphics g,int mx,int my,float t){
                boolean hot=isHoveredOrFocused();
                Choice.cut(g,getX(),getY(),w,18,hot?GOLD:lit?Choice.JADE:Choice.LINE);
                Choice.cut(g,getX()+1,getY()+1,w-2,16,hot?0xff493722:lit?0xff153932:0xff27211e);
                g.drawCenteredString(font,text,getX()+w/2,getY()+5,lit?Choice.JADE:Choice.PALE);
            }
        });
    }
    void change(){offset=0;rebuildWidgets();}
    protected void init(){
        x=(width-W)/2;y=(height-H)/2;
        button(278,10,20,"×",false,this::onClose);
        if(archive){
            if(page>0)button(13,182,50,"Trước",false,()->{page--;change();});
            if(page+1<memories.size())button(67,182,50,"Sau",false,()->{page++;change();});
            if(who==0)button(183,182,114,"Về nhiệm vụ",true,()->{archive=false;change();});
        }else{
            if(who==0&&td==0&&race>0)button(13,182,112,"Lập lời thề",true,()->send(1));
            if(who==0&&td==1)button(13,182,112,"Xuống Hạ Giới",true,()->{onClose();send(6);});
            if(who==2&&td>=1)button(13,182,112,td==1?"Bắt đầu tập":"Tập lại",true,()->{onClose();send(2);});
            if(who==0&&td>=10&&td<=70&&td%10==0)button(13,182,112,"Nhận ấn tiếp theo",true,()->send(3));
            if(who==0&&td==80)button(13,182,112,"Vào đại điện",true,()->{onClose();send(4);});
            if(who==0&&!memories.isEmpty())button(190,10,80,"Hồi âm",false,()->{archive=true;change();});
            if(who==0&&td>=40&&td<80)button(130,182,72,extra?"Quay lại":"Đối chất",false,()->{extra=!extra;change();});
            button(208,182,89,"Sổ nhiệm vụ",net.neoforged.fml.ModList.get().isLoaded("ftbquests"),()->{onClose();if(net.neoforged.fml.ModList.get().isLoaded("ftbquests"))FtbCompat.openQuestsGui();});
        }
        if(offset>0)button(274,42,20,"↑",false,()->{offset--;rebuildWidgets();});
        lines=font.split(Component.literal(body()),248).size();
        if(offset+7<lines)button(274,100,20,"↓",false,()->{offset++;rebuildWidgets();});
    }
    String body(){
        if(archive)return memories.isEmpty()?"Chưa có lời chứng.":memories.get(page);
        return switch(who){
            case 0->extra?"[Đối chất] \"Giết? Không! Ta đang cắt bỏ những cành khô để giữ sống thân cây! Sao Thủy nứt nẻ, Sao Kim ngập độc, Sao Thiên Vương quên cả màu nắng. Một ngọn nến sắp tàn không thể thắp sáng tám căn phòng!\"":guideLine(td)+(td==0?"\n"+raceVow(race):"");
            case 1->extra?"[Hỏi kín] Đêm qua ta soi nét khắc tên thứ hai trên chuông bằng kính lúp và đối chiếu với sổ ký nhận của Dẫn Đường. Nét chữ giống nhau từng đường dao!":aureliusLine(td);
            case 2->kaelLine(td);
            default->"Đừng rút kiếm với ta. Ta chỉ là phần ký ức hắn vứt lại trước khi bước lên ngai — phần duy nhất còn nhớ rằng ánh sáng sinh ra để chia sẻ, không phải để cất vào kho. Đi qua cửa bắc và đọc bốn Vọng Âm trước khi đối diện hắn, để lưỡi kiếm của ngươi không run tay.";
        };
    }
    String goal(){return goal(td,who);}
    static String goal(int td,int who){
        String dim=Minecraft.getInstance().player.level().dimension().location().toString();
        boolean abbey=dim.equals("sol:tuvien");
        if(!abbey&&td==0)return "Dùng Waystone về Tu Viện Quang Miện. Gặp Dẫn Đường.";
        if(td==0)return "Gặp Dẫn Đường ở giữa sảnh. Nhấn chuột phải và chọn Lập lời thề. ([K] Nhân vật • [M] Bản đồ)";
        if(td==1)return abbey?"Dùng Waystone Tu Viện (hoặc gặp Dẫn Đường) xuống Làng Hạ giới. ([K] • [M])":"Đi theo chỉ đường tới Võ Đài Tro Tàn gặp Kael ([R] Chiến đấu • [Chuột Phải] Đỡ • [Left Alt] Dash).";
        if(td>=81)return "Tám chiếc chuông đã ngân cùng một nhịp. Gặp Dẫn Đường để đọc lại lời chứng.";
        if(td==80)return dim.equals("sol:nhat")||who==5?"Đọc bốn Vọng Âm trên đường đến đại điện.":"Gặp Dẫn Đường tại Tu Viện để vào đại điện.";
        int i=td/10;
        if(td%10>=5&&!dim.equals(Routes.dims[i]))return abbey?
            "Nhấn chuột phải vào ổ khóa trên bệ "+Routes.worlds[i]+" để khởi hành.":
            "Tìm Waystone để trở lại "+Routes.worlds[i]+".";
        return switch(td%10){
            case 0,1->abbey?"Gặp Dẫn Đường. Chọn Nhận ấn tiếp theo.":"Mang huy hiệu về Tu Viện bằng Đá Dịch Chuyển. Gặp Dẫn Đường.";
            case 2->abbey?
                "Nhấn chuột phải vào Waystone. Chọn Làng Hạ giới.":
                "Cầm Ấn "+Routes.worlds[i]+" trên tay chính, nhấn chuột phải để tìm phế tích.";
            case 3->"Giải ấn tại phế tích, gõ trụ giữa sân rồi hạ kẻ giữ chìa.";
            case 4->abbey?"Cầm chìa ở tay chính, nhấn chuột phải lên ổ khóa bệ "+Routes.worlds[i]+". Chạm lại để đi.":"Về Tu Viện bằng Waystone và đặt chìa vào bệ "+Routes.worlds[i]+".";
            case 5->trail==i+1&&direct==0?"Theo chấm đến làng. Chạm Waystone hoặc dùng Ấn Hành Tinh để chuyển hướng đến đền.":trail==i+1?"Đến đền và chạm Waystone để ghi dấu.":"Đến Sổ trong đền. Nhấn chuột phải để đọc lời chứng.";
            case 6->"Tìm Bia ở sân đền để đọc lời chứng thứ hai.";
            case 7->"Tìm Giếng để đọc lời chứng cuối cùng.";
            case 8->"Giải cơ chế ở sân trước để mở điện.";
            default->"Vào điện, vượt qua Kẻ Giữ Ấn và Chủ Điện.";
        };
    }
    static String pinWorld="";
    static int pinStage=-1,direct,trail;
    static net.minecraft.world.phys.Vec3 pin;
    static void receivePin(String msg){
        var a=msg.split("[|]");
        pinWorld=a[1];pinStage=Integer.parseInt(a[2]);direct=Integer.parseInt(a[3]);trail=Integer.parseInt(a[4]);
        pin=a.length==8?new net.minecraft.world.phys.Vec3(Integer.parseInt(a[5])+.5,Integer.parseInt(a[6]),Integer.parseInt(a[7])+.5):null;
    }
    static final org.joml.Matrix4f projection=new org.joml.Matrix4f();
    static void project(net.neoforged.neoforge.client.event.RenderLevelStageEvent e){
        if(e.getStage()==net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL)
            projection.set(e.getProjectionMatrix()).mul(e.getModelViewMatrix());
    }
    static void drawPoint(GuiGraphics g,int td,int boxRight,int boxTop,int boxBottom){
        var m=Minecraft.getInstance();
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
        if(px<=boxRight+20&&py<boxBottom+9&&py>boxTop-21)py=Math.max(12,boxTop-22);
        if(py<94&&px>w-104)px=w-104;
        if(py<66&&px<155)py=66;
        if(Math.abs(px-w/2)<8&&Math.abs(py-h/2)<10)py=h/2-12;
        if(EclipseHud.bossBottom>0 && px>=EclipseHud.bossLeft-24 && px<=EclipseHud.bossRight+24
                && py>=EclipseHud.bossTop-18 && py<=EclipseHud.bossBottom+18)
            py=EclipseHud.bossBottom+19;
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
        var mc=Minecraft.getInstance();
        if(stage>=81||mc.player==null||mc.screen!=null)return;
        var font=mc.font;
        int gw=g.guiWidth(),gh=g.guiHeight();
        int hotbarLeft=gw/2-91;
        int availRaw=hotbarLeft-9;
        float scale=gw<420?.72f:gw<580?.84f:1f;
        if(availRaw>=60)scale=Math.min(scale,Math.max(.55f,availRaw/138f));
        int left=5;
        int w=availRaw>=60?Math.min(138,Math.max(96,(int)(availRaw/scale))):138;
        int right=left+w;
        var rows=font.split(Component.literal(goal(stage,-1)),w-16);
        int h=32+rows.size()*10;
        int bottomRaw=availRaw>=60?gh-5:gh-28;
        int y=(int)(bottomRaw/scale)-h;
        drawPoint(g,stage,(int)(right*scale),(int)(y*scale),(int)((y+h)*scale));
        g.pose().pushPose();g.pose().scale(scale,scale,1);
        Choice.cut(g,left,y,w,h,0xce8a693d);Choice.cut(g,left+1,y+1,w-2,h-2,0xe0161314);
        Choice.gem(g,left+9,y+10,Choice.JADE);
        String chapter=stage<2?"Tu Viện":stage>=80?"Mặt Trời":Routes.worlds[stage/10];
        String title="Nhiệm vụ • "+chapter;
        g.drawString(font,font.width(title)<=w-21?title:"C"+(stage/10+1)+" • "+chapter,left+16,y+6,GOLD);
        g.fill(left+7,y+19,right-7,y+20,Choice.LINE);
        for(int i=0;i<rows.size();i++)g.drawString(font,rows.get(i),left+8,y+25+i*10,Choice.PALE);
        g.pose().popPose();
    }
    public void render(GuiGraphics g,int mx,int my,float tick){
        g.fill(0,0,width,height,0xb307090d);
        Choice.cut(g,x,y,W,H,Choice.LINE);Choice.cut(g,x+1,y+1,W-2,H-2,0xff191716);
        for(int a:new int[]{x+3,x+W-4})for(int b:new int[]{y+3,y+H-4})Choice.gem(g,a,b,GOLD);
        String speaker=archive?"HỒI ÂM":switch(who){case 0->"DẪN ĐƯỜNG";case 1->"AURELIUS";case 2->"KAEL";default->"BÓNG CŨ";};
        g.drawString(font,speaker,x+14,y+15,GOLD);
        g.fill(x+12,y+33,x+298,y+34,Choice.LINE);
        var text=font.split(Component.literal(body()),248);
        for(int i=offset;i<Math.min(offset+7,text.size());i++)g.drawString(font,text.get(i),x+16,y+43+11*(i-offset),Choice.PALE);
        if(lines>7)g.drawCenteredString(font,(offset+1)+"/"+(lines-6),x+284,y+75,Choice.MUTED);
        Choice.cut(g,x+12,y+124,286,50,0xff142623);
        String title=archive?"ĐÃ GHI LẠI   "+(memories.isEmpty()?0:page+1)+" / "+memories.size():td>=81?"HOÀN THÀNH":td<2?"MỞ ĐẦU   •   TU VIỆN QUANG MIỆN":"CHƯƠNG "+Math.min(9,td/10+1)+"   •   "+(td>=80?"MẶT TRỜI":Routes.worlds[td/10].toUpperCase(java.util.Locale.ROOT));
        g.drawString(font,title,x+19,y+131,Choice.JADE);
        g.drawWordWrap(font,Component.literal(archive?"Lời chứng đã mở theo tiến trình của bạn.":goal()),x+19,y+145,270,Choice.PALE);
        for(var widget:children())if(widget instanceof Button b)b.render(g,mx,my,tick);
    }
    public boolean mouseScrolled(double x,double y,double h,double v){
        offset=Math.clamp(offset-(int)Math.signum(v),0,Math.max(0,lines-7));rebuildWidgets();return true;
    }
    public boolean isPauseScreen(){return false;}
    static String guideLine(int td) {
        if (td < 10) return "Chào kẻ lữ hành. Mặt Trời đang tắt dần và tám chiếc chuông neo giữ hơi ấm đã câm lặng. Hãy tìm tám chiếc chìa ở thế giới ngoài kia, mang tám Huy Hiệu Chuông về đây — ta sẽ giữ hộ để thắp lại bình minh cho tất cả.";
        if (td < 20) return "Ngọn đèn thứ nhất đã sáng. Đừng bận tâm lời oán thán của Hộ Vệ Sao Thủy — sống một mình giữa trưa thiêu trăm năm khiến ai cũng sinh nghi. Về phần chiếc lưỡi chuông... chính ta từng nhờ thợ mang đi sửa trước khi cổng đóng.";
        if (td < 30) return "Hai ngọn đèn. Hơi ấm đã chạm tới tường đông Tu Viện rồi đấy. Ta từng cân từng giọt nước bốc hơi ở Sao Kim — để chia đều cho tám cõi khỏi cạn kiệt. Kẻ ích kỷ nhìn phép đo nào cũng ra lòng tham thôi.";
        if (td < 40) return "Ba ngọn đèn. Bão cát ở Sao Hỏa đã che mắt họ quá lâu, đến mức cờ chỉ đường về nhà họ cũng tưởng là cạm bẫy. Mỗi lần ngươi trở về, Tu Viện lại sáng hơn. Đừng dừng lại khi bình minh đã gần kề.";
        if (td < 50) return "Bốn ngọn đèn — đã đi được nửa đường. Đừng bận tâm chuyện vết khắc trên chuông — chỉ là dấu vết cũ từ thuở dựng viện. Cầm ấn Sao Thổ đi ngay đi.";
        if (td < 60) return "Năm ngọn đèn. Đúng, Tu Viện này lấy lửa từ những chiếc vành Sao Thổ. Nhưng hỏi thật nhé: giữa để tám cõi chết cóng và gom lửa về một nơi đủ sáng để sống tiếp — ngươi nghĩ ta còn lựa chọn nào khác?";
        if (td < 70) return "Sáu ngọn đèn. Ngươi trách ta làm một ngôi làng quên mất bình minh... Ngươi chưa từng nếm trải cảm giác tự mình lạnh dần từ trong lõi tim đâu. Chỉ còn Hải Vương và Trái Đất thôi.";
        if (td < 80) return "Bảy tiếng gọi đi, không một tiếng quay về... Phải, vì ta không cho chúng quay về. Nếu để chúng tản ra, ta sẽ tắt ngay đêm nay. Mang chiếc neo cuối cùng ở Trái Đất về đây!";
        if (td < 81) return "Ta đã cho ngươi cơ hội đứng dưới mái sáng của ta. Ngươi vẫn chọn nghe lời một gốc cây mục. Ta sẽ kéo cả Tu Viện này về tận lò lửa — để ngươi tận mắt thấy khi Mặt Trời không còn nhân nhượng nữa!";
        return "Ngọn đèn Tu Viện không còn cháy để giữ riêng cho một người nữa. Tám chiếc chuông đã ngân lại cùng một nhịp trên bầu trời.";
    }

    static String raceVow(int r) {
        return switch (r) {
            case 1 -> "Huyết thống Người: Đôi tay không mang ấn thiên thể ấy mới chạm được vào tám chiếc khóa.";
            case 2 -> "Huyết thống Điểu Tộc: Đôi cánh ngươi từng chạm mây Sao Mộc. Đừng để gió hóa thành dao băng.";
            case 3 -> "Huyết thống Người Lùn: Tổ tiên ngươi đã đúc tám chiếc chuông này dưới hầm sâu.";
            case 4 -> "Huyết thống Tộc Băng: Thứ đang giết tộc ngươi ngoài kia là cái lạnh không bao giờ tan.";
            case 5 -> "Huyết thống Thạch Tộc: Đá không biết sợ nóng. Hãy giúp ta giữ tám cõi nứt vỡ lại.";
            case 6 -> "Huyết thống Triều Tộc: Biển của tộc ngươi đã bắt đầu đông cứng từ đáy.";
            case 7 -> "Huyết thống Tinh Linh: Đôi tai dài của ngươi nghe được cả tiếng rễ cây khô khát.";
            case 8 -> "Huyết thống Ác Quỷ: Lửa đen của tộc ngươi từng cháy rực dưới địa cung Sao Kim.";
            case 9 -> "Huyết thống Long Tộc: Huyết mạch Cổ Long không thể cúi đầu trước bóng đêm.";
            default -> "";
        };
    }

    static String aureliusLine(int td) {
        if (td < 10) return "Ta là Aurelius, người chép biên niên cho Tu Viện. Đêm qua có chuyện rất lạ: trên chiếc chuông đồng lưu danh tám Hộ Vệ, sáng nay lại hiện thêm một dòng chữ lạ khắc đè bên dưới từng tên. Nét khắc cháy sém như bị nung bằng lửa Mặt Trời. Trong mỗi điện thờ giờ có tới hai kẻ canh giữ.";
        if (td < 40) return "Ta đã chép lại lời chứng ngươi mang về vào cuốn Hồi Âm. Kỳ lạ thật... trong sử cũ ghi Hộ Vệ Sao Thủy và Dẫn Đường từng là tri kỷ. Tại sao lời chứng lại nghe như hai người đã trở mặt từ trước khi cổng đóng?";
        if (td < 60) return "Đêm qua ta soi nét khắc tên thứ hai trên chuông bằng kính lúp và đối chiếu với sổ ký nhận của Dẫn Đường. Nét chữ giống nhau từng đường dao. Chính người đứng giữa sảnh kia đã gửi lũ Vỏ Ấn đi khóa miệng các Hộ Vệ!";
        if (td < 70) return "Ta vừa đo lại nhiệt độ tám bệ cổng. Ngọn đèn Tu Viện sáng hơn không phải vì Mặt Trời khỏe lại — mà vì nhiệt độ của sáu hành tinh ngươi vừa đi qua đã tụt xuống gần mức đóng băng.";
        if (td < 81) return "Còn mỗi Trái Đất. Đừng cãi nhau với hắn ở đây — trong Tu Viện hắn nắm toàn bộ mạch lửa. Hãy sang Trái Đất, nghe trọn lời Hộ Vệ cuối cùng trước khi hắn kịp khóa nốt cánh cửa thứ tám.";
        return "Tám chiếc chuông đã ngân lại cùng một nhịp rồi, lữ hành ạ. Ánh sáng ngoài kia không còn chói gắt thiêu đốt nữa, mà dịu như buổi sớm thật sự. Lần đầu tiên sau trăm năm, có tiếng chim hót ngoài hiên Tu Viện.";
    }

    static String kaelLine(int td) {
        if (td < 40) return "Ta là Kael. Đừng tin vào phép màu — tin vào bước chân và lưỡi kiếm. Nhấn [R] để sang thế Chiến đấu, giữ [Chuột Phải] để Đỡ (Guard/Parry), nhấn [Left Alt] + [WASD] để Dash (Roll). Khi Chủ Điện xuống nửa sinh lực, chúng sẽ gọi viện binh từ hai cánh!";
        if (td < 70) return "Vết chém trên khiên ngươi từ đám Kẻ Giữ Ấn... Chết tiệt. Đòn bổ chéo này là kiếm pháp cấm vệ của Tu Viện năm xưa — đội quân đã mất tích từ ngày Mặt Trời yếu đi. Họ bị rèn lại thành khóa sắt giữ cửa cho chủ cũ.";
        if (td < 81) return "Kẻ đứng sau tấm màn kia từng mạnh hơn tất cả chúng ta cộng lại. Nhưng hãy nhớ điểm yếu của một kẻ đang hấp hối: hắn sẽ gọi tư tế chữa trị để níu mạng. Chặt đứt đám chữa trị trước, rồi rời xa tâm sáng khi hắn tụ lửa.";
        return "Hắn chết như một vị vua không chịu bước xuống khỏi ngai. Còn ngươi sống sót để mang bình minh về mà không cần ai ban phát. Kiếm của ta ở Tu Viện này cuối cùng cũng được tra vào vỏ rồi.";
    }

}
