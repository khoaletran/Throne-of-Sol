package sol;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.PacketDistributor;
import static sol.Conquest.persistent;

/** Intercepts all clickable story tablets, ledgers, wells, Miên letters, Sun echoes, relic pedestals, vaults, and shaft plaques so they open clean UI modals instead of dumping text to chat. */
final class StoryStations {
    private static final String[] DIMS = {
        "sol:thuy", "sol:kim", "sol:hoa", "sol:moc",
        "sol:tho", "sol:bang", "sol:hai", "minecraft:overworld"
    };
    private static final String[] PLANETS = {
        "Sao Thủy", "Sao Kim", "Sao Hỏa", "Sao Mộc",
        "Sao Thổ", "Thiên Vương", "Hải Vương", "Trái Đất"
    };

    // 24 Temple story stations [planet 0..7][station 0..2] -> {title, testimony}
    private static final String[][][] STATIONS = {
        {
            {"Sổ Bà Giữ Lò", "Hôm chuông ngân tiếng cuối cùng, tôi tận mắt thấy thợ đúc vẫn đang rót vàng vào khuôn. Ai đó mặc áo trắng của Tu Viện đứng sau ống khói, bảo rằng ông ta đến chỉnh lại độ vang."},
            {"Bia Xưởng Đúc", "Chuông sắt chỉ được kéo lên tháp sau khi khuôn vàng đã nguội hẳn. Đêm đó người áo trắng rời đi trước lúc sắt đông — mang theo một bọc vải nặng kêu leng keng."},
            {"Vết Khắc Dưới Giếng", "Chỉ một quả chuông đã treo sẵn từ trước mới có thể ngân lên hôm ấy — quả chuông đồng."}
        },
        {
            {"Sổ Thợ Van", "Mùa mưa axit năm ấy, sứ giả Tu Viện bảo phải khóa van trên để tránh nước bẩn chảy vào bể chứa chung. Chúng tôi tin ông ta và khóa kín nắp đồng."},
            {"Bia Nhà Trẻ", "Van giữa bị bục từ lâu, hễ mở là khí lưu huỳnh tràn thẳng vào hầm trẻ nhỏ. Nhưng kỳ lạ là bể nước sạch ở đáy vẫn vơi đi từng đêm dù chẳng ai dùng."},
            {"Nhật Ký Dưới Bể", "Dưới đáy không có vết nứt — chỉ có một đường ống đồng mới hàn nối thẳng ngược lên cổng Tu Viện."}
        },
        {
            {"Sổ Trinh Sát", "Mọi người về nhà đều buộc cờ đỏ ở tay trái để không lạc nhau trong bão bụi. Hôm cổng bắc bị cát chôn, chỉ còn cổng nam mở — chúng tôi đi theo hàng cờ mới do sứ giả Tu Viện cắm lại."},
            {"Bia Đội Cứu Hộ", "Đợi mãi không thấy đoàn quay về. Sau cơn bão, chúng tôi lần theo hàng cờ mới ấy — chúng không dẫn về làng. Mọi lá cờ đều bị khâu ngược, chỉ thẳng về một mái nhà duy nhất: cửa quay lại Tu Viện."},
            {"Bia Dưới Giếng Băng", "Mạch nước duy nhất còn sót là khối băng cổ cạnh bia này."}
        },
        {
            {"Sổ Thợ Sét", "Đồng dẫn sét thẳng xuống giếng chứa năng lượng; cột đá thì nứt toác sau cơn bão lớn. Chúng tôi hỏi vị khách từ Tu Viện sao ông ta ghi chép tên từng thợ điện vào sổ đồng."},
            {"Bia Tháp Sấm", "Ông ta đáp rằng chỉ người còn sống mới đáng được giữ tên trên chuông. Đêm đó, tên ai vừa được đọc lên thì cột thu sét cạnh nhà người ấy lập tức tắt ngấm."},
            {"Mạch Khắc Dưới Giếng", "Cả ba cột thu sét trên sân đang bị khóa chéo."}
        },
        {
            {"Sổ Người Gác Lăng", "Mộ đức vua cũ nằm đúng giữa mộ hai người con. Xưa nay bóng vành đai quét từ tây sang đông, chạm qua vua đúng vào lượt thứ hai để báo giờ thắp hương."},
            {"Bia Thợ Đá", "Nhưng mùa này bóng đi qua mộ vua lại lóe lên một tia sáng chói bất thường — vì có một lỗ tròn bị khoét sạch giữa vành đai. Ai đủ sức khoét cả bầu trời chỉ để làm một mảnh kính?"},
            {"Bia Đồng Hồ Dưới Giếng", "Vành ngoài và vành trong lệch nhau từ ngày mảnh lõi bị lấy mất."}
        },
        {
            {"Sổ Đài Cực Quang", "Gió bắc thổi tắt hết đèn đỏ báo nhiệt. Đèn lam chỉ đường đã tắt lịm từ mùa trước — đúng hôm ngọn đèn thứ năm ở Tu Viện bật sáng."},
            {"Bia Làng Tuyết", "Đêm gió bắc hôm ấy, chỉ còn đúng ngọn đèn trắng trên thiên cầu còn le lói. Người già trong làng bảo: 'Lửa trên kia đang hút ngược hơi ấm từ dưới này lên'."},
            {"Vết Khắc Trong Băng", "Hai khối băng xanh đang khóa chặt thiên cầu."}
        },
        {
            {"Sổ Thủy Triều", "Thủy triều đen đã dâng phủ kín bậc thứ tư; bậc thứ sáu thì gãy sập từ đêm cổng Sao Thổ đóng. Người ghi chép phải đứng thu mình trên bậc thứ năm để nghe tiếng vọng cuối cùng."},
            {"Danh Sách Đen", "Chúng tôi vớt được bản mật lệnh rơi từ cổng Tu Viện: danh sách thứ tự ngắt lửa bảy cõi ngoài, kết thúc bằng Trái Đất — nơi có rễ cổ giữ chặt mạch sống cuối cùng."},
            {"Bia Cân Áp Dưới Giếng", "Ở sân trên có ba nhịp gió: gió tây, gió đông và khoảng lặng."}
        },
        {
            {"Sổ Thánh Đường", "Ba cột đá nâng mái điện thờ: cột tây mới dựng lại sau trận cháy, cột đông nhẵn bóng không có rễ. Chỉ cột giữa còn nguyên những rễ già ôm lấy lời thề đầu tiên của Bát Chung Hiệp Ước."},
            {"Bia Lời Thề Gốc", "Trên cột giữa khắc dòng chữ đã bị cạo dở: 'Khi Mặt Trời tắt dần, đừng để một mình Ngài ôm lửa chết theo. Tám chiếc chuông có thể tự nuôi nhau — nếu có người dám cắt đứt ngai vàng cũ'."},
            {"Bia Mùa Sinh Trưởng", "Rễ cổ chỉ mở đường vào đại điện cho kẻ biết nuôi sự sống, không phải kẻ đi gặt tro."}
        }
    };

