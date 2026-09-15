package com.planetrealms.toolkit.builder;

import com.planetrealms.commons.utils.ComponentUtils;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

/**
 * A simple builder to create ItemStack with a fluent API.
 * ItemMeta is mutated throughout and applied once in build().
 */
@ToString
@EqualsAndHashCode
public class ItemBuilder {

    @Getter
    private final ItemStack itemStack;
    @Getter
    private final ItemMeta meta;
    private final Damageable damageable;
    @Getter
    private final Set<ItemFlag> flags = new HashSet<>();
    @Getter
    private final Map<Enchantment, Integer> enchantments = new HashMap<>();
    @Getter
    private List<Component> lore = new ArrayList<>();
    @Getter
    private Material material;
    @Getter
    private Component displayName;
    @Getter
    private int amount;
    @Getter
    private short durability;
    @Getter
    private boolean unbreakable;
    @Getter
    private final Map<Attribute, AttributeModifier> attributes = new HashMap<>();
    @Getter
    private boolean glowing;
    private boolean save = false;

    /**
     * Create a new ItemBuilder
     *
     * @param itemStack The ItemStack to build from
     */
    public ItemBuilder(ItemStack itemStack) {
        this.itemStack = new ItemStack(itemStack);
        this.material = itemStack.getType();
        this.amount = itemStack.getAmount();
        this.enchantments.putAll(itemStack.getEnchantments());
        this.meta = itemStack.getItemMeta();
        this.damageable = (Damageable) meta;

        if (itemStack.hasItemMeta()) {
            if (meta.hasDisplayName()) {
                displayName = meta.displayName();
            }
            if (meta.hasLore()) {
                lore.addAll(Objects.requireNonNull(meta.lore()));
            }
            flags.addAll(meta.getItemFlags());
            durability = (short) ((Damageable) meta).getDamage();
        }
    }

    /**
     * Create a new ItemBuilder
     *
     * @param material The material of the item
     * @param amount   The amount of item
     */
    public ItemBuilder(Material material, int amount) {
        this.itemStack = new ItemStack(material, amount);
        this.meta = itemStack.getItemMeta();
        this.damageable = (Damageable) meta;
        this.material = material;
        this.amount = amount;
        this.durability = material.getMaxDurability();
        this.unbreakable = false;
    }

    /**
     * Create a new ItemBuilder
     *
     * @param material The material of the item
     */
    public ItemBuilder(Material material) {
        this(material, 1);
    }

    /**
     * Create a new ItemBuilder
     *
     * @param builder The ItemBuilder to copy from
     */
    public ItemBuilder(@NotNull ItemBuilder builder) {
        this.itemStack = new ItemStack(builder.itemStack);
        this.meta = itemStack.getItemMeta();
        this.damageable = (Damageable) meta;
        this.material = builder.material;
        this.displayName = builder.displayName;
        this.amount = builder.amount;
        this.durability = builder.durability;
        this.unbreakable = builder.unbreakable;
        this.lore.addAll(builder.lore);
        this.flags.addAll(builder.flags);
        this.enchantments.putAll(builder.enchantments);
        this.attributes.putAll(builder.attributes);
        this.glowing = builder.glowing;
        this.save = builder.save;
        // meta will be applied in build()
    }

    /**
     * Change the material of the item
     *
     * @param material The material to set
     * @return The ItemBuilder
     */
    public ItemBuilder material(Material material) {
        this.material = material;
        itemStack.setType(material);
        return this;
    }

    /**
     * Set the custom model data
     *
     * @param modelData custom model data id
     * @return the ItemBuilder
     */
    public ItemBuilder customModel(int modelData) {
        this.meta.setCustomModelData(modelData);
        return this;
    }

    public ItemBuilder itemModel(@NotNull NamespacedKey key) {
        this.meta.setItemModel(key);
        return this;
    }

    /**
     * Set a new display name to the item
     *
     * @param displayName The name to display
     * @return The ItemBuilder
     */
    public ItemBuilder displayName(Component displayName) {
        this.displayName = ComponentUtils.decorationIfAbsent(
                displayName,
                TextDecoration.ITALIC,
                TextDecoration.State.FALSE
        );
        meta.displayName(this.displayName);
        return this;
    }

    /**
     * Define an item lore (overrides existing lore)
     *
     * @param lore A collection of lines to set as lore
     * @return The ItemBuilder
     */
    public ItemBuilder lore(@NotNull List<? extends Component> lore) {
        List<Component> newLore = new ArrayList<>(lore);
        newLore.replaceAll(component ->
                ComponentUtils.decorationIfAbsent(component, TextDecoration.ITALIC, TextDecoration.State.FALSE)
        );
        this.lore = newLore;
        meta.lore(this.lore);
        return this;
    }

    /**
     * Define an item lore (overrides existing lore)
     *
     * @param lines the lines set as lore
     * @return The ItemBuilder
     */
    public ItemBuilder lore(Component... lines) {
        return lore(List.of(lines));
    }

