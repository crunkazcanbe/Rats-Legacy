package com.github.alexthe666.rats.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

/** Rat King's Crown (Rats 1.20 CrownModel, LGPL-3.0). */
public class ModelRatKingCrown extends ModelBiped {
    public ModelRatKingCrown(float scale) {
        super(scale, 0, 64, 32);
        this.bipedHead = new ModelRenderer(this, 0, 0);
        this.bipedHeadwear = new ModelRenderer(this, 0, 0);
        ModelRenderer crown = new ModelRenderer(this, 0, 3);
        crown.addBox(-4.0F, -11.0F, -4.0F, 8, 4, 8, -0.25F);
        this.bipedHead.addChild(crown);
    }
}
