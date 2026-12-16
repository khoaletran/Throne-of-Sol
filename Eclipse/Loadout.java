package sol;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobSpawnType;
import net.sweenus.simplyentityequipment.api.SpawnEquipmentAPI;
import net.sweenus.simplyentityequipment.spawnequipment.condition.*;

record Loadout(int group) implements SpawnCondition {
    static final ResourceLocation ID=ResourceLocation.parse("sol:natural_group");
    public ResourceLocation typeId(){return ID;}
    public boolean test(SpawnConditionContext c){
        if(c.spawnReason()!=MobSpawnType.NATURAL||!c.mob().getTags().isEmpty()||
            c.mob().hasCustomName()||Sol.protectedAt(c.world(),c.pos()))return false;
        String dim=c.world().dimension().location().toString();
        int chapter=dim.equals("sol:nhat")?8:Conquest.realms.indexOf(dim);
        if(chapter==7){
            var nearest=c.world().getNearestPlayer(c.mob(),128);
            chapter=nearest instanceof net.minecraft.server.level.ServerPlayer p&&Sol.ready(p)
                ?Math.min(7,Sol.score(p,"td").get()/10):0;
        }
        int band=c.mob() instanceof net.minecraft.world.entity.monster.AbstractSkeleton
            && !(c.mob() instanceof net.minecraft.world.entity.monster.WitherSkeleton)
            ?0:chapter>=6?2:chapter>=3?1:0;
        return 3*band+Math.floorMod(c.mob().getUUID().hashCode(),3)==group;
    }
    static void install(){
        SpawnEquipmentAPI.registerConditionType(new SpawnConditionType<>(ID,
            Codec.INT.fieldOf("group").xmap(Loadout::new,Loadout::group)));
        io.github.profetgit.vanillatimber.api.TimberEvents.CANCEL.register((l,p,pos,s)->
            near(l,pos,32)?net.minecraft.network.chat.Component.literal("Khu vực bảo vệ"):null);
        io.github.profetgit.veinminer.api.VeinminerEvents.BEFORE_VEIN.register((l,p,pos,s,key)->
            near(l,pos,16)||!s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                ResourceLocation.parse("c:ores"))));
    }
    // All current Sol protected footprints are at least 32 blocks wide.
    static boolean near(net.minecraft.server.level.ServerLevel l,net.minecraft.core.BlockPos pos,int radius){
        for(int x=-radius;x<=radius;x+=8)for(int z=-radius;z<=radius;z+=8)
            if(Sol.protectedAt(l,pos.offset(x,0,z)))return true;
        return false;
    }
}
