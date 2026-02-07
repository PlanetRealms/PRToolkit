package gg.mylittleplanet.toolkit.utils;

import lombok.experimental.UtilityClass;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.ListIterator;

@UtilityClass
public class PlaceholderUtils {

    /**
     * Creates a tag resolver capable of resolving PlaceholderAPI tags for a given player.
     *
     * @param player the player
     * @return the tag resolver
     */
    public static @NotNull TagResolver getPlaceholderAPITag(@NotNull Player player) {
        return TagResolver.resolver("papi", (argumentQueue, context) -> {
            // Get the string placeholder that they want to use.
            final String papiPlaceholder = argumentQueue.popOr("papi tag requires an argument").value();
            final String parsedPlaceholder = PlaceholderAPI.setPlaceholders(player, '%' + papiPlaceholder + '%');

            return Tag.preProcessParsed(parsedPlaceholder);
        });
    }

    public static void replace(@NotNull List<@NotNull String> sourceList,
                               @NotNull String placeholder,
                               @NotNull Collection<@NotNull String> replacementCollection) {
        final ListIterator<String> iterator = sourceList.listIterator();
        while (iterator.hasNext()) {
            final String next = iterator.next();
            if (next.equalsIgnoreCase(placeholder)) {
                iterator.remove();

                for (String value : replacementCollection)
                    iterator.add(value);
            }
        }
    }
}
