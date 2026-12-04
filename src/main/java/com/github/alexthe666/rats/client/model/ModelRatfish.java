package com.github.alexthe666.rats.client.model;

import net.ilexiconn.llibrary.client.model.tools.AdvancedModelBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** Ratfish (Rats 1.20 RatFishModel, LGPL-3.0). */
public class ModelRatfish extends AdvancedModelBase {
    public AdvancedModelRenderer body;
    public AdvancedModelRenderer finLeft;
    public AdvancedModelRenderer finRight;
    public AdvancedModelRenderer finTop;
    public AdvancedModelRenderer head;
    public AdvancedModelRenderer leftEar;
    public AdvancedModelRenderer leftEye;
    public AdvancedModelRenderer nose;
    public AdvancedModelRenderer rightEar;
    public AdvancedModelRenderer rightEye;
    public AdvancedModelRenderer snout;
    public AdvancedModelRenderer tail;
    public AdvancedModelRenderer wisker1;
    public AdvancedModelRenderer wisker2;

    public ModelRatfish(float scale) {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.nose = new AdvancedModelRenderer(this, 32, 26);
        this.nose.setRotationPoint(0.0F, -0.6F, -2.1F);
        this.nose.addBox(-0.5F, -0.3F, -1.0F, 1, 1, 2, 0.0F);
        this.rightEye = new AdvancedModelRenderer(this, 37, 20);
        this.rightEye.setRotationPoint(-2.0F, -0.5F, -1.6F);
        this.rightEye.addBox(-0.5F, -0.7F, -0.5F, 1, 1, 1, scale);
        this.wisker2 = new AdvancedModelRenderer(this, 35, 3);
        this.wisker2.setRotationPoint(-1.0F, 0.0F, -1.0F);
        this.wisker2.addBox(-2.5F, -1.5F, 0.0F, 2, 3, 0, scale);
        this.wisker1 = new AdvancedModelRenderer(this, 40, 3);
        this.wisker1.setRotationPoint(1.0F, 0.0F, -1.0F);
        this.wisker1.addBox(0.5F, -1.5F, 0.0F, 2, 3, 0, scale);
        this.leftEye = new AdvancedModelRenderer(this, 37, 20);
        this.leftEye.setRotationPoint(2.0F, -0.5F, -1.6F);
        this.leftEye.addBox(-0.5F, -0.7F, -0.5F, 1, 1, 1, scale);
        this.head = new AdvancedModelRenderer(this, 22, 20);
        this.head.setRotationPoint(0.0F, 21.5F, -1.0F);
        this.head.addBox(-2.0F, -1.5F, -2.5F, 4, 3, 3, scale);
        this.setRotateAngle(this.head, 0.18656417346763232F, 0.0F, 0.0F);
        this.snout = new AdvancedModelRenderer(this, 22, 26);
        this.snout.setRotationPoint(0.0F, 0.5F, -2.5F);
        this.snout.addBox(-1.5F, -1.0F, -2.0F, 3, 2, 2, scale);
        this.leftEar = new AdvancedModelRenderer(this, 33, 20);
        this.leftEar.mirror = true;
        this.leftEar.setRotationPoint(1.5F, -0.5F, 0.0F);
        this.leftEar.addBox(0.0F, -2.0F, 0.0F, 2, 2, 0, scale);
        this.setRotateAngle(this.leftEar, 0.0F, -0.7853981633974483F, 0.0F);
        this.rightEar = new AdvancedModelRenderer(this, 33, 20);
        this.rightEar.setRotationPoint(-1.5F, -0.5F, 0.0F);
        this.rightEar.addBox(-2.0F, -2.0F, 0.0F, 2, 2, 0, scale);
        this.setRotateAngle(this.rightEar, 0.0F, 0.7853981633974483F, 0.0F);

        this.body = new AdvancedModelRenderer(this, 0, 0);
        this.body.addBox(-1.0F, -1.5F, -3.0F, 2, 3, 6, scale);
        this.body.setRotationPoint(0.0F, 22.0F, 0.0F);
        this.tail = new AdvancedModelRenderer(this, 22, -6);
        this.tail.addBox(0.0F, -1.5F, 0.0F, 0, 6, 6, scale);
        this.tail.setRotationPoint(0.0F, 22.0F, 3.0F);
        this.finRight = new AdvancedModelRenderer(this, 2, 16);
        this.finRight.addBox(-2.0F, -1.0F, 0.0F, 2, 2, 0, scale);
        this.finRight.setRotationPoint(-1.0F, 22.5F, 0.0F);
        this.finRight.rotateAngleY = ((float) Math.PI / 4F);
        this.finLeft = new AdvancedModelRenderer(this, 2, 12);
        this.finLeft.addBox(0.0F, -1.0F, 0.0F, 2, 2, 0, scale);
        this.finLeft.setRotationPoint(1.0F, 22.5F, 0.0F);
        this.finLeft.rotateAngleY = (-(float) Math.PI / 4F);
        this.finTop = new AdvancedModelRenderer(this, 10, -5);
        this.finTop.addBox(0.0F, -3.0F, 0.0F, 0, 3, 6, scale);
        this.finTop.setRotationPoint(0.0F, 20.5F, -3.0F);
        this.snout.addChild(this.nose);
        this.head.addChild(this.rightEye);
        this.snout.addChild(this.wisker1);
        this.snout.addChild(this.wisker2);
        this.head.addChild(this.leftEye);
        this.head.addChild(this.leftEar);
        this.head.addChild(this.rightEar);
        this.head.addChild(this.snout);
        this.updateDefaultPose();
    }


    public void setRotateAngle(AdvancedModelRenderer box, float x, float y, float z) {
        box.rotateAngleX = x;
        box.rotateAngleY = y;
        box.rotateAngleZ = z;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.resetToDefaultPose();
        float speedIdle = 0.75F;
        float degreeIdle = 0.15F;
        float f = entity.isInWater() ? 1.0F : 1.5F;
        this.tail.rotateAngleY = -f * 0.45F * MathHelper.sin(0.6F * ageInTicks);
        float ulatingScale = 0.9F + (float) Math.sin(ageInTicks * 0.75F) * 0.1F;
        this.swing(this.wisker2, speedIdle, degreeIdle, false, 0, 0, ageInTicks, 1);
        this.swing(this.wisker1, speedIdle, degreeIdle, true, 0, 0, ageInTicks, 1);
        this.flap(this.wisker2, speedIdle, degreeIdle, false, 1, 0, ageInTicks, 1);
        this.flap(this.wisker1, speedIdle, degreeIdle, false, 1, 0, ageInTicks, 1);
        this.walk(this.wisker2, speedIdle, degreeIdle, false, 2, 0, ageInTicks, 1);
        this.walk(this.wisker1, speedIdle, degreeIdle, false, 2, 0, ageInTicks, 1);
        this.nose.setScale(ulatingScale, ulatingScale, ulatingScale);
        this.head.render(scale);
        this.body.render(scale);
        this.tail.render(scale);
        this.finLeft.render(scale);
        this.finRight.render(scale);
        this.finTop.render(scale);
    }
}
