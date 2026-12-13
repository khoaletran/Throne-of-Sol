package sol;

import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public class Panel extends Screen {
    static int[] state;
    static final String[] names = Sol.names;
    static final String[] shortNames = {
        "", "Người", "Điểu", "Lùn", "Băng", "Thạch", "Triều", "T.Linh", "Ác Quỷ", "Long"
    };
    static final String[] archetypes = {
        "",
        "Cảm hứng: Himmel / Aragorn • Ý chí Quang Miện",
        "Cảm hứng: Flügel / Hawks • Chúa tể tầng gió",
        "Cảm hứng: Gimli / Senshi • Phường đúc Bát Chung",
        "Cảm hứng: Esdeath / Yuki-onna • Hàn băng cực dạ",
        "Cảm hứng: Golem Cổ / Armored Titan • Pháo đài đá",
        "Cảm hứng: Jinbe / Zora • Bá chủ vực thẳm",
        "Cảm hứng: Frieren / Legolas • Tai dài & Ma đạo",
        "Cảm hứng: Diablo / Rin • Hắc viêm & Hút máu",
        "Cảm hứng: Veldora / Natsu • Long Nộ & Long Tức"
    };
    static final String[][] tierTitles = Sol.tierTitles;
    static final String[][] tierTraits = {
        {"", "", ""},
        {"Chuẩn 20 HP • +15% XP", "+4 HP, +1 Công, +8 Hồi lực, +30% XP", "+8 HP, +2 Công, +2 Giáp, Bất Khuất <30% HP"},
        {"-4 HP, +8% Tốc, Rơi chậm", "-2 HP, +14% Tốc, +1 Công, Nhảy cao", "+20% Tốc, +2.5 Công, +25% Công trên không"},
        {"Scale 0.85, +1 Giáp, Đào nhanh Y<56", "Scale 0.85, +3 Giáp, +1.5 Công, +20% Kháng hất", "Scale 0.85, +5 Giáp, +3 Công, +15% Xuyên giáp"},
        {"+1 Giáp, Kháng lạnh (Sợ lửa +35%)", "+3 Giáp, +10 Hồi lực, Đòn đánh làm chậm", "+5 Giáp, +20 Hồi lực, Phản sát thương băng"},
        {"Scale 1.06, +3 Giáp, +30% Kháng hất, Chậm 8%", "Scale 1.12, +6 Giáp, +4 HP, +50% Kháng hất", "Scale 1.18, +9 Giáp, +10 HP, -15% Sát thương vật lý"},
        {"Bơi nhanh, Trên cạn chậm 5%", "Bơi cực nhanh, Thở nước, +1.5 Công khi ướt", "Bá chủ biển sâu, +3 Công & Hồi máu khi ướt"},
        {"Scale 1.02, +20 Hồi lực, +15% Cung/Phép, -2 HP", "Scale 1.04, +40 Hồi lực, +25% Cung/Phép, Hồi trong rừng", "Scale 1.05, +70 Hồi lực, +35% Cung/Phép, Hồi Hồi lực x2"},
        {"Hút máu 8%, Kháng lửa 30% (Nắng -1 Giáp)", "Hút máu 13%, Kháng lửa 60%, Ban đêm +15% Công", "Hút máu 18%, Miễn lửa, Giết địch hồi 3 HP + 12 Hồi lực"},
        {"Scale 1.03, +4 HP, +1 Công, Long Nộ +15% (Nhanh đói)", "Scale 1.07, +8 HP, +2.5 Công, Miễn lửa, Long Nộ +25%", "Scale 1.12, +14 HP, +4 Công, Thiêu đốt, Long Nộ +35%"}
    };
    static final String[][] visualDesc = {
        {"", "", ""},
        {"Ấn Quang Miện trán", "Vòng hào quang vàng + Viền vai", "Vương miện 4 tia + Vòng Mặt Trời xoay"},
        {"Cánh nhỏ vỗ + Lông tai", "Cánh 2 tầng + Đuôi lông", "Đại cánh 3 tầng Phượng Lôi + Mào hoàng gia"},
        {"Râu bện ngắn", "Râu dài khóa đồng + Kính thợ lò + Vai sắt", "Râu lửa rèn + Vương miện đồng + Vai lò rèn"},
        {"Sừng băng nhỏ", "Sừng cong + Gai băng vai + Mắt xanh", "Đại sừng cực quang + 4 tinh thể bay sau lưng"},
        {"Mảng đá vai bazan", "Gai tinh thể vàng + Mắt dung nham", "Lõi vành đai rực ngực + Vòng đá xoay"},
        {"Vây tai xanh lam", "Vây xòe phát quang + Vây lưng", "Vây hoàng gia + Vương miện san hô + Đuôi vây"},
        {"Tai dài nhọn 4.5px", "Tai dài 7px + Vòng lá + Mắt lục bảo", "Tai dài 9.5px khuyên vàng + Gạc rễ hoa"},
        {"Sừng quỷ nhỏ + Đuôi nhọn", "Sừng cong + Cánh dơi viền đỏ + Mắt đỏ", "Đại sừng hắc viêm + Đại cánh dơi + Vòng ấn đỏ"},
        {"Sừng rồng xuôi + Đuôi gai", "Sừng vàng-đỏ + Cánh rồng + Vảy vai", "Đại sừng Chân Long + Đại cánh + Đuôi giáp"}
    };
    static KeyMapping key;
    static long until;
    static boolean compact;
    static final int GOLD = 0xffffcf78, INK = 0xee10121e, W = 340, H = 222;
    int tab, x, y, inspect, inspectTier;
    boolean confirm;
    static boolean returning;

    Panel(int tab) { super(Component.literal("Thái Dương")); this.tab = tab; }

    static int tierOf(int[] st, int r) {
        if (st == null || r < 1 || r > 9) return 1;
        int idx = r <= 6 ? 21 + r : 31 + (r - 6);
        return idx < st.length ? Math.clamp(st[idx], 1, 3) : 1;
    }

    static int maxManaClient(int[] st) {
        if (st == null) return 50;
        int r = st[1], t = tierOf(st, r);
        int bonus = r == 1 ? (t == 2 ? 8 : t == 3 ? 16 : 0)
                : r == 4 ? (t == 2 ? 10 : t == 3 ? 20 : 0)
                : r == 7 ? (t == 1 ? 20 : t == 2 ? 40 : 70) : 0;
        return 50 + st[18] * 4 + bonus;
    }

    static void install(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent e) -> {
            key = new KeyMapping("Bảng nhân vật", 75, "Thái Dương");
            e.register(key);
        });
        RaceVisualLayer.register(bus);
        NeoForge.EVENT_BUS.addListener(EclipseHud::key);
        NeoForge.EVENT_BUS.addListener(Panel::client);
        NeoForge.EVENT_BUS.addListener(Panel::hide);
        NeoForge.EVENT_BUS.addListener(Panel::hud);
    }

    static void accept(String data) {
        if (data.startsWith("!")) { Choice.receive(data); return; }
        int[] next = Arrays.stream(data.substring(1, data.length() - 1).split(", ")).mapToInt(Integer::parseInt).toArray();
        if (state != null && state[2] != next[2]) until = System.currentTimeMillis() + 1150;
        state = next;
        var m = Minecraft.getInstance();
        if (m.screen instanceof Panel p) p.rebuildWidgets();
    }

    static void client(ClientTickEvent.Post e) {
        var m = Minecraft.getInstance();
        if (m.player == null) { Choice.pending = false; Choice.selected = -1; state = null; until = 0; returning = false; return; }
        if (Choice.pending && m.screen == null) { Choice.pending=false; m.setScreen(new Choice()); return; }
        if (Choice.selected <= 0 || state == null || !m.player.isAlive()) return;
        if (returning && m.screen == null) { returning = false; m.setScreen(new Panel(0)); return; }
        if (m.screen == null) {
            if (state[1] == 0 || key.consumeClick()) m.setScreen(new Panel(state[1] == 0 ? -1 : 0));

        }
        if (m.screen instanceof Panel p && p.tab == -1 && p.children().isEmpty() && System.currentTimeMillis() >= until) p.rebuildWidgets();
    }

    static void hide(RenderGuiLayerEvent.Pre e) {
        if (state != null && (e.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) || e.getName().equals(VanillaGuiLayers.FOOD_LEVEL) || e.getName().equals(VanillaGuiLayers.ARMOR_LEVEL)))
            e.setCanceled(true);
    }

    static void hud(RenderGuiEvent.Post e) {
        var m = Minecraft.getInstance(); var p = m.player;
        if (p == null || state == null || state[1] == 0 || m.options.hideGui || p.isSpectator() || m.screen instanceof Panel) return;
        var g = e.getGuiGraphics();
        EclipseHud.render(g, m, state[4], compact);
        int r = state[1];
        String detail = names[r]+" C"+tierOf(state,r)+"  •  Hồi lực "+state[19]+"/"+maxManaClient(state);
        g.pose().pushPose();
        if(compact || g.guiWidth()<430 || g.guiHeight()<275)g.pose().scale(.75f,.75f,1);
        EclipseHud.cut(g,6,59,m.font.width(detail)+8,13,0xdb17151b);
        g.drawString(m.font,detail,10,62,GOLD);
        g.pose().popPose();
    }

    void press(int k) { minecraft.player.connection.sendCommand("trigger choice set " + ((state[12] + 1) * 100 + k)); }
    void button(int u, int v, int w, String s, Runnable r) { addRenderableWidget(Button.builder(Component.literal(s), b -> r.run()).bounds(x + u, y + v, w, 17).build()); }

    protected void init() {
        x = (width - W) / 2; y = (height - H) / 2;
        if (state == null) return;
        if (tab < 0) {
            if (System.currentTimeMillis() < until) return;
            if (state[1] != 0) button(94, 182, 152, "Vào Tu Viện", this::onClose);
            else {
                button(36, 182, 128, state[2] == 0 ? "Quay tộc" : "Quay lại", () -> press(1));
                if (state[3] > 0) button(176, 182, 128, "Giữ tộc", () -> press(2));
            }
            return;
        }
        for (int i = 0; i < 4; i++) {
            int j = i;
            button(8 + 82 * i, 25, 80, new String[]{"Chỉ số", "Cửu Tộc", "Passive", "Awakening"}[i], () -> {
                if (j == 3) { returning = true; minecraft.setScreen(new com.awakenedmod.awakened.client.screen.CharacterScreen()); }
                else { tab = j; confirm = false; inspect = 0; inspectTier = 0; rebuildWidgets(); }
            });
        }
        if (tab == 0) {
            for (int i = 0; i < 4; i++) {
                int j = i;
                if (state[5] > 0 && state[i == 3 ? 18 : 7 + i] < Sol.caps[i]) button(285, 68 + i * 22, 38, "+", () -> press(10 + j));
            }
            button(12, 192, 68, "Cỡ HUD", () -> compact = !compact);
            button(84, 192, 134, state[29] > 0 ? "Hồi " + (state[29] + 3) / 4 + "s" : "Hồi 5 HP / 20 Hồi lực", () -> press(50));
        } else if (tab == 1) {
            // 2 rows of race buttons: Row 1 (1..5), Row 2 (6..9)
            for (int i = 1; i <= 5; i++) {
                int j = i;
                button(10 + (i - 1) * 64, 46, 62, shortNames[i], () -> { inspect = j; inspectTier = 0; confirm = false; rebuildWidgets(); });
            }
            for (int i = 6; i <= 9; i++) {
                int j = i;
                button(42 + (i - 6) * 64, 65, 62, shortNames[i], () -> { inspect = j; inspectTier = 0; confirm = false; rebuildWidgets(); });
            }
            int r = inspect == 0 ? state[1] : inspect;
            for (int t = 1; t <= 3; t++) {
                int tt = t;
                button(230 + (t - 1) * 33, 86, 31, "C" + t, () -> { inspectTier = tt; rebuildWidgets(); });
            }
            if (state[20] == 0 && inspect == 0) {
                if (state[2] < 3) button(10, 193, 114, confirm ? "Chắc chắn đổi?" : "Quay lại (" + (3 - state[2]) + ")", () -> { if (confirm) { press(40); confirm = false; } else confirm = true; rebuildWidgets(); });
                int curT = tierOf(state, state[1]);
                if (curT < 3) {
                    int needE = curT == 1 ? 4 : 8;
                    boolean ok = state[21] >= needE && (curT == 1 ? (state[0] >= 30 || state[4] >= 12) : (state[0] >= 60 || state[4] >= 25));
                    button(128, 193, 126, ok ? "Tiến Hóa C" + (curT + 1) : "Cần " + needE + " TC + Hồi " + (curT == 1 ? "I" : "II"), () -> { if (ok) press(41); });
                } else {
                    button(128, 193, 126, "Đã Tối Thượng C3", () -> {});
                }
                button(258, 193, 72, "Thánh Vật", () -> press(42));
            } else if (inspect > 0) {
                button(100, 193, 140, "Về tộc đang dùng", () -> { inspect = 0; inspectTier = 0; rebuildWidgets(); });
            }
        } else if (tab == 2 && state[20] == 0) {
            for (int i = 0; i < 2; i++) {
                int j = i, n = state[i == 0 ? 15 : 17], y0 = 96 + i * 58;
                if (n < 5 && state[6] > 0) button(12, y0, 36, "+", () -> press(20 + j));
                if (n > 0) for (int a = 0; a < 2; a++) {
                    int b = a;
                    button(54 + 136 * a, y0, 132, (state[i == 0 ? 10 : 14] == a + 1 ? "• " : "") + new String[]{"Hồi Mạch", "Phản Kích", "Điều Tức", "Lướt Gió"}[i * 2 + a], () -> press(30 + 2 * j + b));
                }
            }
        }
    }

    void label(GuiGraphics g, int h, String s, int c) { g.drawCenteredString(font, s, x + W / 2, y + h, c); }

    public void render(GuiGraphics g, int mx, int my, float t) {
        if (state == null) return;
        g.fill(0, 0, width, height, 0x99060813);
        g.fill(x, y, x + W, y + H, GOLD);
        g.fill(x + 1, y + 1, x + W - 1, y + H - 1, 0xff141623);
        label(g, 9, tab == -1 ? "✦   KHẾ ƯỚC CỬU TỘC   ✦" : "HỒ SƠ TRO TÀN     /     CẤP " + state[4], GOLD);

        if (tab < 0) {
            int r = System.currentTimeMillis() < until ? 1 + (int) (System.currentTimeMillis() / 90 % 9) : state[3];
            label(g, 36, "Lượt đã dùng   " + state[2] + " / 3    •    Tỉ lệ đều 1/9", 0xffccbcaa);
            label(g, 62, r > 0 ? names[r] + " — " + tierTitles[r][0] : names[0], GOLD);
            label(g, 82, archetypes[r], 0xff9ad8ff);
            label(g, 102, r > 0 ? tierTraits[r][0] : "Bấm Quay tộc để rút huyết thống", -1);
            if (r > 0) {
                label(g, 120, "Ngoại hình 3D: " + visualDesc[r][0], 0xffd7c2f7);
            }
            label(g, 158, state[1] > 0 ? "Đã chốt  •  K mở bảng nhân vật" : "Quay lại thay kết quả cũ. Lượt 3 tự chốt.", 0xffb9bfdb);
        } else if (tab == 0) {
            label(g, 50, "Điểm " + state[5] + "  •  +3 mỗi cấp  •  Hồi lực tối đa " + maxManaClient(state), GOLD);
            for (int i = 0; i < 4; i++) {
                g.drawString(font, new String[]{"Sinh lực   +1 HP", "Sức mạnh   +0.25 công", "Giáp   +0.5 giáp", "Trí lực   +4 Hồi lực"}[i] + "      " + state[i == 3 ? 18 : 7 + i] + " / " + Sol.caps[i], x + 18, y + 72 + i * 22, -1);
            }
            int r = Math.clamp(state[1], 1, 9);
            label(g, 166, "Tộc: " + names[r] + " (" + tierTitles[r][tierOf(state, r) - 1] + ")   •   Tinh chất: " + state[21], 0xffb9bfdb);
        } else if (tab == 1) {
            int r = inspect == 0 ? Math.clamp(state[1], 1, 9) : inspect;
            int ownTier = tierOf(state, r);
            int showTier = inspectTier == 0 ? ownTier : inspectTier;
            String mode = inspect == 0 ? "Đang dùng C" + ownTier : "Tra cứu";
            g.drawString(font, names[r] + " • " + tierTitles[r][showTier - 1] + " (" + mode + ")", x + 12, y + 90, GOLD);
            g.drawString(font, archetypes[r], x + 12, y + 106, 0xff9ad8ff);
            g.drawString(font, "C" + showTier + ": " + tierTraits[r][showTier - 1], x + 12, y + 120, -1);
            g.drawString(font, "3D: " + visualDesc[r][showTier - 1], x + 12, y + 134, 0xffd7c2f7);
            g.drawString(font, "Tinh chất: " + state[21] + "  •  C2: 4 TC + Hồi I (td>=30/Lv12)  •  C3: 8 TC + Hồi II", x + 12, y + 164, 0xffccbcaa);
            if (state[20] > 0) label(g, 178, "Đang giao tranh — tạm khóa đổi/tiến hóa", GOLD);
        } else {
            label(g, 50, "Đột phá " + state[6] + "   •   1 điểm mỗi 5 cấp", GOLD);
            for (int i = 0; i < 2; i++) {
                int n = state[i == 0 ? 15 : 17], cd = state[i == 0 ? 31 : 30], next = Math.min(5, n + 1);
                label(g, 68 + i * 58, (i == 0 ? "Parry chuẩn" : "Né chuẩn") + "  " + n + "/5   •   Hồi " + (cd + 3) / 4 + "/3s", GOLD);
                label(g, 81 + i * 58, i == 0 ? "HP " + n * 6 / 10.0 + " → " + next * 6 / 10.0 + "   /   Công " + n * 2 + " → " + next * 2 : "Thể lực " + n + " → " + next + "   /   Tốc " + (n + 1) + " → " + (next + 1) + "s", -1);
            }
            label(g, 186, state[20] > 0 ? "Đang giao tranh • khóa đổi" : "Dấu • là hiệu ứng đang lắp", GOLD);
        }
        for (var w : children()) if (w instanceof Button b) b.render(g, mx, my, t);
    }

    public boolean isPauseScreen() { return false; }
    public boolean shouldCloseOnEsc() { return tab >= 0 || state[1] > 0; }
    public boolean keyPressed(int k, int s, int m) {
        if (tab >= 0 && key.matches(k, s)) { onClose(); return true; }
        return super.keyPressed(k, s, m);
    }
}
