package sol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import sol.magic.FxOptions;

@EventBusSubscriber(modid="solrpg",value=Dist.CLIENT)
public final class LowHealthSettings {
    // The panel rebuilds its children on tab switches, including switches without Screen.init.
    @SubscribeEvent
    static void settings(ScreenEvent.Render.Pre event){
        if(event.getScreen() instanceof ShortcutPanel||!(event.getScreen() instanceof Panel p)||p.tab!=5||p.shaderOpen||p.fxOpen||
           Panel.state==null||Panel.state[1]==0)return;
        int x=367,y=268;
        for(var w:p.children())if(w instanceof Button b&&b.getX()==x&&b.getY()==y)return;
        for(boolean blade:new boolean[]{false,true}){
            boolean enabled=blade?FxOptions.bladeFilm:FxOptions.chestFilm;
            p.button(blade?96:7,y,87,18,(blade?"Mythic":"Mở rương")+" · "+(enabled?"Bật":"Tắt"),enabled,true,()->{
                FxOptions.film(blade);p.init(Minecraft.getInstance(),p.width,p.height);
            });
        }
        p.button(185,y,91,18,"Tổng kết · "+(FxOptions.victory()?"Bật":"Tắt"),FxOptions.victory(),true,()->{
            FxOptions.toggleVictory();
            p.init(Minecraft.getInstance(),p.width,p.height);
        });
        p.button(278,y,87,18,"VFX Mythic",true,true,()->Minecraft.getInstance().setScreen(new sol.magic.MythicSettings(p)));
        boolean on=FxOptions.lowHealth();
        String label=SolText.tr("solrpg.ui.low_hp","Máu thấp")+" · "+
            SolText.tr(on?"solrpg.ui.on":"solrpg.ui.off",on?"Bật":"Tắt");
        p.button(x,y,90,18,label,on,true,()->{
            FxOptions.toggleLowHealth();
            p.init(Minecraft.getInstance(),p.width,p.height);
        });
        if(p.children().getLast() instanceof Button b)
            b.setTooltip(Tooltip.create(Component.translatable("solrpg.ui.low_hp_hint")));
    }

    public static boolean downed(){return BossReviveHud.busy();}
}