    // 24 V5 puzzle clues tied to each station from read0_0..read7_2.mcfunction
    private static final String[][] CLUES = {
        {
            "Dưới phố, thợ đúc đã đặt sẵn tám chiếc bát cho ca đêm.",
            "Trong bát cuối cùng có một mẩu đồng khắc ngày mai.",
            "Trên cao, quả chuông vẫn rung. Lưỡi chuông đã bị lấy mất.\nMượn bóng gương ở bệ di vật. Dùng bóng mái che để tìm bát đồng của ngày mai."
        },
        {
            "Ba xưởng cùng ký nhận một bình dưỡng khí.",
            "Cả ba đường ống đều mang số hiệu của khu dân cư.",
            "Sau lớp hổ phách là một bàn tay vẫn giữ van ở thế mở.\nTìm dấu tay thật giữa các ảnh hổ phách. Lần theo đường khí bên dưới xưởng."
        },
        {
            "Trên hai bờ hẻm, lính gác khắc cùng một bài hát.",
            "Bức vẽ cuối bài là cây cầu ngày khánh thành.",
            "Hai lệnh phá cầu mang cùng một dấu mẻ ở mép triện.\nĐối chiếu hai bản lệnh với triện trên cầu. Trao cờ cho phía bảo vệ cầu."
        },
        {
            "Ở chân núi, mỗi ngôi nhà từng có một dây thu sét.",
            "Lên thêm một tầng, mọi đầu dây đều bị cắt sát tường.",
            "Trên đỉnh, một bó dây mới nối thẳng vào khoảng trời trống.\nTìm dây bị cắt ở hai cánh. Đứng đúng chỗ gấp của tia sét, nhìn về nơi nó sinh ra."
        },
        {
            "Kim bóng chỉ vào một ngày bị cạo mất.",
            "Dưới bản đồ mới còn hằn nét khắc của tám quỹ đạo cũ.",
            "Vành khuyết vừa đủ chỗ cho một dòng chữ. Ai đã sửa ngày tắt nắng?\nGhép hai nửa lịch và tìm cung bị xóa trên vành thiên văn."
        },
        {
            "Một đứa trẻ áp tay lên băng. Bên kia có người đáp lại.",
            "Bàn tay vẫn còn, khuôn mặt người kia đã bị đục khỏi băng.",
            "Dưới đáy vết đục còn một chữ nhỏ: Miên.\nTìm chữ dưới băng. Nối hai bàn tay bằng ánh nhìn qua tâm vòm."
        },
        {
            "Tầng trên lưu bảy bản lệnh đã thi hành.",
            "Tầng dưới lưu thư xin hoãn của cả bảy nơi. Không lá nào được mở.",
            "Bản lệnh thứ tám vẫn còn khô. Nơi nhận là Trái Đất.\nMang đèn xuống kho. Đối chiếu thư chưa mở với các bản lệnh theo mực nước."
        },
        {
            "Rễ cây giữ lại tiếng bước chân đầu tiên của ngươi ở Tu Viện.",
            "Giọng người dẫn đường vọng lên từ trong lõi. Từng tiếng trùng với nhịp nắng.",
            "Tám nhánh cây cùng đổ một bóng. Dưới bóng ấy, ngươi nhận ra Mặt Trời."
        }
    };

