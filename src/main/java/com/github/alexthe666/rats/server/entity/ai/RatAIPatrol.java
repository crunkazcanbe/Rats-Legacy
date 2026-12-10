package com.github.alexthe666.rats.server.entity.ai;

import com.github.alexthe666.rats.server.entity.EntityRat;
import com.github.alexthe666.rats.server.entity.RatCommand;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.BlockPos;

/** Rats 1.20 PATROL command: walk the Patrol Staff route node by node (looping), fighting monsters on the way. */
public class RatAIPatrol extends EntityAIBase {
    private final EntityRat rat;
    private int index;
    private int stuck;

    public RatAIPatrol(EntityRat rat) {
        this.rat = rat;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return rat.isTamed() && rat.getCommand() == RatCommand.PATROL && !rat.patrolNodes.isEmpty() && rat.getAttackTarget() == null && rat.canMove() && !rat.isRiding();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return shouldExecute();
    }

    @Override
    public void updateTask() {
        if (index >= rat.patrolNodes.size()) index = 0;
        BlockPos node = rat.patrolNodes.get(index);
        double d = rat.getDistanceSqToCenter(node.up());
        if (d < 2.5D || ++stuck > 400) {
            index = (index + 1) % rat.patrolNodes.size();
            stuck = 0;
            return;
        }
        if (rat.getNavigator().noPath() || rat.ticksExisted % 20 == 0) {
            rat.getNavigator().tryMoveToXYZ(node.getX() + 0.5D, node.getY() + 1, node.getZ() + 0.5D, 1.0D);
        }
    }
}
