package com.planetrealms.toolkit.builder;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonObject;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.JSONUtils;
import com.planetrealms.toolkit.utils.PlaceholderUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.ToString;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Getter
@ToString
public class ConfigItemBuilder implements Cloneable {
    @Setter
    private @Nullable JsonObject object;
    @Setter
    private @Nullable ConfigurationSection section;
    private @Nullable String material;
    private @Nullable String display;
    private @NotNull List<String> lore = new ArrayList<>();
    private int amount = 1;
    private boolean glowing;
    private int customModel;
    private @Nullable String itemModel;
    private @Nullable String itemsAdder;
    private @Nullable String base64;
    private @NotNull List<@NotNull ItemFlag> flags = new ArrayList<>();
    private @NotNull TagResolver @NotNull [] tagResolvers;
    private @NotNull Multimap<@NotNull String, @NotNull String> listReplacements = HashMultimap.create();

    public ConfigItemBuilder(@NotNull ConfigurationSection section) {
        this(section, new TagResolver[0]);
    }

    public ConfigItemBuilder(@NotNull JsonObject object) {
        this(object, new TagResolver[0]);
    }

    public ConfigItemBuilder(@NotNull ConfigurationSection section, @NotNull TagResolver @NotNull [] tagResolvers) {
        this.section = section;
        this.object = null;
        this.tagResolvers = tagResolvers;
        this.initialize();
    }

    public ConfigItemBuilder(@NotNull JsonObject object, @NotNull TagResolver @NotNull [] tagResolvers) {
        this.object = object;
        this.section = null;
        this.tagResolvers = tagResolvers;
        this.initialize();
    }

    private void initialize() {
        if (section != null) {
            material = section.getString("material");
            display = section.getString("display");
            lore = section.getStringList("lore");
            amount = section.getInt("amount", 1);
            customModel = section.getInt("customModel");
            itemModel = section.getString("itemModel");
            itemsAdder = section.getString("itemsAdder");
            base64 = section.getString("base64");
            glowing = section.getBoolean("glowing");
            flags = section.getStringList("flags").stream()
                    .map(String::toUpperCase)
                    .map(ItemFlag::valueOf)
                    .toList();
        } else if (object != null) {
            material = JSONUtils.getStringOrDefault(object, "material", null);
            display = JSONUtils.getStringOrDefault(object, "display", null);
            lore = JSONUtils.jsonArrayToList(object.getAsJsonArray("lore"));
            amount = JSONUtils.getIntOrDefault(object, "amount", 1);
            customModel = JSONUtils.getIntOrDefault(object, "customModel", 0);
            itemModel = JSONUtils.getStringOrDefault(object, "itemModel", null);
            itemsAdder = JSONUtils.getStringOrDefault(object, "itemsAdder", null);
            base64 = JSONUtils.getStringOrDefault(object, "base64", null);
            glowing = JSONUtils.getBooleanOrDefault(object, "glowing", false);
            flags = JSONUtils.jsonArrayToList(object.getAsJsonArray("flags")).stream()
                    .map(String::toUpperCase)
                    .map(ItemFlag::valueOf)
                    .toList();
        }
    }

    public ItemBuilder builder() {
        ItemBuilder builder;
        if (base64 != null)
            builder = new ItemBuilder(SkullCreator.itemFromBase64(base64));
        else if (itemsAdder != null) {
            if (!Bukkit.getPluginManager().isPluginEnabled("ItemsAdder"))
                throw new IllegalStateException("ItemsAdder is not enabled but is required for item: " + itemsAdder);
            builder = new ItemBuilder(dev.lone.itemsadder.api.CustomStack.getInstance(itemsAdder).getItemStack());
        } else {
            Objects.requireNonNull(material, "Material is required component of item");
            builder = new ItemBuilder(Material.getMaterial(material.toUpperCase()));
        }

        if (display != null)
            builder.displayName(ColorUtils.color(display, tagResolvers));

        for (Map.Entry<String, Collection<String>> entry : this.listReplacements.asMap().entrySet())
            PlaceholderUtils.replace(this.lore, entry.getKey(), entry.getValue());

        builder.lore(ColorUtils.color(lore, tagResolvers));

        if (amount > 0)
            builder.amount(amount);

        if (customModel > 0)
            builder.customModel(customModel);

        if (itemModel != null) {
            String[] split = itemModel.split(":");
            NamespacedKey key = new NamespacedKey(split[0], split[1]);
            builder.itemModel(key);
        }

        builder.hideFlag(flags.toArray(ItemFlag[]::new));

        return builder;
    }

