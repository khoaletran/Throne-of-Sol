package tdtest;import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.minecraft.client.Minecraft;
import java.nio.file.*;
@Mod("tdprobe")
public class Probe {
 int delay=0;
 java.util.Queue<String> queue=new java.util.LinkedList<>();
 public Probe(){NeoForge.EVENT_BUS.addListener(this::tick);}
 public void tick(ClientTickEvent.Post event){
 var m=Minecraft.getInstance();
 if(m.getWindow()!=null && org.lwjgl.glfw.GLFW.glfwGetWindowAttrib(m.getWindow().getWindow(),org.lwjgl.glfw.GLFW.GLFW_VISIBLE)!=0)org.lwjgl.glfw.GLFW.glfwHideWindow(m.getWindow().getWindow()); if(delay-->0)return;
 delay=6;
 try{
 var path=Path.of("probe.txt");
 if(Files.exists(path)){queue.addAll(Files.readAllLines(path));Files.delete(path);}
 String s=queue.peek();
 if(s==null)return;
 if(s.equals("stop")){queue.remove();m.stop();return;}
 if(m.player==null||!m.hasSingleplayerServer())return;
 queue.remove();
 System.out.println("PROBE "+s+" "+m.player.position()+" "+m.screen);
 if(s.startsWith("wait "))delay=Integer.parseInt(s.substring(5));
 else if(s.equals("click")){for(var e:m.level.entitiesForRendering()) if(e instanceof net.minecraft.world.entity.Interaction && e.distanceTo(m.player)<3){System.out.println("CLICK "+e.position());m.gameMode.interact(m.player,e,net.minecraft.world.InteractionHand.MAIN_HAND);}}
 else if(s.equals("claim"))dev.architectury.networking.NetworkManager.sendToServer(new dev.ftb.mods.ftbquests.net.ClaimAllRewardsMessage(false));
 else if(s.equals("respawn"))m.player.respawn();
 else if(s.startsWith("slot "))m.player.getInventory().selected=Integer.parseInt(s.substring(5));
 else if(s.equals("drop"))m.player.drop(true);
 else if(s.equals("use"))m.gameMode.useItem(m.player,net.minecraft.world.InteractionHand.MAIN_HAND);
 else if(s.equals("shot"))net.minecraft.client.Screenshot.grab(m.gameDirectory,m.getMainRenderTarget(),c->{});
 else if(s.equals("close"))m.player.closeContainer();
 else m.player.connection.sendCommand(s);
 }catch(Exception e){e.printStackTrace();}
 }
}





