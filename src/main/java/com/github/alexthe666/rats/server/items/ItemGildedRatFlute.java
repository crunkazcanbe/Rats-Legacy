package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.EntityRatShot;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

/** Gilded Rat Flute (Rats 1.20): each toot fires a rat; 100 uses, repaired with Tangled Rat Tails. */
public class ItemGildedRatFlute extends ItemGeneric {
    public ItemGildedRatFlute() {
        super("gilded_rat_flute", 1);
        this.setMaxStackSize(1);
        this.setMaxDamage(100);
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == RatsItemRegistry.TANGLED_RAT_TAILS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            EntityRatShot shot = new EntityRatShot(world, player);
            shot.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 1.0F, 1.5F);
            world.spawnEntity(shot);
            stack.damageItem(1, player);
        }
        player.swingArm(hand);
        player.getCooldownTracker().setCooldown(this, 10);
        world.playSound(null, player.posX, player.posY, player.posZ, RatsSoundRegistry.getFluteSound(), SoundCategory.PLAYERS, 0.5F, 0.75F);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
