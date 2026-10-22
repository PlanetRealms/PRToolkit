package com.planetrealms.toolkit.entity;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/**
 * A viewer-owned TextDisplay that is never spawned into the world.
 *
 * Uses a detached Bukkit entity for native metadata serialization and
 * ProtocolLib for the actual client-side entity packets.
 * All methods must run on the primary thread.
 */
public final class PacketTextDisplay {
    private static final double POSITION_SCALE = 4096.0;
    private static final double MAX_RELATIVE_MOVE = 7.9;

    private final TextDisplay display;
    private final int entityId;
    private final PacketContainer spawnPacket;
    private Location location;

    /** Preserves the existing text display appearance for other callers. */
    public PacketTextDisplay(@NotNull Location location, @NotNull Component text) {
        this(location, text, 1.0f, null);
    }

    /**
     * Creates a styled packet-only label. A semi-opaque dark background and
     * a text shadow help the text stand out over detailed world geometry.
     * Pass null for the normal Minecraft background appearance.
     */
    public PacketTextDisplay(@NotNull Location location, @NotNull Component text,
                             float scale, @Nullable Color background) {
        if (location.getWorld() == null)
            throw new IllegalArgumentException("PacketTextDisplay needs a world");
        if (!Float.isFinite(scale) || scale <= 0)
            throw new IllegalArgumentException("Text display scale must be positive and finite");

        this.location = location.clone();
        this.display = location.getWorld().createEntity(location, TextDisplay.class);
        display.setGravity(false);
        display.setInvulnerable(true);
        display.setBillboard(Display.Billboard.CENTER);
        // The see-through text shader can blend translucent ItemDisplays over
        // the label (the planet barrier), washing out its colors. Keep the
        // original behavior for ordinary labels, but render styled labels
        // normally in front of the barrier.
        display.setSeeThrough(background == null);
        display.setShadowRadius(0);
        display.setShadowStrength(0);
        display.setViewRange(1.6f);
        display.setDisplayWidth(scale > 1.0f ? 5.5f : 4.0f);
        display.setDisplayHeight(scale > 1.0f ? 4.0f : 3.0f);
        display.setTeleportDuration(5);

        if (scale != 1.0f) {
            display.setTransformation(new Transformation(
                    new Vector3f(), new Quaternionf(),
                    new Vector3f(scale, scale, scale), new Quaternionf()
            ));
        }
        if (background != null) {
            // Full-bright styling is independent of the time of day and
            // prevents shadows from darkening the colored MiniMessage text.
            display.setBrightness(new Display.Brightness(15, 15));
            display.setDefaultBackground(false);
            display.setBackgroundColor(background);
            display.setShadowed(true);
        }
        display.text(text);

        final var handle = ((CraftEntity) display).getHandle();
        this.entityId = handle.getId();
        final var manager = ProtocolLibrary.getProtocolManager();
        this.spawnPacket = manager.createPacket(PacketType.Play.Server.SPAWN_ENTITY);
        this.spawnPacket.getIntegers().write(0, entityId);
        this.spawnPacket.getUUIDs().write(0, handle.getUUID());
        this.spawnPacket.getEntityTypeModifier().write(0, display.getType());
        this.writeSpawnPosition(location);
    }

    private void writeSpawnPosition(@NotNull Location at) {
        spawnPacket.getDoubles()
                .write(0, at.getX())
                .write(1, at.getY())
                .write(2, at.getZ());
    }

    public boolean isInChunk(int x, int z) {
        return location.getBlockX() >> 4 == x && location.getBlockZ() >> 4 == z;
    }

    public @NotNull Location getLocation() {
        return location.clone();
    }

    public void show(@NotNull Player player) {
        final var manager = ProtocolLibrary.getProtocolManager();
        manager.sendServerPacket(player, spawnPacket);
        this.sendMetadata(player);
    }

    private void sendMetadata(@NotNull Player player) {
        final var values = ((CraftEntity) display).getHandle().getEntityData().getNonDefaultValues();
        if (values == null || values.isEmpty())
            throw new IllegalStateException("TextDisplay has no metadata");

        final var packet = ProtocolLibrary.getProtocolManager()
                .createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet.getIntegers().write(0, entityId);
        packet.getDataValueCollectionModifier().write(0,
                values.stream().map(WrappedDataValue::new).toList());
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
    }

    public void updateText(@NotNull Player player, @NotNull Component text) {
        if (display.text().equals(text)) return;
        display.text(text);
        this.sendMetadata(player);
    }

    public void move(@NotNull Player player, @NotNull Location next) {
        final double dx = next.getX() - location.getX();
        final double dy = next.getY() - location.getY();
        final double dz = next.getZ() - location.getZ();
        if (dx == 0 && dy == 0 && dz == 0) return;

        final var manager = ProtocolLibrary.getProtocolManager();
        if (Math.max(Math.max(Math.abs(dx), Math.abs(dy)), Math.abs(dz)) >= MAX_RELATIVE_MOVE) {
            this.hide(player);
            this.location = next.clone();
            this.writeSpawnPosition(next);
            this.show(player);
            return;
        }

        final short sx = (short) Math.round(dx * POSITION_SCALE);
        final short sy = (short) Math.round(dy * POSITION_SCALE);
        final short sz = (short) Math.round(dz * POSITION_SCALE);
        if (sx == 0 && sy == 0 && sz == 0) return;

        final var packet = manager.createPacket(PacketType.Play.Server.REL_ENTITY_MOVE);
        packet.getIntegers().write(0, entityId);
        packet.getShorts().write(0, sx).write(1, sy).write(2, sz);
        packet.getBooleans().write(0, false);
        manager.sendServerPacket(player, packet);
        this.location.add(sx / POSITION_SCALE, sy / POSITION_SCALE, sz / POSITION_SCALE);
    }

    public void hide(@NotNull Player player) {
        final var packet = ProtocolLibrary.getProtocolManager()
                .createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        packet.getIntLists().write(0, List.of(entityId));
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
    }
}
