package sol;

import static sol.Choice.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid="solrpg",value=Dist.CLIENT)
final class MartialMenus {
    @SubscribeEvent static void open(ScreenEvent.Opening e){
        if(e.getNewScreen() instanceof Panel p&&p.getClass()==Panel.class){
            if(Sol.trainingEnabled())e.setNewScreen(new MartialPanel(p.tab));
            else e.setNewScreen(new BasicPanel(p.tab));
        }
        if(QuestOverlay.ftb())QuestBridge.open(e);
    }
}

final class BasicPanel extends ShortcutPanel {
    BasicPanel(int index){super(index==3?0:index);}
    @Override void button(int x,int y,int w,int h,String title,boolean lit,boolean active,Runnable action){
        if(y==11&&w==50&&x>=158){
            int i=(x-158)/51;
            if(i==3)return;
            x=158+61*(i>3?i-1:i);w=60;
        }
        super.button(x,y,w,h,title,lit,active,action);
    }
}

public final class MartialPanel extends ShortcutPanel {
    static final String[] descriptions={
        "Giữ chuột phải để đỡ đòn trước mặt. Đỡ liên tục tốn thêm thể lực.",
        "Lướt ngắn theo hướng di chuyển để né đòn.",
        "Lăn theo hướng di chuyển để tránh đòn đánh.",
        "Khi trúng đòn lúc chuẩn bị tấn công, nhận kháng choáng dựa trên thể lực đã tiêu hao.",
        "Né sát thời điểm trúng đòn để hồi thể lực.",
        "Tăng tốc độ đánh.",
        "Hạ mục tiêu để hồi một phần thể lực đã mất.",
        "Cho phép né khi trúng đòn hoặc cạn thể lực. Có thể hủy động tác đánh để né.",
        "Đỡ đúng lúc để tránh tiêu hao thể lực. Có thể đỡ đòn đánh từ xa.",
        "Giảm hao thể lực khi đỡ. Đỡ được một phần sát thương nổ, lửa, phép và đạn.",
        "Tăng dần kháng sát thương cùng loại với đòn vừa nhận.",
        "Cho phép bật nhảy thêm trên không.",
        "Tích lực rồi phóng theo hướng ngắm. Giảm một nửa sát thương lần rơi kế tiếp.",
        "Đánh liên tục một địch thủ để tăng sát thương. Đổi mục tiêu sẽ mất cộng dồn.",
        "Dùng thể lực thay cho năng lượng vũ khí khi chưa tích đủ.",
        "Hạ quái để bắt đầu hồi thể lực ngay lập tức.",
        "Càng mất nhiều máu, sát thương và tốc độ đánh càng tăng.",
        "Khi thiếu thể lực, dùng máu để bù phần còn thiếu.",
        "Hạ địch bằng tuyệt kỹ vũ khí để hồi năng lượng vũ khí.",
        "Né thành công để tích năng lượng vũ khí.",
        "Tăng sát thương lên kẻ vừa làm bạn bị thương. Hạ kẻ đó để nhận thêm sức mạnh.",
        "Giáng mạnh xuống đất. Càng cao càng tốn thể lực và gây nhiều sát thương. Thiếu thể lực sẽ mất máu khi rơi.",
        "Đỡ, phản đòn và né để tích điểm. Khi đủ điểm, tung đòn phản công gây choáng."
    };

