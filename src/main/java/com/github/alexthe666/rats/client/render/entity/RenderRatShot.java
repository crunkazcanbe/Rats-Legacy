package com.github.alexthe666.rats.client.render.entity;

import com.github.alexthe666.rats.client.model.ModelRatKing;
import com.github.alexthe666.rats.server.entity.EntityRatShot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.util.ResourceLocation;

/** A flying, curled-up rat thrown by the Rat King. */
public class RenderRatShot extends Render<EntityRatShot> {
    private static final ResourceLocation[] TEXTURES = {
            new ResourceLocation("rats:textures/entity/rat/rat_blue.png"),
            new ResourceLocation("rats:textures/entity/rat/rat_black.png"),
            new ResourceLocation("rats:textures/entity/rat/rat_brown.png"),
            new ResourceLocation("rats:textures/entity/rat/rat_green.png")};
    private static final ModelRatKing MODEL = new ModelRatKing();

    public RenderRatShot() {
        super(Minecraft.getMinecraft().getRenderManager());
        this.shadowSize = 0.2F;
    }

    @Override
    public void doRender(EntityRatShot shot, double x, double y, double z, float yaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + 0.6D, z);
        GlStateManager.rotate(180, 1, 0, 0);
        GlStateManager.rotate((shot.ticksExisted + partialTicks) * 20F, 0, 1, 0);
        GlStateManager.scale(0.6F, 0.6F, 0.6F);
        this.bindTexture(getEntityTexture(shot));
        MODEL.resetToDefaultPose();
        MODEL.body1.render(0.0625F);
        GlStateManager.popMatrix();
        super.doRender(shot, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityRatShot shot) {
        return TEXTURES[shot.getColorVariant() & 3];
    }
}
