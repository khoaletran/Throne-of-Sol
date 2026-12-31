package sol;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
@net.neoforged.fml.common.EventBusSubscriber(modid="solrpg",value=net.neoforged.api.distmarker.Dist.CLIENT)
class Choice extends Screen {
 static boolean pending;
 private static boolean canChoose;
 private static int missingTicks;
 static int selected=-1;
 static String[] hp,damage;

 Choice(){this(-1);}
 // A loading screen or another mod can replace the first prompt before it is drawn.
 @net.neoforged.bus.api.SubscribeEvent
 static void restorePrompt(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event){
  var m=Minecraft.getInstance();
  if(m.player==null||m.level==null){canChoose=false;missingTicks=0;return;}
  if(m.screen!=null||m.getOverlay()!=null||!m.player.isAlive())return;
  if(selected==0&&canChoose)pending=true;
  // Ask once per login if the initial world packet arrived before the player existed.
  if(selected<0&&Panel.state!=null&&Panel.state[1]==0&&missingTicks<60&&++missingTicks==60)
   m.player.connection.sendCommand("astra");
 }
 static void receive(String data){
  var m=Minecraft.getInstance();
  String[] f=data.substring(1).split(";");
  int id=Integer.parseInt(f[0]);
  boolean host=Boolean.parseBoolean(f[1]);
  hp=numbers(f[3]);damage=numbers(f[4]);
  canChoose=id==0&&host;
  pending=canChoose&&!(m.screen instanceof Choice);
  if(id>0){pending=false;if(m.screen instanceof Choice c && !c.races)m.setScreen(null);}
  if(m.player!=null&&!canChoose&&(id!=selected||id==0))m.player.displayClientMessage(id==0?Component.translatable("solrpg.ui.choice_wait"):Component.literal(WorldRules.names[id]),false);
  selected=id;
 }
 static String[] numbers(String s){
  return java.util.Arrays.stream(s.substring(1,s.length()-1).split(", "))
   .map(v->String.format(java.util.Locale.ROOT,"%.2f",Double.parseDouble(v)).replace('.',',')).toArray(String[]::new);
 }

