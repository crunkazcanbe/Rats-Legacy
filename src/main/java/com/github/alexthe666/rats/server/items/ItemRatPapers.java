package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.server.entity.EntityRat;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** Rat Papers (Rats 1.20): bind to your rat, then right-click another player to give the rat to them. */
public class ItemRatPapers extends ItemGeneric {

    public ItemRatPapers() {
        super("rat_papers");
        this.setMaxStackSize(1);
    }

    private static boolean isBound(ItemStack stack) {
        return stack.getTagCompound() != null && stack.getTagCompound().hasUniqueId("RatUUID");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack) {
        return isBound(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        if (!isBound(stack)) {
            tooltip.add(I18n.format("item.rats.rat_papers.desc0"));
            tooltip.add(I18n.format("item.rats.rat_papers.desc1"));
        }
        tooltip.add(I18n.format("item.rats.rat_papers.desc2"));
        if (isBound(stack)) {
            String name = stack.getTagCompound().getString("RatName");
            tooltip.add(I18n.format("item.rats.rat_papers.bound", name.isEmpty() ? I18n.format("entity.rat.name") : name));
        }
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        stack = player.getHeldItem(hand);
        if (target instanceof EntityPlayer && isBound(stack)) {
            if (!player.world.isRemote) {
                Entity e = ((WorldServer) player.world).getEntityFromUuid(stack.getTagCompound().getUniqueId("RatUUID"));
                if (e instanceof EntityRat && ((EntityRat) e).isTamed() && ((EntityRat) e).isOwner(player)) {
                    ((EntityRat) e).setTamedBy((EntityPlayer) target);
                    stack.shrink(1);
                    player.world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.PLAYERS, 1.0F, 1.5F);
                }
            }
            return true;
        }
        if (target instanceof EntityRat && ((EntityRat) target).isTamed() && ((EntityRat) target).isOwner(player)) {
            NBTTagCompound tag = stack.getTagCompound() == null ? new NBTTagCompound() : stack.getTagCompound();
            tag.setUniqueId("RatUUID", target.getUniqueID());
            tag.setString("RatName", target.hasCustomName() ? target.getCustomNameTag() : "");
            stack.setTagCompound(tag);
            return true;
        }
        return false;
    }
}
