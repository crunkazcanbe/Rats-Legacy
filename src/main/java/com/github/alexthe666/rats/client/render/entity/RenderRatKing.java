package com.github.alexthe666.rats.client.render.entity;

import com.github.alexthe666.rats.client.model.ModelRatKing;
import com.github.alexthe666.rats.server.entity.EntityRatKing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Rat King: a ring of fifteen rats, tails tied in the middle (Rats 1.20 RatKingLayer). */
public class RenderRatKing extends RenderLiving<EntityRatKing> {
    private static final ResourceLocation[] TEXTURES = {
            new ResourceLocation("rats:textures/entity/rat/rat_blue.png"),
            new ResourceLocation("rats:textures/entity/rat/rat_black.png"),
            new ResourceLocation("rats:textures/entity/rat/rat_brown.png"),
            new ResourceLocation("rats:textures/entity/rat/rat_green.png")};
    private static final ModelRatKing RAT_MODEL = new ModelRatKing();

    public RenderRatKing() {
        super(Minecraft.getMinecraft().getRenderManager(), new ModelBase() {
        }, 1.0F);
    }

    @Override
    protected void renderModel(EntityRatKing king, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        for (int i = 0; i < EntityRatKing.RAT_COUNT; i++) {
            int deathTime = Math.min(Math.max(0, king.deathTime - i * 5), 5);
            this.bindTexture(TEXTURES[king.getRatColor(i) & 3]);
            GlStateManager.pushMatrix();
            GlStateManager.rotate(i * EntityRatKing.RAT_ANGLE, 0, 1, 0);
            GlStateManager.translate(0, 0.6F + deathTime * 0.01F, -0.8F);
            GlStateManager.scale(0.6F, 0.6F, 0.6F);
            RAT_MODEL.setIndex(i);
            RAT_MODEL.animate(king, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            RAT_MODEL.body1.render(scale);
            GlStateManager.popMatrix();
        }
    }

    @Override
    protected float getDeathMaxRotation(EntityRatKing king) {
        return 0.0F;
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityRatKing entity) {
        return TEXTURES[1];
    }
}
