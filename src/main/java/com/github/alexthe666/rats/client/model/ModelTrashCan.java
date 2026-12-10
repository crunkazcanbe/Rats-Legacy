package com.github.alexthe666.rats.client.model;

import net.ilexiconn.llibrary.client.model.tools.AdvancedModelBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;

/** Trash can (Rats 1.20 TrashCanModel by AlexModGuy/GizmoTheMoonPig, LGPL-3.0). */
public class ModelTrashCan extends AdvancedModelBase {
    public AdvancedModelRenderer can, lid, trash, handle1, handle2, handle3;

    public ModelTrashCan() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.lid = new AdvancedModelRenderer(this, 0, 32);
        this.lid.setRotationPoint(0.0F, 6.0F, 7.0F);
        this.lid.addBox(-8.0F, -2.0F, -15.0F, 16, 2, 16, -0.01F);
        this.handle1 = new AdvancedModelRenderer(this, 0, 0);
        this.handle1.setRotationPoint(0.0F, -4.0F, -7.0F);
        this.handle1.addBox(-2.0F, -0.5F, -0.5F, 4, 1, 1, 0.0F);
        this.handle3 = new AdvancedModelRenderer(this, 0, 4);
        this.handle3.setRotationPoint(2.0F, 0.0F, 0.0F);
        this.handle3.addBox(-1.0F, 0.5F, -0.5F, 1, 2, 1, 0.0F);
        this.can = new AdvancedModelRenderer(this, 0, 0);
        this.can.setRotationPoint(0.0F, 24.0F, 0.0F);
        this.can.addBox(-7.0F, -18.0F, -7.0F, 14, 18, 14, 0.0F);
        this.trash = new AdvancedModelRenderer(this, 0, 50);
        this.trash.setRotationPoint(0.0F, 24.0F, 0.0F);
        this.trash.addBox(-7.0F, 0.0F, -7.0F, 14, 0, 14, 0.0F);
        this.handle2 = new AdvancedModelRenderer(this, 0, 4);
        this.handle2.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.handle2.addBox(-2.0F, 0.5F, -0.5F, 1, 2, 1, 0.0F);
        this.lid.addChild(this.handle1);
        this.handle1.addChild(this.handle3);
        this.handle1.addChild(this.handle2);
        this.updateDefaultPose();
    }

    public void render(int level, float lidProgress, float scale) {
        this.resetToDefaultPose();
        this.trash.showModel = level > 0;
        this.trash.rotationPointY = 24 - 2.5F * level;
        this.lid.rotateAngleX += (float) Math.toRadians(-70D * (lidProgress / 20F));
        this.can.render(scale);
        this.lid.render(scale);
        this.trash.render(scale);
    }
}
