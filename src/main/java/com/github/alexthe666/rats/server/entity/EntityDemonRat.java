package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.LootTableList;

import javax.annotation.Nullable;

/** Demon Rat (Rats 1.20): a big burning rat of the Nether; 1 in 100 is a blue "soul" demon rat. */
public class EntityDemonRat extends EntityMob {
    public static final ResourceLocation LOOT = LootTableList.register(new ResourceLocation("rats", "demon_rat"));
    private static final DataParameter<Boolean> SOUL = EntityDataManager.createKey(EntityDemonRat.class, DataSerializers.BOOLEAN);

    public EntityDemonRat(World world) {
        super(world);
        this.setSize(1.0F, 0.75F);
        this.isImmuneToFire = true;
        this.experienceValue = 5;
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.2D, false));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityVillager.class, true));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(SOUL, false);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.35D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(24.0D);
    }

    public boolean isSoulVariant() {
        return this.dataManager.get(SOUL);
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (rand.nextInt(3) == 0) entity.setFire(5);
        return super.attackEntityAsMob(entity);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote && rand.nextFloat() < 0.15F) {
            world.spawnParticle(isSoulVariant() ? EnumParticleTypes.SPELL_MOB : EnumParticleTypes.FLAME, posX + (rand.nextDouble() - 0.5D) * width, posY + rand.nextDouble() * height - 0.25D, posZ + (rand.nextDouble() - 0.5D) * width, isSoulVariant() ? 0.2D : 0, isSoulVariant() ? 0.6D : 0, isSoulVariant() ? 1.0D : 0);
        }
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        data = super.onInitialSpawn(difficulty, data);
        this.dataManager.set(SOUL, rand.nextInt(100) == 0);
        return data;
    }

    @Override
    public boolean getCanSpawnHere() {
        return rand.nextInt(5) == 0 && super.getCanSpawnHere();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("SoulVariant", isSoulVariant());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.dataManager.set(SOUL, tag.getBoolean("SoulVariant"));
    }

    @Override
    @Nullable
    protected ResourceLocation getLootTable() {
        return LOOT;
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
    protected float getSoundPitch() {
        return super.getSoundPitch() * 0.7F;
    }
}
