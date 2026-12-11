package com.planetrealms.toolkit.blocktracker.data;

import com.planetrealms.toolkit.blocktracker.TrackedWorld;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import java.util.UUID;

public final class WorldMap extends Object2ObjectOpenHashMap<UUID, TrackedWorld> {

    public WorldMap() {
        super();
    }
}
