package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * The Rat Baron's biplane (Rats 1.20 RatBaronPlane + PlaneMoveControl): circles its runway, dives in strafing runs at its
 * target and fires twin machine guns. Damage goes to the Baron; the plane breaks apart when its pilot is gone.
 */
public abstract class EntityBiplaneBase extends net.minecraft.entity.EntityCreature {
    private static final DataParameter<Float> PLANE_PITCH = EntityDataManager.createKey(EntityBiplaneBase.class, DataSerializers.FLOAT);
    public float prevPlanePitch;
    private Vec3d flightTarget;
    private Vec3d startAttackVec;
    private Vec3d startPreyVec;
    private EntityLivingBase prevAttackTarget;
    private BlockPos escortPosition;
    private int soundLoopCounter;
    private double speedModifier = 0.5D;

    public EntityBiplaneBase(World world) {
        super(world);
        this.setSize(3.5F, 2.0F);
        this.experienceValue = 55;
        this.isImmuneToFire = true;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(PLANE_PITCH, 0F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(10.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.35D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(128.0D);
    }

    /** Baron's plane: true (gone in peaceful). Mount: false. */
    protected boolean hostile() {
        return true;
    }

    protected void onPilotLost() {
        this.attackEntityFrom(DamageSource.MAGIC, Float.MAX_VALUE);
    }

    @Nullable
    protected EntityLivingBase validTarget(@Nullable EntityLivingBase t) {
        return t;
    }

    protected double bulletDamage() {
        return 1.5D;
    }

    /** Re-pick the escort point every time (mount follows its owner). */
    protected boolean followsOwner() {
        return false;
    }

    public float getPlanePitch() {
        return this.dataManager.get(PLANE_PITCH);
    }

    public void setPlanePitch(float p) {
        this.dataManager.set(PLANE_PITCH, p);
    }

    @Override
    public void setAttackTarget(@Nullable EntityLivingBase living) {
        super.setAttackTarget(living);
        if (living != null && this.prevAttackTarget != living) {
            this.startPreyVec = new Vec3d(living.posX, living.posY, living.posZ);
            this.startAttackVec = new Vec3d(this.posX, this.posY, this.posZ);
            // strafing runs need a long approach line: if the plane starts right above its prey, pick a 24-block run
            if (Math.hypot(this.startAttackVec.x - living.posX, this.startAttackVec.z - living.posZ) < 16) {
                double a = this.rand.nextDouble() * Math.PI * 2;
                this.startAttackVec = new Vec3d(living.posX - Math.cos(a) * 24, this.posY, living.posZ - Math.sin(a) * 24);
            }
        }
        this.prevAttackTarget = living;
    }

    protected BlockPos home() {
        return this.hasHome() ? this.getHomePosition() : new BlockPos(this);
    }

    private int groundY(BlockPos p) {
        return this.world.getHeight(p).getY();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.noClip = false;
        if (this.soundLoopCounter == 0) this.playSound(RatsSoundRegistry.BIPLANE_LOOP, 10, 1);
        if (++this.soundLoopCounter > 90) this.soundLoopCounter = 0;
        this.prevPlanePitch = this.getPlanePitch();
        if (this.world.isRemote || this.isAIDisabled()) return;
        if (this.hostile() && this.world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            this.setDead();
            return;
        }
        Entity pilot = this.getControllingPassenger();
        if (pilot == null && this.ticksExisted > 10) {
            this.onPilotLost();
            return;
        }
        if (pilot == null) return;
        if (pilot instanceof EntityLiving) this.setAttackTarget(this.validTarget(((EntityLiving) pilot).getAttackTarget()));
        if (!this.onGround && this.motionY < 0.0D) this.motionY *= 0.6D;
        this.motionY += 0.08D;
        EntityLivingBase target = this.getAttackTarget();
        if (target != null && this.startPreyVec != null && this.startAttackVec != null) {
            float dx = (float) (this.startPreyVec.x - this.startAttackVec.x);
            float dz = (float) (this.startPreyVec.z - this.startAttackVec.z);
            int gy = groundY(home());
            this.flightTarget = new Vec3d(target.posX + dx, gy + 5 + this.rand.nextInt(16) + 1.5F, target.posZ + dz);
            if (this.getDistanceSq(this.flightTarget.x, this.flightTarget.y, this.flightTarget.z) < 100) {
                this.flightTarget = new Vec3d(target.posX - dx, gy + 5 + this.rand.nextInt(16) + 1.5F, target.posZ - dz);
            }
        }
        if (target != null && this.canEntityBeSeen(target) && this.ticksExisted % 5 == 0) {
            for (int i = 0; i < 2; i++) {
                float angle = 0.017453292F * this.renderYawOffset + (i == 0 ? 75 : -75);
                double ex = this.posX + 1.15F * MathHelper.sin((float) (Math.PI + angle));
                double ez = this.posZ + 1.15F * MathHelper.cos(angle);
                EntityRattlingGunBullet bullet = new EntityRattlingGunBullet(this.world, (EntityLivingBase) pilot);
                bullet.setPosition(ex, this.posY + 1.35F, ez);
                bullet.setDamage(this.bulletDamage());
                double d0 = target.posX - this.posX;
                double d1 = target.posY + target.height / 3.0F - bullet.posY;
                double d2 = target.posZ - this.posZ;
                double d3 = MathHelper.sqrt(d0 * d0 + d2 * d2);
                bullet.shoot(d0, d1 + d3 * 0.2D, d2, 3.2F, 1.4F);
                this.playSound(RatsSoundRegistry.BIPLANE_SHOOT, 3.0F, 2.3F / (this.rand.nextFloat() * 0.4F + 0.8F));
                this.world.spawnEntity(bullet);
            }
        }
        if (target == null || this.flightTarget == null || this.getDistanceSq(this.flightTarget.x, this.flightTarget.y, this.flightTarget.z) < 9 || !this.world.isAirBlock(new BlockPos(this.flightTarget))) {
            if (this.escortPosition == null || this.followsOwner()) {
                this.escortPosition = new BlockPos(home().getX(), groundY(home()), home().getZ()).up(16 + this.rand.nextInt(10));
            }
            Vec3d v = this.getBlockInViewEscort();
            if (v != null) this.flightTarget = v;
        }
        this.fly();
        if (!this.onGround) {
            double ydist = this.prevPosY - this.posY;
            float planeDist = (float) ((Math.abs(this.motionX) + Math.abs(this.motionZ)) * 6F);
            float p = MathHelper.clamp(this.getPlanePitch() + (float) ydist * 10, -60, 40);
            if (p > 2) p -= planeDist * Math.abs(p) / 90;
            if (p < -2) p += planeDist * Math.abs(p) / 90;
            if (p > 2F) p -= 1;
            else if (p < -2F) p += 1;
            this.setPlanePitch(p);
        } else {
            this.setPlanePitch(0);
        }
    }

    private static float approach(float number, float max, float min) {
        min = Math.abs(min);
        return number < max ? MathHelper.clamp(number + min, number, max) : MathHelper.clamp(number - min, max, number);
    }

    /** PlaneMoveControl: bank toward the flight target, accelerate on the straight, slow in turns. */
    private void fly() {
        if (this.collidedHorizontally) {
            this.rotationYaw += 180.0F;
            this.speedModifier = 0.1F;
            this.flightTarget = null;
            return;
        }
        if (this.flightTarget == null) return;
        float distX = (float) (this.flightTarget.x - this.posX);
        float distY = (float) (this.flightTarget.y - this.posY);
        float distZ = (float) (this.flightTarget.z - this.posZ);
        double planeDist = MathHelper.sqrt(distX * distX + distZ * distZ);
        double yMod = 1.0D - Math.abs(distY * 0.7F) / Math.max(planeDist, 0.01D);
        distX = (float) (distX * yMod);
        distZ = (float) (distZ * yMod);
        planeDist = MathHelper.sqrt(distX * distX + distZ * distZ);
        double dist = MathHelper.sqrt(distX * distX + distZ * distZ + distY * distY);
        if (dist > 1.0F) {
            float yawCopy = this.rotationYaw;
            float atan = (float) MathHelper.atan2(distZ, distX);
            float yawTurn = MathHelper.wrapDegrees(this.rotationYaw + 90.0F);
            float yawTurnAtan = MathHelper.wrapDegrees(atan * 57.295776F);
            this.rotationYaw = approach(yawTurn, yawTurn + MathHelper.wrapDegrees(yawTurnAtan - yawTurn), 4.0F) - 90.0F;
            this.renderYawOffset = this.rotationYaw;
            this.rotationYawHead = this.rotationYaw;
            if (Math.abs(MathHelper.wrapDegrees(this.rotationYaw - yawCopy)) < 3.0F) {
                this.speedModifier = approach((float) this.speedModifier, 1.2F, 0.005F * (1.2F / (float) this.speedModifier));
            } else {
                this.speedModifier = approach((float) this.speedModifier, 0.2F, 0.025F);
                if (dist < 100.0D && this.getAttackTarget() != null) this.speedModifier *= dist / 100.0D;
            }
            float finPitch = (float) (-(MathHelper.atan2(-distY, planeDist) * 57.2957763671875D));
            this.rotationPitch = finPitch;
            float head = this.rotationYaw + 90.0F;
            this.motionX += this.speedModifier * MathHelper.cos(head * 0.017453292F) * Math.abs(distX / dist) * 0.4D;
            this.motionZ += this.speedModifier * MathHelper.sin(head * 0.017453292F) * Math.abs(distZ / dist) * 0.4D;
            this.motionY += this.speedModifier * MathHelper.sin(finPitch * 0.017453292F) * Math.abs(distY / dist) * 0.4D;
        }
    }

    @Override
    public void travel(float strafe, float vertical, float forward) {
        this.move(net.minecraft.entity.MoverType.SELF, this.motionX, this.motionY, this.motionZ);
        this.motionY -= 0.08D;
        this.motionY *= 0.98D;
        this.motionX *= 0.91D;
        this.motionZ *= 0.91D;
    }

    @Nullable
    private Vec3d getBlockInViewEscort() {
        BlockPos escort = this.escortPosition;
        int ground = groundY(escort);
        int fromGround = escort.getY() - ground;
        for (int i = 0; i < 10; i++) {
            BlockPos p = new BlockPos(escort.getX() + this.rand.nextInt(32) - 16, fromGround > 16 ? ground + 16 : escort.getY() + 10 + this.rand.nextInt(16), escort.getZ() + this.rand.nextInt(32) - 16);
            RayTraceResult r = this.world.rayTraceBlocks(new Vec3d(this.posX, this.posY + this.getEyeHeight(), this.posZ), new Vec3d(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D), false, true, false);
            if ((r == null || r.typeOfHit == RayTraceResult.Type.MISS) && this.getDistanceSq(p) > 6) {
                return new Vec3d(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D);
            }
        }
        return null;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
    }

    @Override
    public void updatePassenger(Entity passenger) {
        if (this.isPassenger(passenger)) {
            float angle = 0.017453292F * this.renderYawOffset;
            passenger.setPosition(this.posX + 0.35F * MathHelper.sin((float) (Math.PI + angle)), this.posY + 1.35F + passenger.getYOffset() - 0.45D, this.posZ + 0.35F * MathHelper.cos(angle));
            if (passenger instanceof EntityLivingBase) {
                ((EntityLivingBase) passenger).renderYawOffset = this.renderYawOffset;
                ((EntityLivingBase) passenger).rotationYawHead = this.renderYawOffset;
            }
            passenger.rotationYaw = this.renderYawOffset;
        }
    }



    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean canBeLeashedTo(net.minecraft.entity.player.EntityPlayer player) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return RatsSoundRegistry.BIPLANE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return RatsSoundRegistry.BIPLANE_DEATH;
    }


    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.hasHome()) {
            BlockPos h = this.getHomePosition();
            tag.setIntArray("Home", new int[]{h.getX(), h.getY(), h.getZ()});
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        int[] h = tag.getIntArray("Home");
        if (h.length == 3) this.setHomePosAndDistance(new BlockPos(h[0], h[1], h[2]), 16);
    }
}
