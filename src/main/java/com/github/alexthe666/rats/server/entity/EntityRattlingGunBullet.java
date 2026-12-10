package com.github.alexthe666.rats.server.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** Rattling gun / Rat Baron plane bullet (Rats 1.20): fast, no gravity, never stays in the ground. */
public class EntityRattlingGunBullet extends EntityArrow {
    public EntityRattlingGunBullet(World world) {
        super(world);
        this.setDamage(2.0D);
        this.setSize(0.25F, 0.25F);
    }

    public EntityRattlingGunBullet(World world, EntityLivingBase shooter) {
        super(world, shooter);
        this.setDamage(2.0D);
        this.setSize(0.25F, 0.25F);
    }

    @Override
    public void onUpdate() {
        double v = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
        if (this.ticksExisted > 2 && (v < 0.2D || this.inGround) || this.ticksExisted > 100) {
            this.setDead();
            return;
        }
        this.setNoGravity(true);
        super.onUpdate();
    }

    @Override
    protected void onHit(RayTraceResult result) {
        Entity hit = result.entityHit;
        if (hit != null && this.shootingEntity != null && (hit == this.shootingEntity || hit.isRidingOrBeingRiddenBy(this.shootingEntity))) {
            return;
        }
        super.onHit(result);
        if (hit == null) this.setDead();
    }

    @Override
    public boolean isInWater() {
        return false;
    }

    @Override
    protected ItemStack getArrowStack() {
        return ItemStack.EMPTY;
    }
}