    // 8 Letters of Miên + epilogue (single source of truth)
    static final String[] MIEN_TITLES = {
        "Thư của Miên (1/8)", "Thư của Miên (2/8)", "Thư của Miên (3/8)", "Thư của Miên (4/8)",
        "Thư của Miên (5/8)", "Thư của Miên (6/8)", "Thư của Miên (7/8)", "Thư của Miên (8/8)",
        "Mẩu giấy hậu chiến"
    };
    static final String[] MIEN_TEXTS = {
        "Mẹ ơi, con kẹt lại Sao Thủy mất rồi. Trưa nay đứng dưới mái đá, con đếm được hai cái bóng dưới chân mình — một cái đi theo con, một cái vẫn đứng yên nhìn về phía cổng Tu Viện. Mẹ nhớ để phần cơm chiều nhé.",
        "Mẹ ơi, ở đây trời mưa màu vàng, chạm vào da là rát. Hôm nay người quản bể khóc nức nở vì bể nước lại vơi thêm một gang. Con hỏi ai uống hết, ông ấy chỉ lên vòm kính hướng về Tu Viện mà không dám nói tên.",
        "Mẹ ơi, hôm nay con suýt lạc trong bão cát. Con đi theo hàng cờ đỏ ven đường, đi mãi mới nhận ra ai đó đã khâu ngược hết vải cờ — chúng cứ dắt con quay vòng lại cánh cổng cũ. Con phải xé một góc áo làm dấu riêng để đi tiếp.",
        "Mẹ ơi, con sợ lắm. Đêm qua con gặp một người áo vàng đi ngang trạm bão. Ông ấy không hỏi con đi đâu, chỉ hỏi tên con và tên mẹ. Con thấy lạnh sống lưng nên nói dối một cái tên giả. Sáng ra, ngọn đèn ở trạm cạnh bên tắt ngúm.",
        "Mẹ ơi, con vừa đi qua con đường lát đá trắng dưới vành đai. Người gác lăng bảo chiếc vành trên trời bây giờ nhẹ hẳn đi, cứ kêu răng rắc như sắp vỡ. Con nhận ra một điều đáng sợ: các cánh cổng ở Tu Viện chỉ mở ra khi mình đi tới — chứ chẳng có cánh cổng nào dẫn thẳng về nhà mẹ cả.",
        "Mẹ ơi, ở đây lạnh đến mức mực trong bút cũng đông thành đá. Con phải hơ ngòi bút trên đèn lồng để viết mấy dòng này. Ông lão cuối cùng trong làng còn nhớ màu nắng buổi sớm vừa nhắm mắt sáng nay. Con sợ... nếu mình chậm thêm nữa, ở nhà mẹ cũng sẽ lạnh như thế này mất.",
        "Mẹ ơi, ở dưới lớp kính xanh này có tiếng thở rất khẽ, như tiếng đại dương đang hấp hối. Con tìm thấy lối quay về Trái Đất rồi! Nhưng chân con đau quá, đèn lồng cũng chỉ còn một đốm lửa bằng hạt đậu. Con sẽ ráng đi nốt chặng cuối này. Đợi con nhé mẹ.",
        "Mẹ ơi, con về tới Trái Đất rồi! Con nhìn thấy tán cây cổ thụ gần làng mình rồi. Nhưng một người áo vàng đứng ngay trước cửa cổng, bảo rằng nếu con không đi theo ông ấy vào Tu Viện thì ngoài này sẽ chẳng còn ngày mai nữa. Con không tin ông ấy. Nếu có ai nhặt được bức thư này: đừng để hắn thắp đủ tám ngọn đèn.",
        "Cảm ơn người lữ hành. Cửa nhà ở Trái Đất đã mở, và mẹ vẫn để phần cơm chiều cho con. — Miên."
    };

