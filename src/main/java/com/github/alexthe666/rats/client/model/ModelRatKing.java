package com.github.alexthe666.rats.client.model;

import com.github.alexthe666.rats.server.entity.EntityRatKing;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;

/** One rat of the Rat King ring (Rats 1.20 RatKingModel by AlexModGuy/GizmoTheMoonPig, LGPL-3.0). */
public class ModelRatKing extends AdvancedModelBase {
    public AdvancedModelRenderer body1;
    public AdvancedModelRenderer body2;
    public AdvancedModelRenderer tail1;
    public AdvancedModelRenderer leftThigh;
    public AdvancedModelRenderer rightThigh;
    public AdvancedModelRenderer neck;
    public AdvancedModelRenderer leftArm;
    public AdvancedModelRenderer rightArm;
    public AdvancedModelRenderer head;
    public AdvancedModelRenderer snout;
    public AdvancedModelRenderer leftEar;
    public AdvancedModelRenderer rightEar;
    public AdvancedModelRenderer leftEye;
    public AdvancedModelRenderer rightEye;
    public AdvancedModelRenderer nose;
    public AdvancedModelRenderer wisker1;
    public AdvancedModelRenderer wisker2;
    public AdvancedModelRenderer leftHand;
    public AdvancedModelRenderer rightHand;
    public AdvancedModelRenderer tail2;
    public AdvancedModelRenderer leftFoot;
    public AdvancedModelRenderer rightFoot;
    private int index;

