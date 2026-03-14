package gg.mylittleplanet.toolkit.gui.animation;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.PatternPane;
import com.github.stefvanschie.inventoryframework.pane.util.Pattern;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Denotes a single frame displayed in the {@link GuiAnimation}.
 */
@Getter
public class GuiAnimationFrame {
    /**
     * The layout of the GUI frame.
     *
     * <p>
     * Rows are separated by the line break token {@code \n}.
     * </p>
     */
    private final @NotNull String layout;

    /**
     * Mapping from character used in {@link #layout} to {@link ConfigItemBuilder}
     */
    private final @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> items;

    private final int length;
    private final int height;

    /**
     * Creates a new {@code GuiAnimationFrame}.
     *
     * @param layout the textual layout describing this frame; rows separated by
     *               {@code \n}
     * @param items  a map from layout characters to {@link ConfigItemBuilder}
     *               instances used to build the frame's items
     */
    public GuiAnimationFrame(@NotNull String layout, @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> items) {
        this.layout = layout;
        this.items = items;
        this.length = layout.split("\n")[0].length();
        this.height = layout.split("\n").length;
    }

    /**
     * Constructs a {@link PatternPane} representing this frame.
     *
     * <p>
     * The returned pane is created from the frame layout and will have all items
     * bound: first any custom bindings provided by {@code customItemBinding} are
     * applied, then bindings are created for each entry in {@link #items}
     * </p>
     *
     * @param customItemBinding optional additional bindings to the {@link PatternPane};
     *                          null if no extra bindings are required
     * @return a {@link PatternPane} representing this frame
     */
    public @NotNull PatternPane getPane(@Nullable Map<@NotNull Character, @NotNull GuiItem> customItemBinding) {
        final Pattern pattern = new Pattern(layout.split("\n"));
        PatternPane pane = new PatternPane(length, height, pattern);
        if (customItemBinding != null)
            customItemBinding.forEach(pane::bindItem);
        for (Character key : items.keySet())
            pane.bindItem(key, new GuiButton(items.get(key).build()));
        return pane;
    }

}
