package gg.mylittleplanet.toolkit.command.tree;

import dev.jorel.commandapi.BukkitExecutable;
import dev.jorel.commandapi.arguments.Argument;
import dev.jorel.commandapi.arguments.AbstractArgument;
import dev.jorel.commandapi.arguments.MultiLiteralArgument;
import dev.jorel.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.command.AbstractUsageCommandTree;
import gg.mylittleplanet.protocol.sound.MLPSound;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

public class PaperUsageCommandTree
        extends AbstractUsageCommandTree<PaperUsageCommandTree, Argument<?>, CommandSender>
        implements BukkitExecutable<PaperUsageCommandTree> {

    public static @Nullable MLPSound INCORRECT_USAGE_SOUND;
    public static @NotNull String INCORRECT_USAGE_MSG = "<red>Incorrect command usage! Correct usage: <usage>";

    public PaperUsageCommandTree(String commandName) {
        super(commandName);
    }

    @Override
    protected void executesWithHelp(BiFunction<CommandSender, CommandArguments, Integer> handler) {
        this.executes((sender, args) -> {
            handler.apply(sender, args);
        });
    }

    @Override
    protected void setArgumentHelpExecutor(Argument<?> argument, BiFunction<CommandSender, CommandArguments, Integer> handler) {
        argument.executes((sender, args) -> {
            handler.apply(sender, args);
        });
    }

    @Override
    protected void sendUsageMessage(CommandSender sender, String usageString) {
        sender.sendMessage(ColorUtils.color(
                INCORRECT_USAGE_MSG,
                Placeholder.parsed("usage", usageString)
        ));
        if (sender instanceof Player player && INCORRECT_USAGE_SOUND != null) {
            INCORRECT_USAGE_SOUND.play(player);
        }
    }

    @Override
    protected @Nullable String[] getMultiLiteralValues(AbstractArgument<?, ?, ?, ?> arg) {
        if (arg instanceof MultiLiteralArgument multi) {
            return multi.getLiterals();
        }
        return null;
    }

    @Override
    public PaperUsageCommandTree instance() {
        return this;
    }
}