    public ItemStack build() {
        return builder().build();
    }

    public @NotNull ConfigItemBuilder setTagResolvers(@NotNull TagResolver... tagResolvers) {
        this.tagResolvers = tagResolvers;
        return this;
    }

    public @NotNull ConfigItemBuilder addTagResolvers(@NotNull TagResolver... tagResolvers) {
        List<TagResolver> list = new ArrayList<>(List.of(this.tagResolvers));
        list.addAll(List.of(tagResolvers));
        this.tagResolvers = list.toArray(TagResolver[]::new);
        return this;
    }

    public @NotNull ConfigItemBuilder addListReplacement(@NotNull String key, @NotNull Collection<@NotNull String> values) {
        this.listReplacements.putAll(key, values);
        return this;
    }

    public @NotNull ConfigItemBuilder parsePapiNow(@NotNull OfflinePlayer offlinePlayer) {
        if (display != null)
            display = PlaceholderAPI.setPlaceholders(offlinePlayer, display);
        lore.replaceAll(line -> PlaceholderAPI.setPlaceholders(offlinePlayer, line));

        return this;
    }

    public @NotNull ConfigItemBuilder setMaterial(@NotNull String material) {
        this.material = material;
        return this;
    }

    public @NotNull ConfigItemBuilder setDisplay(@NotNull String display) {
        this.display = display;
        return this;
    }

    public @NotNull ConfigItemBuilder setLore(@NotNull List<String> lore) {
        this.lore = new ArrayList<>(lore);
        return this;
    }

    public @NotNull ConfigItemBuilder setCustomModel(int customModel) {
        this.customModel = customModel;
        return this;
    }

    public @NotNull ConfigItemBuilder setBase64(@Nullable String base64) {
        this.base64 = base64;
        return this;
    }

    public @NotNull ConfigItemBuilder setItemsAdder(@Nullable String itemsAdder) {
        this.itemsAdder = itemsAdder;
        return this;
    }

    public @NotNull ConfigItemBuilder setTypeFrom(@NotNull ConfigItemBuilder builder) {
        this.material = builder.material;
        this.itemsAdder = builder.itemsAdder;
        this.base64 = builder.base64;
        this.customModel = builder.customModel;
        this.itemModel = builder.itemModel;
        return this;
    }

    public @NotNull ConfigItemBuilder setTypeFrom(@NotNull ItemStack item) {
        this.base64 = SkullCreator.getBase64(item);
        this.material = item.getType().name();
        this.itemsAdder = null;
        if (Bukkit.getPluginManager().isPluginEnabled("ItemsAdder")) {
            dev.lone.itemsadder.api.CustomStack customStack = dev.lone.itemsadder.api.CustomStack.byItemStack(item);
            if (customStack != null)
                this.itemsAdder = customStack.getNamespacedID();
        }
        final ItemMeta meta = item.getItemMeta();
        this.customModel = meta != null && meta.hasCustomModelData() ? meta.getCustomModelData() : 0;
        this.itemModel = meta != null && meta.hasItemModel() ? meta.getItemModel().toString() : null;
        return this;
    }

    @SneakyThrows
    @Override
    public ConfigItemBuilder clone() {
        ConfigItemBuilder clone = (ConfigItemBuilder) super.clone();
        clone.base64 = this.base64;
        clone.customModel = this.customModel;
        clone.display = this.display;
        clone.material = this.material;
        clone.glowing = this.glowing;
        clone.lore = new ArrayList<>(this.lore);
        clone.tagResolvers = this.tagResolvers.clone();
        clone.object = this.object != null ? this.object.deepCopy() : null;
        clone.section = this.section;
        clone.itemsAdder = this.itemsAdder;
        clone.flags = new ArrayList<>(this.flags);
        clone.listReplacements = HashMultimap.create(this.listReplacements);
        clone.itemModel = this.itemModel;
        clone.amount = this.amount;
        clone.initialize();
        return clone;
    }
}