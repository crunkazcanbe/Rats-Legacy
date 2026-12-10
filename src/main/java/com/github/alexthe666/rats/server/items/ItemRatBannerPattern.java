package com.github.alexthe666.rats.server.items;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.BannerPattern;
import net.minecraftforge.common.util.EnumHelper;

/**
 * Rats 1.20 banner pattern items on 1.12: each item adds a vanilla BannerPattern (EnumHelper) whose crafting stack is
 * this item - put it in the crafting grid with a banner + dye to apply the pattern. The item stays (container item).
 * Pattern art = assets/minecraft/textures/entity/banner|shield/rats_<id>.png (Rats, LGPL-3.0).
 */
public class ItemRatBannerPattern extends ItemGeneric {

    public ItemRatBannerPattern(String id, String hash) {
        super(id + "_banner_pattern", 1);
        this.setMaxStackSize(1);
        this.setContainerItem(this);
        EnumHelper.addEnum(BannerPattern.class, "RATS_" + id.toUpperCase(), new Class<?>[]{String.class, String.class, ItemStack.class},
                "rats_" + id, hash, new ItemStack(this));
    }
}
