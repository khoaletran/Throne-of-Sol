package sol.magic;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Tab key UX:
 *  - Quick tap (< 5 ticks): cycles to next unlocked skill in order.
 *  - Hold (>= 5 ticks): opens dark-brass Radial Skill Wheel hub.
 *  - Release Tab inside wheel: equips hovered unlocked skill and closes.
 */
public final class SolSkillWheel {
    private static final int DARK = 0xff100e13, BRASS = 0xff96703d, GOLD = 0xffffd47b, IVORY = 0xffffefd1;
    private static KeyMapping wheelKey;
    private static boolean migrated = false;
    private static boolean wasDown = false;
    private static int downTicks = 0;

    public static void registerKey(RegisterKeyMappingsEvent e) {
        wheelKey = new KeyMapping("key.solrpg.wheel", GLFW.GLFW_KEY_TAB, "key.categories.solrpg");
        e.register(wheelKey);
    }

    private static void migrateVanillaTab(Minecraft m) {
        if (migrated || m.player == null) return;
        migrated = true;
        try {
            if (wheelKey.matches(GLFW.GLFW_KEY_TAB,0) && m.options.keyPlayerList.saveString().equals("key.keyboard.tab")) {
                m.options.keyPlayerList.setKey(InputConstants.getKey("key.keyboard.caps.lock"));
                KeyMapping.resetMapping();
                m.options.save();
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isWheelKeyHeld() {
        Minecraft m = Minecraft.getInstance();
        if (wheelKey == null || m.getWindow() == null) return false;
        var key = InputConstants.getKey(wheelKey.saveString());
        if (key.getType() == InputConstants.Type.MOUSE)
            return GLFW.glfwGetMouseButton(m.getWindow().getWindow(),key.getValue()) == GLFW.GLFW_PRESS;
        return !wheelKey.isUnbound() && InputConstants.isKeyDown(m.getWindow().getWindow(),key.getValue());
    }

    static void reset(){wasDown=false;downTicks=0;}
    public static void clientTick() {
        Minecraft m = Minecraft.getInstance();
        if (m.player == null || wheelKey == null) {
            wasDown = false;
            downTicks = 0;
            return;
        }
        migrateVanillaTab(m);
        while (wheelKey.consumeClick()) {}

        boolean held = isWheelKeyHeld();
        boolean canUse = m.player.isAlive() && !m.player.isSpectator() && SolMagicClientState.hasPower();
        if (!canUse) {
            wasDown = false;
            downTicks = 0;
            return;
        }

        if (held) {
            if (m.screen == null) {
                downTicks++;
                if (downTicks >= 5) {
                    var power = SolMagicClientState.currentPower();
                    if (power != null && !power.skills().isEmpty()) {
                        m.setScreen(new WheelScreen(power));
                    }
                    downTicks = 0;
                }
            }
            wasDown = true;
        } else {
            if (wasDown && m.screen == null && downTicks > 0 && downTicks < 5) {
                cycleNextUnlocked(m);
            }
            wasDown = false;
            downTicks = 0;
        }
    }

    private static void cycleNextUnlocked(Minecraft m) {
        var power = SolMagicClientState.currentPower();
        if (power == null || power.skills().isEmpty()) return;
        int n = power.skills().size();
        int cur = SolMagicClientState.activeSlot();
        int lv = SolMagicClientState.mastery;
        for (int step = 1; step <= n; step++) {
            int idx = (cur + step) % n;
            int req = sol.magic.SolMagicClient.display(power,idx).unlockLevel();
            if (!SkillIcons.beastLock(SolMagicClient.display(power,idx))&&(req == 0 || lv >= req)) {
                if (idx != cur) {
                    SolMagicClientState.selectSlot(idx);
                    m.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.4f, 0.45f));
                }
                return;
            }
        }
    }

    static ResourceLocation sigil(SolMagicRegistry.PowerSpec p) {
        return ResourceLocation.parse("solrpg:textures/solmagic/sigils/"+p.slug()+".png");
    }
    static void disc(GuiGraphics g,int x,int y,int r,int color) {
        for(int i=-r;i<=r;i++){
            int w=(int)Math.sqrt(r*r-i*i);
            g.fill(x-w,y+i,x+w+1,y+i+1,color);
        }
    }
    static void dial(GuiGraphics g,int x,int y,int radius,int theme) {
        disc(g,x,y,radius+10,0xb4090811);
        disc(g,x,y,radius+2,BRASS);
        disc(g,x,y,radius,0xff171421);
        disc(g,x,y,radius-2,theme|0xff000000);
        disc(g,x,y,radius-3,DARK);
        for(int i=0;i<60;i++){
            double a=i*Math.PI/30;
            int dx=x+(int)Math.round((radius-8)*Math.cos(a)),dy=y+(int)Math.round((radius-8)*Math.sin(a));
            int n=i%5==0?2:1;
            g.fill(dx,dy,dx+n,dy+n,n==2?GOLD:BRASS);
        }
    }

    public static final class WheelScreen extends Screen {
        private final SolMagicRegistry.PowerSpec power;
        private final int count;

        WheelScreen(SolMagicRegistry.PowerSpec power) {
            super(Component.literal("Vòng chọn kỹ năng"));
            this.power = power;
            this.count = Math.min(5, power.skills().size());
        }

        private static final int SECTORS=5;
        private static final double STEP=2*Math.PI/SECTORS;
        private static final int DEAD_ZONE=8;

        // One angular target per slice, extending beyond its visible outer edge.
        private static void band(GuiGraphics g,int cx,int cy,int index,int inner,int outer,int color) {
            var matrix=g.pose().last().pose();
            var vertices=g.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui());
            double middle=index*STEP-Math.PI/2;
            for(int j=0;j<16;j++){
                double a=middle+(STEP-.035)*(j/16.-.5);
                double b=a+(STEP-.035)/16;
                float x=(float)Math.cos(a),y=(float)Math.sin(a),u=(float)Math.cos(b),v=(float)Math.sin(b);
                vertices.addVertex(matrix,cx+inner*x,cy+inner*y,0).setColor(color);
                vertices.addVertex(matrix,cx+inner*u,cy+inner*v,0).setColor(color);
                vertices.addVertex(matrix,cx+outer*u,cy+outer*v,0).setColor(color);
                vertices.addVertex(matrix,cx+outer*x,cy+outer*y,0).setColor(color);
            }
        }

        private int hoveredIndex() {
            double cx = width / 2.0, cy = height / 2.0;
            double mx = minecraft.mouseHandler.xpos() * width / Math.max(1, minecraft.getWindow().getScreenWidth());
            double my = minecraft.mouseHandler.ypos() * height / Math.max(1, minecraft.getWindow().getScreenHeight());
            double dx = mx - cx, dy = my - cy;
            if (dx * dx + dy * dy < DEAD_ZONE * DEAD_ZONE) return -1;
            double ang = Math.atan2(dy, dx) + Math.PI / 2.0;
            if (ang < 0) ang += Math.PI * 2.0;
            double sector = STEP;
            return ((int) Math.floor((ang + sector * 0.5) / sector)) % SECTORS;
        }

        @Override
        public void tick() {
            if (minecraft == null || minecraft.player == null || SolMagicClientState.currentPower()!=power || !minecraft.player.isAlive()) { onClose(); return; }
            if (!isWheelKeyHeld()) {
                int i = hoveredIndex();
                if (i >= 0 && i < count) {
                    var sk = sol.magic.SolMagicClient.display(power,i);
                    boolean unlocked = sk.unlockLevel() == 0 || SolMagicClientState.mastery >= sk.unlockLevel();
                    if (unlocked && !SkillIcons.beastLock(sk) && i != SolMagicClientState.activeSlot()) {
                        SolMagicClientState.selectSlot(i);
                        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.35f, 0.5f));
                    }
                }
                onClose();
            }
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            if(count<=0)return;
            int cx = width / 2, cy = height / 2;
            int outer = Math.clamp(Math.min(width,height)/6,46,60), radius=outer-16;
            int hov=hoveredIndex(), cur=SolMagicClientState.activeSlot();
            int focus=hov<0?cur:hov;
            var sk=sol.magic.SolMagicClient.display(power,Math.clamp(focus,0,Math.max(0,count-1)));
            int lv=SolMagicClientState.mastery;

