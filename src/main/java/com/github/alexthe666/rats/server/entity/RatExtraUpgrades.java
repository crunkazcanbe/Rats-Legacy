package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

import java.util.List;

/** Server-side behaviour of the Rats 1.20 upgrades added in Rats Legacy pass #7: bow, crossbow, gardener, bottler, pickpocket. */
final class RatExtraUpgrades {
    private RatExtraUpgrades() {
    }

    static void tick(EntityRat rat) {
        World world = rat.world;
        EntityLivingBase target = rat.getAttackTarget();
        boolean bow = rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_BOW), crossbow = rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_CROSSBOW);
        if ((bow || crossbow) && target != null && target.isEntityAlive() && rat.ticksExisted % (crossbow ? 45 : 25) == 0
                && rat.getDistance(target) < 16 && rat.canEntityBeSeen(target)) {
            EntityTippedArrow arrow = new EntityTippedArrow(world, rat);
            double dx = target.posX - rat.posX, dz = target.posZ - rat.posZ;
            double dy = target.getEntityBoundingBox().minY + target.height / 3.0F - arrow.posY;
            arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2D, dz, crossbow ? 2.6F : 1.6F, 2.0F);
            arrow.setDamage(crossbow ? 5.0D : 2.5D);
            arrow.pickupStatus = net.minecraft.entity.projectile.EntityArrow.PickupStatus.DISALLOWED;
            rat.playSound(crossbow ? SoundEvents.ENTITY_ARROW_SHOOT : SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (rat.getRNG().nextFloat() * 0.4F + 0.8F));
            world.spawnEntity(arrow);
        }
        if (rat.getCommand() != RatCommand.HARVEST || target != null || rat.ticksExisted % 10 != 0) return;
        if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_GARDENER) && rat.getHeldItemMainhand().isEmpty()) gardener(rat);
        if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_BOTTLER) && rat.getHeldItemMainhand().getItem() == Items.GLASS_BOTTLE) bottler(rat);
        if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_PICKPOCKET) && rat.getHeldItemMainhand().isEmpty()) pickpocket(rat);
    }

    private static BlockPos nearest(EntityRat rat, int r, java.util.function.Predicate<BlockPos> test) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.getAllInBoxMutable(rat.getPosition().add(-r, -2, -r), rat.getPosition().add(r, 2, r))) {
            if (test.test(p)) {
                double d = rat.getDistanceSqToCenter(p);
                if (d < bd) {
                    bd = d;
                    best = p.toImmutable();
                }
            }
        }
        return best;
    }

    /** Breaks nearby tall grass and flowers; the rat then picks the drops up like any harvest. */
    private static void gardener(EntityRat rat) {
        World w = rat.world;
        BlockPos p = nearest(rat, 8, q -> {
            Block b = w.getBlockState(q).getBlock();
            return b instanceof BlockTallGrass || b instanceof BlockFlower || b instanceof BlockDoublePlant;
        });
        if (p == null) return;
        if (rat.getDistanceSqToCenter(p) < 3.0D) {
            w.destroyBlock(p, true);
        } else {
            rat.getNavigator().tryMoveToXYZ(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, 1.0D);
        }
    }

    /** Fills the held glass bottle(s) at the nearest water. */
    private static void bottler(EntityRat rat) {
        World w = rat.world;
        BlockPos p = nearest(rat, 8, q -> w.getBlockState(q).getMaterial() == Material.WATER);
        if (p == null) return;
        if (rat.getDistanceSqToCenter(p) < 4.0D) {
            ItemStack held = rat.getHeldItemMainhand();
            ItemStack water = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM, held.getCount()), PotionTypes.WATER);
            rat.setHeldItem(EnumHand.MAIN_HAND, water);
            rat.playSound(SoundEvents.ITEM_BOTTLE_FILL, 1.0F, 1.0F);
        } else {
            rat.getNavigator().tryMoveToXYZ(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, 1.0D);
        }
    }

    /** Steals one random trade result from a nearby villager; sometimes the village golems notice. */
    private static void pickpocket(EntityRat rat) {
        if (rat.ticksExisted % 40 != 0) return;
        World w = rat.world;
        List<EntityVillager> vs = w.getEntitiesWithinAABB(EntityVillager.class, new AxisAlignedBB(rat.getPosition()).grow(10));
        if (vs.isEmpty()) return;
        EntityVillager v = vs.get(0);
        if (rat.getDistance(v) > 2.0F) {
            rat.getNavigator().tryMoveToEntityLiving(v, 1.2D);
            return;
        }
        if (rat.getRNG().nextInt(3) != 0) return;
        EntityPlayer owner = rat.getOwner() instanceof EntityPlayer ? (EntityPlayer) rat.getOwner() : null;
        MerchantRecipeList list = v.getRecipes(owner);
        if (list == null || list.isEmpty()) return;
        MerchantRecipe r = list.get(rat.getRNG().nextInt(list.size()));
        rat.setHeldItem(EnumHand.MAIN_HAND, r.getItemToSell().copy());
        rat.playSound(SoundEvents.ENTITY_ITEM_PICKUP, 1.0F, 1.2F);
        v.playSound(SoundEvents.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
        if (rat.getRNG().nextInt(4) == 0) {
            for (EntityIronGolem g : w.getEntitiesWithinAABB(EntityIronGolem.class, new AxisAlignedBB(rat.getPosition()).grow(24))) {
                g.setAttackTarget(rat);
            }
        }
    }
}
