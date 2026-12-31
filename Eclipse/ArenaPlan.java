package sol;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.state.BlockState;
import static sol.WorldRules.score;

class ArenaPlan {
    record Step(BlockPos pos, BlockState block,int mode){}
    final List<Step> steps=new ArrayList<>();
    void add(BlockPos p,BlockState b){steps.add(new Step(p,b,0));}
    void foundation(BlockPos p,BlockState b,boolean start){steps.add(new Step(p,b,start?1:2));}
    static ArenaDraw plan;
    static BlockPos planCenter;
    static void reset(){plan=null;planCenter=null;}
    static ArenaDraw prepare(ServerLevel level,BlockPos center,boolean legacy){
        var draw=new ArenaDraw();
        // Old cursors refer to the unmodified stream, including duplicate writes.
        if(legacy){draw.draw(level,center);return draw;}
        try(var in=ArenaPlan.class.getResourceAsStream("/data/sol/structure/kael.nbt")){
            var nbt=net.minecraft.nbt.NbtIo.readCompressed(Objects.requireNonNull(in),net.minecraft.nbt.NbtAccounter.create(16777216));
            var states=new ArrayList<BlockState>();
            var registry=level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK);
            for(var tag:nbt.getList("palette",10))
                states.add(net.minecraft.nbt.NbtUtils.readBlockState(registry,(net.minecraft.nbt.CompoundTag)tag));
            var cells=new ArrayList<Step>();
            for(var tag:nbt.getList("blocks",10)){
                var cell=(net.minecraft.nbt.CompoundTag)tag;
                var xyz=cell.getList("pos",3);
                var pos=center.offset(xyz.getInt(0)-22,xyz.getInt(1)-16,xyz.getInt(2)-22);
                cells.add(new Step(pos,states.get(cell.getInt("state")),0));
            }
            if(cells.size()!=21363)throw new IllegalStateException("Kael template incomplete");
            int[] foundation=nbt.getIntArray("sol_foundation");
            if(foundation.length!=13700*5)throw new IllegalStateException("Kael foundation incomplete");
            for(int i=0;i<foundation.length;i+=5){
                var pos=center.offset(foundation[i],foundation[i+1],foundation[i+2]);
                draw.steps.add(new Step(pos,states.get(foundation[i+3]),foundation[i+4]));
            }
            // Clear first, then place solid geometry in the original construction order.
            cells.sort(Comparator.comparingInt(s->s.block.isAir()?0:1));
            draw.steps.addAll(cells);
            return draw;
        }catch(Exception ex){
            System.err.println("Kael template unavailable: "+ex);
            if(score("#arenaFormat").get()==1 && score("#arenaStep").get()>0)score("#arenaStep").set(0);
            draw.steps.clear();
            draw.draw(level,center);
            score("#arenaFormat").set(0);
            return draw;
        }
    }
    static void tick(ServerPlayer player){
        var l=player.server.overworld();var v=Routes.destination;
        if(v==null)return;
        int n=score("#arenaTry").get();
        var rng=new Random(l.getSeed()+n*7919L);
        double theta=rng.nextDouble()*Math.PI*2,r=n<12?300+rng.nextInt(200):300+rng.nextInt(200+Math.min(600,(n-11)*25));
        int x=v.getX()+(int)(r*Math.cos(theta)),z=v.getZ()+(int)(r*Math.sin(theta));
        boolean fixed=score("#arenaY").get()!=0;
        if(fixed){x=score("#arenaX").get();z=score("#arenaZ").get();}
        if(!Sites.load(l,x,z,32))return;
        int y=fixed?score("#arenaY").get():l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
        BlockPos c=new BlockPos(x,y,z);
        if(!fixed){
            boolean ok=y>=60&&y<=140&&l.getWorldBorder().isWithinBounds(c)&&l.getFluidState(c.below()).isEmpty();
            // Protect inhabited chunks and block entities within the build envelope.
            // A buried trial chamber or a chest in a neighbouring chunk is unrelated.
            for(int a=(x-22)>>4;ok&&a<=(x+22)>>4;a++)for(int b=(z-22)>>4;ok&&b<=(z+22)>>4;b++){
                var chunk=l.getChunk(a,b);
                if(chunk.getInhabitedTime()>100)ok=false;
                for(var pos:chunk.getBlockEntitiesPos()){
                    if(Math.abs(pos.getX()-x)<=22 && Math.abs(pos.getZ()-z)<=22
                            && pos.getY()>=y-24 && pos.getY()<=y+32){ok=false;break;}
                }
            }
            if(!ok){score("#arenaTry").set(n+1);Sites.clearTickets();return;}
            score("#arenaX").set(x);score("#arenaY").set(y);score("#arenaZ").set(z);
        }
        if(plan==null||!c.equals(planCenter)){
            if(score("#arenaStep").get()==0)score("#arenaFormat").set(1);
            plan=prepare(l,c,score("#arenaFormat").get()!=1);
            planCenter=c;
        }
        int j=score("#arenaStep").get(),end=Math.min(j+(player.server.getAverageTickTimeNanos()<35000000L?1200:600),plan.steps.size());
        boolean stop=false;
        while(j<plan.steps.size()&&(j<end||plan.steps.get(j).mode==2)){
            var op=plan.steps.get(j++);
            if(op.mode==1)stop=false;
            if(op.mode!=0){
                var state=l.getBlockState(op.pos);
                if(op.pos.getY()<y&&state.isFaceSturdy(l,op.pos,Direction.UP)&&state.getFluidState().isEmpty())stop=true;
                if(stop)continue;
            }
            l.setBlock(op.pos,op.block,18);
        }
        Routes.clearNaturalDrops(l,new net.minecraft.world.phys.AABB(c).inflate(28,16,28));
        score("#arenaStep").set(j);
        if(j==plan.steps.size()){
            var gate=c.offset(0,2,12);
            if(WaystonesCompat.loaded()){
                if(!Routes.pavilion(l,gate,"Võ Đài Kael • Hạ Giới")&&!Routes.stone(l,gate,"Võ Đài Kael • Hạ Giới")){
                    boolean placed=false;
                    for(int offset:new int[]{1,-1,2,-2,3,-3}){
                        if(Routes.stone(l,gate.offset(offset,0,0),"Võ Đài Kael • Hạ Giới")){placed=true;break;}
                    }
                    if(!placed)return;
                }
            }
            score("#tr_kael_x").set(x);score("#tr_kael_y").set(y);score("#tr_kael_z").set(z);
            score("#tr_kael_built").set(2);plan=null;planCenter=null;
            System.out.println("SOL Kael arena ready "+c.toShortString());
            for(var p:l.players())if(Routes.val(p,"td")==1)
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("solrpg.chat.arena_ready", c.toShortString()), true);
        }
    }
}
