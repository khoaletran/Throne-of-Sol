package sol.magic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

final class VictoryHud {
    private static String[] rows;
    private static long end;
    private static java.lang.ref.WeakReference<Object> world;
    static void show(String[] data){
        var l=Minecraft.getInstance().level;
        if(!FxOptions.victory()||l==null||data.length!=4)return;
        rows=data;end=l.getGameTime()+96;
        world=new java.lang.ref.WeakReference<>(l);
    }
    static void draw(GuiGraphics g){
        var mc=Minecraft.getInstance();
        if(rows==null)return;
        if(mc.level==null||world.get()!=mc.level||!FxOptions.victory()||mc.level.getGameTime()>=end||mc.options.keyShift.isDown()){
            rows=null;return;
        }
        int cx=g.guiWidth()/2,y=Math.max(12,g.guiHeight()/5);
        int half=Math.min(138,cx-4);
        g.fillGradient(cx-half,y,cx+half,y+74,0xd5161010,0xa409080a);
        g.drawCenteredString(mc.font,"✦   CHIẾN THẮNG   ✦",cx,y+6,0xffefbb61);
        for(int i=0;i<4;i++){
            String row=mc.font.plainSubstrByWidth(rows[i],2*half-8);
            g.drawCenteredString(mc.font,row,cx,y+20+i*11,i==0?0xfffff1bc:0xffe6e0d3);
        }
        g.drawCenteredString(mc.font,"Giữ phím cúi để ẩn",cx,y+63,0xffab9e88);
    }
}
