package sol;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.network.PacketDistributor;
import static sol.Conquest.persistent;

final class Ritual {
    static final String[] names={"Lò Chuông Câm","Thánh Đường Hơi Độc","Thành Lũy Cờ Rách","Điện Tro Sấm","Lăng Vành Khuyết","Tu Viện Đêm Trắng","Thánh Điện Triều Đen","Đại Điện Rễ Tù"};
    static int stage(ServerPlayer p){return Sol.score(p,"td").get();}
    static void book(ServerPlayer p){
        int s=stage(p);
        if(s==80||s>=2&&s<80&&s%10>=2)BossRites.bookPage(p,s==80?16:s/10+(s%10>=5?8:0));
        else sayTr(p,"solrpg.ritual.none_open");
    }
    static final int[] required={2,3,3,2,2,2,4,3};
    static int slot(int i,boolean planet,int j){return !planet&&i==5?j*2:j;}
    static String lock(int i,boolean planet,int j){return "rite_"+(planet?"p":"s")+i+"_"+j;}
    static void say(ServerPlayer p,String text){p.displayClientMessage(Component.literal("§6"+text),true);}
    static void sayTr(ServerPlayer p,String key,Object... args){p.displayClientMessage(Component.translatable(key,args).withStyle(net.minecraft.ChatFormatting.GOLD),true);}
    static List<ServerPlayer> group(ServerPlayer p,BlockPos c){
        return p.serverLevel().players().stream().filter(q->Threat.active(q)&&stage(q)==stage(p)&&q.blockPosition().closerThan(c,64)).toList();
    }
    static boolean mode(ServerPlayer p){
        if(!net.neoforged.fml.ModList.get().isLoaded("epicfight"))return true;
        if(EpicFightCompat.isEpicFightMode(p))return true;
        var d=persistent(p);long now=p.level().getGameTime();
        if(!d.contains("solWarn")||now-d.getLong("solWarn")>=40){
            d.putLong("solWarn",now);
            p.displayClientMessage(Component.translatable("solrpg.ritual.epicfight_hint", Component.keybind("key.epicfight.switch_mode")),true);
        }
        return false;
    }
    static ServerPlayer owner(Entity e){
        if(e instanceof ServerPlayer p)return p;
        if(e instanceof OwnableEntity a&&a.getOwner() instanceof ServerPlayer p)return p;
        if(e instanceof net.minecraft.world.entity.projectile.Projectile a&&a.getOwner() instanceof ServerPlayer p)return p;
        return null;
    }
    static boolean friendly(ServerPlayer attacker,ServerPlayer target){
        if(attacker==null||attacker==target)return false;
        if(SolParty.sameParty(attacker,target))return SolParty.blocksFriendlyFire(attacker,target);
        if(net.neoforged.fml.ModList.get().isLoaded("ftbteams"))
            return PartyProtection.blocks(attacker.getUUID(),target.getUUID(),FtbCompat.membersOf(target));
        return false;
    }
    private static boolean installed;
    static void install(){
        if(installed)return;
        installed=true;
        var bus=NeoForge.EVENT_BUS;
        Courts.install();
        bus.addListener(net.neoforged.bus.api.EventPriority.LOW,Threat::observeBoss);
        bus.addListener((net.neoforged.neoforge.event.tick.EntityTickEvent.Post e)->{
            if(e.getEntity() instanceof Mob m&&m.level() instanceof ServerLevel l&&m.getTags().contains("sol_managed")){
                Courts.confine(m,l);
                if(BossCombat.custom(m))BossCombat.tick(m,l);
                else if(m.tickCount%5==0)Trial5.resonance(m,l);
            }
        });
        bus.addListener((ServerTickEvent.Post e)->{
            if(e.getServer().getTickCount()%20==0)pending.entrySet().removeIf(entry->{
                var leader=e.getServer().getPlayerList().getPlayer(entry.getValue());
                if(entry.getKey()>=1000)return leader==null||!Threat.active(leader)||persistent(leader).getInt("ritualKey")!=entry.getKey();
                return leader==null||!Threat.active(leader)||stage(leader)!=entry.getKey();
            });
        });
        bus.addListener((PlayerInteractEvent.EntityInteract e)->{
            if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof Interaction inter))return;
            // Open RitualScreen when interacting with tablets or cooled old dials
            for(String tag:inter.getTags()){
                if(tag.startsWith("ans")||tag.startsWith("sunkey")||tag.equals("sol_tablet")){
                    book(p);
                    e.setCanceled(true);return;
                }
            }
            if(StoryStations.tryInteract(p,inter)){e.setCanceled(true);return;}
            boolean guard=false;int ch=-1;
            if(inter.getTags().contains("solar")){ch=8;guard=false;}
            else for(int k=0;k<8;k++){
                if(inter.getTags().contains("call"+k)){ch=k;guard=true;break;}
                if(inter.getTags().contains("retry"+k)){ch=k;guard=false;break;}
            }
            if(ch<0)return;
            e.setCanceled(true);
            var pd=persistent(p);
            long nowTick=p.level().getGameTime();
            if(pd.getLong("lastPillarTouch")==nowTick)return;
            pd.putLong("lastPillarTouch",nowTick);
            if(!Threat.active(p)){
                p.removeTag("sol_begin");
                say(p,"Hãy chuyển sang chế độ Sinh tồn để triệu hồi.");
                return;
            }
            var l=p.serverLevel();
            if(l.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL){say(p,"Hãy tắt chế độ Hòa bình.");return;}
            var c=BossCombat.center(p,ch,guard);
            if(c!=null&&BossCombat.occupied(l,c,ch,guard)){
                say(p,"Đối thủ đang hiện diện trong sân!");
                return;
            }
            int s=stage(p);
            int reqStep=guard?ch*10+3:(ch==8?80:ch*10+9);
            if(s<reqStep){say(p,"Chưa tới chặng triệu hồi khu vực này.");return;}
            if(s==reqStep){
                if(guard&&l.dimension()==Level.OVERWORLD&&Sites.anchor(ch)!=null&&!p.getTags().contains("sol_clear"+ch)){
                    say(p,"Trụ đang bị phong ấn. Xem hộp Giải mã bên dưới ô nhiệm vụ.");return;
                }
                if(!guard&&(!Courts.inCourt(p,ch)||!BossRites.unlocked(p,ch))){
                    say(p,"Phong ấn còn giữ. Xem hộp Giải mã bên dưới ô nhiệm vụ.");return;
                }
                int pKey=1000+(guard?ch:10+ch);
                if(pending.containsKey(pKey)||pending.putIfAbsent(s,p.getUUID())!=null){say(p,"Nghi lễ đang được tiến hành.");return;}
                pd.putLong("ritualEnd",nowTick+100);pd.putLong("ritualPos",p.blockPosition().asLong());
                pd.putString("ritualDim",l.dimension().location().toString());
                say(p,"✦ Bắt đầu triệu hồi • Đứng yên 5 giây!");
                return;
            }
            boolean rematch=guard?(l.dimension()==Level.OVERWORLD&&c!=null):Courts.inCourt(p,ch);
            if(!rematch)return;
            int key=1000+(guard?ch:10+ch);
            int progStep=guard?ch*10+3:ch==8?80:ch*10+9;
            if(pending.containsKey(progStep)||pending.putIfAbsent(key,p.getUUID())!=null){say(p,"Nghi lễ đang được tiến hành.");return;}
            pd.putInt("ritualKey",key);pd.putBoolean("rematchGuard",guard);pd.putInt("rematchChapter",ch);
            pd.putLong("ritualEnd",nowTick+100);pd.putLong("ritualPos",p.blockPosition().asLong());
            pd.putString("ritualDim",l.dimension().location().toString());
            say(p,"✦ Tái đấu • Đứng yên 5 giây để triệu hồi.");
        });
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,(AttackEntityEvent e)->{
            if(e.getEntity() instanceof ServerPlayer attacker&&e.getTarget() instanceof ServerPlayer target&&friendly(attacker,target)){
                e.setCanceled(true);
                return;
            }
            if(e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof LivingEntity&&!(e.getTarget() instanceof ServerPlayer)&&!mode(p))e.setCanceled(true);
        });
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,(LivingIncomingDamageEvent e)->{
            var p=owner(e.getSource().getEntity());
            if(e.getEntity() instanceof ServerPlayer target){
                var attacker=p!=null?p:owner(e.getSource().getDirectEntity());
                if(friendly(attacker,target)){e.setCanceled(true);return;}
            }
            if(p!=null&&e.getEntity() instanceof SolBossEntity free&&free.getTags().contains("sol_free_boss")
                &&BossCombat.eligible(free,p)&&p.distanceToSqr(free)<96*96)
                persistent(free).putBoolean("in"+p.getUUID(),true);
            if(p!=null&&e.getEntity() instanceof Mob guardian&&BossCombat.custom(guardian)&&Conquest.index(guardian)>=0
                    &&!persistent(guardian).getBoolean("in"+p.getUUID())){
                var gd=persistent(guardian);
                int gch=Conquest.index(guardian),rstep=gd.getInt("ritualStep");
                boolean eligible=gd.getBoolean("rematch")
                    ? (Threat.active(p)&&Courts.inside(guardian,p.position()))
                    : (Threat.active(p)&&Courts.inside(guardian,p.position())
                        &&stage(p)==rstep
                        &&(p.getTags().contains("sol_clear"+gch)||teammateAtStep(p,rstep,guardian.blockPosition())));
                if(eligible)gd.putBoolean("in"+p.getUUID(),true);
                else{e.setCanceled(true);return;}
            }
            if(p!=null&&e.getEntity() instanceof Mob boss&&boss.getTags().contains("sol_managed")
                &&Threat.chapter(boss)>=0){
                var bd=persistent(boss);
                if(!bd.getBoolean("in"+p.getUUID())){
                    int ch=Threat.chapter(boss),rstep=bd.getInt("ritualStep");
                    boolean eligible=bd.getBoolean("rematch")
                        ? (Threat.active(p)&&Courts.inside(boss,p.position()))
                        : (Threat.active(p)&&Courts.inCourt(p,ch)
                            &&stage(p)==rstep&&(!BossCombat.custom(boss)||BossRites.unlocked(p,ch))
                            &&(rstep!=80||persistent(p).getBoolean("solar5"))
                            &&(BossCombat.minor(ch)==null||p.getTags().contains("seal"+ch)!=bd.getBoolean("minor")));
                    if(eligible)bd.putBoolean("in"+p.getUUID(),true);
                    else{e.setCanceled(true);return;}
                }
                bd.putLong("lastCombat",boss.level().getGameTime());
            }
            boolean magic=BossGear.isActiveCast()
                ||e.getSource().is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
                ||e.getSource().is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)
                ||e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)
                ||e.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile
                ||sol.magic.Training.isAbility(e.getSource());
            if(p!=null&&p!=e.getEntity()&&!(e.getEntity() instanceof ServerPlayer)&&!magic&&!mode(p)){e.setCanceled(true);return;}
            if(e.getSource().getEntity() instanceof Mob m&&persistent(m).getLong("solPeace")>m.level().getGameTime())e.setCanceled(true);
        });
        bus.addListener((LivingHealEvent e)->{
            if(!(e.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l)||!m.getTags().contains("sol_managed")||BossCombat.custom(m))return;
            long now=l.getGameTime();
            boolean near=l.players().stream().anyMatch(q->q.isAlive()&&!q.isSpectator()&&q.distanceToSqr(m)<=112*112);
            if(near||now-persistent(m).getLong("lastCombat")<600)e.setCanceled(true);
        });
        bus.addListener((LivingDamageEvent.Post e)->{
            if(e.getNewDamage()<=0)return;
            if(e.getEntity() instanceof Mob m&&m.getTags().contains("sol_managed"))
                persistent(m).putLong("lastCombat",m.level().getGameTime());
        });
        bus.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e)->{
            if(e.getEntity() instanceof Mob m&&e.getLevel() instanceof ServerLevel l&&!e.loadedFromDisk()){
                if(m instanceof SolBossEntity boss&&!boss.typeModel.isEmpty()&&Conquest.index(m)<0&&Threat.chapter(m)<0)
                    BossCombat.freeSpawn(boss);
                else bind(m,l);
            }
        });
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST,(LivingDeathEvent e)->{
            if(!e.isCanceled()&&e.getEntity() instanceof Mob m&&m.level() instanceof ServerLevel l){BossRevive.won(m,l);dead(m,l);}
            if(e.getEntity() instanceof ServerPlayer p&&Sol.ready(p)&&!e.isCanceled()){Courts.remember(p);Trial5.death(p);}
        });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e)->{
            if(e.getEntity() instanceof ServerPlayer p)BossRites.clearTools(p);
        });
        bus.addListener((PlayerTickEvent.Post e)->{
            if(!(e.getEntity() instanceof ServerPlayer p)||!Sol.ready(p)||!p.isAlive()||BossRevive.busy(p))return;
            int st=stage(p);
            if(st>=2&&st<=80&&(st%10==3||st%10==8||st%10==9||st==80)&&Threat.active(p)&&p.tickCount%5!=0){
                boolean was=persistent(p).getBoolean("ritualSneak");
                if(!was&&p.isShiftKeyDown())BossRites.tick(p,st/10,st);
                persistent(p).putBoolean("ritualSneak",p.isShiftKeyDown());
                return;
            }
            if(p.tickCount%5==0)tick(p);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e)->{
            if(e.getLevel() instanceof ServerLevel&&BossCombat.custom(e.getEntity()))BossCombat.forget(e.getEntity());
        });
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->{
            pending.clear();BossCombat.bars.clear();BossCombat.casts.clear();
        });
    }
    static final String[] champions={"cataclysm:ignited_berserker","awakened:archevoker","cataclysm:kobolediator","cataclysm:the_watcher","cataclysm:ignited_revenant","cataclysm:aptrgangr","cataclysm:deepling_brute","cataclysm:ender_golem"};
    static void wave(Marker a,ServerLevel l){
        var d=persistent(a);int i=d.getInt("chapter");
        var c=BlockPos.of(d.getLong("center"));
        var team=l.players().stream().filter(q->Threat.active(q)&&stage(q)==d.getInt("stage")&&q.blockPosition().closerThan(c,64)).toList();
        if(team.isEmpty())return;
        int live=0;
        for(int k=0;k<8;k++){
            String slot="unit"+k;
            if(!d.hasUUID(slot))continue;
            var mob=l.getEntity(d.getUUID(slot));
            if(mob instanceof Mob u&&u.isAlive()){
                live++;if(u.distanceToSqr(a)>40*40)u.teleportTo(a.getX()+1,a.getY()+1,a.getZ());
                if(u.getTarget()==null)u.setTarget(team.getFirst());
            }else if(mob==null){
                live++;
                if(d.getInt("miss"+k)>20){d.remove(slot);d.putBoolean("retry",true);}
                else d.putInt("miss"+k,d.getInt("miss"+k)+1);
            }else d.remove(slot);
        }
        var b=a.blockPosition();
        l.sendParticles(ParticleTypes.FLAME,b.getX()+.5,b.getY()+1.4,b.getZ()+.5,4,.35,.15,.35,.01);
        if(live>0){
            for(var q:team)if(q.distanceToSqr(a)<256)say(q,"⚔ Đợt "+d.getInt("round")+"/"+d.getInt("waves")+" • Còn "+live+" quân canh");
            return;
        }
        int round=d.getInt("round");
        if(d.getBoolean("retry")){round--;d.remove("retry");}
        if(round>=d.getInt("waves")){
            for(var q:team){
                q.addTag(d.getString("key"));say(q,"✓ Đã phá phong ấn • Chạm lại thiết bị");
                q.playNotifySound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,net.minecraft.sounds.SoundSource.PLAYERS,1,1);
            }
            l.sendParticles(ParticleTypes.HAPPY_VILLAGER,a.getX(),a.getY()+1,a.getZ(),24,.5,.5,.5,.05);
            a.discard();return;
        }
        if(l.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL){for(var q:team)say(q,"Chuyển khỏi Hòa bình để mở phong ấn.");return;}
        int count=Math.min(8,5+i/3+team.size()/3),made=0;
        for(int k=0;k<count;k++){
            boolean chief=k==0&&round+1==d.getInt("waves")&&d.getBoolean("mini");
            for(int r=0;r<64;r++){
                double t=(r+k*11)*2.4;
                BlockPos spawn=b.offset((int)Math.round((2+r%5)*Math.cos(t)),0,(int)Math.round((2+r%5)*Math.sin(t)));
                for(int h:new int[]{0,-1,1,-2,2}){
                    var at=spawn.above(h);
                    if(!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP)||!l.noCollision(new AABB(at).expandTowards(0,chief?2:1,0)))continue;
                    var u=Conquest.summon(l,at,chief?champions[i]:k%3==2?Conquest.ranged[i]:Conquest.ground[i],team.getFirst(),chief?2:k==1?1:0);
                    if(u==null)continue;
                    if(d.getInt("stage")%10==8)persistent(u).putInt("trial5",i+1);
                    u.addTag("sol_sentry");
                    u.addTag("sol_wave_"+i);
                    persistent(u).putUUID("gate",a.getUUID());persistent(u).putInt("slot",k);
                    d.putUUID("unit"+k,u.getUUID());d.remove("miss"+k);made++;break;
                }
                if(d.hasUUID("unit"+k))break;
            }
        }
        if(made>0)d.putInt("round",round+1);
    }

    static final Map<Integer,UUID> pending=new HashMap<>();
    static boolean teammateAtStep(ServerPlayer player,int step,BlockPos center){
        java.util.Set<UUID> members=new java.util.HashSet<>(SolParty.membersOf(player));
        if(net.neoforged.fml.ModList.get().isLoaded("ftbteams"))members.addAll(FtbCompat.membersOf(player));
        if(members.isEmpty())return false;
        for(var q:player.serverLevel().players())
            if(q!=player&&Threat.active(q)&&members.contains(q.getUUID())
                    &&stage(q)==step&&q.blockPosition().closerThan(center,64))return true;
        return false;
    }
    static boolean inWhiteCircle(ServerPlayer q, BlockPos center) {
        double dx = q.getX() - (center.getX() + 0.5);
        double dz = q.getZ() - (center.getZ() + 0.5);
        double dy = Math.abs(q.getY() - center.getY());
        return dx * dx + dz * dz <= 3.8 * 3.8 && dy <= 3.0;
    }
    static void bind(Mob m,ServerLevel l){
        int w=Conquest.index(m),i=w>=0?w:Threat.chapter(m);
        if(i<0||i>8)return;
        boolean mini=m.getTags().contains("keyboss"+i);
        int step=i==8?80:i*10+(w>=0?3:9);
        var d=persistent(m);
        if(d.contains("ritualStep"))return;
        m.addTag("sol_managed");
        d.putInt("ritualStep",step);d.putBoolean("minor",mini);
        d.putLong("solPeace",l.getGameTime()+40);
        boolean rematch=d.getBoolean("rematch");
        boolean hasCircle=rematch&&d.contains("rematchCircle");
        BlockPos circle=hasCircle?BlockPos.of(d.getLong("rematchCircle")):null;
        UUID summoner=hasCircle&&d.hasUUID("rematchSummoner")?d.getUUID("rematchSummoner"):null;
        String label=rematch?(w>=0?"TÁI ĐẤU • HỘ VỆ":"TÁI ĐẤU • CHÚA TỂ"):w>=0?"HỘ VỆ GIỮ CHÌA":mini?"KẺ GIỮ ẤN":"CHÚA TỂ";
        Component name=w>=0?Component.literal(Conquest.titles[i]):m.getName();
        for(var q:l.players()){
            if(rematch){
                if(!Threat.active(q))continue;
                boolean inside=hasCircle?(q.getUUID().equals(summoner)||inWhiteCircle(q,circle)):(w>=0||Courts.inCourt(q,i));
                if(!inside)continue;
                d.putBoolean("in"+q.getUUID(),true);
                PacketDistributor.sendToPlayer(q,new Sol.Sync("@arrival|"+label+"|"+name.getString()+"|"+(w>=0?names[i]:new String[]{"Sao Thủy","Sao Kim","Sao Hỏa","Sao Mộc","Sao Thổ","Thiên Vương","Hải Vương","Trái Đất","Mặt Trời"}[i])));
                continue;
            }
            if(q.distanceToSqr(m)>4096&&!(w<0&&Courts.enrolled(q,i)&&Courts.inCourt(q,i)))continue;
            PacketDistributor.sendToPlayer(q,new Sol.Sync("@arrival|"+label+"|"+name.getString()+"|"+(w>=0?names[i]:new String[]{"Sao Thủy","Sao Kim","Sao Hỏa","Sao Mộc","Sao Thổ","Thiên Vương","Hải Vương","Trái Đất","Mặt Trời"}[i])));
            if(w>=0&&Threat.active(q)&&stage(q)==step-1&&teammateAtStep(q,step,m.blockPosition())){
                // The member is at the shrine with the summoner. Do not clear their held item.
                Sol.cmd(q,"clear @s solrpg:seal_"+StoryMail.PLANETS[i]+"[custom_data~{seal"+i+":1b}] 1");
                Sol.score(q,"td").set(step);
                Sol.score(q,"nav").set(1);
                Sol.cmd(q,"advancement grant @s only sol:q"+step);
            }
            if(BossCombat.custom(m)&&w>=0&&!q.getTags().contains("sol_clear"+i)&&!teammateAtStep(q,step,m.blockPosition()))continue;
            if(!(Threat.active(q)||w<0&&Courts.enrolled(q,i)&&!q.isAlive())||stage(q)!=step||step==80&&!persistent(q).getBoolean("solar5")||w<0&&q.getTags().contains("seal"+i)==mini||BossCombat.custom(m)&&w<0&&!BossRites.unlocked(q,i))continue;
            d.putBoolean("in"+q.getUUID(),true);
        }
        l.playSound(null,m.blockPosition(),net.minecraft.sounds.SoundEvents.WITHER_SPAWN,net.minecraft.sounds.SoundSource.HOSTILE,.55f,1f);
        l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,m.getX(),m.getY()+1,m.getZ(),75,1,1,1,.06);
    }
    static net.minecraft.world.scores.ScoreAccess owed(ServerLevel l,String uuid){
        return l.getServer().getScoreboard().getOrCreatePlayerScore(net.minecraft.world.scores.ScoreHolder.forNameOnly("#raid"+uuid.replace("-","")),l.getServer().getScoreboard().getObjective("td"));
    }
    static void dead(Mob m,ServerLevel l){
        var d=persistent(m);
        if(d.hasUUID("gate")&&l.getEntity(d.getUUID("gate")) instanceof Marker a)
            persistent(a).remove("unit"+d.getInt("slot"));
        if(!d.contains("ritualStep")){
            if(m instanceof SolBossEntity&&m.getTags().contains("sol_free_boss")&&!d.getBoolean("settled")){
                d.putBoolean("settled",true);
                BossLoot.award(m,l,false);
            }
            return;
        }
        if(d.getBoolean("settled"))return;
        d.putBoolean("settled",true);
        if(d.getBoolean("rematch")){
            String bossName=m.getName().getString();
            for(String k:d.getAllKeys())if(k.startsWith("in")&&k.length()==38){
                var q=l.getServer().getPlayerList().getPlayer(UUID.fromString(k.substring(2)));
                if(q!=null)BossRites.banner(q,"§6✦ CHIẾN THẮNG TÁI ĐẤU","§f"+bossName);
            }
            BossLoot.award(m,l,false);
            return;
        }
        int step=d.getInt("ritualStep");
        boolean minor=d.getBoolean("minor");
        int ch=step/10;
        for(String k:d.getAllKeys())if(k.startsWith("in")&&k.length()==38){
            String uid=k.substring(2);
            owed(l,uid).set(step+(minor?100:0));
            if(minor&&ch>=0&&ch<8){
                var q=l.getServer().getPlayerList().getPlayer(UUID.fromString(uid));
                if(q!=null&&Sol.ready(q)&&!q.isCreative()&&!q.isSpectator())
                    Sol.reward(q,"mini"+ch,Math.round(CampaignXp.BOSS[ch]*.25));
            }
        }
        BossLoot.award(m,l,true);
    }
    static void tick(ServerPlayer p){
        int s=stage(p),i=s/10;
        var l=p.serverLevel();
        var d=persistent(p);
        if(p.tickCount%20==0&&p.isAlive()){
            StoryMail.replacements(p);
            StoryMail.deliver(p);
            StoryStations.clearPlaceholders(p);
        }
        if(p.tickCount%20==0&&Threat.active(p)){
            if(StoryMail.recover(p,s))return;
            var reward=owed(l,p.getStringUUID());int value=reward.get();
            if(value>0&&s==value%100){
                reward.set(0);
                Sol.cmd(p,"function sol:"+(value>=100?"crown/key":s%10==3?"won":"victory")+i);
                if(value<100&&s%10!=3)StoryStations.openVictoryCard(p,i);
                return;
            }
        }
        if(!Threat.active(p)){
            if(p.removeTag("sol_begin"))say(p,"Hãy chuyển sang chế độ Sinh tồn để kích hoạt nghi lễ.");
            return;
        }
        if(s<2)return;
        if(s<=80){
            Courts.tick(p,i,s);
            if(s==80){
                for(int j=0;j<4;j++)if(p.removeTag("sol_echo5_"+j))Trial5.echo(p,j);
                for(int j=0;j<3;j++)p.removeTag("sol_sunkey"+j);
            }
            if(s%10==8){
                for(int j=0;j<3;j++)p.removeTag("sol_device"+i+"_"+j);
                p.removeTag("drill6");
            }
            if(p.removeTag("sol_read"))book(p);
            if(s%10==3||s%10==8||s%10==9||s==80)BossRites.tick(p,i,s);
        }
        BossRites.rematchAltar(p);
        int rematchKey=d.getInt("ritualKey");
        if(rematchKey>=1000&&p.getUUID().equals(pending.get(rematchKey))){
            var c=BlockPos.of(d.getLong("ritualPos"));
            if(!p.blockPosition().closerThan(c,7)||!l.dimension().location().toString().equals(d.getString("ritualDim"))){
                pending.remove(rematchKey);d.remove("ritualKey");say(p,"Nghi lễ gián đoạn. Hãy chạm lại trụ.");return;
            }
            long remaining=d.getLong("ritualEnd")-l.getGameTime();
            if(remaining>0){
                for(var q:l.players())if(q.blockPosition().closerThan(c,64))say(q,"✦ Đứng trong vòng trắng để tham gia tái đấu • "+((remaining+19)/20)+" giây");
                for(int k=0;k<16;k++){
                    double ang=k*Math.PI/8+remaining*.03;
                    l.sendParticles(ParticleTypes.END_ROD,c.getX()+Math.cos(ang)*3,c.getY()+1,c.getZ()+Math.sin(ang)*3,1,0,0,0,0);
                }
                if(remaining%20<5)l.playSound(null,c,net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,net.minecraft.sounds.SoundSource.BLOCKS,1,1);
                return;
            }
            pending.remove(rematchKey);d.remove("ritualKey");
            BossCombat.summon(p,d.getInt("rematchChapter"),d.getBoolean("rematchGuard"),true,c);
            return;
        }
        if(s>80)return;
        if(p.removeTag("sol_begin")){
            if(l.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL){say(p,"Hãy tắt chế độ Hòa bình.");return;}
            if(s%10!=3&&s%10!=9&&s!=80)return;
            if(s%10==3){
                if(l.dimension()!=Level.OVERWORLD)return;
                if(Sites.anchor(i)!=null&&!p.getTags().contains("sol_clear"+i)){
                    say(p,"Trụ đang bị phong ấn. Hãy đọc bia và hoàn thành thử thách phế tích.");return;
                }
            }else if(!Courts.inCourt(p,i)||!BossRites.unlocked(p,i)){
                sayTr(p,"solrpg.ritual.seal_locked");return;
            }
            if(pending.putIfAbsent(s,p.getUUID())!=null){sayTr(p,"solrpg.ritual.in_progress");return;}
            d.putLong("ritualEnd",l.getGameTime()+100);d.putLong("ritualPos",p.blockPosition().asLong());
            d.putString("ritualDim",l.dimension().location().toString());
        }
        if(!p.getUUID().equals(pending.get(s)))return;
        var c=BlockPos.of(d.getLong("ritualPos"));
        if(!p.blockPosition().closerThan(c,7)||!l.dimension().location().toString().equals(d.getString("ritualDim"))){
            pending.remove(s);sayTr(p,"solrpg.ritual.interrupted");return;
        }
        long remaining=d.getLong("ritualEnd")-l.getGameTime();
        if(remaining>0){
            for(var q:l.players())if(q.blockPosition().closerThan(c,64))sayTr(q,"solrpg.ritual.gathering",((remaining+19)/20));
            for(int k=0;k<16;k++){
                double ang=k*Math.PI/8+remaining*.03;
                l.sendParticles(ParticleTypes.END_ROD,c.getX()+Math.cos(ang)*3,c.getY()+1,c.getZ()+Math.sin(ang)*3,1,0,0,0,0);
            }
            if(remaining%20<5)l.playSound(null,c,net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,net.minecraft.sounds.SoundSource.BLOCKS,1,1);
            return;
        }
        pending.remove(s);
        if(s%10!=3||Sites.anchor(i)!=null){
            BossCombat.summon(p,i,s%10==3);return;
        }
        p.addTag("sol_cast");
        try{Sol.cmd(p,"function sol:touch/call"+i);}
        finally{p.removeTag("sol_cast");}
    }
}

final class PartyProtection {
    static boolean blocks(UUID attacker,UUID target,Collection<UUID> members){
        return attacker!=null&&!attacker.equals(target)&&members.contains(attacker)&&members.contains(target);
    }
}
