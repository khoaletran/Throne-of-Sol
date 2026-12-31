package sol.magic;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.opengl.GL11;

final class LowHealthHud {
    private static final ResourceLocation VIGNETTE=texture("blood_vignette"),EDGES=texture("blood_edges"),
        VEINS=texture("blood_veins"),SHADOW=texture("death_shadow");
    private static ResourceLocation texture(String name){
        return ResourceLocation.fromNamespaceAndPath("solrpg","textures/gui/low_health/"+name+".png");
    }
    private static LowHealthRules state;
    private static SimpleSoundInstance beat;
    private static Object owner;
    private static boolean visible(Minecraft mc){
        var p=mc.player;
        return FxOptions.lowHealth()&&p!=null&&mc.level!=null&&p.isAlive()&&p.getHealth()>0&&
            !p.isCreative()&&!p.isSpectator()&&mc.getCameraEntity()==p&&!sol.LowHealthSettings.downed()&&
            !AwakenFilm.playing();
    }
    private static void silence(){
        if(beat!=null){Minecraft.getInstance().getSoundManager().stop(beat);beat=null;}
    }
    static void reset(){silence();state=null;owner=null;}
    static void tick(Minecraft mc){
        if(!visible(mc)){reset();return;}
        if(owner!=mc.player){reset();owner=mc.player;}
        if(mc.isPaused())return;
        float hp=LowHealthRules.ratio(mc.player.getHealth(),mc.player.getMaxHealth());
        if(state==null){
            if(hp>=.30f)return;
            state=new LowHealthRules();
        }
        boolean play=state.tick(hp);
        if(hp>=.10f)silence();
        if(play){
            silence();
            beat=SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT,hp<.05f?1.25f:1.05f,hp<.05f?.32f:.21f);
            mc.getSoundManager().play(beat);
        }
        if(hp>=.30f&&state.previous>=.30f&&state.shown>=.30f)reset();
    }
    static void draw(GuiGraphics g,float pt){
        var mc=Minecraft.getInstance();
        if(state==null||mc.options.hideGui||!visible(mc))return;
        float hp=state.previous+(state.shown-state.previous)*pt;
        float pulse=LowHealthRules.pulse(hp,state.phase+pt*state.advance,SpellMotion.reduced());
        float alpha=LowHealthRules.alpha(hp)*(.98f+.08f*pulse);
        if(MythicCombatHud.marsEnabled(mc))alpha*=.28f;
        if(alpha<=.001f)return;
        float depth=LowHealthRules.depth(hp)*(1+.03f*pulse);
        g.flush();
        boolean blend=GL11.glIsEnabled(GL11.GL_BLEND);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try{
            overlay(g,VIGNETTE,depth,alpha);
            overlay(g,EDGES,depth,alpha*Math.clamp((.25f-hp)*5,0,1));
            overlay(g,VEINS,depth,.69f*Math.clamp((.10f-hp)*14,0,1));
            overlay(g,SHADOW,depth,.74f*Math.clamp((.05f-hp)*20,0,1));
        }finally{
            g.setColor(1,1,1,1);
            if(!blend)RenderSystem.disableBlend();
        }
    }
    private static void overlay(GuiGraphics g,ResourceLocation tex,float depth,float alpha){
        if(alpha<=.001f)return;
        int w=g.guiWidth(),h=g.guiHeight();
        // Stretch the inner falloff without moving the outer rim off-screen.
        int dx=Math.max(1,Math.round(w*depth));
        int dy=Math.max(1,Math.round(h*depth));
        g.setColor(1,1,1,alpha);
        for(int i=0;i<3;i++)for(int j=0;j<3;j++){
            if(i==1&&j==1)continue;
            int x=i==0?0:i==1?dx:w-dx,y=j==0?0:j==1?dy:h-dy;
            g.blit(tex,x,y,i==1?w-2*dx:dx,j==1?h-2*dy:dy,
                i==0?0f:i==1?113f:399f,j==0?0f:j==1?63f:225f,i==1?286:113,j==1?162:63,512,288);
        }
    }
}
