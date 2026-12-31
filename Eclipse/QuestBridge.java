package sol;

import java.util.*;
import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.*;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ScreenEvent;

final class QuestBridge {
    static final long BASE=0x6200000000000001L;
    static boolean original;
    static String key;
    static final LinkedHashSet<Long> pinned=new LinkedHashSet<>();
    static void open(ScreenEvent.Opening e){
        if(original||!(e.getNewScreen() instanceof IScreenWrapper w)||!(w.getGui() instanceof QuestScreen q)||q.isViewingQuest())return;
        var file=ClientQuestFile.INSTANCE;
        if(file==null||file.selfTeamData==null||file.getChapter(BASE)==null||Minecraft.getInstance().player==null)return;
        load();
        e.setNewScreen(new QuestHub(file,e.getNewScreen()));
    }
    static void load(){
        var m=Minecraft.getInstance();
        String world=m.getCurrentServer()!=null?m.getCurrentServer().ip:m.getSingleplayerServer()!=null?
            m.getSingleplayerServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toString():"local";
        String k="pins."+m.player.getUUID()+"."+Integer.toHexString(world.hashCode());
        if(k.equals(key))return;
        key=k;pinned.clear();
        for(String id:QuestOverlay.prefs.getProperty(key,"").split(",")){
            try{if(pinned.size()<3)pinned.add(Long.parseLong(id));}catch(NumberFormatException ignored){}
        }
    }
    static void save(){
        QuestOverlay.prefs.setProperty(key,String.join(",",pinned.stream().map(Object::toString).toList()));
        QuestOverlay.save();
    }
    static void toggle(Quest q){
        if(!pinned.remove(q.id))pinned.add(q.id);
        save();
    }
    static void pins(List<QuestOverlay.Row> rows,int count){
        var f=ClientQuestFile.INSTANCE;
        if(f==null||f.selfTeamData==null)return;
        load();
        var data=f.selfTeamData;
        boolean changed=false;
        for(var it=pinned.iterator();it.hasNext();){
            Quest q=f.getQuest(it.next());
            if(q==null||!q.isVisible(data))continue;
            if(data.isCompleted(q)){it.remove();changed=true;continue;}
            if(count++>=QuestOverlay.opt(5))continue;
            rows.add(new QuestOverlay.Row("◇ "+q.getTitle().getString(),Choice.JADE));
            for(var task:q.getTasks())if(!data.isCompleted(task)){
                rows.add(new QuestOverlay.Row(data.getProgress(task)+"/"+task.getMaxProgress()+" "+task.getTitle().getString(),Choice.PALE));break;
            }
        }
        if(changed)save();
    }
}
