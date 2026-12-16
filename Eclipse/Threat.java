package sol;

import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import static sol.Conquest.persistent;

/** Adjust damage at the encounter boundary. Native boss health, phases and saves remain intact. */
final class Threat {
    static final int[] floor={3,7,12,17,23,29,35,41,50};
    static final int[] guardian={280,380,520,700,900,1150,1450,1800};
    static final int[] planet={430,590,780,1050,1350,1700,2150,2650,3300};
    static int chapter(Mob mob){
        for(int i=0;i<=8;i++)
            if(mob.getTags().contains("keeper"+i)||mob.getTags().contains("keyboss"+i))return i;
        return -1;
    }
    static boolean active(ServerPlayer p){
        return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&Sol.ready(p);
    }
    static void hit(LivingDamageEvent.Pre e){
        var source=e.getSource().getEntity();
        if(source==null && WorldRules.mode==2 && e.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile projectile)
            source=projectile.getOwner();
        boolean incoming=e.getEntity() instanceof Mob;
        if(!((incoming?e.getEntity():source) instanceof Mob m)
                || !((incoming?source:e.getEntity()) instanceof ServerPlayer p)
                || !active(p)||!(m.level() instanceof ServerLevel l)||!Sites.enabled(p.server)
                ||m.getTags().contains("sol_trainer")||m instanceof TamableAnimal pet&&pet.isTame())return;
        boolean standard=WorldRules.mode==2;
        if(standard && !WorldRules.eligible(m))return;
        int w=Conquest.index(m), b=chapter(m);
        boolean story=w>=0||b>=0;
        int i=w>=0?w:b>=0?b:Conquest.realms.indexOf(l.dimension().location().toString());
        if(standard && i<0 && l.dimension().location().toString().equals("sol:nhat"))i=8;
        if(i<0)return;
        var tags=m.getTags();
        boolean dungeon=tags.contains("sol_force")||tags.contains("sol_raider")
                ||standard&&(tags.contains("sol_sentry")||MobBalance.cohort(tags));
        var type=BuiltInRegistries.ENTITY_TYPE.getKey(m.getType());
        boolean external=java.util.Set.of("cataclysm","iceandfire","awakened","mowziesmobs","fdbosses","bosses_of_mass_destruction").contains(type.getNamespace());
        if(!story&&!dungeon){
            if(!(m instanceof Enemy)&&!(external&&m.getTarget()==p)&&!(standard&&m instanceof NeutralMob))return;
            if(m instanceof OwnableEntity own&&own.getOwnerUUID()!=null)return;
        }
        if(!standard&&!story&&i==7)i=Math.clamp(Sol.score(p,"td").get()/10,0,7);
        var d=persistent(m);
        boolean boss=story||(!standard||!dungeon)&&external&&m.getMaxHealth()>=100;
        // Track actual participants, not nearby spectators. Forget stale encounters after a long idle.
        long now=l.getGameTime();
        if(now-d.getLong("solHitTime")>2400&&m.getHealth()>=m.getMaxHealth()){
            d.remove("solParty");d.remove("solLevel");
        }
        d.putLong("solHitTime",now);
        var party=d.getCompound("solParty");
        if(party.size()<12&&p.distanceToSqr(m)<=4096)
            party.putInt(p.getStringUUID(),Math.clamp(Sol.score(p,"rank").get(),1,50));
        d.put("solParty",party);
        int n=party.size();
        if(standard && n>1){
            n=0;
            for(var member:l.players())
                if(party.contains(member.getStringUUID()) && active(member) && member.distanceToSqr(m)<=4096)n++;
        }
        n=Math.max(1,n);
        double level=floor[i];
        double group=boss?1+1.05*(n-1):1+.18*(n-1);
        double hp,attack;
        if(standard){
            boolean ranked=tags.contains("sol_elite")||tags.contains("sol_chief");
            var profile=story?MobBalance.story(w,b,w>=0?guardian[w]:planet[b]*(tags.contains("keyboss"+b)?.72:1),m.getMaxHealth())
                    :MobBalance.mob(i,tags,type.toString(),m.isBaby(),m instanceof NeutralMob,boss);
            level=profile.level();
            hp=profile.hp()*group;
            attack=profile.damage()*MobBalance.partyDamage(n,boss,ranked);
        }else{
            int sum=0;
            for(String id:party.getAllKeys())sum+=party.getInt(id);
            double avg=sum==0?floor[i]:(double)sum/n;
            level=Math.max(d.getDouble("solLevel"),floor[i]+.75*Math.max(0,avg-floor[i]));
            d.putDouble("solLevel",level);
            if(boss){
                double base=w>=0?guardian[w]:b>=0?planet[b]*(tags.contains("keyboss"+b)?.72:1):m.getMaxHealth()*(1+.035*level);
                double extra=Math.max(0,level-floor[i]);
                hp=Math.max(1,base/m.getMaxHealth())*(1+.04*extra)*group;
                attack=(1.12+.015*extra)*Math.min(1.65,1+.10*(n-1));
            }else{
                hp=(1+.07*(level-1))*group;
                attack=(1+.03*(level-1))*Math.min(1.32,1+.06*(n-1));
                if(tags.contains("sol_elite")||tags.contains("sol_chief")){
                    int trait=Math.floorMod(m.getUUID().hashCode(),3);
                    if(trait==0&&m.getHealth()<m.getMaxHealth()*.35)attack*=1.22;
                    if(trait==1&&incoming)hp*=1.15;
                    if(trait==2&&incoming&&source!=e.getSource().getDirectEntity())hp*=1.25;
                }
            }
        }
        float raw=e.getNewDamage();
        e.setNewDamage((float)(incoming?raw/hp:raw*attack));
        if(Boolean.getBoolean("sol.audit"))
            System.out.printf(java.util.Locale.ROOT,"SOL_DMG tick=%d target=%s mob=%s id=%s src=%s direct=%s party=%d lv=%.1f raw=%.2f applied=%.2f effectiveHP=%.0f%n",
                now,incoming?"mob":"player",type,m.getUUID(),e.getSource().getMsgId(),e.getSource().getDirectEntity()==p?"player":e.getSource().getDirectEntity(),n,level,raw,e.getNewDamage(),hp*m.getMaxHealth());
    }
}
