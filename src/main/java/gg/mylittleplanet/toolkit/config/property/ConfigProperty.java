package gg.mylittleplanet.toolkit.config.property;

import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import lombok.Setter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/**
 * A simple class to ease the use of config values.
 * One instance of this class represents one value in the config.
 *
 * @param <T> The type of the property.
 */
public class ConfigProperty<T> {
    @Setter
    private ConfigPropertyClass propertyClass;
    private final @NotNull Function<@NotNull YamlConfiguration, T> valueSupplier;
    private T value;

    public ConfigProperty(@NotNull String path) {
        this(config2 -> (T) config2.get(path));
    }

    public ConfigProperty(@NotNull Function<@NotNull YamlConfiguration, T> valueSupplier) {
        this.valueSupplier = valueSupplier;
    }

    public void onReload() {
        value = null;
        this.get();
    }

    /**
     * @return The value of the property.
     * @implNote Limitations:
     * <ul>
     *   <li>The value instance must be of the same type as the generic type.</li>
     *   <li>The value must be present in the config.</li>
     *   <li>The value must be non-null.</li>
     *   <li>Doesn't support Float, only Double.</li>
     *   <li>Doesn't support Long, only Integer.</li>
     * </ul>
     * @see FileConfiguration#get(String)
     */
    public T get() {
        if (value == null)
         value = valueSupplier.apply(propertyClass.getConfig());
        return value;
    }
}
