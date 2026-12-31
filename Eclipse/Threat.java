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
        return p.isAlive()&&!BossRevive.busy(p)&&!p.isCreative()&&!p.isSpectator()&&Sol.ready(p);
    }
    /** Convert all incoming damage once, including projectiles, pets and environmental damage. */
    static void observeBoss(LivingDamageEvent.Pre e){
        if(!(e.getEntity() instanceof Mob m)||!BossCombat.custom(m)
                ||e.getNewDamage()<=0)return;
        var d=persistent(m);
        long now=m.level().getGameTime();
        float unscaledRaw=e.getNewDamage();
        double pool=d.getDouble("pool19")*WorldRules.hp[WorldRules.mode];
        if(pool>0)e.setNewDamage(BossBalance.incoming(unscaledRaw,m.getMaxHealth(),pool));
        if(now<d.getLong("phaseArmorUntil"))e.setNewDamage(e.getNewDamage()*BossBalance.PHASE_ARMOR_MULT);
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!BossCombat.eligible(m,p))return;
        float raw=e.getNewDamage();
        if(d.getBoolean("in"+p.getUUID())){
            var mind=BossCombat.minds.get(m.getUUID());
            if(mind==null)return;
            var history=mind.memory(p.getUUID());
            var source=e.getSource();
            int slot=sol.magic.Training.abilitySlot(source);
            boolean melee=source.getDirectEntity()==p&&!sol.magic.Training.isAbility(source)
                &&source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK);
            float behaviorMult=1f;
            if(slot>=0&&slot<5){
                String skill=sol.magic.SolPlayerMagic.getPowerId(p)+"/"+slot;
                behaviorMult=history.spell(skill,sol.magic.SolPlayerMagic.castNumber(p,slot),now);
                history.shotUntil=now+50;
            }else if(melee||source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile){
                if(!melee)history.shotUntil=now+80;
                boolean opening=d.contains("restStart")&&now<d.getLong("next")&&mind.chain==0;
                behaviorMult=history.stationary(p.getX(),p.getZ(),now,opening);
            }
            raw*=behaviorMult;
            float unscaledDealt=unscaledRaw*behaviorMult;
            e.setNewDamage(raw);
            String key=p.getStringUUID();
            long last=d.getLong("dealtAt"+key);
            float dealtNow=(now-last<80?d.getFloat("dealt"+key)*.8f:0)+unscaledDealt;
            d.putFloat("dealt"+key,dealtNow);
            d.putLong("dealtAt"+key,now);
            boolean isKing=BossCombat.kingIndex(d.getString("art"))>=0;
            if(melee&&p.distanceToSqr(m)<36&&now-d.getLong("swing"+key)>=5){
                if(d.contains("swing"+key)&&now-d.getLong("swing"+key)<=24)d.putLong("pressUntil",now+64);
                d.putLong("swing"+key,now);
            }
            int party=Math.max(1,d.getInt("party19"));
            float burstThresh=(isKing?24f:28f)*(1f+0.15f*Math.min(4,party-1));
            if(dealtNow>=burstThresh){
                d.putLong("burstPressUntil",now+40);
            }
            if((melee||slot>=0)&&p.distanceToSqr(m)<49
                    &&!BossCombat.casts.containsKey(m.getUUID())
                    &&now>=mind.evadeReady&&!"gaia".equals(d.getString("art"))){
                d.putLong("reflexEvadeUntil",now+12);
            }
            if(now<d.getLong("braceUntil")){
                double yaw=d.getDouble("braceYaw");
                double dx=p.getX()-m.getX(),dz=p.getZ()-m.getZ();
                e.setNewDamage(BossTactics.guarded(raw,yaw,dx,dz,mind.plan.tier(),melee));
            }
        }
    }
    // Standard and challenge worlds use the world difficulty once. The additional party
    // factor is local to the target and does not inflate maxHealth or loot classification.
    static void partyHit(LivingDamageEvent.Pre e){
        if(WorldRules.mode==0||e.getNewDamage()<=0)return;
        var source=e.getSource().getEntity();
        if(source==null&&e.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile proj)
            source=proj.getOwner();
        boolean incoming=e.getEntity() instanceof Mob;
        if(!((incoming?e.getEntity():source) instanceof Mob m)||BossCombat.custom(m)||!WorldRules.eligible(m)
           ||!((incoming?source:e.getEntity()) instanceof ServerPlayer p)||!active(p)||p instanceof net.neoforged.neoforge.common.util.FakePlayer
           ||p.distanceToSqr(m)>4096||!(m.level() instanceof ServerLevel l))return;
        var tags=m.getTags();
        if(tags.contains("sol_trainer"))return;
        int grade=tags.contains("sol_mythic")?6:Conquest.index(m)>=0?4:chapter(m)>=0?5:
            tags.contains("miniboss")||tags.contains("sol_chief")?2:
            tags.contains("sol_boss")||sol.magic.MagicDamage.nativeBoss(m)||m.getMaxHealth()>=150?3:
            tags.contains("sol_elite")||tags.contains("sol_raider")||m.getMaxHealth()>=50?1:0;
        if(grade==0&&!(m instanceof Enemy)&&m.getTarget()!=p)return;
        var d=persistent(m);
        long now=l.getGameTime();
        var members=d.getCompound("solParty");
        var membersLv=d.getCompound("solPartyLv");
        if(now-d.getLong("v2touch")>2400&&m.getHealth()>=m.getMaxHealth()){
            members=new net.minecraft.nbt.CompoundTag();
            membersLv=new net.minecraft.nbt.CompoundTag();
        }
        d.putLong("v2touch",now);
        String pid=p.getStringUUID();
        if(members.size()<12||members.contains(pid)){
            members.putLong(pid,now);
            membersLv.putInt(pid,Math.clamp(sol.magic.SolPlayerMagic.getLevel(p),1,50));
        }
        d.put("solParty",members);
        d.put("solPartyLv",membersLv);
        int n=0,maxLv=Math.clamp(sol.magic.SolPlayerMagic.getLevel(p),1,50),sumLv=0;
        for(var q:l.players()){
            String qid=q.getStringUUID();
            if(members.contains(qid)&&now-members.getLong(qid)<=2400&&active(q)&&q.distanceToSqr(m)<=4096){
                n++;
                int qLv=membersLv.contains(qid)?Math.clamp(membersLv.getInt(qid),1,50):Math.clamp(sol.magic.SolPlayerMagic.getLevel(q),1,50);
                if(qLv>maxLv)maxLv=qLv;
                sumLv+=qLv;
            }
        }
        double avgLv=n>0?(double)sumLv/n:maxLv;
        int effLv=BossBalance.effectivePartyLevel(maxLv,avgLv);
        n=SoulScale.size(n);
        int baseTier=Sol.mobTier(m);
        var lv=MobBalance.overLevelRatio(baseTier,effLv,grade>=2,WorldRules.overHp,WorldRules.overDmg);
        d.putInt("solScaledLv",lv.level());
        double hpScale=SoulScale.hp(grade,n,WorldRules.coopHp)*lv.hp();
        double dmgScale=(grade>=2?SoulScale.attack(n,WorldRules.coopDmg):MobBalance.partyDamage(n,false,grade==1))*lv.damage();
        if(grade<=1&&l.dimension()==net.minecraft.world.level.Level.OVERWORLD&&!Campaign116.safe(m)){
            boolean deepOrNight=m.getY()<0||l.isNight();
            if(incoming){
                double gearOff=Math.max(p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
                    10.0*sol.magic.SolPlayerMagic.abilityPower(p,1)*0.65);
                double owTargetHp=MobBalance.overworldTargetHp(m.getMaxHealth(),effLv,gearOff,grade,deepOrNight)*SoulScale.hp(grade,n,WorldRules.coopHp);
                hpScale=Math.max(hpScale,owTargetHp/Math.max(1.0,m.getMaxHealth()));
            }else{
                float scaled=(float)(e.getNewDamage()*dmgScale);
                float floor=MobBalance.overworldDamageFloor(p.getMaxHealth(),p.getArmorValue(),
                    p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS),grade,deepOrNight)
                    *(float)WorldRules.dmg[Math.clamp(WorldRules.mode,0,WorldRules.dmg.length-1)];
                e.setNewDamage(Math.max(scaled,floor));
                return;
            }
        }
        double scale=incoming?1.0/hpScale:dmgScale;
        e.setNewDamage((float)(e.getNewDamage()*scale));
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
        if(!incoming && BossCombat.custom(m))return;
        if(standard && !WorldRules.eligible(m))return;
        int w=Conquest.index(m), b=chapter(m);
        boolean story=w>=0||b>=0;
        int i=w>=0?w:b>=0?b:Sol.dimensionZone(l.dimension().location().toString());
        i=Math.clamp(i,0,8);
        var tags=m.getTags();
        boolean dungeon=tags.contains("sol_force")||tags.contains("sol_raider")
                ||standard&&(tags.contains("sol_sentry")||MobBalance.cohort(tags));
        var type=BuiltInRegistries.ENTITY_TYPE.getKey(m.getType());
        boolean external=java.util.Set.of(
            "cataclysm","iceandfire","awakened","mowziesmobs","fdbosses","bosses_of_mass_destruction",
            "twilightforest","aether","deeperdarker","mutantmonsters","dungeons_arise","nova_structures"
        ).contains(type.getNamespace())||sol.magic.MagicDamage.nativeBoss(m)||m.getMaxHealth()>=100f;
        if(!story&&!dungeon){
            if(!(m instanceof Enemy)&&!(external&&m.getTarget()==p)&&!(standard&&m instanceof NeutralMob))return;
            if(m instanceof OwnableEntity own&&own.getOwnerUUID()!=null)return;
        }
        if(!standard&&!story&&l.dimension()==net.minecraft.world.level.Level.OVERWORLD)i=Math.clamp(Sol.score(p,"td").get()/10,0,7);
        var d=persistent(m);
        boolean boss=tags.contains("v2hunt")||story||(!standard||!dungeon)&&external&&m.getMaxHealth()>=100;
        // Track actual participants, not nearby spectators. Forget stale encounters after a long idle.
        long now=l.getGameTime();
        if(now-d.getLong("solHitTime")>2400&&m.getHealth()>=m.getMaxHealth()){
            d.remove("solParty");d.remove("solLevel");
        }
        d.putLong("solHitTime",now);
        var party=d.getCompound("solParty");
        if(party.size()<12&&p.distanceToSqr(m)<=4096){
            int rpgLv=sol.magic.SolPlayerMagic.getLevel(p);
            int pLv=rpgLv>0?Math.clamp(rpgLv,1,50):Math.clamp(Sol.score(p,"rank").get(),1,50);
            party.putInt(p.getStringUUID(),pLv);
        }
        d.put("solParty",party);
        int n=party.size();
        if(standard && n>1){
            n=0;
            for(var member:l.players())
                if(party.contains(member.getStringUUID()) && active(member) && member.distanceToSqr(m)<=4096)n++;
        }
        n=Math.max(1,n);
        int sumLv=0,cntLv=0;
        for(String id:party.getAllKeys()){sumLv+=party.getInt(id);cntLv++;}
        double avgPlayerLevel=cntLv>0?(double)sumLv/cntLv:Math.max(1,sol.magic.SolPlayerMagic.getLevel(p));
        double level=floor[i];
        int grade=tags.contains("sol_mythic")?6:w>=0?4:b>=0&&!tags.contains("keyboss"+b)?5:
            tags.contains("miniboss")||tags.contains("sol_chief")?2:boss||tags.contains("sol_boss")?3:tags.contains("sol_elite")?1:0;
        double group=SoulScale.hp(grade,n);
        double hp,attack;
        if(standard){
            boolean ranked=tags.contains("sol_elite")||tags.contains("sol_chief");
            var profile=story?MobBalance.story(w,b,w>=0?guardian[w]:planet[b]*(tags.contains("keyboss"+b)?.72:1),m.getMaxHealth())
                    :MobBalance.mob(i,tags,type.toString(),m.isBaby(),m instanceof NeutralMob,boss);
            if(!story&&boss){
                profile=MobBalance.scaleExternalBoss(profile,(int)Math.round(avgPlayerLevel));
            }else if(!story){
                int row=tags.contains("sol_chief")?3:tags.contains("sol_elite")?2:
                    (tags.contains("sol_force")||tags.contains("sol_sentry")||tags.contains("sol_raider"))?1:0;
                profile=MobBalance.scaleToPlayerCap(profile,(int)Math.round(avgPlayerLevel),row);
            }
            level=profile.level();
            d.putInt("solScaledLv",profile.level());
            hp=profile.hp()*group;
            attack=profile.damage()*(boss?SoulScale.attack(n):MobBalance.partyDamage(n,false,ranked));
        }else{
            double avg=avgPlayerLevel;
            if(boss){
                level=story?Math.max(d.getDouble("solLevel"),floor[i]+.75*Math.max(0,avg-floor[i]))
                    :Math.max(d.getDouble("solLevel"),MobBalance.externalBossEffectiveLevel(floor[i],(int)Math.round(avg)));
                d.putDouble("solLevel",level);
                d.putInt("solScaledLv",(int)Math.round(level));
                double base=w>=0?guardian[w]:b>=0?planet[b]*(tags.contains("keyboss"+b)?.72:1):m.getMaxHealth()*(1+.035*level);
                double extra=Math.max(0,level-floor[i]);
                hp=Math.max(1,base/m.getMaxHealth())*(1+.04*extra)*group;
                attack=(1.12+.015*extra)*SoulScale.attack(n);
            }else{
                level=Math.max(d.getDouble("solLevel"),MobBalance.effectiveLevel(floor[i],(int)Math.round(avg)));
                d.putDouble("solLevel",level);
                d.putInt("solScaledLv",(int)Math.round(level));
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
