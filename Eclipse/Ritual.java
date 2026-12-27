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
        else say(p,"Chưa có nghi lễ đang mở.");
    }
    static final int[] required={2,3,3,2,2,2,4,3};
    static int slot(int i,boolean planet,int j){return !planet&&i==5?j*2:j;}
    static String lock(int i,boolean planet,int j){return "rite_"+(planet?"p":"s")+i+"_"+j;}
    static void say(ServerPlayer p,String text){p.displayClientMessage(Component.literal("§6"+text),true);}
    static List<ServerPlayer> group(ServerPlayer p,BlockPos c){
        return p.serverLevel().players().stream().filter(q->Threat.active(q)&&stage(q)==stage(p)&&q.blockPosition().closerThan(c,64)).toList();
    }
    static boolean mode(ServerPlayer p){
        if(!net.neoforged.fml.ModList.get().isLoaded("epicfight"))return true;
        if(EpicFightCompat.isEpicFightMode(p))return true;
        var d=persistent(p);long now=p.level().getGameTime();
        if(!d.contains("solWarn")||now-d.getLong("solWarn")>=40){
            d.putLong("solWarn",now);
            p.displayClientMessage(Component.literal("§c⚠ §fNhấn §e[").append(Component.keybind("key.epicfight.switch_mode")).append("§e] §fđể bật Epic Fight"),true);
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
                return leader==null||!Threat.active(leader)||stage(leader)!=entry.getKey();
            });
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
            if(p!=null&&e.getEntity() instanceof Mob guardian&&BossCombat.custom(guardian)&&Conquest.index(guardian)>=0
                    &&!persistent(guardian).getBoolean("in"+p.getUUID())){e.setCanceled(true);return;}
            if(p!=null&&e.getEntity() instanceof Mob boss&&boss.getTags().contains("sol_managed")
                &&Threat.chapter(boss)>=0){
                var bd=persistent(boss);
                if(!bd.getBoolean("in"+p.getUUID())){
                    int ch=Threat.chapter(boss),rstep=bd.getInt("ritualStep");
                    boolean eligible=Threat.active(p)&&Courts.inCourt(p,ch)
                        &&stage(p)==rstep&&(!BossCombat.custom(boss)||BossRites.unlocked(p,ch))
                        &&(rstep!=80||persistent(p).getBoolean("solar5"))
                        &&p.getTags().contains("seal"+ch)!=bd.getBoolean("minor");
                    if(eligible)bd.putBoolean("in"+p.getUUID(),true);
                    else{e.setCanceled(true);return;}
                }
                bd.putLong("lastCombat",boss.level().getGameTime());
            }
            boolean magic=e.getSource().is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
                ||e.getSource().is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)
                ||e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)
                ||e.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile
                ||sol.magic.Training.isAbility(e.getSource());
            if(p!=null&&p!=e.getEntity()&&!(e.getEntity() instanceof ServerPlayer)&&!magic&&!mode(p)){e.setCanceled(true);return;}
            if(e.getSource().getEntity() instanceof Mob m&&persistent(m).getLong("solPeace")>m.level().getGameTime())e.setCanceled(true);
        });
        bus.addListener((LivingHealEvent e)->{
            if(!(e.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l)||!m.getTags().contains("sol_managed"))return;
            long now=l.getGameTime();
            boolean near=l.players().stream().anyMatch(q->q.isAlive()&&!q.isSpectator()&&q.distanceToSqr(m)<=112*112);
            if(near||now-persistent(m).getLong("lastCombat")<600)e.setCanceled(true);
        });
        bus.addListener((MobEffectEvent.Added e)->{
            if(!(e.getEntity() instanceof ServerPlayer target))return;
            var healer=owner(e.getEffectSource());
            if(healer==null||healer==target||!e.getEffectInstance().getEffect().is(net.minecraft.world.effect.MobEffects.REGENERATION))return;
            for(var boss:target.serverLevel().getEntitiesOfClass(Mob.class,target.getBoundingBox().inflate(64),a->a.getTags().contains("sol_managed")))
                if(persistent(boss).getBoolean("hit"+target.getUUID()))credit(boss,healer);
        });
        bus.addListener((LivingDamageEvent.Post e)->{
            if(e.getNewDamage()<=0)return;
            if(e.getEntity() instanceof Mob m){
                if(m.getTags().contains("sol_managed"))persistent(m).putLong("lastCombat",m.level().getGameTime());
                credit(m,owner(e.getSource().getEntity()));
            }
            if(e.getSource().getEntity() instanceof Mob m&&e.getEntity() instanceof ServerPlayer p)credit(m,p);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e)->{
            if(e.getEntity() instanceof Mob m&&e.getLevel() instanceof ServerLevel l&&!e.loadedFromDisk())bind(m,l);
        });
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST,(LivingDeathEvent e)->{
            if(!e.isCanceled()&&e.getEntity() instanceof Mob m&&m.level() instanceof ServerLevel l)dead(m,l);
            if(e.getEntity() instanceof ServerPlayer p&&Sol.ready(p)&&!e.isCanceled()){Courts.remember(p);Trial5.death(p);}
        });
        bus.addListener((PlayerTickEvent.Post e)->{
            if(e.getEntity() instanceof ServerPlayer p&&p.tickCount%5==0&&Sol.ready(p)&&p.isAlive())tick(p);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e)->{
            if(e.getLevel() instanceof ServerLevel&&BossCombat.custom(e.getEntity()))BossCombat.forget(e.getEntity());
        });
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->{
            pending.clear();BossCombat.bars.clear();BossCombat.casts.clear();
        });
    }
    static final String[] champions={"cataclysm:ignited_berserker","awakened:archevoker","cataclysm:kobolediator","cataclysm:the_watcher","cataclysm:ignited_revenant","cataclysm:aptrgangr","cataclysm:deepling_brute","cataclysm:ender_golem"};
    static boolean gate(ServerPlayer p,int i,int j,boolean planet,BlockPos pos,BlockPos center){
        if(!planet&&(i==0&&j==2||i==5&&j%2==1))return true;
        String key=lock(i,planet,j);
        if(p.getTags().contains(key)){
            for(var q:group(p,center))q.addTag(key);
            return true;
        }
        var l=p.serverLevel();
        var list=l.getEntitiesOfClass(Marker.class,new AABB(pos).inflate(4),a->a.getTags().contains(key));
        if(list.isEmpty()){
            Marker marker=EntityType.MARKER.create(l);
            if(marker==null)return false;
            marker.setPos(pos.getCenter());marker.addTag(key);marker.addTag("sol_trial");
            var d=persistent(marker);
            d.putInt("chapter",i);d.putInt("stage",stage(p));d.putLong("center",center.asLong());
            d.putBoolean("mini",planet&&j==2||!planet&&(i==4||i==7||i==2||j==required[i]-1&&i!=5||i==5&&j==2));
            d.putString("key",key);
            d.putInt("waves",planet||i>=3?2:1);
            l.addFreshEntity(marker);
        }
        say(p,"⚔ Phong ấn • Hạ quân canh rồi chạm lại thiết bị.");
        return false;
    }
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
    static void credit(Mob m,ServerPlayer p){
        if(p==null||!Threat.active(p))return;
        var d=persistent(m);
        if(d.getBoolean("in"+p.getUUID())&&p.distanceToSqr(m)<=96*96)d.putBoolean("hit"+p.getUUID(),true);
    }
    static boolean teammateAtStep(ServerPlayer player,int step,BlockPos center){
        java.util.Set<UUID> members=new java.util.HashSet<>(SolParty.membersOf(player));
        if(net.neoforged.fml.ModList.get().isLoaded("ftbteams"))members.addAll(FtbCompat.membersOf(player));
        if(members.isEmpty())return false;
        for(var q:player.serverLevel().players())
            if(q!=player&&Threat.active(q)&&members.contains(q.getUUID())
                    &&stage(q)==step&&q.blockPosition().closerThan(center,64))return true;
        return false;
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
        String label=w>=0?"HỘ VỆ GIỮ CHÌA":mini?"KẺ GIỮ ẤN":"CHÚA TỂ";
        Component name=w>=0?Component.literal(Conquest.titles[i]):m.getName();
        for(var q:l.players()){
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
        if(!d.contains("ritualStep")||d.getBoolean("settled"))return;
        d.putBoolean("settled",true);
        int step=d.getInt("ritualStep");
        for(String k:d.getAllKeys())if(k.startsWith("in")&&k.length()==38)
            owed(l,k.substring(2)).set(step+(d.getBoolean("minor")?100:0));
    }
    static void tick(ServerPlayer p){
        int s=stage(p),i=s/10;
        var l=p.serverLevel();
        var d=persistent(p);
        if(p.tickCount%20==0&&p.isAlive()){
            StoryMail.replacements(p);
            StoryMail.deliver(p);
        }
        if(p.tickCount%20==0&&Threat.active(p)){
            if(StoryMail.recover(p,s))return;
            var reward=owed(l,p.getStringUUID());int value=reward.get();
            if(value>0&&s==value%100){
                reward.set(0);
                Sol.cmd(p,"function sol:"+(value>=100?"crown/key":s%10==3?"won":"victory")+i);
                return;
            }
        }
        if(!Threat.active(p)||s<2||s>80)return;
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
        if(p.removeTag("sol_begin")){
            if(l.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL){say(p,"Hãy tắt chế độ Hòa bình.");return;}
            if(s%10!=3&&s%10!=9&&s!=80)return;
            if(s%10==3){
                if(l.dimension()!=Level.OVERWORLD||Sites.anchor(i)!=null&&!p.getTags().contains("sol_clear"+i))return;
            }else if(!Courts.inCourt(p,i)||!BossRites.unlocked(p,i)){
                say(p,"Phong ấn còn giữ. Đọc lại nhật ký và tìm các dấu khắc.");return;
            }
            if(pending.putIfAbsent(s,p.getUUID())!=null)return;
            d.putLong("ritualEnd",l.getGameTime()+100);d.putLong("ritualPos",p.blockPosition().asLong());
            d.putString("ritualDim",l.dimension().location().toString());
        }
        if(!p.getUUID().equals(pending.get(s)))return;
        var c=BlockPos.of(d.getLong("ritualPos"));
        if(!p.blockPosition().closerThan(c,7)||!l.dimension().location().toString().equals(d.getString("ritualDim"))){
            pending.remove(s);say(p,"Nghi lễ gián đoạn. Hãy chạm lại trụ.");return;
        }
        long remaining=d.getLong("ritualEnd")-l.getGameTime();
        if(remaining>0){
            for(var q:l.players())if(q.blockPosition().closerThan(c,64))say(q,"✦ Tập hợp • "+((remaining+19)/20)+" giây");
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
        try{Sol.cmd(p,"function sol:"+(s%10==3?"touch/call":"battle")+i);}
        finally{p.removeTag("sol_cast");}
    }
}

final class PartyProtection {
    static boolean blocks(UUID attacker,UUID target,Collection<UUID> members){
        return attacker!=null&&!attacker.equals(target)&&members.contains(attacker)&&members.contains(target);
    }
}
