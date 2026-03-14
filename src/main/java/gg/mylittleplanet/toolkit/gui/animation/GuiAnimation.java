package gg.mylittleplanet.toolkit.gui.animation;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.PaginatedPane;
import com.github.stefvanschie.inventoryframework.pane.Pane;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Made up of multiple different {@link GuiAnimationFrame} to create an animation in a gui.
 *
 * @param intervals The interval the frames should be displayed at
 * @param frames    A map corresponding to the frames and their keys.
 * @param display   The order the frames should be displayed at (defined by keys), note that each single frame can be run multiple times.
 */
public record GuiAnimation(long intervals,
                           @NotNull Map<@NotNull String, @NotNull GuiAnimationFrame> frames,
                           @NotNull String @NotNull [] display) {

    /**
     * Constructs a new {@link PaginatedPane} that contains one page per frame as
     * defined by {@code display}.
     *
     * @param customItemBinding optional additional bindings from character to
     *                          {@link GuiItem}; {@code null} if no custom bindings
     *                          are required
     * @return a {@link PaginatedPane} containing pages in the order specified by
     *         {@code display}
     */
    public @NotNull PaginatedPane getPaginatedPane(@Nullable Map<@NotNull Character, @NotNull GuiItem> customItemBinding) {
        final Pane firstFramePane = frames.entrySet().stream().findFirst().get().getValue().getPane(customItemBinding);
        final int length = firstFramePane.getLength();
        final int height = firstFramePane.getHeight();

        final PaginatedPane paginatedPane = new PaginatedPane(length, height);
        for (String frameId : this.display)
            paginatedPane.addPage(Slot.fromIndex(0), frames.get(frameId).getPane(customItemBinding));
        return paginatedPane;
    }

}
