package gg.mylittleplanet.toolkit.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;

// FIXME maybe move this somewhere else?
@UtilityClass
public class EnumUtils {

    public static @NotNull String getFancyName(@NotNull Enum<?> enumName) {
        return WordUtils.capitalizeFully(enumName.name().replace("_", " "));
    }
}
