package sol;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;

public final class StoryMail {
    static final String[] PLANETS={"mercury","venus","mars","jupiter","saturn","uranus","neptune","earth"};
    private static final String KEY="solStoryMail";
    public static boolean story(ItemStack stack){
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("solrpg");
    }
    static CompoundTag inbox(ServerPlayer p){
        var data=Conquest.persistent(p);
        if(!data.contains("PlayerPersisted"))data.put("PlayerPersisted",new CompoundTag());
        return data.getCompound("PlayerPersisted");
    }
    public static void hold(ServerPlayer p,ItemStack stack){
        if(stack.isEmpty())return;
        var tag=inbox(p);
        var list=tag.getList(KEY,Tag.TAG_COMPOUND);
        String path=BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if(path.startsWith("key_")||path.startsWith("seal_")||path.startsWith("planet_seal_")||path.startsWith("medal_"))
            for(var t:list)if(ItemStack.parseOptional(p.registryAccess(),(CompoundTag)t).is(stack.getItem()))return;
        list.add(stack.save(p.registryAccess()));
        tag.put(KEY,list);
        p.sendSystemMessage(Component.literal("§eTúi đầy. Hãy chừa một ô để nhận ").append(stack.getHoverName()));
    }
    // World-local, operator-supplied UUID -> chapter. No names or grants shipped in the mod.
    static final java.util.Map<ServerPlayer,Integer> recovery=new java.util.WeakHashMap<>();
    static int readRecovery(ServerPlayer p){
        var file=p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .resolve("serverconfig/sol-key-recovery.properties");
        if(!java.nio.file.Files.isRegularFile(file))return -1;
        var cfg=new java.util.Properties();
        try(var in=java.nio.file.Files.newBufferedReader(file)){
            cfg.load(in);
            return Integer.parseInt(cfg.getProperty(p.getStringUUID(),"-1"));
        }catch(java.io.IOException|IllegalArgumentException ex){
            System.err.println("Sol key recovery: "+ex);return -1;
        }
    }
    static boolean recover(ServerPlayer p,int stage){
        int chapter=recovery.computeIfAbsent(p,StoryMail::readRecovery);
        if(chapter<0||chapter>=8||stage!=chapter*10+2)return false;
        var tag=inbox(p);
        String key="solRecoveredKey"+chapter;
        if(tag.getBoolean(key))return false;
        Sol.cmd(p,"advancement grant @s only sol:q"+(stage+1));
        Sol.cmd(p,"advancement grant @s only sol:q"+(stage+2));
        Sol.cmd(p,"function sol:key"+chapter);
        Sol.score(p,"td").set(stage+2);
        Sol.score(p,"nav").set(0);
        tag.putBoolean(key,true);
        p.sendSystemMessage(Component.literal("§6Đã cấp bù chìa. Về Tu Viện, cầm chìa và chạm ổ khóa để tự mở cổng."));
        return true;
    }
    private static final java.util.Set<ServerPlayer> checked=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    static void replacements(ServerPlayer p){
        if(!checked.add(p)||inbox(p).getBoolean("solArtifacts13"))return;
        var file=p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .resolve("serverconfig/sol-artifacts.properties");
        if(!java.nio.file.Files.isRegularFile(file))return;
        var cfg=new java.util.Properties();
        try(var in=java.nio.file.Files.newBufferedReader(file)){
            cfg.load(in);
            String line=cfg.getProperty(p.getStringUUID());
            if(line==null)return;
            var entries=new java.util.ArrayList<ItemStack>();
            for(String id:line.split(",")){
                var key=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("artifacts",id.trim());
                if(!BuiltInRegistries.ITEM.containsKey(key))return;
                entries.add(new ItemStack(BuiltInRegistries.ITEM.get(key)));
            }
            for(var stack:entries){
                p.getInventory().add(stack);
                if(!stack.isEmpty())hold(p,stack);
            }
            inbox(p).putBoolean("solArtifacts13",true);
            p.inventoryMenu.broadcastChanges();
            p.sendSystemMessage(Component.literal("§6Đã cấp bù "+entries.size()+" món Artifacts thay cho Relics."));
        }catch(java.io.IOException|IllegalArgumentException ex){System.err.println("Artifacts migration: "+ex);}
    }
    static void deliver(ServerPlayer p){
        var tag=inbox(p);
        if(!tag.contains(KEY)||p.getInventory().getFreeSlot()<0)return;
        var list=tag.getList(KEY,Tag.TAG_COMPOUND);
        if(list.isEmpty()){tag.remove(KEY);return;}
        var stack=ItemStack.parseOptional(p.registryAccess(),list.getCompound(0));
        if(stack.isEmpty())return;
        var name=stack.getHoverName();
        p.getInventory().add(stack);
        if(stack.isEmpty()){
            list.remove(0);
            p.sendSystemMessage(Component.literal("§aĐã nhận ").append(name));
        }else list.set(0,stack.save(p.registryAccess()));
        if(list.isEmpty())tag.remove(KEY);
        p.inventoryMenu.broadcastChanges();
    }
}
