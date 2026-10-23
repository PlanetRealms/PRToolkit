package com.planetrealms.toolkit.entity;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Collection;
import java.util.List;

/**
 * Pure client-side ItemDisplay. The Bukkit entity is created but NEVER added
 * to the world: Paper's createEntity() builds a detached vanilla entity.
 *
 * Build both packets through ProtocolLib, but take metadata values directly
 * from the configured Bukkit display's native tracker. This avoids manually
 * guessing ItemDisplay metadata indexes, JOML serializers, or item conversion.
 * Packet containers are cached and shared between viewers.
 *
 * All methods must be called from the primary server thread.
 */
public final class PacketItemDisplay {
    private final ItemDisplay display;
    private final Location origin;
    private final int entityId;
    private final int originChunkX;
    private final int originChunkZ;
    private final PacketContainer spawnPacket;
    private PacketContainer metadataPacket;

    public PacketItemDisplay(@NotNull Location location, @NotNull ItemStack item,
                             @NotNull Vector3f translation, @NotNull Quaternionf rotation,
                             @NotNull Vector3f scale, float width, float height) {
        if (location.getWorld() == null)
            throw new IllegalArgumentException("PacketItemDisplay location has no world");

        // createEntity does NOT spawn or register an entity in the world.
        // The regular Bukkit setters ensure every metadata field uses the
        // exact serializer, index, and item components of this server build.
        this.origin = location.clone();
        this.display = location.getWorld().createEntity(location, ItemDisplay.class);
        final ItemDisplay display = this.display;
        display.setGravity(false);
        display.setInvulnerable(true);
        display.setItemStack(item.clone());
        display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
        display.setBillboard(Display.Billboard.FIXED);
        display.setShadowRadius(0);
        display.setShadowStrength(0);
        display.setViewRange(1.6f);
        display.setTransformation(new Transformation(
                new Vector3f(translation),
                new Quaternionf(rotation),
                new Vector3f(scale),
                new Quaternionf()
        ));
        display.setDisplayWidth(width);
        display.setDisplayHeight(height);

        final var handle = ((CraftEntity) display).getHandle();
        this.entityId = handle.getId();
        this.originChunkX = location.getBlockX() >> 4;
        this.originChunkZ = location.getBlockZ() >> 4;

        // ProtocolLib owns the packet structure; the entity is never spawned
        // or registered with the world.
        final var manager = ProtocolLibrary.getProtocolManager();
        this.spawnPacket = manager.createPacket(PacketType.Play.Server.SPAWN_ENTITY);
        this.spawnPacket.getIntegers().write(0, entityId);
        this.spawnPacket.getUUIDs().write(0, handle.getUUID());
        this.spawnPacket.getEntityTypeModifier().write(0, display.getType());
        this.spawnPacket.getDoubles()
                .write(0, location.getX())
                .write(1, location.getY())
                .write(2, location.getZ());

        this.metadataPacket = this.snapshotMetadata();
    }

    /**
     * Return the world position used by the cached spawn packet. A display's
     * transformation translation is always relative to this fixed origin.
     */
    public @NotNull Location getOrigin() {
        return origin.clone();
    }

    /**
     * Animate this already-spawned display towards a new world-space center,
     * rotation and size. Only metadata is sent: the entity ID and cached spawn
     * packet are reused for every existing viewer.
     *
     * Existing viewers interpolate client-side. A viewer who arrives midway
     * sees the final geometry immediately, without replaying a partial motion.
     * Invoke only from the primary server thread.
     */
    public void interpolateTo(
            @NotNull Collection<? extends Player> viewers,
            @NotNull Location center,
            @NotNull Quaternionf rotation,
            @NotNull Vector3f scale,
            float width,
            float height,
            int durationTicks
    ) {
        if (durationTicks < 0 || durationTicks > 59)
            throw new IllegalArgumentException("Display interpolation duration must be 0..59 ticks");
        if (center.getWorld() != origin.getWorld())
            throw new IllegalArgumentException("Display cannot be moved to another world");

        final var translation = new Vector3f(
                (float) (center.getX() - origin.getX()),
                (float) (center.getY() - origin.getY()),
                (float) (center.getZ() - origin.getZ())
        );

        this.display.setInterpolationDuration(durationTicks);
        this.display.setInterpolationDelay(-1);
        this.display.setTransformation(new Transformation(
                translation, new Quaternionf(rotation), new Vector3f(scale), new Quaternionf()
        ));
        this.display.setDisplayWidth(width);
        this.display.setDisplayHeight(height);

        // packDirty includes changed values even when they revert to a default.
        // getNonDefaultValues alone would omit such updates for existing clients.
        final var dirty = ((CraftEntity) display).getHandle().getEntityData().packDirty();
        if (dirty != null && !dirty.isEmpty()) {
            final PacketContainer packet = metadataPacket(dirty);
            for (final Player viewer : viewers)
                ProtocolLibrary.getProtocolManager().sendServerPacket(viewer, packet);
        }

        // Future viewers must spawn in the final state, not interpolate from
        // Minecraft's default display transformation.
        this.display.setInterpolationDuration(0);
        this.display.setInterpolationDelay(0);
        this.metadataPacket = this.snapshotMetadata();
    }

    /**
     * Restore a display's ordinary culling bounds after a large transform
     * interpolation, without changing its position, rotation or entity ID.
     */
    public void updateBounds(@NotNull Collection<? extends Player> viewers, float width, float height) {
        this.display.setDisplayWidth(width);
        this.display.setDisplayHeight(height);
        final var dirty = ((CraftEntity) display).getHandle().getEntityData().packDirty();
        if (dirty != null && !dirty.isEmpty()) {
            final PacketContainer packet = metadataPacket(dirty);
            for (final Player viewer : viewers)
                ProtocolLibrary.getProtocolManager().sendServerPacket(viewer, packet);
        }
        this.metadataPacket = this.snapshotMetadata();
    }

    private PacketContainer snapshotMetadata() {
        // Read serializers from the native tracker rather than guessing
        // ProtocolLib metadata IDs. This also covers item-model components.
        final var values = ((CraftEntity) display).getHandle().getEntityData().getNonDefaultValues();
        if (values == null || values.isEmpty())
            throw new IllegalStateException("ItemDisplay has no non-default metadata");
        return metadataPacket(values);
    }

    private PacketContainer metadataPacket(
            List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> values
    ) {
        final var packet = ProtocolLibrary.getProtocolManager()
                .createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet.getIntegers().write(0, entityId);
        packet.getDataValueCollectionModifier().write(0,
                values.stream().map(WrappedDataValue::new).toList());
        return packet;
    }

    public boolean isInChunk(int chunkX, int chunkZ) {
        return originChunkX == chunkX && originChunkZ == chunkZ;
    }

    public void show(@NotNull Player player) {
        final var manager = ProtocolLibrary.getProtocolManager();
        manager.sendServerPacket(player, spawnPacket);
        manager.sendServerPacket(player, metadataPacket);
    }

    public void hide(@NotNull Player player) {
        final var destroy = ProtocolLibrary.getProtocolManager()
                .createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        destroy.getIntLists().write(0, List.of(entityId));
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, destroy);
    }
}
