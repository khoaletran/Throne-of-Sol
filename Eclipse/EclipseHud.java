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
  if(power!=null&&!sol.magic.FateRerollClientFx.spinning())skills(g,m,power,tick,(int)(g.guiHeight()/scale));
  g.pose().popPose();
 }
 static void skills(GuiGraphics g,Minecraft m,SolMagicRegistry.PowerSpec power,int tick,int h){
  var f=m.font;int count=Math.min(5,power.skills().size()),sel=SolMagicClientState.activeSlot();
  if(prev!=sel){prev=sel;showUntil=tick+36;}
  int y=Math.max(77,(h-count*28)/2);
  for(int i=0;i<count;i++,y+=28){
   var a=sol.magic.SolMagicClient.display(power,i);
   int reqLv=a.unlockLevel();
   boolean active=i==sel,locked=sol.magic.SkillIcons.beastLock(a)||reqLv>0&&SolMagicClientState.mastery<reqLv;
   boolean enough=SolMagicClientState.infiniteMana()||SolMagicClientState.mana()>=a.manaCost();
   int cd=SolMagicClientState.cooldownLeft(i),rim=active?GOLD:BRASS;
   cut(g,6,y,26,26,DARK);cut(g,7,y+1,24,24,rim);cut(g,8,y+2,22,22,0xff30261f);
   box(g,10,y+4,18,18,DARK);
   if(locked){
    glyph(g,15,y+6,0xffc2ac86,28,34,34,127,119,119,127);
    g.drawCenteredString(f,sol.magic.SkillIcons.beastLock(a)&&SolMagicClientState.mastery>=reqLv?"Thú":""+reqLv,19,y+15,0xffc5ad89);
   }else{
    g.blit(sol.magic.SkillIcons.texture(a),11,y+5,0f,0f,16,16,16,16);
    boolean free=sol.magic.SkillIcons.freeAction(a);
    if(sol.magic.SkillIcons.recast(i))g.drawString(f,"2",22,y+13,0xffffde61);
    if(!free&&cd>0){
     box(g,11,y+5,16,16,0xb8100e15);
     g.drawCenteredString(f,""+((cd+19)/20),19,y+9,IVORY);
    }else if(!free&&!enough)box(g,11,y+5,16,16,tick%16<8?0xa422438d:0x9021233b);
   }
   if(active)glyph(g,1,y+10,GOLD,64,96,112,120,112,96,64);
   String key=Integer.toString(i+1);
   cut(g,30,y+7,f.width(key)+6,12,DARK);g.drawString(f,key,33,y+9,rim);
   if(active&&tick<showUntil){
    String name=a.name();
    String note=sol.magic.SkillIcons.beastLock(a)?"Cần hóa thú":locked?"Cấp "+reqLv:sol.magic.SkillIcons.recast(i)?"[C] Kích hoạt lần hai":(active?"[C]  ":"")+"◆ "+(int)a.manaCost();
    int x=39+f.width(key);
    cut(g,x,y+2,Math.max(f.width(name),f.width(note))+10,22,0xe5151214);
    g.drawString(f,name,x+5,y+4,rim);g.drawString(f,note,x+5,y+14,0xffadd8ff);
   }
  }
  if(SolMagicClientState.flashTicks()>0&&!SolMagicClientState.failMessage().isEmpty())
   g.drawString(f,SolMagicClientState.failMessage(),8,y+2,0xffffa681);
 }
}
