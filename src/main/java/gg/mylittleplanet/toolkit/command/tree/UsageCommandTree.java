package gg.mylittleplanet.toolkit.command.tree;

import dev.jorel.commandapi.AbstractArgumentTree;
import dev.jorel.commandapi.AbstractCommandTree;
import dev.jorel.commandapi.BukkitExecutable;
import dev.jorel.commandapi.arguments.AbstractArgument;
import dev.jorel.commandapi.arguments.Argument;
import dev.jorel.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

// FIXME add javadocs and explanations
public class UsageCommandTree extends AbstractCommandTree<UsageCommandTree, Argument<?>, CommandSender> implements BukkitExecutable<UsageCommandTree> {
    public static @NotNull String INCORRECT_USAGE_MSG = "<red>Incorrect command usage. Correct usage: <usage>";
    public static @Nullable ConfigSound INCORRECT_USAGE_SOUND;

    public UsageCommandTree(@NotNull String commandName) {
        super(commandName);

        if (!this.getExecutor().hasAnyExecutors())
            this.executes((sender, args) -> {
                // FIXME does not print anything in this scenario. It should print possible usages
                return this.sendHelpUsage(sender, args, null);
            });
    }


    @SafeVarargs
    public final UsageCommandTree thenNestedWithHelp(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        int length = trees.length;
        if (length == 0) {
            return this;
        } else {
            AbstractArgumentTree<?, Argument<?>, CommandSender> combined = trees[(length - 1)];

            for (int i = length - 2; i >= 0; --i) {
                combined = trees[i].then(combined);
            }

            this.setHelpExecutor(trees);
            return this.then(combined);
        }
    }

    @Override
    public UsageCommandTree then(AbstractArgumentTree<?, Argument<?>, CommandSender> tree) {
        this.setHelpExecutor(tree);
        return super.then(tree);
    }

    @SafeVarargs
    private void setHelpExecutor(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        for (final AbstractArgumentTree<?, Argument<?>, CommandSender> tree : trees) {
            final AbstractArgument<?, ?, ?, ?>[] cmdArgs = Arrays.stream(trees)
                    .filter(t -> t instanceof AbstractArgument)
                    .map(t -> (AbstractArgument<?, ?, ?, ?>) t)
                    .toArray(AbstractArgument<?, ?, ?, ?>[]::new);
            if (tree instanceof Argument<?> arg && !arg.getExecutor().hasAnyExecutors()) {
                arg.executes((sender, args) -> {
                    return this.sendHelpUsage(sender, args, arg, cmdArgs);
                });
            }
        }
    }

    private int sendHelpUsage(CommandSender sender, CommandArguments args, Argument<?> arg, AbstractArgument<?, ?, ?, ?>... cmdArgs) {
        final String usageArgs = Arrays.stream(cmdArgs)
                .map(this::getUsageString)
                .reduce((a, b) -> a + " " + b)
                .orElse(null);
        if (usageArgs == null || usageArgs.isBlank()) return 0;

        sender.sendMessage(ColorUtils.color(
                INCORRECT_USAGE_MSG,
                Placeholder.parsed("usage", this.getName() + " " + usageArgs)
        ));
        if (sender instanceof Player player && INCORRECT_USAGE_SOUND != null)
            INCORRECT_USAGE_SOUND.play(player);

        return 1;
    }

    @Override
    public UsageCommandTree instance() {
        return this;
    }

    private String getUsageString(AbstractArgument<?, ?, ?, ?> arg) {
        if (arg.isOptional())
            return "[" + arg.getNodeName() + "]";
        else return arg.getHelpString();
    }
}
