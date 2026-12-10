package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.tile.TileEntityTrashCan;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

/**
 * Trash Can (Rats 1.20): open/close the lid with an empty hand (or sneaking); throw 7 blocks in to compact them into a
 * Garbage Pile, then click again (or pull from the bottom with a hopper) to take it out. Hoppers can feed blocks in from the top/sides.
 */
public class BlockTrashCan extends BlockContainer {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 7);
    public static final PropertyBool OPEN = PropertyBool.create("open");
    private static final AxisAlignedBB AABB = new AxisAlignedBB(1 / 16D, 0, 1 / 16D, 15 / 16D, 1.125D, 15 / 16D);

    public BlockTrashCan() {
        super(Material.IRON);
        this.setHardness(3.0F);
        this.setResistance(6.0F);
        this.setSoundType(SoundType.METAL);
        this.setHarvestLevel("pickaxe", 0);
        this.setCreativeTab(RatsMod.TAB);
        this.setTranslationKey("rats.trash_can");
        this.setRegistryName(RatsMod.MODID, "trash_can");
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(OPEN, false).withProperty(LEVEL, 0));
        GameRegistry.registerTileEntity(TileEntityTrashCan.class, new net.minecraft.util.ResourceLocation(RatsMod.MODID, "trash_can"));
    }

    public static ItemStack garbage() {
        return new ItemStack(RatsBlockRegistry.GARBAGE_PILE);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return AABB;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        ItemStack stack = player.getHeldItem(hand);
        if (!player.isSneaking() && state.getValue(OPEN)) {
            TileEntity te0 = world.getTileEntity(pos);
            if (!(te0 instanceof TileEntityTrashCan)) return false;
            TileEntityTrashCan can = (TileEntityTrashCan) te0;
            int level = can.getLevel();
            if (level == 7) {
                if (!world.isRemote) {
                    EntityItem item = new EntityItem(world, pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D, garbage());
                    item.setDefaultPickupDelay();
                    world.spawnEntity(item);
                    can.setLevel(0);
                }
                world.playSound(null, pos, RatsSoundRegistry.TRASH_CAN_EMPTY, SoundCategory.BLOCKS, 1.0F, 1.0F);
                return true;
            } else if (stack.getItem() instanceof ItemBlock) {
                Block b = ((ItemBlock) stack.getItem()).getBlock();
                if (b == this || b == RatsBlockRegistry.GARBAGE_PILE) {
                    if (!world.isRemote) player.sendStatusMessage(new TextComponentString("This block can't be used here.").setStyle(new net.minecraft.util.text.Style().setColor(TextFormatting.RED)), true);
                    return true;
                }
                if (!player.isCreative()) stack.shrink(1);
                if (!world.isRemote) can.setLevel(level + 1);
                for (int i = 0; i < 40; i++) {
                    world.spawnParticle(EnumParticleTypes.BLOCK_CRACK, pos.getX() + 0.3D + world.rand.nextDouble() * 0.4D, pos.getY() + (level * 2 + 1) * 0.1D, pos.getZ() + 0.3D + world.rand.nextDouble() * 0.4D, 0, 0, 0, Block.getStateId(RatsBlockRegistry.GARBAGE_PILE.getDefaultState()));
                }
                world.playSound(null, pos, RatsSoundRegistry.TRASH_CAN_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
                return true;
            }
        }
        if (player.isSneaking() || stack.isEmpty()) {
            TileEntity te = world.getTileEntity(pos);
            if (te instanceof TileEntityTrashCan) {
                float p = ((TileEntityTrashCan) te).lidProgress;
                if (p == 0.0F || p == 20.0F) {
                    world.playSound(null, pos, RatsSoundRegistry.TRASH_CAN_OPEN, SoundCategory.BLOCKS, 0.5F, 0.75F + world.rand.nextFloat() * 0.5F);
                    if (!world.isRemote) world.setBlockState(pos, state.withProperty(OPEN, !state.getValue(OPEN)));
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntityTrashCan && ((TileEntityTrashCan) te).getLevel() == 7 && !world.isRemote) {
            spawnAsEntity(world, pos, garbage());
        }
        super.breakBlock(world, pos, state);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        int lv = getActualState(state, world, pos).getValue(LEVEL);
        if (state.getValue(OPEN) && lv > 0 && rand.nextFloat() <= lv * 0.05F) {
            RatsMod.PROXY.spawnParticle("fly", pos.getX() + rand.nextFloat(), pos.getY() + 1.0D + rand.nextFloat(), pos.getZ() + rand.nextFloat(), 0, 0, 0);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.format("tile.rats.trash_can.desc0"));
        tooltip.add(TextFormatting.GRAY + I18n.format("tile.rats.trash_can.desc1"));
        tooltip.add(TextFormatting.GRAY + I18n.format("tile.rats.trash_can.desc2"));
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    // meta = facing (2 bits) + open (1 bit); LEVEL (3 bits) does not fit, so it lives in the tile entity (getActualState).
    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(OPEN, (meta & 4) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(OPEN) ? 4 : 0);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, OPEN, LEVEL);
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        TileEntity te = world instanceof net.minecraft.world.ChunkCache ? ((net.minecraft.world.ChunkCache) world).getTileEntity(pos, net.minecraft.world.chunk.Chunk.EnumCreateEntityType.CHECK) : world.getTileEntity(pos);
        return te instanceof TileEntityTrashCan ? state.withProperty(LEVEL, ((TileEntityTrashCan) te).getLevel()) : state;
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        TileEntity te = world.getTileEntity(pos);
        return te instanceof TileEntityTrashCan ? ((TileEntityTrashCan) te).getLevel() * 2 + (((TileEntityTrashCan) te).getLevel() == 7 ? 1 : 0) : 0;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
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
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return face == EnumFacing.DOWN ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityTrashCan();
    }
}
