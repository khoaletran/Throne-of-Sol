package sol.magic;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public final class SkillBalanceTest {
    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    public static void main(String[] args) throws Exception {
        // Read the workspace registry.json directly (avoid base rc4.jar shadowing on unit-test classpath)
        var gson = new Gson();
        JsonObject reg = gson.fromJson(Files.readString(Path.of("Eclipse/resources/data/solrpg/solmagic/registry.json"), StandardCharsets.UTF_8), JsonObject.class);
        var powersArr = reg.getAsJsonArray("powers");
        check(powersArr.size() == 22, "Expected 22 powers, got " + powersArr.size());

        int skills = 0;
        var byId = new java.util.HashMap<String, JsonObject>();
        for (var pe : powersArr) {
            var po = pe.getAsJsonObject();
            String pid = po.get("id").getAsString();
            var passive = po.getAsJsonObject("passive");
            check(passive != null && "COMPLETE".equals(passive.get("status").getAsString()),
                "Passive incomplete: " + pid);
            var skillsArr = po.getAsJsonArray("skills");
            check(skillsArr.size() == 5, "Expected 5 skills for " + pid);
            for (var se : skillsArr) {
                var s = se.getAsJsonObject();
                String sid = s.get("id").getAsString();
                int slot = s.get("slot").getAsInt();
                float mana = s.get("manaCost").getAsFloat();
                int cd = s.get("cooldownTicks").getAsInt();
                float dmg = s.get("baseDamage").getAsFloat();
                byId.put(sid, s);
                skills++;
                check("COMPLETE".equals(s.get("status").getAsString()), "Skill incomplete: " + sid);
                if (slot == 3) {
                    boolean beastTransform = sid.equals("sol_lang_hoa") || sid.equals("sol_su_hoa") || sid.equals("sol_ung_hoa");
                    if (beastTransform) {
                        check(Math.abs(mana) < 0.01f, "Beast S4 transform upfront mana must be 0: " + sid + "=" + mana);
                    } else {
                        check(mana >= 55f && mana <= 82f,
                            "S4 mana out of range [55,82]: " + sid + "=" + mana);
                    }
                    check(cd >= 360 && cd <= 680,
                        "S4 CD out of range [18s,34s]: " + sid + "=" + cd);
                }
                if (slot == 4) {
                    check(cd <= 2600,
                        "S5 CD > 130s: " + sid + "=" + cd);
                    if (!pid.equals("sol_ho_linh") && !pid.equals("sol_cu_the")) {
                        check(dmg >= 50f, "S5 baseDamage < 50: " + sid + "=" + dmg);
                    }
                }
            }
        }
        check(skills == 110, "Expected 110 skills, got " + skills);

        // Beast S4 CDs must match BeastPowersServer.revert()
        check(byId.get("sol_lang_hoa").get("cooldownTicks").getAsInt() == 360, "Fenrir S4 CD mismatch");
        check(byId.get("sol_su_hoa").get("cooldownTicks").getAsInt() == 400, "Nemea S4 CD mismatch");
        check(byId.get("sol_ung_hoa").get("cooldownTicks").getAsInt() == 480, "Roc S4 CD mismatch");

        // Sustained pure transforms cost 0 upfront mana (Dai Hinh keeps 110 for burst damage)
        check(Math.abs(byId.get("sol_cu_hoa").get("manaCost").getAsFloat()) < 0.01f, "sol_cu_hoa upfront mana must be 0");
        check(Math.abs(byId.get("sol_hop_linh").get("manaCost").getAsFloat()) < 0.01f, "sol_hop_linh upfront mana must be 0");
        check(Math.abs(byId.get("sol_dai_hinh").get("manaCost").getAsFloat() - 110f) < 0.01f, "sol_dai_hinh upfront mana must be 110");

        // Shadow S4 Option A contract & pure math
        var doatAnh = byId.get("sol_doat_anh");
        check("CHANGE".equals(doatAnh.get("castMode").getAsString()), "doat_anh must be CHANGE");
        check(Math.abs(doatAnh.get("manaCost").getAsFloat() - 68f) < 0.01f, "doat_anh mana must be 68");
        check(doatAnh.get("cooldownTicks").getAsInt() == 480, "doat_anh CD must be 480");
        check(Math.abs(doatAnh.get("baseDamage").getAsFloat() - 32f) < 0.01f, "doat_anh baseDmg must be 32");

        float stored = SkillMarks.shadowStoreAdd(0f, 10f, 32f);
        check(Math.abs(stored - 3.5f) < 0.01f, "shadowStoreAdd 35% of 10 != 3.5: " + stored);
        float capped = SkillMarks.shadowStoreAdd(stored, 200f, 32f);
        check(Math.abs(capped - 32f * 0.55f) < 0.01f, "shadowStoreAdd cap != 17.6: " + capped);
        float burst = SkillMarks.shadowBurstTotal(32f, capped);
        check(Math.abs(burst - (32f * 0.70f + 32f * 0.55f)) < 0.01f, "shadowBurstTotal mismatch: " + burst);

        // Variant CD consistency (Cự Thần giant S4 & Kiếm Hồn S4)
        var s4GiantSpec = new SolMagicRegistry.SkillSpec("sol_phong_dai_binh_khi","phong_dai_binh_khi",3,"Bá Quốc",26,"","","","",74f,560,SolMagicRegistry.ImplStatus.COMPLETE,"","",java.util.List.of(),"","CHARGE",26f,32);
        var cuTheS4 = SolMagicRegistry.variant(s4GiantSpec, true);
        check(cuTheS4.cooldownTicks() == 640 && cuTheS4.manaCost() == 84f, "Giant S4 mismatch");
        var s4SwordSpec = new SolMagicRegistry.SkillSpec("sol_kiem_do","kiem_do",3,"Trảm Trực Tâm",25,"","","","",70f,520,SolMagicRegistry.ImplStatus.COMPLETE,"","",java.util.List.of(),"","TAP",30f,0);
        var katanaS4 = SolMagicRegistry.swordVariant(s4SwordSpec, false);
        var greatS4 = SolMagicRegistry.swordVariant(s4SwordSpec, true);
        check(katanaS4.cooldownTicks() == 520 && greatS4.cooldownTicks() == 520, "Sword S4 CD mismatch");

        // Bilingual lang parity & zero Vietnamese diacritics in en_us.json
        JsonObject vi = gson.fromJson(Files.readString(Path.of("Eclipse/resources/assets/solrpg/lang/vi_vn.json"), StandardCharsets.UTF_8), JsonObject.class);
        JsonObject en = gson.fromJson(Files.readString(Path.of("Eclipse/resources/assets/solrpg/lang/en_us.json"), StandardCharsets.UTF_8), JsonObject.class);
        Set<String> viKeys = new HashSet<>(vi.keySet());
        Set<String> enKeys = new HashSet<>(en.keySet());
        check(viKeys.equals(enKeys), "VI/EN key mismatch");
        Pattern vn = Pattern.compile("[àáảãạăằắẳẵặâầấẩẫậèéẻẽẹêềếểễệìíỉĩịòóỏõọôồốổỗộơờớởỡợùúủũụưừứửữựỳýỷỹỵđĐ]");
        for (String k : enKeys) {
            if (en.get(k).isJsonPrimitive()) {
                check(!vn.matcher(en.get(k).getAsString()).find(), "Vietnamese char in en_us key: " + k);
            }
        }
        System.out.println("SkillBalanceTest OK (22 powers, 110 skills, " + viKeys.size() + " lang keys)");
    }
}
