package gg.mylittleplanet.toolkit.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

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
}
