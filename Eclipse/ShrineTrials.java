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
            if(stage%10!=3||stage>=80)return;
            int i=stage/10;
            var c=Sites.anchor(i);
            if(c==null||p.getTags().contains("sol_clear"+i)||!p.blockPosition().closerThan(c,55))return;
            var data=persistent(p);
            int pv=data.getInt("solPuzzle"+i);
            long timer=0;
            if(i==3&&data.getLong("solCircuit")>0)timer=Math.max(0,data.getLong("solCircuit")-p.level().getGameTime());
            if(i==4){
                BossCombat.send(p,"@puzzle|",new BossArt.PuzzleState(4,c.getX()+.5,c.getY(),c.getZ()+.5,angle(pv,0),angle(pv,1),0,0,true));
            }else if(i==6){
                int tide=(pv&1)*2+((pv>>1)&1)*3+((pv>>2)&1)*4+((pv>>3)&1)*8;
                BossCombat.send(p,"@puzzle|",new BossArt.PuzzleState(6,c.getX()+.5,c.getY(),c.getZ()+.5,tide,0,14,0,true));
            }else if(i==0||i==1||i==3){
                BossCombat.send(p,"@puzzle|",new BossArt.PuzzleState(i,c.getX()+.5,c.getY(),c.getZ()+.5,pv,0,0,timer,true));
            }
            if(stage!=23&&stage!=33&&stage!=43&&stage!=63&&stage!=73)return;
            if(i==2&&BossRites.bits(p,2)==3&&data.getInt("solPuzzle2")==7&&remaining(p)==0)finish(p,2);
            if((i==4||i==6)&&data.getBoolean("solWaveReady"+i)){
                var members=BossRites.party(p,i);
                int rem=BossMinions.remainingTrial(p,"solSw"+i);
                if(rem>0){
                    if(p.tickCount%20==0)sayTr(p,"solrpg.trial.guards_left",rem);
                }else if(rem==0){
                    for(var mate:members)persistent(mate).remove("solWaveReady"+i);
                    BossMinions.clearTrialWave(members,"solSw"+i);
                    finish(p,i);
                }else{
                    BossMinions.clearTrialWave(members,"solSw"+i);
                    for(var mate:members)persistent(mate).remove("solWaveReady"+i);
                    sayTr(p,"solrpg.trial.guards_reset");
                }
            }
            if(i==7&&data.getInt("solPuzzle7")==7){
                var members=BossRites.party(p,7);
                int rem=BossMinions.remainingTrial(p,"solRootW");
                if(rem>0){
                    if(p.tickCount%20==0)sayTr(p,"solrpg.trial.guards_left",rem);
                }else if(rem==0){
                    for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)for(int h=1;h<=5;h++){
                        var b=c.offset(x,h,z);
                        if(p.serverLevel().getBlockState(b).is(Blocks.DARK_OAK_WOOD))p.serverLevel().removeBlock(b,false);
                    }
                    BossMinions.clearTrialWave(members,"solRootW");
                    finish(p,7);
                }else{
                    BossMinions.clearTrialWave(members,"solRootW");
                    BossMinions.spawnTrialWave(p,members,7,"solRootW",2,c);
                }
            }
            if(i==3&&BossRites.bits(p,3)==3&&data.getLong("solCircuit")>0){
                long ticks=data.getLong("solCircuit")-p.level().getGameTime();
                if(ticks<=0){data.remove("solCircuit");data.remove("solPuzzle3");sayTr(p,"solrpg.shrine.timeout");}
                else if(data.getInt("solPuzzle3")==2 && p.blockPosition().closerThan(c.above(4),3))finish(p,3);
                else sayTr(p,data.getInt("solPuzzle3")==2?"solrpg.shrine.to_center":"solrpg.shrine.to_pillar2",((ticks+19)/20));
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
    static void sayTr(ServerPlayer p,String key,Object... args){p.displayClientMessage(Component.translatable(key,args).withStyle(net.minecraft.ChatFormatting.GOLD),true);}
    static void finish(ServerPlayer p,int i){
        for(var q:BossRites.party(p,i)){
            q.addTag("sol_clear"+i);
            if(i==0)BossRites.clearTools(q);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(q,new Sol.Sync("@ritual_guide|"));
        }
        sayTr(p,"solrpg.shrine.cleared");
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
        String id="solRaider"+d.getInt("slot");
        var targets=p!=null?BossRites.party(p,2):level.players();
        for(var q:targets){
            var qd=persistent(q);
            if(qd.hasUUID(id)&&qd.getUUID(id).equals(mob.getUUID()))qd.remove(id);
        }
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
            if(i==7&&!strike){sayTr(p,"solrpg.shrine.sap_first");return true;}
            if(strike&&i!=7&&!(i==0&&j==2))return false;
            var data=persistent(p);String key="solPuzzle"+i;
            long now=l.getGameTime();
            if(data.getLong("solNextTouch")>now&&data.getLong("solNextTouch")<=now+5)return true;
            data.putLong("solNextTouch",now+5);
            int v=data.getInt(key),bit=1<<j;
            int clues=BossRites.bits(p,i);
            if(Integer.bitCount(clues)<BossRites.clues[i].length){
                sayTr(p,"solrpg.shrine.read_marks",Integer.bitCount(clues),BossRites.clues[i].length);
                return true;
            }
            boolean done=false;
            switch(i){
                case 0->{
                    if(j==2){
                        if(data.getInt("mould")!=2){sayTr(p,"solrpg.shrine.wrong_mould");return true;}
                        if(v!=3){sayTr(p,"solrpg.shrine.light_both");return true;}
                        l.playSound(null,pos,net.minecraft.sounds.SoundEvents.BELL_BLOCK,net.minecraft.sounds.SoundSource.BLOCKS,1,1);
                        done=true;
                    }else{
                        l.setBlockAndUpdate(pos,Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT,true));
                        v|=bit;sayTr(p,v==3?"solrpg.shrine.ring_bell":"solrpg.shrine.lit_one");
                    }
                }
                case 1->{
                    if(j!=new int[]{1,0,2}[Math.floorMod(v,3)]){
                        v=0;l.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY()+1,p.getZ(),35,.5,.5,.5,.14);
                        var push=p.position().subtract(pos.getCenter()).normalize();
                        p.push(push.x*.8,.32,push.z*.8);p.hurtMarked=true;sayTr(p,"solrpg.shrine.gas_back");
                    }else{done=++v==3;sayTr(p,"solrpg.shrine.gas_ok");}
                }
                case 2->{
                    if((v&bit)!=0){sayTr(p,"solrpg.shrine.flag_done");return true;}
                    int expected=(v&2)==0?1:(v&1)==0?0:2;
                    if(j!=expected){sayTr(p,"solrpg.shrine.flag_wrong");return true;}
                    int count=0;
                    for(int k=0;k<3;k++){
                        int slot=j*3+k;
                        if(data.hasUUID("solRaider"+slot)){count++;continue;}
                        String mobId=k==1?Conquest.ranged[2]:Conquest.ground[2];
                        int mobTier=k==0?1:0;
                        Mob mob=Conquest.summon(l,pos.offset(k-1,0,2),mobId,p,mobTier);
                        if(mob==null)continue;
                        mob.addTag("sol_raider");persistent(mob).putUUID("solOwner",p.getUUID());
                        persistent(mob).putInt("slot",slot);data.putUUID("solRaider"+slot,mob.getUUID());count++;
                    }
                    if(count==3){
                        l.setBlockAndUpdate(pos.above(3),Blocks.RED_WOOL.defaultBlockState());v|=bit;
                        sayTr(p,"solrpg.shrine.flag_progress",Integer.bitCount(v));
                    }
                }
                case 3->{
                    if(j==0){
                        data.putLong("solCircuit",now+800);v=1;
                        if(BossMinions.remainingTrial(p,"solCircW")<=0)
                            BossMinions.spawnTrialWave(p,BossRites.party(p,3),3,"solCircW",3,pos);
                    }else if(v==1&&data.getLong("solCircuit")>now){
                        v=2;
                        if(BossMinions.remainingTrial(p,"solCircW")<=0)
                            BossMinions.spawnTrialWave(p,BossRites.party(p,3),3,"solCircW",3,pos);
                    }else sayTr(p,"solrpg.shrine.pillar1_first");
                }
                case 4->{
                    if(data.getBoolean("solWaveReady4")){sayTr(p,"solrpg.trial.guards_left",Math.max(0,BossMinions.remainingTrial(p,"solSw4")));return true;}
                    int shift=j*2;
                    v=(v&~(3<<shift))|((((v>>shift)+1)&3)<<shift);
                    String[] dirKeys={"solrpg.dir.east","solrpg.dir.south","solrpg.dir.west","solrpg.dir.north"};
                    sayTr(p,"solrpg.shrine.ring_pos",Component.translatable(dirKeys[angle(v,0)]),Component.translatable(dirKeys[angle(v,1)]));
                    if(angle(v,0)==1&&angle(v,1)==2){
                        BossMinions.spawnTrialWave(p,BossRites.party(p,4),4,"solSw4",4,c);
                        for(var mate:BossRites.party(p,4))persistent(mate).putBoolean("solWaveReady4",true);
                    }
                }
                case 5->{
                    if(j==v){
                        if(j%2==1)l.setBlockAndUpdate(pos,j==1?Blocks.SOUL_LANTERN.defaultBlockState():Blocks.LANTERN.defaultBlockState());
                        done=++v==4;
                    }
                    if(!done)sayTr(p,"solrpg.shrine.prayer",v);
                }
                case 6->{
                    if(data.getBoolean("solWaveReady6")){sayTr(p,"solrpg.trial.guards_left",Math.max(0,BossMinions.remainingTrial(p,"solSw6")));return true;}
                    int x=j==0||j==1?-5:5,z=(j&1)==0?-5:5;
                    // Independent streams empty into a stone-lined basin below the rim.
                    v^=bit;
                    if((v&bit)!=0&&l.isEmptyBlock(c.offset(x,6,z)))l.setBlockAndUpdate(c.offset(x,6,z),Blocks.WATER.defaultBlockState());
                    else if((v&bit)==0&&l.getBlockState(c.offset(x,6,z)).is(Blocks.WATER))l.removeBlock(c.offset(x,6,z),false);
                    l.setBlockAndUpdate(c.offset(x,-5,z),Blocks.SEA_LANTERN.defaultBlockState());
                    l.setBlockAndUpdate(pos.below(),Blocks.SEA_LANTERN.defaultBlockState());
                    int tide=(v&1)*2+((v>>1)&1)*3+((v>>2)&1)*4+((v>>3)&1)*8;
                    sayTr(p,"solrpg.shrine.tide",tide);
                    if(tide==14){
                        BossMinions.spawnTrialWave(p,BossRites.party(p,6),6,"solSw6",4,c);
                        for(var mate:BossRites.party(p,6))persistent(mate).putBoolean("solWaveReady6",true);
                    }
                }
                case 7->{
                    if((v&bit)!=0)return true;
                    v|=bit;
                    l.setBlockAndUpdate(pos,Blocks.ROOTED_DIRT.defaultBlockState());
                    l.sendParticles(ParticleTypes.HAPPY_VILLAGER,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,32,.5,.5,.5,.05);
                    sayTr(p,"solrpg.shrine.roots",Integer.bitCount(v));
                    int rootCount=Integer.bitCount(v);
                    for(int k=0;k<2;k++){
                        int tier=(rootCount==3&&k==0)?1:0;
                        String mobId=k==1?Conquest.ranged[7]:Conquest.ground[7];
                        Mob mob=Conquest.summon(l,pos.offset(k==0?-1:1,0,1),mobId,p,tier);
                        if(mob!=null){
                            mob.addTag(BossMinions.TAG_TRIAL);
                            mob.setPersistenceRequired();
                            var md=persistent(mob);
                            md.putUUID("solTrialOwner",p.getUUID());
                            String wk="solRootW";
                            int slot=(rootCount-1)*2+k;
                            md.putString("solTrialKey",wk);
                            md.putInt("solTrialSlot",slot);
                            for(var mate:BossRites.party(p,7)){
                                var qd=persistent(mate);
                                qd.putInt(wk+"_n",Math.max(qd.getInt(wk+"_n"),6));
                                qd.putUUID(wk+"_"+slot,mob.getUUID());
                            }
                        }
                    }
                }
            }
            data.putInt(key,v);
            for(var mate:BossRites.party(p,i))if(mate!=p){
                var qd=persistent(mate);
                qd.putInt(key,v);
                if(i==0&&data.contains("mould"))qd.putInt("mould",data.getInt("mould"));
                if(i==2)for(int s=0;s<9;s++){String rk="solRaider"+s;if(data.hasUUID(rk))qd.putUUID(rk,data.getUUID(rk));}
                if(i==3&&data.contains("solCircuit"))qd.putLong("solCircuit",data.getLong("solCircuit"));
            }
            if(done)finish(p,i);
            return true;
        }
        return false;
    }
}
