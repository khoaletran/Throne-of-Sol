package sol;

import java.io.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** V5 root walk starts at Y89. The hollow, 116 blocks above it, stays in the Overworld. */
final class EarthTree {
    static final int FLOOR=205;
    record Part(int cx,int cz,byte[] bytes){}
    record Plan(BlockState[] palette,String[] loot,Part[] chunks){}
    private static Plan plan;
    static void reset(){plan=null;}
    static boolean active(){
        return WorldRules.server!=null&&Routes.world(7,"tree5").get()==1;
    }
    static boolean heart(double x,double y,double z){
        return y>=201&&y<=240&&Math.hypot(x-1600.5,z+106.5)<=24;
    }
    static boolean protectedTree(BlockPos p){
        int x=p.getX()-1600,z=p.getZ()+107;
        return Math.abs(x)<=246&&z>=-223&&z<=238&&p.getY()>=71&&p.getY()<=307
            && (x*x+z*z<85*85||p.getY()>=125||Math.abs(x)<=6&&z<=218&&z>=55)&&active();
    }
    private static Plan read() throws IOException{
        var raw=EarthTree.class.getResourceAsStream("/data/solrpg/architecture/earth5.bin");
        if(raw==null)throw new IOException("Missing /data/solrpg/architecture/earth5.bin");
        try(var in=new DataInputStream(new BufferedInputStream(raw))){
            if(in.readInt()!=0x45563531)throw new IOException("Invalid V5 tree");
            var palette=new BlockState[in.readInt()+2];
            var loot=new String[palette.length];
            palette[1]=Blocks.AIR.defaultBlockState();
            for(int i=2;i<palette.length;i++){
                String id=in.readUTF();
                if(id.startsWith("chest_")){loot[i]=id.substring(6);id="chest";}
                var key=ResourceLocation.withDefaultNamespace(id);
                if(!BuiltInRegistries.BLOCK.containsKey(key))throw new IOException(id);
                var state=BuiltInRegistries.BLOCK.get(key).defaultBlockState();
                if(state.getBlock() instanceof LeavesBlock)state=state.setValue(LeavesBlock.PERSISTENT,true);
                palette[i]=state;
            }
            var chunks=new Part[in.readInt()];
            for(int k=0;k<chunks.length;k++)chunks[k]=new Part(in.readInt(),in.readInt(),in.readNBytes(in.readInt()));
            return new Plan(palette,loot,chunks);
        }
    }
    private static void place(ServerLevel level,Part part) throws IOException{
        byte[] raw;
        try(var stream=new GZIPInputStream(new ByteArrayInputStream(part.bytes))){raw=stream.readAllBytes();}
        if(raw.length!=256*237)throw new IOException("Invalid tree column");
        var chunk=level.getChunk(part.cx,part.cz);
        var pos=new BlockPos.MutableBlockPos();
        for(int column=0;column<256;column++){
            int x=part.cx*16+column/16,z=part.cz*16+column%16;
            for(int h=0;h<237;h++){
                int index=raw[column*237+h]&255;
                if(index==0)continue;
                pos.set(x,71+h,z);
                var before=chunk.getBlockState(pos);
                var state=plan.palette[index];
                if(before==state||before.hasBlockEntity()||before.is(Blocks.BEDROCK))continue;
                chunk.setBlockState(pos,state,false);
                level.getChunkSource().blockChanged(pos);
                if(plan.loot[index]!=null&&level.getBlockEntity(pos) instanceof ChestBlockEntity chest){
                    chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.parse("solhab:cache/7/"+plan.loot[index])));
                    chest.setChanged();
                }
            }
        }
        Routes.clearNaturalDrops(level,new net.minecraft.world.phys.AABB(part.cx*16,68,part.cz*16,part.cx*16+16,310,part.cz*16+16));
    }
    private static void command(ServerLevel l,String line){
        var s=l.getServer();
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withLevel(l).withSuppressedOutput(),line);
    }
    private static void spawn(ServerLevel l,String type,String tag,int x,int y,int z,String extra){
        var p=(1600+x+.5)+" "+(y+(type.equals("text_display")?1.65:0))+" "+(z+.5);
        command(l,"execute positioned "+p+" unless entity @e[tag="+tag+",distance=..1] run summon "+type+" ~ ~ ~ {Tags:[\""+tag+"\"]"+extra+"}");
    }
    private static void station(ServerLevel l,String key,String name,int x,int y,int z){
        spawn(l,"interaction",key,x,y,z,",width:1.5f,height:1.6f,response:1b,Invulnerable:1b");
        spawn(l,"text_display","label_"+key,x,y,z,",alignment:\"center\",billboard:\"center\",text:'{\"text\":\""+name+"\",\"color\":\"gold\"}'");
    }
    private static void finish(ServerLevel l){
        station(l,"s7_0","Sổ • I",-2,89,-18);
        station(l,"s7_1","Bia • II",0,150,-51);
        station(l,"s7_2","Giếng • III",0,FLOOR,-63);
        station(l,"s7_3","Thư phụ",-20,FLOOR,-79);
        station(l,"relic7","Di vật • Thánh đường Mộc Tâm",20,FLOOR,-79);
        station(l,"retry7","Gọi chủ nhân Đại Thụ",-2,FLOOR,-85);
        spawn(l,"marker","court7",0,FLOOR,-107,"");
        spawn(l,"marker","port7",0,89,7,"");
        for(int z:new int[]{5,-90,-107})command(l,"forceload add 1600 "+z);
        command(l,"scoreboard players set #p7 bell 0");
        Routes.world(7,"tree5").set(1);
        WorldRules.score("#p7").set(1);
        System.out.println("PREP Earth V5 ready");
    }
    static boolean build(ServerPlayer p,ServerLevel l,int batch,int part){
        var progress=Routes.world(7,"treePart");
        int k=progress.get();
        // Never splice the tree into a partially built legacy arena.
        if(k==0&&(batch!=0||part!=0))return false;
        try{
            if(plan==null)plan=read();
            if(k<plan.chunks.length){
                var tile=plan.chunks[k];
                int x=(tile.cx>>2)<<6,z=(tile.cz>>2)<<6;
                if(!Sites.range(l,x,z,x+63,z+63))return true;
                place(l,tile);
                progress.set(++k);
                if(k==plan.chunks.length||plan.chunks[k].cx>>2!=tile.cx>>2||plan.chunks[k].cz>>2!=tile.cz>>2)
                    Sites.clearTickets();
                if(k%40==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("solrpg.chat.great_tree_pct", (100*k/plan.chunks.length)),true);
            }else if(Sites.range(l,1568,-112,1631,15)){
                finish(l);
                Sites.clearTickets();
                reset();
            }
            return true;
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
}