    int selected=2,slot=1;
    boolean building;
    MartialPanel(int index){super(index);}
    @Override void button(int x,int y,int w,int h,String title,boolean lit,boolean active,Runnable action){
        if(y==11&&w==50&&x>=158){
            int i=(x-158)/51;

            if(i==3)title=SolText.tr("solrpg.martial.tab","Võ kỹ");

        }else if(building&&tab==3&&x>=158)return;
        super.button(x,y,w,h,title,lit,active,action);
    }
    @Override protected void init(){

        building=true;
        super.init();
        building=false;
        if(tab!=3||state==null)return;
        for(int i=0;i<Arts.ids.length;i++){
            int id=i;
            button(160+i%4*36,69+i/4*32,33,29,"",selected==i,true,()->{selected=id;rebuildWidgets();});
        }
        var a=new Arts(minecraft.player,state[4]);
        boolean passive=a.slot(selected,1)==yesman.epicfight.skill.SkillSlots.PASSIVE1;
        if(passive)for(int i=1;i<=3;i++){
            int n=i;
            button(310+(i-1)*50,220,46,17,SolText.tr("solrpg.martial.slot","Ô %s",n),slot==i,true,()->{slot=n;rebuildWidgets();});
        }
        String why=state[20]>0?SolText.tr("solrpg.martial.in_combat","Đang giao tranh"):SolText.trOrRaw(a.blocked(selected,slot));
        button(310,263,146,21,why.isEmpty()?(a.known(selected)?SolText.tr("solrpg.martial.equip","Trang bị"):SolText.tr("solrpg.martial.learn","Học và dùng • 1 điểm")):why,false,why.isEmpty(),
            ()->minecraft.player.connection.sendCommand("solmartial "+selected+" "+slot));
    }
    @Override public void tick(){
        super.tick();
        if(tab==3&&minecraft.player!=null&&minecraft.player.tickCount%10==0)rebuildWidgets();
    }
    @Override void passive(GuiGraphics g){
        var a=new Arts(minecraft.player,state[4]);
        label(g,162,37,SolText.tr("solrpg.martial.header","VÕ KỸ  •  Cấp %s",state[4]),GOLD);
        right(g,456,37,SolText.tr("solrpg.martial.points","Còn %s điểm",a.points),JADE);
        label(g,162,52,SolText.tr("solrpg.martial.next_point","Điểm tiếp theo ở cấp %s",(state[4]/5+1)*5),MUTED);
        for(int j=0;j<5;j++)g.fill(310+j*30,54,337+j*30,57,j<state[4]%5?JADE:LINE);
        for(int i=0;i<Arts.ids.length;i++){
            int x=160+i%4*36,y=69+i/4*32;
            if(Arts.skills[i]==null)continue;
            g.blit(Arts.skills[i].getSkillTexture(),x+8,y+1,0,0,17,17,20,20);
            if(!a.known(i)&&state[4]<Arts.levels[i])g.fill(x+1,y+1,x+32,y+28,0xaa100e0c);
            center(g,x+16,y+19,a.equipped(i)?"◆":a.known(i)?"✓":i<2?"Kael":""+Arts.levels[i],a.equipped(i)?GOLD:a.known(i)?JADE:PALE);
        }
        label(g,162,267,SolText.tr("solrpg.martial.legend","◆ Đang dùng   ✓ Đã học"),GOLD);
        var s=Arts.skills[selected];
        if(s==null)return;
        label(g,310,70,Arts.names[selected],GOLD);
        var target=a.slot(selected,slot);
        label(g,310,85,selected<2?SolText.tr("solrpg.martial.kael_req","Huấn luyện Kael"):SolText.tr("solrpg.martial.lvl_req","Yêu cầu cấp %s",Arts.levels[selected]),JADE);
        var desc=Component.literal(SolText.tr("solrpg.martial.desc."+selected,descriptions[selected]));
        String group=target==null?"":switch(target){
            case GUARD->SolText.tr("solrpg.martial.grp.guard","Phòng thủ");
            case DODGE->SolText.tr("solrpg.martial.grp.dodge","Né tránh");
            case IDENTITY->SolText.tr("solrpg.martial.grp.identity","Đặc biệt");
            case MOVER->SolText.tr("solrpg.martial.grp.mover","Thân pháp");
            default->SolText.tr("solrpg.martial.grp.passive","Nội tại");
        };
        label(g,310,100,group,MUTED);
        int y=118;
        for(var row:font.split(desc,146)){if(y>202)break;g.drawString(font,row,310,y,PALE);y+=10;}
        if(target!=null&&a.patch!=null&&a.patch.getSkill(target)!=null){
            var old=a.patch.getSkill(target).getSkill();
            String name=old==null?"Trống":old.getDisplayName().getString();
            for(int i=0;i<Arts.skills.length;i++)if(old!=null&&old==Arts.skills[i])name=Arts.names[i];
            label(g,310,245,font.plainSubstrByWidth("Ô hiện tại: "+name,146),MUTED);
        }
    }
}
