package sol;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

enum WeaponBalance {
    DAGGER(.60,.45), DUAL(.60,.35), SWORD(1,1), LONG(1.15,1.1), GREAT(1.475,1.3),
    KATANA(.90,.75), TACHI(1.10,1), AXE(1.15,1.05), SPEAR(.95,.90), TRIDENT(1,.95),
    BOW(1,.85), OTHER(1,1);

    final double base,bonus;
    WeaponBalance(double base,double bonus){this.base=base;this.bonus=bonus;}
    static WeaponBalance kind(ItemStack stack){
        Item item=stack.getItem();
        if(item instanceof TridentItem)return TRIDENT;
        if(item instanceof BowItem)return BOW;
        String n=BuiltInRegistries.ITEM.getKey(item).getPath();
        if(n.contains("twinblade")||n.contains("dual_sword"))return DUAL;
        if(n.contains("dagger"))return DAGGER;
        if(n.contains("greatsword")||n.contains("claymore"))return GREAT;
        if(n.contains("longsword"))return LONG;
        if(n.contains("katana"))return KATANA;
        if(n.endsWith("tachi"))return TACHI;
        if(n.endsWith("spear"))return SPEAR;
        if(n.contains("greataxe")||n.contains("battleaxe"))return OTHER;
        if(item instanceof AxeItem)return AXE;
        if(item instanceof SwordItem)return SWORD;
        return OTHER;
    }
    boolean light(){return this==SWORD||this==DAGGER||this==KATANA;}
    static WeaponBalance held(net.minecraft.world.entity.player.Player p){
        var main=kind(p.getMainHandItem());
        return main.light()&&kind(p.getOffhandItem()).light()?DUAL:main;
    }
    static double attack(ItemStack item){
        double[] amount={1};
        item.forEachModifier(EquipmentSlot.MAINHAND,(attr,mod)->{
            if(attr.is(Attributes.ATTACK_DAMAGE)&&mod.operation()==AttributeModifier.Operation.ADD_VALUE)
                amount[0]+=mod.amount();
        });
        return amount[0];
    }
    double adjustment(ItemStack item){
        if(this==SWORD||this==BOW||this==OTHER)return 0;
        String path=BuiltInRegistries.ITEM.getKey(item.getItem()).getPath();
        double sword=switch(path.split("_",2)[0]){
            case "wooden","gold","golden"->4;case "stone"->5;case "iron"->6;
            case "diamond"->7;case "netherite"->8;case "trident"->7;default->0;
        };
        double current=attack(item);
        return sword==0||current<=1?0:sword*base-current;
    }
    static final class Volley {
        int tick=-1;
        float draw=1;
        final List<AbstractArrow> arrows=new ArrayList<>();
    }
    static final Map<ServerPlayer,Volley> volleys=new WeakHashMap<>();
    static Volley volley(ServerPlayer p){
        var v=volleys.computeIfAbsent(p,k->new Volley());
        if(v.tick!=p.tickCount){v.tick=p.tickCount;v.arrows.clear();v.draw=-1;}
        return v;
    }
    static void install(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((PlayerInteractEvent.RightClickItem e)->{
            if(e.getItemStack().getItem() instanceof ShieldItem&&held(e.getEntity())==DUAL)e.setCanceled(true);
        });
        bus.addListener((ArrowLooseEvent e)->{
            if(e.getEntity() instanceof ServerPlayer p&&e.getBow().getItem() instanceof BowItem){
                var v=volley(p);v.arrows.clear();v.draw=BowItem.getPowerForTime(Math.max(0,e.getCharge()));
            }
        });
        bus.addListener((EntityJoinLevelEvent e)->{
            if(e.loadedFromDisk()||!(e.getEntity() instanceof AbstractArrow a)||
                !(a.getOwner() instanceof ServerPlayer p)||!Sol.ready(p))return;
            float power=.4f*Sol.score(p,"power").get();
            if(a instanceof ThrownTrident){
                Conquest.persistent(a).putFloat("solShot",power*.75f);
                return;
            }
            var v=volley(p);
            if(v.draw<0&&kind(p.getMainHandItem())!=BOW&&kind(p.getOffhandItem())!=BOW)return;
            if(v.draw<0)v.draw=a.isCritArrow()?1:Math.min(1,(float)a.getDeltaMovement().length()/3);
            int r=Sol.race(p);
            float total=(.85f*power+(r==7?1.2f*Sol.tier(p,r):0))*v.draw;
            v.arrows.add(a);
            for(var arrow:v.arrows)Conquest.persistent(arrow).putFloat("solShot",total/v.arrows.size());
        });
        bus.addListener((LivingIncomingDamageEvent e)->{
            var src=e.getSource();
            if(e.getAmount()<=0)return;
            if(Balance.spell(src)){
                if(Ritual.owner(src.getEntity())!=null && e.getEntity() instanceof net.minecraft.world.entity.Mob m
                        && (m instanceof net.minecraft.world.entity.monster.Enemy || m.getTags().contains("sol_managed") || m.getTags().contains("sol_force"))
                        && WorldRules.eligible(m) && !m.getTags().contains("sol_trainer"))
                    e.setAmount(e.getAmount()*1.35f);
                return;
            }
            if(!(src.getEntity() instanceof ServerPlayer p)||!Sol.ready(p)||!Balance.physical(src))return;
            if(src.getDirectEntity() instanceof AbstractArrow a){
                e.setAmount(e.getAmount()+Conquest.persistent(a).getFloat("solShot"));
            }else if(src.getDirectEntity()==p){
                var w=held(p);
                if(w==BOW)return;
                double normal=Math.max(1,p.getAttributeValue(Attributes.ATTACK_DAMAGE));
                double delta=w.adjustment(p.getMainHandItem())+.4*w.bonus*Sol.score(p,"power").get();
                e.setAmount((float)(e.getAmount()*Math.max(0,normal+delta)/normal));
            }
        });
    }
}
