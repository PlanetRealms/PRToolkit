package gg.mylittleplanet.toolkit.utils;

import gg.mylittleplanet.commons.utils.ColorUtils;
import lombok.experimental.UtilityClass;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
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

            // Then get PAPI to parse the placeholder for the given player.
            final String parsedPlaceholder = PlaceholderAPI.setPlaceholders(player, '%' + papiPlaceholder + '%');

            // Turn into legacy section colored string.
            final String coloredPlaceholder = ColorUtils.toColoredLegacy(parsedPlaceholder);

            // We need to turn this ugly legacy string into a nice component.
            final Component componentPlaceholder = LegacyComponentSerializer.legacySection().deserialize(coloredPlaceholder);

            // Finally, return the tag instance to insert the placeholder!
            return Tag.selfClosingInserting(componentPlaceholder);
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