    private static final String[] SIDE_BONUS = {
        "iron_ingot 8", "diamond 5", "saddle 1", "gold_ingot 8",
        "diamond_chestplate 1", "diamond_sword 1", "enchanted_golden_apple 1", "netherite_ingot 1"
    };

    // 4 Sun Echoes [0..3]
    private static final String[] ECHO_TITLES = {
        "Kho Lưỡi Chuông", "Sổ Quặng Sống", "Tấm Gương Không Bóng", "Bức Thư Bỏ Trống Ngày Trở Về"
    };
    private static final String[] ECHO_STORY = {
        "Hàng trăm lưỡi chuông đồng, bạc, sắt chất cao như núi — bị tháo từ tám cõi và ném vào lò, vẫn còn âm ỉ tiếng ngân tuyệt vọng.",
        "Những thỏi vàng chảy dở còn in mờ tên người thợ mỏ, thợ sét, người gác lăng. Hắn từng nhớ tên tất cả họ — trước khi nỗi sợ bóng tối xóa sạch lòng thương.",
        "Một mặt gương đen đặt trước ngai vàng. Sol-Aureon từng soi mình mỗi ngày cho đến khi không còn thấy ánh sáng nào phản chiếu lại — chỉ thấy tro.",
        "Một lá thư nhàu nát rơi cạnh bậc thềm, nét chữ quen thuộc của Miên: 'Mẹ ơi, nếu ngày mai trời sáng lại mà con chưa về, mẹ cứ mở cửa sổ nhé. Ít nhất nắng sẽ tới trước con.' — Dòng ngày tháng bên dưới để trống."
    };
    static final String[] ECHO_CLUES = {
        "Đồng ngân trước hơi thở",
        "Triện mẻ đi trước tia sét",
        "Ngày bị mất trước đêm băng",
        "Lệnh chưa mở trước mạch rễ"
    };

