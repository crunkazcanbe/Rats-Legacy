package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Spectral golden rat (Rats 1.20 RatProtector) summoned by the Sword of Ratlantis: flies through walls at its target, bites once (6 dmg), vanishes. */
public class EntityRatProtector extends EntityCreature {
    public EntityRatProtector(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
        this.noClip = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(2.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(1.65D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(6.0D);
    }

    @Override
    public boolean hasNoGravity() {
        return true;
    }

    @Override
    protected int getExperiencePoints(net.minecraft.entity.player.EntityPlayer player) {
        return 0;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public void onUpdate() {
        this.noClip = true;
        super.onUpdate();
        this.noClip = true;
        if (this.world.isRemote) {
            if (this.rand.nextInt(2) == 0) RatsMod.PROXY.spawnParticle("rat_ghost", this.posX + (this.rand.nextFloat() - 0.5F) * this.width, this.posY + this.rand.nextFloat() * this.height, this.posZ + (this.rand.nextFloat() - 0.5F) * this.width, 0.92F, 0.82F, 0.01F);
            return;
        }
        EntityLivingBase target = this.getAttackTarget();
        if (target == null || !target.isEntityAlive() || this.ticksExisted > 200) {
            this.vanish();
            return;
        }
        double dx = target.posX - this.posX, dy = target.posY + target.height / 2 - this.posY, dz = target.posZ - this.posZ;
        double d = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
        if (d < 1.0D + target.width / 2) {
            if (target.attackEntityFrom(DamageSource.causeMobDamage(this), (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue())) this.vanish();
            return;
        }
        double speed = 0.55D;
        this.motionX = dx / d * speed;
        this.motionY = dy / d * speed;
        this.motionZ = dz / d * speed;
        this.rotationYaw = this.renderYawOffset = this.rotationYawHead = -((float) MathHelper.atan2(dx, dz)) * (180F / (float) Math.PI);
    }

    @Override
    public void travel(float strafe, float vertical, float forward) {
        this.move(net.minecraft.entity.MoverType.SELF, this.motionX, this.motionY, this.motionZ);
    }

    private void vanish() {
        this.world.setEntityState(this, (byte) 60);
        this.setDead();
    }

    @Override
    public void handleStatusUpdate(byte id) {
        if (id == 60) {
            for (int i = 0; i < 15; i++) {
                RatsMod.PROXY.spawnParticle("rat_ghost", this.posX + (this.rand.nextFloat() * 2 - 1) * this.width, this.posY + this.rand.nextFloat() * this.height, this.posZ + (this.rand.nextFloat() * 2 - 1) * this.width, 0.92F, 0.82F, 0.01F);
            }
        } else {
            super.handleStatusUpdate(id);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected void collideWithEntity(Entity entity) {
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public boolean writeToNBTOptional(net.minecraft.nbt.NBTTagCompound tag) {
        return false;
    }
}
