package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.RatsMod;
import net.minecraft.block.Block;
import net.minecraft.item.ItemDoor;

public class ItemDoorNamed extends ItemDoor {
    public ItemDoorNamed(Block block, String name) {
        super(block);
        this.setCreativeTab(RatsMod.TAB);
        this.setTranslationKey("rats." + name);
        this.setRegistryName(RatsMod.MODID, name);
    }
}