    public ModelRatKing() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.neck = new AdvancedModelRenderer(this, 32, 17);
        this.neck.setRotationPoint(0.0F, 0.0F, -5.0F);
        this.neck.addBox(-1.0F, -1.0F, -1.0F, 2, 2, 1, 0);
        this.nose = new AdvancedModelRenderer(this, 32, 26);
        this.nose.setRotationPoint(0.0F, -0.6F, -2.1F);
        this.nose.addBox(-0.5F, -0.3F, -1.0F, 1, 1, 2, 0.0F);
        this.rightEye = new AdvancedModelRenderer(this, 37, 20);
        this.rightEye.setRotationPoint(-2.0F, -0.5F, -1.6F);
        this.rightEye.addBox(-0.5F, -0.7F, -0.5F, 1, 1, 1, 0);
        this.leftFoot = new AdvancedModelRenderer(this, 22, 15);
        this.leftFoot.mirror = true;
        this.leftFoot.setRotationPoint(0.0F, 3.0F, 0.5F);
        this.leftFoot.addBox(-0.5F, 0.0F, -3.5F, 1, 1, 4, 0);
        this.wisker2 = new AdvancedModelRenderer(this, 35, 0);
        this.wisker2.setRotationPoint(-1.0F, 0.0F, -1.0F);
        this.wisker2.addBox(-2.5F, -1.5F, 0.0F, 2, 3, 0, 0);
        this.wisker1 = new AdvancedModelRenderer(this, 40, 0);
        this.wisker1.setRotationPoint(1.0F, 0.0F, -1.0F);
        this.wisker1.addBox(0.5F, -1.5F, 0.0F, 2, 3, 0, 0);
        this.tail2 = new AdvancedModelRenderer(this, 0, 11);
        this.tail2.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.tail2.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 8, 0);
        this.leftEye = new AdvancedModelRenderer(this, 37, 20);
        this.leftEye.setRotationPoint(2.0F, -0.5F, -1.6F);
        this.leftEye.addBox(-0.5F, -0.7F, -0.5F, 1, 1, 1, 0);
        this.leftArm = new AdvancedModelRenderer(this, 32, 9);
        this.leftArm.mirror = true;
        this.leftArm.setRotationPoint(2.0F, 1.5F, -3.0F);
        this.leftArm.addBox(0.0F, 0.0F, -1.0F, 1, 2, 2, 0);
        this.body2 = new AdvancedModelRenderer(this, 22, 0);
        this.body2.setRotationPoint(0.0F, -0.4F, 0.5F);
        this.body2.addBox(-2.0F, -2.0F, -5.0F, 4, 4, 5, 0);
        this.rightThigh = new AdvancedModelRenderer(this, 22, 9);
        this.rightThigh.setRotationPoint(-2.5F, 0.0F, 5.0F);
        this.rightThigh.addBox(-1.0F, 0.0F, -1.5F, 2, 3, 3, 0);
        this.head = new AdvancedModelRenderer(this, 22, 20);
        this.head.setRotationPoint(0.0F, 0.0F, -1.0F);
        this.head.addBox(-2.0F, -1.5F, -2.5F, 4, 3, 3, 0);
        this.setRotateAngle(head, 0.18656417346763232F, 0.0F, 0.0F);
        this.body1 = new AdvancedModelRenderer(this, 0, 0);
        this.body1.setRotationPoint(0.0F, 20.0F, 0.0F);
        this.body1.addBox(-2.5F, -3.0F, 0.0F, 5, 5, 6, 0);
        this.rightFoot = new AdvancedModelRenderer(this, 22, 15);
        this.rightFoot.setRotationPoint(0.0F, 3.0F, 0.5F);
        this.rightFoot.addBox(-0.5F, 0.0F, -3.5F, 1, 1, 4, 0);
        this.tail1 = new AdvancedModelRenderer(this, 0, 11);
        this.tail1.setRotationPoint(0.0F, 0.0F, 6.0F);
        this.tail1.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 8, 0);
        this.rightHand = new AdvancedModelRenderer(this, 32, 13);
        this.rightHand.setRotationPoint(-0.4F, 2.0F, -0.3F);
        this.rightHand.addBox(-0.5F, 0.0F, -1.5F, 1, 1, 2, 0);
        this.leftEar = new AdvancedModelRenderer(this, 33, 20);
        this.leftEar.mirror = true;
        this.leftEar.setRotationPoint(1.5F, -0.5F, 0.0F);
        this.leftEar.addBox(0.0F, -2.0F, 0.0F, 2, 2, 0, 0);
        this.setRotateAngle(leftEar, 0.0F, -0.7853981633974483F, 0.0F);
        this.rightEar = new AdvancedModelRenderer(this, 33, 20);
        this.rightEar.setRotationPoint(-1.5F, -0.5F, 0.0F);
        this.rightEar.addBox(-2.0F, -2.0F, 0.0F, 2, 2, 0, 0);
        this.setRotateAngle(rightEar, 0.0F, 0.7853981633974483F, 0.0F);
        this.rightArm = new AdvancedModelRenderer(this, 32, 9);
        this.rightArm.setRotationPoint(-2.0F, 1.5F, -3.0F);
        this.rightArm.addBox(-1.0F, 0.0F, -1.0F, 1, 2, 2, 0);
        this.leftThigh = new AdvancedModelRenderer(this, 22, 9);
        this.leftThigh.mirror = true;
        this.leftThigh.setRotationPoint(2.5F, 0.0F, 5.0F);
        this.leftThigh.addBox(-1.0F, 0.0F, -1.5F, 2, 3, 3, 0);
        this.snout = new AdvancedModelRenderer(this, 22, 26);
        this.snout.setRotationPoint(0.0F, 0.5F, -2.5F);
        this.snout.addBox(-1.5F, -1.0F, -2.0F, 3, 2, 2, 0);
        this.leftHand = new AdvancedModelRenderer(this, 32, 13);
        this.leftHand.mirror = true;
        this.leftHand.setRotationPoint(0.4F, 2.0F, -0.3F);
        this.leftHand.addBox(-0.5F, 0.0F, -1.5F, 1, 1, 2, 0);
        this.body2.addChild(this.neck);
        this.snout.addChild(this.nose);
        this.head.addChild(this.rightEye);
        this.leftThigh.addChild(this.leftFoot);
        this.snout.addChild(this.wisker1);
        this.snout.addChild(this.wisker2);
        this.tail1.addChild(this.tail2);
        this.head.addChild(this.leftEye);
        this.body2.addChild(this.leftArm);
        this.body1.addChild(this.body2);
        this.body1.addChild(this.rightThigh);
        this.neck.addChild(this.head);
        this.rightThigh.addChild(this.rightFoot);
        this.body1.addChild(this.tail1);
        this.rightArm.addChild(this.rightHand);
        this.head.addChild(this.leftEar);
        this.head.addChild(this.rightEar);
        this.body2.addChild(this.rightArm);
        this.body1.addChild(this.leftThigh);
        this.head.addChild(this.snout);
        this.leftArm.addChild(this.leftHand);
        this.updateDefaultPose();
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void animate(EntityRatKing rat, float f, float f1, float f2, float f3, float f4) {
        this.resetToDefaultPose();
        float speedWalk = 2F;
        float degreeWalk = 0.3F;
        float speedRun = 2F;
        float degreeRun = 0.4F;
        float speedIdle = 0.75F;
        float degreeIdle = 0.15F;
        boolean running = rat.isSprinting();
        float maxTailRotation = (float) Math.toRadians(15);
        float f12 = (float) Math.toRadians(-15) + f1;
        if (f12 > maxTailRotation) {
            f12 = maxTailRotation;
        }
        if (f12 < (float) Math.toRadians(-15)) {
            f12 = (float) Math.toRadians(-15);
        }
        this.tail1.rotateAngleX += f12;
        this.tail2.rotateAngleX -= f12 / 2F;
        float ulating0 = 0.9F + (float) Math.sin(f2 * 0.75F) * 0.1F;
        if (rat.deathTime > 0) {
            int deathTime = Math.min(Math.max(0, rat.deathTime - this.index * 5), 5);

            this.progressRotation(this.leftThigh, deathTime, (float) Math.toRadians(20.0D), 0.0F, (float) Math.toRadians(-60.0D), 5.0F);
            this.progressRotation(this.rightThigh, deathTime, (float) Math.toRadians(20.0D), 0.0F, (float) Math.toRadians(60.0D), 5.0F);
            this.progressRotation(this.leftFoot, deathTime, (float) Math.toRadians(20.0D), 0.0F, 0.0F, 5.0F);
            this.progressRotation(this.rightFoot, deathTime, (float) Math.toRadians(20.0D), 0.0F, 0.0F, 5.0F);
            this.progressRotation(this.leftArm, deathTime, (float) Math.toRadians(20.0D), 0.0F, (float) Math.toRadians(-60.0D), 5.0F);
            this.progressRotation(this.rightArm, deathTime, (float) Math.toRadians(20.0D), 0.0F, (float) Math.toRadians(60.0D), 5.0F);
            this.progressRotation(this.tail1, deathTime, (float) Math.toRadians(5.0D), 0.0F, 0.0F, 5.0F);
            this.progressRotation(this.tail2, deathTime, (float) Math.toRadians(5.0D), 0.0F, 0.0F, 5.0F);
        }
        this.swing(this.wisker2, speedIdle, degreeIdle, false, 0, 0, f2, 1);
        this.swing(this.wisker1, speedIdle, degreeIdle, true, 0, 0, f2, 1);
        this.flap(this.wisker2, speedIdle, degreeIdle, false, 1, 0, f2, 1);
        this.flap(this.wisker1, speedIdle, degreeIdle, false, 1, 0, f2, 1);
        this.walk(this.wisker2, speedIdle, degreeIdle, false, 2, 0, f2, 1);
        this.walk(this.wisker1, speedIdle, degreeIdle, false, 2, 0, f2, 1);
        this.nose.setScale(ulating0, ulating0, ulating0);
        if (running) {
            this.bob(this.body1, speedRun, degreeRun * 5F, false, f, f1);
            this.walk(this.body1, speedRun, degreeRun, false, 0, 0, f, f1);
            this.walk(this.body2, speedRun, degreeRun * 0.5F, false, 1, -0.1F, f, f1);
            this.walk(this.neck, speedRun, degreeRun * 0.5F, false, 2, 0, f, f1);
            // this.walk(this.tail1, speedRun, degreeRun, false, -1, 0, f, f1);
            // this.walk(this.tail2, speedRun, degreeRun * 0.5F, false, -2, 0, f, f1);
            this.walk(this.leftThigh, speedRun, degreeRun * 2F, true, 0, 0, f, f1);
            this.walk(this.rightThigh, speedRun, degreeRun * 2F, true, 0, 0, f, f1);
            this.walk(this.rightFoot, speedRun, degreeRun * 2F, true, 3, -0.1F, f, f1);
            this.walk(this.leftFoot, speedRun, degreeRun * 2F, true, 3, -0.1F, f, f1);
            this.walk(this.leftArm, speedRun, degreeRun * 2F, true, 2, 0, f, f1);
            this.walk(this.rightArm, speedRun, degreeRun * 2F, true, 2, 0, f, f1);
            this.walk(this.rightHand, speedRun, degreeRun * 2F, true, 5, -0.1F, f, f1);
            this.walk(this.leftHand, speedRun, degreeRun * 2F, true, 5, -0.1F, f, f1);

        } else {
            this.walk(this.body1, speedWalk, degreeWalk * 0.25F, false, 0, 0, f, f1);
            this.walk(this.body2, speedWalk, degreeWalk * 0.25F, false, 1, 0.1F, f, f1);
            this.walk(this.rightThigh, speedWalk, degreeWalk * 4F, false, 1, 0, f, f1);
            this.walk(this.rightFoot, speedWalk, degreeWalk * 2F, false, 3.5F, -0.1F, f, f1);
            this.walk(this.leftThigh, speedWalk, degreeWalk * 4F, true, 1, 0, f, f1);
            this.walk(this.leftFoot, speedWalk, degreeWalk * 2F, true, 3.5F, 0.1F, f, f1);
            this.walk(this.rightArm, speedWalk, degreeWalk * 4F, true, 1, 0, f, f1);
            this.walk(this.rightHand, speedWalk, degreeWalk * 2F, true, 3F, 0.1F, f, f1);
            this.walk(this.leftArm, speedWalk, degreeWalk * 4F, false, 1, 0, f, f1);
            this.walk(this.leftHand, speedWalk, degreeWalk * 2F, false, 3F, -0.1F, f, f1);
            this.walk(this.neck, speedWalk, degreeWalk * 0.25F, false, 2, 0, f, f1);

        }
    }

    public void setRotateAngle(AdvancedModelRenderer box, float x, float y, float z) {
        box.rotateAngleX = x;
        box.rotateAngleY = y;
        box.rotateAngleZ = z;
    }

    public void progressRotation(AdvancedModelRenderer model, float progress, float rotX, float rotY, float rotZ, float divisor) {
        model.rotateAngleX += progress * (rotX - model.defaultRotationX) / divisor;
        model.rotateAngleY += progress * (rotY - model.defaultRotationY) / divisor;
        model.rotateAngleZ += progress * (rotZ - model.defaultRotationZ) / divisor;
    }
}
