package gg.mylittleplanet.toolkit.callback;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.text.NumberFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static gg.mylittleplanet.toolkit.MLPToolkit.INSTANCE;

public abstract class AbstractCallback<T extends AbstractCallback<T, V>, V> {
    protected static final Map<Player, CallbackData> RUNNING_CONSUMERS = new HashMap<>();

    protected final IParser<V> parser;
    protected final Player player;
    protected final List<Consumer<V>> onSuccess = new ArrayList<>();
    protected final List<Runnable> onCancel = new ArrayList<>();
    protected final List<Consumer<String>> onFail = new ArrayList<>();
    protected final List<Predicate<V>> onCondition = new ArrayList<>();
    protected final List<Runnable> onTimeout = new ArrayList<>();

    protected int timeoutInSeconds;
    protected long expireTimestamp;

    /**
     * Constructs a new AbstractCallback instance.
     *
     * @param parser The parser used to parse the input into a desired type.
     * @param player Player to request input from
     */
    public AbstractCallback(@NotNull IParser<V> parser, @NotNull Player player) {
        this.parser = parser;
        this.player = player;
    }

    /**
     * Shows this callback to the player.
     */
    public final void display() {
        final CallbackData previousCallback = RUNNING_CONSUMERS.get(player);
        if (previousCallback != null)
            previousCallback.callback().cancel(player);

        this.expireTimestamp = this.timeoutInSeconds >= 1 ?
                System.currentTimeMillis() + (this.timeoutInSeconds * 1000L) :
                0;

        RUNNING_CONSUMERS.put(player, new CallbackData(this.getCallbackType(), this));
        this.initialize(player);
    }

    /**
     * This is called when the callback is shown to the player.
     *
     * @param player Player who initiated the callback
     */
    protected abstract void initialize(@NotNull Player player);

    /**
     * Gets the callback type.
     * @return callback type
     */
    protected abstract @NotNull CallbackType getCallbackType();


    /**
     * Modifies the timeout from this prompt. Default is not set.
     * @param time Time in seconds.
     */
    public final @NotNull T withTimeout(int time) {
        this.timeoutInSeconds = time;
        return (T) this;
    }


    /**
     * Adds a callback to be executed upon successful parsing of the input.
     *
     * @param callback The onSuccess callback.
     * @return This callback instance.
     */
    public final @NotNull T onSuccess(@NotNull Consumer<@NotNull V> callback) {
        onSuccess.add(callback);
        return (T) this;
    }

    /**
     * Adds a callback to be executed when the player cancels the input.
     *
     * @param callback The onCancel callback.
     * @return This callback instance.
     */
    public final @NotNull T onCancel(@NotNull Runnable callback) {
        onCancel.add(callback);
        return (T) this;
    }

    /**
     * Adds a callback to be executed when the input fails to parse.
     *
     * @param callback The onFail callback.
     * @return This callback instance.
     */
    public final @NotNull T onFail(@NotNull Consumer<@NotNull String> callback) {
        onFail.add(callback);
        return (T) this;
    }

    /**
     * Adds a condition predicate to be checked before executing the onSuccess callback.
     *
     * @param condition The onCondition predicate.
     * @return This callback instance.
     */
    public final @NotNull T onCondition(@NotNull Predicate<@NotNull V> condition) {
        onCondition.add(condition);
        return (T) this;
    }

    /**
     * Adds a callback to be executed when the operation times out.
     *
     * @param callback The onTimeout runnable.
     * @return This callback instance.
     */
    public final @NotNull T onTimeout(@NotNull Runnable callback) {
        onTimeout.add(callback);
        return (T) this;
    }

    /**
     * Cancels the callback and removes it from the running callbacks map.
     */
    public final void cancel(@NotNull Player player) {
        onSuccess.clear();
        onCancel.clear();
        onFail.clear();
        onCondition.clear();
        onTimeout.clear();
        RUNNING_CONSUMERS.remove(player);
    }

    /**
     * Checks if this callback is expired.
     * @return if it's expired or not
     */
    public boolean isExpired() {
        if (this.expireTimestamp == 0) return false;

        return System.currentTimeMillis() >= this.expireTimestamp;
    }

    /**
     * The interface for parsing input into a desired type.
     *
     * @param <T> The type of the parsed value.
     */
    public interface IParser<T> {
        T parse(String input);
    }

    /**
     * Provides built-in parsers for String, Integer, and Double types.
     */
    public static class Parser {
        private static final NumberFormat COMPACT_NUMBER_FORMAT = NumberFormat.getCompactNumberInstance();

        /**
         * A parser that returns the input string as is.
         */
        public static final IParser<String> STRING = input -> input;

        /**
         * A parser that parses the input string into an Integer.
         */
        public static final IParser<Integer> INTEGER = input -> {
            try {
                return Integer.valueOf(input);
            } catch (NumberFormatException e) {
                return null;
            }
        };

        /**
         * A parser that parses the input string into a BigInteger.
         */
        public static final IParser<BigInteger> BIG_INTEGER = input -> {
            try {
                return new BigInteger(input);
            } catch (NumberFormatException e) {
                return null;
            }
        };

        /**
         * A parser that parses the input string into a Double.
         */
        public static final IParser<Double> DOUBLE = input -> {
            try {
                return Double.valueOf(input);
            } catch (NumberFormatException e) {
                return null;
            }
        };

        /**
         * A parser that parses the input string into a Float.
         */
        public static final IParser<Float> FLOAT = input -> {
            try {
                return Float.valueOf(input);
            } catch (NumberFormatException e) {
                return null;
            }
        };

        public static final IParser<Long> FORMATTED_LONG = input -> {
            try {
                return COMPACT_NUMBER_FORMAT.parse(input.toUpperCase()).longValue();
            } catch (Exception e) {
                return null;
            }
        };
    }

    static {
        Bukkit.getServer().getPluginManager().registerEvents(new Listeners(), INSTANCE);
        INSTANCE.getTaskScheduler().schedule(new Task());
    }


    private static class Task extends AbstractTask {
        public Task() {
            super(INSTANCE);
        }

        @Override
        protected @NotNull TaskConfiguration createConfiguration() {
            return TaskConfiguration.builder()
                    .interval(1L)
                    .timeUnit(CustomTimeUnit.SECONDS)
                    .build();
        }

        @Override
        public void execute(@NotNull TaskContext context) {
            for (Map.Entry<Player, CallbackData> entry : new HashMap<>(RUNNING_CONSUMERS).entrySet()) {
                final Player player = entry.getKey();
                final @NotNull AbstractCallback<?, ?> callback = entry.getValue().callback();

                if (callback.isExpired()) {
                    callback.onTimeout.forEach(Runnable::run);
                    callback.cancel(player);
                }
            }
        }
    }

    private static class Listeners implements Listener {

        @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
        private void onPlayerQuit(PlayerQuitEvent event) {
            final Player player = event.getPlayer();
            final CallbackData callback = RUNNING_CONSUMERS.get(player);

            if (callback != null) callback.callback().cancel(player);
        }
    }
}
