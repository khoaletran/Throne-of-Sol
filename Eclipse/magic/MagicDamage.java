package sol.magic;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

/** One damage budget per cast and target, including delayed pulses. Slots here are one-based. */
public final class MagicDamage {
    private static final float[] BASE={0,8,13,18,27,46};
    private final HashMap<UUID,Float> spent=new HashMap<>();
    private final float charge=ChargeSystem.factor();
    private static final TagKey<net.minecraft.world.entity.EntityType<?>> BOSSES=
        TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.parse("c:bosses"));
    // Parts are not LivingEntities. Select the parent once, but intersect each actual box.
    static List<LivingEntity> targets(Level level,AABB area){
        return targets(level,area,e->!e.isSpectator());
    }

    static List<LivingEntity> targets(Level level,AABB area,Predicate<LivingEntity> accept){
        var out=level.getEntitiesOfClass(LivingEntity.class,area,accept);
        for(var part:((ILevelExtension)(Object)level).getPartEntities()){
            if(part.isRemoved() || !part.getBoundingBox().intersects(area))continue;
            if(part.getParent() instanceof LivingEntity owner && owner.isAlive() && !out.contains(owner) && accept.test(owner))out.add(owner);
        }
        return out;
    }

    static List<AABB> boxes(LivingEntity target){
        var ext=(IEntityExtension)(Object)target;
        var parts=ext.isMultipartEntity()?ext.getParts():null;
        if(parts==null || parts.length==0)return List.of(target.getBoundingBox());
        var result=new ArrayList<AABB>(parts.length+1);
        result.add(target.getBoundingBox());
        for(var part:parts)if(part!=null && !part.isRemoved() && part.getParent()==target)result.add(part.getBoundingBox());
        return result;
    }

    static Vec3 contact(LivingEntity target,Vec3 start,Vec3 end,double width){
        Vec3 best=null;
        for(var raw:boxes(target)){
            var box=raw.inflate(width);
            if(box.contains(start))return start;
            var point=box.clip(start,end).orElse(null);
            if(point!=null && (best==null || point.distanceToSqr(start)<best.distanceToSqr(start)))best=point;
        }
        return best;
    }

    static AABB nearest(LivingEntity target,Vec3 point){
        AABB best=target.getBoundingBox();
        for(var b:boxes(target))if(b.distanceToSqr(point)<best.distanceToSqr(point))best=b;
        return best;
    }

    static double horizontalSq(LivingEntity target,Vec3 point){
        double best=Double.POSITIVE_INFINITY;
        for(var b:boxes(target)){
            double x=Math.clamp(point.x,b.minX,b.maxX)-point.x,z=Math.clamp(point.z,b.minZ,b.maxZ)-point.z;
            best=Math.min(best,x*x+z*z);
        }
        return best;
    }

    static Vec3 cone(LivingEntity target,Vec3 from,Vec3 dir,double range,double cosine){
        Vec3 end=from.add(dir.scale(range));
        for(var box:boxes(target)){
            Vec3 delta=box.getCenter().subtract(from);
            if(box.contains(from) || box.clip(from,end).isPresent())return dir;
            if(delta.lengthSqr()<=range*range && delta.normalize().dot(dir)>=cosine)return delta.normalize();
            Vec3 axis=from.add(dir.scale(Math.clamp(delta.dot(dir),0,range)));
            Vec3 edge=new Vec3(Math.clamp(axis.x,box.minX,box.maxX),Math.clamp(axis.y,box.minY,box.maxY),Math.clamp(axis.z,box.minZ,box.maxZ)).subtract(from);
            if(edge.lengthSqr()<=range*range && edge.normalize().dot(dir)>=cosine)return edge.normalize();
        }
        return null;
    }

    private static final ResourceLocation SEA_SERPENT=ResourceLocation.parse("iceandfire:sea_serpent");
    static boolean aggressive(LivingEntity e){
        if(e instanceof net.minecraft.world.entity.OwnableEntity pet&&pet.getOwnerUUID()!=null)return false;
        return !e.getTags().contains("astra_npc") && (hostile(e)||nativeBoss(e)||e.getTags().contains("sol_chief")||
            e.getTags().stream().anyMatch(t->t.matches("(keeper|keyboss|warden)[0-8]")));
    }
    public static boolean hostile(LivingEntity e){
        return e instanceof net.minecraft.world.entity.monster.Enemy ||
            e.getType().getCategory()==net.minecraft.world.entity.MobCategory.MONSTER ||
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).equals(SEA_SERPENT);
    }

    public static boolean trainingAnimal(LivingEntity e){
        return e instanceof net.minecraft.world.entity.animal.Animal && !e.isBaby()
            && !(e instanceof net.minecraft.world.entity.OwnableEntity own && own.getOwnerUUID()!=null)
            && !e.getTags().contains("sol_trainer");
    }
    public static boolean nativeBoss(LivingEntity e){
        return e.getType().is(BOSSES)||e instanceof net.minecraft.world.entity.boss.wither.WitherBoss||
            e instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon;
    }
    static boolean boss(LivingEntity e){
        return !(e instanceof Player)&&(nativeBoss(e)||e.getMaxHealth()>=100||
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
            case 5 -> Math.clamp(0.18f + (baseDmg - 35f) * 0.0025f, 0.18f, 0.34f);
            default -> 0.10f;
        };
        return Math.min(amount, e.getMaxHealth() * pct);
    }
    static void passive(Runnable action){action.run();}
    static boolean hit(ServerPlayer p, LivingEntity e, float amount) {
        int slot = Math.clamp(SolPlayerMagic.selected(p) + 1, 1, 5);
        return hit(p, e, amount, slot);
    }
    public static boolean isAlly(ServerPlayer caster, net.minecraft.world.entity.Entity e) {
        if (caster == null || e == null) return false;
        if (e == caster || e.getUUID().equals(caster.getUUID())) return true;
        if (e.isAlliedTo(caster) || caster.isAlliedTo(e)) return true;
        if (e instanceof ServerPlayer other) {
            if (!caster.server.isPvpAllowed()) return true;
            var api = dev.ftb.mods.ftbteams.api.FTBTeamsAPI.api();
            if (api.isManagerLoaded()) {
                var team = api.getManager().getTeamForPlayer(other).orElse(null);
                if (team != null && team.getMembers().contains(caster.getUUID())) return true;
            }
        }
        if (e instanceof net.minecraft.world.entity.OwnableEntity own && own.getOwnerUUID() != null) {
            if (caster.getUUID().equals(own.getOwnerUUID())) return true;
            var owner = own.getOwner();
            if (owner != null && isAlly(caster, owner)) return true;
        }
        return false;
    }
    static boolean hit(ServerPlayer p, LivingEntity e, float amount, int slot) {
        if (isAlly(p, e)) return false;
        float base = baseDamage(p, slot);
        if(amount<=0||!e.isAlive())return false;
        int immunity=e.invulnerableTime;
        e.invulnerableTime = 0;
        boolean hit=Training.hurt(e,p.damageSources().indirectMagic(p, p), cap(e, amount, slot, base));
        if(!hit) e.invulnerableTime=immunity;
        return hit;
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
    /** Split the capped total across explicit combo/impact stages, including bosses. */
    boolean pulseShare(ServerPlayer p,LivingEntity e,int slot,float fraction){
        float base=baseDamage(p,slot);
        float total=cap(e,base*charge*SolPlayerMagic.abilityPower(p,slot-1),slot,base);
        float used=spent.getOrDefault(e.getUUID(),0f);
        float dmg=Math.min(total*fraction,total-used);
        if(dmg<=0||!hit(p,e,dmg,slot))return false;
        spent.put(e.getUUID(),used+dmg);
        return true;
    }
    boolean shard(ServerPlayer p,LivingEntity e,int slot,float rawDmg){
        if(rawDmg<=0)return false;
        if(!boss(e))return hit(p,e,rawDmg,slot);
        float base=baseDamage(p,slot);
        float capTotal=cap(e,base*charge*SolPlayerMagic.abilityPower(p,slot-1),slot,base);
        float used=spent.getOrDefault(e.getUUID(),0f);
        float dmg=Math.min(rawDmg,capTotal-used);
        if(dmg<=0||!hit(p,e,dmg,slot))return false;
        spent.put(e.getUUID(),used+dmg);
        return true;
    }
}
