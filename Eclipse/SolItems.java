package sol;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SolItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("solrpg");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "solrpg");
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
    public static final DeferredItem<Item> BLOODLINE_ESSENCE = reg("bloodline_essence", () -> new EssenceItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)));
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
    public static final DeferredItem<Item> MARS_ICE_CORE = simple("mars_ice_core", 16);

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

    public static final DeferredItem<Item> CURIO_BLACK_MIRROR = simple("curio_black_mirror", 1);
    public static final DeferredItem<Item> CURIO_CLOUD_FILTER = simple("curio_cloud_filter", 1);
    public static final DeferredItem<Item> CURIO_BONE_ARMOR = simple("curio_bone_armor", 1);
    public static final DeferredItem<Item> CURIO_STORM_COIL = simple("curio_storm_coil", 1);
    public static final DeferredItem<Item> CURIO_RING_GARDEN = simple("curio_ring_garden", 1);
    public static final DeferredItem<Item> CURIO_FROST_NEEDLE = simple("curio_frost_needle", 1);
    public static final DeferredItem<Item> CURIO_ABYSS_LAMP = simple("curio_abyss_lamp", 1);
    public static final DeferredItem<Item> CURIO_MOSS_ORRERY = simple("curio_moss_orrery", 1);

    public static final DeferredItem<Item> MEMORY_INNER_RING = simple("memory_inner_ring", 1);
    public static final DeferredItem<Item> MEMORY_ABYSS_ECHO = simple("memory_abyss_echo", 1);

    public static final DeferredItem<Item> SUN_ECHO_CLAPPER = simple("sun_echo_clapper", 1);
    public static final DeferredItem<Item> SUN_ECHO_INGOT = simple("sun_echo_ingot", 1);
    public static final DeferredItem<Item> SUN_ECHO_MIRROR = simple("sun_echo_mirror", 1);
    public static final DeferredItem<Item> SUN_ECHO_LETTER = simple("sun_echo_letter", 1);

    // 7. 4 System & Utility items (#107-110)
    public static final DeferredItem<Item> ASHEN_CHRONICLE = reg("ashen_chronicle", () -> new ChronicleItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> ECHO_LEDGER = reg("echo_ledger", () -> new EchoLedgerItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> STAT_RESET_ASH = reg("stat_reset_ash", () -> new StatResetItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> ABBEY_BELL_CHARM = reg("abbey_bell_charm", () -> new AbbeyBellItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final java.util.function.Supplier<CreativeModeTab> MAIN_TAB =
        TABS.register("main", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup.solrpg.main"))
            .icon(() -> new ItemStack(FREE_DAWN.get()))
            .displayItems((params, output) -> {
                for (var item : ALL) output.accept(item.get());
            })
            .build());

    private static final String[] MIEN_TEXTS = {
        "§6[Thư của Miên 1/8] §fMẹ ơi, con kẹt lại Sao Thủy mất rồi. Trưa nay đứng dưới mái đá, con đếm được hai cái bóng dưới chân mình — một cái đi theo con, một cái vẫn đứng yên nhìn về phía cổng Tu Viện. Mẹ nhớ để phần cơm chiều nhé.",
        "§6[Thư của Miên 2/8] §fMẹ ơi, ở đây trời mưa màu vàng, chạm vào da là rát. Hôm nay người quản bể khóc nức nở vì bể nước lại vơi thêm một gang. Con hỏi ai uống hết, ông ấy chỉ lên vòm kính hướng về Tu Viện mà không dám nói tên.",
        "§6[Thư của Miên 3/8] §fMẹ ơi, hôm nay con suýt lạc trong bão cát. Con đi theo hàng cờ đỏ ven đường, đi mãi mới nhận ra ai đó đã khâu ngược hết vải cờ — chúng cứ dắt con quay vòng lại cánh cổng cũ. Con phải xé một góc áo làm dấu riêng để đi tiếp.",
        "§6[Thư của Miên 4/8] §fMẹ ơi, con sợ lắm. Đêm qua con gặp một người áo vàng đi ngang trạm bão. Ông ấy không hỏi con đi đâu, chỉ hỏi tên con và tên mẹ. Con thấy lạnh sống lưng nên nói dối một cái tên giả. Sáng ra, ngọn đèn ở trạm cạnh bên tắt ngúm.",
        "§6[Thư của Miên 5/8] §fMẹ ơi, con vừa đi qua con đường lát đá trắng dưới vành đai. Người gác lăng bảo chiếc vành trên trời bây giờ nhẹ hẳn đi, cứ kêu răng rắc như sắp vỡ. Con nhận ra một điều đáng sợ: các cánh cổng ở Tu Viện chỉ mở ra khi mình đi tới — chứ chẳng có cánh cổng nào dẫn thẳng về nhà mẹ cả.",
        "§6[Thư của Miên 6/8] §fMẹ ơi, ở đây lạnh đến mức mực trong bút cũng đông thành đá. Con phải hơ ngòi bút trên đèn lồng để viết mấy dòng này. Ông lão cuối cùng trong làng còn nhớ màu nắng buổi sớm vừa nhắm mắt sáng nay. Con sợ... nếu mình chậm thêm nữa, ở nhà mẹ cũng sẽ lạnh như thế này mất.",
        "§6[Thư của Miên 7/8] §fMẹ ơi, ở dưới lớp kính xanh này có tiếng thở rất khẽ, như tiếng đại dương đang hấp hối. Con tìm thấy lối quay về Trái Đất rồi! Nhưng chân con đau quá, đèn lồng cũng chỉ còn một đốm lửa bằng hạt đậu. Con sẽ ráng đi nốt chặng cuối này. Đợi con nhé mẹ.",
        "§6[Thư của Miên 8/8] §fMẹ ơi, con về tới Trái Đất rồi! Con nhìn thấy tán cây cổ thụ gần làng mình rồi. Nhưng một người áo vàng đứng ngay trước cửa cổng, bảo rằng nếu con không đi theo ông ấy vào Tu Viện thì ngoài này sẽ chẳng còn ngày mai nữa. Con không tin ông ấy. Nếu có ai nhặt được bức thư này: §cđừng để hắn thắp đủ tám ngọn đèn.",
        "§e[Mẩu giấy hậu chiến] §fCảm ơn người lữ hành. Cửa nhà ở Trái Đất đã mở, và mẹ vẫn để phần cơm chiều cho con. — Miên."
    };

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
                sp.displayClientMessage(Component.literal("Về Tu Viện • Đặt chìa vào bệ "+Routes.worlds[index]+
                    " (X "+pos.getX()+", Y "+pos.getY()+", Z "+pos.getZ()+")"),true);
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
            if (!level.isClientSide() && idx >= 0 && idx < MIEN_TEXTS.length) {
                player.displayClientMessage(Component.literal(MIEN_TEXTS[idx]), false);
                level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1.0f);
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

    private static final class EssenceItem extends Item {
        EssenceItem(Properties props) { super(props); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer sp && Sol.ready(sp)) {
                var ess = Sol.score(sp, "essence");
                ess.set(ess.get() + 1);
                if (!sp.isCreative()) stack.shrink(1);
                sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.2f);
                sp.serverLevel().sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.0, sp.getZ(), 12, 0.3, 0.5, 0.3, 0.03);
                sp.displayClientMessage(Component.literal("§6✦ Hấp thụ +1 Tinh Chất Huyết Thống §7(Tổng: " + ess.get() + ")"), true);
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
                    sp.displayClientMessage(Component.literal("§cĐang giao tranh — chưa thể dùng Khế Ước Cải Huyết."), true);
                    return InteractionResultHolder.fail(stack);
                }
                sp.displayClientMessage(Component.literal("Khế ước chủng tộc đã cố định."),true);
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
                    sp.displayClientMessage(Component.literal("§cĐang giao tranh — chưa thể tẩy tủy."), true);
                    return InteractionResultHolder.fail(stack);
                }
                int refundedPts = Sol.score(sp, "vit").get() + Sol.score(sp, "power").get()
                        + Sol.score(sp, "shell").get() + Sol.score(sp, "mind").get() + Sol.score(sp,"hubMagic").get() + Sol.score(sp,"hubRegen").get();
                int refundedStars = Sol.score(sp, "mend").get() + Sol.score(sp, "breath").get();
                if (refundedPts == 0 && refundedStars == 0) {
                    sp.displayClientMessage(Component.literal("§7Chưa có điểm chỉ số hay đột phá nào để hoàn trả."), true);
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
                sp.displayClientMessage(Component.literal("§6✦ Đã tẩy tủy: hoàn trả §e" + refundedPts + " điểm chỉ số §6và §e" + refundedStars + " điểm đột phá."), false);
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
                    sp.displayClientMessage(Component.literal("§cĐang giao tranh — chưa thể rung Chuông Hồi Tu Viện."), true);
                    return InteractionResultHolder.fail(stack);
                }
                if (sp.level().dimension().location().toString().equals("sol:nhat")) {
                    sp.displayClientMessage(Component.literal("§cCõi Mặt Trời đang khóa mạch cổng Tu Viện!"), true);
                    return InteractionResultHolder.fail(stack);
                }
                sp.displayClientMessage(Component.literal("Chọn Tu Viện Quang Miện tại Waystone."),true);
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
            tooltip.add(Component.literal("§7Ghép với "+Sol.RELIC_NAMES[race][targetTier-2]+" để chế "+Sol.RELIC_NAMES[race][targetTier-1]+"."));
            tooltip.add(Component.literal("§7Mở K → Chủng tộc để tiến hóa."));
        }
    }

    static class AnChuyenMenhItem extends Item {
        AnChuyenMenhItem(Properties props) { super(props); }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§7Thức tỉnh hoặc thay bộ năng lực hiện tại bằng một bộ ngẫu nhiên khác."));
            tooltip.add(Component.literal("§7Dùng được khi chưa có năng lực hoặc đã mở hết chiêu bộ hiện tại (ngoài giao tranh)."));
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
}
