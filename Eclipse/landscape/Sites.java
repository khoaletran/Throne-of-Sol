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
    private static int index=-1;
    private static final int[] attempts=new int[8];
    private static final boolean[] built=new boolean[8];
    // Keep unbuilt sites outside the playable area for Sol.protectedAt.
    private static final int[] unplaced={31_000_000,31_000_000};
    private static int[] pending;
    private static BlockPos village;
    private static ChunkPos[] area=new ChunkPos[4];
    private static final int[] entrance={34,27,39,34,37,41,38,34};
    static final int[] halfX={43,48,52,52,55,53,55,56};
    static final int[] halfZ={40,46,42,39,51,49,47,55};
    static final int[] maxH={46,38,36,49,46,42,33,58};
    private static final int[] heights=new int[8];
    static BlockPos anchor(int i){
        return heights[i]==0?null:new BlockPos(Sol.RUINS[i][0],heights[i],Sol.RUINS[i][1]);
    }
    static void shrineGate(ServerPlayer player){
        var l=player.serverLevel();
        if(!enabled(player.server)||l!=player.server.overworld())return;
        for(int i=0;i<8;i++){
            if(!built[i]||anchor(i)==null)continue;
            var door=anchor(i).south(entrance[i]).above();
            if(!player.blockPosition().closerThan(door,28)||score(player.server,"lamp"+i,null)==1)continue;
            String name="Phế tích • "+Routes.worlds[i];
            for(int z:new int[]{3,5,1})for(int x:new int[]{5,-5,7,-7}){
                var b=door.offset(x,0,z);
                if(!l.hasChunksAt(b.offset(-2,0,-2),b.offset(2,0,2)))continue;
                if(Routes.pavilion(l,b,name)){
                    for(int j=1;j<Math.abs(x)-2;j++){
                        var q=door.offset(j*Integer.signum(x),-1,z);
                        if(l.isEmptyBlock(q))l.setBlockAndUpdate(q,net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES.defaultBlockState());
                    }
                    score(player.server,"lamp"+i,1);
                    return;
                }
            }
            for(int x:new int[]{2,-2,1,-1})if(Routes.stone(l,door.offset(x,0,1),name)){
                score(player.server,"lamp"+i,1);
                return;
            }
        }
    }
    private static final int[] bounds=new int[8];
    private static final long[] postCleanTick=new long[8];
    static int protection(int i){return Math.max(16,bounds[i]);}
    private static net.minecraft.world.phys.AABB shrineBox(int i,int x,int z){
        return new net.minecraft.world.phys.AABB(
            x-halfX[i]-6,heights[i]-12,z-halfZ[i]-6,
            x+halfX[i]+6,heights[i]+maxH[i]+12,z+halfZ[i]+6);
    }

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
        clearTickets();
        Arrays.fill(retryCourt,0);
        active=-1;
        ArenaPlan.plan=null;EarthTree.reset();
        owner=null;
        System.arraycopy(old,0,Sol.RUINS,0,8);
        loaded=false; index=-1;Arrays.fill(attempts,0); pending=null;village=null;
        Arrays.fill(built,false);Arrays.fill(bounds,0);Arrays.fill(heights,0);
        Arrays.fill(postCleanTick,0L);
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
        int sea=gen.getSeaLevel();
        int hx=halfX[index],hz=halfZ[index];
        int y=gen.getBaseHeight(x,z+entrance[index]+1,Heightmap.Types.OCEAN_FLOOR_WG,l,cache.randomState());
        if(y<=sea||y+maxH[index]>=l.getMaxBuildHeight())return false;
        int minH=y-9,maxAllowed=y+14;
        for(int gx=-2;gx<=2;gx++)for(int gz=-2;gz<=2;gz++){
            int sx=x+(gx*hx)/2,sz=z+(gz*hz)/2;
            int h=gen.getBaseHeight(sx,sz,Heightmap.Types.OCEAN_FLOOR_WG,l,cache.randomState());
            if(h<=sea||h<minH||h>maxAllowed||h+maxH[index]>=l.getMaxBuildHeight())return false;
        }
        return true;
    }

    // Survey the full V3 footprint and vertical envelope per shrine.
    private static int survey(ServerLevel l,int x,int z){
        int hx=halfX[index],hz=halfZ[index],mh=maxH[index];
        int end=z+entrance[index];
        int y=l.getHeight(Heightmap.Types.OCEAN_FLOOR,x,end+1)-1;
        if(y<=l.getSeaLevel()||y+mh>=l.getMaxBuildHeight())return 0;
        var box=new net.minecraft.world.level.levelgen.structure.BoundingBox(x-hx,y-10,z-hz,x+hx,y+mh,z+hz);
        for(var pos:area){
            var c=l.getChunk(pos.x,pos.z);
            if(c.getInhabitedTime()>100||c.getBlockEntities().entrySet().stream().anyMatch(en->
                box.isInside(en.getKey())&&!(en.getValue() instanceof net.minecraft.world.level.block.entity.BeehiveBlockEntity)))return 0;
            for(var st:l.structureManager().startsForStructure(pos,ignored->true))
                if(st.isValid()&&st.getBoundingBox().intersects(box))return 0;
        }
        for(int dx=-1;dx<=1;dx++){
            boolean ok=false;
            for(int dy:new int[]{0,1,-1}){
                var b=new BlockPos(x+dx,y+dy,end+1);
                var st=l.getBlockState(b);
                if(!st.isFaceSturdy(l,b,net.minecraft.core.Direction.UP)||st.is(net.minecraft.tags.BlockTags.LOGS))continue;
                boolean clear=true;
                for(int h=1;h<=3;h++){
                    var above=l.getBlockState(b.above(h));
                    if(!above.getFluidState().isEmpty()||(!above.canBeReplaced()&&!above.is(net.minecraft.tags.BlockTags.LOGS)&&!above.is(net.minecraft.tags.BlockTags.LEAVES))){
                        clear=false;break;
                    }
                }
                if(clear){ok=true;break;}
            }
            if(!ok)return 0;
        }
        int slopeLo=attempts[index]>40?y-11:y-9;
        int slopeHi=attempts[index]>40?y+16:y+14;
        for(int dx=-hx;dx<=hx;dx+=2)for(int dz=-hz;dz<=hz;dz+=2){
            int h=l.getHeight(Heightmap.Types.OCEAN_FLOOR,x+dx,z+dz)-1;
            if(h>slopeHi||h<slopeLo)return 0;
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
            chunks.addRegionTicket(SEARCH,pos,1,pos);
        }
    }

    static int chapter(int td){
        return td>=2 && td<80 && (td%10==2 || td%10==3) ? td/10 : -1;
    }

    private static void release(ServerChunkCache chunks){
        if(pending==null)return;
        for(var pos:area)if(pos!=null)chunks.removeRegionTicket(SEARCH,pos,1,pos);
        pending=null;
    }

    static final TicketType<ChunkPos> LANDING=TicketType.create("sol_landing",java.util.Comparator.comparingLong(ChunkPos::toLong),1800);
    static int active=-1;
    static int[] retryCourt=new int[8];
    static ServerLevel held;
    static final java.util.Set<ChunkPos> tickets=new java.util.HashSet<>();
    static void clearTickets(){
        if(held!=null)for(var pos:tickets)held.getChunkSource().removeRegionTicket(SEARCH,pos,2,pos);
        tickets.clear();held=null;
    }
    static boolean load(ServerLevel l,int x,int z,int radius){
        return range(l,x-radius,z-radius,x+radius,z+radius);
    }
    static boolean range(ServerLevel l,int x,int z,int X,int Z){
        if(held!=l){clearTickets();held=l;}
        var cache=l.getChunkSource();
        int count=0;boolean ready=true;
        for(int a=x>>4;a<=X>>4;a++)for(int b=z>>4;b<=Z>>4;b++){
            var pos=new ChunkPos(a,b);
            if(tickets.add(pos)){
                cache.addRegionTicket(SEARCH,pos,2,pos);
                if(++count>=3)return false;
            }
            if(cache.getChunkNow(a,b)==null)ready=false;
        }
        return ready;
    }
    static void planet(ServerPlayer p,int i,boolean travel){
        var s=p.server;
        var l=i==8?s.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,net.minecraft.resources.ResourceLocation.parse("sol:nhat"))):Routes.level(p,i);
        if(l==null)return;
        int x=Routes.x(i),y=Courts.ground(i)-1;
        if(score(s,"p"+i,null)!=1){

            var board=s.getScoreboard();
            int batch=Math.max(0,board.getOrCreatePlayerScore(ScoreHolder.forNameOnly("#p"+i),board.getObjective("bell")).get()-1);
            int part=score(s,"sliceP"+i,null);
            if(i==7&&EarthTree.build(p,l,batch,part))return;
            if(!range(l,x-96,-176,x+95,i==8?127:31))return;
            String id="sol:build/p"+i+"_"+batch+(part==0?"":"_s"+part);
            run(s,"execute in "+l.dimension().location()+" positioned "+x+" "+y+" 0 run function "+id);
            if(score(s,"p"+i,null)==1)System.out.println("PREP planet "+i);
            return;
        }
        if(i==8){
            if(!range(l,-48,-80,49,80))return;
            var hub=new net.minecraft.world.phys.AABB(-50,0,-80,50,320,81);
            var labels=new java.util.HashSet<String>();
            for(var a:l.getEntitiesOfClass(net.minecraft.world.entity.Interaction.class,hub))labels.addAll(a.getTags());
            for(int j=0;j<4;j++)if(!labels.contains("s8_"+j))return;
            if(!labels.contains("solar")||l.getEntitiesOfClass(net.minecraft.world.entity.Marker.class,hub,a->a.getTags().contains("sunhub")).isEmpty())return;
            score(s,"sunPrepared",1);return;
        }
        Routes.prepare(p,i,l,travel);
    }
    static void court(ServerPlayer p,int i){
        var l=Routes.level(p,i);if(l==null)return;int x=Routes.x(i);
        if(!range(l,x-48,-90,x+48,16))return;
        retryCourt[i]=p.server.getTickCount()+100;
        var box=new net.minecraft.world.phys.AABB(x-48,0,-90,x+49,320,17);
        var tags=new java.util.HashSet<String>();
        for(var a:l.getEntitiesOfClass(net.minecraft.world.entity.Interaction.class,box))tags.addAll(a.getTags());
        for(int j=0;j<3;j++)if(!tags.contains("s"+i+"_"+j))return;
        Routes.world(i,"court7").set(1);
        System.out.println("PREP court "+i);
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e){
        var s=e.getServer();
        if(s.getScoreboard().getObjective("td")==null)return;
        var l=s.overworld();
        if(owner==s){
            long nowTick=l.getGameTime();
            for(int i=0;i<8;i++){
                if(postCleanTick[i]>0&&nowTick>=postCleanTick[i]){
                    postCleanTick[i]=0;
                    Routes.clearNaturalDrops(l,shrineBox(i,Sol.RUINS[i][0],Sol.RUINS[i][1]));
                }
            }
        }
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
        if(WorldRules.mode==0||s.getScoreboard().getObjective("voyage")==null)return;
        int priority=0,job=-1;
        ServerPlayer driver=null;
        boolean busy=false;
        for(var p:s.getPlayerList().getPlayers()){
            int t=Routes.val(p,"td"),i=t/10,k=t%10;
            int waiting=Math.max(Routes.val(p,"transit"),Routes.val(p,"voyage"))-1;
            if(waiting>=0&&waiting<8){
                if(!Routes.waiting(p,waiting)){
                    Sol.score(p,"transit").set(0);Sol.score(p,"voyage").set(0);
                    p.displayClientMessage(net.minecraft.network.chat.Component.literal("Đã hủy lượt chờ tại bệ"),true);
                }else if(Routes.val(p,"combat")==0&&priority<10){
                    driver=p;job=8+waiting;priority=10;
                }
            }
            if(p.isSpectator()||!p.isAlive())continue;
            if(!p.getTags().contains("sol_started")&&!(enabled(s)&&t<=1&&Routes.destination!=null))continue;
            busy|=Routes.val(p,"combat")>0;
            if(enabled(s)&&(t==0||t==1)&&Routes.destination!=null&&TrainingGround.arenaPos()==null&&priority<8){
                job=25;priority=8;driver=p;continue;
            }
            if(t==80||waiting==8){
                if(score(s,"sunPrepared",null)==0&&priority<9){job=24;priority=9;driver=p;}
                continue;
            }
            if(t<0||t>=80)continue;
            int target=-1,rank=0;
            if((t==1||k<=3)&&enabled(s)&&!built[i]){
                target=i;rank=t==1?4:8;
            }else if(k>=2&&k<=5&&(score(s,"p"+i,null)!=1||Routes.world(i,"spot").get()!=1)){
                target=8+i;rank=k>=4?7:5;
            }else if(k>=5&&Routes.same(p.level(),i)&&score(s,"p"+i,null)==1){
                if(Routes.world(i,"court7").get()==0&&s.getTickCount()>=retryCourt[i]){target=16+i;rank=7;}
                else if(Routes.world(i,"court7").get()==1&&k>=5&&k<=9){
                    if(i<7&&enabled(s)&&!built[i+1]){target=i+1;rank=2;}
                    if(i==7&&score(s,"sunPrepared",null)==0){target=24;rank=2;}
                }
            }
            if(rank>priority){job=target;driver=p;priority=rank;}
        }
        var chunks=l.getChunkSource();
        if(job!=active){
            release(chunks);clearTickets();index=-1;active=job;
            System.out.println("PREP job "+job);
        }
        if(job<0)return;
        // Never compete with a fight for speculative next-chapter builds.
        if(priority<=5&&busy)return;
        boolean noiseSearch=job<8&&pending==null&&score(s,"v2building",null)-1<0;
        if(!noiseSearch&&priority<8&&busy&&s.getTickCount()%10!=0)return;
        if(priority<=5){
            int interval=s.getAverageTickTimeNanos()>40000000L?8:2;
            if(s.getTickCount()%interval!=0)return;
        }
        if(!noiseSearch&&s.getAverageTickTimeNanos()>55000000L&&s.getTickCount()%(priority>=8?2:4)!=0)return;
        if(job==25){ArenaPlan.tick(driver);return;}
        if(job==24){planet(driver,8,false);return;}
        if(job>=16){court(driver,job-16);return;}
        if(job>=8){planet(driver,job-8,priority==10);return;}
        int requested=job;
        // The survey commits the site before placing blocks. A reload resumes the same batch.
        int constructing=score(s,"v2building",null)-1;
        if(constructing>=0&&constructing<8){
            index=constructing;
            int x=score(s,"rx"+index,null),z=score(s,"rz"+index,null);
            Sol.RUINS[index]=new int[]{x,z};
            if(pending==null)reserve(chunks,x,z);
            for(var pos:area)if(chunks.getChunkNow(pos.x,pos.z)==null)return;
            int batch=score(s,"v2batch",null);
            int part=score(s,"sliceR",null);String id="sol:conquest/v2/r"+index+"_"+batch+(part==0?"":"_s"+part);
            if(s.getFunctions().get(net.minecraft.resources.ResourceLocation.parse(id)).isEmpty())return;
            run(s,"execute in minecraft:overworld positioned "+x+" "+heights[index]+" "+z+" run function "+id);
            Routes.clearNaturalDrops(l,shrineBox(index,x,z));
            if(score(s,"sliceR",null)!=0)return;
            if(score(s,"r"+index,null)!=1){score(s,"v2batch",batch+1);return;}
            Routes.clearNaturalDrops(l,shrineBox(index,x,z));
            postCleanTick[index]=l.getGameTime()+40;
            l.setChunkForced(x>>4,z>>4,true);
            System.out.println("SOL V2 shrine "+index+" "+x+" "+z+" attempts "+attempts[index]);
            built[index]=true;
            score(s,"v2building",0);
            for(var p:s.getPlayerList().getPlayers())
                if(chapter(Sol.score(p,"td").get())==index)
                    p.displayClientMessage(net.minecraft.network.chat.Component.literal("Phế tích đã sẵn sàng. Dùng Ấn ở Overworld để dẫn đường."),true);
            release(chunks);clearTickets();attempts[index]=0;index=-1;
            return;
        }
        if(requested!=index){
            release(chunks);
            index=requested;
        }
        if(index<0)return;
        if(pending==null){
            var spawn=l.getSharedSpawnPos();
            if(village==null){
                village=l.findNearestMapStructure(net.minecraft.tags.StructureTags.VILLAGE,BlockPos.ZERO,100,false);
                if(village==null)village=BlockPos.ZERO;
            }
            for(int tries=0;tries<24;tries++){
                int[] cand;
                do {
                    cand=Relief.candidate(l.getSeed(),index,attempts[index]++);
                }while(!Relief.separated(cand[0],cand[1],spawn.getX(),spawn.getZ(),Sol.RUINS,8));
                if(Math.hypot(cand[0]-village.getX(),cand[1]-village.getZ())<1024 ||
                        !dryPlateau(l,cand[0],cand[1]))continue;
                reserve(chunks,cand[0],cand[1]);
                return;
            }
            return;
        }
        for(var pos:area)if(chunks.getChunkNow(pos.x,pos.z)==null)return;
        int x=pending[0],z=pending[1],y=survey(l,x,z);
        if(y==0){release(chunks);return;}
        Sol.RUINS[index]=new int[]{x,z};
        bounds[index]=score(s,"radius"+index,Math.max(halfX[index],halfZ[index]));
        heights[index]=score(s,"v2y"+index,y);
        score(s,"rx"+index,x);score(s,"rz"+index,z);
        score(s,"v2batch",0);score(s,"v2building",index+1);
    }
}
