package gg.mylittleplanet.toolkit.builder;

import gg.mylittleplanet.commons.utils.ComponentUtils;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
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
 * A simple builder to create ItemStack with a fluent API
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
        material = itemStack.getType();
        amount = itemStack.getAmount();
        enchantments.putAll(itemStack.getEnchantments());
        meta = itemStack.getItemMeta();
        damageable = (Damageable) meta;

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
        itemStack = new ItemStack(material, amount);
        meta = itemStack.getItemMeta();
        damageable = (Damageable) meta;
        this.material = material;
        this.amount = amount;
        durability = material.getMaxDurability();
        unbreakable = false;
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
        itemStack = new ItemStack(builder.itemStack);
        meta = itemStack.getItemMeta();
        damageable = (Damageable) meta;
        material = builder.material;
        displayName = builder.displayName;
        amount = builder.amount;
        durability = builder.durability;
        unbreakable = builder.unbreakable;
        lore.addAll(builder.lore);
        flags.addAll(builder.flags);
        enchantments.putAll(builder.enchantments);
        attributes.putAll(builder.attributes);
        glowing = builder.glowing;
        save = builder.save;
        itemStack.setItemMeta(meta);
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
        // in vanilla minecraft italic may be set on some items
        this.displayName = ComponentUtils.decorationIfAbsent(displayName, TextDecoration.ITALIC, TextDecoration.State.FALSE);
        meta.displayName(this.displayName);
        itemStack.setItemMeta(meta);
        return this;
    }

    /**
     * Define an item lore
     * overrides existing lore
     *
     * @param lore A collection of lines to set as lore
     * @return The ItemBuilder
     */
    public ItemBuilder lore(@NotNull List<? extends Component> lore) {
        // handle if the list is immutable
        List<Component> newLore = new ArrayList<>(lore);
        // in vanilla minecraft italic may be set on some items
        newLore.replaceAll(component -> ComponentUtils.decorationIfAbsent(component, TextDecoration.ITALIC, TextDecoration.State.FALSE));
        this.lore = newLore;
        meta.lore(this.lore);
        itemStack.setItemMeta(meta);
        return this;
    }

    /**
     * Define an item lore
     * overrides existing lore
     *
     * @param lines the lines set as lore
     * @return The ItemBuilder
     */
    public ItemBuilder lore(Component... lines) {
        return lore(List.of(lines));
    }

    /**
     * Append a line to the lore
     *
     * @param lines The text to display on lore
     * @return The ItemBuilder
     */
    public ItemBuilder appendLoreLine(Component... lines) {
        lore.addAll(List.of(Arrays.stream(lines)
                .map(line -> ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .toArray(Component[]::new)
        ));
        meta.lore(lore);
        itemStack.setItemMeta(meta);
        return this;
    }

    public ItemBuilder appendLore(Collection<Component> lines) {
        lore.addAll(lines.stream()
                .map(line -> ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .toList());
        meta.lore(lore);
        itemStack.setItemMeta(meta);
        return this;
    }

    public ItemBuilder prependLore(Collection<Component> lines) {
        List<Component> newLines = lines.stream()
                .map(line -> ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .collect(Collectors.toCollection(ArrayList::new));
        newLines.addAll(lore);
        lore = newLines;
        meta.lore(lore);
        itemStack.setItemMeta(meta);
        return this;
    }

    public ItemBuilder prependLoreLine(Component... lines) {
        List<Component> newLines = Arrays.stream(lines)
                .map(line -> ComponentUtils.decorationIfAbsent(line, TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .collect(Collectors.toCollection(ArrayList::new));
        newLines.addAll(lore);
        lore = newLines;
        meta.lore(lore);
        itemStack.setItemMeta(meta);
        return this;
    }

    /**
     * Define a new line in the lore on the given index.<br>
     *
     * @param index    The index where to set the line
     * @param line     The text to display on lore
     * @param override <br><b>true</b> : replace existing line<br><b>false</b> : shifts the next elements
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
        itemStack.setItemMeta(meta);
        return this;
    }

    /**
     * Define a new line in the lore on the given index.<br>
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
        itemStack.setItemMeta(meta);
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
        itemStack.setItemMeta(meta);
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
        itemStack.setItemMeta(meta);
        return this;
    }

    /**
     * remove ItemFlag from the item
     *
     * @param flags The flag to hide
     * @return The ItemBuilder
     */
    public ItemBuilder hideFlag(ItemFlag @NotNull ... flags) {
        this.flags.addAll(List.of(flags));
        meta.addItemFlags(flags);
        itemStack.setItemMeta(meta);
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
     * Add ItemFlag to the item
     *
     * @param flags The flag to show
     * @return The ItemBuilder
     */
    public ItemBuilder showFlag(ItemFlag @NotNull ... flags) {
        List.of(flags).forEach(this.flags::remove);
        meta.removeItemFlags(flags);
        itemStack.setItemMeta(meta);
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
        itemStack.setItemMeta(meta);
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
        itemStack.setItemMeta(meta);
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
        enchantments.entrySet().stream().filter(e -> e.getValue() == level).forEach(e -> {
            enchantments.remove(enchantment, level);
            meta.removeEnchant(e.getKey());
        });
        itemStack.setItemMeta(meta);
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
        itemStack.setItemMeta(meta);
        return this;
    }

    /**
     * Remove some enchantments from the item by a collection of level that match the enchantments given in parameter
     *
     * @param levels The levels of enchantments to remove
     * @return The ItemBuilder
     */
    public ItemBuilder removeEnchantments(int @NotNull ... levels) {
        enchantments.forEach((key, value) -> Arrays.stream(levels).filter(l -> value == l).forEach(l -> {
            enchantments.remove(key);
            meta.removeEnchant(key);
        }));
        itemStack.setItemMeta(meta);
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
        itemStack.setItemMeta(damageable);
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
        this.itemStack.setItemMeta(this.meta);
        return this;
    }

    /**
     * Remove an Attribute with AttributeModifier from the item.
     *
     * @param attribute The attribute type to remove
     * @return The ItemBuilder
     */
    public ItemBuilder removeAttribute(Attribute attribute) {
        if (!attributes.containsKey(attribute)) return this;

        this.attributes.remove(attribute);
        this.meta.removeAttributeModifier(attribute);
        this.itemStack.setItemMeta(this.meta);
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
     * @param unbreakable <br><b>true</b> : The item will never take damage<br><b>false</b> : Basic behavior of an item
     * @return the ItemBuilder
     */
    public ItemBuilder unbreakable(boolean unbreakable) {
        this.unbreakable = unbreakable;
        meta.setUnbreakable(unbreakable);
        itemStack.setItemMeta(meta);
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
        itemStack.setItemMeta(meta);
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
        itemStack.setItemMeta(meta);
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

    /**
     * Build the item to a skull with the given texture
     *
     * @param texture The texture of the skull
     * @return The ItemStack
     */
    public ItemStack buildToSkull(@NotNull String texture) {
        this.itemStack.setType(Material.PLAYER_HEAD);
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
        return SkullCreator.itemWithUuid(this.itemStack, uuid);
    }

    public boolean hasFlags() {
        return !flags.isEmpty();
    }

}