package sol.magic;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class FateConfirmScreen extends Screen {
    private final String currentPowerName;
    private final List<String> candidates;
    private final boolean mainHand;

    public FateConfirmScreen(SolMagicNet.FateConfirmPayload msg) {
        super(Component.literal("Ấn Chuyển Mệnh"));
        this.currentPowerName = msg.currentPowerName();
        this.mainHand = msg.mainHand();
        this.candidates = new ArrayList<>();
        if (msg.candidatesCsv() != null && !msg.candidatesCsv().isEmpty()) {
            for (String s : msg.candidatesCsv().split("\\|")) {
                if (!s.isBlank()) candidates.add(s);
            }
        }
    }

    public static void open(SolMagicNet.FateConfirmPayload msg) {
        Minecraft.getInstance().setScreen(new FateConfirmScreen(msg));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        Button confirmBtn = Button.builder(Component.literal("Xác nhận"), b -> {
            PacketDistributor.sendToServer(new SolMagicNet.FateConfirmActionPayload(mainHand));
            onClose();
        }).bounds(cx - 104, cy + 53, 98, 20).build();
        confirmBtn.active = !candidates.isEmpty();
        addRenderableWidget(confirmBtn);
        addRenderableWidget(Button.builder(Component.literal("Hủy"), b -> onClose())
            .bounds(cx + 6, cy + 53, 98, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {

        int w = Math.min(316,width-8), h = 172;
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        g.fill(x, y, x + w, y + h, 0xf216121a);
        g.fill(x, y, x + w, y + 1, 0xffd4a45a);
        g.fill(x, y + h - 1, x + w, y + h, 0xffd4a45a);
        g.fill(x, y, x + 1, y + h, 0xffd4a45a);
        g.fill(x + w - 1, y, x + w, y + h, 0xffd4a45a);

        g.drawCenteredString(font, "✦ ẤN CHUYỂN MỆNH ✦", width / 2, y + 12, 0xffd98aff);
        String prompt = (currentPowerName == null || currentPowerName.isEmpty())
            ? "Dùng 1 Ấn để thức tỉnh năng lực ngẫu nhiên?"
            : "Dùng 1 Ấn để đổi " + currentPowerName + " lấy năng lực ngẫu nhiên?";
        g.drawWordWrap(font, Component.literal(prompt), x + 16, y + 30, w - 32, 0xffffefd1);

        if (candidates.isEmpty()) {
            g.drawCenteredString(font, "Hiện chưa có bộ hợp lệ khác để đổi (không trừ ấn).", width / 2, y + 67, 0xffff9b85);
        } else if (candidates.size() == 1) {
            g.drawCenteredString(font, "Kết quả chắc chắn: " + candidates.get(0) + " (100%)", width / 2, y + 67, 0xff8fe8b8);
        } else {
            int pct = Math.round(100f / candidates.size());

            g.drawCenteredString(font, "Số bộ đủ điều kiện: " + candidates.size() + " (~" + pct + "% mỗi bộ)", width / 2, y + 66, 0xffadd8ff);
            var pool=SolMagicRegistry.readyPowers().stream().filter(p->candidates.contains(p.name())).toList();
            for(int i=0;i<pool.size();i++){
                int cols=Math.min(10,pool.size()-i/10*10);
                int ix=width/2-cols*11+(i%10)*22+3, iy=y+79+i/10*20;
                var p=pool.get(i);
                g.blit(SolSkillWheel.sigil(p),ix,iy,0f,0f,16,16,16,16);
                if(mouseX>=ix && mouseX<ix+16 && mouseY>=iy && mouseY<iy+16)
                    g.renderTooltip(font,Component.literal(p.name()),mouseX,mouseY);
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
