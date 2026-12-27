package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import static sol.Conquest.persistent;
import static sol.Ritual.*;

/** Local evidence never consumes inventory or writes over terrain. Sneak once on a mark to inspect it. */
final class BossRites {
    record Mark(int x,int y,int z,String inscription){}
    static Mark at(int x,int z,String text){return new Mark(x,0,z,text);}
    static final String[] task={
        "Tìm khuôn khớp vết khuyết trên chuông. Lửa phải gặp đồng ở cả hai gian.",
        "Cô lập ống hồi khí trước khi thông gió hai xưởng.",
        "Đọc quân lệnh hai chòi. Dựng lại thứ tự rút quân trên thành.",
        "Dõi vết sét qua hai đảo. Khi điện đầy, chạy về nơi bốn trụ gặp nhau.",
        "Tìm giờ mất trên hành lang lưỡi liềm. Xoay hai tia về hai mốc trên lịch.",
        "Ghép hai nửa lời nguyện giữa băng và đá trắng rồi chuyển lửa về đúng đài.",
        "Đưa triều về đúng vạch khắc. Van mở thêm một lần sẽ đóng.",
        "Phân biệt rễ sống và rễ siết bằng chiều của nhựa cây. Chỉ chém rễ giam.",
        "Mượn bóng gương ở bệ di vật. Dùng bóng mái che để tìm bát đồng của ngày mai.",
        "Tìm dấu tay thật giữa các ảnh hổ phách. Lần theo đường khí bên dưới xưởng.",
        "Đối chiếu hai bản lệnh với triện trên cầu. Trao cờ cho phía bảo vệ cầu.",
        "Tìm dây bị cắt ở hai cánh. Đứng đúng chỗ gấp của tia sét, nhìn về nơi nó sinh ra.",
        "Ghép hai nửa lịch và tìm cung bị xóa trên vành thiên văn.",
        "Tìm chữ dưới băng. Nối hai bàn tay bằng ánh nhìn qua tâm vòm.",
        "Mang đèn xuống kho. Đối chiếu thư chưa mở với các bản lệnh theo mực nước.",
        "Thiên cầu rêu lưu bóng thật. Phân biệt gân lá hút nhựa với gân nuôi cây.",
        "Thu bốn vọng âm. Trên vòng ngai, ghép từng cặp di chứng theo lời vọng."};
    static final Mark[][] clues={
        {at(-15,-6,"Khuôn bạc · lòng trơn"),at(15,-6,"Khuôn đồng · hai khía"),at(0,0,"Chuông thiếu lưỡi · hai vết khía song song")},
        {at(-19,8,"Ống hút · bụi bám phía ngoài"),at(0,-20,"Ống đen · muội chạy ngược về gian thở"),at(19,8,"Ống xả · tro ở đầu ra")},
        {new Mark(-22,4,6,"Chòi thấp · Giữ hậu quân đến khi ký hiệu Sói rời thành."),new Mark(20,6,-10,"Chòi cao · Sói mở đường. Kỳ chính rút sau cùng.")},
        {new Mark(-24,4,-10,"Kính tím nứt từ đỉnh về cầu."),new Mark(24,4,10,"Vệt cháy từ cầu hướng về tim điện.")},
        {at(-24,-14,"Lịch ngoài · bóng trưa ngả về phương đối diện Bắc."),at(24,-14,"Lịch trong · sao hôm biến sau phía mặt trời lặn.")},
        {at(-26,0,"Lời nguyện trên băng · Đêm đi trước…"),at(26,0,"Chữ ngược trên đá · …rạng đông. Mỗi ngọn tìm đài cùng màu.")},
        {at(-25,-12,"Vỏ ốc Tây · hai vạch"),at(0,-15,"Vỏ ốc Bắc · ba vạch"),at(25,12,"Vỏ ốc Đông · bốn vạch"),at(0,15,"Vỏ ốc Nam · tám vạch"),at(0,6,"Xương sườn khắc số mười bốn.")},
        {at(-28,-14,"Nhựa đổ vào lồng"),at(23,17,"Nhựa đổ vào lồng"),at(0,-26,"Nhựa đổ vào lồng"),at(14,0,"Nhựa đi lên tán"),at(-14,0,"Nhựa đi lên tán")},
        {at(-16,7,"Gương Đen · tám bát, ngày mai tới ngay sau hoàng hôn."),
         at(-9,-87,"Bóng mái tây · vành bát đếm theo chiều kim đồng hồ, Bắc là một."),at(9,-87,"Bóng mái đông · đồng khắc VIII, vết khuyết hướng Tây Bắc.")},
        {at(16,7,"Lọc mây · hơi nóng in trên mặt kính thật."),at(27,-27,"Bàn tay phải sau kính lạnh."),at(-35,-43,"Hổ phách ấm · bàn tay trái mở van."),at(0,-66,"Mặt gương ở miệng hầm · chọn dấu tay ở cánh tương ứng.")},
        {at(-26,-12,"Lệnh phá cầu · góc triện bên trái bị mẻ."),at(27,-27,"Lệnh phá cầu · cùng vết mẻ. Cả hai đều giả."),at(0,-43,"Đá khánh thành · hai bờ từng dùng chung một lá cờ."),at(-35,-43,"Cờ công thành"),at(44,-8,"Cờ giữ cầu · thêu hai bờ nối liền")},
        {at(-26,-12,"Dây đồng cắt sát nhà."),at(27,-27,"Đầu nối cháy. Vệt sét chạy từ đỉnh phía Bắc."),at(-5,-106,"Góc gấp thứ nhất của vệt sét"),at(5,-108,"Góc gấp thứ hai của vệt sét")},
        {at(16,-96,"Vành trong · ngày mất cách Bắc hai cung, theo chiều mặt trời chạy."),at(-35,-43,"Mặt lịch cũ · sáu cung. Đi từ Bắc qua Đông.")},
        {at(-35,-43,"Dưới băng còn chữ Miên. Bóng thứ nhất đợi ở phía mặt trời lặn."),at(-11,-28,"Bàn tay trái · ánh mắt tìm người bên kia vòm."),at(11,-28,"Bàn tay phải · người bên kia đang nhìn lại.")},
        {at(-16,7,"Đèn vực sâu · vết mực khô không phản sáng."),at(-35,-43,"Bảy thư xin hoãn dính muối. Lá thứ tám chưa chạm nước.")},
        {at(16,7,"Thiên cầu rêu · nhựa chảy ngược bóng là nhựa bị đánh cắp."),at(0,-56,"Bóng dưới cổng rễ chỉ về tâm. Ba gân kéo nhựa khỏi cây.")},
        {at(0,66,"Ngai cũ · Mỗi vọng âm giữ hai di chứng. Ghép theo dấu trên bệ, từ lò đến rễ.")}
    };
    static final String[] relics={"Lưỡi chuông","Bình khí","Triện mẻ","Tinh thể sét","Lịch khuyết","Kim băng","Lệnh thứ tám","Rễ hút nhựa"};
    static final int[] solarOrder={3,6,1,4,7,0,5,2};
    static final String[][] deep={
        {"Ống Tây có khí sạch. Ảnh giả ở phía ngược lại.","Lưới Đông còn màng lọc nguyên vẹn.","Bàn tay trái hóa hổ phách giữ van ở phía mặt trời lặn."},
        {"Ấn thư tầng trên quay về phía bình minh.","Thư xin hoãn nằm dưới bể bên trái khi nhìn về Bắc.","Kho khô đối diện hướng mặt trời lặn. Đối chiếu bản lệnh bên giếng ký ức."}};
    static final int[] levels={77,55,33};
    static String key(int n){return "solArchive2_"+n;}
    static int bits(ServerPlayer p,int n){return persistent(p).getInt(key(n));}
    static List<ServerPlayer> party(ServerPlayer p,int n){
        return p.serverLevel().players().stream().filter(q->q==p||SolParty.sameParty(p,q)&&Threat.active(q)
            &&stage(q)==stage(p)&&(n<8?q.blockPosition().closerThan(Sites.anchor(n),64):Courts.inCourt(q,n-8))).toList();
    }
    static void record(ServerPlayer p,int n,int mask){
        for(var q:party(p,n))persistent(q).putInt(key(n),bits(q,n)|mask);
    }
    static boolean edge(ServerPlayer p){
        boolean was=persistent(p).getBoolean("ritualSneak");
        persistent(p).putBoolean("ritualSneak",p.isShiftKeyDown());
        return !was&&p.isShiftKeyDown();
    }
    static void bookPage(ServerPlayer p,int n){
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new Sol.Sync("@ritual|"+(n<8?names[n]:BossCombat.titles[n-8])+"|"+task[n]+"|Dấu tích "+Integer.bitCount(bits(p,n))+"|0|Quan sát các nét khắc.|Đứng cạnh dấu, nhấn cúi một lần.|Đọc lại bất cứ lúc nào."));
    }
    static boolean unlocked(ServerPlayer p,int i){
        return i==8?persistent(p).getBoolean("solar5"):stage(p)==i*10+9&&
            (!persistent(p).getBoolean("newDepth"+i)||persistent(p).getInt("vaultProof"+i)>=3);
    }
    static final String[] emblems={"bell","glass_bottle","red_banner","lightning_rod","clock","amethyst_shard","paper","mangrove_roots"};
    static String token(int n,int j,int start){
        return switch(n){
            case 0 -> j==2?"bell":j==0?"iron_ingot":"copper_ingot";
            case 1,9 -> j==0?"glass_bottle":j==1?"tinted_glass":"honeycomb";
            case 2,10 -> j<2?"written_book":j==3?"red_banner":j==4?"white_banner":"brick";
            case 3,11 -> j<2?"copper_ingot":"lightning_rod";
            case 4,12 -> j<start?"clock":"gold_nugget";
            case 5,13 -> j==0?"amethyst_shard":j%2==1?"soul_lantern":"lantern";
            case 6,14 -> j==0?"sea_lantern":"nautilus_shell";
            case 7,15 -> n==15&&j==0?"compass":"mangrove_roots";
            case 8 -> j==0?"tinted_glass":j<start?"copper_ingot":"bowl";
            default -> j==0?"nether_star":emblems[solarOrder[j-start]];
        };
    }
    static void inspect(ServerPlayer p,int n,BlockPos origin){
        boolean pressed=edge(p);
        var marks=new ArrayList<>(List.of(clues[n]));

        int count=marks.size();
        if(n==8||n==12||n==15||n==16){
            int total=n==12?6:8;
            for(int j=0;j<total;j++){
                double angle=2*Math.PI*j/total;
                int r=n==16?13:n==8?9:17;
                String title=switch(n){
                    case 8->"Bát đồng "+(j+1);
                    case 12->"Cung "+(j+1);
                    case 15->(j==1||j==4||j==6?"Nhựa tỏa ra khỏi tâm":"Nhựa trở về tâm");
                    default->relics[solarOrder[j]];
                };
                marks.add(at((int)Math.round(r*Math.sin(angle)),(n==16?66:-107)-(int)Math.round(r*Math.cos(angle)),title));
            }
        }
        int idx=-1;double nearest=Double.MAX_VALUE;
        var evidence=new ArrayList<BossArt.Evidence>();
        for(int j=0;j<marks.size();j++){
            var a=marks.get(j);var b=origin.offset(a.x,a.y,a.z);
            double dist=b.distToCenterSqr(p.position());
            if(dist>28*28)continue;
            if(p.tickCount%20==0){
                boolean read=(bits(p,n)&1<<j)!=0;
                int flow=n==15&&j>=count?(Set.of(1,4,6).contains(j-count)?1:-1):n==7?(j<3?-1:1):0;
                evidence.add(new BossArt.Evidence(b.getX()+.5,b.getY()+1.3,b.getZ()+.5,token(n,j,count),read,flow,Math.atan2(a.x,a.z+(n==15?107:0))));
                glint(p,b,read);
            }
            if(dist<nearest){nearest=dist;idx=j;}
        }
        if(p.tickCount%20==0)BossCombat.send(p,"@marks|",evidence);
        if(idx<0||nearest>25){
            if(p.tickCount%140==0)say(p,task[n]+" • Cúi cạnh dấu khắc");
            return;
        }
        var mark=marks.get(idx);
        if(!pressed){
            if(p.tickCount%40==0)say(p,mark.inscription+" • Cúi để khảo sát");
            return;
        }
        int v=bits(p,n);
        if(n==15&&idx>=count&&p.getLookAngle().y>-.15){say(p,"Nhìn xuống để phân biệt hướng chảy của nhựa.");return;}
        if(idx<count){
            if(n==16&&idx==0){
                p.sendSystemMessage(Component.literal("§eLò và hơi thở • Cờ và sét • Lịch và băng • Triều và rễ"));
            }
            if(n==7&&idx>=3&&persistent(p).getInt("solPuzzle7")!=0){
                persistent(p).putInt("solPuzzle7",0);
                say(p,"Rễ sống phản ứng. Dây siết đã liền lại.");
            }
            if(n==9&&idx==3){
                if((v&7)!=7){say(p,"Kính còn mờ. Tìm bộ lọc và so hai dấu tay.");return;}
                if(p.getLookAngle().x>-.5){say(p,"Dấu tay trượt khỏi mặt gương.");return;}
            }
            if(n==10&&idx>=3){
                if((v&7)!=7){say(p,"Còn thiếu bằng chứng ở hai bờ hoặc trên cầu.");return;}
                if(idx==3){say(p,"Cờ này mang chính dấu triện mẻ.");return;}
            }
            if(n==8&&idx>0){
                if((v&1)==0){say(p,"Cần mặt gương ở bệ di vật để soi bóng mái.");return;}
                if(p.getLookAngle().y<.32){say(p,"Ngước lên mặt kính phía trên để soi dấu.");return;}
            }
            if(n==11&&idx>=2&&(p.getLookAngle().z>-.6||(v&3)!=3)){say(p,"Tìm hai đầu dây rồi nhìn về nguồn sét.");return;}
            if(n==13&&idx>=1&&((v&1)==0||idx==1&&p.getLookAngle().x<.7||idx==2&&((v&2)==0||p.getLookAngle().x>-.7))){
                say(p,"Chưa thấy bàn tay bên kia qua tâm băng.");return;
            }
            record(p,n,1<<idx);
            if(n==10&&idx==4)p.sendSystemMessage(Component.literal("§6Đưa lá cờ trở về mặt cầu giữa hai bờ."));
            p.sendSystemMessage(Component.literal("§6✧ "+mark.inscription));
        }else{
            if((v&((1<<count)-1))!=(1<<count)-1){say(p,"Thiếu dấu tích để đọc vành khắc.");return;}
            int j=idx-count;
            boolean correct=switch(n){
                case 8->j==7;
                case 12->j==2;
                case 15->j==1||j==4||j==6;
                default->solarOrder[j]==Integer.bitCount(v>>count);
            };
            if(!correct){
                if(n==15)for(var q:party(p,n))persistent(q).putInt(key(n),bits(q,n)&3);
                say(p,n==15?"Chạm nhầm rễ sống. Mạch ký sinh liền lại.":"Dấu này không khớp ký ức.");return;}
            if(n==16&&solarOrder[j]%2==1)
                p.sendSystemMessage(Component.literal("§eVọng âm "+(solarOrder[j]/2+1)+" đã trọn vẹn."));
            record(p,n,1<<idx);
            say(p,"Dấu đã khớp • "+mark.inscription);
        }
        if(n<8){if(n==0&&idx<2)persistent(p).putInt("mould",idx+1);return;}
        v=bits(p,n);
        int required=switch(n){
            case 8->7|(1<<10);
            case 10->23;
            case 12->3|(1<<4);
            case 15->3|(1<<3)|(1<<6)|(1<<8);
            case 16->511;
            default->(1<<count)-1;
        };
        if((v&required)==required){
            if(n==10&&idx!=2){say(p,"Mang chiến kỳ trở lại mặt cầu.");return;}
            if(n==11&&idx!=3){say(p,"Dòng sét chưa khép ở nhánh phía Đông.");return;}
            grant(p,n-8);
        }
    }
    static void glint(ServerPlayer p,BlockPos b,boolean read){
        p.serverLevel().sendParticles(p,read?ParticleTypes.HAPPY_VILLAGER:ParticleTypes.ENCHANT,false,
            b.getX()+.5,b.getY()+.8,b.getZ()+.5,9,.28,.25,.28,0);
    }
    static void grant(ServerPlayer p,int i){
        for(var q:party(p,i+8)){
            if(i==8&&persistent(q).getInt(Trial5.key(8))!=15)continue;
            if(i==8){persistent(q).putBoolean("solar5",true);say(q,"Tám dấu đã về ngai. Đến trụ phía Bắc.");continue;}
            Sol.cmd(q,"function sol:unlock"+i);
            if(i==1||i==6){
                persistent(q).putBoolean("newDepth"+i,true);
                Sol.cmd(q,"function sol:shaft/resume"+i);
            }
            q.sendSystemMessage(Component.literal("§6"+(i==1||i==6?"Thang mở. Đọc bia giữa mỗi tầng rồi cúi bên vật chứng.":"Ấn đã mở. Chạm trụ triệu hồi ở cửa bắc.")));
        }
    }
    static void shaft(ServerPlayer p,int i){
        int floor=persistent(p).getInt("vaultProof"+i);
        if(floor<0||floor>=3)return;
        boolean press=edge(p);int y=levels[floor];
        int k=i==1?0:1;
        var clue=new BlockPos(0,y,-85);
        glint(p,clue,false);
        if(Math.abs(p.getY()-y)>5)return;
        if(p.blockPosition().closerThan(clue,5)){
            say(p,deep[k][floor]);
            record(p,i+8,1<<(12+floor));
        }
        for(int x:new int[]{-18,18}){
            var b=new BlockPos(x,y,-105);glint(p,b,false);
            if(!press||!p.blockPosition().closerThan(b,5))continue;
            if((bits(p,i+8)&1<<(12+floor))==0){say(p,"Cúi cạnh bia tầng này để đối chiếu dấu.");return;}
            if((x>0)!=(k==0?floor==1:floor!=1)){say(p,"Dấu trên mặt đá không trùng.");return;}
            for(var q:party(p,i+8))if(persistent(q).getInt("vaultProof"+i)==floor){
                persistent(q).putInt("vaultProof"+i,floor+1);
                Sol.cmd(q,"function sol:shaft/pass"+i+"_"+floor);
                say(q,"Đã mở thang phía bắc.");
            }
        }
    }
    static void tick(ServerPlayer p,int i,int s){
        boolean guard=s%10==3;
        var origin=guard?Sites.anchor(i):new BlockPos(Courts.x(i),Courts.ground(i),0);
        if(guard?(origin==null||p.level().dimension()!=Level.OVERWORLD||!origin.closerThan(p.blockPosition(),70)):!Courts.inCourt(p,i))return;
        int n=guard?i:i+8;
        boolean done=guard?p.getTags().contains("sol_clear"+i):unlocked(p,i);
        if(!done){
            if(!guard&&s%10==9)shaft(p,i);
            else if(i!=8||persistent(p).getInt(Trial5.key(8))==15)inspect(p,n,origin);
            else if(p.tickCount%100==0)say(p,"Tìm bốn Vọng âm, từ kho chuông đến thư Miên.");
        }
        if(p.tickCount%10!=0)return;

        var c=BossCombat.center(p,i,guard);
        if(c==null||!c.closerThan(p.blockPosition(),65)||BossCombat.occupied(p.serverLevel(),c,i,guard))return;
        BossCombat.send(p,"@altar|",new BossArt.Shrine(BossCombat.model(p,i,guard),c.getX()+.5,c.getY()+(guard?1:0),c.getZ()+.5,
            done?100:Math.min(90,Integer.bitCount(bits(p,n))*12),pending.containsKey(s)));
    }
}
