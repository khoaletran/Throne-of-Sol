package sol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import static net.minecraft.commands.Commands.literal;

/** Local gallery. Never opens a chest, creates a reward token or sends a claim. */
public final class MythicPreview extends Screen {
    private final int end;
    private int index;
    private MythicStage stage;
    private long started;
    private boolean held;

    public static void install(){
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event)->{
            var gallery=literal("mythic").then(literal("all").executes(ctx->open(-1)));
            for(int i=0;i<MythicStageTrack.KEYS.length;i++){
                int id=i;
                gallery.then(literal(MythicStageTrack.KEYS[i]).executes(ctx->open(id)));
            }
            var effects=literal("vfx").then(literal("all").executes(ctx->sol.magic.MythicFx.preview(-1)))
                .then(literal("stop").executes(ctx->sol.magic.MythicFx.preview(-2)));
            for(int i=0;i<MythicStageTrack.KEYS.length;i++){
                int id=i;
                effects.then(literal(MythicStageTrack.KEYS[i]).executes(ctx->sol.magic.MythicFx.preview(id)));
            }
            gallery.then(effects);
            event.getDispatcher().register(literal("sol").then(gallery));
        });
    }
    private static int open(int id){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null)return 0;
        mc.tell(()->{
            if(mc.player!=null&&mc.level!=null&&(mc.screen==null||mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen))
                mc.setScreen(new MythicPreview(id));
        });
        return 1;
    }
    private MythicPreview(int id){
        super(Component.literal("Mythic"));
        index=Math.max(0,id);
        end=id<0?MythicStageTrack.KEYS.length:id+1;
    }
    private void next(){
        stage=null;
        if(++index>=end)onClose();
    }
    @Override public void tick(){
        if(minecraft.player==null||!minecraft.player.isAlive()||minecraft.player.hurtTime>0)onClose();
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean keyReleased(int key,int scan,int mods){
        if(key==32)held=false;
        return super.keyReleased(key,scan,mods);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key!=32)return super.keyPressed(key,scan,mods);
        if(!held){held=true;next();}
        return true;
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        if(index>=end||minecraft.player==null)return;
        String blade="katana_"+MythicStageTrack.KEYS[index];
        if(stage==null){
            stage=new MythicStage(blade,minecraft.player);
            started=Util.getMillis();
        }
        float age=(Util.getMillis()-started)/50f;
        if(age>=MythicStageTrack.LENGTH){next();return;}
        stage.draw(g,age,Component.translatable("item.solrpg."+blade).getString());
    }
}
