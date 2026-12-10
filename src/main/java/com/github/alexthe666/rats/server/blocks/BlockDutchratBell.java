package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.tile.TileEntityDutchratBell;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumRarity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;

import javax.annotation.Nullable;

/** Flying Dutchrat's Bell (Rats 1.20): a ghost-wood floor bell; ring it at night to summon the Flying Dutchrat. Redstone rings it too. */
public class BlockDutchratBell extends BlockContainer {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0, 0, 4 / 16D, 1, 1, 12 / 16D);
    private static final AxisAlignedBB AABB_X = new AxisAlignedBB(4 / 16D, 0, 0, 12 / 16D, 1, 1);

    public BlockDutchratBell() {
        super(Material.IRON);
        this.setHardness(5.0F);
        this.setResistance(6.0F);
        this.setSoundType(SoundType.ANVIL);
        this.setCreativeTab(RatsMod.TAB);
        this.setTranslationKey("rats.dutchrat_bell");
        this.setRegistryName(RatsMod.MODID, "dutchrat_bell");
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
        GameRegistry.registerTileEntity(TileEntityDutchratBell.class, new net.minecraft.util.ResourceLocation(RatsMod.MODID, "dutchrat_bell"));
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return state.getValue(FACING).getAxis() == EnumFacing.Axis.Z ? AABB_X : AABB;
    }

    public boolean ring(World world, BlockPos pos, EnumFacing dir) {
        TileEntity te = world.getTileEntity(pos);
        if (world.isRemote || !(te instanceof TileEntityDutchratBell)) return te instanceof TileEntityDutchratBell;
        TileEntityDutchratBell bell = (TileEntityDutchratBell) te;
        if (bell.canDestroyBell()) {
            boolean spooky = !world.isDaytime() && world.getDifficulty() != EnumDifficulty.PEACEFUL
                    && (!RatsMod.CONFIG_OPTIONS.summonDutchratOnlyInRatlantis || world.provider.getDimension() == RatsMod.CONFIG_OPTIONS.ratlantisDimensionId);
            world.playSound(null, pos, spooky ? RatsSoundRegistry.DUTCHRAT_BELL : SoundEvents.BLOCK_NOTE_BELL, SoundCategory.BLOCKS, 2.0F, spooky ? 1.0F : 0.5F);
            bell.onHit(dir.getAxis() == EnumFacing.Axis.Y ? EnumFacing.NORTH : dir);
        }
        return true;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        return ring(world, pos, facing);
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, net.minecraft.block.Block block, BlockPos from) {
        if (world.isBlockPowered(pos)) ring(world, pos, state.getValue(FACING));
    }

    @Override
    public boolean eventReceived(IBlockState state, World world, BlockPos pos, int id, int param) {
        TileEntity te = world.getTileEntity(pos);
        return te != null && te.receiveClientEvent(id, param);
    }

    @Override
    public boolean canEntityDestroy(IBlockState state, IBlockAccess world, BlockPos pos, Entity entity) {
        TileEntity te = world.getTileEntity(pos);
        return !(te instanceof TileEntityDutchratBell) || ((TileEntityDutchratBell) te).canDestroyBell();
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING);
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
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
        return BlockFaceShape.UNDEFINED;
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityDutchratBell();
    }
}
