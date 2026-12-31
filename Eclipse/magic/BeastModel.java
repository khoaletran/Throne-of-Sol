package sol.magic;

import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class BeastModel {
    private record Action(String key,String clip,long start,float duration){}
    private static final HashMap<Integer,Action> actions=new HashMap<>();
    private static final HashMap<Integer,Integer> swingCount=new HashMap<>();
    private static final HashMap<Integer,Boolean> wasSwinging=new HashMap<>();
    private static int last=-1;
    static void reset(){actions.clear();swingCount.clear();wasSwinging.clear();last=-1;}
    static void tick(Minecraft mc){
        if(mc.player==null||mc.level==null){actions.clear();last=-1;return;}
        long now=mc.level.getGameTime();
        actions.values().removeIf(a->now-a.start>=a.duration);
        if(mc.player.getAttribute(Attributes.SCALE).getModifier(BeastPowersServer.formId("sol_roc"))==null){last=-1;return;}
        int mode=mc.screen!=null?0:mc.options.keyJump.isDown()?1:mc.options.keyShift.isDown()?2:0;
        if(mode!=last||mc.player.tickCount%5==0)PacketDistributor.sendToServer(new SolMagicNet.Wing((byte)mode));
        last=mode;
    }
    static void action(SolMagicNet.Motion m){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        String key=m.power().substring(4);
        String clip=switch(key){
            case "fenrir"->switch(m.slot()){case 3,5->"jump_leap";case 2,8->"attack_claw_l";case 9->"attack_claw_r";case 10->"attack_bite";default->"howl";};
            case "nemea"->switch(m.slot()){case 1,8->"attack_swipe";case 9->"attack_bite";case 2->"charge_ram";case 5->"attack_slam";default->"roar";};
            default->switch(m.slot()){case 3->"dive_bomb";case 8,9->"attack_talon";case 1,4->"screech";default->"wing_gust";};
        };
        var mesh=SolBlockModel.get(key);
        if(mesh!=null&&mesh.clips.containsKey(clip))
            actions.put(m.caster(),new Action(key,clip,level.getGameTime(),mesh.clips.get(clip).ticks));
    }
    static net.minecraft.world.phys.Vec3 tip(net.minecraft.world.entity.Entity entity,String key,float pt,int bone,net.minecraft.world.phys.Vec3 fallback){
        if(!(entity instanceof net.minecraft.client.player.AbstractClientPlayer p)||!BeastPowersServer.POWER_IDS.contains("sol_"+key))return fallback;
        var scale=p.getAttribute(Attributes.SCALE);
        if(scale==null||scale.getModifier(BeastPowersServer.formId("sol_"+key))==null)return fallback;
        var mesh=SolBlockModel.get(key);
        if(mesh==null||mesh.bones==null||bone>=mesh.bones.length)return fallback;
        var a=actions.get(p.getId());
        float h=key.equals("nemea")?2.2f:key.equals("roc")?2.1f:1.85f;
        String clip=key.equals("roc")?"idle_perch":"idle";
        float age=p.tickCount+pt;
        if(a!=null&&a.key.equals(key)){clip=a.clip;age=p.level().getGameTime()-a.start+pt;}
        return p.getPosition(pt).add(SolBlockModel.socket(mesh,clip,age,bone,h*p.getScale()/mesh.height,-Mth.rotLerp(pt,p.yBodyRotO,p.yBodyRot),null));
    }
    static void render(RenderPlayerEvent.Pre e){
        var p=e.getEntity();
        if(p.isInvisible()||p.isSpectator())return;
        for(String power:BeastPowersServer.POWER_IDS){
            String key=power.substring(4);
            if(p.getAttribute(Attributes.SCALE).getModifier(BeastPowersServer.formId(power))==null)continue;
            var mesh=SolBlockModel.get(key);
            if(mesh==null)return;
            float pt=e.getPartialTick(),age=p.tickCount+pt;
            boolean moving=p.walkAnimation.speed(pt)>.04;
            String clip=switch(key){
                case "fenrir"->!p.onGround()?"jump_leap":moving?"run_sprint":"idle";
                case "nemea"->p.isSprinting()&&moving?"run_gallop":moving?"walk_heavy":"idle";
                default->p.onGround()?(moving?"walk_talon":"idle_perch"):p.getDeltaMovement().y>.12?"fly_flap":"fly_glide";
            };
            boolean sw=p.swinging;
            boolean prevSw=wasSwinging.getOrDefault(p.getId(),false);
            wasSwinging.put(p.getId(),sw);
            if(sw&&!prevSw&&actions.get(p.getId())==null){
                int n=swingCount.merge(p.getId(),1,Integer::sum)-1;
                String swClip=switch(key){
                    case "fenrir"->switch(n%3){case 0->"attack_claw_l";case 1->"attack_claw_r";default->"attack_bite";};
                    case "nemea"->(n%2==0)?"attack_swipe":"attack_bite";
                    default->"attack_talon";
                };
                if(mesh.clips.containsKey(swClip))
                    actions.put(p.getId(),new Action(key,swClip,p.level().getGameTime(),mesh.clips.get(swClip).ticks));
            }
            var a=actions.get(p.getId());
            if(a!=null&&a.key.equals(key)){clip=a.clip;age=p.level().getGameTime()-a.start+pt;}
            else if(clip.equals("jump_leap"))age=(float)Math.clamp(6-p.getDeltaMovement().y*7,0,13);
            float h=key.equals("nemea")?2.2f:key.equals("roc")?2.1f:1.85f;
            SolBlockModel.renderClip(key,e.getPoseStack(),e.getMultiBufferSource(),h*p.getScale()/mesh.height,
                -Mth.rotLerp(pt,p.yBodyRotO,p.yBodyRot),0,0,1,e.getPackedLight(),false,clip,age);
            e.setCanceled(true);
            return;
        }
    }
}
