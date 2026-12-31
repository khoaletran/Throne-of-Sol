package sol.magic;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import sol.BossArt.Cast;
import sol.BossPattern.Region;

/** One client-side timeline per cast. Re-aim packets must not replay the wind-up. */
final class BossEffects {
    enum Element {
        SOLAR(0xff9c22,SoundEvents.BLAZE_SHOOT,SoundEvents.FIRECHARGE_USE),
        FROST(0x82e8ff,SoundEvents.AMETHYST_BLOCK_CHIME,SoundEvents.GLASS_BREAK),
        STORM(0xabafff,SoundEvents.BEACON_ACTIVATE,SoundEvents.LIGHTNING_BOLT_IMPACT),
        TIDE(0x35cfff,SoundEvents.AMBIENT_UNDERWATER_ENTER,SoundEvents.PLAYER_SPLASH),
        ROOT(0x9fff55,SoundEvents.WARDEN_HEARTBEAT,SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR),
        STEEL(0xff854b,SoundEvents.IRON_GOLEM_ATTACK,SoundEvents.ANVIL_LAND),
        VEIL(0xe394ff,SoundEvents.AMETHYST_BLOCK_CHIME,SoundEvents.ENDERMAN_TELEPORT),
        STONE(0xffce72,SoundEvents.RESPAWN_ANCHOR_CHARGE,SoundEvents.STONE_BREAK);
        final int color;
        final SoundEvent charge,strike;
        Element(int rgb,SoundEvent rise,SoundEvent hit){color=rgb;charge=rise;strike=hit;}
    }
    static Element element(String model){
        return switch(model){
            case "sol_aureon","aethon","saturn_ember_guard"->Element.SOLAR;
            case "ourion","uranus_dawnless_stag"->Element.FROST;
            case "jovian","jupiter_cyclops"->Element.STORM;
            case "nereion","neptune_black_tide_guard"->Element.TIDE;
            case "gaia","typhon","earth_root_guard"->Element.ROOT;
            case "ares_varkhan","mars_war_boar","mercury_door_keeper"->Element.STEEL;
            case "vespera","venus_breath_counter","mercurios"->Element.VEIL;
            default->Element.STONE;
        };
    }
    final long start;
    final Element element;
    final float pitch;
    int previous=-1;
    int vfxPrev=-1;
    BossEffects(Cast c){
        start=c.start();element=element(c.model());
        pitch=.81f+.035f*Math.floorMod(c.move().id().hashCode(),7)-.04f*(c.phase()-1);
    }
    static String floorSprite(Element el){
        return switch(el){
            case TIDE -> "sea_foam_puff_4f";
            case FROST -> "cold_mist";
            case SOLAR -> "ash_wisp";
            case STONE,STEEL -> "heavy_dust_4f";
            default -> "earth_dust_4f";
        };
    }
    /** Layers 4A/4B/4C/4F & 6C: vector-driven particles, floor shock, bounce debris, and distance-attenuated impulse. */
    void vfx(Cast c,float t,List<Region> zones,Vec3 camera,Vec3 socket){
        int tick=(int)t;
        if(tick<=vfxPrev)return;
        int before=vfxPrev;
        vfxPrev=tick;
        var a=c.move();
        boolean support=a.support();
        int sheath=BossLayers.sheathRgb(c.model(),support);
        int core=BossLayers.coreRgb(c.model(),support);
        double bossDistSq=camera.distanceToSqr(c.x(),c.y()+1,c.z());
        // Layer 4A: inward Kepler spiral motes during wind-up (0 -> lock)
        if(socket!=null&&bossDistSq<=48*48&&tick<a.lock()&&tick%4==0&&SpellMotion.quality()>=1){
            SolVfxEngine.spawnSpiralPull(socket,sheath,support?4:6,Math.max(1.4,c.range()*1.2),1.6);
        }
        // Layer 6C: crisp lock cue stretched spark burst
        int cue=Math.max(a.lock(),a.hit()-6);
        if(before<cue&&tick>=cue&&tick<a.hit()&&socket!=null&&bossDistSq<=48*48){
            SolVfxEngine.spawnStretchedBurst(socket,new Vec3(0,1,0),core,6,0.24f,1.1f);
        }
        // Layers 4B, 4C, 4F & 6C on impact beats (strictly preserving ring:* empty safe centers!)
        for(var r:zones){
            int hit=a.hit()+r.delay();
            if(before>=hit||tick<hit||tick-hit>3)continue;
            double distSq=camera.distanceToSqr(r.cx(),c.y(),r.cz());
            if(distSq>48*48)continue;
            double px=r.cx(),pz=r.cz();
            if(r.inner()>0){
                double midR=(r.inner()+r.reach())*.5;
                px=r.x()+Math.sin(r.yaw())*midR;
                pz=r.z()+Math.cos(r.yaw())*midR;
            }
            Vec3 impact=new Vec3(px,c.y()+.12,pz);
            boolean first=r.delay()==0;
            boolean heavy=a.hit()>=30||c.phase()>=2;
            Vec3 dir=r.width()>0?new Vec3(Math.sin(r.yaw()),.35,Math.cos(r.yaw())):new Vec3(0,1,0);
            int sparkCount=SpellMotion.quality()==0?4:(heavy?14:9);
            SolVfxEngine.spawnStretchedBurst(impact.add(0,.35,0),dir,first?core:sheath,sparkCount,heavy?.38f:.28f,r.width()>0?.55f:1.35f);
            SolVfxEngine.spawnBossFloorShock(impact,r.inner()>0?Math.max(1.2,r.reach()-r.inner()):r.reach(),sheath,floorSprite(element),heavy?14:8);
            if(first&&!support){
                if(heavy)SolVfxEngine.spawnImpactDebris(impact,SpellMotion.quality()==0?3:7,c.phase()>=3?1.05f:.78f);
                SolVfxEngine.spawnImpactFlash(impact,heavy?3.4f:2.1f,core);
                SolVfxEngine.shakeNear(impact,heavy?.92f:.45f,heavy?10:6,36.0);
                // Wave 4 AAA Hit-Feel: visual micro-hitstop + directional spring camera recoil
                if(a.hit()>=40||c.phase()>=3)BossCinemaFx.triggerHitstop(c.uuid(),2);
                if(r.arc()<360&&r.width()<=0)BossCinemaFx.impulseSweep(impact,heavy?.95f:.55f,r.delay()%2==0?1:-1);
                else if(r.width()>0)BossCinemaFx.impulseSlam(impact,heavy?1.0f:.60f);
                else BossCinemaFx.impulseBlast(impact,heavy?1.0f:.65f);
            }
        }
    }
    private static void play(SoundEvent event,double x,double y,double z,float volume,float pitch){
        var level=Minecraft.getInstance().level;
        if(level!=null)level.playLocalSound(x,y,z,event,SoundSource.HOSTILE,volume,pitch,false);
    }
    void sound(Cast c,float t,List<Region> zones,Vec3 camera){
        int tick=(int)t;
        if(tick<=previous)return;
        int before=previous;
        previous=tick;
        var a=c.move();
        boolean heal=a.support();
        if(before<0&&tick<Math.min(6,a.hit()))
            play(heal?SoundEvents.AMETHYST_BLOCK_CHIME:sol.BossSounds.cue(c.model(),"charge"),c.x(),c.y()+1,c.z(),.85f,pitch);
        int cue=Math.max(a.lock(),a.hit()-6);
        if(!heal&&before<cue&&tick>=cue&&tick<a.hit()&&cue>5)
            play(sol.BossSounds.cue(c.model(),"lock"),c.x(),c.y()+1,c.z(),.92f,1f);
        if(!heal&&before<a.end()&&tick>=a.end()&&tick<=a.end()+3)
            play(sol.BossSounds.cue(c.model(),"recovery"),c.x(),c.y()+1,c.z(),.78f,1f);
        Region nearest=null;
        double best=Double.MAX_VALUE;
        for(var r:zones){
            int hit=a.hit()+r.delay();
            if(before>=hit||tick<hit||tick-hit>3)continue;
            double distance=camera.distanceToSqr(r.cx(),c.y(),r.cz());
            if(distance<best){best=distance;nearest=r;}
        }
        if(nearest==null)return;
        double x=nearest.cx(),y=c.y()+.5,z=nearest.cz();
        if(heal){play(SoundEvents.BEACON_ACTIVATE,x,y,z,.8f,1.45f);return;}
        boolean first=nearest.delay()==0;
        if(first){
            boolean heavy=a.hit()>=40||c.phase()>=3;
            SoundEvent sig=sol.BossSounds.signatureStrike(c.model(),a.id());
            if(sig!=null){
                play(sig,x,y,z,1.35f,1f);
            }else{
                SoundEvent customStrike=sol.BossSounds.strikeCustom(c.model());
                if(customStrike!=null)play(customStrike,x,y,z,heavy?1.25f:1f,pitch);
                else play(element.strike,x,y,z,1.15f,pitch);
            }
        }else{
            play(element.strike,x,y,z,.62f,pitch+.22f);
        }
    }

}