    // 8 Relic Pedestals [0..7] -> {name, lore}
    private static final String[][] RELICS = {
        {"Gương đen", "Mặt gương từng phản chiếu bóng Mặt Trời, nay nứt một đường thẳng từ tâm."},
        {"Vườn lọc mây", "Những tán đồng khô khốc vẫn còn đọng giọt muối trắng."},
        {"Hành lang xương", "Những bộ giáp rỗng vẫn hướng tay về cổng nam."},
        {"Cuộn thu sét", "Bên trong cuộn đồng vẫn còn vang tiếng thì thầm đếm tên người."},
        {"Vườn vành đai", "Đá quý ở đây vẫn còn giữ nguyên đường kính khớp hệt vòm đèn Tu Viện."},
        {"Kim băng", "Chiếc kim la bàn chỉ thẳng về hướng Tu Viện, nhưng đầu kim bị cháy đen."},
        {"Đèn vực sâu", "Vang lên bảy tiếng chuông đứt quãng bị chặn giữa đường."},
        {"Thiên cầu rêu", "Rêu xanh vẫn cố mọc trùm lên mô hình Mặt Trời bằng đồng."}
    };

    static void openCard(ServerPlayer p, String badge, String title, String story, String clue, String footer) {
        var payload = new BossArt.CardPayload(badge, title, story, clue, footer);
        PacketDistributor.sendToPlayer(p, new Sol.Sync("@card|" + BossArt.JSON.toJson(payload)));
    }

