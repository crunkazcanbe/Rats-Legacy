package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.LootTableList;

import javax.annotation.Nullable;

/**
 * Rat King boss (Rats 1.20, AlexModGuy/GizmoTheMoonPig, LGPL-3.0): fifteen rats with tangled tails.
 * Feed a wild rat a Ball of Filth to make one. It flings rats at its target; the rats then circle the king.
 */
public class EntityRatKing extends EntityMob {
    public static final ResourceLocation LOOT = LootTableList.register(new ResourceLocation("rats", "rat_king"));
    public static final int RAT_COUNT = 15;
    public static final float RAT_ANGLE = 360F / RAT_COUNT;
    public static int maxRatSpawns = 10;
    private static final DataParameter<String> RAT_COLORS = EntityDataManager.createKey(EntityRatKing.class, DataSerializers.STRING);
    private static final DataParameter<Integer> SUMMONED_RATS = EntityDataManager.createKey(EntityRatKing.class, DataSerializers.VARINT);
    private final BossInfoServer bossInfo = (BossInfoServer) new BossInfoServer(this.getDisplayName(), BossInfo.Color.YELLOW, BossInfo.Overlay.PROGRESS).setDarkenSky(false);

    public EntityRatKing(World world) {
        super(world);
        this.setSize(2.0F, 0.5F);
        this.experienceValue = 40;
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.0D, true));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(RAT_COLORS, "000000000000000");
        this.dataManager.register(SUMMONED_RATS, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(200.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.2D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.75D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        EntityLivingBase target = this.getAttackTarget();
        if (!world.isRemote && target != null && this.ticksExisted % 15 == 0 && this.getRatsSummoned() < maxRatSpawns && this.getHealth() > 0) {
            EntityRatShot shot = new EntityRatShot(world, this);
            shot.setColorVariant(rand.nextInt(4));
            double d1 = target.posX - posX;
            double d3 = target.posZ - posZ;
            double d2 = target.posY + target.getEyeHeight() - 1.2D - (posY + 0.2D);
            float f = MathHelper.sqrt(d1 * d1 + d3 * d3);
            float velocity = Math.min(f * 0.06F, 1.4F);
            shot.setPosition(posX, posY + 0.2D, posZ);
            shot.shoot(d1, d2 + f, d3, velocity, 0);
            this.playSound(RatsSoundRegistry.RAT_IDLE, 3.0F, 0.6F / (rand.nextFloat() * 0.4F + 0.8F));
            world.spawnEntity(shot);
        }
        this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
    }

    @Override
    protected void onDeathUpdate() {
        ++this.deathTime;
        if (this.deathTime % 5 == 0 && world.isRemote) {
            for (int i = 0; i < 6; i++) {
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, posX + (rand.nextDouble() - 0.5D) * 2, posY + rand.nextDouble() * 0.5D, posZ + (rand.nextDouble() - 0.5D) * 2, 0, 0.02D, 0);
            }
        }
        if (this.deathTime >= 100) {
            if (!world.isRemote) {
                this.dropLoot(true, 0, DamageSource.GENERIC);
                int xp = this.experienceValue;
                while (xp > 0) {
                    int j = net.minecraft.entity.item.EntityXPOrb.getXPSplit(xp);
                    xp -= j;
                    world.spawnEntity(new net.minecraft.entity.item.EntityXPOrb(world, posX, posY, posZ, j));
                }
            }
            this.setDead();
        }
    }

    @Override
    protected boolean canDropLoot() {
        return false; // loot drops at the end of the 5 second death animation instead
    }

    @Override
    @Nullable
    protected ResourceLocation getLootTable() {
        return LOOT;
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        data = super.onInitialSpawn(difficulty, data);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < RAT_COUNT; i++) sb.append(rand.nextInt(4));
        this.dataManager.set(RAT_COLORS, sb.toString());
        return data;
    }

    public int getRatColor(int index) {
        String s = this.dataManager.get(RAT_COLORS);
        return index < s.length() ? Character.digit(s.charAt(index), 10) : 0;
    }

    public int getRatsSummoned() {
        return this.dataManager.get(SUMMONED_RATS);
    }

    public void setRatsSummoned(int count) {
        this.dataManager.set(SUMMONED_RATS, Math.max(0, count));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setString("RatColors", this.dataManager.get(RAT_COLORS));
        compound.setInteger("RatsSummoned", this.getRatsSummoned());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("RatColors")) this.dataManager.set(RAT_COLORS, compound.getString("RatColors"));
        this.setRatsSummoned(compound.getInteger("RatsSummoned"));
        if (this.hasCustomName()) this.bossInfo.setName(this.getDisplayName());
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
        SoundEvent s = this.getAmbientSound();
        if (s != null) for (int i = 0; i < 3 + rand.nextInt(3); i++) this.playSound(s, this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    public int getTalkInterval() {
        return 60;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return RatsSoundRegistry.RAT_IDLE;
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
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean isNonBoss() {
        return false;
    }
}
