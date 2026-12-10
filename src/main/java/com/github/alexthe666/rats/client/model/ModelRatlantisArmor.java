package com.github.alexthe666.rats.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** Ratlantis armor (Rats 1.20 RatlantisArmorModel): golden rat-head helm with ears, snout + chomping jaw, rat pauldrons. */
public class ModelRatlantisArmor extends ModelBiped {
    private final ModelRenderer leftEar, rightEar, jaw;

    public ModelRatlantisArmor(float scale) {
        super(scale, 0, 64, 32);
        this.bipedHeadwear.showModel = false;
        ModelRenderer nose = new ModelRenderer(this, 54, 15);
        nose.setRotationPoint(0.0F, -4.0F, -8.0F);
        nose.addBox(-1.0F, -1.0F, -2.0F, 2, 2, 3);
        nose.rotateAngleX = 0.2618F;
        this.leftEar = new ModelRenderer(this, 24, 0);
        this.leftEar.setRotationPoint(4.0F, -8.0F, 4.0F);
        this.leftEar.addBox(1.0F, -4.0F, -1.0F, 7, 7, 1);
        this.leftEar.rotateAngleY = -0.7854F;
        this.rightEar = new ModelRenderer(this, 24, 0);
        this.rightEar.setRotationPoint(-4.0F, -8.0F, 4.0F);
        this.rightEar.addBox(-8.0F, -4.0F, -1.0F, 7, 7, 1);
        this.rightEar.rotateAngleY = 0.7854F;
        ModelRenderer snout = new ModelRenderer(this, 34, 2);
        snout.setRotationPoint(0.0F, -4.0F, -3.0F);
        snout.addBox(-2.5F, 0.0F, -6.0F, 5, 4, 6);
        this.jaw = new ModelRenderer(this, 46, 7);
        this.jaw.setRotationPoint(0.0F, -1.0F, -2.0F);
        this.jaw.addBox(-2.0F, 0.0F, -6.0F, 4, 2, 6);
        this.bipedHead.addChild(nose);
        this.bipedHead.addChild(this.leftEar);
        this.bipedHead.addChild(this.rightEar);
        this.bipedHead.addChild(snout);
        this.bipedHead.addChild(this.jaw);
        ModelRenderer leftRat = new ModelRenderer(this, 54, 0);
        leftRat.setRotationPoint(2.0F, -3.0F, 0.0F);
        leftRat.addBox(-2.0F, -5.0F, 0.0F, 5, 9, 0);
        leftRat.rotateAngleZ = 0.3927F;
        this.bipedLeftArm.addChild(leftRat);
        ModelRenderer rightRat = new ModelRenderer(this, 54, 0);
        rightRat.setRotationPoint(-2.0F, -3.0F, 0.0F);
        rightRat.addBox(-3.0F, -5.0F, 0.0F, 5, 9, 0);
        rightRat.rotateAngleZ = -0.3927F;
        this.bipedRightArm.addChild(rightRat);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, Entity entity) {
        super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.jaw.rotateAngleX = (float) (Math.sin(limbSwing * (float) Math.PI * 0.2F) + 1.0D) * 0.2F;
        float bob = MathHelper.sin(ageInTicks * 0.067F) * 0.05F;
        this.leftEar.rotateAngleZ = bob;
        this.rightEar.rotateAngleZ = -bob;
    }
}
