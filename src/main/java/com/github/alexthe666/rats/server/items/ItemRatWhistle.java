package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.EntityRat;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import java.util.List;

/** Rat Whistle (Rats 1.20): every tamed rat of yours with a home point nearby teleports back home. */
public class ItemRatWhistle extends ItemGeneric {

    public ItemRatWhistle() {
        super("rat_whistle", 1);
        this.setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        player.getCooldownTracker().setCooldown(this, 5);
        float range = 48 * RatsMod.CONFIG_OPTIONS.ratFluteDistance;
        int count = 0;
        if (!world.isRemote) {
            List<EntityRat> rats = world.getEntitiesWithinAABB(EntityRat.class, new AxisAlignedBB(player.getPosition()).grow(range, 256, range),
                    rat -> rat != null && rat.isTamed() && rat.isOwner(player) && rat.getHomePosition() != null && !BlockPos.ORIGIN.equals(rat.getHomePosition()));
            for (EntityRat rat : rats) {
                BlockPos home = rat.getHomePosition();
                if (world.isBlockLoaded(home) && rat.getDistanceSq(home) > 4 && !rat.isRiding()) {
                    rat.attemptTeleport(home.getX() + 0.5D, home.getY() + 1, home.getZ() + 0.5D);
                    count++;
                }
            }
            player.sendStatusMessage(new TextComponentTranslation("item.rats.rat_flute.rat_count", count), true);
        }
        player.swingArm(hand);
        world.playSound(null, player.posX, player.posY, player.posZ, RatsSoundRegistry.RAT_WHISTLE, SoundCategory.PLAYERS, 1, 1.25F);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }
}
