package com.github.alexthe666.rats.server.entity.ai;

import com.github.alexthe666.rats.server.blocks.RatsBlockRegistry;
import com.github.alexthe666.rats.server.entity.EntityRat;
import com.github.alexthe666.rats.server.entity.RatCommand;
import com.github.alexthe666.rats.server.entity.RatUtils;
import com.github.alexthe666.rats.server.entity.tile.TileEntityRatQuarry;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Rats 1.20 RatQuarryGoal: a rat with the Quarry upgrade, Harvest command and a Rat Quarry as its deposit block digs out
 * the 5x5 column under the quarry top-down, carries each drop back up the platform staircase into the quarry.
 * Liquids in the pit are capped with cobblestone first (1.20 used sponge/water).
 */
public class RatAIHarvestQuarry extends EntityAIBase {
    private final EntityRat rat;
    private BlockPos target;
    private int breakingTime;
    private int prevProgress = -1;

    public RatAIHarvestQuarry(EntityRat rat) {
        this.rat = rat;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.rat.canMove() || !this.rat.isTamed() || this.rat.getCommand() != RatCommand.HARVEST || this.rat.isInCage()
                || !this.rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_QUARRY) || !this.rat.getHeldItem(EnumHand.MAIN_HAND).isEmpty()
                || this.rat.depositPos == null || this.rat.world.getBlockState(this.rat.depositPos).getBlock() != RatsBlockRegistry.RAT_QUARRY) {
            return false;
        }
        this.target = this.findTarget();
        return this.target != null;
    }

    /** Highest minable block (or liquid) in the pit. */
    private BlockPos findTarget() {
        World w = this.rat.world;
        BlockPos q = this.rat.depositPos;
        int r = TileEntityRatQuarry.RADIUS;
        for (int y = q.getY() - 1; y > 0; y--) {
            for (BlockPos p : BlockPos.getAllInBox(new BlockPos(q.getX() - r, y, q.getZ() - r), new BlockPos(q.getX() + r, y, q.getZ() + r))) {
                IBlockState s = w.getBlockState(p);
                if (w.isAirBlock(p) || TileEntityRatQuarry.isIgnored(s)) continue;
                if (s.getMaterial().isLiquid()) return p;
                if (s.getBlockHardness(w, p) >= 0 && RatUtils.canRatBreakBlock(w, p, this.rat)) return p;
            }
        }
        return null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.target != null && !this.rat.world.isAirBlock(this.target) && this.rat.getHeldItem(EnumHand.MAIN_HAND).isEmpty()
                && this.rat.getCommand() == RatCommand.HARVEST && this.rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_QUARRY);
    }

    @Override
    public void resetTask() {
        this.rat.crafting = false;
        this.breakingTime = 0;
        if (this.target != null) this.rat.world.sendBlockBreakProgress(this.rat.getEntityId(), this.target, -1);
        this.target = null;
    }

    private BlockPos standPos() {
        for (EnumFacing f : new EnumFacing[]{EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST, EnumFacing.DOWN}) {
            if (this.rat.world.isAirBlock(this.target.offset(f))) return this.target.offset(f);
        }
        return this.target;
    }

    @Override
    public void updateTask() {
        if (this.target == null) return;
        World w = this.rat.world;
        IBlockState s = w.getBlockState(this.target);
        BlockPos stand = this.standPos();
        double d = this.rat.getDistanceSq(this.target.getX() + 0.5D, this.target.getY() + 0.5D, this.target.getZ() + 0.5D);
        if (d > 4.0D) {
            this.rat.getNavigator().tryMoveToXYZ(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, 1.0D);
            return;
        }
        this.rat.getNavigator().clearPath();
        this.rat.getLookHelper().setLookPosition(this.target.getX() + 0.5D, this.target.getY() + 0.5D, this.target.getZ() + 0.5D, 30, 30);
        if (s.getMaterial().isLiquid()) {
            w.setBlockState(this.target, Blocks.COBBLESTONE.getDefaultState());
            this.rat.playSound(SoundEvents.BLOCK_STONE_PLACE, 1.0F, 1.0F);
            return;
        }
        w.setEntityState(this.rat, (byte) 85);
        this.rat.crafting = true;
        SoundType sound = s.getBlock().getSoundType(s, w, this.target, this.rat);
        int hardness = Math.max(5, (int) (s.getBlockHardness(w, this.target) * 10));
        this.breakingTime++;
        if (this.breakingTime % 5 == 0) this.rat.playSound(sound.getHitSound(), sound.getVolume() + 1, sound.getPitch());
        int prog = (int) ((float) this.breakingTime / hardness * 10.0F);
        if (prog != this.prevProgress) {
            w.sendBlockBreakProgress(this.rat.getEntityId(), this.target, prog);
            this.prevProgress = prog;
        }
        if (this.breakingTime >= hardness) {
            w.setEntityState(this.rat, (byte) 86);
            this.rat.playSound(sound.getBreakSound(), sound.getVolume(), sound.getPitch());
            NonNullList<ItemStack> drops = NonNullList.create();
            s.getBlock().getDrops(drops, w, this.target, s, 0);
            w.destroyBlock(this.target, false);
            if (!drops.isEmpty()) {
                this.rat.setHeldItem(EnumHand.MAIN_HAND, drops.remove(0).copy());
                for (ItemStack extra : drops) this.rat.entityDropItem(extra, 0.0F);
                this.rat.playSound(SoundEvents.ENTITY_ITEM_PICKUP, 1, 1F);
            }
            this.breakingTime = 0;
            this.prevProgress = -1;
            this.rat.crafting = false;
            this.target = null;
        }
    }
}
