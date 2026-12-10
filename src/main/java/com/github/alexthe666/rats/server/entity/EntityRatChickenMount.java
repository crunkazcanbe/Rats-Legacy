package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Rats 1.20 RatChickenMount: a chicken the rat rides; pecks for 1-2 damage and glides down instead of falling. */
public class EntityRatChickenMount extends EntityRatMountBase {
    public float wingRotation, destPos, oFlapSpeed, oFlap, wingRotDelta = 1.0F;

    public EntityRatChickenMount(World world) {
        super(world);
        this.setSize(0.4F, 0.7F);
        this.stepHeight = 1.0F;
        this.riderY = 0.55D;
        this.riderXZ = 0.1D;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(4.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3D);
    }

    @Override
    public Item getUpgradeItem() {
        return RatsItemRegistry.RAT_UPGRADE_CHICKEN_MOUNT;
    }

    @Override
    protected int attackTarget(EntityLivingBase target) {
        target.attackEntityFrom(DamageSource.causeMobDamage(this), 1 + this.rand.nextInt(2));
        return 15;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.oFlap = this.wingRotation;
        this.oFlapSpeed = this.destPos;
        this.destPos = (float) (this.destPos + (this.onGround ? -1 : 4) * 0.3D);
        this.destPos = Math.max(0.0F, Math.min(1.0F, this.destPos));
        if (!this.onGround && this.wingRotDelta < 1.0F) this.wingRotDelta = 1.0F;
        this.wingRotDelta *= 0.9F;
        if (!this.onGround && this.motionY < 0.0D) this.motionY *= 0.6D;
        this.wingRotation += this.wingRotDelta * 2.0F;
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_CHICKEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_CHICKEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_CHICKEN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.block.Block state) {
        this.playSound(SoundEvents.ENTITY_CHICKEN_STEP, 0.15F, 1.0F);
    }
}
