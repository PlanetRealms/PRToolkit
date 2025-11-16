package gg.mylittleplanet.toolkit.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@UtilityClass
public class CropUtils {

    public static boolean isCrop(@NotNull Material material) {
        return switch (material) {
            case WHEAT,
                 CARROTS,
                 POTATOES,
                 BEETROOTS,
                 NETHER_WART,
                 COCOA,
                 SWEET_BERRY_BUSH,
                 KELP,
                 BAMBOO,
                 BAMBOO_SAPLING,
                 SUGAR_CANE,
                 CACTUS,
                 MUSHROOM_STEM,
                 MELON_STEM,
                 ATTACHED_MELON_STEM,
                 MELON,
                 PUMPKIN_STEM,
                 ATTACHED_PUMPKIN_STEM,
                 PUMPKIN -> true;
            default -> false;
        };
    }

    /**
     * Returns the seed or item material associated with the given crop material.
     *
     * @param material The crop material.
     * @return The corresponding seed or item material, or null if the material is not a recognized crop.
     */
    public static @Nullable Material getCropMaterial(@NotNull Material material) {
        return switch (material) {
            case WHEAT -> Material.WHEAT;
            case CARROTS -> Material.CARROT;
            case POTATOES -> Material.POTATO;
            case BEETROOTS -> Material.BEETROOT;
            case NETHER_WART -> Material.NETHER_WART;
            case COCOA -> Material.COCOA_BEANS;
            case SWEET_BERRY_BUSH -> Material.SWEET_BERRIES;
            case KELP -> Material.KELP;
            case BAMBOO, BAMBOO_SAPLING -> Material.BAMBOO;
            case SUGAR_CANE -> Material.SUGAR_CANE;
            case CACTUS -> Material.CACTUS;
            case MUSHROOM_STEM -> Material.RED_MUSHROOM;
            case MELON_STEM, ATTACHED_MELON_STEM, MELON -> Material.MELON_SEEDS;
            case PUMPKIN_STEM, ATTACHED_PUMPKIN_STEM, PUMPKIN -> Material.PUMPKIN_SEEDS;
            default -> null;
        };
    }

    public static @Nullable Material getBlockMaterial(@NotNull Material material) {
        return switch (material) {
            case WHEAT -> Material.WHEAT;
            case CARROT -> Material.CARROTS;
            case POTATO -> Material.POTATOES;
            case BEETROOT -> Material.BEETROOTS;
            case NETHER_WART -> Material.NETHER_WART;
            case COCOA_BEANS -> Material.COCOA;
            case SWEET_BERRIES -> Material.SWEET_BERRY_BUSH;
            case KELP -> Material.KELP;
            case BAMBOO -> Material.BAMBOO_SAPLING;
            case SUGAR_CANE -> Material.SUGAR_CANE;
            case CACTUS -> Material.CACTUS;
            case RED_MUSHROOM -> Material.MUSHROOM_STEM;
            case MELON_SEEDS -> Material.MELON_STEM;
            case PUMPKIN_SEEDS -> Material.PUMPKIN_STEM;
            default -> null;
        };
    }
}
