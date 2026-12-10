package com.github.alexthe666.rats.server.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Rats 1.20 RatMountBase: a creature summoned by a rat's mount upgrade. The rat rides it and steers it (vanilla 1.12
 * copies a rider's path onto a ridden EntityLiving, like spider jockeys); the mount fights the rat's target itself.
 * Dies when the rat leaves or loses the upgrade; when killed, the rat waits {@link #MOUNT_COOLDOWN} ticks for a new one.
 */
public abstract class EntityRatMountBase extends EntityCreature {
    public static final String COOLDOWN_KEY = "RatsMountCooldown";
    public static final int MOUNT_COOLDOWN = 1000;
    protected double riderY = 1.1D;
    protected double riderXZ = 0.0D;
    protected int attackCooldown;

    public EntityRatMountBase(World world) {
        super(world);
        this.experienceValue = 0;
    }

    public abstract Item getUpgradeItem();

    /** Melee reach (squared) to the target. */
    protected double reachSq(EntityLivingBase target) {
        double r = this.width * 1.5D + target.width;
        return r * r;
    }

    /** Hit the target; return the cooldown in ticks until the next attack. */
    protected abstract int attackTarget(EntityLivingBase target);

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
    }

    @Nullable
    public EntityRat getRat() {
        for (Entity e : this.getPassengers()) {
            if (e instanceof EntityRat) return (EntityRat) e;
        }
        return null;
    }

    @Override
    public void updatePassenger(Entity passenger) {
        if (!this.isPassenger(passenger)) return;
        float angle = 0.017453292F * this.renderYawOffset;
        passenger.setPosition(this.posX + this.riderXZ * MathHelper.sin((float) (Math.PI + angle)), this.posY + this.riderY + passenger.getYOffset(), this.posZ + this.riderXZ * MathHelper.cos(angle));
        if (passenger instanceof EntityLivingBase) {
            EntityLivingBase l = (EntityLivingBase) passenger;
            l.renderYawOffset = l.prevRenderYawOffset = this.renderYawOffset;
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote) return;
        EntityRat rat = this.getRat();
        if (rat == null || !rat.hasUpgrade(this.getUpgradeItem())) {
            if (this.ticksExisted > 5) {
                if (rat != null) rat.dismountRidingEntity();
                this.setDead();
            }
            return;
        }
        EntityLivingBase target = rat.getAttackTarget();
        if (target != null && (!target.isEntityAlive() || target == this)) target = null;
        this.setAttackTarget(target);
        if (this.attackCooldown > 0) this.attackCooldown--;
        if (target != null) {
            this.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
            if (this.attackCooldown == 0 && this.getDistanceSq(target) <= this.reachSq(target)) {
                this.faceEntity(target, 360.0F, 80.0F);
                this.attackCooldown = this.attackTarget(target);
            }
        }
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        EntityRat rat = this.getRat();
        return rat != null && rat.processInteract(player, hand);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        EntityRat rat = this.getRat();
        if (source == DamageSource.IN_WALL || source == DamageSource.CRAMMING) return false;
        if (rat != null && (source.getTrueSource() == rat || rat.isEntityInvulnerable(source))) return false;
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onDeath(DamageSource cause) {
        EntityRat rat = this.getRat();
        if (rat != null && !this.world.isRemote) {
            rat.getEntityData().setInteger(COOLDOWN_KEY, MOUNT_COOLDOWN);
            rat.dismountRidingEntity();
        }
        super.onDeath(cause);
    }

    @Override
    public boolean isOnSameTeam(Entity entity) {
        EntityRat rat = this.getRat();
        if (rat != null && (entity == rat || entity == rat.getOwner() || rat.isOnSameTeam(entity))) return true;
        return super.isOnSameTeam(entity);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean canBeLeashedTo(EntityPlayer player) {
        return false;
    }

    @Nullable
    @Override
    protected ResourceLocation getLootTable() {
        return null;
    }

    @Override
    protected boolean canDropLoot() {
        return false;
    }

    /** Called from the rat's tick: summon the mount for its upgrade once the cooldown is over. */
    public static void tickRat(EntityRat rat) {
        if (rat.world.isRemote || !rat.isTamed()) return;
        net.minecraft.nbt.NBTTagCompound data = rat.getEntityData();
        int cd = data.getInteger(COOLDOWN_KEY);
        if (cd > 0) {
            data.setInteger(COOLDOWN_KEY, cd - 1);
            return;
        }
        if (rat.isRiding() || rat.isInCage() || rat.isChild() || rat.getRespawnCountdown() > 0) return;
        Entity mount = create(rat);
        if (mount == null) return;
        mount.setLocationAndAngles(rat.posX, rat.posY, rat.posZ, rat.rotationYaw, 0.0F);
        if (mount instanceof EntityRatBeastMount) ((EntityRatBeastMount) mount).setColorVariant(rat.getRNG().nextInt(4));
        rat.world.spawnEntity(mount);
        rat.startRiding(mount, true);
        rat.playSound(net.minecraft.init.SoundEvents.ENTITY_ITEM_PICKUP, 1.0F, 0.6F);
    }

    @Nullable
    private static Entity create(EntityRat rat) {
        World w = rat.world;
        if (rat.hasUpgrade(com.github.alexthe666.rats.server.items.RatsItemRegistry.RAT_UPGRADE_BIPLANE_MOUNT)) return new EntityRatBiplaneMount(w);
        if (rat.hasUpgrade(com.github.alexthe666.rats.server.items.RatsItemRegistry.RAT_UPGRADE_AUTOMATON_MOUNT)) return new EntityRatAutomatonMount(w);
        if (rat.hasUpgrade(com.github.alexthe666.rats.server.items.RatsItemRegistry.RAT_UPGRADE_BEAST_MOUNT)) return new EntityRatBeastMount(w);
        if (rat.hasUpgrade(com.github.alexthe666.rats.server.items.RatsItemRegistry.RAT_UPGRADE_GOLEM_MOUNT)) return new EntityRatGolemMount(w);
        if (rat.hasUpgrade(com.github.alexthe666.rats.server.items.RatsItemRegistry.RAT_UPGRADE_CHICKEN_MOUNT)) return new EntityRatChickenMount(w);
        return null;
    }
}
