package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.blocks.RatsBlockRegistry;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Ghost Pirat (Rats 1.20): cursed spirit of a pirat, haunts the Flying Dutchrat's ghost ship, hunts players with a ghost cutlass. */
public class EntityGhostPirat extends EntityPirat {
    public EntityGhostPirat(World world) {
        super(world);
        this.waterBased = false;
        this.moveHelper = new net.minecraft.entity.ai.EntityMoveHelper(this);
        this.navigator = new net.minecraft.pathfinding.PathNavigateGround(this, world);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIAttackMelee(this, 1.3D, true));
        this.tasks.addTask(2, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true, false));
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
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.35D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0D);
    }

    @Override
    protected void equipPirat() {
        this.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(RatsItemRegistry.GHOST_PIRAT_CUTLASS));
        this.setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(RatsItemRegistry.GHOST_PIRAT_HAT));
    }

    public static boolean isPiratBlock(Block b) {
        return b == RatsBlockRegistry.PIRAT_PLANKS || b == RatsBlockRegistry.PIRAT_LOG || b == RatsBlockRegistry.PIRAT_WOOD || b == RatsBlockRegistry.STRIPPED_PIRAT_LOG
                || b == RatsBlockRegistry.STRIPPED_PIRAT_WOOD || b == RatsBlockRegistry.PIRAT_SLAB || b == RatsBlockRegistry.PIRAT_DOUBLESLAB || b == RatsBlockRegistry.PIRAT_STAIRS;
    }

    @Override
    public boolean getCanSpawnHere() {
        return this.world.getDifficulty() != EnumDifficulty.PEACEFUL && isPiratBlock(this.world.getBlockState(new BlockPos(this).down()).getBlock()) && this.isNotColliding();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote && this.rand.nextInt(4) == 0) {
            RatsMod.PROXY.spawnParticle("rat_ghost", this.posX + (this.rand.nextDouble() - 0.5D) * this.width, this.posY + this.rand.nextDouble() * this.height, this.posZ + (this.rand.nextDouble() - 0.5D) * this.width, 0.01F, 0.8F, 0.3F);
        }
    }

    @Nullable
    @Override
    protected ResourceLocation getLootTable() {
        return new ResourceLocation(RatsMod.MODID, "ghost_pirat");
    }
}
