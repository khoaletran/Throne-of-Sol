package sol;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import java.util.*;
import java.nio.file.*;
public class ExportArena {
 static ListTag xyz(int x,int y,int z){
  var a=new ListTag();for(int v:new int[]{x,y,z})a.add(IntTag.valueOf(v));return a;
 }
 public static void main(String[] args)throws Exception{
  net.minecraft.SharedConstants.tryDetectVersion();
  net.minecraft.server.Bootstrap.bootStrap();
  var draw=new ArenaDraw();draw.draw(null,BlockPos.ZERO);
  var palette=new ListTag();var blocks=new ListTag();var root=new CompoundTag();
  var ids=new LinkedHashMap<Object,Integer>();
  var finalBlocks=new LinkedHashMap<BlockPos,ArenaPlan.Step>();
  for(var s:draw.steps)if(s.mode()==0)finalBlocks.put(s.pos(),s);
  for(var s:finalBlocks.values()){
   var pos=s.pos().offset(22,16,22);
   if(pos.getX()<0||pos.getX()>44||pos.getY()<0||pos.getY()>47||pos.getZ()<0||pos.getZ()>44)throw new IllegalStateException(pos.toString());
   int id=ids.computeIfAbsent(s.block(),key->{palette.add(NbtUtils.writeBlockState(s.block()));return palette.size()-1;});
   var b=new CompoundTag();b.putInt("state",id);b.put("pos",xyz(pos.getX(),pos.getY(),pos.getZ()));blocks.add(b);
  }
  var foundation=new ArrayList<Integer>();
  for(var s:draw.steps)if(s.mode()!=0){
   int id=ids.computeIfAbsent(s.block(),key->{palette.add(NbtUtils.writeBlockState(s.block()));return palette.size()-1;});
   foundation.addAll(List.of(s.pos().getX(),s.pos().getY(),s.pos().getZ(),id,s.mode()));
  }
  root.putIntArray("sol_foundation",foundation);
  root.put("size",xyz(45,48,45));root.put("blocks",blocks);root.put("palette",palette);root.put("entities",new ListTag());root.putInt("DataVersion",3955);
  NbtIo.writeCompressed(root,Path.of(args[0]));
  System.out.println("Kael template: "+blocks.size()+" cells, "+palette.size()+" states");
  System.exit(0);
 }
}
