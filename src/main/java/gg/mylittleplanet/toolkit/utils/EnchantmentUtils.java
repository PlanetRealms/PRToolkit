package gg.mylittleplanet.toolkit.utils;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class EnchantmentUtils {
    private static Map<Enchantment, Component> ENCHANTMENT_DISPLAY_NAMES;

    public static void initEnchantmentDisplayNames() {
        final Map<Enchantment, Component> map = new HashMap<>();
        RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).forEach(enchantment ->
                map.put(
                        enchantment,
                        Component.translatable(
                                "enchantment.minecraft." + enchantment.getKey().getKey(),
                                "Unknown LOCALE"
                        )
                )
        );
        ENCHANTMENT_DISPLAY_NAMES = Map.copyOf(map);
    }

    public static @NotNull Component getEnchantmentDisplayName(@NotNull Enchantment enchantment) {
        if (ENCHANTMENT_DISPLAY_NAMES == null)
            throw new IllegalStateException("Enchantment display names have not been initialized. Call initEnchantmentDisplayNames() first.");
        return ENCHANTMENT_DISPLAY_NAMES.get(enchantment);
    }
}
