package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Rats 1.20 RatGolemMount: a small iron golem (100 HP) that punches for 7-21 and tosses targets up; iron ingots repair it. */
public class EntityRatGolemMount extends EntityRatMountBase {
    private int attackTimer;

    public EntityRatGolemMount(World world) {
        super(world);
        this.setSize(1.4F, 2.7F);
        this.stepHeight = 1.0F;
        this.riderY = 1.95D;
        this.riderXZ = -0.1D;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.2D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0D);
    }

    @Override
    public Item getUpgradeItem() {
        return RatsItemRegistry.RAT_UPGRADE_GOLEM_MOUNT;
    }

    @Override
    protected int attackTarget(EntityLivingBase target) {
        this.attackTimer = 10;
        this.world.setEntityState(this, (byte) 4);
        if (target.attackEntityFrom(DamageSource.causeMobDamage(this), 7 + this.rand.nextInt(15))) {
            target.motionY += 0.4D;
            this.applyEnchantments(this, target);
        }
        this.playSound(SoundEvents.ENTITY_IRONGOLEM_ATTACK, 1.0F, 1.0F);
        return 20;
    }

    @Override
    public void handleStatusUpdate(byte id) {
        if (id == 4) {
            this.attackTimer = 10;
            this.playSound(SoundEvents.ENTITY_IRONGOLEM_ATTACK, 1.0F, 1.0F);
        } else {
            super.handleStatusUpdate(id);
        }
    }

    public int getAttackTimer() {
        return this.attackTimer;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.attackTimer > 0) this.attackTimer--;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getItem() == Items.IRON_INGOT && this.getHealth() < this.getMaxHealth()) {
            this.heal(25.0F);
            this.playSound(SoundEvents.ENTITY_IRONGOLEM_ATTACK, 1.0F, 1.6F);
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
            return true;
        }
        return super.processInteract(player, hand);
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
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
        this.playSound(SoundEvents.ENTITY_IRONGOLEM_STEP, 1.0F, 1.0F);
    }
}
