package com.github.alexthe666.rats.client.render.entity;

import com.github.alexthe666.rats.client.model.ModelBiplane;
import com.github.alexthe666.rats.client.model.ModelDutchrat;
import com.github.alexthe666.rats.server.entity.*;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

import javax.annotation.Nullable;

/** Renderers for the Rats 1.20 bosses/mobs added by Rats Legacy. */
public class RenderLegacyBosses {

    static void fullBright(boolean on) {
        if (on) {
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
            GlStateManager.disableLighting();
        } else {
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1, 1, 1, 1);
        }
    }

    public static class Dutchrat extends RenderLiving<EntityDutchrat> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/dutchrat/dutchrat.png");
        private static final ResourceLocation GLOW_1 = new ResourceLocation("rats:textures/entity/dutchrat/dutchrat_glow_1.png");
        private static final ResourceLocation GLOW_2 = new ResourceLocation("rats:textures/entity/dutchrat/dutchrat_glow_2.png");

        public Dutchrat() {
            super(Minecraft.getMinecraft().getRenderManager(), new ModelDutchrat(), 0.5F);
            this.addLayer(new LayerRenderer<EntityDutchrat>() {
                public void doRenderLayer(EntityDutchrat e, float f, float f1, float pt, float f2, float f3, float f4, float scale) {
                    ModelDutchrat m = (ModelDutchrat) Dutchrat.this.getMainModel();
                    fullBright(true);
                    GlStateManager.depthMask(false);
                    Dutchrat.this.bindTexture(GLOW_1);
                    m.render(e, f, f1, f2, f3, f4, scale);
                    GlStateManager.color(1, 1, 1, 0.5F);
                    Dutchrat.this.bindTexture(GLOW_2);
                    m.render(e, f, f1, f2, f3, f4, scale);
                    GlStateManager.depthMask(true);
                    int i = e.getBrightnessForRender();
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, i % 65536, i / 65536);
                    fullBright(false);
                    if (e.getBellSummonTicks() > 0) return;
                    ItemStack held = e.getHeldItemMainhand();
                    if (!held.isEmpty() && !e.hasThrownSword()) {
                        GlStateManager.pushMatrix();
                        m.postRenderHand(0.0625F);
                        GlStateManager.rotate(90, 0, 0, 1);
                        GlStateManager.translate(0.1F, -0.45F, 0);
                        GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
                        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                        Minecraft.getMinecraft().getItemRenderer().renderItemSide(e, held, ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, false);
                        GlStateManager.popMatrix();
                    }
                    ItemStack head = e.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
                    if (head.getItem() instanceof ItemArmor) {
                        ModelBiped hat = head.getItem().getArmorModel(e, head, EntityEquipmentSlot.HEAD, null);
                        if (hat != null) {
                            GlStateManager.pushMatrix();
                            m.postRenderHead(0.0625F);
                            GlStateManager.translate(0, -0.77F + 0.75F, 0);
                            Dutchrat.this.bindTexture(new ResourceLocation(head.getItem().getArmorTexture(head, e, EntityEquipmentSlot.HEAD, null)));
                            hat.bipedHead.rotateAngleX = hat.bipedHead.rotateAngleY = hat.bipedHead.rotateAngleZ = 0;
                            hat.bipedHead.setRotationPoint(0, 0, 0);
                            hat.render(e, 0, 0, 0, 0, 0, scale);
                            GlStateManager.popMatrix();
                        }
                    }
                }

                public boolean shouldCombineTextures() {
                    return false;
                }
            });
        }

        @Override
        protected void preRenderCallback(EntityDutchrat e, float pt) {
            if (e.getBellSummonTicks() > 0) GlStateManager.color(1, 1, 1, 0.7F);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityDutchrat e) {
            return TEX;
        }
    }

    /** Ghost pirats: twice-size translucent rat + swirling ghost overlay (like the charged creeper swirl). */
    public static class GhostPirat extends RenderPirat {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/ghost_pirat/ghost_pirat.png");
        private static final ResourceLocation OVERLAY = new ResourceLocation("rats:textures/entity/ghost_pirat/ghost_pirat_overlay.png");

        public GhostPirat() {
            super();
            this.addLayer(new LayerRenderer<com.github.alexthe666.rats.server.entity.EntityRat>() {
                public void doRenderLayer(com.github.alexthe666.rats.server.entity.EntityRat e, float f, float f1, float pt, float f2, float f3, float f4, float scale) {
                    float t = e.ticksExisted + pt;
                    GhostPirat.this.bindTexture(OVERLAY);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.loadIdentity();
                    GlStateManager.translate(t * 0.01F, t * 0.01F, 0.0F);
                    GlStateManager.matrixMode(5888);
                    GlStateManager.enableBlend();
                    GlStateManager.color(0.5F, 0.5F, 0.5F, 1.0F);
                    GlStateManager.disableLighting();
                    GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
                    GhostPirat.this.getMainModel().render(e, f, f1, f2, f3, f4, scale);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.loadIdentity();
                    GlStateManager.matrixMode(5888);
                    GlStateManager.enableLighting();
                    GlStateManager.disableBlend();
                    GlStateManager.color(1, 1, 1, 1);
                }

                public boolean shouldCombineTextures() {
                    return false;
                }
            });
        }

        @Override
        protected void preRenderCallback(com.github.alexthe666.rats.server.entity.EntityRat rat, float pt) {
            super.preRenderCallback(rat, pt);
            GlStateManager.scale(1.25F, 1.25F, 1.25F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.color(1, 1, 1, 0.8F);
        }

        @Override
        protected ResourceLocation getEntityTexture(com.github.alexthe666.rats.server.entity.EntityRat e) {
            return TEX;
        }
    }

    /** The Rat Baron: a normal-size grey rat in an aviator cap. */
    public static class RatBaron extends RenderRat {
        @Override
        protected void preRenderCallback(com.github.alexthe666.rats.server.entity.EntityRat rat, float pt) {
            super.preRenderCallback(rat, pt);
        }
    }

    public static class BaronPlane extends RenderLiving<EntityBiplaneBase> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/rat_baron_plane.png");
        private static final ResourceLocation MOUNT_TEX = new ResourceLocation("rats:textures/entity/rat/mounts/biplane_mount.png");

        public BaronPlane() {
            super(Minecraft.getMinecraft().getRenderManager(), new ModelBiplane(), 1.65F);
        }

        @Override
        public void doRender(EntityBiplaneBase e, double x, double y, double z, float yaw, float pt) {
            ModelBiplane m = (ModelBiplane) this.mainModel;
            m.pitch = (float) Math.toRadians(e.prevPlanePitch + (e.getPlanePitch() - e.prevPlanePitch) * pt);
            float turn = MathHelper.wrapDegrees(e.renderYawOffset - e.prevRenderYawOffset);
            m.roll = MathHelper.clamp(turn * 0.12F, -0.6F, 0.6F);
            super.doRender(e, x, y, z, yaw, pt);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityBiplaneBase e) {
            return e instanceof EntityRatBiplaneMount ? MOUNT_TEX : TEX;
        }
    }

    public static class DutchratSword extends Render<EntityDutchratSword> {
        private ItemStack stack;

        public DutchratSword() {
            super(Minecraft.getMinecraft().getRenderManager());
        }

        @Override
        public void doRender(EntityDutchratSword e, double x, double y, double z, float yaw, float pt) {
            if (stack == null) stack = new ItemStack(RatsItemRegistry.GHOST_PIRAT_CUTLASS);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, z);
            GlStateManager.rotate(e.prevRotationYaw + (e.rotationYaw - e.prevRotationYaw) * pt - 180.0F, 0, 1, 0);
            GlStateManager.translate(0.0F, 0.5F, 0.0F);
            GlStateManager.scale(3.0F, 3.0F, 3.0F);
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.rotate((e.ticksExisted + pt) * 20.0F, 0, 0, 1);
            GlStateManager.translate(0.0F, -0.15F, 0.0F);
            this.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            fullBright(true);
            Minecraft.getMinecraft().getRenderItem().renderItem(stack, ItemCameraTransforms.TransformType.GROUND);
            fullBright(false);
            GlStateManager.popMatrix();
            super.doRender(e, x, y, z, yaw, pt);
        }

        @Nullable
        @Override
        protected ResourceLocation getEntityTexture(EntityDutchratSword e) {
            return TextureMap.LOCATION_BLOCKS_TEXTURE;
        }
    }

    public static class Bullet extends RenderArrow<EntityRattlingGunBullet> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/rattling_gun/rattling_gun_bullet.png");

        public Bullet() {
            super(Minecraft.getMinecraft().getRenderManager());
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityRattlingGunBullet e) {
            return TEX;
        }
    }

    /** Spectral golden rat summoned by the Sword of Ratlantis. */
    public static class Protector extends RenderLiving<EntityRatProtector> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/entity/rat_protector.png");

        public Protector() {
            super(Minecraft.getMinecraft().getRenderManager(), new RenderDemonRat.Model(), 0.0F);
        }

        @Override
        public void doRender(EntityRatProtector e, double x, double y, double z, float yaw, float pt) {
            fullBright(true);
            GlStateManager.color(1, 1, 1, 0.75F);
            super.doRender(e, x, y, z, yaw, pt);
            fullBright(false);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityRatProtector e) {
            return TEX;
        }
    }
}
