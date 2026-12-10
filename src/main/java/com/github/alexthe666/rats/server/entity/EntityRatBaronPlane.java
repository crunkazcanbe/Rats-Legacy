package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** The Rat Baron's biplane (Rats 1.20 RatBaronPlane): hostile; breaks apart when the Baron is gone. */
public class EntityRatBaronPlane extends EntityBiplaneBase implements net.minecraft.entity.monster.IMob {
    public EntityRatBaronPlane(World world) {
        super(world);
    }

    @Override
    public boolean isOnSameTeam(Entity entity) {
        return entity instanceof EntityRatBaron || super.isOnSameTeam(entity);
    }

    /** Damage goes to the Baron. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity pilot = this.getControllingPassenger();
        if (pilot != null && source != DamageSource.OUT_OF_WORLD) {
            return pilot.attackEntityFrom(source, amount);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Nullable
    @Override
    protected ResourceLocation getLootTable() {
        return new ResourceLocation(RatsMod.MODID, "rat_baron_plane");
    }
}
