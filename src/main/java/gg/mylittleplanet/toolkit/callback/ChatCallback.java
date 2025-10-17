package gg.mylittleplanet.toolkit.callback;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static gg.mylittleplanet.toolkit.MLPToolkit.INSTANCE;

public class ChatCallback<T> extends AbstractCallback<ChatCallback<T>, T> {

    private @Nullable Component promptMessage;

    /**
     * Constructs a new SignCallback instance.
     *
     * @param parser The parser used to parse the chat input into a desired type.
     * @param player Player to request input from
     */
    public ChatCallback(@NotNull IParser<T> parser, @NotNull Player player) {
        super(parser, player);
    }

    @Override
    protected void initialize(@NotNull Player player) {
        if (this.promptMessage != null)
            player.sendMessage(this.promptMessage);
    }

    @Override
    protected @NotNull CallbackType getCallbackType() {
        return CallbackType.CHAT;
    }

    /**
     * Adds a prompt message when receiving the callback.
     * @param message Message to send
     * @return Instance of the callback
     */
    public @NotNull ChatCallback<T> withPromptMessage(@Nullable Component message) {
        this.promptMessage = message;
        return this;
    }

    static {
        Bukkit.getServer().getPluginManager().registerEvents(new Listeners(), INSTANCE);
    }

    private static class Listeners implements Listener {

        @EventHandler(priority = EventPriority.LOWEST)
        private <T> void onPlayerChat(AsyncPlayerChatEvent event) {
            final Player player = event.getPlayer();
            final CallbackData data = RUNNING_CONSUMERS.get(player);
            if (data == null || data.type() != CallbackType.CHAT) return;

            event.setCancelled(true);
            final ChatCallback<T> callback = (ChatCallback<T>) data.callback();
            final String msg = event.getMessage();

            if (!callback.onCancel.isEmpty() && msg.equalsIgnoreCase("cancel")) {
                callback.onCancel.forEach(Runnable::run);
                callback.cancel(player);
                return;
            }

            final @Nullable T parsedValue = (T) callback.parser.parse(msg);
            if (parsedValue == null) {
                callback.onFail.forEach(consumer -> consumer.accept(msg));
                return;
            }

            if (!callback.onCondition.isEmpty() && callback.onCondition.stream().anyMatch(condition -> !condition.test(parsedValue)))
                return;


            callback.onSuccess.forEach(consumer -> consumer.accept(parsedValue));
            callback.cancel(player);
        }
    }

}
