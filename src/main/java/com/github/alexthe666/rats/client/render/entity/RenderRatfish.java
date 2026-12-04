package com.github.alexthe666.rats.client.render.entity;

import com.github.alexthe666.rats.client.model.ModelRatfish;
import com.github.alexthe666.rats.server.entity.EntityRatfish;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.util.ResourceLocation;

public class RenderRatfish extends RenderLiving<EntityRatfish> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("rats:textures/entity/ratfish.png");

    public RenderRatfish() {
        super(Minecraft.getMinecraft().getRenderManager(), new ModelRatfish(0.0F), 0.2F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityRatfish entity) {
        return TEXTURE;
    }
}
