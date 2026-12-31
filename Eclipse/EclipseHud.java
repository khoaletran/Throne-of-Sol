package sol;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import sol.magic.SolMagicClientState;
import sol.magic.SolMagicRegistry;

public final class EclipseHud {
 static final int DARK=0xff100e13,BRASS=0xff96703d,GOLD=0xffffd47b,IVORY=0xffffefd1;
 static int prev=-1,showUntil;
 static float trail;
 static int lastTick;
 public static void reset(){prev=-1;showUntil=0;trail=0;lastTick=0;}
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
 public static org.joml.Vector4f combatPoint(net.minecraft.world.phys.Vec3 world){
  var d=world.subtract(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
  return NpcScreen.projection.transform(new org.joml.Vector4f((float)d.x,(float)d.y,(float)d.z,1));
 }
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
  float scale=compact||g.guiWidth()<430||g.guiHeight()<275?.75f:1f;
  g.pose().pushPose();g.pose().scale(scale,scale,1);
  float hp=p.getHealth(),cap=p.getMaxHealth();
  if(lastTick>tick||lastTick+30<tick){trail=hp;showUntil=0;}
  trail=Math.max(hp,trail-Math.max(0,tick-lastTick)*cap/38f);lastTick=tick;
  gauge(g,6,frac(hp,cap),frac(trail,cap),0xff47aa53,0xffa3ed75,0xff256437,(int)Math.ceil(hp)+"/"+(int)cap);
  if(!sol.magic.MythicCombatHud.silver())box(g,54,14,frac(p.getAbsorptionAmount(),cap),2,GOLD);
  else sol.magic.MythicCombatHud.shield(g,p,cap);
  glyph(g,45,9,0xff87df71,54,127,127,62,28,8);
  boolean ready=SolMagicClientState.manaMax()>0;
  float mana=SolMagicClientState.infiniteMana()?SolMagicClientState.manaMax():SolMagicClientState.mana();
  float manaMax=SolMagicClientState.manaMax();
  gauge(g,19,ready?frac(mana,manaMax):0,0,0xff3473db,0xff8edcff,0xff233c96,ready?(SolMagicClientState.infiniteMana()?"∞":(int)mana+"/"+(int)manaMax):"—");
  glyph(g,45,21,0xff7dbaff,8,8,28,62,62,62,28);
  float st=efSt[0],mx=efSt[1];
  boolean tired=p.getFoodData().getFoodLevel()<=StaminaFoodRules.FOOD_EXHAUSTED;
  gauge(g,32,frac(st,mx),0,tired?0xffb82c2c:(st<mx*.2?0xffca4923:0xffe18a2c),tired?0xffff7a7a:0xffffd881,tired?0xff6e1616:0xff944021,(int)st+"/"+(int)mx);
  glyph(g,45,34,GOLD,12,24,48,62,12,24,16);
  long curXp=Math.max(0L,Math.round(SolMagicClientState.rpgXp()));
  long needXp=Math.max(1L,Math.round(SolMagicClientState.rpgXpNext()));
  String xpText=curXp+"/"+needXp;
  float xpScale=0.72f;
  int xpW=Math.max(32,(int)Math.ceil(f.width(xpText)*xpScale)+6);
  int xpX=Math.max(3,23-xpW/2);
  int armorX=Math.max(45,xpX+xpW+2);
  String armorText=""+p.getArmorValue();
  cut(g,armorX,45,f.width(armorText)+18,12,0xd5151214);glyph(g,armorX+4,47,0xffcfc5b4,62,127,127,62,62,28,8);
  g.drawString(f,armorText,armorX+13,47,IVORY);
  disc(g,23,25,20,DARK);disc(g,23,25,18,BRASS);disc(g,23,25,17,GOLD);
  disc(g,23,25,16,DARK);disc(g,23,25,14,0xff383127);disc(g,23,25,13,0xff15201e);
  glyph(g,20,4,0xff74bd83,8,28,62,127,62,28,8);
  glyph(g,20,13,GOLD,8,42,28,127,0);
  g.pose().pushPose();g.pose().translate(23,20,0);g.pose().scale(1.5f,1.5f,1);
  g.drawCenteredString(f,""+level,0,0,GOLD);g.pose().popPose();
  cut(g,12,36,23,11,DARK);g.drawCenteredString(f,"LV",23,38,IVORY);
  cut(g,xpX,48,xpW,10,0xe8141117);
  box(g,xpX+2,48,xpW-4,1,BRASS);
  g.pose().pushPose();g.pose().translate(xpX+xpW/2f,50.5f,0);g.pose().scale(xpScale,xpScale,1);
  g.drawCenteredString(f,xpText,0,0,0xffd9f5a8);g.pose().popPose();
  var power=SolMagicClientState.currentPower();
  if(power!=null&&!sol.magic.FateRerollClientFx.spinning())skills(g,m,power,tick,(int)(g.guiHeight()/scale));
  g.pose().popPose();
 }
 static void skills(GuiGraphics g,Minecraft m,SolMagicRegistry.PowerSpec power,int tick,int h){
  var f=m.font;int count=Math.min(5,power.skills().size()),sel=SolMagicClientState.activeSlot();
  if(count<=0)return;
  if(prev!=sel){prev=sel;showUntil=tick+36;}
  int slotX=16;
  int topY=Math.max(84,(h-count*28)/2);
  int barX=4,barW=7;
  int barH=(count-1)*28+26;
  int mastery=SolMagicClientState.mastery;
  int mNeed=Math.max(1,sol.magic.Mastery.cost(mastery));
  float mRatio=mastery>=50?1f:Math.clamp((float)SolMagicClientState.masteryXp/mNeed,0f,1f);
  String mText=Integer.toString(mastery);
  float mScale=0.78f;
  int mBadgeW=Math.max(11,(int)Math.ceil(f.width(mText)*mScale)+4);
  int mBadgeX=Math.max(1,barX+barW/2-mBadgeW/2);
  cut(g,mBadgeX,topY-11,mBadgeW,10,DARK);
  box(g,mBadgeX+1,topY-10,mBadgeW-2,8,0xff282018);
  g.pose().pushPose();g.pose().translate(mBadgeX+mBadgeW/2f,topY-9f,0);g.pose().scale(mScale,mScale,1);
  g.drawCenteredString(f,mText,0,0,mastery>=50?GOLD:IVORY);g.pose().popPose();
  cut(g,barX,topY,barW,barH,DARK);
  box(g,barX+1,topY+1,barW-2,barH-2,BRASS);
  box(g,barX+2,topY+2,barW-4,barH-4,0xff1c161f);
  int innerH=Math.max(0,barH-4);
  int fillH=Math.round(innerH*mRatio);
  if(fillH>0){
   int fillY=topY+2+(innerH-fillH);
   box(g,barX+2,fillY,barW-4,fillH,mastery>=50?0xffd69e2e:0xff7c4dff);
   box(g,barX+2,fillY,Math.max(1,barW-5),fillH,mastery>=50?GOLD:0xffb388ff);
   box(g,barX+2,fillY,barW-4,1,mastery>=50?IVORY:0xffe6d4ff);
  }
  int y=topY;
  for(int i=0;i<count;i++,y+=28){
   var a=sol.magic.SolMagicClient.display(power,i);
   int reqLv=a.unlockLevel();
   boolean active=i==sel,locked=sol.magic.SkillIcons.beastLock(a)||reqLv>0&&SolMagicClientState.mastery<reqLv;
   boolean enough=SolMagicClientState.infiniteMana()||SolMagicClientState.mana()>=a.manaCost();
   int cd=SolMagicClientState.cooldownLeft(i),rim=active?GOLD:BRASS;
   cut(g,slotX,y,26,26,DARK);cut(g,slotX+1,y+1,24,24,rim);cut(g,slotX+2,y+2,22,22,0xff30261f);
   box(g,slotX+4,y+4,18,18,DARK);
   if(locked){
    glyph(g,slotX+9,y+6,0xffc2ac86,28,34,34,127,119,119,127);
    g.drawCenteredString(f,sol.magic.SkillIcons.beastLock(a)&&SolMagicClientState.mastery>=reqLv?"Thú":""+reqLv,slotX+13,y+15,0xffc5ad89);
   }else{
    g.blit(sol.magic.SkillIcons.texture(a),slotX+5,y+5,0f,0f,16,16,16,16);
    boolean free=sol.magic.SkillIcons.freeAction(a);
    if(sol.magic.SkillIcons.recast(i))g.drawString(f,"2",slotX+16,y+13,0xffffde61);
    if(!free&&cd>0){
     box(g,slotX+5,y+5,16,16,0xb8100e15);
     g.drawCenteredString(f,""+((cd+19)/20),slotX+13,y+9,IVORY);
    }else if(!free&&!enough)box(g,slotX+5,y+5,16,16,tick%16<8?0xa422438d:0x9021233b);
   }
   if(active)glyph(g,slotX-4,y+10,GOLD,64,96,112,120,112,96,64);
   String key=Integer.toString(i+1);
   cut(g,slotX+24,y+7,f.width(key)+6,12,DARK);g.drawString(f,key,slotX+27,y+9,rim);
   if(active&&tick<showUntil){
    String name=a.name();
    String note=sol.magic.SkillIcons.beastLock(a)?"Cần hóa thú":locked?"Cấp "+reqLv:sol.magic.SkillIcons.recast(i)?"[C] Kích hoạt lần hai":(active?"[C]  ":"")+"◆ "+(int)a.manaCost();
    int x=slotX+33+f.width(key);
    cut(g,x,y+2,Math.max(f.width(name),f.width(note))+10,22,0xe5151214);
    g.drawString(f,name,x+5,y+4,rim);g.drawString(f,note,x+5,y+14,0xffadd8ff);
   }
  }
  if(SolMagicClientState.flashTicks()>0&&!SolMagicClientState.failMessage().isEmpty())
   g.drawString(f,SolMagicClientState.failMessage(),slotX,y+2,0xffffa681);
 }
}
