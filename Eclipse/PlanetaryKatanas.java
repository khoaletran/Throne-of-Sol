package sol;

import com.google.gson.Gson;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import sol.magic.MagicDamage;
import sol.magic.SolPlayerMagic;

/**
 * 8 Planetary Katanas (Shift+Right-Click active skills + passives with ICD)
 * and the R3 Reward Chest CS2-style server-authoritative 6-tier gacha system.
 */
final class PlanetaryKatanas {
    static final Gson JSON = new Gson();
    private static boolean installed;

    // Tier indices (CS2 colors in CaseSpinScreen)
    static final int TIER_COMMON = 0;    // 15% blue
    static final int TIER_MATERIAL = 1;  // 30% light blue
    static final int TIER_MODPACK = 2;   // 31% purple
    static final int TIER_GUARDIAN = 3;  // 16% pink (10% armor + 6% weapon)
    static final int TIER_COVERT = 4;    // 5% red
    static final int TIER_MYTHIC = 5;    // 3% base

    static final String[] PLANETS = {"mercury", "venus", "mars", "jupiter", "saturn", "uranus", "neptune", "earth"};

    static final String[] LORD_RELICS = {
        "solrpg:mercurios_disc", "solrpg:vespera_mirror_grimoire", "solrpg:ares_warbanner_spear",
        "solrpg:jovian_storm_grimoire", "solrpg:kronar_chrono_scythe", "solrpg:ourion_star_grimoire",
        "solrpg:nereion_abyss_trident", "solrpg:gaia_root_grimoire", "solrpg:sol_eclipse_blade"
    };

    static final String[] GUARDIAN_ARMOR = {
        "solrpg:war_boar_helmet", "solrpg:war_boar_chestplate", "solrpg:war_boar_leggings", "solrpg:war_boar_boots",
        "solrpg:ember_guard_helmet", "solrpg:ember_guard_chestplate", "solrpg:ember_guard_leggings", "solrpg:ember_guard_boots",
        "solrpg:dawnless_helmet", "solrpg:dawnless_chestplate", "solrpg:dawnless_leggings", "solrpg:dawnless_boots",
        "solrpg:worldroot_guard_helmet", "solrpg:worldroot_guard_chestplate", "solrpg:worldroot_guard_leggings", "solrpg:worldroot_guard_boots"
    };

    static final String[] GUARDIAN_WEAPONS = {
        "solrpg:guardian_key_mace", "solrpg:guardian_venom_bell", "solrpg:guardian_storm_hammer", "solrpg:guardian_tide_shield"
    };

    static final String[] MYTHIC_POOL = {
        "solrpg:sol_eclipse_blade", "cataclysm:the_incinerator", "wom:solar",
        "cataclysm:astrape", "cataclysm:void_forge", "too_many_bows:godsplitter", "simplyswords:mjolnir"
    };

    static final String[] TOP_ACCESSORIES = {
        "artifacts:crystal_heart", "artifacts:vampiric_glove", "artifacts:withered_bracelet", "artifacts:fire_gauntlet"
    };

    static final String[] ACCESSORIES_POOL = {
        "artifacts:lucky_scarf", "artifacts:antidote_vessel", "artifacts:panic_necklace", "artifacts:feral_claws",
        "artifacts:power_glove", "artifacts:shock_pendant", "artifacts:cloud_in_a_bottle", "artifacts:obsidian_skull",
        "artifacts:flame_pendant", "artifacts:charm_of_sinking", "artifacts:flippers", "artifacts:cross_necklace",
        "artifacts:thorn_pendant", "artifacts:vampiric_glove", "artifacts:withered_bracelet", "artifacts:fire_gauntlet",
        "artifacts:crystal_heart", "artifacts:scarf_of_invisibility", "artifacts:running_shoes", "artifacts:bunny_hoppers",
        "artifacts:night_vision_goggles", "artifacts:golden_hook", "artifacts:pocket_piston", "artifacts:steadfast_spikes",
        "aether:iron_ring", "aether:golden_ring", "aether:zanite_ring", "aether:ice_ring",
        "aether:iron_pendant", "aether:golden_pendant", "aether:zanite_pendant", "aether:ice_pendant",
        "wom:celerity_bracelet", "wom:obsidian_bracelet", "wom:diamond_armbracelet"
    };

