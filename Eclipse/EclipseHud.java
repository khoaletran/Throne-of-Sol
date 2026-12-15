package sol;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.awakenedmod.awakened.client.*;
import com.awakenedmod.awakened.core.power.*;
import com.awakenedmod.awakened.core.net.SetActiveSlotPayload;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import org.lwjgl.glfw.GLFW;

final class EclipseHud {
 static final int DARK=0xff100e13,BRASS=0xff96703d,GOLD=0xffffd47b,IVORY=0xffffefd1;
 static int prev=-1,showUntil;
 static float trail;
 static int lastTick;
 record Encounter(java.util.UUID uuid,int guardian){}
 static final java.util.Map<Integer,Encounter> encounters=new java.util.HashMap<>();
 static final java.util.Set<String> nativeNames=new java.util.HashSet<>();
 static void nativeBar(net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress e){
  nativeNames.add(e.getBossEvent().getName().getString());
 }
 static void track(String[] a){
  encounters.put(Integer.parseInt(a[1]),new Encounter(java.util.UUID.fromString(a[2]),Integer.parseInt(a[3])));
 }
 // The same safe area accommodates Sol encounters and native mod overlays.
 record Slot(int x,int y,int width){}
 static Slot slot(GuiGraphics g){
  int sw=g.guiWidth();
  boolean small=Panel.compact||sw<430||g.guiHeight()<275;
  int left=small?152:202,right=sw-90,y=6;
  if(right-left<116){left=small?54:76;y=small?47:62;}
  int w=Math.min(180,right-left);
  return new Slot(Math.clamp((sw-w)/2,left,right-w),y,w);
 }
 static boolean scaled;
 static void beginBars(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre e){
  if(!e.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.BOSS_OVERLAY))return;
  var g=e.getGuiGraphics();var pos=slot(g);
  float scale=Math.min(.84f,pos.width()/204f);
  g.pose().pushPose();scaled=true;
  g.pose().translate(pos.x()+pos.width()/2f-g.guiWidth()/2f*scale,pos.y()-3,0);
  g.pose().scale(scale,scale,1);
 }
 static void endBars(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post e){
  if(scaled&&e.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.BOSS_OVERLAY)){
   e.getGuiGraphics().pose().popPose();scaled=false;
  }
 }
 // Chapter order. Each crest has its own materials, silhouette and illuminated edges.
 record Crest(int frame,int deep,int body,int light,String[] pixels){}
 static final Crest[] crests={
  new Crest(0xff925334,0xff9b3016,0xffff762c,0xffffda84,new String[]{
   "....+++....","...+...+...","...+***+...","..+**o**-..","..+*oo**-..","..+****--..",
   ".+******--.",".+--------.","+++++++++++",".---------.", "....**-...."}),
  new Crest(0xff8e7130,0xff78620e,0xffcfb326,0xffffef94,new String[]{
   "....+++....",".....*.....","...++*++...","..+..*..-..",".+...*...-.","++**+o+**++",
   ".+...*...-.","..+..*..-..","...++*++...",".....*.....","....+++...."}),
  new Crest(0xff8e3b29,0xff821f25,0xffe94135,0xffffad6e,new String[]{
   ".+.........","+++***.....",".+*++****-*",".+*******-.",".+***--**..",".+--*-..*-.",
   ".+..--...-.",".+.........",".+.........",".+.........","+++........"}),
  new Crest(0xff655699,0xff5035a5,0xff9b78ff,0xffe5d9ff,new String[]{
   "......+++..",".....++*...","....++*....","...++*.....","..+++++++..",".***+++*...",
   "....++*....","...++*.....","..++*......",".++*.......",".+........."}),
  new Crest(0xffb47747,0xffa85720,0xffecad5d,0xffffe7bb,new String[]{
   "...........","....+++....","..++***++..",".+*ooo***++",".+****+++..","..*+++**-..",
   "..+++**--..","++**----+..","..++---++..","....+++....","..........."}),
  new Crest(0xff6095b7,0xff247cbb,0xff67dafa,0xffedfdff,new String[]{
   ".....+.....","..*..+..*..",".+++.+.+++.","..*+++++*..","....+*+....","+++**o**+++",
   "....+*+....","..*+++++*..",".+++.+.+++.","..*..+..*..",".....+....."}),
  new Crest(0xff236778,0xff124da1,0xff188dd2,0xff7cfbe9,new String[]{
   ".......+...","....+++++..","...++***++.", "..++**---+.","..+**-.....",".++**-..+..",
   ".+***-..*+.","++***--***+","**++*****--","--**+++*---","..-------.."}),
  new Crest(0xff705036,0xff27623c,0xff60b957,0xffd3fb91,new String[]{
   "....+*+....","..++**+++..",".+*+****+*.", "++***+***++","..---*---..","....+*-....",
   "....+*-....","...+***-...","..+*.*.**..",".+..***..*.","+..*...*..+"})
 };
 static int bossLeft,bossRight,bossTop,bossBottom;
 static void guardian(GuiGraphics g,Minecraft m,int x,int y,int w,float hp,String name,int index){
  var a=crests[index];var f=m.font;
  int c=x+w/2,h=w/2,b=y+13,ink=0xff110f16;
  if(f.width(name)>w-6)name=f.plainSubstrByWidth(name,w-14)+"…";
  int tw=f.width(name);
  cut(g,c-tw/2-5,y-2,tw+10,12,0xd6100d13);
  g.drawCenteredString(f,name,c,y,a.light);
  cut(g,x,b,2*h,9,ink);cut(g,x+1,b+1,2*h-2,7,a.frame);
  box(g,x+4,b+2,2*h-8,5,ink);
  int span=h-19,n=Math.round(span*hp);
  for(int side:new int[]{-1,1}){
   int u=side<0?c-8-n:c+9;
   box(g,u,b+3,n,3,a.deep);box(g,u,b+3,n,2,a.body);box(g,u,b+3,n,1,a.light);
   int t=c+side*(h-6);
   switch(index){
    case 0->{for(int j=-1;j<=1;j++)box(g,t+j*3,b+1+Math.abs(j),1,8-2*Math.abs(j),a.light);}
    case 1->{disc(g,t,b+4,5,ink);disc(g,t,b+4,4,a.frame);disc(g,t,b+4,3,ink);Choice.gem(g,t,b+4,a.body);}
    case 2->{for(int j=0;j<3;j++)box(g,t-side*j*2,b+2,2,10-j*2,j==1?a.deep:a.body);}
    case 3->{for(int j=0;j<5;j++)box(g,t+side*(j-2),b+7-j*2,3,2,a.light);}
    case 4->{for(int j=-1;j<=1;j++)Choice.gem(g,t+side*j*4,b+4-j*2,j==0?a.light:a.body);}
    case 5->{for(int j=-1;j<=1;j++)box(g,t+j*3,b+2,2,j==0?11:7,a.body);box(g,t,b+1,1,10,a.light);}
    case 6->{for(int j=0;j<8;j++)box(g,t+side*(j-4),b+2+Math.abs(j-4),1,2,a.light);}
    case 7->{for(int j=-1;j<=1;j++)Choice.gem(g,t+j*3,b+4+j*3,j==0?a.light:a.body);}
   }
   box(g,c+side*10,b+1,1,7,a.frame);
  }
  if(index==1||index==4||index==6){
   disc(g,c,b+4,8,ink);disc(g,c,b+4,7,a.frame);disc(g,c,b+4,6,ink);
  }else{
   cut(g,c-8,b-4,17,17,ink);cut(g,c-7,b-3,15,15,a.frame);cut(g,c-6,b-2,13,13,ink);
  }
  for(int row=0;row<a.pixels.length;row++)for(int j=0;j<a.pixels[row].length();j++){
   int color=switch(a.pixels[row].charAt(j)){case '+'->a.light;case '*'->a.body;case '-'->a.deep;case 'o'->a.frame;default->0;};
   if(color!=0)box(g,c+j-5,b+row-1,1,1,color);
  }
 }
 static void boss(GuiGraphics g,Minecraft m){
  bossBottom=0;
  if(encounters.isEmpty()||m.level==null)return;
  net.minecraft.world.entity.Mob target=null;
  int guardian=-1;
  double nearest=40*40;
  var it=encounters.entrySet().iterator();
  while(it.hasNext()){
   var entry=it.next();
   var entity=m.level.getEntity(entry.getKey());
   if(!(entity instanceof net.minecraft.world.entity.Mob mob)||!mob.getUUID().equals(entry.getValue().uuid())||!mob.isAlive()){
    it.remove();continue;
   }
   double distance=m.player.distanceToSqr(mob);
   if(distance>=nearest)continue;
   String name=mob.getName().getString(),type=mob.getType().getDescription().getString();
   if(nativeNames.stream().anyMatch(n->n.contains(name)||n.contains(type)))continue;
   target=mob;guardian=entry.getValue().guardian();nearest=distance;
  }
  if(target==null)return;
  var f=m.font;
  var pos=slot(g);
  int x=pos.x(),y=pos.y(),w=pos.width();
  if(!nativeNames.isEmpty())y+=24*nativeNames.size();
  float hp=Math.clamp(target.getHealth()/Math.max(1,target.getMaxHealth()),0,1);
  String name=target.getName().getString();
  bossLeft=x;bossRight=x+w;bossTop=y-2;bossBottom=y+30;
  if(guardian>=0){guardian(g,m,x,y,w,hp,name,guardian);return;}
  String pct=(int)Math.ceil(hp*100)+"%";
  cut(g,x-2,y-2,w+4,26,0xde0e0b11);
  cut(g,x,y,w,22,0xff261b20);
  int end=x+w-6;
  g.drawString(f,pct,end-f.width(pct),y+3,GOLD);
  int start=x+6;
  int space=end-f.width(pct)-start-5;
  if(f.width(name)>space)name=f.plainSubstrByWidth(name,space-f.width("…"))+"…";
  g.drawString(f,name,start,y+3,IVORY);
  int rail=w-16,fill=Math.round(rail*hp);
  cut(g,x+3,y+13,w-6,8,BRASS);
  box(g,x+7,y+14,rail+2,6,0xff210f19);
  box(g,x+8,y+15,rail,4,0xff48212b);
  box(g,x+8,y+15,fill,4,0xff8a2537);
  box(g,x+8,y+15,fill,3,0xffd44245);
  box(g,x+8,y+15,fill,1,0xffffaa75);
  int divisions=4;
  for(int i=1;i<divisions;i++)box(g,x+8+rail*i/divisions,y+14,1,6,0xff5b3523);
  for(int tip:new int[]{x+4,x+w-5}){Choice.gem(g,tip,y+17,GOLD);box(g,tip,y+17,1,1,0xffaf303b);}
 }
 static void key(InputEvent.Key e){
  int i=e.getKey()-GLFW.GLFW_KEY_1;
  var m=Minecraft.getInstance();
  if(i<0||i>=5||e.getAction()==GLFW.GLFW_RELEASE||(e.getModifiers()&GLFW.GLFW_MOD_ALT)==0||
     m.screen!=null||m.player==null||m.player.isSpectator()||!m.player.isAlive())return;
  // Key events arrive after vanilla queues the number key, before the next tick.
  for(var hot:m.options.keyHotbarSlots)if(hot.matches(e.getKey(),e.getScanCode()))while(hot.consumeClick()){}
  if(e.getAction()!=GLFW.GLFW_PRESS)return;
  var s=ClientPowerState.get();
  var p=s.awakened()?PowerRegistry.get(s.powerId()):null;
  if(p==null||i>=p.abilityCount()||p.ability(i)==null)return;
  int need=p.ability(i).unlockLevel();
  if(s.masteryLevel()<need){
   m.player.displayClientMessage(Component.literal("Cần Mastery "+need),true);return;
  }
  PacketDistributor.sendToServer(new SetActiveSlotPayload(i));
 }
 static void box(GuiGraphics g,int x,int y,int w,int h,int c){
  if(w>0&&h>0)g.fill(x,y,x+w,y+h,c);
 }
 static void cut(GuiGraphics g,int x,int y,int w,int h,int c){
  box(g,x+2,y,w-4,h,c);box(g,x+1,y+1,w-2,h-2,c);box(g,x,y+2,w,h-4,c);
 }
 static void glyph(GuiGraphics g,int x,int y,int c,int... rows){
  for(int j=0;j<rows.length;j++)for(int k=0;k<7;k++)if((rows[j]&(64>>k))!=0)box(g,x+k,y+j,1,1,c);
 }
 static void disc(GuiGraphics g,int x,int y,int r,int c){
  for(int j=-r;j<=r;j++){int d=(int)Math.sqrt(r*r-j*j);box(g,x-d,y+j,2*d+1,1,c);}
 }
 static int frac(float n,float cap){return (int)(86*Math.clamp(n/Math.max(1,cap),0,1));}
 static void gauge(GuiGraphics g,int y,int len,int late,int body,int light,int shade,String text){
  var f=Minecraft.getInstance().font;
  cut(g,40,y,108,12,DARK); cut(g,41,y+1,104,10,BRASS);cut(g,42,y+2,102,8,DARK);
  box(g,54,y+3,86,6,0xff332830);box(g,54,y+3,late,6,0xffa84439);
  box(g,54,y+3,len,6,shade);box(g,54,y+3,len,4,body);box(g,54,y+3,len,1,light);
  if(len>0)box(g,53+len,y+3,1,5,light);
  int w=f.width(text);
  cut(g,139,y,w+9,12,0xf0161314);
  g.drawString(f,text,143,y+2,IVORY);
 }
 static void render(GuiGraphics g,Minecraft m,int level,boolean compact){
  var p=m.player;var f=m.font;var s=ClientPowerState.get();
  var patch=EpicFightCapabilities.getEntityPatch(p,PlayerPatch.class);
  int tick=p.tickCount;
  String dim=p.level().dimension().location().toString();
  boolean solar=dim.equals("sol:nhat");
  if(!m.options.hideGui&&m.screen==null&&(solar||dim.equals("sol:tuvien"))&&
     p.distanceToSqr(.5,solar?81:121,solar?66.5:7.5)<18*18&&g.guiWidth()>=420&&g.guiHeight()>=240){
   String title=solar?"ĐÀI THIÊU NHẬT":"TU VIỆN QUANG MIỆN";
   int cx=g.guiWidth()/2,y=g.guiHeight()-78,w=f.width(title)/2+23;
   int edge=solar?0xffdc7749:GOLD;
   cut(g,cx-w,y,2*w,17,BRASS);
   cut(g,cx-w+1,y+1,2*w-2,15,DARK);
   for(int side:new int[]{-1,1}){
    int x=cx+side*(w-10);
    disc(g,x,y+8,4,edge);disc(g,x+side,y+7,3,DARK);
    g.fill(x+side*6,y+8,x+side*14,y+9,edge);
   }
   g.drawCenteredString(f,title,cx,y+5,IVORY);
  }
  float scale=compact||g.guiWidth()<430||g.guiHeight()<275?.75f:1f;
  g.pose().pushPose();g.pose().scale(scale,scale,1);
  float hp=p.getHealth(),cap=p.getMaxHealth();
  if(lastTick>tick||lastTick+30<tick)trail=hp;
  trail=Math.max(hp,trail-Math.max(0,tick-lastTick)*cap/38f);lastTick=tick;
  gauge(g,6,frac(hp,cap),frac(trail,cap),0xff47aa53,0xffa3ed75,0xff256437,(int)Math.ceil(hp)+"/"+(int)cap);
  if(p.getAbsorptionAmount()>0)box(g,54,14,frac(p.getAbsorptionAmount(),cap),2,GOLD);
  glyph(g,45,9,0xff87df71,54,127,127,62,28,8);
  boolean ready=s.awakened()&&s.staminaMax()>0;
  gauge(g,19,ready?frac(s.infiniteStamina()?s.staminaMax():s.stamina(),s.staminaMax()):0,0,0xff3473db,0xff8edcff,0xff233c96,ready?(s.infiniteStamina()?"∞":(int)s.stamina()+"/"+(int)s.staminaMax()):"—");
  glyph(g,45,21,0xff7dbaff,8,8,28,62,62,62,28);
  float st=patch==null?0:patch.getStamina(),mx=patch==null?0:patch.getMaxStamina();
  gauge(g,32,frac(st,mx),0,st<mx*.2?0xffca4923:0xffe18a2c,0xffffd881,0xff944021,(int)st+"/"+(int)mx);
  glyph(g,45,34,GOLD,12,24,48,62,12,24,16);
  cut(g,45,45,79,12,0xd5151214);glyph(g,49,47,0xffcfc5b4,62,127,127,62,62,28,8);
  g.drawString(f,""+p.getArmorValue(),58,47,IVORY);
  glyph(g,80,47,0xffffac63,14,31,31,62,60,32,64);
  g.drawString(f,p.getFoodData().getFoodLevel()+"/20",90,47,IVORY);
  disc(g,23,25,20,DARK);disc(g,23,25,18,BRASS);disc(g,23,25,17,GOLD);
  disc(g,23,25,16,DARK);disc(g,23,25,14,0xff383127);disc(g,23,25,13,0xff15201e);
  glyph(g,20,4,0xff74bd83,8,28,62,127,62,28,8);
  glyph(g,20,13,GOLD,8,42,28,127,0);
  g.pose().pushPose();g.pose().translate(23,20,0);g.pose().scale(1.5f,1.5f,1);
  g.drawCenteredString(f,""+level,0,0,GOLD);g.pose().popPose();
  cut(g,12,36,23,11,DARK);g.drawCenteredString(f,"LV",23,38,IVORY);
  var power=ready?PowerRegistry.get(s.powerId()):null;
  if(power!=null&&m.screen==null)skills(g,m,s,power,tick,(int)(g.guiHeight()/scale));
  g.pose().popPose();
 }
 static void skills(GuiGraphics g,Minecraft m,ClientPowerState s,Power power,int tick,int h){
  var f=m.font;int count=Math.min(5,power.abilityCount()),sel=s.activeSlot();
  if(prev!=sel){prev=sel;showUntil=tick+36;}
  boolean alt=Screen.hasAltDown();
  int y=Math.max(77,(h-count*28)/2);
  var fill=new PowerResource.Fill(s.stamina(),s.staminaMax(),s.resourceFraction(),s.infiniteStamina());
  for(int i=0;i<count;i++,y+=28){
   var a=power.ability(i);if(a==null)continue;
   boolean active=i==sel,locked=s.masteryLevel()<a.unlockLevel(),lit=power.abilityLitOnClient(m.player,i);
   boolean enough=power.resource().affordable(fill,a.shownCost(m.player));
   int cd=s.cooldownLeft(i),rim=active?GOLD:lit?0xff91edba:BRASS;
   cut(g,6,y,26,26,DARK);cut(g,7,y+1,24,24,rim);cut(g,8,y+2,22,22,0xff30261f);
   box(g,10,y+4,18,18,DARK);
   if(locked){
    glyph(g,15,y+6,0xffc2ac86,28,34,34,127,119,119,127);
    g.drawCenteredString(f,""+a.unlockLevel(),19,y+15,0xffc5ad89);
   }else{
    g.blit(AbilityIcons.of(a.id()),11,y+5,0f,0f,16,16,16,16);
    if(cd>0){
     box(g,11,y+5,16,16,0xb8100e15);
     g.drawCenteredString(f,""+((cd+19)/20),19,y+9,IVORY);
    }else if(!enough)box(g,11,y+5,16,16,tick%16<8?0xa422438d:0x9021233b);
   }
   if(active)glyph(g,1,y+10,GOLD,64,96,112,120,112,96,64);
   String key=alt?"Alt+"+(i+1):""+(i+1);
   cut(g,30,y+7,f.width(key)+6,12,DARK);g.drawString(f,key,33,y+9,rim);
   if(alt||(active&&tick<showUntil)){
    String name=a.displayName(m.player).getString();
    String note=locked?"Mastery "+a.unlockLevel():(active?"[C]  ":"")+"◆ "+a.costLabel(m.player);
    int x=39+f.width(key);
    cut(g,x,y+2,Math.max(f.width(name),f.width(note))+10,22,0xe5151214);
    g.drawString(f,name,x+5,y+4,rim);g.drawString(f,note,x+5,y+14,0xffadd8ff);
   }
  }
  if(s.flashTicks()>0&&s.failMessage()!=null)g.drawString(f,s.failMessage(),8,y+2,0xffffa681);
 }
}
