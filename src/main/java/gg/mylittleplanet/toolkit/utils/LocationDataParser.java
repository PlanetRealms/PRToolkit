package gg.mylittleplanet.toolkit.utils;

import gg.mylittleplanet.protocol.location.LocationData;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

/**
 * Utility class for converting between Bukkit Location objects and LocationData records.
 */
@UtilityClass
public class LocationDataParser {

    public static @NotNull Location toBukkitLocation(@NotNull LocationData data) {
        return new Location(
                data.worldName() != null ? Bukkit.getWorld(data.worldName()) : null,
                data.x(),
                data.y(),
                data.z(),
                data.yaw(),
                data.pitch()
        );
    }

    public static @NotNull LocationData fromBukkitLocation(@NotNull Location location) {
        return new LocationData(
                location.getWorld() != null ? location.getWorld().getName() : null,
                (float) location.getX(),
                (float) location.getY(),
                (float) location.getZ(),
                location.getYaw(),
                location.getPitch()
        );
    }
}
