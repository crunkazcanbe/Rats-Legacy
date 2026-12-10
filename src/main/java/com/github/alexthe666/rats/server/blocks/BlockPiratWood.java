package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.*;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** Ghost Pirat wood set (Rats 1.20): log/wood (+stripped), leaves, sapling + ghost tree, fence, gate, door, trapdoor, button, plate, slab. */
public class BlockPiratWood {

    static <T extends Block> T named(T b, String name) {
        b.setCreativeTab(RatsMod.TAB);
        b.setTranslationKey("rats." + name);
        b.setRegistryName(RatsMod.MODID, name);
        return b;
    }

    /** Log/wood pillar that an axe strips (1.20 behaviour). */
    public static class Log extends BlockGenericPillar {
        private final boolean strippable;

        public Log(String name, boolean strippable) {
            super(name, Material.WOOD, 2.0F, 2.0F, SoundType.WOOD);
            this.setHarvestLevel("axe", 0);
            this.strippable = strippable;
            Blocks.FIRE.setFireInfo(this, 5, 5);
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            ItemStack held = player.getHeldItem(hand);
            if (strippable && held.getItem() instanceof ItemAxe) {
                Block to = this == RatsBlockRegistry.PIRAT_LOG ? RatsBlockRegistry.STRIPPED_PIRAT_LOG : RatsBlockRegistry.STRIPPED_PIRAT_WOOD;
                world.playSound(player, pos, SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 1.0F, 1.0F);
                if (!world.isRemote) {
                    IBlockState ns = to.getDefaultState();
                    if (ns.getPropertyKeys().contains(AXIS)) ns = ns.withProperty(AXIS, state.getValue(AXIS));
                    world.setBlockState(pos, ns, 11);
                    held.damageItem(1, player);
                }
                return true;
            }
            return false;
        }

        @Override
        public boolean canSustainLeaves(IBlockState state, IBlockAccess world, BlockPos pos) {
            return true;
        }

        @Override
        public boolean isWood(IBlockAccess world, BlockPos pos) {
            return true;
        }
    }

    public static class Leaves extends BlockLeaves {
        public Leaves() {
            named(this, "pirat_leaves");
            this.setDefaultState(this.blockState.getBaseState().withProperty(CHECK_DECAY, true).withProperty(DECAYABLE, true));
            Blocks.FIRE.setFireInfo(this, 30, 60);
        }

        @Override
        public Item getItemDropped(IBlockState state, Random rand, int fortune) {
            return Item.getItemFromBlock(RatsBlockRegistry.PIRAT_SAPLING);
        }

        @Override
        protected int getSaplingDropChance(IBlockState state) {
            return 20;
        }

        @Override
        public BlockPlanks.EnumType getWoodType(int meta) {
            return BlockPlanks.EnumType.OAK;
        }

