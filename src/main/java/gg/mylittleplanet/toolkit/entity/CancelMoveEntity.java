package gg.mylittleplanet.toolkit.entity;

import gg.mylittleplanet.toolkit.MLPToolkit;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Utility class to cancel entity interactions based on predicates.
 */
@UtilityClass
public class CancelMoveEntity {

    static {
        Bukkit.getPluginManager().registerEvents(new Listeners(), MLPToolkit.INSTANCE);
    }

    private static final Map<Predicate<Entity>, Boolean> ENTITY_PREDICATES = new HashMap<>();

    /**
     * Register a predicate that will be used to check if entity interaction should be cancelled.
     *
     * @param predicate the predicate to register
     */
    public static void registerEntity(@NotNull Predicate<@NotNull Entity> predicate, boolean canRotate) {
        ENTITY_PREDICATES.put(predicate, canRotate);
    }

    public static void unregisterEntity(@NotNull Predicate<@NotNull Entity> predicate) {
        ENTITY_PREDICATES.remove(predicate);
    }

    public static void unregisterEntity(@NotNull Entity entity) {
        ENTITY_PREDICATES.entrySet().removeIf(entry -> entry.getKey().test(entity));
    }

    private static class Listeners implements Listener {

        @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
        private void onVehicleEnter(VehicleEnterEvent event) {
            Entity vehicle = event.getVehicle();
            if (ENTITY_PREDICATES.keySet().stream().anyMatch(predicate -> predicate.test(vehicle))) {
                event.setCancelled(true);
            }
        }

        @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
        private void onMove(PlayerMoveEvent event) {
            Entity entity = event.getPlayer();
            if (!event.hasChangedPosition() && !event.hasChangedOrientation()) return;

            boolean isRotating = event.hasChangedOrientation();
            if (ENTITY_PREDICATES.entrySet().stream().anyMatch(entry -> {
                Predicate<Entity> predicate = entry.getKey();
                boolean canRotate = entry.getValue();

                if ((canRotate || !isRotating) && !event.hasChangedPosition()) return false;

                return canRotate || !isRotating && predicate.test(entity);
            })) {
                event.setCancelled(true);
            }
        }
    }
}
