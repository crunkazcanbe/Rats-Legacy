package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.compat.TinkersCompatBridge;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class RatsBlockRegistry {

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":block_of_cheese")
    public static Block BLOCK_OF_CHEESE = new BlockCheese();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":milk_cauldron")
    public static Block MILK_CAULDRON = new BlockMilkCauldron();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":cheese_cauldron")
    public static Block CHEESE_CAULDRON = new BlockCheeseCauldron();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_hole")
    public static Block RAT_HOLE = new BlockRatHole();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_trap")
    public static Block RAT_TRAP = new BlockRatTrap();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_cage")
    public static Block RAT_CAGE = new BlockRatCage("rat_cage");

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_cage_decorated")
    public static Block RAT_CAGE_DECORATED = new BlockRatCageDecorated();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_cage_breeding_lantern")
    public static Block RAT_CAGE_BREEDING_LANTERN = new BlockRatCageBreedingLantern();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":dye_sponge")
    public static Block DYE_SPONGE = new BlockGeneric("dye_sponge", Material.SPONGE, 0.6F, 0.0F, SoundType.PLANT);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_attractor")
    public static Block RAT_ATTRACTOR = new BlockRatAttractor();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":compressed_garbage")
    public static Block COMPRESSED_GARBAGE = new BlockGeneric("compressed_garbage", Material.GROUND, 1.5F, 1.0F, SoundType.GROUND);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_cage_wheel")
    public static Block RAT_CAGE_WHEEL = new BlockRatCageWheel();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":fish_barrel")
    public static Block FISH_BARREL = new BlockGenericFacing("fish_barrel", Material.WOOD, 2.0F, 10.0F, SoundType.WOOD);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_crafting_table")
    public static Block RAT_CRAFTING_TABLE = new BlockRatCraftingTable();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":auto_curdler")
    public static Block AUTO_CURDLER = new BlockAutoCurdler();

    public static Block[] RAT_TUBE_COLOR = new Block[16];
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":garbage_pile")
    public static Block GARBAGE_PILE = new BlockGarbage();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":ratglove_flower")
    public static Block RATGLOVE_FLOWER = new BlockRatgloveFlower();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_raw")
    public static Block MARBLED_CHEESE_RAW = new BlockGeneric("marbled_cheese_raw", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese")
    public static Block MARBLED_CHEESE = new BlockGeneric("marbled_cheese", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_slab")
    public static Block MARBLED_CHEESE_SLAB = new BlockMarbledCheeseSlab.Half("marbled_cheese_slab", 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_slab_double")
    public static Block MARBLED_CHEESE_DOUBLESLAB = new BlockMarbledCheeseSlab.Double("marbled_cheese_slab", 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_stairs")
    public static Block MARBLED_CHEESE_STAIRS = new BlockGenericStairs(MARBLED_CHEESE.getDefaultState(), "marbled_cheese_stairs");
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_tile")
    public static Block MARBLED_CHEESE_TILE = new BlockGeneric("marbled_cheese_tile", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_chiseled")
    public static Block MARBLED_CHEESE_CHISELED = new BlockGeneric("marbled_cheese_chiseled", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_pillar")
    public static Block MARBLED_CHEESE_PILLAR = new BlockGenericPillar("marbled_cheese_pillar", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick")
    public static Block MARBLED_CHEESE_BRICK = new BlockGeneric("marbled_cheese_brick", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_slab")
    public static Block MARBLED_CHEESE_BRICK_SLAB = new BlockMarbledCheeseBrickSlab.Half("marbled_cheese_brick_slab", 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_slab_double")
    public static Block MARBLED_CHEESE_BRICK_DOUBLESLAB = new BlockMarbledCheeseBrickSlab.Double("marbled_cheese_brick_slab", 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_stairs")
    public static Block MARBLED_CHEESE_BRICK_STAIRS = new BlockGenericStairs(MARBLED_CHEESE_BRICK.getDefaultState(), "marbled_cheese_brick_stairs");
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_chiseled")
    public static Block MARBLED_CHEESE_BRICK_CHISELED = new BlockGeneric("marbled_cheese_brick_chiseled", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_cracked")
    public static Block MARBLED_CHEESE_BRICK_CRACKED = new BlockGeneric("marbled_cheese_brick_cracked", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_mossy")
    public static Block MARBLED_CHEESE_BRICK_MOSSY = new BlockGeneric("marbled_cheese_brick_mossy", Material.ROCK, 2.0F, 10.0F, SoundType.STONE);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_dirt")
    public static Block MARBLED_CHEESE_DIRT = new BlockGeneric("marbled_cheese_dirt", Material.GROUND, 0.5F, 0F, SoundType.GROUND);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_grass")
    public static Block MARBLED_CHEESE_GRASS = new BlockMarbledCheeseGrass();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_rat_head")
    public static Block MARBLED_CHEESE_RAT_HEAD = new BlockMarbledCheeseRatHead();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_golem_core")
    public static Block MARBLED_CHEESE_GOLEM_CORE = new BlockGeneric("marbled_cheese_golem_core", Material.ROCK, 5.0F, 30.0F, SoundType.STONE, 0.7F);
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":ratlantis_portal")
    public static Block RATLANTIS_PORTAL = new BlockRatlantisPortal();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":compressed_rat")
    public static Block COMPRESSED_RAT = new BlockCompressedRat();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":brain_block")
    public static Block BRAIN_BLOCK = new BlockBrain();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":jack_o_ratern")
    public static Block JACK_O_RATERN = new BlockJackORatern();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":upgrade_combiner")
    public static Block UPGRADE_COMBINER = new BlockUpgradeCombiner();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":upgrade_separator")
    public static Block UPGRADE_SEPARATOR = new BlockUpgradeSeparator();
    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_lantern")
    public static Block RAT_LANTERN = new BlockRatLantern();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_planks")
    public static Block PIRAT_PLANKS = new BlockGeneric("pirat_planks", Material.WOOD, 2.0F, 3.0F, SoundType.WOOD);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_log")
    public static Block PIRAT_LOG = new BlockPiratWood.Log("pirat_log", true);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_wood")
    public static Block PIRAT_WOOD = new BlockPiratWood.Log("pirat_wood", true);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":stripped_pirat_log")
    public static Block STRIPPED_PIRAT_LOG = new BlockPiratWood.Log("stripped_pirat_log", false);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":stripped_pirat_wood")
    public static Block STRIPPED_PIRAT_WOOD = new BlockPiratWood.Log("stripped_pirat_wood", false);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_leaves")
    public static Block PIRAT_LEAVES = new BlockPiratWood.Leaves();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_sapling")
    public static Block PIRAT_SAPLING = new BlockPiratWood.Sapling();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_stairs")
    public static Block PIRAT_STAIRS = new BlockGenericStairs(PIRAT_PLANKS.getDefaultState(), "pirat_stairs");

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_slab")
    public static Block PIRAT_SLAB = new BlockPiratWood.Slab.Half();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_slab_double")
    public static Block PIRAT_DOUBLESLAB = new BlockPiratWood.Slab.Double();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_fence")
    public static Block PIRAT_FENCE = new BlockPiratWood.Fence();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_fence_gate")
    public static Block PIRAT_FENCE_GATE = new BlockPiratWood.Gate();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_door")
    public static Block PIRAT_DOOR = new BlockPiratWood.Door();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_trapdoor")
    public static Block PIRAT_TRAPDOOR = new BlockPiratWood.Trapdoor();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_button")
    public static Block PIRAT_BUTTON = new BlockPiratWood.Button();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pirat_pressure_plate")
    public static Block PIRAT_PRESSURE_PLATE = new BlockPiratWood.Plate();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":oratchalcum_ore")
    public static Block ORATCHALCUM_ORE = new BlockGeneric("oratchalcum_ore", Material.ROCK, 3.0F, 3.0F, SoundType.STONE) { public net.minecraft.item.Item getItemDropped(net.minecraft.block.state.IBlockState s, java.util.Random r, int f) { return com.github.alexthe666.rats.server.items.RatsItemRegistry.RAW_ORATCHALCUM; } public int quantityDroppedWithBonus(int f, java.util.Random r) { return 1 + (f > 0 ? r.nextInt(f + 1) : 0); } }.setHarvestLevel2("pickaxe", 3);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":oratchalcum_block")
    public static Block ORATCHALCUM_BLOCK = new BlockGeneric("oratchalcum_block", Material.IRON, 5.0F, 6.0F, SoundType.METAL).setHarvestLevel2("pickaxe", 2);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":ratlantean_gem_ore")
    public static Block RATLANTEAN_GEM_ORE = new BlockGeneric("ratlantean_gem_ore", Material.ROCK, 3.0F, 3.0F, SoundType.STONE) { public net.minecraft.item.Item getItemDropped(net.minecraft.block.state.IBlockState s, java.util.Random r, int f) { return com.github.alexthe666.rats.server.items.RatsItemRegistry.GEM_OF_RATLANTIS; } public int quantityDroppedWithBonus(int f, java.util.Random r) { return 1 + (f > 0 ? r.nextInt(f + 1) : 0); } protected boolean canSilkHarvest() { return true; } }.setHarvestLevel2("pickaxe", 2);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":black_marbled_cheese")
    public static Block BLACK_MARBLED_CHEESE = new BlockGeneric("black_marbled_cheese", Material.ROCK, 2.0F, 10.0F, SoundType.STONE).setHarvestLevel2("pickaxe", 0);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":air_raid_siren")
    public static Block AIR_RAID_SIREN = new BlockAirRaidSiren();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":dutchrat_bell")
    public static Block DUTCHRAT_BELL = new BlockDutchratBell();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":trash_can")
    public static Block TRASH_CAN = new BlockTrashCan();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":cursed_garbage")
    public static Block CURSED_GARBAGE = new BlockGarbageVariant("cursed_garbage", 0);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":purified_garbage")
    public static Block PURIFIED_GARBAGE = new BlockGarbageVariant("purified_garbage", 1);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pied_garbage")
    public static Block PIED_GARBAGE = new BlockGarbageVariant("pied_garbage", 2);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":pied_wool")
    public static Block PIED_WOOL = new BlockGeneric("pied_wool", Material.CLOTH, 1.0F, 0.0F, SoundType.CLOTH);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":block_of_blue_cheese")
    public static Block BLOCK_OF_BLUE_CHEESE = new BlockGeneric("block_of_blue_cheese", Material.SPONGE, 0.6F, 0.0F, SoundType.SLIME);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":cheese_ore")
    public static Block CHEESE_ORE = new BlockGeneric("cheese_ore", Material.ROCK, 2.0F, 3.0F, SoundType.STONE) { public net.minecraft.item.Item getItemDropped(net.minecraft.block.state.IBlockState s, java.util.Random r, int f) { return com.github.alexthe666.rats.server.items.RatsItemRegistry.CHEESE; } public int quantityDroppedWithBonus(int f, java.util.Random r) { return 1 + r.nextInt(3 + f); } protected boolean canSilkHarvest() { return true; } }.setHarvestLevel2("pickaxe", 0);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":manhole")
    public static Block MANHOLE = new BlockPiratWood.Manhole();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_upgrade_block")
    public static Block RAT_UPGRADE_BLOCK = new BlockGeneric("rat_upgrade_block", Material.CLAY, 0.6F, 0.0F, SoundType.SLIME);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":ratlantis_upgrade_block")
    public static Block RATLANTIS_UPGRADE_BLOCK = new BlockGeneric("ratlantis_upgrade_block", Material.CLAY, 0.6F, 0.0F, SoundType.SLIME);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":ratlantis_reactor")
    public static Block RATLANTIS_REACTOR = new BlockGeneric("ratlantis_reactor", Material.IRON, 5.0F, 6.0F, SoundType.METAL, 1.0F).setHarvestLevel2("pickaxe", 2);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":cauldron_blue_cheese")
    public static Block BLUE_CHEESE_CAULDRON = new BlockCheeseCauldron("cauldron_blue_cheese", true);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":potted_pirat_sapling")
    public static Block POTTED_PIRAT_SAPLING = new BlockPiratWood.PottedSapling();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_quarry")
    public static Block RAT_QUARRY = new BlockRatQuarry();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":rat_quarry_platform")
    public static Block RAT_QUARRY_PLATFORM = new BlockRatQuarry.Platform();

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_cracked_stairs")
    public static Block MARBLED_CHEESE_BRICK_CRACKED_STAIRS = new BlockGenericStairs(MARBLED_CHEESE_BRICK_CRACKED.getDefaultState(), "marbled_cheese_brick_cracked_stairs");

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_mossy_stairs")
    public static Block MARBLED_CHEESE_BRICK_MOSSY_STAIRS = new BlockGenericStairs(MARBLED_CHEESE_BRICK_MOSSY.getDefaultState(), "marbled_cheese_brick_mossy_stairs");

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_cracked_slab")
    public static Block MARBLED_CHEESE_BRICK_CRACKED_SLAB = new BlockLegacySlab.Half("marbled_cheese_brick_cracked_slab", MARBLED_CHEESE_BRICK_CRACKED, () -> RatsBlockRegistry.MARBLED_CHEESE_BRICK_CRACKED_SLAB, () -> RatsBlockRegistry.MARBLED_CHEESE_BRICK_CRACKED_DOUBLESLAB);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_cracked_slab_double")
    public static Block MARBLED_CHEESE_BRICK_CRACKED_DOUBLESLAB = new BlockLegacySlab.Double("marbled_cheese_brick_cracked_slab", MARBLED_CHEESE_BRICK_CRACKED, () -> RatsBlockRegistry.MARBLED_CHEESE_BRICK_CRACKED_SLAB, () -> RatsBlockRegistry.MARBLED_CHEESE_BRICK_CRACKED_DOUBLESLAB);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_mossy_slab")
    public static Block MARBLED_CHEESE_BRICK_MOSSY_SLAB = new BlockLegacySlab.Half("marbled_cheese_brick_mossy_slab", MARBLED_CHEESE_BRICK_MOSSY, () -> RatsBlockRegistry.MARBLED_CHEESE_BRICK_MOSSY_SLAB, () -> RatsBlockRegistry.MARBLED_CHEESE_BRICK_MOSSY_DOUBLESLAB);

    @GameRegistry.ObjectHolder(RatsMod.MODID + ":marbled_cheese_brick_mossy_slab_double")
    public static Block MARBLED_CHEESE_BRICK_MOSSY_DOUBLESLAB = new BlockLegacySlab.Double("marbled_cheese_brick_mossy_slab", MARBLED_CHEESE_BRICK_MOSSY, () -> RatsBlockRegistry.MARBLED_CHEESE_BRICK_MOSSY_SLAB, () -> RatsBlockRegistry.MARBLED_CHEESE_BRICK_MOSSY_DOUBLESLAB);




    public static Fluid MILK_FLUID = new Fluid("milk", new ResourceLocation("rats", "blocks/milk"), new ResourceLocation("rats", "blocks/milk_flowing"), new ResourceLocation("rats", "blocks/milk_flowing")) {
        @Override
        public String getLocalizedName(FluidStack fs) {
            return I18n.translateToLocal("tile.rats.milk.name");
        }
    }.setUnlocalizedName("rats.milk");

    static {
        for (int i = 0; i < 16; i++) {
            RAT_TUBE_COLOR[i] = new BlockRatTube(EnumDyeColor.byMetadata(i).getName());
        }
    }

    static {
        if (!Loader.isModLoaded(TinkersCompatBridge.TC_MOD_ID)) {
            FluidRegistry.registerFluid(MILK_FLUID);
        }
    }
}