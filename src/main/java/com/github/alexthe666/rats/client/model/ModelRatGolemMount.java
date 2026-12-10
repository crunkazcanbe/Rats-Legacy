package com.github.alexthe666.rats.client.model;

import net.ilexiconn.llibrary.client.model.ModelAnimator;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.minecraft.entity.Entity;

/** Rat golem mount (Rats 1.20 RatGolemMountModel by AlexModGuy/GizmoTheMoonPig, LGPL-3.0; geometry converted by tools/convjavamodel.py). */
public class ModelRatGolemMount extends AdvancedModelBase {
    public AdvancedModelRenderer chest;
    public AdvancedModelRenderer waist;
    public AdvancedModelRenderer leftArm;
    public AdvancedModelRenderer rightArm;
    public AdvancedModelRenderer rightLeg;
    public AdvancedModelRenderer leftLeg;
    public AdvancedModelRenderer dome;
    public ModelRatGolemMount() {
            this.textureWidth = 128;
            this.textureHeight = 128;
            this.leftLeg = new AdvancedModelRenderer(this, 60, 0);
            this.leftLeg.mirror = true;
            this.leftLeg.setRotationPoint(5.0F, 11.0F, 0.0F);
            this.leftLeg.addBox(-3.5F, -3.0F, -3.0F, 6, 16, 5, 0.0F);
            this.leftArm = new AdvancedModelRenderer(this, 60, 58);
            this.leftArm.setRotationPoint(0.0F, -7.0F, 0.0F);
            this.leftArm.addBox(9.0F, -2.5F, -3.0F, 4, 30, 6, 0.0F);
            this.chest = new AdvancedModelRenderer(this, 0, 40);
            this.chest.setRotationPoint(0.0F, -7.0F, 0.0F);
            this.chest.addBox(-9.0F, -2.0F, -6.0F, 18, 12, 11, 0.0F);
            this.rightArm = new AdvancedModelRenderer(this, 60, 21);
            this.rightArm.setRotationPoint(0.0F, -7.0F, 0.0F);
            this.rightArm.addBox(-13.0F, -2.5F, -3.0F, 4, 30, 6, 0.0F);
            this.rightLeg = new AdvancedModelRenderer(this, 37, 0);
            this.rightLeg.setRotationPoint(-4.0F, 11.0F, 0.0F);
            this.rightLeg.addBox(-3.5F, -3.0F, -3.0F, 6, 16, 5, 0.0F);
            this.dome = new AdvancedModelRenderer(this, 0, 82);
            this.dome.setRotationPoint(0.0F, -9.0F, 0.0F);
            this.dome.addBox(-5.0F, -14.0F, -5.0F, 10, 14, 10, 0.0F);
            this.waist = new AdvancedModelRenderer(this, 0, 70);
            this.waist.setRotationPoint(0.0F, -7.0F, 0.0F);
            this.waist.addBox(-4.5F, 10.0F, -3.0F, 9, 5, 6, 0.5F);
            this.updateDefaultPose();
    }
    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float scale) {
        this.resetToDefaultPose();
        this.leftLeg.rotateAngleX = -1.5F * tri(f, 13.0F) * f1;
        this.rightLeg.rotateAngleX = 1.5F * tri(f, 13.0F) * f1;
        int at = entity instanceof com.github.alexthe666.rats.server.entity.EntityRatGolemMount ? ((com.github.alexthe666.rats.server.entity.EntityRatGolemMount) entity).getAttackTimer() : 0;
        if (at > 0) {
            this.leftArm.rotateAngleX = this.rightArm.rotateAngleX = -2.0F + 1.5F * tri(at, 10.0F);
        } else {
            this.leftArm.rotateAngleX = (-0.2F + 1.5F * tri(f, 13.0F)) * f1;
            this.rightArm.rotateAngleX = (-0.2F - 1.5F * tri(f, 13.0F)) * f1;
        }
        for (AdvancedModelRenderer r : new AdvancedModelRenderer[]{chest, waist, dome, leftArm, leftLeg, rightArm, rightLeg}) r.render(scale);
    }

    private static float tri(float t, float interval) {
        return (Math.abs(t % interval - interval * 0.5F) - interval * 0.25F) / (interval * 0.25F);
    }

    public void setRotateAngle(AdvancedModelRenderer r, float x, float y, float z) {
        r.rotateAngleX = x;
        r.rotateAngleY = y;
        r.rotateAngleZ = z;
    }
}
