package sol;

import java.util.*;
import net.minecraft.world.Difficulty;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import net.minecraft.world.scores.ScoreHolder;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class Conquest {
    record District(int spacing,int target,String realm,String policy){}
    static final Map<String,District> density=new HashMap<>();
    static final Map<Object,String> dimensions=new java.util.concurrent.ConcurrentHashMap<>();
    static {
        try(var in=Conquest.class.getResourceAsStream("/sol/districts.tsv")){
            for(String row:new String(Objects.requireNonNull(in).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).lines().skip(1).toList()){
                var v=row.split("\t");
                density.put(v[0],new District(Integer.parseInt(v[1]),Integer.parseInt(v[3]),v[4],v[5]));
            }
        }catch(java.io.IOException ex){throw new ExceptionInInitializerError(ex);}
    }
    public static boolean keep(String key,net.minecraft.world.level.chunk.ChunkGeneratorStructureState state,int x,int z){
        if(key.startsWith("sol:frontier/") && Math.abs(x)<=28 && Math.abs(z)<=28)return false;
        var spec=density.get(key);
        if(spec==null||spec.policy.equals("native"))return true;
        String dim=dimensions.get(state);
        if(dim==null)return true;
        if(!dim.equals(spec.realm))return !spec.policy.equals("exclusive");
        // Keep large starts away from the fixed campaign hub and the quest corridor.
        if(dim.startsWith("sol:") && Math.abs(x)<=28 && Math.abs(z)<=28)return false;

        double rate=spec.spacing*16.0/spec.target;
        return rate>=1||new Random(state.getLevelSeed()^((long)x*341873128712L+(long)z*132897987541L)^key.hashCode()).nextDouble()<rate*rate;
    }

    static final List<String> realms=List.of(Routes.dims);
    static final int GRID=1248;
    record Site(int x,int z,int rank,boolean sky){
        String label(){return (sky?"Đảo trên trời":"Hầm sâu")+" • "+switch(rank){
            case 6->"Huyền thoại";case 5->"Thành trì";default->"Pháo đài";};}
    }
    static Site site(long seed,int planet,int a,int b){
        Random random=new Random(seed+planet*1000003L+341873128712L*a+132897987541L*b);
        int x=GRID*a+GRID/2+random.nextInt(-100,101);
        int z=GRID*b+GRID/2+random.nextInt(-100,101);
        // Stagger legendary sites across alternate grid rows. Preserve the grid anchors.
        int rank=Math.floorMod(a,2)==0&&Math.floorMod(b,2)==0?6:Math.floorMod(a+b,3)==1?5:4;
        return new Site(x,z,rank,random.nextBoolean());
    }
    static int status(ServerLevel level,Site site,int value){
        var board=level.getScoreboard();
        var objective=board.getObjective("district");
        if(objective==null)return -1;
        var who=ScoreHolder.forNameOnly("#c"+level.dimension().location().getPath()+"_"+site.x+"_"+site.z);
        if(value>=0)board.getOrCreatePlayerScore(who,objective).set(value);
        var entry=board.getPlayerScoreInfo(who,objective);
        return entry==null?0:entry.value();
    }
    static void install(){
        Ritual.install();
        ShrineTrials.install();
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((net.neoforged.neoforge.event.level.LevelEvent.Load e)->{
            if(e.getLevel() instanceof ServerLevel l)dimensions.put(l.getChunkSource().getGeneratorState(),l.dimension().location().toString());
        });
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->dimensions.clear());
        bus.addListener(Conquest::tick);
        // The client already receives health and attributes while tracking the mob.
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e)->{
            if(e.getEntity() instanceof ServerPlayer p && e.getTarget() instanceof Mob m
                    && (m.getTags().contains("sol_keeper") || m.getTags().contains("sol_managed")))
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,
                        new Sol.Sync("@encounter|"+m.getId()+"|"+m.getUUID()+"|"+index(m)));
        });
        bus.addListener(Conquest::death);
        bus.addListener(Conquest::damage);
        bus.addListener(Threat::hit);
        bus.addListener((PlayerInteractEvent.RightClickItem event)->{
            if(event.getEntity() instanceof ServerPlayer p && p.isShiftKeyDown() && event.getItemStack().is(Items.COMPASS)
                    && !p.getCooldowns().isOnCooldown(Items.COMPASS) && Sites.enabled(p.server)){
                p.getCooldowns().addCooldown(Items.COMPASS,30);
                hint(p,4,false);
            }
        });
    }
    static void hint(ServerPlayer p,int rank,boolean gift){
        var l=p.serverLevel();
        int i=realms.indexOf(l.dimension().location().toString());
        if(i<0)return;
        double best=Double.MAX_VALUE;
        Site goal=null;
        for(int a=-4;a<=4;a++)for(int b=-4;b<=4;b++){
            Site t=site(l.getSeed(),i,Math.floorDiv(p.getBlockX(),GRID)+a,Math.floorDiv(p.getBlockZ(),GRID)+b);
            double d=Math.hypot(t.x-p.getX(),t.z+34-p.getZ());
            if(t.rank>=rank && d>120 && d<best && l.getWorldBorder().isWithinBounds(new BlockPos(t.x,64,t.z)) && status(l,t,-1)<2){
                goal=t;best=d;
            }
        }
        if(goal==null)return;
        var name=Component.literal(goal.label()+" • Tìm tháp đèn gần X "+goal.x+" Z "+(goal.z+34));
        p.sendSystemMessage(name);
        if(gift){
            var map=new ItemStack(Items.COMPASS);
            map.set(DataComponents.CUSTOM_NAME,name);
            map.set(DataComponents.LODESTONE_TRACKER,new LodestoneTracker(Optional.of(GlobalPos.of(l.dimension(),new BlockPos(goal.x,64,goal.z+34))),false));
            if(!p.addItem(map))p.drop(map,false);
        }
    }
    static void scan(ServerPlayer p,int i){
        ServerLevel l=p.serverLevel();
        Site site=site(l.getSeed(),i,Math.floorDiv(p.getBlockX(),GRID),Math.floorDiv(p.getBlockZ(),GRID));
        int x=site.x,z=site.z;
        if(Math.abs(p.getX()-x)>86||Math.abs(p.getZ()-z)>86||status(l,site,-1)!=0)return;
        // Do not stamp a new district across a previous build, settlement or shrine.
        for(int cx=(x-56)>>4;cx<=(x+56)>>4;cx++)for(int cz=(z-46)>>4;cz<=(z+46)>>4;cz++){
            var c=l.getChunkSource().getChunkNow(cx,cz);
            if(c==null)return;
            if(c.getBlockEntities().keySet().stream().anyMatch(b->(site.sky?b.getY()>205:b.getY()<0)||
                    Math.abs(b.getX()-x)<=6 && Math.abs(b.getZ()-z-34)<=6) || c.getInhabitedTime()>2400 ||
                c.getAllReferences().values().stream().anyMatch(set->!set.isEmpty()) ||
                Sol.protectedAt(l,new BlockPos(cx*16+8,64,cz*16+8))){
                status(l,site,3);return;
            }
        }
        int y=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z+34);
        if(y<24||y>198||!l.getFluidState(new BlockPos(x,y-1,z+34)).isEmpty()){status(l,site,3);return;}
        int key=i==7&&site.rank==6?9:i;
        String tag="field"+(site.sky?"sky":"deep")+key;
        String cmd="execute positioned "+x+" "+y+" "+z+" summon marker run function sol:conquest/start_"+tag;
        status(l,site,1);
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack().withLevel(l).withSuppressedOutput(),cmd);
    }

    static final String[] air={"blaze","vex","phantom","breeze","blaze","vex","vex","breeze"};
    static final String[] buried={"cataclysm:ignited_berserker","witch","cataclysm:koboleton","cataclysm:the_watcher","cataclysm:draugr","cataclysm:aptrgangr","cataclysm:deepling","cataclysm:draugr"};
    static final String[] ranged={"blaze","bogged","skeleton","breeze","pillager","stray","cataclysm:deepling_angler","skeleton"};
    static final String[] ground={"cataclysm:the_watcher","husk","cataclysm:koboleton","vindicator","cataclysm:draugr","stray","cataclysm:deepling_brute","vindicator"};
    static final String[] chiefs={"cataclysm:ignited_berserker","evoker","ravager","breeze","cataclysm:ignited_revenant","cataclysm:aptrgangr","cataclysm:deepling_priest","evoker"};
    static final String[] treasure={"iron_ingot","gold_ingot","amethyst_shard","copper_ingot","emerald","blue_ice","prismarine_crystals","golden_carrot"};
    static Mob summon(ServerLevel l,BlockPos b,String id,ServerPlayer target,int tier){
        var type=BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(EntityType.HUSK);
        if(!(type.create(l) instanceof Mob mob))return null;
        mob.moveTo(b.getX()+.5,b.getY(),b.getZ()+.5,0,0);
        mob.finalizeSpawn(l,l.getCurrentDifficultyAt(b),MobSpawnType.EVENT,null);
        if(id.equals("pillager"))mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.CROSSBOW));
        if(id.equals("skeleton")||id.equals("stray")||id.equals("bogged"))mob.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));
        mob.setPersistenceRequired();
        mob.addTag("sol_force");
        mob.setTarget(target);
        if(tier>0){
            if(WorldRules.mode==2 && Sites.enabled(l.getServer())){
                mob.addTag("sol_base_stats");
            }else{
                var hp=mob.getAttribute(Attributes.MAX_HEALTH);
                if(hp!=null){
                    hp.setBaseValue(Math.min(400,hp.getBaseValue()*(tier==1?1.6:2.4)+tier*8));
                    mob.setHealth(mob.getMaxHealth());
                }
                var attack=mob.getAttribute(Attributes.ATTACK_DAMAGE);
                if(attack!=null)attack.setBaseValue(attack.getBaseValue()+tier);
            }
            mob.setCustomName(Component.literal(tier==1?"§eTinh anh • ":"§6Thủ lĩnh • ").append(mob.getName()));
            mob.addTag(tier==1?"sol_elite":"sol_chief");
        }
        return l.addFreshEntity(mob)?mob:null;
    }

    static void tick(ServerTickEvent.Post e){
        var server=e.getServer();
        if(server.getTickCount()%10!=0)return;
        Set<UUID> seen=new HashSet<>();
        for(ServerPlayer p:server.getPlayerList().getPlayers()){
            if(p.isSpectator()||!p.isAlive())continue;
            var l=p.serverLevel();
            int i=realms.indexOf(l.dimension().location().toString());
            if(i<0)continue;
            if(server.getTickCount()%20==0 && Sites.enabled(server) && p.getTags().contains("sol_started"))scan(p,i);
            if(l.getDifficulty()==Difficulty.PEACEFUL)continue;
            for(var entity:l.getEntities(p,p.getBoundingBox().inflate(112),a->a.getTags().contains("sol_trial")||a.getTags().contains("sol_sealed")||a.getTags().contains("sol_keeper"))){
                if(!seen.add(entity.getUUID()))continue;
                if(entity instanceof Mob boss)keeper(l,boss);
                else if(entity instanceof Marker marker){
                    if(marker.getTags().contains("sol_trial")){Ritual.wave(marker,l);continue;}
                    var near=l.getNearestPlayer(marker,18);
                    if(near instanceof ServerPlayer visitor && !visitor.isSpectator())wave(l,marker,visitor,i);
                }
            }
        }
    }

    static net.minecraft.nbt.CompoundTag persistent(Entity entity){
        return ((net.neoforged.neoforge.common.extensions.IEntityExtension)entity).getPersistentData();
    }
    static void unlockGate(ServerLevel l,Site t,BlockPos core){
        // Surface ladder starts at ground level for sky sites and ends one below for deep sites.
        String name=t.label()+" • "+core.getX()+", "+core.getZ();
        int x=core.getX(),z=core.getZ()+60;
        for(int y=t.sky?24:198;y>=24&&y<=198;y+=t.sky?1:-1){
            var floor=new BlockPos(x,y,z);
            if(!l.getBlockState(t.sky?floor:floor.below()).is(Blocks.LADDER))continue;
            if(!Routes.pavilion(l,floor.east(7),name)&&!Routes.pavilion(l,floor.west(7),name))
                Routes.stone(l,floor.offset(2,0,2),name);
            return;
        }
        Routes.stone(l,core.offset(0,0,2),name);
    }
    static void wave(ServerLevel l,Marker m,ServerPlayer p,int i){
        var data=persistent(m);
        var b=m.blockPosition();
        boolean core=m.getTags().contains("sol_core");
        Site t=site(l.getSeed(),i,Math.floorDiv(b.getX(),GRID),Math.floorDiv(b.getZ(),GRID));
        int round=data.getInt("round"),rank=t.rank;
        int rounds=core?rank:rank-1;
        boolean waiting=false;
        for(int k=0;k<6;k++){
            String slot="unit"+k;
            if(!data.hasUUID(slot))continue;
            Entity unit=l.getEntity(data.getUUID(slot));
            if(unit instanceof Mob mob && mob.isAlive()){
                waiting=true;
                if(mob.distanceToSqr(m)>52*52)mob.teleportTo(m.getX(),m.getY(),m.getZ());
                if(mob.getTarget()==null)mob.setTarget(p);
                if(mob.getTags().contains("sol_chief") && mob.tickCount%60<10)
                    mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,30,0));
            }else if(data.getInt("lost"+k)<12){
                data.putInt("lost"+k,data.getInt("lost"+k)+1);waiting=true;
            }else{
                data.remove(slot);data.remove("lost"+k);
                data.putBoolean("retry",true);
            }
        }
        if(waiting)return;
        if(data.getBoolean("retry")){round=Math.max(0,round-1);data.remove("retry");}
        if(round>=rounds){
            String key=m.getTags().stream().filter(s->s.startsWith("vault_")).findFirst().orElseThrow().substring(6);
            String suffix=core?"_core":"";
            var src=l.getServer().createCommandSourceStack().withLevel(l).withPosition(m.position()).withSuppressedOutput();
            int chests=core?rank-2:Math.max(1,rank-4);
            for(int k=0;k<chests;k++){
                int x=k%2==0?1:-1,z=k<2?1:-1;
                String table=k==0?"wild/"+key+suffix:"conquest/"+(core?rank:rank-1);
                l.getServer().getCommands().performPrefixedCommand(src,"execute if block ~"+x+" ~ ~"+z+" air run setblock ~"+x+" ~ ~"+z+" chest{LootTable:\"sol:"+table+"\"}");
            }
            if(core){
                status(l,t,2);
                hint(p,Math.min(6,rank+1),true);
                unlockGate(l,t,b);
            }
            p.sendSystemMessage(Component.literal("§6Đã dọn sạch khu vực. Chạm lại bệ để nhận tiến trình."));
            m.discard();return;
        }
        int count=rank;
        boolean last=round==rounds-1;
        int spawned=0;
        for(int k=0;k<count;k++){
            int tier=k==0&&last?(core?2:1):(k==1||k==3&&core)?1:0;
            String id=tier==2?chiefs[i]:k%3==1?ranged[i]:ground[i];
            if(k==2&&t.sky)id=air[i];
            if(k==2&&!t.sky)id=buried[i];

            BlockPos spawn=b.offset(k%3-1,0,k<3?-1:1);
            if(!l.getBlockState(spawn).getCollisionShape(l,spawn).isEmpty())spawn=b;
            Mob mob=summon(l,spawn,id,p,tier);
            if(mob==null)continue;
            data.putUUID("unit"+k,mob.getUUID());
            persistent(mob).putUUID("sol_home",m.getUUID());
            persistent(mob).putInt("sol_index",k);
            spawned++;
        }
        if(spawned>0){
            data.putInt("round",round+1);
            p.displayClientMessage(Component.literal("§6"+t.label()+" • Đợt "+(round+1)+"/"+rounds),true);
        }
    }
    static void death(LivingDeathEvent e){
        var unit=e.getEntity();
        if(!(unit.level() instanceof ServerLevel l))return;
        ShrineTrials.fallen(unit,l);
        var d=persistent(unit);
        if(d.hasUUID("sol_home") && l.getEntity(d.getUUID("sol_home")) instanceof Marker m){
            String key="unit"+d.getInt("sol_index");
            var data=persistent(m);
            if(data.hasUUID(key)&&data.getUUID(key).equals(unit.getUUID()))data.remove(key);
        }
    }

    static final int[] health={120,160,200,250,300,350,400,450};
    static final String[] titles={"Người Đóng Cửa","Kẻ Đếm Hơi Thở","Chiến Thú Cờ Rách","Kẻ Cuồng Hỏa",
        "Vệ Binh Lửa Tàn","Kẻ Quên Bình Minh","Kẻ Gác Triều Đen","Cổ Tượng Giữ Rễ"};
    static final String[] tells={"Nhảy qua sóng chuông","Tới đèn ở hai van","Tránh đường húc","Rời vệt tro",
        "Vào cung trống sáng màu","Tới gần đèn ấm","Tránh tâm xoáy","Đứng trên lõi rễ sáng"};
    static final ParticleOptions[] particles={ParticleTypes.CRIT,ParticleTypes.WITCH,ParticleTypes.CLOUD,ParticleTypes.FLAME,
        ParticleTypes.WAX_ON,ParticleTypes.SNOWFLAKE,ParticleTypes.SPLASH,ParticleTypes.HAPPY_VILLAGER};
    static int index(Entity mob){
        for(int i=0;i<8;i++)if(mob.getTags().contains("warden"+i))return i;
        return -1;
    }
    static void damage(LivingDamageEvent.Pre e){
        if(!e.getEntity().getTags().contains("sol_keeper"))return;
        var d=persistent(e.getEntity());
        if(d.getInt("stun")>0)e.setNewDamage(e.getNewDamage()*1.4f);
        else if(index(e.getEntity())==4 && d.getInt("clock")<4 && e.getSource().getEntity() instanceof Player p){
            int gap=d.getInt("gap");
            if(!inGap(p.getX()-d.getDouble("cx"),p.getZ()-d.getDouble("cz"),gap))e.setNewDamage(e.getNewDamage()*.5f);
        }
    }
    static boolean inGap(double x,double z,int gap){
        return x*Math.cos(gap*Math.PI/2)+z*Math.sin(gap*Math.PI/2)>.6*Math.hypot(x,z);
    }
    static void keeper(ServerLevel l,Mob m){
        int i=index(m);
        if(i<0||!m.isAlive())return;
        var d=persistent(m);
        if(!d.contains("cx")){
            d.putDouble("cx",m.getX()-4);d.putDouble("cz",m.getZ());d.putDouble("cy",m.getY()-1);
            m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health[i]);
            m.setHealth(m.getMaxHealth());m.setCustomName(Component.literal(titles[i]));
        }
        Vec3 center=new Vec3(d.getDouble("cx"),d.getDouble("cy"),d.getDouble("cz"));
        var players=l.players().stream().filter(p->!p.isSpectator()&&p.isAlive()&&Courts.inside(m,p.position())).toList();
        if(players.isEmpty())return;
        float ratio=m.getHealth()/m.getMaxHealth();
        int phase=i<4?(ratio>.5?1:2):ratio>.66?1:ratio>.33?2:3;
        if(phase!=d.getInt("phase")){
            d.putInt("phase",phase);
            l.sendParticles(particles[i],m.getX(),m.getY()+1,m.getZ(),35,1,.6,1,.12);
            if(phase>1 && (i==1||i==7)){
                var add=summon(l,BlockPos.containing(center).offset(-4,0,0),ground[i],players.getFirst(),1);
                if(add!=null){
                    add.addTag("sol_guard_add");
                    add.addTag("sol_wave_"+i);
                }
            }
        }
        if(d.getInt("stun")>0){d.putInt("stun",d.getInt("stun")-1);return;}
        int clock=d.getInt("clock")+1;
        int period=12-phase*2;
        if(clock==period-3){
            d.putInt("gap",(d.getInt("gap")+1)%4);
            var target=players.getFirst();
            d.putDouble("tx",target.getX());d.putDouble("tz",target.getZ());
            d.putDouble("sx",m.getX());d.putDouble("sz",m.getZ());
            for(var p:players)p.displayClientMessage(Component.literal("§6"+tells[i]),true);
        }
        d.putInt("clock",clock>=period?0:clock);
        if(clock<period-3)return;
        int gap=d.getInt("gap");
        Vec3 from=new Vec3(d.getDouble("sx"),center.y,d.getDouble("sz"));
        Vec3 dir=new Vec3(d.getDouble("tx")-from.x,0,d.getDouble("tz")-from.z).normalize();
        for(int j=0;j<24;j++){
            double a=j*Math.PI/12;
            Vec3 v=i==2||i==3?from.add(dir.scale(j*.65)):i==1||i==5||i==7?center.add(j%2==0?6:-6,.3,0):
                center.add(6*Math.cos(a),.3,6*Math.sin(a));
            boolean safe=i==4&&inGap(v.x-center.x,v.z-center.z,gap);
            l.sendParticles(safe?ParticleTypes.END_ROD:particles[i],v.x,v.y,v.z,1,.12,.2,.12,.01);
        }
        if(clock<period)return;
        if(i==2){
            m.setDeltaMovement(dir.scale(1.4));m.hurtMarked=true;
            for(int step=1;step<=12;step++){
                if(!l.getBlockState(BlockPos.containing(from.add(dir.scale(step)).add(0,1,0))).isAir()){
                    d.putInt("stun",5);m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,50,6));break;
                }
            }
        }
        boolean rooted=false;
        for(var p:players){
            Vec3 v=p.position().subtract(center);
            if(v.horizontalDistance()>15 || Math.abs(v.y)>4 || p.isCreative())continue;
            boolean lamp=Math.hypot(Math.abs(v.x)-6,v.z)<3;
            Vec3 line=p.position().subtract(from);
            boolean path=line.dot(dir)>=0 && Math.abs(line.x*dir.z-line.z*dir.x)<1.7;
            var slow=net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;
            switch(i){
                case 0->{if(!p.onGround()||v.horizontalDistance()>9)continue;}
                case 1->{if(lamp)continue;p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,55,0));}
                case 2,3->{if(!path)continue;if(i==3)p.igniteForSeconds(2);}
                case 4->{if(inGap(v.x,v.z,gap))continue;}
                case 5->{if(lamp)continue;p.addEffect(new net.minecraft.world.effect.MobEffectInstance(slow,60,1));}
                case 6->{if(v.horizontalDistance()>8)continue;p.push(-v.x*.12,.2,-v.z*.12);p.hurtMarked=true;}
                case 7->{if(lamp){rooted=true;continue;}p.addEffect(new net.minecraft.world.effect.MobEffectInstance(slow,30,4));}
            }
            p.hurt(m.damageSources().mobAttack(m),2+phase);
        }
        if(i==7&&!rooted)m.heal(4);
    }
}
