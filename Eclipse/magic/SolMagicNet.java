package sol.magic;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class SolMagicNet {
    private static String safeUtf(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }

    public record MagicStatePayload(
        String powerId,
        int activeSlot,
        float mana,
        float manaMax,
        int rpgLevel,
        double rpgXp,
        double rpgXpNext,
        float abilityPower,int mastery,
        boolean infiniteMana,
        int cd0, int cd1, int cd2, int cd3, int cd4, int masteryXp, int icons
    ) implements CustomPacketPayload {
        public static final Type<MagicStatePayload> ID = new Type<>(ResourceLocation.parse("solrpg:magic_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, MagicStatePayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.powerId == null ? "" : p.powerId, 64);
                buf.writeByte(p.activeSlot);
                buf.writeFloat(p.mana);
                buf.writeFloat(p.manaMax);
                buf.writeVarInt(p.rpgLevel);
                buf.writeDouble(p.rpgXp);
                buf.writeDouble(p.rpgXpNext);
                buf.writeFloat(p.abilityPower);buf.writeVarInt(p.mastery);
                buf.writeBoolean(p.infiniteMana);
                buf.writeVarInt(p.cd0);
                buf.writeVarInt(p.cd1);
                buf.writeVarInt(p.cd2);
                buf.writeVarInt(p.cd3);
                buf.writeVarInt(p.cd4);buf.writeByte(p.masteryXp);buf.writeVarInt(p.icons);
            },
            buf -> new MagicStatePayload(
                buf.readUtf(64),
                buf.readByte(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readVarInt(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),buf.readVarInt(),
                buf.readBoolean(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),buf.readUnsignedByte(),buf.readVarInt()
            )
        );
        public Type<MagicStatePayload> type() { return ID; }
    }

    public record MagicFailPayload(String message) implements CustomPacketPayload {
        public static final Type<MagicFailPayload> ID = new Type<>(ResourceLocation.parse("solrpg:magic_fail"));
        public static final StreamCodec<RegistryFriendlyByteBuf, MagicFailPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeUtf(p.message == null ? "" : p.message, 256),
            buf -> new MagicFailPayload(buf.readUtf(256))
        );
        public Type<MagicFailPayload> type() { return ID; }
    }

    public record MagicSlotPayload(int slot) implements CustomPacketPayload {
        public static final Type<MagicSlotPayload> ID = new Type<>(ResourceLocation.parse("solrpg:magic_slot"));
        public static final StreamCodec<RegistryFriendlyByteBuf, MagicSlotPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeByte(p.slot),
            buf -> new MagicSlotPayload(buf.readByte())
        );
        public Type<MagicSlotPayload> type() { return ID; }
    }

    public record MagicCastPayload(int slot) implements CustomPacketPayload {
        public static final Type<MagicCastPayload> ID = new Type<>(ResourceLocation.parse("solrpg:magic_cast"));
        public static final StreamCodec<RegistryFriendlyByteBuf, MagicCastPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeByte(p.slot),
            buf -> new MagicCastPayload(buf.readByte())
        );
        public Type<MagicCastPayload> type() { return ID; }
    }
    public record MagicChargeStartPayload(int slot,boolean shift) implements CustomPacketPayload {
        public static final Type<MagicChargeStartPayload> ID = new Type<>(ResourceLocation.parse("solrpg:charge_start"));
        public static final StreamCodec<RegistryFriendlyByteBuf, MagicChargeStartPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeByte(p.slot).writeBoolean(p.shift),
            buf -> new MagicChargeStartPayload(buf.readByte(),buf.readBoolean())
        );
        public Type<MagicChargeStartPayload> type() { return ID; }
    }    public record MagicChargeReleasePayload(int slot) implements CustomPacketPayload {
        public static final Type<MagicChargeReleasePayload> ID = new Type<>(ResourceLocation.parse("solrpg:charge_release"));
        public static final StreamCodec<RegistryFriendlyByteBuf, MagicChargeReleasePayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeByte(p.slot),
            buf -> new MagicChargeReleasePayload(buf.readByte())
        );
        public Type<MagicChargeReleasePayload> type() { return ID; }
    }
    public record MagicChargeCancelPayload(int caster,byte reason) implements CustomPacketPayload {
        public static final Type<MagicChargeCancelPayload> ID=new Type<>(ResourceLocation.parse("solrpg:charge_cancel"));
        static final StreamCodec<RegistryFriendlyByteBuf,MagicChargeCancelPayload> CODEC=StreamCodec.of(
          (b,m)->{b.writeVarInt(m.caster);b.writeByte(m.reason);},b->new MagicChargeCancelPayload(b.readVarInt(),b.readByte()));
        public Type<MagicChargeCancelPayload> type(){return ID;}
    }
    public record MagicChargeStatePayload(int caster,String powerId,int slot,int ticks,int maxTicks,int tier,double x,double y,double z) implements CustomPacketPayload {
        public static final Type<MagicChargeStatePayload> ID=new Type<>(ResourceLocation.parse("solrpg:charge_state"));
        static final StreamCodec<RegistryFriendlyByteBuf,MagicChargeStatePayload> CODEC=StreamCodec.of(
          (b,m)->{b.writeVarInt(m.caster);b.writeUtf(safeUtf(m.powerId, 64), 64);b.writeByte(m.slot);b.writeVarInt(m.ticks);b.writeVarInt(m.maxTicks);b.writeByte(m.tier);b.writeDouble(m.x);b.writeDouble(m.y);b.writeDouble(m.z);},
          b->new MagicChargeStatePayload(b.readVarInt(),b.readUtf(64),b.readByte(),b.readVarInt(),b.readVarInt(),b.readByte(),b.readDouble(),b.readDouble(),b.readDouble()));
        public Type<MagicChargeStatePayload> type(){return ID;}
    }


    public record CutVfxPayload(
        int castId,
        byte skillIndex,
        double ox, double oy, double oz,
        float fx, float fy, float fz,
        float rx, float ry, float rz,
        float range,
        float gameplayWidth,
        float visualWidth,
        float height,
        int durationTicks,
        long seed,
        String extraData
    ) implements CustomPacketPayload {
        public static final Type<CutVfxPayload> ID = new Type<>(ResourceLocation.parse("solrpg:cut_vfx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CutVfxPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.castId);
                buf.writeByte(p.skillIndex);
                buf.writeDouble(p.ox);
                buf.writeDouble(p.oy);
                buf.writeDouble(p.oz);
                buf.writeFloat(p.fx);
                buf.writeFloat(p.fy);
                buf.writeFloat(p.fz);
                buf.writeFloat(p.rx);
                buf.writeFloat(p.ry);
                buf.writeFloat(p.rz);
                buf.writeFloat(p.range);
                buf.writeFloat(p.gameplayWidth);
                buf.writeFloat(p.visualWidth);
                buf.writeFloat(p.height);
                buf.writeVarInt(p.durationTicks);
                buf.writeLong(p.seed);
                buf.writeUtf(p.extraData == null ? "" : p.extraData, 2048);
            },
            buf -> new CutVfxPayload(
                buf.readVarInt(),
                buf.readByte(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readVarInt(),
                buf.readLong(),
                buf.readUtf(2048)
            )
        );
        public Type<CutVfxPayload> type() { return ID; }
    }

    public record CutHitFxPayload(
        byte kind,
        double x, double y, double z,
        float nx, float ny, float nz
    ) implements CustomPacketPayload {
        public static final byte KIND_COLD_SPARK = 0;
        public static final byte KIND_RED_SPARK = 1;
        public static final byte KIND_STONE_DUST = 2;

        public static final Type<CutHitFxPayload> ID = new Type<>(ResourceLocation.parse("solrpg:cut_hit_fx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CutHitFxPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeByte(p.kind);
                buf.writeDouble(p.x);
                buf.writeDouble(p.y);
                buf.writeDouble(p.z);
                buf.writeFloat(p.nx);
                buf.writeFloat(p.ny);
                buf.writeFloat(p.nz);
            },
            buf -> new CutHitFxPayload(
                buf.readByte(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readFloat()
            )
        );
        public Type<CutHitFxPayload> type() { return ID; }
    }

    public record CutStopPayload(int castId) implements CustomPacketPayload {
        public static final Type<CutStopPayload> ID = new Type<>(ResourceLocation.parse("solrpg:cut_stop"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CutStopPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeVarInt(p.castId),
            buf -> new CutStopPayload(buf.readVarInt())
        );
        public Type<CutStopPayload> type() { return ID; }
    }

    public record RaceEvolveFxPayload(int entityId,int race,int tier,long seed,boolean isSelf,boolean preview) implements CustomPacketPayload {
        public static final Type<RaceEvolveFxPayload> ID=new Type<>(ResourceLocation.parse("solrpg:race_evolve_fx"));
        public static final StreamCodec<RegistryFriendlyByteBuf,RaceEvolveFxPayload> CODEC=StreamCodec.of(
            (b,m)->{b.writeVarInt(m.entityId);b.writeByte(m.race);b.writeByte(m.tier);b.writeLong(m.seed);b.writeBoolean(m.isSelf);b.writeBoolean(m.preview);},
            b->new RaceEvolveFxPayload(b.readVarInt(),b.readUnsignedByte(),b.readUnsignedByte(),b.readLong(),b.readBoolean(),b.readBoolean()));
        public Type<RaceEvolveFxPayload> type(){return ID;}
    }

    public record AwakenFxPayload(int entityId, String powerId, long seed, boolean isSelf) implements CustomPacketPayload {
        public static final Type<AwakenFxPayload> ID = new Type<>(ResourceLocation.parse("solrpg:awaken_fx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, AwakenFxPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeUtf(p.powerId == null ? "" : p.powerId, 64);
                buf.writeLong(p.seed);
                buf.writeBoolean(p.isSelf);
            },
            buf -> new AwakenFxPayload(
                buf.readVarInt(),
                buf.readUtf(64),
                buf.readLong(),
                buf.readBoolean()
            )
        );
        public Type<AwakenFxPayload> type() { return ID; }
    }

    public record FateConfirmPayload(String currentPowerName, String candidatesCsv, boolean mainHand) implements CustomPacketPayload {
        public static final Type<FateConfirmPayload> ID = new Type<>(ResourceLocation.parse("solrpg:fate_confirm"));
        public static final StreamCodec<RegistryFriendlyByteBuf, FateConfirmPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.currentPowerName == null ? "" : p.currentPowerName, 128);
                buf.writeUtf(p.candidatesCsv == null ? "" : p.candidatesCsv, 1024);
                buf.writeBoolean(p.mainHand);
            },
            buf -> new FateConfirmPayload(buf.readUtf(128), buf.readUtf(1024), buf.readBoolean())
        );
        public Type<FateConfirmPayload> type() { return ID; }
    }

    public record FateConfirmActionPayload(boolean mainHand) implements CustomPacketPayload {
        public static final Type<FateConfirmActionPayload> ID = new Type<>(ResourceLocation.parse("solrpg:fate_confirm_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, FateConfirmActionPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeBoolean(p.mainHand),
            buf -> new FateConfirmActionPayload(buf.readBoolean())
        );
        public Type<FateConfirmActionPayload> type() { return ID; }
    }

    public record FateRerollFxPayload(int entityId, int oldColor, String newPowerId, long seed, boolean isSelf, String pool) implements CustomPacketPayload {
        public static final Type<FateRerollFxPayload> ID = new Type<>(ResourceLocation.parse("solrpg:fate_reroll_fx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, FateRerollFxPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeInt(p.oldColor);
                buf.writeUtf(safeUtf(p.pool, 1024), 1024);
                buf.writeUtf(safeUtf(p.newPowerId, 64), 64);
                buf.writeLong(p.seed);
                buf.writeBoolean(p.isSelf);
            },
            buf -> {
                int entity=buf.readVarInt(), color=buf.readInt();
                String pool=buf.readUtf(1024);
                return new FateRerollFxPayload(entity,color,buf.readUtf(64),buf.readLong(),buf.readBoolean(),pool);
            }
        );
        public Type<FateRerollFxPayload> type() { return ID; }
    }

    public record GravityVfxPayload(int castId, byte skillIndex, double x, double y, double z, float startY, float rHit, float rVis, int durationTicks, long seed) implements CustomPacketPayload {
        public static final Type<GravityVfxPayload> ID = new Type<>(ResourceLocation.parse("solrpg:gravity_vfx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, GravityVfxPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.castId); buf.writeByte(p.skillIndex);
                buf.writeDouble(p.x); buf.writeDouble(p.y); buf.writeDouble(p.z);
                buf.writeFloat(p.startY); buf.writeFloat(p.rHit); buf.writeFloat(p.rVis);
                buf.writeVarInt(p.durationTicks); buf.writeLong(p.seed);
            },
            buf -> new GravityVfxPayload(buf.readVarInt(), buf.readByte(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt(), buf.readLong())
        );
        public Type<GravityVfxPayload> type() { return ID; }
    }

    public record NaturalVfxPayload(
        int caster, int castId, String powerId, byte skillIndex,
        double ox, double oy, double oz,
        double tx, double ty, double tz,
        float fx, float fz, float rHit, float rVis, int durationTicks, long seed
    ) implements CustomPacketPayload {
        public static final Type<NaturalVfxPayload> ID = new Type<>(ResourceLocation.parse("solrpg:natural_vfx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, NaturalVfxPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.caster); buf.writeVarInt(p.castId);
                buf.writeUtf(p.powerId == null ? "" : p.powerId, 48);
                buf.writeByte(p.skillIndex);
                buf.writeDouble(p.ox); buf.writeDouble(p.oy); buf.writeDouble(p.oz);
                buf.writeDouble(p.tx); buf.writeDouble(p.ty); buf.writeDouble(p.tz);
                buf.writeFloat(p.fx); buf.writeFloat(p.fz);
                buf.writeFloat(p.rHit); buf.writeFloat(p.rVis);
                buf.writeVarInt(p.durationTicks); buf.writeLong(p.seed);
            },
            buf -> new NaturalVfxPayload(
                buf.readVarInt(), buf.readVarInt(), buf.readUtf(48), buf.readByte(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readVarInt(), buf.readLong()
            )
        );
        public Type<NaturalVfxPayload> type() { return ID; }
    }

    public record V3VfxPayload(
        int caster, int castId, String powerId, byte skillIndex, byte phase,
        double ox, double oy, double oz,
        double tx, double ty, double tz,
        float fx, float fy, float fz,
        float rHit, float rVis, int durationTicks, long seed, String extra
    ) implements CustomPacketPayload {
        public static final Type<V3VfxPayload> ID = new Type<>(ResourceLocation.parse("solrpg:v3_vfx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, V3VfxPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.caster); buf.writeVarInt(p.castId);
                buf.writeUtf(p.powerId == null ? "" : p.powerId, 48);
                buf.writeByte(p.skillIndex); buf.writeByte(p.phase);
                buf.writeDouble(p.ox); buf.writeDouble(p.oy); buf.writeDouble(p.oz);
                buf.writeDouble(p.tx); buf.writeDouble(p.ty); buf.writeDouble(p.tz);
                buf.writeFloat(p.fx); buf.writeFloat(p.fy); buf.writeFloat(p.fz);
                buf.writeFloat(p.rHit); buf.writeFloat(p.rVis);
                buf.writeVarInt(p.durationTicks); buf.writeLong(p.seed);
                buf.writeUtf(p.extra == null ? "" : p.extra, 512);
            },
            buf -> new V3VfxPayload(
                buf.readVarInt(), buf.readVarInt(), buf.readUtf(48), buf.readByte(), buf.readByte(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readFloat(),
                buf.readVarInt(), buf.readLong(), buf.readUtf(512)
            )
        );
        public Type<V3VfxPayload> type() { return ID; }
    }

    public record V3HudStatePayload(
        String diChatSample, String diChatCoat,
        int sealReadyCount, int sealTriggeredCount,
        float debtTotal, float debtNextTick, boolean debugOverlay
    ) implements CustomPacketPayload {
        public static final Type<V3HudStatePayload> ID = new Type<>(ResourceLocation.parse("solrpg:v3_hud"));
        public static final StreamCodec<RegistryFriendlyByteBuf, V3HudStatePayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.diChatSample == null ? "" : p.diChatSample, 16);
                buf.writeUtf(p.diChatCoat == null ? "" : p.diChatCoat, 16);
                buf.writeVarInt(p.sealReadyCount); buf.writeVarInt(p.sealTriggeredCount);
                buf.writeFloat(p.debtTotal); buf.writeFloat(p.debtNextTick);
                buf.writeBoolean(p.debugOverlay);
            },
            buf -> new V3HudStatePayload(
                buf.readUtf(16), buf.readUtf(16),
                buf.readVarInt(), buf.readVarInt(),
                buf.readFloat(), buf.readFloat(), buf.readBoolean()
            )
        );
        public Type<V3HudStatePayload> type() { return ID; }
    }

    // A positive slot animates a validated cast, zero marks a confirmed impact.
    public record Wing(byte mode) implements CustomPacketPayload {
        static final Type<Wing> ID=new Type<>(ResourceLocation.parse("solrpg:wing"));
        static final StreamCodec<RegistryFriendlyByteBuf,Wing> CODEC=StreamCodec.of((b,m)->b.writeByte(m.mode),b->new Wing(b.readByte()));
        public Type<Wing> type(){return ID;}
    }

    public record MarkFx(int caster,int target,int kind,int count,int ticks) implements CustomPacketPayload {
        static final Type<MarkFx> ID=new Type<>(ResourceLocation.parse("solrpg:mark_fx"));
        static final StreamCodec<RegistryFriendlyByteBuf,MarkFx> CODEC=StreamCodec.of(
            (b,m)->{b.writeVarInt(m.caster);b.writeVarInt(m.target);b.writeByte(m.kind);b.writeByte(m.count);b.writeVarInt(m.ticks);},
            b->new MarkFx(b.readVarInt(),b.readVarInt(),b.readByte(),b.readByte(),b.readVarInt()));
        public Type<MarkFx> type(){return ID;}
    }
    public record Motion(int caster,String power,int slot,int victim) implements CustomPacketPayload {
        static final Type<Motion> ID=new Type<>(ResourceLocation.parse("solrpg:motion"));
        static final StreamCodec<RegistryFriendlyByteBuf,Motion> CODEC=StreamCodec.of(
            (b,p)->{ b.writeVarInt(p.caster); b.writeUtf(safeUtf(p.power, 48), 48); b.writeByte(p.slot); b.writeVarInt(p.victim); },
            b->new Motion(b.readVarInt(),b.readUtf(48),b.readByte(),b.readVarInt()));
        public Type<Motion> type(){return ID;}
    }
    static void hit(ServerPlayer p,net.minecraft.world.entity.LivingEntity target){
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(p.serverLevel(),null,
            target.getX(),target.getY(),target.getZ(),40,new Motion(p.getId(),SolPlayerMagic.getPowerId(p),0,target.getId()));
    }

    public record GuardFxPayload(
        int defenderId, int attackerId, byte kind, boolean bossHit,
        double x, double y, double z, float nx, float ny, float nz
    ) implements CustomPacketPayload {
        public static final Type<GuardFxPayload> ID = new Type<>(ResourceLocation.parse("solrpg:guard_fx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, GuardFxPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.defenderId); buf.writeVarInt(p.attackerId);
                buf.writeByte(p.kind); buf.writeBoolean(p.bossHit);
                buf.writeDouble(p.x); buf.writeDouble(p.y); buf.writeDouble(p.z);
                buf.writeFloat(p.nx); buf.writeFloat(p.ny); buf.writeFloat(p.nz);
            },
            buf -> new GuardFxPayload(
                buf.readVarInt(), buf.readVarInt(), buf.readByte(), buf.readBoolean(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readFloat()
            )
        );
        public Type<GuardFxPayload> type() { return ID; }
    }

    private static final java.util.Map<java.util.UUID, long[]> LAST_GUARD_FX = new java.util.concurrent.ConcurrentHashMap<>();

    public static void clearGuardState() {
        LAST_GUARD_FX.clear();
    }

    public static void emitGuardFx(ServerPlayer defender, net.minecraft.world.entity.Entity attacker, byte kind, boolean bossHit) {
        if (defender == null || !defender.isAlive()) return;
        long now = defender.serverLevel().getGameTime();
        java.util.UUID uid = defender.getUUID();
        long[] prev = LAST_GUARD_FX.get(uid);
        if (prev != null && !sol.GuardFxRules.shouldEmit(prev[0], (byte) prev[1], now, kind)) return;
        if (LAST_GUARD_FX.size() > 256) {
            LAST_GUARD_FX.entrySet().removeIf(e -> now - e.getValue()[0] > 40L || now < e.getValue()[0]);
        }
        LAST_GUARD_FX.put(uid, new long[]{now, kind});

        net.minecraft.world.phys.Vec3 dir = defender.getLookAngle();
        if (dir.lengthSqr() < 1e-4) dir = new net.minecraft.world.phys.Vec3(0.0, 0.0, 1.0);
        else dir = dir.normalize();
        net.minecraft.world.phys.Vec3 chest = defender.position().add(0.0, defender.getBbHeight() * 0.62, 0.0);
        if (attacker != null && attacker != defender) {
            net.minecraft.world.phys.Vec3 toAttacker = attacker.position().add(0.0, attacker.getBbHeight() * 0.5, 0.0).subtract(chest);
            if (toAttacker.lengthSqr() > 1e-4) dir = toAttacker.normalize();
        }
        net.minecraft.world.phys.Vec3 impact = chest.add(dir.scale(0.65));

        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(
            defender.serverLevel(), null, impact.x, impact.y, impact.z, sol.GuardFxRules.BROADCAST_RANGE,
            new GuardFxPayload(defender.getId(), attacker == null ? -1 : attacker.getId(), kind, bossHit,
                impact.x, impact.y, impact.z, (float) dir.x, (float) dir.y, (float) dir.z)
        );

        var lvl = defender.serverLevel();
        float jitter = defender.getRandom().nextFloat();
        if (kind == sol.GuardFxRules.PARRY) {
            lvl.playSound(null, impact.x, impact.y, impact.z, net.minecraft.sounds.SoundEvents.ANVIL_LAND,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.36f, 1.85f + jitter * 0.08f);
            lvl.playSound(null, impact.x, impact.y, impact.z, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.50f, 1.48f + jitter * 0.08f);
            lvl.playSound(null, impact.x, impact.y, impact.z, net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_CRIT,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.38f, 1.35f);
        } else if (kind == sol.GuardFxRules.BREAK) {
            lvl.playSound(null, impact.x, impact.y, impact.z, net.minecraft.sounds.SoundEvents.SHIELD_BREAK,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.95f, 0.85f);
            lvl.playSound(null, impact.x, impact.y, impact.z, net.minecraft.sounds.SoundEvents.GLASS_BREAK,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.40f, 0.75f);
        } else {
            lvl.playSound(null, impact.x, impact.y, impact.z, net.minecraft.sounds.SoundEvents.SHIELD_BLOCK,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.80f, 0.95f + jitter * 0.10f);
        }
    }

    public static void interrupt(ServerPlayer p){ChargeSystem.cancel(p);}
    public static void register(PayloadRegistrar reg) {
        reg.playToServer(Wing.ID,Wing.CODEC,(msg,ctx)->{if(ctx.player() instanceof ServerPlayer p&&!sol.BossRevive.busy(p))BeastPowersServer.wing(p,msg.mode());});
        reg.playToClient(MarkFx.ID,MarkFx.CODEC,(msg,ctx)->MarkRenderer.accept(msg));
        reg.playToClient(Motion.ID,Motion.CODEC,(msg,ctx)->{
            if(msg.slot()>0&&BeastPowersServer.POWER_IDS.contains(msg.power())) BeastModel.action(msg);
            if(msg.slot()==11&&"sol_ho_linh".equals(msg.power())) SpiritAnimState.triggerCounter(msg.caster());
            if(msg.slot()==12&&"sol_ho_linh".equals(msg.power())) SpiritAnimState.triggerGuardTap(msg.caster());
            SpellMotion.accept(msg);
        });
        reg.playToClient(GuardFxPayload.ID, GuardFxPayload.CODEC, (msg, ctx) -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) SolMagicClient.onGuardFx(msg);
        });
        reg.versioned("6").playToClient(MagicStatePayload.ID, MagicStatePayload.CODEC, (msg, ctx) -> SolMagicClientState.apply(msg));
        reg.playToClient(MagicFailPayload.ID, MagicFailPayload.CODEC, (msg, ctx) -> SolMagicClientState.onFail(msg.message()));
        reg.playToServer(MagicSlotPayload.ID, MagicSlotPayload.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) SolPlayerMagic.setActiveSlot(sp, msg.slot());
        });
        reg.playToServer(MagicCastPayload.ID, MagicCastPayload.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) ChargeSystem.start(sp,msg.slot());
        });
        reg.versioned("5").playToServer(MagicChargeStartPayload.ID,MagicChargeStartPayload.CODEC,(m,c)->ChargeSystem.start((ServerPlayer)c.player(),m.slot(),m.shift()));
        reg.playToServer(MagicChargeReleasePayload.ID,MagicChargeReleasePayload.CODEC,(m,c)->ChargeSystem.release((ServerPlayer)c.player(),m.slot()));
        reg.playToClient(MagicChargeStatePayload.ID,MagicChargeStatePayload.CODEC,(m,c)->ChargeFx.update(m));
        reg.playBidirectional(MagicChargeCancelPayload.ID,MagicChargeCancelPayload.CODEC,(m,c)->{
            if(c.player() instanceof ServerPlayer p) ChargeSystem.cancel(p);
            else if(net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) SolMagicClient.onChargeCancel(m);
        });
        reg.playToClient(CutVfxPayload.ID, CutVfxPayload.CODEC, (msg, ctx) -> SolMagicClient.onCutVfx(msg));
        reg.playToClient(CutHitFxPayload.ID, CutHitFxPayload.CODEC, (msg, ctx) -> SolMagicClient.onCutHitFx(msg));
        reg.playToClient(CutStopPayload.ID, CutStopPayload.CODEC, (msg, ctx) -> SolMagicClient.onCutStop(msg));
        reg.playToClient(RaceEvolveFxPayload.ID,RaceEvolveFxPayload.CODEC,(msg,ctx)->AwakenClientFx.evolve(msg));
        reg.playToClient(AwakenFxPayload.ID, AwakenFxPayload.CODEC, (msg, ctx) -> AwakenClientFx.start(msg));
        reg.playToClient(FateConfirmPayload.ID, FateConfirmPayload.CODEC, (msg, ctx) -> FateConfirmScreen.open(msg));
        reg.playToServer(FateConfirmActionPayload.ID, FateConfirmActionPayload.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) FateSealServer.confirmReroll(sp, msg.mainHand());
        });
        reg.playToClient(FateRerollFxPayload.ID, FateRerollFxPayload.CODEC, (msg, ctx) -> FateRerollClientFx.start(msg));
        reg.playToClient(GravityVfxPayload.ID, GravityVfxPayload.CODEC, (msg, ctx) -> GravityRenderer.addCast(msg));
        reg.playToClient(NaturalVfxPayload.ID, NaturalVfxPayload.CODEC, (msg, ctx) -> NaturalPowersRenderer.addCast(msg));
        reg.playToClient(V3VfxPayload.ID, V3VfxPayload.CODEC, (msg, ctx) -> V3PowersRenderer.addCast(msg));
        reg.playToClient(V3HudStatePayload.ID, V3HudStatePayload.CODEC, (msg, ctx) -> V3PowersRenderer.updateHud(msg));
    }
}
