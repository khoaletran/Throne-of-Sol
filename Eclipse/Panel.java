package sol;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public class Panel extends Screen {
 static int[] state;
 static final String[] names={"Chưa có tộc","Người","Điểu tộc","Người Lùn","Tộc Băng","Thạch tộc","Triều tộc"};
 static final String[] traits={"6 tộc   •   mỗi tộc 1/6","20 HP  •  tốc độ và tầm với chuẩn","16 HP  •  nhanh hơn 5%  •  rơi chậm","Đào nhanh dưới Y56  •  tầm với −1","Kháng lạnh  •  lửa gây thêm sát thương","Giáp +3  •  kháng hất +30%  •  chậm 9%","Bơi nhanh  •  trên cạn chậm 5%"};
 static KeyMapping key;
 static long until;
 static boolean compact;
 static final int GOLD=0xffffcf78,INK=0xee10121e;
 int tab,x,y,inspect;
 boolean confirm;
 static boolean returning;
 static final String[] boosts={"","+2 HP","+2% tốc chạy","+0.5 công","+1 giáp","+5% kháng hất","+0.01 tốc độ khi ngâm nước"};
 Panel(int tab){super(Component.literal("Thái Dương"));this.tab=tab;}
 static void install(IEventBus bus){
  bus.addListener((RegisterKeyMappingsEvent e)->{key=new KeyMapping("Bảng nhân vật",75,"Thái Dương");e.register(key);});
  NeoForge.EVENT_BUS.addListener(Panel::client);
  NeoForge.EVENT_BUS.addListener(Panel::hide);
  NeoForge.EVENT_BUS.addListener(Panel::hud);
 }
 static void accept(String data){
  int[] next=Arrays.stream(data.substring(1,data.length()-1).split(", ")).mapToInt(Integer::parseInt).toArray();
  if(state!=null&&state[2]!=next[2])until=System.currentTimeMillis()+1150;
  state=next;
  var m=Minecraft.getInstance();
  if(m.screen instanceof Panel p)p.rebuildWidgets();
 }
 static void client(ClientTickEvent.Post e){
  var m=Minecraft.getInstance();
  if(m.player==null){state=null;until=0;returning=false;return;}
  if(state==null||!m.player.isAlive())return;
  if(returning&&m.screen==null){returning=false;m.setScreen(new Panel(0));return;}
  if(m.screen==null&&(state[1]==0||key.consumeClick()))m.setScreen(new Panel(state[1]==0?-1:0));
  if(m.screen instanceof Panel p&&p.tab==-1&&p.children().isEmpty()&&System.currentTimeMillis()>=until)p.rebuildWidgets();
 }
 static void hide(RenderGuiLayerEvent.Pre e){
  if(state!=null&&(e.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)||e.getName().equals(VanillaGuiLayers.FOOD_LEVEL)||e.getName().equals(VanillaGuiLayers.ARMOR_LEVEL)))e.setCanceled(true);
 }
 static void bar(GuiGraphics g,int y,int w,float n,float max,int color,String title){
  g.fill(9,y,9+w,y+11,0xff21212b);
  g.fill(9,y,9+(int)(w*Math.clamp(n/Math.max(max,1),0,1)),y+11,color);
  g.drawString(Minecraft.getInstance().font,title,12,y+2,0xffffffff);
 }
 static void hud(RenderGuiEvent.Post e){
  var m=Minecraft.getInstance();var p=m.player;
  if(p==null||state==null||state[1]==0||m.options.hideGui||p.isSpectator()||m.screen instanceof Panel)return;
  var g=e.getGuiGraphics();
  var patch=EpicFightCapabilities.getEntityPatch(p,PlayerPatch.class);
  g.pose().pushPose();
  if(compact||g.guiWidth()<430)g.pose().scale(.78f,.78f,1);
  g.fill(5,5,136,76,INK);g.fill(5,5,7,76,GOLD);
  g.drawString(m.font,"CẤP "+state[4]+"   "+names[state[1]],10,9,GOLD);
  bar(g,20,114,p.getHealth(),p.getMaxHealth(),0xffa33146,"HP "+(int)Math.ceil(p.getHealth())+"/"+(int)p.getMaxHealth()+(p.getAbsorptionAmount()>0?" +"+(int)p.getAbsorptionAmount():""));
  if(patch!=null)bar(g,33,114,patch.getStamina(),patch.getMaxStamina(),0xff157568,"THỂ LỰC "+(int)patch.getStamina()+"/"+(int)patch.getMaxStamina());
  g.drawString(m.font,"Giáp "+p.getArmorValue()+"   Ăn "+p.getFoodData().getFoodLevel()+"/20",10,48,0xffead8b8);
  bar(g,60,120,state[19],50+4*state[18],0xff2957aa,"Mana "+state[19]+"/"+(50+4*state[18]));
  g.pose().popPose();
 }
 void press(int k){minecraft.player.connection.sendCommand("trigger choice set "+((state[12]+1)*100+k));}
 void button(int u,int v,int w,String s,Runnable r){addRenderableWidget(Button.builder(Component.literal(s),b->r.run()).bounds(x+u,y+v,w,18).build());}
 protected void init(){
  x=(width-292)/2;y=(height-188)/2;
  if(state==null)return;
  if(tab<0){
   if(System.currentTimeMillis()<until)return;
   if(state[1]!=0)button(70,148,152,"Vào Tu viện",this::onClose);
   else{
    button(20,148,120,state[2]==0?"Quay tộc":"Quay lại",()->press(1));
    if(state[3]>0)button(152,148,120,"Giữ tộc",()->press(2));
   }
   return;
  }
  for(int i=0;i<4;i++){int j=i;button(6+70*i,26,69,new String[]{"Chỉ số","Chủng tộc","Passive","Awakening"}[i],()->{
   if(j==3){returning=true;minecraft.setScreen(new com.awakenedmod.awakened.client.screen.CharacterScreen());}
   else{tab=j;confirm=false;inspect=0;rebuildWidgets();}
  });}
  if(tab==0){
   for(int i=0;i<4;i++){int j=i;if(state[5]>0&&state[i==3?18:7+i]<Sol.caps[i])button(243,66+i*21,32,"+",()->press(10+j));}
   button(12,157,76,"Cỡ HUD",()->compact=!compact);
   button(94,157,185,state[29]>0?"Hồi chiêu "+(state[29]+3)/4+"s":"Hồi 5 HP / 20 Mana",()->press(50));
  }else if(tab==1){
   for(int i=1;i<=6;i++){int j=i;button(8+(i-1)*46,48,44,""+i,()->{inspect=j;confirm=false;rebuildWidgets();});}
   if(state[20]==0&&inspect==0){
    if(state[2]<3)button(8,159,139,confirm?"Thay tộc hiện tại?":"Quay lại • "+(3-state[2])+" lượt",()->{if(confirm){press(40);confirm=false;}else confirm=true;rebuildWidgets();});
    if(state[21]>=2&&state[21+state[1]]<5)button(151,159,132,"Nâng • 2 tinh chất",()->press(41));
   }else if(inspect>0)button(74,159,144,"Về tộc đang dùng",()->{inspect=0;rebuildWidgets();});
  }else if(tab==2&&state[20]==0){
   for(int i=0;i<2;i++){
    int j=i,n=state[i==0?15:17],y0=86+i*56;
    if(n<5&&state[6]>0)button(8,y0,34,"+",()->press(20+j));
    if(n>0)for(int a=0;a<2;a++){int b=a;
     button(45+119*a,y0,117,(state[i==0?10:14]==a+1?"• ":"")+new String[]{"Hồi Mạch","Phản Kích","Điều Tức","Lướt Gió"}[i*2+a],()->press(30+2*j+b));
    }
   }
  }
 }
 void label(GuiGraphics g,int h,String s,int c){g.drawCenteredString(font,s,x+146,y+h,c);}
 public void render(GuiGraphics g,int mx,int my,float t){
  if(state==null)return;
  g.fill(0,0,width,height,0x99060813);g.fill(x,y,x+292,y+188,GOLD);g.fill(x+1,y+1,x+291,y+187,0xff141623);
  label(g,10,tab==-1?"✦   KHẾ ƯỚC TINH TÚ   ✦":"HỒ SƠ TRO TÀN     /     CẤP "+state[4],GOLD);
  if(tab<0){
   int r=System.currentTimeMillis()<until?1+(int)(System.currentTimeMillis()/90%6):state[3];
   label(g,36,"Lượt đã dùng   "+state[2]+" / 3    •    Tỉ lệ đều 1/6",0xffccbcaa);
   label(g,66,names[r],GOLD);label(g,89,traits[r],-1);
   label(g,118,state[1]>0?"Đã chốt  •  K mở bảng nhân vật":"Quay lại thay kết quả cũ. Lượt 3 tự chốt.",0xffb9bfdb);
  }else if(tab==0){
   label(g,51,"Điểm "+state[5]+"  •  +3 mỗi cấp  •  Mana tối đa "+(50+4*state[18]),GOLD);
   for(int i=0;i<4;i++)g.drawString(font,new String[]{"Sinh lực   +1 HP","Sức mạnh   +0.25 công","Giáp   +0.5 giáp","Trí lực   +4 Mana"}[i]+"      "+state[i==3?18:7+i]+" / "+Sol.caps[i],x+16,y+71+i*21,-1);
  }else if(tab==1){
   int r=inspect==0?state[1]:inspect,l=Math.max(1,state[21+r]);
   label(g,72,names[r]+"   •   Cấp "+l+(inspect==0?"   /   Đang dùng":"   /   Tra cứu"),GOLD);
   label(g,87,traits[r],-1);
   label(g,102,"Người  •  20 HP / 0 giáp / tầm 4.5",0xffbbc0dd);
   label(g,117,l==5?"Đã tối đa":"Cấp sau  "+boosts[r]+"  /  2 tinh chất",GOLD);
   label(g,132,"Tinh chất "+state[21]+"   •   "+(state[2]>=3?"Đã dùng hết 3 lượt":"Còn "+(3-state[2])+" lượt"),-1);
   if(state[20]>0)label(g,146,"Đang giao tranh",GOLD);
  }else{
   label(g,49,"Đột phá "+state[6]+"   •   1 điểm mỗi 5 cấp",GOLD);
   for(int i=0;i<2;i++){
    int n=state[i==0?15:17],cd=state[i==0?31:30],next=Math.min(5,n+1);
    label(g,62+i*56,(i==0?"Parry chuẩn":"Né chuẩn")+"  "+n+"/5   •   Hồi "+(cd+3)/4+"/3s",GOLD);
    label(g,74+i*56,i==0?"HP "+n*6/10.0+" → "+next*6/10.0+"   /   Công "+n*2+" → "+next*2:"Thể lực "+n+" → "+next+"   /   Tốc "+(n+1)+" → "+(next+1)+"s",-1);
   }
   label(g,169,state[20]>0?"Đang giao tranh • khóa đổi":"Dấu • là hiệu ứng đang lắp",GOLD);
  }
  for(var w:children())if(w instanceof Button b)b.render(g,mx,my,t);
 }
 public boolean isPauseScreen(){return false;}
 public boolean shouldCloseOnEsc(){return tab>=0||state[1]>0;}
 public boolean keyPressed(int k,int s,int m){if(tab>=0&&key.matches(k,s)){onClose();return true;}return super.keyPressed(k,s,m);}
}