    /**
     * Append lines to the lore
     *
     * @param lines The text to display on lore
     * @return The ItemBuilder
     */
    public ItemBuilder appendLoreLine(Component... lines) {
        lore.addAll(
                Arrays.stream(lines)
                        .map(line ->
                                ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE)
                        )
                        .toList()
        );
        meta.lore(lore);
        return this;
    }

    public ItemBuilder appendLore(Collection<Component> lines) {
        lore.addAll(
                lines.stream()
                        .map(line ->
                                ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE)
                        )
                        .toList()
        );
        meta.lore(lore);
        return this;
    }

    public ItemBuilder prependLore(Collection<Component> lines) {
        List<Component> newLines = lines.stream()
                .map(line ->
                        ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE)
                )
                .collect(Collectors.toCollection(ArrayList::new));
        newLines.addAll(lore);
        lore = newLines;
        meta.lore(lore);
        return this;
    }

    public ItemBuilder prependLoreLine(Component... lines) {
        List<Component> newLines = Arrays.stream(lines)
                .map(line ->
                        ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE)
                )
                .collect(Collectors.toCollection(ArrayList::new));
        newLines.addAll(lore);
        lore = newLines;
        meta.lore(lore);
        return this;
    }

    /**
     * Define a new line in the lore on the given index.
     *
     * @param index    The index where to set the line
     * @param line     The text to display on lore
     * @param override <b>true</b> : replace existing line<br><b>false</b> : shifts the next elements
     * @return The ItemBuilder
     */
    public ItemBuilder setLoreLine(int index, Component line, boolean override) {
        line = ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE);
        if (override) {
            lore.set(index, line);
        } else {
            lore.add(index, line);
        }
        meta.lore(lore);
        return this;
    }

    /**
     * Define a new line in the lore on the given index.
     * Will override the current line if existing
     *
     * @param index The index where to set the line
     * @param line  The text to display on lore
     * @return The ItemBuilder
     */
    public ItemBuilder setLoreLine(int index, Component line) {
        return setLoreLine(
                index,
                ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE),
                true
        );
    }

    /**
     * Remove a line of the lore by the index of where the line is
     *
     * @param index The index of the line to delete
     * @return The ItemBuilder
     */
    public ItemBuilder removeLoreLine(int index) {
        lore.remove(index);
        meta.lore(lore);
        return this;
    }

    /**
     * Remove the given line of the lore
     *
     * @param line The line to delete
     * @return The ItemBuilder
     */
    public ItemBuilder removeLoreLine(Component line) {
        line = ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE);
        lore.removeAll(Collections.singleton(line));
        meta.lore(lore);
        return this;
    }

    /**
     * Clear the lore
     *
     * @return The ItemBuilder
     */
    public ItemBuilder clearLore() {
        lore.clear();
        meta.lore(lore);
        return this;
    }

    /**
     * Add ItemFlag to the item
     *
     * @param flags The flag to show
     * @return The ItemBuilder
     */
    public ItemBuilder hideFlag(ItemFlag @NotNull ... flags) {
        List<ItemFlag> flagList = List.of(flags);
        this.flags.addAll(flagList);
        meta.addItemFlags(flags);
        return this;
    }

    /**
     * Hide all ItemFlags from the item
     *
     * @return The ItemBuilder
     */
    public ItemBuilder hideFlags() {
        return hideFlag(ItemFlag.values());
    }

    /**
     * Remove ItemFlag from the item
     *
     * @param flags The flag to hide
     * @return The ItemBuilder
     */
    public ItemBuilder showFlag(ItemFlag @NotNull ... flags) {
        List<ItemFlag> flagList = List.of(flags);
        flagList.forEach(this.flags::remove);
        meta.removeItemFlags(flags);
        return this;
    }

    /**
     * Show all ItemFlags on the item
     *
     * @return The ItemBuilder
     */
    public ItemBuilder showFlags() {
        return showFlag(ItemFlag.values());
    }

    /**
     * Add some enchantments to the item by passing a Map in parameter
     *
     * @param enchantments The Map of enchantments
     * @return The ItemBuilder
     */
    public ItemBuilder enchantment(Map<Enchantment, Integer> enchantments) {
        this.enchantments.putAll(enchantments);
        enchantments.forEach((e, i) -> meta.addEnchant(e, i, true));
        return this;
    }

    /**
     * Add a single enchantment to the item
     *
     * @param enchantment The enchantment to add
     * @param level       The level of the enchantment
     * @return The ItemBuilder
     */
    public ItemBuilder addEnchantment(Enchantment enchantment, int level) {
        enchantments.put(enchantment, level);
        meta.addEnchant(enchantment, level, true);
        return this;
    }

    /**
     * Remove all enchantment from the item that match with the enchantment and the given level
     *
     * @param enchantment The enchantment to remove
     * @param level       The level of the enchantment to remove
     * @return The ItemBuilder
     */
    public ItemBuilder removeEnchantment(Enchantment enchantment, int level) {
        enchantments.entrySet().stream()
                .filter(e -> e.getValue() == level)
                .forEach(e -> {
                    enchantments.remove(enchantment, level);
                    meta.removeEnchant(e.getKey());
                });
        return this;
    }

    /**
     * Remove some enchantments from the item by a collection of enchantments given in parameter
     *
     * @param enchantments The enchantments to remove
     * @return The ItemBuilder
     */
    public ItemBuilder removeEnchantments(Enchantment... enchantments) {
        List.of(enchantments).forEach(e -> {
            this.enchantments.remove(e);
            meta.removeEnchant(e);
        });
        return this;
    }

    /**
     * Remove some enchantments from the item by a collection of level that match the enchantments given in parameter
     *
     * @param levels The levels of enchantments to remove
     * @return The ItemBuilder
     */
    public ItemBuilder removeEnchantments(int @NotNull ... levels) {
        enchantments.forEach((key, value) ->
                Arrays.stream(levels)
                        .filter(l -> value == l)
                        .forEach(l -> {
                            enchantments.remove(key);
                            meta.removeEnchant(key);
                        })
        );
        return this;
    }

    /**
     * Check if the item has some enchantments
     *
     * @return true if the item has some enchantments
     */
    public boolean hasEnchantments() {
        return !enchantments.isEmpty();
    }

    /**
     * Change the amount of the item
     *
     * @param amount The amount to set
     */
    public ItemBuilder amount(int amount) {
        this.amount = amount;
        itemStack.setAmount(amount);
        return this;
    }

    /**
     * Set a durability on the item.
     *
     * @param durability The new durability of the item
     * @return The ItemBuilder
     */
    public ItemBuilder damage(short durability) {
        this.durability = durability;
        damageable.setDamage(durability);
        return this;
    }

    /**
     * Add an Attribute with AttributeModifier to the item.
     *
     * @param attribute The attribute to add
     * @param modifier Attribute modifier
     * @return The ItemBuilder
     */
    public ItemBuilder addAttribute(Attribute attribute, AttributeModifier modifier) {
        this.attributes.put(attribute, modifier);
        this.meta.addAttributeModifier(attribute, modifier);
        return this;
    }

    /**
     * Remove an Attribute with AttributeModifier from the item.
     *
     * @param attribute The attribute type to remove
     * @return The ItemBuilder
     */
    public ItemBuilder removeAttribute(Attribute attribute) {
        if (!attributes.containsKey(attribute)) {
            return this;
        }

        this.attributes.remove(attribute);
        this.meta.removeAttributeModifier(attribute);
        return this;
    }

    /**
     * Damage the item. The value given will be subtracted to the current item life.
     *
     * @param damage The damage to deal
     * @return The ItemBuilder
     */
    public ItemBuilder durability(short damage) {
        return damage((short) (itemStack.getMaxItemUseDuration() - damage));
    }

    /**
     * Set the item unbreakable
     *
     * @param unbreakable <b>true</b> : The item will never take damage<br><b>false</b> : Basic behavior of an item
     * @return the ItemBuilder
     */
    public ItemBuilder unbreakable(boolean unbreakable) {
        this.unbreakable = unbreakable;
        meta.setUnbreakable(unbreakable);
        return this;
    }

    /**
     * Set the item's glint state
     *
     * @param glowing If set to true, item will have a glint even with no enchantments.
     * @return the ItemBuilder
     */
    public ItemBuilder glowing(boolean glowing) {
        this.glowing = glowing;
        meta.setEnchantmentGlintOverride(glowing);
        return this;
    }

    /**
     * Set PDC value of the key
     *
     * @param key   Key to add
     * @param value Value to assign
     * @return the ItemBuilder
     */
    public ItemBuilder pdcKey(IPDCKey key, Object value) {
        key.set(this.meta, value);
        return this;
    }

    /**
     * Build the item
     *
     * @return The ItemStack
     */
    public ItemStack build() {
        itemStack.setItemMeta(meta);
        return itemStack;
    }

    public ItemBuilder setToSkull(@NotNull UUID playerUuid) {
        this.itemStack.setType(Material.PLAYER_HEAD);
        SkullCreator.metaWithUuid(this.meta, playerUuid);
        return this;
    }

    /**
     * Build the item to a skull with the given texture
     *
     * @param texture The texture of the skull
     * @return The ItemStack
     */
    public ItemStack buildToSkull(@NotNull String texture) {
        this.itemStack.setType(Material.PLAYER_HEAD);
        itemStack.setItemMeta(meta);
        return SkullCreator.itemWithBase64(this.itemStack, texture);
    }

    /**
     * Build the item to a skull with the given texture URL.
     *
     * @param textureUrl The texture URL of the skull
     * @return The ItemStack
     */
    public ItemStack buildToSkull(@NotNull URL textureUrl) {
        this.itemStack.setType(Material.PLAYER_HEAD);
        itemStack.setItemMeta(meta);
        return SkullCreator.itemWithUrl(this.itemStack, textureUrl.toString());
    }

    /**
     * Build the item to a skull with the given UUID
     *
     * @param uuid The UUID of the skull
     * @return The ItemStack
     */
    public ItemStack buildToSkull(@NotNull UUID uuid) {
        this.itemStack.setType(Material.PLAYER_HEAD);
        itemStack.setItemMeta(meta);
        return SkullCreator.itemWithUuid(this.itemStack, uuid);
    }

    public boolean hasFlags() {
        return !flags.isEmpty();
    }

}