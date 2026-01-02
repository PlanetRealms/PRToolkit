package gg.mylittleplanet.toolkit.hologram;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.toolkit.MLPToolkit.INSTANCE;

public abstract class TextDisplayClickableHologram extends TextDisplayHologram {
    protected @NotNull UUID interactionId;

    public TextDisplayClickableHologram(@NotNull Location location) {
        super(location);
        this.spawnInteraction();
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
        final Entity entity = Bukkit.getEntity(this.interactionId);
        if (entity != null)
            entity.remove();
    }

    @Override
    public void update() {
        super.update();
        this.getInteraction(); // ignoring the return value, we're just interested to respawn it
    }

    @Override
    public void hide(@NotNull Player player) {
        super.hide(player);
        player.hideEntity(INSTANCE, this.getInteraction());
    }

    @Override
    public void show(@NotNull Player player) {
        super.show(player);
        player.showEntity(INSTANCE, this.getInteraction());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onHoloInteract(PlayerInteractAtEntityEvent event) {
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        if (!event.getRightClicked().getUniqueId().equals(this.interactionId)) return;

        event.setCancelled(true);
        this.handleClick(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onHoloLeftClick(EntityDamageByEntityEvent event) {
        if (!event.getEntity().getUniqueId().equals(this.interactionId)) return;
        if (!(event.getDamager() instanceof Player player)) return;

        event.setCancelled(true);
        this.handleClick(player);
    }

    private Interaction spawnInteraction() {
        final Interaction interaction = this.location.getWorld().spawn(this.location, Interaction.class, this::configureInteraction);
        interaction.setPersistent(false);

        this.interactionId = interaction.getUniqueId();

        return interaction;
    }

    private Interaction getInteraction() {
        final Entity entity = Bukkit.getEntity(this.interactionId);
        if (entity == null)
            return this.spawnInteraction();

        return (Interaction) entity;
    }
}