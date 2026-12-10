package com.github.alexthe666.rats.server.blocks;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.entity.EntityRatBaron;
import com.github.alexthe666.rats.server.misc.RatsSoundRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Air-Raid Siren (Rats 1.20): click or power it to call in the Rat Baron and his biplane (found on the Baron's runway in Ratlantis). */
public class BlockAirRaidSiren extends Block {
    private static final AxisAlignedBB AABB = new AxisAlignedBB(6 / 16D, 0, 6 / 16D, 10 / 16D, 1, 10 / 16D);

    public BlockAirRaidSiren() {
        super(Material.IRON);
        this.setHardness(2.0F);
        this.setResistance(6.0F);
        this.setSoundType(SoundType.METAL);
        this.setCreativeTab(RatsMod.TAB);
        this.setTranslationKey("rats.air_raid_siren");
        this.setRegistryName(RatsMod.MODID, "air_raid_siren");
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return AABB;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        return spawnTheBaron(world, pos);
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (world.isBlockPowered(pos)) spawnTheBaron(world, pos);
    }

    private boolean spawnTheBaron(World world, BlockPos pos) {
        if (world.isRemote) return true;
        if (world.getDifficulty() == EnumDifficulty.PEACEFUL) return false;
        world.playSound(null, pos, RatsSoundRegistry.AIR_RAID_SIREN, SoundCategory.BLOCKS, 1, 1);
        if (RatsMod.CONFIG_OPTIONS.summonBaronOnlyInRatlantis && world.provider.getDimension() != RatsMod.CONFIG_OPTIONS.ratlantisDimensionId) {
            for (EntityPlayer p : world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(pos).grow(16.0D))) {
                p.sendStatusMessage(new TextComponentTranslation("entity.rats.rat_baron.ratlantis"), true);
            }
            return true;
        }
        world.addWeatherEffect(new EntityLightningBolt(world, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, true));
        world.setBlockState(pos, Blocks.OAK_FENCE.getDefaultState());
        EntityRatBaron baron = new EntityRatBaron(world);
        baron.setPosition(pos.getX() + 0.5D, pos.getY() + 5D, pos.getZ() + 0.5D);
        baron.setHomePosAndDistance(pos, 16);
        baron.onInitialSpawn(world.getDifficultyForLocation(pos), null);
        if (world.getGameRules().getBoolean("doTileDrops")) {
            for (int i = 0; i < 2; i++) {
                world.spawnEntity(new EntityItem(world, pos.getX() + 0.5D + (world.rand.nextFloat() - 0.5D) * 3, pos.getY() - 1, pos.getZ() + 0.5D + (world.rand.nextFloat() - 0.5D) * 3, new ItemStack(Items.IRON_INGOT)));
            }
        }
        return world.spawnEntity(baron);
    }

    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return face.getAxis() == EnumFacing.Axis.Y ? BlockFaceShape.CENTER_SMALL : BlockFaceShape.UNDEFINED;
    }
}
