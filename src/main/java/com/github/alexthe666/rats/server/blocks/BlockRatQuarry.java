package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.tile.TileEntityRatQuarry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Rats 1.20 Rat Quarry (+ its platform): give a rat the Quarry upgrade, set this block as its deposit, command Harvest. */
public class BlockRatQuarry extends BlockContainer {
    public BlockRatQuarry() {
        super(Material.ROCK);
        this.setHardness(3.0F);
        this.setResistance(10.0F);
        this.setSoundType(SoundType.STONE);
        this.setCreativeTab(RatsMod.TAB);
        this.setTranslationKey("rats.rat_quarry");
        this.setRegistryName(RatsMod.MODID, "rat_quarry");
        GameRegistry.registerTileEntity(TileEntityRatQuarry.class, new net.minecraft.util.ResourceLocation(RatsMod.MODID, "rat_quarry"));
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityRatQuarry();
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        TileEntity te = world.getTileEntity(pos);
        if (!world.isRemote && te instanceof TileEntityRatQuarry) player.displayGUIChest((TileEntityRatQuarry) te);
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntityRatQuarry) InventoryHelper.dropInventoryItems(world, pos, (TileEntityRatQuarry) te);
        super.breakBlock(world, pos, state);
    }

    public static class Platform extends Block {
        private static final AxisAlignedBB AABB = new AxisAlignedBB(0, 0.8125D, 0, 1, 1, 1);

        public Platform() {
            super(Material.ROCK);
            this.setHardness(1.0F);
            this.setSoundType(SoundType.STONE);
            this.setCreativeTab(RatsMod.TAB);
            this.setTranslationKey("rats.rat_quarry_platform");
            this.setRegistryName(RatsMod.MODID, "rat_quarry_platform");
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
        public BlockRenderLayer getRenderLayer() {
            return BlockRenderLayer.CUTOUT;
        }

        @Override
        public net.minecraft.block.state.BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) {
            return f == EnumFacing.UP ? net.minecraft.block.state.BlockFaceShape.SOLID : net.minecraft.block.state.BlockFaceShape.UNDEFINED;
        }
    }
}
