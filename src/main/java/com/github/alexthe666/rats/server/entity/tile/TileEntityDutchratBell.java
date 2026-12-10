package com.github.alexthe666.rats.server.entity.tile;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.EntityDutchrat;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.EnumDifficulty;

/**
 * Flying Dutchrat's Bell (Rats 1.20 DutchratBellBlockEntity): ringing it at night summons the Flying Dutchrat out of a
 * spiral of green smoke; the bell shatters 9 seconds later.
 */
public class TileEntityDutchratBell extends TileEntity implements ITickable {
    public int ticks;
    public boolean shaking;
    public EnumFacing clickDirection = EnumFacing.NORTH;
    private int ticksToExplode = -1;

    @Override
    public boolean receiveClientEvent(int id, int type) {
        if (id == 1) {
            this.clickDirection = EnumFacing.byHorizontalIndex(type);
            this.ticks = 0;
            this.shaking = true;
            return true;
        } else if (id == 2) {
            this.ticksToExplode = 0;
            return true;
        }
        return super.receiveClientEvent(id, type);
    }

    public boolean canDestroyBell() {
        return this.ticksToExplode < 0;
    }

    public void onHit(EnumFacing direction) {
        this.clickDirection = direction;
        if (this.shaking) this.ticks = 0;
        else this.shaking = true;
        this.world.addBlockEvent(this.pos, this.getBlockType(), 1, direction.getHorizontalIndex());
    }

    private void tell(String key) {
        for (EntityPlayer p : this.world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(this.pos).grow(16.0D))) {
            p.sendStatusMessage(new TextComponentTranslation(key), true);
        }
    }

    @Override
    public void update() {
        if (this.world.getDifficulty() == EnumDifficulty.PEACEFUL) this.ticksToExplode = -1;
        if (this.shaking) ++this.ticks;
        if (this.ticks >= 120) {
            this.shaking = false;
            this.ticks = 0;
        }
        if (this.ticks == 5 && this.ticksToExplode == -1 && !this.world.isRemote) {
            if (RatsMod.CONFIG_OPTIONS.summonDutchratOnlyInRatlantis && this.world.provider.getDimension() != RatsMod.CONFIG_OPTIONS.ratlantisDimensionId) {
                tell("entity.rats.dutchrat.ratlantis");
            } else if (this.world.isDaytime()) {
                tell("entity.rats.dutchrat.daytime");
            } else if (this.world.getDifficulty() != EnumDifficulty.PEACEFUL) {
                this.ticksToExplode = 0;
                EntityDutchrat d = new EntityDutchrat(this.world);
                d.setPosition(this.pos.getX() + 0.5D, this.pos.getY() + 10.0D, this.pos.getZ() + 0.5D);
                d.setHomePosAndDistance(this.pos, EntityDutchrat.RESTRICTION_RADIUS);
                d.onInitialSpawn(this.world.getDifficultyForLocation(this.pos), null);
                d.setBellSummoned();
                this.world.spawnEntity(d);
                this.world.addBlockEvent(this.pos, this.getBlockType(), 2, 0);
            }
        }
        if (this.ticksToExplode > -1) this.ticksToExplode++;
        double x = this.pos.getX() + 0.5D, y = this.pos.getY(), z = this.pos.getZ() + 0.5D;
        if (this.world.isRemote) {
            if (this.ticksToExplode > 0 && this.ticksToExplode <= 50) {
                for (int i = 0; i < 10; i++) {
                    float angle = 0.01745329251F * (this.ticksToExplode * (this.ticksToExplode * 0.1F) + i * 36);
                    double r = Math.abs(this.ticksToExplode - 50) * 0.25D;
                    RatsMod.PROXY.spawnParticle("dutchrat_smoke", r * MathHelper.sin((float) Math.PI + angle) + x, y + 0.75D, r * MathHelper.cos(angle) + z, 24, 0, 0);
                }
            } else if (this.ticksToExplode > 60 && this.ticksToExplode < 168) {
                RatsMod.PROXY.spawnParticle("dutchrat_smoke", x, y + 1 + this.ticksToExplode % 12, z, 12, 0, 0);
            }
            if (this.ticksToExplode > 80 && this.ticksToExplode < 170) {
                for (int i = 0; i < Math.min((this.ticksToExplode - 75) / 10, 5); i++) {
                    float angle = 0.01745329251F * (this.ticksToExplode * 20 + i * (360.0F / (i + 1)));
                    RatsMod.PROXY.spawnParticle("dutchrat_smoke", 2.0D * MathHelper.sin((float) Math.PI + angle) + x, y + 10 + i, 2.0D * MathHelper.cos(angle) + z, 12, 0, 0);
                }
            }
        }
        if (this.ticksToExplode == 160 && !this.world.isRemote) {
            this.world.playSound(null, this.pos, RatsSoundRegistry.DUTCHRAT_LAUGH, SoundCategory.BLOCKS, 10.0F, 1.0F);
        }
        if (this.ticksToExplode == 180 && !this.world.isRemote) {
            this.world.destroyBlock(this.pos, false);
        }
    }
}
