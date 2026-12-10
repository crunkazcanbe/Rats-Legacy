package com.github.alexthe666.rats.server.entity;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

/**
 * Upgrades added in Rats 1.20 (AlexModGuy / GizmoTheMoonPig, LGPL-3.0), ported to the 1.12 rat:
 * Angel, Undead, Demon, Natural Remedy, Supporter, Tick Accele-RAT-or, Time Manipu-Rat-or, Carrat.
 * DJ is client-side in RatRecordSound.
 */
public class RatLegacyUpgrades {

    /** Called every tick from EntityRat.onLivingUpdate (both sides). */
    public static void tick(EntityRat rat) {
        World world = rat.world;
        if (rat.getRespawnCountdown() > 0) {
            if (world.isRemote) {
                world.spawnParticle(EnumParticleTypes.END_ROD, rat.posX + (rat.getRNG().nextDouble() - 0.5D) * 0.5D, rat.posY + rat.getRNG().nextDouble() * 0.5D, rat.posZ + (rat.getRNG().nextDouble() - 0.5D) * 0.5D, 0, 0.02D, 0);
            } else {
                rat.setRespawnCountdown(rat.getRespawnCountdown() - 1);
            }
            return;
        }
        if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_ETHEREAL)) {
            rat.noClip = true;
            rat.setNoGravity(true);
            rat.fallDistance = 0;
        } else if (rat.noClip && !rat.isRiding()) {
            rat.noClip = false;
            rat.setNoGravity(false);
        }
        if (world.isRemote || !rat.isTamed()) {
            return;
        }
        RatExtraUpgrades.tick(rat);
        EntityRatMountBase.tickRat(rat);
        if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_REMEDY) && rat.ticksExisted % 60 == 0 && rat.getHealth() < rat.getMaxHealth()) {
            rat.heal(1.0F);
        }
        if (rat.ticksExisted % 5 == 0) {
            if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_TIME_MANIPULATOR)) {
                for (BlockPos pos : BlockPos.getAllInBox(rat.getPosition().add(-2, -1, -2), rat.getPosition().add(2, 1, 2))) {
                    accelerateTick(world, pos, rat.getRNG().nextInt(10), rat.getRNG().nextInt(2));
                }
            } else if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_TICK_ACCELERATOR)) {
                accelerateTick(world, rat.getPosition().up(), rat.getRNG().nextInt(40), rat.getRNG().nextInt(10));
                accelerateTick(world, rat.getPosition(), rat.getRNG().nextInt(40), rat.getRNG().nextInt(10));
                accelerateTick(world, rat.getPosition().down(), rat.getRNG().nextInt(40), rat.getRNG().nextInt(10));
            }
        }
        if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_SUPPORT) && rat.ticksExisted % 300 == 0 && rat.getOwner() instanceof EntityPlayer) {
            throwSupportPotion(rat, (EntityPlayer) rat.getOwner());
        }
    }

    /** Tick boost for crops and machines, same odds as Rats 1.20 RatUtils.accelerateTick. */
    public static void accelerateTick(World world, BlockPos pos, int randomTickInt, int teTickInt) {
        if (!world.isBlockLoaded(pos)) {
            return;
        }
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (randomTickInt == 0 && block.getTickRandomly()) {
            block.updateTick(world, pos, state, world.rand);
        }
        if (teTickInt == 0) {
            TileEntity te = world.getTileEntity(pos);
            if (te instanceof ITickable && !te.isInvalid()) {
                ((ITickable) te).update();
            }
        }
    }

    private static void throwSupportPotion(EntityRat rat, EntityPlayer player) {
        if (!player.isEntityAlive() || player.isCreative() || player.isSpectator() || rat.getDistance(player) > 16) {
            return;
        }
        PotionType type;
        boolean lingering = false;
        if (player.getHealth() < player.getMaxHealth()) {
            type = rat.getRNG().nextBoolean() ? PotionTypes.STRONG_HEALING : PotionTypes.HEALING;
        } else {
            switch (rat.getRNG().nextInt(20)) {
                case 0: type = PotionTypes.STRENGTH; break;
                case 3: type = PotionTypes.REGENERATION; break;
                case 9: type = PotionTypes.LONG_SWIFTNESS; break;
                case 11: type = PotionTypes.STRONG_STRENGTH; lingering = true; break;
                case 17: type = PotionTypes.LONG_SWIFTNESS; lingering = true; break;
                default: return;
            }
        }
        ItemStack potionStack = PotionUtils.addPotionToItemStack(new ItemStack(lingering ? Items.LINGERING_POTION : Items.SPLASH_POTION), type);
        EntityPotion potion = new EntityPotion(rat.world, rat, potionStack);
        double d0 = player.posX + player.motionX - rat.posX;
        double d1 = player.posY + player.getEyeHeight() - 1.1D - rat.posY;
        double d2 = player.posZ + player.motionZ - rat.posZ;
        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        potion.rotationPitch += 20.0F;
        potion.shoot(d0, d1 + d3 * 0.2D, d2, 0.75F, 0.0F);
        rat.world.playSound(null, rat.posX, rat.posY, rat.posZ, SoundEvents.ENTITY_WITCH_THROW, SoundCategory.NEUTRAL, 1.0F, 0.8F + rat.getRNG().nextFloat() * 0.4F);
        rat.world.spawnEntity(potion);
    }

    /** Copy of the rat that floats as a ghost for a minute and then comes back (Rats 1.20 angel upgrade). */
    public static void spawnAngelCopy(EntityRat rat) {
        EntityRat copy = new EntityRat(rat.world);
        NBTTagCompound tag = new NBTTagCompound();
        rat.writeEntityToNBT(tag);
        tag.setShort("HurtTime", (short) 0);
        tag.setInteger("HurtByTimestamp", 0);
        tag.setShort("DeathTime", (short) 0);
        copy.readEntityFromNBT(tag);
        copy.setHealth(copy.getMaxHealth());
        copy.setLocationAndAngles(rat.posX, rat.posY, rat.posZ, rat.rotationYaw, rat.rotationPitch);
        copy.setRespawnCountdown(1200);
        if (rat.hasCustomName()) {
            copy.setCustomNameTag(rat.getCustomNameTag());
        }
        copy.extinguish();
        rat.world.spawnEntity(copy);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntityLiving() instanceof EntityRat && !event.getEntityLiving().world.isRemote) {
            EntityRat rat = (EntityRat) event.getEntityLiving();
            if (rat.isTamed() && rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_ANGEL)) {
                event.setCanceled(true);
                spawnAngelCopy(rat);
                if (rat.getOwner() instanceof EntityPlayer) {
                    ((EntityPlayer) rat.getOwner()).sendMessage(new TextComponentTranslation("entity.rat.angel_respawn", rat.getName()));
                }
                rat.setDead();
            }
        }
    }

    /** Mob Filter upgrade (Rats 1.20): whitelist = only listed mobs, blacklist = never listed mobs. */
    public static boolean passesMobFilter(EntityRat rat, net.minecraft.entity.Entity target) {
        ItemStack f = rat.getUpgrade(RatsItemRegistry.RAT_UPGRADE_MOB_FILTER);
        if (f.isEmpty() || target == null) return true;
        net.minecraft.util.ResourceLocation id = net.minecraft.entity.EntityList.getKey(target);
        boolean listed = id != null && com.github.alexthe666.rats.server.items.ItemMobFilter.getMobs(f).contains(id.toString());
        return com.github.alexthe666.rats.server.items.ItemMobFilter.isWhitelist(f) == listed;
    }

    @SubscribeEvent
    public void onSetTarget(LivingSetAttackTargetEvent event) {
        if (event.getTarget() instanceof EntityRat && event.getEntityLiving() instanceof net.minecraft.entity.monster.EntityPigZombie
                && ((EntityRat) event.getTarget()).hasUpgrade(RatsItemRegistry.RAT_UPGRADE_IDOL)) {
            ((EntityLiving) event.getEntityLiving()).setAttackTarget(null);
        }
        if (event.getTarget() instanceof EntityRat && event.getEntityLiving() instanceof IMob && event.getEntityLiving() instanceof EntityLiving) {
            EntityRat rat = (EntityRat) event.getTarget();
            if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_UNDEAD) || rat.getRespawnCountdown() > 0) {
                ((EntityLiving) event.getEntityLiving()).setAttackTarget(null);
            }
        }
    }

    /** Pot a Ghost Pirat sapling: vanilla 1.12 flower pots refuse modded plants. */
    @SubscribeEvent
    public void onPot(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        World w = event.getWorld();
        BlockPos pos = event.getPos();
        net.minecraft.item.ItemStack held = event.getItemStack();
        if (held.getItem() != net.minecraft.item.Item.getItemFromBlock(com.github.alexthe666.rats.server.blocks.RatsBlockRegistry.PIRAT_SAPLING)) return;
        if (w.getBlockState(pos).getBlock() != net.minecraft.init.Blocks.FLOWER_POT) return;
        net.minecraft.tileentity.TileEntity te = w.getTileEntity(pos);
        if (te instanceof net.minecraft.tileentity.TileEntityFlowerPot && !((net.minecraft.tileentity.TileEntityFlowerPot) te).getFlowerItemStack().isEmpty()) return;
        if (!w.isRemote) {
            w.setBlockState(pos, com.github.alexthe666.rats.server.blocks.RatsBlockRegistry.POTTED_PIRAT_SAPLING.getDefaultState());
            if (!event.getEntityPlayer().capabilities.isCreativeMode) held.shrink(1);
        }
        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.util.EnumActionResult.SUCCESS);
    }

    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityRat && ((EntityRat) event.getSource().getTrueSource()).hasUpgrade(RatsItemRegistry.RAT_UPGRADE_DEMON)) {
            if (!event.getEntityLiving().isImmuneToFire()) {
                event.getEntityLiving().setFire(10);
            }
        }
        if (event.getEntityLiving() instanceof EntityRat) {
            EntityRat rat = (EntityRat) event.getEntityLiving();
            if (event.getSource() == net.minecraft.util.DamageSource.IN_WALL && rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_ETHEREAL)) {
                event.setCanceled(true);
                return;
            }
            net.minecraft.util.DamageSource src = event.getSource();
            if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_QUARRY) && (src == net.minecraft.util.DamageSource.IN_WALL || src == net.minecraft.util.DamageSource.DROWN || src == net.minecraft.util.DamageSource.FALL)) {
                event.setCanceled(true);
                return;
            }
            if (rat.getRespawnCountdown() > 0 || (event.getSource().isFireDamage() && rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_DEMON))) {
                event.setCanceled(true);
            }
        }
    }
}
