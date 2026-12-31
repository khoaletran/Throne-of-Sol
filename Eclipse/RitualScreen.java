package sol;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Visual tablet/clue journal UI and readable story/puzzle card modal replacing disappearing chat dumps. */
public class RitualScreen extends Screen {
    static final int W = 340, H = 240;
    static final int GOLD = Choice.GOLD;
    final BossArt.RitualPayload data;
    int x, y, scroll;
    float zoom = 1f;
    float left, top;

    public RitualScreen(BossArt.RitualPayload data) {
        super(Component.literal(safe(data.title())));
        this.data = data;
    }

    static String safe(String s) {
        return s == null ? "" : s;
    }

    public static void openJson(String json) {
        try {
            BossArt.RitualPayload p = BossArt.JSON.fromJson(json, BossArt.RitualPayload.class);
            if (p != null) Minecraft.getInstance().setScreen(new RitualScreen(p));
        } catch (Exception ignored) {}
    }

    public static void openCardJson(String json) {
        try {
            BossArt.CardPayload p = BossArt.JSON.fromJson(json, BossArt.CardPayload.class);
            if (p != null) Minecraft.getInstance().setScreen(new CardScreen(p));
        } catch (Exception ignored) {}
    }

    public static void openCard(BossArt.CardPayload data) {
        if (data != null) Minecraft.getInstance().setScreen(new CardScreen(data));
    }

    private void addBtn(int ax, int ay, int w, String text, boolean lit, Runnable action) {
        addRenderableWidget(new Button(x + ax, y + ay, w, 18, Component.literal(text), b -> action.run(), m -> m.get()) {
            @Override
            protected void renderWidget(GuiGraphics g, int mx, int my, float t) {
                boolean hot = isHoveredOrFocused();
                Choice.cut(g, getX(), getY(), w, 18, hot ? GOLD : lit ? Choice.JADE : Choice.LINE);
                Choice.cut(g, getX() + 1, getY() + 1, w - 2, 16, hot ? 0xff493722 : lit ? 0xff153932 : 0xff27211e);
                g.drawCenteredString(font, text, getX() + w / 2, getY() + 5, lit ? Choice.JADE : Choice.PALE);
            }
        });
    }

    int ux(double a) { return (int) ((a - left) / zoom); }
    int uy(double b) { return (int) ((b - top) / zoom); }

