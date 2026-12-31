package sol;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import static sol.Conquest.persistent;

@EventBusSubscriber(modid="solrpg")
public final class SoulHunts {
    @SubscribeEvent
    static void configure(net.neoforged.neoforge.event.server.ServerStartingEvent event){
        SoulBudget.configure();
    }
    static final String[] HIDDEN={
        "Đao Khách Nhật Thực|Sứ Giả Cánh Gãy",
        "Nhện Hương Đêm|Góa Phụ Sương Độc|Kẻ Gác Vườn Tơ",
        "Kỵ Sĩ Tro Đỏ|Đồ Tể Chiến Hào|Thống Lĩnh Vô Kỳ",
        "Người Hứng Sét|Lôi Nhãn|Đao Phủ Bão Tố",
        "Thợ Rèn Vành Đai|Kẻ Đếm Giờ|Tàn Hồn Đồng Hồ|Cự Nhân Xích Vàng",
        "Hươu Mù Sương|Đao Khách Tuyết|Tư Tế Sao Băng",
        "Lính Gác Đáy Biển|Chúa Hang Triều|Thợ Săn Ngọc Đen",
        "Hiệp Sĩ Rêu|Lãnh Chúa Cổ Mộ|Thợ Săn Hoàng Hôn|Ẩn Sĩ Rừng Sâu|Bạo Chúa Phế Thành|Sứ Giả Rễ Đen",
        "Đao Phủ Nhật Tàn|Hộ Thần Lửa Trắng|Kẻ Nuốt Bình Minh"};
    static final int[] MINI={3,4,5,4,5,4,4,10,4};
    static final String[] TITLES={"Xạ thủ","Đao khách","Kẻ săn đêm","Hộ vệ","Thợ săn","Kỵ binh","Vệ sĩ","Kẻ lưu đày","Lính gác","Bóng ma"};
    static final String[] REGIONS={"Thủy Ngân","Mê Vụ","Cát Đỏ","Giông Tố","Vành Đai","Băng Lam","Vực Sâu","Cổ Lâm","Thái Dương"};
    static final Map<ServerPlayer,String> last=new WeakHashMap<>();
    static int zone(ServerLevel l){
        String key=l.dimension().location().toString();
        return key.equals("sol:nhat")?8:Conquest.realms.indexOf(key);
    }
    static void explore(ServerPlayer p,int z,String key,int percent){
        var root=persistent(p);
        var book=root.getCompound("PlayerPersisted");
        String budget="v2explore"+z;
        int left=SoulBudget.chapter(z)/10-book.getInt(budget);
        if(left<=0||book.getBoolean("sol_xp_"+key))return;
        int gain=Math.min(left,Math.max(1,(int)Math.round(45*SoulBudget.GOAL[z]*percent/100.0)));
        book.putInt(budget,book.getInt(budget)+gain);
        root.put("PlayerPersisted",book);
        Sol.reward(p,key,gain);
    }
    @SubscribeEvent
    static void tick(PlayerTickEvent.Post ev){
        if(!(ev.getEntity() instanceof ServerPlayer p)||p.tickCount%40!=0||!Threat.active(p)
            ||p instanceof net.neoforged.neoforge.common.util.FakePlayer||!Sites.enabled(p.server))return;
        ServerLevel l=p.serverLevel();int z=zone(l);
        if(z<0)return;
        var pos=p.blockPosition();
        String biome=l.getBiome(pos).unwrapKey().map(k->k.location().toString()).orElse("");
        if(biome.isEmpty())return;
        explore(p,z,"v2biome"+z+biome,2);
        String site="";
        int tier=0;
        for(var st:l.structureManager().startsForStructure(p.chunkPosition(),ignored->true)){
            if(!st.isValid()||!st.getBoundingBox().isInside(pos))continue;
            var key=l.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(st.getStructure());
            if(key==null)continue;
            site=key.toString()+"_"+st.getChunkPos().toLong();
            int size=st.getBoundingBox().getXSpan()+st.getBoundingBox().getZSpan();
            tier=size<32?1:size<60?2:size<96?3:size<160?4:size<240?5:6;
            if(key.toString().startsWith("sol:expedition/")){
                int spacing=Conquest.expeditionProfile(key.toString()).tier();
                tier=spacing<=300?1:spacing<=500?2:spacing<=700?3:spacing<=1000?4:spacing<=1500?5:6;
            }
            explore(p,z,"v2site"+z+site,new int[]{0,2,3,5,5,5,20}[tier]);
            break;
        }
        // Optional challenges use a held compass, never generate blocks or change a loot table.
        if(SoulProgress.budgeted(p)||!p.getMainHandItem().is(Items.COMPASS)||!p.onGround()||l.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL)return;
        boolean rare=!site.isEmpty()||l.isThundering()||l.isNight()||l.dimension()!=Level.OVERWORLD&&l.getDayTime()%24000>=13000;
        String[] names=HIDDEN[z].split("[|]");
        int variant=Math.floorMod(Objects.hash(biome,site,pos.getX()>>8,pos.getZ()>>8),rare?names.length:MINI[z]);
        String id=z+"_"+(rare?"h":"m")+variant;
        String title=rare?names[variant]:TITLES[variant]+" "+REGIONS[z];
        var book=persistent(p).getCompound("PlayerPersisted");
        if(book.getBoolean("v2hunt"+id))return;
        if(!p.isShiftKeyDown()){
            if(!id.equals(last.put(p,id)))p.displayClientMessage(Component.literal("§6"+title+" §7• Cúi và cầm la bàn để thách đấu"),true);
            return;
        }
        if(!id.equals(last.get(p))||!l.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(64),
            m->m.getTags().contains("v2hunt")||BossCombat.custom(m)).isEmpty())return;
        long now=l.getGameTime();
        if(now<persistent(p).getLong("v2summon"))return;
        for(int i=0;i<12;i++){
            double a=i*Math.PI/6;
            var spot=pos.offset((int)Math.round(8*Math.cos(a)),0,(int)Math.round(8*Math.sin(a)));
            if(!l.hasChunkAt(spot)||!l.getWorldBorder().isWithinBounds(spot)||!l.getBlockState(spot.below()).isFaceSturdy(l,spot.below(),Direction.UP)
                ||!l.isEmptyBlock(spot)||!l.isEmptyBlock(spot.above())||!l.isEmptyBlock(spot.above(2)))continue;
            int style=(variant+z*3+(rare?2:0))%7;
            EntityType<? extends Mob> type=switch(style){
                case 0 -> EntityType.PILLAGER;case 1 -> EntityType.VINDICATOR;case 2 -> EntityType.SPIDER;
                case 3 -> EntityType.HUSK;case 4 -> EntityType.STRAY;case 5 -> EntityType.RAVAGER;default -> EntityType.WITHER_SKELETON;
            };
            Mob m=type.create(l);
            if(m==null)return;
            m.moveTo(spot.getX()+.5,spot.getY(),spot.getZ()+.5,0,0);
            if(!l.noCollision(m)||!m.hasLineOfSight(p))continue;
            m.addTag("v2hunt");m.addTag(rare?"sol_boss":"miniboss");
            if(rare&&variant==names.length-1)m.addTag("sol_mythic");
            var data=persistent(m);
            data.putInt("v2style",style);data.putInt("v2variant",variant);data.putInt("v2zone",z);
            data.putString("v2id",id);data.putInt("v2tier",tier);data.putString("v2site",site);
            m.setCustomName(Component.literal((rare?"§6":"§e")+title));
            m.setCustomNameVisible(true);
            if(style!=2&&style!=5)m.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(switch(style){
                case 0->Items.CROSSBOW;case 4->Items.BOW;case 1->Items.IRON_AXE;default->Items.IRON_SWORD;}));
            if(style==4||style==6)m.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));
            for(var slot:EquipmentSlot.values())if(slot==EquipmentSlot.MAINHAND||slot==EquipmentSlot.HEAD)m.setDropChance(slot,0);
            m.getAttribute(Attributes.MAX_HEALTH).setBaseValue((rare?165:75)+z*(rare?34:14)+variant*4);
            m.setHealth(m.getMaxHealth());
            m.setTarget(p);
            if(l.addFreshEntity(m)){
                if(rare&&variant==names.length-1&&(z==4||z==7)){
                    Mob twin=EntityType.VINDICATOR.create(l);
                    if(twin!=null){
                        twin.moveTo(m.getX()+2,m.getY(),m.getZ(),0,0);
                        if(l.noCollision(twin)&&l.getBlockState(twin.blockPosition().below()).isFaceSturdy(l,twin.blockPosition().below(),Direction.UP)){
                            twin.setCustomName(Component.literal("§6Song vệ • "+title));
                            twin.setCustomNameVisible(true);
                            twin.addTag("v2hunt");twin.addTag("sol_boss");
                            twin.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_AXE));
                            twin.setDropChance(EquipmentSlot.MAINHAND,0);
                            twin.getAttribute(Attributes.MAX_HEALTH).setBaseValue(95+z*18);
                            twin.setHealth(twin.getMaxHealth());twin.setTarget(p);
                            var other=persistent(twin);
                            other.merge(data.copy());other.putInt("v2style",1);
                            if(l.addFreshEntity(twin)){
                                other.putUUID("v2pair",m.getUUID());
                                data.putUUID("v2pair",twin.getUUID());
                            }
                        }
                    }
                }
                persistent(p).putLong("v2summon",now+600);
                last.remove(p);
            }
            return;
        }
    }
    @SubscribeEvent
    static void contribution(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0||!(event.getEntity() instanceof Mob m)||!m.getTags().contains("v2hunt")
            ||!(event.getSource().getEntity() instanceof ServerPlayer p)||!Threat.active(p))return;
        var data=persistent(m);
        var contributors=data.getCompound("v2contributors");
        contributors.putBoolean(p.getStringUUID(),true);
        data.put("v2contributors",contributors);
    }
    @SubscribeEvent
    static void huntMoves(EntityTickEvent.Post ev){
        if(!(ev.getEntity() instanceof Mob m)||!m.getTags().contains("v2hunt")||!(m.level() instanceof ServerLevel l)||!m.isAlive())return;
        var d=persistent(m);
        long t=l.getGameTime();
        int z=d.getInt("v2zone"),variant=d.getInt("v2variant");
        boolean rare=m.getTags().contains("sol_boss");
        int phase=d.getBoolean("v2survivor")||m.getHealth()<.35*m.getMaxHealth()?3:m.getHealth()<.7*m.getMaxHealth()?2:1;
        if(!d.contains("v2at")){
            if(t<d.getLong("v2ready")||!(m.getTarget() instanceof ServerPlayer p)||!Threat.active(p)
                ||p.distanceToSqr(m)>625||!m.hasLineOfSight(p))return;
            int cycle=d.getInt("v2cycle");
            int form=Math.floorMod(d.getInt("v2style")+phase+cycle*(rare?2:1)+variant,5);
            Vec3 aim=form==0||form==3?m.position():p.position();
            d.putDouble("v2x",aim.x);d.putDouble("v2y",aim.y);d.putDouble("v2z",aim.z);
            d.putInt("v2form",form);d.putInt("v2cycle",cycle+1);
            d.putLong("v2at",t+32+variant%3*4);
            p.displayClientMessage(Component.literal("§6"+switch(form){
                case 0 -> "Chấn động • Lùi lại";
                case 1 -> "Bẫy • Rời tâm";
                case 2 -> "Sét • Né sang bên";
                case 3 -> "Vành sóng • Áp sát hoặc lùi";
                default -> "Lốc hút • Thoát vòng";
            }),true);
        }
        long left=d.getLong("v2at")-t;
        if(left>0&&left%4!=0)return;
        int form=d.getInt("v2form");
        Vec3 v=new Vec3(d.getDouble("v2x"),d.getDouble("v2y"),d.getDouble("v2z"));
        double radius=switch(form){case 0->4;case 1->2.6;case 2->1.9;case 3->6;default->3.4;};
        if(left>0){
            for(int ring=0;ring<(form==3?2:1);ring++)for(int j=0;j<20;j++){
                double a=j*Math.PI/10,r=ring==0?radius:3;
                l.sendParticles(left<=8?ParticleTypes.CRIT:ParticleTypes.FLAME,v.x+r*Math.cos(a),v.y+.1,v.z+r*Math.sin(a),1,0,0,0,0);
            }
            return;
        }
        d.remove("v2at");
        d.putLong("v2ready",t+(rare?115:156)-phase*13+variant*2);
        if(left< -2)return;
        for(var q:List.copyOf(l.players())){
            double dist=q.distanceToSqr(v);
            if(!Threat.active(q)||!m.hasLineOfSight(q)||dist>radius*radius||form==3&&dist<9)continue;
            if(!q.hurt(m.damageSources().mobAttack(m),(float)((rare?6:4)+z*.85+phase)))continue;
            if(form==1)q.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,32,1));
            if(form==0||form==4){
                var dir=q.position().subtract(v).normalize().scale(form==0?.7:-.6);
                q.push(dir.x,.16,dir.z);q.hurtMarked=true;
            }
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    static void death(LivingDeathEvent ev){
        if(ev.isCanceled()||!(ev.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l))return;
        if(BossCombat.custom(m))SoulProgress.victory(m);
        if(!m.getTags().contains("v2hunt"))return;
        var data=persistent(m);int z=zone(l);
        if(z<0)return;
        if(data.hasUUID("v2pair")&&l.getEntity(data.getUUID("v2pair")) instanceof Mob twin&&twin.isAlive()){
            var other=persistent(twin);
            other.putBoolean("v2survivor",true);
            other.remove("v2pair");
            var joined=other.getCompound("solParty");
            joined.merge(data.getCompound("solParty"));
            other.put("solParty",joined);
            var contributors=other.getCompound("v2contributors");
            contributors.merge(data.getCompound("v2contributors"));
            other.put("v2contributors",contributors);
            if(m.getTags().contains("sol_mythic"))twin.addTag("sol_mythic");
            twin.addEffect(new MobEffectInstance(m.getType()==EntityType.VINDICATOR?MobEffects.DAMAGE_BOOST:MobEffects.MOVEMENT_SPEED,600,0));
            return;
        }
        String id=data.getString("v2id");
        for(var p:l.players()){
            if(!Threat.active(p)||p.distanceToSqr(m)>4096||!data.getCompound("v2contributors").contains(p.getStringUUID())&&ev.getSource().getEntity()!=p)continue;
            var root=persistent(p);var book=root.getCompound("PlayerPersisted");
            if(book.getBoolean("v2hunt"+id))continue;
            book.putBoolean("v2hunt"+id,true);root.put("PlayerPersisted",book);
            int tier=data.getInt("v2tier");
            if(tier==4||tier==5)explore(p,z,"v2clear"+z+data.getString("v2site"),tier==4?5:10);
            if(m.getTags().contains("sol_boss"))
                Sol.reward(p,"hunt"+id,45*SoulBudget.GOAL[z]*(m.getTags().contains("sol_mythic")?.4:.25));
        }
    }
}