    static void openVictoryCard(ServerPlayer p, int i) {
        if (i < 0 || i > 8) return;
        String story = i == 7 ? "$solrpg.dp.victory7.9\n\n$solrpg.dp.victory7.11"
            : i == 8 ? "$solrpg.dp.victory8.5\n\n$solrpg.dp.victory8.6"
            : "$solrpg.dp.victory" + i + ".6";
        String badge = i == 8 ? "$solrpg.planet.sun" : "$solrpg.planet." + i;
        String title = BossCombat.titles[i];
        String clue = "";
        boolean trueEnding = false;
        if (i == 8) {
            boolean allMien = true;
            for (int m = 0; m < 8; m++) {
                if (!hasAdv(p, "sol:side" + m)) { allMien = false; break; }
            }
            if (allMien) {
                trueEnding = true;
                clue = "$solrpg.story.mien.text.8";
                if (p.getInventory().countItem(SolItems.MIEN_LETTER_EPILOGUE.get()) == 0) {
                    Sol.cmd(p, "give @s solrpg:mien_letter_epilogue 1");
                }
            }
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.85f, 1.0f);
        } else {
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.1f);
        }
        String footer = trueEnding ? "$solrpg.story.victory.true_ending_footer" : "$solrpg.story.victory.footer";
        openCard(p, badge, title, story, clue, footer);
    }

    static void openMienLetter(ServerPlayer p, int idx) {
        if (idx < 0 || idx >= MIEN_TEXTS.length) return;
        String badge = idx < 8 ? "$solrpg.story.mien.badge|" + (idx + 1) : "$solrpg.story.mien.epilogue_badge";
        String clue = idx < 8 ? "$solrpg.story.mien.clue" : "";
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1.0f);
        openCard(p, badge, "$solrpg.story.mien.title." + idx, "$solrpg.story.mien.text." + idx, clue, "$solrpg.story.mien.saved_footer");
    }

    private static boolean hasAdv(ServerPlayer p, String id) {
        var adv = p.server.getAdvancements().get(ResourceLocation.parse(id));
        return adv != null && p.getAdvancements().getOrStartProgress(adv).isDone();
    }

    private static String stationClue(int i, int k) {
        String key = "$solrpg.story.clue." + i + "_" + k;
        if (i == 7) {
            boolean tree = EarthTree.active();
            if (k == 0 && tree) return key + "\n$solrpg.story.clue.7_0_tree";
            if (k == 1 && tree) return key + "\n$solrpg.story.clue.7_1_tree";
            if (k == 2) return key + "\n" + (tree ? "$solrpg.story.clue.7_2_tree" : "$solrpg.story.clue.7_2_old");
        }
        return key;
    }

    private static final Set<Block> PLACEHOLDERS = Set.of(
        Blocks.SHROOMLIGHT, Blocks.SEA_LANTERN, Blocks.WAXED_CUT_COPPER, Blocks.CUT_COPPER,
        Blocks.COPPER_BLOCK, Blocks.WAXED_COPPER_BLOCK, Blocks.LECTERN, Blocks.ANVIL,
        Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL, Blocks.GLOWSTONE, Blocks.AMETHYST_BLOCK,
        Blocks.CRYING_OBSIDIAN, Blocks.GOLD_BLOCK, Blocks.EMERALD_BLOCK, Blocks.DIAMOND_BLOCK,
        Blocks.REDSTONE_BLOCK, Blocks.LAPIS_BLOCK, Blocks.IRON_BLOCK, Blocks.LODESTONE,
        Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE
    );

    private static final java.util.regex.Pattern STATION_TAG = java.util.regex.Pattern.compile(
        "s[0-8]_[0-3]|relic[0-7]|ans[0-7]_[0-2]|vault4|vault6|help[16]_[0-2]|down[16]_[0-2]|sunkey[0-2]"
    );

    static void clearPlaceholders(ServerPlayer p) {
        var lvl = p.serverLevel();
        if (!lvl.dimension().location().getNamespace().equals("sol")) return;
        var list = lvl.getEntitiesOfClass(Interaction.class, p.getBoundingBox().inflate(48));
        for (var inter : list) {
            boolean isStation = false;
            for (String tag : inter.getTags()) {
                if (STATION_TAG.matcher(tag).matches()) {
                    isStation = true;
                    break;
                }
            }
            if (!isStation) continue;
            BlockPos pos = inter.blockPosition();
            Block b = lvl.getBlockState(pos).getBlock();
            if (PLACEHOLDERS.contains(b)) {
                lvl.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 3);
            }
        }
    }

    static boolean tryInteract(ServerPlayer p, Interaction inter) {
        var tags = inter.getTags();
        if (tags.isEmpty()) return false;
        var pd = persistent(p);
        long nowTick = p.level().getGameTime();
        String matched = null;
        for (String tag : tags) {
            if (tag.matches("s[0-8]_[0-3]") || tag.matches("relic[0-7]")
                || tag.equals("vault4") || tag.equals("vault6")
                || tag.matches("help[16]_[0-2]")) {
                matched = tag;
                break;
            }
        }
        if (matched == null) return false;
        if (pd.getLong("lastStationTouch") == nowTick) return true;
        pd.putLong("lastStationTouch", nowTick);

        int s = Ritual.stage(p);
        String dim = p.level().dimension().location().toString();

        // 1. 24 Temple Story Stations (s0_0..s7_2)
        if (matched.matches("s[0-7]_[0-2]")) {
            int i = matched.charAt(1) - '0';
            int k = matched.charAt(3) - '0';
            int base = i * 10 + 5;
            if (k == 0 || k == 1) {
                if (s < base) {
                    Ritual.sayTr(p, "solrpg.story.msg.missing_prev");
                    return true;
                }
                String pairKey = "solStPair" + i;
                int mask = pd.getInt(pairKey);
                // Compatibility with older saves that always read k=0 before k=1.
                if (mask == 0 && s >= base + 1) mask |= 1;
                if (s >= base + 2) mask |= 3;
                boolean advanced = false;
                if ((mask & (1 << k)) == 0 && dim.equals(DIMS[i])) {
                    mask |= (1 << k);
                    pd.putInt(pairKey, mask);
                    int count = Integer.bitCount(mask & 3);
                    int targetTd = base + count;
                    if (s < targetTd) Sol.score(p, "td").set(targetTd);
                    Sol.cmd(p, "advancement grant @s only sol:q" + (base + 1 + k));
                    if (count == 2) {
                        Sol.cmd(p, "advancement grant @s only sol:q" + (base + 1));
                        Sol.cmd(p, "advancement grant @s only sol:q" + (base + 2));
                    }
                    advanced = true;
                    p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85f, 1.15f);
                    PartyQuestSync.syncFrom(p);
                } else {
                    p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1.0f);
                }
                String footer = advanced
                    ? "$solrpg.story.footer.progress|" + Integer.bitCount(mask & 3)
                    : "$solrpg.story.footer.recorded";
                openCard(p, "$solrpg.story.station.badge|$solrpg.planet." + i + "|" + (k + 1),
                    "$solrpg.story.station.title." + i + "_" + k,
                    "$solrpg.story.station.text." + i + "_" + k,
                    stationClue(i, k), footer);
                return true;
            }
            int need = base + k;
            if (s < need) {
                Ritual.sayTr(p, "solrpg.story.msg.missing_prev");
                return true;
            }
            boolean advanced = false;
            if (s == need && dim.equals(DIMS[i])) {
                Sol.score(p, "td").set(need + 1);
                Sol.cmd(p, "advancement grant @s only sol:q" + (need + 1));
                advanced = true;
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85f, 1.15f);
                PartyQuestSync.syncFrom(p);
            } else {
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1.0f);
            }
            String footer = advanced
                ? "$solrpg.story.footer.progress|" + (k + 1)
                : "$solrpg.story.footer.recorded";
            openCard(p, "$solrpg.story.station.badge|$solrpg.planet." + i + "|" + (k + 1),
                "$solrpg.story.station.title." + i + "_" + k,
                "$solrpg.story.station.text." + i + "_" + k,
                stationClue(i, k), footer);
            return true;
        }

        // 2. 8 Side Letter Stations (s0_3..s7_3)
        if (matched.matches("s[0-7]_3")) {
            int i = matched.charAt(1) - '0';
            if (s < i * 10 + 5) {
                Ritual.sayTr(p, "solrpg.story.msg.missing_prev");
                return true;
            }
            boolean firstTime = !hasAdv(p, "sol:side" + i);
            if (firstTime) {
                Sol.cmd(p, "advancement grant @s only sol:side" + i);
                Sol.cmd(p, "give @s solrpg:mien_letter_" + (i + 1) + " 1");
                Sol.cmd(p, "give @s " + SIDE_BONUS[i]);
                if (i == 0) Sol.cmd(p, "execute unless entity @e[tag=exile0,distance=..64] positioned ~5 ~ ~ run summon cataclysm:amethyst_crab ~ ~1 ~ {Tags:[\"exile0\"],PersistenceRequired:1b}");
                if (i == 2) Sol.cmd(p, "execute unless entity @e[tag=exile2,distance=..64] positioned ~5 ~ ~ run summon cataclysm:ignited_revenant ~ ~1 ~ {Tags:[\"exile2\"],PersistenceRequired:1b}");
                if (i == 6) Sol.cmd(p, "execute unless entity @e[tag=exile6,distance=..64] positioned ~5 ~ ~ run summon cataclysm:coralssus ~ ~1 ~ {Tags:[\"exile6\"],PersistenceRequired:1b}");
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.25f);
            } else {
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1.0f);
            }
            String footer = firstTime
                ? "$solrpg.story.mien.footer_new|" + (i + 1)
                : "$solrpg.story.mien.footer_have|" + (i + 1);
            openCard(p, "$solrpg.story.mien.planet_badge|$solrpg.planet." + i + "|" + (i + 1),
                "$solrpg.story.mien.title." + i,
                "$solrpg.story.mien.text." + i,
                "$solrpg.story.mien.clue", footer);
            return true;
        }

        // 3. 4 Sun Echo Stations (s8_0..s8_3)
        if (matched.matches("s8_[0-3]")) {
            int j = matched.charAt(3) - '0';
            if (!dim.equals("sol:nhat") || s < 80) {
                Ritual.sayTr(p, "solrpg.story.msg.echo_locked");
                return true;
            }
            p.addTag("echo99_" + j);
            Trial5.echo(p, j);
            String clue = "$solrpg.story.echo.clue_fmt|" + (j + 1) + "|$solrpg.story.echo.clue." + j;
            if (pd.getInt(Trial5.key(8)) == 15) {
                clue += "\n$solrpg.story.echo.all_found";
            }
            openCard(p, "$solrpg.story.echo.badge|" + (j + 1),
                "$solrpg.story.echo.title." + j,
                "$solrpg.story.echo.text." + j,
                clue,
                "$solrpg.story.echo.footer|" + (j + 1));
            return true;
        }

        // 4. 8 Relic Pedestals (relic0..relic7) — strictly locked to td >= i*10+8; grants only temporary ritual_* tool (no curio_* keepsake, no bloodline_essence)
        if (matched.matches("relic[0-7]")) {
            int i = matched.charAt(5) - '0';
            if (!dim.equals(DIMS[i])) {
                Ritual.sayTr(p, "solrpg.story.msg.relic_locked");
                return true;
            }
            if (s < i * 10 + 8) {
                int readCount = Math.max(0, s - (i * 10 + 5));
                Ritual.sayTr(p, "solrpg.story.msg.relic_sealed", readCount);
                return true;
            }
            if (s == i * 10 + 8) {
                if (!hasAdv(p, "sol:relic" + i)) Sol.cmd(p, "advancement grant @s only sol:relic" + i);
                boolean hasTool = (i == 0 || i == 1 || i == 5 || i == 6 || i == 7);
                if (hasTool) {
                    BossRites.grantTool(p, i + 8);
                    BossRites.record(p, i + 8, 1);
                } else {
                    p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.2f);
                }
                openCard(p, "$solrpg.story.relic.badge|$solrpg.planet." + i,
                    "$solrpg.story.relic.name." + i,
                    "$solrpg.story.relic.lore." + i,
                    hasTool ? "$solrpg.story.relic.clue_tool" : "$solrpg.story.relic.clue_plain",
                    hasTool ? "$solrpg.story.relic.footer_tool" : "$solrpg.story.relic.footer_plain");
                return true;
            }
            openCard(p, "$solrpg.story.relic.badge|$solrpg.planet." + i,
                "$solrpg.story.relic.name." + i,
                "$solrpg.story.relic.lore." + i,
                "$solrpg.story.relic.clue_plain",
                "$solrpg.story.relic.footer_done");
            return true;
        }

        // 5. 2 Memory Vaults (vault4, vault6) — strictly locked to td >= i*10+8; no bloodline_essence
        if (matched.equals("vault4") || matched.equals("vault6")) {
            int i = matched.equals("vault4") ? 4 : 6;
            if (!dim.equals(DIMS[i])) {
                Ritual.sayTr(p, "solrpg.story.msg.vault_locked");
                return true;
            }
            if (s < i * 10 + 8) {
                int readCount = Math.max(0, s - (i * 10 + 5));
                Ritual.sayTr(p, "solrpg.story.msg.vault_sealed", readCount);
                return true;
            }
            boolean firstTime = !hasAdv(p, "sol:" + matched);
            String memItem = i == 4 ? "memory_inner_ring" : "memory_abyss_echo";
            String title = i == 4 ? "$solrpg.story.vault.4.title" : "$solrpg.story.vault.6.title";
            String story = i == 4 ? "$solrpg.story.vault.4.story" : "$solrpg.story.vault.6.story";
            if (firstTime) {
                Sol.cmd(p, "advancement grant @s only sol:" + matched);
                Sol.cmd(p, "give @s solrpg:" + memItem + " 1");
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.2f);
            }
            openCard(p, "$solrpg.story.vault.badge|$solrpg.planet." + i, title, story,
                "$solrpg.story.vault.clue",
                firstTime ? "$solrpg.story.vault.footer_new" : "$solrpg.story.vault.footer_have");
            return true;
        }

        // 6. 6 Shaft Floor Help Plaques (help1_0..2, help6_0..2) — strictly locked to td >= i*10+9 & current floor
        if (matched.matches("help[16]_[0-2]")) {
            int k = matched.charAt(4) == '1' ? 0 : 1;
            int i = k == 0 ? 1 : 6;
            int f = matched.charAt(6) - '0';
            if (!dim.equals(DIMS[i]) || s < i * 10 + 9 || f > pd.getInt("vaultProof" + i)) {
                Ritual.sayTr(p, "solrpg.story.msg.shaft_locked");
                return true;
            }
            BossRites.record(p, i + 8, 1 << (12 + f));
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.85f, 1.0f);
            openCard(p, "$solrpg.story.shaft.badge|$solrpg.planet." + i + "|" + (f + 1),
                "$solrpg.story.shaft.title|" + (f + 1),
                "$solrpg.rite.deep." + k + "_" + f,
                "$solrpg.story.shaft.clue",
                "$solrpg.story.shaft.footer|" + (f + 1));
            return true;
        }

        return false;
    }
}
