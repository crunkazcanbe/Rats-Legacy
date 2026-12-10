package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.blocks.RatsBlockRegistry;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** The Rat Baron (Rats 1.20 boss): a flying-ace rat in an aviator cap, summoned by the Air-Raid Siren, flies the Baron's biplane. */
public class EntityRatBaron extends EntityPirat {
    private final BossInfoServer bossInfo = new BossInfoServer(this.getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS);

    public EntityRatBaron(World world) {
        super(world);
        this.waterBased = false;
        this.isImmuneToFire = true;
    }

    @Override
    protected void initEntityAI() {
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true) {
            @Override
            protected AxisAlignedBB getTargetableArea(double dist) {
                return this.taskOwner.getEntityBoundingBox().grow(dist, 128.0D, dist);
            }
        });
        this.targetTasks.addTask(2, new EntityAIHurtByTarget(this, false));
    }

    @Override
    public void setCombatTask() {
    }

    @Override
    protected boolean hasPiratBoat() {
        return false;
    }

    @Override
    protected void equipPirat() {
        this.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, ItemStack.EMPTY);
        this.setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(RatsItemRegistry.AVIATOR_HAT));
        this.setDropChance(EntityEquipmentSlot.HEAD, 2.0F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(300.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(64.0D);
    }

    @Nullable
    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        data = super.onInitialSpawn(difficulty, data);
        if (!this.hasHome()) this.setHomePosAndDistance(new BlockPos(this), 16);
        if (!this.isRiding()) {
            EntityRatBaronPlane plane = new EntityRatBaronPlane(this.world);
            plane.copyLocationAndAnglesFrom(this);
            plane.setHomePosAndDistance(this.getHomePosition(), 16);
            if (!this.world.isRemote) this.world.spawnEntity(plane);
            this.startRiding(plane, true);
        }
        return data;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.world.isRemote) {
            this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
            if (this.world.getDifficulty() == EnumDifficulty.PEACEFUL && this.hasHome()) {
                this.world.setBlockState(this.getHomePosition(), RatsBlockRegistry.AIR_RAID_SIREN.getDefaultState());
            }
        }
    }

    @Override
    public boolean getCanSpawnHere() {
        return false;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean isNonBoss() {
        return false;
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    @Override
    public double getYOffset() {
        return 0.45D;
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
        if (this.hasCustomName()) this.bossInfo.setName(this.getDisplayName());
        int[] h = tag.getIntArray("Home");
        if (h.length == 3) this.setHomePosAndDistance(new BlockPos(h[0], h[1], h[2]), 16);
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
    public boolean isOnSameTeam(Entity entity) {
        return entity instanceof EntityRatBaronPlane || super.isOnSameTeam(entity);
    }

    @Nullable
    @Override
    protected ResourceLocation getLootTable() {
        return new ResourceLocation(RatsMod.MODID, "rat_baron");
    }
}
