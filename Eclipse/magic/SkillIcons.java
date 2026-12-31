package sol.magic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class SkillIcons {
    // Low five bits describe the active slots. Extra flags distinguish non-toggle states.
    static final int GREAT=32, BUFF=64, SECOND=128, THIRD=256, FULL=512;
    static int state(ServerPlayer p,String power){
        if(power==null||!p.isAlive()||p.isSpectator())return 0;
        return (SolCasts.ready(p)<<10)|switch(power){
            case "sol_fenrir","sol_roc","sol_nemea" -> BeastPowersServer.isTransformed(p,power)?8:0;
            case "sol_bang" -> FrostStep.active.containsKey(p)?4:0;
            case "sol_trong_luc" -> GravityServer.airborne(p)?4:0;
            case "sol_gio" -> ChargeSystem.busy(p)&&SolPlayerMagic.selected(p)==2?4:0;
            case "sol_thuy","sol_moc","sol_thach" -> NaturalPowersServer.shielding(p)?4:0;
            case "sol_bong_toi" -> (NaturalPowersServer.shielding(p)?4:0)|(SkillMarks.hasLink(p)?8:0);
            case "sol_to_tuyen","sol_dich_chuyen","sol_khe_gio" -> SupernaturalPowersServer.icons(p,power);
            case "sol_ho_linh" -> {
                var unit=Companions.spirit(p);
                yield SupernaturalPowersServer.isMerged(p)?16:unit==null?0:unit.stationed?5:1;
            }
            case "sol_phan_than" -> {
                int count=0,mask=0;
                for(var c:Companions.list(p)){
                    if(c.giantCooldown>0){if(c.fuse<=0)mask|=16;}
                    else if(c.mode==SolCloneEntity.Mode.ATTACK)count++;
                }
                yield mask|(count==0?0:count>=Math.min(3,1+SolPlayerMagic.mastery(p)/20)?FULL:2);
            }
            case "sol_hat_nhan","sol_cu_the","sol_kiem_linh" -> V3BodyNuclearSwordServer.iconState(p,power);
            default -> 0;
        };
    }
    public static boolean beastLock(SolMagicRegistry.SkillSpec s){
        return s.slot()==4&&BeastPowersServer.POWER_IDS.contains(SolMagicClientState.powerId())&&(SolMagicClientState.icons&8)==0;
    }
    public static boolean recast(int slot){return (SolMagicClientState.icons&(1<<(slot+10)))!=0;}
    public static boolean freeAction(SolMagicRegistry.SkillSpec skill){
        return recast(skill.slot())||(SolMagicClientState.icons&(1<<skill.slot()))!=0&&switch(skill.slug()){
            case "khai_kiem","song_kich" -> false;
            default -> true;
        };
    }
    static String variant(String slug,int slot,int flags){
        boolean on=(flags&(1<<slot))!=0;
        return switch(slug){
            case "phi_kiem" -> (flags&GREAT)!=0?(on?"greatsword_land":"greatsword"):(flags&BUFF)!=0?"kiem_tam_active":"";
            case "buoc_theo_luoi" -> (flags&GREAT)==0?"":(flags&THIRD)!=0?"3":(flags&SECOND)!=0?"2":"greatsword";
            case "kiem_do" -> (flags&GREAT)!=0?"greatsword":"";
            case "chup_troi" -> on?"throw":(flags&1)!=0?"giant":"";
            case "luan_thanh","phong_dai_binh_khi" -> "";
            case "cu_hoa","dai_hinh" -> on?"off":"";
            case "phong_bo" -> on?"release":"";
            case "song_kich" -> (flags&FULL)!=0?"full":on?"on":"";
            case "khai_kiem","vo_kim","thoat_ap","quay_ve","dau_neo","keo_chi","goi_linh","che_chu",
                 "hop_linh","truot_bang","lan_bong","lang_hoa","su_hoa","ung_hoa","mang_nuoc","vo_go",
                 "buoc_nhe","bam_dat" -> on?"on":"";
            default -> "";
        };
    }
    public static ResourceLocation texture(SolMagicRegistry.SkillSpec skill){
        int flags=SolMagicClientState.icons;
        if(recast(skill.slot()))return ResourceLocation.parse("solrpg:textures/solmagic/icons/"+skill.id()+"_recast.png");
        String suffix=variant(skill.slug(),skill.slot(),flags);
        if(skill.slug().equals("bach_anh")&&(flags&16)!=0)
            return ResourceLocation.parse("solrpg:textures/solmagic/icons/sol_du_than_detonate_armed.png");
        return ResourceLocation.parse(suffix.isEmpty()?skill.icon():
            "solrpg:textures/solmagic/icons/"+skill.id()+"_"+suffix+".png");
    }
}
