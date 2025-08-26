package gg.mylittleplanet.toolkit.item.behaviour;

import gg.mylittleplanet.toolkit.MLPToolkit;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.jetbrains.annotations.NotNull;

public abstract class CustomItemEventBehaviour<T extends Event> extends ItemBehaviour {
    private final Class<? extends Event> eventClass;

    protected CustomItemEventBehaviour(@NotNull Class<? extends Event> event) {
        this.eventClass = event;
    }

    public abstract void onEvent(T event);

    @Override
    public void init() {
        Bukkit.getPluginManager().registerEvent(this.eventClass, this, EventPriority.NORMAL, (listener, event) ->
                onEvent((T) event), MLPToolkit.INSTANCE, false);
    }
}
