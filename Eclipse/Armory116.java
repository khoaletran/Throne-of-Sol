package sol;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;

public final class Armory116 {
    public enum Kind { NONE, LIGHT, SWORD, LONG, HEAVY, SPEAR, KATANA, FIST }
    public static Kind kind(LivingEntity player,String category){
        var stack=player.getMainHandItem();
        if(stack.isEmpty()||stack.getItem() instanceof ShieldItem||stack.getItem() instanceof ProjectileWeaponItem)return Kind.NONE;
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(id.getNamespace().equals("minecraft"))return Kind.NONE;
        String k=id.getPath();
        if(id.getNamespace().equals("epicfight")&&k.equals("glove")||
           id.getNamespace().equals("cataclysm")&&java.util.Set.of("gauntlet_of_guard","gauntlet_of_bulwark","gauntlet_of_maelstrom","chitin_claw","tidal_claws").contains(k))return Kind.FIST;
        if(k.matches(".*(shield|bow|crossbow|pickaxe|hoe|shovel|helmet|handle|scabbard|arrow|quiver|sheathed).*"))return Kind.NONE;
        String name=category.toLowerCase(java.util.Locale.ROOT)+"_"+k;
        if(name.matches(".*(dagger|knife|stiletto|sai_|twinblade).*"))return Kind.LIGHT;
        if(name.matches(".*(naginata|spear|glaive|polearm|halberd|pike|lance|trident|pitchfork|partisan|guisarme|ronka|ranseur).*"))return Kind.SPEAR;
        if(name.matches(".*(katana|uchigatana|nodachi|tachi).*"))return Kind.KATANA;
        if(name.matches(".*(greataxe|great_axe|hammer|greatsword|great_sword|maul|mace|battleaxe|battle_axe|club|claymore|zweihander|scythe|flail|sledge|axe).*"))return Kind.HEAVY;
        if(name.matches(".*(longsword|long_sword|bastard|flamberge|two_handed).*"))return Kind.LONG;
        if(stack.getItem() instanceof SwordItem||stack.is(net.minecraft.tags.ItemTags.SWORDS)
            ||name.matches(".*(sword|blade|rapier|falchion|sabre|saber|cutlass|scimitar|shamshir|khopesh|wakizashi).*"))return Kind.SWORD;
        return Kind.NONE;
    }
}
