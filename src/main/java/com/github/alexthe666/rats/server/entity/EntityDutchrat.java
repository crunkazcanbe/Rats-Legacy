package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.blocks.RatsBlockRegistry;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * The Flying Dutchrat (Rats 1.20 boss, AlexModGuy/GizmoTheMoonPig, LGPL-3.0). Summoned at night by ringing the
 * Flying Dutchrat's Bell on the ghost ship; rises out of green smoke (160 tick invulnerable build-up), flies through
 * walls, slashes/stabs up close and throws its spectral cutlass (explodes on hit). Bound to 20 blocks around its bell.
 */
public class EntityDutchrat extends EntityMob implements IAnimatedEntity {
    public static final Animation ANIMATION_SLASH = Animation.create(25);
    public static final Animation ANIMATION_STAB = Animation.create(17);
    public static final Animation ANIMATION_THROW = Animation.create(15);
    public static final Animation ANIMATION_SPEAK = Animation.create(10);
    public static final int RESTRICTION_RADIUS = 20;
    public static final int SWORD_THROW_CHANCE = 5;
    private static final DataParameter<Boolean> THROWN_SWORD = EntityDataManager.createKey(EntityDutchrat.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> BELL_SPAWN_TICKS = EntityDataManager.createKey(EntityDutchrat.class, DataSerializers.VARINT);
    private final BossInfoServer bossInfo = new BossInfoServer(this.getDisplayName(), BossInfo.Color.GREEN, BossInfo.Overlay.PROGRESS);
    private int animationTick;
    private Animation currentAnimation;
    private boolean useRangedAttack = false;
    private int ticksSinceThrownSword = 0;

    public EntityDutchrat(World world) {
        super(world);
        this.setSize(1.2F, 3.0F);
        this.experienceValue = 60;
        this.isImmuneToFire = true;
        this.moveHelper = new MoveHelper(this);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(300.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.4D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(8.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(10.0D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(THROWN_SWORD, false);
        this.dataManager.register(BELL_SPAWN_TICKS, 0);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new AISummoned());
        this.tasks.addTask(1, new AIFollowTarget());
        this.tasks.addTask(2, new AIRandomMove());
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, false) {
            @Override
            public boolean shouldContinueExecuting() {
                EntityLivingBase t = EntityDutchrat.this.getAttackTarget();
                return super.shouldContinueExecuting() && t != null && EntityDutchrat.this.isWithinHome(new BlockPos(t)) && EntityDutchrat.this.getBellSummonTicks() <= 0;
            }
        });
    }

    public void setThrownSword(boolean b) { this.dataManager.set(THROWN_SWORD, b); }
    public boolean hasThrownSword() { return this.dataManager.get(THROWN_SWORD); }
    public void setBellSummoned() { this.dataManager.set(BELL_SPAWN_TICKS, 160); }
    public int getBellSummonTicks() { return this.dataManager.get(BELL_SPAWN_TICKS); }

    public boolean isWithinHome(BlockPos pos) {
        if (!this.hasHome()) return true;
        BlockPos h = this.getHomePosition();
        return Math.abs(h.getX() - pos.getX()) <= 20 && Math.abs(h.getY() - pos.getY()) <= 10 && Math.abs(h.getZ() - pos.getZ()) <= 20;
    }

    @Override
    protected void updateAITasks() {
        if (this.getBellSummonTicks() > 0) {
            if (this.hasHome() && this.world.getBlockState(this.getHomePosition()).getBlock() != RatsBlockRegistry.DUTCHRAT_BELL) {
                this.setDead();
            }
            int k1 = this.getBellSummonTicks() - 1;
            this.bossInfo.setPercent(1.0F - (float) k1 / 160.0F);
            this.dataManager.set(BELL_SPAWN_TICKS, k1);
        } else {
            super.updateAITasks();
            this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
        }
    }

    @Override
    public boolean hasNoGravity() {
        return true;
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    private void anim(Animation a) {
        if (!this.world.isRemote) AnimationHandler.INSTANCE.sendAnimationMessage(this, a);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.noClip = true;
        EntityLivingBase target = this.getAttackTarget();
        if (!this.world.isRemote && this.getAnimation() == ANIMATION_THROW && this.getAnimationTick() > 7) {
            if (!this.hasThrownSword() && target != null && this.canEntityBeSeen(target)) {
                float f = this.renderYawOffset * (float) Math.PI / 180F;
                double sx = this.posX + MathHelper.cos(f);
                double sy = this.posY + this.height * 0.82D;
                double sz = this.posZ + MathHelper.sin(f);
                double tx = target.posX - sx;
                double ty = target.getEntityBoundingBox().minY + target.height / 2.0F - (this.posY + this.height / 2.0F);
                double tz = target.posZ - sz;
                EntityDutchratSword sword = new EntityDutchratSword(this.world, this);
                sword.setPosition(sx, sy, sz);
                sword.shoot(tx, ty, tz, 1.75F, 1.0F);
                this.world.spawnEntity(sword);
                this.useRangedAttack = false;
            }
            this.setThrownSword(true);
        }
        if (!this.world.isRemote) {
            if (this.hasThrownSword()) this.ticksSinceThrownSword++;
            if (this.ticksSinceThrownSword > 100) {
                this.setThrownSword(false);
                this.ticksSinceThrownSword = 0;
            }
            if (this.useRangedAttack && this.getAnimation() != ANIMATION_THROW && !this.hasThrownSword() && target != null && this.canEntityBeSeen(target)) {
                this.anim(ANIMATION_THROW);
                this.faceEntity(target, 360, 80);
            }
            if (!this.useRangedAttack && target != null && !this.hasThrownSword() && this.getDistance(target) < 7 && this.canEntityBeSeen(target)) {
                if (this.getAnimation() == NO_ANIMATION) {
                    this.anim(this.rand.nextBoolean() ? ANIMATION_SLASH : ANIMATION_STAB);
                }
                this.faceEntity(target, 360, 80);
                float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
                if (this.getAnimation() == ANIMATION_SLASH && (this.getAnimationTick() == 10 || this.getAnimationTick() == 20)) {
                    target.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
                    target.knockBack(this, 1.5F, this.posX - target.posX, this.posZ - target.posZ);
                    this.useRangedAttack = this.rand.nextInt(SWORD_THROW_CHANCE) == 0;
                }
                if (this.getAnimation() == ANIMATION_STAB && this.getAnimationTick() == 10) {
                    target.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
                    target.knockBack(this, 1.5F, this.posX - target.posX, this.posZ - target.posZ);
                    this.useRangedAttack = this.rand.nextInt(SWORD_THROW_CHANCE) == 0;
                }
            }
        }
        if (this.world.isRemote && this.getBellSummonTicks() <= 0 && this.rand.nextInt(3) == 0) {
            RatsMod.PROXY.spawnParticle("rat_ghost", this.posX + (this.rand.nextDouble() - 0.5D) * this.width, this.posY + this.rand.nextDouble() * 0.6D, this.posZ + (this.rand.nextDouble() - 0.5D) * this.width, 0.01F, 0.75F, 0.2F);
        }
        AnimationHandler.INSTANCE.updateAnimations(this);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public void onUpdate() {
        if (!this.world.isRemote && this.world.getDifficulty() == EnumDifficulty.PEACEFUL && this.getBellSummonTicks() <= 0) {
            if (this.hasHome()) this.world.setBlockState(this.getHomePosition(), RatsBlockRegistry.DUTCHRAT_BELL.getDefaultState());
            this.setDead();
            return;
        }
        super.onUpdate();
    }

    @Nullable
    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        data = super.onInitialSpawn(difficulty, data);
        this.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(RatsItemRegistry.GHOST_PIRAT_CUTLASS));
        this.setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(RatsItemRegistry.GHOST_PIRAT_HAT));
        this.setDropChance(EntityEquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EntityEquipmentSlot.HEAD, 0.0F);
        if (!this.hasHome()) this.setHomePosAndDistance(new BlockPos(this), RESTRICTION_RADIUS);
        return data;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.isExplosion()) return false;
        if (this.getBellSummonTicks() > 0 && !source.canHarmInCreative()) return false;
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean isNonBoss() {
        return false;
    }

