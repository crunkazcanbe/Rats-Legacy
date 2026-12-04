package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** A rat flung by the Rat King (Rats 1.20 RatShot): hits for 8 and turns into a rat that fights for the king. */
public class EntityRatShot extends EntityThrowable {
    private static final DataParameter<Integer> COLOR = EntityDataManager.createKey(EntityRatShot.class, DataSerializers.VARINT);

    public EntityRatShot(World world) {
        super(world);
    }

    public EntityRatShot(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(COLOR, 0);
    }

    public int getColorVariant() {
        return this.dataManager.get(COLOR);
    }

    public void setColorVariant(int c) {
        this.dataManager.set(COLOR, c);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("RatColor", getColorVariant());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        setColorVariant(compound.getInteger("RatColor"));
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        EntityLivingBase thrower = this.getThrower();
        if (result.entityHit != null && (result.entityHit == thrower || result.entityHit instanceof EntityRat)) {
            return;
        }
        if (world.isRemote) {
            return;
        }
        if (result.entityHit != null) {
            result.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), thrower instanceof EntityPlayer ? 6 : 8);
        }
        world.setEntityState(this, (byte) 3);
        if (thrower != null) {
            EntityRat rat = new EntityRat(world);
            rat.setPosition(posX, posY, posZ);
            rat.onInitialSpawn(world.getDifficultyForLocation(getPosition()), null);
            rat.setColorVariant(getColorVariant());
            rat.setPlague(false);
            if (thrower instanceof EntityRatKing) {
                EntityRatKing king = (EntityRatKing) thrower;
                rat.setMonsterOwnerId(king.getUniqueID());
                rat.setOwnerMonster(true);
                rat.setCommand(RatCommand.FOLLOW);
                king.setRatsSummoned(king.getRatsSummoned() + 1);
                if (king.getAttackTarget() != null) rat.setAttackTarget(king.getAttackTarget());
            } else if (result.entityHit instanceof EntityLivingBase) {
                rat.setAttackTarget((EntityLivingBase) result.entityHit);
            }
            world.spawnEntity(rat);
        }
        this.setDead();
    }

    @Override
    public void handleStatusUpdate(byte id) {
        if (id == 3) {
            for (int i = 0; i < 18; ++i) {
                world.spawnParticle(EnumParticleTypes.ITEM_CRACK, posX, posY, posZ, (rand.nextFloat() - 0.5D) * 0.08D, (rand.nextFloat() - 0.5D) * 0.08D, (rand.nextFloat() - 0.5D) * 0.08D, Item.getIdFromItem(RatsItemRegistry.CHEESE));
            }
        } else {
            super.handleStatusUpdate(id);
        }
    }
}
