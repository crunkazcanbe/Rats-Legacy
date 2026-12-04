package com.github.alexthe666.rats.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

/** Golden Halo hat (Rats 1.20 HaloHatModel, LGPL-3.0). */
public class ModelHaloHat extends ModelBiped {
    public ModelHaloHat(float scale) {
        super(scale, 0, 64, 32);
        this.bipedHead = new ModelRenderer(this, 0, 0);
        this.bipedHeadwear = new ModelRenderer(this, 0, 0);
        ModelRenderer halo = new ModelRenderer(this, 0, 0);
        halo.setRotationPoint(0.0F, -10.0F, 0.0F);
        halo.addBox(-4.0F, -4.0F, -4.0F, 8, 4, 8, 0.0F);
        this.bipedHead.addChild(halo);
    }
}