        @Override
        public NonNullList<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
            return NonNullList.withSize(1, new ItemStack(this));
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, CHECK_DECAY, DECAYABLE);
        }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return this.getDefaultState().withProperty(DECAYABLE, (meta & 4) == 0).withProperty(CHECK_DECAY, (meta & 8) > 0);
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            int i = 0;
            if (!state.getValue(DECAYABLE)) i |= 4;
            if (state.getValue(CHECK_DECAY)) i |= 8;
            return i;
        }

        @Override
        public boolean isOpaqueCube(IBlockState state) {
            return Blocks.LEAVES.isOpaqueCube(state);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public net.minecraft.util.BlockRenderLayer getRenderLayer() {
            return Blocks.LEAVES.getRenderLayer();
        }

        @Override
        @SideOnly(Side.CLIENT)
        public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
            return Blocks.LEAVES.shouldSideBeRendered(state, world, pos, side);
        }
    }

    public static class Sapling extends BlockBush implements IGrowable {
        public static final PropertyInteger STAGE = PropertyInteger.create("stage", 0, 1);
        protected static final AxisAlignedBB AABB = new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 0.8D, 0.9D);

        public Sapling() {
            named(this, "pirat_sapling");
            this.setSoundType(SoundType.PLANT);
            this.setDefaultState(this.blockState.getBaseState().withProperty(STAGE, 0));
        }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
            return AABB;
        }

        @Override
        public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
            if (!world.isRemote) {
                super.updateTick(world, pos, state, rand);
                if (world.getLightFromNeighbors(pos.up()) >= 9 && rand.nextInt(7) == 0) grow(world, rand, pos, state);
            }
        }

        @Override
        public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
            return true;
        }

        @Override
        public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) {
            return world.rand.nextFloat() < 0.45D;
        }

        @Override
        public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
            if (state.getValue(STAGE) == 0) {
                world.setBlockState(pos, state.withProperty(STAGE, 1), 4);
            } else {
                generateGhostTree(world, rand, pos, true);
            }
        }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return this.getDefaultState().withProperty(STAGE, meta & 1);
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            return state.getValue(STAGE);
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, STAGE);
        }
    }

    /**
     * Ghost pirat tree, shaped like the 1.20 cherry-style "ghost_pirat_tree" feature: a trunk that forks into 1-2 leaning
     * branches, each capped with a wide flat canopy (radius 4, holes at the corners) and hanging leaves underneath.
     */
    public static boolean generateGhostTree(World world, Random rand, BlockPos pos, boolean checkSpace) {
        int trunk = 4 + rand.nextInt(3);
        for (int y = 1; y <= trunk + 4; y++) {
            if (checkSpace && !world.isAirBlock(pos.up(y)) && !(world.getBlockState(pos.up(y)).getBlock() instanceof BlockLeaves)) return false;
        }
        IBlockState log = RatsBlockRegistry.PIRAT_LOG.getDefaultState();
        IBlockState leaves = RatsBlockRegistry.PIRAT_LEAVES.getDefaultState().withProperty(BlockLeaves.CHECK_DECAY, false);
        world.setBlockState(pos, log, 2);
        for (int y = 1; y < trunk; y++) world.setBlockState(pos.up(y), log, 2);
        BlockPos top = pos.up(trunk - 1);
        int branches = 1 + rand.nextInt(2);
        EnumFacing first = EnumFacing.HORIZONTALS[rand.nextInt(4)];
        for (int b = 0; b < branches; b++) {
            EnumFacing dir = b == 0 ? first : first.getOpposite();
            BlockPos p = top;
            int len = 2 + rand.nextInt(2);
            for (int i = 0; i < len; i++) {
                p = p.up().offset(dir);
                world.setBlockState(p, log.withProperty(BlockRotatedPillar.AXIS, dir.getAxis()), 2);
            }
            p = p.up();
            world.setBlockState(p, log, 2);
            canopy(world, rand, p, leaves);
        }
        return true;
    }

    private static void canopy(World world, Random rand, BlockPos c, IBlockState leaves) {
        for (int y = -1; y <= 2; y++) {
            int r = y == 2 ? 2 : (y == -1 ? 3 : 4);
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    boolean corner = Math.abs(x) == r && Math.abs(z) == r;
                    if (corner && rand.nextFloat() < 0.75F) continue;
                    if (x * x + z * z > r * r + 1) continue;
                    BlockPos p = c.add(x, y, z);
                    if (world.isAirBlock(p)) world.setBlockState(p, leaves, 2);
                    if (y == -1 && (Math.abs(x) == r || Math.abs(z) == r) && rand.nextFloat() < 0.5F) {
                        for (int h = 1; h <= 1 + rand.nextInt(2); h++) {
                            if (world.isAirBlock(p.down(h))) world.setBlockState(p.down(h), leaves, 2);
                        }
                    }
                }
            }
        }
    }

    /** Rats 1.20 potted_pirat_sapling: right-click a flower pot with a Ghost Pirat sapling (vanilla 1.12 pots only take vanilla plants). */
    public static class PottedSapling extends Block {
        private static final AxisAlignedBB AABB = new AxisAlignedBB(0.3125D, 0.0D, 0.3125D, 0.6875D, 0.375D, 0.6875D);

        public PottedSapling() {
            super(Material.CIRCUITS);
            this.setTranslationKey("rats.potted_pirat_sapling");
            this.setRegistryName(RatsMod.MODID, "potted_pirat_sapling");
        }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
            return AABB;
        }

        @Override
        public boolean isOpaqueCube(IBlockState state) {
            return false;
        }

        @Override
        public boolean isFullCube(IBlockState state) {
            return false;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public net.minecraft.util.BlockRenderLayer getRenderLayer() {
            return net.minecraft.util.BlockRenderLayer.CUTOUT;
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
            if (!player.getHeldItem(hand).isEmpty()) return false;
            if (!world.isRemote) {
                player.setHeldItem(hand, new ItemStack(RatsBlockRegistry.PIRAT_SAPLING));
                world.setBlockState(pos, Blocks.FLOWER_POT.getDefaultState());
            }
            return true;
        }

        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            drops.add(new ItemStack(net.minecraft.init.Items.FLOWER_POT));
            drops.add(new ItemStack(RatsBlockRegistry.PIRAT_SAPLING));
        }

        @Override
        public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
            return new ItemStack(RatsBlockRegistry.PIRAT_SAPLING);
        }

        @Override
        public boolean canPlaceBlockAt(World world, BlockPos pos) {
            return world.getBlockState(pos.down()).isTopSolid();
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (!world.getBlockState(pos.down()).isTopSolid()) {
                this.dropBlockAsItem(world, pos, state, 0);
                world.setBlockToAir(pos);
            }
        }

        @Override
        public net.minecraft.block.state.BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) {
            return net.minecraft.block.state.BlockFaceShape.UNDEFINED;
        }
    }

    public static class Fence extends BlockFence {
        public Fence() {
            super(Material.WOOD, MapColor.GREEN);
            named(this, "pirat_fence");
            this.setHardness(2.0F).setResistance(5.0F);
            this.setSoundType(SoundType.WOOD);
        }
    }

    public static class Gate extends BlockFenceGate {
        public Gate() {
            super(BlockPlanks.EnumType.OAK);
            named(this, "pirat_fence_gate");
            this.setHardness(2.0F).setResistance(5.0F);
            this.setSoundType(SoundType.WOOD);
        }
    }

    public static class Door extends BlockDoor implements ICustomRendered {
        public Door() {
            super(Material.WOOD);
            named(this, "pirat_door");
            this.setHardness(3.0F);
            this.setSoundType(SoundType.WOOD);
            this.setCreativeTab(null);
        }

        @Override
        public Item getItemDropped(IBlockState state, Random rand, int fortune) {
            return state.getValue(HALF) == EnumDoorHalf.UPPER ? net.minecraft.init.Items.AIR : RatsItemRegistry.PIRAT_DOOR;
        }

        @Override
        public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
            return new ItemStack(RatsItemRegistry.PIRAT_DOOR);
        }

        @Override
        public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
            return new ItemStack(RatsItemRegistry.PIRAT_DOOR);
        }
    }

    public static class Trapdoor extends BlockTrapDoor {
        public Trapdoor() {
            super(Material.WOOD);
            named(this, "pirat_trapdoor");
            this.setHardness(3.0F);
            this.setSoundType(SoundType.WOOD);
        }
    }

    /** Manhole Cover (Rats 1.20): an iron trapdoor-like grate that opens by hand or redstone. */
    public static class Manhole extends BlockTrapDoor {
        public Manhole() {
            super(Material.IRON);
            named(this, "manhole");
            this.setHardness(1.5F);
            this.setSoundType(SoundType.METAL);
        }
    }

    public static class Button extends BlockButtonWood {
        public Button() {
            super();
            named(this, "pirat_button");
            this.setHardness(0.5F);
        }
    }

    public static class Plate extends BlockPressurePlate {
        public Plate() {
            super(Material.WOOD, Sensitivity.EVERYTHING);
            named(this, "pirat_pressure_plate");
            this.setHardness(0.5F);
            this.setSoundType(SoundType.WOOD);
        }
    }

    public static class Slab {
        public static class Double extends BlockGenericSlab {
            public Double() {
                super("pirat_slab", 2.0F, 3.0F, SoundType.WOOD, Material.WOOD, RatsBlockRegistry.PIRAT_PLANKS);
                this.setHarvestLevel("axe", 0);
            }

            @Override
            public Item getItem() {
                return Item.getItemFromBlock(RatsBlockRegistry.PIRAT_SLAB);
            }

            @Override
            public boolean isDouble() {
                return true;
            }

            @Override
            public ItemBlock getItemBlock() {
                return new ItemBlockGenericSlab(this, RatsBlockRegistry.PIRAT_SLAB, RatsBlockRegistry.PIRAT_DOUBLESLAB);
            }
        }

        public static class Half extends BlockGenericSlab {
            public Half() {
                super("pirat_slab", 2.0F, 3.0F, SoundType.WOOD, Material.WOOD, RatsBlockRegistry.PIRAT_SLAB);
                this.setHarvestLevel("axe", 0);
            }

            @Override
            public Item getItem() {
                return Item.getItemFromBlock(RatsBlockRegistry.PIRAT_SLAB);
            }

            @Override
            public boolean isDouble() {
                return false;
            }

            @Override
            public ItemBlock getItemBlock() {
                return new ItemBlockGenericSlab(this, RatsBlockRegistry.PIRAT_SLAB, RatsBlockRegistry.PIRAT_DOUBLESLAB);
            }
        }
    }
}
