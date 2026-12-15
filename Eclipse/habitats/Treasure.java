package solhab;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.block.*;
import static solhab.Habitats.*;

/** Explore from the actual landing. All coordinates refer to feet, not the foundation. */
final class Treasure {
    static boolean stand(ServerLevel l,BlockPos p){
        return l.hasChunkAt(p)&&l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP)
            &&l.getBlockState(p).isAir()&&l.getBlockState(p.above()).isAir();
    }
    static long apart(BlockPos a,BlockPos b){
        long x=a.getX()-b.getX(),z=a.getZ()-b.getZ();return x*x+z*z;
    }
    static boolean allowed(BlockPos b,BlockPos p){
        int x=p.getX()-b.getX(),z=p.getZ()-b.getZ();
        if(Math.abs(x)<12||apart(b.offset(0,0,-107),p)<48*48||apart(b.offset(0,0,7),p)<18*18)return false;
        for(int[] d:new int[][]{{-26,-12},{27,-27},{-35,-43},{44,-8},{-16,7},{16,7},{-10,-59},{10,-59}})
            if(apart(b.offset(d[0],0,d[1]),p)<36)return false;
        return true;
    }
    static void place(ServerLevel l,BlockPos b,int i){
        var start=b.offset(0,1,i==8?71:5);
        var queue=new ArrayDeque<BlockPos>();var seen=new HashSet<BlockPos>();
        var choices=new ArrayList<BlockPos>();queue.add(start);seen.add(start);
        while(!queue.isEmpty()&&seen.size()<18000){
            var p=queue.remove();
            for(var d:Direction.Plane.HORIZONTAL){
                var q=p.relative(d);
                if(Math.abs(q.getX()-b.getX())>91||q.getZ()-b.getZ()>(i==8?82:24)||q.getZ()-b.getZ()<-157)continue;
                for(int h:new int[]{0,1,-1}){
                    var t=q.offset(0,h,0);
                    if(seen.contains(t))break;
                    if(Math.abs(t.getY()-b.getY())>30||!stand(l,t))continue;
                    if(h>0&&!l.getBlockState(p.above(2)).isAir()||h<0&&!l.getBlockState(t.above(2)).isAir())continue;
                    seen.add(t);queue.add(t);
                    if(allowed(b,t))choices.add(t);
                    break;
                }
            }
        }
        Random rng=new Random(l.getSeed()^b.asLong()^i);
        Collections.shuffle(choices,rng);
        var placed=new ArrayList<BlockPos>();int guards=0,hidden=0,common=0;
        int limit=12+i,camps=5+i/2;
        for(int pass=0;pass<4;pass++)for(BlockPos p:choices){
            if(pass==0&&guards>=camps||pass==1&&hidden>=2||pass>=2&&common>=limit)break;
            int spacing=pass==0?34:pass==3?5:8;
            if(placed.stream().anyMatch(q->apart(p,q)<spacing*spacing))continue;
            var open=new ArrayList<Direction>();
            for(var d:Direction.Plane.HORIZONTAL)if(seen.contains(p.relative(d)))open.add(d);
            if(open.size()<2||open.size()==2&&open.get(0).getOpposite()==open.get(1))continue;
            // Require another way around the chest for corridors and doors.
            boolean detour=false;
            for(var d:open)if(open.contains(d.getClockWise())&&seen.contains(p.relative(d).relative(d.getClockWise())))detour=true;
            if(!detour)continue;
            if(pass==0){
                int area=0;
                for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)if(seen.contains(p.offset(x,0,z)))area++;
                if(area<29||apart(b,p)<28*28||apart(b.offset(0,0,-107),p)<64*64)continue;
            }
            // Require a back wall or a supporting column and an open approach.
            Direction face=null;
            for(Direction side:open){
                var rear=p.relative(side.getOpposite());
                if(l.getBlockState(rear).isFaceSturdy(l,rear,side)&&l.getBlockEntity(rear)==null&&
                   !l.getBlockState(rear).is(Blocks.CHEST)&&stand(l,p.relative(side))&&stand(l,p.relative(side,2))){
                    face=side;break;
                }
            }
            if(face==null||i==8&&apart(b.south(66),p)<19*19)continue;
            String kind=pass==0?"guard":pass==1?"secret":"explore";
            int rank=pass!=0?0:guards==0?2:guards%2==1?1:0;
            if(!chest(l,p,i,rank==2?"chief":rank==1?"elite":kind,face))continue;
            placed.add(p);
            if(pass==0){
                guards++;
                Marker beacon=new Marker(net.minecraft.world.entity.EntityType.MARKER,l);
                beacon.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,0,0);
                beacon.addTag("solhab_watch");
                data(beacon).putInt("count",rank==0?4+rng.nextInt(2):1);
                data(beacon).putInt("rank",rank);
                l.addFreshEntity(beacon);
            }else if(pass==1){
                hidden++;
                // A light inset beside the cache, leaving both the floor and interaction surfaces intact.
                for(var d:open){
                    BlockPos q=p.relative(d).above(3);
                    if(l.getBlockState(q).isAir()&&l.getBlockState(q.above()).isFaceSturdy(l,q.above(),Direction.DOWN)){
                        l.setBlockAndUpdate(q,Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));break;
                    }
                }
            }else common++;
        }
        System.out.println("SOLHAB court="+i+" reachable="+seen.size()+" explore="+common+" guard="+guards+" secret="+hidden);
    }
}
