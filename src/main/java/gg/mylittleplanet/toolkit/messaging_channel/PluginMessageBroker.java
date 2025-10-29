package gg.mylittleplanet.toolkit.messaging_channel;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Source: <a href="https://github.com/Flo0/BungeeCallback">Flo0/BungeeCallback</a>
 */
@SuppressWarnings("UnstableApiUsage")
public class PluginMessageBroker implements PluginMessageListener {
    private final Map<String, Deque<BiConsumer<Player, byte[]>>> callbacks = new ConcurrentHashMap<>();
    private final JavaPlugin plugin;
    @Getter
    private final String outgoingChannel;
    @Getter
    private final String incomingChannel;

    public PluginMessageBroker(@NotNull JavaPlugin plugin, @NotNull String outgoingChannel, @NotNull String incomingChannel) {
        this.plugin = plugin;
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, outgoingChannel);
        plugin.getServer().getMessenger().registerIncomingPluginChannel(plugin, incomingChannel, this);
        this.outgoingChannel = outgoingChannel;
        this.incomingChannel = incomingChannel;
    }

    public void request(Player target, String bungeeSubChannel, @Nullable BiConsumer<Player, byte[]> callback, String... arguments) {
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF(bungeeSubChannel);
        for (String arg : arguments) {
            out.writeUTF(arg);
        }

        if (callback != null)
            this.listen(bungeeSubChannel, callback);


        target.sendPluginMessage(plugin, outgoingChannel, out.toByteArray());
    }

    public void listen(String bungeeSubChannel, BiConsumer<Player, byte[]> callback) {
        callbacks.computeIfAbsent(bungeeSubChannel, key -> new ArrayDeque<>()).add(callback);
    }

    protected void consume(String bungeeSubChannel, Player receiver, byte[] message) {
        Deque<BiConsumer<Player, byte[]>> callbackQueue = callbacks.get(bungeeSubChannel);
        if (callbackQueue != null && !callbackQueue.isEmpty())
            callbackQueue.poll().accept(receiver, message);
    }

    @Override
    public void onPluginMessageReceived(String channel, @NotNull Player player, byte[] message) {
        if (!channel.equals(incomingChannel)) {
            return;
        }
        ByteArrayDataInput in = ByteStreams.newDataInput(message);
        String subChannel = in.readUTF();
        this.consume(subChannel, player, message);
    }
}