package com.github.alexthe666.rats.server.entity.tile;

import com.github.alexthe666.rats.server.blocks.BlockRatAttractor;
import com.github.alexthe666.rats.server.entity.EntityRat;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;

public class TileEntityRatAttractor extends TileEntity implements ITickable {
    private int ticks;

    @Override
    public void update() {
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockRatAttractor) || !state.getValue(BlockRatAttractor.POWERED)) {
            return;
        }
        ticks++;
        double x = pos.getX() + 0.5D, y = pos.getY(), z = pos.getZ() + 0.5D;
        if (world.isRemote) {
            world.spawnParticle(EnumParticleTypes.REDSTONE, x + (world.rand.nextDouble() - 0.5D) * 0.65D, y + 0.15D + (world.rand.nextDouble() - 0.5D), z + (world.rand.nextDouble() - 0.5D) * 0.65D, 0, 0, 0);
        } else if (ticks % 20 == 0 && world.rand.nextInt(3) == 0) {
            for (EntityRat rat : world.getEntitiesWithinAABB(EntityRat.class, new AxisAlignedBB(pos).grow(15))) {
                if (!rat.isTamed() && rat.getAttackTarget() == null) {
                    rat.getNavigator().tryMoveToXYZ(x, y, z, 1.0D);
                }
            }
        }
    }
}
