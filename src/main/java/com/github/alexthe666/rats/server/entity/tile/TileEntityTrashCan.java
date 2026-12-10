package com.github.alexthe666.rats.server.entity.tile;

import com.github.alexthe666.rats.server.blocks.BlockTrashCan;
import com.github.alexthe666.rats.server.blocks.RatsBlockRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

/** Trash can state: fill level 0-7 (7 = a garbage pile is ready) + lid animation; hopper I/O like the 1.20 WorldlyContainer. */
public class TileEntityTrashCan extends TileEntity implements ITickable {
    public float lidProgress;
    public float prevLidProgress;
    private int level;

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(0, Math.min(7, level));
        this.markDirty();
        if (this.world != null) {
            IBlockState s = this.world.getBlockState(this.pos);
            this.world.notifyBlockUpdate(this.pos, s, s, 3);
        }
    }

    private boolean isOpen() {
        IBlockState s = this.world.getBlockState(this.pos);
        return s.getBlock() instanceof BlockTrashCan && s.getValue(BlockTrashCan.OPEN);
    }

    @Override
    public void update() {
        this.prevLidProgress = this.lidProgress;
        boolean open = isOpen();
        if (open && this.lidProgress < 20.0F) this.lidProgress += 2.0F;
        else if (!open && this.lidProgress > 0.0F) this.lidProgress -= 2.0F;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Level", level);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        level = tag.getInteger("Level");
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return this.writeToNBT(new NBTTagCompound());
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(this.pos, 1, this.getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        this.readFromNBT(pkt.getNbtCompound());
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing side) {
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, side);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing side) {
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return (T) (side == EnumFacing.DOWN ? output : input);
        }
        return super.getCapability(cap, side);
    }

    private final IItemHandler input = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return ItemStack.EMPTY; }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        public int getSlotLimit(int slot) { return 1; }

        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !(stack.getItem() instanceof ItemBlock) || !isOpen() || level >= 7) return stack;
            Block b = ((ItemBlock) stack.getItem()).getBlock();
            if (b == RatsBlockRegistry.GARBAGE_PILE || b == RatsBlockRegistry.TRASH_CAN) return stack;
            if (!simulate) setLevel(level + 1);
            ItemStack rest = stack.copy();
            rest.shrink(1);
            return rest;
        }
    };

    private final IItemHandler output = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return level == 7 ? BlockTrashCan.garbage() : ItemStack.EMPTY; }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        public int getSlotLimit(int slot) { return 1; }

        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (level != 7 || amount <= 0) return ItemStack.EMPTY;
            if (!simulate) setLevel(0);
            return BlockTrashCan.garbage();
        }
    };
}
