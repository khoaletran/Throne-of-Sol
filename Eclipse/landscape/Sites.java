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
    private static int index=-1,attempt;
    private static final boolean[] built=new boolean[8];
    // Keep unbuilt sites outside the playable area for Sol.protectedAt.
    private static final int[] unplaced={31_000_000,31_000_000};
    private static int[] pending;
    private static BlockPos village;
    private static ChunkPos[] area=new ChunkPos[4];
    private static final int[] entrance={34,27,39,34,37,41,38,34};
    private static final int[] halfX={43,48,52,52,55,53,55,56};
    private static final int[] halfZ={40,46,42,39,51,49,47,55};
    private static final int[] maxH={44,36,36,48,44,42,32,56};
    private static final int[] heights=new int[8];
    static BlockPos anchor(int i){
        return heights[i]==0?null:new BlockPos(Sol.RUINS[i][0],heights[i],Sol.RUINS[i][1]);
    }
    private static final int[] bounds=new int[8];
    static int protection(int i){return Math.max(16,bounds[i]);}

    public static boolean densityEnabled(){return owner!=null;}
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
        loaded=false; index=-1;attempt=0; pending=null;village=null;
        Arrays.fill(built,false);Arrays.fill(bounds,0);Arrays.fill(heights,0);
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

    // Survey the full V3 footprint and vertical envelope per shrine.
    private static int survey(ServerLevel l,int x,int z){
        int hx=halfX[index],hz=halfZ[index],mh=maxH[index];
        int end=z+entrance[index];
        int y=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,end+1)-1;
        if(y<=l.getSeaLevel()||y+mh>=l.getMaxBuildHeight())return 0;
        var box=new net.minecraft.world.level.levelgen.structure.BoundingBox(x-hx,y-10,z-hz,x+hx,y+mh,z+hz);
        for(var pos:area){
            var c=l.getChunk(pos.x,pos.z);
            if(c.getInhabitedTime()>100||c.getBlockEntities().keySet().stream().anyMatch(box::isInside))return 0;
            for(var st:l.structureManager().startsForStructure(pos,ignored->true))
                if(st.isValid()&&st.getBoundingBox().intersects(box))return 0;
        }
        for(int dx=-1;dx<=1;dx++){
            var b=new BlockPos(x+dx,y,end+1);
            if(!l.getBlockState(b).isFaceSturdy(l,b,net.minecraft.core.Direction.UP)
                || l.getBlockState(b).is(net.minecraft.tags.BlockTags.LOGS))return 0;
            for(int h=1;h<=3;h++)
                if(!l.getBlockState(b.above(h)).canBeReplaced()||!l.getFluidState(b.above(h)).isEmpty())return 0;
        }
        for(int dx=-hx;dx<=hx;dx+=2)for(int dz=-hz;dz<=hz;dz+=2){
            int h=l.getHeight(Heightmap.Types.OCEAN_FLOOR,x+dx,z+dz)-1;
            if(h>y+14||h<y-9)return 0;
            if(l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x+dx,z+dz)>y+15)return 0;
        }
        return y;
    }

    private static void reserve(ServerChunkCache chunks,int x,int z){
        pending=new int[]{x,z};
        int hx=halfX[index],hz=halfZ[index];
        int cx0=(x-hx)>>4,cx1=(x+hx)>>4,cz0=(z-hz)>>4,cz1=(z+hz)>>4;
        int nx=cx1-cx0+1,nz=cz1-cz0+1;
        area=new ChunkPos[nx*nz];
        int k=0;
        for(int cx=cx0;cx<=cx1;cx++)for(int cz=cz0;cz<=cz1;cz++){
            var pos=new ChunkPos(cx,cz);
            area[k++]=pos;
            chunks.addRegionTicket(SEARCH,pos,2,pos);
        }
    }

    static int chapter(int td){
        return td>=2 && td<80 && (td%10==2 || td%10==3) ? td/10 : -1;
    }

    private static void release(ServerChunkCache chunks){
        if(pending==null)return;
        for(var pos:area)chunks.removeRegionTicket(SEARCH,pos,2,pos);
        pending=null;
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e){
        var s=e.getServer();
        if(s.getScoreboard().getObjective("td")==null)return;
        var l=s.overworld();
        if(!loaded){
            loaded=true;
            if(!enabled(s)){
                if(score(s,"ready",null)!=1){
                    score(s,"landscape",0);
                    run(s,"function sol:landscape/legacy");
                }
                return;
            }
            score(s,"landscape",1);
            for(int i=0;i<8;i++){
                built[i]=score(s,"r"+i,null)==1;
                bounds[i]=score(s,"radius"+i,null);
                heights[i]=score(s,"v2y"+i,null);
                Sol.RUINS[i]=built[i]?new int[]{score(s,"rx"+i,null),score(s,"rz"+i,null)}:unplaced;
            }
        }
        if(!enabled(s) || (index<0 && s.getTickCount()%10!=0))return;
        var chunks=l.getChunkSource();
        // The survey commits the site before placing blocks. A reload resumes the same batch.
        int constructing=score(s,"v2building",null)-1;
        if(constructing>=0&&constructing<8){
            index=constructing;
            int x=score(s,"rx"+index,null),z=score(s,"rz"+index,null);
            Sol.RUINS[index]=new int[]{x,z};
            if(pending==null)reserve(chunks,x,z);
            for(var pos:area)if(chunks.getChunkNow(pos.x,pos.z)==null)return;
            int batch=score(s,"v2batch",null);
            String id="sol:conquest/v2/r"+index+"_"+batch;
            if(s.getFunctions().get(net.minecraft.resources.ResourceLocation.parse(id)).isEmpty())return;
            run(s,"execute in minecraft:overworld positioned "+x+" "+heights[index]+" "+z+" run function "+id);
            if(score(s,"r"+index,null)!=1){score(s,"v2batch",batch+1);return;}
            l.setChunkForced(x>>4,z>>4,true);
            System.out.println("SOL V2 shrine "+index+" "+x+" "+z+" attempts "+attempt);
            built[index]=true;
            score(s,"v2building",0);
            for(var p:s.getPlayerList().getPlayers())
                if(chapter(Sol.score(p,"td").get())==index)
                    p.displayClientMessage(net.minecraft.network.chat.Component.literal("Phế tích đã sẵn sàng. Dùng Ấn ở Overworld để dẫn đường."),true);
            release(chunks);index=-1;attempt=0;
            return;
        }
        int requested=-1;
        for(var p:s.getPlayerList().getPlayers()){
            if(p.isSpectator() || !p.getTags().contains("sol_started"))continue;
            int i=chapter(Sol.score(p,"td").get());
            if(i<0 || built[i])continue;
            requested=i;
            if(i==index)break;
        }
        if(requested!=index){
            release(chunks);
            index=requested;attempt=0;
        }
        if(index<0)return;
        if(pending==null){
            var spawn=l.getSharedSpawnPos();
            if(village==null){
                village=l.findNearestMapStructure(net.minecraft.tags.StructureTags.VILLAGE,BlockPos.ZERO,100,false);
                if(village==null)village=BlockPos.ZERO;
            }
            do {
                pending=Relief.candidate(l.getSeed(),index,attempt++);
            }while(!Relief.separated(pending[0],pending[1],spawn.getX(),spawn.getZ(),Sol.RUINS,8));
            if(Math.hypot(pending[0]-village.getX(),pending[1]-village.getZ())<1024 ||
                    !dryPlateau(l,pending[0],pending[1])){
                pending=null;return;
            }
            reserve(chunks,pending[0],pending[1]);
            return;
        }
        for(var pos:area)if(chunks.getChunkNow(pos.x,pos.z)==null)return;
        int x=pending[0],z=pending[1],y=survey(l,x,z);
        if(y==0){release(chunks);return;}
        Sol.RUINS[index]=new int[]{x,z};
        bounds[index]=score(s,"radius"+index,Math.max(halfX[index],halfZ[index])+2);
        heights[index]=score(s,"v2y"+index,y);
        score(s,"rx"+index,x);score(s,"rz"+index,z);
        score(s,"v2batch",0);score(s,"v2building",index+1);
    }
}
