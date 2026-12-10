package com.github.alexthe666.rats.client.render.tile;

import com.github.alexthe666.rats.client.model.ModelDutchratBell;
import com.github.alexthe666.rats.client.model.ModelTrashCan;
import com.github.alexthe666.rats.server.blocks.BlockTrashCan;
import com.github.alexthe666.rats.server.entity.tile.TileEntityDutchratBell;
import com.github.alexthe666.rats.server.entity.tile.TileEntityTrashCan;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderLegacyTiles {

    public static class TrashCan extends TileEntitySpecialRenderer<TileEntityTrashCan> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/blocks/trash_can.png");
        private static final ModelTrashCan MODEL = new ModelTrashCan();

        @Override
        public void render(TileEntityTrashCan te, double x, double y, double z, float pt, int destroyStage, float alpha) {
            float rot = 0;
            if (te.getWorld() != null) {
                IBlockState s = te.getWorld().getBlockState(te.getPos());
                if (s.getBlock() instanceof BlockTrashCan) rot = s.getValue(BlockTrashCan.FACING).getHorizontalAngle();
            }
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 0.5D, y + 1.501D, z + 0.5D);
            GlStateManager.rotate(180, 1, 0, 0);
            GlStateManager.rotate(rot, 0, 1, 0);
            this.bindTexture(TEX);
            GlStateManager.disableCull();
            MODEL.render(te.getLevel(), te.prevLidProgress + (te.lidProgress - te.prevLidProgress) * pt, 0.0625F);
            GlStateManager.enableCull();
            GlStateManager.popMatrix();
        }
    }

    /** Ghostly bell body that swings when rung (frame is the block model). */
    public static class DutchratBell extends TileEntitySpecialRenderer<TileEntityDutchratBell> {
        private static final ResourceLocation TEX = new ResourceLocation("rats:textures/blocks/dutchrat_bell_body.png");
        private static final ModelDutchratBell MODEL = new ModelDutchratBell();

        @Override
        public void render(TileEntityDutchratBell te, double x, double y, double z, float pt, int destroyStage, float alpha) {
            float f = te.ticks + pt;
            float rx = 0, rz = 0;
            if (te.shaking) {
                float f3 = MathHelper.sin(f / (float) Math.PI) / (4.0F + f / 3.0F);
                if (te.clickDirection == EnumFacing.NORTH) rx = -f3;
                else if (te.clickDirection == EnumFacing.SOUTH) rx = f3;
                else if (te.clickDirection == EnumFacing.EAST) rz = -f3;
                else if (te.clickDirection == EnumFacing.WEST) rz = f3;
            }
            MODEL.body.rotateAngleX = rx;
            MODEL.body.rotateAngleZ = rz;
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, z);
            IBlockState st = te.getWorld() == null ? null : te.getWorld().getBlockState(te.getPos());
            if (st != null && st.getBlock() instanceof com.github.alexthe666.rats.server.blocks.BlockDutchratBell) {
                GlStateManager.translate(0.5F, 0, 0.5F);
                GlStateManager.rotate(-st.getValue(com.github.alexthe666.rats.server.blocks.BlockDutchratBell.FACING).getHorizontalAngle(), 0, 1, 0);
                GlStateManager.translate(-0.5F, 0, -0.5F);
            }
            this.bindTexture(TEX);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
            GlStateManager.color(1, 1, 1, 0.65F);
            MODEL.body.render(0.0625F);
            GlStateManager.color(1, 1, 1, 1);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }
}
