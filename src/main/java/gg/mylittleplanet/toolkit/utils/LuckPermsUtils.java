package gg.mylittleplanet.toolkit.utils;

import lombok.experimental.UtilityClass;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.query.QueryOptions;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@UtilityClass
public class LuckPermsUtils {
    private static LuckPerms PLUGIN = LuckPermsProvider.get();

    public static @Nullable String getPrimaryGroup(@NotNull Player player) {
        final User user = PLUGIN.getUserManager().getUser(player.getUniqueId());
        if (user == null) return null;

        return user.getPrimaryGroup();
    }

    public static boolean inheritsGroup(@NotNull Player player, @NotNull String groupName) {
        final User user = PLUGIN.getUserManager().getUser(player.getUniqueId());
        if (user == null) return false;

        return user.getInheritedGroups(QueryOptions.defaultContextualOptions())
                .stream()
                .anyMatch(group -> group.getName().equals(groupName));
    }

    public static void addGroup(@NotNull Player player, @NotNull String groupName) {
        final User user = PLUGIN.getUserManager().getUser(player.getUniqueId());
        if (user == null) return;

        final String groupNode = "group." + groupName;
        user.data().add(Node.builder(groupNode).build());
        PLUGIN.getUserManager().saveUser(user);
    }
}
