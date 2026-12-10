package com.github.alexthe666.rats.client.particle;

import net.minecraft.client.particle.ParticleSmokeNormal;
import net.minecraft.world.World;

/** Green ghost smoke of the Flying Dutchrat's bell summoning (Rats 1.20 dutchrat_smoke). */
public class ParticleDutchratSmoke extends ParticleSmokeNormal {
    public ParticleDutchratSmoke(World world, double x, double y, double z, double life) {
        super(world, x, y, z, 0, 0.02D, 0, 4.5F);
        this.particleRed = 0.05F;
        this.particleGreen = 0.75F + this.rand.nextFloat() * 0.2F;
        this.particleBlue = 0.1F;
        this.particleAlpha = 0.8F;
        this.particleMaxAge = Math.max(8, (int) life);
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return 240 | 240 << 16;
    }
}
