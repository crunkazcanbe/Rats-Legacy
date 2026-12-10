package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Rats 1.20 RatAutomatonMount: a Ratlantean automaton (250 HP, armor 10) - sawblade swipe up close, golem beam past 10 blocks. */
public class EntityRatAutomatonMount extends EntityRatMountBase implements IAnimatedEntity {
    private int animationTick;
    private Animation currentAnimation;
    private boolean useRangedAttack;

    public EntityRatAutomatonMount(World world) {
        super(world);
        this.setSize(1.5F, 3.0F);
        this.stepHeight = 2.0F;
        this.riderY = 2.725D;
        this.isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(250.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.2D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(10.0D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.75D);
    }

    @Override
    public Item getUpgradeItem() {
        return RatsItemRegistry.RAT_UPGRADE_AUTOMATON_MOUNT;
    }

    /** Melee inside 7 blocks, otherwise the beam (any range it can see). */
    @Override
    protected double reachSq(EntityLivingBase target) {
        return 32.0D * 32.0D;
    }

    @Override
    protected int attackTarget(EntityLivingBase target) {
        if (!this.canEntityBeSeen(target)) return 10;
        this.useRangedAttack = this.getDistance(target) > 7;
        if (this.getAnimation() == NO_ANIMATION) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, this.useRangedAttack ? EntityMarbleCheeseGolem.ANIMATION_RANGED : EntityMarbleCheeseGolem.ANIMATION_MELEE);
            if (!this.useRangedAttack) this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.0F, 0.5F + this.rand.nextFloat() * 0.5F);
        }
        return 20;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        AnimationHandler.INSTANCE.updateAnimations(this);
        EntityLivingBase target = this.getAttackTarget();
        if (this.world.isRemote && this.rand.nextDouble() < 0.5F) {
            float angle = 0.01745329251F * this.renderYawOffset;
            double ex = -0.5F * MathHelper.sin((float) (Math.PI + angle)) + this.posX;
            double ez = -0.5F * MathHelper.cos(angle) + this.posZ;
            this.world.spawnParticle(EnumParticleTypes.END_ROD, ex + this.rand.nextFloat() * 0.5F - 0.25F, this.posY + 1.25D, ez + this.rand.nextFloat() * 0.5F - 0.25F, 0, -0.1F, 0);
        }
        if (this.world.isRemote || target == null || !target.isEntityAlive()) return;
        if (this.getAnimation() == EntityMarbleCheeseGolem.ANIMATION_MELEE && this.getAnimationTick() == 10 && this.getDistance(target) < 7) {
            target.attackEntityFrom(DamageSource.causeMobDamage(this), 6.0F);
            target.knockBack(this, 1.5F, this.posX - target.posX, this.posZ - target.posZ);
        }
        if (this.getAnimation() == EntityMarbleCheeseGolem.ANIMATION_RANGED && this.getAnimationTick() == 6) {
            float angle = 0.01745329251F * this.renderYawOffset - 160F;
            double ex = -3.4F * MathHelper.sin((float) (Math.PI + angle)) + this.posX;
            double ez = -3.4F * MathHelper.cos(angle) + this.posZ;
            double ey = 2.4F + this.posY;
            EntityGolemBeam beam = new EntityGolemBeam(this.world, this);
            beam.setPosition(ex, ey, ez);
            beam.shoot(target.posX - ex, target.posY + target.height / 2 - ey, target.posZ - ez, 2.0F, 0.1F);
            this.playSound(RatsSoundRegistry.LASER, 1.0F, 0.75F + this.rand.nextFloat() * 0.5F);
            this.world.spawnEntity(beam);
        }
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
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
        return new Animation[]{EntityMarbleCheeseGolem.ANIMATION_MELEE, EntityMarbleCheeseGolem.ANIMATION_RANGED};
    }

    @Override
    protected net.minecraft.util.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_IRONGOLEM_HURT;
    }

    @Override
    protected net.minecraft.util.SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_IRONGOLEM_DEATH;
    }
}