    static final String[] LORD_ESSENCES = {
        "solrpg:essence_mercurios", "solrpg:essence_vespera", "solrpg:essence_ares", "solrpg:essence_jovian",
        "solrpg:essence_kronar", "solrpg:essence_ourion", "solrpg:essence_nereion", "solrpg:essence_gaia",
        "solrpg:essence_sol_aureon"
    };

    static final String[] GUARDIAN_MATS = {
        "solrpg:mat_mercury_keytooth", "solrpg:mat_venus_bell_shard", "solrpg:mat_mars_boar_tusk",
        "solrpg:mat_jupiter_anvil_core", "solrpg:mat_saturn_ember_ash", "solrpg:mat_uranus_aurora_antler",
        "solrpg:mat_neptune_claw_shell", "solrpg:mat_earth_sprout_core"
    };

    static final String[] COMMON_POOL = {
        "minecraft:gold_ingot", "minecraft:diamond", "minecraft:emerald",
        "minecraft:golden_apple", "minecraft:experience_bottle", "minecraft:netherite_scrap"
    };

    record RewardRoll(int tier, String subKind, String itemId, int count, boolean enchanted, List<String> bonusIds) {}
    record ReelSlot(int tier, String itemId, String label, int count, boolean mystery) {}
    record SpinPayload(String token, int chapter, int winIndex, int winTier, String winItemId, String winLabel,
                       int winCount, String bonusNote, List<ReelSlot> reel,String pity) {}
    record PendingCase(String token, int tier, List<ItemStack> stacks, long expireTick, String headline) {}
    private static final Map<UUID, PendingCase> PENDING_CASES = new HashMap<>();
    private static int tickCounter;

