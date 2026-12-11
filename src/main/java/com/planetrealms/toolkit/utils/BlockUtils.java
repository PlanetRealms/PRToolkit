package com.planetrealms.toolkit.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@UtilityClass
public final class BlockUtils {

    /**
     * Get all connected blocks to the specified block that match the given filter
     *
     * @param index the block to get connected blocks from
     * @param filter the filter to apply to the connected blocks
     * @return a set of connected blocks that match the filter
     */
    public static Set<Block> getConnected(@NotNull final Block index, @NotNull Predicate<Block> filter) {
        return Arrays.stream(BlockFace.values())
                .map(index::getRelative)
                .filter(filter)
                .collect(Collectors.toSet());
    }

    /**
     * Return the opposite {@link BlockFace} of the specified yaw value
     * @param yaw the yaw to get the opposite face from
     * @return the opposite face represented by {@link BlockFace}
     */
    public static @NotNull BlockFace getOppositeBlockFace(float yaw) {
        final BlockFace face;
        if (yaw >= 135 || yaw < -135) face = BlockFace.NORTH;
        else if (yaw < -45) face = BlockFace.EAST;
        else if (yaw < 45) face = BlockFace.SOUTH;
        else face = BlockFace.WEST;
        return face.getOppositeFace();
    }

    /**
     * Resolves the block {@link Material} placed when emptying a bucket item.
     *
     * @param bucket the bucket item material
     * @return the resulting block material (e.g. WATER, LAVA, POWDER_SNOW), or {@code bucket} if unknown
     */
    public static @NotNull Material resolveBucketMaterial(@NotNull Material bucket) {
        return switch (bucket) {
            case LAVA_BUCKET -> Material.LAVA;
            case POWDER_SNOW_BUCKET -> Material.POWDER_SNOW;
            case WATER_BUCKET,
                 COD_BUCKET,
                 SALMON_BUCKET,
                 PUFFERFISH_BUCKET,
                 TROPICAL_FISH_BUCKET,
                 AXOLOTL_BUCKET,
                 TADPOLE_BUCKET -> Material.WATER;
            default -> bucket;
        };
    }
}