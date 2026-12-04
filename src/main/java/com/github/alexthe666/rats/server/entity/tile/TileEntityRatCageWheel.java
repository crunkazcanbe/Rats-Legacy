package com.github.alexthe666.rats.server.entity.tile;

import com.github.alexthe666.rats.server.blocks.BlockRatCage;
import com.github.alexthe666.rats.server.blocks.BlockRatCageBreedingLantern;
import com.github.alexthe666.rats.server.entity.EntityRat;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;

import javax.annotation.Nullable;

/**
 * Rat wheel (from Rats 1.20): a tamed rat in the cage hops in and runs, making 10 FE/t (20 with a Speed upgrade),
 * pushed into any FE receiver next to the cage (not upward). After a while the rat gets bored and hops out.
 */
public class TileEntityRatCageWheel extends TileEntityRatCageDecorated implements ITickable {

    public int useTicks = 0;
    public float rotationSpeed = 1.0F;
    private EntityRat wheeler;
    private int dismountCooldown = 0;
    private EnergyStorage energy = new EnergyStorage(1000, 20, 20, 0);

    @Override
    public ItemStack getContainedItem() {
        return new ItemStack(RatsItemRegistry.RAT_WHEEL);
    }

    @Override
    public void setContainedItem(ItemStack stack) {
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setInteger("UseTicks", useTicks);
        compound.setInteger("DismountCooldown", dismountCooldown);
        compound.setInteger("Energy", energy.getEnergyStored());
        return super.writeToNBT(compound);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        useTicks = compound.getInteger("UseTicks");
        dismountCooldown = compound.getInteger("DismountCooldown");
        energy = new EnergyStorage(1000, 20, 20, Math.min(1000, compound.getInteger("Energy")));
    }

    public void removeWheeler() {
        if (wheeler != null) {
            wheeler.setInWheel(false);
            wheeler = null;
        }
    }

    @Override
    public void update() {
        if (dismountCooldown > 0) {
            dismountCooldown--;
        }
        if (wheeler != null && (wheeler.isDead || !wheeler.getPosition().equals(pos))) {
            removeWheeler();
        }
        if (wheeler == null) {
            useTicks = 0;
            if (dismountCooldown <= 0 && !world.isRemote) {
                for (EntityRat rat : world.getEntitiesWithinAABB(EntityRat.class, new AxisAlignedBB(pos))) {
                    if (rat.isTamed() && !rat.isChild() && !rat.isInWheel()) {
                        wheeler = rat;
                        wheeler.setInWheel(true);
                        rotationSpeed = rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_SPEED) ? 2.0F : 1.0F;
                        break;
                    }
                }
            }
            if (world.isRemote) {
                for (EntityRat rat : world.getEntitiesWithinAABB(EntityRat.class, new AxisAlignedBB(pos))) {
                    if (rat.isInWheel()) {
                        wheeler = rat;
                        rotationSpeed = rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_SPEED) ? 2.0F : 1.0F;
                        break;
                    }
                }
            }
            return;
        }
        useTicks++;
        if (world.isRemote) {
            return;
        }
        EnumFacing facing = EnumFacing.NORTH;
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof BlockRatCageBreedingLantern) {
            facing = state.getValue(BlockRatCageBreedingLantern.FACING);
        }
        float yaw = facing.getHorizontalAngle();
        wheeler.rotationYaw = wheeler.prevRotationYaw = yaw;
        wheeler.rotationYawHead = wheeler.prevRotationYawHead = yaw;
        wheeler.renderYawOffset = wheeler.prevRenderYawOffset = yaw;
        wheeler.motionX = wheeler.motionZ = 0;
        wheeler.setPosition(pos.getX() + 0.5D, wheeler.posY, pos.getZ() + 0.5D);
        energy.receiveEnergy(Math.round(10 * rotationSpeed), false);
        sendEnergy();
        if (useTicks > 200 && useTicks % 100 == 0 && world.rand.nextFloat() > 0.25F) {
            for (EnumFacing dir : EnumFacing.values()) {
                BlockPos next = pos.offset(dir);
                if (world.getBlockState(next).getBlock() instanceof BlockRatCage && wheeler != null) {
                    wheeler.setPosition(next.getX() + 0.5D, next.getY() + 0.1D, next.getZ() + 0.5D);
                    removeWheeler();
                    dismountCooldown = 1200 + world.rand.nextInt(1200);
                }
            }
        }
    }

    private void sendEnergy() {
        for (EnumFacing dir : EnumFacing.values()) {
            if (dir == EnumFacing.UP || energy.getEnergyStored() <= 0) continue;
            TileEntity te = world.getTileEntity(pos.offset(dir));
            if (te == null || !te.hasCapability(CapabilityEnergy.ENERGY, dir.getOpposite())) continue;
            IEnergyStorage target = te.getCapability(CapabilityEnergy.ENERGY, dir.getOpposite());
            if (target != null && target.canReceive()) {
                int sent = target.receiveEnergy(Math.min(energy.getEnergyStored(), 20), false);
                energy.extractEnergy(sent, false);
            }
        }
    }

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY || super.hasCapability(capability, facing);
    }

    @Override
    @Nullable
    public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY ? CapabilityEnergy.ENERGY.cast(energy) : super.getCapability(capability, facing);
    }
}
