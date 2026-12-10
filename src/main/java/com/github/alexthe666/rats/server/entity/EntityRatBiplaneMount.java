package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Rats 1.20 RatBiplaneMount: the rat flies its own biplane (300 HP). It escorts the owner ~16-26 blocks up and makes
 * strafing runs with twin guns at whatever the rat is fighting. Gone when the rat leaves or loses the upgrade.
 */
public class EntityRatBiplaneMount extends EntityBiplaneBase {
    public EntityRatBiplaneMount(World world) {
        super(world);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(300.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
    }

    @Nullable
    private EntityRat rat() {
        Entity p = this.getControllingPassenger();
        return p instanceof EntityRat ? (EntityRat) p : null;
    }

    @Override
    protected boolean hostile() {
        return false;
    }

    @Override
    protected boolean followsOwner() {
        return true;
    }

    @Override
    protected void onPilotLost() {
        this.setDead();
    }

    @Override
    protected double bulletDamage() {
        return 2.0D;
    }

    @Nullable
    @Override
    protected EntityLivingBase validTarget(@Nullable EntityLivingBase t) {
        return t == null || t == this || !t.isEntityAlive() ? null : t;
    }

    @Override
    protected BlockPos home() {
        EntityRat rat = this.rat();
        if (rat != null) {
            EntityLivingBase owner = rat.getOwner();
            if (owner != null && owner.world == this.world && owner.getDistanceSq(this) < 96 * 96) return new BlockPos(owner);
            if (rat.hasHome()) return rat.getHomePosition();
        }
        return super.home();
    }

    @Override
    public void onLivingUpdate() {
        EntityRat rat = this.rat();
        if (!this.world.isRemote && this.ticksExisted > 5 && (rat == null || !rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_BIPLANE_MOUNT))) {
            if (rat != null) rat.dismountRidingEntity();
            this.setDead();
            return;
        }
        if (!this.world.isRemote && rat != null && rat.getCommand() == RatCommand.HUNT_MONSTERS && this.ticksExisted % 20 == 0
                && (rat.getAttackTarget() == null || !rat.getAttackTarget().isEntityAlive())) {
            // the rat's own target search only looks 4 blocks up/down; from the cockpit the plane spots monsters below
            EntityLivingBase best = null;
            double bd = Double.MAX_VALUE;
            for (EntityLivingBase e : this.world.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(40, 48, 40),
                    e -> e instanceof net.minecraft.entity.monster.IMob && e.isEntityAlive() && !(e instanceof EntityRatBaronPlane))) {
                double d = this.getDistanceSq(e);
                if (d < bd && this.canEntityBeSeen(e)) {
                    bd = d;
                    best = e;
                }
            }
            if (best != null) rat.setAttackTarget(best);
        }
        super.onLivingUpdate();
    }

    /** Damage hits the plane (not the rat, unlike the Baron's plane). */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        EntityRat rat = this.rat();
        if (source == DamageSource.IN_WALL || source == DamageSource.FALL) return false;
        if (rat != null && (source.getTrueSource() == rat || source.getTrueSource() == rat.getOwner())) return false;
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onDeath(DamageSource cause) {
        EntityRat rat = this.rat();
        if (rat != null && !this.world.isRemote) {
            rat.getEntityData().setInteger(EntityRatMountBase.COOLDOWN_KEY, EntityRatMountBase.MOUNT_COOLDOWN);
            rat.dismountRidingEntity();
        }
        super.onDeath(cause);
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        EntityRat rat = this.rat();
        return rat != null && rat.processInteract(player, hand);
    }

    @Override
    public boolean isOnSameTeam(Entity entity) {
        EntityRat rat = this.rat();
        if (rat != null && (entity == rat || entity == rat.getOwner() || rat.isOnSameTeam(entity))) return true;
        return super.isOnSameTeam(entity);
    }
}
