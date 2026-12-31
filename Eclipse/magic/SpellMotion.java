package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;

public final class SpellMotion {
    private static ClientLevel world;
    static final Map<Integer,Action> actions=new HashMap<>();
    private static final Map<Integer,Action> awakenings=new HashMap<>();
    private static final Map<Integer,Deque<Frame>> history=new HashMap<>();
    private static final Map<Integer,Long> hitAudio=new HashMap<>();
    private static final Map<Integer,Long> hits=new HashMap<>();
    record Frame(Vec3 pos,float yaw,float walk,float speed) {}
    static final class Action {
        final String key, skill;
        final int slot, color, length, peak;
        int age;
        boolean skipped,interrupted;
        int race,tier;
        double arcScale=-1,returnTurn=Double.NaN;
        CineTimeline film=CineTimeline.POWER;
        Action(int race,int tier){
            this.race=race;this.tier=tier;film=CineTimeline.tier(tier);
            key="race_"+race;skill="";slot=0;color=RaceEvolveClientFx.color(race);
            length=film.length();peak=film.peak();
        }
        float filmFrame(float t){
            return race==0?CineTimeline.modelTime(t):t<peak?17*t/peak:
                t<film.returnAt()?17+51*(t-peak)/(film.returnAt()-peak):68+8*(t-film.returnAt())/(length-film.returnAt());
        }
        int hurt=-1;
        float facing;
        net.minecraft.client.CameraType initial;
        Action(SolMagicRegistry.PowerSpec spec,int slot,int length,int peak){
            this.key=spec.slug(); this.skill=slot==0?"":spec.skills().get(slot-1).slug(); this.slot=slot; this.color=spec.themeColor();
            this.length=length; this.peak=peak;
        }
        boolean hasMeleeModel(){
            return skill.equals("xe_moi")||skill.equals("vuot_nang")||skill.equals("chup_troi");
        }
        float envelope(float pt){
            float t=age+pt;
            return Mth.clamp(Math.min(t/Math.max(1,peak),1-(t-peak)/(length-peak)),0,1);
        }
    }
    private static int quality=1,particles;
    private static final Map<String,Long> lastAudio=new HashMap<>();
    static void contact(Vec3 from,Vec3 to,String key,int color,int strength){
        if(FxOptions.Layer.SPARK.value==0||world==null||world.getGameTime()==0)return;
        var player=Minecraft.getInstance().player;
        if(player==null||to.distanceToSqr(player.position())>48*48)return;
        var hit=world.clip(new net.minecraft.world.level.ClipContext(from,to.add(0,-.16,0),
            net.minecraft.world.level.ClipContext.Block.COLLIDER,
            net.minecraft.world.level.ClipContext.Fluid.ANY,player));
        if(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS)return;
        Vec3 point=hit.getLocation();
        var block=world.getBlockState(hit.getBlockPos());
        var fluid=block.getFluidState();
        ParticleOptions material=fluid.is(net.minecraft.tags.FluidTags.WATER)?ParticleTypes.SPLASH:
            fluid.is(net.minecraft.tags.FluidTags.LAVA)?ParticleTypes.LAVA:
            block.getSoundType()==net.minecraft.world.level.block.SoundType.METAL?ParticleTypes.ELECTRIC_SPARK:
            new BlockParticleOption(ParticleTypes.BLOCK,block);
        var normal=Vec3.atLowerCornerOf(hit.getDirection().getNormal());
        for(int i=0;i<budget(strength*3)&&particles<budget(56);i++){
            var v=normal.scale(.16).add(world.random.nextGaussian()*.09,world.random.nextDouble()*.16,world.random.nextGaussian()*.09);
            world.addParticle(material,point.x,point.y,point.z,v.x,v.y,v.z);
            particles++;
        }
        burst(world,point,color,key,4+strength);
        if(point.distanceToSqr(player.position())<100)kick(key,.19f*strength);
        if(world.getGameTime()-lastAudio.getOrDefault(key,-100L)>4) {
            lastAudio.put(key,world.getGameTime());
            MagicAudio.layer("impact",key,point,.39f);
        }
    }
    private static boolean shake=true, zoom=true;
    private static float force;
    private static String impulse="";
    // Epic Fight normally replaces the whole player renderer. Yield to the
    // vanilla skeleton only during SOL gestures and beast transformations.
    private static class EpicAnimation {
        static void install(){
            yesman.epicfight.api.client.event.EpicFightClientEventHooks.Render.VALIDATE_PLAYER_MODEL_TO_RENDER.registerEvent(event->{
                var p=event.getPlayerPatch().getOriginal();
                var cinematic=awakening(p.getId());
                if(cinematic!=null&&!cinematic.interrupted){event.setShouldRender(false);return;}
                var scale=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
                if(scale!=null)for(String key:BeastPowersServer.POWER_IDS)
                    if(scale.getModifier(BeastPowersServer.formId(key))!=null){event.setShouldRender(false);break;}
            });
        }
    }
    private static final java.nio.file.Path FX_FILE=net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("sol-magic-fx.properties");
    public static int quality(){return quality;}
    public static boolean shaking(){return shake;}
    static boolean zooming(){return zoom;}
    public static boolean reduced(){return SolMagicClient.reducedFlash;}
    private static void loadOptions(){
        if(!java.nio.file.Files.isRegularFile(FX_FILE))return;
        Properties opts=new Properties();
        try(var in=java.nio.file.Files.newInputStream(FX_FILE)){
            opts.load(in);
            FxOptions.read(opts);
            AwakenFilm.enabled=Boolean.parseBoolean(opts.getProperty("camera","true"));
            quality=Math.clamp(Integer.parseInt(opts.getProperty("quality","1")),0,2);
            shake=Boolean.parseBoolean(opts.getProperty("shake","true"));
            zoom=Boolean.parseBoolean(opts.getProperty("fov","true"));
            SolMagicClient.reducedFlash=Boolean.parseBoolean(opts.getProperty("reducedFlash","false"));
        }catch(java.io.IOException|IllegalArgumentException ex){System.err.println("[SOL FX] "+ex);}
    }
    public static String change(String opt){
        String result=switch(opt){
            case "camera" -> "Camera thức tỉnh "+((AwakenFilm.enabled=!AwakenFilm.enabled)?"bật":"tắt");
            case "shake" -> "Rung camera "+((shake=!shake)?"bật":"tắt");
            case "fov" -> "Thay đổi FOV "+((zoom=!zoom)?"bật":"tắt");
            case "flash" -> "Giảm chớp sáng "+((SolMagicClient.reducedFlash=!SolMagicClient.reducedFlash)?"bật":"tắt");
            default -> {
                quality=List.of("low","standard","cinematic").indexOf(opt);
                yield "SOL FX · "+opt;
            }
        };
        saveOptions();
        return result;
    }
    public static boolean zoomEnabled(){return zoom;}
    static void saveOptions(){
        Properties props=new Properties();
        FxOptions.write(props);
        props.setProperty("camera",String.valueOf(AwakenFilm.enabled));
        props.setProperty("quality",String.valueOf(quality));
        props.setProperty("shake",String.valueOf(shake));
        props.setProperty("fov",String.valueOf(zoom));
        props.setProperty("reducedFlash",String.valueOf(SolMagicClient.reducedFlash));
        try(var out=java.nio.file.Files.newOutputStream(FX_FILE)){
            props.store(out,"SOL Magic");
        }catch(java.io.IOException ex){System.err.println("[SOL FX] "+ex);}
    }
    static void install(){
        loadOptions();
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderHandEvent e)->{
            if(AwakenFilm.playing())e.setCanceled(true);
        });
        if(net.neoforged.fml.ModList.get().isLoaded("epicfight")) EpicAnimation.install();
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((RegisterClientCommandsEvent e)->{
            var root=net.minecraft.commands.Commands.literal("solfx");
            for(String opt:List.of("low","standard","cinematic","shake","fov","flash","camera")){
                root.then(net.minecraft.commands.Commands.literal(opt).executes(ctx->{
                    String result=change(opt);
                    Minecraft.getInstance().player.displayClientMessage(net.minecraft.network.chat.Component.literal(result),true);
                    return 1;
                }));
            }
            e.getDispatcher().register(root);
        });
        bus.addListener((ViewportEvent.ComputeCameraAngles e)->{
            if(quality==0||!shake||force<.01||world==null||SolMagicClient.reducedFlash||AwakenFilm.detached())return;
            var mc=Minecraft.getInstance();
            if(mc.player==null)return;
            Action action=actions.get(mc.player.getId());
            if(action==null||action.slot<3||!action.key.equals(impulse))return;
            double f=(action.age+e.getPartialTick()-action.peak)/8;
            if(f<0||f>=1)return;
            float spring=(float)(Math.cos(f*5.87)*(1-f)*(1-f)*Math.min(.89,force));
            switch(impulse){
                case "cat_khong_gian","kiem_linh","gio","roc","fenrir" -> e.setRoll(e.getRoll()+spring*(action.slot==5?2.45f:1.42f));
                case "trong_luc","thach","hat_nhan","cu_the" -> e.setPitch(e.getPitch()+spring);
                default -> e.setPitch(e.getPitch()-.56f*spring);
            }
        });
        bus.addListener((ViewportEvent.ComputeFov e)->{
            if(world!=null&&quality!=0&&zoom&&!SolMagicClient.reducedFlash&&e.usedConfiguredFov()&&!AwakenFilm.detached())
                e.setFOV(e.getFOV()+Afterglow.punch(world.getGameTime()+e.getPartialTick())+GuardFxClient.fovOffset(world.getGameTime()+e.getPartialTick()));
        });
    }
    static int budget(int n){return SolMagicClient.reducedFlash||quality==0?Math.max(2,n/2):quality==2?n*3/2:n;}
    private static void kick(String name,float amount){
        if(amount>force){force=amount;impulse=name;}
    }
    static Action action(int id){return actions.get(id);}
    static void endPreview(int id){awakenings.remove(id);}
    static Action awakening(int id){return awakenings.get(id);}
    static void beginFilm(int id,Action a,boolean self) {
        a.skipped=!self;awakenings.put(id,a);
    }
    static void accept(SolMagicNet.Motion m) {
        var mc=Minecraft.getInstance();
        var spec=SolMagicRegistry.power(m.power());
        if(mc.level==null||spec==null||mc.player==null)return;
        if(m.slot()==0){
            var victim=mc.level.getEntity(m.victim());
            if(victim==null||hits.getOrDefault(m.victim(),-100L)+3>mc.level.getGameTime())return;
            if(mc.player.getId()==m.caster())Accents.hitAt=mc.player.tickCount;
            hits.put(m.victim(),mc.level.getGameTime());
            Vec3 p=victim.position().add(0,victim.getBbHeight()*.55,0);
            var attacker=mc.level.getEntity(m.caster());
            if(attacker!=null&&spec.awakeningPool()&&spec.slug().equals("kiem_linh")){
                boolean blocking=victim instanceof LivingEntity guard&&guard.isBlocking();
                Vec3 at=blocking?p.add(victim.getLookAngle().scale(.65)):p;
                Afterglow.add(at,attacker.getEyePosition(),spec.slug(),m.caster(),1,blocking?2:1);
            }
            burst(mc.level,p,spec.themeColor(),spec.slug(),14);
            if(victim instanceof LivingEntity living && living.isBlocking())
                burst(mc.level,p.add(living.getLookAngle().scale(.65)),0xfff5b5,"loi",8);
            if(victim==mc.player||m.caster()==mc.player.getId()) kick(spec.slug(),.29f);
            long now=mc.level.getGameTime();
            if(!Objects.equals(hitAudio.put(m.caster(),now),now)){
                if(spec.slug().equals("ho_linh") && ChargeFx.punching(m.caster()))
                    MagicAudio.cue("spirit_fist_contact",p,1);
                else MagicAudio.layer("impact",spec.slug(),p,.34f);
            }
            return;
        }
        int slot=m.slot();
        if(slot<1||slot>spec.skills().size())return;
        var source=mc.level.getEntity(m.caster());
        String skill=spec.skills().get(slot-1).slug();
        // Pulses and the delayed nuclear blast have their own authoritative events.
        if(source!=null && !skill.equals("giu_chot") && !skill.equals("luoi_to") && !skill.equals("tam_bao"))
            MagicAudio.play(m.power(),slot,source.getX(),source.getY(),source.getZ());
        actions.put(m.caster(),new Action(spec,slot,9+slot*3,2+slot));
        if(m.caster()==mc.player.getId())kick(spec.slug(),.1f+.05f*slot);
    }
    static void tick(Minecraft mc){
        if(mc.level!=world){
            Afterglow.clear();Accents.reset();world=mc.level; SolLayers.history.clear(); lastAudio.clear(); models.clear(); actions.clear();awakenings.clear();history.clear();hits.clear();hitAudio.clear();force=0;
            NaturalPowersRenderer.reset();AwakenClientFx.reset();FateRerollClientFx.reset();
            CutSpaceRenderer.reset();GravityRenderer.reset();
            V3PowersRenderer.reset();BeastModel.reset();ChargeFx.reset();SolVfxEngine.reset();
        }
        if(world==null||mc.player==null||mc.isPaused())return;
        force*=.74f; particles=0;
        hitAudio.entrySet().removeIf(en->en.getValue()!=world.getGameTime());
        hits.entrySet().removeIf(en->world.getGameTime()-en.getValue()>20);
        history.keySet().removeIf(id->!(world.getEntity(id) instanceof AbstractClientPlayer p)||p.distanceToSqr(mc.player)>4096);
        for(var p:world.players())if(p.distanceToSqr(mc.player)<4096){
            var frames=history.computeIfAbsent(p.getId(),ignored->new ArrayDeque<>());
            frames.addFirst(new Frame(p.position(),p.yBodyRot,p.walkAnimation.position(),p.walkAnimation.speed()));
            if(frames.size()>48)frames.removeLast();
        }
        Accents.tick(mc);
        advance(actions,mc);
        advance(awakenings,mc);
    }
    private static void advance(Map<Integer,Action> active,Minecraft mc){
        active.entrySet().removeIf(entry->{
            var e=world.getEntity(entry.getKey()); var a=entry.getValue();
            if(e==null||!e.isAlive()||++a.age>a.length)return true;
            if(e.isInvisibleTo(mc.player))return false;
            if(a.slot==0)return false;
            Vec3 chest=e.position().add(0,e.getBbHeight()*.64,0);
            Vec3 hand=chest.add(e.getLookAngle().scale(.92));
            if(!a.hasMeleeModel() && a.age<=3 && e.distanceToSqr(mc.player)<32*32)
                castTrace(a,chest,e.getLookAngle());
            if(!a.hasMeleeModel() && a.age<a.peak) {
                int count=budget(2);
                for(int i=0;i<count;i++){
                    double theta=a.age*.32+Math.PI*2*i/count;
                    Vec3 off=new Vec3(Math.cos(theta),.55*Math.sin(theta*3),Math.sin(theta))
                        .scale(.6*(1.-a.age/(double)a.peak));
                    mote(world,hand.add(off),a.color,.62f);
                }
            }
            if(a.age==a.peak){
                if(!a.hasMeleeModel() && !a.key.equals("cat_khong_gian"))burst(world,hand,a.color,a.key,4+a.slot*2);
                if(e==mc.player) kick(a.key,(.13f*a.slot)*switch(a.key){
                    case "moc","thuy","anh_sang"->.36f; case "thach","trong_luc","nemea"->1.3f;default->1;
                });
            }
            return false;
        });
    }
    // Short source accents only. The server-provided world geometry owns range and impact.
    private static void castTrace(Action a,Vec3 chest,Vec3 aim){
        Vec3 side=aim.cross(new Vec3(0,1,0)).normalize();
        if(side.lengthSqr()<.01)side=new Vec3(1,0,0);
        Vec3 up=side.cross(aim);
        double f=a.age/3.;
        int n=budget(5);
        for(int i=0;i<n;i++){
            double u=2.*i/(n-1)-1, theta=Math.PI*u;
            Vec3 radial=side.scale(Math.cos(theta)).add(up.scale(Math.sin(theta)));
            Vec3 pos=switch(a.skill){
                case "hoa_bo","thiem_bo","truot_bang","phong_bo","nhay_buoc","vo_suon","luan_thanh","buoc_theo_luoi","lan_bong","dot_kich_khe","bo_xuong" ->
                    chest.add(side.scale((i%2==0?1:-1)*.39)).add(0,-.4+.3*u,0).subtract(aim.scale(f*.6));
                case "roi_trieu","ghep_canh","vet_rach","luoi_gio","vuot_nang","xe_moi","hoan_linh","kiem_do","phi_kiem","phan_tuyen","khe_gay" ->
                    chest.add(aim.scale(1.25-.3*u*u)).add(side.scale(.77*u)).add(up.scale(.21*u+.22*f));
                case "mang_nuoc","vo_go","bam_dat","hop_linh","vo_kim","cu_hoa","dai_hinh","lang_hoa","su_hoa","ung_hoa","goi_linh","song_kich","tam_anh","bach_anh" ->
                    chest.add(.59*Math.sin(theta+f),f-.72,.59*Math.cos(theta+f));
                case "manh_suong","hat_gai","tach_quang","mat_san","xa_to","thoat_ap","doi_luong","hoa_quyen","thach_quyen","han_phong" ->
                    chest.add(aim.scale(.65+f)).add(side.scale(u*f*.84));
                default -> chest.add(aim.scale(.72+.66*f)).add(radial.scale(.34-.24*f));
            };
            mote(world,pos,a.color,.42f);
        }
    }
    static void mote(ClientLevel level,Vec3 pos,int color,float scale){
        if(FxOptions.Layer.SPARK.value==0||particles++>budget(56))return;
        level.addParticle(new DustParticleOptions(new Vector3f(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f),scale),pos.x,pos.y,pos.z,0,0,0);
    }
    static void burst(ClientLevel level,Vec3 c,int color,String key,int count){
        if(FxOptions.Layer.SPARK.value==0)return;
        var random=level.random;
        ParticleOptions type=switch(key){
            case "hoa"->ParticleTypes.SMALL_FLAME;case "loi"->ParticleTypes.ELECTRIC_SPARK;
            case "thuy"->ParticleTypes.SPLASH;case "bang"->ParticleTypes.SNOWFLAKE;
            case "moc"->ParticleTypes.CHERRY_LEAVES;case "bong_toi"->ParticleTypes.SQUID_INK;
            case "trong_luc","dich_chuyen"->ParticleTypes.REVERSE_PORTAL;
            case "thach","nemea"->ParticleTypes.POOF;case "gio","roc"->ParticleTypes.CLOUD;
            case "fenrir","ho_linh"->ParticleTypes.SOUL_FIRE_FLAME;default->ParticleTypes.END_ROD;
        };
        for(int i=0;i<budget(count)&&particles<budget(56);i++){
            Vec3 v=new Vec3(random.nextGaussian(),random.nextGaussian()+.3,random.nextGaussian()).scale(.13);
            if(i%3==0)mote(level,c.add(v.scale(2)),color,.88f);
            else {level.addParticle(type,c.x,c.y,c.z,v.x,v.y,v.z);particles++;}
        }
    }

    public static void hand(AbstractClientPlayer p,net.minecraft.world.InteractionHand hand,PoseStack ps,float pt){
        Action a=actions.get(p.getId());
        if(a==null&&AwakenFilm.detached())a=awakenings.get(p.getId());
        if(a==null||p.isUsingItem()||SolMagicClient.reducedFlash)return;
        boolean main=hand==net.minecraft.world.InteractionHand.MAIN_HAND;
        int sign=main==(p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT)?1:-1;
        float k=a.envelope(pt);
        float release=Mth.clamp((a.age+pt-a.peak+1)/3,0,1);
        if(a.slot==1&&!main)return;
        float sweep=switch(a.key){
            case "cat_khong_gian","to_tuyen","fenrir","gio" -> (release-.5f)*.74f;
            case "khe_gio","trong_luc","thuy" -> .18f*Mth.sin(k*4);
            default -> -.09f;
        };
        ps.translate(sign*sweep*k,k*(a.slot==5?.26:.13),k*(.15-release*.47));
        ps.mulPose(Axis.ZP.rotationDegrees(sign*k*(16+35*sweep)));
        ps.mulPose(Axis.XP.rotationDegrees(k*(a.slot==5?42:21)*(1-release)));
    }

    public static void pose(PlayerModel<?> model,LivingEntity e,float time){
        if(ChargeFx.live(e.getId())){
            model.rightArm.xRot=-1.55f-.5f*ChargeFx.progress(e.getId());
            model.rightArm.yRot=-.26f;
            model.rightSleeve.copyFrom(model.rightArm);
            return;
        }
        if(!(e instanceof AbstractClientPlayer)||e.isSleeping()||e.isPassenger()||e.isFallFlying())return;
        Action a=actions.get(e.getId());
        if(a==null)a=awakenings.get(e.getId());
        if(a==null)return;
        float t=a.age+Mth.clamp(time-e.tickCount,0,1);
        if(a.slot==0){if(!a.interrupted)AwakenFilm.pose(model,a.filmFrame(t));return;}
        float k=a.envelope(t-a.age);
        float release=Mth.clamp((t-a.peak+2)/4,0,1);
        float right=-1.7f,left=-.46f,spread=.28f,lean=.14f,twist=0;
        if(a.slot==5){
            right=left=-3.05f+1.5f*release;
            spread=.7f-.52f*release;
        }else if(a.key.equals("cat_khong_gian")||a.key.equals("to_tuyen")){
            left=a.slot==1?0:-1.55f;
            spread=-.44f+1.4f*release;
            twist=.64f-1.32f*release;
        }else if(a.key.equals("thach")||a.key.equals("trong_luc")||a.key.equals("moc")){
            right=-2.72f+2.4f*release;lean=.54f*release;
            left=-.84f;
        }else if(a.slot==3||a.key.equals("roc")||a.key.equals("gio")){
            right=left=.85f;lean=.56f;spread=.58f;
        }else if(a.slot==2||a.slot==4){
            left=-1.44f;right=-1.44f;spread=.92f-.87f*release;
        }else{
            right=-.42f-1.23f*release;twist=-.62f+.98f*release;
        }
        model.rightArm.xRot=Mth.lerp(k,model.rightArm.xRot,right);
        model.leftArm.xRot=Mth.lerp(k,model.leftArm.xRot,left);
        model.rightArm.zRot+=spread*k;model.leftArm.zRot-=spread*k;
        model.body.xRot+=lean*k; model.body.yRot+=twist*k;
        model.rightLeg.xRot+=.26f*k;model.leftLeg.xRot-=.26f*k;
        model.jacket.copyFrom(model.body);model.hat.copyFrom(model.head);
        model.leftSleeve.copyFrom(model.leftArm);model.rightSleeve.copyFrom(model.rightArm);
        model.leftPants.copyFrom(model.leftLeg);model.rightPants.copyFrom(model.rightLeg);
    }
    private static final Map<Boolean,PlayerModel<AbstractClientPlayer>> models=new HashMap<>();
    static void echo(PoseStack ps,MultiBufferSource buf,AbstractClientPlayer p,Vec3 pos,float yaw,
                     float swing,float speed,float size,int tint,boolean spirit){
        if(p.isInvisible()||p.isSpectator())return;
        var skin=p.getSkin();
        boolean slim=skin.model()==net.minecraft.client.resources.PlayerSkin.Model.SLIM;
        var model=models.computeIfAbsent(slim,k->new PlayerModel<>(Minecraft.getInstance().getEntityModels()
            .bakeLayer(k?ModelLayers.PLAYER_SLIM:ModelLayers.PLAYER),k));
        model.setupAnim(p,swing,speed,p.tickCount,0,0);
        pose(model,p,p.tickCount);
        if(spirit){
            model.rightArm.xRot=-1.5f;model.leftArm.xRot=-1.5f;
            model.rightArm.yRot=-.43f;model.leftArm.yRot=.43f;
            model.leftSleeve.copyFrom(model.leftArm);model.rightSleeve.copyFrom(model.rightArm);
        }
        ps.pushPose();
        ps.translate(pos.x,pos.y,pos.z);
        ps.mulPose(Axis.YP.rotationDegrees(180-yaw));
        ps.scale(-size,-size,size);
        ps.translate(0,-1.5,0);
        var texture=spirit?SolLayers.texture("ho_linh",true):skin.texture();
        model.renderToBuffer(ps,buf.getBuffer(RenderType.entityTranslucent(texture)),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,tint);
        ps.popPose();
    }
    static void projections(PoseStack ps, MultiBufferSource buf,SolMagicNet.NaturalVfxPayload d,Vec3 o,Vec3 end,Vec3 side,float t,float u){
        if(world==null||!(world.getEntity(d.caster()) instanceof AbstractClientPlayer p))return;
        int level=FxOptions.detail(FxOptions.Layer.ECHO,FxOptions.source(d.caster()));
        if(level<2||reduced()||t>12||d.durationTicks()>100)return;
        int slot=d.skillIndex();
        float fade=Math.min(1,(1-u)*4);
        int col=((int)(fade*175)<<24)|0xb9dfff;
        switch(d.powerId()){
            case "sol_phan_than","sol_bong_toi" -> { return; }
            case "sol_ho_linh" -> {return;}
            case "sol_khe_gio","sol_loi","sol_dich_chuyen" -> {
                if(d.powerId().equals("sol_dich_chuyen")?slot!=1&&slot!=2:slot!=3)return;
                var frames=history.get(d.caster());
                if(frames==null)return;
                int i=0;
                boolean rewind=d.powerId().equals("sol_khe_gio");
                for(var f:frames){
                    if(++i%3!=0)continue;
                    if(i>(level==2?6:12))break;
                    Vec3 point=rewind?f.pos:o.add(0,-1.15,0).lerp(end.add(0,-.7,0),1-i/24.);
                    if(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(point)<3)continue;
                    echo(ps,buf,p,point,f.yaw,f.walk,f.speed,1,((int)(fade*(160-i*5))<<24)|(rewind?0xffde8b:0x83deff),false);
                }
            }
        }
    }
    static void render(PoseStack ps,Vec3 camera,float pt){
        if(world==null||Minecraft.getInstance().player==null)return;
        var buffers=SolBlockModel.spellBuffers();
        ps.pushPose();ps.translate(-camera.x,-camera.y,-camera.z);
        Afterglow.render(new MagicScene(ps,buffers,1,0,0),pt);
        Accents.extras(new MagicScene(ps,buffers,1,world.getGameTime()%12000+pt,0),pt);
        for(var en:awakenings.entrySet()){
            if(!(world.getEntity(en.getKey()) instanceof AbstractClientPlayer p)||p.isInvisible())continue;
            Action a=en.getValue();
            if(a.age<a.peak||a.age>a.peak+53)continue;
            double q=(a.age+pt-a.peak)/54;
            float e=(float)Math.sin(q*Math.PI);
            Vec3 pos=p.getPosition(pt).add(0,AwakenFilm.lift(p,pt),0);
            if(a.key.equals("phan_than")){
                int n=budget(8);
                for(int i=0;i<n;i++){
                    double theta=i*Math.PI*2/n;
                    echo(ps,buffers,p,pos.add(3*e*Math.cos(theta),0,3*e*Math.sin(theta)),90+(float)Math.toDegrees(theta),
                        i+(float)q*8,.61f,1,((int)(e*152)<<24)|0xbedcff,false);
                }
            }
        }
        ps.popPose();buffers.endBatch();
    }
    static void screen(GuiGraphics g,float pt){
        var p=Minecraft.getInstance().player;
        if(p==null||SolMagicClient.reducedFlash)return;
        var a=awakenings.get(p.getId());
        if(a==null)a=actions.get(p.getId());
        if(a==null||a.slot==0)return;
        // CutSpace owns its world-space accents. Avoid the generic screen-wide
        // flash and edge gradients writing over the gauges at the cast peak.
        if(a.slot!=0 && a.key.equals("cat_khong_gian"))return;
        int w=g.guiWidth(),h=g.guiHeight();
        float intensity=a.envelope(pt)*(a.slot==0?1:a.slot*.085f);
        int tint=((int)(intensity*88)<<24)|(a.color&0xffffff);
        g.fillGradient(0,0,w,h/6,tint,0);
        g.fillGradient(0,h-h/6,w,h,0,tint);
        float dt=a.age+pt-a.peak;
        if(dt>=0&&dt<3){
            int color=a.key.equals("cat_khong_gian")?0x14131a:a.color;
            g.fill(0,0,w,h,((int)(intensity*(3-dt)*14)<<24)|(color&0xffffff));
        }
        if(a.slot!=0 || !(a.key.equals("gio")||a.key.equals("roc")||a.key.equals("cat_khong_gian")))return;
        int n=budget(12);
        for(int i=0;i<n;i++){
            double angle=2*Math.PI*i/n;
            double r=.54-.14*intensity+.035*Math.sin(i*3+a.age*.14);
            int x=(int)(w*(.5+r*Math.cos(angle))),y=(int)(h*(.5+r*Math.sin(angle)));
            g.pose().pushPose();
            g.pose().translate(x,y,0);
            g.pose().mulPose(Axis.ZP.rotation((float)Math.atan2(y-h*.5,x-w*.5)));
            int len=switch(a.key){case "loi","cat_khong_gian","to_tuyen"->24;case "thuy","moc"->4;default->12;};
            g.fill(0,0,len,1,tint);
            g.pose().popPose();
        }
    }
}
