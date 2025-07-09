package gg.mylittleplanet.toolkit.hologram;

import org.bukkit.Location;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.toolkit.MLPToolkit.instance;

public abstract class TextDisplayClickableHologram extends TextDisplayHologram {
    protected final @NotNull Interaction interaction;

    public TextDisplayClickableHologram(@NotNull Location location) {
        super(location);
        this.interaction = location.getWorld().spawn(location, Interaction.class, this::configureInteraction);
    }

    /**
     * Configure the interaction entity properties
     */
    protected void configureInteraction(@NotNull Interaction interaction) {

    }

    /**
     * Handle click interactions with the hologram
     */
    protected abstract void handleClick(@NotNull Player player);

    @Override
    public void remove() {
        super.remove();
        this.interaction.remove();
    }

    @Override
    public void hide(@NotNull Player player) {
        super.hide(player);
        player.hideEntity(instance, this.interaction);
    }

    @Override
    public void show(@NotNull Player player) {
        super.show(player);
        player.showEntity(instance, this.interaction);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onHoloInteract(PlayerInteractAtEntityEvent event) {
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        if (!interaction.equals(event.getRightClicked())) return;

        event.setCancelled(true);
        this.handleClick(event.getPlayer());
    }
}
