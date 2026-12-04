package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.server.entity.tile.TileEntityRatCageWheel;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;

import javax.annotation.Nullable;

/** Rat cage with a running wheel (from Rats 1.20). */
public class BlockRatCageWheel extends BlockRatCageBreedingLantern {

    public BlockRatCageWheel() {
        super("rat_cage_wheel", false);
        GameRegistry.registerTileEntity(TileEntityRatCageWheel.class, "rats.rat_cage_wheel");
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileEntityRatCageWheel) {
            ((TileEntityRatCageWheel) te).removeWheeler();
        }
        super.breakBlock(worldIn, pos, state);
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityRatCageWheel();
    }
}
