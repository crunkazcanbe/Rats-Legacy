package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.server.entity.EntityIllagerPiper;
import com.github.alexthe666.rats.server.entity.EntityRat;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import java.util.Random;

/** Rats 1.20 garbage variants: Diseased (plague rats), Purified (clean rats), Pied (Pied Pipers). */
public class BlockGarbageVariant extends BlockGarbage {
    private final int type;

    public BlockGarbageVariant(String name, int type) {
        super(name);
        this.type = type;
    }

    @Override
    protected EntityLiving createSpawn(World world) {
        if (type == 2) return world.rand.nextInt(4) == 0 ? new EntityIllagerPiper(world) : null;
        return new EntityRat(world);
    }

    @Override
    protected void prepareSpawn(EntityLiving mob) {
        if (mob instanceof EntityRat) ((EntityRat) mob).setPlague(type == 0);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return Item.getItemFromBlock(this);
    }
}
