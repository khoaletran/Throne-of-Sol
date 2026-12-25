package sol;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.blay09.mods.waystones.api.WaystonesAPI;
import static sol.Conquest.persistent;
import static sol.Ritual.*;

final class Courts {
    static final int[] widths={93,73,82,93,84,92,73,88,87};
    static final int[] north={164,163,150,164,163,158,163,172,178};
    static final int[] heights={138,137,91,123,124,136,137,157,176};
    static boolean realm(ServerLevel l,int i){
        return i==8?l.dimension().location().toString().equals("sol:nhat"):Routes.same(l,i);
    }
    static int ground(int i){return i==8?81:Routes.y[i];}
    static int x(int i){return i==7?1600:0;}
    static boolean inCourt(ServerPlayer p,int i){
        return realm(p.serverLevel(),i)&&Math.abs(p.getX()-x(i))<=99&&p.getZ()>=-185&&p.getZ()<=(i==8?86:32);
    }
    static boolean inside(Mob m,Vec3 v){
        int w=Conquest.index(m);
        var d=persistent(m);
        if(w>=0){
            var c=Sites.anchor(w);
            double a=c!=null?c.getX():d.getDouble("cx"),b=c!=null?c.getZ():d.getDouble("cz");
            double y=c!=null?c.getY():d.getDouble("cy");
            return Math.abs(v.x-a)<=Sites.halfX[w]&&Math.abs(v.z-b)<=Sites.halfZ[w]&&v.y>=y-10&&v.y<=y+Sites.maxH[w]+3;
        }
        int i=Threat.chapter(m);
        if(i<0)return true;
        int bottom=ground(i)-(i==1||i==6?100:14);
        return Math.abs(v.x-x(i))<=widths[i]&&v.z>=-north[i]&&v.z<=(i==8?76:17)&&v.y>=bottom&&v.y<=bottom+heights[i]+14;
    }
    static void confine(Mob m,ServerLevel l){
        if(!m.isAlive())return;
        var d=persistent(m);
        if(Conquest.index(m)>=0&&!d.contains("cx"))Conquest.keeper(l,m);
        if(Threat.chapter(m)>=0&&m.getTarget()!=null&&m.getTarget() instanceof ServerPlayer target&&!d.getBoolean("in"+target.getUUID()))m.setTarget(null);
        if(!d.contains("home6"))d.putLong("home6",m.blockPosition().asLong());
        if(m.getTarget()!=null&&!inside(m,m.getTarget().position())){
            m.setTarget(null);m.getNavigation().stop();
        }
        if(inside(m,m.position())){
            if(m.onGround()&&m.tickCount%5==0&&l.noCollision(m,m.getBoundingBox()))d.putLong("safe6",m.blockPosition().asLong());
            return;
        }
        var b=BlockPos.of(d.getLong(d.contains("safe6")?"safe6":"home6"));
        if(!inside(m,Vec3.atBottomCenterOf(b))||!l.noCollision(m,m.getDimensions(m.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(b))))
            b=BlockPos.of(d.getLong("home6"));
        m.getNavigation().stop();m.setDeltaMovement(Vec3.ZERO);m.fallDistance=0;
        m.teleportTo(b.getX()+.5,b.getY(),b.getZ()+.5);
    }
    static boolean reserved(ServerLevel l,BlockPos q){
        if(Mechanisms.reserved(l,q))return true;
        for(int i=0;i<=8;i++)if(realm(l,i)){
            int dx=Math.abs(q.getX()-x(i)),z=q.getZ(),dy=q.getY()-ground(i);
            if(dx<4&&Math.abs(z+(i==8?90:107))<=3&&dy>=(i==1||i==6?-91:0)&&dy<=(i==1||i==6?-85:5))return true;
            if(i==8)return dx<=6&&z>=54&&z<=59&&dy>=0&&dy<5;
            return dx<=13&&z>=-64&&z<=-58&&dy>=0&&dy<5;
        }
        return false;
    }
    static boolean enrolled(ServerPlayer p,int i){
        int s=stage(p);
        return p.getTags().contains("court6_"+i)&&(i==8?s==80:s==i*10+8||s==i*10+9);
    }
    static boolean survivor(ServerPlayer p,int i){
        return p.serverLevel().players().stream().anyMatch(q->q!=p&&Threat.active(q)&&inCourt(q,i)&&!q.getTags().contains("return6"));
    }
    static void wipe(ServerPlayer p,int i){
        Mechanisms.reset(p.serverLevel(),i);
        pending.remove(i==8?80:i*10+9);
        for(var q:p.server.getPlayerList().getPlayers())if(enrolled(q,i)){
            q.removeTag("court6_"+i);
            q.removeTag("seal"+i);q.removeTag("sol_begin");q.removeTag("sol_cast");
            for(int j=0;j<3;j++){q.removeTag(lock(i,true,j));q.removeTag("sol_device"+i+"_"+j);}
            var d=persistent(q);
            d.remove(Trial5.key(i));d.remove("solar5");d.remove("sunIndex");
            if(i<8){
                Sol.score(q,"td").set(i*10+8);Sol.score(q,"dial").set(Trial5.initial[i]);
                if(i==1||i==6)Sol.score(q,"depth97").set(0);
            }
            owed(q.serverLevel(),q.getStringUUID()).set(0);
        }
    }
    private static boolean installed;
    static void install(){
        if(installed)return;
        installed=true;
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((PlayerEvent.Clone e)->{
            if(!e.isWasDeath()||!(e.getOriginal() instanceof ServerPlayer old)||!(e.getEntity() instanceof ServerPlayer p))return;
            var data=persistent(old);
            if(!data.contains("returnDim6"))return;
            for(String tag:old.getTags())if(tag.startsWith("court6_")||tag.startsWith("rite_p")||tag.matches("seal[0-8]"))p.addTag(tag);
            for(String k:List.of("returnDim6","returnPos6","solar5","sunIndex",Trial5.key(8),Trial5.key(8)+"seed"))
                if(data.contains(k))persistent(p).put(k,data.get(k).copy());
            p.addTag("return6");
        });
        bus.addListener((PlayerEvent.PlayerRespawnEvent e)->{
            if(e.getEntity() instanceof ServerPlayer p&&p.getTags().contains("return6"))
                p.server.execute(()->respawn(p));
        });
    }
    static void remember(ServerPlayer p){
        if(p.isCreative()||p.isSpectator()||p.server.isHardcore())return;
        int s=stage(p),i=s/10;
        if(i<0||i>8)return;
        var l=p.serverLevel();
        boolean main=(s==80||s%10>=5)&&inCourt(p,i);
        var shrine=i<8?Sites.anchor(i):null;
        if(!main&&!(s%10==3&&l.dimension()==Level.OVERWORLD&&shrine!=null&&shrine.closerThan(p.blockPosition(),90)))return;
        BlockPos origin=main?(i==8?new BlockPos(8,81,66):Routes.temple(i)):shrine;
        BlockPos b=WaystonesAPI.getAllWaystones(p.server).filter(w->w.getDimension().equals(l.dimension())&&w.getPos().closerThan(origin,main?18:86))
            .map(w->w.getPos()).min(Comparator.comparingDouble(q->q.distSqr(origin))).orElse(origin);
        persistent(p).putString("returnDim6",l.dimension().location().toString());
        persistent(p).putLong("returnPos6",b.asLong());
    }
    static void respawn(ServerPlayer p){
        var d=persistent(p);
        p.removeTag("return6");
        String key=d.getString("returnDim6");
        var b=BlockPos.of(d.getLong("returnPos6"));
        d.remove("returnDim6");d.remove("returnPos6");
        for(var l:p.server.getAllLevels())if(l.dimension().location().toString().equals(key)){
            for(int r=1;r<=6;r++)for(int dy:new int[]{0,1,-1,2,-2})for(int a=-r;a<=r;a++)for(int z=-r;z<=r;z++){
                if(Math.max(Math.abs(a),Math.abs(z))!=r)continue;
                var q=b.offset(a,dy,z);
                if(!l.getWorldBorder().isWithinBounds(q)||!l.getBlockState(q.below()).isFaceSturdy(l,q.below(),Direction.UP)
                    ||!l.isEmptyBlock(q)||!l.isEmptyBlock(q.above()))continue;
                var floor=l.getBlockState(q.below());
                if(floor.is(Blocks.MAGMA_BLOCK)||floor.is(Blocks.CAMPFIRE)||floor.is(Blocks.SOUL_CAMPFIRE)||floor.is(Blocks.CACTUS))continue;
                if(!l.noCollision(p,p.getDimensions(p.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(q))))continue;
                p.teleportTo(l,q.getX()+.5,q.getY(),q.getZ()+.5,Set.of(),180f,0f);p.fallDistance=0;return;
            }
        }
    }
    static void exitGallery(ServerPlayer p,int i){
        Sol.cmd(p,"execute in "+(i==8?"sol:nhat":Routes.dims[i])+" run tp @s "+(x(i)+.5)+" "+ground(i)+" "+(i==8?66.5:-54.5)+" 180 0");
    }
    static BlockPos base(int i,int j){
        return new BlockPos(x(i)+(j-1)*(i==8?4:10),ground(i),i==8?58:-59);
    }
    static Interaction dial(ServerLevel l,int i,int j){
        String tag=i==8?"sunkey"+j:"ans"+i+"_"+j;
        var hits=l.getEntitiesOfClass(Interaction.class,new AABB(base(i,1)).inflate(34,8,34),e->e.getTags().contains(tag));
        return hits.isEmpty()?null:hits.getFirst();
    }
    static BlockPos station(ServerLevel l,int i,int j){
        var e=dial(l,i,j);
        return e==null?base(i,j):e.blockPosition();
    }
    static boolean walkable(ServerLevel l,BlockPos b){
        if(!l.hasChunkAt(b)||!l.isEmptyBlock(b)||!l.isEmptyBlock(b.above()))return false;
        var floor=l.getBlockState(b.below());
        return floor.getFluidState().isEmpty()&&floor.isFaceSturdy(l,b.below(),Direction.UP)
            &&!floor.is(Blocks.MAGMA_BLOCK)&&!floor.is(Blocks.CAMPFIRE)&&!floor.is(Blocks.SOUL_CAMPFIRE);
    }
    // Search only connected floor in already loaded chunks, once per outer station.
    static BlockPos route(ServerLevel l,int i,int j){
        var start=base(i,j);var mid=base(i,1);
        int side=j-1;
        var goal=mid.offset(side*(20+i%4*2),0,(i%2==0?1:-1)*side*(10+i%3*3));
        if(i==8)goal=mid.offset(side*12,0,side<0?-24:16);
        var queue=new ArrayDeque<BlockPos>();queue.add(start);
        var seen=new HashSet<BlockPos>();seen.add(start);
        BlockPos best=start;
        double cost=Double.MAX_VALUE;
        while(!queue.isEmpty()&&seen.size()<3400){
            var b=queue.remove();
            for(var dir:Direction.Plane.HORIZONTAL){
                var n=b.relative(dir);
                int dx=(n.getX()-mid.getX())*side,dz=n.getZ()-mid.getZ();
                if(dx<1||dx>30||Math.abs(dz)>28||!seen.add(n)||!walkable(l,n))continue;
                queue.add(n);
                if(dx<(i==8?2:13)||n.distSqr(mid)<256||n.distSqr(goal)>=cost||!l.isEmptyBlock(n.above(2)))continue;
                if(!walkable(l,n.east())||!walkable(l,n.west())||!walkable(l,n.north())||!walkable(l,n.south()))continue;
                best=n;cost=n.distSqr(goal);
                if(cost==0)return best;
            }
        }
        return best;
    }
    static void spread(ServerPlayer p,int i,int j){
        var l=p.serverLevel();var from=base(i,j);
        var e=dial(l,i,j);
        if(e==null||!e.blockPosition().equals(from)||e.getTags().contains("sol_spread"))return;
        if(!l.getEntitiesOfClass(Marker.class,new AABB(from).inflate(4),a->a.getTags().contains(lock(i,true,j))).isEmpty())return;
        var labels=l.getEntitiesOfClass(Display.TextDisplay.class,new AABB(from).inflate(.65,2,.65),
            a->Math.abs(a.getY()-e.getY()-1.6)<.2);
        if(labels.size()!=1)return;
        var to=route(l,i,j);
        if(to.equals(from))return;
        var label=labels.getFirst();
        e.teleportTo(to.getX()+.5,to.getY(),to.getZ()+.5);
        label.teleportTo(e.getX(),e.getY()+1.6,e.getZ());
        e.addTag("sol_spread");
        Sol.cmd(p,"summon minecraft:block_display "+to.getX()+" "+to.getY()+" "+to.getZ()+" {Tags:[\"sol_dial_view\"],block_state:{Name:\"minecraft:gold_block\"}}");
    }
    static void tick(ServerPlayer p,int i,int s){
        if(!inCourt(p,i))return;
        if(i==8&&p.tickCount%100==0&&p.getZ()>28)Routes.pavilion(p.serverLevel(),new BlockPos(8,81,66),"Cổng • Mặt Trời");
        if(i!=8&&s%10<8)return;
        Mechanisms.tick(p,i,s);
        boolean first=p.addTag("court6_"+i);
        if((first||p.tickCount%100==0)&&(i==8||s%10==8)&&p.blockPosition().closerThan(base(i,1),44)){
            spread(p,i,0);spread(p,i,2);
        }
        if((first||p.tickCount%40==0)&&(i==8||s%10==8))drives(p,i);
        if(i==6&&s==68&&Math.abs(p.getZ()+59)<20&&p.tickCount%20==0){
            var board=p.getScoreboard();var info=board.getPlayerScoreInfo(net.minecraft.world.scores.ScoreHolder.forNameOnly("#gust"),board.getObjective("bell"));
            if(info!=null)say(p,info.value()<=5?"Gió Tây • Mở cửa Tây":info.value()<=10?"Gió Đông • Mở cửa Đông":"Gió lặng • Cân áp");
        }
        if(first&&(i==8||s%10==8))Sol.cmd(p,"function sol:main6/guide"+i);
        if(i<8&&s%10==8&&p.tickCount%60==0&&Math.abs(p.getZ()+59)<24){
            int n=0;for(int j=0;j<3;j++)if(p.getTags().contains(lock(i,true,j)))n++;
            if(n<3)say(p,"Phong ấn "+n+"/3 • Chạm bệ chưa sáng và hạ quân canh");
            else hint(p,i,Sol.score(p,"dial").get());
        }
        if(i==8&&!persistent(p).getBoolean("solar5")&&p.tickCount%100==0)
            hint(p,i,persistent(p).getInt(Trial5.key(8))*10+persistent(p).getInt("sunIndex"));
    }
    static void hint(ServerPlayer p,int i,int v){
        var d=persistent(p);long t=p.level().getGameTime();
        int state=i*200+v;
        if(!d.contains("hint6")||d.getInt("value6")!=state){
            d.putLong("hint6",t);d.putInt("value6",state);
        }
        long elapsed=t-d.getLong("hint6");
        if(elapsed>=600&&elapsed<1200){
            var b=Routes.objective(p,stage(p));
            if(b!=null)p.serverLevel().sendParticles(p,net.minecraft.core.particles.ParticleTypes.END_ROD,false,
                b.getX()+.5,b.getY()+1.8,b.getZ()+.5,20,.4,.7,.4,.03);
        }
        if(elapsed>=1200){
            int page=elapsed>=3600?2:elapsed>=2400?1:0;
            Sol.cmd(p,"function sol:main6/hint"+i+"_"+page);
        }
    }
    static BlockPos machine(ServerLevel l,int i,int j){
        int pitch=i==8?4:10;
        var control=new BlockPos(x(i)+(j-1)*pitch,ground(i),i==8?58:-59);
        String tag="drive6_"+i+"_"+j;
        var found=l.getEntitiesOfClass(net.minecraft.world.entity.Marker.class,new AABB(control).inflate(13),m->m.getTags().contains(tag));
        if(!found.isEmpty())return found.getFirst().blockPosition();
        var template=l.getStructureManager().get(net.minecraft.resources.ResourceLocation.parse("sol:main6-drive"));
        if(template.isEmpty())return null;
        for(int dz:new int[]{4,3,5,6,7,8})for(int dx:new int[]{0,1,-1,2,-2})for(int dy:new int[]{0,1,-1}){
            var a=control.offset(dx-1,dy,-dz);
            if(!l.hasChunksAt(a,a.offset(2,2,1)))continue;
            boolean ok=true;
            for(var b:BlockPos.betweenClosed(a,a.offset(2,2,1))){
                if(!l.isEmptyBlock(b)||b.getY()==a.getY()&&!l.getBlockState(b.below()).isFaceSturdy(l,b.below(),Direction.UP)){ok=false;break;}
            }
            if(!ok||!template.get().placeInWorld(l,a,a,new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings().setIgnoreEntities(true),l.random,3))continue;
            var marker=new net.minecraft.world.entity.Marker(EntityType.MARKER,l);
            marker.setPos(Vec3.atCenterOf(a));marker.addTag(tag);l.addFreshEntity(marker);
            return a;
        }
        return null;
    }
    static boolean powered(ServerPlayer p,int i,int j){
        var l=p.serverLevel();
        var a=machine(l,i,j);
        if(a==null){
            // A modified old save may have no space. Never replace its blocks or strand the chapter.
            say(p,"Không đủ chỗ lắp máy • Dùng bệ cơ khí dự phòng");
            return true;
        }
        var gear=l.getBlockEntity(a.offset(2,1,1));
        boolean turning=gear!=null&&Math.abs(gear.saveWithoutMetadata(l.registryAccess()).getFloat("Speed"))>.01f;
        if(!turning){
            say(p,"Bánh răng chưa quay • Chờ máy khởi động rồi chạm lại");
            return false;
        }
        l.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,a.getX()+2.5,a.getY()+1.5,a.getZ()+2,8,.25,.25,.1,.02);
        return true;
    }
    static void drives(ServerPlayer p,int i){
        var l=p.serverLevel();
        if(Math.abs(p.getZ()-(i==8?58:-59))>32||Math.abs(p.getX()-x(i))>32)return;
        for(int j=0;j<3;j++){
            var a=machine(l,i,j);
            if(a==null)continue;
            var pos=a.offset(0,1,1);
            var block=l.getBlockState(pos);
            boolean lit=i==8?persistent(p).getInt(Trial5.key(8))==15:p.getTags().contains(lock(i,true,j));
            if((block.is(Blocks.REDSTONE_LAMP)||block.is(Blocks.SEA_LANTERN))&&lit!=block.is(Blocks.SEA_LANTERN))
                l.setBlockAndUpdate(pos,(lit?Blocks.SEA_LANTERN:Blocks.REDSTONE_LAMP).defaultBlockState());
        }
    }
}
