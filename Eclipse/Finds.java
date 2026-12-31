package sol;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.enchantment.*;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.*;
import net.neoforged.neoforge.common.loot.*;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.*;

public final class Finds  {
    public interface Context { ResourceLocation sol$lootId(); }
    static final String[] NAME={"Thường","Tinh xảo","Hiếm","Sử thi","Huyền thoại","Thần thoại"};
    static final int[] COLOR={0xc8c2b8,0x89c997,0x7caee6,0xb894dc,0xe09f5a,0xffd185};
    static final int[] CHANCE={15,25,40,60,75,90};
    static final int[][] WEIGHTS={{800,180,20,0,0,0},{550,350,90,10,0,0},{250,400,280,60,10,0},
        {50,250,420,230,50,0},{0,100,350,400,140,10},{0,30,220,450,270,30}};
    static final int[] TYPES={10,7,3,2};
    static final Map<String,Integer> ranks=new HashMap<>(),tiers=new HashMap<>();
    static final List<List<Item>> bins=new ArrayList<>();
    static void register(IEventBus bus){
        NeoForge.EVENT_BUS.addListener(Finds::tooltip);
    }
    // Registry access is delayed until after mod registration. Only registered
    // items participate in rolls, even when content mods have been removed.
    static class Loaded {
        static final boolean READY=load();
        static boolean load(){
            for(int i=0;i<24;i++)bins.add(new ArrayList<>());
            try(var lines=new BufferedReader(new InputStreamReader(Objects.requireNonNull(
                    Finds.class.getResourceAsStream("/sol/gear118.txt")),StandardCharsets.UTF_8))){
                for(String line;(line=lines.readLine())!=null;){
                    String[] fields=line.split(" ");
                    int n=Integer.parseInt(fields[1]);
                    if(fields[0].equals("table")){tiers.put(fields[2],n);continue;}
                    var id=ResourceLocation.parse(fields[2]);
                    var item=BuiltInRegistries.ITEM.getOptional(id).orElse(null);
                    if(item==null)continue;
                    ranks.put(fields[2],n);
                    if(!fields[0].equals("fixed"))bins.get(n*4+Integer.parseInt(fields[0])).add(item);
                }
            }catch(IOException ex){throw new UncheckedIOException(ex);}
            return true;
        }
    }
    public static int grade(ItemStack s){
        if(s.isEmpty()||!Loaded.READY)return -1;
        var id=BuiltInRegistries.ITEM.getKey(s.getItem());
        if(id.getNamespace().equals("solrpg")){
            String p=id.getPath();
            if(p.startsWith("mat_")||p.startsWith("essence_"))return -1;
            if(p.equals("mercurios_disc")||p.equals("ares_warbanner_spear")||p.equals("kronar_chrono_scythe")
                ||p.equals("nereion_abyss_trident")||p.equals("sol_eclipse_blade")
                ||p.equals("vespera_mirror_grimoire")||p.equals("jovian_storm_grimoire")
                ||p.equals("ourion_star_grimoire")||p.equals("gaia_root_grimoire"))return 4;
            if(p.startsWith("katana_"))return 5;
            if(p.equals("sol_reward_chest"))return 4;
            if(p.startsWith("guardian_")||p.startsWith("war_boar_")||p.startsWith("ember_guard_")
                ||p.startsWith("dawnless_")||p.startsWith("worldroot_guard_"))return 3;
        }
        Integer fixed=ranks.get(id.toString());
        if(fixed!=null)return fixed;
        var i=s.getItem();
        String k=id.getPath();
        if(i instanceof PickaxeItem||i instanceof ShovelItem||i instanceof HoeItem||i instanceof BlockItem)return -1;
        boolean gear=i instanceof ArmorItem||i instanceof SwordItem||i instanceof AxeItem||i instanceof ShieldItem||
            i instanceof ProjectileWeaponItem||i instanceof TridentItem||i instanceof MaceItem||i instanceof ElytraItem||
            s.is(Tags.Items.ARMORS)||s.is(Tags.Items.MELEE_WEAPON_TOOLS)||s.is(Tags.Items.RANGED_WEAPON_TOOLS)||
            s.getTags().anyMatch(tag->Set.of("curios","accessories").contains(tag.location().getNamespace()))||
            k.matches(".*(amulet|necklace|pendant|bracelet|earrings|talisman|charm|gauntlet|cloak|quiver|belt|_ring|_ring_of_.*|spear|_bow|dagger|katana|greatsword|halberd|rapier|glaive|_staff|shield|scythe|lance|battleaxe|claymore|longsword|warhammer|sabre|trident|_sword|_helmet|_chestplate|_leggings|_boots)$");
        if(!gear)return -1;
        if(k.matches(".*(ignitium|cursium|dragonsteel|infernal_forge|gauntlet_of|wither_assault|abyssal|_of_the_desert|void_forge|awakened_lichblade).*"))return 5;
        if(k.matches(".*(fiery_|phantom_|valkyrie|phoenix|dragonbone_sword_|gravitite|desert_wrath|tidal_|netherite_|elytra|mace).*"))return 4;
        if(id.getNamespace().equals("cataclysm")||id.getNamespace().equals("artifacts")||id.getNamespace().equals("fantasy_armor")||
           k.matches(".*(dragonbone|knightmetal|runic_|trident|diamond_|steeleaf|tide_guardian).*"))return 3;
        if(id.getNamespace().equals("wom")||id.getNamespace().equals("simplyswords")&&!k.contains("_"))return 4;
        if(k.matches(".*(steel|silver|ironwood|zanite|obsidian|emerald).*"))return 2;
        int rarity=s.getItem().getDefaultInstance().getRarity().ordinal();
        return Math.max(Math.min(3,rarity),s.getMaxDamage()>=1200?3:s.getMaxDamage()>=500?2:
            k.matches(".*(iron_|golden_|chainmail|crossbow).*")?1:0);
    }
    static void tooltip(ItemTooltipEvent ev){
        var list=ev.getToolTip();
        if(list.isEmpty())return;
        var stack=ev.getItemStack();
        int r=grade(stack);
        if(r>=0){
            String slug=SolItems.planetaryKatanaSlug(stack);
            String tagKey=slug!=null?"tooltip.solrpg.planet."+slug.substring(7):null;
            GearTooltip.metaLine(list,r,COLOR[r],tagKey);
        }
        if(stack.getItem() instanceof SolItems.BossArmorItem bi){
            int equipped=ev.getEntity()!=null?BossGear.armorPieces(ev.getEntity(),bi.setId):0;
            GearTooltip.armorSetBlock(list,bi.setId,equipped);
        }
    }
    public static int tier(ResourceLocation id,boolean chest){
        if(id==null||!Loaded.READY)return 0;
        String ns=id.getNamespace(),p=id.getPath();
        if(p.startsWith("inject/")||p.startsWith("blocks/")||p.startsWith("entities/")||
           p.startsWith("gameplay/")||p.startsWith("rewards/")||p.startsWith("quests/")||
           p.contains("spawn_bonus_chest")||p.contains("starter")||p.contains("dispenser")||
           ns.equals("lootr")||ns.equals("artifacts")||ns.equals("solrpg")||p.equals("empty"))return 0;
        if(p.startsWith("custom/")||p.startsWith("entity/")||p.startsWith("reward/")||p.startsWith("quest/")||p.contains("/quest/")||
            p.startsWith("advancements/")||p.startsWith("archaeology/")||p.startsWith("archeology/")||
            p.startsWith("pots/")||p.startsWith("maps/")||p.startsWith("spawners/")||p.startsWith("keys/")||
            p.startsWith("special_items/")||p.startsWith("equipment/")||p.contains("empty_chest"))return 0;
        if(ns.equals("solhab")&&p.startsWith("cache/"))return switch(p.substring(p.lastIndexOf('/')+1)){
            case "chief"->6;case "secret","elite"->5;case "guard"->4;case "explore"->3;
            case "workshop","study","store"->2;default->1;};
        if(ns.equals("sol")&&p.contains("expedition/")){
            if(p.matches(".*(shiraz_palace|volcano|heavenly_challenger).*"))return 6;
            if(p.matches(".*(castle_ruin|keep_kayra|monastery|jungle/[^/]+$).*"))return 5;
            if(p.matches(".*(abandoned_temple|illager_fort|large_tower|stray_fort|undead_pirate_ship|foundry|creeping_crypt).*"))return 4;
            if(p.matches(".*(badlands_miner_outpost|shrine_tower|shrine_combat_tier_5).*"))return 3;
            return 2;
        }
        if(p.contains("mechanic_house"))return 2;
        if(p.startsWith("village/")||p.contains("/village/")||p.contains("village_"))
            return p.matches(".*(smith|forge|armorer|expert|temple|workshop).*")?2:1;
        Integer preset=tiers.get(id.toString());
        if(preset!=null)return preset;
        if(!chest&&!p.startsWith("chests/")&&!p.startsWith("chest/")&&!p.contains("/chests/")&&!p.startsWith("trapped_chests/"))return 0;
        if(p.matches(".*(legendary|final_boss|boss_reward).*"))return 6;
        if(p.matches(".*(boss|treasure|vault|ancient_cit|end_city|ominous).*"))return 5;
        if(p.matches(".*(fortress|mansion|castle|stronghold|rare|crypt|armory).*"))return 4;
        if(p.matches(".*(farm|house|kitchen|suppl|camp|food|junk).*"))return 1;
        if(p.matches(".*(outpost|ruin|hut|mine|wreck|cart).*"))return 2;
        return 3;
    }
    static final int[] MIN={5,7,9,12,15,19},MAX={7,9,12,15,19,23},CAP={1,1,2,2,3,4};
    enum Site { HOUSE,SMITH,LIBRARY,TEMPLE,MINE,FACTORY,SKY,BOSS,DUNGEON }
    static Site site(ResourceLocation id,int tier){
        String p=id.getPath();
        if(p.matches(".*(mechanic_house|factory|machinery|mechanical|industrial|engine_room|workshop).*"))return Site.FACTORY;
        if(p.matches(".*(mineshaft|miner_|mining|/mine/|^mine/).*"))return Site.MINE;
        if(p.matches(".*(smith|armorer|forge|foundry).*"))return Site.SMITH;
        if(p.matches(".*(library|books|study|librarian).*"))return Site.LIBRARY;
        if(p.matches(".*(temple|shrine|church|cleric|monastery).*"))return Site.TEMPLE;
        if(tier==6||p.contains("boss"))return Site.BOSS;
        if(id.getNamespace().equals("mss")||p.contains("sky")||p.contains("floating"))return Site.SKY;
        if(tier==1||p.contains("village")||p.contains("house"))return Site.HOUSE;
        return Site.DUNGEON;
    }
    static Item pick(RandomSource rng,int tier,Site site,Set<Item> used){
        int roll=rng.nextInt(1000),rank=0;
        while(rank<5&&(roll-=WEIGHTS[tier-1][rank])>=0)rank++;
        int[] types=switch(site){
            case SMITH -> new int[]{12,10,1,1};
            case TEMPLE -> new int[]{3,3,6,10};
            case SKY -> new int[]{6,4,8,4};
            default -> TYPES;
        };
        int sum=0;
        for(int n=0;n<4;n++)if(!used.containsAll(bins.get(rank*4+n)))sum+=types[n];
        if(sum==0)return null;
        int at=rng.nextInt(sum);
        for(int n=0;n<4;n++){
            var pool=bins.get(rank*4+n);
            if(!used.containsAll(pool)&&(at-=types[n])<0){
                int first=rng.nextInt(pool.size());
                for(int j=0;j<pool.size();j++){
                    var item=pool.get((first+j)%pool.size());
                    if(!used.contains(item))return item;
                }
            }
        }
        return null;
    }
    static boolean discard(ItemStack stack,Site site,RandomSource rng){
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!Set.of("create","create_optics","pneumaticcraft").contains(id.getNamespace()))return false;
        String k=id.getPath();
        if(stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)||
           stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)||
           k.matches(".*(key|quest|blueprint|schematic|book|manual|ingot|nugget|raw_|ore$|_ore_|crushed_|flour|dough|food|honey|potato|chocolate|apple|redstone$|quartz|helmet|chestplate|leggings|boots|goggles).*"))return false;
        boolean pipe=k.matches(".*(pipe|tube|cable|wire|hose).*");
        boolean part=k.matches(".*(cogwheel|gear|shaft|belt|circuit|rotor|core|capacitor|transistor|cylinder|piston|mechanism|valve|connector|chute|tunnel|crank|depot|backtank|speedometer|heat_sink|gauge|flywheel|whisk|precision_|electron_tube|funnel|nozzle|motor|bearing|filter|electron|processor|chip|fan|gearbox|casing).*");
        boolean machine=stack.getItem() instanceof BlockItem && !part && k.matches(".*(machine|compressor|press|pump|engine|mixer|heater|drill|deployer|millstone|crusher|crushing|controller|chamber|refinery|assembler|station|dispenser|generator|turret|tank|boiler|fabricator|saw|lathe|harvester|elevator|crafter|dynamo|printer|spawner_agitator|mechanical_|logistics_|interface|assembly_|reactor|extruder|processing_plant|water_wheel|conveyor|hopper|gas_lift|cannon|trap|spawner|programmer|smart_chest|uv_light_box|pulley|turntable|item_vault|millstone|grindstone|centrifuge|enchanting_tool|tag_workbench).*");
        boolean device=k.matches(".*(ammo|gun|cannon|canister|tablet|drone|wrench|puzzle|virus|worm|missile|toolbox|remote|sensor|gadget|contraption|extendo|pneumatic_|programmer|module|upgrade|whistle|railway|track|train_|optic|laser|beam|lens).*");
        if(!pipe&&!part&&!machine&&!device)return false;
        int keep=site==Site.FACTORY?60:site==Site.MINE?10:pipe||machine?0:part||site==Site.SMITH?5:10;
        return rng.nextInt(100)>=keep;
    }
    static final Item[][] supplies={
        {Items.LEATHER,Items.STRING,Items.FEATHER,Items.PAPER,Items.ARROW,Items.FLINT,Items.TORCH,Items.BONE,Items.GUNPOWDER,Items.RABBIT_HIDE},
        {Items.BREAD,Items.APPLE,Items.COOKED_BEEF,Items.COOKED_CHICKEN,Items.BAKED_POTATO,Items.COOKED_SALMON,Items.CARROT},
        {Items.COAL,Items.COPPER_INGOT,Items.IRON_INGOT,Items.LAPIS_LAZULI,Items.REDSTONE,Items.GOLD_INGOT,Items.EMERALD,Items.AMETHYST_SHARD},
        {Items.GLOWSTONE_DUST,Items.EXPERIENCE_BOTTLE,Items.BLAZE_POWDER,Items.ENDER_PEARL,Items.GOLDEN_CARROT,Items.GHAST_TEAR},
        {Items.RABBIT_FOOT,Items.EXPERIENCE_BOTTLE,Items.PRISMARINE_CRYSTALS,Items.NAUTILUS_SHELL,Items.PHANTOM_MEMBRANE}
    };
    static ItemStack supply(LootContext ctx,int tier,Site site){
        var rng=ctx.getRandom();
        // Gear is handled once per chest. Normalize the remaining 78 points.
        int v=rng.nextInt(78);
        int theme=rng.nextInt(10);
        var at=ctx.getParamOrNull(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
        if(theme>=5&&theme<8&&at!=null){
            var level=ctx.getLevel();
            var biome=level.getBiome(net.minecraft.core.BlockPos.containing(at)).unwrapKey().map(k->k.location().getPath()).orElse("");
            if(biome.matches(".*(forest|jungle|swamp|mangrove|grove).*"))v=55;
            else if(biome.matches(".*(volcan|desert|mountain|badlands|basalt|peak).*"))v=40;
            else if(biome.matches(".*(frost|ice|snow|ocean|sky|storm).*"))v=65;
            else v=switch(level.dimension().location().getPath()){case "hoa","thuy","tho"->40;case "kim","overworld"->55;default->65;};
        }
        if(theme<5)v=switch(site){
            case HOUSE -> 25;case SMITH,MINE,FACTORY -> 40;case LIBRARY -> 65;case TEMPLE -> 55;
            case SKY,BOSS -> rng.nextBoolean()?65:40;default -> v;
        };
        if(v>=65&&v<75){
            var key=switch(rng.nextInt(8)){
                case 0->Enchantments.SHARPNESS;case 1->Enchantments.PROTECTION;
                case 2->Enchantments.POWER;case 3->Enchantments.EFFICIENCY;
                case 4->Enchantments.FEATHER_FALLING;case 5->Enchantments.PROJECTILE_PROTECTION;
                case 6->Enchantments.UNBREAKING;default->Enchantments.SMITE;
            };
            var enchant=ctx.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
            return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchant,Math.min(enchant.value().getMaxLevel(),1+rng.nextInt(1+tier/2))));
        }
        if(v>=55&&v<65){
            if(tier<3&&rng.nextBoolean())return new ItemStack(Items.HONEY_BOTTLE);
            return PotionContents.createItemStack(Items.POTION,switch(rng.nextInt(4)){
                case 0->Potions.SWIFTNESS;case 1->Potions.REGENERATION;case 2->tier>=4?Potions.STRONG_HEALING:Potions.HEALING;default->Potions.HEALING;});
        }
        if(v>=40&&v<55&&tier>=4&&rng.nextInt(12)==0)return new ItemStack(Items.DIAMOND);
        int group=v<25?0:v<40?1:v<55?2:4;
        if(tier>=3&&group==0&&rng.nextBoolean())group=3;
        var pool=supplies[group];
        var item=pool[rng.nextInt(pool.length)];
        return new ItemStack(item,group>2?1:1+rng.nextInt(1+(tier+1)/2));
    }
    private static boolean allowCase(LootContext ctx,int tier){
        var who=ctx.getParamOrNull(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY);
        var at=ctx.getParamOrNull(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
        if(!(who instanceof net.minecraft.server.level.ServerPlayer p)||at==null)return true;
        var pos=net.minecraft.core.BlockPos.containing(at);
        var l=ctx.getLevel();
        for(var st:l.structureManager().startsForStructure(new net.minecraft.world.level.ChunkPos(pos),ignored->true)){
            if(!st.isValid()||!st.getBoundingBox().isInside(pos))continue;
            var root=Conquest.persistent(p);var book=root.getCompound("PlayerPersisted");
            String key="solCase_"+l.dimension().location()+"_"+st.getChunkPos().toLong()+"_"+st.getBoundingBox().minY();
            if(book.getInt(key)>=tier-3)return false;
            book.putInt(key,book.getInt(key)+1);
            root.put("PlayerPersisted",book);
            break;
        }
        return true;
    }
    public static void finish(ObjectArrayList<ItemStack> loot,LootContext context,boolean chest){
        ResourceLocation id=((Context)(Object)context).sol$lootId();
        int tier=tier(id,chest);
        if(tier==0)return;
        int t=tier-1;
        var site=site(id,tier);
        var rng=context.getRandom();
        int before=loot.size();
        loot.removeIf(stack->discard(stack,site,rng));
        int target=Math.min(23,Math.max(before,MIN[t]+rng.nextInt(MAX[t]-MIN[t]+1)));
        Set<Item> used=new HashSet<>();
        for(var stack:loot)used.add(stack.getItem());
        if(rng.nextInt(100)<CHANCE[t]){
            int count=1+rng.nextInt(CAP[t]);
            for(int n=0;n<count&&loot.size()<27;n++){
                var item=pick(rng,tier,site,used);
                if(item!=null){used.add(item);loot.add(item.getDefaultInstance());}
            }
        }
        // Rare dungeon chests (Tier 4/5/6) have 6% / 12% / 20% chance to contain 1 Reward Chest.
        if(chest&&tier>=4&&site!=Site.HOUSE&&site!=Site.SMITH&&site!=Site.MINE&&site!=Site.FACTORY&&loot.size()<27){
            int chestChance=tier==4?6:tier==5?12:20;
            if(rng.nextInt(100)<chestChance&&allowCase(context,tier)){
                int ch=chapterForDimension(context.getLevel().dimension().location(),tier,rng);
                loot.add(PlanetaryKatanas.makeChest(ch,""));
            }
        }
        // Planetary Leyline Shards inside chests within the 8 planet realms (45%, 1-3 shards)
        if(chest&&loot.size()<27){
            var origin=context.getParamOrNull(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
            var bpos=origin!=null?net.minecraft.core.BlockPos.containing(origin):null;
            int pIdx=RealmProgression.planetIndex(context.getLevel(),bpos);
            if(pIdx>=0&&rng.nextInt(100)<45){
                loot.add(new ItemStack(SolItems.planetShardByChapter(pIdx),1+rng.nextInt(3)));
            }
        }
        while(loot.size()<target){
            ItemStack stack=supply(context,tier,site);
            for(int tries=0;tries<3&&used.contains(stack.getItem())&&stack.getItem()!=Items.ENCHANTED_BOOK&&stack.getItem()!=Items.POTION;tries++)
                stack=supply(context,tier,site);
            used.add(stack.getItem());
            loot.add(stack);
        }
    }

    static int chapterForDimension(ResourceLocation dim,int tier,RandomSource rng){
        if(dim!=null&&"sol".equals(dim.getNamespace())){
            return switch(dim.getPath()){
                case "thuy"->0; case "kim"->1; case "hoa"->2; case "moc"->3;
                case "tho"->4; case "bang"->5; case "hai"->6; case "dia"->7;
                case "nhat"->8; default->Math.clamp(tier+rng.nextInt(3),0,8);
            };
        }
        if(dim!=null&&"minecraft".equals(dim.getNamespace())){
            if("the_nether".equals(dim.getPath()))return 3+rng.nextInt(3);
            if("the_end".equals(dim.getPath()))return 6+rng.nextInt(3);
        }
        return tier==4?2+rng.nextInt(3):tier==5?4+rng.nextInt(3):6+rng.nextInt(3);
    }
}
