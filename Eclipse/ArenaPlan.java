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
    static void tick(ServerPlayer player){
        var l=player.server.overworld();var v=Routes.destination;
        if(v==null)return;
        int n=score("#arenaTry").get();
        var rng=new Random(l.getSeed()+n*7919L);
        double theta=rng.nextDouble()*Math.PI*2,r=300+rng.nextInt(200);
        int x=v.getX()+(int)(r*Math.cos(theta)),z=v.getZ()+(int)(r*Math.sin(theta));
        boolean fixed=score("#arenaY").get()!=0;
        if(fixed){x=score("#arenaX").get();z=score("#arenaZ").get();}
        if(!Sites.load(l,x,z,32))return;
        int y=fixed?score("#arenaY").get():l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
        BlockPos c=new BlockPos(x,y,z);
        if(!fixed){
            boolean ok=y>=60&&y<=140&&l.getWorldBorder().isWithinBounds(c)&&l.getFluidState(c.below()).isEmpty();
            for(int a=(x-32)>>4;a<=(x+32)>>4;a++)for(int b=(z-32)>>4;b<=(z+32)>>4;b++){
                var chunk=l.getChunk(a,b);
                if(chunk.getInhabitedTime()>100||!chunk.getBlockEntities().isEmpty())ok=false;
            }
            if(!ok){score("#arenaTry").set(n+1);Sites.clearTickets();return;}
            score("#arenaX").set(x);score("#arenaY").set(y);score("#arenaZ").set(z);
        }
        if(plan==null){plan=new ArenaDraw();plan.draw(l,c);}
        int j=score("#arenaStep").get(),end=Math.min(j+600,plan.steps.size());
        boolean stop=false;
        while(j<plan.steps.size()&&(j<end||plan.steps.get(j).mode==2)){
            var op=plan.steps.get(j++);
            if(op.mode==1)stop=false;
            if(op.mode!=0){
                var state=l.getBlockState(op.pos);
                if(op.pos.getY()<y&&state.isFaceSturdy(l,op.pos,Direction.UP)&&state.getFluidState().isEmpty())stop=true;
                if(stop)continue;
            }
            l.setBlockAndUpdate(op.pos,op.block);
        }
        score("#arenaStep").set(j);
        if(j==plan.steps.size()){
            var gate=c.offset(0,1,12);
            if(!Routes.pavilion(l,gate,"Võ Đài Kael • Hạ Giới"))Routes.stone(l,gate,"Võ Đài Kael • Hạ Giới");
            score("#tr_kael_x").set(x);score("#tr_kael_y").set(y);score("#tr_kael_z").set(z);
            score("#tr_kael_built").set(2);plan=null;
        }
    }
}
