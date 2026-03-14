package gg.mylittleplanet.toolkit.gui.button;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import gg.mylittleplanet.toolkit.MLPToolkit;
import org.bukkit.NamespacedKey;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * This class is pretty much a copy of {@link GuiItem} with no added value.
 * The only reason this class exists is to differentiate between items that are GUI elements (buttons) and items which are just in the GUI.
 * An example of this could be a trade gui which has Player items listed, and then it has buttons to accept or decline the trade. 
 * The accept/decline items in the gui are buttons while the player items are just gui items.
 */
public class GuiButton extends GuiItem {
    public GuiButton(@NotNull ItemStack item, @Nullable Consumer<? super InventoryClickEvent> action, @NotNull Plugin plugin) {
        this(item, action, plugin.getLogger(), new NamespacedKey(plugin, "gui-button"));
    }

    public GuiButton(@NotNull ItemStack item, @NotNull Plugin plugin) {
        this(item, (event) -> {
        }, plugin);
    }

    public GuiButton(@NotNull ItemStack item, @Nullable Consumer<? super InventoryClickEvent> action) {
        this(item, action, MLPToolkit.INSTANCE);
    }

    public GuiButton(@NotNull ItemStack item) {
        this(item, (Consumer)((event) -> {
        }));
    }

    public GuiButton(@NotNull ItemStack item, @Nullable Consumer<? super InventoryClickEvent> action, @NotNull Logger logger, @Nullable NamespacedKey key) {
        super(item, action, logger, key);
    }
}
