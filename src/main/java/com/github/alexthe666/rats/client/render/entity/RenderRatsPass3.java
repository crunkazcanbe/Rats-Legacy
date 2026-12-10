package com.github.alexthe666.rats.client.render.entity;

import com.github.alexthe666.rats.client.model.*;
import com.github.alexthe666.rats.server.entity.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;

/** Renderers for Rats Legacy pass #11: rat mounts, Ratlantean Ratbot, Rattling Gun. */
public final class RenderRatsPass3 {
    private RenderRatsPass3() {
    }

    public static class ChickenMount extends RenderLiving<EntityRatChickenMount> {
        private static final ResourceLocation TEX = new ResourceLocation("textures/entity/chicken.png");

        public ChickenMount() {
            super(Minecraft.getMinecraft().getRenderManager(), new ModelChicken(), 0.3F);
        }

        @Override
        protected float handleRotationFloat(EntityRatChickenMount e, float pt) {
            float f = e.oFlap + (e.wingRotation - e.oFlap) * pt;
            float f1 = e.oFlapSpeed + (e.destPos - e.oFlapSpeed) * pt;
            return (MathHelper.sin(f) + 1.0F) * f1;
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityRatChickenMount e) {
            return TEX;
        }
    }

    public static class GolemMount extends RenderLiving<EntityRatGolemMount> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/rat/mounts/golem_mount.png");

        public GolemMount() {
            super(Minecraft.getMinecraft().getRenderManager(), new ModelRatGolemMount(), 0.7F);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityRatGolemMount e) {
            return TEX;
        }
    }

    public static class BeastMount extends RenderLiving<EntityRatBeastMount> {
        private static final ResourceLocation[] TEX = {
                new ResourceLocation("rats:textures/entity/ratlantis/feral_ratlantean_blue.png"),
                new ResourceLocation("rats:textures/entity/ratlantis/feral_ratlantean_black.png"),
                new ResourceLocation("rats:textures/entity/ratlantis/feral_ratlantean_brown.png"),
                new ResourceLocation("rats:textures/entity/ratlantis/feral_ratlantean_green.png")};

        public BeastMount() {
            super(Minecraft.getMinecraft().getRenderManager(), new ModelFeralRatlantean(), 0.5F);
            this.addLayer(new LayerGlowingOverlay(this, new ResourceLocation("rats:textures/entity/plague_beast_eyes.png")));
        }

        @Override
        protected void preRenderCallback(EntityRatBeastMount e, float pt) {
            GL11.glScalef(1.2F, 1.2F, 1.2F);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityRatBeastMount e) {
            return TEX[Math.floorMod(e.getColorVariant(), 4)];
        }
    }

    public static class AutomatonMount extends RenderLiving<EntityRatAutomatonMount> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/ratlantis/marble_cheese_golem.png");

        public AutomatonMount() {
            super(Minecraft.getMinecraft().getRenderManager(), new ModelMarbledCheeseGolem(), 0.95F);
            this.addLayer(new LayerGlowingOverlay(this, new ResourceLocation("rats:textures/entity/ratlantis/marble_cheese_golem_glow.png")));
        }

        @Override
        protected void preRenderCallback(EntityRatAutomatonMount e, float pt) {
            GL11.glScalef(1.2F, 1.2F, 1.2F);
            GL11.glTranslatef(0, -0.7F, 0);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityRatAutomatonMount e) {
            return TEX;
        }
    }

    public static class Ratbot extends RenderLiving<EntityRatlanteanRatbot> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/ratlantean_ratbot/ratlantean_ratbot.png");
        private static final ResourceLocation[] EYES = new ResourceLocation[4];

        public Ratbot() {
            super(Minecraft.getMinecraft().getRenderManager(), new ModelRatlanteanRatbot(), 0.5F);
            for (int i = 0; i < 4; i++) EYES[i] = new ResourceLocation("rats:textures/entity/ratlantean_ratbot/ratlantean_ratbot_eyes_" + i + ".png");
            Ratbot self = this;
            this.addLayer((net.minecraft.client.renderer.entity.layers.LayerRenderer) new LayerGlowingOverlay(this, EYES[0]) {
                @Override
                public void doRenderLayer(net.minecraft.entity.EntityLiving e, float a, float b, float c, float d, float f, float g, float h) {
                    // eyes blink through 4 frames like the 1.20 RatbotEyesLayer
                    self.bindTexture(EYES[(e.ticksExisted / 4 + e.getEntityId()) % 4]);
                    GlStateManager.enableBlend();
                    GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                    GlStateManager.depthFunc(514);
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 0.0F);
                    self.getMainModel().render(e, a, b, d, f, g, h);
                    self.setLightmap((EntityRatlanteanRatbot) e);
                    GlStateManager.disableBlend();
                    GlStateManager.depthFunc(515);
                }
            });
        }

        @Override
        protected void preRenderCallback(EntityRatlanteanRatbot e, float pt) {
            GL11.glScalef(1.9F, 1.9F, 1.9F);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityRatlanteanRatbot e) {
            return TEX;
        }
    }

    public static class RattlingGun extends Render<EntityRattlingGun> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/rattling_gun/rattling_gun.png");
        private static final ResourceLocation TEX_FIRING = new ResourceLocation("rats:textures/entity/rattling_gun/rattling_gun_firing.png");
        private static final ModelRattlingGun MODEL = new ModelRattlingGun();

        public RattlingGun() {
            super(Minecraft.getMinecraft().getRenderManager());
            this.shadowSize = 0.5F;
        }

        @Override
        public void doRender(EntityRattlingGun e, double x, double y, double z, float yaw, float pt) {
            float rot = e.prevRotationYaw + MathHelper.wrapDegrees(e.rotationYaw - e.prevRotationYaw) * pt;
            float spin = e.isFiring() ? e.ticksExisted + pt : 0;
            float s = 0.0625F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y + 1.5D, z);
            GlStateManager.rotate(180.0F, 1, 0, 0);
            GlStateManager.disableCull();
            this.bindTexture(TEX);
            MODEL.renderBase(s);
            GlStateManager.rotate(rot, 0, 1, 0);
            MODEL.renderGun(spin, s);
            if (e.isFiring()) {
                this.bindTexture(TEX_FIRING);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                GlStateManager.disableLighting();
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 0.0F);
                MODEL.renderGun(spin, s);
                GlStateManager.enableLighting();
                GlStateManager.disableBlend();
            }
            GlStateManager.enableCull();
            GlStateManager.popMatrix();
            super.doRender(e, x, y, z, yaw, pt);
        }

        @Nullable
        @Override
        protected ResourceLocation getEntityTexture(EntityRattlingGun e) {
            return TEX;
        }
    }
}
