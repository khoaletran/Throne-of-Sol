package solhab;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.ScoreHolder;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("solhab")
public final class Habitats {
    static final List<String> worlds=List.of("sol:thuy","sol:kim","sol:hoa","sol:moc","sol:tho","sol:bang","sol:hai","minecraft:overworld");
    static final int[] heights={80,96,171,86,162,92,96,88};
    static final Block[] trim={Blocks.CUT_COPPER,Blocks.OXIDIZED_CUT_COPPER,Blocks.RED_TERRACOTTA,Blocks.DEEPSLATE_TILES,Blocks.PURPUR_BLOCK,Blocks.PACKED_ICE,Blocks.DARK_PRISMARINE,Blocks.DARK_OAK_PLANKS};
    static final Block[] pillar={Blocks.POLISHED_BASALT,Blocks.TUFF_BRICKS,Blocks.CUT_RED_SANDSTONE,Blocks.POLISHED_DEEPSLATE,Blocks.SMOOTH_SANDSTONE,Blocks.CALCITE,Blocks.PRISMARINE_BRICKS,Blocks.OAK_LOG};
    static final Set<Entity> pending=new HashSet<>();
    static int gallery(ServerLevel l){
        var id=l.dimension().location().toString();
        return id.length()==8&&id.startsWith("sol:arc")&&id.charAt(7)>='0'&&id.charAt(7)<='8'?id.charAt(7)-'0':-1;
    }
    static int planet(ServerLevel l){
        int i=gallery(l);
        if(l.dimension().location().toString().equals("sol:nhat"))return 8;
        return i>=0?i:worlds.indexOf(l.dimension().location().toString());
    }
    static int ox(int i){return i==7?1600:0;}
    static CompoundTag data(Entity e){return ((IEntityExtension)e).getPersistentData();}
    static int score(ServerLevel l,String key){
        var board=l.getServer().getScoreboard();var objective=board.getObjective("td");
        if(objective==null)return 0;
        var n=board.getPlayerScoreInfo(ScoreHolder.forNameOnly(key),objective);
        return n==null?0:n.value();
    }
    static ResourceLocation key(String path){return ResourceLocation.fromNamespaceAndPath("solhab",path);}
    public Habitats(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener(Habitats::join);
        bus.addListener(Habitats::tick);
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->pending.clear());
        Wildlife.install();
    }
    // Only react to the original creation event. Loading an old settlement must never rebuild it.
    static void join(EntityJoinLevelEvent event){
        var e=event.getEntity();
        if(!(e.level() instanceof ServerLevel l)||(!(e instanceof Marker)&&!e.getTags().contains("tr_guard")))return;
        int i=planet(l);if(i<0)return;
        if(e.getTags().contains("solhab_pending")){pending.add(e);return;}
        if(event.loadedFromDisk()||e.getTags().contains("solhab_done"))return;
        boolean village=e.getTags().contains("tr_guard")&&e.getTags().contains("astra_npc");
        if(i==8){if(village||!e.getTags().contains("sunhub"))return;}
        else if(!village&&(!(e instanceof Marker)||!e.getTags().contains("port"+i)||
            !e.blockPosition().equals(new BlockPos(ox(i),heights[i]+1,7))))return;
        if(village)data(e).putLong("solhabTown",e.blockPosition().west(2).asLong());
        e.addTag("solhab_pending");pending.add(e);
    }
    static void tick(ServerTickEvent.Post event){
        for(var it=pending.iterator();it.hasNext();){
            Entity e=it.next();
            if(e.isRemoved()){it.remove();continue;}
            ServerLevel l=(ServerLevel)e.level();int i=planet(l);
            if(i<0){it.remove();continue;}
            boolean village=data(e).contains("solhabTown");
            if(!village&&score(l,"#p"+i)!=1)continue;
            it.remove();e.removeTag("solhab_pending");e.addTag("solhab_done");
            if(village)town(l,BlockPos.of(data(e).getLong("solhabTown")),i);
            else Treasure.place(l,new BlockPos(ox(i),i==8?80:heights[i],0),i);
        }
        Wildlife.tick(event.getServer());
    }
    static boolean chest(ServerLevel l,BlockPos p,int i,String kind,Direction face){
        if(!l.getBlockState(p).isAir()||!l.getBlockState(p.above()).isAir()||
            !l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP))return false;
        for(Direction d:Direction.Plane.HORIZONTAL)if(l.getBlockState(p.relative(d)).is(Blocks.CHEST))return false;
        if(!l.setBlockAndUpdate(p,Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,face)))return false;
        if(!(l.getBlockEntity(p) instanceof ChestBlockEntity be))return false;
        be.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,key("cache/"+i+"/"+kind)),l.getSeed()^p.asLong());
        be.setChanged();return true;
    }
    static void town(ServerLevel l,BlockPos b,int i){
        // Confirm original job sites before changing any roofs. Keep beds, doors and villagers.
        if(!l.getBlockState(b.offset(5,0,-4)).is(Blocks.COMPOSTER)||
           !l.getBlockState(b.offset(-3,0,4)).is(Blocks.BREWING_STAND)||
           !l.getBlockState(b.offset(5,0,4)).is(Blocks.CARTOGRAPHY_TABLE))return;
        Random rng=new Random(l.getSeed()^b.asLong()^i);
        int count=0;
        for(int j=0;j<4;j++){
            int s=j<2?-1:1;
            var h=b.offset(j%2==0?-4:4,0,s*4);
            if(chest(l,h.offset(1,0,s),i,"supply",Direction.fromDelta(0,0,-s)))count++;
            // An: workshop chimney. Lâm: open greenhouse. Minh: vaulted shrine. Vy: chart terrace.
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
                int y=switch(j){case 0->4+(x+2)/2;case 1->4+(z+2)/3;case 2->6-Math.abs(x);default->4;};
                for(int k=4;k<=6;k++){
                    Block m=k==y?(j==1&&x%2==0?Blocks.GLASS:trim[i]):k<y&&
                        (Math.abs(z)==2||Math.abs(x)==2)?pillar[i]:Blocks.AIR;
                    if(j==0&&x==-1&&z==-1)m=Blocks.BRICKS;
                    if(j==3&&k==5&&Math.abs(x)==2&&Math.abs(z)==2)m=pillar[i];
                    if(j==2&&k==5&&x==0&&z==0)m=trim[i];
                    l.setBlock(h.offset(x,k,z),m.defaultBlockState(),2);
                }
            }
            // Keep the hanging lamp supported and leave the 3x3 walking space clear.
            l.setBlockAndUpdate(h.above(4),trim[i].defaultBlockState());
            if(j==1)for(int s1:new int[]{-1,1})l.setBlockAndUpdate(h.offset(2*s1,2,0),Blocks.LIME_STAINED_GLASS.defaultBlockState());
            if(j==3)l.setBlockAndUpdate(h.above(5),Blocks.LODESTONE.defaultBlockState());
            for(int u=-1;u<=1;u++){
                if(j==1)for(int side:new int[]{-2,2})for(int y=1;y<=3;y++)
                    l.setBlockAndUpdate(h.offset(side,y,u),Blocks.LIME_STAINED_GLASS.defaultBlockState());
                if(j==0||j==2)l.setBlockAndUpdate(h.offset(u,3,-3*s),
                    (j==0?trim[i]:Blocks.SMOOTH_STONE_SLAB).defaultBlockState());
                if(j==3)for(int y=1;y<=2;y++)l.setBlockAndUpdate(h.offset(u,y,s*2),Blocks.GLASS.defaultBlockState());
            }
        }
        ArrayList<Integer> types=new ArrayList<>(List.of(0,1,2,3,4,5));
        Collections.shuffle(types,rng);
        int made=0;
        for(int dz:new int[]{-15,15})for(int dx:new int[]{0,-15,15}){
            BlockPos center=b.offset(dx,-1,dz);
            int v=rng.nextInt(2);
            if(!survey(l,center,dx,dz)){
                center=center.above();
                if(!survey(l,center,dx,dz))continue;
            }
            var tmpl=l.getStructureManager().get(key("lot_"+i+"_"+types.get(made)+"_"+v));
            if(tmpl.isEmpty())continue;
            BlockPos start=center.offset(-6,0,-6);
            if(!tmpl.get().placeInWorld(l,start,start,new StructurePlaceSettings().setIgnoreEntities(true),l.random,2))continue;
            for(int x=-5;x<=5;x+=5)for(int z=-5;z<=5;z+=5){
                BlockPos p=center.offset(x,0,z);
                if(!l.getBlockState(p).isAir())foot(l,p,pillar[i]);
            }
            // Side lots connect to the central street. Keep the existing ladders at +/-7.
            for(int x=Math.min(0,dx)-1;x<=Math.max(0,dx)+1;x++){
                var q=new BlockPos(b.getX()+x,center.getY(),b.getZ()+Integer.signum(dz)*8);
                if(l.getBlockState(q).isAir()){
                    l.setBlockAndUpdate(q,trim[i].defaultBlockState());
                    if(x%5==0)foot(l,q,pillar[i]);
                }
            }
            int type=types.get(made);
            int wanted=new int[]{1,2,3,2,4,2}[type];
            String table=new String[]{"home","workshop","workshop","market","store","study"}[type];
            int side=v==0?1:-1;
            int added=0;
            for(int z:new int[]{-3,3,0,-1,1,4,-4})for(int x:new int[]{side,-side}){
                if(added>=wanted)break;
                var at=center.offset(x,1,z);
                if(Treasure.stand(l,center.offset(0,1,z))&&chest(l,at,i,table,x>0?Direction.WEST:Direction.EAST))added++;
            }
            count+=added;
            Wildlife.resident(l,center.above(),i,type);
            made++;
        }
        System.out.println("SOLHAB town="+i+" caches="+count+" lots="+made+" at="+b);
    }
    static void foot(ServerLevel l,BlockPos p,Block block){
        for(int n=1;n<=16;n++){
            BlockPos q=p.below(n);
            if(!l.getBlockState(q).isAir())break;
            l.setBlock(q,block.defaultBlockState(),2);
        }
    }
    static boolean survey(ServerLevel l,BlockPos c,int dx,int dz){
        if(c.getY()+17>=l.getMaxBuildHeight()||c.getY()-17<l.getMinBuildHeight())return false;
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
            var p=c.offset(x,0,z);
            if(!l.getWorldBorder().isWithinBounds(p))return false;
            // Town preparation already selected a pristine chunk. Do not extend into settled land.
            var chunk=l.getChunkAt(p);
            if(chunk.getInhabitedTime()>100)return false;
            int depth=0;
            while(depth<=15&&l.getBlockState(p.below(depth)).isAir())depth++;
            if(depth>15||!l.getFluidState(p.below(depth)).isEmpty()||
                !l.getBlockState(p.below(depth)).isFaceSturdy(l,p.below(depth),Direction.UP))return false;
            for(int y=0;y<=16;y++){
                var state=l.getBlockState(p.above(y));
                if(y==0&&!state.hasBlockEntity()&&(state.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                    ||state.is(net.minecraft.tags.BlockTags.DIRT)||state.is(Blocks.SAND)||state.is(Blocks.RED_SAND)
                    ||state.is(Blocks.PACKED_ICE)||state.is(Blocks.SNOW_BLOCK)||state.is(Blocks.BASALT)))continue;
                if(!state.isAir())return false;
            }
        }
        for(int x=Math.min(0,dx)-1;x<=Math.max(0,dx)+1;x++){
            var q=c.offset(x-dx,0,-Integer.signum(dz)*7);
            if(!l.getBlockState(q.above()).isAir()||!l.getBlockState(q.above(2)).isAir()||
                !l.getFluidState(q).isEmpty())return false;
        }
        return true;
    }
}
