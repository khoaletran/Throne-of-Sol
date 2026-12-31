package sol;

import java.util.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.BossEvent;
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
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.phys.*;
import net.minecraft.world.scores.ScoreHolder;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class Conquest {
    // Effective vanilla spacing in chunks, followed by the target in blocks.
    static final Map<String,int[]> density=new HashMap<>();
    static void group(int target,String entries){
        for(String entry:entries.split(" ")){
            String[] parts=entry.split("=");
            density.put(parts[0],new int[]{Integer.parseInt(parts[1]),target});
        }
    }
    static {
        group(300,"iceandfire:pixie_village=8 terralith:underground=11");
        group(440,"iceandfire:graveyard=28 iceandfire:siren_island=30 terralith:mage=28 terralith:regular=27 terralith:rubble=26");
        group(540,"betterdungeons:small_dungeons=10 terralith:underground_dungeon=9");
        group(575,"iceandfire:cyclops_cave=16 iceandfire:hydra_cave=16 iceandfire:dragon_roost=15 mowziesmobs:wrought_chambers=15 mowziesmobs:umvuthana_groves=25");
        group(700,"iceandfire:gorgon_temple=32 betterdungeons:spider_dungeons=44 betterdungeons:zombie_dungeons=48 betterdungeons:skeleton_dungeons=46 bettermineshafts:mineshafts=18 repurposed_structures:mineshafts_overworld=29");
        group(820,"terralith:rare_dungeon=36 iceandfire:dragon_cave=18 iceandfire:mausoleum=32 repurposed_structures:fortresses_overworld=50 mowziesmobs:monasteries=25 cataclysm:abandoned_structures=30 cataclysm:desert_structures=30");
        group(1320,"cataclysm:acropolis=80 cataclysm:cursed_pyramid=80 cataclysm:frosted_prison=80 cataclysm:ancient_factory=112 bosses_of_mass_destruction:lich_tower=100");
        group(1760,"cataclysm:sunken_city=100 repurposed_structures:ancient_cities_overworld=170");
    }
    public static boolean keep(String key,long seed,int x,int z){
        if(key.startsWith("sol:expedition/")||key.startsWith("nova_structures:")||key.startsWith("mss:")||key.startsWith("dungeons_arise:"))
            return Campaign116.allowed(x*16+8,z*16+8);
        int[] spec=density.get(key);
        if(spec==null)return true;
        double rate=spec[0]*16.0/spec[1];
        return new Random(seed^((long)x*341873128712L+(long)z*132897987541L)^key.hashCode()).nextDouble()<rate*rate;
    }

    // Reserve a horizontal safety margin between native candidates without requesting chunks.
    // Rare/large sites win over small ones; ties use a stable seed + key + chunk order.
    static String reservationKey(String key){
        // D&T intentionally starts a mineshaft under the badlands outpost with the same placement.
        return key.equals("nova_structures:badlands_miner_outpost_mineshafts")
            ?"nova_structures:badlands_miner_outpost":key;
    }
    // Do not reserve hypothetical vanilla village/monument locations; impossible
    // biome candidates can otherwise erase rare boss generation worldwide.
    // These progression structures retain their original placements and exclusions.
    static boolean protectedSet(String key){
        return key.equals("minecraft:villages")||key.equals("minecraft:strongholds")
            ||key.equals("minecraft:woodland_mansions")||key.equals("minecraft:monuments")||key.equals("minecraft:ocean_monuments")
            ||key.equals("minecraft:ancient_cities")||key.startsWith("nova_structures:villages_");
    }
    enum Layer { SURFACE, UNDERGROUND, SKY }
    record Profile(int tier, int radius, Layer layer) {}

    static String expeditionPlanet(String key){
        if(!key.startsWith("sol:expedition/"))return null;
        String rest=key.substring("sol:expedition/".length());
        int slash=rest.indexOf('/');
        return slash>0?rest.substring(0,slash):null;
    }

    static Profile expeditionProfile(String key){
        String name=key.substring(key.lastIndexOf('/')+1);
        return switch(name){
            // Group 1 — 300b small structures, r=22
            case "small_deepslate_house","jungle_ruins","illager_camp","red_sand",
                 "frozen_pond","palm_island","conduit_ruin" -> new Profile(300,22,Layer.SURFACE);
            // Group 2 — 500b towers & outposts, r=36
            case "badlands_miner_outpost","shrine_tower","shrine_combat_tier_5" -> new Profile(500,36,Layer.SURFACE);
            // Group 3 — 700b temples & medium dungeons
            case "abandoned_temple","illager_fort","large_tower","stray_fort",
                 "undead_pirate_ship" -> new Profile(700,52,Layer.SURFACE);
            case "foundry","creeping_crypt" -> new Profile(700,56,Layer.UNDERGROUND);
            // Group 4 — 1000b fortresses & sky citadels
            case "jungle","castle_ruin","keep_kayra","monastery","volcano" -> new Profile(1000,84,Layer.SURFACE);
            case "heavenly_challenger" -> new Profile(1000,88,Layer.SKY);
            // Group 5 — 1500b major dungeon/palace
            case "shiraz_palace" -> new Profile(1500,132,Layer.SURFACE);
            default -> new Profile(700,52,Layer.SURFACE);
        };
    }

    static Profile profile(String key,StructurePlacement placement){
        if(protectedSet(key))return new Profile(0,0,Layer.SURFACE);
        if(key.startsWith("sol:expedition/"))return expeditionProfile(key);
        int[] spec=density.get(key);
        int tier;
        if(spec!=null){
            tier=spec[1];
        }else if(key.startsWith("nova_structures:")||key.startsWith("mss:")||key.startsWith("dungeons_arise:")){
            if(key.startsWith("mss:")&&!key.contains("castle")&&!key.contains("tower")&&!key.contains("arena"))
                tier=300;
            else if(placement instanceof RandomSpreadStructurePlacement random){
                int blocks=random.spacing()*16;
                tier=blocks<=300?300:blocks<=500?500:blocks<=700?700:blocks<=1000?1000:blocks<=1500?1500:2000;
            }else tier=2000;
        }else{
            return new Profile(0,0,Layer.SURFACE);
        }

        Layer layer=Layer.SURFACE;
        if(key.startsWith("mss:")||key.contains("sky")||key.equals("sol:expedition/moc/heavenly_challenger"))
            layer=Layer.SKY;
        else if(key.contains("mineshaft")||key.contains("underground")||key.startsWith("betterdungeons:")
            ||key.equals("mowziesmobs:wrought_chambers")||key.equals("iceandfire:dragon_cave")
            ||key.equals("nova_structures:bunker")||key.contains("crypt")
            ||key.equals("cataclysm:ancient_factory")||key.equals("awakened:sunken_vault")
            ||key.contains("ancient_cit"))
            layer=Layer.UNDERGROUND;

        int radius;
        if(key.equals("cataclysm:acropolis"))radius=190;
        else if(key.equals("cataclysm:sunken_city")||key.equals("cataclysm:ancient_factory")||key.contains("ancient_cit"))radius=160;
        else if(tier<=300)radius=22;
        else if(tier<=500)radius=36;
        else if(tier<=700)radius=layer==Layer.UNDERGROUND?56:52;
        else if(tier<=1000)radius=84;
        else if(tier<=1500)radius=132;
        else radius=160;
        return new Profile(tier,radius,layer);
    }

    static int managedSpacing(String key,StructurePlacement placement){
        return profile(key,placement).tier();
    }
    static int footprintRadius(String key){
        return profile(key,null).radius();
    }
    static int separationBlocks(String key,Profile pa,String other,Profile pb){
        if(pa.tier()==0||pb.tier()==0)return 0;
        String kp=expeditionPlanet(key),op=expeditionPlanet(other);
        if(kp!=null&&op!=null&&!kp.equals(op))return 0;
        if(pa.layer()==Layer.SKY||pb.layer()==Layer.SKY){
            if(pa.layer()!=pb.layer())return 0;
            return pa.radius()+pb.radius()+32;
        }
        if(pa.layer()!=pb.layer())return 24;
        int pad=(pa.tier()>=1000||pb.tier()>=1000)?32:20;
        int dist=pa.radius()+pb.radius()+pad;
        if(pa.tier()>=1000&&pb.tier()>=1000)return Math.max(300,dist);
        return dist;
    }
    static int separationBlocks(String key,String other,int a,int b){
        return separationBlocks(key,new Profile(a,footprintRadius(key),profile(key,null).layer()),
            other,new Profile(b,footprintRadius(other),profile(other,null).layer()));
    }
    static boolean near(int x,int z,int a,int b,int gap){
        long dx=(long)(x-a)*16,dz=(long)(z-b)*16;
        return dx*dx+dz*dz<(long)gap*gap;
    }
    static long order(long seed,String key,int x,int z){
        long h=seed^(341873128712L*x)^(132897987541L*z)^((long)key.hashCode()*0x9e3779b97f4a7c15L);
        h=(h^(h>>>30))*0xbf58476d1ce4e5b9L;
        h=(h^(h>>>27))*0x94d049bb133111ebL;
        return h^(h>>>31);
    }
    static boolean outranks(long seed,String key,int x,int z,int tier,String other,int a,int b,int otherTier){
        if(tier!=otherTier)return otherTier>tier;
        int order=Long.compareUnsigned(order(seed,other,a,b),order(seed,key,x,z));
        if(order!=0)return order>0;
        int name=other.compareTo(key);
        if(name!=0)return name>0;
        return a!=x?a>x:b>z;
    }
    public static boolean separated(ChunkGeneratorStructureState state,StructurePlacement self,String key,int x,int z){
        Profile myProfile=profile(key,self);
        int tier=myProfile.tier();
        if(tier==0)return true;
        long seed=state.getLevelSeed();
        for(var holder:state.possibleStructureSets()){
            var id=holder.unwrapKey();
            if(id.isEmpty())continue;
            String other=id.get().location().toString();
            var placement=holder.value().placement();
            Profile otherProfile=profile(other,placement);
            int otherTier=otherProfile.tier();
            if(otherTier<tier)continue;
            int gap=separationBlocks(key,myProfile,other,otherProfile);
            if(gap<=0)continue;
            String canonical=reservationKey(key),competitor=reservationKey(other);
            if(placement instanceof RandomSpreadStructurePlacement random){
                int size=random.spacing(),radius=(gap+15)/16;
                // One raw candidate in each placement cell. Do not call isStructureChunk
                // recursively: it contains this very filter and inter-structure exclusions.
                for(int i=Math.floorDiv(x-radius,size);i<=Math.floorDiv(x+radius,size);i++)
                    for(int j=Math.floorDiv(z-radius,size);j<=Math.floorDiv(z+radius,size);j++){
                        // A one-chunk cell has zero displacement; avoid allocating its placement RNG.
                        var candidate=size==1?null:random.getPotentialStructureChunk(seed,i*size,j*size);
                        int a=candidate==null?i:candidate.x,b=candidate==null?j:candidate.z;
                        if(!near(x,z,a,b,gap)||!outranks(seed,canonical,x,z,tier,competitor,a,b,otherTier))continue;
                        if(random.applyAdditionalChunkRestrictions(a,b,seed)&&keep(other,seed,a,b))return false;
                    }
            }else if(placement instanceof net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement ring){
                var positions=state.getRingPositionsFor(ring);
                if(positions!=null)for(var candidate:positions)
                    if(near(x,z,candidate.x,candidate.z,gap)
                        &&outranks(seed,canonical,x,z,tier,competitor,candidate.x,candidate.z,otherTier)
                        &&placement.applyAdditionalChunkRestrictions(candidate.x,candidate.z,seed)&&keep(other,seed,candidate.x,candidate.z))
                        return false;
            }
        }
        return true;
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
        // One legendary site per nine cells. Remaining sites alternate between two tiers.
        int rank=Math.floorMod(a,3)==0&&Math.floorMod(b,3)==0?6:Math.floorMod(a+b,3)==1?5:4;
        return new Site(x,z,rank,random.nextBoolean());
    }
    static int siteInt(ServerLevel level,Site site,String prefix,int value,boolean write,int fallback){
        var board=level.getScoreboard();
        var objective=board.getObjective("district");
        if(objective==null)return fallback;
        var who=ScoreHolder.forNameOnly("#"+prefix+level.dimension().location().getPath()+"_"+site.x+"_"+site.z);
        if(write)board.getOrCreatePlayerScore(who,objective).set(value);
        var entry=board.getPlayerScoreInfo(who,objective);
        return entry==null?fallback:entry.value();
    }
    static int retries(ServerLevel level,Site site,int inc){
        int cur=siteInt(level,site,"cr",0,false,0);
        if(inc>0){cur+=inc;siteInt(level,site,"cr",cur,true,0);}
        return cur;
    }
    static void setBuiltPos(ServerLevel level,Site site,int x,int z){
        siteInt(level,site,"cx",x,true,site.x);
        siteInt(level,site,"cz",z,true,site.z);
    }
    static int[] builtPos(ServerLevel level,Site site){
        return new int[]{siteInt(level,site,"cx",0,false,site.x),siteInt(level,site,"cz",0,false,site.z)};
    }
    static int status(ServerLevel level,Site site,int value){
        return siteInt(level,site,"c",value,value>=0,level.getScoreboard().getObjective("district")==null?-1:0);
    }
    private static boolean installed;
    static void install(){
        if(installed)return;
        installed=true;
        Ritual.install();
        ShrineTrials.install();
        var bus=NeoForge.EVENT_BUS;
        bus.addListener(Conquest::tick);
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->{bars.clear();pendingBuilds.clear();});
        bus.addListener(Conquest::death);
        bus.addListener(Conquest::damage);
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
            int[] pos=builtPos(l,t);
            int st=status(l,t,-1);
            double d=Math.hypot(pos[0]-p.getX(),pos[1]+34-p.getZ());
            if(t.rank>=rank && d>120 && d<best && l.getWorldBorder().isWithinBounds(new BlockPos(pos[0],64,pos[1])) && st!=2 && st!=3){
                goal=t;best=d;
            }
        }
        if(goal==null)return;
        int[] gpos=builtPos(l,goal);
        var name=Component.literal(goal.label()+" • Tìm tháp đèn gần X "+gpos[0]+" Z "+(gpos[1]+34));
        p.sendSystemMessage(name);
        if(gift){
            var map=new ItemStack(Items.COMPASS);
            map.set(DataComponents.CUSTOM_NAME,name);
            map.set(DataComponents.LODESTONE_TRACKER,new LodestoneTracker(Optional.of(GlobalPos.of(l.dimension(),new BlockPos(gpos[0],64,gpos[1]+34))),false));
            if(!p.addItem(map))p.drop(map,false);
        }
    }
    static final int[][] FALLBACK_OFFSETS={{0,0},{96,0},{-96,0},{0,96},{0,-96},{128,128},{-128,128},{128,-128},{-128,-128}};
    record PendingBuild(ResourceLocation dim,Site site,int cx,int cz,int y,long startedAt){}
    static final List<PendingBuild> pendingBuilds=new ArrayList<>();

    static void scan(ServerPlayer p,int i){
        ServerLevel l=p.serverLevel();
        Site site=site(l.getSeed(),i,Math.floorDiv(p.getBlockX(),GRID),Math.floorDiv(p.getBlockZ(),GRID));
        int baseX=site.x,baseZ=site.z;
        int curStatus=status(l,site,-1);
        boolean isRetry=(curStatus==4&&retries(l,site,0)<2);
        if(Math.abs(p.getX()-baseX)>180||Math.abs(p.getZ()-baseZ)>180)return;
        if(curStatus==1){
            boolean tracked=pendingBuilds.stream().anyMatch(pb->pb.dim.equals(l.dimension().location())&&pb.site.x==site.x&&pb.site.z==site.z);
            if(!tracked){
                int[] bp=builtPos(l,site);
                int by=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,bp[0],bp[1]+34);
                pendingBuilds.add(new PendingBuild(l.dimension().location(),site,bp[0],bp[1],by,l.getGameTime()-80));
            }
            return;
        }
        if(curStatus!=0&&!isRetry)return;
        boolean sawUnloaded=false;
        for(int[] off:FALLBACK_OFFSETS){
            int x=baseX+off[0],z=baseZ+off[1];
            // Protect main boss courts, villages and spawn areas.
            if(Math.abs(x)<=128&&z>=-200&&z<=150)continue;
            boolean loaded=true,blocked=false;
            for(int cx=(x-72)>>4;cx<=(x+72)>>4&&!blocked;cx++)for(int cz=(z-62)>>4;cz<=(z+62)>>4;cz++){
                var c=l.getChunkSource().getChunkNow(cx,cz);
                if(c==null){loaded=false;break;}
                if(Sol.protectedAt(l,new BlockPos(cx*16+8,64,cz*16+8))||c.getInhabitedTime()>2400){
                    blocked=true;break;
                }
                if(c.getBlockEntities().keySet().stream().anyMatch(b->
                    (site.sky?b.getY()>180:b.getY()<16)
                    ||(Math.abs(b.getX()-x)<=10&&Math.abs(b.getZ()-z-34)<=10))){
                    blocked=true;break;
                }
                if(!site.sky&&c.getAllReferences().values().stream().anyMatch(set->!set.isEmpty())
                    &&Math.abs(cx*16+8-x)<=28&&Math.abs(cz*16+8-(z+34))<=28){
                    blocked=true;break;
                }
            }
            if(!loaded){sawUnloaded=true;continue;}
            if(blocked)continue;
            int y=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z+34);
            if(y<24||y>198||!l.getFluidState(new BlockPos(x,y-1,z+34)).isEmpty())continue;
            // Check local slope across 4 corners around the entrance.
            int minH=y,maxH=y;
            for(int sx:new int[]{-6,6})for(int sz:new int[]{-6,6}){
                int ch=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x+sx,z+34+sz);
                minH=Math.min(minH,ch);maxH=Math.max(maxH,ch);
            }
            if(maxH-minH>5)continue;
            int key=i==7&&site.rank==6?9:i;
            String tag="field"+(site.sky?"sky":"deep")+key;
            String cmd="execute positioned "+x+" "+y+" "+z+" summon marker run function sol:conquest/start_"+tag;
            if(isRetry)retries(l,site,1);
            setBuiltPos(l,site,x,z);
            status(l,site,1);
            pendingBuilds.add(new PendingBuild(l.dimension().location(),site,x,z,y,l.getGameTime()));
            l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack().withLevel(l).withSuppressedOutput(),cmd);
            return;
        }
        // Only permanently skip this cell if all 9 candidate positions were loaded and invalid.
        if(!sawUnloaded)status(l,site,3);
    }

    static void verifyBuilds(net.minecraft.server.MinecraftServer server){
        if(pendingBuilds.isEmpty())return;
        var it=pendingBuilds.iterator();
        while(it.hasNext()){
            PendingBuild pb=it.next();
            ServerLevel l=server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,pb.dim));
            if(l==null){it.remove();continue;}
            if(!l.isLoaded(new BlockPos(pb.cx,pb.y,pb.cz))||!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(pb.cx>>4,pb.cz>>4)))continue;
            long age=l.getGameTime()-pb.startedAt;
            if(age<80)continue;
            boolean hasMarker=!l.getEntitiesOfClass(Marker.class,new AABB(pb.cx-64,pb.y-96,pb.cz-64,pb.cx+64,pb.y+128,pb.cz+64),
                m->m.getTags().contains("sol_sealed")||m.getTags().contains("sol_core")).isEmpty();
            if(hasMarker){
                // Ensure entrance has 3 blocks of vertical air clearance.
                for(int dy=0;dy<3;dy++){
                    BlockPos bp=new BlockPos(pb.cx,pb.y+dy,pb.cz+34);
                    var st=l.getBlockState(bp);
                    if(!st.isAir()&&st.getDestroySpeed(l,bp)>=0&&st.getFluidState().isEmpty()&&l.getBlockEntity(bp)==null)
                        l.setBlock(bp,Blocks.AIR.defaultBlockState(),18);
                }
                Routes.clearNaturalDrops(l,new AABB(pb.cx,pb.y,pb.cz+34,pb.cx+1,pb.y+3,pb.cz+35).inflate(6,4,6));
                status(l,pb.site,2);
                it.remove();
            }else if(age>=200){
                System.out.println("[Conquest] Build verification FAILED at "+pb.dim+" ("+pb.cx+","+pb.y+","+pb.cz+") — marked status=4 for retry.");
                status(l,pb.site,4);
                it.remove();
            }
        }
    }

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
        mob.setTarget(target);
        if(tier>0){
            var hp=mob.getAttribute(Attributes.MAX_HEALTH);
            if(hp!=null){
                hp.setBaseValue(Math.min(400,hp.getBaseValue()*(tier==1?1.6:2.4)+tier*8));
                mob.setHealth(mob.getMaxHealth());
            }
            var attack=mob.getAttribute(Attributes.ATTACK_DAMAGE);
            if(attack!=null)attack.setBaseValue(attack.getBaseValue()+tier);
            mob.setCustomName(Component.literal(tier==1?"§eTinh anh • ":"§6Thủ lĩnh • ").append(mob.getName()));
            mob.addTag(tier==1?"sol_elite":"sol_chief");
        }
        return l.addFreshEntity(mob)?mob:null;
    }

    static void tick(ServerTickEvent.Post e){
        var server=e.getServer();
        if(server.getTickCount()%10!=0)return;
        verifyBuilds(server);
        bars.entrySet().removeIf(entry->{
            var be=entry.getValue();
            var lvl=server.getLevel(be.dim());
            var mob=lvl==null?null:lvl.getEntity(entry.getKey());
            var bar=be.bar();
            for(var p:List.copyOf(bar.getPlayers()))if(mob==null||!mob.isAlive()||p.level()!=mob.level()||p.distanceToSqr(mob)>40*40)bar.removePlayer(p);
            return bar.getPlayers().isEmpty();
        });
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
                if(entity instanceof Mob boss&&!BossCombat.custom(boss))keeper(l,boss);
                else if(entity instanceof Marker marker){
                    if(marker.getTags().contains("sol_trial")){Ritual.wave(marker,l);continue;}
                    var near=l.getNearestPlayer(marker,18);
                    if(near instanceof ServerPlayer visitor && !visitor.isSpectator())wave(l,marker,visitor,i);
                }
            }
        }
    }

    public static net.minecraft.nbt.CompoundTag persistent(Entity entity){
        return ((net.neoforged.neoforge.common.extensions.IEntityExtension)entity).getPersistentData();
    }
    static void wave(ServerLevel l,Marker m,ServerPlayer p,int i){
        var data=persistent(m);
        var b=m.blockPosition();
        boolean core=m.getTags().contains("sol_core");
        Site t=site(l.getSeed(),i,Math.floorDiv(b.getX(),GRID),Math.floorDiv(b.getZ(),GRID));
        int round=data.getInt("round"),rank=t.rank;
        int rounds=core?rank-1:rank-2;
        boolean waiting=false;
        for(int k=0;k<6;k++){
            String slot="unit"+k;
            if(!data.hasUUID(slot))continue;
            Entity unit=l.getEntity(data.getUUID(slot));
            if(unit instanceof Mob mob && mob.isAlive()){
                waiting=true;
                if(mob.distanceToSqr(m)>225)mob.teleportTo(m.getX(),m.getY(),m.getZ());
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
            int chests=core?rank-2:rank-3;
            for(int k=0;k<chests;k++){
                int x=k%2==0?1:-1,z=k<2?1:-1;
                String table=k==0?"wild/"+key+suffix:"conquest/"+(core?rank:rank-1);
                l.getServer().getCommands().performPrefixedCommand(src,"execute if block ~"+x+" ~ ~"+z+" air run setblock ~"+x+" ~ ~"+z+" chest{LootTable:\"sol:"+table+"\"}");
            }
            if(core){
                status(l,t,2);
                double xp=(rank==6?300:rank==5?180:100)*(i==7?1+.08*Campaign116.data(l).stage():1);
                String rid="vault_"+i+"_"+t.x+"_"+t.z;
                for(ServerPlayer member:l.players()){
                    if(member.isCreative()||member.isSpectator()||!member.blockPosition().closerThan(b,32))continue;
                    Sol.reward(member,rid,xp);
                    if(i==7&&Campaign116.data(l).stage()>=2)
                        member.addItem(new ItemStack(Campaign116.data(l).stage()>=6?Items.DIAMOND:Items.EMERALD,1+Campaign116.data(l).stage()/3));
                    hint(member,Math.min(6,rank+1),true);
                }
                if(WaystonesCompat.loaded())Routes.stone(l,b.offset(0,0,2),t.label()+" • "+b.getX()+", "+b.getZ());
            }
            p.displayClientMessage(Component.translatable("solrpg.chat.area_cleared"), true);
            m.discard();return;
        }
        int count=rank-1;
        boolean last=round==rounds-1;
        int spawned=0;
        for(int k=0;k<count;k++){
            int tier=k==0&&last?(core?2:1):k==1&&core?1:0;
            String id=tier==2?chiefs[i]:k%3==1?ranged[i]:ground[i];
            if(i==7&&k==2)id=b.getY()>100?"spider":"cave_spider";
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
            p.displayClientMessage(Component.translatable("solrpg.chat.wave", t.label(), (round+1), rounds),true);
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
    static ParticleOptions particle(int i){
        return switch(i){
            case 0 -> ParticleTypes.CRIT;
            case 1 -> ParticleTypes.WITCH;
            case 2 -> ParticleTypes.CLOUD;
            case 3 -> ParticleTypes.FLAME;
            case 4 -> ParticleTypes.WAX_ON;
            case 5 -> ParticleTypes.SNOWFLAKE;
            case 6 -> ParticleTypes.SPLASH;
            default -> ParticleTypes.HAPPY_VILLAGER;
        };
    }
    record BarEntry(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim,ServerBossEvent bar){}
    static final Map<UUID,BarEntry> bars=new HashMap<>();
    static int index(Entity mob){
        for(int i=0;i<8;i++)if(mob.getTags().contains("warden"+i))return i;
        return -1;
    }
    static void damage(LivingDamageEvent.Pre e){
        if(!e.getEntity().getTags().contains("sol_keeper")||BossCombat.custom(e.getEntity()))return;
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
        var players=l.players().stream().filter(p->!BossRevive.busy(p)&&!p.isSpectator()&&p.isAlive()&&Courts.inside(m,p.position())).toList();
        if(players.isEmpty())return;
        var bar=bars.computeIfAbsent(m.getUUID(),id->new BarEntry(l.dimension(),new ServerBossEvent(m.getName(),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.PROGRESS))).bar();
        players.forEach(bar::addPlayer);
        float ratio=m.getHealth()/m.getMaxHealth();
        bar.setProgress(Math.clamp(ratio,0,1));
        int phase=i<4?(ratio>.5?1:2):ratio>.66?1:ratio>.33?2:3;
        if(phase!=d.getInt("phase")){
            bar.setName(Component.literal(titles[i]+" • "+phase));
            d.putInt("phase",phase);
            l.sendParticles(particle(i),m.getX(),m.getY()+1,m.getZ(),35,1,.6,1,.12);
            if(phase>1 && (i==1||i==7))summon(l,BlockPos.containing(center).offset(-4,0,0),ground[i],players.getFirst(),1);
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
            l.sendParticles(safe?ParticleTypes.END_ROD:particle(i),v.x,v.y,v.z,1,.12,.2,.12,.01);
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
