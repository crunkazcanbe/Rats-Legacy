package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.EntityRatProtector;
import com.google.common.collect.Multimap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** Ratlantis armor set, tools and bow (Rats 1.20). Netherite tier does not exist in 1.12: crafted from diamond gear + oratchalcum. */
public class ItemRatlantisGear {
    public static final Item.ToolMaterial TOOL = EnumHelper.addToolMaterial("Ratlantis", 4, 3500, 9.0F, 4.0F, 20);
    public static final ItemArmor.ArmorMaterial ARMOR = EnumHelper.addArmorMaterial("Ratlantis", "rats:ratlantis", 40, new int[]{5, 8, 10, 5}, 17, SoundEvents.ITEM_ARMOR_EQUIP_GOLD, 4.0F);

    static <T extends Item> T named(T item, String name) {
        item.setCreativeTab(RatsMod.TAB);
        item.setTranslationKey("rats." + name);
        item.setRegistryName(RatsMod.MODID, name);
        return item;
    }

    @SideOnly(Side.CLIENT)
    static void desc(List<String> tooltip, String key) {
        tooltip.add(TextFormatting.YELLOW + I18n.format(key + ".desc0"));
        tooltip.add(TextFormatting.GRAY + I18n.format(key + ".desc1"));
    }

    public static boolean isFree(ItemStack stack, IBlockState state) {
        Item i = stack.getItem();
        Block b = state.getBlock();
        if (i instanceof Pickaxe) return state.getMaterial() == Material.ROCK && (b == net.minecraft.init.Blocks.STONE || b == net.minecraft.init.Blocks.COBBLESTONE || b == net.minecraft.init.Blocks.NETHERRACK || b == net.minecraft.init.Blocks.END_STONE || b == net.minecraft.init.Blocks.SANDSTONE || b == net.minecraft.init.Blocks.RED_SANDSTONE);
        if (i instanceof Axe) return b instanceof BlockLeaves || state.getMaterial() == Material.LEAVES;
        if (i instanceof Shovel) return state.getMaterial() == Material.SAND;
        return false;
    }

    public static class Armor extends ItemArmor {
        public Armor(EntityEquipmentSlot slot, String name) {
            super(ARMOR, 0, slot);
            named(this, name);
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
            return "rats:textures/model/armor/" + (slot == EntityEquipmentSlot.LEGS ? "ratlantis_armor_1" : "ratlantis_armor_0") + ".png";
        }