    @Override
    protected void init() {
        zoom = Math.max(0.25f, Math.min(1f, Math.min((width - 4f) / W, (height - 4f) / H)));
        left = (width - W * zoom) / 2f;
        top = (height - H * zoom) / 2f;
        x = 0;
        y = 0;
        addBtn(W - 32, 10, 20, "×", false, this::onClose);
        int maxScroll = Math.max(0, data.entries().size() - 3);
        if (scroll > 0) addBtn(W - 32, 40, 20, "↑", false, () -> { scroll--; rebuildWidgets(); });
        if (scroll < maxScroll) addBtn(W - 32, 134, 20, "↓", false, () -> { scroll++; rebuildWidgets(); });
        addBtn((W - 100) / 2, H - 28, 100, SolText.tr("solrpg.ui.close", "Đóng"), true, this::onClose);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        return super.mouseClicked(ux(mx), uy(my), b);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float tick) {
        g.fill(0, 0, width, height, 0xb807090d);
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(zoom, zoom, 1);
        Choice.cut(g, x, y, W, H, Choice.LINE);
        Choice.cut(g, x + 1, y + 1, W - 2, H - 2, 0xff171516);
        for (int a : new int[]{x + 3, x + W - 4})
            for (int b : new int[]{y + 3, y + H - 4})
                Choice.gem(g, a, b, GOLD);

        // Header
        g.drawString(font, "✧ " + SolText.trOrRaw(data.title()), x + 14, y + 14, GOLD);
        String badge = SolText.tr("solrpg.ritual.clues_badge", "Manh mối %s/%s", data.done(), data.total());
        g.drawString(font, badge, x + W - 40 - font.width(badge), y + 14, data.done() >= data.total() ? Choice.JADE : Choice.PALE);
        g.fill(x + 12, y + 30, x + W - 12, y + 31, Choice.LINE);

        // Scrollable entry list (3 wrapped rows per page so inscriptions never truncate)
        int rowY = y + 38;
        int end = Math.min(data.entries().size(), scroll + 3);
        for (int i = scroll; i < end; i++) {
            BossArt.RitualEntry e = data.entries().get(i);
            Choice.cut(g, x + 12, rowY, 288, 36, e.found() ? 0xaa2b5f4a : 0xaa5a4728);
            Choice.cut(g, x + 13, rowY + 1, 286, 34, e.found() ? 0xee10221c : 0xee1f1913);
            String mark = e.found() ? "✓ " : "? ";
            int headCol = e.found() ? 0x62F0A0 : 0xFFE27A;
            String title = mark + (e.found() ? SolText.trOrRaw(e.name()) : SolText.tr("solrpg.ritual.undiscovered", "Chưa khám phá"));
            g.drawString(font, font.plainSubstrByWidth(title, 195), x + 18, rowY + 4, headCol);
            if (!e.found() && e.where() != null && !e.where().isEmpty()) {
                String where = SolText.trOrRaw(e.where());
                g.drawString(font, where, x + 294 - font.width(where), rowY + 4, Choice.MUTED);
            }
            String sub = e.found() ? SolText.trOrRaw(e.text()) : SolText.tr("solrpg.ritual.follow_pillar", "Đi theo cột sáng để khảo sát.");
            List<FormattedCharSequence> lines = font.split(Component.literal(sub), 270);
            int maxLines = Math.min(2, lines.size());
            for (int l = 0; l < maxLines; l++) {
                g.drawString(font, lines.get(l), x + 18, rowY + 15 + l * 9, e.found() ? Choice.PALE : Choice.MUTED);
            }
            rowY += 39;
        }

        // Next step box (wrapped up to 2 lines)
        Choice.cut(g, x + 12, y + 162, W - 24, 42, 0xff142623);
        g.drawString(font, SolText.tr("solrpg.ritual.next_step", "BƯỚC TIẾP THEO"), x + 18, y + 168, Choice.JADE);
        List<FormattedCharSequence> nextLines = font.split(Component.literal(SolText.trOrRaw(data.next())), W - 40);
        for (int l = 0; l < Math.min(2, nextLines.size()); l++) {
            g.drawString(font, nextLines.get(l), x + 18, y + 180 + l * 10, Choice.PALE);
        }

        for (var w : children()) if (w instanceof Button b) b.render(g, ux(mx), uy(my), tick);
        g.pose().popPose();
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hx, double v) {
        int maxScroll = Math.max(0, data.entries().size() - 3);
        scroll = Math.clamp(scroll - (int) Math.signum(v), 0, maxScroll);
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Minecraft.getInstance().options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Clean modal reading card for stone tablets, ledgers, Miên's letters, Sun echoes, relics, and shaft plaques. */
    public static class CardScreen extends Screen {
        static final int CW=400, VIEW_TOP=32, FOOT=30;
        final BossArt.CardPayload data;
        final boolean paper;
        int cardH, viewH, storyH, clueH, contentH, maxScrollPx;
        float scrollPx, target, zoom, left, top;
        long lastFrame;
        List<FormattedCharSequence> storyLines, clueLines;

        public CardScreen(BossArt.CardPayload data) {
            super(Component.literal(SolText.trOrRaw(data.title())));
            this.data=data;
            String rawTitle=safe(data.title()), rawBadge=safe(data.badge());
            String title=SolText.trOrRaw(rawTitle), badge=SolText.trOrRaw(rawBadge);
            paper=rawTitle.contains("_0") || rawTitle.contains(".mien.") || rawBadge.contains(".mien.")
                || title.startsWith("Sổ") || title.startsWith("Thư") || badge.contains("• Thư")
                || title.contains("Ledger") || title.contains("Letter") || badge.contains("• Letter");
        }

        int ux(double a){return (int)Math.floor((a-left)/zoom);}
        int uy(double b){return (int)Math.floor((b-top)/zoom);}
        @Override public boolean mouseClicked(double mx,double my,int b){
            return super.mouseClicked(ux(mx),uy(my),b);
        }
        List<FormattedCharSequence> wrap(String text,int w){
            String resolved=SolText.trOrRaw(text);
            return resolved.isBlank()?List.of():font.split(Component.literal(resolved),w);
        }
        void measure(int w){
            storyLines=wrap(data.story(),w);
            clueLines=wrap(data.clue(),w);
            storyH=storyLines.isEmpty()?0:12+storyLines.size()*11;
            clueH=clueLines.isEmpty()?0:25+clueLines.size()*11;
            contentH=storyH+clueH+(storyH>0&&clueH>0?6:0);
        }
        @Override protected void init(){
            measure(CW-44);
            float limit=Math.max(96f,height*.82f);
            float fit=Math.max(0.25f,Math.min(1f,(width-16f)/CW));
            // Shrink modestly for a complete page, but preserve legibility on long texts.
            zoom=Math.max(0.25f,Math.min(fit,Math.max(.74f,limit/Math.max(1f,VIEW_TOP+contentH+FOOT))));
            int capacity=Math.max(24,(int)(limit/zoom)-VIEW_TOP-FOOT);
            if(contentH>capacity)measure(CW-54);
            viewH=Math.max(1,Math.min(capacity,contentH));
            cardH=VIEW_TOP+viewH+FOOT;
            maxScrollPx=Math.max(0,contentH-viewH);
            target=scrollPx=Math.clamp(scrollPx,0f,(float)maxScrollPx);
            left=(width-CW*zoom)/2;
            top=(height-cardH*zoom)/2;
            addRenderableWidget(new Button(CW-114,cardH-23,102,17,Component.literal("Đóng"),b->onClose(),m->m.get()){
                @Override protected void renderWidget(GuiGraphics g,int mx,int my,float t){
                    boolean hot=isHoveredOrFocused();
                    Choice.cut(g,getX(),getY(),102,17,hot?GOLD:Choice.LINE);
                    Choice.cut(g,getX()+1,getY()+1,100,15,hot?0xff543b22:0xff27211e);
                    g.drawCenteredString(font,SolText.tr("solrpg.ritual.close_hint","Đóng · Space/Esc"),getX()+51,getY()+5,GOLD);
                }
            });
        }
        String fit(String s,int w){
            return font.width(s)<=w?s:font.plainSubstrByWidth(s,w-font.width("…"))+"…";
        }
        void transform(GuiGraphics g){
            g.pose().pushPose();
            g.pose().translate(left,top,0);
            g.pose().scale(zoom,zoom,1);
        }
        @Override public void render(GuiGraphics g,int mx,int my,float tick){
            long now=net.minecraft.Util.getMillis();
            scrollPx+=(target-scrollPx)*(1f-(float)Math.exp(-.022*Math.max(0,now-lastFrame)));
            lastFrame=now;
            int rim=paper?0xffb17846:0xff77877d;
            int accent=paper?0xffffc789:Choice.JADE;
            g.fill(0,0,width,height,0xa908090d);
            transform(g);
            Choice.cut(g,0,0,CW,cardH,rim);
            Choice.cut(g,1,1,CW-2,cardH-2,paper?0xff291d17:0xff12191b);
            for(int x:new int[]{4,CW-5})for(int y:new int[]{4,cardH-5})Choice.gem(g,x,y,GOLD);
            String badge=fit(SolText.trOrRaw(data.badge()),150);
            String title=fit(SolText.trOrRaw(data.title()),CW-55-font.width(badge));
            Choice.gem(g,16,16,accent);
            g.drawString(font,title,26,12,GOLD);
            g.drawString(font,badge,CW-14-font.width(badge),12,accent);
            g.fill(12,26,CW-12,27,rim);
            g.pose().popPose();

            // Apply the clip once, in screen coordinates, outside the local card transform.
            boolean scroll=maxScrollPx>0;
            if(scroll)g.enableScissor((int)Math.floor(left+11*zoom),(int)Math.floor(top+VIEW_TOP*zoom),
                (int)Math.ceil(left+(CW-20)*zoom),(int)Math.ceil(top+(VIEW_TOP+viewH)*zoom));
            transform(g);
            int w=CW-(scroll?34:24), y=VIEW_TOP-Math.round(scrollPx);
            if(storyH>0){
                Choice.cut(g,12,y,w,storyH,paper?0xff67472c:0xff494637);
                Choice.cut(g,13,y+1,w-2,storyH-2,paper?0xff35251b:0xff1c2020);
                for(int i=0;i<storyLines.size();i++)g.drawString(font,storyLines.get(i),22,y+6+i*11,Choice.PALE);
                y+=storyH+6;
            }
            if(clueH>0){
                Choice.cut(g,12,y,w,clueH,paper?0xff946238:0xff356253);
                Choice.cut(g,13,y+1,w-2,clueH-2,paper?0xff402a1c:0xff132a25);
                g.drawString(font,"✦ "+SolText.tr("solrpg.ritual.clue_heading","MANH MỐI"),22,y+6,accent);
                for(int i=0;i<clueLines.size();i++)g.drawString(font,clueLines.get(i),22,y+19+i*11,0xffffe8b6);
            }
            g.pose().popPose();
            if(scroll)g.disableScissor();
            transform(g);
            if(scroll){
                int thumb=Math.max(10,viewH*viewH/contentH);
                int pos=VIEW_TOP+Math.round((viewH-thumb)*scrollPx/maxScrollPx);
                g.fill(CW-15,VIEW_TOP,CW-12,VIEW_TOP+viewH,0xff41433f);
                g.fill(CW-15,pos,CW-12,pos+thumb,accent);
            }
            String footer=SolText.trOrRaw(data.footer()).replace(" • Nhấn [Đóng] để tiếp tục","").replace(" • Press [Close] to continue","");
            g.drawString(font,fit(footer,CW-138),14,cardH-19,footer.startsWith("✓")?Choice.JADE:GOLD);
            for(var widget:children())if(widget instanceof Button b)b.render(g,ux(mx),uy(my),tick);
            g.pose().popPose();
            if(font.width(footer)>CW-138&&ux(mx)<CW-118&&uy(my)>=cardH-25&&uy(my)<cardH)
                g.renderTooltip(font,font.split(Component.literal(footer),Math.min(width-32,260)),mx,my);
        }
        @Override public boolean mouseScrolled(double mx,double my,double hx,double v){
            if(maxScrollPx==0)return false;
            target=Math.clamp(target-(float)v*28,0f,(float)maxScrollPx);
            return true;
        }
        @Override public boolean keyPressed(int key,int scan,int mods){
            if(key==32||key==257||key==335||key==256||key==69||minecraft.options.keyInventory.matches(key,scan)){
                onClose();return true;
            }
            return super.keyPressed(key,scan,mods);
        }
        @Override public boolean isPauseScreen(){return false;}
    }
}
