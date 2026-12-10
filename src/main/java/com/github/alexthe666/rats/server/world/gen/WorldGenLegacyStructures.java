package com.github.alexthe666.rats.server.world.gen;

import com.github.alexthe666.rats.RatsMod;
import com.github.alexthe666.rats.server.blocks.RatsBlockRegistry;
import com.github.alexthe666.rats.server.entity.EntityGhostPirat;
import net.minecraft.block.BlockLiquid;
import net.minecraft.init.Blocks;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;

import java.util.Random;

/**
 * Rats 1.20 Ratlantis structures (random-spread like the 1.20 structure sets, one per region):
 * the Flying Dutchrat's ghost ship floating 50 blocks above the sea (bell + loot + ghost pirats) and the Rat Baron's runway (air-raid siren).
 */
public class WorldGenLegacyStructures {
    public static final ResourceLocation SHIP = new ResourceLocation(RatsMod.MODID, "dutchrat_ship");
    public static final ResourceLocation RUNWAY = new ResourceLocation(RatsMod.MODID, "baron_runway");

    /** True when this chunk is the one chunk picked for the structure in its spacing x spacing region. */
    static boolean isStartChunk(World world, int cx, int cz, int spacing, int separation, int salt) {
        int rx = Math.floorDiv(cx, spacing), rz = Math.floorDiv(cz, spacing);
        Random r = new Random(rx * 341873128712L + rz * 132897987541L + world.getSeed() + salt);
        int range = spacing - separation;
        return cx == rx * spacing + r.nextInt(range) && cz == rz * spacing + r.nextInt(range);
    }

    public static void generate(World world, Random rand, int cx, int cz) {
        BlockPos center = new BlockPos(cx * 16 + 8, 0, cz * 16 + 8);
        if (isStartChunk(world, cx, cz, 40, 16, 7177135)) placeShip(world, rand, center);
        if (isStartChunk(world, cx, cz, 48, 20, 8008135)) placeRunway(world, rand, center);
    }

    private static Rotation rot(Random rand) {
        return Rotation.values()[rand.nextInt(4)];
    }

    public static boolean placeShip(World world, Random rand, BlockPos center) {
        Template t = world.getSaveHandler().getStructureTemplateManager().getTemplate(world.getMinecraftServer(), SHIP);
        int y = Math.min(world.getHeight(center).getY() + 50, 255 - t.getSize().getY());
        PlacementSettings ps = new PlacementSettings().setRotation(rot(rand)).setMirror(Mirror.NONE).setReplacedBlock(Blocks.STRUCTURE_VOID).setIgnoreEntities(true);
        BlockPos origin = center.add(-t.getSize().getX() / 2, 0, -t.getSize().getZ() / 2).up(y - center.getY());
        t.addBlocksToWorld(world, origin, ps, 2 | 16);
        for (int i = 0; i < 3; i++) {
            EntityGhostPirat g = new EntityGhostPirat(world);
            BlockPos p = Template.transformedBlockPos(ps, new BlockPos(8, 6, 16 + i * 8)).add(origin);
            g.setLocationAndAngles(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, rand.nextFloat() * 360, 0);
            g.onInitialSpawn(world.getDifficultyForLocation(p), null);
            g.enablePersistence();
            world.spawnEntity(g);
        }
        return true;
    }

    public static boolean placeRunway(World world, Random rand, BlockPos center) {
        BlockPos ground = world.getHeight(center);
        if (world.getBlockState(ground.down()).getBlock() instanceof BlockLiquid || !world.getBlockState(ground.down()).isOpaqueCube()) return false;
        Template t = world.getSaveHandler().getStructureTemplateManager().getTemplate(world.getMinecraftServer(), RUNWAY);
        PlacementSettings ps = new PlacementSettings().setRotation(rot(rand)).setReplacedBlock(Blocks.STRUCTURE_VOID).setIgnoreEntities(true);
        BlockPos origin = ground.add(-t.getSize().getX() / 2, -1, -t.getSize().getZ() / 2);
        // level the strip: clear above, fill below with marbled cheese
        BlockPos size = Template.transformedBlockPos(ps, new BlockPos(t.getSize().getX() - 1, 0, t.getSize().getZ() - 1));
        for (BlockPos p : BlockPos.getAllInBoxMutable(origin, origin.add(size.getX(), 0, size.getZ()))) {
            for (int up = 1; up < 8; up++) world.setBlockToAir(p.up(up));
            for (int dn = 1; dn < 5 && !world.getBlockState(p.down(dn)).isOpaqueCube(); dn++) world.setBlockState(p.down(dn), RatsBlockRegistry.MARBLED_CHEESE_RAW.getDefaultState(), 2);
        }
        t.addBlocksToWorld(world, origin, ps, 2 | 16);
        return true;
    }
}
