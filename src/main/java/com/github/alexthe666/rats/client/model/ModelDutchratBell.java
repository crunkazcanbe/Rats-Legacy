package com.github.alexthe666.rats.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/** Bell body (same shape as the 1.14+ vanilla bell the Rats 1.20 Dutchrat bell renders). */
public class ModelDutchratBell extends ModelBase {
    public final ModelRenderer body;

    public ModelDutchratBell() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-3.0F, -6.0F, -3.0F, 6, 7, 6);
        this.body.setRotationPoint(8.0F, 12.0F, 8.0F);
        ModelRenderer bottom = new ModelRenderer(this, 0, 13);
        bottom.addBox(4.0F, 4.0F, 4.0F, 8, 2, 8);
        bottom.setRotationPoint(-8.0F, -12.0F, -8.0F);
        this.body.addChild(bottom);
    }
}
