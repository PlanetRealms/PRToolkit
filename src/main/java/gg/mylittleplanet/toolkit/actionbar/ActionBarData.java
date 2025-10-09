package gg.mylittleplanet.toolkit.actionbar;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Predicate;

public record ActionBarData(int priority,
                            @Nullable Predicate<@NotNull Player> condition,
                            @NotNull Function<@NotNull Player, @NotNull Component> textProvider,
                            boolean fadeOut
) {
}