    static final class PlanetaryKatanaItem extends SwordItem {
        public final String planet;
        PlanetaryKatanaItem(String planet, Tier tier, Properties props) {
            super(tier, props);
            this.planet = planet;
        }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            String base = "tooltip.solrpg.katana." + planet;
            GearTooltip.skillBlock(tooltip, "tooltip.solrpg.key.z", base + ".name", base + ".cost", base + ".desc");
            GearTooltip.passiveBlock(tooltip, base + ".passive");
        }
    }

    static final class RewardChestItem extends Item {
        RewardChestItem(Properties props) { super(props); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp && !BossRevive.busy(sp)) {
                if(sp.isShiftKeyDown()&&!sp.getAbilities().instabuild){
                    int initial=stack.getCount();
                    for(int i=0;i<initial&&sp.getInventory().getFreeSlot()>=0;i++){
                        if(!openChest(sp,sl,stack,i+1<initial))break;
                        if(PENDING_CASES.containsKey(sp.getUUID()))break;
                    }
                    return stack.getCount()<initial?InteractionResultHolder.sidedSuccess(stack,false):InteractionResultHolder.fail(stack);
                }
                if (openChest(sp, sl, stack,false)) {
                    return InteractionResultHolder.sidedSuccess(stack, false);
                }
                return InteractionResultHolder.fail(stack);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            int ch=readChapter(stack);
            tooltip.add(Component.empty());
            GearTooltip.noteLine(tooltip, "tooltip.solrpg.reward_chest.hint", GearTooltip.SECONDARY, ch + 1);
            GearTooltip.noteLine(tooltip, "tooltip.solrpg.reward_chest.rates", GearTooltip.MUTED);
        }
    }

    static void install() {
        if (installed) return;
        installed = true;
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(PlanetaryKatanas::onServerTick);
        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent ev)->{
            if(ev.getSlot()==net.minecraft.world.entity.EquipmentSlot.MAINHAND&&ev.getEntity() instanceof ServerPlayer p)
                MythicCombat.attributes(p,MythicCombat.held(p),false);
        });
        bus.addListener((PlayerTickEvent.Post ev)->{if(ev.getEntity() instanceof ServerPlayer p)MythicCombat.tick(p);});
        bus.addListener(MythicCombat::incoming);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST,MythicCombat::autoRewind);
        bus.addListener(MythicCombat::after);
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent ev)->{if(ev.getEntity() instanceof ServerPlayer p)MythicCombat.reset(p);});
        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent ev)->{if(ev.getEntity() instanceof ServerPlayer p)MythicCombat.reset(p);});
        bus.addListener(MythicCombat::attack);
        bus.addListener((LivingDamageEvent.Post event)->{
            if(event.getNewDamage()<=0||!(event.getSource().getDirectEntity() instanceof ServerPlayer owner))return;
            var target=event.getEntity();
            String blade=SolItems.planetaryKatanaSlug(owner.getMainHandItem());
            if(blade!=null&&target!=owner)
                BossGear.fx(owner.serverLevel(),target.position().add(0,target.getBbHeight()*.55,0),
                    "k2/"+blade,Integer.toString(owner.getId()),0,1,7,target.position());
        });
        bus.addListener(PlanetaryKatanas::onLogout);
    }

    static ItemStack makeChest(int chapter, String bossId) {
        ItemStack st = new ItemStack(SolItems.SOL_REWARD_CHEST.get(), 1);
        CompoundTag tag = new CompoundTag();
        tag.putInt("chapter", Math.clamp(chapter, 0, 8));
        if (bossId != null && !bossId.isEmpty()) tag.putString("bossId", bossId);
        st.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return st;
    }

    static int readChapter(ItemStack st) {
        CustomData cd = st.get(DataComponents.CUSTOM_DATA);
        if (cd == null) return 0;
        return Math.clamp(cd.copyTag().getInt("chapter"), 0, 8);
    }

    static String readBossId(ItemStack st) {
        CustomData cd = st.get(DataComponents.CUSTOM_DATA);
        return cd == null ? "" : cd.copyTag().getString("bossId");
    }

    static RewardRoll rollReward(int chapter,String bossId,Random rng){
        return roll(chapter,bossId,rng,pityRoll(rng,0,0,0,0));
    }
    private static RewardRoll roll(int chapter,String bossId,Random rng,int r){
        int ch=Math.clamp(chapter,0,8);
        if(r==0)return new RewardRoll(TIER_MYTHIC,"katana","solrpg:katana_"+PLANETS[rng.nextInt(PLANETS.length)],1,false,List.of());
        if(r==1)return new RewardRoll(TIER_COVERT,"jackpot",MYTHIC_POOL[1+rng.nextInt(MYTHIC_POOL.length-1)],1,false,List.of(TOP_ACCESSORIES[rng.nextInt(TOP_ACCESSORIES.length)]));
        if(r<6)return new RewardRoll(TIER_COVERT,"lord_relic",LORD_RELICS[rng.nextInt(100)<65?ch:rng.nextInt(ch+1)],1,false,List.of());
        if (r < 22) {

            if (r < 16) {
                int maxArmor = ch <= 2 ? 4 : ch <= 4 ? 8 : ch <= 6 ? 12 : GUARDIAN_ARMOR.length;
                return new RewardRoll(TIER_GUARDIAN, "guard_armor", GUARDIAN_ARMOR[rng.nextInt(maxArmor)], 1, false, List.of());
            } else {
                int maxWeapon = ch <= 2 ? 2 : ch <= 4 ? 3 : GUARDIAN_WEAPONS.length;
                return new RewardRoll(TIER_GUARDIAN, "guard_weapon", GUARDIAN_WEAPONS[rng.nextInt(maxWeapon)], 1, false, List.of());
            }
        }
        if (r < 53) {

            if (r < 37) {
                return new RewardRoll(TIER_MODPACK, "accessory", ACCESSORIES_POOL[rng.nextInt(ACCESSORIES_POOL.length)], 1, false, List.of());
            } else {
                String modItem = pickChapterModpackItem(ch, bossId, rng);
                return new RewardRoll(TIER_MODPACK, "modpack_gear", modItem, 1, false, List.of());
            }
        }
        if (r < 73) {
            // 20% Boss Materials & SOL resources
            List<String> bonus = new ArrayList<>();
            bonus.add("solrpg:corona_catalyst:2");
            if (ch >= 4 && rng.nextInt(100) < 35) bonus.add("solrpg:primordial_dawn_core:1");
            else if (rng.nextInt(100) < 30) bonus.add("solrpg:stat_reset_ash:1");
            if (rng.nextBoolean()) {
                return new RewardRoll(TIER_MATERIAL, "material", LORD_ESSENCES[ch], 2 + rng.nextInt(2), false, bonus);
            } else {
                int gi = Math.min(ch, GUARDIAN_MATS.length - 1);
                return new RewardRoll(TIER_MATERIAL, "material", GUARDIAN_MATS[gi], 3 + rng.nextInt(2), false, bonus);
            }
        }

        int maxIdx = ch >= 4 ? COMMON_POOL.length : COMMON_POOL.length - 1;
        if(r<83)return new RewardRoll(TIER_MATERIAL,"rpg","solrpg:"+(r<76?"stat_reset_ash":r<79?"corona_catalyst":r<81?"primordial_dawn_core":"an_chuyen_menh"),1,false,List.of());
        String cid = COMMON_POOL[rng.nextInt(maxIdx)];
        int count = switch (cid) {
            case "minecraft:gold_ingot" -> 8 + rng.nextInt(9);
            case "minecraft:diamond" -> 3 + rng.nextInt(4);
            case "minecraft:emerald" -> 6 + rng.nextInt(7);
            case "minecraft:golden_apple" -> 2 + rng.nextInt(3);
            case "minecraft:experience_bottle" -> 8 + rng.nextInt(9);
            default -> 1 + rng.nextInt(2);
        };
        return new RewardRoll(TIER_COMMON, "common", cid, count, false, List.of());
    }

    private static String pickChapterModpackItem(int ch, String bossId, Random rng) {
        BossLoot.Profile prof = (bossId != null && !bossId.isEmpty()) ? BossLoot.PROFILES.get(bossId) : null;
        if (prof == null||prof.chapter()>ch) {
            prof=null;
            for (var p : BossLoot.PROFILES.values()) {
                if (p.chapter() == ch && p.kind() == BossLoot.Kind.LORD) { prof = p; break; }
            }
        }
        if (prof == null) return "minecraft:diamond_sword";
        List<String> pool = (rng.nextInt(100) < 35 && !prof.chase().isEmpty()) ? prof.chase() : prof.core();
        if (pool.isEmpty()) return "minecraft:diamond_sword";
        return pool.get(rng.nextInt(pool.size()));
    }

    private static ItemStack resolveItem(ServerLevel sl, String rawId, int count, boolean enchantMythic) {
        String id = rawId;
        int amt = count;
        int colon = rawId.lastIndexOf(':');
        if (colon > rawId.indexOf(':')) {
            try { amt = Integer.parseInt(rawId.substring(colon + 1)); id = rawId.substring(0, colon); }
            catch (NumberFormatException ignored) {}
        }
        ResourceLocation rl = ResourceLocation.tryParse(id);
        Item item = rl == null ? Items.DIAMOND : BuiltInRegistries.ITEM.getOptional(rl).orElse(Items.DIAMOND);
        if (item == Items.AIR) item = Items.DIAMOND;
        ItemStack st = new ItemStack(item, Math.max(1, amt));
        return st;
    }

    static int mythicChance(int misses){
        return misses>=29?100:misses>=25?20:misses>=20?12:misses>=15?8:misses>=10?5:3;
    }
    static int pityRoll(Random rng,int rare,int epic,int legend,int misses){
        int r=rng.nextInt(100);
        // Preserve the existing lower-tier boundaries. Promote from the common end first.
        if(r==0||r>100-mythicChance(misses))return 0;
        if(legend>=29&&r>=6)return 2+rng.nextInt(4);
        if(epic>=14&&r>=22)return 6+rng.nextInt(16);
        if(rare>=4&&r>=53)return 22+rng.nextInt(31);
        return r;
    }
    static int chooseSword(Random rng,int chapter,int owned){
        int pool=(1<<PLANETS.length)-1, available=pool&~owned;
        if(available==0)available=pool;
        int skip=rng.nextInt(Integer.bitCount(available));
        while(skip-->0)available&=available-1;
        return Integer.numberOfTrailingZeros(available);
    }
    private static int collection(ServerPlayer player,net.minecraft.nbt.CompoundTag book){
        int mask=0;
        for(int i=0;i<PLANETS.length;i++){
            String key="caseSeen_solrpg:katana_"+PLANETS[i];
            if(book.getBoolean(key))mask|=1<<i;
        }
        for(net.minecraft.world.Container inv:List.<net.minecraft.world.Container>of(player.getInventory(),player.getEnderChestInventory())){
            for(int slot=0;slot<inv.getContainerSize();slot++){
                String id=SolItems.planetaryKatanaSlug(inv.getItem(slot));
                if(id==null)continue;
                for(int i=0;i<PLANETS.length;i++)if(id.equals("katana_"+PLANETS[i])){
                    book.putBoolean("caseSeen_solrpg:"+id,true);
                    mask|=1<<i;
                }
            }
        }
        return mask;
    }
    static boolean tease(int i,int winner,int tier,Random rng){
        return Math.abs(i-winner)==1&&tier<TIER_COVERT&&rng.nextInt(100)<60;
    }
    private static boolean openChest(ServerPlayer p, ServerLevel sl, ItemStack stack,boolean quick) {
        long now = sl.getGameTime();
        if (PENDING_CASES.containsKey(p.getUUID())) {
            p.displayClientMessage(Component.translatable("msg.solrpg.case_busy"), true);
            return false;
        }
        int ch = Math.min(readChapter(stack),Math.clamp(Ritual.stage(p)/10,0,8));
        if(p.getInventory().getFreeSlot()<0){p.displayClientMessage(Component.literal("Hãy chừa ít nhất một ô trống."),true);return false;}
        String bossId = readBossId(stack);
        if (!p.getAbilities().instabuild) stack.shrink(1);

        Random rng = new Random(sl.getRandom().nextLong() ^ p.getUUID().getLeastSignificantBits());
        var root=Conquest.persistent(p);
        var book=root.getCompound("PlayerPersisted");
        int rare=book.getInt("caseRare"),epic=book.getInt("caseEpic"),legend=book.getInt("caseLegend");
        int misses=Math.clamp(book.getInt("caseMythicMisses"),0,29);
        int r=pityRoll(rng,rare,epic,legend,misses);
        RewardRoll win;
        if(r==0){
            int sword=chooseSword(rng,ch,collection(p,book));
            win=new RewardRoll(TIER_MYTHIC,"katana","solrpg:katana_"+PLANETS[sword],1,false,List.of());
        }else win=roll(ch,bossId,rng,r);
        book.putInt("caseMythicMisses",r==0?0:misses+1);
        for(int i=0;r!=0&&i<3&&book.getBoolean("caseSeen_"+win.itemId());i++){
            RewardRoll candidate=roll(ch,bossId,rng,r);
            if(!book.getBoolean("caseSeen_"+candidate.itemId()))win=candidate;
        }
        book.putBoolean("caseSeen_"+win.itemId(),true);
        book.putInt("caseRare",r<53?0:rare+1);
        book.putInt("caseEpic",r<22?0:epic+1);
        book.putInt("caseLegend",r<6?0:legend+1);
        root.put("PlayerPersisted",book);
        List<ItemStack> stacks = new ArrayList<>();
        ItemStack mainStack = resolveItem(sl, win.itemId(), win.count(), win.enchanted());
        stacks.add(mainStack);
        StringBuilder bonusNote = new StringBuilder();
        for (String b : win.bonusIds()) {
            ItemStack bs = resolveItem(sl, b, 1, false);
            stacks.add(bs);
            if (bonusNote.length() > 0) bonusNote.append(" + ");
            bonusNote.append(bs.getHoverName().getString());
            if (bs.getCount() > 1) bonusNote.append(" x").append(bs.getCount());
        }

        if(quick&&win.tier()!=TIER_MYTHIC){
            grantPending(p,new PendingCase("",win.tier(),stacks,now,p.getName().getString()+" • "+mainStack.getHoverName().getString()));
            return true;
        }
        // Build 55-slot CS2 reel, real winner at #46
        int reelLen = 55;
        int winIndex = 46;
        List<ReelSlot> reel = new ArrayList<>(reelLen);
        for (int i = 0; i < reelLen; i++) {
            if (i == winIndex) {
                reel.add(new ReelSlot(win.tier(), win.itemId(), mainStack.getHoverName().getString(),
                    mainStack.getCount(), isMysterySlot(win.tier(), win.itemId())));
                continue;
            }
            // Decorative neighbours only. The server has already committed the winner.
            boolean tease=tease(i,winIndex,win.tier(),rng);
            RewardRoll dec = tease?roll(ch,bossId,rng,rng.nextInt(4)==0?0:2):rollReward(ch,bossId,rng);
            ItemStack ds = resolveItem(sl, dec.itemId(), dec.count(), false);
            reel.add(new ReelSlot(dec.tier(), dec.itemId(), ds.getHoverName().getString(),
                ds.getCount(), isMysterySlot(dec.tier(), dec.itemId())));
        }

        String token = Long.toHexString(now) + "_" + Integer.toHexString(rng.nextInt(0xFFFF));
        String headline = "§e" + p.getName().getString() + " §fđã mở được §6" + mainStack.getHoverName().getString();
        PENDING_CASES.put(p.getUUID(), new PendingCase(token, win.tier(), stacks, now + 500L, headline));

        SpinPayload payload = new SpinPayload(token, ch, winIndex, win.tier(), win.itemId(),
            mainStack.getHoverName().getString(), mainStack.getCount(), bonusNote.toString(), reel, "");
        PacketDistributor.sendToPlayer(p, new Sol.Sync("@case_spin|" + JSON.toJson(payload)));
        sl.playSound(null, p.blockPosition(), SoundEvents.ENDER_CHEST_OPEN, SoundSource.PLAYERS, 0.9f, 1.15f);
        return true;
    }

    static void claimCase(ServerPlayer p, String token) {
        PendingCase pc = PENDING_CASES.get(p.getUUID());
        if (pc == null) return;
        if (token != null && !token.isEmpty() && !pc.token().equals(token)) return;
        PENDING_CASES.remove(p.getUUID());
        grantPending(p, pc);
    }

    private static void grantPending(ServerPlayer p, PendingCase pc) {
        for (ItemStack st : pc.stacks()) {
            var remainder=st.copy();
            if (!p.getInventory().add(remainder)&&!remainder.isEmpty()) {
                ItemEntity drop = p.drop(remainder, false);
                if(drop!=null){drop.setTarget(p.getUUID());drop.setInvulnerable(true);}
                if (drop != null) { drop.setNoPickUpDelay(); drop.setGlowingTag(true); }
            }
        }
        if (pc.tier() >= TIER_MYTHIC) {
            p.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1.0, p.getZ(), 40, 0.6, 0.8, 0.6, 0.25);
            p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
            for (ServerPlayer q : p.server.getPlayerList().getPlayers()) {
                q.displayClientMessage(Component.literal("§6★ " + pc.headline() + " §6(Mythic)!"), false);
            }
        } else if (pc.tier() >= TIER_COVERT) {
            p.serverLevel().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 24, 0.5, 0.6, 0.5, 0.12);
            p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.85f, 1.15f);
            for (ServerPlayer q : p.server.getPlayerList().getPlayers()) {
                q.displayClientMessage(Component.literal("§c◆ " + pc.headline() + " §c!"), false);
            }
        } else {
            p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.2f);
        }
    }

    // ---- 8 Planetary Katana Active Skills ([Z] key.solrpg.weapon_skill) ----
    private static boolean isMysterySlot(int tier, String itemId) {
        return tier == TIER_MYTHIC || (itemId != null && itemId.startsWith("solrpg:katana_"));
    }

    static void handleKeySkill(ServerPlayer sp) {
        if (sp == null || BossRevive.busy(sp)) return;
        ItemStack main = sp.getMainHandItem();
        if (main.getItem() instanceof PlanetaryKatanaItem ki) {
            MythicCombat.cast(sp,ki,MythicRules.index(ki.planet));
        }
    }

    private static void onServerTick(ServerTickEvent.Post ev) {
        MythicCombat.freezeTick(ev.getServer().overworld().getGameTime());
        if (++tickCounter % 20 == 0 && !PENDING_CASES.isEmpty()) {
            long gt = ev.getServer().overworld().getGameTime();
            Iterator<Map.Entry<UUID, PendingCase>> it = PENDING_CASES.entrySet().iterator();
            while (it.hasNext()) {
                var e = it.next();
                if (gt >= e.getValue().expireTick()) {
                    ServerPlayer p = ev.getServer().getPlayerList().getPlayer(e.getKey());
                    if (p != null) grantPending(p, e.getValue());
                    it.remove();
                }
            }
        }
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent ev) {
        UUID uid = ev.getEntity().getUUID();
        PendingCase pc = PENDING_CASES.remove(uid);
        if (pc != null && ev.getEntity() instanceof ServerPlayer sp) {
            grantPending(sp, pc);
        }
        if(ev.getEntity() instanceof ServerPlayer p)MythicCombat.reset(p);
    }
}
