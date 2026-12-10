package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.server.entity.EntityRattlingGun;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Rats 1.20 RattlingGunItem: places a Rattling Gun facing away from you. */
public class ItemRattlingGun extends ItemGeneric {
    public ItemRattlingGun() {
        super("rattling_gun", 1);
        this.setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        BlockPos at = pos.offset(facing);
        if (!world.getBlockState(at).getBlock().isReplaceable(world, at)) return EnumActionResult.FAIL;
        if (!world.isRemote) {
            EntityRattlingGun gun = new EntityRattlingGun(world);
            float yaw = MathHelper.wrapDegrees(player.rotationYaw + 180F);
            gun.setLocationAndAngles(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, yaw, 0);
            world.spawnEntity(gun);
            if (!player.capabilities.isCreativeMode) player.getHeldItem(hand).shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }
}
