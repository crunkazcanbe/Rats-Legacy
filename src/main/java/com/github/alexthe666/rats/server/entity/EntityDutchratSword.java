package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** Spinning spectral cutlass thrown by the Flying Dutchrat: no gravity, explodes (no block damage) on hit. */
public class EntityDutchratSword extends EntityThrowable {
    public EntityDutchratSword(World world) {
        super(world);
        this.setSize(1.0F, 1.0F);
    }

    public EntityDutchratSword(World world, EntityLivingBase thrower) {
        super(world, thrower);
        this.setSize(1.0F, 1.0F);
    }

    @Override
    protected float getGravityVelocity() {
        return 0.0F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.ticksExisted > 300) this.setDead();
        if (this.world.isRemote) {
            RatsMod.PROXY.spawnParticle("rat_ghost", this.posX + (this.rand.nextFloat() - 0.5F) * this.width, this.posY + this.rand.nextFloat() * this.height, this.posZ + (this.rand.nextFloat() - 0.5F) * this.width, 0.01F, 0.8F, 0.3F);
        }
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        Entity hit = result.entityHit;
        EntityLivingBase owner = this.getThrower();
        if (hit != null && (hit instanceof EntityDutchrat || hit instanceof EntityGhostPirat || hit == owner)) return;
        if (!this.world.isRemote) {
            if (hit != null) {
                float dmg = owner != null ? (float) owner.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue() : 5.0F;
                hit.attackEntityFrom(owner != null ? DamageSource.causeMobDamage(owner) : DamageSource.MAGIC, dmg);
            }
            this.world.newExplosion(owner, this.posX, this.posY, this.posZ, 2.0F, false, false);
            this.setDead();
        }
    }
}
