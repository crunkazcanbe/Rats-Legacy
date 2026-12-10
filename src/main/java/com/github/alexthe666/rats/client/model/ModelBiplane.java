package com.github.alexthe666.rats.client.model;

import net.ilexiconn.llibrary.client.model.tools.AdvancedModelBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.minecraft.entity.Entity;

/** Biplane (Rats 1.20 BiplaneModel by AlexModGuy/GizmoTheMoonPig, LGPL-3.0), geometry converted 1:1. */
public class ModelBiplane extends AdvancedModelBase {
    public AdvancedModelRenderer body1;
    public AdvancedModelRenderer body2;
    public AdvancedModelRenderer cabin;
    public AdvancedModelRenderer wings2;
    public AdvancedModelRenderer wings3;
    public AdvancedModelRenderer propellerBase;
    public AdvancedModelRenderer legLeft;
    public AdvancedModelRenderer legRight;
    public AdvancedModelRenderer wheelsCenterThing;
    public AdvancedModelRenderer body3;
    public AdvancedModelRenderer fin1;
    public AdvancedModelRenderer fin2;
    public AdvancedModelRenderer backThing;
    public AdvancedModelRenderer wings1;
    public AdvancedModelRenderer wing1StrutsLeft;
    public AdvancedModelRenderer wing1StrutsRight;
    public AdvancedModelRenderer gun1;
    public AdvancedModelRenderer gun2;
    public AdvancedModelRenderer wing2StrutsLeft;
    public AdvancedModelRenderer wing2StrutsRight;
    public AdvancedModelRenderer propellerNode;
    public AdvancedModelRenderer propeller;
    public AdvancedModelRenderer wheel1;
    public AdvancedModelRenderer wheel2;
    public ModelBiplane() {
            this.textureWidth = 256;
            this.textureHeight = 256;
            this.wheelsCenterThing = new AdvancedModelRenderer(this, 133, 0);
            this.wheelsCenterThing.setRotationPoint(0.0F, 14.0F, 0.0F);
            this.wheelsCenterThing.addBox(-15.0F, 0.0F, -2.0F, 30, 2, 7, 0.0F);
            this.propellerNode = new AdvancedModelRenderer(this, 0, 0);
            this.propellerNode.setRotationPoint(0.0F, 0.0F, -5.0F);
            this.propellerNode.addBox(-1.0F, -1.0F, -2.0F, 2, 2, 2, 0.0F);
            this.cabin = new AdvancedModelRenderer(this, 0, 4);
            this.cabin.setRotationPoint(0.0F, -3.0F, 0.0F);
            this.cabin.addBox(-2.5F, -2.5F, -2.0F, 5, 5, 5, 0.0F);
            this.backThing = new AdvancedModelRenderer(this, 221, 0);
            this.backThing.setRotationPoint(0.0F, 4.0F, 14.0F);
            this.backThing.addBox(0.0F, 0.0F, -5.0F, 2, 2, 7, 0.0F);
            this.setRotateAngle(this.backThing, 2.321986036853256F, 0.0F, 0.0F);
            this.wings1 = new AdvancedModelRenderer(this, 0, 78);
            this.wings1.setRotationPoint(0.0F, 6.0F, -3.0F);
            this.wings1.addBox(-45.0F, 0.0F, 0.0F, 90, 1, 20, 0.0F);
            this.gun2 = new AdvancedModelRenderer(this, 200, 23);
            this.gun2.setRotationPoint(-9.0F, -1.5F, 8.0F);
            this.gun2.addBox(-1.5F, -1.5F, -15.0F, 3, 3, 15, 0.0F);
            this.fin1 = new AdvancedModelRenderer(this, 134, 9);
            this.fin1.setRotationPoint(0.0F, 2.0F, 12.0F);
            this.fin1.addBox(-11.0F, 0.0F, 0.0F, 22, 1, 14, 0.0F);
            this.wheel1 = new AdvancedModelRenderer(this, 0, 36);
            this.wheel1.setRotationPoint(15.0F, 1.0F, 0.0F);
            this.wheel1.addBox(0.0F, -4.0F, -4.0F, 2, 8, 8, 0.0F);
            this.legLeft = new AdvancedModelRenderer(this, 113, 0);
            this.legLeft.setRotationPoint(5.0F, 5.0F, 0.0F);
            this.legLeft.addBox(-1.0F, 0.0F, -1.5F, 2, 12, 3, 0.0F);
            this.setRotateAngle(this.legLeft, 0.0F, 0.0F, -0.6108652381980153F);
            this.propeller = new AdvancedModelRenderer(this, 0, 232);
            this.propeller.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.propeller.addBox(-10.0F, -10.0F, -1.0F, 20, 20, 0, 0.0F);
            this.wheel2 = new AdvancedModelRenderer(this, 0, 36);
            this.wheel2.setRotationPoint(-15.0F, 1.0F, 0.0F);
            this.wheel2.addBox(-2.0F, -4.0F, -4.0F, 2, 8, 8, 0.0F);
            this.fin2 = new AdvancedModelRenderer(this, 224, 11);
            this.fin2.setRotationPoint(-0.5F, 1.0F, 15.0F);
            this.fin2.addBox(0.0F, -11.0F, 0.0F, 1, 12, 12, 0.0F);
            this.wing1StrutsLeft = new AdvancedModelRenderer(this, 0, 200);
            this.wing1StrutsLeft.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.wing1StrutsLeft.addBox(11.0F, -17.0F, 2.5F, 25, 17, 15, 0.0F);
            this.wing2StrutsLeft = new AdvancedModelRenderer(this, 0, 100);
            this.wing2StrutsLeft.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.wing2StrutsLeft.addBox(11.0F, -17.0F, 2.5F, 25, 17, 15, 0.0F);
            this.wing2StrutsRight = new AdvancedModelRenderer(this, 0, 100);
            this.wing2StrutsRight.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.wing2StrutsRight.addBox(-36.0F, -17.0F, 2.5F, 25, 17, 15, 0.0F);
            this.body2 = new AdvancedModelRenderer(this, 72, 0);
            this.body2.setRotationPoint(0.0F, 1.0F, 19.0F);
            this.body2.addBox(-5.0F, -4.5F, 0.0F, 10, 9, 21, 0.0F);
            this.gun1 = new AdvancedModelRenderer(this, 200, 23);
            this.gun1.setRotationPoint(9.0F, -1.5F, 8.0F);
            this.gun1.addBox(-1.5F, -1.5F, -15.0F, 3, 3, 15, 0.0F);
            this.body1 = new AdvancedModelRenderer(this, 0, 0);
            this.body1.setRotationPoint(0.0F, 4.0F, -6.0F);
            this.body1.addBox(-5.5F, -5.5F, -6.0F, 11, 11, 25, 0.0F);
            this.legRight = new AdvancedModelRenderer(this, 123, 0);
            this.legRight.setRotationPoint(-5.0F, 5.0F, 0.0F);
            this.legRight.addBox(-1.0F, 0.0F, -1.5F, 2, 12, 3, 0.0F);
            this.setRotateAngle(this.legRight, 0.0F, 0.0F, 0.6108652381980153F);
            this.wings2 = new AdvancedModelRenderer(this, 0, 36);
            this.wings2.setRotationPoint(0.0F, -15.0F, -3.0F);
            this.wings2.addBox(-45.0F, 0.0F, 0.0F, 90, 1, 20, 0.0F);
            this.wings3 = new AdvancedModelRenderer(this, 0, 57);
            this.wings3.setRotationPoint(0.0F, -33.0F, -3.0F);
            this.wings3.addBox(-45.0F, 0.0F, 0.0F, 90, 1, 20, 0.0F);
            this.propellerBase = new AdvancedModelRenderer(this, 47, 0);
            this.propellerBase.setRotationPoint(0.0F, 0.0F, -7.0F);
            this.propellerBase.addBox(-6.5F, -6.5F, -5.0F, 13, 13, 8, 0.0F);
            this.body3 = new AdvancedModelRenderer(this, 192, 0);
            this.body3.setRotationPoint(0.0F, 0.5F, 21.0F);
            this.body3.addBox(-3.5F, -4.0F, 0.0F, 7, 8, 15, 0.0F);
            this.wing1StrutsRight = new AdvancedModelRenderer(this, 0, 200);
            this.wing1StrutsRight.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.wing1StrutsRight.addBox(-36.0F, -17.0F, 2.5F, 25, 17, 15, 0.0F);
            this.body1.addChild(this.wheelsCenterThing);
            this.propellerBase.addChild(this.propellerNode);
            this.body1.addChild(this.cabin);
            this.body3.addChild(this.backThing);
            this.cabin.addChild(this.wings1);
            this.wings1.addChild(this.gun2);
            this.body3.addChild(this.fin1);
            this.wheelsCenterThing.addChild(this.wheel1);
            this.body1.addChild(this.legLeft);
            this.propellerNode.addChild(this.propeller);
            this.wheelsCenterThing.addChild(this.wheel2);
            this.body3.addChild(this.fin2);
            this.wings1.addChild(this.wing1StrutsLeft);
            this.wings2.addChild(this.wing2StrutsLeft);
            this.wings2.addChild(this.wing2StrutsRight);
            this.body1.addChild(this.body2);
            this.wings1.addChild(this.gun1);
            this.body1.addChild(this.legRight);
            this.body1.addChild(this.wings2);
            this.body1.addChild(this.wings3);
            this.body1.addChild(this.propellerBase);
            this.body2.addChild(this.body3);
            this.wings1.addChild(this.wing1StrutsRight);
            this.updateDefaultPose();
    }
    public void setRotateAngle(AdvancedModelRenderer r, float x, float y, float z) { r.rotateAngleX = x; r.rotateAngleY = y; r.rotateAngleZ = z; }
    public float roll, pitch;

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        this.resetToDefaultPose();
        if (!entity.onGround) {
            this.body1.rotateAngleZ += roll;
            this.body1.rotateAngleX = pitch;
            this.propeller.rotateAngleZ = f2 * 1.5F;
        }
        this.body1.render(f5);
    }
}
