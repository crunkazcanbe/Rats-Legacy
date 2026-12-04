package com.github.alexthe666.rats.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

/** Party hat (Rats 1.20 PartyHatModel, LGPL-3.0). */
public class ModelPartyHat extends ModelBiped {
    public ModelPartyHat(float scale) {
        super(scale, 0, 64, 32);
        this.bipedHead = new ModelRenderer(this, 0, 0);
        this.bipedHeadwear = new ModelRenderer(this, 0, 0);
        ModelRenderer hat = new ModelRenderer(this, 0, 0);
        hat.setRotationPoint(0.0F, -8.0F, 0.0F);
        hat.addBox(-3.0F, -2.0F, -3.0F, 6, 2, 6, 0.0F);
        hat.setTextureOffset(0, 8).addBox(-2.5F, -4.0F, -2.5F, 5, 2, 5, 0.0F);
        hat.setTextureOffset(0, 15).addBox(-2.0F, -6.0F, -2.0F, 4, 2, 4, 0.0F);
        hat.setTextureOffset(18, 0).addBox(-1.5F, -8.0F, -1.5F, 3, 2, 3, 0.0F);
        hat.setTextureOffset(18, 8).addBox(-1.0F, -9.0F, -1.0F, 2, 1, 2, 0.0F);
        ModelRenderer bow = new ModelRenderer(this, 40, 2);
        bow.mirror = true;
        bow.rotateAngleY = -0.7854F;
        bow.addBox(-2.5F, -12.0F, 0.0F, 5, 3, 0, 0.0F);
        hat.addChild(bow);
        this.bipedHead.addChild(hat);
    }
}
