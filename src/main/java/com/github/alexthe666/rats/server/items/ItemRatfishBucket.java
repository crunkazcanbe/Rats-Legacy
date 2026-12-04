package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.EntityRatfish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBucket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Bucket of Ratfish: empties like a water bucket and lets the ratfish out. */
public class ItemRatfishBucket extends ItemBucket {
    public ItemRatfishBucket() {
        super(Blocks.FLOWING_WATER);
        this.setTranslationKey("rats.ratfish_bucket");
        this.setRegistryName(RatsMod.MODID, "ratfish_bucket");
        this.setCreativeTab(RatsMod.TAB);
        this.setMaxStackSize(1);
    }

    @Override
    public boolean tryPlaceContainedLiquid(@Nullable EntityPlayer player, World world, BlockPos pos) {
        boolean placed = super.tryPlaceContainedLiquid(player, world, pos);
        if (placed && !world.isRemote) {
            EntityRatfish fish = new EntityRatfish(world);
            fish.setLocationAndAngles(pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, world.rand.nextFloat() * 360F, 0);
            world.spawnEntity(fish);
        }
        return placed;
    }
}
