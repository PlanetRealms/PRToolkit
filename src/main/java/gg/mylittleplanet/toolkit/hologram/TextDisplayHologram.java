package gg.mylittleplanet.toolkit.hologram;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.toolkit.MLPToolkit.instance;

public abstract class TextDisplayHologram implements Listener {
    protected final @NotNull TextDisplay display;

    public TextDisplayHologram(@NotNull Location location) {
        this.display = location.getWorld().spawn(location, TextDisplay.class);
        this.configureTextDisplay(this.display);

        Bukkit.getPluginManager().registerEvents(this, instance);
    }

    /**
     * Configure the text display properties
     */
    protected abstract void configureTextDisplay(@NotNull TextDisplay textDisplay);

    /**
     * Get the text to be displayed on the hologram
     */
    protected abstract @NotNull Component getDisplayText();

    public void update() {
        display.text(this.getDisplayText());
    }

    public void remove() {
        this.display.remove();
    }

    public void hide(@NotNull Player player) {
        player.hideEntity(instance, this.display);
    }

    public void show(@NotNull Player player) {
        player.showEntity(instance, this.display);
    }
}
