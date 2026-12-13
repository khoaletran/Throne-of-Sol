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
 if(m.getWindow()!=null && org.lwjgl.glfw.GLFW.glfwGetWindowAttrib(m.getWindow().getWindow(),org.lwjgl.glfw.GLFW.GLFW_VISIBLE)!=0)org.lwjgl.glfw.GLFW.glfwHideWindow(m.getWindow().getWindow()); if(m.getWindow().getWidth()<320 && m.player!=null)m.getWindow().setWindowed(1280,720);if(m.player!=null && m.getMainRenderTarget().width<320){m.getWindow().setWidth(1280);m.getWindow().setHeight(720);m.resizeDisplay();}if(delay-->0)return;
 delay=3;
 try{
 var path=Path.of("probe.txt");
 if(Files.exists(path)){var commands=Files.readAllLines(path);if(commands.contains("stopnow")){queue.clear();queue.add("stop");}else queue.addAll(commands);Files.delete(path);}
 String s=queue.peek();
 if(s==null)return;
 if(s.equals("stop")){queue.remove();m.stop();return;}
 if(m.player==null||!m.hasSingleplayerServer())return;
 queue.remove();
 System.out.println("PROBE "+s+" "+m.player.position()+" "+m.screen);
 if(s.startsWith("wait "))delay=Integer.parseInt(s.substring(5));
 else if(s.startsWith("btn ")){ if(m.screen!=null)for(var c:m.screen.children())if(c instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().equals(s.substring(4))){b.onPress();break;}}
 else if(s.equals("dismiss"))m.setScreen(null);
 else if(s.equals("panel")){for(var k:m.options.keyMappings)if(k.getName().equals("Bảng nhân vật"))net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(75));}
 else if(s.equals("clean")){m.gui.getChat().clearMessages(false);m.options.hideGui=true;} else if(s.equals("show"))m.options.hideGui=false; else if(s.equals("low")){var pp=yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(m.player,yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);pp.setStamina(1); net.minecraft.client.Screenshot.grab(m.gameDirectory,m.getMainRenderTarget(),c->{});}
 else if(s.equals("bag"))m.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(m.player));
 else if(s.equals("check")){var server=m.getSingleplayerServer();server.execute(()->{var p=server.getPlayerList().getPlayers().get(0); var pos=p.blockPosition().below();var e=new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(p.level(),pos,p.level().getBlockState(pos),p);System.out.println("BLOCKCHECK "+pos+" "+p.isCreative()+" "+NeoForge.EVENT_BUS.post(e).isCanceled());});}
 else if(s.equals("tired")){var server=m.getSingleplayerServer();server.execute(()->{var p=server.getPlayerList().getPlayers().get(0);var pp=yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(p,yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);pp.setStamina(1);pp.setStaminaRegenAwaitTicks(50);});}
 else if(s.equals("dig"))m.gameMode.startDestroyBlock(m.player.blockPosition().below(),net.minecraft.core.Direction.UP);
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









