package sol.magic;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class SolMagicRegistry {
    public enum ImplStatus {
        COMPLETE,
        DATA_REGISTERED
    }

    public record PassiveSpec(String id, String name, String description, ImplStatus status) {}

    // Placement and key handling are independent: a held spell may be a
    // beam, an overhead summon or a ground field rather than a projectile.
    public enum Placement { SHOT, BEAM, OVERHEAD, SPACE, GROUND, ANCHOR, BODY, CAGE, MOVEMENT, CUSTOM }

    public record SkillSpec(
        String id,
        String slug,
        int slot,
        String name,
        int unlockLevel,
        String impactRange,
        String visualRange,
        String effect,
        String mechanics,
        float manaCost,
        int cooldownTicks,
        ImplStatus status,
        String texturePrimary,
        String textureSecondary,
        List<String> textureExtras,
        String icon, String castMode,
        float baseDamage, int chargeTicks
    ) {
        // Earlier access must not change damage, range or cooldown at the same mastery.
        public int scalingLevel(){
            if(unlockLevel==0)return 0;
            return unlockLevel+switch(slot){case 1 -> 3; case 2 -> 4; case 3,4 -> 3; default -> 0;};
        }
        public Placement placement(){
            return switch(slug){
                case "hoa_dan","hoa_cau","hat_gai","xa_to","dan_cheo","manh_suong","luoi_gio" -> Placement.SHOT;
                case "tia_som","tach_quang","xuyen_quang","dan_hach","dien_cham","luoi_to" -> Placement.BEAM;
                case "nhat_viem","hoi_tu","thien_thach_giang","man_quang","loi_giang","thien_loi" -> Placement.OVERHEAD;
                case "dau_gio","tre_nhip","khoanh_ngung","nhip_kep","khe_gay","doan_gioi" -> Placement.SPACE;
                case "muc_dem","bong_moi","doat_anh","nhat_thuc","hoi_luu","trieu_dao","song_rut",
                     "mat_xoay","bao_cheo","dem_trang","rung_thuc","tru_bazan","doi_chan","dia_thanh",
                     "keo_tam","ap_trong","dao_trong","re_neo","ghep_canh","quang_xa" -> Placement.GROUND;
                case "quay_ve","dau_neo" -> Placement.ANCHOR;
                case "bam_dat","mang_nuoc","vo_go","hop_linh" -> Placement.BODY;
                case "thien_la","bang_toai" -> Placement.CAGE;
                case "hoa_bo","nhay_buoc","thiem_bo","lan_bong","phong_bo","truot_bang","don_gio" -> Placement.MOVEMENT;
                default -> Placement.CUSTOM;
            };
        }
    }

    static SkillSpec variant(SkillSpec s,boolean giant){
        if(!giant||s.slot()<1||s.slot()>3)return s;
        int i=s.slot();
        String key=i==1?"xa_hoi_dot":i==2?"cu_dam_dia_chan":"ba_quoc_toi_thuong";
        String name=i==1?"Xả Hơi Đốt":i==2?"Cự Dậm Địa Chấn":"Bá Quốc Tối Thượng";
        String desc=i==1?"Hất lùi kẻ địch và đạn bay quanh chân, đồng thời gây bỏng nhẹ.":i==2?"Dậm mạnh làm nứt đất bán kính 12 khối quanh người. Hố đất tự khép lại sau 8 giây.":"Giữ tụ đủ lực để phóng sóng xuyên đất rộng 7 khối, tầm xa 44 khối. Địa hình tự khép lại sau 8 giây.";
        return new SkillSpec(s.id(),s.slug(),i,name,s.unlockLevel(),s.impactRange(),s.visualRange(),desc,desc,
            i==1?35:i==2?54:84,i==1?350:i==2?560:640,s.status(),s.texturePrimary(),s.textureSecondary(),s.textureExtras(),"solrpg:textures/solmagic/icons/sol_"+key+".png",i==1?"TAP":"CHARGE",s.baseDamage(),s.chargeTicks());
    }

    static SkillSpec swordVariant(SkillSpec s,boolean great){
        if(s.slot()==0||s.slot()==4)return s;
        int i=s.slot();
        String name=great?(i==1?"Ngự Kiếm":i==2?"Tam Trùng Trảm":"Bá Kiếm"):(i==1?"Kiếm Tâm":i==2?"Thiểm Trảm":"Trảm Trực Tâm");
        String desc=great?(i==1?"Bật hoặc tắt trạng thái đứng trên kiếm bay. Tốn 3 Ma lực/giây, tăng thêm 2 mỗi 5 giây.":i==2?"Chuỗi 3 đòn liên tiếp: bổ dọc, quét ngang rồi đập đất. Bấm lại trong 3 giây để nối chiêu.":"Giữ tụ lực rồi vung sóng kiếm ngang đẩy lùi kẻ địch phía trước."):
            (i==1?"Cường hóa 8 giây: 3 đòn đánh trúng tiếp theo gây thêm 15% sát thương kèm tiếng vọng kiếm.":i==2?"Lướt thẳng xuyên qua mục tiêu và chém nhanh tới điểm đáp an toàn.":"Phóng một vết chém dọc bay xa 16 khối, gây sát thương chuẩn bỏ qua giáp.");
        String mode=great&&i==1?"TOGGLE":great&&i==3?"CHARGE":"TAP";
        float mana=great&&i==1?0:s.manaCost();
        int cd=i==1?(great?180:260):i==2?(great?430:340):520;
        return new SkillSpec(s.id(),s.slug(),i,name,s.unlockLevel(),i==2?"Cận chiến / lướt":i==3?"Tầm 16 khối":"Bản thân",
              s.visualRange(),desc,desc,mana,cd,s.status(),s.texturePrimary(),s.textureSecondary(),s.textureExtras(),s.icon(),mode,s.baseDamage(),great&&i==3?32:s.chargeTicks());
    }

    static String variantKey(String powerId,int slot,boolean alt){
        if("sol_kiem_linh".equals(powerId)&&slot>=1&&slot<=3)
            return alt?(slot==1?"ngu_kiem":slot==2?"tam_trung_tram":"ba_kiem"):(slot==1?"kiem_tam":slot==2?"thiem_tram":"tram_truc_tam");
        if("sol_cu_the".equals(powerId)&&alt&&slot>=1&&slot<=3)
            return slot==1?"xa_hoi_dot":slot==2?"cu_dam_dia_chan":"ba_quoc_toi_thuong";
        return null;
    }

    public record PowerSpec(
        String id,
        String slug,
        String name,
        String title,
        int themeColor,
        boolean awakeningPool,
        PassiveSpec passive,
        List<SkillSpec> skills
    ) {}

    private static final List<PowerSpec> POWERS = new ArrayList<>();
    private static final Map<String, PowerSpec> POWER_BY_ID = new LinkedHashMap<>();
    private static final Map<String, SkillSpec> SKILL_BY_ID = new LinkedHashMap<>();
    private static boolean loaded = false;

    public static synchronized void load() {
        if (loaded) return;
        loaded = true;
        String resource = "/data/solrpg/solmagic/registry.json";
        try (InputStream is = SolMagicRegistry.class.getResourceAsStream(resource)) {
            if (is == null) {
                System.err.println("[SOL Magic] Missing registry resource: " + resource);
                return;
            }
            JsonObject root = new Gson().fromJson(new InputStreamReader(is, StandardCharsets.UTF_8), JsonObject.class);
            JsonArray arr = root.getAsJsonArray("powers");
            for (JsonElement pe : arr) {
                JsonObject po = pe.getAsJsonObject();
                JsonObject passObj = po.getAsJsonObject("passive");
                PassiveSpec passive = new PassiveSpec(
                    passObj.get("id").getAsString(),
                    passObj.get("name").getAsString(),
                    passObj.get("description").getAsString(),
                    ImplStatus.valueOf(passObj.get("status").getAsString())
                );
                List<SkillSpec> skills = new ArrayList<>();
                for (JsonElement se : po.getAsJsonArray("skills")) {
                    JsonObject so = se.getAsJsonObject();
                    List<String> extras = new ArrayList<>();
                    for (JsonElement ee : so.getAsJsonArray("textureExtras")) {
                        extras.add(ee.getAsString());
                    }
                    int slotIdx = so.get("slot").getAsInt();
                    float[] defDmg = {8f, 13f, 18f, 27f, 46f};
                    float baseDmg = so.has("baseDamage") ? so.get("baseDamage").getAsFloat() : defDmg[Math.clamp(slotIdx, 0, 4)];
                    int chgTicks = so.has("chargeTicks") ? so.get("chargeTicks").getAsInt() : 36;
                    SkillSpec s = new SkillSpec(
                        so.get("id").getAsString(),
                        so.get("slug").getAsString(),
                        slotIdx,
                        so.get("name").getAsString(),
                        so.get("unlockLevel").getAsInt(),
                        so.get("impactRange").getAsString(),
                        so.get("visualRange").getAsString(),
                        so.get("effect").getAsString(),
                        so.get("mechanics").getAsString(),
                        so.get("manaCost").getAsFloat(),
                        so.get("cooldownTicks").getAsInt(),
                        ImplStatus.valueOf(so.get("status").getAsString()),
                        so.get("texturePrimary").getAsString(),
                        so.get("textureSecondary").getAsString(),
                        List.copyOf(extras),
                        so.get("icon").getAsString(), so.get("castMode").getAsString(),
                        baseDmg, chgTicks
                    );
                    skills.add(s);
                    SKILL_BY_ID.put(s.id(), s);
                }
                boolean awakeningPool = !po.has("awakeningPool") || po.get("awakeningPool").getAsBoolean();
                String title = po.has("title") ? po.get("title").getAsString() : "";
                PowerSpec p = new PowerSpec(
                    po.get("id").getAsString(),
                    po.get("slug").getAsString(),
                    po.get("name").getAsString(),
                    title,
                    po.get("themeColor").getAsInt(),
                    awakeningPool,
                    passive,
                    List.copyOf(skills)
                );
                POWERS.add(p);
                POWER_BY_ID.put(p.id(), p);
            }
            System.out.println("[SOL Magic] Loaded registry: " + summary());
        } catch (Throwable t) {
            System.err.println("[SOL Magic] Failed to load registry: " + t.getMessage());
            t.printStackTrace();
        }
    }

    public static List<PowerSpec> allPowers() {
        load();
        return Collections.unmodifiableList(POWERS);
    }

    /** Powers eligible for Near-Death Awakening rolls (awakeningPool=true and all skills COMPLETE). */
    public static List<PowerSpec> readyPowers() {
        load();
        List<PowerSpec> out = new ArrayList<>();
        for (PowerSpec p : POWERS) {
            if (!p.awakeningPool()) continue;
            if(!p.skills().isEmpty()&&p.skills().stream().allMatch(s->s.status()==ImplStatus.COMPLETE))out.add(p);
        }
        return out;
    }

    public static PowerSpec power(String id) {
        load();
        return POWER_BY_ID.get(id);
    }

    public static SkillSpec skill(String id) {
        load();
        return SKILL_BY_ID.get(id);
    }

    public static String summary() {
        int complete = 0, reg = 0;
        for (SkillSpec s : SKILL_BY_ID.values()) {
            if (s.status() == ImplStatus.COMPLETE) complete++;
            else reg++;
        }
        return POWERS.size() + " powers, " + SKILL_BY_ID.size() + " skills (" + complete + " COMPLETE, " + reg + " DATA_REGISTERED)";
    }
}
