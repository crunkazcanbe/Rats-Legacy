package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

/** Rats 1.20 RatBeastMount: a feral Ratlantean beast (80 HP, armor 5) that bites and slashes for 5 each, rider bobbing on its back. */
public class EntityRatBeastMount extends EntityRatMountBase implements IAnimatedEntity {
    private static final DataParameter<Integer> COLOR_VARIANT = EntityDataManager.createKey(EntityRatBeastMount.class, DataSerializers.VARINT);
    private int animationTick;
    private Animation currentAnimation;

    public EntityRatBeastMount(World world) {
        super(world);
        this.setSize(1.85F, 1.2F);
        this.stepHeight = 1.0F;
        this.riderY = 0.8D;
        this.riderXZ = 0.1D;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(COLOR_VARIANT, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(80.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.4D);
        this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(5.0D);
    }

    public int getColorVariant() {
        return this.dataManager.get(COLOR_VARIANT);
    }

    public void setColorVariant(int c) {
        this.dataManager.set(COLOR_VARIANT, c);
    }

    @Override
    public Item getUpgradeItem() {
        return RatsItemRegistry.RAT_UPGRADE_BEAST_MOUNT;
    }

    @Override
    protected double reachSq(EntityLivingBase target) {
        return 16.0D;
    }

    @Override
    protected int attackTarget(EntityLivingBase target) {
        if (this.getAnimation() == NO_ANIMATION) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, this.rand.nextBoolean() ? EntityFeralRatlantean.ANIMATION_SLASH : EntityFeralRatlantean.ANIMATION_BITE);
        }
        return 5;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        AnimationHandler.INSTANCE.updateAnimations(this);
        float bob = -(float) (Math.sin(this.ticksExisted * 0.3F) * 0.015F - 0.015F);
        this.riderY = 0.8F + bob;
        Animation a = this.getAnimation();
        if (a == EntityFeralRatlantean.ANIMATION_SNIFF || a == EntityFeralRatlantean.ANIMATION_SLASH) {
            int t = this.getAnimationTick();
            this.riderY += t < 5 ? t * 0.25F : t > 15 ? Math.max(0, 20 - t) * 0.075F : 0.75F;
        }
        EntityLivingBase target = this.getAttackTarget();
        if (!this.world.isRemote && target != null && target.isEntityAlive() && this.getDistance(target) < 5) {
            boolean bite = a == EntityFeralRatlantean.ANIMATION_BITE && this.getAnimationTick() > 8 && this.getAnimationTick() < 12;
            boolean slash = a == EntityFeralRatlantean.ANIMATION_SLASH && (this.getAnimationTick() == 8 || this.getAnimationTick() == 16);
            if (bite || slash) {
                target.attackEntityFrom(DamageSource.causeMobDamage(this), 5.0F);
                target.knockBack(this, 0.25F, this.posX - target.posX, this.posZ - target.posZ);
            }
        }
        if (!this.world.isRemote && target == null && this.rand.nextInt(150) == 0 && a == NO_ANIMATION) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, EntityFeralRatlantean.ANIMATION_SNIFF);
        }
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
        super.fall(Math.max(0, distance - 5), damageMultiplier);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("ColorVariant", this.getColorVariant());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setColorVariant(tag.getInteger("ColorVariant"));
    }

    @Override
    public int getAnimationTick() {
        return this.animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        this.animationTick = tick;
    }

    @Override
    public Animation getAnimation() {
        return this.currentAnimation == null ? NO_ANIMATION : this.currentAnimation;
    }

    @Override
    public void setAnimation(Animation animation) {
        this.currentAnimation = animation;
    }

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{EntityFeralRatlantean.ANIMATION_BITE, EntityFeralRatlantean.ANIMATION_SLASH, EntityFeralRatlantean.ANIMATION_SNIFF};
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return RatsSoundRegistry.RAT_PLAGUE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return RatsSoundRegistry.RAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return RatsSoundRegistry.RAT_DIE;
    }

    @Override
    protected float getSoundPitch() {
        return super.getSoundPitch() * 0.4F;
    }
}
