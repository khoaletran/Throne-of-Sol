package sol.magic;

import java.util.HashMap;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

/** One damage budget per cast and target, including delayed pulses. Slots here are one-based. */
final class MagicDamage {
    private static final float[] BASE={0,8,13,18,27,46};
    private final HashMap<UUID,Float> spent=new HashMap<>();
    private final float charge=ChargeSystem.factor();
    private static final TagKey<net.minecraft.world.entity.EntityType<?>> BOSSES=
        TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.parse("c:bosses"));
    static boolean boss(LivingEntity e){
        return !(e instanceof Player)&&(e.getType().is(BOSSES)||e.getMaxHealth()>=100||
            e instanceof net.minecraft.world.entity.boss.wither.WitherBoss||
            e instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon||
            e.getTags().stream().anyMatch(t->t.contains("boss")||t.matches("(court|king|seal)[0-9]+")));
    }
    static float cap(LivingEntity e, float amount) { return cap(e, amount, 1, 8f); }
    static float cap(LivingEntity e, float amount, int slot, float baseDmg) {
        if (!boss(e)) return amount;
        float pct = switch (slot) {
            case 1 -> 0.06f;
            case 2 -> 0.09f;
            case 3 -> 0.12f;
            case 4 -> 0.17f;
            case 5 -> baseDmg > 75f ? 0.38f : baseDmg > 45f ? 0.27f : 0.20f;
            default -> 0.10f;
        };
        return Math.min(amount, e.getMaxHealth() * pct);
    }
    static boolean hit(ServerPlayer p, LivingEntity e, float amount) {
        int slot = Math.clamp(SolPlayerMagic.selected(p) + 1, 1, 5);
        return hit(p, e, amount, slot);
    }
    static boolean hit(ServerPlayer p, LivingEntity e, float amount, int slot) {
        float base = baseDamage(p, slot);
        e.invulnerableTime = 0;
        return e.hurt(p.damageSources().indirectMagic(p, p), cap(e, amount, slot, base));
    }
    static float baseDamage(ServerPlayer p, int slot) {
        if (slot < 1 || slot > 5) return 8f;
        var ps = SolMagicRegistry.power(SolPlayerMagic.getPowerId(p));
        if (ps != null && (slot - 1) < ps.skills().size()) {
            return ps.skills().get(slot - 1).baseDamage();
        }
        return BASE[slot];
    }
    static float skillBase(ServerPlayer p, int slot) { return baseDamage(p, slot); }
    boolean pulse(ServerPlayer p,LivingEntity e,int slot,float fraction){
        float base=baseDamage(p,slot);
        float total=base*charge*SolPlayerMagic.abilityPower(p,slot-1);
        float used=spent.getOrDefault(e.getUUID(),0f);
        float dmg=Math.min(total*fraction,cap(e,total,slot,base)-used);
        if(dmg<=0||!hit(p,e,dmg,slot))return false;
        spent.put(e.getUUID(),used+dmg);
        return true;
    }
}
