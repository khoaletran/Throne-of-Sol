package sol.magic;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

final class MagicAudio {
    static void cue(String name,net.minecraft.world.phys.Vec3 c,float pitch){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||mc.player.distanceToSqr(c)>2304)return;
        mc.level.playLocalSound(c.x,c.y,c.z,SoundEvent.createVariableRangeEvent(ResourceLocation.parse("solrpg:magic."+name)),
            SoundSource.PLAYERS,.68f,pitch,false);
    }
    static void layer(String kind,String slug,net.minecraft.world.phys.Vec3 c,float volume){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||c.distanceToSqr(mc.player.position())>1024)return;
        var key=ResourceLocation.parse("solrpg:magic."+kind+"_"+slug);
        mc.level.playLocalSound(c.x,c.y,c.z,SoundEvent.createVariableRangeEvent(key),SoundSource.PLAYERS,
            volume,.97f+mc.level.random.nextFloat()*.06f,false);
    }
    static void play(String power,int slot,double x,double y,double z) {
        var level = Minecraft.getInstance().level;
        var spec = SolMagicRegistry.power(power);
        if (level == null || spec == null || slot < 1 || slot > spec.skills().size()) return;
        var key = ResourceLocation.parse("solrpg:magic."+spec.skills().get(slot==5&&BeastPowersServer.POWER_IDS.contains(power)?3:slot-1).id());
        level.playLocalSound(x,y,z,SoundEvent.createVariableRangeEvent(key),
            SoundSource.PLAYERS,slot == 5 ? .72f : .46f,1,false);
    }
}
