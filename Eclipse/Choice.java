package sol;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
class Choice extends Screen {
 static boolean pending;
 static int selected=-1;
 static String[] hp,damage;
 boolean details;
 Choice(){super(Component.literal("Khế ước thế giới"));}
 static void receive(String data){
  var m=Minecraft.getInstance();
  String[] f=data.substring(1).split(";");
  int id=Integer.parseInt(f[0]);
  boolean host=Boolean.parseBoolean(f[1]);
  hp=numbers(f[3]);damage=numbers(f[4]);
  if(id==0&&host)pending=true;
  if(id>0){pending=false;if(m.screen instanceof Choice)m.setScreen(null);}
  if(m.player!=null&&(id!=selected||id==0&&!host))m.player.displayClientMessage(Component.literal(id==0?"Đợi chủ thế giới chọn độ khó • /astra":"Độ khó • "+WorldRules.names[id]),false);
  selected=id;
 }
 static String[] numbers(String s){
  return java.util.Arrays.stream(s.substring(1,s.length()-1).split(", "))
   .map(v->String.format(java.util.Locale.ROOT,"%.2f",Double.parseDouble(v)).replace('.',',')).toArray(String[]::new);
 }
 protected void init(){
  for(int i=1;i<=4;i++){
   int n=i;
   String s=WorldRules.names[i]+(details?"    HP ×"+hp[i]+"    DMG ×"+damage[i]:"");
   addRenderableWidget(Button.builder(Component.literal(s),b->minecraft.player.connection.sendCommand("astra "+n)).bounds(width/2-123,height/2-51+(i-1)*23,246,20).build());
  }
  addRenderableWidget(Button.builder(Component.literal(details?"Ẩn hệ số":"Xem hệ số máu và sát thương"),b->{details=!details;rebuildWidgets();}).bounds(width/2-123,height/2+46,246,20).build());
 }
 public void render(GuiGraphics g,int mx,int my,float t){
  g.fill(0,0,width,height,0xdd10181d);
  super.render(g,mx,my,t);
  g.drawCenteredString(font,"THÁI DƯƠNG   •   ĐỘ KHÓ THẾ GIỚI",width/2,height/2-84,0xffffcd72);
  g.drawCenteredString(font,"Chọn một lần cho mọi người trong thế giới này",width/2,height/2-67,-1);
  g.drawCenteredString(font,"Esc đóng bảng   •   /astra mở lại",width/2,height/2+76,0xffe1d6ba);
 }
 public boolean isPauseScreen(){return false;}
}

