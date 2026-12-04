package com.github.alexthe666.rats.client.render.entity;

import com.github.alexthe666.rats.client.model.ModelRatKing;
import com.github.alexthe666.rats.server.entity.EntityDemonRat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderDemonRat extends RenderLiving<EntityDemonRat> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("rats:textures/entity/rat/rat_demon_upgrade.png");
    private static final ResourceLocation SOUL = new ResourceLocation("rats:textures/entity/rat/rat_soul_demon.png");

    public RenderDemonRat() {
        super(Minecraft.getMinecraft().getRenderManager(), new Model(), 0.5F);
    }

    @Override
    protected void preRenderCallback(EntityDemonRat rat, float partialTicks) {
        GlStateManager.scale(1.2F, 1.2F, 1.2F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityDemonRat rat) {
        return rat.isSoulVariant() ? SOUL : TEXTURE;
    }

    /** Single rat body from the Rat King model, walking. */
    public static class Model extends ModelRatKing {
        @Override
        public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float scale) {
            this.resetToDefaultPose();
            this.walk(this.rightThigh, 1F, 1.2F, false, 1, 0, f, f1);
            this.walk(this.leftThigh, 1F, 1.2F, true, 1, 0, f, f1);
            this.walk(this.rightArm, 1F, 1.2F, true, 1, 0, f, f1);
            this.walk(this.leftArm, 1F, 1.2F, false, 1, 0, f, f1);
            this.walk(this.tail1, 1F, 0.3F, false, -1, -0.15F, f, f1);
            this.faceTarget(f3, f4, 2, this.neck, this.head);
            this.body1.render(scale);
        }
    }
}
