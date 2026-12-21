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
    ) {}

    static SkillSpec variant(SkillSpec s,boolean giant){
        if(!giant||s.slot()<1||s.slot()>3)return s;
        int i=s.slot();
        String name=i==1?"Xả Hơi Đốt":i==2?"Cự Dậm Địa Chấn":"Bá Quốc Tối Thượng";
        String desc=i==1?"Hất quái và đạn quanh chân, đốt nhẹ.":i==2?"Dậm nứt đất bán kính 12 khối. Hố khép sau 8 giây.":"Tụ lực phóng sóng đường kính 7 khối, dài 32 khối.";
        return new SkillSpec(s.id(),s.slug(),i,name,s.unlockLevel(),s.impactRange(),s.visualRange(),desc,desc,
            i==1?28:i==2?40:64,i==1?120:i==2?160:240,s.status(),s.texturePrimary(),s.textureSecondary(),s.textureExtras(),"solrpg:textures/solmagic/icons/sol_"+(i==1?"xa_hoi_dot":i==2?"cu_dam_dia_chan":"ba_quoc_toi_thuong")+".png",i==3?"CHARGE":"TAP",s.baseDamage(),s.chargeTicks());
    }

    public record PowerSpec(
        String id,
        String slug,
        String name,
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
                PowerSpec p = new PowerSpec(
                    po.get("id").getAsString(),
                    po.get("slug").getAsString(),
                    po.get("name").getAsString(),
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
