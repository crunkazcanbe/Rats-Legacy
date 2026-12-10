package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Random;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@SuppressWarnings("deprecation")
public class BlockCheeseCauldron extends Block {

    private final boolean blue;

    public BlockCheeseCauldron() {
        this("cauldron_cheese", false);
    }

    /** blue = Rats 1.20 blue cheese cauldron: add sugar to a cheese cauldron, collect a Block of Blue Cheese. */
    public BlockCheeseCauldron(String name, boolean blue) {
        super(Material.IRON, MapColor.STONE);
        this.blue = blue;
        this.setHardness(2.0F);
        this.setSoundType(SoundType.WOOD);
        this.setCreativeTab(blue ? null : RatsMod.TAB);
        this.setTranslationKey("rats." + name);
        this.setRegistryName(RatsMod.MODID, name);
    }

    private ItemStack result() {
        return new ItemStack(this.blue ? RatsBlockRegistry.BLOCK_OF_BLUE_CHEESE : RatsBlockRegistry.BLOCK_OF_CHEESE);
    }

    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return FULL_BLOCK_AABB;
    }

    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    public boolean isFullCube(IBlockState state) {
        return false;
    }


    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return Items.CAULDRON;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state)
    {
        super.breakBlock(worldIn, pos, state);
        InventoryHelper.spawnItemStack(worldIn, pos.getX(), pos.getY(), pos.getZ(), this.result());
    }

    public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state) {
        return new ItemStack(Items.CAULDRON);
    }

    public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face) {
        if (face == EnumFacing.UP) {
            return BlockFaceShape.BOWL;
        } else {
            return face == EnumFacing.DOWN ? BlockFaceShape.UNDEFINED : BlockFaceShape.SOLID;
        }
    }

    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        playerIn.addStat(StatList.CAULDRON_USED);
        ItemStack held = playerIn.getHeldItem(hand);
        if (!this.blue && held.getItem() == Items.SUGAR) {
            if (!worldIn.isRemote) {
                worldIn.setBlockState(pos, RatsBlockRegistry.BLUE_CHEESE_CAULDRON.getDefaultState());
                if (!playerIn.capabilities.isCreativeMode) held.shrink(1);
                worldIn.playSound(null, pos, SoundEvents.ENTITY_ZOMBIE_INFECT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                worldIn.playSound(null, pos, SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.BLOCKS, 1.0F, 0.75F);
            } else {
                for (int i = 0; i < 10; i++) worldIn.spawnParticle(net.minecraft.util.EnumParticleTypes.ITEM_CRACK, pos.getX() + worldIn.rand.nextFloat(), pos.getY() + 0.9375D, pos.getZ() + worldIn.rand.nextFloat(), 0, worldIn.rand.nextFloat() * 0.25D + 0.1D, 0, Item.getIdFromItem(Items.SUGAR));
            }
            return true;
        }
        if (worldIn.isRemote) return true;
        worldIn.setBlockState(pos, Blocks.CAULDRON.getDefaultState());
        worldIn.playSound(null, pos, SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.BLOCKS, 1.0F, 1.0F);
        worldIn.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (!playerIn.inventory.addItemStackToInventory(this.result())) {
            playerIn.dropItem(this.result(), false);
        }
        return true;
    }
}