 static final int W=312,H=218,GOLD=0xffffd185,PALE=0xfff6edd2,LINE=0xff88623c,
     MUTED=0xffc1b395,JADE=0xff89dfba,INK=0xff100f14;
 static final String[] hints={"","Dành cho hành trình khám phá.","Trải nghiệm cân bằng.","Quái khỏe và nguy hiểm hơn.","Thử thách khắc nghiệt nhất."};
 static final int[] colors={0,0xff8bdfad,0xff75c9f3,0xfff1aa60,0xffff736e};
 static final int[][] marks={{},{8,42,28,119,28,42,8},{0,1,7,31,62,28,8},
  {60,126,60,8,8,8,8},{8,73,42,127,42,73,8},{8,28,62,127,107,54,28},
  {0,17,42,68,17,42,68},{3,15,31,59,54,28,32},{65,99,54,28,54,20,8},{65,107,62,127,42,28,8}};
 final boolean races;
 final int original;
 int x,y,pick;
 float zoom=1f,left,top;
 float rotation=-16;
 boolean dragging,confirming;
 Button accept;
 Choice(int current){
  super(Component.translatable(current<0?"solrpg.ui.choice_difficulty":"solrpg.ui.choice_race"));
  original=current;races=current>=0;pick=current<0?2:Math.max(1,current);
 }
 private int tier(){return original==0?1:Panel.tierOf(Panel.state,pick);}
 private void choose(int id){
  confirming=false;pick=id;accept.active=pick!=original;
  accept.setMessage(Component.literal(races?(pick==original?SolText.tr("solrpg.ui.choice_using","Đang sử dụng"):SolText.tr("solrpg.ui.choice_pick","Chọn %s",SolText.tr("solrpg.race."+pick+".name",Panel.names[pick]))):SolText.tr("solrpg.ui.choice_confirm_diff","Xác nhận độ khó")));
 }
 private void commit(){
  if(!races){NpcScreen.send(100+pick);return;}
  var st=Panel.state;
  if(st==null||st[1]!=original||pick==original)return;
  if(original!=0)return;
  if(!confirming){confirming=true;accept.setMessage(Component.translatable("solrpg.ui.choice_confirm_perm"));return;}
  NpcScreen.send(200+((st[12]+1)*100+60+pick));
 }
 int ux(double a){return (int)((a-left)/zoom);}
 int uy(double b){return (int)((b-top)/zoom);}
 protected void init(){
  zoom=Math.min(1f,Math.min((width-4f)/W,(height-4f)/H));
  left=(width-W*zoom)/2f;top=(height-H*zoom)/2f;
  x=0;y=0;
  for(int i=1;i<=(races?9:4);i++){
   int n=i;
   int px=x+128+(races?(i-1)%3*58:0),py=y+38+(races?(i-1)/3*30:(i-1)*28);
   addRenderableWidget(new Tile(px,py,races?55:171,races?27:25,n,races?SolText.tr("solrpg.race."+i+".name",Panel.names[i]):SolText.tr("solrpg.diff."+i,WorldRules.names[i]),()->choose(n)));
  }
  accept=addRenderableWidget(new Tile(x+128,y+184,171,22,0,SolText.tr("solrpg.ui.choice_btn","Chọn"),this::commit));
  choose(pick);
 }
 private final class Tile extends Button {
  final int id;
  Tile(int a,int b,int w,int h,int n,String title,Runnable r){
   super(a,b,w,h,Component.literal(title),btn->r.run(),DEFAULT_NARRATION);id=n;
  }
  protected void renderWidget(GuiGraphics g,int mx,int my,float tick){
   int a=getX(),b=getY(),w=getWidth(),h=getHeight();
   boolean yes=id==pick,hover=isHoveredOrFocused()&&active,action=id==0&&active;
   int col=action?GOLD:yes?JADE:hover?GOLD:LINE;
   cut(g,a,b,w,h,col);
   cut(g,a+1,b+1,w-2,h-2,action?(hover?0xffffe6a1:0xffe9b45f):yes?0xff153932:hover?0xff393022:0xff24211f);
   if(id<=0){
    if(action)g.fill(a+3,b+2,a+w-3,b+3,0xffffdc91);
    String label=getMessage().getString();
    g.drawString(font,label,a+(w-font.width(label))/2,b+7,action?0xff34200e:active?PALE:MUTED,!action);
    if(action){gem(g,a+12,b+11,0xff79451d);gem(g,a+w-13,b+11,0xff79451d);}
   }else if(races){
    EclipseHud.glyph(g,a+w/2-3,b+4,yes?JADE:GOLD,marks[id]);
    g.pose().pushPose();g.pose().translate(a+w/2,b+14,0);
    float fit=Math.min(1f,(w-6f)/font.width(getMessage()));
    g.pose().scale(fit,fit,1);
    g.drawCenteredString(font,getMessage(),0,0,yes?JADE:PALE);
    g.pose().popPose();
   }else{
    int tint=colors[id];
    for(int j=0;j<4;j++)g.fill(a+7+j*4,b+16-j*2,a+10+j*4,b+20,j<id?tint:0xff4e4439);
    g.drawString(font,getMessage(),a+24,b+4,yes?JADE:PALE);
    g.drawString(font,SolText.tr("solrpg.ui.choice_hp_dmg","Máu ×%s  Sát thương ×%s",hp[id],damage[id]),a+24,b+14,MUTED);
    if(yes)gem(g,a+w-10,b+7,JADE);
   }
  }
 }
 static void cut(GuiGraphics g,int x,int y,int w,int h,int c){EclipseHud.cut(g,x,y,w,h,c);}
 static void gem(GuiGraphics g,int x,int y,int c){
  g.fill(x-1,y-1,x+2,y+2,c);g.fill(x-2,y,x+3,y+1,c);g.fill(x,y-2,x+1,y+3,c);
 }
 static void ring(GuiGraphics g,int a,int b,int r,int c){
  for(int k=0;k<360;k++){
   double t=k*Math.PI/180;int u=a+(int)Math.round(Math.cos(t)*r),v=b+(int)Math.round(Math.sin(t)*r);
   g.fill(u,v,u+1,v+1,c);
  }
 }
 static void model(GuiGraphics g,int x,int y,int pick,int t,float rotation,boolean hide,float size){
  model(g,x,y,x+14,y+40,x+118,y+159,pick,t,rotation,hide,size);
 }
 static void model(GuiGraphics g,int x,int y,int sx1,int sy1,int sx2,int sy2,int pick,int t,float rotation,boolean hide,float size){
  int cx=x+66;
  var p=Minecraft.getInstance().player;if(p==null)return;
  float body=p.yBodyRot,bodyO=p.yBodyRotO,head=p.yHeadRot,old=p.yHeadRotO,turn=p.getYRot(),turnO=p.yRotO,tilt=p.getXRot(),tiltO=p.xRotO;

  float factor=switch(pick){case 3->.85f;case 5->1+.06f*t;case 7->t==1?1.02f:t==2?1.04f:1.05f;case 9->t==1?1.03f:t==2?1.07f:1.12f;default->1f;};
  // 1.21.1 clips in screen GUI units, before the local menu transform.
  var pose=g.pose().last().pose();
  var lo=pose.transformPosition(new org.joml.Vector3f(sx1,sy1,0));
  var hi=pose.transformPosition(new org.joml.Vector3f(sx2,sy2,0));
  g.enableScissor((int)Math.floor(lo.x),(int)Math.floor(lo.y),(int)Math.ceil(hi.x),(int)Math.ceil(hi.y));
  var armor=p.getInventory().armor;
  var copy=new java.util.ArrayList<>(armor);
  try{
   if(hide)java.util.Collections.fill(armor,net.minecraft.world.item.ItemStack.EMPTY);
   RaceVisualLayer.previewRace=pick;RaceVisualLayer.previewTier=t;
   p.yBodyRot=p.yBodyRotO=p.yHeadRot=p.yHeadRotO=180;p.setYRot(180);p.yRotO=180;p.setXRot(0);p.xRotO=0;
   var q=new org.joml.Quaternionf().rotationZ((float)Math.PI).rotateY((float)Math.toRadians(rotation));
   net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventory(g,cx,y+151,size*factor/p.getScale(),new org.joml.Vector3f(),q,null,p);
   g.flush();
  }finally{
   if(hide)java.util.Collections.copy(armor,copy);
   RaceVisualLayer.previewRace=RaceVisualLayer.previewTier=0;
   p.yBodyRot=body;p.yBodyRotO=bodyO;p.yHeadRot=head;p.yHeadRotO=old;p.setYRot(turn);p.yRotO=turnO;p.setXRot(tilt);p.xRotO=tiltO;g.disableScissor();
  }
 }
 void portrait(GuiGraphics g){
  int cx=x+66,cy=y+103;
  cut(g,x+12,y+38,108,142,LINE);cut(g,x+13,y+39,106,140,INK);
  g.fillGradient(x+15,y+41,x+117,y+177,0xff102427,0xff1c181d);
  for(int k=0;k<36;k++){
   int u=x+18+k*37%96,v=y+45+k*53%114;
   g.fill(u,v,u+1,v+1,k%3==0?0xffb59c60:0xff516a62);
  }
  ring(g,cx,cy,44,0xff514732);ring(g,cx,cy,40,0xff3c5145);
  for(int k=0;k<8;k++)gem(g,cx+(int)Math.round(44*Math.cos(k*Math.PI/4)),cy+(int)Math.round(44*Math.sin(k*Math.PI/4)),k%2==0?GOLD:LINE);
  if(races){
   cut(g,cx-35,y+149,70,8,0xff53402e);cut(g,cx-31,y+148,62,6,0xffab8451);
   cut(g,cx-28,y+148,56,5,0xff292421);
   g.drawCenteredString(font,SolText.tr("solrpg.ui.drag_rotate","↔  Kéo để xoay"),cx,y+165,MUTED);
   model(g,x,y,pick,tier(),rotation,false,46f);
  }else{
   int tint=colors[pick];
   for(int k=0;k<16;k++){
    double angle=Math.PI*k/8;
    int len=k%2==0?37:32;
    for(int r=25;r<=len;r++){
     int u=cx+(int)Math.round(r*Math.cos(angle)),v=cy+(int)Math.round(r*Math.sin(angle));
     g.fill(u,v,u+1,v+1,tint);
    }
   }
   EclipseHud.disc(g,cx,cy,23,GOLD);EclipseHud.disc(g,cx,cy,21,tint);
   EclipseHud.disc(g,cx+4,cy-3,20,0xff13151b);
   g.drawCenteredString(font,new String[]{"","I","II","III","IV"}[pick],cx,cy-4,PALE);
   g.drawCenteredString(font,SolText.tr("solrpg.diff."+pick,WorldRules.names[pick]),cx,y+161,tint);
  }
 }
 public void render(GuiGraphics g,int mx,int my,float tick){
  g.fill(0,0,width,height,0xe30c0b0e);
  g.pose().pushPose();g.pose().translate(left,top,0);g.pose().scale(zoom,zoom,1);
  cut(g,x,y,W,H,INK);cut(g,x+2,y+2,W-4,H-4,LINE);cut(g,x+3,y+3,W-6,H-6,0xff181619);
  cut(g,x+5,y+5,W-10,H-10,0xff59442d);cut(g,x+6,y+6,W-12,H-12,0xff1c1918);
  for(int i:new int[]{x+5,x+W-6})for(int j:new int[]{y+5,y+H-6}){
   gem(g,i,j,GOLD);gem(g,i+(i<x+50?6:-6),j,JADE);gem(g,i,j+(j<y+50?6:-6),JADE);
  }
  g.drawString(font,"THRONE OF SOL",x+14,y+16,GOLD);
  String title=races?SolText.tr("solrpg.ui.choice_race","KHẾ ƯỚC CỬU TỘC").toUpperCase(java.util.Locale.ROOT):SolText.tr("solrpg.ui.choice_difficulty","ĐỘ KHÓ THẾ GIỚI").toUpperCase(java.util.Locale.ROOT);
  g.drawString(font,title,x+128,y+16,PALE);
  g.drawString(font,races?"02 / 02":"01 / 02",x+258,y+16,JADE);
  g.fill(x+13,y+30,x+299,y+31,LINE);gem(g,x+123,y+30,GOLD);
  portrait(g);
  if(races){
   int t=tier();
   g.drawString(font,SolText.tr("solrpg.race."+pick+".t"+t+".title",Panel.tierTitles[pick][t-1]),x+128,y+130,GOLD);
   String info=SolText.tr("solrpg.race."+pick+".t"+t+".trait",Panel.tierTraits[pick][t-1]).replace("Scale ","Cỡ ").replace("Hồi Hồi lực","Hồi lực");
   g.drawWordWrap(font,Component.literal(info),x+128,y+143,171,PALE);
   g.drawString(font,confirming?SolText.tr("solrpg.ui.choice_no_undo","Không thể đổi sau khi chọn!"):SolText.tr("solrpg.ui.choice_once_char","Chọn một lần cho nhân vật."),x+128,y+172,MUTED);
  }else{
   g.drawString(font,SolText.tr("solrpg.diff."+pick+".hint",hints[pick]),x+128,y+153,PALE);
   g.drawString(font,SolText.tr("solrpg.ui.choice_once_world","Chọn một lần cho cả thế giới."),x+128,y+169,GOLD);
   g.drawCenteredString(font,SolText.tr("solrpg.ui.choice_pick_diff","Chọn độ khó"),x+66,y+191,MUTED);
  }
  for(var w:children())if(w instanceof Button b)b.render(g,ux(mx),uy(my),tick);
  g.pose().popPose();
 }
 public boolean mouseClicked(double a,double b,int button){
  double ua=ux(a),ub=uy(b);
  if(races&&button==0&&ua>x+12&&ua<x+120&&ub>y+38&&ub<y+180){dragging=true;return true;}
  return super.mouseClicked(ua,ub,button);
 }
 public boolean mouseDragged(double a,double b,int button,double dx,double dy){
  if(dragging){rotation+=dx*2;return true;}return super.mouseDragged(a,b,button,dx,dy);
 }
 public boolean mouseReleased(double a,double b,int button){dragging=false;return super.mouseReleased(a,b,button);}
 public boolean shouldCloseOnEsc(){return original!=0;}
 public void onClose(){if(original>0)minecraft.setScreen(new Panel(1));else super.onClose();}
 public boolean isPauseScreen(){return false;}
}
