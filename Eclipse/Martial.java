package sol;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import yesman.epicfight.skill.*;
import yesman.epicfight.registry.entries.EpicFightSkills;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@EventBusSubscriber(modid="solrpg")
public final class Martial {
    static boolean book(ItemStack s){
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("epicfight:skillbook");
    }
    @SubscribeEvent static void drops(LivingDropsEvent e){
        if(!(e.getEntity() instanceof Player))e.getDrops().removeIf(i->book(i.getItem()));
    }
    @SubscribeEvent static void use(PlayerInteractEvent.RightClickItem e){
        if(!e.getEntity().isCreative()&&book(e.getItemStack())){
            e.setCanceled(true);
            if(!e.getLevel().isClientSide)e.getEntity().displayClientMessage(Component.literal("Học võ kỹ trong bảng K • Mỗi 5 cấp nhận 1 điểm"),true);
        }
    }
    @SubscribeEvent static void commands(RegisterCommandsEvent e){
        if(!Sol.trainingEnabled())return;
        e.getDispatcher().register(Commands.literal("solmartial")
            .then(Commands.argument("id",IntegerArgumentType.integer(0,22))
            .then(Commands.argument("slot",IntegerArgumentType.integer(1,3)).executes(c->
                Arts.apply(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"id"),IntegerArgumentType.getInteger(c,"slot"))))));
    }
}

final class Arts {
    static final String[] ids="guard step roll endurance technician swordmaster stamina_pillager emergency_escape parrying impact_guard adaptive_skin phantom_ascent demolition_leap bonebreaker hypervitality adrenaline_fiend berserker forbidden_strength death_harvest catharsis vengeance meteor_slam revelation".split(" ");
    static final String[] names="Đỡ|Lướt|Lăn né|Bền bỉ|Thuật né tránh|Kiếm thuật tinh thông|Cướp thể lực|Thoát hiểm|Phản đòn|Trọng thủ|Da thích nghi|Nhảy kép|Dậm nhảy|Nghiền xương|Siêu sinh lực|Cuồng chiến|Cuồng nộ|Sức mạnh cấm kỵ|Thu hoạch tử vong|Thanh tẩy|Báo thù|Thiên thạch giáng|Khải huyền".split("[|]");
    static final int[] levels={0,0,5,5,5,10,10,10,15,15,15,20,20,20,25,25,30,30,35,35,40,40,45};
    static final Skill[] skills=new Skill[ids.length];
    static {
        for(var h:EpicFightSkills.REGISTRY.getEntries())
            for(int i=0;i<ids.length;i++)if(h.getId().getPath().equals(ids[i]))skills[i]=h.get();
    }
    final PlayerPatch<?> patch;
    final int rank;
    int points;
    Arts(Player p,int level){
        patch=EpicFightCapabilities.getEntityPatch(p,PlayerPatch.class);
        rank=level;
        points=level/5;
        for(int i=2;i<skills.length;i++)if(known(i))points--;
        points=Math.max(0,points);
    }
    boolean equipped(int i){return patch!=null&&skills[i]!=null&&patch.getSkillContainerFor(skills[i]).isPresent();}
    boolean known(int i){return patch!=null&&skills[i]!=null&&(patch.getPlayerSkills().hasLearned(skills[i])||equipped(i));}
    SkillSlots slot(int i,int n){
        if(skills[i]!=null)for(var s:new SkillSlots[]{SkillSlots.GUARD,SkillSlots.DODGE,SkillSlots.MOVER,SkillSlots.IDENTITY,SkillSlots.valueOf("PASSIVE"+n)})
            if(s.category()==skills[i].getCategory())return s;
        return null;
    }
    String blocked(int i,int n){
        var s=slot(i,n);
        if(patch==null||s==null||patch.getSkill(s)==null||patch.getSkill(s).isDisabled())return "$solrpg.martial.blk.slot";
        if(equipped(i))return "$solrpg.martial.blk.equipped";
        if(known(i))return "";
        if(i<2)return "$solrpg.martial.blk.kael";
        if(rank<levels[i])return "$solrpg.martial.blk.level|"+levels[i];
        var prior=skills[i].getPriorSkill();
        if(prior!=null&&!patch.getPlayerSkills().hasLearned(prior))return "$solrpg.martial.blk.prior";
        return points>0?"":"$solrpg.martial.blk.points";
    }
    static int apply(ServerPlayer p,int i,int n){
        if(i>=skills.length||!p.isAlive()||p.isSpectator()||!Sol.ready(p)||Sol.score(p,"combat").get()>0)return 0;
        var a=new Arts(p,Sol.score(p,"rank").get());
        if(!a.blocked(i,n).isEmpty())return 0;
        Sol.cmd(p,"epicfight skill add @s "+a.slot(i,n).name().toLowerCase(java.util.Locale.ROOT)+" epicfight:"+ids[i]);
        boolean ok=a.equipped(i);
        p.displayClientMessage(ok?Component.translatable("solrpg.martial.msg.equipped",names[i]):Component.translatable("solrpg.martial.msg.failed"),true);
        return ok?1:0;
    }
}

