package sol;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import static sol.Conquest.persistent;

/** The saved Y is also the version marker. Older two-wing shrines never route through this class. */
final class ShrineTrials {
    static final int[][][] controls={
        {{-15,1,-6},{15,1,-6},{0,3,0}},
        {{-19,2,8},{0,2,-20},{19,2,8}},
        {{-22,4,6},{20,6,-10},{0,1,-15}},
        {{-24,4,-10},{24,4,10}},
        {{-24,1,-14},{24,1,-14}},
        {{-26,1,0},{-5,1,0},{26,1,0},{5,1,0}},
        {{-25,1,-12},{0,1,-15},{25,1,12},{0,1,15}},
        {{-28,1,-14},{23,1,17},{0,1,-26}}
    };
    static void install(){
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e)->{
            if(e.getHand()==InteractionHand.MAIN_HAND && e.getEntity() instanceof ServerPlayer p && use(p,e.getPos(),false)){
                e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.LeftClickBlock e)->{
            if(e.getAction()==PlayerInteractEvent.LeftClickBlock.Action.START && e.getEntity() instanceof ServerPlayer p && use(p,e.getPos(),true))e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e)->{
            if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%10!=0||!Sites.enabled(p.server)
                    ||p.level().dimension()!=Level.OVERWORLD||!Sol.ready(p))return;
            int stage=Sol.score(p,"td").get();
            if(stage!=23&&stage!=33&&stage!=43)return;
            int i=stage/10;
            var c=Sites.anchor(i);
            if(c==null||p.getTags().contains("sol_clear"+i)||!p.blockPosition().closerThan(c,50))return;
            var data=persistent(p);
            if(i==2&&BossRites.bits(p,2)==3&&data.getInt("solPuzzle2")==7&&remaining(p)==0)finish(p,2);
            if(i==3&&BossRites.bits(p,3)==3&&data.getLong("solCircuit")>0){
                long ticks=data.getLong("solCircuit")-p.level().getGameTime();
                if(ticks<=0){data.remove("solCircuit");data.remove("solPuzzle3");say(p,"Hết giờ. Nối lại trụ 1.");}
                else if(data.getInt("solPuzzle3")==2 && p.blockPosition().closerThan(c.above(4),3))finish(p,3);
                else say(p,(data.getInt("solPuzzle3")==2?"Về tâm":"Sang trụ 2")+" • "+((ticks+19)/20)+" giây");
                for(int side:new int[]{-1,1})for(int k=0;k<15;k++)
                    p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,c.getX()+.5+side*(14-k),c.getY()+6+k*1.5,c.getZ()+.5+side*(6-k*.4),2,.15,.2,.15,.01);
            }
            if(i==4)for(int j=0;j<2;j++){
                int direction=angle(data.getInt("solPuzzle4"),j);
                double a=direction*Math.PI/2;
                for(int k=1;k<12;k++)p.serverLevel().sendParticles(p, j==0?ParticleTypes.END_ROD:ParticleTypes.FLAME,false,
                        c.getX()+.5+k*Math.cos(a),c.getY()+1.6+j*.65,c.getZ()+.5+k*Math.sin(a),1,0,0,0,0);
            }
        });
    }
    static int angle(int v,int ring){return (((v>>(ring*2))&3)+ring+2)%4;}
    static void say(ServerPlayer p,String s){p.displayClientMessage(Component.literal("§6"+s),true);}
    static void finish(ServerPlayer p,int i){
        for(var q:BossRites.party(p,i))q.addTag("sol_clear"+i);
        say(p,"Đã giải ấn • Gõ trụ giữa sân để gọi kẻ gác.");
        p.serverLevel().playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,
                net.minecraft.sounds.SoundSource.PLAYERS,1,1);
    }
    // Count actual living raiders. Recover a missing squad member if a chunk unloads.
    static int remaining(ServerPlayer p){
        var l=p.serverLevel();var data=persistent(p);int n=0;
        for(int j=0;j<9;j++){
            String id="solRaider"+j;
            if(!data.hasUUID(id))continue;
            var u=l.getEntity(data.getUUID(id));
            if(u instanceof Mob m && m.isAlive()){
                n++;
                if(m.distanceToSqr(p)>28*28)m.teleportTo(p.getX()+1,p.getY(),p.getZ());
            }else if(u==null){
                // A confirmed death clears the UUID in the death event. Retry the flag on despawn.
                data.putInt("solPuzzle2",data.getInt("solPuzzle2")&~(1<<(j/3)));
                data.remove(id);n++;
            }else data.remove(id);
        }
        return n;
    }
    static void fallen(net.minecraft.world.entity.LivingEntity mob,ServerLevel level){
        if(!mob.getTags().contains("sol_raider"))return;
        var d=persistent(mob);
        if(!d.hasUUID("solOwner"))return;
        var p=level.getServer().getPlayerList().getPlayer(d.getUUID("solOwner"));
        if(p==null)return;
        String id="solRaider"+d.getInt("slot");
        if(persistent(p).hasUUID(id)&&persistent(p).getUUID(id).equals(mob.getUUID()))persistent(p).remove(id);
    }
    static boolean use(ServerPlayer p,BlockPos pos,boolean strike){
        if(p.isSpectator()||!p.isAlive()||p.level().dimension()!=Level.OVERWORLD||!Sol.ready(p)
                ||!Sites.enabled(p.server)||p.distanceToSqr(pos.getCenter())>49)return false;
        int stage=Sol.score(p,"td").get(),i=Sites.chapter(stage);
        if(i<0||stage%10!=3||p.getTags().contains("sol_clear"+i))return false;
        BlockPos c=Sites.anchor(i);
        if(c==null)return false;
        var l=p.serverLevel();
        for(int j=0;j<controls[i].length;j++){
            int[] q=controls[i][j];
            if(!c.offset(q[0],q[1],q[2]).equals(pos))continue;
            if(i==7&&!strike){say(p,"Nhìn chiều nhựa chảy trước khi chém.");return true;}
            if(strike&&i!=7&&!(i==0&&j==2))return false;
            var data=persistent(p);String key="solPuzzle"+i;
            long now=l.getGameTime();
            if(data.getLong("solNextTouch")>now&&data.getLong("solNextTouch")<=now+5)return true;
            data.putLong("solNextTouch",now+5);
            int v=data.getInt(key),bit=1<<j;
            int clues=BossRites.bits(p,i);
            if(Integer.bitCount(clues)<BossRites.clues[i].length){
                say(p,"Cúi để đọc các dấu khắc trong điện • "+Integer.bitCount(clues)+"/"+BossRites.clues[i].length);
                return true;
            }
            boolean done=false;
            switch(i){
                case 0->{
                    if(j==2){
                        if(data.getInt("mould")!=2){say(p,"Khuôn đang giữ không khớp hai khía chuông.");return true;}
                        if(v!=3){say(p,"Nhóm cả hai lò trước khi gõ chuông.");return true;}
                        l.playSound(null,pos,net.minecraft.sounds.SoundEvents.BELL_BLOCK,net.minecraft.sounds.SoundSource.BLOCKS,1,1);
                        done=true;
                    }else{
                        l.setBlockAndUpdate(pos,Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT,true));
                        v|=bit;say(p,v==3?"Gõ chuông đồng treo trên trụ.":"Đã nhóm một lò.");
                    }
                }
                case 1->{
                    if(j!=new int[]{1,0,2}[Math.floorMod(v,3)]){
                        v=0;l.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY()+1,p.getZ(),35,.5,.5,.5,.14);
                        var push=p.position().subtract(pos.getCenter()).normalize();
                        p.push(push.x*.8,.32,push.z*.8);p.hurtMarked=true;say(p,"Khí độc chảy ngược. Xem vệt muội đen.");
                    }else{done=++v==3;say(p,"Luồng khí đã đổi chiều.");}
                }
                case 2->{
                    if((v&bit)!=0){say(p,"Cờ đã kéo. Hạ lính phục kích còn lại.");return true;}
                    int expected=(v&2)==0?1:(v&1)==0?0:2;
                    if(j!=expected){say(p,"Quân kỳ chưa đúng lệnh rút lui. Sói ở chòi cao.");return true;}
                    int count=0;
                    for(int k=0;k<3;k++){
                        int slot=j*3+k;
                        if(data.hasUUID("solRaider"+slot)){count++;continue;}
                        Mob mob=Conquest.summon(l,pos.offset(k-1,0,2),Conquest.ground[2],p,k==0?1:0);
                        if(mob==null)continue;
                        mob.addTag("sol_raider");persistent(mob).putUUID("solOwner",p.getUUID());
                        persistent(mob).putInt("slot",slot);data.putUUID("solRaider"+slot,mob.getUUID());count++;
                    }
                    if(count==3){
                        l.setBlockAndUpdate(pos.above(3),Blocks.RED_WOOL.defaultBlockState());v|=bit;
                        say(p,"Cờ "+Integer.bitCount(v)+"/3 • Phá vòng vây!");
                    }
                }
                case 3->{
                    if(j==0){data.putLong("solCircuit",now+500);v=1;}
                    else if(v==1&&data.getLong("solCircuit")>now)v=2;
                    else say(p,"Chạm trụ 1 ở phía tây trước.");
                }
                case 4->{
                    int shift=j*2;
                    v=(v&~(3<<shift))|((((v>>shift)+1)&3)<<shift);
                    String[] dir={"Đông","Nam","Tây","Bắc"};
                    say(p,"Ngoài • "+dir[angle(v,0)]+"   Trong • "+dir[angle(v,1)]+"   Đối chiếu lịch");
                    done=angle(v,0)==1&&angle(v,1)==2;
                }
                case 5->{
                    if(j==v){
                        if(j%2==1)l.setBlockAndUpdate(pos,j==1?Blocks.SOUL_LANTERN.defaultBlockState():Blocks.LANTERN.defaultBlockState());
                        done=++v==4;
                    }
                    if(!done)say(p,"Lời nguyện • "+v+"/4");
                }
                case 6->{
                    int x=j==0||j==1?-5:5,z=j<2?-5:5;
                    // Independent streams empty into a stone-lined basin below the rim.
                    v^=bit;
                    if((v&bit)!=0&&l.isEmptyBlock(c.offset(x,6,z)))l.setBlockAndUpdate(c.offset(x,6,z),Blocks.WATER.defaultBlockState());
                    else if((v&bit)==0&&l.getBlockState(c.offset(x,6,z)).is(Blocks.WATER))l.removeBlock(c.offset(x,6,z),false);
                    l.setBlockAndUpdate(c.offset(x,-5,z),Blocks.SEA_LANTERN.defaultBlockState());
                    l.setBlockAndUpdate(pos.below(),Blocks.SEA_LANTERN.defaultBlockState());
                    int tide=(v&1)*2+((v>>1)&1)*3+((v>>2)&1)*4+((v>>3)&1)*8;
                    say(p,"Vạch triều • "+tide);done=tide==14;
                }
                case 7->{
                    v|=bit;
                    l.setBlockAndUpdate(pos,Blocks.ROOTED_DIRT.defaultBlockState());
                    l.sendParticles(ParticleTypes.HAPPY_VILLAGER,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,32,.5,.5,.5,.05);
                    say(p,"Lõi đã phá "+Integer.bitCount(v)+"/3");
                    done=v==7;
                    if(done)for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)for(int h=1;h<=5;h++){
                        var b=c.offset(x,h,z);
                        if(l.getBlockState(b).is(Blocks.DARK_OAK_WOOD))l.removeBlock(b,false);
                    }
                }
            }
            data.putInt(key,v);
            if(done)finish(p,i);
            return true;
        }
        return false;
    }
}
