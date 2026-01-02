package gg.mylittleplanet.toolkit.hologram;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.toolkit.MLPToolkit.INSTANCE;

@Getter
public abstract class TextDisplayHologram implements Listener {
    protected final @NotNull Location location;
    protected @NotNull UUID textDisplayId;

    public TextDisplayHologram(@NotNull Location location) {
        this.location = location;
        this.spawnTextDisplay();

        Bukkit.getPluginManager().registerEvents(this, INSTANCE);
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
        final TextDisplay display = this.getTextDisplay();
        display.text(this.getDisplayText());
    }

    public void remove() {
        final Entity entity = Bukkit.getEntity(this.textDisplayId);
        if (entity == null) return;

        entity.remove();
    }

    public void hide(@NotNull Player player) {
        final TextDisplay display = this.getTextDisplay();
        player.hideEntity(INSTANCE, display);
    }

    public void show(@NotNull Player player) {
        final TextDisplay display = this.getTextDisplay();
        player.showEntity(INSTANCE, display);
    }

    private TextDisplay spawnTextDisplay() {
        final TextDisplay display = this.location.getWorld().spawn(this.location, TextDisplay.class);
        this.configureTextDisplay(display);
        display.setPersistent(false);

        this.textDisplayId = display.getUniqueId();

        return display;
    }

    public @NotNull TextDisplay getTextDisplay() {
        final Entity entity = Bukkit.getEntity(this.textDisplayId);
        if (entity == null)
            return this.spawnTextDisplay();


        return (TextDisplay) entity;
    }
}