package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.ai.BlackDeathAIStrife;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Rats 1.20 RatlanteanRatbot: a clockwork Ratlantis rat (40 HP, armor 7) that strafes players and fires red lasers every 2 s. */
public class EntityRatlanteanRatbot extends EntityMob implements IRatlantean {
    public int walkTick, prevWalkTick;
    private int laserCooldown;

    public EntityRatlanteanRatbot(World world) {
        super(world);
        this.setSize(0.95F, 0.95F);
        this.experienceValue = 10;
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new BlackDeathAIStrife(this, 1.0D, 40, 15.0F));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, EntityRatlanteanRatbot.class));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, false, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.15D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(24.0D);
        this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(7.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.prevWalkTick = this.walkTick;
        if (this.limbSwingAmount > 0.1F) this.walkTick++;
        if (this.laserCooldown > 0) this.laserCooldown--;
        EntityLivingBase target = this.getAttackTarget();
        if (this.world.isRemote || this.laserCooldown > 0 || target == null || !target.isEntityAlive() || !this.canEntityBeSeen(target)) return;
        this.laserCooldown = 40;
        float angle = 0.01745329251F * this.renderYawOffset;
        double ex = 1.1F * MathHelper.sin((float) (Math.PI + angle)) + this.posX;
        double ez = 1.1F * MathHelper.cos(angle) + this.posZ;
        double ey = 0.4D + this.posY;
        this.playSound(RatsSoundRegistry.LASER, 1.0F, 0.75F + this.rand.nextFloat() * 0.5F);
        EntityLaserBeam beam = new EntityLaserBeam(this.world, this);
        beam.setRGB(1.0F, 0.0F, 0.0F);
        beam.setDamage(2.0D);
        beam.setPosition(ex, ey, ez);
        beam.shoot(target.posX - ex, target.posY + target.height / 2 - ey, target.posZ - ez, 2.0F, 0.4F);
        this.world.spawnEntity(beam);
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return RatsSoundRegistry.RATBOT_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_IRONGOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_IRONGOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.block.Block state) {
        this.playSound(SoundEvents.ENTITY_IRONGOLEM_STEP, 0.6F, 1.4F);
    }

    @Nullable
    @Override
    protected ResourceLocation getLootTable() {
        return new ResourceLocation(RatsMod.MODID, "ratlantean_ratbot");
    }
}
