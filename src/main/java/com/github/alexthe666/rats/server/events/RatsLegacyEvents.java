package com.github.alexthe666.rats.server.events;

import com.github.alexthe666.rats.server.blocks.RatsBlockRegistry;
import com.github.alexthe666.rats.server.items.ItemRatlantisGear;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.BlockSapling;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Rats 1.20 behaviour hooks added by Rats Legacy (Ratlantis armor set bonus, ectoplasm on saplings). */
public class RatsLegacyEvents {

    /** Ratlantis armor: every piece worn adds a spectral-rat counter hit (0.75 magic dmg) + knockback to close attackers. */
    @SubscribeEvent
    public void onAttacked(LivingAttackEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        int protectors = ItemRatlantisGear.protectorCount(victim);
        if (protectors <= 0 || victim.world.isRemote) return;
        Entity src = event.getSource().getTrueSource();
        if (src != null && src != victim && src.getDistance(victim) < 4.0D) {
            src.attackEntityFrom(DamageSource.MAGIC, 0.75F * protectors);
            double strength = 0.15D * protectors;
            Vec3d push = new Vec3d(victim.posX - src.posX, 0.0D, victim.posZ - src.posZ).normalize().scale(strength);
            src.motionX = src.motionX / 2.0D - push.x;
            src.motionY = src.onGround ? Math.min(0.4D, src.motionY / 2.0D + strength) : src.motionY;
            src.motionZ = src.motionZ / 2.0D - push.z;
            src.velocityChanged = true;
        }
    }

    /** Ghost Pirat Ectoplasm "turns saplings incorporeal": right-click any sapling to make a Ghost Pirat sapling. */
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        if (stack.getItem() == RatsItemRegistry.GHOST_PIRAT_ECTOPLASM && world.getBlockState(pos).getBlock() instanceof BlockSapling) {
            if (!world.isRemote) {
                world.setBlockState(pos, RatsBlockRegistry.PIRAT_SAPLING.getDefaultState());
                if (!event.getEntityPlayer().isCreative()) stack.shrink(1);
                world.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 1.0F, 1.5F);
            } else {
                for (int i = 0; i < 12; i++) {
                    world.spawnParticle(EnumParticleTypes.SPELL_MOB, pos.getX() + world.rand.nextDouble(), pos.getY() + world.rand.nextDouble(), pos.getZ() + world.rand.nextDouble(), 0.2D, 0.9D, 0.4D);
                }
            }
            event.setCanceled(true);
            event.setCancellationResult(net.minecraft.util.EnumActionResult.SUCCESS);
        }
    }
}
