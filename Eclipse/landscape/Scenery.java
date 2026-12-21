package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

public final class Scenery {
    private static final Block[] ROCK={BASALT,YELLOW_TERRACOTTA,RED_SANDSTONE,TUFF,SANDSTONE,PACKED_ICE,DARK_PRISMARINE};
    private static final Block[] CAP={BLACKSTONE,HONEYCOMB_BLOCK,RED_TERRACOTTA,CALCITE,CUT_SANDSTONE,SNOW_BLOCK,PRISMARINE};
    private static final List<String> DIM=List.of(Routes.dims);

    public static void generate(WorldGenRegion region,ChunkAccess chunk){
        if(!Sites.enabled(region.getLevel().getServer()))return;
        int i=DIM.indexOf(region.getLevel().dimension().location().toString());
        if(i<0)return;
        int ox=i==7?1600:0;
        int bx=chunk.getPos().getMinBlockX(),bz=chunk.getPos().getMinBlockZ();
        if(abs(bx-ox+8)>252 || abs(bz+8)>252 || abs(bx-ox+8)<112)return;
        if(!chunk.getAllStarts().isEmpty() || chunk.getAllReferences().values().stream().anyMatch(set->!set.isEmpty()))return;
        double phase=Relief.phase(region.getSeed(),i);
        var p=new BlockPos.MutableBlockPos();
        if(i!=7)for(int x=bx;x<bx+16;x++)for(int z=bz;z<bz+16;z++){
            int delta=Relief.relief(i,x,z,phase);
            double w=Relief.weight(x,z);
            if(delta==0 && !((i==1 || i==6) && w>.32))continue;
            int top=chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
            if(top<0 || !chunk.getFluidState(p.set(x,top,z)).isEmpty())continue;
            int ground=clamp(top+delta,2,chunk.getMaxBuildHeight()-4);
            int water=i==6?68:i==1?64:-64;
            // Fluids remain inside the inner basin, below a raised rim.
            if(water>0 && w>.32){
                int rim=(int)round((water+3)*min(1,(w-.32)/.15)+ground*max(0,1-(w-.32)/.15));
                if(w<.65)ground=max(ground,rim);
            }
            int surface=w>=.65?max(water,ground):ground;
            // The visible sun is to the north-west. Only cap exposed terrain, never the built courtyard.
            boolean silver=i==0 && delta>0 && Relief.relief(0,x-2,z-4,phase)<delta &&
                    sin(x*.18+phase)+cos(z*.21)>.23;
            for(int y=min(top,ground)-4;y<=max(surface,top);y++){
                Block material=y>surface?AIR:y>ground?WATER:y==ground?CAP[i]:ROCK[i];
                if(y<=ground){
                    if(i==0 && y%6==0)material=SMOOTH_BASALT;
                    if(silver&&y==ground)material=sin(x*.38+z*.12)>.62?CALCITE:POLISHED_DIORITE;
                    if(i==1 && y==ground && delta>0)material=YELLOW_TERRACOTTA;
                    if(i==2 && y<ground-1 && sin(x*.16+phase)+cos(z*.21)>1.55)material=PACKED_ICE;
                    if(i==3 && y==ground && delta<28)material=ANDESITE;
                    if(i==4 && y%7==0)material=ORANGE_TERRACOTTA;
                    if(i==5 && delta<0)material=BLUE_ICE;
                    if(i==5 && y==ground && abs(z)==31 && floorMod(x,24)==0)material=SHROOMLIGHT;
                }
                chunk.setBlockState(p.set(x,y,z),material.defaultBlockState(),false);
            }
        }
        if(i!=1 && i!=4 && i!=5 && i!=7)return;
        var rng=new Random(region.getSeed() ^ chunk.getPos().toLong()*0x9E3779B97F4A7C15L);
        if(rng.nextInt(i==7?4:i==5?3:10)>=(i==7?3:1))return;
        int x=bx+7+rng.nextInt(2),z=bz+7+rng.nextInt(2);
        if(Relief.weight(x-ox,z)<.96)return;
        int h=chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
        int height=i==7?22+rng.nextInt(14):i==5?6+rng.nextInt(4):4;
        int radius=i==7?6:2;
        if(h<1||h+height+2>=chunk.getMaxBuildHeight())return;
        for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
            int y=chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x+dx,z+dz);
            if(abs(y-h)>3 || !chunk.getFluidState(p.set(x+dx,y,z+dz)).isEmpty())return;
        }
        if(i==7 && !chunk.getBlockState(p.set(x,h,z)).is(net.minecraft.tags.BlockTags.DIRT))return;
        Block log=i==7?DARK_OAK_LOG:i==5?SPRUCE_LOG:ACACIA_LOG;
        Block leaves=i==7?DARK_OAK_LEAVES:i==5?SPRUCE_LEAVES:ACACIA_LEAVES;
        for(int a=0;a<(i==7?2:1);a++)for(int b=0;b<(i==7?2:1);b++)
            for(int y=chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x+a,z+b)+1;y<h+height;y++)
                chunk.setBlockState(p.set(x+a,y,z+b),log.defaultBlockState(),false);
        for(int layer=0;layer<(i==7?4:2);layer++){
            int y=h+height-layer*(i==7?4:2);
            int dx=i==7&&layer>0?(int)round(3*cos(layer*2.4+phase)):0;
            int dz=i==7&&layer>0?(int)round(3*sin(layer*2.4+phase)):0;
            int r=layer==0?radius:i==7?3:2;
            if(i==5 && layer==0)r=1;
            for(int k=1;k<=3 && i==7;k++)
                chunk.setBlockState(p.set(x+dx*k/3,y-1,z+dz*k/3),log.defaultBlockState(),false);
            for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++)for(int c=-1;c<=1;c++){
                if(a*a+b*b+3*c*c>r*r+1)continue;
                p.set(x+dx+a,y+c,z+dz+b);
                if(chunk.getBlockState(p).isAir())chunk.setBlockState(p,leaves.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true),false);
            }
        }
    }
}
