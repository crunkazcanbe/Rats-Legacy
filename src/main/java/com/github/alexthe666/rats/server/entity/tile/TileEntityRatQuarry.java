package com.github.alexthe666.rats.server.entity.tile;

import com.github.alexthe666.rats.server.blocks.RatsBlockRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityLockable;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

/**
 * Rats 1.20 RatQuarryBlockEntity: a 54-slot storage the quarry rat deposits into. Every second it lays the next Rat
 * Quarry Platform of a spiral staircase down the edge of the 5x5 pit below, so the rat can climb back out.
 */
public class TileEntityRatQuarry extends TileEntityLockable implements ITickable {
    public static final int RADIUS = 2;
    private NonNullList<ItemStack> inventory = NonNullList.withSize(54, ItemStack.EMPTY);
    private int tick;

    @Override
    public void update() {
        if (this.world.isRemote || ++this.tick % 20 != 0) return;
        BlockPos next = this.getNextPosForStairs();
        if (next != null && next.getY() > 1 && (this.world.isAirBlock(next) || this.world.getBlockState(next).getBlock().isReplaceable(this.world, next))) {
            this.world.setBlockState(next, RatsBlockRegistry.RAT_QUARRY_PLATFORM.getDefaultState());
            this.world.playSound(null, next, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.5F, 1.0F);
        }
    }

    public static boolean isIgnored(IBlockState s) {
        return s.getBlock() == RatsBlockRegistry.RAT_QUARRY || s.getBlock() == RatsBlockRegistry.RAT_QUARRY_PLATFORM || s.getBlock() == Blocks.BEDROCK;
    }

    /** Port of RatQuarryBlockEntity#getNextPosForStairs. */
    public BlockPos getNextPosForStairs() {
        BlockPos p = this.pos;
        int yLevel = p.getY() - 1;
        int passed = 0;
        while (yLevel > 1) {
            if (yLevel == p.getY() - 1) {
                BlockPos c = p.down();
                for (int i = 0; i < RADIUS; i++) {
                    if (this.world.isAirBlock(c)) return c;
                    c = c.offset(EnumFacing.NORTH);
                }
                for (int i = 0; i <= RADIUS; i++) {
                    if (this.world.isAirBlock(c)) return c;
                    c = c.offset(EnumFacing.WEST);
                }
            }
            boolean atLevel = false;
            for (BlockPos q : BlockPos.getAllInBoxMutable(new BlockPos(p.getX() - RADIUS, yLevel, p.getZ() - RADIUS), new BlockPos(p.getX() + RADIUS, yLevel, p.getZ() + RADIUS))) {
                if (isIgnored(this.world.getBlockState(q))) {
                    atLevel = true;
                    break;
                }
            }
            if (!atLevel) break;
            passed++;
            yLevel--;
        }
        BlockPos stair = p.add(-RADIUS, -1, -RADIUS).down(passed);
        EnumFacing dir = EnumFacing.SOUTH;
        for (int i = 0; i < passed; i++) {
            if (i > 0 && i % (RADIUS * 2) == 0) dir = dir.rotateYCCW();
            stair = stair.offset(dir);
        }
        return stair;
    }

    @Override
    public int getSizeInventory() {
        return this.inventory.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : this.inventory) if (!s.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return this.inventory.get(index);
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        ItemStack s = ItemStackHelper.getAndSplit(this.inventory, index, count);
        if (!s.isEmpty()) this.markDirty();
        return s;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        return ItemStackHelper.getAndRemove(this.inventory, index);
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        this.inventory.set(index, stack);
        if (stack.getCount() > this.getInventoryStackLimit()) stack.setCount(this.getInventoryStackLimit());
        this.markDirty();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return this.world.getTileEntity(this.pos) == this && player.getDistanceSq(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory(EntityPlayer player) {
    }

    @Override
    public void closeInventory(EntityPlayer player) {
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return true;
    }

    @Override
    public int getField(int id) {
        return 0;
    }

    @Override
    public void setField(int id, int value) {
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }

    @Override
    public String getName() {
        return "tile.rats.rat_quarry.name";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Container createContainer(InventoryPlayer playerInventory, EntityPlayer player) {
        return new ContainerChest(playerInventory, this, player);
    }

    @Override
    public String getGuiID() {
        return "minecraft:chest";
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.inventory = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, this.inventory);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        ItemStackHelper.saveAllItems(tag, this.inventory);
        return tag;
    }
}
