package sol;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SolItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("solrpg");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "solrpg");
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, "solrpg");
    private static final List<DeferredItem<Item>> ALL = new ArrayList<>();

    private static DeferredItem<Item> reg(String id, java.util.function.Supplier<Item> sup) {
        DeferredItem<Item> item = ITEMS.register(id, sup);
        ALL.add(item);
        return item;
    }

    private static DeferredItem<Item> simple(String id, int stack) {
        return reg(id, () -> new Item(new Item.Properties().stacksTo(stack)));
    }

    private static DeferredItem<Item> relic(String id) {
        return reg(id, () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    }

    private static DeferredItem<Item> seal(String id) {
        return reg(id, () -> new SealItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    }

    private static DeferredItem<Item> letter(String id, int idx) {
        return reg(id, () -> new LetterItem(idx, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    }

    // 1. Shared evolution & rebind items (#1-4)
    public static final DeferredItem<Item> CORONA_CATALYST = reg("corona_catalyst", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> PRIMORDIAL_DAWN_CORE = reg("primordial_dawn_core", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> VOW_REBIND_SCROLL = reg("vow_rebind_scroll", () -> new VowScrollItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> AN_CHUYEN_MENH = reg("an_chuyen_menh", () -> new AnChuyenMenhItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> KIEM_LINH_SWORD = reg("kiem_linh_sword", () -> new SwordItem(Tiers.DIAMOND, new Item.Properties().stacksTo(1).rarity(Rarity.RARE).attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.2F))));

    // Kiếm Hồn uses distinct item ids for Epic Fight capability and matching sheath skin.
    public static final DeferredItem<Item> KIEM_HON_KATANA_2 = magicBlade("kiem_hon_katana_2", false);
    public static final DeferredItem<Item> KIEM_HON_KATANA_3 = magicBlade("kiem_hon_katana_3", false);
    public static final DeferredItem<Item> KIEM_HON_GREATSWORD_1 = magicBlade("kiem_hon_greatsword_1", true);
    public static final DeferredItem<Item> KIEM_HON_GREATSWORD_2 = magicBlade("kiem_hon_greatsword_2", true);
    public static final DeferredItem<Item> KIEM_HON_GREATSWORD_3 = magicBlade("kiem_hon_greatsword_3", true);
    public static final DeferredItem<Item> KIEM_HON_SAYA_1 = ITEMS.register("kiem_hon_saya_1", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> KIEM_HON_SAYA_2 = ITEMS.register("kiem_hon_saya_2", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> KIEM_HON_SAYA_3 = ITEMS.register("kiem_hon_saya_3", () -> new Item(new Item.Properties().stacksTo(1)));
    private static DeferredItem<Item> magicBlade(String id,boolean great){
        return ITEMS.register(id,()->new SwordItem(Tiers.DIAMOND,new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                .attributes(SwordItem.createAttributes(Tiers.DIAMOND,great?5:3,great?-3.0f:-2.2f))));
    }
    public static boolean kiemHonGreat(ItemStack s){return s.is(KIEM_HON_GREATSWORD_1.get())||s.is(KIEM_HON_GREATSWORD_2.get())||s.is(KIEM_HON_GREATSWORD_3.get());}
    public static boolean kiemHonKatana(ItemStack s){return s.is(KIEM_LINH_SWORD.get())||s.is(KIEM_HON_KATANA_2.get())||s.is(KIEM_HON_KATANA_3.get());}
    public static boolean kiemHonBlade(ItemStack s){return kiemHonGreat(s)||kiemHonKatana(s);}
    public static boolean kiemHonSaya(ItemStack s){return s.is(KIEM_HON_SAYA_1.get())||s.is(KIEM_HON_SAYA_2.get())||s.is(KIEM_HON_SAYA_3.get());}
    public static int kiemHonTier(ItemStack s){
        return s.is(KIEM_HON_KATANA_3.get())||s.is(KIEM_HON_GREATSWORD_3.get())||s.is(KIEM_HON_SAYA_3.get())?3:
               s.is(KIEM_HON_KATANA_2.get())||s.is(KIEM_HON_GREATSWORD_2.get())||s.is(KIEM_HON_SAYA_2.get())?2:1;
    }
    public static Item kiemHonItem(boolean great,int tier){
        return (great?(tier==3?KIEM_HON_GREATSWORD_3:tier==2?KIEM_HON_GREATSWORD_2:KIEM_HON_GREATSWORD_1):
                      (tier==3?KIEM_HON_KATANA_3:tier==2?KIEM_HON_KATANA_2:KIEM_LINH_SWORD)).get();
    }

    // 2. Race-specific upgrade items (#5-22)
    public static final DeferredItem<Item> UPG_HUMAN_T2 = reg("upg_human_t2", () -> new RaceUpgradeItem(1, 2));
    public static final DeferredItem<Item> UPG_HUMAN_T3 = reg("upg_human_t3", () -> new RaceUpgradeItem(1, 3));
    public static final DeferredItem<Item> UPG_AVIAN_T2 = reg("upg_avian_t2", () -> new RaceUpgradeItem(2, 2));
    public static final DeferredItem<Item> UPG_AVIAN_T3 = reg("upg_avian_t3", () -> new RaceUpgradeItem(2, 3));
    public static final DeferredItem<Item> UPG_DWARF_T2 = reg("upg_dwarf_t2", () -> new RaceUpgradeItem(3, 2));
    public static final DeferredItem<Item> UPG_DWARF_T3 = reg("upg_dwarf_t3", () -> new RaceUpgradeItem(3, 3));
    public static final DeferredItem<Item> UPG_FROST_T2 = reg("upg_frost_t2", () -> new RaceUpgradeItem(4, 2));
    public static final DeferredItem<Item> UPG_FROST_T3 = reg("upg_frost_t3", () -> new RaceUpgradeItem(4, 3));
    public static final DeferredItem<Item> UPG_STONE_T2 = reg("upg_stone_t2", () -> new RaceUpgradeItem(5, 2));
    public static final DeferredItem<Item> UPG_STONE_T3 = reg("upg_stone_t3", () -> new RaceUpgradeItem(5, 3));
    public static final DeferredItem<Item> UPG_TIDE_T2 = reg("upg_tide_t2", () -> new RaceUpgradeItem(6, 2));
    public static final DeferredItem<Item> UPG_TIDE_T3 = reg("upg_tide_t3", () -> new RaceUpgradeItem(6, 3));
    public static final DeferredItem<Item> UPG_ELF_T2 = reg("upg_elf_t2", () -> new RaceUpgradeItem(7, 2));
    public static final DeferredItem<Item> UPG_ELF_T3 = reg("upg_elf_t3", () -> new RaceUpgradeItem(7, 3));
    public static final DeferredItem<Item> UPG_DEMON_T2 = reg("upg_demon_t2", () -> new RaceUpgradeItem(8, 2));
    public static final DeferredItem<Item> UPG_DEMON_T3 = reg("upg_demon_t3", () -> new RaceUpgradeItem(8, 3));
    public static final DeferredItem<Item> UPG_DRAGON_T2 = reg("upg_dragon_t2", () -> new RaceUpgradeItem(9, 2));
    public static final DeferredItem<Item> UPG_DRAGON_T3 = reg("upg_dragon_t3", () -> new RaceUpgradeItem(9, 3));

    // 3. 27 Race Relics (#23-49)
    public static final DeferredItem<Item> RELIC_HUMAN_1 = relic("relic_human_1");
    public static final DeferredItem<Item> RELIC_HUMAN_2 = relic("relic_human_2");
    public static final DeferredItem<Item> RELIC_HUMAN_3 = relic("relic_human_3");
    public static final DeferredItem<Item> RELIC_AVIAN_1 = relic("relic_avian_1");
    public static final DeferredItem<Item> RELIC_AVIAN_2 = relic("relic_avian_2");
    public static final DeferredItem<Item> RELIC_AVIAN_3 = relic("relic_avian_3");
    public static final DeferredItem<Item> RELIC_DWARF_1 = relic("relic_dwarf_1");
    public static final DeferredItem<Item> RELIC_DWARF_2 = relic("relic_dwarf_2");
    public static final DeferredItem<Item> RELIC_DWARF_3 = relic("relic_dwarf_3");
    public static final DeferredItem<Item> RELIC_FROST_1 = relic("relic_frost_1");
    public static final DeferredItem<Item> RELIC_FROST_2 = relic("relic_frost_2");
    public static final DeferredItem<Item> RELIC_FROST_3 = relic("relic_frost_3");
    public static final DeferredItem<Item> RELIC_STONE_1 = relic("relic_stone_1");
    public static final DeferredItem<Item> RELIC_STONE_2 = relic("relic_stone_2");
    public static final DeferredItem<Item> RELIC_STONE_3 = relic("relic_stone_3");
    public static final DeferredItem<Item> RELIC_TIDE_1 = relic("relic_tide_1");
    public static final DeferredItem<Item> RELIC_TIDE_2 = relic("relic_tide_2");
    public static final DeferredItem<Item> RELIC_TIDE_3 = relic("relic_tide_3");
    public static final DeferredItem<Item> RELIC_ELF_1 = relic("relic_elf_1");
    public static final DeferredItem<Item> RELIC_ELF_2 = relic("relic_elf_2");
    public static final DeferredItem<Item> RELIC_ELF_3 = relic("relic_elf_3");
    public static final DeferredItem<Item> RELIC_DEMON_1 = relic("relic_demon_1");
    public static final DeferredItem<Item> RELIC_DEMON_2 = relic("relic_demon_2");
    public static final DeferredItem<Item> RELIC_DEMON_3 = relic("relic_demon_3");
    public static final DeferredItem<Item> RELIC_DRAGON_1 = relic("relic_dragon_1");
    public static final DeferredItem<Item> RELIC_DRAGON_2 = relic("relic_dragon_2");
    public static final DeferredItem<Item> RELIC_DRAGON_3 = relic("relic_dragon_3");

    // 4. 8 Overworld Seals + 8 Planet Seals (#50-65)
    public static final DeferredItem<Item> SEAL_MERCURY = seal("seal_mercury");
    public static final DeferredItem<Item> SEAL_VENUS = seal("seal_venus");
    public static final DeferredItem<Item> SEAL_MARS = seal("seal_mars");
    public static final DeferredItem<Item> SEAL_JUPITER = seal("seal_jupiter");
    public static final DeferredItem<Item> SEAL_SATURN = seal("seal_saturn");
    public static final DeferredItem<Item> SEAL_URANUS = seal("seal_uranus");
    public static final DeferredItem<Item> SEAL_NEPTUNE = seal("seal_neptune");
    public static final DeferredItem<Item> SEAL_EARTH = seal("seal_earth");

    public static final DeferredItem<Item> PLANET_SEAL_MERCURY = seal("planet_seal_mercury");
    public static final DeferredItem<Item> PLANET_SEAL_VENUS = seal("planet_seal_venus");
    public static final DeferredItem<Item> PLANET_SEAL_MARS = seal("planet_seal_mars");
    public static final DeferredItem<Item> PLANET_SEAL_JUPITER = seal("planet_seal_jupiter");
    public static final DeferredItem<Item> PLANET_SEAL_SATURN = seal("planet_seal_saturn");
    public static final DeferredItem<Item> PLANET_SEAL_URANUS = seal("planet_seal_uranus");
    public static final DeferredItem<Item> PLANET_SEAL_NEPTUNE = seal("planet_seal_neptune");
    public static final DeferredItem<Item> PLANET_SEAL_EARTH = seal("planet_seal_earth");

    // 5. 8 Gate Keys + 8 Medals + Free Dawn + Mars Ice Core (#66-83)
    public static final DeferredItem<Item> KEY_MERCURY = reg("key_mercury",()->new GateKey(0));
    public static final DeferredItem<Item> KEY_VENUS = reg("key_venus",()->new GateKey(1));
    public static final DeferredItem<Item> KEY_MARS = reg("key_mars",()->new GateKey(2));
    public static final DeferredItem<Item> KEY_JUPITER = reg("key_jupiter",()->new GateKey(3));
    public static final DeferredItem<Item> KEY_SATURN = reg("key_saturn",()->new GateKey(4));
    public static final DeferredItem<Item> KEY_URANUS = reg("key_uranus",()->new GateKey(5));
    public static final DeferredItem<Item> KEY_NEPTUNE = reg("key_neptune",()->new GateKey(6));
    public static final DeferredItem<Item> KEY_EARTH = reg("key_earth",()->new GateKey(7));

    public static final DeferredItem<Item> MEDAL_MERCURY = simple("medal_mercury", 1);
    public static final DeferredItem<Item> MEDAL_VENUS = simple("medal_venus", 1);
    public static final DeferredItem<Item> MEDAL_MARS = simple("medal_mars", 1);
    public static final DeferredItem<Item> MEDAL_JUPITER = simple("medal_jupiter", 1);
    public static final DeferredItem<Item> MEDAL_SATURN = simple("medal_saturn", 1);
    public static final DeferredItem<Item> MEDAL_URANUS = simple("medal_uranus", 1);
    public static final DeferredItem<Item> MEDAL_NEPTUNE = simple("medal_neptune", 1);
    public static final DeferredItem<Item> MEDAL_EARTH = simple("medal_earth", 1);
    public static final DeferredItem<Item> FREE_DAWN = reg("free_dawn", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // 6. 9 Mien Letters + 8 Curios + 2 Memories + 4 Sun Echoes (#84-106)
    public static final DeferredItem<Item> MIEN_LETTER_1 = letter("mien_letter_1", 0);
    public static final DeferredItem<Item> MIEN_LETTER_2 = letter("mien_letter_2", 1);
    public static final DeferredItem<Item> MIEN_LETTER_3 = letter("mien_letter_3", 2);
    public static final DeferredItem<Item> MIEN_LETTER_4 = letter("mien_letter_4", 3);
    public static final DeferredItem<Item> MIEN_LETTER_5 = letter("mien_letter_5", 4);
    public static final DeferredItem<Item> MIEN_LETTER_6 = letter("mien_letter_6", 5);
    public static final DeferredItem<Item> MIEN_LETTER_7 = letter("mien_letter_7", 6);
    public static final DeferredItem<Item> MIEN_LETTER_8 = letter("mien_letter_8", 7);
    public static final DeferredItem<Item> MIEN_LETTER_EPILOGUE = letter("mien_letter_epilogue", 8);

    // Interactive campaign ritual relics (auto-granted at pedestal, auto-cleared when temple unlocks)
    public static final DeferredItem<Item> RITUAL_BLACK_MIRROR = reg("ritual_black_mirror",
        () -> new RitualToolItem(0, "§7Giữ §e[Chuột Phải] §7để giơ gương soi mái kính.", "§7Hứng ánh sáng rồi hướng tia về Bát đồng 8.", true));
    public static final DeferredItem<Item> RITUAL_CLOUD_LENS = reg("ritual_cloud_lens",
        () -> new RitualToolItem(1, "§7Giữ §e[Chuột Phải] §7để soi xuyên khói & hổ phách.", "§7Phân biệt dấu bàn tay ấm (thật) và kính lạnh (giả).", true));
    public static final DeferredItem<Item> RITUAL_BRIDGE_BANNER = reg("ritual_bridge_banner",
        () -> new RitualToolItem(2, "§7Mang cờ ra giữa mặt cầu hai bờ.", "§7Nhấn §e[Chuột Phải] §7để cắm chiến kỳ.", false));
    public static final DeferredItem<Item> RITUAL_FROST_LENS = reg("ritual_frost_lens",
        () -> new RitualToolItem(3, "§7Giữ §e[Chuột Phải] §7để soi xuyên vòm băng.", "§7Nối hai dấu bàn tay bằng ánh nhìn qua tâm vòm.", true));
    public static final DeferredItem<Item> RITUAL_ABYSS_LANTERN = reg("ritual_abyss_lantern",
        () -> new RitualToolItem(4, "§7Cầm ở tay chính hoặc tay phụ khi xuống kho.", "§7Hào quang xanh tự lộ mực ẩn và lá thư khô.", false));
    public static final DeferredItem<Item> RITUAL_MOSS_ASTROLABE = reg("ritual_moss_astrolabe",
        () -> new RitualToolItem(5, "§7Cầm tay phụ hoặc tay chính trong lõi Đại Thụ.", "§7Nhìn dòng nhựa chảy: tím hút ra = rễ siết cần chém.", false));
    public static final DeferredItem<Item> RITUAL_BELL_MOULD = reg("ritual_bell_mould",
        () -> new RitualToolItem(6, "§7Khuôn đồng mang hai vết khía song song.", "§7Nhóm đủ hai lò rồi gõ chuông đồng giữa sân.", false));
    public static final DeferredItem<Item> MEMORY_INNER_RING = simple("memory_inner_ring", 1);
    public static final DeferredItem<Item> MEMORY_ABYSS_ECHO = simple("memory_abyss_echo", 1);

    // 7. 4 System & Utility items (#107-110)
    public static final DeferredItem<Item> ASHEN_CHRONICLE = reg("ashen_chronicle", () -> new ChronicleItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> ECHO_LEDGER = reg("echo_ledger", () -> new EchoLedgerItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> STAT_RESET_ASH = reg("stat_reset_ash", () -> new StatResetItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> ABBEY_BELL_CHARM = reg("abbey_bell_charm", () -> new AbbeyBellItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    // 8. 17 Boss Crafting Materials (8 Guardian + 9 Lord Essences)
    private static DeferredItem<Item> mat(String id, Rarity rarity) {
        return reg(id, () -> new Item(new Item.Properties().stacksTo(64).rarity(rarity)));
    }
    public static final DeferredItem<Item> MAT_MERCURY_KEYTOOTH = mat("mat_mercury_keytooth", Rarity.RARE);
    public static final DeferredItem<Item> MAT_VENUS_BELL_SHARD = mat("mat_venus_bell_shard", Rarity.RARE);
    public static final DeferredItem<Item> MAT_MARS_BOAR_TUSK = mat("mat_mars_boar_tusk", Rarity.RARE);
    public static final DeferredItem<Item> MAT_JUPITER_ANVIL_CORE = mat("mat_jupiter_anvil_core", Rarity.RARE);
    public static final DeferredItem<Item> MAT_SATURN_EMBER_ASH = mat("mat_saturn_ember_ash", Rarity.RARE);
    public static final DeferredItem<Item> MAT_URANUS_AURORA_ANTLER = mat("mat_uranus_aurora_antler", Rarity.RARE);
    public static final DeferredItem<Item> MAT_NEPTUNE_CLAW_SHELL = mat("mat_neptune_claw_shell", Rarity.RARE);
    public static final DeferredItem<Item> MAT_EARTH_SPROUT_CORE = mat("mat_earth_sprout_core", Rarity.RARE);

    public static final DeferredItem<Item> ESSENCE_MERCURIOS = mat("essence_mercurios", Rarity.EPIC);
    public static final DeferredItem<Item> ESSENCE_VESPERA = mat("essence_vespera", Rarity.EPIC);
    public static final DeferredItem<Item> ESSENCE_ARES = mat("essence_ares", Rarity.EPIC);
    public static final DeferredItem<Item> ESSENCE_JOVIAN = mat("essence_jovian", Rarity.EPIC);
    public static final DeferredItem<Item> ESSENCE_KRONAR = mat("essence_kronar", Rarity.EPIC);
    public static final DeferredItem<Item> ESSENCE_OURION = mat("essence_ourion", Rarity.EPIC);
    public static final DeferredItem<Item> ESSENCE_NEREION = mat("essence_nereion", Rarity.EPIC);
    public static final DeferredItem<Item> ESSENCE_GAIA = mat("essence_gaia", Rarity.EPIC);
    public static final DeferredItem<Item> ESSENCE_SOL_AUREON = mat("essence_sol_aureon", Rarity.EPIC);

    // 9. 4 Guardian Armor Materials & 16 Armor Pieces (scaled by chapter progression)
    private static DeferredHolder<ArmorMaterial, ArmorMaterial> armorMat(String id, int helm, int chest, int legs, int boots, float toughness, float kb, java.util.function.Supplier<Item> repair) {
        return ARMOR_MATERIALS.register(id, () -> new ArmorMaterial(
            Map.of(
                ArmorItem.Type.HELMET, helm,
                ArmorItem.Type.CHESTPLATE, chest,
                ArmorItem.Type.LEGGINGS, legs,
                ArmorItem.Type.BOOTS, boots,
                ArmorItem.Type.BODY, chest
            ),
            15,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.of(repair.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("solrpg", id))),
            toughness,
            kb
        ));
    }
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MAT_ARMOR_WAR_BOAR = armorMat("war_boar", 3, 8, 6, 3, 2.0f, 0.05f, () -> MAT_MARS_BOAR_TUSK.get());
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MAT_ARMOR_EMBER_GUARD = armorMat("ember_guard", 3, 8, 6, 3, 2.5f, 0.08f, () -> MAT_SATURN_EMBER_ASH.get());
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MAT_ARMOR_DAWNLESS = armorMat("dawnless", 3, 8, 7, 3, 3.0f, 0.08f, () -> MAT_URANUS_AURORA_ANTLER.get());
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MAT_ARMOR_WORLDROOT = armorMat("worldroot_guard", 4, 9, 7, 4, 3.5f, 0.15f, () -> MAT_EARTH_SPROUT_CORE.get());

    private static DeferredItem<Item> bossArmor(String setId, Holder<ArmorMaterial> mat, ArmorItem.Type type, int durMult) {
        String slot = type.getName();
        return reg(setId + "_" + slot, () -> new BossArmorItem(setId, mat, type,
            new Item.Properties().durability(type.getDurability(durMult)).rarity(Rarity.RARE)));
    }
    public static final DeferredItem<Item> WAR_BOAR_HELMET = bossArmor("war_boar", MAT_ARMOR_WAR_BOAR, ArmorItem.Type.HELMET, 36);
    public static final DeferredItem<Item> WAR_BOAR_CHESTPLATE = bossArmor("war_boar", MAT_ARMOR_WAR_BOAR, ArmorItem.Type.CHESTPLATE, 36);
    public static final DeferredItem<Item> WAR_BOAR_LEGGINGS = bossArmor("war_boar", MAT_ARMOR_WAR_BOAR, ArmorItem.Type.LEGGINGS, 36);
    public static final DeferredItem<Item> WAR_BOAR_BOOTS = bossArmor("war_boar", MAT_ARMOR_WAR_BOAR, ArmorItem.Type.BOOTS, 36);

    public static final DeferredItem<Item> EMBER_GUARD_HELMET = bossArmor("ember_guard", MAT_ARMOR_EMBER_GUARD, ArmorItem.Type.HELMET, 38);
    public static final DeferredItem<Item> EMBER_GUARD_CHESTPLATE = bossArmor("ember_guard", MAT_ARMOR_EMBER_GUARD, ArmorItem.Type.CHESTPLATE, 38);
    public static final DeferredItem<Item> EMBER_GUARD_LEGGINGS = bossArmor("ember_guard", MAT_ARMOR_EMBER_GUARD, ArmorItem.Type.LEGGINGS, 38);
    public static final DeferredItem<Item> EMBER_GUARD_BOOTS = bossArmor("ember_guard", MAT_ARMOR_EMBER_GUARD, ArmorItem.Type.BOOTS, 38);

    public static final DeferredItem<Item> DAWNLESS_HELMET = bossArmor("dawnless", MAT_ARMOR_DAWNLESS, ArmorItem.Type.HELMET, 39);
    public static final DeferredItem<Item> DAWNLESS_CHESTPLATE = bossArmor("dawnless", MAT_ARMOR_DAWNLESS, ArmorItem.Type.CHESTPLATE, 39);
    public static final DeferredItem<Item> DAWNLESS_LEGGINGS = bossArmor("dawnless", MAT_ARMOR_DAWNLESS, ArmorItem.Type.LEGGINGS, 39);
    public static final DeferredItem<Item> DAWNLESS_BOOTS = bossArmor("dawnless", MAT_ARMOR_DAWNLESS, ArmorItem.Type.BOOTS, 39);

    public static final DeferredItem<Item> WORLDROOT_GUARD_HELMET = bossArmor("worldroot_guard", MAT_ARMOR_WORLDROOT, ArmorItem.Type.HELMET, 41);
    public static final DeferredItem<Item> WORLDROOT_GUARD_CHESTPLATE = bossArmor("worldroot_guard", MAT_ARMOR_WORLDROOT, ArmorItem.Type.CHESTPLATE, 41);
    public static final DeferredItem<Item> WORLDROOT_GUARD_LEGGINGS = bossArmor("worldroot_guard", MAT_ARMOR_WORLDROOT, ArmorItem.Type.LEGGINGS, 41);
    public static final DeferredItem<Item> WORLDROOT_GUARD_BOOTS = bossArmor("worldroot_guard", MAT_ARMOR_WORLDROOT, ArmorItem.Type.BOOTS, 41);

    // 10. 4 Guardian Handheld Items
    private static DeferredItem<Item> bossSword(String id, Tier tier, int dmg, float speed, Rarity rarity) {
        return reg(id, () -> new SwordItem(tier, new Item.Properties().stacksTo(1).rarity(rarity)
            .attributes(SwordItem.createAttributes(tier, dmg, speed))) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext ctx, java.util.List<Component> tooltip, TooltipFlag flag) {
                String base = "tooltip.solrpg." + id;
                GearTooltip.skillBlock(tooltip, "tooltip.solrpg.key.z", base + ".name", base + ".cost", base + ".desc");
                GearTooltip.passiveBlock(tooltip, base + ".passive");
                GearTooltip.controlsLine(tooltip, "tooltip.solrpg.weapon.controls");
            }
        });
    }
    public static final DeferredItem<Item> GUARDIAN_KEY_MACE = bossSword("guardian_key_mace", Tiers.DIAMOND, 5, -2.45f, Rarity.RARE);
    public static final DeferredItem<Item> GUARDIAN_VENOM_BELL = reg("guardian_venom_bell", () -> new BossGear.RelicItem("guardian_venom_bell", false, Rarity.RARE));
    public static final DeferredItem<Item> GUARDIAN_STORM_HAMMER = bossSword("guardian_storm_hammer", Tiers.DIAMOND, 7, -2.60f, Rarity.RARE);
    public static final DeferredItem<Item> GUARDIAN_TIDE_SHIELD = reg("guardian_tide_shield", () -> new ShieldItem(new Item.Properties().durability(640).rarity(Rarity.RARE)) {
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, java.util.List<Component> tooltip, TooltipFlag flag) {
            String base = "tooltip.solrpg.guardian_tide_shield";
            GearTooltip.skillBlock(tooltip, "tooltip.solrpg.key.z", base + ".name", base + ".cost", base + ".desc");
            GearTooltip.passiveBlock(tooltip, base + ".passive");
            GearTooltip.controlsLine(tooltip, "tooltip.solrpg.weapon.controls");
        }
    });

    // 11. 5 Lord Weapons & 4 Lord Magic Relics
    public static final DeferredItem<Item> MERCURIOS_DISC = bossSword("mercurios_disc", Tiers.NETHERITE, 4, -2.05f, Rarity.EPIC);
    public static final DeferredItem<Item> ARES_WARBANNER_SPEAR = bossSword("ares_warbanner_spear", Tiers.NETHERITE, 7, -2.50f, Rarity.EPIC);
    public static final DeferredItem<Item> KRONAR_CHRONO_SCYTHE = bossSword("kronar_chrono_scythe", Tiers.NETHERITE, 6, -2.35f, Rarity.EPIC);
    public static final DeferredItem<Item> NEREION_ABYSS_TRIDENT = bossSword("nereion_abyss_trident", Tiers.NETHERITE, 6, -2.40f, Rarity.EPIC);
    public static final DeferredItem<Item> SOL_ECLIPSE_BLADE = bossSword("sol_eclipse_blade", Tiers.NETHERITE, 7, -2.30f, Rarity.EPIC);

    public static final DeferredItem<Item> VESPERA_MIRROR_GRIMOIRE = reg("vespera_mirror_grimoire", () -> new BossGear.RelicItem("vespera_mirror_grimoire", true, Rarity.EPIC));
    public static final DeferredItem<Item> JOVIAN_STORM_GRIMOIRE = reg("jovian_storm_grimoire", () -> new BossGear.RelicItem("jovian_storm_grimoire", false, Rarity.EPIC));
    public static final DeferredItem<Item> OURION_STAR_GRIMOIRE = reg("ourion_star_grimoire", () -> new BossGear.RelicItem("ourion_star_grimoire", true, Rarity.EPIC));
    public static final DeferredItem<Item> GAIA_ROOT_GRIMOIRE = reg("gaia_root_grimoire", () -> new BossGear.RelicItem("gaia_root_grimoire", false, Rarity.EPIC));

    // 12. R3 Reward Chest & 8 Planetary Katanas + 8 Matching Sayas
    public static final DeferredItem<Item> RELIC_BLANK = reg("relic_blank", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> FORGE_FLUX = reg("forge_flux", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_MERCURIOS = reg("pressed_essence_mercurios", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_VESPERA = reg("pressed_essence_vespera", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_ARES = reg("pressed_essence_ares", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_JOVIAN = reg("pressed_essence_jovian", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_KRONAR = reg("pressed_essence_kronar", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_OURION = reg("pressed_essence_ourion", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_NEREION = reg("pressed_essence_nereion", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_GAIA = reg("pressed_essence_gaia", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> DAWN_CLUSTER = reg("dawn_cluster", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_ESSENCE_SOL_AUREON = reg("pressed_essence_sol_aureon", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> ECLIPSE_CORE = reg("eclipse_core", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_MAT_MERCURY_KEYTOOTH = reg("pressed_mat_mercury_keytooth", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_MAT_VENUS_BELL_SHARD = reg("pressed_mat_venus_bell_shard", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_MAT_JUPITER_ANVIL_CORE = reg("pressed_mat_jupiter_anvil_core", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRESSED_MAT_NEPTUNE_CLAW_SHELL = reg("pressed_mat_neptune_claw_shell", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SOL_REWARD_CHEST = reg("sol_reward_chest",
        () -> new PlanetaryKatanas.RewardChestItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    private static DeferredItem<Item> planetaryKatana(String planet, int bonusDmg, float speed,int durability) {
        return reg("katana_" + planet, () -> new PlanetaryKatanas.PlanetaryKatanaItem(planet, Tiers.NETHERITE,
            new Item.Properties().stacksTo(1).durability(durability).fireResistant().rarity(Rarity.EPIC)
                .attributes(SwordItem.createAttributes(Tiers.NETHERITE, bonusDmg, speed))));
    }
    private static DeferredItem<Item> planetarySaya(String planet) {
        return ITEMS.register("saya_" + planet, () -> new Item(new Item.Properties().stacksTo(1)));
    }

    public static final DeferredItem<Item> KATANA_MERCURY = planetaryKatana("mercury", 5, -1.80f, 4500);
    public static final DeferredItem<Item> KATANA_VENUS = planetaryKatana("venus", 6, -2.05f, 4800);
    public static final DeferredItem<Item> KATANA_MARS = planetaryKatana("mars", 10, -2.60f, 5500);
    public static final DeferredItem<Item> KATANA_JUPITER = planetaryKatana("jupiter", 7, -2.25f, 5000);
    public static final DeferredItem<Item> KATANA_SATURN = planetaryKatana("saturn", 6, -2.25f, 5000);
    public static final DeferredItem<Item> KATANA_URANUS = planetaryKatana("uranus", 9, -2.35f, 5200);
    public static final DeferredItem<Item> KATANA_NEPTUNE = planetaryKatana("neptune", 7, -2.40f, 5500);
    public static final DeferredItem<Item> KATANA_EARTH = planetaryKatana("earth", 6, -2.35f, 6000);

    public static final DeferredItem<Item> SAYA_MERCURY = planetarySaya("mercury");
    public static final DeferredItem<Item> SAYA_VENUS = planetarySaya("venus");
    public static final DeferredItem<Item> SAYA_MARS = planetarySaya("mars");
    public static final DeferredItem<Item> SAYA_JUPITER = planetarySaya("jupiter");
    public static final DeferredItem<Item> SAYA_SATURN = planetarySaya("saturn");
    public static final DeferredItem<Item> SAYA_URANUS = planetarySaya("uranus");
    public static final DeferredItem<Item> SAYA_NEPTUNE = planetarySaya("neptune");
    public static final DeferredItem<Item> SAYA_EARTH = planetarySaya("earth");

    // 13. Three-Realms Progression: 2 Gate Keys + 8 Planetary Leyline Shards
    public static final DeferredItem<Item> NETHER_HEARTH_CORE = mat("nether_hearth_core", Rarity.RARE);
    public static final DeferredItem<Item> VOID_SOLAR_SEAL = mat("void_solar_seal", Rarity.EPIC);

    public static final DeferredItem<Item> SHARD_MERCURY = mat("shard_mercury", Rarity.UNCOMMON);
    public static final DeferredItem<Item> SHARD_VENUS = mat("shard_venus", Rarity.UNCOMMON);
    public static final DeferredItem<Item> SHARD_MARS = mat("shard_mars", Rarity.UNCOMMON);
    public static final DeferredItem<Item> SHARD_JUPITER = mat("shard_jupiter", Rarity.UNCOMMON);
    public static final DeferredItem<Item> SHARD_SATURN = mat("shard_saturn", Rarity.RARE);
    public static final DeferredItem<Item> SHARD_URANUS = mat("shard_uranus", Rarity.RARE);
    public static final DeferredItem<Item> SHARD_NEPTUNE = mat("shard_neptune", Rarity.RARE);
    public static final DeferredItem<Item> SHARD_EARTH = mat("shard_earth", Rarity.RARE);

    public static Item planetShardByChapter(int ch) {
        return switch (ch) {
            case 0 -> SHARD_MERCURY.get();
            case 1 -> SHARD_VENUS.get();
            case 2 -> SHARD_MARS.get();
            case 3 -> SHARD_JUPITER.get();
            case 4 -> SHARD_SATURN.get();
            case 5 -> SHARD_URANUS.get();
            case 6 -> SHARD_NEPTUNE.get();
            default -> SHARD_EARTH.get();
        };
    }

    public static final String[] PLANET_KATANA_ORDER = {
        "mercury", "venus", "mars", "jupiter", "saturn", "uranus", "neptune", "earth"
    };

    public static String planetaryKatanaSlug(ItemStack s) {
        if (s.isEmpty()) return null;
        if (s.getItem() instanceof PlanetaryKatanas.PlanetaryKatanaItem pk) return "katana_" + pk.planet;
        return null;
    }
    public static String planetarySayaSlug(ItemStack s) {
        if (s.isEmpty()) return null;
        if (s.is(SAYA_MERCURY.get())) return "saya_mercury";
        if (s.is(SAYA_VENUS.get())) return "saya_venus";
        if (s.is(SAYA_MARS.get())) return "saya_mars";
        if (s.is(SAYA_JUPITER.get())) return "saya_jupiter";
        if (s.is(SAYA_SATURN.get())) return "saya_saturn";
        if (s.is(SAYA_URANUS.get())) return "saya_uranus";
        if (s.is(SAYA_NEPTUNE.get())) return "saya_neptune";
        if (s.is(SAYA_EARTH.get())) return "saya_earth";
        return null;
    }
    public static boolean castingWeapon(){return MythicCombat.casting()||BossGear.isActiveCast();}
    public static boolean isPlanetaryKatana(ItemStack s) { return planetaryKatanaSlug(s) != null; }
    public static boolean isPlanetarySaya(ItemStack s) { return planetarySayaSlug(s) != null; }
    public static Item planetaryKatanaByPlanet(String planet) {
        return switch (planet) {
            case "mercury" -> KATANA_MERCURY.get();
            case "venus" -> KATANA_VENUS.get();
            case "mars" -> KATANA_MARS.get();
            case "jupiter" -> KATANA_JUPITER.get();
            case "saturn" -> KATANA_SATURN.get();
            case "uranus" -> KATANA_URANUS.get();
            case "neptune" -> KATANA_NEPTUNE.get();
            case "earth" -> KATANA_EARTH.get();
            default -> KATANA_MERCURY.get();
        };
    }

    public static String bossGearId(ItemStack s) {
        if (s.isEmpty()) return null;
        if (s.is(GUARDIAN_KEY_MACE.get())) return "guardian_key_mace";
        if (s.is(GUARDIAN_VENOM_BELL.get())) return "guardian_venom_bell";
        if (s.is(GUARDIAN_STORM_HAMMER.get())) return "guardian_storm_hammer";
        if (s.is(GUARDIAN_TIDE_SHIELD.get())) return "guardian_tide_shield";
        if (s.is(MERCURIOS_DISC.get())) return "mercurios_disc";
        if (s.is(ARES_WARBANNER_SPEAR.get())) return "ares_warbanner_spear";
        if (s.is(KRONAR_CHRONO_SCYTHE.get())) return "kronar_chrono_scythe";
        if (s.is(NEREION_ABYSS_TRIDENT.get())) return "nereion_abyss_trident";
        if (s.is(SOL_ECLIPSE_BLADE.get())) return "sol_eclipse_blade";
        if (s.is(VESPERA_MIRROR_GRIMOIRE.get())) return "vespera_mirror_grimoire";
        if (s.is(JOVIAN_STORM_GRIMOIRE.get())) return "jovian_storm_grimoire";
        if (s.is(OURION_STAR_GRIMOIRE.get())) return "ourion_star_grimoire";
        if (s.is(GAIA_ROOT_GRIMOIRE.get())) return "gaia_root_grimoire";
        return null;
    }
    public static String bossGearModelId(ItemStack s) {
        String id = bossGearId(s);
        return id == null ? null : "equipment/" + id;
    }
    public static boolean isMagicRelic(ItemStack s) {
        return s.is(VESPERA_MIRROR_GRIMOIRE.get()) || s.is(JOVIAN_STORM_GRIMOIRE.get())
            || s.is(OURION_STAR_GRIMOIRE.get()) || s.is(GAIA_ROOT_GRIMOIRE.get());
    }
    public static boolean isHoverRelic(ItemStack s) {
        return s.is(VESPERA_MIRROR_GRIMOIRE.get()) || s.is(OURION_STAR_GRIMOIRE.get());
    }
    public static boolean isBossWeapon(ItemStack s) {
        return bossGearId(s) != null && !isMagicRelic(s);
    }
    public static String bossArmorSet(ItemStack s) {
        if (s.getItem() instanceof BossArmorItem bi) return bi.setId;
        return null;
    }

    public static final class BossArmorItem extends ArmorItem {
        public final String setId;
        BossArmorItem(String setId, Holder<ArmorMaterial> mat, Type type, Properties props) {
            super(mat, type, props);
            this.setId = setId;
        }
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            // Set bonuses (live equipped count 0..4) are rendered in Finds.tooltip.
        }
    }

    public static final java.util.function.Supplier<CreativeModeTab> MAIN_TAB =
        TABS.register("main", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup.solrpg.main"))
            .icon(() -> new ItemStack(FREE_DAWN.get()))
            .displayItems((params, output) -> {
                for (var item : ALL) {
                    var it = item.get();
                    if (it == VOW_REBIND_SCROLL.get() || it == ABBEY_BELL_CHARM.get()) continue;
                    output.accept(it);
                }
            })
            .build());

    public static Item relicItem(int race, int tier) {
        return switch (race) {
            case 1 -> tier == 1 ? RELIC_HUMAN_1.get() : tier == 2 ? RELIC_HUMAN_2.get() : RELIC_HUMAN_3.get();
            case 2 -> tier == 1 ? RELIC_AVIAN_1.get() : tier == 2 ? RELIC_AVIAN_2.get() : RELIC_AVIAN_3.get();
            case 3 -> tier == 1 ? RELIC_DWARF_1.get() : tier == 2 ? RELIC_DWARF_2.get() : RELIC_DWARF_3.get();
            case 4 -> tier == 1 ? RELIC_FROST_1.get() : tier == 2 ? RELIC_FROST_2.get() : RELIC_FROST_3.get();
            case 5 -> tier == 1 ? RELIC_STONE_1.get() : tier == 2 ? RELIC_STONE_2.get() : RELIC_STONE_3.get();
            case 6 -> tier == 1 ? RELIC_TIDE_1.get() : tier == 2 ? RELIC_TIDE_2.get() : RELIC_TIDE_3.get();
            case 7 -> tier == 1 ? RELIC_ELF_1.get() : tier == 2 ? RELIC_ELF_2.get() : RELIC_ELF_3.get();
            case 8 -> tier == 1 ? RELIC_DEMON_1.get() : tier == 2 ? RELIC_DEMON_2.get() : RELIC_DEMON_3.get();
            case 9 -> tier == 1 ? RELIC_DRAGON_1.get() : tier == 2 ? RELIC_DRAGON_2.get() : RELIC_DRAGON_3.get();
            default -> RELIC_HUMAN_1.get();
        };
    }

    public static Item upgradeItem(int race, int targetTier) {
        return switch (race) {
            case 1 -> targetTier == 2 ? UPG_HUMAN_T2.get() : UPG_HUMAN_T3.get();
            case 2 -> targetTier == 2 ? UPG_AVIAN_T2.get() : UPG_AVIAN_T3.get();
            case 3 -> targetTier == 2 ? UPG_DWARF_T2.get() : UPG_DWARF_T3.get();
            case 4 -> targetTier == 2 ? UPG_FROST_T2.get() : UPG_FROST_T3.get();
            case 5 -> targetTier == 2 ? UPG_STONE_T2.get() : UPG_STONE_T3.get();
            case 6 -> targetTier == 2 ? UPG_TIDE_T2.get() : UPG_TIDE_T3.get();
            case 7 -> targetTier == 2 ? UPG_ELF_T2.get() : UPG_ELF_T3.get();
            case 8 -> targetTier == 2 ? UPG_DEMON_T2.get() : UPG_DEMON_T3.get();
            case 9 -> targetTier == 2 ? UPG_DRAGON_T2.get() : UPG_DRAGON_T3.get();
            default -> null;
        };
    }

    public static void register(IEventBus bus) {
        ARMOR_MATERIALS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }

    private static final class GateKey extends Item {
        final int index;
        GateKey(int n){super(new Item.Properties().stacksTo(1));index=n;}
        public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
            var stack=p.getItemInHand(hand);
            if(p instanceof ServerPlayer sp && hand==InteractionHand.MAIN_HAND && Sol.ready(sp)){
                var pos=Routes.sockets[index];
                sp.displayClientMessage(Component.translatable("solrpg.item.key_place", Component.translatable("solrpg.planet."+index), pos.getX(), pos.getY(), pos.getZ()),true);
            }
            return InteractionResultHolder.sidedSuccess(stack,l.isClientSide());
        }
    }

    private static final class SealItem extends Item {
        SealItem(Properties props) { super(props); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp) {
                Sol.cmd(sp, "function sol:locate");
                sp.getCooldowns().addCooldown(this, 10);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    private static final class LetterItem extends Item {
        private final int idx;
        LetterItem(int idx, Properties props) { super(props); this.idx = idx; }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp) {
                StoryStations.openMienLetter(sp, idx);
                sp.getCooldowns().addCooldown(this, 10);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    private static final class EchoLedgerItem extends Item {
        EchoLedgerItem(Properties props) { super(props); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp) {
                Sol.openNpcGui(sp,3,"");
                sp.getCooldowns().addCooldown(this, 20);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    private static final class ChronicleItem extends Item {
        ChronicleItem(Properties props) { super(props); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp) {
                Sol.cmd(sp, "function sol:book_ho_so");
                sp.getCooldowns().addCooldown(this, 20);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    private static final class VowScrollItem extends Item {
        VowScrollItem(Properties props) { super(props); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp && Sol.ready(sp)) {
                if (Sol.score(sp, "combat").get() > 0) {
                    sp.displayClientMessage(Component.translatable("solrpg.item.vow_combat"), true);
                    return InteractionResultHolder.fail(stack);
                }
                sp.displayClientMessage(Component.translatable("solrpg.item.vow_fixed"),true);
                return InteractionResultHolder.fail(stack);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    private static final class StatResetItem extends Item {
        StatResetItem(Properties props) { super(props); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp && Sol.ready(sp)) {
                if (Sol.score(sp, "combat").get() > 0) {
                    sp.displayClientMessage(Component.translatable("solrpg.item.respec_combat"), true);
                    return InteractionResultHolder.fail(stack);
                }
                int refundedPts = Sol.score(sp, "vit").get() + Sol.score(sp, "power").get()
                        + Sol.score(sp, "shell").get() + Sol.score(sp, "mind").get() + Sol.score(sp,"hubMagic").get() + Sol.score(sp,"hubRegen").get();
                int refundedStars = Sol.score(sp, "mend").get() + Sol.score(sp, "breath").get();
                if (refundedPts == 0 && refundedStars == 0) {
                    sp.displayClientMessage(Component.translatable("solrpg.item.respec_empty"), true);
                    return InteractionResultHolder.fail(stack);
                }
                Sol.score(sp, "vit").set(0);
                Sol.score(sp, "power").set(0);
                Sol.score(sp, "shell").set(0);
                Sol.score(sp, "mind").set(0);
                Sol.score(sp,"hubMagic").set(0); Sol.score(sp,"hubRegen").set(0);
                Sol.score(sp,"epoch").set(Sol.score(sp,"epoch").get()+1);
                Sol.score(sp, "mend").set(0);
                Sol.score(sp, "breath").set(0);
                Sol.score(sp, "swift").set(0);
                Sol.score(sp, "heart").set(0);
                var pts = Sol.score(sp, "points");
                pts.set(pts.get() + refundedPts);
                var stars = Sol.score(sp, "stars");
                stars.set(stars.get() + refundedStars);
                if (!sp.isCreative()) stack.shrink(1);
                sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.9f, 1.3f);
                sp.displayClientMessage(Component.translatable("solrpg.item.respec_done", refundedPts, refundedStars), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    private static final class AbbeyBellItem extends Item {
        AbbeyBellItem(Properties props) { super(props); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp && Sol.ready(sp)) {
                if (Sol.score(sp, "combat").get() > 0) {
                    sp.displayClientMessage(Component.translatable("solrpg.item.bell_combat"), true);
                    return InteractionResultHolder.fail(stack);
                }
                if (sp.level().dimension().location().toString().equals("sol:nhat")) {
                    sp.displayClientMessage(Component.translatable("solrpg.item.bell_sun_lock"), true);
                    return InteractionResultHolder.fail(stack);
                }
                sp.displayClientMessage(Component.translatable("solrpg.item.bell_hint"),true);
                return InteractionResultHolder.fail(stack);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    private static final class RaceUpgradeItem extends Item {
        private final int race;
        private final int targetTier;
        RaceUpgradeItem(int race, int targetTier) {
            super(new Item.Properties().stacksTo(16).rarity(targetTier == 3 ? Rarity.EPIC : Rarity.RARE));
            this.race = race;
            this.targetTier = targetTier;
        }
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.empty());
            GearTooltip.noteLine(tooltip, "tooltip.solrpg.race_upgrade.craft", GearTooltip.SECONDARY,
                Sol.RELIC_NAMES[race][targetTier - 2], Sol.RELIC_NAMES[race][targetTier - 1]);
            GearTooltip.noteLine(tooltip, "tooltip.solrpg.race_upgrade.open", GearTooltip.MUTED);
        }
    }

    static class AnChuyenMenhItem extends Item {
        AnChuyenMenhItem(Properties props) { super(props); }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.empty());
            GearTooltip.noteLine(tooltip, "tooltip.solrpg.fate_seal.1", GearTooltip.SECONDARY);
            GearTooltip.noteLine(tooltip, "tooltip.solrpg.fate_seal.2", GearTooltip.MUTED);
            GearTooltip.noteLine(tooltip, "tooltip.solrpg.fate_seal.3", GearTooltip.GOLD);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp) {
                sol.magic.FateSealServer.requestOpen(sp, hand);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    /** Interactive campaign ritual relic with distinct behavior per planet. */
    public static final class RitualToolItem extends Item {
        public final int kind; // 0=mirror, 1=cloud_lens, 2=banner, 3=frost_lens, 4=lantern, 5=astrolabe
        public final boolean spyglass;
        private final String line1, line2;

        RitualToolItem(int kind, String line1, String line2, boolean spyglass) {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
            this.kind = kind;
            this.spyglass = spyglass;
            this.line1 = line1;
            this.line2 = line2;
        }

        @Override
        public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
            return spyglass ? 1200 : 0;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return spyglass ? UseAnim.SPYGLASS : UseAnim.NONE;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (spyglass) {
                player.playSound(SoundEvents.SPYGLASS_USE, 0.8f, kind == 3 ? 1.25f : 1.0f);
                return ItemUtils.startUsingInstantly(level, player, hand);
            }
            if (player instanceof ServerPlayer sp) {
                BossRites.useTool(sp, kind);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal(line1));
            tooltip.add(Component.literal(line2));
        }
    }
}
