package sol;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import sol.magic.SolMagicClientState;
import sol.magic.SolMagicNet;
import sol.magic.SolMagicRegistry;
import org.lwjgl.glfw.GLFW;

final class EclipseHud {
 static final int DARK=0xff100e13,BRASS=0xff96703d,GOLD=0xffffd47b,IVORY=0xffffefd1;
 static int prev=-1,showUntil;
 static float trail;
 static int lastTick;
 static void key(InputEvent.Key e){}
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
  var p=m.player;var f=m.font;
  float[] efSt=net.neoforged.fml.ModList.get().isLoaded("epicfight")?EpicFightCompat.playerStamina(p):new float[]{0f,0f};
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
  boolean ready=SolMagicClientState.hasPower()&&SolMagicClientState.manaMax()>0;
  float mana=SolMagicClientState.infiniteMana()?SolMagicClientState.manaMax():SolMagicClientState.mana();
  float manaMax=SolMagicClientState.manaMax();
  gauge(g,19,ready?frac(mana,manaMax):0,0,0xff3473db,0xff8edcff,0xff233c96,ready?(SolMagicClientState.infiniteMana()?"∞":(int)mana+"/"+(int)manaMax):"—");
  glyph(g,45,21,0xff7dbaff,8,8,28,62,62,62,28);
  float st=efSt[0],mx=efSt[1];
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
  var power=SolMagicClientState.currentPower();
  if(power!=null&&m.screen==null&&!sol.magic.FateRerollClientFx.spinning())skills(g,m,power,tick,(int)(g.guiHeight()/scale));
  g.pose().popPose();
 }
 static void skills(GuiGraphics g,Minecraft m,SolMagicRegistry.PowerSpec power,int tick,int h){
  var f=m.font;int count=Math.min(5,power.skills().size()),sel=SolMagicClientState.activeSlot();
  if(prev!=sel){prev=sel;showUntil=tick+36;}
  boolean alt=Screen.hasAltDown();
  int y=Math.max(77,(h-count*28)/2);
  for(int i=0;i<count;i++,y+=28){
   var a=sol.magic.SolMagicClient.display(power,i);
   int reqLv=a.unlockLevel();
   boolean active=i==sel,locked=reqLv>0&&SolMagicClientState.mastery<reqLv;
   boolean enough=SolMagicClientState.infiniteMana()||SolMagicClientState.mana()>=a.manaCost();
   int cd=SolMagicClientState.cooldownLeft(i),rim=active?GOLD:BRASS;
   cut(g,6,y,26,26,DARK);cut(g,7,y+1,24,24,rim);cut(g,8,y+2,22,22,0xff30261f);
   box(g,10,y+4,18,18,DARK);
   if(locked){
    glyph(g,15,y+6,0xffc2ac86,28,34,34,127,119,119,127);
    g.drawCenteredString(f,""+reqLv,19,y+15,0xffc5ad89);
   }else{
    g.blit(ResourceLocation.parse(a.icon()),11,y+5,0f,0f,16,16,16,16);
    if(cd>0){
     box(g,11,y+5,16,16,0xb8100e15);
     g.drawCenteredString(f,""+((cd+19)/20),19,y+9,IVORY);
    }else if(!enough)box(g,11,y+5,16,16,tick%16<8?0xa422438d:0x9021233b);
   }
   if(!active)continue;
   glyph(g,1,y+10,GOLD,64,96,112,120,112,96,64);
   String key=AwakenedKeybinds.ACTIVATE.getTranslatedKeyMessage().getString();
   cut(g,30,y+7,f.width(key)+6,12,DARK);g.drawString(f,key,33,y+9,rim);
   if(alt||(active&&tick<showUntil)){
    String name=a.name();
    String note=locked?"Cấp "+reqLv:(active?"[C]  ":"")+"◆ "+(int)a.manaCost();
    int x=39+f.width(key);
    cut(g,x,y+2,Math.max(f.width(name),f.width(note))+10,22,0xe5151214);
    g.drawString(f,name,x+5,y+4,rim);g.drawString(f,note,x+5,y+14,0xffadd8ff);
   }
  }
  if(SolMagicClientState.flashTicks()>0&&!SolMagicClientState.failMessage().isEmpty())
   g.drawString(f,SolMagicClientState.failMessage(),8,y+2,0xffffa681);
 }
 static final KeyMapping wheel=new KeyMapping("Awakening • Vòng chọn",GLFW.GLFW_KEY_TAB,"Thái Dương");
 static boolean migrated;
 static void migrate(Minecraft m){
  if(migrated||m.player==null)return;
  migrated=true;
  var activate=AwakenedKeybinds.ACTIVATE;

  String old="key_Awakening • Thi triển / vòng chọn:";
  try{
   var lines=java.nio.file.Files.readAllLines(m.gameDirectory.toPath().resolve("options.txt"));
   if(lines.contains("key_key.playerlist:key.keyboard.tab")&&
       (lines.contains("key_Awakening • Vòng chọn:key.keyboard.caps.lock")||lines.stream().anyMatch(v->v.startsWith(old)))){
    wheel.setKey(com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard.tab"));
    m.options.keyPlayerList.setKey(com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard.caps.lock"));
    KeyMapping.resetMapping();
    m.options.save();
   }
   if(!lines.contains("key_key.awakened.activate:key.keyboard.unknown"))return;
   for(String line:lines){
    if(!line.startsWith(old))continue;
    String key=line.substring(old.length());
    if(key.equals("key.keyboard.unknown")||key.contains(":"))return;
    activate.setKey(com.mojang.blaze3d.platform.InputConstants.getKey(key));
    KeyMapping.resetMapping();
    m.options.save();
    return;
   }
  }catch(java.io.IOException|IllegalArgumentException ex){System.err.println("Awakening key migration: "+ex);}
 }
 static boolean playable(Minecraft m){
  return m.isWindowActive()&&m.player!=null&&m.player.isAlive()&&!m.player.isSpectator();
 }
 static void input(Minecraft m){
  migrate(m);
  boolean clicked=false;
  while(wheel.consumeClick())clicked=true;
  if(!clicked||m.screen!=null||!playable(m))return;
  var s=ClientPowerState.get();
  var power=s.awakened()?PowerRegistry.get(s.powerId()):null;
  if(power!=null&&power.abilityCount()>0)m.setScreen(new Wheel(power));
 }
 static final class Wheel extends Screen {
  final Power power;
  final int count;
  Wheel(Power power){
   super(Component.literal("Awakening"));
   this.power=power;
   count=Math.min(5,power.abilityCount());
  }
  @Override public boolean isPauseScreen(){return false;}
  float scale(){return Math.min(1.35f,Math.min(width,height)/232f);}
  int hovered(){
   var mouse=minecraft.mouseHandler;
   var window=minecraft.getWindow();
   double x=mouse.xpos()*width/window.getScreenWidth()-width*.5;
   double y=mouse.ypos()*height/window.getScreenHeight()-height*.5;
   return sector(x,y,scale(),count);
  }
  static int sector(double x,double y,float scale,int count){
   if(Math.hypot(x,y)<22*scale)return -1;
   return Math.floorMod((int)Math.round(Math.atan2(x,-y)*count/(2*Math.PI)),count);
  }
  @Override public void tick(){
   var s=ClientPowerState.get();
   if(!playable(minecraft)||!s.awakened()||PowerRegistry.get(s.powerId())!=power){onClose();return;}
   if(!com.awakenedmod.awakened.client.screen.RadialWheelScreen.keyHeld(wheel)){
    int i=hovered();
    var a=i<0?null:power.ability(i);
    if(a!=null&&s.masteryLevel()>=a.unlockLevel()&&i!=s.activeSlot())
     PacketDistributor.sendToServer(new SetActiveSlotPayload(i));
    onClose();
   }
  }
  void line(GuiGraphics g,String text,int y,int color){
   float k=Math.min(1f,100f/Math.max(1,font.width(text)));
   g.pose().pushPose();
   g.pose().translate(0,y,0);
   g.pose().scale(k,k,1);
   g.drawCenteredString(font,text,0,0,color);
   g.pose().popPose();
  }
  @Override public void render(GuiGraphics g,int mx,int my,float partial){
   var s=ClientPowerState.get();
   int hover=hovered(),focus=hover<0?s.activeSlot():hover;
   g.fill(0,0,width,height,0x5508050c);
   g.pose().pushPose();
   g.pose().translate(width*.5f,height*.5f,0);
   g.pose().scale(scale(),scale(),1);
   disc(g,0,0,96,BRASS);disc(g,0,0,95,0xff211923);
   disc(g,0,0,84,BRASS);disc(g,0,0,83,0xff30232a);
   disc(g,0,0,60,BRASS);disc(g,0,0,59,DARK);
   for(int j=0;j<60;j++){
    double t=j*Math.PI/30;
    int x=(int)Math.round(90*Math.sin(t)),y=(int)Math.round(-90*Math.cos(t));
    if(j%6==0)Choice.gem(g,x,y,GOLD);else box(g,x,y,1,1,BRASS);
   }
   for(int i=0;i<count;i++){
    var a=power.ability(i);
    if(a==null)continue;
    double t=i*2*Math.PI/count;
    int x=(int)Math.round(84*Math.sin(t)),y=(int)Math.round(-84*Math.cos(t));
    boolean locked=s.masteryLevel()<a.unlockLevel();
    int cd=s.cooldownLeft(i);
    disc(g,x,y,21,DARK);
    disc(g,x,y,20,i==hover?GOLD:i==s.activeSlot()?IVORY:BRASS);
    disc(g,x,y,i==hover?17:19,i==hover?0xff5a3722:DARK);
    g.blit(AbilityIcons.of(a.id()),x-8,y-10,0f,0f,16,16,16,16);
    if(locked){
     box(g,x-8,y-10,16,16,0xbb100e13);
     glyph(g,x-3,y-6,GOLD,28,34,34,127,119,119,127);
    }
    String label=locked?"M"+a.unlockLevel():cd>0?((cd+19)/20)+"s":""+(i+1);
    g.drawCenteredString(font,label,x,y+7,locked?GOLD:cd>0?0xffffaa88:IVORY);
   }
   line(g,"◆ SOL ◆",-35,GOLD);
   var a=focus>=0&&focus<count?power.ability(focus):null;
   if(a!=null&&minecraft.player!=null){
    line(g,a.displayName(minecraft.player).getString(),-15,IVORY);
    line(g,"Mana  "+a.costLabel(minecraft.player),1,0xffadd8ff);
    int cd=s.cooldownLeft(focus);
    boolean locked=s.masteryLevel()<a.unlockLevel();
    line(g,hover<0?"Thả để hủy":locked?"Cần Mastery "+a.unlockLevel():
      cd>0?"Hồi  "+((cd+19)/20)+"s":"Thả để chọn",21,GOLD);
   }
   g.pose().popPose();
  }
 }
}
