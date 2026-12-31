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
    static boolean isTeamMate(ServerPlayer p,ServerPlayer q){
        return SolParty.sameParty(p,q)||(net.neoforged.fml.ModList.get().isLoaded("ftbteams")&&FtbCompat.sameTeam(p,q));
    }
    static List<ServerPlayer> party(ServerPlayer p,int n){
        BlockPos anchor=n<8?Sites.anchor(n):null;
        return p.serverLevel().players().stream().filter(q->q==p||(isTeamMate(p,q)&&Threat.active(q)
            &&stage(q)==stage(p)&&(n<8?(anchor!=null&&q.blockPosition().closerThan(anchor,64)):Courts.inCourt(q,n-8))
            &&(n!=16||persistent(q).getInt(Trial5.key(8))==15))).toList();
    }
    static void record(ServerPlayer p,int n,int mask){
        for(var q:party(p,n))persistent(q).putInt(key(n),bits(q,n)|mask);
    }
    static boolean edge(ServerPlayer p){
        boolean was=persistent(p).getBoolean("ritualSneak");
        persistent(p).putBoolean("ritualSneak",p.isShiftKeyDown());
        return !was&&p.isShiftKeyDown();
    }
    static String objective(ServerPlayer p,int n){
        if(n!=15||!EarthTree.active())return task[n];
        return switch(stage(p)){
            case 75 -> "Tìm Sổ bên cầu gỗ dẫn vào gốc Đại Thụ.";
            case 76 -> "Theo cầu xoắn lên cao. Bia nằm ở vòng đầu tiên khi cầu trở lại phía nam.";
            case 77 -> "Đi tiếp lên ngã ba hai cánh cầu. Tìm đá Giếng giữa hai nhánh.";
            case 78 -> "Đối chiếu hai vết nhựa sáng trên cầu phía tây và đông. Trở vào lõi, nhìn xuống tám gân rễ.";
            default -> "Tại cửa đồng, chạm trụ gọi Typhon. Sau khi giữ ấn, gọi Gaia tại cùng trụ.";
        };
    }
    static String dirLabel(ServerPlayer p,BlockPos target){
        double dx=target.getX()+.5-p.getX(),dz=target.getZ()+.5-p.getZ();
        int dist=(int)Math.round(Math.hypot(dx,dz));
        String d=Math.abs(dz)>Math.abs(dx)?(dz<0?"Bắc":"Nam"):(dx<0?"Tây":"Đông");
        return d+" • "+dist+"m";
    }
    static String shortName(String inscription){
        int sep=inscription.indexOf('·');
        return sep>0?inscription.substring(0,sep).trim():inscription;
    }
    static List<Mark> allMarks(int n){
        var marks=new ArrayList<>(List.of(clues[n]));
        if(n==15&&EarthTree.active()){
            marks.set(0,at(-69,-83,"Cầu tây · Nhựa nuôi cây chảy về tim. Rễ siết hút nhựa ra ngoài."));
            marks.set(1,at(69,-83,"Cầu đông · Ba rễ hút nhựa. Cúi nhìn chiều chảy ở chân từng rễ trong lõi."));
        }
        if(n==8||n==12||n==15||n==16){
            int total=n==12?6:8;
            for(int j=0;j<total;j++){
                double angle=2*Math.PI*j/total;
                int r=n==16?13:n==8?9:17;
                String title=switch(n){
                    case 8->"Bát đồng "+(j+1);
                    case 12->"Cung "+(j+1);
                    case 15->"Gân rễ "+(j+1);
                    default->relics[solarOrder[j]];
                };
                marks.add(at((int)Math.round(r*Math.sin(angle)),(n==16?66:-107)-(int)Math.round(r*Math.cos(angle)),title));
            }
        }
        return marks;
    }
    static BlockPos originOf(ServerPlayer p,int n){
        if(n<8)return Sites.anchor(n);
        if(n==15&&EarthTree.active())return new BlockPos(1600,EarthTree.FLOOR,0);
        return new BlockPos(Courts.x(n-8),Courts.ground(n-8),0);
    }
    static String objectiveKey(ServerPlayer p,int n){
        if(n!=15||!EarthTree.active())return "$solrpg.rite.task."+n;
        return switch(stage(p)){
            case 75 -> "$solrpg.rite.tree.75";
            case 76 -> "$solrpg.rite.tree.76";
            case 77 -> "$solrpg.rite.tree.77";
            case 78 -> "$solrpg.rite.tree.78";
            default -> "$solrpg.rite.tree.79";
        };
    }
    static String dirLabelKey(ServerPlayer p,BlockPos target){
        double dx=target.getX()+.5-p.getX(),dz=target.getZ()+.5-p.getZ();
        int dist=(int)Math.round(Math.hypot(dx,dz));
        String d=Math.abs(dz)>Math.abs(dx)?(dz<0?"north":"south"):(dx<0?"west":"east");
        return "$solrpg.rite.dir_fmt|$solrpg.dir."+d+"|"+dist;
    }
    static String markKey(int n,int j){
        if(n==15&&EarthTree.active()&&j<2)return "$solrpg.rite.clue_tree."+j;
        return "$solrpg.rite.clue."+n+"_"+j;
    }
    static String titleKey(int n){return n<8?"$solrpg.rite.shrine."+n:BossCombat.titles[n-8];}
    static void bookPage(ServerPlayer p,int n){
        var origin=originOf(p,n);
        var marks=allMarks(n);
        int base=clues[n].length,v=bits(p,n),done=0;
        var entries=new ArrayList<BossArt.RitualEntry>();
        String next=objectiveKey(p,n);
        for(int j=0;j<base;j++){
            boolean found=(v&(1<<j))!=0;
            if(found)done++;
            String where=origin!=null?dirLabelKey(p,origin.offset(marks.get(j).x,marks.get(j).y,marks.get(j).z)):"";
            String mk=markKey(n,j);
            entries.add(new BossArt.RitualEntry(mk+".short",mk,found,where));
        }
        if(done<base){
            for(int j=0;j<base;j++)if((v&(1<<j))==0){
                String mk=markKey(n,j)+".short";
                String where=origin!=null?dirLabelKey(p,origin.offset(marks.get(j).x,marks.get(j).y,marks.get(j).z)):"";
                next=where.isEmpty()?"$solrpg.rite.next_find_plain|"+mk:"$solrpg.rite.next_find|"+mk+"|"+where;
                break;
            }
        }
        var payload=new BossArt.RitualPayload(titleKey(n),objectiveKey(p,n),done,base,next,entries);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new Sol.Sync("@ritual|"+BossArt.JSON.toJson(payload)));
    }
    static void grantTool(ServerPlayer p,int n){
        var item=switch(n){
            case 0->SolItems.RITUAL_BELL_MOULD.get();
            case 8->SolItems.RITUAL_BLACK_MIRROR.get();
            case 9->SolItems.RITUAL_CLOUD_LENS.get();
            case 10->SolItems.RITUAL_BRIDGE_BANNER.get();
            case 13->SolItems.RITUAL_FROST_LENS.get();
            case 14->SolItems.RITUAL_ABYSS_LANTERN.get();
            case 15->SolItems.RITUAL_MOSS_ASTROLABE.get();
            default->null;
        };
        if(item==null||p.getInventory().countItem(item)>0)return;
        var st=new net.minecraft.world.item.ItemStack(item);
        Component itemName=st.getHoverName();
        if(!p.getInventory().add(st))p.drop(st,false);
        p.serverLevel().playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
            net.minecraft.sounds.SoundSource.PLAYERS,0.85f,1.2f);
        bannerTr(p,Component.empty(),Component.translatable("solrpg.rite.got_tool",itemName).withStyle(net.minecraft.ChatFormatting.GOLD));
    }
    static void clearTools(ServerPlayer p){
        var inv=p.getInventory();
        for(int k=0;k<inv.getContainerSize();k++){
            if(inv.getItem(k).getItem() instanceof SolItems.RitualToolItem)inv.setItem(k,net.minecraft.world.item.ItemStack.EMPTY);
        }
    }
    static void useTool(ServerPlayer p,int kind){
        if(kind==6)return; // passive bell mould
        int n=switch(kind){case 0->8;case 1->9;case 2->10;case 3->13;case 4->14;default->15;};
        if(stage(p)!=((n-8)*10+8)||!Courts.inCourt(p,n-8)){sayTr(p,"solrpg.rite.tool_wrong_place");return;}
        var origin=originOf(p,n);
        if(origin==null)return;
        // Banner plants directly at bridge center (idx=2)
        if(kind==2){
            var bridge=origin.offset(0,0,-43);
            if(!bridge.closerThan(p.blockPosition(),10)){sayTr(p,"solrpg.rite.banner_bridge");return;}
            if((bits(p,10)&7)!=7){sayTr(p,"solrpg.rite.banner_need");return;}
            record(p,10,1<<2);
            triggerCourtWave(p,10,origin);
            return;
        }
        // Lantern reveals nearby dry-ink clue on Right-Click
        if(kind==4){
            int v=bits(p,14);
            var marks=allMarks(14);
            for(int j=0;j<marks.size();j++){
                if((v&(1<<j))!=0)continue;
                var b=origin.offset(marks.get(j).x,marks.get(j).y,marks.get(j).z);
                if(b.closerThan(p.blockPosition(),8)){
                    record(p,14,1<<j);
                    notifyClueTr(p,Component.translatable(markKey(14,j).substring(1)+".short"),Integer.bitCount(bits(p,14)),marks.size());
                    if((bits(p,14)&3)==3)grant(p,6);
                    return;
                }
            }
            sayTr(p,"solrpg.rite.lantern_hint");
        }
    }
    static void banner(ServerPlayer p,String title,String subtitle){
        bannerTr(p,Component.literal(title),Component.literal(subtitle));
    }
    static void bannerTr(ServerPlayer p,Component title,Component subtitle){
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(6,46,12));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(subtitle));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(title));
    }
    static void notifyClue(ServerPlayer p,String name,int done,int total){
        notifyClueTr(p,Component.literal(name),done,total);
    }
    static void notifyClueTr(ServerPlayer p,Component name,int done,int total){
        p.serverLevel().playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
            net.minecraft.sounds.SoundSource.PLAYERS,0.9f,1.2f);
        bannerTr(p,Component.empty(),Component.translatable("solrpg.rite.clue_found",name,done,total).withStyle(net.minecraft.ChatFormatting.GREEN));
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
    static void sendGuide(ServerPlayer p,int n,BlockPos origin){
        var marks=allMarks(n);
        int base=clues[n].length,v=bits(p,n);
        int foundBase=Integer.bitCount(v&((1<<base)-1));
        var lines=new ArrayList<String>();
        if(foundBase<base){
            lines.add("$solrpg.rite.guide.follow");
            lines.add("$solrpg.rite.guide.clues|"+foundBase+"|"+base);
        }else if(n<8){
            int pv=persistent(p).getInt("solPuzzle"+n);
            lines.add("$solrpg.rite.guide.done|"+base+"|"+base);
            switch(n){
                case 0->{lines.add("$solrpg.rite.guide.p0");lines.add("$solrpg.rite.guide.p0_sub");}
                case 1->{lines.add("$solrpg.rite.guide.p1");lines.add("$solrpg.rite.guide.p1_sub|"+pv);}
                case 2->{lines.add("$solrpg.rite.guide.p2");lines.add("$solrpg.rite.guide.p2_sub|"+Integer.bitCount(pv));}
                case 3->{lines.add("$solrpg.rite.guide.p3");lines.add("$solrpg.rite.guide.p3_sub|"+pv);}
                case 4->{lines.add("$solrpg.rite.guide.p4");}
                case 5->{lines.add("$solrpg.rite.guide.p5");lines.add("$solrpg.rite.guide.p5_sub|"+pv);}
                case 6->{int tide=(pv&1)*2+((pv>>1)&1)*3+((pv>>2)&1)*4+((pv>>3)&1)*8;lines.add("$solrpg.rite.guide.p6");lines.add("$solrpg.rite.guide.p6_sub|"+tide);}
                default->{lines.add("$solrpg.rite.guide.p7");lines.add("$solrpg.rite.guide.p7_sub|"+Integer.bitCount(pv));}
            }
        }else{
            lines.add("$solrpg.rite.guide.done|"+base+"|"+base);
            lines.add("$solrpg.rite.guide.c"+n);
        }
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,
            new Sol.Sync("@ritual_guide|"+titleKey(n)+"|"+String.join("\n",lines)));
    }
    static void inspect(ServerPlayer p,int n,BlockPos origin){
        boolean pressed=edge(p);
        var marks=allMarks(n);
        int count=clues[n].length;
        int v=bits(p,n);
        boolean usingLens=p.isUsingItem()&&p.getUseItem().getItem() instanceof SolItems.RitualToolItem;
        int toolKind=usingLens?((SolItems.RitualToolItem)p.getUseItem().getItem()).kind:-1;

        int idx=-1;double nearest=Double.MAX_VALUE;
        var evidence=new ArrayList<BossArt.Evidence>();
        for(int j=0;j<marks.size();j++){
            var a=marks.get(j);var b=origin.offset(a.x,a.y,a.z);
            double dist=b.distToCenterSqr(p.position());
            if(dist>110*110)continue;
            boolean read=(v&(1<<j))!=0;
            boolean locked=(j<count)&&((n==8&&j>0&&(v&1)==0)||(n==9&&j==3&&(v&7)!=7)||(n==10&&j>=3&&(v&7)!=7)||(n==11&&j>=2&&(v&3)!=3)||(n==13&&j>=1&&(v&1)==0))
                ||(j>=count&&(v&((1<<count)-1))!=(1<<count)-1);
            if(p.tickCount%10==0){
                int flow=n==15&&j>=count?(Set.of(1,4,6).contains(j-count)?1:-1):n==7?(j<3?-1:1):0;
                String lbl=j<count?shortName(a.inscription):a.inscription;
                String hint=read?"✓ Đã khảo sát":locked?"Cần lấy dấu trước":switch(n){
                    case 8->j>0&&j<count?"↑ Giơ Gương Đen soi mái":"[Shift] Khảo sát";
                    case 9->"↑ Giơ Kính Lọc Mây / [Shift]";
                    case 10->j==2?"Cầm Chiến Kỳ / [Shift]":"[Shift] Khảo sát";
                    case 13->j>=1?"↑ Giơ Mảnh Băng / [Shift]":"[Shift] Khảo sát";
                    case 14->"Cầm Đèn Vực Sâu / [Shift]";
                    case 15->j>=count?"Nhìn xuống + [Shift]":"[Shift] Khảo sát";
                    default->"[Shift] Khảo sát";
                };
                int st=read?1:locked?2:0;
                evidence.add(new BossArt.Evidence(b.getX()+.5,b.getY()+1.3,b.getZ()+.5,token(n,j,count),read,flow,
                    Math.atan2(a.x,a.z+(n==15?107:0)),lbl,hint,st,j));
                if(dist<=32*32)glint(p,b,read);
            }
            if(dist<nearest){nearest=dist;idx=j;}
        }
        if(p.tickCount%10==0){
            BossCombat.send(p,"@marks|",evidence);
            if(n>=8)BossCombat.send(p,"@puzzle|",new BossArt.PuzzleState(n,origin.getX()+.5,origin.getY(),origin.getZ()+.5,v,0,count,0,true));
            if(p.tickCount%20==0)sendGuide(p,n,origin);
        }
        if(idx<0||nearest>30)return;
        // Auto-trigger only for aimed spyglass lenses with look checks.
        boolean autoTrigger=(v&(1<<idx))==0&&((n==8&&toolKind==0&&idx>0&&idx<count&&p.getLookAngle().y>.32)
            ||(n==13&&toolKind==3&&idx>=1));
        if(!pressed&&!autoTrigger)return;
        var mark=marks.get(idx);
        if(n==15&&idx>=count&&p.getLookAngle().y>-.15){sayTr(p,"solrpg.rite.look_sap");return;}
        if(idx<count){
            if(n==16&&idx==0){
                StoryStations.openCard(p,"$solrpg.rite.sun_card.badge","$solrpg.rite.sun_card.title",
                    "$solrpg.rite.sun_card.story",
                    "$solrpg.rite.sun_card.clue",
                    "$solrpg.rite.sun_card.footer");
            }
            if(n==7&&idx>=3&&persistent(p).getInt("solPuzzle7")!=0){
                persistent(p).putInt("solPuzzle7",0);
                sayTr(p,"solrpg.rite.root_regrow");
            }
            if(n==9&&idx==3){
                if((v&7)!=7){sayTr(p,"solrpg.rite.need_lens_hands");return;}
                if(p.getLookAngle().x>-.5){sayTr(p,"solrpg.rite.face_mirror");return;}
            }
            if(n==10&&idx>=3){
                if((v&7)!=7){sayTr(p,"solrpg.rite.need_bridge_proof");return;}
                if(idx==3){sayTr(p,"solrpg.rite.flag_chipped");return;}
            }
            if(n==8&&idx>0){
                if((v&1)==0){sayTr(p,"solrpg.rite.need_black_mirror");return;}
                if(p.getLookAngle().y<.32){sayTr(p,"solrpg.rite.look_roof");return;}
            }
            if(n==11&&idx>=2&&(p.getLookAngle().z>-.6||(v&3)!=3)){sayTr(p,"solrpg.rite.need_wires_north");return;}
            if(n==13&&idx>=1&&((v&1)==0||idx==1&&p.getLookAngle().x<.7||idx==2&&((v&2)==0||p.getLookAngle().x>-.7))){
                sayTr(p,"solrpg.rite.look_arch");return;
            }
            boolean isNew=(v&(1<<idx))==0;
            record(p,n,1<<idx);
            if(n==0&&idx==1)grantTool(p,0);
            if((n==8||n==9||n==13||n==14||n==15)&&idx==0)grantTool(p,n);
            if(n==10&&idx==4){grantTool(p,10);if(isNew)sayTr(p,"solrpg.rite.got_banner");}
            if(isNew){
                notifyClueTr(p,Component.translatable(markKey(n,idx).substring(1)),Integer.bitCount(bits(p,n)&((1<<count)-1)),count);
                sendGuide(p,n,origin);
            }else if(n==0&&idx<2){
                sayTr(p,idx==1?"solrpg.rite.holding_bronze":"solrpg.rite.holding_silver");
            }else{
                sayTr(p,"solrpg.rite.already_inspected");
            }
        }else{
            if((v&((1<<count)-1))!=(1<<count)-1){sayTr(p,"solrpg.rite.need_all_marks");return;}
            if(n==16&&persistent(p).getInt("solSunW1_n")>0){
                int w1=BossMinions.remainingTrial(p,"solSunW1");
                if(w1>0){sayTr(p,"solrpg.trial.guards_left",w1);return;}
                BossMinions.clearTrialWave(party(p,16),"solSunW1");
            }
            int j=idx-count;
            boolean correct=switch(n){
                case 8->j==7;
                case 12->j==2;
                case 15->j==1||j==4||j==6;
                default->solarOrder[j]==Integer.bitCount(v>>count);
            };
            if(!correct){
                if(n==15)for(var q:party(p,n))persistent(q).putInt(key(n),bits(q,n)&3);
                sayTr(p,n==15?"solrpg.rite.wrong_root":"solrpg.rite.wrong_mark");return;}
            if(n==16&&solarOrder[j]%2==1){
                bannerTr(p,Component.empty(),Component.translatable("solrpg.rite.echo_complete",(solarOrder[j]/2+1)).withStyle(net.minecraft.ChatFormatting.YELLOW));
                if(solarOrder[j]==3){
                    BossMinions.spawnTrialWave(p,party(p,16),2,"solSunW1",4,origin.offset(0,0,66));
                }
            }
            record(p,n,1<<idx);
            notifyClue(p,mark.inscription,Integer.bitCount(bits(p,n)),count+1);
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
            if(n==10&&idx!=2){sayTr(p,"solrpg.rite.banner_bridge");return;}
            if(n==11&&idx!=3){sayTr(p,"solrpg.rite.close_east_wire");return;}
            if(n==8||n==10||n==11||n==12||n==15||n==16){
                triggerCourtWave(p,n,origin);
                return;
            }
            grant(p,n-8);
        }
    }
    private static void triggerCourtWave(ServerPlayer p,int n,BlockPos origin){
        String wk="solCourtW"+n;
        var members=party(p,n);
        if(persistent(p).getBoolean("solCourtWave"+n)){
            int rem=BossMinions.remainingTrial(p,wk);
            if(rem>0){sayTr(p,"solrpg.trial.guards_left",rem);return;}
            if(rem==0){
                for(var q:members)persistent(q).remove("solCourtWave"+n);
                BossMinions.clearTrialWave(members,wk);
                grant(p,n-8);
                return;
            }
            BossMinions.clearTrialWave(members,wk);
            for(var q:members)persistent(q).remove("solCourtWave"+n);
        }
        int ch=n==16?7:n-8;
        BlockPos spawnAt=n==16?origin.offset(0,0,66):origin.offset(0,0,-66);
        BossMinions.spawnTrialWave(p,members,ch,wk,4,spawnAt);
        for(var q:members)persistent(q).putBoolean("solCourtWave"+n,true);
    }
    static void glint(ServerPlayer p,BlockPos b,boolean read){
        p.serverLevel().sendParticles(p,read?ParticleTypes.HAPPY_VILLAGER:ParticleTypes.ENCHANT,false,
            b.getX()+.5,b.getY()+.8,b.getZ()+.5,9,.28,.25,.28,0);
    }
    static void grant(ServerPlayer p,int i){
        for(var q:party(p,i+8)){
            if(i==8&&persistent(q).getInt(Trial5.key(8))!=15)continue;
            clearTools(q);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(q,new Sol.Sync("@ritual_guide|"));
            if(i==8){persistent(q).putBoolean("solar5",true);sayTr(q,"solrpg.rite.solar_ready");continue;}
            Sol.cmd(q,"function sol:unlock"+i);
            if(i==1||i==6){
                persistent(q).putBoolean("newDepth"+i,true);
                Sol.cmd(q,"function sol:shaft/resume"+i);
            }
            bannerTr(q,
                Component.translatable(i==1||i==6?"solrpg.rite.shaft_open":"solrpg.rite.seal_open").withStyle(net.minecraft.ChatFormatting.GOLD),
                Component.translatable(i==1||i==6?"solrpg.rite.shaft_open_sub":"solrpg.rite.seal_open_sub").withStyle(net.minecraft.ChatFormatting.WHITE));
        }
    }
    static void shaft(ServerPlayer p,int i){
        int floor=persistent(p).getInt("vaultProof"+i);
        if(floor<0||floor>=3)return;
        boolean press=edge(p);int y=levels[floor];
        int k=i==1?0:1;
        var clue=new BlockPos(0,y,-85);
        if(p.tickCount%10==0)glint(p,clue,false);
        if(Math.abs(p.getY()-y)>5)return;
        if(p.tickCount%10==0)BossCombat.send(p,"@puzzle|",new BossArt.PuzzleState(100+i,0.5,y,-123.5,floor,0,3,0,true));
        boolean readClue=(bits(p,i+8)&1<<(12+floor))!=0;
        if(p.tickCount%20==0){
            String gTitle="$solrpg.rite.shaft_title|"+BossCombat.titles[i]+"|"+(floor+1);
            String gBody=readClue
                ? "$solrpg.rite.shaft_read_1\n$solrpg.rite.shaft_read_2|"+(floor+1)
                : "$solrpg.rite.shaft_unread_1|"+(floor+1)+"\n$solrpg.rite.shaft_unread_2";
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new Sol.Sync("@ritual_guide|"+gTitle+"|"+gBody));
        }
        if(p.blockPosition().closerThan(clue,5)){
            sayTr(p,"solrpg.rite.deep."+k+"_"+floor);
            record(p,i+8,1<<(12+floor));
        }
        String shaftWk="solShaftW"+i;
        if(floor==2&&persistent(p).getBoolean("solShaftWave"+i)){
            int rem=BossMinions.remainingTrial(p,shaftWk);
            if(rem>0){
                if(p.tickCount%20==0)sayTr(p,"solrpg.trial.guards_left",rem);
                return;
            }else if(rem==0){
                BossMinions.clearTrialWave(party(p,i+8),shaftWk);
                for(var q:party(p,i+8)){
                    persistent(q).remove("solShaftWave"+i);
                    if(persistent(q).getInt("vaultProof"+i)==2){
                        persistent(q).putInt("vaultProof"+i,3);
                        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(q,new Sol.Sync("@ritual_guide|"));
                        Sol.cmd(q,"function sol:shaft/pass"+i+"_2");
                        sayTr(q,"solrpg.rite.shaft_pass");
                    }
                }
                return;
            }else{
                var members=party(p,i+8);
                BossMinions.clearTrialWave(members,shaftWk);
                for(var q:members)persistent(q).remove("solShaftWave"+i);
                sayTr(p,"solrpg.trial.guards_reset");
            }
        }
        for(int x:new int[]{-18,18}){
            var b=new BlockPos(x,y,-105);
            if(p.tickCount%10==0)glint(p,b,false);
            if(!press||!p.blockPosition().closerThan(b,5))continue;
            if((bits(p,i+8)&1<<(12+floor))==0){sayTr(p,"solrpg.rite.shaft_read_first");return;}
            if((x>0)!=(k==0?floor==1:floor!=1)){
                BossMinions.spawnAmbush(p,i,2);
                sayTr(p,"solrpg.rite.shaft_wrong");return;
            }
            if(floor==2){
                BossMinions.spawnTrialWave(p,party(p,i+8),i,shaftWk,3,b);
                for(var q:party(p,i+8))persistent(q).putBoolean("solShaftWave"+i,true);
                return;
            }
            for(var q:party(p,i+8))if(persistent(q).getInt("vaultProof"+i)==floor){
                persistent(q).putInt("vaultProof"+i,floor+1);
                if(floor+1>=3)net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(q,new Sol.Sync("@ritual_guide|"));
                Sol.cmd(q,"function sol:shaft/pass"+i+"_"+floor);
                sayTr(q,"solrpg.rite.shaft_pass");
            }
        }
    }
    static void tick(ServerPlayer p,int i,int s){
        boolean guard=s%10==3;
        var origin=guard?Sites.anchor(i):new BlockPos(Courts.x(i),Courts.ground(i),0);
        if(guard?(origin==null||p.level().dimension()!=Level.OVERWORLD||!origin.closerThan(p.blockPosition(),70)):!Courts.inCourt(p,i))return;
        int n=guard?i:i+8;
        if(n==15&&EarthTree.active())origin=new BlockPos(1600,EarthTree.FLOOR,0);
        boolean done=guard?p.getTags().contains("sol_clear"+i):unlocked(p,i);
        if(!done){
            if(!guard&&s%10==9){
                shaft(p,i);
            }else if(persistent(p).getBoolean("solCourtWave"+n)){
                String wk="solCourtW"+n;
                var members=party(p,n);
                int rem=BossMinions.remainingTrial(p,wk);
                if(rem>0){
                    if(p.tickCount%20==0)sayTr(p,"solrpg.trial.guards_left",rem);
                }else if(rem==0){
                    for(var q:members)persistent(q).remove("solCourtWave"+n);
                    BossMinions.clearTrialWave(members,wk);
                    grant(p,n-8);
                }else{
                    BossMinions.clearTrialWave(members,wk);
                    for(var q:members)persistent(q).remove("solCourtWave"+n);
                    sayTr(p,"solrpg.trial.guards_reset");
                }
            }else if(i!=8||persistent(p).getInt(Trial5.key(8))==15){
                inspect(p,n,origin);
            }else if(p.tickCount%100==0){
                sayTr(p,"solrpg.rite.find_echoes");
            }
        }
        if(p.tickCount%10!=0)return;

        var c=BossCombat.center(p,i,guard);
        if(c==null||!c.closerThan(p.blockPosition(),65)||BossCombat.occupied(p.serverLevel(),c,i,guard))return;
        BossCombat.send(p,"@altar|",new BossArt.Shrine(BossCombat.model(p,i,guard),c.getX()+.5,c.getY()+(guard?1:0),c.getZ()+.5,
            done?100:Math.min(90,Integer.bitCount(bits(p,n))*12),pending.containsKey(s)));
    }
    static void rematchAltar(ServerPlayer p){
        if(p.tickCount%10!=0)return;
        var l=p.serverLevel();
        int st=stage(p);
        if(l.dimension()==Level.OVERWORLD){
            for(int ch=0;ch<8;ch++){
                if(st<=ch*10+3)continue;
                var c=BossCombat.center(p,ch,true);
                if(c==null||!c.closerThan(p.blockPosition(),65)||BossCombat.occupied(l,c,ch,true))continue;
                BossCombat.send(p,"@altar|",new BossArt.Shrine(BossCombat.guards[ch],c.getX()+.5,c.getY()+1,c.getZ()+.5,100,pending.containsKey(1000+ch)));
                return;
            }
        }
        for(int ch=0;ch<=8;ch++){
            if(st<=(ch==8?80:ch*10+9)||!Courts.inCourt(p,ch))continue;
            var c=BossCombat.center(p,ch,false);
            if(c==null||!c.closerThan(p.blockPosition(),65)||BossCombat.occupied(l,c,ch,false))continue;
            BossCombat.send(p,"@altar|",new BossArt.Shrine(BossCombat.kings[ch],c.getX()+.5,c.getY(),c.getZ()+.5,100,pending.containsKey(1010+ch)));
            return;
        }
    }
}