        @Override
        @SideOnly(Side.CLIENT)
        public ModelBiped getArmorModel(EntityLivingBase living, ItemStack stack, EntityEquipmentSlot slot, ModelBiped _default) {
            return (ModelBiped) RatsMod.PROXY.getArmorModel(slot == EntityEquipmentSlot.LEGS ? 101 : 100);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
            tooltip.add(TextFormatting.YELLOW + I18n.format("item.rats.ratlantis_armor.desc0"));
            tooltip.add(TextFormatting.GRAY + I18n.format("item.rats.ratlantis_armor.desc1"));
            tooltip.add(TextFormatting.GRAY + I18n.format("item.rats.ratlantis_armor.desc2"));
        }

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.EPIC;
        }
    }

    public static int protectorCount(EntityLivingBase e) {
        int n = 0;
        for (EntityEquipmentSlot s : new EntityEquipmentSlot[]{EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET}) {
            if (e.getItemStackFromSlot(s).getItem() instanceof Armor) n++;
        }
        return n;
    }

    public static class Sword extends ItemSword {
        public Sword() {
            super(TOOL);
            named(this, "ratlantis_sword");
        }

        @Override
        public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
            if (!player.world.isRemote && entity instanceof EntityLivingBase && entity.isEntityAlive() && !(entity instanceof EntityRatProtector) && player.getCooledAttackStrength(0.5F) > 0.9F) {
                EntityRatProtector p = new EntityRatProtector(player.world);
                p.setLocationAndAngles(player.posX, player.posY + 1.0D, player.posZ, player.rotationYaw, player.rotationPitch);
                p.setAttackTarget((EntityLivingBase) entity);
                player.world.spawnEntity(p);
            }
            return super.onLeftClickEntity(stack, player, entity);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
            desc(tooltip, "item.rats.ratlantis_sword");
        }

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.EPIC;
        }
    }

    /** Pickaxe/Axe/Shovel take no durability damage on their "home" blocks (stone / leaves / sand). */
    public static class Pickaxe extends ItemPickaxe {
        public Pickaxe() {
            super(TOOL);
            named(this, "ratlantis_pickaxe");
        }

        @Override
        public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state, BlockPos pos, EntityLivingBase living) {
            return isFree(stack, state) || super.onBlockDestroyed(stack, world, state, pos, living);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
            desc(tooltip, "item.rats.ratlantis_pickaxe");
        }
    }

    public static class Axe extends ItemAxe {
        public Axe() {
            super(TOOL, 12.0F, -3.0F);
            named(this, "ratlantis_axe");
        }

        @Override
        public float getDestroySpeed(ItemStack stack, IBlockState state) {
            return state.getMaterial() == Material.LEAVES ? this.efficiency * 1.5F : super.getDestroySpeed(stack, state);
        }

        @Override
        public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state, BlockPos pos, EntityLivingBase living) {
            return isFree(stack, state) || super.onBlockDestroyed(stack, world, state, pos, living);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
            desc(tooltip, "item.rats.ratlantis_axe");
        }
    }

    public static class Shovel extends ItemSpade {
        public Shovel() {
            super(TOOL);
            named(this, "ratlantis_shovel");
        }

        @Override
        public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state, BlockPos pos, EntityLivingBase living) {
            return isFree(stack, state) || super.onBlockDestroyed(stack, world, state, pos, living);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
            desc(tooltip, "item.rats.ratlantis_shovel");
        }
    }

    /** Tills the clicked block plus the 8 around it. */
    public static class Hoe extends ItemHoe {
        public Hoe() {
            super(TOOL);
            named(this, "ratlantis_hoe");
        }

        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
            boolean any = false;
            ItemStack held = player.getHeldItem(hand);
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    ItemStack copy = held.copy();
                    player.setHeldItem(hand, copy);
                    if (super.onItemUse(player, world, pos.add(x, 0, z), hand, facing, hx, hy, hz) == EnumActionResult.SUCCESS) any = true;
                }
            }
            player.setHeldItem(hand, held);
            if (any) held.damageItem(1, player);
            return any ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
            desc(tooltip, "item.rats.ratlantis_hoe");
        }
    }

    /** Fires stronger (4 base damage) arrows and draws twice as fast as a normal bow. */
    public static class Bow extends ItemBow {
        public Bow() {
            named(this, "ratlantis_bow");
            this.setMaxDamage(1000);
            this.addPropertyOverride(new ResourceLocation("pull"), (stack, world, e) -> e == null || e.getActiveItemStack().getItem() != this ? 0.0F : (stack.getMaxItemUseDuration() - e.getItemInUseCount()) / 10.0F);
        }


        public static float power(int ticks) {
            float f = ticks / 10.0F;
            f = (f * f + f * 2.0F) / 3.0F;
            return Math.min(f, 1.0F);
        }

        @Override
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase living, int timeLeft) {
            if (!(living instanceof EntityPlayer)) return;
            EntityPlayer player = (EntityPlayer) living;
            boolean infinite = player.capabilities.isCreativeMode || EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, stack) > 0;
            ItemStack ammo = this.findAmmo(player);
            int i = net.minecraftforge.event.ForgeEventFactory.onArrowLoose(stack, world, player, this.getMaxItemUseDuration(stack) - timeLeft, !ammo.isEmpty() || infinite);
            if (i < 0 || (ammo.isEmpty() && !infinite)) return;
            if (ammo.isEmpty()) ammo = new ItemStack(Items.ARROW);
            float f = power(i);
            if (f < 0.1D) return;
            boolean free = player.capabilities.isCreativeMode || (ammo.getItem() instanceof ItemArrow && ((ItemArrow) ammo.getItem()).isInfinite(ammo, stack, player));
            if (!world.isRemote) {
                ItemArrow itemarrow = (ItemArrow) (ammo.getItem() instanceof ItemArrow ? ammo.getItem() : Items.ARROW);
                EntityArrow arrow = itemarrow.createArrow(world, ammo, player);
                if (ammo.getItem() == Items.ARROW) arrow.setDamage(4.0D);
                arrow.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, f * 3.0F, 1.0F);
                if (f == 1.0F) arrow.setIsCritical(true);
                int j = EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, stack);
                if (j > 0) arrow.setDamage(arrow.getDamage() + j * 0.5D + 0.5D);
                int k = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, stack);
                if (k > 0) arrow.setKnockbackStrength(k);
                if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, stack) > 0) arrow.setFire(100);
                stack.damageItem(1, player);
                if (free || player.capabilities.isCreativeMode && (ammo.getItem() == Items.SPECTRAL_ARROW || ammo.getItem() == Items.TIPPED_ARROW)) {
                    arrow.pickupStatus = EntityArrow.PickupStatus.CREATIVE_ONLY;
                }
                world.spawnEntity(arrow);
            }
            world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
            if (!free && !player.capabilities.isCreativeMode) {
                ammo.shrink(1);
                if (ammo.isEmpty()) player.inventory.deleteStack(ammo);
            }
            player.addStat(net.minecraft.stats.StatList.getObjectUseStats(this));
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
            desc(tooltip, "item.rats.ratlantis_bow");
        }

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.EPIC;
        }
    }
}
