package sol;

import java.util.function.Supplier;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Dedicated campaign boss & guardian entity.
 * Uses a no-op vanilla EntityRenderer so Husk/Zombie meshes and sounds never leak.
 */
public class SolBossEntity extends Mob {
    public static final DeferredRegister<EntityType<?>> TYPES =
        DeferredRegister.create(Registries.ENTITY_TYPE, "solrpg");

    public static final Supplier<EntityType<SolBossEntity>> BOSS =
        TYPES.register("campaign_boss", () -> EntityType.Builder.<SolBossEntity>of(SolBossEntity::new, MobCategory.MONSTER)
            .sized(0.9f, 2.0f)
            .clientTrackingRange(12)
            .build("solrpg:campaign_boss"));

    private static final DeferredRegister<Item> EGGS=DeferredRegister.create(Registries.ITEM,"solrpg");
    private static final Map<String,Supplier<EntityType<SolBossEntity>>> NAMED=new LinkedHashMap<>();
    private static void add(String id,int base,int accents){
        var type=TYPES.register(id,()->EntityType.Builder.<SolBossEntity>of(
            (t,l)->new SolBossEntity(t,l,id), MobCategory.MONSTER)
            .sized(.9f,2f).clientTrackingRange(12).build("solrpg:"+id));
        NAMED.put(id,type);
        EGGS.register(id+"_spawn_egg",()->new DeferredSpawnEggItem(type,base,accents,new Item.Properties()));
    }
    static {
        add("mercury_door_keeper",0x49382D,0xECB76E);
        add("venus_breath_counter",0x465437,0xC2DF79);
        add("mars_war_boar",0x622826,0xFD8850);
        add("jupiter_cyclops",0x47436C,0xB5C5FF);
        add("saturn_ember_guard",0x382A32,0xF39334);
        add("uranus_dawnless_stag",0x205369,0x99F6F2);
        add("neptune_black_tide_guard",0x182242,0x428BD9);
        add("earth_root_guard",0x463222,0x81C063);
        add("anulus",0xB36839,0xFFE499);
        add("typhon",0x453B4D,0xCD7C76);
        add("aethon",0x9C3A1C,0xFFDD6D);
        add("mercurios",0xA79073,0x392134);
        add("vespera",0x7B3759,0xF7B6D7);
        add("ares_varkhan",0x961C20,0xEFD19C);
        add("jovian",0x675495,0xFFDF82);
        add("kronar",0x3C2821,0xC89C5A);
        add("ourion",0x9ED9FF,0x265790);
        add("nereion",0x0B3A60,0x49EBCF);
        add("gaia",0x38734C,0xF0DC97);
        add("sol_aureon",0xF4B235,0xFFF3CA);
    }
    static EntityType<SolBossEntity> named(String id){var t=NAMED.get(id);return t!=null?t.get():BOSS.get();}
    public static void forEachType(java.util.function.Consumer<EntityType<SolBossEntity>> action){
        action.accept(BOSS.get());
        NAMED.values().forEach(t->action.accept(t.get()));
    }
    final String typeModel;

    public static final EntityDataAccessor<String> MODEL =
        SynchedEntityData.defineId(SolBossEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Float> YAW_LOCK =
        SynchedEntityData.defineId(SolBossEntity.class, EntityDataSerializers.FLOAT);

    public SolBossEntity(EntityType<? extends SolBossEntity> type, Level level) {
        this(type,level,"");
    }
    private SolBossEntity(EntityType<? extends SolBossEntity> type, Level level,String id){
        super(type, level);
        typeModel=id;
        if(!id.isEmpty())setModel(id);
        this.xpReward = 0;
        setNoAi(true);
        setPersistenceRequired();
        setCanPickUpLoot(false);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MODEL, "");
        builder.define(YAW_LOCK, 0f);
    }

    public String getModel() {
        return this.entityData.get(MODEL);
    }

    public void setModel(String model) {
        this.entityData.set(MODEL, model == null ? "" : model);
    }

    public float getYawLock() {
        return this.entityData.get(YAW_LOCK);
    }

    public void setYawLock(float yaw) {
        this.entityData.set(YAW_LOCK, yaw);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("solModel", getModel());
        tag.putFloat("solYawLock", getYawLock());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (typeModel.isEmpty() && tag.contains("solModel")) setModel(tag.getString("solModel"));
        if (tag.contains("solYawLock")) setYawLock(tag.getFloat("solYawLock"));
    }

    @Override
    public boolean isNoAi() {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BossSounds.hurtCustom(getModel());
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BossSounds.deathCustom(getModel());
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        EGGS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent ev)->{
            if(ev.getTabKey().location().toString().equals("minecraft:spawn_eggs"))
                EGGS.getEntries().forEach(egg->ev.accept(egg.get()));
        });
        bus.addListener((EntityAttributeCreationEvent ev) -> forEachType(type->
            ev.put(type, Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 400.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.SCALE, 1.0)
                .build())));
    }
}
