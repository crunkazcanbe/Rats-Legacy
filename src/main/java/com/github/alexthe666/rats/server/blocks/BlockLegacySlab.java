package com.github.alexthe666.rats.server.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

import java.util.function.Supplier;

/** Generic slab pair for the extra Rats 1.20 marbled cheese brick slabs (cracked / mossy). */
public abstract class BlockLegacySlab extends BlockGenericSlab {
    private final Supplier<Block> half, full;

    BlockLegacySlab(String name, Block base, Supplier<Block> half, Supplier<Block> full) {
        super(name, 2.0F, 10.0F, SoundType.STONE, Material.ROCK, base);
        this.half = half;
        this.full = full;
        this.setHarvestLevel("pickaxe", 0);
    }

    @Override
    public Item getItem() {
        return Item.getItemFromBlock(half.get());
    }

    @Override
    public ItemBlock getItemBlock() {
        return new ItemBlockGenericSlab(this, (BlockGenericSlab) half.get(), (BlockGenericSlab) full.get());
    }

    public static class Half extends BlockLegacySlab {
        public Half(String name, Block base, Supplier<Block> half, Supplier<Block> full) {
            super(name, base, half, full);
        }

        @Override
        public boolean isDouble() {
            return false;
        }
    }

    public static class Double extends BlockLegacySlab {
        public Double(String name, Block base, Supplier<Block> half, Supplier<Block> full) {
            super(name, base, half, full);
        }

        @Override
        public boolean isDouble() {
            return true;
        }
    }
}
