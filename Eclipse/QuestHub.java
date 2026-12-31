package sol;

import java.util.*;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.*;
import dev.ftb.mods.ftbquests.net.ClaimAllRewardsMessage;
import dev.ftb.mods.ftbquests.net.ClaimChoiceRewardMessage;
import dev.ftb.mods.ftbquests.net.ClaimRewardMessage;
import dev.ftb.mods.ftbquests.quest.reward.ChoiceReward;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import static sol.Choice.*;
import static sol.QuestBridge.*;

final class QuestHub extends Screen {
    static final int W=504,H=306;
    static final int[] colors={0xe1ba84,0xe7864b,0xb9c674,0xe36d4d,0xbca1ef,0xead29a,0x8bf7ea,0x719cea,0x90ce91,0xffc259,0xb690e2,0xe09a62,0xe07977,0xd4a4ff};
    static final String[] names={"Tu Viện","Sao Thủy","Sao Kim","Sao Hỏa","Sao Mộc","Sao Thổ","Sao Thiên Vương","Sao Hải Vương","Trái Đất","Mặt Trời","Tháp Đèn","Trang bị","Săn Boss","Tam Giới"};
    static String chName(int i){return SolText.tr("solrpg.hub.ch."+i,names[i]);}
    final ClientQuestFile file;
    final TeamData data;
    final Screen fallback;
    int chapter=-1,filter,scroll,maxScroll,mx,my,ox,oy;
    float scale;
    double zoom=1,dx,dy;
    String search="";
    boolean typing,settings;
    Quest detail;
    ChoiceReward choosing;
    int selectedReward=-1;
    long nextClaim;
    boolean claimable(Reward r){
        return !data.areRewardsBlocked() && data.getClaimType(minecraft.player.getUUID(),r).canClaim();
    }
    void claim(Quest q,int index){
        if(detail!=q||!done(q)||net.minecraft.Util.getMillis()<nextClaim)return;
        for(var r:q.getRewards()){
            if(!claimable(r)||!(r instanceof ChoiceReward choice))continue;
            if(choice.getTable()==null){original(q);return;}
            if(choosing!=choice||index<0||index>=choice.getTable().getWeightedRewards().size()){
                choosing=choice;selectedReward=-1;return;
            }
            NetworkManager.sendToServer(new ClaimChoiceRewardMessage(choice.id,index));
            break;
        }
        for(var r:q.getRewards())
            if(!(r instanceof ChoiceReward)&&claimable(r))
                NetworkManager.sendToServer(new ClaimRewardMessage(r.id,true));
        choosing=null;
        nextClaim=net.minecraft.Util.getMillis()+800;
    }
    void choices(){
        var items=choosing.getTable().getWeightedRewards();
        text(SolText.tr("solrpg.hub.pick_reward","CHỌN MỘT PHẦN THƯỞNG"),135,42,348,GOLD);
        for(int i=0;i<items.size();i++){
            int idx=i,x=135+i%2*178,y=65+i/2*44;
            var r=items.get(i).getReward();
            boolean picked=selectedReward==i;
            box(x,y,173,38,picked?JADE:hot(x,y,173,38)?GOLD:LINE,picked?0xff153932:0xff231e1a);
            r.getIcon().draw(g,x+7,y+9,20,20);
            String name=r.getTitle().getString();
            text(name,x+33,y+15,135,picked?JADE:PALE);
            if(hot(x,y,173,38))tooltip=name;
            area(x,y,173,38,()->selectedReward=idx);
        }
        text(SolText.tr("solrpg.hub.pick_reward_warn","Xác nhận xong sẽ không đổi được món đã chọn."),135,248,350,MUTED);
        button(SolText.tr("solrpg.hub.back","← Trở lại"),132,273,78,false,()->choosing=null);
        if(selectedReward>=0)button(SolText.tr("solrpg.hub.confirm_claim","Xác nhận và nhận thưởng"),309,273,180,true,()->claim(detail,selectedReward));
    }
    record Hit(int x,int y,int w,int h,Runnable action){}
    final List<Hit> hits=new ArrayList<>();
    GuiGraphics g;
    String tooltip;
    QuestHub(ClientQuestFile f,Screen old){
        super(Component.literal(SolText.tr("solrpg.hub.title","Thiên đồ")));
        file=f;data=f.selfTeamData;fallback=old;
        try{int n=Integer.parseInt(QuestOverlay.prefs.getProperty(key+".chapter","-1"));if(n>=0&&n<names.length&&visible(n))chapter=n;}
        catch(NumberFormatException ignored){}
    }
    Chapter ch(int n){return file.getChapter(BASE+n);}
    boolean visible(int n){return ch(n)!=null&&ch(n).isVisible(data);}
    boolean done(Quest q){return data.isCompleted(q);}
    boolean reward(Quest q){return data.hasUnclaimedRewards(minecraft.player.getUUID(),q);}
    int color(Quest q){return reward(q)?GOLD:done(q)?JADE:data.canStartTasks(q)?PALE:MUTED;}
    List<Quest> quests(int n){Chapter c=ch(n);if(c==null)return List.of();return c.getQuests().stream().filter(q->q.isVisible(data)&&(!q.hideDetailsUntilStartable()||data.canStartTasks(q)||done(q))).toList();}
    void select(int n){
        choosing=null;
        chapter=n;detail=null;settings=typing=false;scroll=filter=0;search="";zoom=1;dx=dy=0;
        QuestOverlay.prefs.setProperty(key+".chapter",""+n);QuestOverlay.save();
    }
    void original(Quest q){
        QuestBridge.original=true;
        try{
            minecraft.setScreen(fallback);
            if(q!=null&&minecraft.screen instanceof dev.ftb.mods.ftblibrary.ui.IScreenWrapper w&&w.getGui() instanceof dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen screen)screen.open(q,true);
        }finally{QuestBridge.original=false;}
    }
    void text(String s,int x,int y,int width,int color){
        if(font.width(s)>width)s=font.plainSubstrByWidth(s,width-7)+"…";
        g.drawString(font,s,x,y,color);
    }
    boolean hot(int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    void area(int x,int y,int w,int h,Runnable a){hits.add(new Hit(x,y,w,h,a));}
    void box(int x,int y,int w,int h,int edge,int fill){
        cut(g,x,y,w,h,edge);cut(g,x+1,y+1,w-2,h-2,fill);
    }
    void button(String s,int x,int y,int w,boolean lit,Runnable action){
        boolean hover=hot(x,y,w,17);
        box(x,y,w,17,hover?GOLD:lit?JADE:0xff614c36,lit?0xff153a32:hover?0xff513820:0xff211d1b);
        text(s,x+Math.max(4,(w-font.width(s))/2),y+5,w-6,lit?JADE:PALE);
        area(x,y,w,17,action);
    }
    void line(int x,int y,int a,int b,int c){
        int n=Math.max(1,Math.max(Math.abs(x-a),Math.abs(y-b)));
        for(int i=0;i<=n;i++){int u=x+(a-x)*i/n,v=y+(b-y)*i/n;g.fill(u,v,u+1,v+1,c);}
    }
    void next(){
        int stage=Panel.state==null?0:Panel.state[0];
        int first=stage<2?0:Math.min(9,1+stage/10);
        for(int j=0;j<10;j++){
            int i=(first+j)%10;
            if(visible(i))for(var q:quests(i))if(!done(q)&&data.canStartTasks(q)){select(i);detail=q;return;}
        }
        select(-1);
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float tick){
        if(minecraft==null||minecraft.player==null||ClientQuestFile.INSTANCE!=file||file.selfTeamData!=data){onClose();return;}
        g=graphics;hits.clear();tooltip=null;
        scale=Math.max(0.1f,Math.min(1f,Math.min((width-4f)/W,(height-4f)/H)));
        ox=(int)((width-W*scale)/2);oy=(int)((height-H*scale)/2);
        mx=(int)((mouseX-ox)/scale);my=(int)((mouseY-oy)/scale);
        g.fill(0,0,width,height,0xb409090e);
        g.pose().pushPose();g.pose().translate(ox,oy,0);g.pose().scale(scale,scale,1);
        box(0,0,W,H,LINE,0xff0c111e);
        box(4,4,115,298,0xff67513a,0xff211c19);
        button(SolText.tr("solrpg.hub.atlas_btn","THIÊN ĐỒ"),9,10,105,chapter<0&&!settings,()->select(-1));
        for(int i=0;i<names.length;i++){
            int n=i,y=31+i*17+(i>=10?5:0);
            if(!visible(i)){text("◇  "+chName(i),13,y+4,98,MUTED);continue;}
            if(chapter==i||hot(9,y,105,16))g.fill(9,y,114,y+16,0xff234038);
            String mark=data.isCompleted(ch(i))?"✓ ":chapter==i?"◆ ":"◇ ";
            text(mark+chName(i),13,y+4,98,data.isCompleted(ch(i))?JADE:chapter==i?GOLD:PALE);
            area(9,y,105,16,()->select(n));
        }
        button("HUD",9,279,49,settings,()->{settings=!settings;typing=false;choosing=null;});
        button("FTB",61,279,53,false,()->original(null));
        int accent=chapter<0?0xc09e74:colors[chapter];
        g.fillGradient(124,6,498,300,(chapter<0?0x14000000:0x38000000)|accent,0x11111328);
        for(int i=1;i<111;i++){
            int x=128+(i*i*13+i*41)%366,y=34+(i*53)%234;
            g.fill(x,y,x+1,y+1,(i%5==0?0x99000000:0x46000000)|accent);
        }
        text(settings?SolText.tr("solrpg.hub.hud_settings","TÙY CHỈNH HUD"):chapter<0?SolText.tr("solrpg.hub.solar_system","THÁI DƯƠNG HỆ"):chName(chapter).toUpperCase(Locale.ROOT),133,14,193,GOLD);
        button(SolText.tr("solrpg.hub.continue","Tiếp tục"),328,10,70,false,this::next);
        button(SolText.tr("solrpg.hub.claim_all","Nhận tất cả"),401,10,92,false,()->{
            if(data.areRewardsBlocked()||net.minecraft.Util.getMillis()<nextClaim)return;
            NetworkManager.sendToServer(new ClaimAllRewardsMessage(false));
            nextClaim=net.minecraft.Util.getMillis()+800;
        });
        g.fill(131,31,491,32,0xff715939);
        if(settings)options();
        else if(chapter<0)atlas();
        else if(detail!=null)details();
        else map();
        if(tooltip!=null){
            int x=Math.clamp(mx+6,4,W-205),y=Math.min(my+12,H-20);
            box(x,y,201,16,LINE,0xff171515);text(tooltip,x+4,y+4,192,PALE);
        }
        g.pose().popPose();
    }
    void options(){
        for(int i=0;i<QuestOverlay.labels.length;i++){
            int n=i,v=QuestOverlay.opt(i);
            String val=switch(i){case 0,4,6->v==0?SolText.tr("solrpg.ui.off","Tắt"):SolText.tr("solrpg.ui.on","Bật");case 1->(90+10*v)+"%";case 3->""+(86+12*v);default->""+v;};
            text(QuestOverlay.label(i),166,54+i*28,130,PALE);
            button(val,308,49+i*28,120,false,()->QuestOverlay.change(n));
        }
        button(SolText.tr("solrpg.hub.reset_hud","Khôi phục mặc định"),166,258,262,false,()->QuestOverlay.change(-1));
    }
    void atlas(){
        for(int r:new int[]{83,154})for(int j=0;j<180;j++){
            double a=j*Math.PI/90;
            int x=311+(int)(r*Math.cos(a)),y=148+(int)(r*.63*Math.sin(a));
            g.fill(x,y,x+1,y+1,0x958e7350);
        }
        for(int i=1;i<=9;i++){
            int n=i,r=i<5?83:i<9?154:0;
            double a=(i-1)*Math.PI/2+(i>=5?.785:0);
            int x=311+(int)(r*Math.cos(a)),y=148+(int)(r*.63*Math.sin(a));
            boolean show=visible(i);
            int c=show?0xff000000|colors[i]:0xff74665b;
            for(int j=-11;j<=11;j++){
                int d=(int)Math.sqrt(121-j*j);
                g.fill(x-d,y+j,x+d+1,y+j+1,c);
                g.fill(x+d/3,y+j,x+d+1,y+j+1,0x59131120);
            }
            if(show){
                if(i<9){
                    String planet="mercury venus mars jupiter saturn uranus neptune earth".split(" ")[i-1];
                    g.blit(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("solrpg","textures/item/planet_seal_"+planet+".png"),x-13,y-13,0,0,26,26,26,26);
                }else ch(i).getIcon().draw(g,x-9,y-9,18,18);
                area(x-36,y-12,72,37,()->select(n));
                if(hot(x-36,y-12,72,37)){
                    var list=quests(i);
                    tooltip=chName(i)+" • "+list.stream().filter(this::done).count()+"/"+list.size();
                }
            }
            g.drawCenteredString(font,chName(i),x,y+14,show&&data.isCompleted(ch(i))?JADE:c);
        }
        button(chName(0),136,271,80,false,()->{if(visible(0))select(0);});
        text(SolText.tr("solrpg.hub.pick_planet","Chọn hành tinh để xem hành trình"),232,276,252,PALE);
    }
    record Pos(int x,int y){}
    void map(){
        button((typing?"▸ ":"")+(search.isEmpty()?SolText.tr("solrpg.hub.search","Tìm kiếm"):search),132,38,153,typing,()->typing=!typing);
        button(new String[]{SolText.tr("solrpg.hub.filter.all","Tất cả"),SolText.tr("solrpg.hub.filter.active","Đang làm"),SolText.tr("solrpg.hub.filter.done","Đã xong"),SolText.tr("solrpg.hub.filter.reward","Có thưởng")}[filter],289,38,99,filter!=0,()->filter=(filter+1)%4);
        button(SolText.tr("solrpg.hub.center","Căn giữa"),392,38,98,false,()->{dx=dy=0;zoom=1;});
        var all=quests(chapter);
        var list=all.stream().filter(q->q.getTitle().getString().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
            .filter(q->switch(filter){case 1->!done(q)&&data.canStartTasks(q);case 2->done(q);case 3->reward(q);default->true;}).toList();
        Map<Long,Pos> coords=new HashMap<>();
        var xs=all.stream().mapToDouble(Quest::getX).summaryStatistics();
        var ys=all.stream().mapToDouble(Quest::getY).summaryStatistics();
        for(int i=0;i<list.size();i++){
            var q=list.get(i);
            double x=158+302*(q.getX()-xs.getMin())/Math.max(1,xs.getMax()-xs.getMin());
            double y=81+165*(q.getY()-ys.getMin())/Math.max(1,ys.getMax()-ys.getMin());
            if(chapter==10){
                int site=(int)Math.round(q.getX()/2);
                x=223+site/5*177+q.getY()*19;y=244-site%5*40;
                if(q.getY()==0&&zoom==1&&dx==0&&dy==0)text(site<8?NpcScreen.worldName(site):site==8?SolText.tr("solrpg.planet.sun","Mặt Trời"):chName(0),(int)(310+(x-310)*zoom+dx)-85,(int)(162+(y-162)*zoom+dy)-4,69,GOLD);
            }
            if(chapter>=11){x=163+i%5*73;y=78+i/5*41;}
            coords.put(q.id,new Pos((int)(310+(x-310)*zoom+dx),(int)(162+(y-162)*zoom+dy)));
        }
        g.enableScissor(ox+(int)(125*scale),oy+(int)(58*scale),ox+(int)(497*scale),oy+(int)(268*scale));
        for(var q:list){
            Pos p=coords.get(q.id);
            q.streamDependencies().forEach(d->{Pos from=coords.get(d.id);if(from!=null)line(from.x,from.y,p.x,p.y,data.isCompleted(d)?JADE:LINE);});
        }
        for(var q:list){
            Pos p=coords.get(q.id);int x=p.x,y=p.y,c=color(q);
            if(chapter>=11){
                box(x-33,y-16,66,37,c,0xff241e1a);
                text(q.getTitle().getString(),x-30,y+10,60,c);
            }else box(x-12,y-12,25,25,c,0xff221e1b);
            q.getIcon().draw(g,x-9,y-9,18,18);
            if(chapter>0&&chapter<9&&zoom>=1&&y<247&&all.size()<=15){
                String title=q.getTitle().getString();
                int tw=Math.min(39,font.width(title));
                g.fill(x-tw/2-2,y+13,x+tw/2+2,y+24,0xd0141213);
                text(title,x-tw/2,y+14,39,c);
            }
            if(done(q)||reward(q))text(reward(q)?"!":"✓",x+6,y-12,10,c);
            if(x>133&&x<490&&y>68&&y<259){
                int a=chapter>=11?33:12;
                if(hot(x-a,y-12,2*a,26))tooltip=q.getTitle().getString();
                area(x-a,y-12,2*a,26,()->{detail=q;scroll=0;typing=false;});
            }
        }
        g.disableScissor();
        text(SolText.tr("solrpg.hub.map_hint","%s/%s  •  Kéo để di chuyển, cuộn để thu phóng",all.stream().filter(this::done).count(),all.size()),134,279,357,JADE);
    }
    void details(){
        Quest q=detail;
        if(choosing!=null){
            if(claimable(choosing)&&choosing.getQuest()==q){choices();return;}
            choosing=null;
        }
        q.getIcon().draw(g,136,42,25,25);
        text(q.getTitle().getString(),170,48,312,GOLD);
        var lines=new ArrayList<QuestOverlay.Row>();
        QuestOverlay.wrap(lines,q.getSubtitle().getString(),350,PALE);
        if(done(q)||q.getHideTextUntilComplete()!=dev.ftb.mods.ftblibrary.config.Tristate.TRUE&&data.canStartTasks(q)){
            for(String row:q.getRawDescription())if(!row.startsWith("{"))QuestOverlay.wrap(lines,row.replaceAll("[&§][0-9a-fk-or]",""),350,PALE);
        }
        lines.add(new QuestOverlay.Row(SolText.tr("solrpg.hub.objectives","MỤC TIÊU"),GOLD));
        for(var task:q.getTasks())QuestOverlay.wrap(lines,(data.isCompleted(task)?"✓ ":"◇ ")+task.getTitle().getString()+"  "+data.getProgress(task)+"/"+task.getMaxProgress(),350,data.isCompleted(task)?JADE:PALE);
        lines.add(new QuestOverlay.Row(SolText.tr("solrpg.hub.rewards","PHẦN THƯỞNG"),GOLD));
        for(var r:q.getRewards())QuestOverlay.wrap(lines,r.getTitle().getString(),350,data.isRewardClaimed(minecraft.player.getUUID(),r)?JADE:PALE);
        maxScroll=Math.max(0,lines.size()-13);
        scroll=Math.min(scroll,maxScroll);
        for(int i=scroll;i<Math.min(lines.size(),scroll+13);i++)text(lines.get(i).text(),139,76+(i-scroll)*12,346,lines.get(i).color());
        if(maxScroll>0){
            g.fill(489,76,491,230,LINE);
            int bar=76+scroll*136/maxScroll;
            g.fill(489,bar,491,bar+18,JADE);
        }
        int x=138;
        for(var r:q.getRewards()){
            r.getIcon().draw(g,x,236,20,20);
            if(hot(x,236,20,20))tooltip=r.getTitle().getString();
            x+=25;if(x>470)break;
        }
        button(SolText.tr("solrpg.hub.back","← Trở lại"),132,273,78,false,()->detail=null);
        if(!done(q)&&data.canStartTasks(q)&&(pinned.contains(q.id)||pinned.size()<QuestOverlay.opt(5)-(Panel.state!=null&&Panel.state[0]<81?1:0)))
            button(pinned.contains(q.id)?SolText.tr("solrpg.hub.unpin","Bỏ ghim"):SolText.tr("solrpg.hub.track","Theo dõi"),216,273,87,pinned.contains(q.id),()->toggle(q));
        if(reward(q)&&!data.areRewardsBlocked()){
            boolean pick=q.getRewards().stream().anyMatch(r->r instanceof ChoiceReward&&claimable(r));
            button(pick?SolText.tr("solrpg.hub.choose_gift","Chọn quà"):SolText.tr("solrpg.hub.claim","Nhận thưởng"),309,273,180,true,()->claim(q,-1));
        }else if(done(q))text(reward(q)?SolText.tr("solrpg.hub.reward_locked","Thưởng đang khóa"):SolText.tr("solrpg.hub.completed","✓ Đã hoàn thành"),326,278,160,JADE);
    }
    @Override public boolean mouseClicked(double x,double y,int b){
        if(b!=0)return false;
        double u=(x-ox)/scale,v=(y-oy)/scale;
        for(Hit h:hits)if(u>=h.x&&u<h.x+h.w&&v>=h.y&&v<h.y+h.h){h.action.run();return true;}
        typing=false;return true;
    }
    @Override public boolean mouseDragged(double x,double y,int b,double sx,double sy){
        if(!settings&&chapter>=0&&detail==null&&mx>125){dx=Math.clamp(dx+sx/scale,-450,450);dy=Math.clamp(dy+sy/scale,-310,310);}
        return true;
    }
    @Override public boolean mouseScrolled(double x,double y,double h,double v){
        if(detail!=null)scroll=Math.clamp(scroll-(int)Math.signum(v),0,maxScroll);
        else zoom=Math.clamp(zoom+v*.12,.9,2.5);
        return true;
    }
    @Override public boolean charTyped(char c,int mods){if(typing&&search.length()<35)search+=c;return typing;}
    @Override public boolean keyPressed(int k,int scan,int mods){
        if(typing){
            if(k==259&&!search.isEmpty())search=search.substring(0,search.length()-1);
            if(k==256||k==257)typing=false;
            return true;
        }
        if(k==256&&choosing!=null){choosing=null;return true;}
        if(k==256&&settings){settings=false;return true;}
        if(k==256&&detail!=null){detail=null;return true;}
        return super.keyPressed(k,scan,mods);
    }
    @Override public boolean isPauseScreen(){return false;}
}
