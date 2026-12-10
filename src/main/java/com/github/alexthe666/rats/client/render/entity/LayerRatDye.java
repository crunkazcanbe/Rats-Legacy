package com.github.alexthe666.rats.client.render.entity;

import com.github.alexthe666.rats.server.entity.EntityRat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.ResourceLocation;

/** Rat dyeing overlay from Rats 1.20: the fur part of the skin is tinted with the dye colour (100 = rainbow). */
public class LayerRatDye implements LayerRenderer<EntityRat> {
    private static final ResourceLocation DYED = new ResourceLocation("rats:textures/entity/rat/dyed_part.png");
    private final RenderRat renderer;

    public LayerRatDye(RenderRat renderer) {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(EntityRat rat, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        int dye = rat.getDyeColor();
        if (dye < 0) {
            return;
        }
        if (dye > 100 && dye <= 100 + com.github.alexthe666.rats.server.items.ItemRatbowEssence.FLAGS.length) {
            this.renderer.bindTexture(new ResourceLocation("rats:textures/entity/rat/ratbow/" + com.github.alexthe666.rats.server.items.ItemRatbowEssence.FLAGS[dye - 101] + ".png"));
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            this.renderer.getMainModel().render(rat, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            GlStateManager.disableBlend();
            return;
        }
        float[] rgb;
        if (dye == 100 || "jeb_".equals(rat.getCustomNameTag())) {
            int len = EnumDyeColor.values().length;
            int i = rat.ticksExisted / 25 + rat.getEntityId();
            float t = ((rat.ticksExisted % 25) + partialTicks) / 25.0F;
            float[] a = EnumDyeColor.byMetadata(i % len).getColorComponentValues();
            float[] b = EnumDyeColor.byMetadata((i + 1) % len).getColorComponentValues();
            rgb = new float[]{a[0] * (1 - t) + b[0] * t, a[1] * (1 - t) + b[1] * t, a[2] * (1 - t) + b[2] * t};
        } else {
            rgb = EnumDyeColor.byMetadata(dye).getColorComponentValues();
        }
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(rgb[0], rgb[1], rgb[2], 1.0F);
        this.renderer.bindTexture(DYED);
        this.renderer.getMainModel().render(rat, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    @Override
    public boolean shouldCombineTextures() {
        return true;
    }
}
