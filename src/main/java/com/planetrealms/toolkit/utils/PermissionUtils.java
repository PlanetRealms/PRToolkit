package com.planetrealms.toolkit.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.stream.IntStream;

@UtilityClass
public class PermissionUtils {

    /**
     * Get the highest integer amount from matching granted permission nodes.
     * Example: given {@code pr.player.homes.3} and {@code pr.player.homes.5},
     * returns {@code 5} when {@code permissionRoot} is {@code "pr.player.homes"}.
     *
     * @param player         The player to check the permissions of
     * @param permissionRoot The root of the permission to check
     * @param defaultVal     The default value to return if no valid numeric permission is found
     * @return The highest matching numeric permission value, or {@code defaultVal} if none is found
     */
    public static int getMaxAmount(@NotNull Permissible player, @NotNull String permissionRoot, int defaultVal) {
        return PermissionUtils.getMatchingAmounts(player, permissionRoot)
                .max()
                .orElse(defaultVal);
    }

    /**
     * Get the lowest integer amount from matching granted permission nodes.
     * Example: given {@code pr.command.repair.cooldown.60000} and {@code pr.command.repair.cooldown.10000},
     * returns {@code 10000} when {@code permissionRoot} is {@code "pr.command.repair.cooldown"}.
     *
     * @param player         The player to check the permissions of
     * @param permissionRoot The root of the permission to check
     * @param defaultVal     The default value to return if no valid numeric permission is found
     * @return The lowest matching numeric permission value, or {@code defaultVal} if none is found
     */
    public static int getMinAmount(@NotNull Permissible player, @NotNull String permissionRoot, int defaultVal) {
        return PermissionUtils.getMatchingAmounts(player, permissionRoot)
                .min()
                .orElse(defaultVal);
    }

    private static IntStream getMatchingAmounts(@NotNull Permissible player, @NotNull String permissionRoot) {
        final String normalizedRoot = permissionRoot.toLowerCase(Locale.ROOT);
        final String prefix = normalizedRoot.endsWith(".")
                ? normalizedRoot
                : normalizedRoot + ".";

        return player.getEffectivePermissions().stream()
                .filter(PermissionAttachmentInfo::getValue)
                .map(info -> info.getPermission().toLowerCase(Locale.ROOT))
                .filter(perm -> perm.startsWith(prefix))
                .mapMultiToInt((perm, consumer) -> {
                    try {
                        consumer.accept(Integer.parseInt(perm.substring(prefix.length())));
                    } catch (NumberFormatException ignored) {
                    }
                });
    }
}