            for(int i=0;i<SECTORS;i++){
                boolean over=i==hov;
                int edge=over?GOLD:i==cur?power.themeColor()|0xff000000:0xff96754c;
                band(g,cx,cy,i,DEAD_ZONE,outer-2,over?0xdc805523:i==cur?0xb6342931:0x990d0b16);
                band(g,cx,cy,i,outer-2,outer+(over?2:0),edge);
            }
            g.flush();
            for(int i=0;i<SECTORS;i++) {
                double ang=-Math.PI/2+STEP*i;
                int x=cx+(int)Math.round(Math.cos(ang)*radius),y=cy+(int)Math.round(Math.sin(ang)*radius);
                if(i>=count){
                    g.drawCenteredString(font,sol.SolText.tr("solrpg.ui.wheel_cancel","Hủy"),x,y-4,i==hov?GOLD:IVORY);
                    continue;
                }
                var skill=sol.magic.SolMagicClient.display(power,i);
                int size=i==focus?12:10;
                disc(g,x,y,size,i==focus?GOLD:i==cur?power.themeColor()|0xff000000:BRASS);
                disc(g,x,y,size-2,DARK);
                g.blit(SkillIcons.texture(skill),x-8,y-8,0f,0f,16,16,16,16);
                int cd=SolMagicClientState.cooldownLeft(i);
                if(SkillIcons.beastLock(skill)||lv<skill.unlockLevel() || cd>0&&!SkillIcons.freeAction(skill)){
                    disc(g,x,y,11,0xce100d16);
                    g.drawCenteredString(font,SkillIcons.beastLock(skill)?sol.SolText.tr("solrpg.ui.wheel_beast_lock","Thú"):lv<skill.unlockLevel()?"T"+skill.unlockLevel():""+((cd+19)/20),x,y-4,IVORY);
                }
                g.drawCenteredString(font,""+(i+1),x+8,y-12,i==cur?GOLD:IVORY);
            }
            if(hov>=count)return;
            String mode=switch(sk.castMode()){
                case "CHARGE"->sol.SolText.tr("solrpg.ui.mode.charge","Tụ");
                case "CHANNEL"->sol.SolText.tr("solrpg.ui.mode.channel","Giữ");
                case "DRAG"->sol.SolText.tr("solrpg.ui.mode.drag","Kéo");
                case "CHANGE"->sol.SolText.tr("solrpg.ui.mode.change","Đổi");
                case "TOGGLE"->sol.SolText.tr("solrpg.ui.mode.toggle","Bật/tắt");
                default->sol.SolText.tr("solrpg.ui.mode.tap","Nhấn");
            };
            var baseSk = power.skills().get(Math.clamp(focus,0,Math.max(0,count-1)));
            int effCd = SolPlayerMagic.cooldownTicks(sk.cooldownTicks(), Math.max(0, lv - baseSk.scalingLevel()));
            String info=lv<sk.unlockLevel()
                ?sol.SolText.tr("solrpg.ui.wheel_need_mastery","Cần Thông thạo %s",sk.unlockLevel())
                :sol.SolText.tr("solrpg.ui.wheel_info","%s · %s Ma lực · %ss",mode,(int)sk.manaCost(),(effCd/20f));
            int y=cy+outer+7;
            int half=Math.max(font.width(sk.name()),font.width(info))/2+5;
            g.fill(cx-half,y-3,cx+half,y+20,0xc5090811);
            g.drawCenteredString(font,sk.name(),cx,y,GOLD);
            g.drawCenteredString(font,info,cx,y+10,IVORY);
        }

        @Override
        public boolean isPauseScreen() { return false; }
    }
}
