package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.RatsMod;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Rat Upgrade: Mob Filter (Rats 1.20). The 1.20 item opens a mob-list GUI; here you build the list in the world instead:
 * right-click a mob to add/remove its type, sneak-right-click the air to switch whitelist/blacklist.
 */
public class ItemMobFilter extends ItemRatUpgrade {
    public ItemMobFilter() {
        super("rat_upgrade_mob_filter", 2, 0);
        this.setMaxStackSize(1);
    }

    public static boolean isWhitelist(ItemStack stack) {
        return !stack.hasTagCompound() || !stack.getTagCompound().getBoolean("Blacklist");
    }

    public static List<String> getMobs(ItemStack stack) {
        List<String> out = new ArrayList<>();
        if (stack.hasTagCompound()) {
            NBTTagList l = stack.getTagCompound().getTagList("Mobs", 8);
            for (int i = 0; i < l.tagCount(); i++) out.add(l.getStringTagAt(i));
        }
        return out;
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        ResourceLocation id = EntityList.getKey(target);
        if (id == null || target instanceof EntityPlayer) return false;
        ItemStack held = player.getHeldItem(hand);
        if (!held.hasTagCompound()) held.setTagCompound(new NBTTagCompound());
        List<String> mobs = getMobs(held);
        boolean removed = mobs.remove(id.toString());
        if (!removed) mobs.add(id.toString());
        NBTTagList l = new NBTTagList();
        for (String m : mobs) l.appendTag(new NBTTagString(m));
        held.getTagCompound().setTag("Mobs", l);
        if (!player.world.isRemote) player.sendStatusMessage(new TextComponentString((removed ? "- " : "+ ") + target.getName()), true);
        return true;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking()) {
            if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setBoolean("Blacklist", isWhitelist(stack));
            if (!world.isRemote) player.sendStatusMessage(new TextComponentTranslation("item.rats.rat_upgrade_mob_filter.mode",
                    new TextComponentTranslation(isWhitelist(stack) ? "item.rats.rat_upgrade_mob_filter.whitelist" : "item.rats.rat_upgrade_mob_filter.blacklist")), true);
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.format("item.rats.rat_upgrade_mob_filter.desc0"));
        tooltip.add(TextFormatting.GRAY + I18n.format("item.rats.rat_upgrade_mob_filter.desc1"));
        tooltip.add(TextFormatting.YELLOW + I18n.format("item.rats.rat_upgrade_mob_filter.mode", I18n.format(isWhitelist(stack) ? "item.rats.rat_upgrade_mob_filter.whitelist" : "item.rats.rat_upgrade_mob_filter.blacklist")));
        List<String> mobs = getMobs(stack);
        if (!mobs.isEmpty()) {
            tooltip.add(TextFormatting.GRAY + I18n.format("item.rats.rat_upgrade_mob_filter.selected_mobs"));
            for (String m : mobs) tooltip.add(TextFormatting.GRAY + "  " + I18n.format("entity." + EntityList.getTranslationName(new ResourceLocation(m)) + ".name"));
        }
    }
}
