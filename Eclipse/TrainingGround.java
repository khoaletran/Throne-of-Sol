package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.utils.AttackResult;

final class TrainingGround {
    static final class Session {
        int stage = 1; // 1: Guard, 2: Dash, 3: Sparring
        int progress = 0;
        int cycle = 0;
        int debounce = 0;
        boolean swung = false;
        UUID trainerId;
        BlockPos origin;
    }

    static final Map<UUID, Session> sessions = new HashMap<>();

    static void install() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(TrainingGround::tickServer);
        bus.addListener(TrainingGround::onLivingDamagePre);
        bus.addListener(TrainingGround::onLivingDeath);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) cleanup(p, p.serverLevel());
        });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) cleanup(p, p.server.getLevel(e.getFrom()));
        });
        bus.addListener((ServerStoppedEvent e) -> sessions.clear());

        EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME.registerContextAwareEvent((ev, ctx) -> {
            if (!(ev.getEntityPatch().getOriginal() instanceof ServerPlayer p)) return;
            Session s = sessions.get(p.getUUID());
            if (s == null || s.stage != 1) return;
            Entity src = ev.getDamageSource().getEntity();
            if (src == null || !src.getTags().contains("sol_trainer")) return;
            if (ev.getResult() == AttackResult.ResultType.BLOCKED || ev.isParried()) {
                if (s.debounce <= 0) {
                    s.progress++;
                    s.debounce = 15;
                    p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 1.15f);
                    p.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1.1, p.getZ(), 18, 0.4, 0.5, 0.4, 0.08);
                    p.displayClientMessage(Component.literal("§a✦ Đỡ thành công! (" + s.progress + "/2)"), false);
                    if (s.progress >= 2) advanceToStage2(p, s);
                }
            }
        }, -1);

        EpicFightEventHooks.Entity.ON_DODGE.registerEvent(ev -> {
            if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p) {
                tryCountDash(p);
            }
        });

        EpicFightEventHooks.Player.CAST_SKILL.registerEvent(ev -> {
            if (!(ev.getPlayerPatch().getOriginal() instanceof ServerPlayer p)) return;
            var skill = ev.getSkillContainer().getSkill();
            if (skill == null) return;
            String cat = String.valueOf(skill.getCategory()).toLowerCase(Locale.ROOT);
            String id = String.valueOf(skill.getRegistryName()).toLowerCase(Locale.ROOT);
            if (cat.contains("dodge") || id.contains("roll") || id.contains("dodge") || id.contains("step")) {
                tryCountDash(p);
            }
        });
    }

    static void tryCountDash(ServerPlayer p) {
        Session s = sessions.get(p.getUUID());
        if (s == null || s.stage != 2 || s.debounce > 0) return;
        Entity trainer = p.serverLevel().getEntity(s.trainerId);
        if (trainer == null || !trainer.isAlive() || trainer.distanceToSqr(p) > 64.0) return;
        s.progress++;
        s.debounce = 20;
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9f, 1.35f);
        p.serverLevel().sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.5, p.getZ(), 16, 0.45, 0.25, 0.45, 0.05);
        p.displayClientMessage(Component.literal("§b✦ Dash né thành công! (" + s.progress + "/2)"), false);
        if (s.progress >= 2) advanceToStage3(p, s);
    }

    static void ensureKael(ServerPlayer p, ServerLevel overworld, BlockPos villageStone) {
        if (villageStone == null || !overworld.dimension().equals(Level.OVERWORLD)) return;
        var existing = overworld.getEntities(p, new net.minecraft.world.phys.AABB(villageStone).inflate(32.0), e -> e.getTags().contains("kael"));
        if (!existing.isEmpty()) {
            if (p.tickCount % 20 == 0) {
                for (Entity e : existing) {
                    if (e.distanceToSqr(p) <= 100.0 && e instanceof LivingEntity le) {
                        le.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
                    }
                }
            }
            return;
        }
        BlockPos spawnPos = findSafeSpot(overworld, villageStone);
        String nbt = "{Tags:[\"kael\",\"df_npc\",\"astra_npc\"],CustomName:'{\"text\":\"Kael • Thầy giữ kiếm\",\"color\":\"gold\"}',CustomNameVisible:1b,VariantType:\"KNIGHT_02\",Invulnerable:1b,PersistenceRequired:1b,NoAI:1b,Silent:1b,Rotation:[0f,0f],"
            + "ArmorItems:[{id:\"fantasy_armor:eclipse_soldier_boots\",count:1},{id:\"fantasy_armor:eclipse_soldier_leggings\",count:1},{id:\"fantasy_armor:eclipse_soldier_chestplate\",count:1},{id:\"fantasy_armor:eclipse_soldier_helmet\",count:1}],"
            + "HandItems:[{id:\"simplyswords:brimstone_claymore\",count:1},{id:\"minecraft:shield\",count:1}]}";
        Sol.cmd(p, "execute in minecraft:overworld positioned " + spawnPos.getX() + " " + spawnPos.getY() + " " + spawnPos.getZ() + " run summon easy_npc:humanoid ~ ~ ~ " + nbt);
    }

    static BlockPos findSafeSpot(ServerLevel l, BlockPos center) {
        for (int[] off : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}, {4, 2}, {-4, 2}}) {
            BlockPos pos = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center.offset(off[0], 0, off[1]));
            if (l.getBlockState(pos).isAir() && l.getBlockState(pos.above()).isAir() && l.getBlockState(pos.below()).isFaceSturdy(l, pos.below(), net.minecraft.core.Direction.UP)) {
                return pos;
            }
        }
        return l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center.offset(3, 0, 0));
    }

    static boolean hasMeleeWeapon(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (!st.isEmpty() && (st.getItem() instanceof SwordItem || BuiltInRegistries.ITEM.getKey(st.getItem()).getNamespace().equals("epicfight"))) {
                return true;
            }
        }
        return false;
    }

    static Item itemOr(String id, Item fallback) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return it == Items.AIR ? fallback : it;
    }

    static void sendTitle(ServerPlayer p, String title, String subtitle) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 45, 10));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title)));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(subtitle)));
    }

    static void start(ServerPlayer p, Entity kael) {
        ServerLevel lvl = p.serverLevel();
        if (!lvl.dimension().equals(Level.OVERWORLD)) {
            p.displayClientMessage(Component.literal("§cChỉ tập luyện cùng Kael tại Hạ Giới (Overworld)."), true);
            return;
        }
        cleanup(p, lvl);

        Sol.cmd(p, "epicfight skill add @s guard epicfight:guard");
        Sol.cmd(p, "epicfight skill add @s dodge epicfight:roll");
        Sol.cmd(p, "epicfight skill add @s guard epicfight:parrying");
        if (!hasMeleeWeapon(p)) {
            p.getInventory().add(new ItemStack(itemOr("epicfight:iron_longsword", Items.IRON_SWORD)));
        }

        Vec3 dir = p.getLookAngle();
        Vec3 flat = new Vec3(dir.x, 0, dir.z);
        if (flat.lengthSqr() < 0.01) flat = new Vec3(0, 0, 1);
        flat = flat.normalize();
        BlockPos approx = BlockPos.containing(p.getX() + flat.x * 2.5, p.getY(), p.getZ() + flat.z * 2.5);
        BlockPos sp = lvl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, approx);
        if (Math.abs(sp.getY() - p.getY()) > 4) sp = p.blockPosition();

        Zombie trainer = EntityType.ZOMBIE.create(lvl);
        if (trainer == null) return;
        trainer.setBaby(false);
        trainer.setPersistenceRequired();
        trainer.addTag("sol_trainer");
        trainer.addTag("astra_npc");
        trainer.addTag("sol_tr_" + p.getUUID());
        trainer.setCustomName(Component.literal("§6Phân Thân Thầy Kael"));
        trainer.setCustomNameVisible(true);
        trainer.setNoAi(true);
        trainer.setInvulnerable(true);
        trainer.moveTo(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, p.getYRot() + 180f, 0f);
        trainer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_helmet", Items.IRON_HELMET)));
        trainer.setItemSlot(EquipmentSlot.CHEST, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_chestplate", Items.IRON_CHESTPLATE)));
        trainer.setItemSlot(EquipmentSlot.LEGS, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_leggings", Items.IRON_LEGGINGS)));
        trainer.setItemSlot(EquipmentSlot.FEET, new ItemStack(itemOr("fantasy_armor:eclipse_soldier_boots", Items.IRON_BOOTS)));
        trainer.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(itemOr("epicfight:iron_longsword", Items.IRON_SWORD)));
        trainer.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        for (EquipmentSlot slot : EquipmentSlot.values()) trainer.setDropChance(slot, 0.0f);
        trainer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 24000, 0, false, false));
        trainer.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 24000, 0, false, false));
        lvl.addFreshEntity(trainer);

        Session s = new Session();
        s.trainerId = trainer.getUUID();
        s.origin = sp;
        sessions.put(p.getUUID(), s);

        sendTitle(p, "§6BÀI 1/3 • ĐỠ ĐÒN", "§fNhấn §e[R] §fsang Chiến đấu • Giữ §e[Chuột Phải] §fkhi thầy vung kiếm!");
        p.displayClientMessage(Component.literal("§6Kael • Bài 1: Nhấn [R] bật Chiến đấu, cầm kiếm và giữ [Chuột Phải] khi ta vung đòn (0 sát thương)."), false);
    }

    static void advanceToStage2(ServerPlayer p, Session s) {
        s.stage = 2;
        s.progress = 0;
        s.cycle = 0;
        s.swung = false;
        s.debounce = 15;
        sendTitle(p, "§bBÀI 2/3 • DASH / LÁCH", "§fNhấn §e[Left Alt] §fcùng §e[WASD] §fđể lách né đòn!");
        p.displayClientMessage(Component.literal("§bKael • Tốt lắm! Bài 2: Nhấn [Left Alt] + [WASD] để Dash né kiếm (0 sát thương)."), false);
    }

    static void advanceToStage3(ServerPlayer p, Session s) {
        s.stage = 3;
        s.progress = 0;
        s.cycle = 0;
        s.debounce = 0;
        Entity ent = p.serverLevel().getEntity(s.trainerId);
        if (ent instanceof Zombie trainer) {
            trainer.setNoAi(false);
            trainer.setInvulnerable(false);
            var maxHp = trainer.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null) maxHp.setBaseValue(60.0);
            var atk = trainer.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atk != null) atk.setBaseValue(3.0);
            var spd = trainer.getAttribute(Attributes.MOVEMENT_SPEED);
            if (spd != null) spd.setBaseValue(0.28);
            trainer.setHealth(60.0f);
            trainer.setTarget(p);
        }
        sendTitle(p, "§cBÀI 3/3 • THỰC CHIẾN", "§fDùng Đỡ [Chuột Phải], Dash [Left Alt] và đánh bại Thầy Kael!");
        p.displayClientMessage(Component.literal("§cKael • Bài cuối: Hãy dùng Đỡ đòn và Dash vừa học để đánh bại Phân Thân của ta!"), false);
    }

    static void tickServer(ServerTickEvent.Post e) {
        if (sessions.isEmpty()) return;
        MinecraftServer server = e.getServer();
        var it = sessions.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(entry.getKey());
            Session s = entry.getValue();
            if (p == null || !p.isAlive() || !p.level().dimension().equals(Level.OVERWORLD)) {
                if (p != null) discardTrainer(p.serverLevel(), s.trainerId);
                it.remove();
                continue;
            }
            ServerLevel lvl = p.serverLevel();
            Entity ent = lvl.getEntity(s.trainerId);
            if (!(ent instanceof Zombie trainer) || !trainer.isAlive() || trainer.distanceToSqr(p) > 1296.0) {
                if (ent != null) ent.discard();
                it.remove();
                p.displayClientMessage(Component.literal("§eĐã rời khỏi khu vực tập luyện cùng Kael."), true);
                continue;
            }
            if (s.debounce > 0) s.debounce--;
            if (s.stage <= 2) {
                trainer.clearFire();
                trainer.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
                if (trainer.distanceToSqr(p) > 12.0) {
                    Vec3 dir = new Vec3(p.getX() - trainer.getX(), 0, p.getZ() - trainer.getZ());
                    if (dir.lengthSqr() > 0.01) {
                        dir = dir.normalize();
                        BlockPos np = lvl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(p.getX() - dir.x * 2.4, p.getY(), p.getZ() - dir.z * 2.4));
                        if (Math.abs(np.getY() - p.getY()) <= 3) trainer.teleportTo(np.getX() + 0.5, np.getY(), np.getZ() + 0.5);
                    }
                }
                s.cycle++;
                if (s.cycle == 30) {
                    s.swung = false;
                    lvl.playSound(null, trainer.blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.HOSTILE, 1.0f, 1.4f);
                    lvl.sendParticles(ParticleTypes.CRIT, trainer.getX(), trainer.getY() + 1.3, trainer.getZ(), 10, 0.35, 0.35, 0.35, 0.05);
                    String warn = s.stage == 1
                        ? "§e✦ THẦY SẮP RA ĐÒN — GIỮ [CHUỘT PHẢI] ĐỂ ĐỠ! ✦"
                        : "§b✦ THẦY SẮP VUNG KIẾM — NHẤN [LEFT ALT] + [WASD] ĐỂ DASH! ✦";
                    p.displayClientMessage(Component.literal(warn), true);
                } else if (s.cycle >= 46 && !s.swung) {
                    s.swung = true;
                    trainer.swing(InteractionHand.MAIN_HAND);
                    if (trainer.distanceToSqr(p) <= 30.25) {
                        p.hurt(trainer.damageSources().mobAttack(trainer), 1.0f);
                    }
                } else if (s.cycle >= 55) {
                    s.cycle = 0;
                    s.swung = false;
                } else if (s.cycle < 30 && p.tickCount % 10 == 0) {
                    String bar = s.stage == 1
                        ? "§6[Bài 1/3 • Đỡ Đòn: " + s.progress + "/2] §fNhấn §e[R] §f(Chiến đấu) → Giữ §e[Chuột Phải] §fđể đỡ (0 dmg)"
                        : "§b[Bài 2/3 • Dash/Lách: " + s.progress + "/2] §fNhấn §e[Left Alt] §f+ §e[WASD] §fđể né đòn (0 dmg)";
                    p.displayClientMessage(Component.literal(bar), true);
                }
            } else {
                trainer.clearFire();
                if (trainer.getTarget() != p) trainer.setTarget(p);
                if (p.tickCount % 10 == 0) {
                    p.displayClientMessage(Component.literal("§c[Bài 3/3 • Đấu Thử] §fHP Phân Thân Thầy Kael: §e" + (int) Math.ceil(trainer.getHealth()) + "/60"), true);
                }
            }
        }
    }

    static void onLivingDamagePre(LivingDamageEvent.Pre ev) {
        if (!(ev.getEntity() instanceof ServerPlayer p)) return;
        Entity src = ev.getSource().getEntity();
        if (src == null || !src.getTags().contains("sol_trainer")) return;
        Session s = sessions.get(p.getUUID());
        if (s == null) {
            ev.setNewDamage(0.0f);
            return;
        }
        if (s.stage <= 2) {
            ev.setNewDamage(0.0f);
            if (s.stage == 1 && s.debounce <= 0) {
                p.displayClientMessage(Component.literal("§eChưa đỡ được! Bật Chiến đấu [R], cầm kiếm và giữ [Chuột Phải]."), true);
            }
        } else if (p.getHealth() - ev.getNewDamage() <= 3.0f) {
            ev.setNewDamage(0.0f);
            p.setHealth(p.getMaxHealth());
            if (src instanceof Zombie trainer) {
                trainer.setHealth(60.0f);
                Vec3 away = trainer.position().subtract(p.position());
                if (away.lengthSqr() > 0.01) {
                    away = away.normalize().scale(4.0);
                    trainer.setDeltaMovement(away.x, 0.25, away.z);
                }
            }
            p.displayClientMessage(Component.literal("§eKael • Khá lắm! Hít thở rồi đánh lại nhé!"), false);
        }
    }

    static void onLivingDeath(LivingDeathEvent ev) {
        LivingEntity dead = ev.getEntity();
        if (!dead.getTags().contains("sol_trainer")) return;
        dead.skipDropExperience();
        UUID ownerId = null;
        for (String tag : dead.getTags()) {
            if (tag.startsWith("sol_tr_")) {
                try { ownerId = UUID.fromString(tag.substring(7)); } catch (IllegalArgumentException ignored) {}
            }
        }
        if (ownerId == null) return;
        Session s = sessions.remove(ownerId);
        if (s == null || !(dead.level() instanceof ServerLevel lvl)) return;
        ServerPlayer p = lvl.getServer().getPlayerList().getPlayer(ownerId);
        if (p == null) return;
        if (Sol.score(p, "td").get() <= 1) {
            Sol.cmd(p, "function sol:learn");
        }
        sendTitle(p, "§6✦ HOÀN THÀNH HUẤN LUYỆN!", "§fĐã nhận Ấn Sao Thủy — Bắt đầu hành trình tại Hạ Giới!");
        lvl.playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
        lvl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1.0, p.getZ(), 45, 0.7, 0.9, 0.7, 0.15);
    }

    static void discardTrainer(ServerLevel lvl, UUID trainerId) {
        if (lvl == null || trainerId == null) return;
        Entity e = lvl.getEntity(trainerId);
        if (e != null) e.discard();
    }

    static void cleanup(ServerPlayer p, ServerLevel lvl) {
        Session s = sessions.remove(p.getUUID());
        if (s != null) discardTrainer(lvl, s.trainerId);
    }
}
