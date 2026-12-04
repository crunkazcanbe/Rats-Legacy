package com.github.alexthe666.rats.client.model;

import com.github.alexthe666.rats.server.entity.tile.TileEntityRatCageWheel;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;

/** Rat wheel cage decoration, ported from Rats 1.20 RatWheelModel (AlexModGuy/GizmoTheMoonPig, LGPL-3.0). */
public class ModelRatWheel extends AdvancedModelBase {
    public final AdvancedModelRenderer axle;
    public final AdvancedModelRenderer groundBaseL;
    public final AdvancedModelRenderer groundBaseR;
    public final AdvancedModelRenderer wheel1;
    public final AdvancedModelRenderer wheel2;

    public ModelRatWheel() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.wheel2 = new AdvancedModelRenderer(this, 0, 24);
        this.wheel2.setRotationPoint(0.0F, 4.5F, -5.0F);
        this.wheel2.addBox(-5.5F, 0.0F, -7.0F, 11, 10, 14, 0.0F);
        this.wheel2.rotateAngleX = 1.5707964F;
        this.groundBaseL = new AdvancedModelRenderer(this, 0, 0);
        this.groundBaseL.mirror = true;
        this.groundBaseL.setRotationPoint(0.0F, 20.5F, 0.0F);
        this.groundBaseL.addBox(6.5F, -5.5F, -1.5F, 1, 8, 3, 0.0F);
        this.wheel1 = new AdvancedModelRenderer(this, 0, 0);
        this.wheel1.setRotationPoint(0.0F, -4.5F, 0.0F);
        this.wheel1.addBox(-5.5F, 0.0F, -7.0F, 11, 10, 14, 0.0F);
        this.axle = new AdvancedModelRenderer(this, 0, 50);
        this.axle.setRotationPoint(0.0F, 15.0F, 0.0F);
        this.axle.addBox(-8.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.groundBaseR = new AdvancedModelRenderer(this, 0, 0);
        this.groundBaseR.setRotationPoint(0.0F, 20.5F, 0.0F);
        this.groundBaseR.addBox(-7.5F, -5.5F, -1.5F, 1, 8, 3, 0.0F);
        this.wheel1.addChild(this.wheel2);
        this.axle.addChild(this.wheel1);
        this.updateDefaultPose();
    }

    public void render(TileEntityRatCageWheel wheel, float partialTicks, float scale) {
        this.resetToDefaultPose();
        if (wheel != null) {
            float rot = wheel.useTicks == 0 ? 0 : wheel.useTicks + partialTicks;
            this.axle.rotateAngleX = (float) Math.toRadians(rot) * (wheel.rotationSpeed * 20.0F);
        }
        this.wheel1.setScale(0.9F, 0.9F, 0.9F);
        this.wheel1.setShouldScaleChildren(true);
        this.axle.render(scale);
        this.groundBaseL.render(scale);
        this.groundBaseR.render(scale);
    }
}
