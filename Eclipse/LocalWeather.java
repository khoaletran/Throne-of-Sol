package sol;

import net.minecraft.client.*;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;
import static java.lang.Math.*;

final class LocalWeather {
    static final DustParticleOptions sulphur=new DustParticleOptions(new Vector3f(1,.89f,.44f),.65f);
    static final DustParticleOptions sand=new DustParticleOptions(new Vector3f(.86f,.32f,.14f),1.3f);
    private static boolean installed;
    static void install(){
        if(installed)return;
        installed=true;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e)->tick());
        NeoForge.EVENT_BUS.addListener((ViewportEvent.RenderFog e)->{
            var m=Minecraft.getInstance();var l=m.level;int i=Climate.world(l);
            if(i<0||e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN||e.getType()!=FogType.NONE||m.player==null||
                m.player.hasEffect(MobEffects.BLINDNESS)||m.player.hasEffect(MobEffects.DARKNESS))return;
            var pos=e.getCamera().getBlockPosition();
            boolean low=pos.getY()<Climate.height[i]+5;
            boolean gale=Climate.squall(i,l.getGameTime());
            float far=switch(i){
                case 1->low?63:126;
                case 2->gale?88:165;
                case 3->low?91:160;
                case 5->low?95:155;
                case 6->Climate.deep(i,pos)?(water(pos)?54:150):low?80:126;
                case 7->Climate.forest(pos)&&low&&green(pos)?108:999;
                default->999;
            };
            if(Climate.court(i,pos))far=max(90,far);
            if(far>=e.getFarPlaneDistance())return;
            e.setNearPlaneDistance(far*.24f);e.setFarPlaneDistance(far);e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeFogColor e)->{
            var m=Minecraft.getInstance();int i=Climate.world(m.level);
            if(i<0||i==7||m.player==null||e.getCamera().getFluidInCamera()!=FogType.NONE||
               m.player.hasEffect(MobEffects.BLINDNESS)||m.player.hasEffect(MobEffects.DARKNESS))return;
            int c=Climate.deep(i,e.getCamera().getBlockPosition())?0x162738:PlanetSky.rim[i];
            e.setRed((c>>16)/255f);e.setGreen((c>>8&255)/255f);e.setBlue((c&255)/255f);
        });
    }
    static boolean water(BlockPos b){
        var l=Minecraft.getInstance().level;
        for(var d:Direction.Plane.HORIZONTAL)if(l.getBlockState(b.relative(d,2).below()).is(Blocks.WATER))return true;
        return false;
    }
    static boolean green(BlockPos b){
        var l=Minecraft.getInstance().level;
        for(var d:Direction.Plane.HORIZONTAL){
            var a=l.getBlockState(b.relative(d,2).below());
            if(a.is(BlockTags.LOGS)||a.is(BlockTags.LEAVES)||a.is(Blocks.MOSS_BLOCK)||a.is(Blocks.GRASS_BLOCK))return true;
        }
        return false;
    }
    static boolean hot(BlockPos b){
        var l=Minecraft.getInstance().level;
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)for(int h=-2;h<=1;h++){
            var state=l.getBlockState(b.offset(x,h,z));
            if(state.is(Blocks.LAVA)||state.is(Blocks.MAGMA_BLOCK)||state.is(Blocks.FIRE)||state.is(Blocks.BLAST_FURNACE))return true;
        }
        return false;
    }
    static void sound(BlockPos b,SoundEvent s,float vol,float pitch){
        Minecraft.getInstance().level.playLocalSound(b.getX(),b.getY(),b.getZ(),s,SoundSource.WEATHER,vol,pitch,false);
    }
    static long wetUntil;
    static void tick(){
        var m=Minecraft.getInstance();var p=m.player;var l=m.level;int i=Climate.world(l);
        if(p==null){wetUntil=0;return;}
        if(m.isPaused()||i<0)return;
        var b=p.blockPosition();long t=l.getGameTime();
        if(wetUntil>t+360)wetUntil=0;
        if(i==7&&!Climate.forest(b))return;
        boolean outside=l.canSeeSky(b.above())&&!Climate.deep(i,b);
        boolean gust=Climate.squall(i,t),court=Climate.court(i,b);
        if(i==7&&(l.isRaining()||gust))wetUntil=t+360;
        if(i==3&&outside&&t%157==32&&Climate.squall(i,t-32))sound(b,SoundEvents.LIGHTNING_BOLT_THUNDER,court?.06f:.28f,.78f);
        if(t%2!=0)return;
        var rng=l.random;
        boolean jet=i==0&&t%10==0&&hot(b);
        boolean grove=i==4&&green(b);
        if(t%80==0){
            if(jet)sound(b,SoundEvents.FURNACE_FIRE_CRACKLE,.32f,.74f);
            if(i==1&&gust)sound(b,outside?SoundEvents.WEATHER_RAIN:SoundEvents.COPPER_HIT,outside?.24f:.12f,.84f);
            if(i==2&&!outside&&b.distSqr(new BlockPos(-37,172,-43))<225||i==5&&!outside)sound(b,SoundEvents.GLASS_HIT,.12f,.54f);
            if(outside&&(i==3||i==4&&!grove||i==5||i==6))sound(b,SoundEvents.ELYTRA_FLYING,gust?.21f:.09f,.6f);
            if(i==7&&gust&&!l.isRaining())sound(b,outside?SoundEvents.WEATHER_RAIN:SoundEvents.WEATHER_RAIN_ABOVE,.16f,1);
            if(i==6&&!outside)sound(b,SoundEvents.POINTED_DRIPSTONE_DRIP_WATER,.23f,.72f);
            if(i==8&&outside&&!court)sound(b,SoundEvents.FURNACE_FIRE_CRACKLE,.22f,.52f);
        }
        if(!outside){
            if(i==2&&b.distSqr(new BlockPos(-37,172,-43))<225&&t%10==0)l.addParticle(ParticleTypes.CLOUD,p.getX()+1,p.getY()+.3,p.getZ(),.01,.01,0);
            if(i==6&&water(b)&&t%12==0)l.addParticle(ParticleTypes.CLOUD,p.getX()+2,p.getY()-.2,p.getZ(),0,.01,0);
            if(i==7&&t<wetUntil&&t%6==0){
                var leaf=b.offset(rng.nextInt(7)-3,3+rng.nextInt(4),rng.nextInt(7)-3);
                if(l.getBlockState(leaf).is(BlockTags.LEAVES)&&l.isEmptyBlock(leaf.below()))
                    l.addParticle(ParticleTypes.FALLING_WATER,leaf.getX()+.5,leaf.getY()-.1,leaf.getZ()+.5,0,-.1,0);
            }
            if(!jet)return;
        }
        int count=gust&&!court?6:2;
        for(int n=0;n<count;n++){
            double x=p.getX()+rng.nextDouble()*18-9,z=p.getZ()+rng.nextDouble()*18-9,y=p.getY()+rng.nextDouble()*4;
            if(i==1||i==3||i==6)y+=3;
            var a=BlockPos.containing(x,y,z);
            if(!l.isEmptyBlock(a)||!jet&&(!l.canSeeSky(a)||!l.canSeeSky(a.below(2))))continue;
            ParticleOptions type=switch(i){
                case 0->jet?ParticleTypes.ASH:null;
                case 1->gust?sulphur:null;
                case 2->(gust||t%10==0)&&l.isEmptyBlock(a.west(3))?sand:null;
                case 3,6->gust?ParticleTypes.RAIN:null;
                case 7->gust&&!l.isRaining()?ParticleTypes.RAIN:null;
                case 4->t%18==0?(grove?ParticleTypes.CLOUD:ParticleTypes.END_ROD):null;
                case 5->gust&&!court?ParticleTypes.SNOWFLAKE:null;
                case 8->!court&&t%10==0?ParticleTypes.ASH:null;
                default->null;
            };
            if(type==null)continue;
            var particle=m.particleEngine.createParticle(type,x,y,z,0,0,0);
            if(particle!=null){
                if(i==1||i==3||i==6)particle.setParticleSpeed(i==3?.22:.015,-.55,0);
                if(i==2||i==5)particle.setParticleSpeed(.27,-.03,.04);
            }
        }
    }
}
