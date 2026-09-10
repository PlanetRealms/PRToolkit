package com.planetrealms.toolkit.logger;

import com.planetrealms.commons.logger.DebugLogger;
import com.planetrealms.commons.logger.DebugSource;
import com.planetrealms.commons.logger.LogSink;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Supplier;

@Setter
@Getter
// FIXME do this same for proxy and make it send messages to players too on it's usages where it makes sense!
public class BukkitDebugLogger extends DebugLogger {
    private final @NotNull JavaPlugin plugin;
    private @Nullable ConfigProperty<String> unexpectedErrorMessage;
    private @Nullable PRSound unexpectedErrorSound;

    public BukkitDebugLogger(@NotNull LogSink sink, @NotNull JavaPlugin plugin) {
        super(sink, plugin.getName());
        this.plugin = plugin;
    }

    // ---------- warn ----------

    public void warn(@NotNull DebugSource source, @Nullable UUID playerId, @NotNull String msg) {
        super.warn(source, msg);
        if (playerId != null) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null)
                this.sendMsg(player);
        }
    }

    public void warn(@NotNull DebugSource source, @Nullable CommandSender sender, @NotNull String msg) {
        super.warn(source, msg);
        if (sender != null) 
            this.sendMsg(sender);
    }

    // ---------- error (DebugSource, String) ----------

    public void error(@NotNull DebugSource source, @Nullable UUID playerId, @NotNull String msg) {
        super.error(source, msg);
        if (playerId != null) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                this.sendMsg(player);
                this.playSound(player);
            }
        }
    }

    public void error(@NotNull DebugSource source, @Nullable CommandSender sender, @NotNull String msg) {
        super.error(source, msg);
        if (sender != null) {
            this.sendMsg(sender);
            if (sender instanceof Player player) 
                this.playSound(player);
        }
    }

    // ---------- error (Collection<DebugSource>, String) ----------

    public void error(@NotNull Collection<@NotNull DebugSource> sources, @Nullable UUID playerId, @NotNull String msg) {
        super.error(sources, msg);
        if (playerId != null) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                this.sendMsg(player);
                this.playSound(player);
            }
        }
    }

    public void error(@NotNull Collection<@NotNull DebugSource> sources, @Nullable CommandSender sender, @NotNull String msg) {
        super.error(sources, msg);
        if (sender != null) {
            this.sendMsg(sender);
            if (sender instanceof Player player) 
                this.playSound(player);
        }
    }

    // ---------- error (DebugSource, String, Throwable) ----------


    public void error(@NotNull DebugSource source, @Nullable UUID playerId, @NotNull String msg, @Nullable Throwable t) {
        super.error(source, msg, t);
        if (playerId != null) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                this.sendMsg(player);
                this.playSound(player);
            }
        }
    }

    public void error(@NotNull DebugSource source, @Nullable CommandSender sender, @NotNull String msg, @Nullable Throwable t) {
        super.error(source, msg, t);
        if (sender != null) {
            this.sendMsg(sender);
            if (sender instanceof Player player) 
                this.playSound(player);
        }
    }

    // ---------- error (Collection<DebugSource>, String, Throwable) ----------

    public void error(@NotNull Collection<@NotNull DebugSource> sources, @Nullable UUID playerId, @NotNull String msg, @Nullable Throwable t) {
        super.error(sources, msg, t);
        if (playerId != null) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                this.sendMsg(player);
                this.playSound(player);
            }
        }
    }

    public void error(@NotNull Collection<@NotNull DebugSource> sources, @Nullable CommandSender sender, @NotNull String msg, @Nullable Throwable t) {
        super.error(sources, msg, t);
        if (sender != null) {
            this.sendMsg(sender);
            if (sender instanceof Player player) 
                this.playSound(player);
        }
    }

    // ---------- debug (Supplier) ----------

    public void debug(@NotNull DebugSource source, @Nullable UUID playerId, @NotNull Supplier<@NotNull String> msgSupplier) {
        super.debug(source, msgSupplier);
    }

    public void debug(@NotNull DebugSource source, @Nullable CommandSender sender, @NotNull Supplier<@NotNull String> msgSupplier) {
        super.debug(source, msgSupplier);
    }

    // ---------- info ----------

    public void info(@NotNull DebugSource source, @Nullable UUID playerId, @NotNull String msg) {
        super.info(source, msg);
        if (playerId != null) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) 
                this.sendMsg(player);
        }
    }

    public void info(@NotNull DebugSource source, @Nullable CommandSender sender, @NotNull String msg) {
        super.info(source, msg);
        if (sender != null) 
            this.sendMsg(sender);
    }

    // ---------- debug (String) ----------

    public void debug(@NotNull DebugSource source, @Nullable UUID playerId, @NotNull String msg) {
        super.debug(source, msg);
    }

    public void debug(@NotNull DebugSource source, @Nullable CommandSender sender, @NotNull String msg) {
        super.debug(source, msg);
    }

    // ---------- trace ----------

    public void trace(@NotNull DebugSource source, @Nullable UUID playerId, @NotNull String msg) {
        super.trace(source, msg);
    }

    public void trace(@NotNull DebugSource source, @Nullable CommandSender sender, @NotNull String msg) {
        super.trace(source, msg);
    }

    // ---------- helpers ----------

    private void sendMsg(CommandSender sender) {
        if (unexpectedErrorMessage != null)
            sender.sendMessage(ColorUtils.color(
                    this.unexpectedErrorMessage.get(),
                    Placeholder.parsed("timestamp", String.valueOf(System.currentTimeMillis()))
            ));
    }

    private void playSound(Player player) {
        if (this.unexpectedErrorSound != null)
            this.unexpectedErrorSound.play(player);
    }
}