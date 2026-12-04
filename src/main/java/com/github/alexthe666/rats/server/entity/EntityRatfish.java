package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.material.Material;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Ratfish (Rats 1.20): a little rat-headed fish of the Ratlantis seas. Catch it with a water bucket. */
public class EntityRatfish extends EntityWaterMob {
    private float swimX, swimY, swimZ;

    public EntityRatfish(World world) {
        super(world);
        this.setSize(0.45F, 0.45F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(3.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.isInWater()) {
            if (!world.isRemote) {
                if (this.ticksExisted % 40 == 0 || this.collidedHorizontally || rand.nextInt(60) == 0) {
                    float yaw = rand.nextFloat() * (float) Math.PI * 2F;
                    swimX = MathHelper.cos(yaw) * 0.12F;
                    swimZ = MathHelper.sin(yaw) * 0.12F;
                    swimY = (rand.nextFloat() - 0.5F) * 0.08F;
                    if (world.getBlockState(getPosition().up()).getMaterial() != Material.WATER) swimY = -0.04F;
                }
                this.motionX += (swimX - motionX) * 0.2D;
                this.motionY += (swimY - motionY) * 0.2D;
                this.motionZ += (swimZ - motionZ) * 0.2D;
            }
            float target = (float) (MathHelper.atan2(motionZ, motionX) * (180D / Math.PI)) - 90.0F;
            this.renderYawOffset = this.rotationYaw = target;
        } else if (this.onGround && !world.isRemote && rand.nextInt(10) == 0) {
            this.motionY = 0.3D;
            this.motionX = (rand.nextFloat() - 0.5F) * 0.2F;
            this.motionZ = (rand.nextFloat() - 0.5F) * 0.2F;
            this.playSound(SoundEvents.ENTITY_GUARDIAN_FLOP, 0.6F, 1.6F);
        }
    }

    @Override
    public void travel(float strafe, float vertical, float forward) {
        this.move(net.minecraft.entity.MoverType.SELF, this.motionX, this.motionY, this.motionZ);
        this.motionX *= 0.9D;
        this.motionY *= this.isInWater() ? 0.9D : 0.98D;
        this.motionZ *= 0.9D;
        if (!this.isInWater()) this.motionY -= 0.08D;
    }

    @Override
    protected boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getItem() == Items.WATER_BUCKET && this.isEntityAlive()) {
            this.playSound(SoundEvents.ITEM_BUCKET_FILL, 1.0F, 1.0F);
            stack.shrink(1);
            ItemStack bucket = new ItemStack(RatsItemRegistry.RATFISH_BUCKET);
            if (stack.isEmpty()) {
                player.setHeldItem(hand, bucket);
            } else if (!player.inventory.addItemStackToInventory(bucket)) {
                player.dropItem(bucket, false);
            }
            this.setDead();
            return true;
        }
        return super.processInteract(player, hand);
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        this.entityDropItem(new ItemStack(RatsItemRegistry.RATFISH), 0.0F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_GENERIC_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_GENERIC_DEATH;
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }
}
