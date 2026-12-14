package sol;

import java.nio.file.*;
import java.io.IOException;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.scores.ScoreHolder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid="solrpg")
public final class Sites {
    private static final TicketType<ChunkPos> SEARCH=TicketType.create("sol_landscape",java.util.Comparator.comparingLong(ChunkPos::toLong));
    private static final int[][] old=Sol.RUINS.clone();
    private static volatile MinecraftServer owner;
    private static boolean loaded;
    private static int index,attempt;
    private static int[] pending;
    private static BlockPos village;
    private static final ChunkPos[] area=new ChunkPos[4];

    public static boolean enabled(MinecraftServer server){return owner==server;}

    @SubscribeEvent
    public static void start(ServerAboutToStartEvent e) throws IOException {
        var s=e.getServer();
        Path flag=s.getWorldPath(LevelResource.ROOT).resolve("sol-landscape-v1");
        if(!Files.exists(flag) && s.getWorldData().overworldData().getGameTime()==0
                && !Files.exists(flag.resolveSibling("data/scoreboard.dat")))
            Files.writeString(flag,"1",StandardOpenOption.CREATE_NEW);
        if(Files.isRegularFile(flag)) owner=s;
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent e){
        owner=null;
        System.arraycopy(old,0,Sol.RUINS,0,8);
        loaded=false; index=attempt=0; pending=null;village=null;
        Arrays.fill(area,null);
    }

    private static int score(MinecraftServer s,String name,Integer value){
        var board=s.getScoreboard();
        var slot=board.getOrCreatePlayerScore(ScoreHolder.forNameOnly("#"+name),board.getObjective("td"));
        if(value!=null)slot.set(value);
        return slot.get();
    }

    private static void run(MinecraftServer s,String command){
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),command);
    }

    private static boolean dryPlateau(ServerLevel l,int x,int z){
        var cache=l.getChunkSource();
        var gen=cache.getGenerator();
        int lo=320,hi=-64;
        for(int i=0;i<5;i++){
            int h=gen.getBaseHeight(x+(i==0?0:i<3?-11:11),z+(i==0?0:i%2==1?-11:11),
                    Heightmap.Types.OCEAN_FLOOR_WG,l,cache.randomState());
            lo=Math.min(lo,h);hi=Math.max(hi,h);
            if(lo<=gen.getSeaLevel() || hi-lo>5 || hi+20>=l.getMaxBuildHeight())return false;
        }
        return true;
    }

    private static boolean suitable(ServerLevel l,int x,int z){
        int y=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
        if(y<l.getMinBuildHeight()+10||y+18>=l.getMaxBuildHeight())return false;
        var box=new net.minecraft.world.level.levelgen.structure.BoundingBox(x-14,y-10,z-14,x+14,y+18,z+14);
        for(var pos:area){
            var c=l.getChunk(pos.x,pos.z);
            if(c.getBlockEntities().keySet().stream().anyMatch(box::isInside))return false;
            for(var start:l.structureManager().startsForStructure(pos,st->true)){
                if(start.isValid() && start.getBoundingBox().intersects(box))return false;
            }
        }
        for(int dx=-12;dx<=12;dx++)for(int dz=-12;dz<=12;dz++){
            int h=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x+dx,z+dz);
            BlockPos b=new BlockPos(x+dx,h-1,z+dz);
            if(h>y+14 || h<y-6 || !l.getFluidState(b).isEmpty())return false;
            if(dx==0 && dz==0 && l.getBlockState(b).is(net.minecraft.tags.BlockTags.LOGS))return false;
            if(dz>=11 && Math.abs(dx)<=1){
                if(h>y+1 || !l.getBlockState(b).isFaceSturdy(l,b,net.minecraft.core.Direction.UP))return false;
                for(int dy=1;dy<=3;dy++){
                    var space=l.getBlockState(b.above(dy));
                    if(!space.canBeReplaced() || !space.getFluidState().isEmpty())return false;
                }
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e){
        var s=e.getServer();
        if(s.getScoreboard().getObjective("td")==null || index==8)return;
        var l=s.overworld();
        if(!loaded){
            loaded=true;
            if(!enabled(s)){
                if(score(s,"ready",null)!=1){
                    score(s,"landscape",0);
                    run(s,"function sol:landscape/legacy");
                }
                index=8;return;
            }
            score(s,"landscape",1);
            while(index<8 && score(s,"r"+index,null)==1){
                Sol.RUINS[index]=new int[]{score(s,"rx"+index,null),score(s,"rz"+index,null)};
                index++;
            }
        }
        if(index==8 || score(s,"astra_mode",null)==0)return;
        var chunks=l.getChunkSource();
        if(pending==null){
            var spawn=l.getSharedSpawnPos();
            if(village==null){
                village=l.findNearestMapStructure(net.minecraft.tags.StructureTags.VILLAGE,BlockPos.ZERO,100,false);
                if(village==null)village=BlockPos.ZERO;
            }
            do {
                pending=Relief.candidate(l.getSeed(),index,attempt++);
            }while(!Relief.separated(pending[0],pending[1],spawn.getX(),spawn.getZ(),Sol.RUINS,index));
            if(Math.hypot(pending[0]-village.getX(),pending[1]-village.getZ())<1024 ||
                    !dryPlateau(l,pending[0],pending[1])){
                pending=null;return;
            }
            for(int j=0;j<4;j++){
                var pos=new ChunkPos((pending[0]>>4)-(j&1),(pending[1]>>4)-(j>>1));
                area[j]=pos;
                chunks.addRegionTicket(SEARCH,pos,2,pos);
            }
            return;
        }
        for(var pos:area)if(chunks.getChunkNow(pos.x,pos.z)==null)return;
        for(int[] offset:OFFSETS){
            int x=pending[0]+offset[0],z=pending[1]+offset[1];
            if(!suitable(l,x,z))continue;
            Sol.RUINS[index]=new int[]{x,z};
            score(s,"rx"+index,x);score(s,"rz"+index,z);
            run(s,"execute in minecraft:overworld positioned "+x+" 0 "+z+" positioned over motion_blocking_no_leaves positioned ~ ~-1 ~ run function sol:build/r"+index);
            if(score(s,"r"+index,null)==1){
                l.setChunkForced(x>>4,z>>4,true);
                System.out.println("SOL landscape ruin "+index+" "+x+" "+z+" attempts "+attempt);
                index++;attempt=0;
            }
            break;
        }
        for(var pos:area)chunks.removeRegionTicket(SEARCH,pos,2,pos);
        pending=null;
    }
    private static final int[][] OFFSETS={{0,0},{-2,-2},{2,2},{2,-2},{-2,2},{0,2},{0,-2},{2,0},{-2,0}};
}
