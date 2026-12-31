package sol;

import com.google.gson.Gson;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

/** Hand-to-centre chest film, reward reel, then optional sword reveal. */
public class CaseSpinScreen extends Screen {
    private static final Gson JSON = new Gson();
    private static final int[] TIER_COLOR = {
        0xFFC8C2B8, // 0 Common: Stone ivory (15%)
        0xFF89C997, // 1 Fine / Material: Muted sage (30%)
        0xFF7CAEE6, // 2 Rare / Accessories: Slate blue (31%)
        0xFFB894DC, // 3 Epic / Guardian: Muted amethyst (16%)
        0xFFE09F5A, // 4 Legendary / Relic: Warm amber (5%)
        0xFFFFD185  // 5 Mythic: Solar gold (3%+)
    };
    private static final String[] TIER_KEY = {
        "ui.solrpg.case.tier0", "ui.solrpg.case.tier1", "ui.solrpg.case.tier2",
        "ui.solrpg.case.tier3", "ui.solrpg.case.tier4", "ui.solrpg.case.tier5"
    };

    private static final int CARD_W = 60;
    private static final int CARD_H = 68;
    private static final int CARD_GAP = 8;
    private static final int STRIDE = CARD_W + CARD_GAP;
    private static final long SPIN_MS = 5200L;

    private net.minecraft.client.CameraType previousCamera;
    private sol.magic.ChestFlight.Hand hand;
    public boolean flying(){return previousCamera!=null;}
    private void finishFlight(){
        if(previousCamera==null)return;
        minecraft.options.setCameraType(previousCamera);
        previousCamera=null;
    }
    @Override public void removed(){finishFlight();super.removed();}

