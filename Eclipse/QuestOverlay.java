package sol;

import java.util.*;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import static sol.NpcScreen.*;

final class QuestOverlay {
    static final Properties prefs=new Properties();
    static final Path file=net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("sol-quests.properties");
    static {try(var in=Files.newInputStream(file)){prefs.load(in);}catch(Exception ignored){}}
    static void save(){
        try(var out=Files.newOutputStream(file)){prefs.store(out,"Sol");}
        catch(java.io.IOException ex){com.mojang.logging.LogUtils.getLogger().warn("Quest settings",ex);}
    }
    static final String[] labelKeys={"solrpg.hud.opt.hud","solrpg.hud.opt.size","solrpg.hud.opt.opacity","solrpg.hud.opt.pos_y","solrpg.hud.opt.compact","solrpg.hud.opt.count","solrpg.hud.opt.notify"};
    static final String[] labels={"HUD","Cỡ chữ","Độ đậm","Vị trí Y","Thu gọn","Số mục","Thông báo"};
    static String label(int i){return SolText.tr(labelKeys[i],labels[i]);}
    static final int[] defaults={1,1,2,3,1,3,1},limits={2,3,4,8,2,3,2};
    static final int[] opts=new int[labels.length];
    static void reloadOpts(){
        for(int i=0;i<labels.length;i++){
            String v=prefs.getProperty("hud"+i);
            int parsed=defaults[i];
            if(v!=null){try{parsed=Integer.parseInt(v);}catch(NumberFormatException ignored){}}
            opts[i]=Math.clamp(parsed,i==5?1:0,limits[i]-(i==5?0:1));
        }
    }
    static { reloadOpts(); }
    static int opt(int i){return opts[i];}
    static void change(int i){
        if(i<0){for(int j=0;j<labels.length;j++)prefs.remove("hud"+j);}
        else prefs.setProperty("hud"+i,""+(i==5?opt(i)%3+1:(opt(i)+1)%limits[i]));
        reloadOpts();
        save();
    }
    static void reset(){session=null;last=-1;rank=0;until=0;combat=0;notice="";}
    static boolean ftb(){return ModList.get().isLoaded("ftbquests");}
    static int last=-1,rank,until,combat;
    static Object session;
    static String notice="";
    record Row(String text,int color){}
    static void render(GuiGraphics g,int stage){
        var m=Minecraft.getInstance();
        var p=m.player;
        if(p==null||m.screen!=null||stage<0)return;
        int tick=p.tickCount,level=Panel.state[4];
        if(session!=p){session=p;last=stage;rank=level;until=combat=0;}
        if(last!=stage||rank!=level){
            if(stage>last){
                notice=stage>=81?SolText.tr("solrpg.hud.notice.complete","Hoàn thành hành trình"):stage>0&&stage%10==0?SolText.tr("solrpg.hud.notice.conquered","Đã chinh phục %s",NpcScreen.worldName(stage/10-1)):SolText.tr("solrpg.hud.notice.new_goal","✓ Mục tiêu mới");
                until=tick+65;
            }else if(level/5>rank/5&&Sol.trainingEnabled()){
                notice=SolText.tr("solrpg.hud.notice.skill_pts","+%s điểm võ kỹ  [K]",(level/5-rank/5));
                until=tick+65;
            }
            last=stage;rank=level;
        }
        if(Panel.state[20]>0)combat=tick+48;
        if(opt(0)==0)return;
        boolean brief=opt(4)>0&&tick<combat;
        int gw=g.guiWidth(),gh=g.guiHeight();
        float scale=Math.min(1f,(gw<340?.68f:gw<420?.75f:gw<580?.85f:1f)*(.9f+.1f*opt(1)));
        int w=Math.clamp((int)(gw*.23/scale),116,174);
        int top=86+12*opt(3),space=(int)((gh-31-top)/scale);
        int cap=Math.min(space,(int)(gh*.31/scale))/10;
        if(cap<1){if(stage<81)drawPoint(g,stage,gw,gh,gh);return;}
        var rows=new ArrayList<Row>();
        var font=m.font;
        if(tick<until&&opt(6)>0&&!brief)rows.add(new Row(notice,Choice.JADE));
        if(stage<81){
            String chapter=stage<2?SolText.tr("solrpg.planet.abbey","Tu Viện"):stage>=80?SolText.tr("solrpg.planet.sun","Mặt Trời"):NpcScreen.worldName(stage/10);
            String goal=goal(stage,-1);
            boolean guide=guideLines.length>0&&m.level.getGameTime()<=guideUntil;
            rows.add(new Row("◆ "+(brief?goal:chapter),GOLD));
            if(!brief){
                if(guide){
                    rows.add(new Row("◇ "+SolText.tr("solrpg.hud.decode","Giải mã %s",SolText.trOrRaw(guideTitle)),Choice.JADE));
                    for(String raw:guideLines){String s=SolText.trOrRaw(raw);wrap(rows,s,w,s.startsWith("✓")?Choice.JADE:s.startsWith("▸")?GOLD:Choice.PALE);}
                }else wrap(rows,goal,w,Choice.PALE);
            }
        }
        if(!brief&&ftb())QuestBridge.pins(rows,stage<81?1:0);
        int count=Math.min(rows.size(),cap);
        if(count==0)return;
        int left=(int)(gw/scale)-w-7,y=(int)(top/scale);
        if(stage<81)drawPoint(g,stage,(int)(left*scale),top,top+(int)(count*10*scale));
        g.pose().pushPose();g.pose().scale(scale,scale,1);
        int maxA=opt(2)*57;
        for(int x=-12;x<12;x++){
            int alpha=(int)(maxA*(x+12)/24f);
            g.fill(left+x,y-4,left+x+1,y+count*10+2,(alpha<<24)|0x100f15);
        }
        g.fill(left+12,y-4,left+w+7,y+count*10+2,(maxA<<24)|0x100f15);
        g.fill(left+2,y+10,left+3,y+count*10,0xaa9e8052);
        for(int i=0;i<count;i++){
            Row r=rows.get(i);
            boolean cut=font.width(r.text)>w-9||i==count-1&&count<rows.size();
            String t=cut?font.plainSubstrByWidth(r.text,w-19)+"…":r.text;
            g.drawString(font,t,left+(i==0?0:8),y+10*i,r.color);
        }
        g.pose().popPose();
    }
    static void wrap(List<Row> rows,String s,int w,int color){
        var f=Minecraft.getInstance().font;
        while(!s.isEmpty()){
            String line=f.plainSubstrByWidth(s,w-10);
            if(line.length()<s.length()&&line.lastIndexOf(' ')>0)line=line.substring(0,line.lastIndexOf(' '));
            if(line.isEmpty())break;
            rows.add(new Row(line,color));s=s.substring(line.length()).stripLeading();
        }
    }
}
