package com.planetrealms.toolkit.actionbar;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.With;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Represents an action bar entry managed by {@link ActionBarManager}.
 * <p>
 * Supports dynamic text generation per tick, condition predicates, priorities with fallback behavior,
 * and duration tracking in ticks.
 * </p>
 * <p>Example usage:</p>
 * <pre>{@code
 * ActionBar actionBar = ActionBar.builder()
 *         .priority(10)
 *         .durationTicks(100)
 *         .condition(player -> player.isSneaking())
 *         .text(player -> Component.text("Sneaking! Level: " + player.getLevel()))
 *         .removeOnLeave(true)
 *         .build();
 *
 * RPToolkit.actionBarManager.addActionBar(player, actionBar);
 * }</pre>
 */
@Getter
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class ActionBar implements Comparable<ActionBar> {
    
    public static final long INFINITE_DURATION = -1L;
    private static final @NotNull AtomicLong ID_GENERATOR = new AtomicLong(0);

    private final long id;
    @With
    private final int priority;
    private final long totalTicks;
    private long remainingTicks;
    @With
    private final @NotNull Function<@NotNull Player, @NotNull Component> textProvider;
    @With
    private final @Nullable Predicate<@NotNull Player> condition;
    @With
    private final boolean removeOnLeave;
    private final long creationOrder;

    private boolean cancelled = false;

    @Builder
    private ActionBar(final int priority, final long durationTicks,
                      final @Nullable Function<@NotNull Player, @NotNull Component> textProvider,
                      final @Nullable Component text,
                      final @Nullable Predicate<@NotNull Player> condition,
                      final @Nullable Boolean removeOnLeave) {
        this.id = ID_GENERATOR.incrementAndGet();
        this.priority = priority;
        final long dur = durationTicks <= 0 && durationTicks != INFINITE_DURATION ? INFINITE_DURATION : durationTicks;
        this.totalTicks = dur;
        this.remainingTicks = dur;

        if (textProvider != null)
            this.textProvider = textProvider;
        else if (text != null)
            this.textProvider = player -> text;
        else
            throw new IllegalStateException("ActionBar text provider must be specified.");

        this.condition = condition;
        this.removeOnLeave = removeOnLeave == null || removeOnLeave;
        this.creationOrder = System.nanoTime();
    }

    public @NotNull ActionBar copy() {
        return new ActionBar(
                ID_GENERATOR.incrementAndGet(),
                this.priority,
                this.totalTicks,
                this.totalTicks,
                this.textProvider,
                this.condition,
                this.removeOnLeave,
                System.nanoTime(),
                false
        );
    }

    public boolean isInfinite() {
        return this.totalTicks == INFINITE_DURATION;
    }

    public boolean isExpired() {
        return !this.isInfinite() && this.remainingTicks <= 0;
    }

    public void cancel() {
        this.cancelled = true;
    }

    public @NotNull Component generateText(final @NotNull Player player) {
        return this.textProvider.apply(player);
    }

    public boolean passesCondition(final @NotNull Player player) {
        return this.condition == null || this.condition.test(player);
    }

    /**
     * Decrements the remaining duration by 1 tick if duration is not infinite.
     */
    public void tick() {
        if (!this.isInfinite() && this.remainingTicks > 0)
            this.remainingTicks--;
    }

    @Override
    public int compareTo(final @NotNull ActionBar other) {
        // Higher priority first
        final int priorityCompare = Integer.compare(other.priority, this.priority);
        if (priorityCompare != 0)
            return priorityCompare;
        // Newer creation order first (tie-breaking)
        return Long.compare(other.creationOrder, this.creationOrder);
    }

    @Override
    public boolean equals(final @Nullable Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        final ActionBar actionBar = (ActionBar) o;
        return this.id == actionBar.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(this.id);
    }
}
