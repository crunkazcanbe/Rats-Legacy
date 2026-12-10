package com.github.alexthe666.rats.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;

/** Hats added in Rats 1.20 (geometry from the 1.20 *HatModel layer definitions, LGPL-3.0). */
public class ModelLegacyHats {

    static ModelRenderer box(ModelBiped m, int u, int v, float x, float y, float z, int w, int h, int d, float infl) {
        ModelRenderer r = new ModelRenderer(m, u, v);
        r.addBox(x, y, z, w, h, d, infl);
        return r;
    }

    static ModelBiped empty(ModelBiped m) {
        m.bipedHead = new ModelRenderer(m, 0, 0);
        m.bipedHeadwear = new ModelRenderer(m, 0, 0);
        m.bipedBody = new ModelRenderer(m, 0, 0);
        m.bipedLeftArm = new ModelRenderer(m, 0, 0);
        m.bipedRightArm = new ModelRenderer(m, 0, 0);
        m.bipedLeftLeg = new ModelRenderer(m, 0, 0);
        m.bipedRightLeg = new ModelRenderer(m, 0, 0);
        return m;
    }

    /** 1.20 pirat hat shape (64x32 texture) - used by the Ghost Pirat Hat, rendered glowing + translucent. */
    public static class GhostPiratHat extends ModelBiped {
        public GhostPiratHat() {
            super(0, 0, 64, 32);
            empty(this);
            ModelRenderer hat = new ModelRenderer(this, 0, 0);
            hat.setRotationPoint(0.0F, -7.0F, 0.0F);
            hat.addChild(box(this, 36, 0, -4.0F, -5.0F, -3.0F, 8, 5, 6, 0));
            hat.addChild(box(this, 23, 3, 6.0F, -3.0F, -4.0F, 1, 3, 8, -0.01F));
            hat.addChild(box(this, 23, 3, -7.0F, -3.0F, -4.0F, 1, 3, 8, -0.01F));
            ModelRenderer front = new ModelRenderer(this, 0, 0);
            front.setRotationPoint(0.0F, 0.0F, -4.0F);
            front.rotateAngleX = -0.1745F;
            front.addChild(box(this, 0, 5, -7.0F, -4.0F, -1.0F, 14, 4, 1, 0));
            front.addChild(box(this, 0, 22, -5.0F, -7.0F, -1.0F, 10, 3, 1, 0));
            front.addChild(box(this, 1, 26, -3.0F, -8.0F, -1.0F, 6, 1, 1, 0));
            ModelRenderer back = new ModelRenderer(this, 0, 0);
            back.setRotationPoint(0.0F, 0.0F, 4.0F);
            back.rotateAngleX = 0.1745F;
            back.addChild(box(this, 0, 0, -7.0F, -4.0F, 0.0F, 14, 4, 1, 0));
            back.addChild(box(this, 30, 15, -5.0F, -6.0F, 0.0F, 10, 2, 1, 0));
            hat.addChild(front);
            hat.addChild(back);
            this.bipedHead.addChild(hat);
        }

        @Override
        public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float scale) {
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
            GlStateManager.color(1, 1, 1, 0.75F);
            super.render(entity, f, f1, f2, f3, f4, scale);
            GlStateManager.color(1, 1, 1, 1);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
            GlStateManager.disableBlend();
        }
    }

    /** Aviator cap with ear flaps (Rat Baron). */
    public static class AviatorHat extends ModelBiped {
        public AviatorHat() {
            super(0, 0, 64, 32);
            empty(this);
            this.bipedHead.addChild(box(this, 0, 0, -4.5F, -11.0F, -4.5F, 9, 4, 9, 0));
            this.bipedHead.addChild(box(this, 14, 14, -5.0F, -8.0F, -5.0F, 10, 3, 10, 0));
            ModelRenderer rf = new ModelRenderer(this, 0, 14);
            rf.mirror = true;
            rf.setRotationPoint(-4.0F, -8.0F, 0.0F);
            rf.rotateAngleZ = 0.2618F;
            rf.addBox(-1.0F, 0.0F, -2.5F, 1, 7, 5);
            ModelRenderer lf = new ModelRenderer(this, 0, 14);
            lf.setRotationPoint(4.0F, -8.0F, 0.0F);
            lf.rotateAngleZ = -0.2618F;
            lf.addBox(0.0F, 0.0F, -2.5F, 1, 7, 5);
            this.bipedHead.addChild(rf);
            this.bipedHead.addChild(lf);
        }
    }

    /** Exterminator hat: wide-brim cap + cigarette. */
    public static class ExterminatorHat extends ModelBiped {
        public ExterminatorHat() {
            super(0, 0, 64, 32);
            empty(this);
            ModelRenderer hat = new ModelRenderer(this, 0, 0);
            hat.setRotationPoint(0.0F, 24.0F, 0.0F);
            hat.addChild(box(this, 0, 0, -3.5F, -35.5F, -3.0F, 7, 3, 8, 0));
            hat.addChild(box(this, 18, 0, -4.5F, -32.5F, -7.0F, 9, 1, 14, 0));
            hat.addChild(box(this, 0, 16, -4.0F, -29.0F, -4.5F, 8, 3, 8, 0.25F));
            ModelRenderer cig = new ModelRenderer(this, 54, 0);
            cig.setRotationPoint(-1.5F, -1.0F, -4.0F);
            cig.rotateAngleX = 0.1745F;
            cig.rotateAngleY = 0.2618F;
            cig.addBox(-0.5F, -24.5F, 0.0F, 1, 1, 4);
            hat.addChild(cig);
            this.bipedHead.addChild(hat);
        }
    }

    /** Ratlantean Officer (military) hat. */
    public static class MilitaryHat extends ModelBiped {
        public MilitaryHat() {
            super(0, 0, 64, 32);
            empty(this);
            ModelRenderer hat = new ModelRenderer(this, 0, 0);
            hat.setRotationPoint(0.0F, -8.0F, 0.0F);
            hat.addChild(box(this, 0, 0, -1.0F, -4.0F, -4.0F, 2, 2, 1, 0));
            hat.addChild(box(this, 0, 23, -4.0F, -1.0F, -4.0F, 8, 1, 8, 0));
            hat.addChild(box(this, 0, 0, -3.5F, -5.0F, -3.5F, 7, 4, 7, 0));
            hat.addChild(box(this, 36, 29, -2.5F, -1.0F, -6.0F, 5, 1, 2, 0));
            ModelRenderer top = new ModelRenderer(this, 0, 11);
            top.setRotationPoint(0.0F, -3.0F, 0.0F);
            top.rotateAngleX = -0.2618F;
            top.addBox(-5.0F, -3.0F, -5.0F, 10, 2, 10);
            hat.addChild(top);
            this.bipedHead.addChild(hat);
        }
    }
}
