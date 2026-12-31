package sol;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress;

/** A seal, enamel and metal trim for each campaign encounter. */
final class BossHud {
    private record Theme(int gem,int light,int rim,ResourceLocation seal){}
    private static final Map<String,Theme> themes=new HashMap<>();
    private static void theme(String id,int gem,int light,int rim){
        themes.put(id,new Theme(0xff000000|gem,0xff000000|light,0xff000000|rim,
            ResourceLocation.parse("solrpg:textures/boss/"+id+"_seal.png")));
    }
    static {
        theme("mercury_door_keeper",0xb76534,0xffdb85,0xd59752);
        theme("mercurios",0x51b6c2,0xe0ffff,0xd3edf4);
        theme("venus_breath_counter",0x839c33,0xe3ff87,0xcebb68);
        theme("vespera",0xd65391,0xffc6ee,0xf6b382);
        theme("mars_war_boar",0xc44423,0xffad58,0xc17b52);
        theme("ares_varkhan",0xc51e39,0xff9572,0xffc671);
        theme("jupiter_cyclops",0x6477d9,0xa5faff,0xbbc6ef);
        theme("jovian",0x7145ee,0xe7daff,0xffdd78);
        theme("saturn_ember_guard",0xe05925,0xffd541,0xdb9b58);
        theme("anulus",0x9f68d8,0xffdbff,0xeab270);
        theme("kronar",0xd28920,0xfff6ad,0xfde094);
        theme("uranus_dawnless_stag",0x2fb0ac,0xafffea,0x8adaca);
        theme("ourion",0x49acdf,0xf2ffff,0xc8eaff);
        theme("neptune_black_tide_guard",0x2c63bc,0x66e1eb,0x7da1ca);
        theme("nereion",0x167da8,0x8bfff4,0x95dedc);
        theme("earth_root_guard",0x8da13c,0xe9ef83,0xdaac68);
        theme("typhon",0x9328ca,0xf4a0ff,0xc991ec);
        theme("gaia",0x269861,0xbffb8a,0xe6c77a);
        theme("aethon",0xe34e11,0xffec7c,0xffa34d);
        theme("sol_aureon",0xffaf21,0xffffdf,0xffe190);
    }
    private static final int INK=0xff100e19;
    private static void jewel(GuiGraphics g,int x,int y,int radius,int color){
        for(int i=-radius;i<=radius;i++){
            int span=radius-Math.abs(i);
            g.fill(x-span,y+i,x+span+1,y+i+1,color);
        }
    }
    private static void text(GuiGraphics g,String str,int x,int y,int limit,int col){
        var font=Minecraft.getInstance().font;
        int width=font.width(str);
        float scale=Math.min(1f,(float)limit/Math.max(1,width));
        var ps=g.pose();
        ps.pushPose();
        ps.translate(x,y+4,0);
        ps.scale(scale,scale,1);
        g.drawString(font,str,-width/2,-4,col);
        ps.popPose();
    }
    record Layout(int start,int width,float scale){}
    static Layout layout(int screen,int height){
        boolean small=screen<430||height<275;
        // Reserve the player's gauges on the left and the minimap on the right.
        int left=small?141:188,right=screen-(small?78:106);
        int avail=Math.max(40,right-left);
        float scale=Math.min(1f,avail/178f);
        int width=Math.min(262,Math.round(avail/scale));
        int drawn=Math.round(width*scale);
        int minStart=Math.max(0,Math.min(left,screen-drawn));
        int maxStart=Math.max(minStart,Math.min(screen-drawn,right-drawn));
        int start=Math.clamp((screen-drawn)/2,minStart,maxStart);
        return new Layout(start,width,scale);
    }
    static void draw(BossEventProgress event){
        var boss=event.getBossEvent();
        var name=boss.getName();
        String key=name.getStyle().getInsertion();
        if(key==null||!key.startsWith("solboss|"))return;
        String[] parts=key.split("[|]",7);
        if(parts.length<3)return;
        var t=themes.get(parts[1]);
        if(t==null)return;
        event.setCanceled(true);
        if (NpcScreen.reading()) return;
        var g=event.getGuiGraphics();
        var box=layout(g.guiWidth(),g.guiHeight());
        float scale=box.scale();
        int width=box.width(),start=box.start();
        var ps=g.pose();
        ps.pushPose();
        ps.translate(start,event.getY()-8,0);
        ps.scale(scale,scale,1);
        float hp=Math.clamp(boss.getProgress(),0,1);
        int percent=(int)Math.ceil(hp*100);
        int x=27,end=width-10,y=16;
        String phase=parts.length==7?switch(parts[4]){case "3"->"III";case "2"->"II";default->"I";}:hp>.70?"I":hp>.40?"II":"III";
        g.fill(13,1,end,22,0xe8100d18);
        g.fill(17,0,end-4,1,t.rim);
        g.fill(15,12,end+3,21,t.rim);
        g.fill(16,13,end+2,20,INK);
        g.fill(x,14,end,19,0xff402431);
        int edge=x+Math.round((end-x)*hp);
        if(edge>x){
            g.fillGradient(x,14,edge,19,t.light,t.gem);
            g.fill(x,16,edge,18,t.gem);
            g.fill(edge-1,14,edge,19,0xfffff7ce);
        }
        for(int mark:new int[]{33,66}){
            int at=x+(end-x)*mark/100;
            g.fill(at,13,at+1,20,INK);
            jewel(g,at,12,1,t.rim);
        }
        jewel(g,end+2,y,7,INK);
        jewel(g,end+2,y,5,t.rim);
        jewel(g,end+2,y,3,t.gem);
        jewel(g,end+2,y,1,t.light);
        jewel(g,13,13,13,INK);
        jewel(g,13,13,12,t.rim);
        jewel(g,13,13,11,INK);
        g.fill(5,5,22,22,INK);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(t.seal,3,3,0f,0f,21,21,21,21);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        text(g,phase,35,3,15,t.rim);
        text(g,name.getString(),(43+end-30)/2,3,end-76,0xfffff4df);
        text(g,percent+"%",end-14,3,27,t.light);
        String hint=parts[2];
        int tint=t.light;
        if(parts.length==7){
            int posture=0;
            try{
                posture=Math.clamp(Integer.parseInt(parts[3]),0,100);
                tint=SoulRules.Cue.values()[Math.clamp(Integer.parseInt(parts[6]),0,3)].color;
            }catch(NumberFormatException ignored){}
            g.fill(x,22,end,27,0xe8100d18);
            g.fill(x+1,23,x+1+(end-x-2)*posture/100,26,posture>=85?0xffff653a:0xffffc456);
            if(!parts[5].isEmpty())hint+=(hint.isEmpty()?"":" • ")+parts[5];
        }
        if(!hint.isEmpty()){
            g.fill(x,28,end,40,0xe8100d18);
            text(g,hint,(x+end)/2,30,end-x-4,tint);
        }
        ps.popPose();
        event.setIncrement((int)Math.ceil(43*scale));
    }
}
