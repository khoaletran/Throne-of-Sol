package sol.magic;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class FrostStep {
    static final ResourceLocation SPEED=ResourceLocation.parse("solrpg:frost_step");
    static final Map<ServerPlayer,FrostStep> active=new WeakHashMap<>();
    Vec3 last;
    double distance;
    BlockPos tile;
    static void install(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((PlayerTickEvent.Post ev)->{
            if(ev.getEntity() instanceof ServerPlayer p){
                var state=active.get(p);
                if(state!=null)state.tick(p);
            }
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent ev)->{if(ev.getEntity() instanceof ServerPlayer p)off(p);});
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent ev)->{if(ev.getEntity() instanceof ServerPlayer p)off(p);});
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent ev)->active.clear());
    }
    static void off(ServerPlayer p){
        if(active.remove(p)!=null){
            p.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED);
            if(SolPlayerMagic.getPowerId(p).equals("sol_bang"))SolPlayerMagic.startCooldown(p,2,60);
        }
    }
    static boolean toggle(ServerPlayer p){
        if(active.containsKey(p)){off(p);p.displayClientMessage(Component.translatable("solrpg.magic.froststep.off"),true);return true;}
        if(SolPlayerMagic.cooldownLeft(p,2)>0){SolPlayerMagic.fail(p,"Băng Bộ đang hồi.");return false;}
        if(!SolPlayerMagic.isInfiniteMana(p)&&SolPlayerMagic.getMana(p)<.1f){SolPlayerMagic.fail(p,"Không đủ Mana");return false;}
        var state=new FrostStep();
        state.last=p.position();
        active.put(p,state);
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
        speed.removeModifier(SPEED);
        speed.addTransientModifier(new AttributeModifier(SPEED,.20,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        p.displayClientMessage(Component.translatable("solrpg.magic.froststep.on"),true);
        state.tick(p);
        return true;
    }
    int moving;
    void tick(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator()||!SolPlayerMagic.getPowerId(p).equals("sol_bang")){off(p);return;}
        double step=p.position().subtract(last).horizontalDistance();
        last=p.position();
        if(p.isPassenger()||p.getAbilities().flying||p.isFallFlying()||p.isSwimming()||(!p.onGround()&&!p.isInWater()))return;
        if(step>.02 && step<1.6){
            if(!SolPlayerMagic.drainSustained(p,.1f+Math.min(.35f,(moving++/100)*.025f))){off(p);SolPlayerMagic.fail(p,"Băng Bộ đã tắt • Hết Mana");return;}
            distance+=step;
            if(distance>=20){distance-=20;Training.move(p);}
        }
        var l=p.serverLevel();
        var base=BlockPos.containing(p.getX(),p.getY()-.05,p.getZ());
        if(base.equals(tile))return;
        tile=base;
        var terrain=TempTerrainManager.get(l);
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            var at=base.offset(x,0,z);
            if(Math.hypot(at.getX()+.5-p.getX(),at.getZ()+.5-p.getZ())>2.5||!l.hasChunkAt(at))continue;
            var state=l.getBlockState(at);
            if(!l.getBlockState(at.above()).isAir()||state.is(Blocks.WATER)&&!l.getEntities(null,new net.minecraft.world.phys.AABB(at).deflate(.001)).isEmpty())continue;
            if(state.is(Blocks.WATER)&&state.getFluidState().isSource()||TempTerrainManager.freezableGround(state)&&state.isCollisionShapeFullBlock(l,at))
                terrain.put(p,at,Blocks.PACKED_ICE,120);
        }
        l.sendParticles(ParticleTypes.SNOWFLAKE,p.getX(),p.getY()+.12,p.getZ(),5,.32,.05,.32,.015);
    }
}
