package com.planetrealms.toolkit.item.behaviour;

import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@RequiredArgsConstructor
public enum BehaviourItemKey implements IPDCKey {
    ID("item-behaviour-id", PersistentDataType.STRING);

    private final String key;
    private final PersistentDataType<?, ?> type;
    private final JavaPlugin instance = PRToolkit.INSTANCE;
}
