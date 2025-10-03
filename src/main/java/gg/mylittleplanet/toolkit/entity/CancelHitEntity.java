package gg.mylittleplanet.toolkit.entity;

import gg.mylittleplanet.toolkit.MLPToolkit;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Utility class to cancel entity hits based on predicates.
 */
@UtilityClass
public class CancelHitEntity {

    static {
        Bukkit.getPluginManager().registerEvents(new Listeners(), MLPToolkit.INSTANCE);
    }

    private static final Set<Predicate<Entity>> ENTITY_PREDICATES = new HashSet<>();

    /**
     * Register a predicate that will be used to check if entity hit should be cancelled.
     *
     * @param predicate the predicate to register
     */
    public static void registerEntity(@NotNull Predicate<@NotNull Entity> predicate) {
        ENTITY_PREDICATES.add(predicate);
    }

    public static void unregisterEntity(@NotNull Predicate<@NotNull Entity> predicate) {
        ENTITY_PREDICATES.remove(predicate);
    }

    public static void unregisterEntity(@NotNull Entity entity) {
        ENTITY_PREDICATES.removeIf(predicate -> predicate.test(entity));
    }

    private static class Listeners implements Listener {

        @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
        private void onEntityHit(EntityDamageByEntityEvent event) {
            Entity entity = event.getEntity();
            if (ENTITY_PREDICATES.stream().anyMatch(predicate -> predicate.test(entity))) {
                event.setCancelled(true);
            }
        }
    }
}
