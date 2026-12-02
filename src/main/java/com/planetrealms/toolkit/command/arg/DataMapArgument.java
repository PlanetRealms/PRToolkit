package com.planetrealms.toolkit.command.arg;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import dev.jorel.commandapi.SuggestionInfo;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.CustomArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import lombok.AccessLevel;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Base {@link CustomArgument} that resolves a string input against a {@link DataMapManager}
 * and suggests the manager's keys.
 *
 * @param <T> The value type stored in the data map manager.
 */
public abstract class DataMapArgument<T> extends CustomArgument<T, String> {
    @Getter(AccessLevel.PROTECTED)
    private final @NotNull DataMapManager<String, T> dataMapManager;

    protected DataMapArgument(
            @NotNull String nodeName,
            @NotNull DataMapManager<String, T> dataMapManager
    ) {
        final AtomicReference<DataMapArgument<T>> selfRef = new AtomicReference<>();
        super(
                new StringArgument(nodeName),
                info -> selfRef.get().parse(info)
        );
        this.dataMapManager = dataMapManager;
        selfRef.set(this);

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(this::getSuggestions));
    }

    private @NotNull T parse(@NotNull CustomArgumentInfo<String> info) throws CustomArgumentException {
        final String input = info.input();
        return this.dataMapManager.getOrThrow(
                input,
                () -> this.createInvalidException(info, input)
        );
    }

    protected @NotNull Collection<String> getSuggestions(@NotNull SuggestionInfo<CommandSender> info) {
        return this.dataMapManager.getKeys();
    }

    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color(
                "<red>Invalid <node>: <input>",
                Placeholder.parsed("node", this.getNodeName()),
                Placeholder.parsed("input", input)
        );
    }

    protected @Nullable PRSound getInvalidSound() {
        return null;
    }

    protected @NotNull CustomArgumentException createInvalidException(
            @NotNull CustomArgumentInfo<String> info,
            @NotNull String input
    ) {
        final PRSound sound = this.getInvalidSound();
        if (sound != null && info.sender() instanceof Player player)
            sound.play(player);

        return CustomArgumentException.fromAdventureComponent(this.getInvalidMessage(input));
    }
}
