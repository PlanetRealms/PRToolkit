package gg.mylittleplanet.toolkit.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PermissionUtils {

    public static int getAmount(@NotNull Permissible player, @NotNull String permissionRoot, int defaultVal) {
        return player.getEffectivePermissions().stream()
                .map(PermissionAttachmentInfo::getPermission)
                .filter(perm -> perm.startsWith(permissionRoot))
                .map(perm -> Integer.parseInt(perm.substring(perm.lastIndexOf(".") + 1)))
                .findFirst()
                .orElse(defaultVal);
    }
}
