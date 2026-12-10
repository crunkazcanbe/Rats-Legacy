package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Rats 1.20 RattlingGun: a placed Gatling turret. Right-click it while a tamed rat rides your shoulder to seat the rat;
 * the rat fires bullets at its target (and, as a Legacy extra, picks the nearest visible monster within 20 blocks itself).
 * Owner right-click takes the rat back; sneak-right-click an empty gun to pick it up; 5 player hits break it.
 */
public class EntityRattlingGun extends Entity {
    private static final DataParameter<Boolean> FIRING = EntityDataManager.createKey(EntityRattlingGun.class, DataSerializers.BOOLEAN);
    private int fireCooldown;
    private int hits;

    public EntityRattlingGun(World world) {
        super(world);
        this.setSize(1.2F, 1.6F);
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(FIRING, false);
    }

    public boolean isFiring() {
        return this.dataManager.get(FIRING);
    }

    @Nullable
    public EntityRat getRat() {
        for (Entity e : this.getPassengers()) {
            if (e instanceof EntityRat) return (EntityRat) e;
        }
        return null;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return null;
    }

    @Override
    public double getMountedYOffset() {
        return 1.3D;
    }

    @Override
    public void updatePassenger(Entity passenger) {
        if (!this.isPassenger(passenger)) return;
        float angle = 0.017453292F * (this.rotationYaw + 150.0F);
        passenger.setPosition(this.posX + 0.9F * MathHelper.sin((float) (Math.PI + angle)), this.posY + 1.3D, this.posZ + 0.9F * MathHelper.cos(angle));
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.prevRotationYaw = this.rotationYaw;
        if (!this.hasNoGravity()) {
            this.motionY -= 0.04D;
            this.move(MoverType.SELF, 0, this.motionY, 0);
            if (this.onGround) this.motionY = 0;
        }
        if (this.world.isRemote) return;
        if (this.fireCooldown > 0 && --this.fireCooldown == 0) this.dataManager.set(FIRING, false);
        EntityRat rat = this.getRat();
        if (rat == null) return;
        EntityLivingBase target = rat.getAttackTarget();
        if ((target == null || !target.isEntityAlive()) && this.ticksExisted % 10 == 0) {
            target = this.findMonster(rat);
            if (target != null) rat.setAttackTarget(target);
        }
        if (target != null && target.isEntityAlive() && rat.canEntityBeSeen(target) && this.getDistance(target) < 32) {
            if (this.ticksExisted % 2 == 0) this.shoot(rat, target);
        }
    }

    @Nullable
    private EntityLivingBase findMonster(EntityRat rat) {
        EntityLivingBase best = null;
        double bd = 20 * 20;
        for (EntityLivingBase e : this.world.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(20), e -> e instanceof IMob && e.isEntityAlive())) {
            double d = this.getDistanceSq(e);
            if (d < bd && rat.canEntityBeSeen(e) && !rat.isOnSameTeam(e)) {
                bd = d;
                best = e;
            }
        }
        return best;
    }

    private void shoot(EntityRat rat, EntityLivingBase target) {
        float yaw = (float) (MathHelper.atan2(target.posZ - this.posZ, target.posX - this.posX) * (180D / Math.PI)) - 90.0F;
        this.rotationYaw = yaw;
        rat.rotationYaw = rat.renderYawOffset = rat.rotationYawHead = yaw;
        float angle = 0.017453292F * this.rotationYaw;
        double ex = 1.6F * MathHelper.sin((float) (Math.PI + angle)) + this.posX + this.rand.nextFloat() * 0.2F - 0.1F;
        double ez = 1.6F * MathHelper.cos(angle) + this.posZ + this.rand.nextFloat() * 0.2F - 0.1F;
        double ey = 1.35D + this.posY + this.rand.nextFloat() * 0.1F - 0.05F;
        EntityRattlingGunBullet bullet = new EntityRattlingGunBullet(this.world, rat);
        bullet.setPosition(ex, ey, ez);
        bullet.shoot(target.posX - ex, target.posY + target.getEyeHeight() / 2 - ey, target.posZ - ez, 2.2F, 0.4F);
        this.playSound(RatsSoundRegistry.BIPLANE_SHOOT, 0.5F, 2.3F / (this.rand.nextFloat() * 0.4F + 0.8F));
        this.world.spawnEntity(bullet);
        this.dataManager.set(FIRING, true);
        this.fireCooldown = 4;
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (this.world.isRemote) return true;
        EntityRat seated = this.getRat();
        if (seated == null) {
            for (Entity e : player.getPassengers()) {
                if (e instanceof EntityRat && ((EntityRat) e).isTamed()) {
                    e.dismountRidingEntity();
                    e.startRiding(this, true);
                    return true;
                }
            }
            if (player.isSneaking()) {
                this.entityDropItem(new net.minecraft.item.ItemStack(RatsItemRegistry.RATTLING_GUN), 0.5F);
                this.setDead();
                return true;
            }
            return false;
        }
        if (seated.isOwner(player)) {
            seated.dismountRidingEntity();
            seated.startRiding(player, true);
            return true;
        }
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.world.isRemote || this.isDead || this.isEntityInvulnerable(source)) return false;
        if (source.getTrueSource() instanceof EntityPlayer) {
            this.playSound(SoundEvents.ENTITY_ITEM_BREAK, 0.6F, 1.6F);
            if (++this.hits >= 5 || ((EntityPlayer) source.getTrueSource()).capabilities.isCreativeMode) {
                if (!((EntityPlayer) source.getTrueSource()).capabilities.isCreativeMode) this.entityDropItem(new net.minecraft.item.ItemStack(RatsItemRegistry.RATTLING_GUN), 0.5F);
                this.removePassengers();
                this.setDead();
            }
            return true;
        }
        return false;
    }

    @Override
    protected boolean canBeRidden(Entity entity) {
        return entity instanceof EntityRat;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
    }
}
