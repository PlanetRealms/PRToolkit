package gg.mylittleplanet.toolkit.chat;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.text.NumberFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static gg.mylittleplanet.toolkit.MLPToolkit.INSTANCE;

/**
 * A utility class to use player chat input using callbacks
 *
 * @param <T> Type to parse player input to
 */
public class ChatCallback<T> implements Listener {
    private static final int DEFAULT_TIMEOUT = 30;
    private static final Map<UUID, ChatCallback<?>> RUNNING_CHAT_CONSUMERS = new HashMap<>();

    private final long expireTimestamp;

    private final IParser<T> parser;
    private final Player player;
    private final List<Consumer<T>> onSuccess = new ArrayList<>();
    private final List<Consumer<Player>> onCancel = new ArrayList<>();
    private final List<Consumer<String>> onFail = new ArrayList<>();
    private final List<Predicate<T>> onCondition = new ArrayList<>();
    private final List<Runnable> onTimeout = new ArrayList<>();

    /**
     * Constructs a new ChatCallback instance.
     *
     * @param player        The player associated with this callback.
     * @param parser        The parser used to parse the chat input into a desired type.
     */
    public ChatCallback(@NotNull Player player, @NotNull IParser<T> parser) {
        this(player, DEFAULT_TIMEOUT, parser);
    }

    /**
     * Constructs a new ChatCallback instance with a custom timeout.
     *
     * @param player        The player associated with this callback.
     * @param timeout       The timeout time for this callback. Uses seconds.
     * @param parser        The parser used to parse the chat input into a desired type.
     */
    public ChatCallback(@NotNull Player player, int timeout, @NotNull IParser<T> parser) {
        this.player = player;
        this.parser = parser;
        final ChatCallback<?> previousCallback = RUNNING_CHAT_CONSUMERS.get(player.getUniqueId());
        if (previousCallback != null)
            previousCallback.cancel();
        RUNNING_CHAT_CONSUMERS.put(player.getUniqueId(), this);

        this.expireTimestamp = System.currentTimeMillis() + (timeout * 1000L);
    }

    /**
     * Adds a callback to be executed upon successful parsing of the chat input.
     *
     * @param callback The onSuccess callback.
     * @return This ChatCallback instance.
     */
    public @NotNull ChatCallback<T> onSuccess(@NotNull Consumer<T> callback) {
        onSuccess.add(callback);
        return this;
    }

    /**
     * Adds a callback to be executed when the player cancels the chat input.
     *
     * @param callback The onCancel callback.
     * @return This ChatCallback instance.
     */
    public @NotNull ChatCallback<T> onCancel(@NotNull Consumer<Player> callback) {
        onCancel.add(callback);
        return this;
    }

    /**
     * Adds a callback to be executed when the chat input fails to parse.
     *
     * @param callback The onFail callback.
     * @return This ChatCallback instance.
     */
    public @NotNull ChatCallback<T> onFail(@NotNull Consumer<String> callback) {
        onFail.add(callback);
        return this;
    }

    /**
     * Adds a condition predicate to be checked before executing the onSuccess callback.
     *
     * @param condition The onCondition predicate.
     * @return This ChatCallback instance.
     */
    public @NotNull ChatCallback<T> onCondition(@NotNull Predicate<T> condition) {
        onCondition.add(condition);
        return this;
    }

    /**
     * Adds a callback to be executed when the operation times out.
     *
     * @param callback The onTimeout runnable.
     * @return This ChatCallback instance.
     */
    public @NotNull ChatCallback<T> onTimeout(@NotNull Runnable callback) {
        onTimeout.add(callback);
        return this;
    }

    /**
     * Cancels the chat callback and removes it from the running callbacks map.
     */
    public void cancel() {
        onSuccess.clear();
        onCancel.clear();
        onFail.clear();
        onCondition.clear();
        onTimeout.clear();
        RUNNING_CHAT_CONSUMERS.remove(player.getUniqueId());
    }

    /**
     * Checks if this callback is expired.
     * @return if it's expired or not
     */
    public boolean isExpired() {
        return System.currentTimeMillis() >= this.expireTimestamp;
    }

    /**
     * The interface for parsing chat input into a desired type.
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

    private static class Listeners implements Listener {

        @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
        private void onPlayerQuit(PlayerQuitEvent event) {
            ChatCallback<?> chatCallback = RUNNING_CHAT_CONSUMERS.get(event.getPlayer().getUniqueId());
            if (chatCallback != null) chatCallback.cancel();
        }

        @EventHandler(priority = EventPriority.LOWEST)
        private <T> void onPlayerChat(AsyncPlayerChatEvent event) {
            final Player player = event.getPlayer();
            final ChatCallback<T> chatCallback = (ChatCallback<T>) RUNNING_CHAT_CONSUMERS.get(player.getUniqueId());
            if (chatCallback == null) return;

            event.setCancelled(true);
            final String msg = event.getMessage();

            if (!chatCallback.onCancel.isEmpty() && msg.equalsIgnoreCase("cancel")) {
                chatCallback.onCancel.forEach(callback -> callback.accept(player));
                chatCallback.cancel();
                return;
            }

            final @Nullable T parsedValue = chatCallback.parser.parse(msg);
            if (parsedValue == null) {
                chatCallback.onFail.forEach(callback -> callback.accept(msg));
                return;
            }

            if (!chatCallback.onCondition.isEmpty() && chatCallback.onCondition.stream().anyMatch(condition -> !condition.test(parsedValue))) {
                return;
            }

            chatCallback.onSuccess.forEach(callback -> callback.accept(parsedValue));
            chatCallback.cancel();
        }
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
            final List<ChatCallback<?>> list = RUNNING_CHAT_CONSUMERS.values()
                    .stream()
                    .filter(ChatCallback::isExpired)
                    .toList();

            list.forEach(callback -> {
                callback.onTimeout.forEach(Runnable::run);
                callback.cancel();
            });
        }
    }
}