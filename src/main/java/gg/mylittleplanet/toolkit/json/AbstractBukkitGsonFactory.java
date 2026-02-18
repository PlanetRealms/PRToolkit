package gg.mylittleplanet.toolkit.json;

import com.google.errorprone.annotations.ForOverride;
import com.google.gson.GsonBuilder;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import gg.mylittleplanet.commons.json.AbstractGsonFactory;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.json.adapter.*;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractBukkitGsonFactory extends AbstractGsonFactory {

    @ForOverride
    public @NotNull GsonBuilder newBuilder() {
        return super.newBuilder()
                .registerTypeHierarchyAdapter(Block.class, new BlockAdapter())
                .registerTypeAdapter(ItemStack.class, new ItemStackAdapter())
                .registerTypeAdapter(ItemStack[].class, new ItemStackArrayAdapter())
                .registerTypeAdapter(BoundingBox.class, new BoundingBoxAdapter())
                .registerTypeAdapter(ConfigItemBuilder.class, new ConfigItemBuilderAdapter())
                .registerTypeAdapter(Location.class, new LocationAdapter(false, false))
                .registerTypeHierarchyAdapter(Sign.class, new SignAdapter())
                .registerTypeAdapter(ProtectedRegion.class, new WGRegionAdapter())
                .registerTypeHierarchyAdapter(World.class, new WorldAdapter())
                .registerTypeAdapter(NamespacedKey.class, new NamespacedKeyAdapter());
    }
}
