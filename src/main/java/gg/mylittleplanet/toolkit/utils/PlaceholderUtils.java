package gg.mylittleplanet.toolkit.utils;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.ListIterator;

@UtilityClass
public class PlaceholderUtils {

    /**
     * Iterate over a list of strings, and replaces the placeholder with multiple entries.
     * @param sourceList List to modify
     * @param placeholder Placeholder to replace
     * @param replacementCollection Collection to put in its place
     */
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
