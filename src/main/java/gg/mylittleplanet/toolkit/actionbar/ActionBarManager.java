package gg.mylittleplanet.toolkit.actionbar;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import gg.mylittleplanet.toolkit.MLPToolkit;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

@Getter
public class ActionBarManager {
    private final @NotNull Multimap<UUID, ActionBarData> actionBarDataMap = MultimapBuilder
            .hashKeys()
            .treeSetValues(Comparator.comparingInt(ActionBarData::priority))
            .build();

    public ActionBarManager(@NotNull MLPToolkit plugin) {
        plugin.getTaskScheduler().schedule(new ActionBarTask(plugin, this));
    }

    public @NotNull ActionBarData sendActionBar(@NotNull Player player,
                                                int priority,
                                                @NotNull Function<@NotNull Player, @NotNull Component> textProvider,
                                                boolean fadeOut
    ) {
        return this.sendActionBar(player, priority, textProvider, null, fadeOut);
    }

    public @NotNull ActionBarData sendTimedActionBar(@NotNull Player player,
                                                     int priority,
                                                     @NotNull Function<@NotNull Player, @NotNull Component> textProvider,
                                                     long durationMillis,
                                                     boolean fadeOut
    ) {
        final long expireTimestamp = System.currentTimeMillis() + durationMillis;
        return this.sendActionBar(player, priority, textProvider, p -> System.currentTimeMillis() < expireTimestamp, fadeOut);
    }

    public @NotNull ActionBarData sendActionBar(@NotNull Player player,
                                                int priority,
                                                @NotNull Function<@NotNull Player, @NotNull Component> textProvider,
                                                @Nullable Predicate<@NotNull Player> condition,
                                                boolean fadeOut
    ) {
        final ActionBarData data = new ActionBarData(priority, condition, textProvider, fadeOut);
        this.sendActionBar(player, data);

        return data;
    }

    public void sendActionBar(@NotNull Player player, @NotNull ActionBarData data) {
        this.actionBarDataMap.put(player.getUniqueId(), data);
    }
}
