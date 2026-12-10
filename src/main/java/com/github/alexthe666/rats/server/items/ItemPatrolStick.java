package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.EntityRat;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/** Patrol Staff (Rats 1.20): right-click your rat to bind it, right-click blocks to add/remove patrol points, sneak-use in air to clear the route. */
public class ItemPatrolStick extends Item {
    public ItemPatrolStick() {
        this.setCreativeTab(RatsMod.TAB);
        this.setTranslationKey("rats.patrol_stick");
        this.setRegistryName(RatsMod.MODID, "patrol_stick");
        this.setMaxStackSize(1);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (target instanceof EntityRat && ((EntityRat) target).isOwner(player)) {
            ItemStack held = player.getHeldItem(hand);
            if (!held.hasTagCompound()) held.setTagCompound(new NBTTagCompound());
            held.getTagCompound().setUniqueId("Rat", target.getUniqueID());
            player.sendStatusMessage(new TextComponentTranslation("entity.rats.rat.staff.bind", target.getName()), true);
            player.swingArm(hand);
            return true;
        }
        return false;
    }

    @Nullable
    private static EntityRat boundRat(World world, ItemStack stack) {
        if (!(world instanceof WorldServer) || !stack.hasTagCompound() || !stack.getTagCompound().hasUniqueId("Rat")) return null;
        UUID id = stack.getTagCompound().getUniqueId("Rat");
        Entity e = ((WorldServer) world).getEntityFromUuid(id);
        return e instanceof EntityRat ? (EntityRat) e : null;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        if (world.isRemote) return EnumActionResult.SUCCESS;
        EntityRat rat = boundRat(world, player.getHeldItem(hand));
        if (rat == null) {
            player.sendStatusMessage(new TextComponentTranslation("item.rats.patrol_stick.desc0"), true);
            return EnumActionResult.FAIL;
        }
        String at = pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
        if (rat.patrolNodes.remove(pos)) {
            player.sendStatusMessage(new TextComponentTranslation("item.rats.patrol_staff.remove_node", at), true);
        } else {
            rat.patrolNodes.add(pos.toImmutable());
            player.sendStatusMessage(new TextComponentTranslation("item.rats.patrol_staff.add_node", at), true);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking() && !world.isRemote) {
            EntityRat rat = boundRat(world, stack);
            if (rat != null) {
                rat.patrolNodes.clear();
                player.sendStatusMessage(new TextComponentTranslation("item.rats.patrol_staff.remove_nodes"), true);
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.format("item.rats.patrol_stick.desc0"));
        tooltip.add(TextFormatting.GRAY + I18n.format("item.rats.patrol_stick.desc1"));
    }
}
