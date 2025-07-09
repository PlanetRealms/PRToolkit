package gg.mylittleplanet.toolkit.item;

import gg.mylittleplanet.toolkit.MLPToolkit;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Utility class to cancel moving items based on predicates and trigger callbacks.
 */
@UtilityClass
public class CancelMoveItem {

    private static final Map<Predicate<ItemStack>, Consumer<Event>> ITEM_PREDICATES = new HashMap<>();
    // more performant than using itemstack predicates, because we can use the itemmeta directly
    private static final Map<Predicate<ItemMeta>, Consumer<Event>> META_PREDICATES = new HashMap<>();

    static {
        Bukkit.getPluginManager().registerEvents(new Listeners(), MLPToolkit.instance);
    }

    /**
     * Register a predicate that will be used to check if an item should be cancelled when moved.
     *
     * @param predicate the predicate to register
     * @see #registerMeta(Predicate)
     */
    public static void registerItem(@NotNull Predicate<@NotNull ItemStack> predicate) {
        ITEM_PREDICATES.put(predicate, null);
    }

    /**
     * Register a predicate that will be used to check if an item should be cancelled when moved.
     *
     * @param predicate the predicate to register
     * @param callback  the callback to execute when the move is cancelled
     * @see #registerMeta(Predicate, Consumer)
     */
    public static void registerItem(@NotNull Predicate<@NotNull ItemStack> predicate, @NotNull Consumer<Event> callback) {
        ITEM_PREDICATES.put(predicate, callback);
    }

    /**
     * Register a predicate that will be used to check if an item should be cancelled when moved.
     * More performant than using {@link ItemStack} predicates, because we can use the {@link ItemMeta} directly.
     *
     * @param predicate the predicate to register
     */
    public static void registerMeta(@NotNull Predicate<@NotNull ItemMeta> predicate) {
        META_PREDICATES.put(predicate, null);
    }

    /**
     * Register a predicate that will be used to check if an item should be cancelled when moved.
     * More performant than using {@link ItemStack} predicates, because we can use the {@link ItemMeta} directly.
     *
     * @param predicate the predicate to register
     * @param callback  the callback to execute when the move is cancelled
     */
    public static void registerMeta(@NotNull Predicate<@NotNull ItemMeta> predicate, @NotNull Consumer<Event> callback) {
        META_PREDICATES.put(predicate, callback);
    }

    public static void unregisterItem(@NotNull Predicate<@NotNull ItemStack> predicate) {
        ITEM_PREDICATES.remove(predicate);
    }

    public static void unregisterItem(@NotNull ItemStack itemStack) {
        ITEM_PREDICATES.entrySet().removeIf(entry -> entry.getKey().test(itemStack));
    }

    public static void unregisterMeta(@NotNull Predicate<@NotNull ItemMeta> predicate) {
        META_PREDICATES.remove(predicate);
    }

    public static void unregisterMeta(@NotNull ItemMeta itemMeta) {
        META_PREDICATES.entrySet().removeIf(entry -> entry.getKey().test(itemMeta));
    }

    private static class Listeners implements Listener {

        @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
        private void onDrop(PlayerDropItemEvent event) {
            if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;
            ItemStack dropItem = event.getItemDrop().getItemStack();
            ItemMeta dropItemMeta = dropItem.getItemMeta();

            META_PREDICATES.forEach((predicate, callback) -> {
                if (predicate.test(dropItemMeta)) {
                    event.setCancelled(true);
                    if (callback != null)
                        callback.accept(event);
                }
            });

            ITEM_PREDICATES.forEach((predicate, callback) -> {
                if (predicate.test(dropItem)) {
                    event.setCancelled(true);
                    if (callback != null)
                        callback.accept(event);
                }
            });
        }

        @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
        private void onClick(InventoryClickEvent event) {
            if (event.getWhoClicked().getGameMode() == GameMode.CREATIVE) return;
            ItemStack currentItem = event.getCurrentItem();
            ItemStack cursorItem = event.getCursor();

            if (currentItem != null && !currentItem.getType().isEmpty()) {
                if (currentItem.hasItemMeta()) {
                    ItemMeta currentItemMeta = currentItem.getItemMeta();
                    META_PREDICATES.forEach((predicate, callback) -> {
                        if (predicate.test(currentItemMeta)) {
                            event.setCancelled(true);
                            if (callback != null)
                                callback.accept(event);
                        }
                    });
                }
                ITEM_PREDICATES.forEach((predicate, callback) -> {
                    if (predicate.test(currentItem)) {
                        event.setCancelled(true);
                        if (callback != null)
                            callback.accept(event);
                    }
                });
            }

            if (!cursorItem.getType().isEmpty()) {
                if (cursorItem.hasItemMeta()) {
                    ItemMeta cursorMeta = cursorItem.getItemMeta();
                    META_PREDICATES.forEach((predicate, callback) -> {
                        if (predicate.test(cursorMeta)) {
                            event.setCancelled(true);
                            if (callback != null)
                                callback.accept(event);
                        }
                    });
                }
                ITEM_PREDICATES.forEach((predicate, callback) -> {
                    if (predicate.test(cursorItem)) {
                        event.setCancelled(true);
                        if (callback != null)
                            callback.accept(event);
                    }
                });
            }
        }

        @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
        private void onDrag(InventoryDragEvent event) {
            if (event.getWhoClicked().getGameMode() == GameMode.CREATIVE) return;
            ItemStack cursorItem = event.getOldCursor();

            if (!cursorItem.getType().isEmpty()) {
                if (cursorItem.hasItemMeta()) {
                    ItemMeta cursorMeta = cursorItem.getItemMeta();
                    META_PREDICATES.forEach((predicate, callback) -> {
                        if (predicate.test(cursorMeta)) {
                            event.setCancelled(true);
                            if (callback != null)
                                callback.accept(event);
                        }
                    });
                }
                ITEM_PREDICATES.forEach((predicate, callback) -> {
                    if (predicate.test(cursorItem)) {
                        event.setCancelled(true);
                        if (callback != null)
                            callback.accept(event);
                    }
                });
            }
        }
    }
}