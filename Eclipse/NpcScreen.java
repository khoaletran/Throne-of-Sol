package sol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class NpcScreen extends Screen {
    static final int W = 368, H = 236, GOLD = 0xffffcf78;
    static int curTab = 0, curTd = 0, curRace = 0, curNav = 0, lorePage = 0;
    static boolean showConfront = false, showSecret = false, showKeeper = false;
    static String statusMsg = "";

    int x, y;

    NpcScreen(int tab) {
        super(Component.literal("Tu Viện Quang Miện"));
        curTab = tab;
    }

    static void open(int tab) {
        showConfront = showSecret = showKeeper = false;
        statusMsg = "";
        if (Panel.state != null) {
            curTd = Panel.state[0];
            curRace = Panel.state[1];
        }
        Minecraft.getInstance().setScreen(new NpcScreen(tab));
    }

    static void receive(String data) {
        String[] parts = data.split("\\|", 6);
        if (parts.length < 6) return;
        int tab = parseInt(parts[1], curTab);
        curTd = parseInt(parts[2], curTd);
        curRace = parseInt(parts[3], curRace);
        curNav = parseInt(parts[4], curNav);
        statusMsg = parts[5];
        var m = Minecraft.getInstance();
        if (m.screen instanceof NpcScreen ns) {
            if (tab >= 0 && tab <= 5) curTab = tab;
            ns.rebuildWidgets();
        } else {
            showConfront = showSecret = showKeeper = false;
            m.setScreen(new NpcScreen(tab));
        }
    }

    static int parseInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    static void send(int actionId) {
        PacketDistributor.sendToServer(new Sol.Action(actionId));
    }

    private final class NpcButton extends Button {
        final boolean active;
        NpcButton(int u, int v, int w, String text, boolean active, Runnable action) {
            super(NpcScreen.this.x + u, NpcScreen.this.y + v, w, 17, Component.literal(text), b -> action.run(), DEFAULT_NARRATION);
            this.active = active;
        }
        protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
            int a = getX(), b = getY(), w = getWidth();
            Choice.cut(g, a, b, w, 17, active ? Choice.JADE : isHoveredOrFocused() ? GOLD : Choice.LINE);
            Choice.cut(g, a + 1, b + 1, w - 2, 15, active ? 0xff153932 : isHoveredOrFocused() ? 0xff393022 : 0xff24211f);
            g.drawCenteredString(font, getMessage(), a + w / 2, b + 5, active ? Choice.JADE : Choice.PALE);
        }
    }

    void btn(int u, int v, int w, String s, boolean active, Runnable r) {
        addRenderableWidget(new NpcButton(u, v, w, s, active, r));
    }

    @Override
    protected void init() {
        x = (width - W) / 2;
        y = (height - H) / 2;
        if (curTab == 5) {
            btn(128, 206, 112, "Đóng", false, this::onClose);
            return;
        }
        String[] tabs = {"Dẫn Đường", "Aurelius", "Kael", "Hồi Âm", "Tiện Ích"};
        for (int i = 0; i < tabs.length; i++) {
            int j = i;
            btn(10 + i * 70, 26, 68, tabs[i], curTab == i, () -> {
                curTab = j;
                showConfront = showSecret = showKeeper = false;
                statusMsg = "";
                rebuildWidgets();
            });
        }

        if (curTab == 0) {
            int bx = 12;
            if (curTd == 0 && curRace > 0) {
                btn(bx, 206, 108, "Lập Lời Thề", false, () -> send(1));
                bx += 114;
            }
            if (curTd >= 40) {
                btn(bx, 206, 104, showConfront ? "Lời Thoại Chính" : "Đối Chất", showConfront, () -> {
                    showConfront = !showConfront;
                    rebuildWidgets();
                });
                bx += 110;
            }
            btn(bx, 206, 98, "Mở Tiện Ích", false, () -> { curTab = 4; rebuildWidgets(); });
        } else if (curTab == 1) {
            int bx = 12;
            if (curTd >= 40) {
                btn(bx, 206, 98, showSecret ? "Biên Niên" : "Hỏi Kín", showSecret, () -> {
                    showSecret = !showSecret;
                    showKeeper = false;
                    rebuildWidgets();
                });
                bx += 104;
            }
            btn(bx, 206, 110, showKeeper ? "Lời Aurelius" : "Ai Giữ Điện?", showKeeper, () -> {
                showKeeper = !showKeeper;
                showSecret = false;
                rebuildWidgets();
            });
        } else if (curTab == 2) {
            int bx = 12;
            if (curTd < 2) {
                btn(bx, 206, 152, "Luyện Tập • Nhận Ấn", false, () -> send(2));
                bx += 158;
            }
            btn(bx, 206, 110, showKeeper ? "Lời Kael" : "Ai Giữ Điện?", showKeeper, () -> {
                showKeeper = !showKeeper;
                rebuildWidgets();
            });
        } else if (curTab == 3) {
            btn(12, 206, 76, "< Trước", false, () -> { if (lorePage > 0) lorePage--; rebuildWidgets(); });
            btn(94, 206, 76, "Sau >", false, () -> { if (lorePage < 8) lorePage++; rebuildWidgets(); });
            btn(246, 206, 110, "Ai Giữ Điện?", showKeeper, () -> { showKeeper = !showKeeper; rebuildWidgets(); });
        } else if (curTab == 4) {
            btn(18, 62, 160, "Xin Ấn Hành Tinh", false, () -> send(3));
            btn(190, 62, 160, "Xin Lại Chìa Cổng", false, () -> send(5));
            btn(18, 86, 160, "Xin Ấn Làng (Waystone)", false, () -> send(7));
            btn(190, 86, 160, "Tắt Dấu Chỉ Đường", false, () -> send(4));
            btn(18, 110, 332, "Nhận Sách Hồ Sơ Tro Tàn (Patchouli)", false, () -> send(6));
        }
        btn(296, 206, 60, "Đóng", false, this::onClose);
    }

    static String guideLine(int td) {
        if (td < 10) return "Chào kẻ lữ hành. Mặt Trời đang tắt dần và tám chiếc chuông neo giữ hơi ấm đã câm lặng. Hãy tìm tám chiếc chìa ở thế giới ngoài kia, mang tám Huy Hiệu Chuông về đây — ta sẽ giữ hộ để thắp lại bình minh cho tất cả.";
        if (td < 20) return "Ngọn đèn thứ nhất đã sáng. Đừng bận tâm lời oán thán của Hộ Vệ Sao Thủy — sống một mình giữa trưa thiêu trăm năm khiến ai cũng sinh nghi. Về phần chiếc lưỡi chuông... chính ta từng nhờ thợ mang đi sửa trước khi cổng đóng.";
        if (td < 30) return "Hai ngọn đèn. Hơi ấm đã chạm tới tường đông Tu Viện rồi đấy. Ta từng cân từng giọt nước bốc hơi ở Sao Kim — để chia đều cho tám cõi khỏi cạn kiệt. Kẻ ích kỷ nhìn phép đo nào cũng ra lòng tham thôi.";
        if (td < 40) return "Ba ngọn đèn. Bão cát ở Sao Hỏa đã che mắt họ quá lâu, đến mức cờ chỉ đường về nhà họ cũng tưởng là cạm bẫy. Mỗi lần ngươi trở về, Tu Viện lại sáng hơn. Đừng dừng lại khi bình minh đã gần kề.";
        if (td < 50) return "Bốn ngọn đèn — đã đi được nửa đường. Đừng nghe Aurelius lẩm bẩm chuyện vết khắc trên chuông; lão già ấy đọc nhiều sách cũ quá nên hoa mắt thôi. Cầm ấn Sao Thổ đi ngay đi.";
        if (td < 60) return "Năm ngọn đèn. Đúng, Tu Viện này lấy lửa từ những chiếc vành Sao Thổ. Nhưng hỏi thật nhé: giữa để tám cõi chết cóng và gom lửa về một nơi đủ sáng để sống tiếp — ngươi nghĩ ta còn lựa chọn nào khác?";
        if (td < 70) return "Sáu ngọn đèn. Ngươi trách ta làm một ngôi làng quên mất bình minh... Ngươi chưa từng nếm trải cảm giác tự mình lạnh dần từ trong lõi tim đâu. Chỉ còn Hải Vương và Trái Đất thôi.";
        if (td < 80) return "Bảy tiếng gọi đi, không một tiếng quay về... Phải, vì ta không cho chúng quay về. Nếu để chúng tản ra, ta sẽ tắt ngay đêm nay. Mang chiếc neo cuối cùng ở Trái Đất về đây!";
        if (td < 90) return "Ta đã cho ngươi cơ hội đứng dưới mái sáng của ta. Ngươi vẫn chọn nghe lời một gốc cây mục. Ta sẽ kéo cả Tu Viện này về tận lò lửa — để ngươi tận mắt thấy khi Mặt Trời không còn nhân nhượng nữa!";
        return "Ngọn đèn Tu Viện không còn cháy để giữ riêng cho một người nữa. Tám chiếc chuông đã ngân lại cùng một nhịp trên bầu trời.";
    }

    static String raceVow(int r) {
        return switch (r) {
            case 1 -> "Huyết thống Người: Đôi tay không mang ấn thiên thể ấy mới chạm được vào tám chiếc khóa.";
            case 2 -> "Huyết thống Điểu Tộc: Đôi cánh ngươi từng chạm mây Sao Mộc. Đừng để gió hóa thành dao băng.";
            case 3 -> "Huyết thống Người Lùn: Tổ tiên ngươi đã đúc tám chiếc chuông này dưới hầm sâu.";
            case 4 -> "Huyết thống Tộc Băng: Thứ đang giết tộc ngươi ngoài kia là cái lạnh không bao giờ tan.";
            case 5 -> "Huyết thống Thạch Tộc: Đá không biết sợ nóng. Hãy giúp ta giữ tám cõi nứt vỡ lại.";
            case 6 -> "Huyết thống Triều Tộc: Biển của tộc ngươi đã bắt đầu đông cứng từ đáy.";
            case 7 -> "Huyết thống Tinh Linh: Đôi tai dài của ngươi nghe được cả tiếng rễ cây khô khát.";
            case 8 -> "Huyết thống Ác Quỷ: Lửa đen của tộc ngươi từng cháy rực dưới địa cung Sao Kim.";
            case 9 -> "Huyết thống Long Tộc: Huyết mạch Cổ Long không thể cúi đầu trước bóng đêm.";
            default -> "";
        };
    }

    static String aureliusLine(int td) {
        if (td < 10) return "Ta là Aurelius, người chép biên niên cho Tu Viện. Đêm qua có chuyện rất lạ: trên chiếc chuông đồng lưu danh tám Hộ Vệ, sáng nay lại hiện thêm một dòng chữ lạ khắc đè bên dưới từng tên. Nét khắc cháy sém như bị nung bằng lửa Mặt Trời. Trong mỗi điện thờ giờ có tới hai kẻ canh giữ.";
        if (td < 40) return "Ta đã chép lại lời chứng ngươi mang về vào cuốn Hồi Âm. Kỳ lạ thật... trong sử cũ ghi Hộ Vệ Sao Thủy và Dẫn Đường từng là tri kỷ. Tại sao lời chứng lại nghe như hai người đã trở mặt từ trước khi cổng đóng?";
        if (td < 60) return "Đêm qua ta soi nét khắc tên thứ hai trên chuông bằng kính lúp và đối chiếu với sổ ký nhận của Dẫn Đường. Nét chữ giống nhau từng đường dao. Chính người đứng giữa sảnh kia đã gửi lũ Vỏ Ấn đi khóa miệng các Hộ Vệ!";
        if (td < 70) return "Ta vừa đo lại nhiệt độ tám bệ cổng. Ngọn đèn Tu Viện sáng hơn không phải vì Mặt Trời khỏe lại — mà vì nhiệt độ của sáu hành tinh ngươi vừa đi qua đã tụt xuống gần mức đóng băng.";
        if (td < 90) return "Còn mỗi Trái Đất. Đừng cãi nhau với hắn ở đây — trong Tu Viện hắn nắm toàn bộ mạch lửa. Hãy sang Trái Đất, nghe trọn lời Hộ Vệ cuối cùng trước khi hắn kịp khóa nốt cánh cửa thứ tám.";
        return "Tám chiếc chuông đã ngân lại cùng một nhịp rồi, lữ hành ạ. Ánh sáng ngoài kia không còn chói gắt thiêu đốt nữa, mà dịu như buổi sớm thật sự. Lần đầu tiên sau trăm năm, có tiếng chim hót ngoài hiên Tu Viện.";
    }

    static String kaelLine(int td) {
        if (td < 40) return "Ta là Kael. Đừng tin vào phép màu — tin vào bước chân và lưỡi kiếm. Nhấn phím dấu huyền dưới Esc để đổi thế chiến đấu, Guard để đỡ, Roll để lách, Parrying đúng nhịp. Khi Chủ Điện xuống nửa sinh lực, chúng sẽ hú gọi viện binh từ hai cánh!";
        if (td < 70) return "Vết chém trên khiên ngươi từ đám Kẻ Giữ Ấn... Chết tiệt. Đòn bổ chéo này là kiếm pháp cấm vệ của Tu Viện năm xưa — đội quân đã mất tích từ ngày Mặt Trời yếu đi. Họ bị rèn lại thành khóa sắt giữ cửa cho chủ cũ.";
        if (td < 90) return "Kẻ đứng sau tấm màn kia từng mạnh hơn tất cả chúng ta cộng lại. Nhưng hãy nhớ điểm yếu của một kẻ đang hấp hối: hắn sẽ gọi tư tế chữa trị để níu mạng. Chặt đứt đám chữa trị trước, rồi rời xa tâm sáng khi hắn tụ lửa.";
        return "Hắn chết như một vị vua không chịu bước xuống khỏi ngai. Còn ngươi sống sót để mang bình minh về mà không cần ai ban phát. Kiếm của ta ở Tu Viện này cuối cùng cũng được tra vào vỏ rồi.";
    }

    static String keeperHint(int td) {
        int ch = Math.clamp(td / 10, 0, 8);
        return switch (ch) {
            case 0 -> "Chặng I • Sao Thủy: Gác chìa là Vindicator (42 HP) ở X384 Z128. Trong điện: Overseer → Harbinger • Vệ Tinh Cháy (400 HP). Bám sát chân tháp tránh tia quét; mang cung khi vệ tinh bay cao.";
            case 1 -> "Chặng II • Sao Kim: Gác chìa là Evoker ở X-480 Z256. Trong điện (hầm 3 tầng): Netherite Monstrosity → Nether Gauntlet (450 HP). Giữ lối ra phía nam trống; né khi cánh tay lao tới.";
            case 2 -> "Chặng III • Sao Hỏa: Gác chìa ở X192 Z-640. Trong điện: Varkos → Ferrous Wroughtnaut (96 HP). Chờ cú bổ nặng ghim rìu xuống đất rồi vòng ra sau đánh vào lưng.";
            case 3 -> "Chặng IV • Sao Mộc: Gác chìa ở X720 Z430. Trong điện: Ender Guardian → Night Lich (460 HP). Mang cung và nhiều tên; dịch chuyển ngang khi thấy sao chổi.";
            case 4 -> "Chặng V • Sao Thổ: Gác chìa ở X-820 Z-320. Trong điện: Ancient Remnant → Obsidilith (500 HP). Khi lõi khép lại, phá các trụ phụ trước; để ý mặt sàn phát sáng.";
            case 5 -> "Chặng VI • Sao Thiên Vương: Gác chìa ở X-210 Z920. Trong điện: Maledictus → Frostmaw (540 HP). Tránh đứng thẳng trước luồng băng; dùng cột đá cắt đường ngắm xạ thủ.";
            case 6 -> "Chặng VII • Sao Hải Vương: Gác chìa ở X970 Z-610. Trong điện (hầm 3 tầng): Leviathan → Scylla (580 HP). Di chuyển chéo qua sóng; chừa khoảng trống phía sau khi sét đánh.";
            case 7 -> "Chặng VIII • Trái Đất: Gác chìa ở X-1100 Z620. Trong điện: Arbiter → Void Blossom (620 HP). Phá chồi hồi máu trước khi đánh hoa mẹ; đừng đứng yên giữa bào tử.";
            default -> "Chặng IX • Mặt Trời (Đài Thiêu Nhật): Ignis → Umvuthi • Vua Nhật Thực (640 HP). Hạ tư tế chữa trị ngay khi xuất hiện; rời xa tâm sáng khi ngai tụ lửa!";
        };
    }

    static final String[] LORE_TITLES = {
        "Tu Viện Quang Miện • Bát Chung Hiệp Ước",
        "Hồi Âm I • Sao Thủy (Lò Chuông Câm)",
        "Hồi Âm II • Sao Kim (Địa Cung Hổ Phách)",
        "Hồi Âm III • Sao Hỏa (Hạm Điện Sa Phong)",
        "Hồi Âm IV • Sao Mộc (Pháo Đài Lôi Tích)",
        "Hồi Âm V • Sao Thổ (Vương Điện Vành Đai)",
        "Hồi Âm VI • Sao Thiên Vương (Cung Tuyết Tâm)",
        "Hồi Âm VII • Sao Hải Vương (Điện Triều Thẳm)",
        "Hồi Âm VIII • Trái Đất & Mặt Trời"
    };

    static final String[] LORE_BODIES = {
        "Tám chiếc chuông neo vốn là van cộng hưởng hai chiều giữ cân bằng giữa Mặt Trời Sol-Aureon và tám hành tinh. Khi lõi Mặt Trời hóa tro, thay vì sẻ chia phần lửa cuối, Ngài chọn rút cạn tám cõi để giữ một Bình Minh Vĩnh Cửu cho riêng mình.",
        "Hộ Vệ Sao Thủy: \"Ta từng tự tay gửi đi một tiếng chuông cầu cứu. Người hứa 'giữ hộ' đã tới rất nhanh... nhưng khi hắn quay về Tu Viện, hắn mang đi cả lưỡi chuông.\"",
        "Hộ Vệ Sao Kim: \"Hắn nói là đo lượng nước bốc hơi để giữ cân bằng. Nhưng mỗi lần van đóng lại, mực nước trong thành phố lại tụt xuống một gang — còn đèn ở Tu Viện sáng hơn một bậc.\"",
        "Hộ Vệ Sao Hỏa: \"Cả sa mạc tin rằng có người dẫn đường sẽ quay lại. Nhưng mọi dấu chỉ hướng hắn cắm ngoài bão cát đều dẫn thẳng vào cửa lò.\"",
        "Hộ Vệ Sao Mộc: \"Chúng tôi giữ ngọn cờ này vì tin cả hệ còn chung một mái. Hóa ra chỉ có một người đứng trên mái, còn tám cõi ở dưới phải tự trả tiền củi.\"",
        "Hộ Vệ Sao Thổ: \"Ngươi nhìn chiếc vành đai đang khuyết kia đi. Viên sáng nhất trên đèn Tu Viện của hắn — chính là mảnh vừa bị cắt ra từ đây.\"",
        "Hộ Vệ Sao Thiên Vương: \"Ánh đèn của hắn ấm thật đấy... ấm đến mức làm một ngôi làng dưới chân núi tuyết quên mất rằng ngoài kia từng có bình minh thật sự.\"",
        "Hộ Vệ Sao Hải Vương: \"Bảy tiếng chuông đã gọi đi qua đáy biển, nhưng chưa bao giờ có một tiếng chuông nào từ Tu Viện vang ngược trở lại.\"",
        "Hộ Vệ Trái Đất: \"Ta không giữ ngọn lửa này cho riêng ta — ta giữ nó cho hạt mầm dưới lớp tro. Tám chiếc chuông đã ngân lại cùng một nhịp trên bầu trời không còn kẻ độc tôn.\""
    };

    @Override
    public void render(GuiGraphics g, int mx, int my, float t) {
        g.fill(0, 0, width, height, 0x99060813);
        Choice.cut(g, x, y, W, H, Choice.LINE);
        Choice.cut(g, x + 1, y + 1, W - 2, H - 2, 0xff1c1918);
        for (int a : new int[]{x + 4, x + W - 5})
            for (int b : new int[]{y + 4, y + H - 5})
                Choice.gem(g, a, b, GOLD);

        String header = curTab == 5 ? "✦   BÓNG CŨ • KÝ ỨC MẶT TRỜI   ✦" : "✦   TU VIỆN QUANG MIỆN • HỘI THOẠI & TIỆN ÍCH   ✦";
        g.drawCenteredString(font, header, x + W / 2, y + 9, GOLD);

        Choice.cut(g, x + 10, y + 48, W - 20, 146, 0xff141216);
        if (curTab == 0) {
            g.drawString(font, "Hộ Vệ Dẫn Đường • Chương " + (curTd / 10), x + 16, y + 56, GOLD);
            String body = showConfront
                ? "[Đối chất] \"Giết? Không! Ta đang cắt bỏ những cành khô để giữ sống thân cây! Sao Thủy nứt nẻ, Sao Kim ngập độc, Sao Thiên Vương quên cả màu nắng. Một ngọn nến sắp tàn không thể thắp sáng tám căn phòng!\""
                : guideLine(curTd);
            g.drawWordWrap(font, Component.literal(body), x + 16, y + 72, W - 32, -1);
            String vow = raceVow(curRace);
            if (!vow.isEmpty() && !showConfront) {
                g.drawWordWrap(font, Component.literal(vow), x + 16, y + 150, W - 32, 0xff9ad8ff);
            }
        } else if (curTab == 1) {
            g.drawString(font, "Aurelius • Người Chép Sử", x + 16, y + 56, GOLD);
            String body = showKeeper ? keeperHint(curTd)
                : showSecret ? "[Hỏi kín] Đêm qua ta soi nét khắc tên thứ hai trên chuông bằng kính lúp và đối chiếu với sổ ký nhận của Dẫn Đường. Nét chữ giống nhau từng đường dao!"
                : aureliusLine(curTd);
            g.drawWordWrap(font, Component.literal(body), x + 16, y + 72, W - 32, -1);
        } else if (curTab == 2) {
            g.drawString(font, "Kael • Thầy Giữ Kiếm", x + 16, y + 56, GOLD);
            String body = showKeeper ? keeperHint(curTd) : kaelLine(curTd);
            g.drawWordWrap(font, Component.literal(body), x + 16, y + 72, W - 32, -1);
        } else if (curTab == 3) {
            if (showKeeper) {
                g.drawString(font, "Mục Tiêu Tiếp Theo • Ai Giữ Điện?", x + 16, y + 56, GOLD);
                g.drawWordWrap(font, Component.literal(keeperHint(curTd)), x + 16, y + 72, W - 32, -1);
            } else {
                g.drawString(font, LORE_TITLES[lorePage] + "  (" + (lorePage + 1) + "/9)", x + 16, y + 56, GOLD);
                boolean unlocked = lorePage == 0 || curTd >= lorePage * 10;
                String body = unlocked ? LORE_BODIES[lorePage] : "Chưa mở khóa — hãy hoàn thành Chương " + lorePage + " để Aurelius ghi lại lời chứng này.";
                g.drawWordWrap(font, Component.literal(body), x + 16, y + 72, W - 32, unlocked ? -1 : 0xff8c8278);
            }
        } else if (curTab == 4) {
            g.drawString(font, "Tiện Ích Hành Trình (Không cần gõ lệnh)", x + 16, y + 50, GOLD);
            g.drawWordWrap(font, Component.literal("• Xin Ấn / Xin Chìa / Xin Ấn Làng sẽ cấp lại vật phẩm tương ứng với chặng hiện tại nếu bạn làm rơi mất.\n• Mở nhanh bảng này bất cứ lúc nào bằng phím [K] → nút \"Tu Viện • NPC\" hoặc chuột phải trực tiếp vào Dẫn Đường, Aurelius, Kael."), x + 16, y + 136, W - 32, Choice.MUTED);
        } else if (curTab == 5) {
            g.drawString(font, "Bóng Cũ • Mảnh Lương Tri Sol-Aureon", x + 16, y + 56, 0xff7ae8ff);
            g.drawWordWrap(font, Component.literal("Đừng rút kiếm với ta. Ta chỉ là phần ký ức hắn vứt lại trước khi bước lên ngai — phần duy nhất còn nhớ rằng ánh sáng sinh ra để chia sẻ, không phải để cất vào kho. Đi qua cửa bắc và đọc bốn Vọng Âm trước khi đối diện hắn, để lưỡi kiếm của ngươi không run tay."), x + 16, y + 76, W - 32, -1);
        }

        if (!statusMsg.isEmpty()) {
            g.drawCenteredString(font, statusMsg, x + W / 2, y + 180, Choice.JADE);
        }

        for (var w : children()) if (w instanceof Button b) b.render(g, mx, my, t);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean shouldCloseOnEsc() { return true; }
}
