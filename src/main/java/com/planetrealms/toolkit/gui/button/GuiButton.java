package com.planetrealms.toolkit.gui.button;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.jeff_media.morepersistentdatatypes.DataType;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Utility class for creating {@link GuiItem} instances that represent buttons in a GUI.
 * This is made so we can mark GUI buttons which are gui elements. Other normal {@link GuiItem} instances are just items in the GUI
 * This is later useful when modifying items through packets, as we can check if the item is a GUI button or not as it has an additional PDC key.
 */
@UtilityClass
public class GuiButton {

    public static @NotNull GuiItem of(@NotNull ItemBuilder itemBuilder, @Nullable Consumer<InventoryClickEvent> clickHandler) {
        return new GuiItem(itemBuilder
                .pdcKey(PDC.INSTANCE, true)
                .build(),
                clickHandler
        );
    }

    public static @NotNull GuiItem of(@NotNull ItemBuilder itemBuilder) {
        return of(itemBuilder, null);
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    @Getter
    private static class PDC implements IPDCKey {
        private static final PDC INSTANCE = new PDC();

        private final String key = "gui-button";
        private final PersistentDataType<?, ?> type = DataType.BOOLEAN;
        private final JavaPlugin instance = PRToolkit.INSTANCE;
    }
}
