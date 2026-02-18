package gg.mylittleplanet.toolkit.item;

import gg.mylittleplanet.toolkit.MLPToolkit;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;

import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@UtilityClass
public class UnstackableItem {
    public static final PDC UNSTACKABLE_PDC = new PDC();

    public boolean makeUnstackable(@NotNull ItemStack item) {
        return item.editMeta(meta ->
                UNSTACKABLE_PDC.set(meta, UUID.randomUUID().toString())
        );
    }

    public boolean isUnstackable(@NotNull ItemStack item) {
        return UNSTACKABLE_PDC.has(item.getItemMeta());
    }

    @RequiredArgsConstructor
    @Getter
    public class PDC implements IPDCKey {
        private final String key = "unstackable";
        private final PersistentDataType<?, ?> type = PersistentDataType.STRING;
        private final JavaPlugin instance = MLPToolkit.INSTANCE;
    }
}