    @Override
    public boolean startRiding(net.minecraft.entity.Entity entity, boolean force) {
        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.hasHome()) {
            BlockPos h = this.getHomePosition();
            tag.setIntArray("Home", new int[]{h.getX(), h.getY(), h.getZ()});
        }
        tag.setInteger("Invul", this.getBellSummonTicks());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (this.hasCustomName()) this.bossInfo.setName(this.getDisplayName());
        int[] h = tag.getIntArray("Home");
        if (h.length == 3) this.setHomePosAndDistance(new BlockPos(h[0], h[1], h[2]), RESTRICTION_RADIUS);
        this.dataManager.set(BELL_SPAWN_TICKS, tag.getInteger("Invul"));
    }

    @Override
    public void setCustomNameTag(String name) {
        super.setCustomNameTag(name);
        this.bossInfo.setName(this.getDisplayName());
    }

    @Override
    public void addTrackingPlayer(EntityPlayerMP player) {
        super.addTrackingPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void removeTrackingPlayer(EntityPlayerMP player) {
        super.removeTrackingPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    public void playLivingSound() {
        if (!this.world.isRemote && this.getAnimation() == NO_ANIMATION) this.anim(ANIMATION_SPEAK);
        super.playLivingSound();
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        if (!this.world.isRemote && this.getAnimation() == NO_ANIMATION) this.anim(ANIMATION_SPEAK);
        super.playHurtSound(source);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.getBellSummonTicks() > 0 ? null : RatsSoundRegistry.DUTCHRAT_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return RatsSoundRegistry.DUTCHRAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return RatsSoundRegistry.DUTCHRAT_DIE;
    }

    @Nullable
    @Override
    protected ResourceLocation getLootTable() {
        return new ResourceLocation(RatsMod.MODID, "dutchrat");
    }

    @Override public int getAnimationTick() { return this.animationTick; }
    @Override public void setAnimationTick(int tick) { this.animationTick = tick; }
    @Override public Animation getAnimation() { return this.currentAnimation == null ? NO_ANIMATION : this.currentAnimation; }
    @Override public void setAnimation(Animation animation) { this.currentAnimation = animation; }
    @Override public Animation[] getAnimations() { return new Animation[]{ANIMATION_SLASH, ANIMATION_STAB, ANIMATION_THROW, ANIMATION_SPEAK}; }

    class MoveHelper extends EntityMoveHelper {
        MoveHelper(EntityDutchrat d) {
            super(d);
        }

        @Override
        public void onUpdateMoveHelper() {
            if (this.action == Action.MOVE_TO) {
                EntityDutchrat d = EntityDutchrat.this;
                double dx = this.posX - d.posX, dy = this.posY - d.posY, dz = this.posZ - d.posZ;
                double len = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
                if (len < d.getEntityBoundingBox().getAverageEdgeLength()) {
                    this.action = Action.WAIT;
                    d.motionX *= 0.5D;
                    d.motionY *= 0.5D;
                    d.motionZ *= 0.5D;
                } else {
                    d.motionX += dx * this.speed * 0.1D / len;
                    d.motionY += dy * this.speed * 0.1D / len;
                    d.motionZ += dz * this.speed * 0.1D / len;
                    if (d.getAttackTarget() == null) {
                        d.rotationYaw = -((float) MathHelper.atan2(d.motionX, d.motionZ)) * (180F / (float) Math.PI);
                    } else {
                        d.rotationYaw = -((float) MathHelper.atan2(d.getAttackTarget().posX - d.posX, d.getAttackTarget().posZ - d.posZ)) * (180F / (float) Math.PI);
                    }
                    d.renderYawOffset = d.rotationYaw;
                }
            }
        }
    }

    class AISummoned extends EntityAIBase {
        AISummoned() {
            this.setMutexBits(7);
        }

        @Override
        public boolean shouldExecute() {
            return EntityDutchrat.this.getBellSummonTicks() > 0;
        }
    }

    class AIRandomMove extends EntityAIBase {
        AIRandomMove() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            EntityDutchrat d = EntityDutchrat.this;
            return d.getBellSummonTicks() <= 0 && !d.getMoveHelper().isUpdating() && d.rand.nextInt(2) == 0;
        }

        @Override
        public boolean shouldContinueExecuting() {
            return false;
        }

        @Override
        public void startExecuting() {
            EntityDutchrat d = EntityDutchrat.this;
            BlockPos base = d.hasHome() ? d.getHomePosition() : new BlockPos(d);
            for (int i = 0; i < 3; ++i) {
                BlockPos p = base.add(d.rand.nextInt(15) - 7, Math.min(d.rand.nextInt(10) - 5, 10), d.rand.nextInt(15) - 7);
                if (p.getY() > 1 && d.world.isAirBlock(p)) {
                    d.getMoveHelper().setMoveTo(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, 1D);
                    if (d.getAttackTarget() == null) d.getLookHelper().setLookPosition(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, 180.0F, 20.0F);
                    break;
                }
            }
        }
    }

    class AIFollowTarget extends EntityAIBase {
        AIFollowTarget() {
            this.setMutexBits(1);
        }

        private double maxFollow() {
            double f = EntityDutchrat.this.getEntityBoundingBox().getAverageEdgeLength();
            return EntityDutchrat.this.useRangedAttack ? 5 * f : f;
        }

        @Override
        public boolean shouldExecute() {
            EntityDutchrat d = EntityDutchrat.this;
            EntityLivingBase t = d.getAttackTarget();
            return d.getBellSummonTicks() <= 0 && t != null && d.isWithinHome(new BlockPos(t)) && (t.getDistance(d) >= maxFollow() || !d.canEntityBeSeen(t));
        }

        @Override
        public void updateTask() {
            EntityDutchrat d = EntityDutchrat.this;
            EntityLivingBase t = d.getAttackTarget();
            if (t != null && (t.getDistance(d) >= maxFollow() || !d.canEntityBeSeen(t))) {
                if (d.hasThrownSword()) {
                    BlockPos b = (d.hasHome() ? d.getHomePosition() : new BlockPos(d)).add(d.rand.nextInt(6) - 12, 0, d.rand.nextInt(6) - 12);
                    d.getMoveHelper().setMoveTo(b.getX(), b.getY(), b.getZ(), 1.0D);
                } else {
                    d.getMoveHelper().setMoveTo(t.posX, Math.max(t.posY + 4, 2), t.posZ, 1.0D);
                }
            }
        }
    }
}