    public static void startChestAndSpin(String json) {
        try {
            PlanetaryKatanas.SpinPayload p = JSON.fromJson(json, PlanetaryKatanas.SpinPayload.class);
            if (p == null) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) {
                mc.setScreen(new CaseSpinScreen(p));
                return;
            }
            mc.setScreen(new CaseSpinScreen(p));
        } catch (Exception ignored) {}
    }

    private final PlanetaryKatanas.SpinPayload data;
    private final List<ItemStack> reelStacks = new ArrayList<>();
    private final ItemStack winStack;
    private MythicStage stage;
    private long startMs;
    @Override public void tick(){
        super.tick();
        if(minecraft.player==null||!minecraft.player.isAlive()||minecraft.player.hurtTime>0)onClose();
    }
    private int soundStage;
    private boolean skipFilm;
    private final float landingJitter;
    private boolean revealed;
    private boolean claimed;
    private boolean skipped, unsheathed, fanfare;
    private int lastTickSlot = -1;

    public CaseSpinScreen(PlanetaryKatanas.SpinPayload data) {
        super(Component.translatable("ui.solrpg.case.title", data.chapter() + 1));
        this.data = data;
        this.startMs = System.currentTimeMillis()+(sol.magic.FxOptions.chestFilm?3500L:0L);
        this.landingJitter = 0;
        for (var slot : data.reel()) {
            reelStacks.add(resolveIcon(slot.itemId(), slot.count()));
        }
        this.winStack = resolveIcon(data.winItemId(), data.winCount());
    }

    private static ItemStack resolveIcon(String rawId, int count) {
        ResourceLocation rl = ResourceLocation.tryParse(rawId);
        Item item = rl == null ? Items.DIAMOND : BuiltInRegistries.ITEM.getOptional(rl).orElse(Items.DIAMOND);
        if (item == Items.AIR) item = Items.DIAMOND;
        return new ItemStack(item, Math.max(1, count));
    }

    @Override
    protected void init() {
        if(!flying()&&System.currentTimeMillis()<startMs&&minecraft.player!=null){
            previousCamera=minecraft.options.getCameraType();
            hand=sol.magic.MythicFilm.take();
            minecraft.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
        }
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        int cx = width / 2;
        int by = height / 2 + panelHeight() / 2 - 28;
        addRenderableWidget(new Button(cx - 68, by, 136, 20, Component.translatable(revealed ? "ui.solrpg.case.claim" : "ui.solrpg.case.skip"), b -> {
            if(System.currentTimeMillis()<startMs)return;
            if(revealed){onClose();return;}
            if(data.winTier()==5&&System.currentTimeMillis()-startMs<SPIN_MS+350&&!skipFilm&&sol.magic.FxOptions.bladeFilm){
                startMs=System.currentTimeMillis()-SPIN_MS-350;return;
            }
            skipped=true;
            revealed=true;
            rebuildButtons();
        },supplier->supplier.get()){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float pt){
                int x=getX(),y=getY();
                boolean hot=isHoveredOrFocused();
                Choice.cut(g,x,y,getWidth(),getHeight(),hot?Choice.PALE:Choice.GOLD);
                Choice.cut(g,x+1,y+1,getWidth()-2,getHeight()-2,revealed?(hot?0xFFFFE6A1:0xFFE9B45F):(hot?0xFF332A21:0xFF24211D));
                var f=CaseSpinScreen.this.font;
                String label=getMessage().getString();
                g.drawString(f,label,x+(getWidth()-f.width(label))/2,y+6,revealed?0xFF2A1C0E:Choice.PALE,false);
            }
        });
    }

    private int panelHeight(){return Math.min(200,height-16);}
    private String fit(String text,int w){
        return font.width(text)<=w?text:font.plainSubstrByWidth(text,Math.max(1,w-font.width("…")))+"…";
    }
    // Screen.render invokes this after the cards. Blur only the world.
    @Override public void renderBackground(GuiGraphics g,int x,int y,float pt){}
    
    @Override
    public void onClose() {
        if (!claimed && minecraft.getConnection()!=null) {
            claimed = true;
            PacketDistributor.sendToServer(new Sol.Train("case_claim:" + data.token()));
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key!=32)return super.keyPressed(key,scan,mods);
        long now=System.currentTimeMillis();
        if(now<startMs){startMs=now;finishFlight();}
        else if(now-startMs<SPIN_MS)startMs=now-SPIN_MS;
        else skipFilm=true;
        return true;
    }
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        long ms=System.currentTimeMillis()-startMs;
        if(ms<0){
            float age=70+ms/50f;
            if(minecraft.player!=null){
                if(age>=40&&soundStage<1){soundStage=1;minecraft.player.playSound(SoundEvents.CHEST_OPEN,.7f,.9f);}
                if(age>=46&&soundStage<2){soundStage=2;minecraft.player.playSound(SoundEvents.FIREWORK_ROCKET_BLAST,.45f,1.15f);}
            }
            sol.magic.MythicFilm.chest(g,age,hand);return;
        }
        finishFlight();
        if(data.winTier()==5&&ms>=SPIN_MS+350&&ms<SPIN_MS+350+MythicStageTrack.LENGTH*50L&&!skipFilm&&!skipped&&sol.magic.FxOptions.bladeFilm){
            float age=(ms-SPIN_MS-350)/50f;
            if(minecraft.player!=null&&age>=165&&!unsheathed){unsheathed=true;minecraft.player.playSound(SoundEvents.TRIDENT_THROW.value(),.7f,1.15f);}
            String blade=SolItems.planetaryKatanaSlug(winStack);
            if(blade!=null&&minecraft.player!=null){
                if(stage==null)stage=new MythicStage(blade,minecraft.player);
                stage.draw(g,age,data.winLabel());
                return;
            }
        }
        g.fill(0, 0, width, height, 0xCC07090D);
        int cx = width / 2;
        int cy = height / 2;
        int winW = Math.min(width - 24, 420);
        int winH = panelHeight();
        int left = cx - winW / 2;
        int top = cy - winH / 2;

        // Frame (4px rhythm, bronze hairline + quiet dark surface)
        Choice.cut(g, left, top, winW, winH, Choice.LINE);
        Choice.cut(g, left + 1, top + 1, winW - 2, winH - 2, 0xFF151317);
        Choice.cut(g, left + 4, top + 4, winW - 8, winH - 8, 0xFF3E342A);
        Choice.cut(g, left + 5, top + 5, winW - 10, winH - 10, Choice.INK);
        g.drawCenteredString(font, fit(title.getString(), winW - 32), cx, top + 8, Choice.GOLD);
        String rateLine = (data.pity() != null && !data.pity().isBlank())
            ? data.pity()
            : Component.translatable("ui.solrpg.case.mythic_rate").getString();
        g.drawCenteredString(font, fit(rateLine, winW - 32), cx, top + 20, Choice.MUTED);
        g.fill(left + 16, top + 32, left + winW - 16, top + 33, 0xFF3E342A);
        Choice.gem(g, cx, top + 32, Choice.GOLD);

        long elapsed = skipped ? SPIN_MS + 400L : (System.currentTimeMillis() - startMs);
        float rawT = Math.clamp((float) elapsed / SPIN_MS, 0f, 1f);
        float ease = 1f - (float) Math.pow(1f - rawT, 4.2);
        String blade=SolItems.planetaryKatanaSlug(winStack);
        if(blade!=null&&elapsed>=SPIN_MS+350L){
            float age=skipped?38:Math.min(38,(elapsed-SPIN_MS-350L)/50f);
            boolean gold=data.winTier()==PlanetaryKatanas.TIER_MYTHIC;
            if(!skipped&&minecraft.player!=null){
                if(age>=8&&!unsheathed){unsheathed=true;minecraft.player.playSound(SoundEvents.TRIDENT_THROW.value(),.55f,1.65f);}
                if(gold&&age>=26&&!fanfare){fanfare=true;minecraft.player.playSound(SoundEvents.PLAYER_LEVELUP,.58f,1.2f);}
            }
            if(age>=24&&!revealed){revealed=true;rebuildButtons();}
            sol.magic.KatanaReveal.draw(g,blade,cx,top+84,winW-32,stage!=null?38:age,gold);
            if(revealed){
                g.drawCenteredString(font, fit(data.winLabel(), winW - 28), cx, top + 124, Choice.PALE);
                String planetKey = "tooltip.solrpg.planet." + blade.substring(7);
                String tierKey = gold ? "tooltip.solrpg.grade.5" : "tooltip.solrpg.grade.4";
                String meta = Component.translatable(tierKey).getString() + " · " + Component.translatable(planetKey).getString();
                g.drawCenteredString(font, fit(meta, winW - 28), cx, top + 136, gold ? Choice.GOLD : TIER_COLOR[4]);
                if(data.bonusNote()!=null&&!data.bonusNote().isBlank())
                    g.drawCenteredString(font, fit(data.bonusNote(), winW - 24), cx, top + 148, Choice.JADE);
                else
                    g.drawCenteredString(font, fit(Component.translatable("ui.solrpg.case.hover_hint").getString(), winW - 24), cx, top + 148, 0xFF8E877C);
            }
            super.render(g,mx,my,pt);
            if (revealed && mx >= left + 20 && mx <= left + winW - 20 && my >= top + 40 && my <= top + 120) {
                g.renderTooltip(font, winStack, mx, my);
            }
            return;
        }
        if (!revealed && elapsed >= SPIN_MS + 350L) {
            revealed = true;
            rebuildButtons();
        }

        // Reel viewport (4px grid)
        int viewX = left + 16;
        int viewY = top + 40;
        int viewW = winW - 32;
        int viewH = CARD_H + 16;
        g.fill(viewX - 1, viewY - 1, viewX + viewW + 1, viewY + viewH + 1, 0xFF3E342A);
        g.fill(viewX, viewY, viewX + viewW, viewY + viewH, 0xFF100F14);

        float startOffset = 2f * STRIDE;
        float targetOffset = data.winIndex() * STRIDE + CARD_W / 2f + landingJitter;
        float settle=Math.clamp((elapsed-SPIN_MS)/350f,0f,1f);
        float scroll = startOffset + (targetOffset - startOffset) * ease-landingJitter*settle*settle*(3-2*settle);

        int currentSlot = Math.clamp((int) Math.floor(scroll / STRIDE), 0, Math.max(0, data.reel().size() - 1));
        if (!revealed && rawT < 1f && currentSlot != lastTickSlot) {
            lastTickSlot = currentSlot;
            if (minecraft != null && minecraft.player != null) {
                minecraft.player.playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 0.35f, 1.15f + (1f - rawT) * 0.4f);
            }
        }

        if (!revealed) {
            g.enableScissor(viewX, viewY, viewX + viewW, viewY + viewH);
            for (int i = 0; i < data.reel().size(); i++) {
                float sx = cx + (i * STRIDE - scroll);
                if (sx + CARD_W < viewX - 8 || sx > viewX + viewW + 8) continue;
                var slot = data.reel().get(i);
                int col = TIER_COLOR[Math.clamp(slot.tier(), 0, 5)];
                int ix = Math.round(sx);
                int iy = viewY + 8;
                boolean focus=i==currentSlot;
                if (slot.mystery()) {
                    boolean mythic = slot.tier() == PlanetaryKatanas.TIER_MYTHIC;
                    int borderCol = focus ? Choice.GOLD : 0xFF3E342A;
                    int bgCol = focus ? 0xFF26221C : 0xFF19181E;
                    Choice.cut(g, ix, iy, CARD_W, CARD_H, borderCol);
                    Choice.cut(g, ix + 1, iy + 1, CARD_W - 2, CARD_H - 2, bgCol);
                    g.fill(ix + 1, iy + CARD_H - 3, ix + CARD_W - 1, iy + CARD_H - 1, col);
                    g.pose().pushPose();
                    g.pose().translate(ix + CARD_W / 2f, iy + 24f, 0);
                    g.pose().scale(1.25f, 1.25f, 1.25f);
                    g.drawCenteredString(font, "?", 0, -4, col);
                    g.pose().popPose();
                    String mysteryLbl = mythic
                        ? Component.translatable("tooltip.solrpg.grade.5").getString()
                        : Component.translatable("ui.solrpg.case.katana_mystery").getString();
                    g.drawCenteredString(font, fit(mysteryLbl, CARD_W - 8), ix + CARD_W / 2, iy + 44, mythic ? Choice.GOLD : Choice.MUTED);
                } else {
                    Choice.cut(g, ix, iy, CARD_W, CARD_H, focus ? Choice.GOLD : 0xFF3E342A);
                    Choice.cut(g, ix + 1, iy + 1, CARD_W - 2, CARD_H - 2, focus ? 0xFF26221C : 0xFF19181E);
                    g.fill(ix + 1, iy + CARD_H - 3, ix + CARD_W - 1, iy + CARD_H - 1, col);
                    g.pose().pushPose();
                    g.pose().translate(ix + CARD_W / 2f, iy + 24f, 0);
                    float zoom = focus ? 1.6f : 1.3f;
                    g.pose().scale(zoom, zoom, zoom);
                    g.renderItem(reelStacks.get(i), -8, -8);
                    g.pose().popPose();
                    String shortLbl = fit(slot.label(), CARD_W - 8);
                    g.drawCenteredString(font, shortLbl, ix + CARD_W / 2, iy + 44, Choice.PALE);
                }
            }
            g.disableScissor();

            for (int n = 0; n < 4; n++) {
                g.fill(cx - 4 + n, viewY + n, cx + 5 - n, viewY + n + 1, Choice.GOLD);
                g.fill(cx - 4 + n, viewY + viewH - 1 - n, cx + 5 - n, viewY + viewH - n, Choice.GOLD);
            }
            g.fill(viewX, viewY + viewH + 8, viewX + viewW, viewY + viewH + 10, 0xFF2C2621);
            g.fill(viewX, viewY + viewH + 8, viewX + (int) (viewW * rawT), viewY + viewH + 10, Choice.GOLD);
        } else {
            // Reveal showcase (quiet dark surface + thin tier accent line)
            int tier = Math.clamp(data.winTier(), 0, 5);
            int col = TIER_COLOR[tier];
            g.fill(viewX, viewY, viewX + viewW, viewY + viewH, 0xFF19181E);
            g.fill(viewX, viewY + viewH - 2, viewX + viewW, viewY + viewH, col);
            g.drawCenteredString(font, fit(Component.translatable(TIER_KEY[tier]).getString(), viewW - 16), cx, viewY + 8, col);
            g.pose().pushPose();
            g.pose().translate(cx - 16, viewY + 24, 0);
            g.pose().scale(2f, 2f, 1f);
            g.renderItem(winStack, 0, 0);
            g.pose().popPose();
            String nameLine = data.winLabel() + (data.winCount() > 1 ? " ×" + data.winCount() : "");
            g.drawCenteredString(font, fit(nameLine, viewW - 16), cx, viewY + 60, Choice.PALE);
            if (data.bonusNote() != null && !data.bonusNote().isEmpty()) {
                g.drawCenteredString(font, fit("+ " + data.bonusNote(), viewW - 16), cx, viewY + 72, Choice.JADE);
            }
        }

        // Subtitle below viewport
        if (!revealed) {
            String subtitle = Component.translatable("ui.solrpg.case.spinning").getString();
            if (rawT > .73f && currentSlot < data.reel().size() && !data.reel().get(currentSlot).mystery())
                subtitle = data.reel().get(currentSlot).label();
            g.drawCenteredString(font, fit(subtitle, viewW - 8), cx, viewY + viewH + 16, Choice.MUTED);
        } else if (data.bonusNote() == null || data.bonusNote().isEmpty()) {
            g.drawCenteredString(font, fit(Component.translatable("ui.solrpg.case.hover_hint").getString(), viewW - 8), cx, viewY + viewH + 12, 0xFF8E877C);
        }

        super.render(g, mx, my, pt);
        if(hand!=null&&ms<250){
            g.pose().pushPose();g.pose().translate(0,0,390);
            g.fill(0,0,width,height,((int)(255*(250-ms)/250)<<24)|0x07090d);
            g.pose().popPose();
        }
        if (revealed && mx >= cx - 24 && mx <= cx + 24 && my >= viewY + 20 && my <= viewY + 60) {
            g.renderTooltip(font, winStack, mx, my);
        }
    }
}
