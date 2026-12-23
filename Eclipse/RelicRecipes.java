package sol;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;

public final class RelicRecipes {
    private static final Map<ResourceLocation,Integer> recipes=new LinkedHashMap<>();
    static {
        String[] races={"human","avian","dwarf","frost","stone","tide","elf","demon","dragon"};
        for(int i=0;i<races.length;i++)for(int tier=1;tier<=3;tier++){
            recipes.put(ResourceLocation.parse("solrpg:relic_"+races[i]+"_"+tier),i+1);
            if(tier>1)recipes.put(ResourceLocation.parse("solrpg:upg_"+races[i]+"_t"+tier),i+1);
        }
    }
    static boolean stage(int tier,int td,int level){
        return switch(tier){
            case 1 -> true;
            case 2 -> td>=30&&level>=15;
            case 3 -> td>=60&&level>=28;
            default -> false;
        };
    }
    // A player may already have combined C2 into C3 before opening K.
    static boolean hasProof(Inventory inv,int race,int tier){
        return inv.countItem(SolItems.relicItem(race,tier))>0 ||
            tier==2&&inv.countItem(SolItems.relicItem(race,3))>0;
    }
    public static boolean managed(ResourceLocation id){return recipes.containsKey(id);}
    public static boolean allowed(ServerPlayer p,ResourceLocation id){
        Integer race=recipes.get(id);
        return race==null||Sol.ready(p)&&Sol.score(p,"race").get()==race;
    }
    static void sync(ServerPlayer p,int race){
        var book=p.getRecipeBook();
        for(var entry:recipes.entrySet()){
            var id=entry.getKey();
            boolean unlocked=race==entry.getValue();
            if(book.contains(id)==unlocked)continue;
            p.server.getRecipeManager().byKey(id).ifPresent(recipe->{
                if(unlocked)p.awardRecipes(List.of(recipe));
                else p.resetRecipes(List.of(recipe));
            });
        }
    }
}
