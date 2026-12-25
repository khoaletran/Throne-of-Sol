package sol;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import me.desht.pneumaticcraft.common.block.entity.tube.PressureTubeBlockEntity;
import net.refractionoptics.create_optics.content.mirror.MirrorBlockEntity;
import net.refractionoptics.create_optics.content.sensor.OpticalSensorBlockEntity;
import static sol.Conquest.persistent;
import static sol.Ritual.*;

/** One physical bench per chapter, one shared input stream, no time-based success. */
final class Mechanisms {
    static BlockPos center(int i){
        return new BlockPos(Courts.x(i),Courts.ground(i),i==8?48:-70);
    }
    static Marker find(ServerLevel l,int i){
        var list=l.getEntitiesOfClass(Marker.class,new AABB(center(i)).inflate(22),e->e.getTags().contains("bench6_"+i));
        return list.isEmpty()?null:list.getFirst();
    }
    static boolean reserved(ServerLevel l,BlockPos p){
        for(int i=0;i<9;i++)if(Courts.realm(l,i)&&p.closerThan(center(i),30)){
            Marker m=find(l,i);
            if(m!=null&&new AABB(m.blockPosition().offset(-4,0,0)).expandTowards(8,5,3).contains(Vec3.atCenterOf(p)))return true;
        }
        return false;
    }
    static Marker place(ServerLevel l,int i){
        var old=find(l,i);if(old!=null)return old;
        var opt=l.getStructureManager().get(ResourceLocation.parse("sol:court-"+i));
        if(opt.isEmpty())return null;
        var template=opt.get();
        for(int dy:new int[]{1,3,5,7,9,11,13})for(int dz:new int[]{0,-3,-6,1,-9})for(int x:new int[]{0,-6,6,-12,12}){
            var b=center(i).offset(x,dy,dz);
            var start=b.west(4);var end=b.offset(4,5,3);
            if(!l.hasChunksAt(start,end))continue;
            boolean free=true;
            for(var p:BlockPos.betweenClosed(start,end))if(!l.isEmptyBlock(p)){free=false;break;}
            if(!free||!l.getEntitiesOfClass(LivingEntity.class,new AABB(start).expandTowards(8,5,3)).isEmpty())continue;
            if(!template.placeInWorld(l,start,start,new StructurePlaceSettings().setIgnoreEntities(true),l.random,3))continue;
            Marker m=new Marker(EntityType.MARKER,l);
            m.setPos(Vec3.atCenterOf(b));m.addTag("bench6_"+i);
            l.addFreshEntity(m);
            for(int s:new int[]{-4,4}){
                var q=b.offset(s,0,0);
                for(int h=1;h<=dy&&l.isEmptyBlock(q.below(h));h++)l.setBlockAndUpdate(q.below(h),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            }
            System.out.println("SOL6 bench "+i+" "+b);
            return m;
        }
        return null;
    }
    static void change(ServerLevel l,BlockPos p,Block block){
        if(!l.getBlockState(p).is(block)&&l.getBlockEntity(p)==null)l.setBlockAndUpdate(p,block.defaultBlockState());
    }
    static boolean moving(ServerLevel l,BlockPos q){
        return l.getBlockEntity(q) instanceof KineticBlockEntity k&&Math.abs(k.getSpeed())>.01F;
    }
    static boolean beam(ServerLevel l,BlockPos q){
        return l.getBlockEntity(q) instanceof OpticalSensorBlockEntity s&&s.getReceiver().isLit();
    }
    static float pressure(ServerLevel l,BlockPos q){
        if(l.getBlockEntity(q) instanceof PressureTubeBlockEntity tube&&tube.getAirHandler(null)!=null)
            return tube.getAirHandler(null).getPressure();
        return -1;
    }
    static int water(ServerLevel l,BlockPos q){
        if(!(l.getBlockEntity(q) instanceof FluidTankBlockEntity tank))return -1;
        var f=tank.getTankInventory().getFluid();
        return f.isEmpty()?0:f.getFluid()==Fluids.WATER?f.getAmount():-1;
    }
    static void drain(ServerLevel l,BlockPos b){
        for(int x:new int[]{-1,1})if(l.getBlockEntity(b.offset(x,1,2)) instanceof FluidTankBlockEntity t)
            t.getTankInventory().drain(8000,FluidAction.EXECUTE);
    }
    static void dose(ServerLevel l,BlockPos b,int amount){
        if(l.getBlockEntity(b.offset(-1,1,2)) instanceof FluidTankBlockEntity tank){
            int existing=water(l,b.offset(-1,1,2))+water(l,b.offset(1,1,2));
            if(existing>=0&&existing<amount)tank.getTankInventory().fill(new FluidStack(Fluids.WATER,amount-existing),FluidAction.EXECUTE);
        }
    }
    static void reset(ServerLevel l,int i){
        var m=find(l,i);if(m==null)return;
        var b=m.blockPosition();var d=persistent(m);
        for(String k:new String[]{"request","drill","cut","last","complete","spin0","spin1","seen0","seen1","water","angle0","angle1","mask"})d.remove(k);
        if(i==2||i==6||i==7)drain(l,b);
        if(i==2)change(l,b.offset(-1,4,2),Blocks.AIR);
        if(i==7){
            change(l,b.offset(3,2,2),Blocks.AIR);
            l.setBlockAndUpdate(b.offset(2,1,2),Blocks.STONE_SLAB.defaultBlockState());
        }
        apply(l,m,i,0);
        d.remove("last");
    }
    static void apply(ServerLevel l,Marker m,int i,int v){
        var d=persistent(m);var b=m.blockPosition();d.putInt("last",v);
        if((i==2||i==6||i==7)&&l.getBlockEntity(b.offset(-1,2,2)) instanceof CreativeMotorBlockEntity motor)
            motor.generatedSpeed.setValue(64);
        switch(i){
            case 0 -> {
                // Incoming +X reflects toward +Z when the pane normal bisects -X and +Z.
                for(int y:new int[]{2,4})if(l.getBlockEntity(b.offset(0,y,1)) instanceof MirrorBlockEntity mirror){
                    int step=y==2?v/3:v%3;
                    for(int n=0;n<16;n++){
                        var normal=mirror.getPaneNormal(1f);
                        if(normal.x<-.70&&normal.z>.70)break;
                        mirror.turn(1);
                    }
                    mirror.turn(step-2);
                }
            }
            case 5 -> {
                boolean left=v>=1,right=v>=2;
                for(int y:new int[]{2,4})change(l,b.offset(0,y,2),(y==2?left:right)?Blocks.AIR:Blocks.BLUE_ICE);
            }
            case 1 -> {
                int bars=Math.max(0,v-1);
                for(int x=-3;x<=3;x++)for(int z=1;z<=2;z++)if(l.getBlockEntity(b.offset(x,2,z)) instanceof PressureTubeBlockEntity tube){
                    var a=tube.getAirHandler(null);
                    if(a!=null)a.addAir(bars*a.getVolume()-a.getAir());
                }
                for(int x=0;x<3;x++)change(l,b.offset(x*3-3,3,2),x<v?Blocks.OCHRE_FROGLIGHT:Blocks.COPPER_BLOCK);
            }
            case 2 -> {
                if(v==2&&d.getBoolean("cut"))dose(l,b,1000);
            }
            case 3 -> {
                for(int j=0;j<3;j++)change(l,b.offset((j-1)*3,2,0),(v&(1<<j))!=0?Blocks.REDSTONE_BLOCK:Blocks.AIR);
            }
            case 4,8 -> {
                for(int j=0;j<(i==4?2:1);j++){
                    int x=i==8?0:j==0?-2:2;
                    if(l.getBlockEntity(b.offset(x,3,0)) instanceof CreativeMotorBlockEntity motor)
                        motor.generatedSpeed.setValue(i==4?((j==0?v/4:v%4)+1)*(j==0?16:-16):8+v*4);
                    if(l.getBlockEntity(b.offset(x,3,1)) instanceof MechanicalBearingBlockEntity bearing&&!bearing.isRunning())bearing.assemble();
                    d.remove("spin"+j);d.remove("seen"+j);
                }
                if(i==8)for(int j=0;j<4;j++)change(l,b.offset(new int[]{-4,-3,3,4}[j],1,3),j<v?Blocks.OCHRE_FROGLIGHT:Blocks.BLACKSTONE);
            }
            case 6 -> {
                if(v==0)drain(l,b);else dose(l,b,v*1000);
                for(int j=1;j<=3;j++)for(int x:new int[]{-3,3})change(l,b.offset(x,j,2),v>=(x<0?1:2)?Blocks.CYAN_STAINED_GLASS:Blocks.PRISMARINE_BRICKS);
            }
            case 7 -> {
                if(v==0)drain(l,b);else dose(l,b,v==3?2000:1000);
                if(v>=2&&l.isEmptyBlock(b.offset(3,2,2)))change(l,b.offset(3,2,2),Blocks.WHEAT);
            }
        }
    }
    static boolean aligned(ServerLevel l,Marker m,int i,int j){
        var d=persistent(m);
        if(!(l.getBlockEntity(m.blockPosition().offset(i==8?0:j==0?-2:2,3,1)) instanceof MechanicalBearingBlockEntity rotor)
                ||!rotor.isRunning()||rotor.getSpeed()==0)return false;
        float angle=rotor.getInterpolatedAngle(1f);
        if(d.contains("angle"+j)&&Math.abs(angle-d.getFloat("angle"+j))>.05f)d.putBoolean("spin"+j,true);
        d.putFloat("angle"+j,angle);
        if(d.getBoolean("spin"+j)&&Math.abs(net.minecraft.util.Mth.wrapDegrees(angle))<=26)d.putBoolean("seen"+j,true);
        return d.getBoolean("seen"+j);
    }
    static boolean ready(ServerLevel l,Marker m,int i){
        var b=m.blockPosition();
        switch(i){
            case 0: return beam(l,b.offset(0,2,3))&&beam(l,b.offset(0,4,3));
            case 5: return beam(l,b.offset(3,2,2))&&beam(l,b.offset(3,4,2));
            case 1: return Math.abs(pressure(l,b.offset(3,2,2))-2)<.15&&Math.abs(pressure(l,b.offset(-3,2,2))-2)<.15;
            case 2: return persistent(m).getBoolean("cut")&&moving(l,b.offset(0,1,2))&&water(l,b.offset(1,1,2))>=1000;
            case 3:
                for(int x:new int[]{-3,0,3})if(!l.getBlockState(b.offset(x,2,2)).getOptionalValue(BlockStateProperties.LIT).orElse(false))return false;
                return true;
            case 4: return aligned(l,m,i,0)&aligned(l,m,i,1);
            case 6: return moving(l,b.offset(0,1,2))&&water(l,b.offset(1,1,2))>=2000;
            case 7: return water(l,b.offset(1,1,2))>=2000&&l.getBlockState(b.offset(3,1,2)).getOptionalValue(BlockStateProperties.MOISTURE).orElse(0)>0&&l.getBlockState(b.offset(3,2,2)).getOptionalValue(BlockStateProperties.AGE_7).orElse(0)==7;
            case 8: return aligned(l,m,i,0)&&persistent(m).getInt("last")==4;
            default:return false;
        }
    }
    static void update(ServerPlayer p,int i,int v,boolean confirm){
        var l=p.serverLevel();var m=place(l,i);
        if(m==null){say(p,"Chưa tìm được chỗ trống cho máy • Kiểm tra phía sau bệ");return;}
        var d=persistent(m);
        if(d.getBoolean("request"))return;
        if(!d.contains("last")||v!=d.getInt("last"))apply(l,m,i,v);
        if(confirm){
            d.putBoolean("request",true);d.putLong("start6",l.getGameTime());
            say(p,"Đang kiểm tra tín hiệu máy…");
        }
    }
    static void tick(ServerPlayer p,int i,int s){
        if(i<8&&s%10!=8||i==8&&persistent(p).getBoolean("solar5"))return;
        var l=p.serverLevel();var m=find(l,i);
        if(m==null){
            if(i==2&&p.getTags().contains("drill6")||p.tickCount%40==0&&p.blockPosition().closerThan(center(i),48))update(p,i,i==8?0:Sol.score(p,"dial").get(),false);
            return;
        }
        var b=m.blockPosition();var d=persistent(m);
        if(d.getLong("tick6")==l.getGameTime())return;
        d.putLong("tick6",l.getGameTime());
        if(i==2&&p.removeTag("drill6")&&!d.getBoolean("cut")&&!d.getBoolean("drill")){
            change(l,b.offset(-1,4,2),Blocks.PACKED_ICE);
            d.putBoolean("drill",true);d.putUUID("miner",p.getUUID());say(p,"Máy khoan đang tách lõi băng");
        }
        if(i==2&&d.getBoolean("drill")&&moving(l,b.offset(-2,4,2))&&l.isEmptyBlock(b.offset(-1,4,2))){
            d.putBoolean("cut",true);d.remove("drill");
            var miner=l.getServer().getPlayerList().getPlayer(d.getUUID("miner"));
            Sol.cmd(miner!=null&&miner.serverLevel()==l?miner:p,"execute positioned 0 171 0 run function sol:drill");
            apply(l,m,i,d.getInt("last"));
        }
        if(i==7){
            int amount=water(l,b.offset(1,1,2));var soil=b.offset(3,1,2);var crop=soil.above();
            if(amount>=1000){
                l.setBlockAndUpdate(b.offset(2,1,2),Blocks.STONE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true));
                if(!l.getBlockState(soil).is(Blocks.FARMLAND)||l.getBlockState(soil).getValue(BlockStateProperties.MOISTURE)==0)
                    l.setBlockAndUpdate(soil,Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE,7));
                if(amount>=2000&&d.getInt("last")==3){
                    int age=l.getBlockState(crop).getOptionalValue(BlockStateProperties.AGE_7).orElse(0);
                    if(age<7)l.setBlockAndUpdate(crop,Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7,age+1));
                }
            }
        }
        if(!d.getBoolean("request"))return;
        if(!ready(l,m,i)){
            if(l.getGameTime()-d.getLong("start6")>400){
                d.remove("request");
                say(p,"Máy chưa có tín hiệu • Chạm lại bệ khi máy chạy");
                if(i==8)persistent(p).remove("sunIndex");
            }
            return;
        }
        d.remove("request");
        l.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,b.getX()+.5,b.getY()+3,b.getZ()+3,50,2,1,.5,.04);
        for(var q:l.players())if(Courts.enrolled(q,i)&&Courts.inCourt(q,i)&&stage(q)==s){
            if(i==8){
                persistent(q).putBoolean("solar5",true);persistent(q).putInt(Trial5.key(8),15);
                say(q,"Thiên bàn đã khớp • Đến trụ phía bắc");
            }else if(q.isAlive())Sol.cmd(q,"execute positioned "+Courts.x(i)+" "+(Courts.ground(i)-1)+" 0 run function sol:main6/grant"+i);
            else Sol.score(q,"td").set(s+1);
        }
        System.out.println("SOL6 VERIFIED "+i+" "+b);
    }
}
