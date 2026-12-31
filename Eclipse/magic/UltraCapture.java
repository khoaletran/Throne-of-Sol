package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Offline renderer fixture. Only enabled by -Dsol.ultra.capture=true in UltraFlat. */
final class UltraCapture {
    record Shot(SolMagicRegistry.PowerSpec school,int slot,int quality,boolean first){
        String name(){
            return slot==6?"sol_awakening_fx-"+school.slug():slot==7?"sol_fate_reroll_fx":
                slot==5?school.passive().id():school.skills().get(slot).id();
        }
    }
    static final java.util.List<Shot> jobs=new java.util.ArrayList<>();
    static final String run=System.getProperty("sol.ultra.run","big1");
    static int lastQuality=-1,started;
    static void plan(){
        var all=SolMagicRegistry.readyPowers();
        for(String id:new String[]{"sol_hoa","sol_cat_khong_gian","sol_hat_nhan","sol_trong_luc"})jobs.add(new Shot(SolMagicRegistry.power(id),4,2,false));
        for(var p:all)for(int i=0;i<5;i++){
            jobs.add(new Shot(p,i,1,false));
            if(i==4||p.skills().get(i).id().equals("sol_quang_xa")||p.skills().get(i).placement()==SolMagicRegistry.Placement.BODY)jobs.add(new Shot(p,i,1,true));
        }
        for(var p:all)jobs.add(new Shot(p,5,1,false));
        for(String id:new String[]{"sol_hoa","sol_cat_khong_gian","sol_hat_nhan","sol_trong_luc"})jobs.add(new Shot(SolMagicRegistry.power(id),4,0,false));
        for(var p:all)jobs.add(new Shot(p,6,1,false));
        jobs.add(new Shot(SolMagicRegistry.power("sol_roc"),7,1,false));
    }
    static int job,frame=-120,peak,faces,base;
    static long start,baseline;
    static int reel,castIndex,requested=-1,ack=-1;
    static final String[] ACTUAL={"sol_hoa","sol_loi","sol_bang","sol_anh_sang"};
    static boolean fixture(Minecraft mc){
        String world=System.getProperty("sol.ultra.gameplay","");
        var server=mc.getSingleplayerServer();
        return (world.equals("UltraIVA")||world.equals("UltraIVB")) && server!=null
            && server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().normalize()
              .equals(mc.gameDirectory.toPath().resolve("saves").resolve(world).toAbsolutePath().normalize());
    }
    // A disposable local flat save, never a multiplayer or player's existing world.
    static void gameplay(Minecraft mc){
        var p=mc.player;
        int tick=p.tickCount;
        if(tick-started<106)return;
        if(castIndex>=ACTUAL.length||tick-started>340){mc.stop();return;}
        if(requested<0){
            var at=p.position().add(7,1,1);
            var stand=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,at.x,at.y,at.z);
            stand.xo=stand.xOld=at.x;stand.yo=stand.yOld=at.y;stand.zo=stand.zOld=at.z;
            stand.setYHeadRot(131);stand.yHeadRotO=131;stand.setYRot(131);stand.yRotO=131;
            stand.setXRot(8);stand.xRotO=8;
            mc.setCameraEntity(stand);
            requested=tick;
            String school=ACTUAL[castIndex];
            var server=mc.getSingleplayerServer();
            var uuid=p.getUUID();
            server.execute(()->{
                var actor=server.getPlayerList().getPlayer(uuid);
                boolean ok=actor!=null && SolPlayerMagic.setPower(actor,school) && SolPlayerMagic.activateSlot(actor,0);
                System.out.println("ULTRA_CAST "+school+" "+ok);
                mc.execute(()->{if(mc.player!=null)ack=mc.player.tickCount;});
            });
        }
        if(ack>=0&&tick-ack>=4){
            pending=run+"-actual-"+ACTUAL[castIndex]+".png";
            ack=-1;
        }
        if(tick-requested>30){castIndex++;requested=-1;}
    }
    static String pending;
    static boolean switchOff,installed,pullShot;
    static Vec3 c;
    static void post(RenderFrameEvent.Post e){
        var mc=Minecraft.getInstance();
        if(pending!=null){
            Screenshot.grab(mc.gameDirectory,pending,mc.getMainRenderTarget(),msg->System.out.println(msg));
            pending=null;
        }
        if(switchOff){
            switchOff=false;
            try{
                var api=Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                var cfg=api.getMethod("getConfig").invoke(api.getMethod("getInstance").invoke(null));
                Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig").getMethod("setShadersEnabledAndApply",boolean.class).invoke(cfg,false);
            }catch(ReflectiveOperationException ex){ex.printStackTrace();}
        }
    }
    static void frame(PoseStack ps,Vec3 cam){
        var mc=Minecraft.getInstance();
        if(mc.player==null||!mc.hasSingleplayerServer()||!fixture(mc))return;
        if(mc.screen!=null){
            if(!mc.screen.getClass().getName().equals("sol.Choice"))return;
            mc.setScreen(null);
        }
        mc.options.hideGui=true;
        if(!installed){NeoForge.EVENT_BUS.addListener(UltraCapture::post);installed=true;}
        ++frame;
        if(job<=4 && frame==-32)baseline=System.nanoTime();
        if(job<=4 && frame==-4)System.out.println("ULTRA_BASE "+SolBlockModel.shaders()+" "+28e9/(System.nanoTime()-baseline));
        if(frame<0)return;
        if(jobs.isEmpty())plan();
        if(job>=jobs.size()){gameplay(mc);return;}
        var shot=jobs.get(job);
        int q=shot.quality(),slot=shot.slot();
        var p=mc.player;
        var school=shot.school();
        String name=shot.name();
        boolean film=slot>=6,first=shot.first();
        boolean wide=slot==4||name.equals("sol_quang_xa");
        double range=switch(name){
            case "sol_thien_thach_giang"->38;
            case "sol_thien_loi","sol_hoi_tu","sol_song_rut","sol_kiem_tran"->31;
            case "sol_bao_cheo"->28;
            case "sol_loi_giang"->10;
            case "sol_bach_anh","sol_tam_diem_lien_tram","sol_dai_hinh"->6;
            case "sol_thien_bang_ngu_bao"->17;
            case "sol_kim_su_chan_the","sol_keo_tam"->8;
            case "sol_thon_nhat"->4;
            case "sol_nhat_viem"->26;
            case "sol_doan_gioi"->23;
            case "sol_rung_thuc","sol_nhat_thuc","sol_dia_thanh","sol_dem_trang"->26;
            case "sol_thien_la","sol_nhip_kep"->32;
            case "sol_tam_bao"->51;
            case "sol_quang_xa"->29;
            case "sol_hop_linh","sol_goi_linh","sol_cu_hoa","sol_vo_go","sol_du_than","sol_lang_hoa","sol_su_hoa","sol_ung_hoa"->3;
            default -> slot==5?2.25:wide?10:slot==3?5:3.3;
        };
        if(frame==0){
            for(int i=0;i<9;i++)if(p.getInventory().getItem(i).isEmpty()){p.getInventory().selected=i;break;}
            if(lastQuality!=q){
                SolMagicClient.reducedFlash=q==0;
                FxOptions.clearOverrides();FxOptions.preset(q);
                if(q==0)FxOptions.Layer.GLOW.value=0;
                mc.options.particles().set(q==0?ParticleStatus.MINIMAL:ParticleStatus.ALL);
                lastQuality=q;
            }
            mc.options.setCameraType(first||film||slot==5?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_BACK);
            p.setYRot(180);p.yRotO=180;p.setXRot(name.equals("sol_thien_thach_giang")?-20:0);p.xRotO=p.getXRot();
            c=p.position();
            if(first||film){
                mc.setCameraEntity(p);
                if(first&&(school.slug().equals("trong_luc")||name.equals("sol_nhat_viem")))c=c.add(0,0,wide?-23:-7);
            }else{
                double h=slot==5?-.24:range*(range>25?.37:.41);
                boolean high=switch(name){
                    case "sol_thien_bang_ngu_bao","sol_bao_cheo","sol_thien_loi","sol_hoi_tu","sol_nhip_kep","sol_kiem_tran","sol_tam_bao","sol_thien_la","sol_thien_thach_giang" -> true;
                    default -> false;
                };
                boolean action=!name.equals("sol_quang_xa")&&!wide&&slot!=5&&!school.slug().equals("cat_khong_gian");
                double dx=action?range*.91:slot==5?-.83:wide&&!high?range*.31:0;
                double dz=action?range*.38:range;
                var eye=c.add(dx,h,dz);
                var stand=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,eye.x,eye.y,eye.z);
                stand.xo=stand.xOld=eye.x;stand.yo=stand.yOld=eye.y;stand.zo=stand.zOld=eye.z;
                float yaw=(float)(180-Math.toDegrees(Math.atan2(dx,dz+(action?1.8:0))));
                stand.setYHeadRot(yaw);stand.yHeadRotO=yaw;stand.setYRot(yaw);stand.yRotO=yaw;
                stand.setXRot(name.equals("sol_loi_giang")?-11:(name.equals("sol_tam_bao")||name.equals("sol_quang_xa"))?-6:slot==5?5:high?3:range>25?17:range>10?19:action?13:16);stand.xRotO=stand.getXRot();
                mc.setCameraEntity(stand);
            }
            started=p.tickCount;
            if(slot==6)AwakenClientFx.start(new SolMagicNet.AwakenFxPayload(p.getId(),school.id(),1967L,true));
            if(slot==7){
                AwakenClientFx.reset();
                SpellMotion.endPreview(p.getId());
                FateRerollClientFx.start(new SolMagicNet.FateRerollFxPayload(p.getId(),0xaffeef,school.id(),1967L,true,"sol_hoa,sol_roc,sol_bang"));
            }
            System.out.println("ULTRA start "+job+" "+name);
            peak=faces=base=0;
            return;
        }
        int age=switch(name){
            case "sol_nhat_viem"->64;
            case "sol_thien_thach_giang"->65;
            case "sol_rung_thuc","sol_thien_la","sol_nhip_kep","sol_nhat_thuc"->61;
            case "sol_doan_gioi"->26;
            case "sol_thien_bang_ngu_bao"->45;
            case "sol_bach_anh"->11;
            case "sol_keo_tam","sol_dan_cheo"->16;
            case "sol_giu_chot","sol_luoi_to"->2;
            case "sol_kiem_tran"->37;
            case "sol_song_rut"->38;
            case "sol_lien_loi"->4;
            case "sol_tam_bao"->19;
            case "sol_quang_xa"->14;
            case "sol_kim_su_chan_the"->24;
            case "sol_du_than"->4;
            default->wide?21:slot==3?10:6;
        };
        int frames=!first&&name.equals("sol_thien_thach_giang")?43:!first&&(name.equals("sol_quang_xa")||name.equals("sol_tam_bao"))?37:!first&&(name.equals("sol_nhat_viem")||name.equals("sol_doan_gioi"))?42:wide?23:14;
        age=Math.max(1,age-(Math.max(0,frames-frame)/3));
        float r=switch(name){
            case "sol_nhat_viem","sol_thien_thach_giang"->18;
            case "sol_doan_gioi"->20;
            case "sol_rung_thuc","sol_nhat_thuc","sol_dem_trang","sol_dia_thanh"->15;
            case "sol_thien_bang_ngu_bao","sol_thien_la"->10;
            case "sol_keo_tam"->7;
            case "sol_tam_bao","sol_kiem_tran"->14;
            case "sol_quang_xa"->9;
            default->wide?8:slot==3?4:2;
        };
        int dur=switch(name){
            case "sol_nhip_kep","sol_nhat_thuc","sol_rung_thuc"->160;
            case "sol_thien_bang_ngu_bao"->50;
            case "sol_nhat_viem"->110;
            case "sol_thien_thach_giang"->120;
            case "sol_keo_tam"->28;
            case "sol_thien_la"->200;
            case "sol_dan_cheo"->32;
            case "sol_kiem_tran"->40;
            case "sol_tam_bao"->120;
            case "sol_quang_xa"->80;
            case "sol_hat_gai"->160;
            default->wide?70:slot==3?34:18;
        };
        if(slot==5){
            var buf=SolBlockModel.spellBuffers();
            ps.pushPose();ps.translate(-cam.x,-cam.y,-cam.z);
            Accents.passive(new MagicScene(ps,buf,1,p.tickCount,0),school,c,0,true);
            ps.popPose();buf.endBatch();
        }else if(!film){
            Vec3 o=name.equals("sol_nhat_viem")?c.add(0,18,22):wide?c:c.add(0,1.14,0);
            Vec3 b=wide?c:c.add(0,.72,-5);
            if(name.equals("sol_hat_gai"))b=c.add(0,0,-3);
            if(name.equals("sol_hoa_dan")||name.equals("sol_hoa_cau"))b=c.add(0,1.35,-8);
            switch(school.slug()){
                case "trong_luc" -> GravityRenderer.preview(ps,cam,new SolMagicNet.GravityVfxPayload(p.getId(),(byte)(slot+1),c.x,c.y,c.z,(float)c.y+95,r,wide?36:r,dur,1967L),age);
                case "cat_khong_gian" -> {
                    StringBuilder lines=new StringBuilder();
                    if(slot==3)for(int i=-3;i<=3;i++)lines.append(c.x+i).append(",").append(c.y+5).append(",").append(c.y).append(",").append(c.z-i).append(",").append(i+9).append(";");
                    CutSpaceRenderer.preview(ps,cam,new SolMagicNet.CutVfxPayload(101,(byte)(slot+1),c.x,c.y,c.z,0,0,-1,1,0,0,wide?20:6,wide?40:12,wide?48:14,12,wide?180:36,1967L,lines.toString()),age);
                }
                case "cu_the","hat_nhan","kiem_linh" -> {
                    String extra=switch(school.slug()){
                        case "cu_the"->new String[]{"stomp","slam","roll","wave","steam"}[slot];
                        case "hat_nhan"->new String[]{"bolt","reactor","shell","pillar_hit","wave"}[slot];
                        default->new String[]{"summon_katana","katana_focus","great_combo_1","heart_slash","descent"}[slot];
                    };
                    V3PowersRenderer.preview(ps,cam,new SolMagicNet.V3VfxPayload(p.getId(),103,school.id(),(byte)slot,(byte)(name.equals("sol_kiem_tran")?0:name.equals("sol_quang_xa")?1:wide?2:1),o.x,o.y,o.z,b.x,b.y,b.z,0,wide?1:0,wide?0:-1,r,name.equals("sol_tam_bao")?28:r,dur,1967L,extra),age);
                }
                default -> {
                    if(name.equals("sol_thien_bang_ngu_bao")&&!first){
                        var buf=SolBlockModel.spellBuffers();
                        ps.pushPose();ps.translate(-cam.x,-cam.y,-cam.z);
                        new MagicScene(ps,buf,1,age,0).clip("roc",c,2.4f/SolBlockModel.heightOf("roc",5),180,0,0,"wing_gust",8);
                        ps.popPose();buf.endBatch();
                    }
                    NaturalPowersRenderer.preview(ps,cam,new SolMagicNet.NaturalVfxPayload(p.getId(),103,school.id(),(byte)(slot+1),
                        o.x,o.y,o.z,b.x,b.y,b.z,0,-1,r,name.equals("sol_nhat_viem")?20:name.equals("sol_rung_thuc")?19:r,dur,1967L),age);
                }
            }
        }
        if(frame==1)start=System.nanoTime();
        if(!first&&q==1&&frame==4&&(name.equals("sol_quang_xa")||name.equals("sol_tam_bao")))
            pending=run+"-expanding-"+name+".png";
        if(!first&&q==1&&name.equals("sol_nhat_viem")&&(frame==6||frame==18))
            pending=run+"-sun-"+age+".png";
        if(!first&&q==1&&name.equals("sol_thien_thach_giang")&&frame==9)
            pending=run+"-flight.png";
        if(film&&p.tickCount-started<(slot==7?58:36)&&frame<500){
            if(slot==7&&reel<2&&p.tickCount-started>=(reel==0?12:37)){
                pending=run+"-reroll-"+(++reel)+".png";
            }
            if(name.equals("sol_awakening_fx-hoa")&&p.tickCount-started>=12&&!pullShot){
                pending=run+"-intro-hoa.png";pullShot=true;
            }
            return;
        }
        if(frame<frames)return;
        String preset=q==2?"cinematic":q==1?"standard":"low";
        String camera=first?"F1":film?"film":slot==5?"detail":"F3";
        pending=run+"-"+name+"-"+preset+"-"+camera+".png";
        System.out.printf(java.util.Locale.ROOT,"ULTRA_ROW %s,%s,%s,%s,%.1f,%d,%d,%d,%s%n",name,preset,SolBlockModel.shaders(),camera,(frame-1)*1e9/(System.nanoTime()-start),peak,faces,base,film?detachedFilm():age+"");
        job++;switchOff=job==4;frame=switchOff?-40:-2;
    }
    static String detachedFilm(){return AwakenFilm.detached()?"orbit":"fallback";}
    static void metrics(){
        peak=Math.max(peak,Ultra.particles+SolVfxEngine.liveCount());faces=Math.max(faces,Ultra.quads);base=Math.max(base,Ultra.models);
    }
}
